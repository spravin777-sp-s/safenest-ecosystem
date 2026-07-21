package com.safenest.parent.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "parent_prefs")

@Singleton
class ParentDataStore @Inject constructor(@ApplicationContext private val context: Context) {
    private val dataStore = context.dataStore

    companion object {
        val ACTIVE_CHILD_ID = stringPreferencesKey("active_child_id")
        val PARENT_PIN = stringPreferencesKey("parent_pin")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val PAIRING_CODE = stringPreferencesKey("pairing_code")
        val LAST_SYNC_TS = androidx.datastore.preferences.core.longPreferencesKey("last_sync_ts")
        val LAST_FORCE_SYNC_TS = androidx.datastore.preferences.core.longPreferencesKey("last_force_sync_ts")
        val LAST_ULTIMATE_SYNC_TS = androidx.datastore.preferences.core.longPreferencesKey("last_ultimate_sync_ts")
    }

    suspend fun savePairingCode(code: String) {
        dataStore.edit { prefs ->
            prefs[PAIRING_CODE] = code
        }
    }

    suspend fun getPairingCode(): String {
        return dataStore.data.map { prefs -> prefs[PAIRING_CODE] ?: "" }.first()
    }

    val pairingCodeFlow: Flow<String> = dataStore.data.map { prefs -> prefs[PAIRING_CODE] ?: "" }

    suspend fun saveActiveChildId(childId: String) {
        dataStore.edit { prefs ->
            prefs[ACTIVE_CHILD_ID] = childId
        }
    }

    suspend fun getActiveChildIdOrNull(): String? {
        return dataStore.data.map { prefs -> prefs[ACTIVE_CHILD_ID] }.first()
    }

    val activeChildIdFlow: Flow<String> = dataStore.data.map { prefs -> prefs[ACTIVE_CHILD_ID] ?: "" }

    suspend fun getActiveChildId(): String {
        return getActiveChildIdOrNull() ?: ""
    }

    suspend fun savePin(pin: String) {
        dataStore.edit { prefs -> prefs[PARENT_PIN] = pin }
    }

    suspend fun getPin(): String? {
        return dataStore.data.map { prefs -> prefs[PARENT_PIN] }.first()
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun isBiometricEnabled(): Boolean {
        return dataStore.data.map { prefs -> prefs[BIOMETRIC_ENABLED] ?: false }.first()
    }

    
    suspend fun setLastSyncTimestamp(childId: String, ts: Long) {
        dataStore.edit { prefs -> prefs[LAST_SYNC_TS] = ts }
    }
    suspend fun getLastSyncTimestamp(childId: String): Long {
        return dataStore.data.map { prefs -> prefs[LAST_SYNC_TS] ?: 0L }.first()
    }
    suspend fun setLastForceSyncTimestamp(childId: String, ts: Long) {
        dataStore.edit { prefs -> prefs[LAST_FORCE_SYNC_TS] = ts }
    }
    suspend fun setLastUltimateSyncTimestamp(childId: String, ts: Long) {
        dataStore.edit { prefs -> prefs[LAST_ULTIMATE_SYNC_TS] = ts }
    }

    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }
}