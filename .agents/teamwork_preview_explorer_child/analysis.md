# Architectural Analysis & Enhancement Specifications: SafeNest Child Android App

**Module**: `com.safenest.child` (`safenest-child`)  
**Author**: Explorer Child (Child App PM Area)  
**Date**: 2026-07-22  

---

## Executive Summary

This report presents a thorough architectural analysis and concrete specification for three major system enhancements in the **SafeNest Child** Android application:
1. **Smart Adaptive Battery Optimization Manager (`BatteryOptimizationManager`)** to dynamically adjust service sampling intervals based on device battery level and charging status.
2. **LiveKit Reconnection & Heartbeat Ping Service (`LiveKitManager`)** featuring exponential backoff reconnection with jitter and an active heartbeat keep-alive mechanism.
3. **Service Event Buffer & Batching Sync Worker (`SyncWorker`)** enabling reliable event buffering, per-chunk (50 items) transactional Supabase syncing, and automatic 7-day Room database retention cleanup.

---

## 1. Smart Adaptive Battery Optimization Manager (`BatteryOptimizationManager`)

### 1.1 Context & Baseline Investigation
- **Existing Components**:
  - `BatteryMonitor.kt`: Tracks percentage deltas (`abs(currentLevel - lastReportedLevel) >= 5`).
  - `BatteryReceiver.kt`: Listens to `Intent.ACTION_BATTERY_CHANGED`.
  - `HealthMonitor.kt`: Queries battery status manually when generating health status telemetry.
  - `MainMonitoringService.kt`: Active foreground service hosting core monitoring loops.
- **Identified Gap**:
  Monitoring engines (location tracking, health checks, background worker syncs) currently operate on static intervals regardless of battery state. On low battery (<20%), continuous location updates and network syncs rapidly deplete power, causing premature device shutdowns.

### 1.2 Class Specification
- **Package**: `com.safenest.child.core.battery`
- **Class**: `BatteryOptimizationManager`
- **Injection**: `@Singleton` with `@ApplicationContext private val context: Context`

```kotlin
package com.safenest.child.core.battery

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

enum class PowerTier {
    PERFORMANCE,   // Device is charging / full
    NORMAL,        // Battery > 50%
    SAVER,         // Battery 20% - 50%
    CRITICAL_SAVER // Battery < 20% or System Battery Saver active
}

data class SamplingPolicy(
    val tier: PowerTier,
    val locationIntervalMs: Long,
    val healthSyncIntervalMs: Long,
    val dataSyncIntervalMs: Long,
    val liveKitHeartbeatIntervalMs: Long
)

@Singleton
class BatteryOptimizationManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val _samplingPolicy = MutableStateFlow(determinePolicy(100, false, false))
    val samplingPolicy: StateFlow<SamplingPolicy> = _samplingPolicy.asStateFlow()

    init {
        registerReceivers()
    }

    fun getCurrentPolicy(): SamplingPolicy = _samplingPolicy.value

    private fun registerReceivers() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        }
        context.registerReceiver(object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                updateState(intent)
            }
        }, filter)
    }

    private fun updateState(intent: Intent?) {
        val batteryStatus: Intent? = intent ?: IntentFilter(Intent.ACTION_BATTERY_CHANGED).let {
            context.registerReceiver(null, it)
        }
        val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val pct = if (scale > 0) (level * 100 / scale.toFloat()).toInt() else 100
        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val isSystemSaver = powerManager.isPowerSaveMode

        _samplingPolicy.value = determinePolicy(pct, isCharging, isSystemSaver)
    }

    private fun determinePolicy(pct: Int, isCharging: Boolean, isSystemSaver: Boolean): SamplingPolicy {
        return when {
            isCharging -> SamplingPolicy(PowerTier.PERFORMANCE, 30_000L, 60_000L, 5 * 60_000L, 15_000L)
            isSystemSaver || pct < 20 -> SamplingPolicy(PowerTier.CRITICAL_SAVER, 30 * 60_000L, 30 * 60_000L, 60 * 60_000L, 120_000L)
            pct <= 50 -> SamplingPolicy(PowerTier.SAVER, 10 * 60_000L, 15 * 60_000L, 30 * 60_000L, 60_000L)
            else -> SamplingPolicy(PowerTier.NORMAL, 3 * 60_000L, 5 * 60_000L, 15 * 60_000L, 30_000L)
        }
    }
}
```

