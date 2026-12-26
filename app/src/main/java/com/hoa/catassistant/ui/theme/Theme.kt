package com.hoa.catassistant.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val HoaDarkColorScheme = darkColorScheme(
    primary = Color(0xFFF59E0B),
    onPrimary = Color(0xFF1A1100),
    primaryContainer = Color(0xFF3A2910),
    onPrimaryContainer = Color(0xFFFFDEAA),
    secondary = Color(0xFFD97706),
    background = Color(0xFF0F0F12),
    onBackground = Color(0xFFF5F3F0),
    surface = Color(0xFF18181D),
    onSurface = Color(0xFFF5F3F0),
    surfaceVariant = Color(0xFF212128),
    onSurfaceVariant = Color(0xFF9E9EA8)
)

@Composable
fun HoaCatAssistantTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HoaDarkColorScheme,
        content = content
    )
}
