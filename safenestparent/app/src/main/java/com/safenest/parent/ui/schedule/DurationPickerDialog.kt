package com.safenest.parent.ui.schedule

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.safenest.parent.data.model.schedule.MonitoringSchedule
import com.safenest.parent.data.model.schedule.MonitoringType

@Composable
fun DurationPickerDialog(
    schedule: MonitoringSchedule,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var customSeconds by remember { mutableStateOf(schedule.durationSeconds.toString()) }
    val isValid = customSeconds.toIntOrNull()?.let { 
        if (schedule.type == MonitoringType.SCREEN_RECORDING) it in 5..300 else it >= 5 
    } ?: false

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Duration") },
        text = {
            Column {
                val presets = listOf(10, 30, 60, 120, 300)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    presets.forEach { sec ->
                        OutlinedButton(onClick = { customSeconds = sec.toString() }) {
                            Text("${sec}s")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = customSeconds,
                    onValueChange = { customSeconds = it },
                    label = { Text("Duration (seconds)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = !isValid,
                    supportingText = { 
                        if (schedule.type == MonitoringType.SCREEN_RECORDING) {
                            Text("Max 5 minutes (300 seconds)")
                        }
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (isValid) onSave(customSeconds.toIntOrNull() ?: 30) },
                enabled = isValid
            ) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
