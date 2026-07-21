package com.safenest.parent.ui.schedule

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.safenest.parent.data.model.schedule.MonitoringSchedule

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeRangePickerDialog(
    schedule: MonitoringSchedule,
    onDismiss: () -> Unit,
    onSave: (startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) -> Unit
) {
    var startHour by remember { mutableStateOf(schedule.startHour) }
    var startMinute by remember { mutableStateOf(schedule.startMinute) }
    var endHour by remember { mutableStateOf(schedule.endHour) }
    var endMinute by remember { mutableStateOf(schedule.endMinute) }
    
    val isError = startHour == endHour && startMinute == endMinute

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Text("Select Time Range", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(text = String.format("Preview: %02d:%02d - %02d:%02d", startHour, startMinute, endHour, endMinute))
            if (isError) {
                Text("Start and end time cannot be equal", color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                // Mocking NumberPicker with OutlinedTextField for Compose simplicity
                OutlinedTextField(
                    value = startHour.toString(),
                    onValueChange = { startHour = it.toIntOrNull() ?: startHour },
                    label = { Text("Start Hour") },
                    modifier = Modifier.weight(1f).padding(4.dp)
                )
                OutlinedTextField(
                    value = endHour.toString(),
                    onValueChange = { endHour = it.toIntOrNull() ?: endHour },
                    label = { Text("End Hour") },
                    modifier = Modifier.weight(1f).padding(4.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Button(onClick = { if (!isError) onSave(startHour, startMinute, endHour, endMinute) }) { Text("OK") }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
