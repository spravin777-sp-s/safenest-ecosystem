package com.safenest.parent.presentation.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.AppSession
import com.safenest.parent.data.models.WebHistory
import com.safenest.parent.data.models.SearchEntry
import com.safenest.parent.data.models.ScreenTimeRules
import com.safenest.parent.data.models.UsageDaily
import com.safenest.parent.data.models.WebFilterRules
import com.safenest.parent.data.models.getStartOfDay
import com.safenest.parent.data.remote.SupabaseDataSource
import com.safenest.parent.presentation.models.HourlyUsage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ActivityViewModel @Inject constructor(
  private val firestoreDataSource: SupabaseDataSource,
  private val dataStore: ParentDataStore
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  // Date range for filtering
  private val _selectedDate = MutableStateFlow(System.currentTimeMillis())
  val selectedDate = _selectedDate.asStateFlow()

  // Hourly usage data for chart
  private val _hourlyData = MutableStateFlow<List<HourlyUsage>>(emptyList())
  val hourlyData = _hourlyData.asStateFlow()

  // Weekly heatmap data
  private val _weeklyHeatmapData = MutableStateFlow<Array<IntArray>>(Array(7) { IntArray(24) { 0 } })
  val weeklyHeatmapData = _weeklyHeatmapData.asStateFlow()

  // App list sorted by usage
  private val _appUsageList = MutableStateFlow<List<UsageDaily>>(emptyList())
  val appUsageList = _appUsageList.asStateFlow()

  // Total screen time
  private val _totalScreenSeconds = MutableStateFlow(0)
  val totalScreenSeconds = _totalScreenSeconds.asStateFlow()

  // Web History
  private val _websites = MutableStateFlow<List<WebHistory>>(emptyList())
  val websites = _websites.asStateFlow()

  // Searches
  private val _searches = MutableStateFlow<List<SearchEntry>>(emptyList())
  val searches = _searches.asStateFlow()

  // Loading state
  private val _isLoading = MutableStateFlow(false)
  val isLoading = _isLoading.asStateFlow()

  // Error state
  private val _error = MutableStateFlow<String?>(null)
  val error = _error.asStateFlow()

  // Screen Time Rules
  private val _screenTimeRules = MutableStateFlow(ScreenTimeRules())
  val screenTimeRules = _screenTimeRules.asStateFlow()

  // Web Filter Rules
  private val _webFilterRules = MutableStateFlow(WebFilterRules())
  val webFilterRules = _webFilterRules.asStateFlow()

  init {
    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      _childId.value = id
      
      launch {
        firestoreDataSource.observeScreenTimeRules(id).collect { rules ->
          if (rules != null) _screenTimeRules.value = rules
        }
      }

      launch {
        firestoreDataSource.observeWebFilterRules(id).collect { rules ->
          if (rules != null) _webFilterRules.value = rules
        }
      }
      
      loadDataForDate(System.currentTimeMillis())
    }
  }

  fun selectDate(timestamp: Long) {
    _selectedDate.value = timestamp
    loadDataForDate(timestamp)
  }

  private fun loadDataForDate(timestamp: Long) {
    viewModelScope.launch {
      _isLoading.value = true
      _error.value = null
      try {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
          .format(Date(timestamp))
        val startOfDay = getStartOfDay(timestamp)
        val endOfDay = startOfDay + 86400000L
        val sevenDaysAgo = startOfDay - (6 * 86400000L)

        // Get sessions for the past 7 days to build heatmap
        val weeklySessions = firestoreDataSource.getAppSessionsForDate(childId, sevenDaysAgo, endOfDay)
        _weeklyHeatmapData.value = buildHeatmapData(weeklySessions)

        // Filter today's sessions for hourly chart
        val dailySessions = weeklySessions.filter { it.startTime in startOfDay until endOfDay }

        // Group by hour for chart
        val hourlyMap = (0..23).associate { hour -> hour to 0L }.toMutableMap()
        dailySessions.forEach { session ->
          val cal = Calendar.getInstance().apply { timeInMillis = session.startTime }
          val hour = cal.get(Calendar.HOUR_OF_DAY)
          hourlyMap[hour] = (hourlyMap[hour] ?: 0L) + session.durationSeconds
        }

        _hourlyData.value = hourlyMap.map { (hour, seconds) ->
          HourlyUsage(
            hour = hour,
            totalSeconds = seconds.toInt(),
            dominantApp = dailySessions.filter {
              Calendar.getInstance().apply { timeInMillis = it.startTime }
                .get(Calendar.HOUR_OF_DAY) == hour
            }.maxByOrNull { it.durationSeconds }?.packageName ?: ""
          )
        }.sortedBy { it.hour }

        // Get daily aggregates
        val dailyUsage = firestoreDataSource.getDailyUsage(childId, date)
        _appUsageList.value = dailyUsage.values.sortedByDescending { it.totalSeconds }
        _totalScreenSeconds.value = dailyUsage.values.sumOf { it.totalSeconds }

        // Get Web History for the day
        val (webData, _) = firestoreDataSource.getWebHistory(
            childId = childId,
            limit = 100
        )
        _websites.value = webData.filter { it.timestamp in startOfDay..endOfDay }

        // Get Searches for the day
        val searchData = firestoreDataSource.getSearchHistory(
            childId = childId,
            limit = 100
        )
        _searches.value = searchData.filter { it.timestamp in startOfDay..endOfDay }

      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
        _error.value = "Failed to load activity data. Pull to refresh."
      } finally {
        _isLoading.value = false
      }
    }
  }

  // App detail: all sessions for one app
  fun getAppSessions(packageName: String): Flow<List<AppSession>> = flow {
    val endDate = System.currentTimeMillis()
    val startDate = endDate - 30L * 24 * 60 * 60 * 1000 // 30 days
    val sessions = firestoreDataSource.getAppSessionsForPackage(
      childId, packageName, startDate, endDate, 200
    )
    emit(sessions)
  }.flowOn(Dispatchers.IO)

  // Build 7x24 heatmap data
  fun buildHeatmapData(sessions: List<AppSession>): Array<IntArray> {
    val heatmap = Array(7) { IntArray(24) { 0 } }
    sessions.forEach { session ->
      val cal = Calendar.getInstance().apply { timeInMillis = session.startTime }
      val day = cal.get(Calendar.DAY_OF_WEEK) - 1  // 0=Sun...6=Sat
      val hour = cal.get(Calendar.HOUR_OF_DAY)
      heatmap[day][hour] += session.durationSeconds
    }
    return heatmap
  }

  fun setAppLimit(packageName: String, limitSeconds: Long) {
      val currentRules = _screenTimeRules.value
      val updatedLimits = currentRules.appLimits.toMutableMap()
      if (limitSeconds < 0) {
          updatedLimits.remove(packageName)
      } else {
          updatedLimits[packageName] = limitSeconds
      }
      
      val newRules = currentRules.copy(appLimits = updatedLimits)
      viewModelScope.launch {
          try {
              firestoreDataSource.updateScreenTimeRules(childId, newRules)
          } catch (e: Exception) {
              FirebaseCrashlytics.getInstance().recordException(e)
          }
      }
  }

  fun updateWebFilterRules(rules: WebFilterRules) {
      viewModelScope.launch {
          try {
              firestoreDataSource.updateWebFilterRules(childId, rules)
              // Update local state optimistic
              _webFilterRules.value = rules
          } catch (e: Exception) {
              FirebaseCrashlytics.getInstance().recordException(e)
          }
      }
  }

  fun updateScreenTimeRules(rules: ScreenTimeRules) {
      viewModelScope.launch {
          try {
              firestoreDataSource.updateScreenTimeRules(childId, rules)
              _screenTimeRules.value = rules
          } catch (e: Exception) {
              FirebaseCrashlytics.getInstance().recordException(e)
          }
      }
  }
}