package com.safenest.parent.presentation.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.Alert
import com.safenest.parent.data.remote.SupabaseDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.safenest.parent.data.sync.ParentSyncQueue
import com.safenest.parent.presentation.common.UiState

@HiltViewModel
class AlertsViewModel @Inject constructor(
  private val firestoreDataSource: SupabaseDataSource,
  private val dataStore: ParentDataStore,
  private val syncQueue: ParentSyncQueue
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  // All active alerts (realtime)
  private val _alerts = MutableStateFlow<List<Alert>>(emptyList())
  private val _isLoading = MutableStateFlow(true)
  private val _errorMessage = MutableStateFlow<String?>(null)

  // Severity filter
  private val _severityFilter = MutableStateFlow<String?>(null)

  // Local state for optimistic dismiss
  private val _dismissedIds = MutableStateFlow<Set<String>>(emptySet())

  // Filtered alerts
  val filteredAlerts = combine(_alerts, _severityFilter, _dismissedIds) { alerts, filter, dismissedIds ->
    val active = alerts.filter { it.id !in dismissedIds }
    if (filter == null) active
    else active.filter { it.severity == filter }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Clean unidirectional UI State
  val uiState: StateFlow<UiState<List<Alert>>> = combine(filteredAlerts, _isLoading, _errorMessage) { list, loading, err ->
    when {
      err != null -> UiState.Error(err)
      loading && list.isEmpty() -> UiState.Loading
      list.isEmpty() -> UiState.Empty
      else -> UiState.Success(list)
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

  val criticalCount = _alerts.map { it.count { a -> a.severity == "critical" && !a.isRead } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
  val warningCount = _alerts.map { it.count { a -> a.severity == "warning" && !a.isRead } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  init {
    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      _childId.value = id
      firestoreDataSource.observeAlerts(id).collect { 
        _alerts.value = it
        _isLoading.value = false
      }
    }
  }

  fun setFilter(severity: String?) { _severityFilter.value = severity }

  fun dismissAlert(alertId: String) {
    _dismissedIds.value += alertId
    viewModelScope.launch {
      try {
        firestoreDataSource.dismissAlert(childId, alertId)
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
        syncQueue.enqueueMutation(childId, "DISMISS_ALERT", alertId)
      }
    }
  }

  fun markRead(alertId: String) {
    viewModelScope.launch {
      firestoreDataSource.markAlertRead(childId, alertId)
    }
  }

  fun blockContactFromAlert(contactId: String) {
    viewModelScope.launch {
      firestoreDataSource.blockContact(childId, contactId)
    }
  }

  fun approveAppFromAlert(packageName: String) {
    viewModelScope.launch {
      try {
        firestoreDataSource.approveApp(childId, packageName)
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }

  fun blockAppFromAlert(packageName: String) {
    viewModelScope.launch {
      try {
        firestoreDataSource.blockApp(childId, packageName)
        firestoreDataSource.sendCommand(
          childId = childId,
          type = "setAppBlock",
          params = mapOf("apps" to listOf(packageName), "blocked" to true)
        )
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }
}