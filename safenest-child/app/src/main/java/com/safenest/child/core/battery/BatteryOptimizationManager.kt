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
        updateState(null)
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

    private var lastReportedPct: Int = -1
    private var lastCharging: Boolean? = null
    private var lastSystemSaver: Boolean? = null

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
            _samplingPolicy.value = determinePolicy(pct, isCharging, isSystemSaver)
        }
    }

    private fun determinePolicy(pct: Int, isCharging: Boolean, isSystemSaver: Boolean): SamplingPolicy {
        return when {
            isCharging -> SamplingPolicy(
                tier = PowerTier.PERFORMANCE,
                locationIntervalMs = 30_000L,        // 30 seconds
                healthSyncIntervalMs = 60_000L,       // 1 minute
                dataSyncIntervalMs = 5 * 60_000L,     // 5 minutes
                liveKitHeartbeatIntervalMs = 15_000L  // 15 seconds
            )
            isSystemSaver || pct < 20 -> SamplingPolicy(
                tier = PowerTier.CRITICAL_SAVER,
                locationIntervalMs = 30 * 60_000L,    // 30 minutes
                healthSyncIntervalMs = 30 * 60_000L,   // 30 minutes
                dataSyncIntervalMs = 60 * 60_000L,    // 60 minutes
                liveKitHeartbeatIntervalMs = 120_000L // 120 seconds
            )
            pct <= 50 -> SamplingPolicy(
                tier = PowerTier.SAVER,
                locationIntervalMs = 10 * 60_000L,    // 10 minutes
                healthSyncIntervalMs = 15 * 60_000L,   // 15 minutes
                dataSyncIntervalMs = 30 * 60_000L,    // 30 minutes
                liveKitHeartbeatIntervalMs = 60_000L  // 60 seconds
            )
            else -> SamplingPolicy(
                tier = PowerTier.NORMAL,
                locationIntervalMs = 3 * 60_000L,     // 3 minutes
                healthSyncIntervalMs = 5 * 60_000L,    // 5 minutes
                dataSyncIntervalMs = 15 * 60_000L,    // 15 minutes
                liveKitHeartbeatIntervalMs = 30_000L  // 30 seconds
            )
        }
    }
}
