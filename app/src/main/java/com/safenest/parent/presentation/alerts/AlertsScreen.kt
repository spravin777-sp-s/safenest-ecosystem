package com.safenest.parent.presentation.alerts

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.data.models.Alert
import com.safenest.parent.ui.components.EmptyState
import com.safenest.parent.ui.components.GlassCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
  onNavigateToMessages: (platform: String?, contactId: String?) -> Unit = { _, _ -> },
  onNavigateToLocation: (latitude: Double?, longitude: Double?) -> Unit = { _, _ -> },
  onNavigateToAppLimits: () -> Unit = {},
  onNavigateToInstalledApps: () -> Unit = {},
  viewModel: AlertsViewModel = hiltViewModel()
) {
  val alerts by viewModel.filteredAlerts.collectAsState()
  val criticalCount by viewModel.criticalCount.collectAsState()
  val warningCount by viewModel.warningCount.collectAsState()

  Column {
    // Severity summary chips
    Row(
      modifier = Modifier.padding(16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      SeverityChip("All", null, viewModel::setFilter)
      SeverityChip("Critical $criticalCount", "critical", viewModel::setFilter, Color(0xFFFF453A))
      SeverityChip("Warning $warningCount", "warning", viewModel::setFilter, Color(0xFFFF9F0A))
      SeverityChip("Info", "info", viewModel::setFilter, Color(0xFF0A84FF))
    }

    if (alerts.isEmpty()) {
      EmptyState(
        icon = Icons.Default.CheckCircle,
        title = "All Clear",
        subtitle = "No alerts right now — everything looks good",
        iconTint = Color(0xFF30D158)
      )
    } else {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(alerts, key = { it.id }) { alert ->
          val dismissState = rememberSwipeToDismissBoxState(confirmValueChange = { value ->
              if (value == SwipeToDismissBoxValue.StartToEnd || value == SwipeToDismissBoxValue.EndToStart) {
                viewModel.dismissAlert(alert.id)
                true
              } else false
          })
          SwipeToDismissBox(
            state = dismissState,
            backgroundContent = { DismissBackground(dismissState) },
            content = {
              AlertCard(
                alert = alert,
                onDismiss = { viewModel.dismissAlert(alert.id) },
                onMarkRead = { viewModel.markRead(alert.id) },
                onBlockContact = { contactId ->
                  viewModel.blockContactFromAlert(contactId)
                  viewModel.dismissAlert(alert.id)
                },
                onApproveApp = { packageName ->
                  viewModel.approveAppFromAlert(packageName)
                  viewModel.dismissAlert(alert.id)
                },
                onBlockApp = { packageName ->
                  viewModel.blockAppFromAlert(packageName)
                  viewModel.dismissAlert(alert.id)
                },
                onViewConversation = { platform, contactId ->
                  viewModel.markRead(alert.id)
                  onNavigateToMessages(platform, contactId)
                },
                onViewOnMap = { lat, lng ->
                  viewModel.markRead(alert.id)
                  onNavigateToLocation(lat, lng)
                },
                onAdjustLimit = {
                  viewModel.markRead(alert.id)
                  onNavigateToAppLimits()
                }
              )
            }
          )
        }
      }
    }
  }
}

