package com.safenest.parent.data.remote

import com.google.firebase.Timestamp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.safenest.parent.data.models.*
import com.safenest.parent.constants.FirebaseConstants
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreDataSource @Inject constructor(
  private val firebase: FirebaseManager
) {
  // ── CHILD STATUS (Realtime DB — live) ──
  fun observeLiveStatus(childId: String): Flow<ChildStatus> = callbackFlow {
    val ref = firebase.statusRef(childId)
    val listener = ref.addValueEventListener(object : ValueEventListener {
      override fun onDataChange(snapshot: DataSnapshot) {
        val status = ChildStatus(
          online = snapshot.child(FirebaseConstants.RealtimeDb.StatusFields.ONLINE).getValue(Boolean::class.java) ?: false,
          lastSeen = snapshot.child(FirebaseConstants.RealtimeDb.StatusFields.LAST_SEEN).getValue(Long::class.java) ?: 0L,
          batteryLevel = snapshot.child(FirebaseConstants.RealtimeDb.StatusFields.BATTERY_LEVEL).getValue(Int::class.java) ?: 0,
          batteryCharging = snapshot.child(FirebaseConstants.RealtimeDb.StatusFields.BATTERY_CHARGING).getValue(Boolean::class.java) ?: false,
          networkType = snapshot.child(FirebaseConstants.RealtimeDb.StatusFields.NETWORK_TYPE).getValue(String::class.java) ?: "",
          wifiName = snapshot.child(FirebaseConstants.RealtimeDb.StatusFields.WIFI_NAME).getValue(String::class.java) ?: "",
          latitude = snapshot.child(FirebaseConstants.RealtimeDb.StatusFields.LATITUDE).getValue(Double::class.java) ?: 0.0,
          longitude = snapshot.child(FirebaseConstants.RealtimeDb.StatusFields.LONGITUDE).getValue(Double::class.java) ?: 0.0,
          accuracy = snapshot.child(FirebaseConstants.RealtimeDb.StatusFields.ACCURACY).getValue(Double::class.java) ?: 0.0,
          speed = snapshot.child(FirebaseConstants.RealtimeDb.StatusFields.SPEED).getValue(Double::class.java) ?: 0.0,
          locationUpdatedAt = snapshot.child(FirebaseConstants.RealtimeDb.StatusFields.LOCATION_UPDATED_AT).getValue(Long::class.java) ?: 0L,
          currentApp = snapshot.child(FirebaseConstants.RealtimeDb.StatusFields.CURRENT_APP).getValue(String::class.java) ?: "",
          screenOn = snapshot.child(FirebaseConstants.RealtimeDb.StatusFields.SCREEN_ON).getValue(Boolean::class.java) ?: false,
          lastSync = snapshot.child(FirebaseConstants.RealtimeDb.StatusFields.LAST_SYNC).getValue(Long::class.java) ?: 0L
        )
        trySend(status)
      }
      override fun onCancelled(error: DatabaseError) {
        FirebaseCrashlytics.getInstance().recordException(error.toException())
        close(error.toException())
      }
    })
    awaitClose { ref.removeEventListener(listener) }
  }

  // ── MESSAGES ──
  fun observeRecentMessages(childId: String, limit: Int = 50): Flow<List<Message>> =
    callbackFlow {
      val listener = firebase.childCollection(childId, FirebaseConstants.Collections.MESSAGES)
        .orderBy("timestamp", Query.Direction.DESCENDING)
        .limit(limit.toLong())
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            FirebaseCrashlytics.getInstance().recordException(error)
            return@addSnapshotListener
          }
          val messages = snapshot?.documents?.mapNotNull { doc ->
            doc.toMessage()
          } ?: emptyList()
          trySend(messages)
        }
      awaitClose { listener.remove() }
    }

  suspend fun getMessages(
    childId: String,
    startAfter: DocumentSnapshot? = null,
    limit: Int = 50,
    platform: String? = null,
    contactId: String? = null,
    startDate: Long? = null,
    endDate: Long? = null
  ): Pair<List<Message>, DocumentSnapshot?> {
    var query = firebase.childCollection(childId, FirebaseConstants.Collections.MESSAGES)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(limit.toLong())

    platform?.let { query = query.whereEqualTo("platform", it) }
    contactId?.let { query = query.whereEqualTo("contactId", it) }
    startDate?.let { query = query.whereGreaterThanOrEqualTo("timestamp", startDate) }
    endDate?.let { query = query.whereLessThanOrEqualTo("timestamp", endDate) }
    startAfter?.let { query = query.startAfter(startAfter) }

    val result = query.get().await()
    val messages = result.documents.mapNotNull { it.toMessage() }
    val lastDoc = result.documents.lastOrNull()
    return Pair(messages, lastDoc)
  }

  suspend fun getAppSessionsForDate(childId: String, startOfDay: Long, endOfDay: Long): List<AppSession> {
    return firebase.childCollection(childId, FirebaseConstants.Collections.APP_SESSIONS)
      .whereGreaterThanOrEqualTo("startTime", startOfDay)
      .whereLessThan("startTime", endOfDay)
      .orderBy("startTime", Query.Direction.ASCENDING)
      .get().await()
      .documents.mapNotNull { it.toAppSession() }
  }

  suspend fun getDailyUsage(childId: String, date: String): Map<String, UsageDaily> {
    // usageDaily/{date}/stats/{packageName}
    val result = mutableMapOf<String, UsageDaily>()
    val subCollection = firebase.childRef(childId)
      .collection(FirebaseConstants.Collections.USAGE_DAILY).document(date)
      .collection(FirebaseConstants.Collections.USAGE_STATS).get().await()

    subCollection.documents.forEach { doc ->
      val usage = UsageDaily(
        packageName = doc.getString("packageName") ?: return@forEach,
        appName = doc.getString("appName") ?: "",
        category = doc.getString("category") ?: "other",
        totalSeconds = doc.getLong("totalSeconds")?.toInt() ?: 0,
        sessionsCount = doc.getLong("sessionsCount")?.toInt() ?: 0,
        firstUsed = doc.getTimestampAsLong("firstUsed"),
        lastUsed = doc.getTimestampAsLong("lastUsed")
      )
      result[usage.packageName] = usage
    }
    return result
  }

  suspend fun getAppSessionsForPackage(
    childId: String,
    packageName: String,
    startDate: Long,
    endDate: Long,
    limit: Int = 100
  ): List<AppSession> {
    return firebase.childCollection(childId, FirebaseConstants.Collections.APP_SESSIONS)
      .whereEqualTo("packageName", packageName)
      .whereGreaterThanOrEqualTo("startTime", startDate)
      .whereLessThanOrEqualTo("startTime", endDate)
      .orderBy("startTime", Query.Direction.DESCENDING)
      .limit(limit.toLong())
      .get().await()
      .documents.mapNotNull { it.toAppSession() }
  }

  // ── LOCATION ──
  suspend fun getLocationHistory(
    childId: String,
    startDate: Long,
    endDate: Long
  ): List<LocationPoint> {
    return firebase.childCollection(childId, FirebaseConstants.Collections.LOCATIONS)
      .whereGreaterThanOrEqualTo("timestamp", startDate)
      .whereLessThanOrEqualTo("timestamp", endDate)
      .orderBy("timestamp", Query.Direction.ASCENDING)
      .get().await()
      .documents.mapNotNull { doc ->
        LocationPoint(
          id = doc.id,
          latitude = doc.getDouble("latitude") ?: return@mapNotNull null,
          longitude = doc.getDouble("longitude") ?: return@mapNotNull null,
          accuracy = doc.getDouble("accuracy")?.toFloat() ?: 0f,
          speed = doc.getDouble("speed")?.toFloat() ?: 0f,
          address = doc.getString("address") ?: "",
          placeName = doc.getString("placeName") ?: "",
          zoneName = doc.getString("zoneName") ?: "",
          networkType = doc.getString("networkType") ?: "",
          wifiName = doc.getString("wifiName") ?: "",
          timestamp = doc.getTimestampAsLong("timestamp")
        )
      }
  }

  // ── GEOFENCES ──
  fun observeGeofences(childId: String): Flow<List<GeofenceData>> = callbackFlow {
    val listener = firebase.childCollection(childId, FirebaseConstants.Collections.GEOFENCES)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          FirebaseCrashlytics.getInstance().recordException(error)
          return@addSnapshotListener
        }
        val zones = snapshot?.documents?.mapNotNull { doc ->
          GeofenceData(
            id = doc.id,
            name = doc.getString("name") ?: return@mapNotNull null,
            type = doc.getString("type") ?: "custom",
            latitude = doc.getDouble("latitude") ?: return@mapNotNull null,
            longitude = doc.getDouble("longitude") ?: return@mapNotNull null,
            radiusMeters = doc.getDouble("radiusMeters") ?: 200.0,
            color = doc.getString("color") ?: "#30D158",
            alertOnEnter = doc.getBoolean("alertOnEnter") ?: true,
            alertOnExit = doc.getBoolean("alertOnExit") ?: true,
            isActive = doc.getBoolean("isActive") ?: true
          )
        } ?: emptyList()
        trySend(zones)
      }
    awaitClose { listener.remove() }
  }

  suspend fun addGeofence(childId: String, zone: GeofenceData): String {
    val ref = firebase.childCollection(childId, FirebaseConstants.Collections.GEOFENCES).add(mapOf(
      "name" to zone.name,
      "type" to zone.type,
      "latitude" to zone.latitude,
      "longitude" to zone.longitude,
      "radiusMeters" to zone.radiusMeters,
      "color" to zone.color,
      "alertOnEnter" to zone.alertOnEnter,
      "alertOnExit" to zone.alertOnExit,
      "activeDays" to listOf(0,1,2,3,4,5,6),
      "isActive" to true,
      "createdAt" to FieldValue.serverTimestamp()
    )).await()
    return ref.id
  }

  suspend fun updateGeofence(childId: String, zoneId: String, updates: Map<String, Any>) {
    firebase.childCollection(childId, FirebaseConstants.Collections.GEOFENCES).document(zoneId)
      .update(updates).await()
  }

  suspend fun deleteGeofence(childId: String, zoneId: String) {
    firebase.childCollection(childId, FirebaseConstants.Collections.GEOFENCES).document(zoneId)
      .delete().await()
  }

  // ── ALERTS ──
  fun observeAlerts(childId: String): Flow<List<Alert>> = callbackFlow {
    val listener = firebase.childCollection(childId, FirebaseConstants.Collections.ALERTS)
      .whereEqualTo("isDismissed", false)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(100)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          FirebaseCrashlytics.getInstance().recordException(error)
          return@addSnapshotListener
        }
        val alerts = snapshot?.documents?.mapNotNull { doc ->
          Alert(
            id = doc.id,
            type = doc.getString("type") ?: return@mapNotNull null,
            severity = doc.getString("severity") ?: "info",
            title = doc.getString("title") ?: "",
            description = doc.getString("description") ?: "",
            sourceApp = doc.getString("sourceApp") ?: "",
            isRead = doc.getBoolean("isRead") ?: false,
            isDismissed = doc.getBoolean("isDismissed") ?: false,
            timestamp = doc.getTimestampAsLong("timestamp"),
            sourceData = doc.get("sourceData") as? Map<String, Any> ?: emptyMap()
          )
        } ?: emptyList()
        trySend(alerts)
      }
    awaitClose { listener.remove() }
  }

  suspend fun dismissAlert(childId: String, alertId: String) {
    firebase.childCollection(childId, FirebaseConstants.Collections.ALERTS).document(alertId)
      .update(mapOf(
        "isDismissed" to true,
        "dismissedAt" to FieldValue.serverTimestamp()
      )).await()
  }

  suspend fun markAlertRead(childId: String, alertId: String) {
    firebase.childCollection(childId, FirebaseConstants.Collections.ALERTS).document(alertId)
      .update("isRead", true).await()
  }

  // ── CALLS ──
  suspend fun getCalls(
    childId: String,
    startAfter: DocumentSnapshot? = null,
    limit: Int = 50,
    direction: String? = null
  ): Pair<List<Call>, DocumentSnapshot?> {
    var query = firebase.childCollection(childId, FirebaseConstants.Collections.CALLS)
      .orderBy("startTime", Query.Direction.DESCENDING)
      .limit(limit.toLong())
    direction?.let { query = query.whereEqualTo("direction", it) }
    startAfter?.let { query = query.startAfter(it) }

    val result = query.get().await()
    val calls = result.documents.mapNotNull { doc ->
      Call(
        id = doc.id,
        contactName = doc.getString("contactName") ?: "Unknown",
        contactNumber = doc.getString("contactNumber") ?: "",
        isKnownContact = doc.getBoolean("isKnownContact") ?: false,
        direction = doc.getString("direction") ?: "incoming",
        durationSeconds = doc.getLong("durationSeconds")?.toInt() ?: 0,
        platform = doc.getString("platform") ?: "phone",
        recordingUrl = doc.getString("recordingUrl") ?: "",
        startTime = doc.getTimestampAsLong("startTime"),
        endTime = doc.getTimestampAsLong("endTime")
      )
    }
    return Pair(calls, result.documents.lastOrNull())
  }

  // ── WEB HISTORY ──
  suspend fun getWebHistory(
    childId: String,
    startAfter: DocumentSnapshot? = null,
    limit: Int = 50,
    category: String? = null,
    isBlocked: Boolean? = null
  ): Pair<List<WebHistory>, DocumentSnapshot?> {
    var query = firebase.childCollection(childId, FirebaseConstants.Collections.WEB_HISTORY)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(limit.toLong())
    category?.let { query = query.whereEqualTo("category", it) }
    isBlocked?.let { query = query.whereEqualTo("isBlocked", it) }
    startAfter?.let { query = query.startAfter(it) }

    val result = query.get().await()
    val history = result.documents.mapNotNull { doc ->
      WebHistory(
        id = doc.id,
        url = doc.getString("url") ?: "",
        domain = doc.getString("domain") ?: "",
        title = doc.getString("title") ?: "",
        category = doc.getString("category") ?: "other",
        isBlocked = doc.getBoolean("isBlocked") ?: false,
        visitCount = doc.getLong("visitCount")?.toInt() ?: 1,
        totalTimeSeconds = doc.getLong("totalTimeSeconds")?.toInt() ?: 0,
        browser = doc.getString("browser") ?: "chrome",
        timestamp = doc.getTimestampAsLong("timestamp")
      )
    }
    return Pair(history, result.documents.lastOrNull())
  }

  // ── MEDIA ──
  suspend fun getMediaCaptures(
    childId: String,
    type: String? = null,
    limit: Int = 50,
    startAfter: DocumentSnapshot? = null
  ): Pair<List<MediaCapture>, DocumentSnapshot?> {
    var query = firebase.childCollection(childId, FirebaseConstants.Collections.MEDIA)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(limit.toLong())
    type?.let { query = query.whereEqualTo("type", it) }
    startAfter?.let { query = query.startAfter(it) }

    val result = query.get().await()
    val captures = result.documents.mapNotNull { doc ->
      MediaCapture(
        id = doc.id,
        type = doc.getString("type") ?: return@mapNotNull null,
        storageUrl = doc.getString("storageUrl") ?: return@mapNotNull null,
        thumbnailUrl = doc.getString("thumbnailUrl") ?: "",
        fileSize = doc.getLong("fileSize") ?: 0L,
        durationSeconds = doc.getLong("durationSeconds")?.toInt() ?: 0,
        triggeredBy = doc.getString("triggeredBy") ?: "manual",
        timestamp = doc.getTimestampAsLong("timestamp")
      )
    }
    return Pair(captures, result.documents.lastOrNull())
  }

  // ── COMMANDS ──
  suspend fun sendCommand(
    childId: String,
    type: String,
    params: Map<String, Any> = emptyMap()
  ): String {
    val ref = firebase.childCollection(childId, FirebaseConstants.Collections.COMMANDS).add(mapOf(
      "type" to type,
      "params" to params,
      "status" to "pending",
      "createdAt" to FieldValue.serverTimestamp()
    )).await()
    return ref.id
  }

  fun observeCommandResult(childId: String, commandId: String): Flow<Command> = callbackFlow {
    val listener = firebase.childCollection(childId, FirebaseConstants.Collections.COMMANDS)
      .document(commandId)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          FirebaseCrashlytics.getInstance().recordException(error)
          return@addSnapshotListener
        }
        val cmd = Command(
          id = snapshot?.id ?: "",
          type = snapshot?.getString("type") ?: "",
          status = snapshot?.getString("status") ?: "pending",
          params = snapshot?.get("params") as? Map<String, Any> ?: emptyMap(),
          result = snapshot?.get("result") as? Map<String, Any> ?: emptyMap(),
          createdAt = snapshot?.getTimestampAsLong("createdAt") ?: 0L
        )
        trySend(cmd)
      }
    awaitClose { listener.remove() }
  }

  suspend fun getCommandHistory(
    childId: String,
    type: String? = null,
    limit: Int = 20
  ): List<Command> {
    var query = firebase.childCollection(childId, FirebaseConstants.Collections.COMMANDS)
      .orderBy("createdAt", Query.Direction.DESCENDING)
      .limit(limit.toLong())
    if (type != null) {
      query = query.whereEqualTo("type", type)
    }
    val result = query.get().await()
    return result.documents.mapNotNull { doc ->
      Command(
        id = doc.id,
        type = doc.getString("type") ?: "",
        status = doc.getString("status") ?: "pending",
        params = doc.get("params") as? Map<String, Any> ?: emptyMap(),
        result = doc.get("result") as? Map<String, Any> ?: emptyMap(),
        createdAt = doc.getTimestampAsLong("createdAt")
      )
    }
  }

  // ── CHAT ──
  fun observeChat(childId: String): Flow<List<ChatMessage>> = callbackFlow {
    val listener = firebase.childCollection(childId, FirebaseConstants.Collections.CHAT)
      .orderBy("timestamp", Query.Direction.ASCENDING)
      .limitToLast(100)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          FirebaseCrashlytics.getInstance().recordException(error)
          return@addSnapshotListener
        }
        val messages = snapshot?.documents?.mapNotNull { doc ->
          ChatMessage(
            id = doc.id,
            senderId = doc.getString("senderId") ?: "",
            senderRole = doc.getString("senderRole") ?: "child",
            text = doc.getString("text") ?: "",
            type = doc.getString("type") ?: "text",
            readAt = doc.getTimestampAsLongOrNull("readAt"),
            timestamp = doc.getTimestampAsLong("timestamp")
          )
        } ?: emptyList()
        trySend(messages)
      }
    awaitClose { listener.remove() }
  }

  suspend fun sendChatMessage(childId: String, text: String) {
    val parentId = firebase.auth.currentUser?.uid ?: return
    firebase.childCollection(childId, FirebaseConstants.Collections.CHAT).add(mapOf(
      "senderId" to parentId,
      "senderRole" to "parent",
      "text" to text,
      "type" to "text",
      "timestamp" to FieldValue.serverTimestamp()
    )).await()
  }

  suspend fun getChildFcmToken(childId: String): String? {
    val doc = firebase.childRef(childId).get().await()
    return doc.getString("fcmToken")
  }

  // ── SOS ──
  fun observeSosEvents(childId: String): Flow<List<SosEvent>> = callbackFlow {
    val listener = firebase.childCollection(childId, FirebaseConstants.Collections.SOS)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(20)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          FirebaseCrashlytics.getInstance().recordException(error)
          return@addSnapshotListener
        }
        val events = snapshot?.documents?.mapNotNull { doc ->
          SosEvent(
            id = doc.id,
            latitude = doc.getDouble("latitude") ?: 0.0,
            longitude = doc.getDouble("longitude") ?: 0.0,
            address = doc.getString("address") ?: "",
            audioUrl = doc.getString("audioUrl") ?: "",
            timestamp = doc.getTimestampAsLong("timestamp"),
            resolvedAt = doc.getTimestampAsLongOrNull("resolvedAt")
          )
        } ?: emptyList()
        trySend(events)
      }
    awaitClose { listener.remove() }
  }

  suspend fun resolveSos(childId: String, sosId: String) {
    firebase.childCollection(childId, FirebaseConstants.Collections.SOS).document(sosId)
      .update(mapOf(
        "resolvedAt" to FieldValue.serverTimestamp(),
        "resolvedBy" to firebase.auth.currentUser?.uid
      )).await()
  }

  // ── RULES ──
  fun observeScreenTimeRules(childId: String): Flow<ScreenTimeRules?> = callbackFlow {
    val listener = firebase.childRef(childId)
      .collection(FirebaseConstants.Collections.RULES).document(FirebaseConstants.Collections.RULES_SCREEN_TIME)
      .addSnapshotListener { snapshot, _ ->
        if (snapshot == null || !snapshot.exists()) {
          trySend(null)
          return@addSnapshotListener
        }
        val rules = ScreenTimeRules(
          dailyLimitSeconds = snapshot.getLong("dailyLimitSeconds")?.toInt() ?: 18000,
          appLimits = snapshot.get("appLimits") as? Map<String, Long> ?: emptyMap(),
          bedtimeEnabled = snapshot.getBoolean("bedtimeEnabled") ?: false,
          bedtimeStart = snapshot.getString("bedtimeStart") ?: "22:00",
          bedtimeEnd = snapshot.getString("bedtimeEnd") ?: "07:00",
          bedtimeDays = snapshot.get("bedtimeDays") as? List<Int> ?: listOf(0,1,2,3,4,5,6),
          schoolModeEnabled = snapshot.getBoolean("schoolModeEnabled") ?: false,
          schoolStart = snapshot.getString("schoolStart") ?: "08:00",
          schoolEnd = snapshot.getString("schoolEnd") ?: "15:00",
          schoolDays = snapshot.get("schoolDays") as? List<Int> ?: listOf(1,2,3,4,5),
          allowedDuringSchool = snapshot.get("allowedDuringSchool") as? List<String> ?: emptyList(),
          homeworkModeEnabled = snapshot.getBoolean("homeworkModeEnabled") ?: false
        )
        trySend(rules)
      }
    awaitClose { listener.remove() }
  }

  suspend fun updateScreenTimeRules(childId: String, rules: ScreenTimeRules) {
    firebase.childRef(childId).collection(FirebaseConstants.Collections.RULES).document(FirebaseConstants.Collections.RULES_SCREEN_TIME)
      .set(rules.toMap(), SetOptions.merge()).await()
  }

  suspend fun updateWebFilterRules(childId: String, rules: WebFilterRules) {
    firebase.childRef(childId).collection(FirebaseConstants.Collections.RULES).document(FirebaseConstants.Collections.RULES_WEB_FILTER)
      .set(rules.toMap(), SetOptions.merge()).await()
  }

  fun observeWebFilterRules(childId: String): Flow<WebFilterRules?> = callbackFlow {
    val listener = firebase.childRef(childId)
      .collection(FirebaseConstants.Collections.RULES).document(FirebaseConstants.Collections.RULES_WEB_FILTER)
      .addSnapshotListener { snapshot, _ ->
        if (snapshot == null || !snapshot.exists()) {
          trySend(null)
          return@addSnapshotListener
        }
        val rules = WebFilterRules(
          safesearchEnabled = snapshot.getBoolean("safesearchEnabled") ?: true,
          youtubeRestricted = snapshot.getBoolean("youtubeRestricted") ?: true,
          blockedCategories = snapshot.get("blockedCategories") as? List<String> ?: emptyList(),
          blockedDomains = snapshot.get("blockedDomains") as? List<String> ?: emptyList(),
          allowedDomains = snapshot.get("allowedDomains") as? List<String> ?: emptyList(),
          whitelistOnly = snapshot.getBoolean("whitelistOnly") ?: false
        )
        trySend(rules)
      }
    awaitClose { listener.remove() }
  }

  // ── CONTACTS ──
  suspend fun getContacts(childId: String): List<Contact> {
    return firebase.childCollection(childId, FirebaseConstants.Collections.CONTACTS)
      .get().await()
      .documents.mapNotNull { doc ->
        Contact(
          id = doc.id,
          name = doc.getString("name") ?: "",
          phoneNumber = doc.getString("phoneNumber") ?: "",
          isInPhoneBook = doc.getBoolean("isInPhoneBook") ?: false,
          firstContactDate = doc.getTimestampAsLong("firstContactDate"),
          totalMessagesSent = doc.getLong("totalMessagesSent")?.toInt() ?: 0,
          totalMessagesReceived = doc.getLong("totalMessagesReceived")?.toInt() ?: 0,
          totalCalls = doc.getLong("totalCalls")?.toInt() ?: 0,
          platforms = doc.get("platforms") as? List<String> ?: emptyList(),
          isFlagged = doc.getBoolean("isFlagged") ?: false,
          isBlocked = doc.getBoolean("isBlocked") ?: false,
          riskLevel = doc.getString("riskLevel") ?: "unknown"
        )
      }
  }

  suspend fun blockContact(childId: String, contactId: String) {
    firebase.childCollection(childId, FirebaseConstants.Collections.CONTACTS).document(contactId)
      .update(mapOf("isBlocked" to true, "riskLevel" to "blocked")).await()
  }

  // ── REPORTS ──
  suspend fun getDailyReport(childId: String, date: String): DailyReport? {
    val doc = firebase.childRef(childId)
      .collection(FirebaseConstants.Collections.REPORTS).document(date).get().await()
    if (!doc.exists()) return null
    return DailyReport(
      date = date,
      wellnessScore = doc.getLong("wellnessScore")?.toInt() ?: 0,
      totalScreenSeconds = doc.getLong("totalScreenSeconds")?.toInt() ?: 0,
      totalMessages = doc.getLong("totalMessages")?.toInt() ?: 0,
      totalCalls = doc.getLong("totalCalls")?.toInt() ?: 0,
      totalAlerts = doc.getLong("totalAlerts")?.toInt() ?: 0,
      locationsVisited = doc.getLong("locationsVisited")?.toInt() ?: 0,
      sitesVisited = doc.getLong("sitesVisited")?.toInt() ?: 0,
      aiSummary = doc.getString("aiSummary") ?: "",
      recommendations = doc.get("recommendations") as? List<Map<String, String>> ?: emptyList()
    )
  }

  // ── DEVICE EVENTS ──
  suspend fun getDeviceEvents(
    childId: String,
    limit: Int = 50
  ): List<DeviceEvent> {
    return firebase.childCollection(childId, FirebaseConstants.Collections.DEVICE_EVENTS)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(limit.toLong())
      .get().await()
      .documents.mapNotNull { doc ->
        DeviceEvent(
          id = doc.id,
          type = doc.getString("type") ?: return@mapNotNull null,
          detail = doc.get("detail") as? Map<String, Any> ?: emptyMap(),
          timestamp = doc.getTimestampAsLong("timestamp")
        )
      }
  }

  // ── SEARCHES ──
  suspend fun getSearchHistory(
    childId: String,
    limit: Int = 100,
    platform: String? = null
  ): List<SearchEntry> {
    var query = firebase.childCollection(childId, FirebaseConstants.Collections.SEARCHES)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(limit.toLong())
    platform?.let { query = query.whereEqualTo("platform", it) }
    return query.get().await().documents.mapNotNull { doc ->
      SearchEntry(
        id = doc.id,
        query = doc.getString("query") ?: return@mapNotNull null,
        platform = doc.getString("platform") ?: "",
        isFlagged = doc.getBoolean("isFlagged") ?: false,
        flagReason = doc.getString("flagReason") ?: "",
        timestamp = doc.getTimestampAsLong("timestamp")
      )
    }
  }

  // ── KEYWORDS CONFIG ──
  suspend fun getKeywordsConfig(childId: String): KeywordsConfig {
    val doc = firebase.childRef(childId)
      .collection(FirebaseConstants.Collections.RULES).document(FirebaseConstants.Collections.RULES_KEYWORDS)
      .get().await()
    return KeywordsConfig(
      customKeywords = doc.get("keywords") as? List<Map<String, String>> ?: emptyList(),
      presetPacks = doc.get("presetPacks") as? Map<String, Boolean> ?: emptyMap()
    )
  }

  suspend fun updateKeywordsConfig(childId: String, config: KeywordsConfig) {
    firebase.childRef(childId).collection(FirebaseConstants.Collections.RULES).document(FirebaseConstants.Collections.RULES_KEYWORDS)
      .set(config.toMap(), SetOptions.merge()).await()
  }

  // ── INSTALLED APPS ──
  suspend fun getInstalledApps(childId: String): List<InstalledApp> {
    return firebase.childCollection(childId, FirebaseConstants.Collections.INSTALLED_APPS)
      .orderBy("installedAt", Query.Direction.DESCENDING)
      .get().await()
      .documents.mapNotNull { doc ->
        InstalledApp(
          id = doc.id,
          packageName = doc.getString("packageName") ?: return@mapNotNull null,
          appName = doc.getString("appName") ?: "",
          appIconUrl = doc.getString("appIconUrl") ?: "",
          version = doc.getString("version") ?: "",
          installedAt = doc.getTimestampAsLong("installedAt"),
          isApproved = doc.getBoolean("isApproved") ?: true,
          isBlocked = doc.getBoolean("isBlocked") ?: false,
          permissions = doc.get("permissions") as? List<String> ?: emptyList()
        )
      }
  }

  suspend fun approveApp(childId: String, packageName: String) {
    firebase.childCollection(childId, FirebaseConstants.Collections.INSTALLED_APPS).document(packageName)
      .update(mapOf("isApproved" to true)).await()
  }

  suspend fun blockApp(childId: String, packageName: String) {
    firebase.childCollection(childId, FirebaseConstants.Collections.INSTALLED_APPS).document(packageName)
      .update(mapOf("isBlocked" to true)).await()
  }

  // ── CHILD PROFILE ──
  fun observeChildProfile(childId: String): Flow<Child> = callbackFlow {
    val listener = firebase.childRef(childId)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          FirebaseCrashlytics.getInstance().recordException(error)
          return@addSnapshotListener
        }
        val child = Child(
          id = snapshot?.id ?: childId,
          name = snapshot?.getString("name") ?: "",
          age = snapshot?.getLong("age")?.toInt() ?: 0,
          avatar = snapshot?.getString("avatar") ?: "👦",
          deviceModel = snapshot?.getString("deviceModel") ?: "",
          androidVersion = snapshot?.getString("androidVersion") ?: "",
          phoneNumber = snapshot?.getString("phoneNumber") ?: "",
          monitoringActive = snapshot?.getBoolean("monitoringActive") ?: false,
          agentVersion = snapshot?.getString("agentVersion") ?: ""
        )
        trySend(child)
      }
    awaitClose { listener.remove() }
  }

  // ── LIVE STREAMS ──
  fun observeLiveStream(commandId: String): Flow<LiveStreamFrame> = callbackFlow {
    val listener = firebase.firestore.collection("live_streams").document(commandId)
      .addSnapshotListener { snapshot, error ->
        if (error != null) return@addSnapshotListener
        
        if (snapshot != null && snapshot.exists()) {
          val frame = LiveStreamFrame(
            frame = snapshot.getString("frame") ?: "",
            audioUrl = snapshot.getString("audioUrl") ?: "",
            frameNumber = snapshot.getLong("frameNumber")?.toInt() ?: 0,
            chunkNumber = snapshot.getLong("chunkNumber")?.toInt() ?: 0,
            timestamp = snapshot.getLong("timestamp") ?: 0L,
            streamType = snapshot.getString("streamType") ?: "",
            status = snapshot.getString("status") ?: ""
          )
          trySend(frame)
        }
      }
    awaitClose { listener.remove() }
  }

    fun getMonitoringSchedules(childId: String): Flow<List<MonitoringSchedule>> = callbackFlow {
        val listener = firebase.firestore.collection(FirebaseConstants.Collections.CHILDREN)
            .document(childId)
            .collection("monitoring_schedules")
            .addSnapshotListener { snapshot: com.google.firebase.firestore.QuerySnapshot?, error: com.google.firebase.firestore.FirebaseFirestoreException? ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val schedules = snapshot?.documents?.mapNotNull { it.toObject(MonitoringSchedule::class.java) } ?: emptyList()
                trySend(schedules)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveMonitoringSchedule(childId: String, schedule: MonitoringSchedule) {
        firebase.firestore.collection(FirebaseConstants.Collections.CHILDREN)
            .document(childId)
            .collection("monitoring_schedules")
            .document(schedule.featureId)
            .set(schedule.copy(lastUpdated = System.currentTimeMillis()), SetOptions.merge())
            .await()
    }

    suspend fun saveMonitoringRecord(record: com.safenest.parent.data.models.MonitoringRecord): Result<Unit> {
        return try {
            firebase.firestore.collection("children").document(record.childId)
                .collection("records").document(record.recordId)
                .set(record).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