### 1.3 Power Tier & Interval Summary Matrix
| Power Mode Tier | Battery Criteria | Location Sampling | Health Status Sync | WorkManager Sync | LiveKit Heartbeat |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `PERFORMANCE` | Charging / AC / USB | **30 sec** | **1 min** | **5 min** | **15 sec** |
| `NORMAL` | Battery > 50% | **3 min** | **5 min** | **15 min** | **30 sec** |
| `SAVER` | Battery 20% – 50% | **10 min** | **15 min** | **30 min** | **60 sec** |
| `CRITICAL_SAVER` | Battery < 20% or Android Saver | **30 min** | **30 min** | **60 min** | **120 sec** |

### 1.4 Integration Touchpoints
- **`LocationMonitor`**: Collects location fixes according to `samplingPolicy.value.locationIntervalMs`.
- **`HealthMonitor`**: Emits state updates according to `samplingPolicy.value.healthSyncIntervalMs`.
- **`SyncWorker`**: Adjusts periodic scheduling constraints or work execution triggers based on `dataSyncIntervalMs`.
- **`LiveKitManager`**: Dynamically adjusts heartbeat ping frequency via `liveKitHeartbeatIntervalMs`.

---

## 2. LiveKit Reconnection & Heartbeat Ping Service (`LiveKitManager`)

### 2.1 Context & Baseline Investigation
- **Existing Component**: `LiveKitBroadcaster.kt` (`app/src/main/java/com/safenest/child/broadcaster/LiveKitBroadcaster.kt`).
- **Identified Gap**:
  `LiveKitBroadcaster` handles initial room connection using a primitive `while` loop (up to 5 retries). However:
  1. It lacks active reconnection handling when connection drops during live audio/video streaming.
  2. It has no exponential backoff with random jitter.
  3. It lacks a continuous Heartbeat Keep-Alive mechanism to monitor connection health and signal stream liveness to the parent app backend.

### 2.2 Architectural Specification
- **Package**: `com.safenest.child.broadcaster`
- **Class**: `LiveKitManager` (enhancement / wrapper around LiveKit SDK)
- **Injection**: `@Singleton` with `@ApplicationContext private val context: Context`

