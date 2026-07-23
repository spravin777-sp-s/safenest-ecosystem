package com.safenest.child.core

import android.app.Application
import android.content.ComponentCallbacks2
import android.util.Log
import com.safenest.child.core.crash.CrashVaultManager
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.DeviceEventEntity
import com.safenest.child.core.memory.BitmapPool
import com.safenest.child.core.services.ChildServiceManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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

    @Inject
    lateinit var crashVaultManager: CrashVaultManager

    override fun onCreate() {
        super.onCreate()
        
        // Flush any crash vault records stored during previous uncaught fatal crashes
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val childId = dataStore.getChildIdSync() ?: "unknown"
                crashVaultManager.flushVaultToDatabase(db, childId)
            } catch (e: Exception) {
                Log.e("SafeNestChildApp", "Failed flushing crash vault on app startup", e)
            }
        }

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
                val childId = try {
                    runBlocking { dataStore.getChildIdSync() } ?: "unknown"
                } catch (e: Exception) {
                    "unknown"
                }
                crashVaultManager.recordCrash(thread, throwable, childId)
            } catch (e: Exception) {
                Log.e("SafeNestCrash", "Failed to vault crash log", e)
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
