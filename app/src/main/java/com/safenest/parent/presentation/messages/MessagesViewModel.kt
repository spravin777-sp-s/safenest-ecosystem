package com.safenest.parent.presentation.messages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.Call
import com.safenest.parent.data.models.Message
import com.safenest.parent.data.remote.FirestoreDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MessagesViewModel @Inject constructor(
  private val firestoreDataSource: FirestoreDataSource,
  private val dataStore: ParentDataStore
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  private val _recentMessages = MutableStateFlow<List<Message>>(emptyList())
  val recentMessages = _recentMessages.asStateFlow()

  private val _calls = MutableStateFlow<List<Call>>(emptyList())
  val calls = _calls.asStateFlow()

  private val _isLoading = MutableStateFlow(false)
  val isLoading = _isLoading.asStateFlow()

  init {
    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      _childId.value = id
      firestoreDataSource.observeRecentMessages(id).collect { _recentMessages.value = it }
    }
    viewModelScope.launch {
      _childId.value = dataStore.getActiveChildId()
      loadRecentCalls()
    }
  }

  fun loadRecentCalls() {
    viewModelScope.launch {
      _isLoading.value = true
      try {
        val (newCalls, _) = firestoreDataSource.getCalls(childId, limit = 50)
        _calls.value = newCalls
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      } finally {
        _isLoading.value = false
      }
    }
  }
}