package com.safenest.child.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val platform: String,
    val direction: String,
    val contactName: String,
    val contactId: String,
    val isKnownContact: Boolean,
    val messageText: String,
    val mediaType: String = "",
    val mediaUrl: String = "",
    val aiFlags: String = "",
    val timestamp: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "app_sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val packageName: String,
    val appName: String,
    val appIconUrl: String = "",
    val category: String = "",
    val startTime: Long,
    val endTime: Long,
    val durationSeconds: Long,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val isUploaded: Boolean = false
)

@Entity(tableName = "locations")
data class LocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Double,
    val speed: Double,
    val altitude: Double,
    val address: String = "",
    val placeName: String = "",
    val zoneId: String = "",
    val zoneName: String = "",
    val networkType: String = "",
    val wifiName: String = "",
    val timestamp: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "calls")
data class CallEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val contactName: String,
    val contactNumber: String,
    val isKnownContact: Boolean,
    val direction: String,
    val durationSeconds: Long,
    val platform: String = "phone",
    val recordingUrl: String = "",
    val startTime: Long,
    val endTime: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "web_history")
data class WebHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val url: String,
    val domain: String,
    val title: String = "",
    val category: String = "",
    val isBlocked: Boolean,
    val browser: String = "",
    val timestamp: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "searches")
data class SearchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val query: String,
    val platform: String,
    val isFlagged: Boolean,
    val flagReason: String = "",
    val timestamp: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "device_events")
data class DeviceEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val type: String,
    val detail: String = "",
    val timestamp: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "clipboard")
data class ClipboardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val content: String,
    val sourceApp: String,
    val isFlagged: Boolean,
    val timestamp: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "media_upload_queue")
data class MediaUploadQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val localFilePath: String,
    val folder: String,
    val resourceType: String,
    val uploadedAt: Long? = null,
    val cloudinaryUrl: String? = null,
    val retryCount: Int = 0,
    val isUploaded: Boolean = false
)

@Entity(tableName = "sos_events")
data class SosEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val audioUrl: String = "",
    val timestamp: Long,
    val resolvedAt: Long? = null,
    val isUploaded: Boolean = false
)

@Entity(tableName = "monitoring_records")
data class MonitoringRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recordId: String,
    val childId: String,
    val type: String,
    val scheduledAt: Long = 0L,
    val startedAt: Long = 0L,
    val endedAt: Long = 0L,
    val durationMs: Long = 0L,
    val fileUrl: String = "",
    val fileSize: Long = 0L,
    val status: String,
    val errorMessage: String = "",
    val peakDecibels: Float = 0f,
    val avgDecibels: Float = 0f,
    val cameraMode: String = "",
    val resolution: String = "",
    val frameCount: Int = 0,
    val fps: Int = 0,
    val isUploaded: Boolean = false
)

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val type: String,
    val severity: String,
    val title: String,
    val description: String,
    val sourceApp: String = "",
    val sourceData: String = "",
    val isRead: Boolean = false,
    val isDismissed: Boolean = false,
    val timestamp: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "keyword_hits")
data class KeywordHitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val keyword: String,
    val category: String,
    val context: String,
    val sourceApp: String,
    val contactName: String = "",
    val severity: String,
    val timestamp: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "geofence_events")
data class GeofenceEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val zoneId: String,
    val zoneName: String,
    val type: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "daily_reports")
data class DailyReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val date: String,
    val wellnessScore: Int = 0,
    val totalScreenSeconds: Int = 0,
    val totalMessages: Int = 0,
    val totalCalls: Int = 0,
    val totalAlerts: Int = 0,
    val locationsVisited: Int = 0,
    val sitesVisited: Int = 0,
    val aiSummary: String = "",
    val recommendations: String = "",
    val isUploaded: Boolean = false
)

@Entity(tableName = "livekit_metadata")
data class LiveKitMetadataEntity(
    @PrimaryKey val roomId: String,
    val token: String,
    val url: String,
    val timestamp: Long
)