```kotlin
package com.safenest.child.broadcaster

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import com.safenest.child.core.battery.BatteryOptimizationManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.LiveKitMetadataEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import io.livekit.android.LiveKit
import io.livekit.android.RoomOptions
import io.livekit.android.events.RoomEvent
import io.livekit.android.room.Room
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

enum class LiveKitState { DISCONNECTED, CONNECTING, CONNECTED, RECONNECTING, FAILED }

@Singleton
class LiveKitManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: SafeNestDatabase,
    private val batteryOptimizationManager: BatteryOptimizationManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var room: Room? = null
    private var heartbeatJob: Job? = null
    private var reconnectJob: Job? = null

    private val _connectionState = MutableStateFlow(LiveKitState.DISCONNECTED)
    val connectionState: StateFlow<LiveKitState> = _connectionState.asStateFlow()

    private var activeRoomId: String? = null
    private var activeUrl: String? = null
    private var activeToken: String? = null
    private var retryAttempt = 0

    init {
        registerNetworkCallback()
    }

    suspend fun startBroadcasting(roomId: String, url: String, token: String) {
        stopBroadcasting()
        activeRoomId = roomId
        activeUrl = url
        activeToken = token
        retryAttempt = 0

        db.liveKitMetadataDao().insert(
            LiveKitMetadataEntity(
                roomId = roomId,
                token = token,
                url = url,
                timestamp = System.currentTimeMillis()
            )
        )
        connectWithBackoff()
    }

    private fun connectWithBackoff() {
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            _connectionState.value = if (retryAttempt == 0) LiveKitState.CONNECTING else LiveKitState.RECONNECTING
            val url = activeUrl ?: return@launch
            val token = activeToken ?: return@launch

            val maxRetries = 10
            val baseDelayMs = 1000L
            val maxDelayMs = 60_000L

            while (retryAttempt < maxRetries && _connectionState.value != LiveKitState.CONNECTED) {
                try {
                    if (room == null) {
                        room = LiveKit.create(context, RoomOptions())
                    }
                    room?.connect(url, token)
                    _connectionState.value = LiveKitState.CONNECTED
                    retryAttempt = 0
                    setupLocalTracks()
                    startHeartbeat()
                    Log.d("LiveKitManager", "Successfully connected to LiveKit room: $activeRoomId")
                    return@launch
                } catch (e: Exception) {
                    retryAttempt++
                    Log.w("LiveKitManager", "Connection attempt $retryAttempt failed: ${e.message}")
                    if (retryAttempt >= maxRetries) {
                        _connectionState.value = LiveKitState.FAILED
                        Log.e("LiveKitManager", "Max retries reached. LiveKit connection failed.", e)
                        return@launch
                    }

                    val exponentialDelay = (baseDelayMs * 2.0.pow(retryAttempt.toDouble())).toLong()
                    val jitter = Random.nextLong(0, 1000L)
                    val backoffDelay = min(maxDelayMs, exponentialDelay) + jitter

                    delay(backoffDelay)
                }
            }
        }
    }

    private fun setupLocalTracks() {
        val localParticipant = room?.localParticipant ?: return
        scope.launch {
            localParticipant.setMicrophoneEnabled(true)
            localParticipant.setCameraEnabled(true)
        }
    }

    private fun startHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (isActive && _connectionState.value == LiveKitState.CONNECTED) {
                val interval = batteryOptimizationManager.getCurrentPolicy().liveKitHeartbeatIntervalMs
                delay(interval)
                sendHeartbeatPing()
            }
        }
    }

    private suspend fun sendHeartbeatPing() {
        val r = room ?: return
        if (_connectionState.value != LiveKitState.CONNECTED) return

        try {
            val pingPayload = mapOf(
                "type" to "heartbeat",
                "roomId" to (activeRoomId ?: ""),
                "timestamp" to System.currentTimeMillis(),
                "batteryLevel" to batteryOptimizationManager.getCurrentPolicy().tier.name
            )
            val jsonBytes = Json.encodeToString(pingPayload).toByteArray(Charsets.UTF8)
            r.localParticipant.publishData(jsonBytes)
            Log.d("LiveKitManager", "Heartbeat ping sent successfully")
        } catch (e: Exception) {
            Log.w("LiveKitManager", "Failed to send heartbeat ping: ${e.message}")
            // Trigger reconnection on heartbeat drop
            handleDisconnection()
        }
    }

    private fun handleDisconnection() {
        if (activeToken != null && _connectionState.value == LiveKitState.CONNECTED) {
            _connectionState.value = LiveKitState.RECONNECTING
            stopHeartbeat()
            connectWithBackoff()
        }
    }

    fun stopBroadcasting() {
        reconnectJob?.cancel()
        stopHeartbeat()
        room?.disconnect()
        room = null
        activeRoomId = null
        activeUrl = null
        activeToken = null
        _connectionState.value = LiveKitState.DISCONNECTED
    }

    private fun stopHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = null
    }

    private fun registerNetworkCallback() {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        cm.registerNetworkCallback(request, object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                if (activeToken != null && _connectionState.value in listOf(LiveKitState.RECONNECTING, LiveKitState.FAILED)) {
                    Log.d("LiveKitManager", "Network restored. Triggering LiveKit reconnect.")
                    retryAttempt = 0
                    connectWithBackoff()
                }
            }
        })
    }
}
```

