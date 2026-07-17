package com.example.taskflow.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.taskflow.data.Task
import com.example.taskflow.data.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class TaskViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = TaskRepository(app)

    // Convert the repository's Flow into a StateFlow the UI can collect
    val tasks: StateFlow<List<Task>> = repository.tasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addOrUpdate(task: Task) = repository.addOrUpdate(task)
    fun delete(task: Task) = repository.delete(task)
    fun toggleComplete(task: Task) = repository.toggleComplete(task)
    fun getById(id: Int): Task? = tasks.value.firstOrNull { it.id == id }
}