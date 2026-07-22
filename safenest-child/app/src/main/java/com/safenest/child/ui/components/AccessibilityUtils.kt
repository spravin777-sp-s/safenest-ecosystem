package com.safenest.child.ui.components

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Ensures minimum 48dp touch target size compliance per Material Accessibility guidelines in Child App.
 */
fun Modifier.minimumTouchTarget(
    minWidth: Dp = 48.dp,
    minHeight: Dp = 48.dp
): Modifier = this.defaultMinSize(minWidth = minWidth, minHeight = minHeight)

/**
 * Automated semantics helper adding clear content descriptions, roles, and accessibility action handlers.
 */
fun Modifier.automatedSemantics(
    label: String,
    role: Role? = null,
    actionLabel: String? = null,
    onClick: (() -> Unit)? = null
): Modifier = this.semantics {
    contentDescription = label
    if (role != null) {
        this.role = role
    }
    if (onClick != null) {
        this.onClick(label = actionLabel ?: label) {
            onClick()
            true
        }
    }
}

/**
 * Provider supporting dynamic high-contrast font scale adjustment for enhanced accessibility.
 */
@Composable
fun HighContrastFontScaleProvider(
    highContrastEnabled: Boolean = false,
    content: @Composable () -> Unit
) {
    val currentDensity = LocalDensity.current
    val fontScaleFactor = if (highContrastEnabled) (currentDensity.fontScale * 1.15f).coerceIn(1.0f, 2.0f) else currentDensity.fontScale
    
    val adjustedDensity = Density(
        density = currentDensity.density,
        fontScale = fontScaleFactor
    )

    CompositionLocalProvider(
        LocalDensity provides adjustedDensity
    ) {
        content()
    }
}
