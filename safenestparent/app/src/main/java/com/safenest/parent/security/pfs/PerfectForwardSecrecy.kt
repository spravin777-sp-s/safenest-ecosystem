package com.safenest.parent.security.pfs

import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object PerfectForwardSecrecy {
    private const val AES_KEY_SIZE = 256
    private const val IV_LENGTH = 12
    private const val GCM_TAG_LENGTH = 128
    private const val SESSION_DURATION_MS = 3_600_000L // 1 hour

    fun generateSessionKey(): SecretKey {
        val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES)
        keyGen.init(AES_KEY_SIZE, SecureRandom())
        val key = keyGen.generateKey()
        Log.d("PFS", "Generated new session key at ${System.currentTimeMillis()}")
        return key
    }

    fun createSession(): Session {
        val now = System.currentTimeMillis()
        return Session(
            sessionId = UUID.randomUUID().toString(),
            key = generateSessionKey(),
            createdAt = now,
            expiresAt = now + SESSION_DURATION_MS,
            rotationCount = 0
        )
    }

    fun rotateSessionKey(current: Session): Session {
        if (current.isValid()) {
            return current
        }

        Log.d("PFS", "Rotating session ${current.sessionId}")
        val now = System.currentTimeMillis()
        return Session(
            sessionId = UUID.randomUUID().toString(),
            key = generateSessionKey(),
            createdAt = now,
            expiresAt = now + SESSION_DURATION_MS,
            rotationCount = current.rotationCount + 1
        )
    }

    fun encryptWithSession(plaintext: String, session: Session): Pair<String, String> {
        if (!session.isValid()) {
            throw ExpiredSessionException("Session ${session.sessionId} is expired")
        }

        val iv = ByteArray(IV_LENGTH)
        SecureRandom().nextBytes(iv)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, session.key, GCMParameterSpec(GCM_TAG_LENGTH, iv))
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))

        return Pair(
            Base64.encodeToString(ciphertext, Base64.NO_WRAP),
            Base64.encodeToString(iv, Base64.NO_WRAP)
        )
    }

    fun decryptWithSession(ciphertext: String, iv: String, session: Session): String {
        if (!session.isValid()) {
            throw ExpiredSessionException("Session ${session.sessionId} is expired")
        }

        val ivBytes = Base64.decode(iv, Base64.NO_WRAP)
        val ciphertextBytes = Base64.decode(ciphertext, Base64.NO_WRAP)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, session.key, GCMParameterSpec(GCM_TAG_LENGTH, ivBytes))
        val plaintextBytes = cipher.doFinal(ciphertextBytes)

        return String(plaintextBytes, Charsets.UTF_8)
    }
}
