package com.safenest.parent.presentation.device

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.ChildStatus
import com.safenest.parent.data.remote.FirestoreDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeviceViewModel @Inject constructor(
  private val firestoreDataSource: FirestoreDataSource,
  private val dataStore: ParentDataStore
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  private val _liveStatus = MutableStateFlow(ChildStatus())
  val liveStatus: StateFlow<ChildStatus> = _liveStatus.asStateFlow()

  init {
    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      _childId.value = id
      firestoreDataSource.observeLiveStatus(id).collect { _liveStatus.value = it }
    }
  }
}