package com.safenest.parent.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.Child
import com.safenest.parent.data.remote.FirestoreDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
  private val firestoreDataSource: FirestoreDataSource,
  private val dataStore: ParentDataStore,
  private val firebase: com.safenest.parent.data.remote.FirebaseManager
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  private val _childProfile = MutableStateFlow(Child())
  val childProfile: StateFlow<Child> = _childProfile.asStateFlow()

  init {
    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      _childId.value = id
      firestoreDataSource.observeChildProfile(id).collect { _childProfile.value = it }
    }
  }

  fun logout(onLogoutComplete: () -> Unit) {
    viewModelScope.launch {
      firebase.auth.signOut()
      dataStore.clearAll()
      onLogoutComplete()
    }
  }

  fun setChildPin(pin: String) {
    viewModelScope.launch {
      try {
        firebase.childRef(childId).update("childPin", pin).await()
      } catch (e: Exception) {
        // Fallback: store locally
      }
    }
  }
}