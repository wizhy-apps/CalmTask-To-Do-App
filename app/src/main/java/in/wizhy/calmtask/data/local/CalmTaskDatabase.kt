package `in`.wizhy.calmtask.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import `in`.wizhy.calmtask.data.local.dao.TaskDao
import `in`.wizhy.calmtask.data.local.dao.TaskListDao
import `in`.wizhy.calmtask.data.local.entity.TaskEntity
import `in`.wizhy.calmtask.data.local.entity.TaskListEntity

@Database(
    entities = [TaskEntity::class, TaskListEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CalmTaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun taskListDao(): TaskListDao

    companion object {
        const val DATABASE_NAME = "calmtask.db"

        fun create(context: Context): CalmTaskDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                CalmTaskDatabase::class.java,
                DATABASE_NAME
            ).build()
    }
}
