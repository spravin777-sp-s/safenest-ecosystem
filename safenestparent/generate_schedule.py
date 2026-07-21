import os

base_dir = r"C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent"

# 1. Add MonitoringSchedule to Models.kt
models_file = os.path.join(base_dir, "data", "models", "Models.kt")
with open(models_file, "r", encoding="utf-8") as f:
    models_content = f.read()

if "data class MonitoringSchedule" not in models_content:
    schedule_model = """
data class MonitoringSchedule(
    val featureId: String = "", // "ambient_sound", "dual_cam", "screen_record"
    val enabled: Boolean = false,
    val dayPattern: String = "every_day", // "every_day", "mon_fri", "sat_sun", "custom"
    val customDays: List<Int> = emptyList(), // 1 (Mon) to 7 (Sun)
    val startTime: String = "08:00", // "HH:mm"
    val endTime: String = "20:00", // "HH:mm"
    val frequencyMinutes: Int = 30, // 0 for continuous, or >0 for interval
    val durationMinutes: Int = 5,
    val lastUpdated: Long = 0L
) : Serializable
"""
    with open(models_file, "a", encoding="utf-8") as f:
        f.write(schedule_model)

# 2. Add functions to FirestoreDataSource.kt
firestore_file = os.path.join(base_dir, "data", "remote", "FirestoreDataSource.kt")
with open(firestore_file, "r", encoding="utf-8") as f:
    firestore_content = f.read()

if "fun getMonitoringSchedules" not in firestore_content:
    # insert before the last closing brace
    idx = firestore_content.rfind("}")
    if idx != -1:
        new_methods = """
    fun getMonitoringSchedules(childId: String): Flow<List<MonitoringSchedule>> = callbackFlow {
        val listener = firestore.collection(FirebaseConstants.COLLECTION_CHILDREN)
            .document(childId)
            .collection("monitoring_schedules")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val schedules = snapshot?.documents?.mapNotNull { it.toObject(MonitoringSchedule::class.java) } ?: emptyList()
                trySend(schedules)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveMonitoringSchedule(childId: String, schedule: MonitoringSchedule) {
        firestore.collection(FirebaseConstants.COLLECTION_CHILDREN)
            .document(childId)
            .collection("monitoring_schedules")
            .document(schedule.featureId)
            .set(schedule.copy(lastUpdated = System.currentTimeMillis()), SetOptions.merge())
            .await()
    }
"""
        firestore_content = firestore_content[:idx] + new_methods + "\n}\n"
        with open(firestore_file, "w", encoding="utf-8") as f:
            f.write(firestore_content)

# 3. Create ScheduledMonitoringViewModel.kt
viewmodel_dir = os.path.join(base_dir, "presentation", "schedule")
os.makedirs(viewmodel_dir, exist_ok=True)

viewmodel_code = """package com.safenest.parent.presentation.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.parent.data.models.MonitoringSchedule
import com.safenest.parent.data.remote.FirestoreDataSource
import com.safenest.parent.data.local.ParentDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScheduledMonitoringViewModel @Inject constructor(
    private val firestore: FirestoreDataSource,
    private val dataStore: ParentDataStore
) : ViewModel() {

    private val _schedules = MutableStateFlow<List<MonitoringSchedule>>(emptyList())
    val schedules: StateFlow<List<MonitoringSchedule>> = _schedules.asStateFlow()

    private var currentChildId: String = ""

    init {
        viewModelScope.launch {
            dataStore.activeChildId.collect { childId ->
                currentChildId = childId
                if (childId.isNotEmpty()) {
                    firestore.getMonitoringSchedules(childId).collect {
                        _schedules.value = it
                    }
                }
            }
        }
    }

    fun saveSchedule(schedule: MonitoringSchedule) {
        if (currentChildId.isEmpty()) return
        viewModelScope.launch {
            firestore.saveMonitoringSchedule(currentChildId, schedule)
        }
    }
    
    fun getScheduleFor(featureId: String): MonitoringSchedule {
        return _schedules.value.find { it.featureId == featureId } ?: MonitoringSchedule(featureId = featureId)
    }
}
"""
with open(os.path.join(viewmodel_dir, "ScheduledMonitoringViewModel.kt"), "w", encoding="utf-8") as f:
    f.write(viewmodel_code)

