package com.safenest.parent.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.safenest.parent.data.models.Alert
import com.safenest.parent.data.models.AppSession
import com.safenest.parent.data.models.ChildStatus
import com.safenest.parent.data.models.DailyReport
import com.safenest.parent.data.models.LocationPoint
import com.safenest.parent.data.models.Message

@Entity(tableName = "messages")
data class CachedMessageEntity(
    @PrimaryKey val id: String,
    val childId: String = "",
    val platform: String,
    val direction: String,
    val contactName: String,
    val messageText: String,
    val timestamp: Long,
    val lastSyncedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "locations")
data class CachedLocationEntity(
    @PrimaryKey val id: String,
    val childId: String = "",
    val latitude: Double,
    val longitude: Double,
    val address: String = "",
    val timestamp: Long,
    val lastSyncedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "alerts")
data class CachedAlertEntity(
    @PrimaryKey val id: String,
    val childId: String = "",
    val type: String,
    val severity: String,
    val title: String,
    val description: String = "",
    val timestamp: Long,
    val lastSyncedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_sessions")
data class CachedAppSessionEntity(
    @PrimaryKey val id: String,
    val childId: String = "",
    val packageName: String,
    val appName: String,
    val durationSeconds: Int,
    val startTime: Long,
    val lastSyncedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reports")
data class CachedReportEntity(
    @PrimaryKey val date: String,
    val childId: String = "",
    val wellnessScore: Int,
    val totalScreenSeconds: Int,
    val lastSyncedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "geofences")
data class CachedGeofenceEntity(
    @PrimaryKey val id: String,
    val childId: String = "",
    val name: String = "",
    val type: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val radiusMeters: Double = 0.0,
    val color: String = "",
    val alertOnEnter: Boolean = false,
    val alertOnExit: Boolean = false,
    val isActive: Boolean = true,
    val lastSyncedAt: Long = System.currentTimeMillis()
)

// Extensions for mapping domain models to entities
fun Message.toEntity(childId: String = "") = CachedMessageEntity(
    id = id,
    childId = childId,
    platform = platform,
    direction = direction,
    contactName = contactName,
    messageText = messageText,
    timestamp = timestamp
)

fun Alert.toEntity(childId: String = "") = CachedAlertEntity(
    id = id,
    childId = childId,
    type = type,
    severity = severity,
    title = title,
    description = description,
    timestamp = timestamp
)

fun LocationPoint.toEntity(childId: String = "") = CachedLocationEntity(
    id = id,
    childId = childId,
    latitude = latitude,
    longitude = longitude,
    address = address,
    timestamp = timestamp
)

fun AppSession.toEntity(childId: String = "") = CachedAppSessionEntity(
    id = id,
    childId = childId,
    packageName = packageName,
    appName = appName,
    durationSeconds = durationSeconds,
    startTime = startTime
)

fun DailyReport.toEntity(childId: String = "") = CachedReportEntity(
    date = date,
    childId = childId,
    wellnessScore = wellnessScore,
    totalScreenSeconds = totalScreenSeconds
)

fun ChildStatus.toEntity(childId: String) = CachedChildStatusEntity(
    childId = childId,
    online = online,
    lastSeen = lastSeen,
    batteryLevel = batteryLevel,
    batteryCharging = batteryCharging,
    networkType = networkType,
    wifiName = wifiName,
    latitude = latitude,
    longitude = longitude,
    accuracy = accuracy,
    speed = speed,
    locationUpdatedAt = locationUpdatedAt,
    currentApp = currentApp,
    screenOn = screenOn,
    lastSync = lastSync
)

// Extensions for mapping entities to domain models
fun CachedMessageEntity.toDomainModel() = Message(
    id = id,
    platform = platform,
    direction = direction,
    contactName = contactName,
    messageText = messageText,
    timestamp = timestamp
)

fun CachedAlertEntity.toDomainModel() = Alert(
    id = id,
    type = type,
    severity = severity,
    title = title,
    description = description,
    timestamp = timestamp
)

fun CachedLocationEntity.toDomainModel() = LocationPoint(
    id = id,
    latitude = latitude,
    longitude = longitude,
    address = address,
    timestamp = timestamp
)

fun CachedAppSessionEntity.toDomainModel() = AppSession(
    id = id,
    packageName = packageName,
    appName = appName,
    durationSeconds = durationSeconds,
    startTime = startTime
)

fun CachedReportEntity.toDomainModel() = DailyReport(
    date = date,
    wellnessScore = wellnessScore,
    totalScreenSeconds = totalScreenSeconds
)

fun CachedChildStatusEntity.toDomainModel() = ChildStatus(
    online = online,
    lastSeen = lastSeen,
    batteryLevel = batteryLevel,
    batteryCharging = batteryCharging,
    networkType = networkType,
    wifiName = wifiName,
    latitude = latitude,
    longitude = longitude,
    accuracy = accuracy,
    speed = speed,
    locationUpdatedAt = locationUpdatedAt,
    currentApp = currentApp,
    screenOn = screenOn,
    lastSync = lastSync
)

fun com.safenest.parent.data.models.GeofenceData.toEntity(childId: String = "") = CachedGeofenceEntity(
    id = id,
    childId = childId,
    name = name,
    type = type,
    latitude = latitude,
    longitude = longitude,
    radiusMeters = radiusMeters,
    color = color,
    alertOnEnter = alertOnEnter,
    alertOnExit = alertOnExit,
    isActive = isActive
)

fun CachedGeofenceEntity.toDomainModel() = com.safenest.parent.data.models.GeofenceData(
    id = id,
    name = name,
    type = type,
    latitude = latitude,
    longitude = longitude,
    radiusMeters = radiusMeters,
    color = color,
    alertOnEnter = alertOnEnter,
    alertOnExit = alertOnExit,
    isActive = isActive
)

@Entity(tableName = "queued_mutations")
data class QueuedMutationEntity(
    @PrimaryKey val id: String,
    val childId: String,
    val actionType: String,
    val payloadJson: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "PENDING",
    val retryCount: Int = 0
)