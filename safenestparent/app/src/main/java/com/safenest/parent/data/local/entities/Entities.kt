package com.safenest.parent.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.safenest.parent.data.models.Alert
import com.safenest.parent.data.models.AppSession
import com.safenest.parent.data.models.LocationPoint
import com.safenest.parent.data.models.Message

@Entity(tableName = "messages")
data class CachedMessageEntity(
    @PrimaryKey val id: String,
    val platform: String,
    val direction: String,
    val contactName: String,
    val messageText: String,
    val timestamp: Long
)

@Entity(tableName = "locations")
data class CachedLocationEntity(
    @PrimaryKey val id: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long
)

@Entity(tableName = "alerts")
data class CachedAlertEntity(
    @PrimaryKey val id: String,
    val type: String,
    val severity: String,
    val title: String,
    val timestamp: Long
)

@Entity(tableName = "app_sessions")
data class CachedAppSessionEntity(
    @PrimaryKey val id: String,
    val packageName: String,
    val appName: String,
    val durationSeconds: Int,
    val startTime: Long
)

@Entity(tableName = "reports")
data class CachedReportEntity(
    @PrimaryKey val date: String,
    val wellnessScore: Int,
    val totalScreenSeconds: Int
)

// Extensions for mapping
fun Message.toEntity() = CachedMessageEntity(
    id = id,
    platform = platform,
    direction = direction,
    contactName = contactName,
    messageText = messageText,
    timestamp = timestamp
)

fun Alert.toEntity() = CachedAlertEntity(
    id = id,
    type = type,
    severity = severity,
    title = title,
    timestamp = timestamp
)

fun LocationPoint.toEntity() = CachedLocationEntity(
    id = id,
    latitude = latitude,
    longitude = longitude,
    timestamp = timestamp
)

fun AppSession.toEntity() = CachedAppSessionEntity(
    id = id,
    packageName = packageName,
    appName = appName,
    durationSeconds = durationSeconds,
    startTime = startTime
)