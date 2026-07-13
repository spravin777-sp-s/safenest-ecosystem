package com.safenest.parent.presentation.live

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.parent.data.models.LiveStreamFrame
import com.safenest.parent.data.remote.FirestoreDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LiveViewModel @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource
) : ViewModel() {

    private val _streamFrame = MutableStateFlow(LiveStreamFrame())
    val streamFrame = _streamFrame.asStateFlow()

    private var currentCommandId: String? = null

    fun startObserving(commandId: String) {
        if (currentCommandId == commandId) return
        currentCommandId = commandId
        viewModelScope.launch {
            firestoreDataSource.observeLiveStream(commandId).collect { frame ->
                _streamFrame.value = frame
            }
        }
    }
}
