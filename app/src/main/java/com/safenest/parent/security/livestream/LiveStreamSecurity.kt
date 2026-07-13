package com.safenest.parent.security.livestream

import android.util.Log
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.internal.EncryptionConfig
import java.security.SecureRandom
import java.util.UUID

object LiveStreamSecurity {
    fun secureStream(agoraEngine: RtcEngine, encryptionKey: String) {
        val salt = ByteArray(32)
        SecureRandom().nextBytes(salt)

        val config = EncryptionConfig().apply {
            encryptionMode = EncryptionConfig.EncryptionMode.AES_128_GCM2
            this.encryptionKey = encryptionKey
            encryptionKdfSalt = salt
        }

        agoraEngine.enableEncryption(true, config)
        Log.d("LiveStreamSecurity", "Stream encryption enabled")
    }

    fun generateChannelId(parentId: String, childId: String): String {
        val randomBytes = ByteArray(16)
        SecureRandom().nextBytes(randomBytes)
        val randomHex = randomBytes.joinToString("") { "%02x".format(it) }
        return "sn_${randomHex}_${System.currentTimeMillis()}"
    }

    fun generateEncryptionKey(): String {
        val randomBytes = ByteArray(32)
        SecureRandom().nextBytes(randomBytes)
        return randomBytes.joinToString("") { "%02x".format(it) }
    }

    fun createLiveSession(parentId: String, childId: String, mode: LiveStreamMode): LiveSession {
        val now = System.currentTimeMillis()
        return LiveSession(
            sessionId = UUID.randomUUID().toString(),
            channelId = generateChannelId(parentId, childId),
            parentId = parentId,
            childId = childId,
            mode = mode,
            encryptionKey = generateEncryptionKey(),
            createdAt = now,
            expiresAt = now + 3_600_000L
        )
    }

    fun validateSession(session: LiveSession): Boolean {
        if (System.currentTimeMillis() >= session.expiresAt) return false
        if (!session.channelId.startsWith("sn_")) return false
        if (session.encryptionKey.length != 64 || !session.encryptionKey.matches(Regex("^[0-9a-fA-F]+$"))) return false
        return true
    }
}
