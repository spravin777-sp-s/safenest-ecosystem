package com.safenest.child.core.battery

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import com.safenest.child.core.services.ForegroundServiceWatchdog
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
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

enum class DutyCyclePhase {
    ACTIVE,
    SLEEP
}

data class PowerGuardianState(
    val isDeviceIdleMode: Boolean = false,
    val isPowerSaveMode: Boolean = false,
    val batteryPct: Int = 100,
    val isCriticalBattery: Boolean = false,
    val watchdogIntervalMs: Long = 25_000L,
    val dutyCyclePhase: DutyCyclePhase = DutyCyclePhase.ACTIVE,
    val activeWakeLockCount: Int = 0
)

@Singleton
class PowerGuardian @Inject constructor(
    @ApplicationContext private val context: Context,
    private val watchdog: ForegroundServiceWatchdog,
    private val batteryOptimizationManager: BatteryOptimizationManager
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager

    private val _guardianState = MutableStateFlow(PowerGuardianState())
    val guardianState: StateFlow<PowerGuardianState> = _guardianState.asStateFlow()

    private val activeWakeLocks = ConcurrentHashMap<String, PowerManager.WakeLock>()
    private val wakeLockTimestamps = ConcurrentHashMap<String, Long>()

    private var isGuardianStarted = false
    private var stateReceiver: BroadcastReceiver? = null

    init {
        startGuardian()
    }

    @Synchronized
    fun startGuardian() {
        if (isGuardianStarted) return
        isGuardianStarted = true
        Log.i(TAG, "Starting PowerGuardian: System Doze & Duty-Cycling Guardian initialized...")

        registerPowerStateReceivers()
        startDutyCycleLoop()
        startWakeLockAuditLoop()
        updatePowerState()
    }

    @Synchronized
    fun stopGuardian() {
        if (!isGuardianStarted) return
        isGuardianStarted = false
        Log.i(TAG, "Stopping PowerGuardian...")

        unregisterPowerStateReceivers()
        releaseAllWakeLocks()
    }

    private fun registerPowerStateReceivers() {
        if (stateReceiver != null) return
        val filter = IntentFilter().apply {
            addAction(PowerManager.ACTION_DEVICE_IDLE_MODE_CHANGED)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_BATTERY_LOW)
            addAction(Intent.ACTION_BATTERY_OKAY)
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                updatePowerState(intent)
            }
        }

        try {
            context.registerReceiver(receiver, filter)
            stateReceiver = receiver
            Log.i(TAG, "PowerGuardian power state broadcast receivers registered")
        } catch (e: Exception) {
            Log.e(TAG, "Failed registering power state broadcast receivers", e)
        }
    }

    private fun unregisterPowerStateReceivers() {
        if (stateReceiver != null) {
            try {
                context.unregisterReceiver(stateReceiver)
                stateReceiver = null
            } catch (e: Exception) {
                Log.e(TAG, "Failed unregistering power state broadcast receivers", e)
            }
        }
    }

    private fun updatePowerState(intent: Intent? = null) {
        val isIdle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            powerManager?.isDeviceIdleMode ?: false
        } else {
            false
        }
        val isSaver = powerManager?.isPowerSaveMode ?: false

        val batteryIntent = intent ?: IntentFilter(Intent.ACTION_BATTERY_CHANGED).let {
            context.registerReceiver(null, it)
        }
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val pct = if (scale > 0) (level * 100 / scale.toFloat()).toInt() else 100
        val isCritical = pct < CRITICAL_BATTERY_THRESHOLD_PCT || isSaver

        val newWatchdogInterval = when {
            isIdle -> DOZE_WATCHDOG_CHECK_INTERVAL_MS        // 5 minutes in Doze
            isCritical -> CRITICAL_WATCHDOG_CHECK_INTERVAL_MS  // 2 minutes in Critical Saver
            else -> NORMAL_WATCHDOG_CHECK_INTERVAL_MS           // 25 seconds normal
        }

        val currentState = _guardianState.value
        val updatedState = currentState.copy(
            isDeviceIdleMode = isIdle,
            isPowerSaveMode = isSaver,
            batteryPct = pct,
            isCriticalBattery = isCritical,
            watchdogIntervalMs = newWatchdogInterval,
            activeWakeLockCount = activeWakeLocks.size
        )

        if (currentState.watchdogIntervalMs != newWatchdogInterval) {
            Log.w(TAG, "System Doze/Saver shift detected! Dynamically scaling watchdog check interval: ${currentState.watchdogIntervalMs}ms -> ${newWatchdogInterval}ms")
            watchdog.updateCheckInterval(newWatchdogInterval)
        }

        _guardianState.value = updatedState
    }

    private fun startDutyCycleLoop() {
        scope.launch {
            Log.i(TAG, "Duty-cycling engine started (1m ACTIVE / 4m SLEEP cycle when low power)")
            while (isActive && isGuardianStarted) {
                val state = _guardianState.value
                if (state.isCriticalBattery || state.isDeviceIdleMode) {
                    // Enter ACTIVE phase (1 minute)
                    _guardianState.value = _guardianState.value.copy(dutyCyclePhase = DutyCyclePhase.ACTIVE)
                    Log.i(TAG, "Duty-Cycle Phase: ACTIVE (1 minute window)")
                    delay(DUTY_CYCLE_ACTIVE_MS)

                    // Enter SLEEP phase (4 minutes)
                    _guardianState.value = _guardianState.value.copy(dutyCyclePhase = DutyCyclePhase.SLEEP)
                    Log.i(TAG, "Duty-Cycle Phase: SLEEP (4 minutes window - non-critical sensors paused)")
                    delay(DUTY_CYCLE_SLEEP_MS)
                } else {
                    _guardianState.value = _guardianState.value.copy(dutyCyclePhase = DutyCyclePhase.ACTIVE)
                    delay(15_000L)
                }
            }
        }
    }

    fun isTaskAllowedNow(taskType: String): Boolean {
        val state = _guardianState.value
        if (!state.isCriticalBattery && !state.isDeviceIdleMode) return true
        
        // Critical tasks like SOS or Force Sync bypass duty cycle
        if (taskType.equals("sos", ignoreCase = true) || taskType.equals("emergency", ignoreCase = true)) {
            return true
        }

        return state.dutyCyclePhase == DutyCyclePhase.ACTIVE
    }

    fun runWithAuditedWakeLock(
        tag: String,
        timeoutMs: Long = DEFAULT_WAKELOCK_TIMEOUT_MS,
        block: Runnable
    ) {
        if (powerManager == null) {
            block.run()
            return
        }

        val lockTag = "SafeNestPowerGuardian:$tag"
        val wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, lockTag).apply {
            setReferenceCounted(false)
        }

        val startTime = SystemClock.elapsedRealtime()
        try {
            wakeLock.acquire(timeoutMs)
            activeWakeLocks[tag] = wakeLock
            wakeLockTimestamps[tag] = startTime
            _guardianState.value = _guardianState.value.copy(activeWakeLockCount = activeWakeLocks.size)

            Log.d(TAG, "Acquired audited WakeLock: $lockTag (timeout=${timeoutMs}ms)")
            block.run()
        } catch (e: Exception) {
            Log.e(TAG, "Error executing task under audited WakeLock: $lockTag", e)
        } finally {
            try {
                if (wakeLock.isHeld) {
                    wakeLock.release()
                    Log.d(TAG, "Released audited WakeLock: $lockTag")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error releasing WakeLock: $lockTag", e)
            } finally {
                activeWakeLocks.remove(tag)
                wakeLockTimestamps.remove(tag)
                _guardianState.value = _guardianState.value.copy(activeWakeLockCount = activeWakeLocks.size)
            }
        }
    }

    private fun startWakeLockAuditLoop() {
        scope.launch {
            while (isActive && isGuardianStarted) {
                try {
                    auditActiveWakeLocks()
                } catch (e: Exception) {
                    Log.e(TAG, "Error in WakeLock audit loop", e)
                }
                delay(10_000L)
            }
        }
    }

    private fun auditActiveWakeLocks() {
        val now = SystemClock.elapsedRealtime()
        for ((tag, startTime) in wakeLockTimestamps) {
            if (now - startTime > MAX_WAKELOCK_RETENTION_MS) {
                Log.w(TAG, "AUDIT WARNING: Stale WakeLock detected! Tag='$tag' held for ${now - startTime}ms. Forcing release...")
                val lock = activeWakeLocks.remove(tag)
                wakeLockTimestamps.remove(tag)
                try {
                    if (lock != null && lock.isHeld) {
                        lock.release()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error force releasing stale WakeLock tag='$tag'", e)
                }
            }
        }
        _guardianState.value = _guardianState.value.copy(activeWakeLockCount = activeWakeLocks.size)
    }

    private fun releaseAllWakeLocks() {
        for ((tag, lock) in activeWakeLocks) {
            try {
                if (lock.isHeld) lock.release()
            } catch (e: Exception) { /* ignore */ }
        }
        activeWakeLocks.clear()
        wakeLockTimestamps.clear()
        _guardianState.value = _guardianState.value.copy(activeWakeLockCount = 0)
    }

    companion object {
        private const val TAG = "PowerGuardian"
        private const val NORMAL_WATCHDOG_CHECK_INTERVAL_MS = 25_000L      // 25 sec
        private const val CRITICAL_WATCHDOG_CHECK_INTERVAL_MS = 120_000L    // 2 min
        private const val DOZE_WATCHDOG_CHECK_INTERVAL_MS = 300_000L        // 5 min
        
        private const val CRITICAL_BATTERY_THRESHOLD_PCT = 15
        private const val DUTY_CYCLE_ACTIVE_MS = 60_000L                    // 1 min
        private const val DUTY_CYCLE_SLEEP_MS = 240_000L                    // 4 min
        private const val DEFAULT_WAKELOCK_TIMEOUT_MS = 10_000L            // 10 sec
        private const val MAX_WAKELOCK_RETENTION_MS = 30_000L              // 30 sec limit
    }
}
