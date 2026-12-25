package `in`.wizhy.calmtask.data.repository

import `in`.wizhy.calmtask.data.local.dao.TaskDao
import `in`.wizhy.calmtask.data.local.dao.TaskListDao
import `in`.wizhy.calmtask.data.local.entity.toDomain
import `in`.wizhy.calmtask.data.local.entity.toDomainList
import `in`.wizhy.calmtask.data.local.entity.toEntity
import `in`.wizhy.calmtask.domain.model.Task
import `in`.wizhy.calmtask.domain.model.TaskStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Abstraction for Task persistence separating UI/ViewModel from Room details.
 * Deletions move tasks into a 21-day Trash bin (`deletedAt != null`).
 */
interface TaskRepository {
    fun observeTodayTasks(todayIso: String): Flow<List<Task>>
    fun observeAllTasks(): Flow<List<Task>>
    fun observeTrashedTasks(): Flow<List<Task>> = flowOf(emptyList())
    fun observeTrashCount(): Flow<Int> = flowOf(0)
    fun observeTasksByList(listId: String): Flow<List<Task>>
    fun observeUnassignedTasks(): Flow<List<Task>>
    fun observeTaskById(taskId: String): Flow<Task?>
    suspend fun upsertTask(task: Task)
    suspend fun setTaskCompleted(taskId: String, completed: Boolean, timestamp: Long = System.currentTimeMillis())
    suspend fun setTaskStatus(taskId: String, status: TaskStatus, timestamp: Long = System.currentTimeMillis()) {
        setTaskCompleted(taskId, status.isDone, timestamp)
    }
    suspend fun moveTaskToList(taskId: String, listId: String?, timestamp: Long = System.currentTimeMillis())
    suspend fun deleteTask(taskId: String, timestamp: Long = System.currentTimeMillis())
    suspend fun restoreFromTrash(taskId: String, timestamp: Long = System.currentTimeMillis())
    suspend fun deleteTaskPermanently(taskId: String) = deleteTask(taskId)
    suspend fun emptyTrash()
    suspend fun purgeExpiredTrash(nowMillis: Long = System.currentTimeMillis())

    companion object {
        const val TRASH_RETENTION_DAYS: Int = 21
        const val TRASH_RETENTION_MILLIS: Long = TRASH_RETENTION_DAYS * 24L * 60L * 60L * 1000L
    }
}

class RoomTaskRepository(
    private val taskDao: TaskDao,
    private val taskListDao: TaskListDao? = null
) : TaskRepository {

    private suspend fun resolveValidListId(listId: String?): String? {
        if (listId == null) return null
        val listDao = taskListDao ?: return listId
        return if (listDao.existsById(listId)) listId else null
    }

    override fun observeTodayTasks(todayIso: String): Flow<List<Task>> =
        taskDao.observeTodayTasks(todayIso).map { entities ->
            entities.toDomainList()
        }

    override fun observeAllTasks(): Flow<List<Task>> =
        taskDao.observeAllTasks().map { entities ->
            entities.toDomainList()
        }

    override fun observeTrashedTasks(): Flow<List<Task>> =
        taskDao.observeTrashedTasks().map { entities ->
            entities.toDomainList()
        }

    override fun observeTrashCount(): Flow<Int> =
        taskDao.observeTrashCount()

    override fun observeTasksByList(listId: String): Flow<List<Task>> =
        taskDao.observeTasksByList(listId).map { entities ->
            entities.toDomainList()
        }

    override fun observeUnassignedTasks(): Flow<List<Task>> =
        taskDao.observeUnassignedTasks().map { entities ->
            entities.toDomainList()
        }

    override fun observeTaskById(taskId: String): Flow<Task?> =
        taskDao.observeTaskById(taskId).map { it?.toDomain() }

    override suspend fun upsertTask(task: Task) {
        val validListId = resolveValidListId(task.listId)
        val sanitizedTask = task.copy(listId = validListId, deletedAt = null)
        taskDao.upsertTask(sanitizedTask.toEntity())
    }

    override suspend fun setTaskCompleted(
        taskId: String,
        completed: Boolean,
        timestamp: Long
    ) {
        taskDao.setTaskCompleted(
            taskId = taskId,
            completed = completed,
            completedAt = if (completed) timestamp else null,
            updatedAt = timestamp
        )
    }

    override suspend fun setTaskStatus(
        taskId: String,
        status: TaskStatus,
        timestamp: Long
    ) {
        taskDao.updateTaskStatus(
            taskId = taskId,
            status = status.storageKey,
            completed = status.isDone,
            completedAt = if (status.isDone) timestamp else null,
            updatedAt = timestamp
        )
    }

    override suspend fun moveTaskToList(
        taskId: String,
        listId: String?,
        timestamp: Long
    ) {
        val validListId = resolveValidListId(listId)
        taskDao.updateTaskList(
            taskId = taskId,
            listId = validListId,
            updatedAt = timestamp
        )
    }

    override suspend fun deleteTask(taskId: String, timestamp: Long) {
        taskDao.moveToTrash(taskId, timestamp)
    }

    override suspend fun restoreFromTrash(taskId: String, timestamp: Long) {
        taskDao.restoreFromTrash(taskId, timestamp)
    }

    override suspend fun deleteTaskPermanently(taskId: String) {
        taskDao.deleteTaskById(taskId)
    }

    override suspend fun emptyTrash() {
        taskDao.emptyTrash()
    }

    override suspend fun purgeExpiredTrash(nowMillis: Long) {
        val cutoff = nowMillis - TaskRepository.TRASH_RETENTION_MILLIS
        taskDao.purgeExpiredTrash(cutoff)
    }
}
