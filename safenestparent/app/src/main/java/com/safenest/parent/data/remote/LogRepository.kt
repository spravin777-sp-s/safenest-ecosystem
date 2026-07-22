package com.safenest.parent.data.remote

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.Query
import com.safenest.parent.constants.FirebaseConstants
import com.safenest.parent.data.network.RetryManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

data class MasterLogEntry(
  val id: String = "",
  val category: String = "",
  val type: String = "",
  val title: String = "",
  val description: String = "",
  val severity: String = "info",
  val sourceApp: String = "",
  val timestamp: Long = 0L,
  val rawData: String = ""
)

data class LogCursor(
  val lastTimestamp: Long = 0L,
  val lastDocId: String = ""
)

data class PaginatedLogResult(
  val logs: List<MasterLogEntry> = emptyList(),
  val nextCursor: LogCursor? = null,
  val hasMore: Boolean = false
)

@Singleton
class LogRepository @Inject constructor(
  private val firebase: FirebaseManager,
  private val retryManager: RetryManager
) {
  private fun childCollection(childId: String, collection: String) =
    firebase.childCollection(childId, collection)

  suspend fun getPagedLogs(
    childId: String,
    categoryFilter: String? = null,
    cursor: LogCursor? = null,
    pageSize: Int = 50
  ): PaginatedLogResult = retryManager.executeWithRetry {
    val limitPerCollection = (pageSize * 1.5).toInt().coerceAtLeast(20)
    val collectedEntries = mutableListOf<MasterLogEntry>()

    fun Query.applyCursorAndLimit(timestampField: String): Query {
      var q = this.orderBy(timestampField, Query.Direction.DESCENDING)
      if (cursor != null && cursor.lastTimestamp > 0L) {
        q = if (cursor.lastDocId.isNotEmpty()) {
          q.startAfter(cursor.lastTimestamp, cursor.lastDocId)
        } else {
          q.startAfter(cursor.lastTimestamp)
        }
      }
      return q.limit(limitPerCollection.toLong())
    }

    try {
      // 1. Messages
      if (categoryFilter == null || categoryFilter == "all" || categoryFilter == "messages") {
        val msgSnap = childCollection(childId, FirebaseConstants.Collections.MESSAGES)
          .applyCursorAndLimit("timestamp")
          .get().await()
        msgSnap.documents.forEach { doc ->
          val platform = doc.getString("platform") ?: "sms"
          val contactName = doc.getString("contactName") ?: ""
          val text = doc.getString("messageText") ?: ""
          val direction = doc.getString("direction") ?: ""
          val ts = doc.getLong("timestamp") ?: 0L
          if (ts > 0L) {
            collectedEntries.add(
              MasterLogEntry(
                id = "msg_${doc.id}",
                category = "messages",
                type = "message_$platform",
                title = "Message on $platform",
                description = "$direction from $contactName: ${text.take(100)}",
                severity = "info",
                sourceApp = platform,
                timestamp = ts
              )
            )
          }
        }
      }

      // 2. App Sessions
      if (categoryFilter == null || categoryFilter == "all" || categoryFilter == "apps") {
        val appSnap = childCollection(childId, FirebaseConstants.Collections.APP_SESSIONS)
          .applyCursorAndLimit("startTime")
          .get().await()
        appSnap.documents.forEach { doc ->
          val appName = doc.getString("appName") ?: "Unknown App"
          val pkg = doc.getString("packageName") ?: ""
          val duration = doc.getLong("durationSeconds")?.toInt() ?: 0
          val ts = doc.getLong("startTime") ?: 0L
          if (ts > 0L) {
            collectedEntries.add(
              MasterLogEntry(
                id = "session_${doc.id}",
                category = "apps",
                type = "app_session",
                title = "App used: $appName",
                description = "Used for ${duration / 60}m ${duration % 60}s",
                severity = "info",
                sourceApp = pkg,
                timestamp = ts
              )
            )
          }
        }
      }

      // 3. Calls
      if (categoryFilter == null || categoryFilter == "all" || categoryFilter == "calls") {
        val callSnap = childCollection(childId, FirebaseConstants.Collections.CALLS)
          .applyCursorAndLimit("startTime")
          .get().await()
        callSnap.documents.forEach { doc ->
          val name = doc.getString("contactName") ?: "Unknown"
          val direction = doc.getString("direction") ?: "unknown"
          val duration = doc.getLong("durationSeconds")?.toInt() ?: 0
          val ts = doc.getLong("startTime") ?: 0L
          if (ts > 0L) {
            collectedEntries.add(
              MasterLogEntry(
                id = "call_${doc.id}",
                category = "calls",
                type = "call_$direction",
                title = "${direction.replaceFirstChar { it.uppercase() }} call: $name",
                description = "Duration: ${duration / 60}m ${duration % 60}s",
                severity = if (direction == "missed") "warning" else "info",
                sourceApp = "phone",
                timestamp = ts
              )
            )
          }
        }
      }

      // 4. Locations
      if (categoryFilter == null || categoryFilter == "all" || categoryFilter == "location") {
        val locSnap = childCollection(childId, FirebaseConstants.Collections.LOCATIONS)
          .applyCursorAndLimit("timestamp")
          .get().await()
        locSnap.documents.forEach { doc ->
          val address = doc.getString("address") ?: ""
          val ts = doc.getLong("timestamp") ?: 0L
          if (ts > 0L) {
            collectedEntries.add(
              MasterLogEntry(
                id = "loc_${doc.id}",
                category = "location",
                type = "location_update",
                title = "Location update",
                description = address.ifEmpty { "GPS coordinates updated" },
                severity = "info",
                sourceApp = "gps",
                timestamp = ts
              )
            )
          }
        }
      }

      // 5. Web History
      if (categoryFilter == null || categoryFilter == "all" || categoryFilter == "web") {
        val webSnap = childCollection(childId, FirebaseConstants.Collections.WEB_HISTORY)
          .applyCursorAndLimit("timestamp")
          .get().await()
        webSnap.documents.forEach { doc ->
          val domain = doc.getString("domain") ?: return@forEach
          val url = doc.getString("url") ?: ""
          val isBlocked = doc.getBoolean("isBlocked") ?: false
          val ts = doc.getLong("timestamp") ?: 0L
          if (ts > 0L) {
            collectedEntries.add(
              MasterLogEntry(
                id = "web_${doc.id}",
                category = "web",
                type = "web_visit",
                title = "Website visited: $domain",
                description = url.take(120),
                severity = if (isBlocked) "warning" else "info",
                sourceApp = doc.getString("browser") ?: "browser",
                timestamp = ts
              )
            )
          }
        }
      }

      // 6. Searches
      if (categoryFilter == null || categoryFilter == "all" || categoryFilter == "web") {
        val searchSnap = childCollection(childId, FirebaseConstants.Collections.SEARCHES)
          .applyCursorAndLimit("timestamp")
          .get().await()
        searchSnap.documents.forEach { doc ->
          val query = doc.getString("query") ?: return@forEach
          val platform = doc.getString("platform") ?: ""
          val isFlagged = doc.getBoolean("isFlagged") ?: false
          val ts = doc.getLong("timestamp") ?: 0L
          if (ts > 0L) {
            collectedEntries.add(
              MasterLogEntry(
                id = "search_${doc.id}",
                category = "web",
                type = "search_query",
                title = "Search: $query",
                description = "Platform: $platform",
                severity = if (isFlagged) "warning" else "info",
                sourceApp = platform,
                timestamp = ts
              )
            )
          }
        }
      }

      // 7. Alerts
      if (categoryFilter == null || categoryFilter == "all" || categoryFilter == "alerts") {
        val alertSnap = childCollection(childId, FirebaseConstants.Collections.ALERTS)
          .applyCursorAndLimit("timestamp")
          .get().await()
        alertSnap.documents.forEach { doc ->
          val type = doc.getString("type") ?: return@forEach
          val title = doc.getString("title") ?: ""
          val desc = doc.getString("description") ?: ""
          val severity = doc.getString("severity") ?: "info"
          val ts = doc.getLong("timestamp") ?: 0L
          if (ts > 0L) {
            collectedEntries.add(
              MasterLogEntry(
                id = "alert_${doc.id}",
                category = "alerts",
                type = "alert_$type",
                title = "Alert: $title",
                description = desc,
                severity = severity,
                sourceApp = doc.getString("sourceApp") ?: "",
                timestamp = ts
              )
            )
          }
        }
      }

      // 8. Keyword Hits
      if (categoryFilter == null || categoryFilter == "all" || categoryFilter == "alerts") {
        val kwSnap = childCollection(childId, FirebaseConstants.Collections.KEYWORD_HITS)
          .applyCursorAndLimit("timestamp")
          .get().await()
        kwSnap.documents.forEach { doc ->
          val keyword = doc.getString("keyword") ?: return@forEach
          val category = doc.getString("category") ?: ""
          val sourceApp = doc.getString("sourceApp") ?: ""
          val severity = doc.getString("severity") ?: "warning"
          val ts = doc.getLong("timestamp") ?: 0L
          if (ts > 0L) {
            collectedEntries.add(
              MasterLogEntry(
                id = "kw_${doc.id}",
                category = "alerts",
                type = "keyword_hit",
                title = "Keyword: $keyword",
                description = "Category: $category, Source: $sourceApp",
                severity = severity,
                sourceApp = sourceApp,
                timestamp = ts
              )
            )
          }
        }
      }

      // 9. Device Events
      if (categoryFilter == null || categoryFilter == "all" || categoryFilter == "device") {
        val devSnap = childCollection(childId, FirebaseConstants.Collections.DEVICE_EVENTS)
          .applyCursorAndLimit("timestamp")
          .get().await()
        devSnap.documents.forEach { doc ->
          val type = doc.getString("type") ?: return@forEach
          val detail = doc.get("detail") as? Map<String, Any> ?: emptyMap()
          val ts = doc.getLong("timestamp") ?: 0L
          if (ts > 0L) {
            val severity = when (type) {
              "sim_change", "vpn_detected", "agent_tampered" -> "critical"
              "airplane_mode", "reboot", "low_battery" -> "warning"
              else -> "info"
            }
            collectedEntries.add(
              MasterLogEntry(
                id = "dev_${doc.id}",
                category = "device",
                type = "device_$type",
                title = "Device: ${type.replace("_", " ").replaceFirstChar { it.uppercase() }}",
                description = detail.entries.joinToString(", ") { "${it.key}: ${it.value}" },
                severity = severity,
                sourceApp = "system",
                timestamp = ts
              )
            )
          }
        }
      }

      // 10. SOS Events
      if (categoryFilter == null || categoryFilter == "all" || categoryFilter == "sos") {
        val sosSnap = childCollection(childId, FirebaseConstants.Collections.SOS)
          .applyCursorAndLimit("timestamp")
          .get().await()
        sosSnap.documents.forEach { doc ->
          val address = doc.getString("address") ?: ""
          val ts = doc.getLong("timestamp") ?: 0L
          if (ts > 0L) {
            collectedEntries.add(
              MasterLogEntry(
                id = "sos_${doc.id}",
                category = "sos",
                type = "sos",
                title = "SOS ALERT",
                description = "Emergency from child at $address",
                severity = "critical",
                sourceApp = "sos",
                timestamp = ts
              )
            )
          }
        }
      }

      // 11. Installed Apps
      if (categoryFilter == null || categoryFilter == "all" || categoryFilter == "device") {
        val appInstSnap = childCollection(childId, FirebaseConstants.Collections.INSTALLED_APPS)
          .applyCursorAndLimit("installedAt")
          .get().await()
        appInstSnap.documents.forEach { doc ->
          val appName = doc.getString("appName") ?: return@forEach
          val pkg = doc.getString("packageName") ?: ""
          val ts = doc.getLong("installedAt") ?: 0L
          if (ts > 0L) {
            collectedEntries.add(
              MasterLogEntry(
                id = "app_${doc.id}",
                category = "device",
                type = "app_install",
                title = "App installed: $appName",
                description = pkg,
                severity = "warning",
                sourceApp = "system",
                timestamp = ts
              )
            )
          }
        }
      }

      // 12. Geofence Events
      if (categoryFilter == null || categoryFilter == "all" || categoryFilter == "location") {
        val gfSnap = childCollection(childId, FirebaseConstants.Collections.GEOFENCE_EVENTS)
          .applyCursorAndLimit("timestamp")
          .get().await()
        gfSnap.documents.forEach { doc ->
          val zoneName = doc.getString("zoneName") ?: return@forEach
          val type = doc.getString("type") ?: ""
          val ts = doc.getLong("timestamp") ?: 0L
          if (ts > 0L) {
            collectedEntries.add(
              MasterLogEntry(
                id = "gf_${doc.id}",
                category = "location",
                type = "geofence_$type",
                title = "Geofence: $type $zoneName",
                description = "Child $type zone: $zoneName",
                severity = "warning",
                sourceApp = "geofence",
                timestamp = ts
              )
            )
          }
        }
      }
    } catch (e: Exception) {
      FirebaseCrashlytics.getInstance().recordException(e)
    }

    // K-Way Merge & Truncation to Page Size
    val sortedList = collectedEntries.sortedByDescending { it.timestamp }
    val pagedList = sortedList.take(pageSize)
    val hasMore = sortedList.size > pageSize

    val nextCursor = if (pagedList.isNotEmpty()) {
      val lastItem = pagedList.last()
      LogCursor(lastTimestamp = lastItem.timestamp, lastDocId = lastItem.id)
    } else {
      null
    }

    PaginatedLogResult(
      logs = pagedList,
      nextCursor = nextCursor,
      hasMore = hasMore
    )
  }

  fun observeAllLogs(childId: String): Flow<List<MasterLogEntry>> = flow {
    val result = getPagedLogs(childId = childId, pageSize = 200)
    emit(result.logs)
  }

  suspend fun getLogsForDate(childId: String, startOfDay: Long, endOfDay: Long): List<MasterLogEntry> {
    val allLogs = mutableListOf<MasterLogEntry>()

    try {
      // 1. Messages
      val msgRes = childCollection(childId, FirebaseConstants.Collections.MESSAGES)
        .whereGreaterThanOrEqualTo("timestamp", startOfDay)
        .whereLessThan("timestamp", endOfDay)
        .get().await()
      msgRes.documents.forEach { doc ->
        val ts = doc.getLong("timestamp") ?: 0L
        allLogs.add(
          MasterLogEntry(
            id = "msg_${doc.id}", category = "messages", type = "message",
            title = "Message: ${doc.getString("contactName") ?: "Unknown"}",
            description = doc.getString("messageText") ?: "",
            timestamp = ts
          )
        )
      }

      // 2. Calls
      val callsRes = childCollection(childId, FirebaseConstants.Collections.CALLS)
        .whereGreaterThanOrEqualTo("startTime", startOfDay)
        .whereLessThan("startTime", endOfDay)
        .get().await()
      callsRes.documents.forEach { doc ->
        val ts = doc.getLong("startTime") ?: 0L
        allLogs.add(
          MasterLogEntry(
            id = "call_${doc.id}", category = "calls", type = "call",
            title = "Call: ${doc.getString("contactName") ?: "Unknown"}",
            description = "${doc.getLong("durationSeconds") ?: 0}s",
            timestamp = ts
          )
        )
      }

      // 3. App Sessions
      val appRes = childCollection(childId, FirebaseConstants.Collections.APP_SESSIONS)
        .whereGreaterThanOrEqualTo("startTime", startOfDay)
        .whereLessThan("startTime", endOfDay)
        .get().await()
      appRes.documents.forEach { doc ->
        val ts = doc.getLong("startTime") ?: 0L
        allLogs.add(
          MasterLogEntry(
            id = "app_${doc.id}", category = "apps", type = "app_session",
            title = "App Used: ${doc.getString("appName") ?: "Unknown"}",
            description = "${doc.getLong("durationSeconds") ?: 0}s",
            timestamp = ts
          )
        )
      }

      // 4. Locations
      val locRes = childCollection(childId, FirebaseConstants.Collections.LOCATIONS)
        .whereGreaterThanOrEqualTo("timestamp", startOfDay)
        .whereLessThan("timestamp", endOfDay)
        .get().await()
      locRes.documents.forEach { doc ->
        val ts = doc.getLong("timestamp") ?: 0L
        allLogs.add(
          MasterLogEntry(
            id = "loc_${doc.id}", category = "location", type = "location_update",
            title = "Location Update",
            description = doc.getString("address") ?: "",
            timestamp = ts
          )
        )
      }

      // 5. Device Events
      val devRes = childCollection(childId, FirebaseConstants.Collections.DEVICE_EVENTS)
        .whereGreaterThanOrEqualTo("timestamp", startOfDay)
        .whereLessThan("timestamp", endOfDay)
        .get().await()
      devRes.documents.forEach { doc ->
        val ts = doc.getLong("timestamp") ?: 0L
        allLogs.add(
          MasterLogEntry(
            id = "dev_${doc.id}", category = "device", type = doc.getString("type") ?: "event",
            title = "Device Event: ${doc.getString("type")}",
            description = doc.get("detail")?.toString() ?: "",
            timestamp = ts
          )
        )
      }

      // 6. Web History
      val webRes = childCollection(childId, FirebaseConstants.Collections.WEB_HISTORY)
        .whereGreaterThanOrEqualTo("timestamp", startOfDay)
        .whereLessThan("timestamp", endOfDay)
        .get().await()
      webRes.documents.forEach { doc ->
        val ts = doc.getLong("timestamp") ?: 0L
        allLogs.add(
          MasterLogEntry(
            id = "web_${doc.id}", category = "web", type = "website_visit",
            title = "Website: ${doc.getString("domain") ?: ""}",
            description = doc.getString("title") ?: "",
            timestamp = ts
          )
        )
      }

      // 7. Searches
      val searchRes = childCollection(childId, FirebaseConstants.Collections.SEARCHES)
        .whereGreaterThanOrEqualTo("timestamp", startOfDay)
        .whereLessThan("timestamp", endOfDay)
        .get().await()
      searchRes.documents.forEach { doc ->
        val ts = doc.getLong("timestamp") ?: 0L
        allLogs.add(
          MasterLogEntry(
            id = "search_${doc.id}", category = "web", type = "search",
            title = "Search: ${doc.getString("query")}",
            description = doc.getString("platform") ?: "",
            timestamp = ts
          )
        )
      }

    } catch (e: Exception) {
      FirebaseCrashlytics.getInstance().recordException(e)
    }

    return allLogs.sortedByDescending { it.timestamp }
  }
}
