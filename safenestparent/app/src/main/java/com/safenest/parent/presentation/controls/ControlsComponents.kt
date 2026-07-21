package com.safenest.parent.presentation.controls

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun ControlCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    color: Color = MaterialTheme.colorScheme.primary,
    isLoading: Boolean = false
) {
    com.safenest.parent.ui.components.GlassCard(
        modifier = modifier.fillMaxWidth(),
        onClick = if (!isLoading) onClick else null,
        padding = 16.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(32.dp).padding(bottom = 8.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (isLoading) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    confirmColor: Color = MaterialTheme.colorScheme.primary,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = confirmColor)
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AlertInputDialog(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Send Alert to Child") },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text("Message") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = onSend, enabled = value.isNotBlank()) {
                Text("Send")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CommandStatusBanner(
    status: com.safenest.parent.presentation.controls.CommandStatus,
    mediaUrl: String?,
    onDismiss: () -> Unit
) {
    val (color, message) = when (status) {
        is com.safenest.parent.presentation.controls.CommandStatus.Sending -> Pair(MaterialTheme.colorScheme.primary, "Sending command...")
        is com.safenest.parent.presentation.controls.CommandStatus.Sent -> Pair(Color(0xFF0A84FF), "Command sent, waiting for device...")
        is com.safenest.parent.presentation.controls.CommandStatus.Done -> Pair(Color(0xFF30D158), "Command successful!")
        is com.safenest.parent.presentation.controls.CommandStatus.Failed -> Pair(Color(0xFFFF453A), "Error: ${status.error}")
        else -> Pair(Color.Transparent, "")
    }

    if (status != com.safenest.parent.presentation.controls.CommandStatus.Idle) {
        Surface(
            color = color.copy(alpha = 0.1f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(message, color = color, style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onDismiss) {
                    Text("Dismiss", color = color)
                }
            }
        }
    }
}