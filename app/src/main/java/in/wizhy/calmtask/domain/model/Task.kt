package `in`.wizhy.calmtask.domain.model

import java.util.UUID

/**
 * Core CalmTask domain model for a user task.
 * Dates use ISO-8601 "YYYY-MM-DD" strings and times use 24-hour "HH:mm" strings for
 * timezone safety and API 24+ compatibility.
 *
 * [completed] and [status] stay synchronized (`completed == (status == TaskStatus.DONE)`).
 */
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val completed: Boolean = false,
    val completedAt: Long? = null,
    val dueDate: String? = null,
    val dueTime: String? = null,
    val priority: Priority = Priority.MEDIUM,
    val listId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
    val status: TaskStatus = if (completed) TaskStatus.DONE else TaskStatus.TODO,
    val deletedAt: Long? = null
)
