package com.safenest.parent.presentation.locationhistory

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.presentation.activity.DateNavigator
import com.safenest.parent.ui.components.EmptyState
import com.safenest.parent.ui.components.GlassCard
import com.safenest.parent.ui.components.LatLng
import com.safenest.parent.ui.components.LiquidGlassWrapper
import com.safenest.parent.ui.components.OsmMapView
import com.safenest.parent.ui.theme.RedDanger
import com.safenest.parent.utils.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationHistoryScreen(viewModel: LocationHistoryViewModel = hiltViewModel()) {
    val currentDate by viewModel.currentDate.collectAsState()
    val locations by viewModel.locations.collectAsState()
    val stops by viewModel.stops.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    
        Column(modifier = Modifier.fillMaxSize()) {
            DateNavigator(
                selectedDate = currentDate,
                onDateSelected = { viewModel.setDate(it) }
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (locations.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.LocationOn,
                    title = "No location data",
                    subtitle = "There is no location history for this date."
                )
            } else {
                // Map Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {
                    OsmMapView(
                        modifier = Modifier.fillMaxSize(),
                        childLocation = null,
                        locationHistory = locations.map { LatLng(it.latitude, it.longitude) },
                        geofences = emptyList()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (stops.isNotEmpty()) {
                        item {
                            Text(
                                "Major Stops",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        items(stops) { stop ->
                            GlassCard(padding = 16.dp) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Place, contentDescription = null, tint = RedDanger)
                                    Spacer(Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            stop.address.ifEmpty { "Unknown Location" },
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            "${FormatUtils.formatTimeOnly(stop.arriveTime)} - ${FormatUtils.formatTimeOnly(stop.leaveTime)} (${stop.durationMinutes} mins)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        
                        item {
                            Spacer(Modifier.height(16.dp))
                        }
                    }

                    item {
                        Text(
                            "All Location Points",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    items(locations.reversed()) { loc ->
                        GlassCard(padding = 16.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(16.dp))
                                Column {
                                    Text(
                                        loc.address.ifEmpty { "Lat: ${String.format("%.4f", loc.latitude)}, Lng: ${String.format("%.4f", loc.longitude)}" },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        FormatUtils.formatTimeOnly(loc.timestamp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

}
