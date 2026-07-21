package com.safenest.core.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
enum class UserRole {
    @SerialName("PARENT") PARENT,
    @SerialName("CHILD") CHILD
}

@Serializable
data class User(
    val id: String,
    val role: UserRole,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class DeviceStatus(
    val id: String,
    @SerialName("child_id") val childId: String,
    @SerialName("battery_level") val batteryLevel: Int?,
    @SerialName("is_online") val isOnline: Boolean,
    @SerialName("last_updated") val lastUpdated: String
)

@Serializable
data class LocationUpdate(
    val id: String,
    @SerialName("child_id") val childId: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: String
)

@Serializable
data class LiveKitTokenRequest(
    @SerialName("room_name") val roomName: String,
    @SerialName("participant_name") val participantName: String,
    val role: UserRole
)

@Serializable
data class LiveKitTokenResponse(
    val token: String
)
