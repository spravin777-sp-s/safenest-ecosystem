package com.safenest.child.monitoring.calls

import android.content.Context
import android.provider.CallLog
import android.util.Log
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.CallEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CallLogMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: SafeNestDatabase
) {
    private val scope = CoroutineScope(Dispatchers.IO)

    fun sync(childId: String, sinceTimestamp: Long = System.currentTimeMillis() - 24 * 60 * 60 * 1000L) {
        scope.launch {
            try {
                val resolver = context.contentResolver
                val cursor = resolver.query(
                    CallLog.Calls.CONTENT_URI,
                    arrayOf(CallLog.Calls.NUMBER, CallLog.Calls.CACHED_NAME, CallLog.Calls.TYPE, CallLog.Calls.DURATION, CallLog.Calls.DATE),
                    "${CallLog.Calls.DATE} >= ?",
                    arrayOf(sinceTimestamp.toString()),
                    "${CallLog.Calls.DATE} DESC"
                )
                var count = 0
                cursor?.use { c ->
                    val numIdx = c.getColumnIndex(CallLog.Calls.NUMBER)
                    val nameIdx = c.getColumnIndex(CallLog.Calls.CACHED_NAME)
                    val typeIdx = c.getColumnIndex(CallLog.Calls.TYPE)
                    val durIdx = c.getColumnIndex(CallLog.Calls.DURATION)
                    val dateIdx = c.getColumnIndex(CallLog.Calls.DATE)
                    while (c.moveToNext()) {
                        val direction = when (c.getInt(typeIdx)) {
                            CallLog.Calls.INCOMING_TYPE -> "INCOMING"
                            CallLog.Calls.OUTGOING_TYPE -> "OUTGOING"
                            else -> "MISSED"
                        }
                        val entity = CallEntity(
                            childId = childId,
                            contactName = c.getString(nameIdx) ?: "",
                            contactNumber = c.getString(numIdx) ?: "",
                            isKnownContact = !c.getString(nameIdx).isNullOrEmpty(),
                            direction = direction,
                            durationSeconds = c.getLong(durIdx),
                            startTime = c.getLong(dateIdx),
                            endTime = c.getLong(dateIdx) + c.getLong(durIdx) * 1000
                        )
                        db.callDao().insert(entity)
                        count++
                    }
                }
                Log.d("CallLogMonitor", "Synced $count calls")
            } catch (e: Exception) {
                Log.e("CallLogMonitor", "Failed to sync call log: ${e.message}")
            }
        }
    }
}
