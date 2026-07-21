package com.safenest.parent.presentation.device

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.data.models.ChildStatus

@Composable
fun DeviceHealthScreen(
  viewModel: DeviceViewModel = hiltViewModel()
) {
  val status by viewModel.liveStatus.collectAsState()

  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Text("Device Health", style = MaterialTheme.typography.headlineMedium)

    DeviceStatusCard(
      title = "Battery",
      value = "${status.batteryLevel}%",
      subtitle = if (status.batteryCharging) "Charging" else "Not Charging",
      icon = Icons.Default.BatteryFull
    )

    DeviceStatusCard(
      title = "Network",
      value = status.networkType.ifEmpty { "Unknown" },
      subtitle = status.wifiName.ifEmpty { "No Wi-Fi" },
      icon = Icons.Default.Wifi
    )

    DeviceStatusCard(
      title = "Screen",
      value = if (status.screenOn) "ON" else "OFF",
      subtitle = "Current App: ${status.currentApp.ifEmpty { "None" }}",
      icon = Icons.Default.PhoneAndroid
    )
  }
}

@Composable
fun DeviceStatusCard(title: String, value: String, subtitle: String, icon: ImageVector) {
    com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 0.dp) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge)
                Text(value, style = MaterialTheme.typography.headlineSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}