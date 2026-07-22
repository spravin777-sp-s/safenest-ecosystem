package com.safenest.child.monitoring.location

import android.util.Log
import com.safenest.child.core.battery.BatteryOptimizationManager
import com.safenest.child.core.battery.SamplingPolicy
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationMonitor @Inject constructor(
    private val batteryOptimizationManager: BatteryOptimizationManager
) {
    val samplingPolicy: StateFlow<SamplingPolicy> = batteryOptimizationManager.samplingPolicy

    fun getLocationUpdateIntervalMs(): Long {
        val policy = batteryOptimizationManager.getCurrentPolicy()
        Log.d(TAG, "Dynamic location update interval: ${policy.locationIntervalMs}ms (tier: ${policy.tier}, stationary: ${policy.isStationary})")
        return policy.locationIntervalMs
    }

    companion object {
        private const val TAG = "LocationMonitor"
    }
}
