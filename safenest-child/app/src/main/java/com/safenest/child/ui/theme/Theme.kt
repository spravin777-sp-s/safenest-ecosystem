package com.safenest.child.ui.theme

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

val ChildDarkColorScheme = darkColorScheme(
    primary = ChildDarkPrimary,
    onPrimary = Color.White,
    primaryContainer = ChildDarkPrimary.copy(alpha = 0.3f),
    onPrimaryContainer = Color.White,
    secondary = ChildDarkSecondary,
    onSecondary = Color.Black,
    tertiary = ChildDarkAccent,
    onTertiary = Color.Black,
    background = ChildDarkBackground,
    onBackground = Color(0xFFE1E2E8),
    surface = ChildDarkSurface,
    onSurface = Color(0xFFE1E2E8),
    surfaceVariant = Color(0xFF282E39),
    onSurfaceVariant = Color(0xFFC4C6CF),
    outline = Color(0xFF3E4756),
    error = Color(0xFFEF4444),
    onError = Color.White
)

val ChildLightColorScheme = lightColorScheme(
    primary = ChildLightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = ChildLightPrimary,
    secondary = ChildLightSecondary,
    onSecondary = Color.White,
    background = ChildLightBackground,
    onBackground = Color(0xFF0F172A),
    surface = ChildLightSurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF64748B),
    outline = Color(0xFFCBD5E1),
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
        darkTheme -> ChildDarkColorScheme
        else -> ChildLightColorScheme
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

