package com.safenest.parent.security.biometric

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object DataStore {
    private const val PREFS_NAME = "safenest_secure_prefs"
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        prefs = EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun setRequireAuth(required: Boolean) {
        prefs.edit().putBoolean("require_auth", required).apply()
    }

    fun isAuthRequired(): Boolean {
        return prefs.getBoolean("require_auth", false)
    }

    fun setLastBackgroundTime(time: Long) {
        prefs.edit().putLong("last_bg_time", time).apply()
    }

    fun getLastBackgroundTime(): Long {
        return prefs.getLong("last_bg_time", 0L)
    }

    // Phase 1: Biometric is OFF by default — user can enable in Settings
    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("biometric_enabled", enabled).apply()
    }

    fun isBiometricEnabled(): Boolean {
        return prefs.getBoolean("biometric_enabled", false)
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
