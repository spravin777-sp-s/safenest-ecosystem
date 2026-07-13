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

    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }
}