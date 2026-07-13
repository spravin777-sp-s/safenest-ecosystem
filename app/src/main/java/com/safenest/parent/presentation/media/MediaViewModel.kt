package com.safenest.parent.presentation.media

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.MediaCapture
import com.safenest.parent.data.remote.FirestoreDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MediaViewModel @Inject constructor(
  private val firestoreDataSource: FirestoreDataSource,
  private val dataStore: ParentDataStore
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  private val _mediaCaptures = MutableStateFlow<List<MediaCapture>>(emptyList())
  val mediaCaptures = _mediaCaptures.asStateFlow()

  private val _isLoading = MutableStateFlow(false)
  val isLoading = _isLoading.asStateFlow()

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
}