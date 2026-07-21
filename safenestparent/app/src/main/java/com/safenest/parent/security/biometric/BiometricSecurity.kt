package com.safenest.parent.security.biometric

import android.content.Context
import androidx.fragment.app.FragmentActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import java.security.KeyStore
import java.security.PrivateKey
import javax.crypto.Cipher

object BiometricSecurity {

    fun isBiometricAvailable(context: Context): BiometricAvailability {
        val biometricManager = BiometricManager.from(context)
        return when (biometricManager.canAuthenticate(BIOMETRIC_STRONG or DEVICE_CREDENTIAL)) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.Available
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> BiometricAvailability.NoHardware
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> BiometricAvailability.Unavailable
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricAvailability.NotEnrolled
            else -> BiometricAvailability.Unavailable
        }
    }

    fun requireBiometric(
        activity: FragmentActivity,
        title: String = "SafeNest Access",
        subtitle: String = "Verify your identity",
        onSuccess: () -> Unit,
        onFail: (Int, CharSequence) -> Unit
    ) {
        // Phase 1: Check if biometric is available before prompting
        val availability = isBiometricAvailable(activity)
        if (availability != BiometricAvailability.Available) {
            // No biometric hardware or not enrolled — skip silently
            onFail(0, "Biometric not available")
            return
        }

        val executor = ContextCompat.getMainExecutor(activity)
        val biometricPrompt = BiometricPrompt(activity, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onFail(errorCode, errString)
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(BIOMETRIC_STRONG or DEVICE_CREDENTIAL)
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    // TODO Phase 3: Re-enable auto-lock
    // Currently disabled — auto-lock would finish the activity on background,
    // forcing re-authentication. This is too aggressive for Phase 1.
    fun setupAutoLock(activity: FragmentActivity, onLocked: () -> Unit) {
        // Phase 1: Auto-lock disabled
        // activity.lifecycle.addObserver(object : DefaultLifecycleObserver {
        //     override fun onStop(owner: LifecycleOwner) {
        //         DataStore.setRequireAuth(true)
        //         DataStore.setLastBackgroundTime(System.currentTimeMillis())
        //         super.onStop(owner)
        //     }
        //
        //     override fun onResume(owner: LifecycleOwner) {
        //         super.onResume(owner)
        //         val timeSinceBg = System.currentTimeMillis() - DataStore.getLastBackgroundTime()
        //         if (DataStore.isAuthRequired() && timeSinceBg > 30_000) {
        //             requireBiometric(
        //                 activity = activity,
        //                 onSuccess = { DataStore.setRequireAuth(false) },
        //                 onFail = { _, _ ->
        //                     activity.finish()
        //                     onLocked()
        //                 }
        //             )
        //         }
        //     }
        // })
    }

    fun createCryptoObjectForDecryption(): BiometricPrompt.CryptoObject {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val privateKey = keyStore.getKey("safenest_master_key_v2", null) as PrivateKey
        val cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
        cipher.init(Cipher.DECRYPT_MODE, privateKey)
        return BiometricPrompt.CryptoObject(cipher)
    }
}
