package com.safenest.parent.presentation.vault

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.remote.SupabaseDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.security.MessageDigest
import javax.inject.Inject

@HiltViewModel
class VaultPinViewModel @Inject constructor(
    private val supabaseDataSource: SupabaseDataSource,
    private val dataStore: ParentDataStore
) : ViewModel() {

    private val _pinState = MutableStateFlow(VaultPinState())
    val pinState = _pinState.asStateFlow()

    init {
        loadPinStatus()
    }

    private fun loadPinStatus() {
        viewModelScope.launch {
            try {
                val childId = dataStore.getActiveChildIdOrNull() ?: return@launch
                val pinHash = supabaseDataSource.getVaultPin(childId)
                _pinState.value = _pinState.value.copy(
                    isPinSet = pinHash != null
                )
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    fun enterDigit(d: Int) {
        val currentPin = _pinState.value.pin
        if (currentPin.length < 4) {
            _pinState.value = _pinState.value.copy(
                pin = currentPin + d,
                error = null
            )
        }
    }

    fun backspace() {
        val currentPin = _pinState.value.pin
        if (currentPin.isNotEmpty()) {
            _pinState.value = _pinState.value.copy(
                pin = currentPin.dropLast(1),
                error = null
            )
        }
    }

    fun confirmPin() {
        val state = _pinState.value
        if (state.pin.length != 4) {
            _pinState.value = state.copy(error = "PIN must be 4 digits")
            return
        }

        if (state.isConfirming) {
            if (state.pin == state.firstPin) {
                // Match
                savePin(state.pin)
            } else {
                // Mismatch
                _pinState.value = state.copy(
                    pin = "",
                    firstPin = "",
                    isConfirming = false,
                    error = "PINs do not match. Try again."
                )
            }
        } else {
            // Move to confirm state
            _pinState.value = state.copy(
                firstPin = state.pin,
                pin = "",
                isConfirming = true,
                error = null
            )
        }
    }
    
    fun clearPin() {
        _pinState.value = VaultPinState()
    }

    private fun savePin(pin: String) {
        viewModelScope.launch {
            _pinState.value = _pinState.value.copy(isSaving = true, error = null)
            try {
                val childId = dataStore.getActiveChildIdOrNull() ?: throw Exception("No active child")
                val hash = sha256(pin)
                
                supabaseDataSource.upsertVaultPin(childId, hash)

                _pinState.value = _pinState.value.copy(
                    isSaving = false,
                    isSuccess = true,
                    pin = "",
                    firstPin = "",
                    isConfirming = false
                )
            } catch (e: Exception) {
                _pinState.value = _pinState.value.copy(
                    isSaving = false,
                    error = "Failed to save PIN: ${e.message}"
                )
            }
        }
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

data class VaultPinState(
    val pin: String = "",
    val firstPin: String = "",
    val isConfirming: Boolean = false,
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false,
    val isPinSet: Boolean = false,
    val error: String? = null
)
