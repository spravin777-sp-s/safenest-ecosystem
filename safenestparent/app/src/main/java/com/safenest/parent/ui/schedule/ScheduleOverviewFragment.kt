package com.safenest.parent.ui.schedule

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.safenest.parent.data.model.schedule.MonitoringSchedule
import com.safenest.parent.data.model.schedule.MonitoringType
import java.util.Calendar

@Composable
fun ScheduleOverviewFragment(
    schedules: Map<MonitoringType, MonitoringSchedule>,
    onToggle: (MonitoringSchedule, Boolean) -> Unit,
    onConfigure: (MonitoringType) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(MonitoringType.values().toList()) { type ->
            val schedule = schedules[type] ?: MonitoringSchedule(type = type)
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = type.displayName, style = MaterialTheme.typography.titleMedium)
                        Switch(
                            checked = schedule.enabled,
                            onCheckedChange = { onToggle(schedule, it) }
                        )
                    }
                    if (schedule.enabled) {
                        Text(text = "${schedule.dayPattern.displayName} · ${schedule.scheduleDisplay}")
                        
                        val calendar = Calendar.getInstance()
                        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
                        val currentMinute = calendar.get(Calendar.MINUTE)
                        
                        val nextRun = if (schedule.isActiveAt(currentHour, currentMinute)) {
                            // Simple mock next run
                            "Next: ${String.format("%02d:%02d", currentHour, currentMinute + schedule.intervalMinutes)}"
                        } else {
                            "Next: ${String.format("%02d:%02d", schedule.startHour, schedule.startMinute)}"
                        }
                        
                        Text(text = "Every ${schedule.intervalMinutes} min · ${nextRun}")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Configure",
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .align(Alignment.End)
                                .clickable { onConfigure(type) }
                        )
                    } else {
                        Text(text = "Not configured", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Configure",
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .align(Alignment.End)
                                .clickable { onConfigure(type) }
                        )
                    }
                }
            }
        }
    }
}
