package com.safenest.parent.data.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import java.io.Serializable

data class Child(
    val id: String = "",
    val name: String = "",
    val age: Int = 0,
    val avatar: String = "",
    val deviceId: String = "",
    val deviceModel: String = "",
    val androidVersion: String = "",
    val phoneNumber: String = "",
    val monitoringActive: Boolean = false,
    val agentVersion: String = ""
) : Serializable

data class ChildStatus(
    val online: Boolean = false,
    val lastSeen: Long = 0L,
    val batteryLevel: Int = 0,
    val batteryCharging: Boolean = false,
    val networkType: String = "",
    val wifiName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val accuracy: Double = 0.0,
    val speed: Double = 0.0,
    val locationUpdatedAt: Long = 0L,
    val currentApp: String = "",
    val screenOn: Boolean = false,
    val lastSync: Long = 0L
) : Serializable

data class Message(
    val id: String = "",
    val platform: String = "",
    val direction: String = "",
    val contactName: String = "",
    val contactId: String = "",
    val isKnownContact: Boolean = false,
    val messageText: String = "",
    val mediaType: String = "",
    val mediaUrl: String = "",
    val aiFlags: List<String> = emptyList(),
    val isRead: Boolean = false,
    val timestamp: Long = 0L
) : Serializable

data class AppSession(
    val id: String = "",
    val packageName: String = "",
    val appName: String = "",
    val appIconUrl: String = "",
    val category: String = "",
    val startTime: Long = 0L,
    val endTime: Long = 0L,
    val durationSeconds: Int = 0,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = ""
) : Serializable

data class UsageDaily(
    val packageName: String = "",
    val appName: String = "",
    val category: String = "",
    val totalSeconds: Int = 0,
    val sessionsCount: Int = 0,
    val firstUsed: Long = 0L,
    val lastUsed: Long = 0L
) : Serializable

data class LocationPoint(
    val id: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val accuracy: Float = 0f,
    val speed: Float = 0f,
    val altitude: Double = 0.0,
    val address: String = "",
    val placeName: String = "",
    val zoneName: String = "",
    val networkType: String = "",
    val wifiName: String = "",
    val timestamp: Long = 0L
) : Serializable

data class GeofenceData(
    val id: String = "",
    val name: String = "",
    val type: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val radiusMeters: Double = 0.0,
    val color: String = "",
    val alertOnEnter: Boolean = false,
    val alertOnExit: Boolean = false,
    val isActive: Boolean = false
) : Serializable

data class Alert(
    val id: String = "",
    val type: String = "",
    val severity: String = "",
    val title: String = "",
    val description: String = "",
    val sourceApp: String = "",
    val isRead: Boolean = false,
    val isDismissed: Boolean = false,
    val timestamp: Long = 0L,
    val sourceData: Map<String, Any> = emptyMap()
) : Serializable

data class Call(
    val id: String = "",
    val contactName: String = "",
    val contactNumber: String = "",
    val isKnownContact: Boolean = false,
    val direction: String = "",
    val durationSeconds: Int = 0,
    val platform: String = "",
    val recordingUrl: String = "",
    val startTime: Long = 0L,
    val endTime: Long = 0L
) : Serializable

data class WebHistory(
    val id: String = "",
    val url: String = "",
    val domain: String = "",
    val title: String = "",
    val category: String = "",
    val isBlocked: Boolean = false,
    val visitCount: Int = 0,
    val totalTimeSeconds: Int = 0,
    val browser: String = "",
    val timestamp: Long = 0L
) : Serializable

data class MediaCapture(
    val id: String = "",
    val type: String = "",
    val storageUrl: String = "",
    val thumbnailUrl: String = "",
    val fileSize: Long = 0L,
    val durationSeconds: Int = 0,
    val triggeredBy: String = "",
    val timestamp: Long = 0L
) : Serializable

data class Command(
    val id: String = "",
    val type: String = "",
    val status: String = "",
    val params: Map<String, Any> = emptyMap(),
    val result: Map<String, Any> = emptyMap(),
    val createdAt: Long = 0L
) : Serializable

data class ChatMessage(
    val id: String = "",
    val senderId: String = "",
    val senderRole: String = "",
    val text: String = "",
    val type: String = "",
    val readAt: Long? = null,
    val timestamp: Long = 0L
) : Serializable

