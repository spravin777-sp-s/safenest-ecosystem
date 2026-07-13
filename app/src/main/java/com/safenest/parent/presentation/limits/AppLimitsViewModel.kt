package com.safenest.parent.presentation.limits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.InstalledApp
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
class AppLimitsViewModel @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource,
    private val dataStore: ParentDataStore,
    private val fcmDataSource: FcmDataSource,
    private val firebaseManager: FirebaseManager
) : ViewModel() {

    private val _childId = MutableStateFlow("")
    private val childId: String get() = _childId.value

    private val _rules = MutableStateFlow<ScreenTimeRules?>(null)
    val rules: StateFlow<ScreenTimeRules?> = _rules.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps = _installedApps.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            val id = dataStore.getActiveChildId()
            _childId.value = id
            firestoreDataSource.observeScreenTimeRules(id).collect { _rules.value = it }
        }
        viewModelScope.launch {
            _childId.value = dataStore.getActiveChildId()
            loadInstalledApps()
        }
    }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val apps = firestoreDataSource.getInstalledApps(childId)
                _installedApps.value = apps
            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
            } finally {
                _isLoading.value = false
            }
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

    fun setAppLimit(packageName: String, limitMinutes: Int) {
        viewModelScope.launch {
            try {
                val current = rules.value ?: ScreenTimeRules()
                val newLimits = current.appLimits.toMutableMap().apply {
                    if (limitMinutes <= 0) remove(packageName) else put(packageName, (limitMinutes * 60).toLong())
                }
                firestoreDataSource.updateScreenTimeRules(
                    childId,
                    current.copy(appLimits = newLimits)
                )
                triggerUpdateRules()
            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }
    }
}
