package com.safenest.child.core.services

import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.safenest.child.core.battery.AdaptiveSensorEngine
import com.safenest.child.core.battery.PowerGuardian
import com.safenest.child.schedule.MonitoringForegroundService
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChildServiceManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val watchdog: ForegroundServiceWatchdog,
    private val powerGuardian: PowerGuardian,
    private val adaptiveSensorEngine: AdaptiveSensorEngine
) {
    private var isManagerInitialized = false

    fun initialize() {
        if (isManagerInitialized) return
        isManagerInitialized = true
        Log.i(TAG, "Initializing ChildServiceManager, PowerGuardian & AdaptiveSensorEngine...")
        powerGuardian.startGuardian()
        adaptiveSensorEngine.startEngine()
        startAllCoreServices()
        watchdog.startWatchdog()
    }

    fun startAllCoreServices() {
        startServiceSafely(MainMonitoringService::class.java)
        watchdog.registerService(MainMonitoringService::class.java)
    }

    fun stopAllCoreServices() {
        Log.i(TAG, "Stopping all core services and watchdog...")
        watchdog.stopWatchdog()
        stopServiceSafely(MainMonitoringService::class.java)
        stopServiceSafely(MonitoringForegroundService::class.java)
    }

    fun startServiceSafely(serviceClass: Class<*>, extras: Intent.() -> Unit = {}) {
        try {
            val intent = Intent(context, serviceClass).apply(extras)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            watchdog.registerService(serviceClass)
            Log.i(TAG, "Started service: ${serviceClass.simpleName}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start service ${serviceClass.simpleName}", e)
        }
    }

    fun stopServiceSafely(serviceClass: Class<*>) {
        try {
            watchdog.unregisterService(serviceClass)
            val intent = Intent(context, serviceClass)
            context.stopService(intent)
            Log.i(TAG, "Stopped service: ${serviceClass.simpleName}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop service ${serviceClass.simpleName}", e)
        }
    }

    fun reportHeartbeat(serviceClass: Class<*>) {
        watchdog.reportHeartbeat(serviceClass)
    }

    fun onTrimMemorySignal(level: Int) {
        Log.w(TAG, "OS Low Memory Signal received (level: $level). Performing background service health check...")
        watchdog.performWatchdogCheck()
    }

    fun onLowMemorySignal() {
        Log.w(TAG, "OS Critical Low Memory Signal. Ensuring core services remain alive...")
        watchdog.performWatchdogCheck()
    }

    companion object {
        private const val TAG = "ChildServiceManager"
    }
}
