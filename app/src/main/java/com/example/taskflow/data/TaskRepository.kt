package com.example.taskflow.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.Calendar

class TaskRepository(context: Context) {

    private val dao = TaskDatabase.get(context).taskDao()
    private val settings = SettingsStore(context.applicationContext)
    private val scope = CoroutineScope(Dispatchers.IO)

    val tasks: Flow<List<Task>> = dao.getAllTasks()

    init {
        scope.launch {
            // Only seed ONCE, ever — tracked by a flag, not by whether the DB is empty.
            // This way, deleting all tasks won't trigger re-seeding.
            val alreadySeeded = settings.hasSeeded.first()
            Log.d("TaskFlowDB", "App started. alreadySeeded=$alreadySeeded, count=${dao.count()}")
            if (!alreadySeeded) {
                Log.d("TaskFlowDB", "First launch — seeding 5 tasks")
                seedTasks().forEach { dao.insert(it) }
                settings.setSeeded(true)
            }
        }
    }

    fun addOrUpdate(task: Task) {
        scope.launch {
            if (task.id == 0) dao.insert(task) else dao.update(task)
        }
    }

    fun delete(task: Task) {
        scope.launch { dao.deleteById(task.id) }
    }

    fun toggleComplete(task: Task) {
        val newStatus =
            if (task.status == TaskStatus.COMPLETED) TaskStatus.PENDING else TaskStatus.COMPLETED
        addOrUpdate(task.copy(status = newStatus))
    }

    private fun date(year: Int, month: Int, day: Int): Long {
        val c = Calendar.getInstance()
        c.set(year, month - 1, day, 0, 0, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun seedTasks() = listOf(
        Task(0, "Project Presentation", "Prepare slides for the final project presentation.",
            "Work", Priority.HIGH, date(2024, 5, 25), TaskStatus.PENDING),
        Task(0, "Design New Landing Page", "",
            "Work", Priority.MEDIUM, date(2024, 5, 27), TaskStatus.IN_PROGRESS),
        Task(0, "Study for Exam", "",
            "Study", Priority.LOW, date(2024, 5, 30), TaskStatus.PENDING),
        Task(0, "Buy Groceries", "",
            "Personal", Priority.LOW, date(2024, 5, 24), TaskStatus.COMPLETED),
        Task(0, "Read a Book", "",
            "Personal", Priority.LOW, date(2024, 5, 28), TaskStatus.PENDING),
    )
}