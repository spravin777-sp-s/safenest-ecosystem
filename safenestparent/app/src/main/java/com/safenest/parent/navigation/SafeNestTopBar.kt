package com.safenest.parent.navigation

import dev.chrisbanes.haze.hazeChild
import com.safenest.parent.ui.components.LocalHazeState
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safenest.parent.ui.theme.DangerRed
import com.safenest.parent.ui.theme.OfflineGrey
import com.safenest.parent.ui.theme.OnlineGreen
import com.safenest.parent.ui.theme.Surface
import com.safenest.parent.ui.theme.TextPrimary

import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafeNestTopBar(
    currentRoute: String,
    childName: String,
    isOnline: Boolean,
    unreadAlerts: Int,
    showMenuButton: Boolean = true,
    onMenuClick: () -> Unit,
    onAlertsClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(1000),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val dispersionBrush = androidx.compose.runtime.remember {
        Brush.verticalGradient(
            0.5f to Color.Black,
            1.0f to Color.Transparent
        )
    }

    val glassBorderBrush = androidx.compose.runtime.remember {
        Brush.verticalGradient(
            0.0f to Color.Transparent, // No upper side glow
            0.6f to Color.Transparent,
            1.0f to Color.White.copy(alpha = 0.7f) // Linear glow on lower side
        )
    }

    com.safenest.parent.ui.components.GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = dispersionBrush,
                    blendMode = BlendMode.DstIn
                )
            },
        padding = 0.dp,
        customShape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        config = com.safenest.parent.ui.components.LiquidGlassConfig.card.copy(glowRadius = 16.dp),
        customBorder = glassBorderBrush
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                    .padding(top = 40.dp, bottom = 12.dp, start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Navigation icon
                if (showMenuButton) {
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onMenuClick()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = TextPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }

                // Title with glow effect removed
                Text(
                    text = getScreenTitle(currentRoute),
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Online/Offline status pill
                    Row(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isOnline) OnlineGreen.copy(alpha = 0.15f * pulseAlpha) else OfflineGrey.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .graphicsLayer { alpha = if (isOnline) pulseAlpha else 1f }
                                .clip(CircleShape)
                                .background(if (isOnline) OnlineGreen else OfflineGrey)
                                .shadow(
                                    elevation = if (isOnline) 8.dp * pulseAlpha else 8.dp,
                                    spotColor = if (isOnline) OnlineGreen else OfflineGrey
                                )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isOnline) "Online" else "Offline",
                            color = if (isOnline) OnlineGreen else OfflineGrey,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Alerts icon
                    BadgedBox(
                        badge = {
                            if (unreadAlerts > 0) {
                                Badge(
                                    containerColor = DangerRed,
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = if (unreadAlerts > 99) "99+" else unreadAlerts.toString(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    ) {
                        IconButton(onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAlertsClick()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Alerts",
                                tint = TextPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
    }
}
