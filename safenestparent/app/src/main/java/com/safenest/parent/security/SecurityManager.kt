package com.safenest.parent.security

import android.content.Context
import android.util.Log
import androidx.fragment.app.FragmentActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.safenest.parent.security.auth.SecureAuth
import com.safenest.parent.security.biometric.BiometricSecurity
import com.safenest.parent.security.biometric.DataStore
import com.safenest.parent.security.encryption.E2EEncryption
import com.safenest.parent.security.pfs.SessionManager
import com.safenest.parent.security.workers.KeyRotationWorker

object SecurityManager {

    fun initialize(context: Context) {
        DataStore.init(context)
        SessionManager.rotateExpiredSessions()
        Log.d("SecurityManager", "Security initialization complete.")
    }

    fun onParentLogin(activity: FragmentActivity, user: FirebaseUser, onReady: () -> Unit) {
        // TODO Phase 2: Re-enable E2E key generation
        // E2EEncryption.generateMasterKeys(activity)

        // TODO Phase 3: Re-enable email verification check
        // SecureAuth.setupAuth(FirebaseAuth.getInstance())

        // Biometric is OPTIONAL — check user preference
        val biometricEnabled = DataStore.isBiometricEnabled()

        if (biometricEnabled) {
            BiometricSecurity.requireBiometric(
                activity = activity,
                onSuccess = {
                    DataStore.setRequireAuth(false)
                    // TODO Phase 3: Re-enable auto-lock
                    // BiometricSecurity.setupAutoLock(activity) {}
                    SecureAuth.setupAutoLogout(activity)
                    KeyRotationWorker.schedule(activity)
                    onReady()
                },
                onFail = { _, _ ->
                    // Don't finish activity — let user continue without biometric
                    DataStore.setRequireAuth(false)
                    SecureAuth.setupAutoLogout(activity)
                    KeyRotationWorker.schedule(activity)
                    onReady()
                }
            )
        } else {
            // No biometric required — proceed directly
            SecureAuth.setupAutoLogout(activity)
            KeyRotationWorker.schedule(activity)
            onReady()
        }
    }

    fun onChildDeviceSetup(childId: String, parentPublicKeyEncoded: String) {
        // TODO Phase 2: Re-enable E2E key exchange
        // val publicKey = E2EEncryption.publicKeyFromString(parentPublicKeyEncoded)
    }

    fun onLogout(context: Context) {
        FirebaseAuth.getInstance().signOut()
        SessionManager.invalidateAllSessions()
        DataStore.clearAll()
    }
}
