package com.safenest.parent.ui.schedule

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.safenest.parent.data.model.schedule.MonitoringSchedule

enum class CameraMode(val description: String) { 
    FRONT_ONLY("Front Camera Only"), 
    BACK_ONLY("Back Camera Only"), 
    DUAL("Dual Camera"), 
    ALTERNATING("Alternating") 
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraModeBottomSheet(
    schedule: MonitoringSchedule,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var selectedMode by remember { 
        mutableStateOf(
            CameraMode.values().find { it.name == schedule.cameraMode } ?: CameraMode.DUAL
        ) 
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Text("Select Camera Mode", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            
            CameraMode.values().forEach { mode ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = (mode == selectedMode),
                            onClick = { selectedMode = mode }
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = (mode == selectedMode),
                        onClick = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = mode.description)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Button(onClick = { onSave(selectedMode.name) }) { Text("OK") }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
