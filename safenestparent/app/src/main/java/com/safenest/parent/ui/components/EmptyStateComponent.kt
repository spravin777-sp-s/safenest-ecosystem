package com.safenest.parent.ui.components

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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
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
import com.safenest.parent.ui.theme.ElectricCyan
import com.safenest.parent.ui.theme.NeonPurple
import com.safenest.parent.ui.theme.TextMuted
import com.safenest.parent.ui.theme.TextPrimary

/**
 * Premium Material 3 Empty State Component with illustrative vector badges, subtle pulse micro-animations,
 * guidance text, and action buttons for empty lists across Parent App.
 */
@Composable
fun EmptyStateComponent(
    icon: ImageVector,
    title: String,
    guidanceText: String,
    modifier: Modifier = Modifier,
    accentColor: Color = ElectricCyan,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    val infiniteTransition = rememberInfiniteTransition(label = "empty_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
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
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// Preset Empty States for Key Domain Lists across Parent App

@Composable
fun EmptyLogsState(
    modifier: Modifier = Modifier,
    onRefresh: (() -> Unit)? = null
) {
    EmptyStateComponent(
        icon = Icons.Default.ListAlt,
        title = "No Activity Logs Found",
        guidanceText = "There are no recorded activity logs for this device yet. Logs will automatically populate as monitoring events occur.",
        accentColor = ElectricCyan,
        primaryActionLabel = if (onRefresh != null) "Refresh Logs" else null,
        onPrimaryAction = onRefresh,
        modifier = modifier
    )
}

@Composable
fun EmptyDevicesState(
    modifier: Modifier = Modifier,
    onAddDevice: (() -> Unit)? = null
) {
    EmptyStateComponent(
        icon = Icons.Default.Devices,
        title = "No Connected Devices",
        guidanceText = "No child devices are currently linked to your parent account. Pair a device to start monitoring family protection rules.",
        accentColor = NeonPurple,
        primaryActionLabel = if (onAddDevice != null) "Pair New Device" else null,
        onPrimaryAction = onAddDevice,
        modifier = modifier
    )
}

@Composable
fun EmptyAlertsState(
    modifier: Modifier = Modifier,
    onConfigureAlerts: (() -> Unit)? = null
) {
    EmptyStateComponent(
        icon = Icons.Default.NotificationsNone,
        title = "All Clear — No Active Alerts",
        guidanceText = "Everything looks safe! No security, keyword, or geofence violation alerts have been triggered.",
        accentColor = ElectricCyan,
        primaryActionLabel = if (onConfigureAlerts != null) "Alert Settings" else null,
        onPrimaryAction = onConfigureAlerts,
        modifier = modifier
    )
}

@Composable
fun EmptyGeofencesState(
    modifier: Modifier = Modifier,
    onAddGeofence: (() -> Unit)? = null
) {
    EmptyStateComponent(
        icon = Icons.Default.LocationOn,
        title = "No Geofence Zones Defined",
        guidanceText = "Geofence safe zones let you receive instant alerts when your child enters or leaves specific locations like home or school.",
        accentColor = ElectricCyan,
        primaryActionLabel = if (onAddGeofence != null) "Create Safe Zone" else null,
        onPrimaryAction = onAddGeofence,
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
        title = "No Message History",
        guidanceText = "No text messages or chat conversations have been synchronized for this profile.",
        accentColor = NeonPurple,
        primaryActionLabel = if (onRefresh != null) "Sync Messages" else null,
        onPrimaryAction = onRefresh,
        modifier = modifier
    )
}

@Composable
fun EmptyMediaState(
    modifier: Modifier = Modifier,
    onSyncMedia: (() -> Unit)? = null
) {
    EmptyStateComponent(
        icon = Icons.Default.PermMedia,
        title = "Media Vault Empty",
        guidanceText = "Captured photos and recorded media items will appear here securely once synchronized.",
        accentColor = ElectricCyan,
        primaryActionLabel = if (onSyncMedia != null) "Refresh Media" else null,
        onPrimaryAction = onSyncMedia,
        modifier = modifier
    )
}
