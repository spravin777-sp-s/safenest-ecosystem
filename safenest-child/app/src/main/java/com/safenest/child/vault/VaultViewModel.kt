package com.safenest.child.vault

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.child.core.data.local.entity.MediaUploadQueueEntity
import com.safenest.child.core.data.local.entity.MonitoringRecordEntity
import com.safenest.child.vault.data.VaultRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class VaultState {
    object Locked : VaultState()
    object Unlocked : VaultState()
    data class WrongPin(val attemptsLeft: Int) : VaultState()
    data class Lockout(val timeRemainingSeconds: Int) : VaultState()
}

@HiltViewModel
class VaultViewModel @Inject constructor(
    private val vaultRepository: VaultRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<VaultState>(VaultState.Locked)
    val uiState: StateFlow<VaultState> = _uiState.asStateFlow()

    private var wrongAttempts = 0
    private var lockoutEndTime = 0L

    val mediaRecords = MutableStateFlow<List<MonitoringRecordEntity>>(emptyList()).asStateFlow()
    val audioRecords = MutableStateFlow<List<MonitoringRecordEntity>>(emptyList()).asStateFlow()
    val screenshotRecords = MutableStateFlow<List<MonitoringRecordEntity>>(emptyList()).asStateFlow()
    val mediaUploadQueue = MutableStateFlow<List<MediaUploadQueueEntity>>(emptyList()).asStateFlow()
    val totalStorageBytes = MutableStateFlow<Long>(0L).asStateFlow()

    fun unlockAttempt(pin: String) {
        if (_uiState.value is VaultState.Lockout) return

        viewModelScope.launch {
            val isCorrect = vaultRepository.verifyPin(pin)
            if (isCorrect) {
                wrongAttempts = 0
                _uiState.value = VaultState.Unlocked
            } else {
                wrongAttempts++
                if (wrongAttempts >= 3) {
                    lockoutEndTime = System.currentTimeMillis() + 60000 // 60s lockout
                    _uiState.value = VaultState.Lockout(60)
                } else {
                    _uiState.value = VaultState.WrongPin(3 - wrongAttempts)
                }
            }
        }
    }

    fun lockVault() {
        _uiState.value = VaultState.Locked
    }
}

