package com.safenest.parent.presentation.controls

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.FirebaseFirestore
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.remote.FcmDataSource
import com.safenest.parent.data.remote.FirestoreDataSource
import com.safenest.parent.data.remote.FirebaseManager
import com.safenest.parent.data.models.*
import com.safenest.parent.constants.FirebaseConstants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

import kotlinx.coroutines.flow.first

@HiltViewModel
class ControlsViewModel @Inject constructor(
  private val firestoreDataSource: FirestoreDataSource,
  private val fcmDataSource: FcmDataSource,
  private val dataStore: ParentDataStore,
  private val firebase: FirebaseManager
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  private val _liveStatus = MutableStateFlow(ChildStatus())
  val liveStatus = _liveStatus.asStateFlow()

  private val _commandStatus = MutableStateFlow<CommandStatus>(CommandStatus.Idle)
  val commandStatus = _commandStatus.asStateFlow()

  private val _commandStatuses = MutableStateFlow<Map<String, CommandStatus>>(emptyMap())
  val commandStatuses = _commandStatuses.asStateFlow()

  private val _capturedMediaUrl = MutableStateFlow<String?>(null)
  val capturedMediaUrl = _capturedMediaUrl.asStateFlow()

  // StateFlows for subscreen data
  private val _screenshots = MutableStateFlow<List<MediaCapture>>(emptyList())
  val screenshots = _screenshots.asStateFlow()

  private val _cameraPhotos = MutableStateFlow<List<MediaCapture>>(emptyList())
  val cameraPhotos = _cameraPhotos.asStateFlow()

  private val _ambientRecords = MutableStateFlow<List<MediaCapture>>(emptyList())
  val ambientRecords = _ambientRecords.asStateFlow()

  private val _typeHistories = MutableStateFlow<Map<String, List<Command>>>(emptyMap())
  val typeHistories = _typeHistories.asStateFlow()

  private val _isDataLoading = MutableStateFlow(false)
  val isDataLoading = _isDataLoading.asStateFlow()

  init {
    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      _childId.value = id
      firestoreDataSource.observeLiveStatus(id).collect { _liveStatus.value = it }
    }
  }

  fun loadSubscreenData(type: String) {
    viewModelScope.launch {
      _isDataLoading.value = true
      try {
        val history = firestoreDataSource.getCommandHistory(childId, type = type, limit = 20)
        _typeHistories.value = _typeHistories.value + (type to history)

        when (type) {
          "screenshot" -> {
            val (list, _) = firestoreDataSource.getMediaCaptures(childId, type = FirebaseConstants.MediaTypes.SCREENSHOT, limit = 30)
            _screenshots.value = list
          }
          "cameraSnapshot" -> {
            val (list, _) = firestoreDataSource.getMediaCaptures(childId, type = FirebaseConstants.MediaTypes.CAMERA, limit = 30)
            _cameraPhotos.value = list
          }
          "ambientRecord" -> {
            val (list, _) = firestoreDataSource.getMediaCaptures(childId, type = FirebaseConstants.MediaTypes.AMBIENT, limit = 30)
            _ambientRecords.value = list
          }
        }
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      } finally {
        _isDataLoading.value = false
      }
    }
  }

  // Get child FCM token
  private suspend fun getChildFcmToken(): String? {
    return try {
      val doc = firebase.childRef(childId).get().await()
      doc.getString("fcmToken")
    } catch (e: Exception) {
      null
    }
  }

  fun sendCommand(type: String, params: Map<String, Any> = emptyMap()) {
    viewModelScope.launch {
      _commandStatuses.value = _commandStatuses.value + (type to CommandStatus.Sending)
      _commandStatus.value = CommandStatus.Sending
      try {
        // 1. Write command to Firestore
        val commandId = firestoreDataSource.sendCommand(childId, type, params)

        // 2. Send FCM to wake child
        val fcmToken = getChildFcmToken()
        if (fcmToken != null) {
          fcmDataSource.sendCommandToChild(fcmToken, commandId, type, params)
        }

        _commandStatuses.value = _commandStatuses.value + (type to CommandStatus.Sent(commandId))
        _commandStatus.value = CommandStatus.Sent(commandId)

        // 3. Listen for result with 30s timeout
        val finalCommand = kotlinx.coroutines.withTimeoutOrNull(30_000L) {
          firestoreDataSource.observeCommandResult(childId, commandId)
            .first { it.status == "done" || it.status == "failed" }
        }

        if (finalCommand != null) {
          if (finalCommand.status == "done") {
            val doneStatus = CommandStatus.Done(finalCommand.result)
            _commandStatuses.value = _commandStatuses.value + (type to doneStatus)
            _commandStatus.value = doneStatus
            val url = finalCommand.result["storageUrl"] as? String
              ?: finalCommand.result["cloudinaryUrl"] as? String
            url?.let { _capturedMediaUrl.value = it }
            loadSubscreenData(type)
          } else {
            val failedStatus = CommandStatus.Failed(
              finalCommand.result["error"] as? String ?: "Command failed"
            )
            _commandStatuses.value = _commandStatuses.value + (type to failedStatus)
            _commandStatus.value = failedStatus
            loadSubscreenData(type)
          }
        } else {
          val timeoutStatus = CommandStatus.Failed("No response from device after 30 seconds")
          _commandStatuses.value = _commandStatuses.value + (type to timeoutStatus)
          _commandStatus.value = timeoutStatus
        }
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
        val failedStatus = CommandStatus.Failed(e.message ?: "Failed to send command")
        _commandStatuses.value = _commandStatuses.value + (type to failedStatus)
        _commandStatus.value = failedStatus
      }
    }
  }

  fun takeScreenshot() = sendCommand("screenshot")
  fun captureCamera(useFront: Boolean) = sendCommand("cameraSnapshot",
    mapOf("camera" to if (useFront) "front" else "back"))
  fun recordAmbient(durationSec: Int) = sendCommand("ambientRecord",
    mapOf("durationSeconds" to durationSec))
  fun lockDevice() = sendCommand("lockDevice")
  fun blockAllApps(block: Boolean) = sendCommand("setAppBlock",
    mapOf("blocked" to block))
  fun blockInternet(block: Boolean) = sendCommand("blockInternet",
    mapOf("block" to block))
  fun sendAlertToChild(message: String) = sendCommand("sendAlert",
    mapOf("message" to message, "style" to "notification"))
  fun forceSync() = sendCommand("forceSync")
  fun updateChildRules() = sendCommand("updateRules")
  fun playSound() = sendCommand("playSound")
  fun requestLocation() = sendCommand("requestLocation")

  fun scheduledCamera(intervalSec: Int, totalCaptures: Int, useFront: Boolean) = sendCommand("scheduledCamera",
    mapOf("intervalSeconds" to intervalSec, "totalCaptures" to totalCaptures, "camera" to if (useFront) "front" else "back"))
  fun scheduledVideo(durationSec: Int, captureFront: Boolean, captureBack: Boolean) = sendCommand("scheduledVideo",
    mapOf("durationSeconds" to durationSec, "captureFront" to captureFront, "captureBack" to captureBack))
  fun scheduledAmbient(intervalSec: Int, totalRecordings: Int, recordingDuration: Int) = sendCommand("scheduledAmbient",
    mapOf("intervalSeconds" to intervalSec, "totalRecordings" to totalRecordings, "recordingDuration" to recordingDuration))
  fun startLiveStream(streamType: String, durationSec: Int, captureFront: Boolean = true) = sendCommand("liveActivity",
    mapOf("action" to "start", "streamType" to streamType, "durationSeconds" to durationSec, "captureFront" to captureFront))
  fun stopLiveStream() = sendCommand("liveActivity",
    mapOf("action" to "stop", "streamType" to "camera"))
  fun takeLiveSnapshot(streamType: String) = sendCommand("liveActivity",
    mapOf("action" to "snapshot", "streamType" to streamType))

  fun resetStatus() { _commandStatus.value = CommandStatus.Idle }
}

sealed class CommandStatus {
  object Idle : CommandStatus()
  object Sending : CommandStatus()
  data class Sent(val commandId: String) : CommandStatus()
  data class Done(val result: Map<String, Any>) : CommandStatus()
  data class Failed(val error: String) : CommandStatus()
}