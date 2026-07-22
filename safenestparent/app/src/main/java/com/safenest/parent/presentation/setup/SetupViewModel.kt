package com.safenest.parent.presentation.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.FieldValue
import com.safenest.parent.constants.FirebaseConstants
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.remote.FirebaseManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class SetupViewModel @Inject constructor(
  private val firebase: FirebaseManager,
  private val dataStore: ParentDataStore
) : ViewModel() {

  private val _setupState = MutableStateFlow<SetupState>(SetupState.EnterChildDetails)
  val setupState = _setupState.asStateFlow()

  private val _pairingCode = MutableStateFlow("")
  val pairingCode = _pairingCode.asStateFlow()

  init {
    viewModelScope.launch {
      val savedCode = dataStore.getPairingCode()
      if (savedCode.isNotEmpty()) {
        _pairingCode.value = savedCode
        _setupState.value = SetupState.ShowPairingCode(savedCode, "Child")
        listenForCodeConsumption(savedCode)
        try {
          val doc = firebase.firestore.collection(FirebaseConstants.Collections.PAIRING_CODES).document(savedCode).get().await()
          if (doc.exists()) {
            val childName = doc.getString("childName") ?: "Child"
            val consumed = doc.getBoolean("consumed") ?: false
            if (consumed) {
              val childId = doc.getString("childId")
              if (!childId.isNullOrEmpty()) {
                dataStore.saveActiveChildId(childId)
                _setupState.value = SetupState.PairingSuccess
                return@launch
              }
            }
            _setupState.value = SetupState.ShowPairingCode(savedCode, childName)
          }
        } catch (e: Exception) {
          FirebaseCrashlytics.getInstance().recordException(e)
        }
      }
    }
  }

  fun createChildProfile(name: String, age: Int, avatar: String) {
    viewModelScope.launch {
      try {
        val parentId = firebase.auth.currentUser?.uid!!

        // Generate 8-digit pairing code
        val code = (10000000..99999999).random().toString()

        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US).apply {
          timeZone = java.util.TimeZone.getTimeZone("UTC")
        }
        val now = java.util.Date()
        val expiresAt = java.util.Date(now.time + 10 * 60 * 1000)

        // Write pairing code configuration to global pairingCodes collection
        firebase.firestore.collection(FirebaseConstants.Collections.PAIRING_CODES).document(code).set(mapOf(
          "parentId" to parentId,
          "childName" to name,
          "childAge" to age,
          "childAvatar" to avatar,
          "consumed" to false,
          "createdAt" to sdf.format(now),
          "expiresAt" to sdf.format(expiresAt)
        )).await()

        _pairingCode.value = code
        dataStore.savePairingCode(code)
        _setupState.value = SetupState.ShowPairingCode(code, name)

        // Listen for child consumption of the code
        listenForCodeConsumption(code)
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
        _setupState.value = SetupState.Error(e.message ?: "Setup failed")
      }
    }
  }

  private fun listenForCodeConsumption(code: String) {
    viewModelScope.launch {
      try {
        val snapshot = firebase.firestore.collection(FirebaseConstants.Collections.PAIRING_CODES).document(code).get().await()
        val consumed = snapshot.getBoolean("consumed") ?: false
        if (consumed) {
          val childId = snapshot.getString("childId")
          if (!childId.isNullOrEmpty()) {
            dataStore.saveActiveChildId(childId)
            _setupState.value = SetupState.PairingSuccess
          }
        }
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }
}

sealed class SetupState {
  object EnterChildDetails : SetupState()
  data class ShowPairingCode(val code: String, val childName: String) : SetupState()
  object PairingSuccess : SetupState()
  data class Error(val message: String) : SetupState()
}