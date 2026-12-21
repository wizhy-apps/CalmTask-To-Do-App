package `in`.wizhy.calmtask.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calmtask.data.repository.TaskListRepository
import `in`.wizhy.calmtask.data.repository.TaskRepository
import `in`.wizhy.calmtask.domain.model.Task
import `in`.wizhy.calmtask.domain.model.TaskList
import `in`.wizhy.calmtask.domain.model.TaskStatus
import `in`.wizhy.calmtask.domain.util.CalmDateUtils
import `in`.wizhy.calmtask.domain.util.GreetingPeriod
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

data class HomeGroupSummary(
    val list: TaskList,
    val totalTasks: Int,
    val completedTasks: Int
) {
    val progress: Float
        get() = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks.toFloat()
}

sealed interface TodayUiState {
    data object Loading : TodayUiState

    data class Ready(
        val todayIso: String,
        val formattedDate: String,
        val greetingPeriod: GreetingPeriod,
        val activeTasks: List<Task>,
        val completedTasks: List<Task>,
        val inProgressTasks: List<Task>,
        val hasExplicitInProgress: Boolean,
        val overdueTasks: List<Task>,
        val timedTodayTasks: List<Task>,
        val groupSummaries: List<HomeGroupSummary>,
        val lists: List<TaskList>,
        val listsById: Map<String, TaskList>,
        val listNamesById: Map<String, String>
    ) : TodayUiState {
        val totalCount: Int get() = activeTasks.size + completedTasks.size
        val completedCount: Int get() = completedTasks.size
        val progress: Float
            get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount.toFloat()
        val isEmpty: Boolean get() = totalCount == 0 && groupSummaries.all { it.totalTasks == 0 } && inProgressTasks.isEmpty()
        val hasDigestBadge: Boolean get() = overdueTasks.isNotEmpty() || timedTodayTasks.isNotEmpty()
    }

    data class Error(val message: String) : TodayUiState
}

sealed interface TodayUiEffect {
    data object TaskCreated : TodayUiEffect
    data class TaskCreatedOtherDate(val relativeDateLabel: String) : TodayUiEffect
    data object TaskCreatedNoDate : TodayUiEffect
    data object TaskUpdated : TodayUiEffect
    data object TaskCompleted : TodayUiEffect
    data object AllTodayCompleted : TodayUiEffect
    data object TaskReopened : TodayUiEffect
    data class TaskDeleted(val taskTitle: String) : TodayUiEffect
    data object TaskRestored : TodayUiEffect
    data object ActionError : TodayUiEffect
}

