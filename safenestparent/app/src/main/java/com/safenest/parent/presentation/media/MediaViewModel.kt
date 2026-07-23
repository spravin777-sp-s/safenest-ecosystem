package com.safenest.parent.presentation.media

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.MediaCapture
import com.safenest.parent.data.remote.SupabaseDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.delay
import com.safenest.parent.data.remote.SupabaseManager
import io.github.jan.supabase.functions.functions
import io.ktor.client.request.setBody
import io.ktor.client.call.body
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.Serializable

@Serializable
data class FcmPlaybackRequest(val action: String, val mediaId: String)

@HiltViewModel
class MediaViewModel @Inject constructor(
  private val firestoreDataSource: SupabaseDataSource,
  private val dataStore: ParentDataStore,
  private val supabaseManager: SupabaseManager
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  private val _mediaCaptures = MutableStateFlow<List<MediaCapture>>(emptyList())
  val mediaCaptures = _mediaCaptures.asStateFlow()

  private val _isLoading = MutableStateFlow(false)
  val isLoading = _isLoading.asStateFlow()

  private val _liveKitToken = MutableStateFlow<String?>(null)
  val liveKitToken = _liveKitToken.asStateFlow()

  private val _liveKitUrl = MutableStateFlow<String?>(null)
  val liveKitUrl = _liveKitUrl.asStateFlow()

  init {
    viewModelScope.launch {
      _childId.value = dataStore.getActiveChildId()
      loadMedia()
    }
  }

  fun loadMedia() {
    viewModelScope.launch {
      _isLoading.value = true
      try {
        val (newMedia, _) = firestoreDataSource.getMediaCaptures(childId, limit = 50)
        _mediaCaptures.value = newMedia
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      } finally {
        _isLoading.value = false
      }
    }
  }

  fun requestFootage(media: MediaCapture) {
    viewModelScope.launch {
      try {
        val response = supabaseManager.primaryClient.functions.invoke("send-fcm") {
            setBody(FcmPlaybackRequest(action = "request_playback", mediaId = media.id))
        }
        val token = response.body<JsonObject>()["token"]?.jsonPrimitive?.content
        if (token != null) {
            _liveKitToken.value = token
            _liveKitUrl.value = "wss://safenest-y8gf7mhd.livekit.cloud"
            
            // Auto-close after 5 minutes
            launch {
                delay(5 * 60 * 1000L)
                closeFootage()
            }
        }
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }

  fun closeFootage() {
      _liveKitToken.value = null
      _liveKitUrl.value = null
  }
}