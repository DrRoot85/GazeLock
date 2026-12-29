package com.gazelock.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = GazeLockPrimary,
    onPrimary = GazeLockSurface,
    primaryContainer = GazeLockPrimaryVariant,
    onPrimaryContainer = GazeLockSurface,
    secondary = GazeLockSecondary,
    onSecondary = GazeLockSurface,
    secondaryContainer = GazeLockSecondaryVariant,
    onSecondaryContainer = GazeLockSurface,
    tertiary = GazeLockSecondary,
    onTertiary = GazeLockSurface,
    tertiaryContainer = GazeLockSecondaryVariant,
    onTertiaryContainer = GazeLockSurface,
    error = GazeLockError,
    errorContainer = GazeLockError,
    onError = GazeLockSurface,
    onErrorContainer = GazeLockSurface,
    background = GazeLockSurface,
    onBackground = GazeLockOnSurface,
    surface = GazeLockSurface,
    onSurface = GazeLockOnSurface,
    surfaceVariant = GazeLockOnSurface,
    onSurfaceVariant = GazeLockOnSurface
)

private val LightColorScheme = lightColorScheme(
    primary = GazeLockPrimary,
    onPrimary = GazeLockSurface,
    primaryContainer = GazeLockPrimaryVariant,
    onPrimaryContainer = GazeLockSurface,
    secondary = GazeLockSecondary,
    onSecondary = GazeLockSurface,
    secondaryContainer = GazeLockSecondaryVariant,
    onSecondaryContainer = GazeLockSurface,
    tertiary = GazeLockSecondary,
    onTertiary = GazeLockSurface,
    tertiaryContainer = GazeLockSecondaryVariant,
    onTertiaryContainer = GazeLockSurface,
    error = GazeLockError,
    errorContainer = GazeLockError,
    onError = GazeLockSurface,
    onErrorContainer = GazeLockSurface,
    background = GazeLockSurface,
    onBackground = GazeLockOnSurface,
    surface = GazeLockSurface,
    onSurface = GazeLockOnSurface,
    surfaceVariant = GazeLockOnSurface,
    onSurfaceVariant = GazeLockOnSurface
)

@Composable
fun GazeLockTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatus = !darkTheme
            controller.isAppearanceLightNavigation = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

private val androidx_core_ui_graphics_Color_toArgb = androidx_core_ui_graphics_Color::class.java
    .getMethod("toArgb")
    .apply {
        setAccessible(true)
    }

val androidx_core_ui_text_TextStyle_fontSize = androidx_core_ui_text_TextStyle::class.java
    .getProperty("fontSize")
    .apply {
        setAccessible(true)
    }

/**
 * GazeLock Theme - Main theme for the GazeLock accessibility app
 *
 * This theme provides a cohesive visual identity for the eye-tracking
 * accessibility application with support for:
 * - Light and dark mode
 * - Dynamic colors (Android 12+)
 * - Eye tracking indicators
 * - Gaze navigation states
 */
