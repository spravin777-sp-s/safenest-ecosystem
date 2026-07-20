package com.safenest.parent.data.remote

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.Query
import com.safenest.parent.constants.FirebaseConstants
import com.safenest.parent.data.models.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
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

@Singleton
class LogRepository @Inject constructor(
  private val firebase: FirebaseManager
) {
  private fun childCollection(childId: String, collection: String) =
    firebase.childCollection(childId, collection)

  fun observeAllLogs(childId: String): Flow<List<MasterLogEntry>> = callbackFlow {
    val allLogs = mutableMapOf<String, MasterLogEntry>()

    val listeners = mutableListOf<com.google.firebase.firestore.ListenerRegistration>()

    fun emitAll() {
      val sorted = allLogs.values.sortedByDescending { it.timestamp }
      trySend(sorted)
    }

    // Messages
    listeners.add(childCollection(childId, FirebaseConstants.Collections.MESSAGES)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(200)
      .addSnapshotListener { snap, _ ->
        snap?.documents?.forEach { doc ->
          val platform = doc.getString("platform") ?: return@forEach
          val contactName = doc.getString("contactName") ?: ""
          val text = doc.getString("messageText") ?: ""
          val direction = doc.getString("direction") ?: ""
//           val ts = doc.getTimestampAsLong("timestamp")
          if (ts == 0L) return@forEach
          allLogs["msg_${doc.id}"] = MasterLogEntry(
            id = "msg_${doc.id}",
            category = "messages",
            type = "message_$platform",
            title = "Message on $platform",
            description = "$direction from $contactName: ${text.take(100)}",
            severity = "info",
            sourceApp = platform,
            timestamp = ts
          )
          emitAll()
        }
      })

    // App Sessions
    listeners.add(childCollection(childId, FirebaseConstants.Collections.APP_SESSIONS)
      .orderBy("startTime", Query.Direction.DESCENDING)
      .limit(200)
      .addSnapshotListener { snap, _ ->
        snap?.documents?.forEach { doc ->
          val appName = doc.getString("appName") ?: return@forEach
          val pkg = doc.getString("packageName") ?: ""
          val duration = doc.getLong("durationSeconds")?.toInt() ?: 0
//           val ts = doc.getTimestampAsLong("startTime")
          if (ts == 0L) return@forEach
          allLogs["session_${doc.id}"] = MasterLogEntry(
            id = "session_${doc.id}",
            category = "apps",
            type = "app_session",
            title = "App used: $appName",
            description = "Used for ${duration / 60}m ${duration % 60}s",
            severity = "info",
            sourceApp = pkg,
            timestamp = ts
          )
          emitAll()
        }
      })

    // Calls
    listeners.add(childCollection(childId, FirebaseConstants.Collections.CALLS)
      .orderBy("startTime", Query.Direction.DESCENDING)
      .limit(100)
      .addSnapshotListener { snap, _ ->
        snap?.documents?.forEach { doc ->
          val name = doc.getString("contactName") ?: "Unknown"
          val direction = doc.getString("direction") ?: "unknown"
          val duration = doc.getLong("durationSeconds")?.toInt() ?: 0
//           val ts = doc.getTimestampAsLong("startTime")
          if (ts == 0L) return@forEach
          allLogs["call_${doc.id}"] = MasterLogEntry(
            id = "call_${doc.id}",
            category = "calls",
            type = "call_$direction",
            title = "${direction.replaceFirstChar { it.uppercase() }} call: $name",
            description = "Duration: ${duration / 60}m ${duration % 60}s",
            severity = if (direction == "missed") "warning" else "info",
            sourceApp = "phone",
            timestamp = ts
          )
          emitAll()
        }
      })

    // Locations
    listeners.add(childCollection(childId, FirebaseConstants.Collections.LOCATIONS)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(100)
      .addSnapshotListener { snap, _ ->
        snap?.documents?.forEach { doc ->
          val address = doc.getString("address") ?: ""
//           val ts = doc.getTimestampAsLong("timestamp")
          if (ts == 0L) return@forEach
          allLogs["loc_${doc.id}"] = MasterLogEntry(
            id = "loc_${doc.id}",
            category = "location",
            type = "location_update",
            title = "Location update",
            description = address.ifEmpty { "GPS coordinates updated" },
            severity = "info",
            sourceApp = "gps",
            timestamp = ts
          )
          emitAll()
        }
      })

    // Web History
    listeners.add(childCollection(childId, FirebaseConstants.Collections.WEB_HISTORY)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(200)
      .addSnapshotListener { snap, _ ->
        snap?.documents?.forEach { doc ->
          val domain = doc.getString("domain") ?: return@forEach
          val url = doc.getString("url") ?: ""
          val isBlocked = doc.getBoolean("isBlocked") ?: false
//           val ts = doc.getTimestampAsLong("timestamp")
          if (ts == 0L) return@forEach
          allLogs["web_${doc.id}"] = MasterLogEntry(
            id = "web_${doc.id}",
            category = "web",
            type = "web_visit",
            title = "Website visited: $domain",
            description = url.take(120),
            severity = if (isBlocked) "warning" else "info",
            sourceApp = doc.getString("browser") ?: "browser",
            timestamp = ts
          )
          emitAll()
        }
      })

    // Searches
    listeners.add(childCollection(childId, FirebaseConstants.Collections.SEARCHES)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(200)
      .addSnapshotListener { snap, _ ->
        snap?.documents?.forEach { doc ->
          val query = doc.getString("query") ?: return@forEach
          val platform = doc.getString("platform") ?: ""
          val isFlagged = doc.getBoolean("isFlagged") ?: false
//           val ts = doc.getTimestampAsLong("timestamp")
          if (ts == 0L) return@forEach
          allLogs["search_${doc.id}"] = MasterLogEntry(
            id = "search_${doc.id}",
            category = "web",
            type = "search_query",
            title = "Search: $query",
            description = "Platform: $platform",
            severity = if (isFlagged) "warning" else "info",
            sourceApp = platform,
            timestamp = ts
          )
          emitAll()
        }
      })

    // Alerts
    listeners.add(childCollection(childId, FirebaseConstants.Collections.ALERTS)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(100)
      .addSnapshotListener { snap, _ ->
        snap?.documents?.forEach { doc ->
          val type = doc.getString("type") ?: return@forEach
          val title = doc.getString("title") ?: ""
          val desc = doc.getString("description") ?: ""
          val severity = doc.getString("severity") ?: "info"
//           val ts = doc.getTimestampAsLong("timestamp")
          if (ts == 0L) return@forEach
          allLogs["alert_${doc.id}"] = MasterLogEntry(
            id = "alert_${doc.id}",
            category = "alerts",
            type = "alert_$type",
            title = "Alert: $title",
            description = desc,
            severity = severity,
            sourceApp = doc.getString("sourceApp") ?: "",
            timestamp = ts
          )
          emitAll()
        }
      })

    // Keyword Hits
    listeners.add(childCollection(childId, FirebaseConstants.Collections.KEYWORD_HITS)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(100)
      .addSnapshotListener { snap, _ ->
        snap?.documents?.forEach { doc ->
          val keyword = doc.getString("keyword") ?: return@forEach
          val category = doc.getString("category") ?: ""
          val sourceApp = doc.getString("sourceApp") ?: ""
          val severity = doc.getString("severity") ?: "warning"
//           val ts = doc.getTimestampAsLong("timestamp")
          if (ts == 0L) return@forEach
          allLogs["kw_${doc.id}"] = MasterLogEntry(
            id = "kw_${doc.id}",
            category = "alerts",
            type = "keyword_hit",
            title = "Keyword: $keyword",
            description = "Category: $category, Source: $sourceApp",
            severity = severity,
            sourceApp = sourceApp,
            timestamp = ts
          )
          emitAll()
        }
      })

    // Device Events
    listeners.add(childCollection(childId, FirebaseConstants.Collections.DEVICE_EVENTS)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(100)
      .addSnapshotListener { snap, _ ->
        snap?.documents?.forEach { doc ->
          val type = doc.getString("type") ?: return@forEach
          val detail = doc.get("detail") as? Map<String, Any> ?: emptyMap()
//           val ts = doc.getTimestampAsLong("timestamp")
          if (ts == 0L) return@forEach
          val severity = when (type) {
            "sim_change", "vpn_detected", "agent_tampered" -> "critical"
            "airplane_mode", "reboot", "low_battery" -> "warning"
            else -> "info"
          }
          allLogs["dev_${doc.id}"] = MasterLogEntry(
            id = "dev_${doc.id}",
            category = "device",
            type = "device_$type",
            title = "Device: ${type.replace("_", " ").replaceFirstChar { it.uppercase() }}",
            description = detail.entries.joinToString(", ") { "${it.key}: ${it.value}" },
            severity = severity,
            sourceApp = "system",
            timestamp = ts
          )
          emitAll()
        }
      })

    // SOS Events
    listeners.add(childCollection(childId, FirebaseConstants.Collections.SOS)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(20)
      .addSnapshotListener { snap, _ ->
        snap?.documents?.forEach { doc ->
          val address = doc.getString("address") ?: ""
//           val ts = doc.getTimestampAsLong("timestamp")
          if (ts == 0L) return@forEach
          allLogs["sos_${doc.id}"] = MasterLogEntry(
            id = "sos_${doc.id}",
            category = "sos",
            type = "sos",
            title = "SOS ALERT",
            description = "Emergency from child at $address",
            severity = "critical",
            sourceApp = "sos",
            timestamp = ts
          )
          emitAll()
        }
      })

    // Installed Apps (only new installs)
    listeners.add(childCollection(childId, FirebaseConstants.Collections.INSTALLED_APPS)
      .orderBy("installedAt", Query.Direction.DESCENDING)
      .limit(50)
      .addSnapshotListener { snap, _ ->
        snap?.documents?.forEach { doc ->
          val appName = doc.getString("appName") ?: return@forEach
          val pkg = doc.getString("packageName") ?: ""
//           val ts = doc.getTimestampAsLong("installedAt")
          if (ts == 0L) return@forEach
          allLogs["app_${doc.id}"] = MasterLogEntry(
            id = "app_${doc.id}",
            category = "device",
            type = "app_install",
            title = "App installed: $appName",
            description = pkg,
            severity = "warning",
            sourceApp = "system",
            timestamp = ts
          )
          emitAll()
        }
      })

    // Geofence Events
    listeners.add(childCollection(childId, FirebaseConstants.Collections.GEOFENCE_EVENTS)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(50)
      .addSnapshotListener { snap, _ ->
        snap?.documents?.forEach { doc ->
          val zoneName = doc.getString("zoneName") ?: return@forEach
          val type = doc.getString("type") ?: ""
//           val ts = doc.getTimestampAsLong("timestamp")
          if (ts == 0L) return@forEach
          allLogs["gf_${doc.id}"] = MasterLogEntry(
            id = "gf_${doc.id}",
            category = "location",
            type = "geofence_$type",
            title = "Geofence: $type $zoneName",
            description = "Child ${type} zone: $zoneName",
            severity = "warning",
            sourceApp = "geofence",
            timestamp = ts
          )
          emitAll()
        }
      })

    awaitClose { listeners.forEach { it.remove() } }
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
//         val ts = doc.getTimestampAsLong("timestamp")
        allLogs.add(MasterLogEntry(
          id = "msg_${doc.id}", category = "messages", type = "message",
          title = "Message: ${doc.getString("contactName") ?: "Unknown"}",
          description = doc.getString("messageText") ?: "",
          timestamp = ts
        ))
      }

      // 2. Calls
      val callsRes = childCollection(childId, FirebaseConstants.Collections.CALLS)
        .whereGreaterThanOrEqualTo("startTime", startOfDay)
        .whereLessThan("startTime", endOfDay)
        .get().await()
      callsRes.documents.forEach { doc ->
//         val ts = doc.getTimestampAsLong("startTime")
        allLogs.add(MasterLogEntry(
          id = "call_${doc.id}", category = "calls", type = "call",
          title = "Call: ${doc.getString("contactName") ?: "Unknown"}",
          description = "${doc.getLong("durationSeconds") ?: 0}s",
          timestamp = ts
        ))
      }

      // 3. App Sessions
      val appRes = childCollection(childId, FirebaseConstants.Collections.APP_SESSIONS)
        .whereGreaterThanOrEqualTo("startTime", startOfDay)
        .whereLessThan("startTime", endOfDay)
        .get().await()
      appRes.documents.forEach { doc ->
//         val ts = doc.getTimestampAsLong("startTime")
        allLogs.add(MasterLogEntry(
          id = "app_${doc.id}", category = "apps", type = "app_session",
          title = "App Used: ${doc.getString("appName") ?: "Unknown"}",
          description = "${doc.getLong("durationSeconds") ?: 0}s",
          timestamp = ts
        ))
      }

      // 4. Locations
      val locRes = childCollection(childId, FirebaseConstants.Collections.LOCATIONS)
        .whereGreaterThanOrEqualTo("timestamp", startOfDay)
        .whereLessThan("timestamp", endOfDay)
        .get().await()
      locRes.documents.forEach { doc ->
//         val ts = doc.getTimestampAsLong("timestamp")
        allLogs.add(MasterLogEntry(
          id = "loc_${doc.id}", category = "location", type = "location_update",
          title = "Location Update",
          description = doc.getString("address") ?: "",
          timestamp = ts
        ))
      }

      // 5. Device Events
      val devRes = childCollection(childId, FirebaseConstants.Collections.DEVICE_EVENTS)
        .whereGreaterThanOrEqualTo("timestamp", startOfDay)
        .whereLessThan("timestamp", endOfDay)
        .get().await()
      devRes.documents.forEach { doc ->
//         val ts = doc.getTimestampAsLong("timestamp")
        allLogs.add(MasterLogEntry(
          id = "dev_${doc.id}", category = "device", type = doc.getString("type") ?: "event",
          title = "Device Event: ${doc.getString("type")}",
          description = doc.get("detail")?.toString() ?: "",
          timestamp = ts
        ))
      }

      // 6. Web History
      val webRes = childCollection(childId, FirebaseConstants.Collections.WEB_HISTORY)
        .whereGreaterThanOrEqualTo("timestamp", startOfDay)
        .whereLessThan("timestamp", endOfDay)
        .get().await()
      webRes.documents.forEach { doc ->
//         val ts = doc.getTimestampAsLong("timestamp")
        allLogs.add(MasterLogEntry(
          id = "web_${doc.id}", category = "web", type = "website_visit",
          title = "Website: ${doc.getString("domain") ?: ""}",
          description = doc.getString("title") ?: "",
          timestamp = ts
        ))
      }

      // 7. Searches
      val searchRes = childCollection(childId, FirebaseConstants.Collections.SEARCHES)
        .whereGreaterThanOrEqualTo("timestamp", startOfDay)
        .whereLessThan("timestamp", endOfDay)
        .get().await()
      searchRes.documents.forEach { doc ->
//         val ts = doc.getTimestampAsLong("timestamp")
        allLogs.add(MasterLogEntry(
          id = "search_${doc.id}", category = "web", type = "search",
          title = "Search: ${doc.getString("query")}",
          description = doc.getString("platform") ?: "",
          timestamp = ts
        ))
      }

    } catch (e: Exception) {
      com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance().recordException(e)
    }

    return allLogs.sortedByDescending { it.timestamp }
  }
}
