package com.example.taskflow.ui

import androidx.compose.runtime.compositionLocalOf

data class ThemeController(
    val isDark: Boolean,
    val toggleDark: (Boolean) -> Unit,
    val accentColor: Long,
    val setAccent: (Long) -> Unit
)

val LocalTheme = compositionLocalOf<ThemeController> {
    error("ThemeController not provided")
}