package com.safenest.parent.ui.schedule

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.safenest.parent.data.model.schedule.FrequencyOption
import com.safenest.parent.data.model.schedule.MonitoringSchedule

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrequencyPickerBottomSheet(
    schedule: MonitoringSchedule,
    onDismiss: () -> Unit,
    onSave: (FrequencyOption, Int) -> Unit
) {
    var selectedOption by remember { mutableStateOf(schedule.frequencyOption) }
    var customMinutes by remember { mutableStateOf(schedule.customIntervalMinutes.toString()) }
    
    val isValidCustom = customMinutes.toIntOrNull()?.let { it in 5..1440 } ?: false

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Text("Select Frequency", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            
            FrequencyOption.values().forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = (option == selectedOption),
                            onClick = { selectedOption = option }
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = (option == selectedOption),
                        onClick = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = option.displayName)
                }
            }
            
            if (selectedOption == FrequencyOption.CUSTOM) {
                OutlinedTextField(
                    value = customMinutes,
                    onValueChange = { customMinutes = it },
                    label = { Text("Custom Interval (minutes)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    isError = !isValidCustom,
                    supportingText = { Text("5 to 1440 minutes") }
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Button(
                    onClick = { 
                        if (selectedOption != FrequencyOption.CUSTOM || isValidCustom) {
                            onSave(selectedOption, customMinutes.toIntOrNull() ?: 30)
                        }
                    },
                    enabled = selectedOption != FrequencyOption.CUSTOM || isValidCustom
                ) { Text("OK") }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
