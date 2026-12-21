package `in`.wizhy.calmtask.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import `in`.wizhy.calmtask.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query(
        """
        SELECT * FROM tasks
        WHERE deletedAt IS NULL
          AND (dueDate = :todayIso
               OR (dueDate IS NOT NULL AND dueDate < :todayIso AND completed = 0))
        ORDER BY completed ASC,
                 dueDate ASC,
                 CASE WHEN dueTime IS NULL THEN 1 ELSE 0 END ASC,
                 dueTime ASC,
                 priorityWeight DESC,
                 createdAt DESC
        """
    )
    fun observeTodayTasks(todayIso: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE deletedAt IS NOT NULL ORDER BY deletedAt DESC")
    fun observeTrashedTasks(): Flow<List<TaskEntity>>

    @Query("SELECT COUNT(*) FROM tasks WHERE deletedAt IS NOT NULL")
    fun observeTrashCount(): Flow<Int>

    @Query(
        """
        SELECT * FROM tasks
        WHERE deletedAt IS NULL AND listId = :listId
        ORDER BY completed ASC,
                 CASE WHEN dueDate IS NULL THEN 1 ELSE 0 END ASC,
                 dueDate ASC,
                 priorityWeight DESC,
                 createdAt DESC
        """
    )
    fun observeTasksByList(listId: String): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE deletedAt IS NULL AND listId IS NULL
        ORDER BY completed ASC,
                 CASE WHEN dueDate IS NULL THEN 1 ELSE 0 END ASC,
                 dueDate ASC,
                 priorityWeight DESC,
                 createdAt DESC
        """
    )
    fun observeUnassignedTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    fun observeTaskById(taskId: String): Flow<TaskEntity?>

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: String): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: TaskEntity)

    @Query(
        """
        UPDATE tasks
        SET completed = :completed,
            status = :status,
            completedAt = :completedAt,
            updatedAt = :updatedAt
        WHERE id = :taskId
        """
    )
    suspend fun updateTaskStatus(
        taskId: String,
        status: String,
        completed: Boolean,
        completedAt: Long?,
        updatedAt: Long
    )

    @Query(
        """
        UPDATE tasks
        SET completed = :completed,
            status = CASE WHEN :completed = 1 THEN 'DONE' ELSE 'TODO' END,
            completedAt = :completedAt,
            updatedAt = :updatedAt
        WHERE id = :taskId
        """
    )
    suspend fun setTaskCompleted(
        taskId: String,
        completed: Boolean,
        completedAt: Long?,
        updatedAt: Long
    )

    @Query(
        """
        UPDATE tasks
        SET listId = :listId,
            updatedAt = :updatedAt
        WHERE id = :taskId
        """
    )
    suspend fun updateTaskList(
        taskId: String,
        listId: String?,
        updatedAt: Long
    )

    @Query("UPDATE tasks SET deletedAt = :deletedAt, updatedAt = :deletedAt WHERE id = :taskId")
    suspend fun moveToTrash(taskId: String, deletedAt: Long)

    @Query("UPDATE tasks SET deletedAt = NULL, updatedAt = :restoredAt WHERE id = :taskId")
    suspend fun restoreFromTrash(taskId: String, restoredAt: Long)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: String)

    @Query("DELETE FROM tasks WHERE deletedAt IS NOT NULL")
    suspend fun emptyTrash()

    @Query("DELETE FROM tasks WHERE deletedAt IS NOT NULL AND deletedAt < :cutoffEpochMillis")
    suspend fun purgeExpiredTrash(cutoffEpochMillis: Long)
}
