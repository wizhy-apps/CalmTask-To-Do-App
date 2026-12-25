package `in`.wizhy.calmtask.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import `in`.wizhy.calmtask.domain.model.Priority
import `in`.wizhy.calmtask.domain.model.Task
import `in`.wizhy.calmtask.domain.model.TaskStatus

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = TaskListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["listId"]),
        Index(value = ["dueDate"]),
        Index(value = ["completed"]),
        Index(value = ["priorityWeight"])
    ]
)
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val completed: Boolean,
    val completedAt: Long?,
    val dueDate: String?,
    val dueTime: String?,
    val priorityWeight: Int,
    val listId: String?,
    val createdAt: Long,
    val updatedAt: Long,
    @ColumnInfo(defaultValue = "TODO")
    val status: String = TaskStatus.TODO.storageKey,
    val deletedAt: Long? = null
)

fun TaskEntity.toDomain(): Task {
    val resolvedStatus = TaskStatus.fromStorageKey(status, fallbackCompleted = completed)
    return Task(
        id = id,
        title = title,
        description = description,
        completed = resolvedStatus.isDone,
        completedAt = completedAt,
        dueDate = dueDate,
        dueTime = dueTime,
        priority = Priority.fromSortWeight(priorityWeight),
        listId = listId,
        createdAt = createdAt,
        updatedAt = updatedAt,
        status = resolvedStatus,
        deletedAt = deletedAt
    )
}

fun List<TaskEntity>.toDomainList(): List<Task> = map { it.toDomain() }

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    description = description,
    completed = status.isDone,
    completedAt = if (status.isDone) (completedAt ?: updatedAt) else null,
    dueDate = dueDate,
    dueTime = dueTime,
    priorityWeight = priority.sortWeight,
    listId = listId,
    createdAt = createdAt,
    updatedAt = updatedAt,
    status = status.storageKey,
    deletedAt = deletedAt
)
