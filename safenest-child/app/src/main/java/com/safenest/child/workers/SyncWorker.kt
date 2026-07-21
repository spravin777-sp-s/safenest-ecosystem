package com.safenest.child.workers

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.supabase.SupabaseManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val db: SafeNestDatabase,
    private val supabaseManager: SupabaseManager
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val client = supabaseManager.primaryClient

            // 1. Messages
            db.messageDao().getPendingUploads(100).takeIf { it.isNotEmpty() }?.let { rows ->
                rows.forEach { msg ->
                    try {
                        client.from("messages").upsert(mapOf(
                            "child_id" to msg.childId, "platform" to msg.platform,
                            "direction" to msg.direction, "contact_name" to msg.contactName,
                            "message_text" to msg.messageText, "timestamp" to msg.timestamp
                        ))
                    } catch (e: Exception) { Log.w("SyncWorker", "msg upload fail: ${e.message}") }
                }
                db.messageDao().markUploaded(rows.map { it.id })
                Log.d("SyncWorker", "Synced ${rows.size} messages")
            }

            // 2. App Sessions
            db.sessionDao().getPendingUploads(100).takeIf { it.isNotEmpty() }?.let { rows ->
                rows.forEach { s ->
                    try {
                        client.from("app_sessions").upsert(mapOf(
                            "child_id" to s.childId, "package_name" to s.packageName,
                            "app_name" to s.appName, "duration_seconds" to s.durationSeconds,
                            "start_time" to s.startTime, "end_time" to s.endTime
                        ))
                    } catch (e: Exception) { Log.w("SyncWorker", "session upload fail: ${e.message}") }
                }
                db.sessionDao().markUploaded(rows.map { it.id })
                Log.d("SyncWorker", "Synced ${rows.size} sessions")
            }

            // 3. Locations
            db.locationDao().getPendingUploads(100).takeIf { it.isNotEmpty() }?.let { rows ->
                rows.forEach { loc ->
                    try {
                        client.from("locations").upsert(mapOf(
                            "child_id" to loc.childId, "latitude" to loc.latitude,
                            "longitude" to loc.longitude, "accuracy" to loc.accuracy,
                            "speed" to loc.speed, "address" to loc.address,
                            "timestamp" to loc.timestamp
                        ))
                    } catch (e: Exception) { Log.w("SyncWorker", "location upload fail: ${e.message}") }
                }
                db.locationDao().markUploaded(rows.map { it.id })
                Log.d("SyncWorker", "Synced ${rows.size} locations")
            }

            // 4. Calls
            db.callDao().getPendingUploads(100).takeIf { it.isNotEmpty() }?.let { rows ->
                rows.forEach { c ->
                    try {
                        client.from("calls").upsert(mapOf(
                            "child_id" to c.childId, "contact_name" to c.contactName,
                            "contact_number" to c.contactNumber, "direction" to c.direction,
                            "duration_seconds" to c.durationSeconds, "start_time" to c.startTime
                        ))
                    } catch (e: Exception) { Log.w("SyncWorker", "call upload fail: ${e.message}") }
                }
                db.callDao().markUploaded(rows.map { it.id })
                Log.d("SyncWorker", "Synced ${rows.size} calls")
            }

            // 5. Web History
            db.webHistoryDao().getPendingUploads(100).takeIf { it.isNotEmpty() }?.let { rows ->
                rows.forEach { w ->
                    try {
                        client.from("web_history").upsert(mapOf(
                            "child_id" to w.childId, "url" to w.url, "domain" to w.domain,
                            "is_blocked" to w.isBlocked, "browser" to w.browser, "timestamp" to w.timestamp
                        ))
                    } catch (e: Exception) { Log.w("SyncWorker", "web upload fail: ${e.message}") }
                }
                db.webHistoryDao().markUploaded(rows.map { it.id })
                Log.d("SyncWorker", "Synced ${rows.size} web history entries")
            }

            // 6. Searches
            db.searchDao().getPendingUploads(100).takeIf { it.isNotEmpty() }?.let { rows ->
                rows.forEach { s ->
                    try {
                        client.from("searches").upsert(mapOf(
                            "child_id" to s.childId, "query" to s.query,
                            "platform" to s.platform, "is_flagged" to s.isFlagged, "timestamp" to s.timestamp
                        ))
                    } catch (e: Exception) { Log.w("SyncWorker", "search upload fail: ${e.message}") }
                }
                db.searchDao().markUploaded(rows.map { it.id })
                Log.d("SyncWorker", "Synced ${rows.size} searches")
            }

            // 7. Device Events
            db.eventDao().getPendingUploads(100).takeIf { it.isNotEmpty() }?.let { rows ->
                rows.forEach { e ->
                    try {
                        client.from("device_events").upsert(mapOf(
                            "child_id" to e.childId, "type" to e.type,
                            "detail" to e.detail, "timestamp" to e.timestamp
                        ))
                    } catch (e2: Exception) { Log.w("SyncWorker", "event upload fail: ${e2.message}") }
                }
                db.eventDao().markUploaded(rows.map { it.id })
                Log.d("SyncWorker", "Synced ${rows.size} device events")
            }

            // 8. Clipboard
            db.clipboardDao().getPendingUploads(100).takeIf { it.isNotEmpty() }?.let { rows ->
                rows.forEach { c ->
                    try {
                        client.from("clipboard").upsert(mapOf(
                            "child_id" to c.childId, "content" to c.content,
                            "source_app" to c.sourceApp, "is_flagged" to c.isFlagged, "timestamp" to c.timestamp
                        ))
                    } catch (e: Exception) { Log.w("SyncWorker", "clipboard upload fail: ${e.message}") }
                }
                db.clipboardDao().markUploaded(rows.map { it.id })
                Log.d("SyncWorker", "Synced ${rows.size} clipboard entries")
            }

            // 9. SOS Events
            db.sosEventDao().getPendingUploads(100).takeIf { it.isNotEmpty() }?.let { rows ->
                rows.forEach { s ->
                    try {
                        client.from("sos_events").upsert(mapOf(
                            "child_id" to s.childId, "latitude" to s.latitude,
                            "longitude" to s.longitude, "address" to s.address, "timestamp" to s.timestamp
                        ))
                    } catch (e: Exception) { Log.w("SyncWorker", "sos upload fail: ${e.message}") }
                }
                db.sosEventDao().markUploaded(rows.map { it.id })
                Log.d("SyncWorker", "Synced ${rows.size} SOS events")
            }

            Log.d("SyncWorker", "Full sync completed successfully")
            Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Sync failed: ${e.message}", e)
            Result.retry()
        }
    }
}
