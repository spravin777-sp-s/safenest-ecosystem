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
import java.util.concurrent.TimeUnit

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

            // 1. Sync buffered events in strict chunks of 50 items with transactional markUploaded
            syncMessages(client)
            syncAppSessions(client)
            syncLocations(client)
            syncCalls(client)
            syncWebHistory(client)
            syncSearches(client)
            syncDeviceEvents(client)
            syncClipboard(client)
            syncSosEvents(client)
            syncAlerts(client)
            syncKeywordHits(client)
            syncGeofenceEvents(client)
            syncMonitoringRecords(client)
            syncDailyReports(client)

            // 2. Perform 7-day Room Database Record Cleanup
            perform7DayCleanup()

            Log.d("SyncWorker", "Full sync and 7-day database cleanup completed successfully")
            Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Sync worker execution failed: ${e.message}", e)
            Result.retry()
        }
    }

    private suspend fun syncMessages(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.messageDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { msg ->
                    mapOf(
                        "child_id" to msg.childId,
                        "platform" to msg.platform,
                        "direction" to msg.direction,
                        "contact_name" to msg.contactName,
                        "message_text" to msg.messageText,
                        "timestamp" to msg.timestamp
                    )
                }
                client.from("messages").upsert(payload)
                db.messageDao().markUploaded(chunk.map { it.id })
            } catch (e: Exception) {
                Log.w("SyncWorker", "Failed uploading message chunk: ${e.message}")
            }
        }
    }

    private suspend fun syncAppSessions(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.sessionDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { s ->
                    mapOf(
                        "child_id" to s.childId,
                        "package_name" to s.packageName,
                        "app_name" to s.appName,
                        "duration_seconds" to s.durationSeconds,
                        "start_time" to s.startTime,
                        "end_time" to s.endTime
                    )
                }
                client.from("app_sessions").upsert(payload)
                db.sessionDao().markUploaded(chunk.map { it.id })
            } catch (e: Exception) {
                Log.w("SyncWorker", "Failed uploading app session chunk: ${e.message}")
            }
        }
    }

    private suspend fun syncLocations(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.locationDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { loc ->
                    mapOf(
                        "child_id" to loc.childId,
                        "latitude" to loc.latitude,
                        "longitude" to loc.longitude,
                        "accuracy" to loc.accuracy,
                        "speed" to loc.speed,
                        "address" to loc.address,
                        "timestamp" to loc.timestamp
                    )
                }
                client.from("locations").upsert(payload)
                db.locationDao().markUploaded(chunk.map { it.id })
            } catch (e: Exception) {
                Log.w("SyncWorker", "Failed uploading location chunk: ${e.message}")
            }
        }
    }

    private suspend fun syncCalls(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.callDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { c ->
                    mapOf(
                        "child_id" to c.childId,
                        "contact_name" to c.contactName,
                        "contact_number" to c.contactNumber,
                        "direction" to c.direction,
                        "duration_seconds" to c.durationSeconds,
                        "start_time" to c.startTime
                    )
                }
                client.from("calls").upsert(payload)
                db.callDao().markUploaded(chunk.map { it.id })
            } catch (e: Exception) {
                Log.w("SyncWorker", "Failed uploading call chunk: ${e.message}")
            }
        }
    }

    private suspend fun syncWebHistory(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.webHistoryDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { w ->
                    mapOf(
                        "child_id" to w.childId,
                        "url" to w.url,
                        "domain" to w.domain,
                        "is_blocked" to w.isBlocked,
                        "browser" to w.browser,
                        "timestamp" to w.timestamp
                    )
                }
                client.from("web_history").upsert(payload)
                db.webHistoryDao().markUploaded(chunk.map { it.id })
            } catch (e: Exception) {
                Log.w("SyncWorker", "Failed uploading web history chunk: ${e.message}")
            }
        }
    }

    private suspend fun syncSearches(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.searchDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { s ->
                    mapOf(
                        "child_id" to s.childId,
                        "query" to s.query,
                        "platform" to s.platform,
                        "is_flagged" to s.isFlagged,
                        "timestamp" to s.timestamp
                    )
                }
                client.from("searches").upsert(payload)
                db.searchDao().markUploaded(chunk.map { it.id })
            } catch (e: Exception) {
                Log.w("SyncWorker", "Failed uploading search chunk: ${e.message}")
            }
        }
    }

    private suspend fun syncDeviceEvents(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.eventDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { e ->
                    mapOf(
                        "child_id" to e.childId,
                        "type" to e.type,
                        "detail" to e.detail,
                        "timestamp" to e.timestamp
                    )
                }
                client.from("device_events").upsert(payload)
                db.eventDao().markUploaded(chunk.map { it.id })
            } catch (e2: Exception) {
                Log.w("SyncWorker", "Failed uploading device event chunk: ${e2.message}")
            }
        }
    }

    private suspend fun syncClipboard(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.clipboardDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { c ->
                    mapOf(
                        "child_id" to c.childId,
                        "content" to c.content,
                        "source_app" to c.sourceApp,
                        "is_flagged" to c.isFlagged,
                        "timestamp" to c.timestamp
                    )
                }
                client.from("clipboard").upsert(payload)
                db.clipboardDao().markUploaded(chunk.map { it.id })
            } catch (e: Exception) {
                Log.w("SyncWorker", "Failed uploading clipboard chunk: ${e.message}")
            }
        }
    }

    private suspend fun syncSosEvents(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.sosEventDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { s ->
                    mapOf(
                        "child_id" to s.childId,
                        "latitude" to s.latitude,
                        "longitude" to s.longitude,
                        "address" to s.address,
                        "timestamp" to s.timestamp
                    )
                }
                client.from("sos_events").upsert(payload)
                db.sosEventDao().markUploaded(chunk.map { it.id })
            } catch (e: Exception) {
                Log.w("SyncWorker", "Failed uploading SOS event chunk: ${e.message}")
            }
        }
    }

    private suspend fun syncAlerts(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.alertDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { a ->
                    mapOf(
                        "child_id" to a.childId,
                        "type" to a.type,
                        "severity" to a.severity,
                        "title" to a.title,
                        "description" to a.description,
                        "source_app" to a.sourceApp,
                        "source_data" to a.sourceData,
                        "is_read" to a.isRead,
                        "is_dismissed" to a.isDismissed,
                        "timestamp" to a.timestamp
                    )
                }
                client.from("alerts").upsert(payload)
                db.alertDao().markUploaded(chunk.map { it.id })
            } catch (e: Exception) {
                Log.w("SyncWorker", "Failed uploading alert chunk: ${e.message}")
            }
        }
    }

    private suspend fun syncKeywordHits(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.keywordHitDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { k ->
                    mapOf(
                        "child_id" to k.childId,
                        "keyword" to k.keyword,
                        "category" to k.category,
                        "context" to k.context,
                        "source_app" to k.sourceApp,
                        "contact_name" to k.contactName,
                        "severity" to k.severity,
                        "timestamp" to k.timestamp
                    )
                }
                client.from("keyword_hits").upsert(payload)
                db.keywordHitDao().markUploaded(chunk.map { it.id })
            } catch (e: Exception) {
                Log.w("SyncWorker", "Failed uploading keyword hit chunk: ${e.message}")
            }
        }
    }

    private suspend fun syncGeofenceEvents(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.geofenceEventDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { g ->
                    mapOf(
                        "child_id" to g.childId,
                        "zone_id" to g.zoneId,
                        "zone_name" to g.zoneName,
                        "type" to g.type,
                        "latitude" to g.latitude,
                        "longitude" to g.longitude,
                        "timestamp" to g.timestamp
                    )
                }
                client.from("geofence_events").upsert(payload)
                db.geofenceEventDao().markUploaded(chunk.map { it.id })
            } catch (e: Exception) {
                Log.w("SyncWorker", "Failed uploading geofence event chunk: ${e.message}")
            }
        }
    }

    private suspend fun syncMonitoringRecords(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.monitoringRecordDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { m ->
                    mapOf(
                        "record_id" to m.recordId,
                        "child_id" to m.childId,
                        "type" to m.type,
                        "scheduled_at" to m.scheduledAt,
                        "started_at" to m.startedAt,
                        "ended_at" to m.endedAt,
                        "duration_ms" to m.durationMs,
                        "file_url" to m.fileUrl,
                        "file_size" to m.fileSize,
                        "status" to m.status,
                        "error_message" to m.errorMessage,
                        "peak_decibels" to m.peakDecibels,
                        "avg_decibels" to m.avgDecibels,
                        "camera_mode" to m.cameraMode,
                        "resolution" to m.resolution,
                        "frame_count" to m.frameCount,
                        "fps" to m.fps
                    )
                }
                client.from("monitoring_records").upsert(payload)
                db.monitoringRecordDao().markUploaded(chunk.map { it.id })
            } catch (e: Exception) {
                Log.w("SyncWorker", "Failed uploading monitoring record chunk: ${e.message}")
            }
        }
    }

    private suspend fun syncDailyReports(client: io.github.jan.supabase.SupabaseClient) {
        val rows = db.dailyReportDao().getPendingUploads(100)
        rows.chunked(50).forEach { chunk ->
            try {
                val payload = chunk.map { d ->
                    mapOf(
                        "child_id" to d.childId,
                        "date" to d.date,
                        "wellness_score" to d.wellnessScore,
                        "total_screen_seconds" to d.totalScreenSeconds,
                        "total_messages" to d.totalMessages,
                        "total_calls" to d.totalCalls,
                        "total_alerts" to d.totalAlerts,
                        "locations_visited" to d.locationsVisited,
                        "sites_visited" to d.sitesVisited,
                        "ai_summary" to d.aiSummary,
                        "recommendations" to d.recommendations
                    )
                }
                client.from("daily_reports").upsert(payload)
                db.dailyReportDao().markUploaded(chunk.map { it.id })
            } catch (e: Exception) {
                Log.w("SyncWorker", "Failed uploading daily report chunk: ${e.message}")
            }
        }
    }

    private suspend fun perform7DayCleanup() {
        val cutoffTimestamp = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)
        Log.d("SyncWorker", "Executing 7-day Room database cleanup for records older than: $cutoffTimestamp")

        db.messageDao().deleteOldRecords(cutoffTimestamp)
        db.sessionDao().deleteOldRecords(cutoffTimestamp)
        db.locationDao().deleteOldRecords(cutoffTimestamp)
        db.callDao().deleteOldRecords(cutoffTimestamp)
        db.webHistoryDao().deleteOldRecords(cutoffTimestamp)
        db.searchDao().deleteOldRecords(cutoffTimestamp)
        db.eventDao().deleteOldRecords(cutoffTimestamp)
        db.clipboardDao().deleteOldRecords(cutoffTimestamp)
        db.sosEventDao().deleteOldRecords(cutoffTimestamp)
        db.alertDao().deleteOldRecords(cutoffTimestamp)
        db.keywordHitDao().deleteOldRecords(cutoffTimestamp)
        db.geofenceEventDao().deleteOldRecords(cutoffTimestamp)
        db.monitoringRecordDao().deleteOldRecords(cutoffTimestamp)
        db.dailyReportDao().deleteOldRecords(cutoffTimestamp)
        db.liveKitMetadataDao().deleteOldRecords(cutoffTimestamp)

        Log.d("SyncWorker", "7-day Room database cleanup complete.")
    }
}
