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
import android.os.Build
import android.os.PowerManager
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.ArrayDeque
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.sqrt

enum class ThermalStatus {
    NORMAL,
    LIGHT,
    MODERATE,
    SEVERE,
    CRITICAL,
    EMERGENCY
}

data class AdaptiveSamplingConfig(
    val thermalStatus: ThermalStatus = ThermalStatus.NORMAL,
    val motionState: MotionState = MotionState.UNKNOWN,
    val locationIntervalMs: Long = 3 * 60_000L,
    val healthSyncIntervalMs: Long = 5 * 60_000L,
    val dataSyncIntervalMs: Long = 15 * 60_000L,
    val sensorPollingIntervalMs: Long = 15_000L,
    val dutyCycleActiveRatio: Float = 1.0f
)

@Singleton
class AdaptiveSensorEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val batteryOptimizationManager: BatteryOptimizationManager
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroscope = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager

    private val _thermalStatus = MutableStateFlow(ThermalStatus.NORMAL)
    val thermalStatus: StateFlow<ThermalStatus> = _thermalStatus.asStateFlow()

    private val _samplingConfig = MutableStateFlow(
        computeAdaptiveConfig(ThermalStatus.NORMAL, batteryOptimizationManager.motionState.value)
    )
    val samplingConfig: StateFlow<AdaptiveSamplingConfig> = _samplingConfig.asStateFlow()

    // 3D Motion Vector Sample Window Buffers
    private val accelMagnitudeWindow = ArrayDeque<Float>()
    private val gyroMagnitudeWindow = ArrayDeque<Float>()
    
    private var isEngineStarted = false
    private var thermalListener: PowerManager.OnThermalStatusChangedListener? = null
    private var batteryReceiver: BroadcastReceiver? = null

    init {
        startEngine()
    }

    @Synchronized
    fun startEngine() {
        if (isEngineStarted) return
        isEngineStarted = true
        Log.i(TAG, "Initializing AdaptiveSensorEngine with thermal & 3D vector sampling...")

        registerThermalMonitoring()
        registerMotionSensors()
    }

    @Synchronized
    fun stopEngine() {
        if (!isEngineStarted) return
        isEngineStarted = false
        Log.i(TAG, "Stopping AdaptiveSensorEngine...")

        unregisterThermalMonitoring()
        unregisterMotionSensors()
    }

    fun getCurrentConfig(): AdaptiveSamplingConfig = _samplingConfig.value

    private fun registerThermalMonitoring() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && powerManager != null) {
            try {
                val listener = PowerManager.OnThermalStatusChangedListener { status ->
                    val mappedStatus = when (status) {
                        PowerManager.THERMAL_STATUS_NONE -> ThermalStatus.NORMAL
                        PowerManager.THERMAL_STATUS_LIGHT -> ThermalStatus.LIGHT
                        PowerManager.THERMAL_STATUS_MODERATE -> ThermalStatus.MODERATE
                        PowerManager.THERMAL_STATUS_SEVERE -> ThermalStatus.SEVERE
                        PowerManager.THERMAL_STATUS_CRITICAL -> ThermalStatus.CRITICAL
                        PowerManager.THERMAL_STATUS_EMERGENCY, PowerManager.THERMAL_STATUS_SHUTDOWN -> ThermalStatus.EMERGENCY
                        else -> ThermalStatus.NORMAL
                    }
                    onThermalStatusUpdated(mappedStatus)
                }
                powerManager.addThermalStatusListener(context.mainExecutor, listener)
                thermalListener = listener
                Log.i(TAG, "API 29+ PowerManager thermal status listener registered successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to register thermal status listener", e)
                registerBatteryTempFallback()
            }
        } else {
            registerBatteryTempFallback()
        }
    }

    private fun registerBatteryTempFallback() {
        if (batteryReceiver != null) return
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
                val tempCelsius = tempTenths / 10.0f
                val status = when {
                    tempCelsius >= 48.0f -> ThermalStatus.EMERGENCY
                    tempCelsius >= 45.0f -> ThermalStatus.CRITICAL
                    tempCelsius >= 42.0f -> ThermalStatus.SEVERE
                    tempCelsius >= 39.0f -> ThermalStatus.MODERATE
                    tempCelsius >= 36.0f -> ThermalStatus.LIGHT
                    else -> ThermalStatus.NORMAL
                }
                onThermalStatusUpdated(status)
            }
        }
        try {
            context.registerReceiver(receiver, filter)
            batteryReceiver = receiver
            Log.i(TAG, "Battery temperature fallback receiver registered")
        } catch (e: Exception) {
            Log.e(TAG, "Failed registering battery temperature receiver", e)
        }
    }

    private fun unregisterThermalMonitoring() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && powerManager != null && thermalListener != null) {
            try {
                powerManager.removeThermalStatusListener(thermalListener!!)
                thermalListener = null
            } catch (e: Exception) {
                Log.e(TAG, "Failed removing thermal status listener", e)
            }
        }
        if (batteryReceiver != null) {
            try {
                context.unregisterReceiver(batteryReceiver)
                batteryReceiver = null
            } catch (e: Exception) {
                Log.e(TAG, "Failed unregistering battery temperature receiver", e)
            }
        }
    }

    private fun registerMotionSensors() {
        if (sensorManager == null) return
        try {
            if (accelerometer != null) {
                sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL)
            }
            if (gyroscope != null) {
                sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_NORMAL)
            }
            Log.i(TAG, "3D Motion Vector accelerometer & gyroscope sensors registered")
        } catch (e: Exception) {
            Log.e(TAG, "Failed registering motion sensors for AdaptiveSensorEngine", e)
        }
    }

    private fun unregisterMotionSensors() {
        if (sensorManager != null) {
            try {
                sensorManager.unregisterListener(this)
            } catch (e: Exception) {
                Log.e(TAG, "Failed unregistering motion sensors", e)
            }
        }
    }

    private fun onThermalStatusUpdated(newStatus: ThermalStatus) {
        if (_thermalStatus.value != newStatus) {
            Log.w(TAG, "Thermal Status changed: ${_thermalStatus.value} -> $newStatus")
            _thermalStatus.value = newStatus
            reevaluateSamplingConfig()
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                val ax = event.values[0]
                val ay = event.values[1]
                val az = event.values[2]
                val mag = sqrt(ax * ax + ay * ay + az * az)
                val delta = abs(mag - SensorManager.GRAVITY_EARTH)
                synchronized(accelMagnitudeWindow) {
                    accelMagnitudeWindow.addLast(delta)
                    if (accelMagnitudeWindow.size > SAMPLE_WINDOW_LIMIT) accelMagnitudeWindow.removeFirst()
                }
            }
            Sensor.TYPE_GYROSCOPE -> {
                val gx = event.values[0]
                val gy = event.values[1]
                val gz = event.values[2]
                val angularVel = sqrt(gx * gx + gy * gy + gz * gz)
                synchronized(gyroMagnitudeWindow) {
                    gyroMagnitudeWindow.addLast(angularVel)
                    if (gyroMagnitudeWindow.size > SAMPLE_WINDOW_LIMIT) gyroMagnitudeWindow.removeFirst()
                }
            }
        }
        reevaluateSamplingConfig()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun reevaluateSamplingConfig() {
        val currentMotion = batteryOptimizationManager.motionState.value
        val currentThermal = _thermalStatus.value
        val newConfig = computeAdaptiveConfig(currentThermal, currentMotion)
        if (_samplingConfig.value != newConfig) {
            Log.i(TAG, "AdaptiveSamplingConfig updated: $newConfig")
            _samplingConfig.value = newConfig
        }
    }

    private fun computeAdaptiveConfig(
        thermal: ThermalStatus,
        motion: MotionState
    ): AdaptiveSamplingConfig {
        val basePolicy = batteryOptimizationManager.getCurrentPolicy()
        val isStationary = motion == MotionState.STATIONARY

        // Calculate thermal scaling multiplier
        val thermalMultiplier = when (thermal) {
            ThermalStatus.NORMAL -> 1.0
            ThermalStatus.LIGHT -> 1.25
            ThermalStatus.MODERATE -> 2.0
            ThermalStatus.SEVERE -> 4.0
            ThermalStatus.CRITICAL -> 8.0
            ThermalStatus.EMERGENCY -> 15.0
        }

        val dutyCycleRatio = when (thermal) {
            ThermalStatus.NORMAL, ThermalStatus.LIGHT -> 1.0f
            ThermalStatus.MODERATE -> 0.75f
            ThermalStatus.SEVERE -> 0.50f
            ThermalStatus.CRITICAL -> 0.25f
            ThermalStatus.EMERGENCY -> 0.10f
        }

        val locationInterval = (basePolicy.locationIntervalMs * thermalMultiplier).toLong().coerceAtLeast(30_000L)
        val healthSyncInterval = (basePolicy.healthSyncIntervalMs * thermalMultiplier).toLong().coerceAtLeast(60_000L)
        val dataSyncInterval = (basePolicy.dataSyncIntervalMs * thermalMultiplier).toLong().coerceAtLeast(5 * 60_000L)
        val sensorInterval = (basePolicy.sensorPollingIntervalMs * thermalMultiplier).toLong().coerceAtLeast(10_000L)

        return AdaptiveSamplingConfig(
            thermalStatus = thermal,
            motionState = motion,
            locationIntervalMs = if (isStationary) locationInterval * 2L else locationInterval,
            healthSyncIntervalMs = if (isStationary) healthSyncInterval * 2L else healthSyncInterval,
            dataSyncIntervalMs = dataSyncInterval,
            sensorPollingIntervalMs = if (isStationary) sensorInterval * 3L else sensorInterval,
            dutyCycleActiveRatio = dutyCycleRatio
        )
    }

    companion object {
        private const val TAG = "AdaptiveSensorEngine"
        private const val SAMPLE_WINDOW_LIMIT = 30
    }
}
