package com.safenest.parent.security.livestream

data class LiveSession(
    val sessionId: String,
    val channelId: String,
    val parentId: String,
    val childId: String,
    val mode: LiveStreamMode,
    val encryptionKey: String,
    val agoraToken: String = "",
    val createdAt: Long,
    val expiresAt: Long
)

enum class LiveStreamMode { AUDIO_ONLY, VIDEO_AUDIO, SCREEN_SHARE }
