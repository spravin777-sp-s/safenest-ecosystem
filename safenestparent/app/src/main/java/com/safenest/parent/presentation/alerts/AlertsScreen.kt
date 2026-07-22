package com.safenest.parent.presentation.alerts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.safenest.parent.ui.components.scalePressEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.data.models.Alert
import com.safenest.parent.ui.components.*
import com.safenest.parent.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    viewModel: AlertsViewModel = hiltViewModel()
) {
    val alerts by viewModel.filteredAlerts.collectAsState()
    val criticalCount by viewModel.criticalCount.collectAsState()
    val warningCount by viewModel.warningCount.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Safety Alerts",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (alerts.isEmpty()) "All clear" else "${alerts.size} alerts ($criticalCount critical)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (alerts.isEmpty()) {
                item {
                    EmptyAlertsState(
                        onConfigureAlerts = { viewModel.setFilter(null) }
                    )
                }
            } else {
                itemsIndexed(alerts, key = { _, alert -> alert.id }) { index, alert ->
                    AnimatedListItem(index = index) {
                        AlertCard(
                            alert = alert,
                            onDismiss = { viewModel.dismissAlert(alert.id) },
                            onMarkRead = { viewModel.markRead(alert.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AlertCard(
    alert: Alert,
    onDismiss: () -> Unit,
    onMarkRead: () -> Unit
) {
    val cardColor = when (alert.severity) {
        "critical" -> RedDanger.copy(alpha = 0.15f)
        "warning" -> OrangeWarning.copy(alpha = 0.15f)
        else -> AccentTeal.copy(alpha = 0.15f)
    }

    GlassCard(
        padding = 16.dp,
        modifier = Modifier
            .fillMaxWidth()
            .scalePressEffect(onClick = onMarkRead)
            .automatedSemantics(
                label = "Alert: ${alert.title}. ${alert.description}",
                role = Role.Button
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (alert.severity == "critical") Icons.Default.Warning else Icons.Default.Notifications,
                        contentDescription = "Severity icon",
                        tint = if (alert.severity == "critical") RedDanger else OrangeWarning,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = alert.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumTouchTarget()
                        .automatedSemantics(label = "Dismiss alert", role = Role.Button, onClick = onDismiss)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Dismiss",
                        tint = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = alert.description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary.copy(alpha = 0.9f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = alert.severity.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (alert.severity == "critical") RedDanger else OrangeWarning
                )

                if (!alert.isRead) {
                    TextButton(
                        onClick = onMarkRead,
                        modifier = Modifier
                            .minimumTouchTarget()
                            .scalePressEffect(onClick = onMarkRead)
                            .automatedSemantics(label = "Mark as read", role = Role.Button, onClick = onMarkRead)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mark Read", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
