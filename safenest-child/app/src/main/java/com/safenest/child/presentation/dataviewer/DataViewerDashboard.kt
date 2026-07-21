package com.safenest.child.presentation.dataviewer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment

@Composable
fun DataViewerDashboard(onNavigateToScreen: (String) -> Unit) {
    val screens = listOf(
        "Messages", "AppSessions", "Locations", "Calls", "WebHistory",
        "Searches", "DeviceEvents", "Clipboard", "MediaQueue", "SosEvents",
        "MonitoringRecords", "Alerts", "KeywordHits", "GeofenceEvents"
    )
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("📊 Data Viewer", style = MaterialTheme.typography.headlineMedium, color = PrimaryText)
        Text("All locally stored data", style = MaterialTheme.typography.bodyMedium, color = SecondaryText)
        Spacer(modifier = Modifier.height(16.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.fillMaxSize()) {
            items(screens.size) { i ->
                Card(
                    modifier = Modifier.padding(8.dp).fillMaxWidth().height(100.dp),
                    colors = CardDefaults.cardColors(containerColor = GlassCard),
                    onClick = { onNavigateToScreen(screens[i]) }
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(screens[i], color = PrimaryText)
                    }
                }
            }
        }
    }
}
