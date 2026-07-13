package com.safenest.parent.presentation.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.DailyReport
import com.safenest.parent.data.remote.FirestoreDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ReportsViewModel @Inject constructor(
  private val firestoreDataSource: FirestoreDataSource,
  private val dataStore: ParentDataStore
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  private val _report = MutableStateFlow<DailyReport?>(null)
  val report = _report.asStateFlow()

  private val _selectedDate = MutableStateFlow(System.currentTimeMillis() - 86400000L) // Default to yesterday
  val selectedDate = _selectedDate.asStateFlow()

  private val _isLoading = MutableStateFlow(false)
  val isLoading = _isLoading.asStateFlow()

  init {
    viewModelScope.launch {
      _childId.value = dataStore.getActiveChildId()
      loadReport(_selectedDate.value)
    }
  }

  fun selectDate(timestamp: Long) {
    _selectedDate.value = timestamp
    loadReport(timestamp)
  }

  private fun loadReport(timestamp: Long) {
    viewModelScope.launch {
      _isLoading.value = true
      try {
        val dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(timestamp))
        val dailyReport = firestoreDataSource.getDailyReport(childId, dateString)
        _report.value = dailyReport
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
        _report.value = null
      } finally {
        _isLoading.value = false
      }
    }
  }
}