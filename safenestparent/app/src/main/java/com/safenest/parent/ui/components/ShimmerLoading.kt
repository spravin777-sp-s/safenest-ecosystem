package com.safenest.parent.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Advanced Material 3 Skeleton Loading Engine with adaptive surfaceVariant shader brushes.
 */
fun Modifier.shimmerPlaceholder(
    shape: Shape = RoundedCornerShape(12.dp),
    highlightColor: Color? = null,
    durationMillis: Int = 1200
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmer_transition")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1600f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_anim"
    )

    val baseColor = MaterialTheme.colorScheme.surfaceVariant
    val highlight = highlightColor ?: MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)

    val brush = Brush.linearGradient(
        colors = listOf(baseColor, highlight, baseColor),
        start = Offset(translateAnim - 400f, translateAnim - 400f),
        end = Offset(translateAnim, translateAnim)
    )

    this
        .clip(shape)
        .background(brush)
}

/**
 * Alias modifier for shimmer skeleton loading.
 */
fun Modifier.shimmerLoading(
    shape: Shape = RoundedCornerShape(12.dp),
    durationMillis: Int = 1200
): Modifier = shimmerPlaceholder(shape = shape, durationMillis = durationMillis)

/**
 * Skeleton card matching GlassStatusCard layout for seamless dashboard loading.
 */
@Composable
fun StatusCardSkeleton(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .shimmerPlaceholder(shape = RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shimmerPlaceholder(shape = CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Box(
                        modifier = Modifier
                            .width(140.dp)
                            .height(16.dp)
                            .shimmerPlaceholder(shape = RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(90.dp)
                            .height(12.dp)
                            .shimmerPlaceholder(shape = RoundedCornerShape(4.dp))
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(14.dp)
                    .shimmerPlaceholder(shape = RoundedCornerShape(4.dp))
            )
        }
    }
}

/**
 * Skeleton placeholder for circular status gauges (e.g. WellnessGauge / Battery Gauge).
 */
@Composable
fun WellnessGaugeSkeleton(
    modifier: Modifier = Modifier,
    size: Dp = 160.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .shimmerPlaceholder(shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.7f)
                .shimmerPlaceholder(shape = CircleShape)
        )
    }
}

/**
 * Full-screen or section list skeleton matching activity/log screens.
 */
@Composable
fun ListSkeletonScreen(
    itemCount: Int = 5,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        repeat(itemCount) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .shimmerPlaceholder(shape = RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.65f)
                            .height(16.dp)
                            .shimmerPlaceholder(shape = RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.4f)
                            .height(12.dp)
                            .shimmerPlaceholder(shape = RoundedCornerShape(4.dp))
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(14.dp)
                        .shimmerPlaceholder(shape = RoundedCornerShape(4.dp))
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

/**
 * Skeleton grid layout for dashboard stats grid cards.
 */
@Composable
fun ShimmerSkeletonGrid(
    itemCount: Int = 4,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        val rows = (itemCount + 1) / 2
        for (i in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatusCardSkeleton(
                    modifier = Modifier.weight(1f)
                )
                if (i * 2 + 1 < itemCount) {
                    StatusCardSkeleton(
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
