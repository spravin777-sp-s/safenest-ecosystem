package com.safenest.parent.ui.schedule

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.safenest.parent.data.model.schedule.DayPattern
import com.safenest.parent.data.model.schedule.MonitoringSchedule
import com.safenest.parent.data.model.schedule.MonitoringType
import com.safenest.parent.presentation.schedule.ScheduledMonitoringViewModel

@Composable
fun ScheduleConfigFragment(
    viewModel: ScheduledMonitoringViewModel,
    type: MonitoringType,
    onBack: () -> Unit
) {
    val schedule = viewModel.getScheduleFor(type)
    
    var showTimeRangeDialog by remember { mutableStateOf(false) }
    var showFrequencySheet by remember { mutableStateOf(false) }
    var showDurationDialog by remember { mutableStateOf(false) }
    var showCameraModeSheet by remember { mutableStateOf(false) }
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = type.displayName, style = MaterialTheme.typography.headlineMedium)
        
        // Enable toggle
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Enable ${type.displayName}")
            Switch(
                checked = schedule.enabled,
                onCheckedChange = { viewModel.saveSchedule(schedule.copy(enabled = it)) }
            )
        }
        
        if (schedule.enabled) {
            // Day Pattern
            Text("Day Pattern", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
            DayPattern.values().forEach { pattern ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { 
                        viewModel.saveSchedule(schedule.copy(dayPattern = pattern))
                    }
                ) {
                    RadioButton(selected = schedule.dayPattern == pattern, onClick = null)
                    Spacer(Modifier.width(8.dp))
                    Text(pattern.displayName)
                }
            }
            
            // Custom Days
            if (schedule.dayPattern == DayPattern.CUSTOM) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su").forEachIndexed { index, day ->
                        val isoDay = index + 1
                        FilterChip(
                            selected = schedule.customDays.contains(isoDay),
                            onClick = {
                                val newDays = if (schedule.customDays.contains(isoDay)) {
                                    schedule.customDays - isoDay
                                } else {
                                    schedule.customDays + isoDay
                                }
                                viewModel.saveSchedule(schedule.copy(customDays = newDays))
                            },
                            label = { Text(day) }
                        )
                    }
                }
            }
            
            Spacer(Modifier.height(16.dp))
            Text("Snapshot / Recording Options", style = MaterialTheme.typography.titleMedium)
            
            ListItem(
                headlineContent = { Text("Schedule") },
                trailingContent = { Text(schedule.scheduleDisplay) },
                modifier = Modifier.clickable { showTimeRangeDialog = true }
            )
            
            ListItem(
                headlineContent = { Text("Frequency") },
                trailingContent = { Text(schedule.frequencyOption.displayName) },
                modifier = Modifier.clickable { showFrequencySheet = true }
            )
            
            ListItem(
                headlineContent = { Text("Duration") },
                trailingContent = { Text("${schedule.durationSeconds} seconds") },
                modifier = Modifier.clickable { showDurationDialog = true }
            )
            
            if (type == MonitoringType.DUAL_CAM_VIDEO) {
                Text("Camera Options", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
                ListItem(
                    headlineContent = { Text("Camera Mode") },
                    trailingContent = { Text(schedule.cameraMode.ifEmpty { "Dual Camera" }) },
                    modifier = Modifier.clickable { showCameraModeSheet = true }
                )
            }
            
            Spacer(Modifier.weight(1f))
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save & Close")
            }
        }
    }
    
    if (showTimeRangeDialog) {
        TimeRangePickerDialog(
            schedule = schedule,
            onDismiss = { showTimeRangeDialog = false },
            onSave = { sh, sm, eh, em ->
                viewModel.saveSchedule(schedule.copy(startHour = sh, startMinute = sm, endHour = eh, endMinute = em))
                showTimeRangeDialog = false
            }
        )
    }
    
    if (showFrequencySheet) {
        FrequencyPickerBottomSheet(
            schedule = schedule,
            onDismiss = { showFrequencySheet = false },
            onSave = { opt, customMin ->
                viewModel.saveSchedule(schedule.copy(frequencyOption = opt, customIntervalMinutes = customMin))
                showFrequencySheet = false
            }
        )
    }
    
    if (showDurationDialog) {
        DurationPickerDialog(
            schedule = schedule,
            onDismiss = { showDurationDialog = false },
            onSave = { sec ->
                viewModel.saveSchedule(schedule.copy(durationSeconds = sec))
                showDurationDialog = false
            }
        )
    }
    
    if (showCameraModeSheet && type == MonitoringType.DUAL_CAM_VIDEO) {
        CameraModeBottomSheet(
            schedule = schedule,
            onDismiss = { showCameraModeSheet = false },
            onSave = { mode ->
                viewModel.saveSchedule(schedule.copy(cameraMode = mode))
                showCameraModeSheet = false
            }
        )
    }
}
