import sys

content = """package com.safenest.child.presentation.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.DeviceEventEntity
import com.safenest.child.core.data.local.entity.MessageEntity
import com.safenest.child.core.data.local.entity.SessionEntity
import com.safenest.child.ui.components.GlassCard
import com.safenest.child.ui.components.LiquidGlassWrapper
import com.safenest.child.ui.theme.BluePrimary
import com.safenest.child.ui.theme.PrimaryText
import com.safenest.child.ui.theme.SafeNestTheme
import com.safenest.child.ui.theme.SecondaryText
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
class ChildDataViewerActivity : ComponentActivity() {

    @Inject lateinit var dataStore: DataStoreManager
    @Inject lateinit var db: SafeNestDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val childPin = dataStore.getChildPinSync()

        setContent {
            SafeNestTheme {
                LiquidGlassWrapper {
                    var isAuthenticated by remember { mutableStateOf(childPin == null) }
                    var pinInput by remember { mutableStateOf("") }
                    var showPinError by remember { mutableStateOf(false) }

                    if (!isAuthenticated) {
                        PinEntryScreen(
                            pinInput = pinInput,
                            onPinChange = { pinInput = it },
                            onSubmit = {
                                if (pinInput == childPin) {
                                    isAuthenticated = true
                                } else {
                                    showPinError = true
                                    pinInput = ""
                                }
                            },
                            showError = showPinError
                        )
                    } else {
                        DataViewerScreen(db = db)
                    }
                }
            }
        }
    }
}

@Composable
fun PinEntryScreen(
    pinInput: String,
    onPinChange: (String) -> Unit,
    onSubmit: () -> Unit,
    showError: Boolean
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Lock,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = BluePrimary
        )
        Spacer(Modifier.height(24.dp))
        Text("Enter PIN to view data", style = MaterialTheme.typography.titleLarge, color = PrimaryText)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = pinInput,
            onValueChange = onPinChange,
            label = { Text("PIN") },
            modifier = Modifier.fillMaxWidth(),
            isError = showError,
            supportingText = if (showError) {{ Text("Incorrect PIN") }} else null,
            singleLine = true
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Text("Unlock")
        }
    }
}

@Composable
fun DataViewerScreen(db: SafeNestDatabase) {
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    if (selectedCategory == null) {
        val categories = listOf(
            Triple("messages", "SMS Log", Icons.Default.Email),
            Triple("sessions", "App Usage", Icons.Default.DateRange),
            Triple("battery", "Battery History", Icons.Default.Info)
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                "My Data",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = PrimaryText,
                modifier = Modifier.padding(16.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { (key, label, icon) ->
                    GlassCard(
                        onClick = { selectedCategory = key },
                        padding = 12.dp
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(icon, contentDescription = null, tint = BluePrimary)
                            Spacer(Modifier.width(12.dp))
                            Text(label, fontWeight = FontWeight.SemiBold, color = PrimaryText)
                        }
                    }
                }
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedCategory = null }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimaryText)
                }
                Text(
                    text = selectedCategory?.capitalize() ?: "",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryText,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                when (selectedCategory) {
                    "sessions" -> AppUsageFragment(db)
                    "messages" -> SmsLogFragment(db)
                    "battery" -> BatteryHistoryFragment(db)
                }
            }
        }
    }
}

@Composable
fun AppUsageFragment(db: SafeNestDatabase) {
    val sessions by db.sessionDao().getAllFlow().collectAsState(initial = emptyList())
    
    val usageMap = sessions.groupBy { it.appName.ifBlank { it.packageName } }
        .mapValues { entry -> entry.value.sumOf { it.durationSeconds } / 60 }
        .toList()
        .sortedByDescending { it.second }
        
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(usageMap) { (appName, minutes) ->
            GlassCard(padding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(appName, color = PrimaryText, fontWeight = FontWeight.SemiBold)
                    Text("$minutes min", color = SecondaryText)
                }
            }
        }
        if (usageMap.isEmpty()) {
            item {
                Text("No app usage recorded", color = SecondaryText, modifier = Modifier.padding(16.dp))
            }
        }
    }
}

@Composable
fun SmsLogFragment(db: SafeNestDatabase) {
    val messages by db.messageDao().getAllFlow().collectAsState(initial = emptyList())
    
    val format = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(messages) { msg ->
            GlassCard(padding = 12.dp) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(msg.contactName.ifBlank { "Unknown" }, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Text(format.format(Date(msg.timestamp)), color = SecondaryText, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(msg.messageText, color = PrimaryText, maxLines = 2)
                }
            }
        }
        if (messages.isEmpty()) {
            item {
                Text("No messages recorded", color = SecondaryText, modifier = Modifier.padding(16.dp))
            }
        }
    }
}

@Composable
fun BatteryHistoryFragment(db: SafeNestDatabase) {
    val events by db.deviceEventDao().getAllFlow().collectAsState(initial = emptyList())
    
    // In a real app we'd filter for type="battery" and parse detail to get %
    // Assuming detail contains the battery level as integer string for simplicity
    val batteryEvents = events.filter { it.type == "battery" || it.type == "low_battery" }
        .mapNotNull { 
            val level = it.detail.toIntOrNull() ?: 50 // default fallback
            it.timestamp to level
        }
        .sortedBy { it.first }
        
    if (batteryEvents.isEmpty()) {
        Text("No battery history recorded", color = SecondaryText, modifier = Modifier.padding(16.dp))
        return
    }
    
    val minTime = batteryEvents.minOf { it.first }
    val maxTime = batteryEvents.maxOf { it.first }
    val timeRange = (maxTime - minTime).coerceAtLeast(1)

    GlassCard(padding = 16.dp) {
        Column(modifier = Modifier.fillMaxWidth().height(200.dp)) {
            Text("Battery Level (Last 24h)", color = PrimaryText, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                
                if (batteryEvents.size > 1) {
                    for (i in 0 until batteryEvents.size - 1) {
                        val p1 = batteryEvents[i]
                        val p2 = batteryEvents[i + 1]
                        
                        val x1 = ((p1.first - minTime).toFloat() / timeRange) * width
                        val y1 = height - (p1.second.toFloat() / 100f * height)
                        
                        val x2 = ((p2.first - minTime).toFloat() / timeRange) * width
                        val y2 = height - (p2.second.toFloat() / 100f * height)
                        
                        drawLine(
                            color = BluePrimary,
                            start = Offset(x1, y1),
                            end = Offset(x2, y2),
                            strokeWidth = 4f
                        )
                    }
                } else if (batteryEvents.size == 1) {
                    val p = batteryEvents[0]
                    val x = width / 2f
                    val y = height - (p.second.toFloat() / 100f * height)
                    drawCircle(color = BluePrimary, radius = 8f, center = Offset(x, y))
                }
            }
        }
    }
}
"""

with open("app/src/main/java/com/safenest/child/presentation/ui/ChildDataViewerActivity.kt", "w") as f:
    f.write(content)

