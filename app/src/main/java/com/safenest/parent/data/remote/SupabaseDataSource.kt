package com.safenest.parent.data.remote

import com.safenest.parent.data.models.*
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseDataSource @Inject constructor(
    private val supabaseManager: SupabaseManager
) {
    private val client = supabaseManager.primaryClient

    fun observeLiveStatus(childId: String): Flow<ChildStatus> = flow {
        emit(ChildStatus())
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
        return emptyMap()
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
        val res = client.postgrest["geofences"].select { filter { eq("childId", childId) } }.decodeList<GeofenceData>()
        emit(res)
    }

    suspend fun addGeofence(childId: String, zone: GeofenceData): String { return "" }

    suspend fun updateGeofence(childId: String, zoneId: String, updates: Map<String, Any>) {}

    suspend fun deleteGeofence(childId: String, zoneId: String) {}

    fun observeAlerts(childId: String): Flow<List<Alert>> = flow {
        val res = client.postgrest["alerts"].select { filter { eq("childId", childId) } }.decodeList<Alert>()
        emit(res)
    }

    suspend fun dismissAlert(childId: String, alertId: String) {}

    suspend fun markAlertRead(childId: String, alertId: String) {}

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

    suspend fun sendCommand(childId: String, type: String, params: Map<String, Any> = emptyMap()): String { return "" }

    fun observeCommandResult(childId: String, commandId: String): Flow<Command> = flow { emit(Command()) }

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

    suspend fun sendChatMessage(childId: String, text: String) {}

    suspend fun getChildFcmToken(childId: String): String? = null

    fun observeSosEvents(childId: String): Flow<List<SosEvent>> = flow { emit(emptyList()) }

    suspend fun resolveSos(childId: String, sosId: String) {}

    fun observeScreenTimeRules(childId: String): Flow<ScreenTimeRules?> = flow { emit(null) }

    suspend fun updateScreenTimeRules(childId: String, rules: ScreenTimeRules) {}

    suspend fun updateWebFilterRules(childId: String, rules: WebFilterRules) {}

    fun observeWebFilterRules(childId: String): Flow<WebFilterRules?> = flow { emit(null) }

    suspend fun getContacts(childId: String): List<Contact> = emptyList()

    suspend fun blockContact(childId: String, contactId: String) {}

    suspend fun getDailyReport(childId: String, date: String): DailyReport? = null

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

    suspend fun getKeywordsConfig(childId: String): KeywordsConfig = KeywordsConfig()

    suspend fun updateKeywordsConfig(childId: String, config: KeywordsConfig) {}

    suspend fun getInstalledApps(childId: String): List<InstalledApp> {
        return client.postgrest["installedApps"].select {
            filter { eq("childId", childId) }
            order("installedAt", Order.DESCENDING)
        }.decodeList<InstalledApp>()
    }

    suspend fun approveApp(childId: String, packageName: String) {}

    suspend fun blockApp(childId: String, packageName: String) {}

    fun observeChildProfile(childId: String): Flow<Child> = flow { emit(Child()) }

    fun observeLiveStream(commandId: String): Flow<LiveStreamFrame> = flow { emit(LiveStreamFrame()) }

    fun getMonitoringSchedules(childId: String): Flow<List<MonitoringSchedule>> = flow { emit(emptyList()) }

    suspend fun saveMonitoringSchedule(childId: String, schedule: MonitoringSchedule) {}

    suspend fun saveMonitoringRecord(record: MonitoringRecord): Result<Unit> = Result.success(Unit)
}
