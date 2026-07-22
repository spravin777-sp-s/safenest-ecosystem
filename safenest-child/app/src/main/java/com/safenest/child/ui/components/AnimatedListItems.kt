package com.safenest.child.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Animated list item container that provides spring enter/exit transitions and staggered entrance animations in Child App.
 */
@Composable
fun AnimatedListItem(
    visible: Boolean = true,
    index: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = spring(stiffness = Spring.StiffnessLow)) +
                slideInVertically(
                    initialOffsetY = { it / 4 },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ),
        exit = fadeOut(animationSpec = tween(200)) +
                slideOutVertically(
                    targetOffsetY = { -it / 4 },
                    animationSpec = tween(200)
                ),
        modifier = modifier.staggeredListEnter(index = index),
        content = content
    )
}

/**
 * Modifier for staggered enter physics animation based on item index.
 */
fun Modifier.staggeredListEnter(
    index: Int,
    baseDelayMs: Int = 40,
    maxDelayMs: Int = 300
): Modifier = composed {
    val alphaAnim = remember { Animatable(0f) }
    val translationYAnim = remember { Animatable(30f) }
    val delayMs = (index * baseDelayMs).coerceAtMost(maxDelayMs)

    LaunchedEffect(index) {
        kotlinx.coroutines.delay(delayMs.toLong())
        alphaAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
        )
    }
    LaunchedEffect(index) {
        kotlinx.coroutines.delay(delayMs.toLong())
        translationYAnim.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    this.graphicsLayer {
        alpha = alphaAnim.value
        translationY = translationYAnim.value
    }
}
