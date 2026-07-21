package com.safenest.parent.security.biometric

sealed class BiometricAvailability {
    object Available : BiometricAvailability()
    object NotEnrolled : BiometricAvailability()
    object NoHardware : BiometricAvailability()
    object Unavailable : BiometricAvailability()
}
