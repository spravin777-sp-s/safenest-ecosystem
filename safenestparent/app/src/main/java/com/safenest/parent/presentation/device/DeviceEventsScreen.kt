package com.safenest.parent.presentation.device

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.data.models.DeviceEvent
import com.safenest.parent.ui.components.EmptyState
import com.safenest.parent.ui.components.GlassCard
import com.safenest.parent.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceEventsScreen(
  viewModel: DeviceEventsViewModel = hiltViewModel()
) {
  val events by viewModel.events.collectAsState()
  val isLoading by viewModel.isLoading.collectAsState()

  Column(modifier = Modifier.fillMaxSize()) {
    LargeTopAppBar(
      title = {
        Column {
          Text("Device Events", style = MaterialTheme.typography.headlineMedium)
          Text("${events.size} events", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    )

    when {
      isLoading -> {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = BluePrimary)
        }
      }
      events.isEmpty() -> {
        EmptyState(
          icon = Icons.Default.PhoneAndroid,
          title = "No device events",
          subtitle = "SIM changes, VPN detection, reboots will appear here"
        )
      }
      else -> {
        LazyColumn(
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(events, key = { it.id }) { event ->
            DeviceEventCard(event = event)
          }
        }
      }
    }
  }
}

@Composable
fun DeviceEventCard(event: DeviceEvent) {
  val format = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())

  val eventColor = when (event.type) {
    "sim_change", "vpn_detected", "agent_tampered" -> RedDanger
    "airplane_mode", "reboot", "low_battery" -> OrangeWarning
    "charging_started", "charging_stopped" -> GreenSuccess
    else -> BluePrimary
  }

  val eventIcon = when (event.type) {
    "sim_change" -> "📱"
    "vpn_detected" -> "🔒"
    "airplane_mode" -> "✈️"
    "reboot" -> "🔄"
    "low_battery" -> "🪫"
    "charging_started" -> "⚡"
    "charging_stopped" -> "🔌"
    "screenshot_detected" -> "📸"
    "storage_full" -> "💾"
    "agent_tampered" -> "⚠️"
    else -> "📋"
  }

  GlassCard(padding = 14.dp) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top
    ) {
      Box(
        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
          .background(eventColor.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) {
        Text(eventIcon, fontSize = 20.sp)
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          event.type.replace("_", " ").replaceFirstChar { it.uppercase() },
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
//         event.detail.forEach { (key, value) ->
          Text(
            "$key: $value",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          format.format(Date(event.timestamp)),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.outline
        )
      }
    }
  }
// }
