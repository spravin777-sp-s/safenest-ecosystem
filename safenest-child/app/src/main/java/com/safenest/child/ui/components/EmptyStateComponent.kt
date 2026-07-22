package com.safenest.child.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safenest.child.ui.theme.AccentTeal
import com.safenest.child.ui.theme.Primary
import com.safenest.child.ui.theme.TextMuted
import com.safenest.child.ui.theme.TextPrimary

/**
 * Premium Material 3 Empty State Component with illustrative vector badges, pulse micro-animations,
 * guidance text, and action buttons for empty lists across Child App.
 */
@Composable
fun EmptyStateComponent(
    icon: ImageVector,
    title: String,
    guidanceText: String,
    modifier: Modifier = Modifier,
    accentColor: Color = Primary,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    val infiniteTransition = rememberInfiniteTransition(label = "empty_pulse_child")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale_child"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.4f),
                    Color.White.copy(alpha = 0.1f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Illustrative vector container with pulse effect
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.25f),
                                accentColor.copy(alpha = 0.05f)
                            )
                        )
                    )
                    .border(
                        1.5.dp,
                        accentColor.copy(alpha = 0.5f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "$title empty state icon",
                    tint = accentColor,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = title,
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = guidanceText,
                color = TextMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            if (primaryActionLabel != null || secondaryActionLabel != null) {
                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (secondaryActionLabel != null && onSecondaryAction != null) {
                        OutlinedButton(
                            onClick = onSecondaryAction,
                            modifier = Modifier
                                .minimumTouchTarget()
                                .scalePressEffect(onClick = onSecondaryAction)
                                .automatedSemantics(label = secondaryActionLabel, role = Role.Button),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = secondaryActionLabel)
                        }
                    }

                    if (primaryActionLabel != null && onPrimaryAction != null) {
                        if (secondaryActionLabel != null) {
                            Spacer(modifier = Modifier.width(12.dp))
                        }
                        Button(
                            onClick = onPrimaryAction,
                            modifier = Modifier
                                .minimumTouchTarget()
                                .scalePressEffect(onClick = onPrimaryAction)
                                .automatedSemantics(label = primaryActionLabel, role = Role.Button),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = primaryActionLabel,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// Preset Empty States for Key Domain Lists across Child App

@Composable
fun EmptyLogsState(
    modifier: Modifier = Modifier,
    onRefresh: (() -> Unit)? = null
) {
    EmptyStateComponent(
        icon = Icons.Default.ListAlt,
        title = "No Activity Logs",
        guidanceText = "No system or activity logs have been stored on this device yet.",
        accentColor = Primary,
        primaryActionLabel = if (onRefresh != null) "Refresh" else null,
        onPrimaryAction = onRefresh,
        modifier = modifier
    )
}

@Composable
fun EmptyDevicesState(
    modifier: Modifier = Modifier,
    onRefresh: (() -> Unit)? = null
) {
    EmptyStateComponent(
        icon = Icons.Default.Devices,
        title = "Device Service Active",
        guidanceText = "This device is paired and protected under family safety policies.",
        accentColor = AccentTeal,
        primaryActionLabel = if (onRefresh != null) "Check Status" else null,
        onPrimaryAction = onRefresh,
        modifier = modifier
    )
}

@Composable
fun EmptyAlertsState(
    modifier: Modifier = Modifier,
    onRefresh: (() -> Unit)? = null
) {
    EmptyStateComponent(
        icon = Icons.Default.NotificationsNone,
        title = "No Safety Alerts",
        guidanceText = "No security alerts or violation warnings have been recorded.",
        accentColor = AccentTeal,
        primaryActionLabel = if (onRefresh != null) "Refresh" else null,
        onPrimaryAction = onRefresh,
        modifier = modifier
    )
}

@Composable
fun EmptyGeofencesState(
    modifier: Modifier = Modifier,
    onRefresh: (() -> Unit)? = null
) {
    EmptyStateComponent(
        icon = Icons.Default.LocationOn,
        title = "No Geofence Events",
        guidanceText = "No location boundary triggers or geofence entries recorded.",
        accentColor = Primary,
        primaryActionLabel = if (onRefresh != null) "Refresh" else null,
        onPrimaryAction = onRefresh,
        modifier = modifier
    )
}

@Composable
fun EmptyMessagesState(
    modifier: Modifier = Modifier,
    onRefresh: (() -> Unit)? = null
) {
    EmptyStateComponent(
        icon = Icons.Default.Message,
        title = "No Messages",
        guidanceText = "No text messages recorded in the viewer.",
        accentColor = Primary,
        primaryActionLabel = if (onRefresh != null) "Refresh" else null,
        onPrimaryAction = onRefresh,
        modifier = modifier
    )
}

@Composable
fun EmptyMediaState(
    modifier: Modifier = Modifier,
    onRefresh: (() -> Unit)? = null
) {
    EmptyStateComponent(
        icon = Icons.Default.PermMedia,
        title = "No Media Items",
        guidanceText = "Media queue is currently empty.",
        accentColor = AccentTeal,
        primaryActionLabel = if (onRefresh != null) "Refresh" else null,
        onPrimaryAction = onRefresh,
        modifier = modifier
    )
}