class TodayViewModel(
    private val taskRepository: TaskRepository,
    private val taskListRepository: TaskListRepository,
    private val clockMillisProvider: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val _uiState = MutableStateFlow<TodayUiState>(TodayUiState.Loading)
    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()

    private val _effects = Channel<TodayUiEffect>(Channel.BUFFERED)
    val effects: Flow<TodayUiEffect> = _effects.receiveAsFlow()

    private var recentlyDeletedTask: Task? = null
    private var observeJob: Job? = null

    init {
        observeTodayData()
    }

    fun retry() {
        _uiState.value = TodayUiState.Loading
        observeTodayData()
    }

    private fun observeTodayData() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            runCatching {
                taskListRepository.ensureDefaultListsSeeded()
            }

            val now = clockMillisProvider()
            val todayIso = CalmDateUtils.todayIso(now)
            val formattedDate = CalmDateUtils.formatFullDateHeader(todayIso)
            val greeting = CalmDateUtils.greetingPeriod(now)

            combine(
                taskRepository.observeAllTasks(),
                taskListRepository.observeAllLists()
            ) { allTasks, lists ->
                val listsById = lists.associateBy { it.id }

                val todayScopeTasks = allTasks.filter { task ->
                    task.dueDate == todayIso ||
                        (!task.completed && task.dueDate != null && task.dueDate < todayIso)
                }
                val active = todayScopeTasks
                    .filter { !it.completed }
                    .sortedWith(
                        compareBy<Task> { it.dueDate ?: "9999-99-99" }
                            .thenBy { it.dueTime == null }
                            .thenBy { it.dueTime ?: "99:99" }
                            .thenByDescending { it.priority.sortWeight }
                    )
                val completed = todayScopeTasks.filter { it.completed }

                val explicitInProgress = allTasks
                    .filter { !it.completed && it.status == TaskStatus.IN_PROGRESS }
                    .sortedWith(compareByDescending<Task> { it.priority.sortWeight }.thenByDescending { it.updatedAt })
                val carouselTasks = if (explicitInProgress.isNotEmpty()) {
                    explicitInProgress
                } else {
                    active.take(6)
                }

                val overdue = allTasks.filter { !it.completed && CalmDateUtils.isOverdue(it.dueDate, todayIso) }
                val timedToday = active
                    .filter { it.dueDate == todayIso && !it.dueTime.isNullOrBlank() }
                    .sortedBy { it.dueTime }

                val tasksByList = allTasks.groupBy { it.listId }
                val groupSummaries = lists.map { list ->
                    val listTasks = tasksByList[list.id].orEmpty()
                    HomeGroupSummary(
                        list = list,
                        totalTasks = listTasks.size,
                        completedTasks = listTasks.count { it.completed }
                    )
                }

                TodayUiState.Ready(
                    todayIso = todayIso,
                    formattedDate = formattedDate,
                    greetingPeriod = greeting,
                    activeTasks = active,
                    completedTasks = completed,
                    inProgressTasks = carouselTasks,
                    hasExplicitInProgress = explicitInProgress.isNotEmpty(),
                    overdueTasks = overdue,
                    timedTodayTasks = timedToday,
                    groupSummaries = groupSummaries,
                    lists = lists,
                    listsById = listsById,
                    listNamesById = lists.associate { it.id to it.name }
                )
            }
                .catch {
                    _uiState.value = TodayUiState.Error("Unable to load tasks")
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    fun saveTask(result: TaskEditorResult, existingTask: Task?) {
        viewModelScope.launch {
            runCatching {
                val now = clockMillisProvider()
                val todayIso = CalmDateUtils.todayIso(now)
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
                        updatedAt = now,
                        status = TaskStatus.TODO
                    )
                }

                taskRepository.upsertTask(taskToSave)

                if (existingTask != null) {
                    _effects.send(TodayUiEffect.TaskUpdated)
                } else {
                    when {
                        taskToSave.dueDate == null -> _effects.send(TodayUiEffect.TaskCreatedNoDate)
                        taskToSave.dueDate != todayIso && !CalmDateUtils.isOverdue(taskToSave.dueDate, todayIso) -> {
                            _effects.send(
                                TodayUiEffect.TaskCreatedOtherDate(
                                    CalmDateUtils.formatRelativeDate(taskToSave.dueDate, todayIso)
                                )
                            )
                        }
                        else -> _effects.send(TodayUiEffect.TaskCreated)
                    }
                }
            }.onFailure {
                _effects.send(TodayUiEffect.ActionError)
            }
        }
    }

    fun toggleTaskCompletion(task: Task, completed: Boolean) {
        viewModelScope.launch {
            runCatching {
                val previousState = _uiState.value as? TodayUiState.Ready
                val nextStatus = if (completed) TaskStatus.DONE else TaskStatus.TODO
                taskRepository.setTaskStatus(
                    taskId = task.id,
                    status = nextStatus,
                    timestamp = clockMillisProvider()
                )
                if (completed && previousState != null && previousState.activeTasks.size == 1 && previousState.activeTasks.first().id == task.id) {
                    _effects.send(TodayUiEffect.AllTodayCompleted)
                } else {
                    _effects.send(
                        if (completed) TodayUiEffect.TaskCompleted else TodayUiEffect.TaskReopened
                    )
                }
            }.onFailure {
                _effects.send(TodayUiEffect.ActionError)
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            runCatching {
                recentlyDeletedTask = task
                taskRepository.deleteTask(task.id)
                _effects.send(TodayUiEffect.TaskDeleted(task.title))
            }.onFailure {
                _effects.send(TodayUiEffect.ActionError)
            }
        }
    }

    fun undoDelete() {
        val taskToRestore = recentlyDeletedTask ?: return
        recentlyDeletedTask = null
        viewModelScope.launch {
            runCatching {
                taskRepository.upsertTask(taskToRestore)
                _effects.send(TodayUiEffect.TaskRestored)
            }.onFailure {
                _effects.send(TodayUiEffect.ActionError)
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
                require(modelClass.isAssignableFrom(TodayViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return TodayViewModel(taskRepository, taskListRepository) as T
            }
        }
    }
}
