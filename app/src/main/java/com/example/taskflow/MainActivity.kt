package com.example.taskflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskflow.data.SettingsStore
import com.example.taskflow.ui.LocalTheme
import com.example.taskflow.ui.ThemeController
import com.example.taskflow.ui.navigation.AppNavigation
import com.example.taskflow.ui.theme.TaskFlowTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings = remember { SettingsStore(applicationContext) }
            val scope = rememberCoroutineScope()

            // Read saved values from disk (fall back to defaults until loaded)
            val isDark by settings.isDark.collectAsStateWithLifecycle(initialValue = true)
            val accent by settings.accentColor.collectAsStateWithLifecycle(initialValue = 0xFF22C55E)

            val controller = ThemeController(
                isDark = isDark,
                toggleDark = { scope.launch { settings.setDark(it) } },     // save to disk
                accentColor = accent,
                setAccent = { scope.launch { settings.setAccent(it) } }     // save to disk
            )

            TaskFlowTheme(darkTheme = isDark, accentColor = accent) {
                CompositionLocalProvider(LocalTheme provides controller) {
                    AppNavigation()
                }
            }
        }
    }
}