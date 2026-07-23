package com.safenest.parent.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.safenest.parent.data.remote.MasterLogEntry

@Entity(
    tableName = "cached_master_logs",
    indices = [
        Index(value = ["childId", "timestamp"]),
        Index(value = ["childId", "category", "timestamp"])
    ]
)
data class CachedMasterLogEntity(
    @PrimaryKey val id: String,
    val childId: String,
    val category: String,
    val type: String,
    val title: String,
    val description: String,
    val severity: String,
    val sourceApp: String,
    val timestamp: Long,
    val rawData: String = ""
) {
    fun toMasterLogEntry() = MasterLogEntry(
        id = id,
        category = category,
        type = type,
        title = title,
        description = description,
        severity = severity,
        sourceApp = sourceApp,
        timestamp = timestamp,
        rawData = rawData
    )
}
