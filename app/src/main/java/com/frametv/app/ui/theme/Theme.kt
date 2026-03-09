package com.frametv.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FrameTVColorScheme = darkColorScheme(
    primary = Color(0xFF5D4E37),
    onPrimary = Color(0xFFFAF8F5),
    primaryContainer = Color(0xFF3E3226),
    secondary = Color(0xFFA69882),
    onSecondary = Color(0xFF1A1A1A),
    background = Color(0xFF0A0A0A),
    onBackground = Color(0xFFF5F0EB),
    surface = Color(0xFF1C1C1E),
    onSurface = Color(0xFFE8E6E3),
    surfaceVariant = Color(0xFF2C2C2E),
    onSurfaceVariant = Color(0xFFD5D0CB)
)

@Composable
fun FrameTVTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FrameTVColorScheme,
        typography = FrameTVTypography,
        content = content
    )
}
