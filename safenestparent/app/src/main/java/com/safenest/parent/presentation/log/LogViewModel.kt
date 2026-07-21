package com.safenest.parent.presentation.log

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.remote.LogRepository
import com.safenest.parent.data.remote.MasterLogEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LogViewModel @Inject constructor(
  private val logRepository: LogRepository,
  private val dataStore: ParentDataStore
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  private val _allLogs = MutableStateFlow<List<MasterLogEntry>>(emptyList())
  val allLogs = _allLogs.asStateFlow()

  private val _selectedCategory = MutableStateFlow("all")
  val selectedCategory = _selectedCategory.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery = _searchQuery.asStateFlow()

  private val _isLoading = MutableStateFlow(true)
  val isLoading = _isLoading.asStateFlow()

  private val _selectedDate = MutableStateFlow(System.currentTimeMillis())
  val selectedDate = _selectedDate.asStateFlow()

  val filteredLogs: StateFlow<List<MasterLogEntry>> = combine(
    _allLogs, _selectedCategory, _searchQuery
  ) { logs, category, query ->
    logs.filter { entry ->
      val matchesCategory = category == "all" || entry.category == category
      val matchesQuery = query.isEmpty() ||
        entry.title.contains(query, ignoreCase = true) ||
        entry.description.contains(query, ignoreCase = true) ||
        entry.sourceApp.contains(query, ignoreCase = true)
      matchesCategory && matchesQuery
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val logStats: StateFlow<Map<String, Int>> = _allLogs.map { logs ->
    logs.groupBy { it.category }.mapValues { it.value.size }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

  val criticalCount: StateFlow<Int> = _allLogs.map { logs ->
    logs.count { it.severity == "critical" }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  init {
    viewModelScope.launch {
      _childId.value = dataStore.getActiveChildId()
      loadLogsForDate(System.currentTimeMillis())
    }
  }

  fun selectDate(timestamp: Long) {
    _selectedDate.value = timestamp
    loadLogsForDate(timestamp)
  }

  private fun loadLogsForDate(timestamp: Long) {
    viewModelScope.launch {
      _isLoading.value = true
      try {
        val startOfDay = com.safenest.parent.data.models.getStartOfDay(timestamp)
        val endOfDay = startOfDay + 86400000L
        val logs = logRepository.getLogsForDate(childId, startOfDay, endOfDay)
        _allLogs.value = logs
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      } finally {
        _isLoading.value = false
      }
    }
  }

  fun selectCategory(category: String) {
    _selectedCategory.value = category
  }

  fun updateSearch(query: String) {
    _searchQuery.value = query
  }

  fun getLogsByCategory(category: String): List<MasterLogEntry> {
    return _allLogs.value.filter {
      category == "all" || it.category == category
    }
  }
}
