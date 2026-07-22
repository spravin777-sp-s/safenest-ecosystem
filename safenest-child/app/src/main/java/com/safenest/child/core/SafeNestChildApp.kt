package com.safenest.child.core
import android.app.Application
import android.util.Log
import com.safenest.child.core.data.local.entity.DeviceEventEntity
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase

@HiltAndroidApp
class SafeNestChildApp : Application() {

    @Inject
    lateinit var db: SafeNestDatabase
    
    @Inject
    lateinit var dataStore: DataStoreManager

    override fun onCreate() {
        super.onCreate()
        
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
}
