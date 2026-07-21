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
class DeviceEventMonitor @Inject constructor(
    private val db: SafeNestDatabase
) {
    private val scope = CoroutineScope(Dispatchers.IO)

    fun record(childId: String, type: String, detail: String = "") {
        scope.launch {
            try {
                val entity = DeviceEventEntity(
                    childId = childId,
                    type = type,
                    detail = detail,
                    timestamp = System.currentTimeMillis()
                )
                db.eventDao().insert(entity)
                Log.d("DeviceEventMonitor", "Recorded event: $type")
            } catch (e: Exception) {
                Log.e("DeviceEventMonitor", "Failed to record device event: ${e.message}")
            }
        }
    }
}
