package com.gibrsoz.kiddodose.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = TealPrimaryLight,
    onPrimary = OnTealLight,
    primaryContainer = TealPrimaryContainerLight,
    onPrimaryContainer = OnTealDark,
    secondary = AmberAccentLight,
    onSecondary = OnTealDark,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight
)

private val DarkColors = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = OnTealDark,
    primaryContainer = TealPrimaryContainerDark,
    onPrimaryContainer = OnTealDark,
    secondary = AmberAccentDark,
    onSecondary = OnTealDark,
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceContainer = SurfaceContainerDark
)

/** Applies the Material 3 theme for a stored `themeMode` of "system" | "light" | "dark". */
@Composable
fun KiddoDoseTheme(
    themeMode: String = "system",
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}