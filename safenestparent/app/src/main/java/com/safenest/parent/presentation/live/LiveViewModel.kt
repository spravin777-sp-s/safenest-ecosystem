package com.safenest.parent.presentation.live

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.parent.data.models.LiveStreamFrame
import com.safenest.parent.data.remote.SupabaseDataSource
import com.safenest.parent.services.LiveKitManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LiveViewModel @Inject constructor(
    private val firestoreDataSource: SupabaseDataSource,
    private val liveKitManager: LiveKitManager
) : ViewModel() {

    private val _streamFrame = MutableStateFlow(LiveStreamFrame())
    val streamFrame = _streamFrame.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private var currentCommandId: String? = null

    fun startObserving(commandId: String) {
        if (currentCommandId == commandId) return
        currentCommandId = commandId
        
        viewModelScope.launch {
            try {
                liveKitManager.connect(
                    channelId = commandId,
                    identity = "parent_viewer_${System.currentTimeMillis()}",
                    onConnected = { },
                    onDisconnected = { }
                )
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to connect to LiveKit stream"
            }
        }

        viewModelScope.launch {
            firestoreDataSource.observeLiveStream(commandId).collect { frame ->
                _streamFrame.value = frame
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        liveKitManager.disconnect()
    }
}