@Composable
fun SeverityChip(label: String, severity: String?, onSelect: (String?) -> Unit, color: Color = MaterialTheme.colorScheme.primary) {
    Surface(
        color = color.copy(alpha = 0.2f),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.clickable { onSelect(severity) }
    ) {
        Text(
            text = label,
            color = color,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DismissBackground(dismissState: SwipeToDismissBoxState) {
    val color = if (dismissState.targetValue == SwipeToDismissBoxValue.Settled) {
        Color.Transparent
    } else {
        com.safenest.parent.ui.theme.RedDanger.copy(alpha = 0.5f)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(com.safenest.parent.ui.components.GlassCardShape)
            .background(color)
            .padding(16.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        if (dismissState.targetValue != SwipeToDismissBoxValue.Settled) {
            Icon(Icons.Default.Delete, contentDescription = "Dismiss", tint = Color.White)
        }
    }
}

@Composable
fun AlertCard(
    alert: Alert,
    onDismiss: () -> Unit,
    onMarkRead: () -> Unit,
    onBlockContact: (String) -> Unit,
    onApproveApp: (String) -> Unit,
    onBlockApp: (String) -> Unit,
    onViewConversation: (String?, String?) -> Unit,
    onViewOnMap: (Double?, Double?) -> Unit,
    onAdjustLimit: () -> Unit
) {
    val context = LocalContext.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onMarkRead,
        padding = 16.dp
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    alert.title, 
                    style = MaterialTheme.typography.titleMedium, 
                    color = if (alert.severity == "critical") com.safenest.parent.ui.theme.RedDanger else MaterialTheme.colorScheme.onBackground
                )
                if (!alert.isRead) {
                    Box(modifier = Modifier.size(8.dp).background(com.safenest.parent.ui.theme.BluePrimary, shape = MaterialTheme.shapes.small))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(alert.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            // Render Actions
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (alert.type) {
                    "keyword_detected" -> {
                        val platform = alert.sourceData["platform"] as? String ?: alert.sourceApp
                        val contactId = alert.sourceData["contactId"] as? String ?: alert.sourceData["contact"] as? String
                        TextButton(onClick = { onViewConversation(platform, contactId) }) {
                            Text("View Conversation", color = com.safenest.parent.ui.theme.BluePrimary)
                        }
                    }
                    "unknown_caller", "unknown_contact" -> {
                        val contactId = alert.sourceData["contactId"] as? String ?: alert.sourceData["number"] as? String ?: ""
                        if (contactId.isNotEmpty()) {
                            TextButton(onClick = { onBlockContact(contactId) }) {
                                Text("Block Contact", color = com.safenest.parent.ui.theme.RedDanger)
                            }
                        }
                    }
                    "app_installed" -> {
                        val packageName = alert.sourceData["packageName"] as? String ?: ""
                        if (packageName.isNotEmpty()) {
                            TextButton(onClick = { onApproveApp(packageName) }) {
                                Text("Approve", color = com.safenest.parent.ui.theme.GreenSuccess)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = { onBlockApp(packageName) }) {
                                Text("Block", color = com.safenest.parent.ui.theme.RedDanger)
                            }
                        }
                    }
                    "geofence_enter", "geofence_exit", "geofence_event" -> {
                        val lat = (alert.sourceData["lat"] as? Number)?.toDouble() ?: (alert.sourceData["latitude"] as? Number)?.toDouble()
                        val lng = (alert.sourceData["lng"] as? Number)?.toDouble() ?: (alert.sourceData["longitude"] as? Number)?.toDouble()
                        if (lat != null && lng != null) {
                            TextButton(onClick = { onViewOnMap(lat, lng) }) {
                                Text("View on Map", color = com.safenest.parent.ui.theme.BluePrimary)
                            }
                        }
                    }
                    "sos_activated", "sos" -> {
                        val lat = (alert.sourceData["lat"] as? Number)?.toDouble() ?: (alert.sourceData["latitude"] as? Number)?.toDouble()
                        val lng = (alert.sourceData["lng"] as? Number)?.toDouble() ?: (alert.sourceData["longitude"] as? Number)?.toDouble()
                        
                        TextButton(onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:"))
                            context.startActivity(intent)
                        }) {
                            Text("Call Child", color = com.safenest.parent.ui.theme.BluePrimary)
                        }
                        if (lat != null && lng != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = { onViewOnMap(lat, lng) }) {
                                Text("View Map", color = com.safenest.parent.ui.theme.BluePrimary)
                            }
                        }
                    }
                    "screen_time_limit" -> {
                        TextButton(onClick = { onAdjustLimit() }) {
                            Text("Adjust Limit", color = com.safenest.parent.ui.theme.BluePrimary)
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = onDismiss) {
                    Text("Dismiss", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}