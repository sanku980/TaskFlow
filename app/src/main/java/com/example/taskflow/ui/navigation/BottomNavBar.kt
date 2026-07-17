package com.example.taskflow.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.taskflow.ui.theme.GreenPrimary

// Each tab in the bottom bar
sealed class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Dashboard : BottomTab(Routes.DASHBOARD, "Dashboard", Icons.Outlined.Home)
    data object Tasks      : BottomTab(Routes.TASKS, "Tasks", Icons.Outlined.CheckCircle)
    data object Categories : BottomTab(Routes.CATEGORIES, "Categories", Icons.Outlined.GridView)
    data object Profile    : BottomTab(Routes.PROFILE, "Profile", Icons.Outlined.Person)
}

private val tabs = listOf(
    BottomTab.Dashboard,
    BottomTab.Tasks,
    BottomTab.Categories,
    BottomTab.Profile
)

@Composable
fun BottomNavBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        tabs.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (currentRoute != tab.route) {
                        navController.navigate(tab.route) {
                            popUpTo(Routes.DASHBOARD) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(tab.icon, contentDescription = tab.label)
                },
                label = {
                    Text(tab.label, fontSize = 11.sp)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = GreenPrimary,
                    selectedTextColor = GreenPrimary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}