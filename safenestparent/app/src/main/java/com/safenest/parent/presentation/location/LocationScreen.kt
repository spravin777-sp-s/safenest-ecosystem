package com.safenest.parent.presentation.location

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import com.safenest.parent.ui.components.minimumTouchTarget
import com.safenest.parent.ui.components.scalePressEffect
import com.safenest.parent.ui.components.automatedSemantics
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.data.models.ChildStatus
import com.safenest.parent.data.models.GeofenceData
import com.safenest.parent.presentation.models.LocationStop
import com.safenest.parent.ui.components.LatLng
import com.safenest.parent.ui.components.OsmMapView
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationScreen(
  lat: Double? = null,
  lng: Double? = null,
  viewModel: LocationViewModel = hiltViewModel()
) {
  val liveStatus by viewModel.liveStatus.collectAsState()
  val geofences by viewModel.geofences.collectAsState()
  val locationHistory by viewModel.locationHistory.collectAsState()
  val stops by viewModel.stops.collectAsState()
  val totalDistance by viewModel.totalDistanceKm.collectAsState()

  val scope = rememberCoroutineScope()
  var showGeofenceDialog by remember { mutableStateOf(false) }
  val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
  var showBottomSheet by remember { mutableStateOf(true) }

  val mapCenter = remember(liveStatus, lat, lng) {
    if (lat != null && lng != null) {
      LatLng(lat, lng)
    } else if (liveStatus.latitude != 0.0) {
      LatLng(liveStatus.latitude, liveStatus.longitude)
    } else {
      null
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    // Full screen OSMDroid map (FREE — no API key)
    OsmMapView(
      modifier = Modifier.fillMaxSize(),
      childLocation = mapCenter,
      locationHistory = locationHistory.map { LatLng(it.latitude, it.longitude) },
      geofences = geofences
    )

    // Speed badge (top center)
    if (liveStatus.speed > 0.5) {
      SpeedBadge(
        speedKmh = liveStatus.speed * 3.6,
        modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp)
      )
    }

    // Last update badge (top left)
    LastUpdateBadge(
      updatedAt = liveStatus.locationUpdatedAt,
      accuracy = liveStatus.accuracy,
      modifier = Modifier.align(Alignment.TopStart).padding(top = 16.dp, start = 16.dp)
    )

    // Bottom sheet
    if (showBottomSheet) {
      ModalBottomSheet(
        onDismissRequest = { showBottomSheet = false },
        sheetState = bottomSheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() }
      ) {
        LocationBottomSheetContent(
          status = liveStatus,
          stops = stops,
          geofences = geofences,
          totalDistanceKm = totalDistance,
          onAddGeofence = { showGeofenceDialog = true },
          onToggleGeofence = { id, active -> scope.launch { viewModel.toggleGeofence(id, active) } },
          onDeleteGeofence = { id -> scope.launch { viewModel.deleteGeofence(id) } }
        )
      }
    }
  }

  if (showGeofenceDialog) {
    AddGeofenceDialog(
      currentLat = liveStatus.latitude,
      currentLng = liveStatus.longitude,
      onConfirm = { zone ->
        scope.launch { viewModel.addGeofence(zone) }
        showGeofenceDialog = false
      },
      onDismiss = { showGeofenceDialog = false }
    )
  }
}

@Composable
fun SpeedBadge(speedKmh: Double, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Text(
            text = String.format("%.1f km/h", speedKmh),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun LastUpdateBadge(updatedAt: Long, accuracy: Double, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            val timeString = if (updatedAt > 0) {
                val diff = (System.currentTimeMillis() - updatedAt) / 60000
                if (diff < 1) "Just now" else "$diff min ago"
            } else "Unknown"
            Text("Updated: $timeString", style = MaterialTheme.typography.bodySmall)
            Text(String.format("Accuracy: %.0fm", accuracy), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun LocationBottomSheetContent(
    status: ChildStatus,
    stops: List<LocationStop>,
    geofences: List<GeofenceData>,
    totalDistanceKm: Double,
    onAddGeofence: () -> Unit,
    onToggleGeofence: (String, Boolean) -> Unit,
    onDeleteGeofence: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                TabRowDefaults.Indicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = MaterialTheme.colorScheme.primary
                )
            },
            divider = {}
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Location History") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Safe Zones") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedTab == 0) {
            Text("Total distance today: ${String.format("%.1f km", totalDistanceKm)}", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(16.dp))
            
            if (stops.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("No stops detected today.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn {
                    itemsIndexed(stops, key = { index, _ -> index }) { index, stop ->
                        com.safenest.parent.ui.components.AnimatedListItem(index = index) {
                            com.safenest.parent.ui.components.GlassCard(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).scalePressEffect(),
                                padding = 12.dp
                            ) {
                                Column {
                                    Text(stop.address.ifEmpty { "Unknown Location" }, style = MaterialTheme.typography.titleMedium, color = com.safenest.parent.ui.theme.PrimaryText)
                                    Text("Stopped for ${stop.durationMinutes} mins", style = MaterialTheme.typography.bodySmall, color = com.safenest.parent.ui.theme.SecondaryText)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Active Safe Zones", style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onAddGeofence) {
                    Icon(Icons.Default.Add, "Add Safe Zone")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            
            if (geofences.isEmpty()) {
                com.safenest.parent.ui.components.EmptyGeofencesState(onAddGeofence = onAddGeofence)
            } else {
                LazyColumn {
                    items(geofences, key = { it.id }) { zone ->
                        com.safenest.parent.ui.components.GlassCard(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            padding = 16.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(zone.name, style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                                    Text("Radius: ${zone.radiusMeters.toInt()}m", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = zone.isActive,
                                    onCheckedChange = { onToggleGeofence(zone.id, it) },
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                IconButton(onClick = { onDeleteGeofence(zone.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = com.safenest.parent.ui.theme.RedDanger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddGeofenceDialog(
    currentLat: Double,
    currentLng: Double,
    onConfirm: (GeofenceData) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var radius by remember { mutableStateOf("200") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Geofence") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Zone Name (e.g. School)") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = radius,
                    onValueChange = { if(it.all { char -> char.isDigit() }) radius = it },
                    label = { Text("Radius (meters)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    val r = radius.toDoubleOrNull() ?: 200.0
                    onConfirm(GeofenceData(
                        name = name, 
                        latitude = currentLat, 
                        longitude = currentLng, 
                        radiusMeters = r,
                        type = "custom",
                        isActive = true,
                        alertOnEnter = true,
                        alertOnExit = true,
                        color = "#0A84FF"
                    )) 
                },
                enabled = name.isNotBlank() && radius.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}