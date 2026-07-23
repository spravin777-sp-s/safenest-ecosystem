package com.safenest.parent.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.ui.components.*
import com.safenest.parent.ui.theme.*
import androidx.compose.ui.graphics.Color
import com.safenest.parent.utils.FormatUtils
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background

import com.safenest.parent.data.remote.MasterLogEntry
import java.text.SimpleDateFormat
import java.util.Locale
import com.safenest.parent.presentation.live.LiveStreamScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  viewModel: HomeViewModel = hiltViewModel(),
  onNavigateToLocation: () -> Unit,
  onNavigateToActivity: () -> Unit,
  onNavigateToAlerts: () -> Unit,
  onNavigateToMessages: () -> Unit
) {
  val liveStatus by viewModel.liveStatus.collectAsState()
  val childProfile by viewModel.childProfile.collectAsState()
  val todayStats by viewModel.todayStats.collectAsState()
  val masterLogs by viewModel.masterLogs.collectAsState()
  val currentAddress by viewModel.currentAddress.collectAsState()
  val screenTimeRules by viewModel.screenTimeRules.collectAsState()
  val unreadAlerts by viewModel.unreadAlertCount.collectAsState()
  val pairingCode by viewModel.pairingCode.collectAsState()
  val liveKitToken by viewModel.liveKitToken.collectAsState()
  val uiState by viewModel.uiState.collectAsState()

  fun formatTimestamp(timestamp: Long): String {
    if (timestamp == 0L) return ""
    val now = System.currentTimeMillis()
    val diff = now - timestamp
  
    return when {
      diff < 60_000 -> "Just now"
      diff < 3600_000 -> "${diff / 60_000}m ago"
      diff < 86400_000 -> "${diff / 3600_000}h ago"
      else -> {
        val format = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
        format.format(java.util.Date(timestamp))
      }
    }
  }

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState) {
      if (uiState is HomeUiState.Success && (uiState as HomeUiState.Success).isOffline) {
          snackbarHostState.showSnackbar(
              message = "You're offline — showing cached data",
              duration = SnackbarDuration.Indefinite
          )
      }
  }

  when (val state = uiState) {
    is HomeUiState.Empty -> {}
    is HomeUiState.Loading -> {
        LoadingState(message = "Loading dashboard...")
    }
    is HomeUiState.Error -> {
        ErrorState(message = state.message, onRetry = { viewModel.refresh() })
    }
    is HomeUiState.Success -> {
        Box(modifier = Modifier.fillMaxSize()) {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 24.dp, start = 16.dp, end = 16.dp, bottom = 120.dp), // Ergonomic bottom padding for reachability
            verticalArrangement = Arrangement.spacedBy(20.dp) // Increased spacing for ergonomics
          ) {
        
        item {
          Text(
            text = "Family Dashboard",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 8.dp, start = 8.dp)
          )
        }

        // Hero status card with glassmorphism
        item {
          GlassStatusCard(
            childName = childProfile.name.ifEmpty { "Your Child" },
            isOnline = liveStatus.online,
            lastSeen = liveStatus.lastSeen,
            address = currentAddress,
            batteryLevel = liveStatus.batteryLevel,
            batteryCharging = liveStatus.batteryCharging,
            networkType = liveStatus.networkType,
            currentApp = liveStatus.currentApp,
            onTap = onNavigateToLocation
          )
        }

        if (liveKitToken != null) {
            item {
              GlassCard(padding = 0.dp) {
                  Column(modifier = Modifier.fillMaxWidth()) {
                      Text(
                          "Live WebRTC Monitor",
                          style = MaterialTheme.typography.titleMedium,
                          fontWeight = FontWeight.Bold,
                          color = MaterialTheme.colorScheme.onBackground,
                          modifier = Modifier.padding(20.dp)
                      )
                      Box(modifier = Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))) {
                          LiveStreamScreen(
                              url = viewModel.liveKitUrl,
                              token = liveKitToken!!,
                              modifier = Modifier.fillMaxSize()
                          )
                      }
                  }
              }
            }
        }

        item {
          GlassCard(
            padding = 20.dp,
            onClick = { /* Expand summary */ }
          ) {
            Column(modifier = Modifier.fillMaxWidth()) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(com.safenest.parent.ui.theme.PurpleSecondary.copy(alpha = 0.15f)),
                  contentAlignment = Alignment.Center
                ) {
                  Text("✨", fontSize = 18.sp)
                }
                Spacer(Modifier.width(12.dp))
                Text(
                  text = "AI Daily Summary",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onBackground
                )
              }
              Spacer(Modifier.height(12.dp))
              Text(
                text = "Everything looks normal today. Screen time is 15% lower than yesterday's average. SafeNest blocked 2 potentially distracting sites during study hours.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 22.sp
              )
            }
          }
        }

        if (pairingCode.isNotEmpty()) {
          item {
            val context = androidx.compose.ui.platform.LocalContext.current
            GlassCard(
              padding = 24.dp, // Ergonomic larger padding
              onClick = {
                val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                val clip = android.content.ClipData.newPlainText("Pairing Code", pairingCode)
                clipboard.setPrimaryClip(clip)
                android.widget.Toast.makeText(context, "Pairing code copied!", android.widget.Toast.LENGTH_SHORT).show()
              }
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(BluePrimary.copy(alpha = 0.15f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.VpnKey,
                    contentDescription = "Pairing Code",
                    tint = BluePrimary,
                    modifier = Modifier.size(24.dp)
                  )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Device Pairing Code",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "Tap to copy. Enter on child's device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                  text = if (pairingCode.length == 8) "${pairingCode.substring(0, 4)}\n${pairingCode.substring(4)}" else pairingCode,
                  style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                  ),
                  color = BluePrimary
                )
              }
            }
          }
        }

        // Instant Device Lock action card
        item {
          val isLocked = screenTimeRules.deviceLocked
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            padding = 16.dp,
            onClick = { viewModel.toggleDeviceLock(!isLocked) }
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(48.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .background(if (isLocked) com.safenest.parent.ui.theme.RedDanger.copy(alpha = 0.15f) else com.safenest.parent.ui.theme.TealInfo.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                  contentDescription = if (isLocked) "Device Locked" else "Device Unlocked",
                  tint = if (isLocked) com.safenest.parent.ui.theme.RedDanger else com.safenest.parent.ui.theme.TealInfo,
                  modifier = Modifier.size(24.dp)
                )
              }
              Spacer(modifier = Modifier.width(16.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (isLocked) "Device is Locked" else "Instant Lock",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = if (isLocked) com.safenest.parent.ui.theme.RedDanger else MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = if (isLocked) "Tap to unlock child's device" else "Tap to instantly pause child's device",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }

        // Quick stats row with glassmorphism
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
          ) {
            GlassStatCard(
              modifier = Modifier.weight(1f),
              icon = Icons.Default.PhoneAndroid,
              value = FormatUtils.formatDuration(todayStats.screenTimeSeconds),
              label = "Screen Time",
              color = BluePrimary,
              onClick = onNavigateToActivity
            )
            GlassStatCard(
              modifier = Modifier.weight(1f),
              icon = Icons.Default.Apps,
              value = "${todayStats.appsUsedCount}",
              label = "Apps Used",
              color = PurpleAI,
              onClick = onNavigateToActivity
            )
          }
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
          ) {
            GlassStatCard(
              modifier = Modifier.weight(1f),
              icon = Icons.Default.Message,
              value = "${todayStats.messagesCount}",
              label = "Messages",
              color = GreenSuccess,
              onClick = onNavigateToMessages
            )
            GlassStatCard(
              modifier = Modifier.weight(1f),
              icon = Icons.Default.Warning,
              value = "${unreadAlerts}",
              label = "Alerts",
              color = if (unreadAlerts > 0) RedDanger else GreenSuccess,
              onClick = onNavigateToAlerts
            )
          }
        }

        // Top apps today
        if (todayStats.topApps.isNotEmpty()) {
          item {
            GlassCard(padding = 24.dp) {
              Text(
                "Top Apps Today",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
              )
              Spacer(modifier = Modifier.height(16.dp))
              todayStats.topApps.forEach { usage ->
                Row(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    usage.appName.ifEmpty { usage.packageName },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Text(
                    FormatUtils.formatDuration(usage.totalSeconds),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = BluePrimary
                  )
                }
              }
            }
          }
        }

        // Master Logs
        item {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            "Recent Activity Feed",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 8.dp)
          )
        }

        if (masterLogs.isEmpty()) {
          item {
            EmptyLogsState(
              onRefresh = { viewModel.refresh() }
            )
          }
        } else {
          itemsIndexed(masterLogs.take(15), key = { _, it -> it.id }) { index, entry ->
            AnimatedListItem(index = index) {
              GlassLogEntry(
                category = entry.category,
                title = entry.title,
                description = entry.description,
                severity = entry.severity,
                timestamp = formatTimestamp(entry.timestamp),
                sourceApp = entry.sourceApp
              )
            }
          }
        }
      }

      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 80.dp)
      )
    }
  }
}
}

@Composable
fun LoadingState(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = BluePrimary)
            Spacer(modifier = Modifier.height(16.dp))
            Text(message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
        }
    }
}

@Composable
fun ErrorState(message: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(RedDanger.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.CloudOff,
                    contentDescription = "Offline",
                    tint = RedDanger,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Connection Lost",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BluePrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(
                    Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Try Again",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
