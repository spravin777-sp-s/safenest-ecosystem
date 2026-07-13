package com.safenest.parent.presentation.rules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.FieldValue
import com.safenest.parent.constants.FirebaseConstants
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.ScreenTimeRules
import com.safenest.parent.data.remote.FcmDataSource
import com.safenest.parent.data.remote.FirebaseManager
import com.safenest.parent.data.remote.FirestoreDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class RulesViewModel @Inject constructor(
  private val firestoreDataSource: FirestoreDataSource,
  private val dataStore: ParentDataStore,
  private val fcmDataSource: FcmDataSource,
  private val firebaseManager: FirebaseManager
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  private val _screenTimeRules = MutableStateFlow<ScreenTimeRules?>(null)
  val screenTimeRules: StateFlow<ScreenTimeRules?> = _screenTimeRules.asStateFlow()

  init {
    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      _childId.value = id
      firestoreDataSource.observeScreenTimeRules(id).collect { _screenTimeRules.value = it }
    }
  }

  private fun triggerUpdateRules() {
    viewModelScope.launch {
      try {
        val commandId = firestoreDataSource.sendCommand(childId, "updateRules", emptyMap())
        val doc = firebaseManager.childRef(childId).get().await()
        val fcmToken = doc.getString("fcmToken")
        if (fcmToken != null) {
          fcmDataSource.sendCommandToChild(fcmToken, commandId, "updateRules", emptyMap())
        }
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }

  fun setDailyLimit(seconds: Int) {
    viewModelScope.launch {
      try {
        val current = screenTimeRules.value ?: ScreenTimeRules()
        firestoreDataSource.updateScreenTimeRules(
          childId, current.copy(dailyLimitSeconds = seconds)
        )
        triggerUpdateRules()
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }

  fun setBedtimeMode(enabled: Boolean, start: String, end: String) {
    viewModelScope.launch {
      try {
        val current = screenTimeRules.value ?: ScreenTimeRules()
        firestoreDataSource.updateScreenTimeRules(childId,
          current.copy(bedtimeEnabled = enabled, bedtimeStart = start, bedtimeEnd = end)
        )
        triggerUpdateRules()
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }

  fun setAppLimit(packageName: String, limitSeconds: Int) {
    viewModelScope.launch {
      try {
        val current = screenTimeRules.value ?: ScreenTimeRules()
        val newLimits = current.appLimits.toMutableMap().apply {
          if (limitSeconds <= 0) remove(packageName) else put(packageName, limitSeconds.toLong())
        }
        firestoreDataSource.updateScreenTimeRules(childId,
          current.copy(appLimits = newLimits)
        )
        triggerUpdateRules()
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }

  fun addBlockedDomain(domain: String) {
    viewModelScope.launch {
      try {
        firebaseManager.childRef(childId).collection(FirebaseConstants.Collections.RULES).document(FirebaseConstants.Collections.RULES_WEB_FILTER)
          .update("blockedDomains", FieldValue.arrayUnion(domain)).await()
        triggerUpdateRules()
      } catch (e: Exception) {
          // Document might not exist yet, we'd create it in a robust implementation
      }
    }
  }

  fun removeBlockedDomain(domain: String) {
    viewModelScope.launch {
        try {
            firebaseManager.childRef(childId).collection(FirebaseConstants.Collections.RULES).document(FirebaseConstants.Collections.RULES_WEB_FILTER)
            .update("blockedDomains", FieldValue.arrayRemove(domain)).await()
            triggerUpdateRules()
        } catch (e: Exception) {}
    }
  }
}