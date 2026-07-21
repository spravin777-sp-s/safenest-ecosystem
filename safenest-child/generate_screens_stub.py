import os

base_dir = '/data/data/com.termux/files/home/safenest-ecosystem-local/safenest-child/app/src/main/java/com/safenest/child/presentation/dataviewer'
os.makedirs(base_dir, exist_ok=True)

colors = """
package com.safenest.child.presentation.dataviewer

import androidx.compose.ui.graphics.Color

val DeepNavy = Color(0xFF0A0E1A)
val GlassCard = Color.White.copy(alpha = 0.10f)
val GlassBorder = Color.White.copy(alpha = 0.06f)
val BluePrimary = Color(0xFF2979FF)
val SuccessGreen = Color(0xFF00E676)
val AlertAmber = Color(0xFFFFAB40)
val DangerRed = Color(0xFFFF1744)
val PrimaryText = Color(0xFFE8EAF6)
val SecondaryText = Color(0xFFB0BEC5)
"""

with open(f'{base_dir}/DataViewerColors.kt', 'w') as f:
    f.write(colors)

screens = {
    'MessagesViewerScreen.kt': """package com.safenest.child.presentation.dataviewer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.child.core.data.local.database.SafeNestDatabase
import com.safenest.child.core.data.local.entity.MessageEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import androidx.compose.ui.Alignment

@HiltViewModel
class MessagesViewModel @Inject constructor(
    private val db: SafeNestDatabase
) : ViewModel() {
    val messages: StateFlow<List<MessageEntity>> = db.messageDao()
        .getAllFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@Composable
fun MessagesViewerScreen(viewModel: MessagesViewModel) {
    val messages by viewModel.messages.collectAsState(initial = emptyList())
    if (messages.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No messages found", color = PrimaryText)
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            items(messages) { msg ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = GlassCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "From: ${msg.senderName ?: msg.senderId}", color = PrimaryText)
                        Text(text = msg.text.take(80), color = SecondaryText)
                    }
                }
            }
        }
    }
}
""",
    'AppSessionsViewerScreen.kt': """package com.safenest.child.presentation.dataviewer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.child.core.data.local.database.SafeNestDatabase
import com.safenest.child.core.data.local.entity.SessionEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import androidx.compose.ui.Alignment

@HiltViewModel
class AppSessionsViewModel @Inject constructor(
    private val db: SafeNestDatabase
) : ViewModel() {
    val sessions: StateFlow<List<SessionEntity>> = db.sessionDao()
        .getAllFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@Composable
fun AppSessionsViewerScreen(viewModel: AppSessionsViewModel) {
    val sessions by viewModel.sessions.collectAsState(initial = emptyList())
    if (sessions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No sessions found", color = PrimaryText)
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            items(sessions) { session ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = GlassCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = session.packageName, color = PrimaryText)
                        Text(text = "${session.durationSeconds}s", color = SecondaryText)
                    }
                }
            }
        }
    }
}
""",
'DataViewerDashboard.kt': """package com.safenest.child.presentation.dataviewer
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
"""
}

# Generate the other screens using a template loop
template = """package com.safenest.child.presentation.dataviewer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.child.core.data.local.database.SafeNestDatabase
import com.safenest.child.core.data.local.entity.{entity}
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import androidx.compose.ui.Alignment

@HiltViewModel
class {prefix}ViewModel @Inject constructor(
    private val db: SafeNestDatabase
) : ViewModel() {
    val items: StateFlow<List<{entity}>> = db.{dao}Dao()
        .getAllFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@Composable
fun {prefix}ViewerScreen(viewModel: {prefix}ViewModel) {
    val items by viewModel.items.collectAsState(initial = emptyList())
    if (items.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No {prefix} found", color = PrimaryText)
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            items(items) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = GlassCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Item ID: ${item.id}", color = PrimaryText)
                    }
                }
            }
        }
    }
}
"""

mappings = [
    ('Location', 'LocationEntity', 'location'),
    ('CallLog', 'CallEntity', 'call'),
    ('WebHistory', 'WebHistoryEntity', 'webHistory'),
    ('Searches', 'SearchEntity', 'search'),
    ('DeviceEvents', 'DeviceEventEntity', 'deviceEvent'),
    ('Clipboard', 'ClipboardEntity', 'clipboard'),
    ('MediaQueue', 'MediaUploadQueueEntity', 'mediaUploadQueue'),
    ('SosEvents', 'SosEventEntity', 'sosEvent'),
    ('MonitoringRecords', 'MonitoringRecordEntity', 'monitoringRecord'),
    ('Alerts', 'AlertEntity', 'alert'),
    ('KeywordHits', 'KeywordHitEntity', 'keywordHit'),
    ('GeofenceEvents', 'GeofenceEventEntity', 'geofenceEvent')
]

for prefix, entity, dao in mappings:
    screens[f'{prefix}ViewerScreen.kt'] = template.replace('{prefix}', prefix).replace('{entity}', entity).replace('{dao}', dao)
for filename, content in screens.items():
    with open(f'{base_dir}/{filename}', 'w') as f:
        f.write(content)

print("Generated screens successfully.")
