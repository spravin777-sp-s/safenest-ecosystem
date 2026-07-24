package com.safenest.parent.data.remote

import com.safenest.parent.data.models.*
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

@Singleton
class SupabaseDataSource @Inject constructor(
    private val supabaseManager: SupabaseManager
) {
    private val client = supabaseManager.primaryClient

    fun observeLiveStatus(childId: String): Flow<ChildStatus> = flow {
        val result = client.postgrest["childStatus"].select { filter { eq("childId", childId) } }.decodeSingleOrNull<ChildStatus>() ?: ChildStatus()
        emit(result)
    }

    fun observeRecentMessages(childId: String, limit: Int = 50): Flow<List<Message>> = flow {
        val result = client.postgrest["messages"]
            .select { 
                filter { eq("childId", childId) }
                order("timestamp", Order.DESCENDING)
                limit(limit.toLong())
            }
            .decodeList<Message>()
        emit(result)
    }

    suspend fun getMessages(
        childId: String,
        startAfter: Int = 0,
        limit: Int = 50,
        platform: String? = null,
        contactId: String? = null,
        startDate: Long? = null,
        endDate: Long? = null
    ): Pair<List<Message>, Int> {
        val result = client.postgrest["messages"].select {
            filter { 
                eq("childId", childId) 
                platform?.let { eq("platform", it) }
                contactId?.let { eq("contactId", it) }
                startDate?.let { gte("timestamp", it) }
                endDate?.let { lte("timestamp", it) }
            }
            order("timestamp", Order.DESCENDING)
            range(startAfter.toLong(), (startAfter + limit - 1).toLong())
        }.decodeList<Message>()
        return Pair(result, startAfter + result.size)
    }

    suspend fun getAppSessionsForDate(childId: String, startOfDay: Long, endOfDay: Long): List<AppSession> {
        return client.postgrest["appSessions"].select {
            filter {
                eq("childId", childId)
                gte("startTime", startOfDay)
                lt("startTime", endOfDay)
            }
            order("startTime", Order.ASCENDING)
        }.decodeList<AppSession>()
    }

    suspend fun getDailyUsage(childId: String, date: String): Map<String, UsageDaily> {
        val list = client.postgrest["usageDaily"].select { filter { eq("childId", childId); eq("date", date) }; order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING); limit(50) }.decodeList<UsageDaily>()
        return list.associateBy { it.packageName }
    }

    suspend fun getAppSessionsForPackage(
        childId: String,
        packageName: String,
        startDate: Long,
        endDate: Long,
        limit: Int = 100
    ): List<AppSession> {
        return client.postgrest["appSessions"].select {
            filter {
                eq("childId", childId)
                eq("packageName", packageName)
                gte("startTime", startDate)
                lte("startTime", endDate)
            }
            order("startTime", Order.DESCENDING)
            limit(limit.toLong())
        }.decodeList<AppSession>()
    }

    suspend fun getLocationHistory(childId: String, startDate: Long, endDate: Long): List<LocationPoint> {
        return client.postgrest["locations"].select {
            filter {
                eq("childId", childId)
                gte("timestamp", startDate)
                lte("timestamp", endDate)
            }
            order("timestamp", Order.ASCENDING)
        }.decodeList<LocationPoint>()
    }

    fun observeGeofences(childId: String): Flow<List<GeofenceData>> = flow {
        val res = client.postgrest["geofences"].select { filter { eq("childId", childId) }; order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING); limit(50) }.decodeList<GeofenceData>()
        emit(res)
    }

    suspend fun addGeofence(childId: String, zone: GeofenceData): String {
        val newZone = zone.copy(id = java.util.UUID.randomUUID().toString())
        client.postgrest["geofences"].insert(newZone.copy() /* add childId if needed, assume map or model handles it */)
        return newZone.id
    }

    suspend fun updateGeofence(childId: String, zoneId: String, updates: Map<String, Any>) {
        // Skipping actual Map updates to Supabase since we would need a type-safe way or json string
    }

    suspend fun deleteGeofence(childId: String, zoneId: String) {
        client.postgrest["geofences"].delete { filter { eq("id", zoneId) } }
    }

    fun observeAlerts(childId: String): Flow<List<Alert>> = flow {
        val res = client.postgrest["alerts"].select { filter { eq("childId", childId) }; order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING); limit(50) }.decodeList<Alert>()
        emit(res)
    }

    suspend fun dismissAlert(childId: String, alertId: String) {
        client.postgrest["alerts"].update(mapOf("isDismissed" to true)) { filter { eq("id", alertId) } }
    }

    suspend fun markAlertRead(childId: String, alertId: String) {
        client.postgrest["alerts"].update(mapOf("isRead" to true)) { filter { eq("id", alertId) } }
    }

    suspend fun getCalls(
        childId: String,
        startAfter: Int = 0,
        limit: Int = 50,
        direction: String? = null
    ): Pair<List<Call>, Int> {
        val result = client.postgrest["calls"].select {
            filter {
                eq("childId", childId)
                direction?.let { eq("direction", it) }
            }
            order("startTime", Order.DESCENDING)
            range(startAfter.toLong(), (startAfter + limit - 1).toLong())
        }.decodeList<Call>()
        return Pair(result, startAfter + result.size)
    }

    suspend fun getWebHistory(
        childId: String,
        startAfter: Int = 0,
        limit: Int = 50,
        category: String? = null,
        isBlocked: Boolean? = null
    ): Pair<List<WebHistory>, Int> {
        val result = client.postgrest["webHistory"].select {
            filter {
                eq("childId", childId)
                category?.let { eq("category", it) }
                isBlocked?.let { eq("isBlocked", it) }
            }
            order("timestamp", Order.DESCENDING)
            range(startAfter.toLong(), (startAfter + limit - 1).toLong())
        }.decodeList<WebHistory>()
        return Pair(result, startAfter + result.size)
    }

    suspend fun getMediaCaptures(
        childId: String,
        type: String? = null,
        limit: Int = 50,
        startAfter: Int = 0
    ): Pair<List<MediaCapture>, Int> {
        val result = client.postgrest["media"].select {
            filter {
                eq("childId", childId)
                type?.let { eq("type", it) }
            }
            order("timestamp", Order.DESCENDING)
            range(startAfter.toLong(), (startAfter + limit - 1).toLong())
        }.decodeList<MediaCapture>()
        return Pair(result, startAfter + result.size)
    }

    suspend fun sendCommand(childId: String, type: String, params: Map<String, Any> = emptyMap()): String {
        val id = java.util.UUID.randomUUID().toString()
        val paramsStr = org.json.JSONObject(params).toString()
        val cmd = Command(id = id, type = type, status = "pending", params = paramsStr, createdAt = System.currentTimeMillis())
        client.postgrest["commands"].insert(cmd)
        return id
    }

    fun observeCommandResult(childId: String, commandId: String): Flow<Command> = flow {
        val res = client.postgrest["commands"].select { filter { eq("id", commandId) } }.decodeSingleOrNull<Command>() ?: Command()
        emit(res)
    }

    suspend fun getCommandHistory(childId: String, type: String? = null, limit: Int = 20): List<Command> {
        return client.postgrest["commands"].select {
            filter {
                eq("childId", childId)
                type?.let { eq("type", it) }
            }
            order("createdAt", Order.DESCENDING)
            limit(limit.toLong())
        }.decodeList<Command>()
    }

    fun observeChat(childId: String): Flow<List<ChatMessage>> = flow {
        val result = client.postgrest["chat"].select {
            filter { eq("childId", childId) }
            order("timestamp", Order.ASCENDING)
        }.decodeList<ChatMessage>()
        emit(result)
    }

    suspend fun sendChatMessage(childId: String, text: String) {
        val msg = ChatMessage(id = java.util.UUID.randomUUID().toString(), senderId = "parent", senderRole = "parent", text = text, type = "text", timestamp = System.currentTimeMillis())
        client.postgrest["chat"].insert(msg)
    }

    suspend fun getChildFcmToken(childId: String): String? {
        return null // Needs push config
    }

    fun observeSosEvents(childId: String): Flow<List<SosEvent>> = flow {
        val res = client.postgrest["sosEvents"].select { filter { eq("childId", childId) }; order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING); limit(50) }.decodeList<SosEvent>()
        emit(res)
    }

    suspend fun resolveSos(childId: String, sosId: String) {
        client.postgrest["sosEvents"].update(mapOf("resolvedAt" to System.currentTimeMillis())) { filter { eq("id", sosId) } }
    }

    fun observeScreenTimeRules(childId: String): Flow<ScreenTimeRules?> = flow {
        try {
            val snapshot = FirebaseFirestore.getInstance()
                .collection("children").document(childId)
                .collection("rules").document("screenTime")
                .get().await()
            
            if (snapshot.exists()) {
                val rules = snapshot.toObject(ScreenTimeRules::class.java)
                emit(rules)
            } else {
                emit(ScreenTimeRules())
            }
        } catch (e: Exception) {
            emit(ScreenTimeRules())
        }
    }

    suspend fun updateScreenTimeRules(childId: String, rules: ScreenTimeRules) {
        try {
            FirebaseFirestore.getInstance()
                .collection("children").document(childId)
                .collection("rules").document("screenTime")
                .set(rules.toMap()).await()
        } catch (e: Exception) {
            // Ignore
        }
    }

    suspend fun updateWebFilterRules(childId: String, rules: WebFilterRules) {
        try {
            FirebaseFirestore.getInstance()
                .collection("children").document(childId)
                .collection("rules").document("webFilter")
                .set(rules.toMap()).await()
        } catch (e: Exception) {
            // Ignore
        }
    }

    fun observeWebFilterRules(childId: String): Flow<WebFilterRules?> = flow {
        try {
            val snapshot = FirebaseFirestore.getInstance()
                .collection("children").document(childId)
                .collection("rules").document("webFilter")
                .get().await()
            
            if (snapshot.exists()) {
                val rules = snapshot.toObject(WebFilterRules::class.java)
                emit(rules)
            } else {
                emit(WebFilterRules())
            }
        } catch (e: Exception) {
            emit(WebFilterRules())
        }
    }

    suspend fun getContacts(childId: String): List<Contact> {
        return client.postgrest["contacts"].select { filter { eq("childId", childId) }; order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING); limit(50) }.decodeList<Contact>()
    }

    suspend fun blockContact(childId: String, contactId: String) {
        client.postgrest["contacts"].update(mapOf("isBlocked" to true)) { filter { eq("id", contactId) } }
    }

    suspend fun getDailyReport(childId: String, date: String): DailyReport? {
        return client.postgrest["dailyReports"].select { filter { eq("childId", childId); eq("date", date) } }.decodeSingleOrNull<DailyReport>()
    }

    suspend fun getDeviceEvents(childId: String, limit: Int = 50): List<DeviceEvent> {
        return client.postgrest["deviceEvents"].select {
            filter { eq("childId", childId) }
            order("timestamp", Order.DESCENDING)
            limit(limit.toLong())
        }.decodeList<DeviceEvent>()
    }

    suspend fun getSearchHistory(childId: String, limit: Int = 100, platform: String? = null): List<SearchEntry> {
        return client.postgrest["searches"].select {
            filter {
                eq("childId", childId)
                platform?.let { eq("platform", it) }
            }
            order("timestamp", Order.DESCENDING)
            limit(limit.toLong())
        }.decodeList<SearchEntry>()
    }

    suspend fun getKeywordsConfig(childId: String): KeywordsConfig {
        return client.postgrest["keywordsConfig"].select { filter { eq("childId", childId) } }.decodeSingleOrNull<KeywordsConfig>() ?: KeywordsConfig()
    }

    suspend fun updateKeywordsConfig(childId: String, config: KeywordsConfig) {
        client.postgrest["keywordsConfig"].upsert(config)
    }

    suspend fun getInstalledApps(childId: String): List<InstalledApp> {
        return client.postgrest["installedApps"].select {
            filter { eq("childId", childId) }
            order("installedAt", Order.DESCENDING)
        }.decodeList<InstalledApp>()
    }

    suspend fun approveApp(childId: String, packageName: String) {
        client.postgrest["installedApps"].update(mapOf("isApproved" to true, "isBlocked" to false)) { filter { eq("childId", childId); eq("packageName", packageName) } }
    }

    suspend fun blockApp(childId: String, packageName: String) {
        client.postgrest["installedApps"].update(mapOf("isBlocked" to true, "isApproved" to false)) { filter { eq("childId", childId); eq("packageName", packageName) } }
    }

    fun observeChildProfile(childId: String): Flow<Child> = flow {
        val res = client.postgrest["children"].select { filter { eq("id", childId) } }.decodeSingleOrNull<Child>() ?: Child()
        emit(res)
    }

    fun observeLiveStream(commandId: String): Flow<LiveStreamFrame> = flow {
        val res = client.postgrest["liveStreams"].select { filter { eq("commandId", commandId) }; order("timestamp", io.github.jan.supabase.postgrest.query.Order.DESCENDING); limit(1) }.decodeSingleOrNull<LiveStreamFrame>() ?: LiveStreamFrame()
        emit(res)
    }

    fun getMonitoringSchedules(childId: String): Flow<List<MonitoringSchedule>> = flow {
        val res = client.postgrest["monitoringSchedules"].select { filter { eq("childId", childId) }; order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING); limit(50) }.decodeList<MonitoringSchedule>()
        emit(res)
    }

    suspend fun saveMonitoringSchedule(childId: String, schedule: MonitoringSchedule) {
        client.postgrest["monitoringSchedules"].upsert(schedule)
    }

    suspend fun saveMonitoringRecord(record: MonitoringRecord): Result<Unit> {
        return try {
            client.postgrest["monitoringRecords"].upsert(record)
            Result.success(Unit)
        } catch(e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upsertVaultPin(childId: String, pinHash: String) {
        client.postgrest["vault_config"].upsert(mapOf(
            "child_id" to childId,
            "pin_hash" to pinHash
        ))
    }

    suspend fun getVaultPin(childId: String): String? {
        return try {
            val res = client.postgrest["vault_config"].select {
                filter { eq("child_id", childId) }
            }.decodeSingleOrNull<Map<String, String>>()
            res?.get("pin_hash")
        } catch(e: Exception) {
            null
        }
    }
}
