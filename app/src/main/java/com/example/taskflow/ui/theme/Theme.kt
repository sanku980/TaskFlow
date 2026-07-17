package com.example.taskflow.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private fun darkColors(accent: Color) = darkColorScheme(
    primary           = accent,
    onPrimary         = Color.White,
    background        = DarkBackground,
    onBackground      = TextPrimary,
    surface           = DarkSurface,
    onSurface         = TextPrimary,
    surfaceVariant    = DarkSurfaceVariant,
    onSurfaceVariant  = TextSecondary,
    error             = RedHigh,
)

private fun lightColors(accent: Color) = lightColorScheme(
    primary           = accent,
    onPrimary         = Color.White,
    background        = LightBackground,
    onBackground      = Color(0xFF0A0A0A),
    surface           = LightSurface,
    onSurface         = Color(0xFF0A0A0A),
    surfaceVariant    = Color(0xFFF1F5F9),
    onSurfaceVariant  = TextMuted,
    error             = RedHigh,
)

@Composable
fun TaskFlowTheme(
    darkTheme: Boolean,
    accentColor: Long = 0xFF22C55E,
    content: @Composable () -> Unit
) {
    val accent = Color(accentColor)
    val colors = if (darkTheme) darkColors(accent) else lightColors(accent)
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colors.background.toArgb()
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}