package com.safenest.child.core.services

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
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
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

data class ServiceWatchdogStatus(
    val monitoredServiceCount: Int,
    val activeServiceCount: Int,
    val totalRestarts: Long,
    val lastCheckTimestampMs: Long,
    val statusMap: Map<String, Boolean>
)

@Singleton
class ForegroundServiceWatchdog @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var watchdogJob: Job? = null
    
    private val monitoredServices = ConcurrentHashMap<String, Class<*>>()
    private val heartbeatTimestamps = ConcurrentHashMap<String, Long>()
    private val restartCounters = ConcurrentHashMap<String, Long>()
    
    private var totalRestartsCount: Long = 0
    private var isWatchdogActive = false

    private val _watchdogStatus = MutableStateFlow(
        ServiceWatchdogStatus(0, 0, 0, System.currentTimeMillis(), emptyMap())
    )
    val watchdogStatus: StateFlow<ServiceWatchdogStatus> = _watchdogStatus.asStateFlow()

    init {
        // Register default core monitoring services
        registerService(MainMonitoringService::class.java)
        registerService(com.safenest.child.schedule.MonitoringForegroundService::class.java)
    }

    fun registerService(serviceClass: Class<*>) {
        val name = serviceClass.name
        monitoredServices[name] = serviceClass
        heartbeatTimestamps[name] = System.currentTimeMillis()
        Log.i(TAG, "Registered service for watchdog monitoring: $name")
    }

    fun unregisterService(serviceClass: Class<*>) {
        val name = serviceClass.name
        monitoredServices.remove(name)
        heartbeatTimestamps.remove(name)
        Log.i(TAG, "Unregistered service from watchdog monitoring: $name")
    }

    fun reportHeartbeat(serviceClass: Class<*>) {
        val name = serviceClass.name
        heartbeatTimestamps[name] = System.currentTimeMillis()
    }

    fun startWatchdog(checkIntervalMs: Long = DEFAULT_CHECK_INTERVAL_MS) {
        synchronized(this) {
            if (isWatchdogActive && currentCheckIntervalMs == checkIntervalMs) return
            isWatchdogActive = true
            currentCheckIntervalMs = checkIntervalMs
        }

        watchdogJob?.cancel()
        watchdogJob = scope.launch {
            Log.i(TAG, "ForegroundServiceWatchdog loop started (interval: ${checkIntervalMs}ms)")
            while (isActive && isWatchdogActive) {
                try {
                    performWatchdogCheck()
                } catch (e: Exception) {
                    Log.e(TAG, "Error in watchdog check cycle", e)
                }
                delay(checkIntervalMs)
            }
        }
    }

    fun updateCheckInterval(newIntervalMs: Long) {
        Log.i(TAG, "Updating watchdog check interval to ${newIntervalMs}ms")
        startWatchdog(newIntervalMs)
    }

    private var currentCheckIntervalMs: Long = DEFAULT_CHECK_INTERVAL_MS

    fun stopWatchdog() {
        synchronized(this) {
            isWatchdogActive = false
        }
        watchdogJob?.cancel()
        watchdogJob = null
        Log.i(TAG, "ForegroundServiceWatchdog loop stopped")
    }

    fun performWatchdogCheck() {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val runningServiceNames = try {
            @Suppress("DEPRECATION")
            am?.getRunningServices(100)?.map { it.service.className }?.toSet() ?: emptySet()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to query running services", e)
            emptySet()
        }

        val now = System.currentTimeMillis()
        val currentStatusMap = mutableMapOf<String, Boolean>()
        var activeCount = 0

        for ((name, serviceClass) in monitoredServices) {
            val isRunningInAm = runningServiceNames.contains(name)
            val lastHeartbeat = heartbeatTimestamps[name] ?: 0L
            val isHeartbeatAlive = (now - lastHeartbeat) < HEARTBEAT_TIMEOUT_MS

            val isAlive = isRunningInAm || isHeartbeatAlive
            currentStatusMap[name] = isAlive

            if (isAlive) {
                activeCount++
            } else {
                Log.w(TAG, "Watchdog detected dead or unresponsive service: $name. Triggering automatic restoration...")
                restartServiceInternal(serviceClass)
            }
        }

        _watchdogStatus.value = ServiceWatchdogStatus(
            monitoredServiceCount = monitoredServices.size,
            activeServiceCount = activeCount,
            totalRestarts = totalRestartsCount,
            lastCheckTimestampMs = now,
            statusMap = currentStatusMap
        )
    }

    private fun restartServiceInternal(serviceClass: Class<*>) {
        try {
            val intent = Intent(context, serviceClass)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            val name = serviceClass.name
            restartCounters[name] = (restartCounters[name] ?: 0L) + 1
            heartbeatTimestamps[name] = System.currentTimeMillis()
            totalRestartsCount++
            Log.i(TAG, "Successfully restored foreground service $name (restart count: ${restartCounters[name]})")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to restore foreground service ${serviceClass.name}", e)
        }
    }

    companion object {
        private const val TAG = "ForegroundWatchdog"
        private const val DEFAULT_CHECK_INTERVAL_MS = 25_000L // 25 seconds
        private const val HEARTBEAT_TIMEOUT_MS = 90_000L       // 90 seconds
    }
}
