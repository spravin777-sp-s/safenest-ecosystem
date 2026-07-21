package com.safenest.child.monitoring.device

import android.util.Log
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.DeviceEventEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppInstallMonitor @Inject constructor(
    private val db: SafeNestDatabase
) {
    private val scope = CoroutineScope(Dispatchers.IO)

    fun recordInstall(childId: String, packageName: String) {
        record(childId, "APP_INSTALL", packageName)
    }

    fun recordUninstall(childId: String, packageName: String) {
        record(childId, "APP_UNINSTALL", packageName)
    }

    private fun record(childId: String, type: String, detail: String) {
        scope.launch {
            try {
                db.eventDao().insert(DeviceEventEntity(
                    childId = childId, type = type, detail = detail,
                    timestamp = System.currentTimeMillis()
                ))
                Log.d("AppInstallMonitor", "$type: $detail")
            } catch (e: Exception) {
                Log.e("AppInstallMonitor", "Failed to record: ${e.message}")
            }
        }
    }
}
