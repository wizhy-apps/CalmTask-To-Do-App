package `in`.wizhy.calmtask.ui.screens.lists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calmtask.data.repository.TaskListRepository
import `in`.wizhy.calmtask.data.repository.TaskRepository
import `in`.wizhy.calmtask.domain.model.Task
import `in`.wizhy.calmtask.domain.model.TaskList
import `in`.wizhy.calmtask.domain.util.CalmDateUtils
import `in`.wizhy.calmtask.domain.util.ProjectLogoStorage
import `in`.wizhy.calmtask.ui.navigation.CalmTaskRoutes
import `in`.wizhy.calmtask.ui.screens.taskeditor.TaskEditorResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface ListDetailUiState {
    data object Loading : ListDetailUiState

    data class Ready(
        val todayIso: String,
        val isUnassigned: Boolean,
        val list: TaskList?,
        val activeTasks: List<Task>,
        val completedTasks: List<Task>,
        val allLists: List<TaskList>
    ) : ListDetailUiState {
        val totalCount: Int get() = activeTasks.size + completedTasks.size
        val completedCount: Int get() = completedTasks.size
        val progress: Float
            get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount.toFloat()
        val isEmpty: Boolean get() = totalCount == 0
    }

    data class Error(val message: String) : ListDetailUiState
}

sealed interface ListDetailUiEffect {
    data object TaskCreated : ListDetailUiEffect
    data object TaskUpdated : ListDetailUiEffect
    data object TaskCompleted : ListDetailUiEffect
    data object TaskReopened : ListDetailUiEffect
    data class TaskDeleted(val taskTitle: String) : ListDetailUiEffect
    data object TaskRestored : ListDetailUiEffect
    data class TaskMoved(val targetListName: String?) : ListDetailUiEffect
    data object ListUpdated : ListDetailUiEffect
    data object ActionError : ListDetailUiEffect
}

class ListDetailViewModel(
    private val listId: String,
    private val taskRepository: TaskRepository,
    private val taskListRepository: TaskListRepository,
    private val clockMillisProvider: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    val isUnassigned: Boolean = listId == CalmTaskRoutes.UNASSIGNED_LIST_ID

    private val _uiState = MutableStateFlow<ListDetailUiState>(ListDetailUiState.Loading)
    val uiState: StateFlow<ListDetailUiState> = _uiState.asStateFlow()

    private val _effects = Channel<ListDetailUiEffect>(Channel.BUFFERED)
    val effects: Flow<ListDetailUiEffect> = _effects.receiveAsFlow()

    private var recentlyDeletedTask: Task? = null
    private var observeJob: Job? = null

    init {
        observeListDetail()
    }

    fun retry() {
        _uiState.value = ListDetailUiState.Loading
        observeListDetail()
    }

    private fun observeListDetail() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            runCatching {
                taskListRepository.ensureDefaultListsSeeded()
            }

            val todayIso = CalmDateUtils.todayIso(clockMillisProvider())
            val listFlow: Flow<TaskList?> = if (isUnassigned) {
                flowOf(null)
            } else {
                taskListRepository.observeListById(listId)
            }
            val tasksFlow: Flow<List<Task>> = if (isUnassigned) {
                taskRepository.observeUnassignedTasks()
            } else {
                taskRepository.observeTasksByList(listId)
            }

            combine(
                listFlow,
                tasksFlow,
                taskListRepository.observeAllLists()
            ) { list, tasks, allLists ->
                val active = tasks.filter { !it.completed }
                val completed = tasks.filter { it.completed }
                ListDetailUiState.Ready(
                    todayIso = todayIso,
                    isUnassigned = isUnassigned,
                    list = list,
                    activeTasks = active,
                    completedTasks = completed,
                    allLists = allLists
                )
            }
                .catch {
                    _uiState.value = ListDetailUiState.Error("Unable to load list tasks")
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
                    if (existingTask != null) ListDetailUiEffect.TaskUpdated else ListDetailUiEffect.TaskCreated
                )
            }.onFailure {
                _effects.send(ListDetailUiEffect.ActionError)
            }
        }
    }

    fun toggleTaskCompletion(task: Task, completed: Boolean) {
        viewModelScope.launch {
            runCatching {
                taskRepository.setTaskCompleted(
                    taskId = task.id,
                    completed = completed,
                    timestamp = clockMillisProvider()
                )
                _effects.send(
                    if (completed) ListDetailUiEffect.TaskCompleted else ListDetailUiEffect.TaskReopened
                )
            }.onFailure {
                _effects.send(ListDetailUiEffect.ActionError)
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
                if (next.isDone) {
                    _effects.send(ListDetailUiEffect.TaskCompleted)
                } else if (task.status.isDone) {
                    _effects.send(ListDetailUiEffect.TaskReopened)
                }
            }.onFailure {
                _effects.send(ListDetailUiEffect.ActionError)
            }
        }
    }

    fun moveTaskToList(task: Task, targetList: TaskList?) {
        viewModelScope.launch {
            runCatching {
                taskRepository.moveTaskToList(
                    taskId = task.id,
                    listId = targetList?.id,
                    timestamp = clockMillisProvider()
                )
                _effects.send(ListDetailUiEffect.TaskMoved(targetList?.name))
            }.onFailure {
                _effects.send(ListDetailUiEffect.ActionError)
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            runCatching {
                recentlyDeletedTask = task
                taskRepository.deleteTask(task.id)
                _effects.send(ListDetailUiEffect.TaskDeleted(task.title))
            }.onFailure {
                _effects.send(ListDetailUiEffect.ActionError)
            }
        }
    }

    fun undoDelete() {
        val taskToRestore = recentlyDeletedTask ?: return
        recentlyDeletedTask = null
        viewModelScope.launch {
            runCatching {
                taskRepository.upsertTask(taskToRestore)
                _effects.send(ListDetailUiEffect.TaskRestored)
            }.onFailure {
                _effects.send(ListDetailUiEffect.ActionError)
            }
        }
    }

    fun updateCurrentList(
        existing: TaskList,
        name: String,
        iconKey: String,
        accentKey: String,
        description: String = existing.description,
        startDate: String? = existing.startDate,
        endDate: String? = existing.endDate,
        logoPath: String? = existing.logoPath
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            runCatching {
                taskListRepository.updateList(
                    existing.copy(
                        name = trimmed,
                        iconKey = iconKey,
                        accentKey = accentKey,
                        description = description.trim(),
                        startDate = startDate,
                        endDate = endDate,
                        logoPath = logoPath,
                        updatedAt = clockMillisProvider()
                    )
                )
                if (!existing.logoPath.isNullOrBlank() && existing.logoPath != logoPath) {
                    ProjectLogoStorage.deleteLogo(existing.logoPath)
                }
                _effects.send(ListDetailUiEffect.ListUpdated)
            }.onFailure {
                _effects.send(ListDetailUiEffect.ActionError)
            }
        }
    }

    companion object {
        fun factory(
            listId: String,
            taskRepository: TaskRepository,
            taskListRepository: TaskListRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(ListDetailViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return ListDetailViewModel(listId, taskRepository, taskListRepository) as T
            }
        }
    }
}
