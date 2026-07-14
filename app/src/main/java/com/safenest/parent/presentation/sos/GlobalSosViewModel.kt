package com.safenest.parent.presentation.sos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.SosEvent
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
class GlobalSosViewModel @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource,
    private val dataStore: ParentDataStore
) : ViewModel() {

    private val _childId = MutableStateFlow("")
    private val childId: String get() = _childId.value

    private val _activeSosEvents = MutableStateFlow<List<SosEvent>>(emptyList())
    val activeSosEvents: StateFlow<List<SosEvent>> = _activeSosEvents.asStateFlow()

    init {
        viewModelScope.launch {
            val id = dataStore.getActiveChildId()
            _childId.value = id
            if (id.isNotEmpty()) {
                firestoreDataSource.observeSosEvents(id).collect { _activeSosEvents.value = it }
            }
        }
    }

    fun resolveSos(sosId: String) {
        viewModelScope.launch {
            firestoreDataSource.resolveSos(childId, sosId)
        }
    }
}
