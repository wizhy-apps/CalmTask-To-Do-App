package `in`.wizhy.calmtask.ui.screens.trash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calmtask.data.repository.TaskListRepository
import `in`.wizhy.calmtask.data.repository.TaskRepository
import `in`.wizhy.calmtask.domain.model.Task
import `in`.wizhy.calmtask.domain.model.TaskList
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class TrashedTaskItem(
    val task: Task,
    val taskList: TaskList?,
    val daysRemaining: Int
)

sealed interface TrashUiState {
    data object Loading : TrashUiState
    data class Ready(val items: List<TrashedTaskItem>) : TrashUiState {
        val isEmpty: Boolean get() = items.isEmpty()
    }
    data class Error(val message: String) : TrashUiState
}

sealed interface TrashUiEffect {
    data object Restored : TrashUiEffect
    data object DeletedForever : TrashUiEffect
    data object Emptied : TrashUiEffect
    data object ActionError : TrashUiEffect
}

class TrashViewModel(
    private val taskRepository: TaskRepository,
    private val taskListRepository: TaskListRepository,
    private val clockMillisProvider: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val _uiState = MutableStateFlow<TrashUiState>(TrashUiState.Loading)
    val uiState: StateFlow<TrashUiState> = _uiState.asStateFlow()

    private val _effects = Channel<TrashUiEffect>(Channel.BUFFERED)
    val effects: Flow<TrashUiEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            runCatching { taskRepository.purgeExpiredTrash(clockMillisProvider()) }
            combine(
                taskRepository.observeTrashedTasks(),
                taskListRepository.observeAllLists()
            ) { trashedTasks, lists ->
                val now = clockMillisProvider()
                val listsById = lists.associateBy { it.id }
                val items = trashedTasks.map { task ->
                    val deletedAt = task.deletedAt ?: now
                    val elapsedMillis = (now - deletedAt).coerceAtLeast(0L)
                    val remainingMillis = (TaskRepository.TRASH_RETENTION_MILLIS - elapsedMillis).coerceAtLeast(0L)
                    val daysRemaining = ((remainingMillis + DAY_MILLIS - 1L) / DAY_MILLIS).toInt()
                        .coerceIn(0, TaskRepository.TRASH_RETENTION_DAYS)
                    TrashedTaskItem(
                        task = task,
                        taskList = task.listId?.let { listsById[it] },
                        daysRemaining = daysRemaining
                    )
                }
                TrashUiState.Ready(items)
            }
                .catch { _uiState.value = TrashUiState.Error("Unable to load trash") }
                .collect { _uiState.value = it }
        }
    }

    fun restore(task: Task) {
        viewModelScope.launch {
            runCatching {
                taskRepository.restoreFromTrash(task.id, clockMillisProvider())
                _effects.send(TrashUiEffect.Restored)
            }.onFailure {
                _effects.send(TrashUiEffect.ActionError)
            }
        }
    }

    fun deleteForever(task: Task) {
        viewModelScope.launch {
            runCatching {
                taskRepository.deleteTaskPermanently(task.id)
                _effects.send(TrashUiEffect.DeletedForever)
            }.onFailure {
                _effects.send(TrashUiEffect.ActionError)
            }
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            runCatching {
                taskRepository.emptyTrash()
                _effects.send(TrashUiEffect.Emptied)
            }.onFailure {
                _effects.send(TrashUiEffect.ActionError)
            }
        }
    }

    companion object {
        private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

        fun factory(
            taskRepository: TaskRepository,
            taskListRepository: TaskListRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(TrashViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return TrashViewModel(taskRepository, taskListRepository) as T
            }
        }
    }
}