data class SosEvent(
    val id: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val audioUrl: String = "",
    val timestamp: Long = 0L,
    val resolvedAt: Long? = null
) : Serializable

data class DailyReport(
    val date: String = "",
    val wellnessScore: Int = 0,
    val totalScreenSeconds: Int = 0,
    val totalMessages: Int = 0,
    val totalCalls: Int = 0,
    val totalAlerts: Int = 0,
    val locationsVisited: Int = 0,
    val sitesVisited: Int = 0,
    val aiSummary: String = "",
    val recommendations: List<Map<String, String>> = emptyList()
) : Serializable

data class ScreenTimeRules(
    val dailyLimitSeconds: Int = 0,
    val appLimits: Map<String, Long> = emptyMap(),
    val bedtimeEnabled: Boolean = false,
    val bedtimeStart: String = "",
    val bedtimeEnd: String = "",
    val bedtimeDays: List<Int> = emptyList(),
    val schoolModeEnabled: Boolean = false,
    val schoolStart: String = "",
    val schoolEnd: String = "",
    val schoolDays: List<Int> = emptyList(),
    val allowedDuringSchool: List<String> = emptyList(),
    val homeworkModeEnabled: Boolean = false
) : Serializable {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "dailyLimitSeconds" to dailyLimitSeconds,
            "appLimits" to appLimits,
            "bedtimeEnabled" to bedtimeEnabled,
            "bedtimeStart" to bedtimeStart,
            "bedtimeEnd" to bedtimeEnd,
            "bedtimeDays" to bedtimeDays,
            "schoolModeEnabled" to schoolModeEnabled,
            "schoolStart" to schoolStart,
            "schoolEnd" to schoolEnd,
            "schoolDays" to schoolDays,
            "allowedDuringSchool" to allowedDuringSchool,
            "homeworkModeEnabled" to homeworkModeEnabled
        )
    }
}

data class WebFilterRules(
    val safesearchEnabled: Boolean = false,
    val youtubeRestricted: Boolean = false,
    val blockedCategories: List<String> = emptyList(),
    val blockedDomains: List<String> = emptyList(),
    val allowedDomains: List<String> = emptyList(),
    val whitelistOnly: Boolean = false
) : Serializable {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "safesearchEnabled" to safesearchEnabled,
            "youtubeRestricted" to youtubeRestricted,
            "blockedCategories" to blockedCategories,
            "blockedDomains" to blockedDomains,
            "allowedDomains" to allowedDomains,
            "whitelistOnly" to whitelistOnly
        )
    }
}

data class Contact(
    val id: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val isInPhoneBook: Boolean = false,
    val firstContactDate: Long = 0L,
    val totalMessagesSent: Int = 0,
    val totalMessagesReceived: Int = 0,
    val totalCalls: Int = 0,
    val platforms: List<String> = emptyList(),
    val isFlagged: Boolean = false,
    val isBlocked: Boolean = false,
    val riskLevel: String = ""
) : Serializable

data class DeviceEvent(
    val id: String = "",
    val type: String = "",
    val detail: Map<String, Any> = emptyMap(),
    val timestamp: Long = 0L
) : Serializable

data class SearchEntry(
    val id: String = "",
    val query: String = "",
    val platform: String = "",
    val isFlagged: Boolean = false,
    val flagReason: String = "",
    val timestamp: Long = 0L
) : Serializable

data class KeywordsConfig(
    val customKeywords: List<Map<String, String>> = emptyList(),
    val presetPacks: Map<String, Boolean> = emptyMap()
) : Serializable {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "keywords" to customKeywords,
            "presetPacks" to presetPacks
        )
    }
}

data class InstalledApp(
    val id: String = "",
    val packageName: String = "",
    val appName: String = "",
    val appIconUrl: String = "",
    val version: String = "",
    val installedAt: Long = 0L,
    val isApproved: Boolean = false,
    val isBlocked: Boolean = false,
    val permissions: List<String> = emptyList()
) : Serializable

fun DocumentSnapshot.getTimestampAsLong(field: String): Long {
    val value = get(field)
    return when (value) {
        is Timestamp -> value.toDate().time
        is Number -> value.toLong()
        else -> 0L
    }
}

