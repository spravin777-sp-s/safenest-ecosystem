package com.safenest.parent.security.pfs

import javax.crypto.SecretKey

data class Session(
    val sessionId: String,
    val key: SecretKey,
    val createdAt: Long,
    val expiresAt: Long,
    val rotationCount: Int = 0
) {
    fun isValid(): Boolean = System.currentTimeMillis() < expiresAt
    fun minutesRemaining(): Long = (expiresAt - System.currentTimeMillis()) / 60_000
}
