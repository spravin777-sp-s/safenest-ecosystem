package com.safenest.parent.presentation.web

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.WebHistory
import com.safenest.parent.data.remote.FirestoreDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WebHistoryViewModel @Inject constructor(
  private val firestoreDataSource: FirestoreDataSource,
  private val dataStore: ParentDataStore
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  private val _webHistory = MutableStateFlow<List<WebHistory>>(emptyList())
  val webHistory = _webHistory.asStateFlow()

  private val _isLoading = MutableStateFlow(false)
  val isLoading = _isLoading.asStateFlow()

  init {
    viewModelScope.launch {
      _childId.value = dataStore.getActiveChildId()
      loadWebHistory()
    }
  }

  private fun loadWebHistory() {
    viewModelScope.launch {
      _isLoading.value = true
      try {
        val (history, _) = firestoreDataSource.getWebHistory(childId, limit = 200)
        _webHistory.value = history
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      } finally {
        _isLoading.value = false
      }
    }
  }
}
