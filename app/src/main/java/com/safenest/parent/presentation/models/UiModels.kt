package com.safenest.parent.presentation.models

import com.safenest.parent.data.models.UsageDaily

data class TodayStats(
    val screenTimeSeconds: Int = 0,
    val appsUsedCount: Int = 0,
    val messagesCount: Int = 0,
    val callsCount: Int = 0,
    val topApps: List<UsageDaily> = emptyList()
)

data class TimelineItem(
    val type: String, // "app", "location", "message", "call", "alert"
    val timestamp: Long,
    val title: String,
    val subtitle: String,
    val icon: String,
    val packageName: String? = null,
    val platform: String? = null
)

data class HourlyUsage(
    val hour: Int,
    val totalSeconds: Int,
    val dominantApp: String
)

data class LocationStop(
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val arriveTime: Long,
    val leaveTime: Long,
    val durationMinutes: Int
)

data class ContactMessageGroup(
    val contactId: String,
    val contactName: String,
    val platform: String,
    val messages: List<com.safenest.parent.data.models.Message>,
    val unread: Int,
    val lastMessage: com.safenest.parent.data.models.Message
)