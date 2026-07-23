package com.safenest.child.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    AMOLED_BLACK
}

val AmoledDarkColorScheme = darkColorScheme(
    primary = ChildDarkPrimary,
    onPrimary = Color.White,
    primaryContainer = ChildDarkPrimary.copy(alpha = 0.3f),
    onPrimaryContainer = Color.White,
    secondary = ChildDarkSecondary,
    onSecondary = Color.Black,
    tertiary = ChildDarkAccent,
    onTertiary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF0A0A0A),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF141414),
    onSurfaceVariant = Color(0xFFB0B0B0),
    outline = Color(0xFF222222),
    outlineVariant = Color(0xFF1A1A1A),
    error = Color(0xFFEF4444),
    onError = Color.White
)

interface ThemeController {
    val currentThemeMode: ThemeMode
    fun setThemeMode(mode: ThemeMode)
}

val LocalThemeController = staticCompositionLocalOf<ThemeController> {
    object : ThemeController {
        override val currentThemeMode: ThemeMode = ThemeMode.SYSTEM
        override fun setThemeMode(mode: ThemeMode) {}
    }
}

/**
 * Material 3 Dynamic Dark / Light / AMOLED Theme Engine with edge-to-edge system bar inset sync.
 */
@Composable
fun SafeNestThemeEngine(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()

    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED_BLACK -> true
    }

    val colorScheme = when {
        themeMode == ThemeMode.AMOLED_BLACK -> AmoledDarkColorScheme
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> ChildDarkColorScheme
        else -> ChildLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SafeNestTypography,
        shapes = SafeNestShapes,
        content = content
    )
}
