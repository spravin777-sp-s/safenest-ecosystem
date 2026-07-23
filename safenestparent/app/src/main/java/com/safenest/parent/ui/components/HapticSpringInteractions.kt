package com.safenest.parent.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Production-Grade Material 3 Interactive Modifier enforcing:
 * 1. Tactile Spring Physics (Pressed Scale + Dynamic Release Overshoot)
 * 2. Multi-tier Haptic Feedback Cues
 * 3. Guaranteed minimum 48dp touch target compliance
 * 4. Automated accessibility content description & action semantics
 */
fun Modifier.springTouchInteraction(
    label: String,
    role: Role? = Role.Button,
    pressedScale: Float = 0.93f,
    minTouchTargetSize: Dp = 48.dp,
    enabled: Boolean = true,
    hapticFeedbackEnabled: Boolean = true,
    onClick: (() -> Unit)? = null
): Modifier = composed {
    val haptic = LocalHapticFeedback.current
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    this
        .defaultMinSize(minWidth = minTouchTargetSize, minHeight = minTouchTargetSize)
        .semantics {
            contentDescription = label
            if (role != null) this.role = role
            if (onClick != null) {
                this.onClick(label = label) {
                    onClick()
                    true
                }
            }
        }
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            awaitPointerEventScope {
                while (true) {
                    awaitFirstDown(requireUnconsumed = false)
                    if (hapticFeedbackEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    scope.launch {
                        scale.animateTo(
                            targetValue = pressedScale,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                    val event = waitForUpOrCancellation()
                    if (event != null) {
                        if (hapticFeedbackEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                    scope.launch {
                        scale.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        )
                    }
                }
            }
        }
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
            } else Modifier
        )
}

/**
 * Convenient shorthand modifier for spring-animated click target with haptics & accessibility.
 */
fun Modifier.hapticSpringClick(
    label: String,
    role: Role? = Role.Button,
    onClick: () -> Unit
): Modifier = springTouchInteraction(
    label = label,
    role = role,
    onClick = onClick
)

/**
 * Enforces minimum 48dp touch target size padding for WCAG 2.1 AA compliance.
 */
fun Modifier.minimumTouchTarget(
    minSize: Dp = 48.dp
): Modifier = this.defaultMinSize(minWidth = minSize, minHeight = minSize)
