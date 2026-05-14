package com.mindmatrix.vidyavahini.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF2F6F4E),
    onPrimary = Color.White,
    secondary = Color(0xFF7A5C00),
    tertiary = Color(0xFF006875),
    background = Color(0xFFFAFBF7),
    surface = Color(0xFFFFFFFF),
    error = Color(0xFFBA1A1A)
)

private val DarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF8AD7AA),
    onPrimary = Color(0xFF00391F),
    secondary = Color(0xFFE8C46B),
    tertiary = Color(0xFF72D2E4),
    background = Color(0xFF11140F),
    surface = Color(0xFF191C17),
    error = Color(0xFFFFB4AB)
)

@Composable
fun VidyaVahiniTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
