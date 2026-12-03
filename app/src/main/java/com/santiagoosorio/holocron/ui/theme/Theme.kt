package com.santiagoosorio.holocron.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val StarWarsColorScheme = darkColorScheme(
    primary = StarWarsYellow,
    onPrimary = DarkBackground,
    primaryContainer = DarkCard,
    onPrimaryContainer = StarWarsYellow,
    secondary = StarWarsYellowDark,
    onSecondary = DarkBackground,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = TextSecondary,
    error = StarWarsRed,
    onError = DarkBackground
)

@Composable
fun HolocronTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StarWarsColorScheme,
        typography = Typography,
        content = content
    )
}
