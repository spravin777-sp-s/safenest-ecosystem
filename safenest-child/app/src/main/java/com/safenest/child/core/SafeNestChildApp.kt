package com.safenest.child.core

import android.app.Application
import android.content.ComponentCallbacks2
import android.util.Log
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.DeviceEventEntity
import com.safenest.child.core.memory.BitmapPool
import com.safenest.child.core.services.ChildServiceManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltAndroidApp
class SafeNestChildApp : Application(), ComponentCallbacks2 {

    @Inject
    lateinit var db: SafeNestDatabase
    
    @Inject
    lateinit var dataStore: DataStoreManager

    @Inject
    lateinit var bitmapPool: BitmapPool

    @Inject
    lateinit var childServiceManager: ChildServiceManager

    override fun onCreate() {
        super.onCreate()
        
        // Initialize child background service manager & watchdog
        try {
            childServiceManager.initialize()
        } catch (e: Exception) {
            Log.e("SafeNestChildApp", "Failed to initialize ChildServiceManager", e)
        }

        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e("SafeNestCrash", "Uncaught exception", throwable)
            try {
                val stackTrace = Log.getStackTraceString(throwable)
                runBlocking {
                    val childId = dataStore.getChildIdSync() ?: "unknown"
                    db.eventDao().insert(
                        DeviceEventEntity(
                            childId = childId,
                            type = "fatal_crash",
                            detail = stackTrace,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
            } catch (e: Exception) {
                Log.e("SafeNestCrash", "Failed to save crash log", e)
            }
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        Log.w("SafeNestChildApp", "Application level onTrimMemory called with level: $level")
        try {
            bitmapPool.trimMemory(level)
            childServiceManager.onTrimMemorySignal(level)
        } catch (e: Exception) {
            Log.e("SafeNestChildApp", "Error during onTrimMemory handling", e)
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        Log.w("SafeNestChildApp", "Application level onLowMemory called. Evicting all bitmap pools and audio caches.")
        try {
            bitmapPool.clearPool()
            childServiceManager.onLowMemorySignal()
            System.gc()
        } catch (e: Exception) {
            Log.e("SafeNestChildApp", "Error during onLowMemory handling", e)
        }
    }
}
