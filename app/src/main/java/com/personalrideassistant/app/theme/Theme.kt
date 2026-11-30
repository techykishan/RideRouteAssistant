package com.personalrideassistant.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF0066CC),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE6F2FF),
    onPrimaryContainer = Color(0xFF001A4D),
    secondary = Color(0xFF0D6B4F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF9BF7E0),
    onSecondaryContainer = Color(0xFF002117),
    tertiary = Color(0xFF5D6B00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE9F200),
    onTertiaryContainer = Color(0xFF1C2200),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    outline = Color(0xFF79747E),
    background = Color(0xFFFFFBFE),
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFFFFFBFE),
    onSurface = Color(0xFF1C1B1F),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB8D9FF),
    onPrimary = Color(0xFF003399),
    primaryContainer = Color(0xFF0051B3),
    onPrimaryContainer = Color(0xFFE6F2FF),
    secondary = Color(0xFF80DAC1),
    onSecondary = Color(0xFF00382A),
    secondaryContainer = Color(0xFF05543B),
    onSecondaryContainer = Color(0xFF9BF7E0),
    tertiary = Color(0xFFCFE500),
    onTertiary = Color(0xFF353E00),
    tertiaryContainer = Color(0xFF455500),
    onTertiaryContainer = Color(0xFFE9F200),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF9E9DA1),
    background = Color(0xFF1C1B1F),
    onBackground = Color(0xFFE8E7EB),
    surface = Color(0xFF1C1B1F),
    onSurface = Color(0xFFE8E7EB),
)

@Composable
fun PersonalRideAssistantTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