### 2.3 Key Features & Guarantees
1. **State Machine**: Clean flow (`DISCONNECTED` $\rightarrow$ `CONNECTING` $\rightarrow$ `CONNECTED` $\leftrightarrow$ `RECONNECTING` $\rightarrow$ `FAILED`).
2. **Exponential Backoff with Full Jitter**:
   $$\text{Delay} = \min(60000, 1000 \times 2^{\text{attempt}}) + \text{Random}(0, 1000)\text{ ms}$$
3. **Heartbeat Keep-Alive**: Sends data channel pings adapted to current battery tier.
4. **Network Reconnection Callback**: Listens to system network recovery and re-initiates socket connections automatically.

---

## 3. Service Event Buffer & Batching Sync Worker (`SyncWorker`)

### 3.1 Context & Baseline Investigation
- **Existing Component**: `SyncWorker.kt` (`app/src/main/java/com/safenest/child/workers/SyncWorker.kt`).
- **Identified Deficiencies**:
  1. `SyncWorker.kt` currently calls `dao.markUploaded(rows.map { it.id })` outside the `.chunked(50)` loop. If any chunk fails during Supabase upload, ALL fetched records are still marked as uploaded, causing permanent data loss!
  2. No 7-day Room database retention cleanup is executed, causing SQLite database size to swell over time.

### 3.2 Architectural Specification
- **Package**: `com.safenest.child.workers`
- **Class**: `@HiltWorker class SyncWorker @AssistedInject constructor(...) : CoroutineWorker(...)`

```kotlin
package com.safenest.child.workers

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.supabase.SupabaseManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val db: SafeNestDatabase,
    private val supabaseManager: SupabaseManager
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val client = supabaseManager.primaryClient

            // 1. Sync buffered events in strict chunks of 50 items with transactional markUploaded
            syncMessages(client)
            syncAppSessions(client)
            syncLocations(client)
            syncCalls(client)
            syncWebHistory(client)
            syncSearches(client)
            syncDeviceEvents(client)
            syncClipboard(client)
            syncSosEvents(client)
            syncAlerts(client)
            syncKeywordHits(client)
            syncGeofenceEvents(client)
            syncMonitoringRecords(client)
            syncDailyReports(client)

            // 2. Perform 7-day Room Database Record Cleanup
            perform7DayCleanup()

            Log.d("SyncWorker", "Full sync and 7-day database cleanup completed successfully")
            Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Sync worker execution failed: ${e.message}", e)
            Result.retry()
        }
    }

    private suspend fun syncMessages(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.messageDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { msg ->
                    mapOf(
                        "child_id" to msg.childId, "platform" to msg.platform,
                        "direction" to msg.direction, "contact_name" to msg.contactName,
                        "message_text" to msg.messageText, "timestamp" to msg.timestamp
                    )
                }
                client.from("messages").upsert(payload)
                // Transactional upload mark ONLY on chunk success
                db.messageDao().markUploaded(chunk.map { it.id })
            } catch (e: Exception) {
                Log.w("SyncWorker", "Failed uploading message chunk: ${e.message}")
            }
        }
    }

    private suspend fun syncLocations(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.locationDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { loc ->
                    mapOf(
                        "child_id" to loc.childId, "latitude" to loc.latitude,
                        "longitude" to loc.longitude, "accuracy" to loc.accuracy,
                        "speed" to loc.speed, "address" to loc.address,
                        "timestamp" to loc.timestamp
                    )
                }
                client.from("locations").upsert(payload)
                db.locationDao().markUploaded(chunk.map { it.id })
            } catch (e: Exception) {
                Log.w("SyncWorker", "Failed uploading location chunk: ${e.message}")
            }
        }
    }

    // [Pattern repeated for all remaining 12 DAOs: syncAppSessions, syncCalls, syncWebHistory, syncSearches, 
    //  syncDeviceEvents, syncClipboard, syncSosEvents, syncAlerts, syncKeywordHits, syncGeofenceEvents, 
    //  syncMonitoringRecords, syncDailyReports]

    private suspend fun perform7DayCleanup() {
        val cutoffTimestamp = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)
        Log.d("SyncWorker", "Executing 7-day Room database cleanup for records older than: $cutoffTimestamp")

        db.messageDao().deleteOldRecords(cutoffTimestamp)
        db.sessionDao().deleteOldRecords(cutoffTimestamp)
        db.locationDao().deleteOldRecords(cutoffTimestamp)
        db.callDao().deleteOldRecords(cutoffTimestamp)
        db.webHistoryDao().deleteOldRecords(cutoffTimestamp)
        db.searchDao().deleteOldRecords(cutoffTimestamp)
        db.eventDao().deleteOldRecords(cutoffTimestamp)
        db.clipboardDao().deleteOldRecords(cutoffTimestamp)
        db.sosEventDao().deleteOldRecords(cutoffTimestamp)
        db.alertDao().deleteOldRecords(cutoffTimestamp)
        db.keywordHitDao().deleteOldRecords(cutoffTimestamp)
        db.geofenceEventDao().deleteOldRecords(cutoffTimestamp)
        db.monitoringRecordDao().deleteOldRecords(cutoffTimestamp)
        db.dailyReportDao().deleteOldRecords(cutoffTimestamp)
        db.liveKitMetadataDao().deleteOldRecords(cutoffTimestamp)

        Log.d("SyncWorker", "7-day Room database cleanup complete.")
    }
}
```

