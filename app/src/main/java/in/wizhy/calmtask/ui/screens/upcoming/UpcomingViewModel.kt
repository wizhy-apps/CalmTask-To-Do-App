package `in`.wizhy.calmtask.ui.screens.upcoming

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calmtask.data.repository.TaskListRepository
import `in`.wizhy.calmtask.data.repository.TaskRepository
import `in`.wizhy.calmtask.domain.model.Task
import `in`.wizhy.calmtask.domain.model.TaskList
import `in`.wizhy.calmtask.domain.model.TaskStatus
import `in`.wizhy.calmtask.domain.util.CalmDateUtils
import `in`.wizhy.calmtask.domain.util.DateStripItem
import `in`.wizhy.calmtask.ui.screens.taskeditor.TaskEditorResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Chronological group displayed on the Upcoming screen (Tomorrow, Future date, Selected date, or No due date).
 */
data class UpcomingDateGroup(
    val id: String,
    val isoDate: String?,
    val headerLabel: String?,
    val isNoDate: Boolean,
    val tasks: List<Task>
) {
    val totalCount: Int get() = tasks.size
    val activeCount: Int get() = tasks.count { !it.completed }
}

enum class TasksPillFilter {
    ALL,
    TODO,
    IN_PROGRESS,
    DONE
}

sealed interface UpcomingUiState {
    data object Loading : UpcomingUiState

    data class Ready(
        val todayIso: String,
        val tomorrowIso: String,
        val selectedDateIso: String?,
        val selectedStatusFilter: TasksPillFilter = TasksPillFilter.ALL,
        val showCompleted: Boolean,
        val dateStrip: List<DateStripItem>,
        val taskCountsByDate: Map<String, Int>,
        val groups: List<UpcomingDateGroup>,
        val totalActiveUpcomingCount: Int,
        val completedCountInScope: Int,
        val lists: List<TaskList>,
        val listsById: Map<String, TaskList> = emptyMap(),
        val listNamesById: Map<String, String>
    ) : UpcomingUiState {
        val isEmpty: Boolean get() = groups.isEmpty()
        val isSelectedDateOutsideStrip: Boolean
            get() = selectedDateIso != null && dateStrip.none { it.isoDate == selectedDateIso }
    }

    data class Error(val message: String) : UpcomingUiState
}

sealed interface UpcomingUiEffect {
    data object TaskCreated : UpcomingUiEffect
    data object TaskUpdated : UpcomingUiEffect
    data object TaskCompleted : UpcomingUiEffect
    data object TaskReopened : UpcomingUiEffect
    data class TaskDeleted(val taskTitle: String) : UpcomingUiEffect
    data object TaskRestored : UpcomingUiEffect
    data object ActionError : UpcomingUiEffect
}

