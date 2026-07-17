package com.example.taskflow.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.taskflow.data.Task
import com.example.taskflow.ui.TaskViewModel
import com.example.taskflow.ui.navigation.BottomNavBar
import com.example.taskflow.ui.navigation.Routes

private enum class Overlay { NONE, EDITOR, SETTINGS, THEME, EDIT_PROFILE, CATEGORY_TASKS }

@Composable
fun MainScreen(
    viewModel: TaskViewModel,
    userName: String,
    userEmail: String,
    onSaveProfile: (name: String, email: String) -> Unit,
    onLogout: () -> Unit
) {
    val tabNavController = rememberNavController()
    val tasks by viewModel.tasks.collectAsState()

    var overlay by remember { mutableStateOf(Overlay.NONE) }
    var editorTask by remember { mutableStateOf<Task?>(null) }
    var selectedCategory by remember { mutableStateOf("") }

    Scaffold(
        bottomBar = { BottomNavBar(tabNavController) }
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    tasks = tasks,
                    userName = userName.substringBefore(" "),
                    onViewAllClick = { tabNavController.navigate(Routes.TASKS) }
                )
            }
            composable(Routes.TASKS) {
                TasksScreen(
                    tasks = tasks,
                    onToggleComplete = { viewModel.toggleComplete(it) },
                    onTaskClick = { task ->
                        editorTask = task
                        overlay = Overlay.EDITOR
                    },
                    onAddClick = {
                        editorTask = null
                        overlay = Overlay.EDITOR
                    },
                    onDelete = { viewModel.delete(it) }
                )
            }
            composable(Routes.CATEGORIES) {
                CategoriesScreen(
                    tasks = tasks,
                    onCategoryClick = { category ->
                        selectedCategory = category
                        overlay = Overlay.CATEGORY_TASKS
                    }
                )
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    tasks = tasks,
                    userName = userName,
                    email = userEmail,
                    onLogout = onLogout,
                    onSettingsClick = { overlay = Overlay.SETTINGS },
                    onEditClick = { overlay = Overlay.EDIT_PROFILE }
                )
            }
        }
    }

    when (overlay) {
        Overlay.EDITOR -> AddEditTaskScreen(
            existing = editorTask,
            onSave = { task ->
                viewModel.addOrUpdate(task)
                overlay = Overlay.NONE
            },
            onBack = { overlay = Overlay.NONE }
        )
        Overlay.SETTINGS -> SettingsScreen(
            onBack = { overlay = Overlay.NONE },
            onThemeClick = { overlay = Overlay.THEME }
        )
        Overlay.THEME -> ThemeScreen(
            onBack = { overlay = Overlay.SETTINGS }
        )
        Overlay.EDIT_PROFILE -> EditProfileScreen(
            currentName = userName,
            currentEmail = userEmail,
            onSave = { name, email ->
                onSaveProfile(name, email)
                overlay = Overlay.NONE
            },
            onBack = { overlay = Overlay.NONE }
        )
        Overlay.CATEGORY_TASKS -> CategoryTasksScreen(
            category = selectedCategory,
            tasks = tasks,
            onToggleComplete = { viewModel.toggleComplete(it) },
            onTaskClick = { task ->
                editorTask = task
                overlay = Overlay.EDITOR
            },
            onBack = { overlay = Overlay.NONE }
        )
        Overlay.NONE -> {}
    }
}