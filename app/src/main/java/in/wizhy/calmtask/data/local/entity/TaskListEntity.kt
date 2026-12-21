package `in`.wizhy.calmtask.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import `in`.wizhy.calmtask.domain.model.TaskList

@Entity(
    tableName = "task_lists",
    indices = [Index(value = ["sortOrder"])]
)
data class TaskListEntity(
    @PrimaryKey val id: String,
    val name: String,
    val iconKey: String,
    val accentKey: String,
    val sortOrder: Int,
    val createdAt: Long,
    val updatedAt: Long,
    @ColumnInfo(defaultValue = "")
    val description: String = "",
    val startDate: String? = null,
    val endDate: String? = null,
    val logoPath: String? = null
)

fun TaskListEntity.toDomain(): TaskList = TaskList(
    id = id,
    name = name,
    iconKey = iconKey,
    accentKey = accentKey,
    sortOrder = sortOrder,
    createdAt = createdAt,
    updatedAt = updatedAt,
    description = description,
    startDate = startDate,
    endDate = endDate,
    logoPath = logoPath
)

fun TaskList.toEntity(): TaskListEntity = TaskListEntity(
    id = id,
    name = name,
    iconKey = iconKey,
    accentKey = accentKey,
    sortOrder = sortOrder,
    createdAt = createdAt,
    updatedAt = updatedAt,
    description = description,
    startDate = startDate,
    endDate = endDate,
    logoPath = logoPath
)