class UpcomingViewModel(
    private val taskRepository: TaskRepository,
    private val taskListRepository: TaskListRepository,
    private val clockMillisProvider: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val selectedDateIsoFlow = MutableStateFlow<String?>(null)
    private val selectedStatusFilterFlow = MutableStateFlow(TasksPillFilter.ALL)
    private val showCompletedFlow = MutableStateFlow(true)

    private val _uiState = MutableStateFlow<UpcomingUiState>(UpcomingUiState.Loading)
    val uiState: StateFlow<UpcomingUiState> = _uiState.asStateFlow()

    private val _effects = Channel<UpcomingUiEffect>(Channel.BUFFERED)
    val effects: Flow<UpcomingUiEffect> = _effects.receiveAsFlow()

    private var recentlyDeletedTask: Task? = null
    private var observeJob: Job? = null

    init {
        observeUpcomingData()
    }

    fun selectDate(isoDate: String?) {
        selectedDateIsoFlow.value = isoDate
    }

    fun selectStatusFilter(filter: TasksPillFilter) {
        selectedStatusFilterFlow.value = filter
    }

    fun toggleShowCompleted() {
        showCompletedFlow.value = !showCompletedFlow.value
    }

    fun retry() {
        _uiState.value = UpcomingUiState.Loading
        observeUpcomingData()
    }

    private fun observeUpcomingData() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            runCatching {
                taskListRepository.ensureDefaultListsSeeded()
            }

            val todayIso = CalmDateUtils.todayIso(clockMillisProvider())
            val tomorrowIso = CalmDateUtils.tomorrowIso(todayIso)
            val dateStrip = CalmDateUtils.buildUpcomingDateStrip(todayIso = todayIso, daysCount = 14)

            combine(
                taskRepository.observeAllTasks(),
                taskListRepository.observeAllLists(),
                selectedDateIsoFlow,
                selectedStatusFilterFlow,
                showCompletedFlow
            ) { allTasks, lists, selectedDateIso, statusFilter, showCompleted ->
                buildReadyState(
                    allTasks = allTasks,
                    lists = lists,
                    todayIso = todayIso,
                    tomorrowIso = tomorrowIso,
                    dateStrip = dateStrip,
                    selectedDateIso = selectedDateIso,
                    statusFilter = statusFilter,
                    showCompleted = showCompleted
                )
            }
                .catch {
                    _uiState.value = UpcomingUiState.Error("Unable to load upcoming tasks")
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    private fun buildReadyState(
        allTasks: List<Task>,
        lists: List<TaskList>,
        todayIso: String,
        tomorrowIso: String,
        dateStrip: List<DateStripItem>,
        selectedDateIso: String?,
        statusFilter: TasksPillFilter,
        showCompleted: Boolean
    ): UpcomingUiState.Ready {
        fun matchesPill(task: Task): Boolean = when (statusFilter) {
            TasksPillFilter.ALL -> showCompleted || !task.completed
            TasksPillFilter.TODO -> task.status == TaskStatus.TODO
            TasksPillFilter.IN_PROGRESS -> task.status == TaskStatus.IN_PROGRESS
            TasksPillFilter.DONE -> task.status == TaskStatus.DONE
        }
        val taskComparator = compareBy<Task> { it.completed }
            .thenBy { it.dueTime == null }
            .thenBy { it.dueTime ?: "99:99" }
            .thenByDescending { it.priority.sortWeight }
            .thenByDescending { it.createdAt }

        val activeCountsByDate = allTasks
            .filter { !it.completed && !it.dueDate.isNullOrBlank() }
            .groupingBy { it.dueDate!! }
            .eachCount()

        val groups: List<UpcomingDateGroup>
        val completedCountInScope: Int

        if (selectedDateIso != null) {
            val tasksForDate = allTasks.filter { it.dueDate == selectedDateIso }
            completedCountInScope = tasksForDate.count { it.completed }
            val visibleTasks = tasksForDate
                .filter(::matchesPill)
                .sortedWith(taskComparator)

            groups = if (visibleTasks.isEmpty()) {
                emptyList()
            } else {
                listOf(
                    UpcomingDateGroup(
                        id = "date_$selectedDateIso",
                        isoDate = selectedDateIso,
                        headerLabel = CalmDateUtils.formatUpcomingSectionHeader(selectedDateIso, todayIso),
                        isNoDate = false,
                        tasks = visibleTasks
                    )
                )
            }
        } else {
            // Default All Upcoming: Tomorrow, Future dates (> today), and No-date tasks
            val futureDatedTasks = allTasks.filter { CalmDateUtils.isFutureDate(it.dueDate, todayIso) }
            val noDateTasks = allTasks.filter { it.dueDate.isNullOrBlank() }
            completedCountInScope = futureDatedTasks.count { it.completed } + noDateTasks.count { it.completed }

            val visibleFutureDated = futureDatedTasks.filter(::matchesPill)
            val visibleNoDate = noDateTasks.filter(::matchesPill).sortedWith(taskComparator)

            val groupedFuture = visibleFutureDated
                .groupBy { it.dueDate!! }
                .toSortedMap()
                .map { (isoDate, tasksForDay) ->
                    UpcomingDateGroup(
                        id = "date_$isoDate",
                        isoDate = isoDate,
                        headerLabel = CalmDateUtils.formatUpcomingSectionHeader(isoDate, todayIso),
                        isNoDate = false,
                        tasks = tasksForDay.sortedWith(taskComparator)
                    )
                }

            groups = buildList {
                addAll(groupedFuture)
                if (visibleNoDate.isNotEmpty()) {
                    add(
                        UpcomingDateGroup(
                            id = "no_date",
                            isoDate = null,
                            headerLabel = null,
                            isNoDate = true,
                            tasks = visibleNoDate
                        )
                    )
                }
            }
        }

        val totalActiveUpcoming = allTasks.count { task ->
            !task.completed && (CalmDateUtils.isFutureDate(task.dueDate, todayIso) || task.dueDate.isNullOrBlank())
        }

        return UpcomingUiState.Ready(
            todayIso = todayIso,
            tomorrowIso = tomorrowIso,
            selectedDateIso = selectedDateIso,
            selectedStatusFilter = statusFilter,
            showCompleted = showCompleted,
            dateStrip = dateStrip,
            taskCountsByDate = activeCountsByDate,
            groups = groups,
            totalActiveUpcomingCount = totalActiveUpcoming,
            completedCountInScope = completedCountInScope,
            lists = lists,
            listsById = lists.associateBy { it.id },
            listNamesById = lists.associate { it.id to it.name }
        )
    }

    fun saveTask(result: TaskEditorResult, existingTask: Task?) {
        viewModelScope.launch {
            runCatching {
                val now = clockMillisProvider()
                val taskToSave = if (existingTask != null) {
                    existingTask.copy(
                        title = result.title,
                        description = result.description,
                        dueDate = result.dueDate,
                        dueTime = result.dueTime,
                        priority = result.priority,
                        listId = result.listId,
                        updatedAt = now
                    )
                } else {
                    Task(
                        title = result.title,
                        description = result.description,
                        completed = false,
                        completedAt = null,
                        dueDate = result.dueDate,
                        dueTime = result.dueTime,
                        priority = result.priority,
                        listId = result.listId,
                        createdAt = now,
                        updatedAt = now
                    )
                }

                taskRepository.upsertTask(taskToSave)
                _effects.send(
                    if (existingTask != null) UpcomingUiEffect.TaskUpdated else UpcomingUiEffect.TaskCreated
                )
            }.onFailure {
                _effects.send(UpcomingUiEffect.ActionError)
            }
        }
    }

    fun toggleTaskCompletion(task: Task, completed: Boolean) {
        viewModelScope.launch {
            runCatching {
                taskRepository.setTaskStatus(
                    taskId = task.id,
                    status = if (completed) TaskStatus.DONE else TaskStatus.TODO,
                    timestamp = clockMillisProvider()
                )
                _effects.send(
                    if (completed) UpcomingUiEffect.TaskCompleted else UpcomingUiEffect.TaskReopened
                )
            }.onFailure {
                _effects.send(UpcomingUiEffect.ActionError)
            }
        }
    }

    fun cycleTaskStatus(task: Task) {
        viewModelScope.launch {
            runCatching {
                val next = task.status.nextStatus()
                taskRepository.setTaskStatus(
                    taskId = task.id,
                    status = next,
                    timestamp = clockMillisProvider()
                )
                if (next == TaskStatus.DONE) {
                    _effects.send(UpcomingUiEffect.TaskCompleted)
                } else if (task.status == TaskStatus.DONE) {
                    _effects.send(UpcomingUiEffect.TaskReopened)
                }
            }.onFailure {
                _effects.send(UpcomingUiEffect.ActionError)
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            runCatching {
                recentlyDeletedTask = task
                taskRepository.deleteTask(task.id)
                _effects.send(UpcomingUiEffect.TaskDeleted(task.title))
            }.onFailure {
                _effects.send(UpcomingUiEffect.ActionError)
            }
        }
    }

    fun undoDelete() {
        val taskToRestore = recentlyDeletedTask ?: return
        recentlyDeletedTask = null
        viewModelScope.launch {
            runCatching {
                taskRepository.upsertTask(taskToRestore)
                _effects.send(UpcomingUiEffect.TaskRestored)
            }.onFailure {
                _effects.send(UpcomingUiEffect.ActionError)
            }
        }
    }

    companion object {
        fun factory(
            taskRepository: TaskRepository,
            taskListRepository: TaskListRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(UpcomingViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return UpcomingViewModel(taskRepository, taskListRepository) as T
            }
        }
    }
}
