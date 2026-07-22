package com.safenest.parent.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "child_status")
data class CachedChildStatusEntity(
    @PrimaryKey
    val childId: String,
    val online: Boolean,
    val lastSeen: Long,
    val batteryLevel: Int,
    val batteryCharging: Boolean,
    val networkType: String,
    val wifiName: String,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Double,
    val speed: Double,
    val locationUpdatedAt: Long,
    val currentApp: String,
    val screenOn: Boolean,
    val lastSync: Long
)
