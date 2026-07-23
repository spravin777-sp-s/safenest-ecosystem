package com.safenest.parent.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Animated Pull-to-Refresh Container with Liquid Glass Header, Spring Overshoot Physics & Haptics.
 */
@Composable
fun SafeNestPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    refreshThreshold: Dp = 80.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val refreshThresholdPx = with(density) { refreshThreshold.toPx() }
    var pullOffsetY by remember { mutableStateOf(0f) }
    var hasHapticFired by remember { mutableStateOf(false) }

    val animatedOffsetY by animateFloatAsState(
        targetValue = if (isRefreshing) refreshThresholdPx else pullOffsetY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "pull_offset"
    )

    LaunchedEffect(isRefreshing) {
        if (isRefreshing && !hasHapticFired) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            hasHapticFired = true
        } else if (!isRefreshing) {
            hasHapticFired = false
            pullOffsetY = 0f
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(isRefreshing) {
                if (isRefreshing) return@pointerInput
                detectVerticalDragGestures(
                    onVerticalDrag = { change, dragAmount ->
                        if (dragAmount > 0 || pullOffsetY > 0) {
                            change.consume()
                            pullOffsetY = (pullOffsetY + dragAmount * 0.5f).coerceAtLeast(0f)
                            if (pullOffsetY >= refreshThresholdPx && !hasHapticFired) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                hasHapticFired = true
                            }
                        }
                    },
                    onDragEnd = {
                        if (pullOffsetY >= refreshThresholdPx) {
                            onRefresh()
                        } else {
                            pullOffsetY = 0f
                            hasHapticFired = false
                        }
                    },
                    onDragCancel = {
                        pullOffsetY = 0f
                        hasHapticFired = false
                    }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = with(density) { animatedOffsetY.toDp() })
        ) {
            content()
        }

        // Liquid Glass Pull Indicator Header
        if (animatedOffsetY > 0f || isRefreshing) {
            val pullProgress = (animatedOffsetY / refreshThresholdPx).coerceIn(0f, 1f)
            LiquidGlassRefreshHeader(
                isRefreshing = isRefreshing,
                pullProgress = pullProgress,
                offsetY = with(density) { (animatedOffsetY * 0.4f).toDp() },
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

/**
 * Liquid Glass Refresh Indicator Header with dynamic rotation, scale overshoot, and translucent gradient.
 */
@Composable
fun LiquidGlassRefreshHeader(
    isRefreshing: Boolean,
    pullProgress: Float,
    offsetY: Dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "refresh_spin")
    val spinRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val iconRotation = if (isRefreshing) spinRotation else pullProgress * 180f
    val scale = if (isRefreshing) 1f else pullProgress.coerceAtLeast(0.6f)

    Surface(
        modifier = modifier
            .padding(top = 12.dp + offsetY)
            .size(46.dp)
            .scale(scale),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
        tonalElevation = 8.dp,
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Refresh Indicator",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(iconRotation)
            )
        }
    }
}