fun DocumentSnapshot.getTimestampAsLongOrNull(field: String): Long? {
    val value = get(field)
    return when (value) {
        is Timestamp -> value.toDate().time
        is Number -> value.toLong()
        else -> null
    }
}

// Helper extensions for DocumentSnapshot
fun DocumentSnapshot.toMessage(): Message? {
    val rawFlags = get("aiFlags")
    val parsedFlags = when (rawFlags) {
        is List<*> -> {
            rawFlags.mapNotNull {
                when (it) {
                    is String -> it
                    is Map<*, *> -> it["keyword"] as? String
                    else -> null
                }
            }
        }
        else -> emptyList()
    }

    return Message(
        id = id,
        platform = getString("platform") ?: return null,
        direction = getString("direction") ?: "",
        contactName = getString("contactName") ?: "",
        contactId = getString("contactId") ?: "",
        isKnownContact = getBoolean("isKnownContact") ?: false,
        messageText = getString("messageText") ?: "",
        mediaType = getString("mediaType") ?: "",
        mediaUrl = getString("mediaUrl") ?: "",
        aiFlags = parsedFlags,
        isRead = getBoolean("isRead") ?: false,
        timestamp = getTimestampAsLong("timestamp")
    )
}

fun DocumentSnapshot.toAppSession(): AppSession? {
    return AppSession(
        id = id,
        packageName = getString("packageName") ?: return null,
        appName = getString("appName") ?: "",
        appIconUrl = getString("appIconUrl") ?: "",
        category = getString("category") ?: "",
        startTime = getTimestampAsLong("startTime"),
        endTime = getTimestampAsLong("endTime"),
        durationSeconds = getLong("durationSeconds")?.toInt() ?: 0,
        latitude = getDouble("latitude") ?: 0.0,
        longitude = getDouble("longitude") ?: 0.0,
        address = getString("address") ?: ""
    )
}

// Extra helper
fun getStartOfDay(timestamp: Long = System.currentTimeMillis()): Long {
    val cal = java.util.Calendar.getInstance()
    cal.timeInMillis = timestamp
    cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
    cal.set(java.util.Calendar.MINUTE, 0)
    cal.set(java.util.Calendar.SECOND, 0)
    cal.set(java.util.Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

data class LiveStreamFrame(
    val frame: String = "",
    val audioUrl: String = "",
    val frameNumber: Int = 0,
    val chunkNumber: Int = 0,
    val timestamp: Long = 0L,
    val streamType: String = "",
    val status: String = ""
)
data class MonitoringSchedule(
    val featureId: String = "", // "ambient_sound", "dual_cam", "screen_record"
    val enabled: Boolean = false,
    val dayPattern: String = "every_day", // "every_day", "mon_fri", "sat_sun", "custom"
    val customDays: List<Int> = emptyList(), // 1 (Mon) to 7 (Sun)
    val startTime: String = "08:00", // "HH:mm"
    val endTime: String = "20:00", // "HH:mm"
    val frequencyMinutes: Int = 30, // 0 for continuous, or >0 for interval
    val durationMinutes: Int = 5,
    val lastUpdated: Long = 0L
) : Serializable

enum class MonitoringType(val displayName: String, val firestoreKey: String) {
    AMBIENT_SOUND("Ambient Sound", "ambient_sound"),
    DUAL_CAM_VIDEO("Dual Cam Video", "dual_cam_video"),
    SCREEN_RECORDING("Screen Recording", "screen_recording")
}

enum class RecordStatus { PENDING, RECORDING, UPLOADING, COMPLETED, FAILED, SKIPPED }

data class MonitoringRecord(
    val recordId: String = "",
    val childId: String = "",
    val type: String = "ambient_sound",
    val scheduledAt: Long = 0L,
    val startedAt: Long = 0L,
    val endedAt: Long = 0L,
    val durationMs: Long = 0L,
    val fileUrl: String = "",
    val fileSize: Long = 0L,
    val status: RecordStatus = RecordStatus.PENDING,
    val errorMessage: String = "",
    val peakDecibels: Float = 0f,
    val avgDecibels: Float = 0f,
    val cameraMode: String = "",
    val resolution: String = "",
    val frameCount: Int = 0,
    val fps: Int = 0
) : java.io.Serializable
