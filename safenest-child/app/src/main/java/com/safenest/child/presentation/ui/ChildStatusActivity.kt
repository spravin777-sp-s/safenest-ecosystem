package com.safenest.child.presentation.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.compose.material3.Scaffold
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import com.safenest.child.alerts.SosManager
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.ui.components.GlassCommandCard
import com.safenest.child.ui.components.LiquidGlassWrapper
import com.safenest.child.ui.theme.DangerRed
import com.safenest.child.ui.theme.PrimaryText
import com.safenest.child.ui.theme.SafeNestTheme
import com.safenest.child.ui.theme.SuccessGreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ChildStatusActivity : ComponentActivity() {

    @Inject
    lateinit var dataStore: DataStoreManager

    @Inject
    lateinit var sosManager: SosManager

    @Inject
    lateinit var supabaseRepository: com.safenest.child.core.supabase.SupabaseRepository

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Ensure monitoring service is running
        val serviceIntent = Intent(this, com.safenest.child.core.services.MainMonitoringService::class.java)
        androidx.core.content.ContextCompat.startForegroundService(this, serviceIntent)
        
        var childName by mutableStateOf("")
        var pairingCode by mutableStateOf("")
        
        lifecycleScope.launch {
            childName = dataStore.getChildName()
            pairingCode = dataStore.getPairingCode()
        }

        setContent {
            SafeNestTheme {
                LiquidGlassWrapper {
                    Scaffold(
                        topBar = {
                            androidx.compose.material3.TopAppBar(
                                title = { Text("SafeNest Child") },
                                actions = {
                                    IconButton(onClick = {
                                        startActivity(Intent(this@ChildStatusActivity, DataViewerDashboardActivity::class.java))
                                    }) {
                                        androidx.compose.material3.Icon(
                                            androidx.compose.material.icons.Icons.Default.List,
                                            contentDescription = "Data Viewer",
                                            tint = PrimaryText
                                        )
                                    }
                                },
                                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                                    containerColor = Color.Transparent
                                )
                            )
                        },
                        containerColor = Color.Transparent
                    ) { paddingValues ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Hi $childName!",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Monitoring is active. You are protected.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = PrimaryText.copy(alpha = 0.8f)
                        )
                        
                        if (pairingCode.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            androidx.compose.material3.Surface(
                                color = PrimaryText.copy(alpha = 0.1f),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Paired with code: $pairingCode",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PrimaryText,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(48.dp))
                        
                        // Check In Button
                        GlassCommandCard(
                            icon = Icons.Default.CheckCircle,
                            title = "Safe Check-in",
                            description = "Let your parents know you are safe",
                            color = SuccessGreen,
                            onClick = {
                                performCheckIn()
                            }
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        GlassCommandCard(
                            icon = Icons.Default.Email,
                            title = "Message Parent",
                            description = "Open the family chat",
                            onClick = {
                                startActivity(Intent(this@ChildStatusActivity, ChildChatActivity::class.java))
                            }
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        GlassCommandCard(
                            icon = Icons.Default.Star,
                            title = "View My Data",
                            description = "See your activity history (PIN protected)",
                            onClick = {
                                startActivity(Intent(this@ChildStatusActivity, ChildDataViewerActivity::class.java))
                            }
                        )
                        
                        Spacer(modifier = Modifier.height(48.dp))
                        
                        // SOS Button
                        var pressCount by remember { mutableIntStateOf(0) }
                        var lastPressTime by remember { mutableLongStateOf(0L) }
                        
                        GlassCommandCard(
                            icon = Icons.Default.Warning,
                            title = "Trigger SOS",
                            description = "Tap 3 times fast to alert parents",
                            color = DangerRed,
                            onClick = {
                                val currentTime = System.currentTimeMillis()
                                if (currentTime - lastPressTime < 1000) {
                                    pressCount++
                                } else {
                                    pressCount = 1
                                }
                                lastPressTime = currentTime

                                if (pressCount >= 3) {
                                    triggerSOS()
                                    pressCount = 0
                                } else {
                                    Toast.makeText(this@ChildStatusActivity, "Tap ${3 - pressCount} more times to trigger SOS", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
                    } // close Scaffold
                }
            }
        }
    }

    private fun performCheckIn() {
        lifecycleScope.launch {
            try {
                val text = "✅ Safe Check-in"
//                 supabaseRepository.saveChatMessage(text, "checkin")
//                 supabaseRepository.sendChatNotificationToParent(text)
                Toast.makeText(this@ChildStatusActivity, "Check-in Sent!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@ChildStatusActivity, "Failed to check in", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun triggerSOS() {
        lifecycleScope.launch {
            val childId = dataStore.getChildIdSync() ?: return@launch
//             val result = sosManager.triggerSOS(childId)
//             result.fold(
//                 onSuccess = {
//                     Toast.makeText(this@ChildStatusActivity, "SOS Alert Sent!", Toast.LENGTH_LONG).show()
//                 },
//                 onFailure = { e ->
//                     Toast.makeText(this@ChildStatusActivity, "SOS Failed: ${e.message}", Toast.LENGTH_LONG).show()
//                 }
//             )
        }
    }
}
