package com.example.taskflow.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.taskflow.data.SettingsStore
import com.example.taskflow.ui.TaskViewModel
import com.example.taskflow.ui.screens.LoginScreen
import com.example.taskflow.ui.screens.MainScreen
import com.example.taskflow.ui.screens.SignUpScreen
import com.example.taskflow.ui.screens.SplashScreen
import kotlinx.coroutines.launch

object Routes {
    const val SPLASH     = "splash"
    const val LOGIN      = "login"
    const val SIGNUP     = "signup"
    const val MAIN       = "main"
    const val DASHBOARD  = "dashboard"
    const val TASKS      = "tasks"
    const val CATEGORIES = "categories"
    const val PROFILE    = "profile"
    const val SETTINGS   = "settings"
    const val THEME      = "theme"
    const val ADD_TASK   = "add_task"
}

// Demo fallback account (always works)
private const val DEMO_EMAIL = "john.doe@gmail.com"
private const val DEMO_PASSWORD = "taskflow123"

private fun nameFromEmail(email: String): String {
    val localPart = email.substringBefore("@")
    return localPart
        .split(".", "_", "-")
        .filter { it.isNotBlank() }
        .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
        .ifBlank { "User" }
}

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    val taskViewModel: TaskViewModel = viewModel()
    val context = LocalContext.current
    val settings = remember { SettingsStore(context.applicationContext) }
    val scope = rememberCoroutineScope()

    val userName by settings.userName.collectAsStateWithLifecycle(initialValue = "John Doe")
    val userEmail by settings.userEmail.collectAsStateWithLifecycle(initialValue = "john.doe@example.com")
    val loggedIn by settings.isLoggedIn.collectAsStateWithLifecycle(initialValue = null as Boolean?)

    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(
                onTimeout = {
                    when (loggedIn) {
                        true -> navController.navigate(Routes.MAIN) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                        false -> navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                        null -> { }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onValidate = { email, password ->
                    // Check saved account first, then the demo account
                    val saved = settings.getSavedAccount()
                    val matchesSaved = saved != null &&
                            saved.first.equals(email, ignoreCase = true) &&
                            saved.second == password
                    val matchesDemo = email.equals(DEMO_EMAIL, ignoreCase = true) &&
                            password == DEMO_PASSWORD
                    matchesSaved || matchesDemo
                },
                onLoginSuccess = { email ->
                    scope.launch {
                        settings.setProfile(nameFromEmail(email), email)
                        settings.setLoggedIn(true)
                    }
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onSignUpClick = { navController.navigate(Routes.SIGNUP) }
            )
        }

        composable(Routes.SIGNUP) {
            SignUpScreen(
                onSignUpSuccess = { name, email, password ->
                    scope.launch {
                        settings.saveAccount(email, password)    // remember the account
                        settings.setProfile(name, email)
                        settings.setLoggedIn(true)
                    }
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onLoginClick = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MAIN) {
            MainScreen(
                viewModel = taskViewModel,
                userName = userName,
                userEmail = userEmail,
                onSaveProfile = { name, email ->
                    scope.launch { settings.setProfile(name, email) }
                },
                onLogout = {
                    scope.launch { settings.setLoggedIn(false) }
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.MAIN) { inclusive = true }
                    }
                }
            )
        }
    }
}