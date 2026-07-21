package com.safenest.parent.security.auth

sealed class PasswordValidationResult {
    object Valid : PasswordValidationResult()
    data class Invalid(val reasons: List<String>) : PasswordValidationResult()
}
