package com.safenest.parent.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.ChatMessage
import com.safenest.parent.data.models.SosEvent
import com.safenest.parent.data.remote.FirestoreDataSource
import com.safenest.parent.data.remote.FcmDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
  private val firestoreDataSource: FirestoreDataSource,
  private val fcmDataSource: FcmDataSource,
  private val dataStore: ParentDataStore
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
  val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

  private val _sosEvents = MutableStateFlow<List<SosEvent>>(emptyList())
  val sosEvents: StateFlow<List<SosEvent>> = _sosEvents.asStateFlow()

  init {
    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      _childId.value = id
      firestoreDataSource.observeChat(id).collect { _chatMessages.value = it }
    }
    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      firestoreDataSource.observeSosEvents(id).collect { _sosEvents.value = it }
    }
  }

  fun sendMessage(text: String) {
    if (text.isBlank()) return
    viewModelScope.launch {
      try {
        firestoreDataSource.sendChatMessage(childId, text)
        val childToken = firestoreDataSource.getChildFcmToken(childId)
        if (childToken != null) {
          fcmDataSource.sendChatNotificationToChild(childToken, text)
        }
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }

  fun resolveSos(sosId: String) {
    viewModelScope.launch {
      try {
        firestoreDataSource.resolveSos(childId, sosId)
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }
}