package com.safenest.child.core.battery

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.PowerManager
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.ArrayDeque
import javax.inject.Inject
import javax.inject.Singleton

enum class PowerTier {
    PERFORMANCE,   // Device is charging / full
    NORMAL,        // Battery > 50%
    SAVER,         // Battery 20% - 50%
    CRITICAL_SAVER // Battery < 20% or System Battery Saver active
}

enum class MotionState {
    STATIONARY,
    IN_MOTION,
    UNKNOWN
}

data class SamplingPolicy(
    val tier: PowerTier,
    val motionState: MotionState = MotionState.UNKNOWN,
    val isStationary: Boolean = false,
    val locationIntervalMs: Long,
    val healthSyncIntervalMs: Long,
    val dataSyncIntervalMs: Long,
    val liveKitHeartbeatIntervalMs: Long,
    val sensorPollingIntervalMs: Long = 10_000L
)

@Singleton
class BatteryOptimizationManager @Inject constructor(
    @ApplicationContext private val context: Context
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _motionState = MutableStateFlow(MotionState.UNKNOWN)
    val motionState: StateFlow<MotionState> = _motionState.asStateFlow()

    private val _samplingPolicy = MutableStateFlow(determinePolicy(100, false, false, MotionState.UNKNOWN))
    val samplingPolicy: StateFlow<SamplingPolicy> = _samplingPolicy.asStateFlow()

    private var lastReportedPct: Int = -1
    private var lastCharging: Boolean? = null
    private var lastSystemSaver: Boolean? = null

    // Motion detection window buffers
    private val sampleWindow = ArrayDeque<Float>()
    private var stationaryStartTimestampMs = 0L
    private var inMotionStartTimestampMs = 0L

    init {
        registerReceivers()
        startMotionMonitoring()
        updateState(null)
    }

    fun getCurrentPolicy(): SamplingPolicy = _samplingPolicy.value

    fun startMotionMonitoring() {
        if (sensorManager != null && accelerometer != null) {
            try {
                sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL)
                Log.i(TAG, "Motion-aware accelerometer listener registered successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Failed registering accelerometer sensor listener", e)
            }
        } else {
            Log.w(TAG, "Accelerometer sensor unavailable on device. Motion state defaults to UNKNOWN.")
        }
    }

    fun stopMotionMonitoring() {
        if (sensorManager != null) {
            try {
                sensorManager.unregisterListener(this)
                Log.i(TAG, "Motion-aware accelerometer listener unregistered")
            } catch (e: Exception) {
                Log.e(TAG, "Failed unregistering accelerometer sensor listener", e)
            }
        }
    }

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

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isSystemSaver = powerManager?.isPowerSaveMode ?: false

        val isStateChanged = lastCharging != isCharging || lastSystemSaver != isSystemSaver
        if (lastReportedPct == -1 || isStateChanged || Math.abs(pct - lastReportedPct) >= 5) {
            lastReportedPct = pct
            lastCharging = isCharging
            lastSystemSaver = isSystemSaver
            _samplingPolicy.value = determinePolicy(pct, isCharging, isSystemSaver, _motionState.value)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val magnitude = Math.sqrt((x * x + y * y + z * z).toDouble()).toFloat()
        val delta = Math.abs(magnitude - SensorManager.GRAVITY_EARTH)

        synchronized(sampleWindow) {
            sampleWindow.addLast(delta)
            if (sampleWindow.size > SAMPLE_WINDOW_SIZE) {
                sampleWindow.removeFirst()
            }

            if (sampleWindow.size >= SAMPLE_WINDOW_SIZE) {
                val averageDelta = sampleWindow.average().toFloat()
                val now = System.currentTimeMillis()

                if (averageDelta < STATIONARY_VARIANCE_THRESHOLD) {
                    inMotionStartTimestampMs = 0L
                    if (stationaryStartTimestampMs == 0L) {
                        stationaryStartTimestampMs = now
                    } else if (now - stationaryStartTimestampMs >= SUSTAINED_STATIONARY_MS) {
                        updateMotionState(MotionState.STATIONARY)
                    }
                } else if (averageDelta >= IN_MOTION_VARIANCE_THRESHOLD) {
                    stationaryStartTimestampMs = 0L
                    if (inMotionStartTimestampMs == 0L) {
                        inMotionStartTimestampMs = now
                    } else if (now - inMotionStartTimestampMs >= SUSTAINED_MOTION_MS) {
                        updateMotionState(MotionState.IN_MOTION)
                    }
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun updateMotionState(newState: MotionState) {
        if (_motionState.value != newState) {
            Log.i(TAG, "Motion state changed: ${_motionState.value} -> $newState")
            _motionState.value = newState
            _samplingPolicy.value = determinePolicy(lastReportedPct, lastCharging ?: false, lastSystemSaver ?: false, newState)
        }
    }

    private fun determinePolicy(pct: Int, isCharging: Boolean, isSystemSaver: Boolean, motionState: MotionState): SamplingPolicy {
        val isStationary = motionState == MotionState.STATIONARY
        
        val baseTier = when {
            isCharging -> PowerTier.PERFORMANCE
            isSystemSaver || pct < 20 -> PowerTier.CRITICAL_SAVER
            pct <= 50 -> PowerTier.SAVER
            else -> PowerTier.NORMAL
        }

        val basePolicy = when (baseTier) {
            PowerTier.PERFORMANCE -> SamplingPolicy(
                tier = PowerTier.PERFORMANCE,
                motionState = motionState,
                isStationary = isStationary,
                locationIntervalMs = 30_000L,
                healthSyncIntervalMs = 60_000L,
                dataSyncIntervalMs = 5 * 60_000L,
                liveKitHeartbeatIntervalMs = 15_000L,
                sensorPollingIntervalMs = 5_000L
            )
            PowerTier.CRITICAL_SAVER -> SamplingPolicy(
                tier = PowerTier.CRITICAL_SAVER,
                motionState = motionState,
                isStationary = isStationary,
                locationIntervalMs = 30 * 60_000L,
                healthSyncIntervalMs = 30 * 60_000L,
                dataSyncIntervalMs = 60 * 60_000L,
                liveKitHeartbeatIntervalMs = 120_000L,
                sensorPollingIntervalMs = 60_000L
            )
            PowerTier.SAVER -> SamplingPolicy(
                tier = PowerTier.SAVER,
                motionState = motionState,
                isStationary = isStationary,
                locationIntervalMs = 10 * 60_000L,
                healthSyncIntervalMs = 15 * 60_000L,
                dataSyncIntervalMs = 30 * 60_000L,
                liveKitHeartbeatIntervalMs = 60_000L,
                sensorPollingIntervalMs = 30_000L
            )
            PowerTier.NORMAL -> SamplingPolicy(
                tier = PowerTier.NORMAL,
                motionState = motionState,
                isStationary = isStationary,
                locationIntervalMs = 3 * 60_000L,
                healthSyncIntervalMs = 5 * 60_000L,
                dataSyncIntervalMs = 15 * 60_000L,
                liveKitHeartbeatIntervalMs = 30_000L,
                sensorPollingIntervalMs = 15_000L
            )
        }

        // Apply motion-aware sampling scaling when stationary
        return if (isStationary) {
            basePolicy.copy(
                locationIntervalMs = basePolicy.locationIntervalMs * 3L, // 3x less frequent location polling when stationary
                healthSyncIntervalMs = basePolicy.healthSyncIntervalMs * 2L,
                sensorPollingIntervalMs = basePolicy.sensorPollingIntervalMs * 3L
            )
        } else {
            basePolicy
        }
    }

    companion object {
        private const val TAG = "BatteryOptimizationManager"
        private const val SAMPLE_WINDOW_SIZE = 25
        private const val STATIONARY_VARIANCE_THRESHOLD = 0.20f // m/s^2 deviation
        private const val IN_MOTION_VARIANCE_THRESHOLD = 0.45f  // m/s^2 deviation
        private const val SUSTAINED_STATIONARY_MS = 10_000L      // 10 seconds continuous stillness
        private const val SUSTAINED_MOTION_MS = 3_000L          // 3 seconds continuous motion
    }
}
