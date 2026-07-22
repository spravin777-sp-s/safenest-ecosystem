package com.safenest.parent.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val ParentDarkColorScheme = darkColorScheme(
    primary = ParentDarkPrimary,
    onPrimary = Color.White,
    primaryContainer = ParentDarkPrimaryVariant,
    onPrimaryContainer = Color.White,
    secondary = ParentDarkAccentTeal,
    onSecondary = Color.Black,
    tertiary = ParentDarkPurpleAI,
    onTertiary = Color.Black,
    background = ParentDarkBackground,
    onBackground = ParentDarkTextPrimary,
    surface = ParentDarkSurface,
    onSurface = ParentDarkTextPrimary,
    surfaceVariant = ParentDarkSurface2,
    onSurfaceVariant = ParentDarkTextSecondary,
    outline = ParentDarkBorder,
    outlineVariant = ParentDarkSurface3,
    error = Color(0xFFF85149),
    onError = Color.White
)

val ParentLightColorScheme = lightColorScheme(
    primary = ParentLightPrimary,
    onPrimary = Color.White,
    primaryContainer = ParentLightPrimaryContainer,
    onPrimaryContainer = ParentLightPrimary,
    secondary = ParentLightAccentTeal,
    onSecondary = Color.White,
    background = ParentLightBackground,
    onBackground = Color(0xFF0F172A),
    surface = ParentLightSurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF64748B),
    outline = Color(0xFFE2E8F0),
    error = Color(0xFFEF4444),
    onError = Color.White
)

@Composable
fun SafeNestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> ParentDarkColorScheme
        else -> ParentLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SafeNestTypography,
        shapes = SafeNestShapes,
        content = content
    )
}