# 4. Create ScheduledMonitoringScreen.kt
screen_code = """package com.safenest.parent.presentation.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.data.models.MonitoringSchedule
import com.safenest.parent.ui.components.LiquidGlassWrapper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduledMonitoringScreen(
    viewModel: ScheduledMonitoringViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val schedules by viewModel.schedules.collectAsState()
    var selectedFeature by remember { mutableStateOf<String?>(null) }

    val features = listOf(
        Triple("ambient_sound", "Ambient Sound", "Record surround audio automatically"),
        Triple("dual_cam", "Dual Cam Video", "Record front and back camera automatically"),
        Triple("screen_record", "Screen Recording", "Capture screen activity automatically")
    )

    LiquidGlassWrapper {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Scheduled Monitoring") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            LazyColumn(
                contentPadding = padding,
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(features) { (id, title, desc) ->
                    val schedule = viewModel.getScheduleFor(id)
                    ScheduleFeatureCard(
                        title = title,
                        description = desc,
                        schedule = schedule,
                        onEdit = { selectedFeature = id },
                        onToggle = { 
                            viewModel.saveSchedule(schedule.copy(enabled = it))
                        }
                    )
                }
            }
        }

        selectedFeature?.let { featureId ->
            val title = features.find { it.first == featureId }?.second ?: "Schedule"
            EditScheduleSheet(
                title = title,
                schedule = viewModel.getScheduleFor(featureId),
                onDismiss = { selectedFeature = null },
                onSave = { 
                    viewModel.saveSchedule(it)
                    selectedFeature = null
                }
            )
        }
    }
}

@Composable
fun ScheduleFeatureCard(
    title: String,
    description: String,
    schedule: MonitoringSchedule,
    onEdit: () -> Unit,
    onToggle: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = schedule.enabled, onCheckedChange = onToggle)
            }
            if (schedule.enabled) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onEdit() }.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val patternText = when(schedule.dayPattern) {
                            "every_day" -> "Every Day"
                            "mon_fri" -> "Mon - Fri"
                            "sat_sun" -> "Sat - Sun"
                            else -> "Custom Days"
                        }
                        Text(patternText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("${schedule.startTime} - ${schedule.endTime}", style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.Default.Edit, "Edit Schedule", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScheduleSheet(
    title: String,
    schedule: MonitoringSchedule,
    onDismiss: () -> Unit,
    onSave: (MonitoringSchedule) -> Unit
) {
    var dayPattern by remember { mutableStateOf(schedule.dayPattern) }
    var startTime by remember { mutableStateOf(schedule.startTime) }
    var endTime by remember { mutableStateOf(schedule.endTime) }
    var frequency by remember { mutableStateOf(schedule.frequencyMinutes.toString()) }
    var duration by remember { mutableStateOf(schedule.durationMinutes.toString()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Edit $title", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            
            // Pattern
            Text("Day Pattern", style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("every_day" to "Every Day", "mon_fri" to "Mon-Fri", "sat_sun" to "Sat-Sun").forEach { (value, label) ->
                    FilterChip(
                        selected = dayPattern == value,
                        onClick = { dayPattern = value },
                        label = { Text(label) }
                    )
                }
            }

            // Time Range
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = { Text("Start Time") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = endTime,
                    onValueChange = { endTime = it },
                    label = { Text("End Time") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            // Frequency and Duration
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = frequency,
                    onValueChange = { frequency = it },
                    label = { Text("Interval (mins)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Duration (mins)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onSave(
                        schedule.copy(
                            dayPattern = dayPattern,
                            startTime = startTime,
                            endTime = endTime,
                            frequencyMinutes = frequency.toIntOrNull() ?: 30,
                            durationMinutes = duration.toIntOrNull() ?: 5
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Schedule")
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
"""
with open(os.path.join(viewmodel_dir, "ScheduledMonitoringScreen.kt"), "w", encoding="utf-8") as f:
    f.write(screen_code)

print("Scheduled Monitoring UI generated.")
