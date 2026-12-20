package `in`.wizhy.calmtask.di

import android.content.Context
import `in`.wizhy.calmtask.data.local.CalmTaskDatabase
import `in`.wizhy.calmtask.data.local.preferences.UserPreferencesStore
import `in`.wizhy.calmtask.data.repository.DataStoreSettingsRepository
import `in`.wizhy.calmtask.data.repository.RoomTaskListRepository
import `in`.wizhy.calmtask.data.repository.RoomTaskRepository
import `in`.wizhy.calmtask.data.repository.SettingsRepository
import `in`.wizhy.calmtask.data.repository.TaskListRepository
import `in`.wizhy.calmtask.data.repository.TaskRepository

/**
 * Lightweight manual dependency container providing constructor-injected repositories across CalmTask.
 */
interface CalmTaskAppContainer {
    val settingsRepository: SettingsRepository
    val taskRepository: TaskRepository
    val taskListRepository: TaskListRepository
}

class DefaultCalmTaskAppContainer(context: Context) : CalmTaskAppContainer {
    private val appContext = context.applicationContext

    private val database: CalmTaskDatabase by lazy {
        CalmTaskDatabase.create(appContext)
    }

    private val userPreferencesStore: UserPreferencesStore by lazy {
        UserPreferencesStore(appContext)
    }

    override val settingsRepository: SettingsRepository by lazy {
        DataStoreSettingsRepository(userPreferencesStore)
    }

    override val taskRepository: TaskRepository by lazy {
        RoomTaskRepository(database.taskDao(), database.taskListDao())
    }

    override val taskListRepository: TaskListRepository by lazy {
        RoomTaskListRepository(database.taskListDao())
    }
}
