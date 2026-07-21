package com.safenest.parent.security.test

import com.safenest.parent.security.auth.PasswordValidationResult
import com.safenest.parent.security.auth.SecureAuth
import org.junit.Test
import org.junit.Assert.*

class PasswordValidationTest {

    @Test
    fun testStrongPassword_returnsValid() {
        val result = SecureAuth.validatePassword("StrongPass123!")
        assertTrue(result is PasswordValidationResult.Valid)
    }

    @Test
    fun testShortPassword_returnsInvalidWithReason() {
        val result = SecureAuth.validatePassword("Short1!")
        assertTrue(result is PasswordValidationResult.Invalid)
        assertTrue((result as PasswordValidationResult.Invalid).reasons.any { it.contains("12 characters") })
    }

    @Test
    fun testNoSpecialChar_returnsInvalidWithReason() {
        val result = SecureAuth.validatePassword("NoSpecialChar123")
        assertTrue(result is PasswordValidationResult.Invalid)
        assertTrue((result as PasswordValidationResult.Invalid).reasons.any { it.contains("special character") })
    }

    @Test
    fun testAllRulesFail_returnsAllReasons() {
        val result = SecureAuth.validatePassword("bad")
        assertTrue(result is PasswordValidationResult.Invalid)
        val invalid = result as PasswordValidationResult.Invalid
        assertEquals(4, invalid.reasons.size) // min length, upper, digit, special char (lowercase is met)
    }
}
