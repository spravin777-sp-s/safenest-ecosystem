package com.safenest.child.presentation.dataviewer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.safenest.child.ui.components.automatedSemantics
import com.safenest.child.ui.components.minimumTouchTarget
import com.safenest.child.ui.components.scalePressEffect
import com.safenest.child.ui.components.staggeredListEnter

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
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth()
                        .height(100.dp)
                        .minimumTouchTarget()
                        .staggeredListEnter(index = i)
                        .scalePressEffect(onClick = { onNavigateToScreen(screens[i]) })
                        .automatedSemantics(
                            label = "Open ${screens[i]} data viewer",
                            role = Role.Button,
                            onClick = { onNavigateToScreen(screens[i]) }
                        ),
                    colors = CardDefaults.cardColors(containerColor = GlassCard)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(screens[i], color = PrimaryText)
                    }
                }
            }
        }
    }
}
