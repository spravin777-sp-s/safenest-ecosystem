package com.safenest.parent.presentation.keywords

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.KeywordsConfig
import com.safenest.parent.data.remote.FirestoreDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class KeywordsViewModel @Inject constructor(
  private val firestoreDataSource: FirestoreDataSource,
  private val dataStore: ParentDataStore
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  private val _keywords = MutableStateFlow<List<Map<String, String>>>(emptyList())
  val keywords = _keywords.asStateFlow()

  private val _isLoading = MutableStateFlow(false)
  val isLoading = _isLoading.asStateFlow()

  private var currentConfig = KeywordsConfig()

  init {
    viewModelScope.launch {
      _childId.value = dataStore.getActiveChildId()
      loadKeywords()
    }
  }

  private fun loadKeywords() {
    viewModelScope.launch {
      _isLoading.value = true
      try {
        currentConfig = firestoreDataSource.getKeywordsConfig(childId)
        _keywords.value = currentConfig.customKeywords
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      } finally {
        _isLoading.value = false
      }
    }
  }

  fun addKeyword(word: String, category: String, severity: String) {
    viewModelScope.launch {
      try {
        val updatedKeywords = currentConfig.customKeywords + mapOf(
          "word" to word,
          "category" to category,
          "severity" to severity
        )
        val updatedConfig = currentConfig.copy(customKeywords = updatedKeywords)
        firestoreDataSource.updateKeywordsConfig(childId, updatedConfig)
        currentConfig = updatedConfig
        _keywords.value = updatedKeywords
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }

  fun removeKeyword(keyword: Map<String, String>) {
    viewModelScope.launch {
      try {
        val updatedKeywords = currentConfig.customKeywords.filter {
          it["word"] != keyword["word"] || it["category"] != keyword["category"]
        }
        val updatedConfig = currentConfig.copy(customKeywords = updatedKeywords)
        firestoreDataSource.updateKeywordsConfig(childId, updatedConfig)
        currentConfig = updatedConfig
        _keywords.value = updatedKeywords
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }
}
