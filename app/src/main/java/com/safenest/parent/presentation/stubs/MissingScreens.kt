package com.safenest.parent.presentation.stubs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.*
import com.safenest.parent.data.remote.FirestoreDataSource
import com.safenest.parent.ui.components.*
import com.safenest.parent.ui.theme.*
import com.safenest.parent.utils.FormatUtils
import java.text.SimpleDateFormat
import java.util.*

// ─────────────────────────────────────────────────────────────────────────────
// CALLS
// ─────────────────────────────────────────────────────────────────────────────
@HiltViewModel
class CallsViewModel @Inject constructor(
    private val firestore: FirestoreDataSource,
    private val dataStore: ParentDataStore
) : ViewModel() {
    private val _childId = MutableStateFlow("")
    private val childId: String get() = _childId.value
    private val _calls = MutableStateFlow<List<Call>>(emptyList())
    val calls = _calls.asStateFlow()

    init {
        viewModelScope.launch {
            _childId.value = dataStore.getActiveChildId()
            val (loaded, _) = firestore.getCalls(childId, limit = 200)
            _calls.value = loaded
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImplementedCallsScreen(viewModel: CallsViewModel = hiltViewModel()) {
    val calls by viewModel.calls.collectAsState()
    var selectedCall by remember { mutableStateOf<Call?>(null) }
    val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Calls", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Text("${calls.size} recorded calls", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (calls.isEmpty()) {
                item { EmptyState(Icons.Default.Phone, "No calls recorded", "Recent calls will appear here.") }
            } else {
                items(calls, key = { it.id }) { call ->
                    val dirIcon = when (call.direction) {
                        "incoming" -> Icons.Default.CallReceived
                        "outgoing" -> Icons.Default.CallMade
                        else -> Icons.Default.CallMissed
                    }
                    val dirColor = when (call.direction) {
                        "incoming" -> GreenSuccess
                        "outgoing" -> BluePrimary
                        else -> RedDanger
                    }
                    GlassCard(padding = 16.dp, onClick = { selectedCall = call }) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(CircleShape).background(dirColor.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(dirIcon, contentDescription = call.direction, tint = dirColor, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    call.contactName.ifEmpty { call.contactNumber },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    "${call.direction.replaceFirstChar { it.uppercase() }} • ${fmt.format(Date(call.startTime))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                if (call.durationSeconds > 0) {
                                    val m = call.durationSeconds / 60
                                    val s = call.durationSeconds % 60
                                    Text("${m}m ${s}s", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = dirColor)
                                } else {
                                    Text("Missed", style = MaterialTheme.typography.labelMedium, color = RedDanger)
                                }
                                if (call.platform.isNotEmpty() && call.platform != "phone") {
                                    Text(call.platform, style = MaterialTheme.typography.labelSmall, color = TealInfo)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Call Detail Bottom Sheet
    if (selectedCall != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedCall = null },
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            val call = selectedCall!!
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val dirColor = when (call.direction) {
                    "incoming" -> GreenSuccess
                    "outgoing" -> BluePrimary
                    else -> RedDanger
                }
                Box(
                    modifier = Modifier.size(72.dp).clip(CircleShape).background(dirColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        call.contactName.take(1).uppercase().ifEmpty { "#" },
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = dirColor
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(call.contactName.ifEmpty { "Unknown" }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text(call.contactNumber, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(24.dp))

                // Detail info grid
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CallDetailPill(label = "Direction", value = call.direction.replaceFirstChar { it.uppercase() }, modifier = Modifier.weight(1f))
                    CallDetailPill(label = "Duration", value = if (call.durationSeconds > 0) FormatUtils.formatDuration(call.durationSeconds) else "Missed", modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CallDetailPill(label = "Platform", value = call.platform.ifEmpty { "Phone" }.replaceFirstChar { it.uppercase() }, modifier = Modifier.weight(1f))
                    CallDetailPill(label = "Time", value = fmt.format(Date(call.startTime)), modifier = Modifier.weight(1f))
                }
                if (call.recordingUrl.isNotEmpty()) {
                    Spacer(Modifier.height(20.dp))
                    GlassCard(padding = 16.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Mic, contentDescription = null, tint = PurpleAI)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Call Recording", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                                Text("Tap to listen", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun CallDetailPill(label: String, value: String, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier, padding = 14.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }
    }
}


// ─────────────────────────────────────────────────────────────────────────────
// INSTALLED APPS
// ─────────────────────────────────────────────────────────────────────────────
@HiltViewModel
class InstalledAppsViewModel @Inject constructor(
    private val firestore: FirestoreDataSource,
    private val dataStore: ParentDataStore
) : ViewModel() {
    private val _childId = MutableStateFlow("")
    private val childId: String get() = _childId.value
    private val _apps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val apps = _apps.asStateFlow()
    private val _search = MutableStateFlow("")
    val search = _search.asStateFlow()

    init {
        viewModelScope.launch {
            _childId.value = dataStore.getActiveChildId()
            _apps.value = firestore.getInstalledApps(childId)
        }
    }
    fun setSearch(q: String) { _search.value = q }
}

@Composable
fun ImplementedInstalledAppsScreen(viewModel: InstalledAppsViewModel = hiltViewModel()) {
    val apps by viewModel.apps.collectAsState()
    val search by viewModel.search.collectAsState()
    val filtered = apps.filter {
        search.isEmpty() || it.appName.contains(search, ignoreCase = true) || it.packageName.contains(search, ignoreCase = true)
    }.sortedBy { it.appName }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Installed Apps", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text("${filtered.size} apps", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        OutlinedTextField(
            value = search,
            onValueChange = viewModel::setSearch,
            placeholder = { Text("Search apps...") },
            leadingIcon = { Icon(Icons.Default.Search, "Search") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (filtered.isEmpty()) {
                item { EmptyState(Icons.Default.Apps, "No apps loaded", "Installed apps will appear here.") }
            } else {
                items(filtered, key = { it.packageName }) { app ->
                    GlassCard(padding = 14.dp) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            if (app.appIconUrl.isNotEmpty()) {
                                AsyncImage(
                                    model = app.appIconUrl,
                                    contentDescription = app.appName,
                                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(BluePrimary.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Android, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(28.dp))
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.appName.ifEmpty { app.packageName }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                                Text(app.packageName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                if (app.version.isNotEmpty()) {
                                    Text("v${app.version}", style = MaterialTheme.typography.labelSmall, color = TealInfo)
                                }
                            }
                            if (app.isBlocked) {
                                Surface(shape = RoundedCornerShape(8.dp), color = RedDanger.copy(alpha = 0.1f)) {
                                    Text("Blocked", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = RedDanger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ─────────────────────────────────────────────────────────────────────────────
// GEOFENCES
// ─────────────────────────────────────────────────────────────────────────────
@HiltViewModel
class GeofenceViewModel @Inject constructor(
    private val firestore: FirestoreDataSource,
    private val dataStore: ParentDataStore
) : ViewModel() {
    private val _childId = MutableStateFlow("")
    private val childId: String get() = _childId.value
    private val _geofences = MutableStateFlow<List<GeofenceData>>(emptyList())
    val geofences: StateFlow<List<GeofenceData>> = _geofences.asStateFlow()

    init {
        viewModelScope.launch {
            val id = dataStore.getActiveChildId()
            _childId.value = id
            firestore.observeGeofences(id).collect { _geofences.value = it }
        }
    }

    fun saveGeofence(geo: GeofenceData) {
        viewModelScope.launch {
            try { firestore.addGeofence(childId, geo) } catch (e: Exception) { /* log */ }
        }
    }
    fun deleteGeofence(geoId: String) {
        viewModelScope.launch {
            try { firestore.deleteGeofence(childId, geoId) } catch (e: Exception) { /* log */ }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImplementedGeofenceScreen(viewModel: GeofenceViewModel = hiltViewModel()) {
    val zones by viewModel.geofences.collectAsState()
    var showAddSheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Geofences", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Text("${zones.size} safe zones defined", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (zones.isEmpty()) {
                item {
                    EmptyState(Icons.Default.Map, "No geofences", "Add safe zones to be notified when your child enters or leaves.")
                }
            } else {
                items(zones, key = { it.id }) { zone ->
                    GlassCard(padding = 16.dp) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(BluePrimary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Map, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(26.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(zone.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                                Text("${zone.radiusMeters.toInt()}m radius • ${zone.type.ifEmpty { "Custom" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (zone.alertOnEnter) Text("↗ Enter Alert", style = MaterialTheme.typography.labelSmall, color = GreenSuccess)
                                    if (zone.alertOnExit) Text("↙ Exit Alert", style = MaterialTheme.typography.labelSmall, color = OrangeWarning)
                                }
                            }
                            Switch(
                                checked = zone.isActive,
                                onCheckedChange = { /* toggle */ },
                                colors = SwitchDefaults.colors(checkedThumbColor = BluePrimary, checkedTrackColor = BluePrimary.copy(alpha = 0.3f))
                            )
                        }
                    }
                }
            }
        }

        // FAB to add geofence
        FloatingActionButton(
            onClick = { showAddSheet = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = BluePrimary,
            contentColor = androidx.compose.ui.graphics.Color.White,
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, contentDescription = "Add Geofence")
                Spacer(Modifier.width(8.dp))
                Text("Add Zone", fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showAddSheet) {
        AddGeofenceBottomSheet(
            onDismiss = { showAddSheet = false },
            onSave = { geo ->
                viewModel.saveGeofence(geo)
                showAddSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGeofenceBottomSheet(onDismiss: () -> Unit, onSave: (GeofenceData) -> Unit) {
    var name by remember { mutableStateOf("") }
    var radius by remember { mutableStateOf(200f) }
    var alertEnter by remember { mutableStateOf(true) }
    var alertExit by remember { mutableStateOf(true) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
            Text("Add Safe Zone", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Zone Name (e.g. Home, School)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )
            Spacer(Modifier.height(20.dp))
            Text("Radius: ${radius.toInt()}m", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            Slider(
                value = radius,
                onValueChange = { radius = it },
                valueRange = 50f..2000f,
                colors = SliderDefaults.colors(thumbColor = BluePrimary, activeTrackColor = BluePrimary)
            )
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Alert on Enter", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                Switch(checked = alertEnter, onCheckedChange = { alertEnter = it }, colors = SwitchDefaults.colors(checkedThumbColor = BluePrimary))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Alert on Exit", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                Switch(checked = alertExit, onCheckedChange = { alertExit = it }, colors = SwitchDefaults.colors(checkedThumbColor = OrangeWarning))
            }
            Spacer(Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) { Text("Cancel") }
                Button(
                    onClick = {
                        onSave(GeofenceData(
                            id = java.util.UUID.randomUUID().toString(),
                            name = name,
                            radiusMeters = radius.toDouble(),
                            alertOnEnter = alertEnter,
                            alertOnExit = alertExit,
                            isActive = true
                        ))
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                ) { Text("Save Zone") }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}


// ─────────────────────────────────────────────────────────────────────────────
// SOS CENTER
// ─────────────────────────────────────────────────────────────────────────────
@HiltViewModel
class SosCenterViewModel @Inject constructor(
    private val firestore: FirestoreDataSource,
    private val dataStore: ParentDataStore
) : ViewModel() {
    private val _childId = MutableStateFlow("")
    private val childId: String get() = _childId.value
    private val _sosEvents = MutableStateFlow<List<SosEvent>>(emptyList())
    val sosEvents: StateFlow<List<SosEvent>> = _sosEvents.asStateFlow()

    init {
        viewModelScope.launch {
            val id = dataStore.getActiveChildId()
            _childId.value = id
            firestore.observeSosEvents(id).collect { _sosEvents.value = it }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImplementedSosCenterScreen(viewModel: SosCenterViewModel = hiltViewModel()) {
    val events by viewModel.sosEvents.collectAsState()
    var selectedEvent by remember { mutableStateOf<SosEvent?>(null) }
    val fmt = SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault())

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp)) {
            Column {
                Text("SOS Center", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text("${events.size} emergency events", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (events.isEmpty()) {
                item { EmptyState(Icons.Default.Warning, "No SOS events", "Emergency alerts triggered by your child will appear here.") }
            } else {
                items(events, key = { it.id }) { event ->
                    GlassCard(padding = 16.dp, onClick = { selectedEvent = event }) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(RedDanger.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🚨", fontSize = 22.sp)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Emergency Alert", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = RedDanger)
                                if (event.address.isNotEmpty()) {
                                    Text(event.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                                Text(FormatUtils.formatRelativeTime(event.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            }
                            if (event.resolvedAt != null) {
                                Surface(shape = RoundedCornerShape(8.dp), color = GreenSuccess.copy(alpha = 0.1f)) {
                                    Text("Resolved", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = GreenSuccess, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = SecondaryText)
                            }
                        }
                    }
                }
            }
        }
    }

    // SOS Detail Bottom Sheet
    if (selectedEvent != null) {
        val event = selectedEvent!!
        ModalBottomSheet(
            onDismissRequest = { selectedEvent = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🚨", fontSize = 28.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("SOS Event Details", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = RedDanger)
                        Text(fmt.format(Date(event.timestamp)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(20.dp))

                if (event.address.isNotEmpty()) {
                    GlassCard(padding = 14.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = RedDanger)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Location", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(event.address, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassCard(modifier = Modifier.weight(1f), padding = 14.dp) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text("Latitude", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("%.4f".format(event.latitude), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                    GlassCard(modifier = Modifier.weight(1f), padding = 14.dp) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text("Longitude", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("%.4f".format(event.longitude), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                GlassCard(padding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = if (event.resolvedAt != null) GreenSuccess else OrangeWarning)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Status", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(if (event.resolvedAt != null) "Resolved at ${fmt.format(Date(event.resolvedAt!!))}" else "Active / Unresolved", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }

                if (event.audioUrl.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    GlassCard(padding = 14.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Mic, contentDescription = null, tint = PurpleAI)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Ambient Audio", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Tap to play recording", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { selectedEvent = null },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                ) { Text("Close") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}


// ─────────────────────────────────────────────────────────────────────────────
// SCHEDULES
// ─────────────────────────────────────────────────────────────────────────────
@HiltViewModel
class SchedulesViewModel @Inject constructor(
    private val firestore: FirestoreDataSource,
    private val dataStore: ParentDataStore
) : ViewModel() {
    private val _childId = MutableStateFlow("")
    private val childId: String get() = _childId.value
    private val _rules = MutableStateFlow<ScreenTimeRules?>(null)
    val rules: StateFlow<ScreenTimeRules?> = _rules.asStateFlow()

    init {
        viewModelScope.launch {
            val id = dataStore.getActiveChildId()
            _childId.value = id
            firestore.observeScreenTimeRules(id).collect { _rules.value = it }
        }
    }

    fun saveRules(updated: ScreenTimeRules) {
        viewModelScope.launch {
            try { firestore.updateScreenTimeRules(childId, updated) } catch (e: Exception) { /* log */ }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImplementedSchedulesScreen(viewModel: SchedulesViewModel = hiltViewModel()) {
    val rules by viewModel.rules.collectAsState()
    var showAddSheet by remember { mutableStateOf(false) }
    var editType by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Schedules", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text("Control device access times", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Bedtime Mode Card
            item {
                GlassCard(padding = 18.dp, onClick = { editType = "bedtime"; showAddSheet = true }) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(IndigoAnalytics.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) { Text("🌙", fontSize = 24.sp) }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Bedtime Mode", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            val status = if (rules?.bedtimeEnabled == true)
                                "Enabled: ${rules?.bedtimeStart ?: ""} – ${rules?.bedtimeEnd ?: ""}"
                            else "Disabled"
                            Text(status, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (rules?.bedtimeEnabled == true && rules?.bedtimeDays?.isNotEmpty() == true) {
                                Text("Days: ${rules!!.bedtimeDays.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = TealInfo)
                            }
                        }
                        Switch(
                            checked = rules?.bedtimeEnabled ?: false,
                            onCheckedChange = { on ->
                                rules?.let { viewModel.saveRules(it.copy(bedtimeEnabled = on)) }
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = IndigoAnalytics, checkedTrackColor = IndigoAnalytics.copy(alpha = 0.3f))
                        )
                    }
                }
            }

            // School Mode Card
            item {
                GlassCard(padding = 18.dp, onClick = { editType = "school"; showAddSheet = true }) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(GreenSuccess.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) { Text("🏫", fontSize = 24.sp) }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("School Mode", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            val status = if (rules?.schoolModeEnabled == true)
                                "Enabled: ${rules?.schoolStart ?: ""} – ${rules?.schoolEnd ?: ""}"
                            else "Disabled"
                            Text(status, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = rules?.schoolModeEnabled ?: false,
                            onCheckedChange = { on ->
                                rules?.let { viewModel.saveRules(it.copy(schoolModeEnabled = on)) }
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = GreenSuccess, checkedTrackColor = GreenSuccess.copy(alpha = 0.3f))
                        )
                    }
                }
            }

            // Daily Limit Card
            item {
                GlassCard(padding = 18.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(OrangeWarning.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Default.Timer, contentDescription = null, tint = OrangeWarning, modifier = Modifier.size(28.dp)) }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily Screen Limit", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            val limit = rules?.dailyLimitSeconds ?: 0
                            Text(if (limit > 0) FormatUtils.formatDuration(limit) + " / day" else "No daily limit set", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = SecondaryText)
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (showAddSheet && rules != null) {
        EditScheduleSheet(
            type = editType,
            rules = rules!!,
            onDismiss = { showAddSheet = false },
            onSave = { updated ->
                viewModel.saveRules(updated)
                showAddSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScheduleSheet(type: String, rules: ScreenTimeRules, onDismiss: () -> Unit, onSave: (ScreenTimeRules) -> Unit) {
    var startTime by remember { mutableStateOf(if (type == "bedtime") rules.bedtimeStart else rules.schoolStart) }
    var endTime by remember { mutableStateOf(if (type == "bedtime") rules.bedtimeEnd else rules.schoolEnd) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
            Text(
                if (type == "bedtime") "Edit Bedtime Mode" else "Edit School Mode",
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = startTime,
                onValueChange = { startTime = it },
                label = { Text("Start Time (e.g. 22:00)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Schedule, null) }
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = endTime,
                onValueChange = { endTime = it },
                label = { Text("End Time (e.g. 07:00)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Schedule, null) }
            )
            Spacer(Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) { Text("Cancel") }
                Button(
                    onClick = {
                        val updated = if (type == "bedtime")
                            rules.copy(bedtimeEnabled = true, bedtimeStart = startTime, bedtimeEnd = endTime)
                        else
                            rules.copy(schoolModeEnabled = true, schoolStart = startTime, schoolEnd = endTime)
                        onSave(updated)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                ) { Text("Save") }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
