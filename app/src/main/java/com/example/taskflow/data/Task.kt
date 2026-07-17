package com.example.taskflow.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

enum class Priority(val label: String) {
    HIGH("High"), MEDIUM("Medium"), LOW("Low")
}

enum class TaskStatus(val label: String) {
    PENDING("Pending"), IN_PROGRESS("In Progress"), COMPLETED("Completed")
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String = "",
    val category: String,
    val priority: Priority,
    val dueDate: Long,
    val status: TaskStatus
)

// Tells Room how to store the enums (as their names) and read them back
class Converters {
    @TypeConverter
    fun fromPriority(p: Priority): String = p.name
    @TypeConverter
    fun toPriority(s: String): Priority = Priority.valueOf(s)

    @TypeConverter
    fun fromStatus(s: TaskStatus): String = s.name
    @TypeConverter
    fun toStatus(s: String): TaskStatus = TaskStatus.valueOf(s)
}

fun formatDueDate(millis: Long): String {
    val fmt = java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault())
    return fmt.format(millis)
}