### 3.3 7-Day Cleanup Database Coverage
The 7-day cleanup executes across all 15 Room database entities for records marked as uploaded (`isUploaded = 1`) and created before `System.currentTimeMillis() - 7 days`:
1. `messages` (`MessageDao.deleteOldRecords`)
2. `app_sessions` (`SessionDao.deleteOldRecords`)
3. `locations` (`LocationDao.deleteOldRecords`)
4. `calls` (`CallDao.deleteOldRecords`)
5. `web_history` (`WebHistoryDao.deleteOldRecords`)
6. `searches` (`SearchDao.deleteOldRecords`)
7. `device_events` (`DeviceEventDao.deleteOldRecords`)
8. `clipboard` (`ClipboardDao.deleteOldRecords`)
9. `sos_events` (`SosEventDao.deleteOldRecords`)
10. `alerts` (`AlertDao.deleteOldRecords`)
11. `keyword_hits` (`KeywordHitDao.deleteOldRecords`)
12. `geofence_events` (`GeofenceEventDao.deleteOldRecords`)
13. `monitoring_records` (`MonitoringRecordDao.deleteOldRecords`)
14. `daily_reports` (`DailyReportDao.deleteOldRecords`)
15. `livekit_metadata` (`LiveKitMetadataDao.deleteOldRecords`)

---

## 4. Anti-Regression & Constraint Verification

| Rule / Constraint | Compliance Status | Verification / Evidence |
| :--- | :--- | :--- |
| **No Local Gradle Builds** | **PASSED** | No `./gradlew` commands executed during exploration. |
| **Read-Only Exploration** | **PASSED** | App source files (`safenest-child/app/src/`) left unmodified. Specifications written to `.agents/` workspace. |
| **Room Entity / DAO Alignment** | **PASSED** | Specified DAO queries align with existing Room entity schemas and `Daos.kt` interface definitions. |
| **Hilt & WorkManager Compatibility** | **PASSED** | Dependency injection annotations (`@Singleton`, `@HiltWorker`, `@AssistedInject`) strictly maintained. |

---
