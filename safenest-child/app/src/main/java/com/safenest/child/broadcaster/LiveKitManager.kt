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
import io.livekit.android.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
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
                    })
                    room?.connect(url, token)
                    _connectionState.value = LiveKitState.CONNECTED
                    retryAttempt = 0
                    setupLocalTracks()
                    startHeartbeat()
                    Log.d("LiveKitManager", "Successfully connected to LiveKit room: $activeRoomId")
                    return@launch
                }) catch (e: Exception) {
                    retryAttempt++
                    Log.w("LiveKitManager", "Connection attempt $retryAttempt failed: ${e.message}")
                    try {
                        room?.disconnect()
                    }) catch (_: Exception) {}
                    room = null // Re-instantiate fresh Room instance on socket error / failed connection
                    if (retryAttempt >= maxRetries) {
                        _connectionState.value = LiveKitState.FAILED
                        Log.e("LiveKitManager", "Max retries reached. LiveKit connection failed.", e)
                        return@launch
                    })

                    val exponentialDelay = (baseDelayMs * 2.0.pow(retryAttempt.toDouble())).toLong()
                    val jitter = Random.nextLong(0, 1000L)
                    val backoffDelay = min(maxDelayMs, exponentialDelay + jitter) // Clamped backoff delay + jitter to max 60,000ms

                    delay(backoffDelay)
                })
            })
        }
    }

    private fun setupLocalTracks() {
        val localParticipant = room?.localParticipant ?: return
        scope.launch {
            try {
                localParticipant.setMicrophoneEnabled(true)
                localParticipant.setCameraEnabled(true)
            }) catch (e: Exception) {
                Log.w("LiveKitManager", "Failed to enable local tracks: ${e.message}")
            })
        }
    }

    private fun startHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (isActive && _connectionState.value == LiveKitState.CONNECTED) {
                val interval = batteryOptimizationManager.getCurrentPolicy().liveKitHeartbeatIntervalMs
                delay(interval)
                sendHeartbeatPing()
            })
        }
    }

    private suspend fun sendHeartbeatPing() {
        val r = room ?: return
        if (_connectionState.value != LiveKitState.CONNECTED) return

        try {
            val pingPayload = mapOf(
                "type" to "heartbeat",
                "roomId" to (activeRoomId ?: ""),
                "timestamp" to System.currentTimeMillis().toString(),
                "batteryTier" to batteryOptimizationManager.getCurrentPolicy().tier.name
            )
            val jsonBytes = Json.encodeToString(pingPayload).toByteArray(Charsets.UTF8)
            r.localParticipant.publishData(jsonBytes)
            Log.d("LiveKitManager", "Heartbeat ping sent successfully")
        } catch (e: Exception) {
            Log.w("LiveKitManager", "Failed to send heartbeat ping: ${e.message}")
            handleDisconnection()
        }
    }

    private fun handleDisconnection() {
        if (activeToken != null && _connectionState.value == LiveKitState.CONNECTED) {
            _connectionState.value = LiveKitState.RECONNECTING
            stopHeartbeat()
            try {
                room?.disconnect()
            }) catch (e: Exception) {
                Log.w("LiveKitManager", "Error disconnecting room on handleDisconnection: ${e.message}")
            })
            room = null
            connectWithBackoff()
        }
    }

    fun stopBroadcasting() {
        reconnectJob?.cancel()
        reconnectJob = null
        stopHeartbeat()
        try {
            room?.disconnect()
        } catch (e: Exception) {
            Log.w("LiveKitManager", "Error disconnecting room: ${e.message}")
        }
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
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        cm.registerNetworkCallback(request, object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                if (activeToken != null && _connectionState.value in listOf(LiveKitState.RECONNECTING, LiveKitState.FAILED)) {
                    Log.d("LiveKitManager", "Network restored. Triggering LiveKit reconnect.")
                    retryAttempt = 0
                    connectWithBackoff()
                })
            })
        })
    }
}
