package `in`.wizhy.calmtask.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import `in`.wizhy.calmtask.data.local.dao.TaskDao
import `in`.wizhy.calmtask.data.local.dao.TaskListDao
import `in`.wizhy.calmtask.data.local.entity.TaskEntity
import `in`.wizhy.calmtask.data.local.entity.TaskListEntity

@Database(
    entities = [TaskEntity::class, TaskListEntity::class],
    version = 2,
    exportSchema = false
)
abstract class CalmTaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun taskListDao(): TaskListDao

    companion object {
        const val DATABASE_NAME = "calmtask.db"

        /**
         * Additive, zero-data-loss migration from schema v1 -> v2:
         * - Adds `tasks.status` (TODO / IN_PROGRESS / DONE), backfilling completed tasks to DONE.
         * - Adds optional project metadata columns (`description`, `startDate`, `endDate`, `logoPath`) to `task_lists`.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN status TEXT NOT NULL DEFAULT 'TODO'")
                db.execSQL("UPDATE tasks SET status = 'DONE' WHERE completed = 1")
                db.execSQL("ALTER TABLE task_lists ADD COLUMN description TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE task_lists ADD COLUMN startDate TEXT")
                db.execSQL("ALTER TABLE task_lists ADD COLUMN endDate TEXT")
                db.execSQL("ALTER TABLE task_lists ADD COLUMN logoPath TEXT")
            }
        }

        fun create(context: Context): CalmTaskDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                CalmTaskDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
