import re

content = """package com.safenest.parent.data.remote

import com.safenest.parent.data.models.*
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.PostgresAction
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
        emit(emptyList())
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
        return Pair(emptyList(), 0)
    }

    suspend fun getAppSessionsForDate(childId: String, startOfDay: Long, endOfDay: Long): List<AppSession> {
        return emptyList()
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
        return emptyList()
    }

    suspend fun getLocationHistory(childId: String, startDate: Long, endDate: Long): List<LocationPoint> {
        return emptyList()
    }

    fun observeGeofences(childId: String): Flow<List<GeofenceData>> = flow { emit(emptyList()) }

    suspend fun addGeofence(childId: String, zone: GeofenceData): String { return "" }

    suspend fun updateGeofence(childId: String, zoneId: String, updates: Map<String, Any>) {}

    suspend fun deleteGeofence(childId: String, zoneId: String) {}

    fun observeAlerts(childId: String): Flow<List<Alert>> = flow { emit(emptyList()) }

    suspend fun dismissAlert(childId: String, alertId: String) {}

    suspend fun markAlertRead(childId: String, alertId: String) {}

    suspend fun getCalls(
        childId: String,
        startAfter: Int = 0,
        limit: Int = 50,
        direction: String? = null
    ): Pair<List<Call>, Int> { return Pair(emptyList(), 0) }

    suspend fun getWebHistory(
        childId: String,
        startAfter: Int = 0,
        limit: Int = 50,
        category: String? = null,
        isBlocked: Boolean? = null
    ): Pair<List<WebHistory>, Int> { return Pair(emptyList(), 0) }

    suspend fun getMediaCaptures(
        childId: String,
        type: String? = null,
        limit: Int = 50,
        startAfter: Int = 0
    ): Pair<List<MediaCapture>, Int> { return Pair(emptyList(), 0) }

    suspend fun sendCommand(childId: String, type: String, params: Map<String, Any> = emptyMap()): String { return "" }

    fun observeCommandResult(childId: String, commandId: String): Flow<Command> = flow { emit(Command()) }

    suspend fun getCommandHistory(childId: String, type: String? = null, limit: Int = 20): List<Command> { return emptyList() }

    fun observeChat(childId: String): Flow<List<ChatMessage>> = flow { emit(emptyList()) }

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

    suspend fun getDeviceEvents(childId: String, limit: Int = 50): List<DeviceEvent> = emptyList()

    suspend fun getSearchHistory(childId: String, limit: Int = 100, platform: String? = null): List<SearchEntry> = emptyList()

    suspend fun getKeywordsConfig(childId: String): KeywordsConfig = KeywordsConfig()

    suspend fun updateKeywordsConfig(childId: String, config: KeywordsConfig) {}

    suspend fun getInstalledApps(childId: String): List<InstalledApp> = emptyList()

    suspend fun approveApp(childId: String, packageName: String) {}

    suspend fun blockApp(childId: String, packageName: String) {}

    fun observeChildProfile(childId: String): Flow<Child> = flow { emit(Child()) }

    fun observeLiveStream(commandId: String): Flow<LiveStreamFrame> = flow { emit(LiveStreamFrame()) }

    fun getMonitoringSchedules(childId: String): Flow<List<MonitoringSchedule>> = flow { emit(emptyList()) }

    suspend fun saveMonitoringSchedule(childId: String, schedule: MonitoringSchedule) {}

    suspend fun saveMonitoringRecord(record: MonitoringRecord): Result<Unit> = Result.success(Unit)
}
"""

with open("/storage/emulated/0/apk/SafeNestParent/app/src/main/java/com/safenest/parent/data/remote/SupabaseDataSource.kt", "w") as f:
    f.write(content)

