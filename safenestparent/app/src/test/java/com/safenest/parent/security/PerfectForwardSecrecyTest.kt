package com.safenest.parent.security.test

import com.safenest.parent.security.pfs.ExpiredSessionException
import com.safenest.parent.security.pfs.PerfectForwardSecrecy
import org.junit.Test
import org.junit.Assert.*

class PerfectForwardSecrecyTest {

    @Test
    fun testNewSession_isValid() {
        val session = PerfectForwardSecrecy.createSession()
        assertTrue(session.isValid())
    }

    @Test
    fun testExpiredSession_isNotValid() {
        val session = PerfectForwardSecrecy.createSession().copy(expiresAt = System.currentTimeMillis() - 1000)
        assertFalse(session.isValid())
    }

    @Test
    fun testRotate_expiredSession_returnsNewSession() {
        val session = PerfectForwardSecrecy.createSession().copy(expiresAt = System.currentTimeMillis() - 1000)
        val rotated = PerfectForwardSecrecy.rotateSessionKey(session)
        assertNotEquals(session.sessionId, rotated.sessionId)
        assertEquals(session.rotationCount + 1, rotated.rotationCount)
    }

    @Test
    fun testRotate_validSession_returnsSameSession() {
        val session = PerfectForwardSecrecy.createSession()
        val rotated = PerfectForwardSecrecy.rotateSessionKey(session)
        assertEquals(session.sessionId, rotated.sessionId)
    }

    @Test
    fun testEncryptDecrypt_withSameSession_succeeds() {
        val session = PerfectForwardSecrecy.createSession()
        val plaintext = "Hello, World!"
        val (ciphertext, iv) = PerfectForwardSecrecy.encryptWithSession(plaintext, session)
        val decrypted = PerfectForwardSecrecy.decryptWithSession(ciphertext, iv, session)
        assertEquals(plaintext, decrypted)
    }

    @Test(expected = ExpiredSessionException::class)
    fun testDecrypt_withExpiredSession_throwsException() {
        val session = PerfectForwardSecrecy.createSession()
        val plaintext = "Hello, World!"
        val (ciphertext, iv) = PerfectForwardSecrecy.encryptWithSession(plaintext, session)

        val expiredSession = session.copy(expiresAt = System.currentTimeMillis() - 1000)
        PerfectForwardSecrecy.decryptWithSession(ciphertext, iv, expiredSession)
    }
}
