package `in`.wizhy.calmtask.domain.model

/**
 * Three-state task workflow status matching the CalmTask redesign.
 * Always kept synchronized with [Task.completed] (`completed == (status == DONE)`).
 */
enum class TaskStatus(val storageKey: String) {
    TODO("TODO"),
    IN_PROGRESS("IN_PROGRESS"),
    DONE("DONE");

    val isDone: Boolean get() = this == DONE

    /** Cycles cleanly: To-do -> In Progress -> Done -> To-do. */
    fun nextStatus(): TaskStatus = when (this) {
        TODO -> IN_PROGRESS
        IN_PROGRESS -> DONE
        DONE -> TODO
    }

    companion object {
        fun fromStorageKey(value: String?, fallbackCompleted: Boolean = false): TaskStatus {
            val matched = entries.firstOrNull { it.storageKey.equals(value, ignoreCase = true) }
            return matched ?: if (fallbackCompleted) DONE else TODO
        }
    }
}
