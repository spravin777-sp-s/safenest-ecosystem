package com.safenest.parent.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.Child
import com.safenest.parent.data.models.ChildStatus
import com.safenest.parent.data.models.LocationPoint
import com.safenest.parent.data.models.AppSession
import com.safenest.parent.data.models.ScreenTimeRules
import com.safenest.parent.data.models.getStartOfDay
import com.safenest.parent.data.remote.SupabaseDataSource
import com.safenest.parent.data.remote.NominatimGeocoder
import com.safenest.parent.presentation.models.TimelineItem
import com.safenest.parent.presentation.models.TodayStats
import com.safenest.parent.services.LiveKitManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

import com.safenest.parent.presentation.common.UiState

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val isOffline: Boolean = false) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
    object Empty : HomeUiState()
}

data class DashboardData(
    val child: Child = Child(),
    val status: ChildStatus = ChildStatus(),
    val todayStats: TodayStats = TodayStats(),
    val timeline: List<TimelineItem> = emptyList(),
    val address: String = ""
)

@HiltViewModel
class HomeViewModel @Inject constructor(
  private val firestoreDataSource: SupabaseDataSource,
  private val logRepository: com.safenest.parent.data.remote.LogRepository,
  private val dataStore: ParentDataStore,
  private val geocoder: NominatimGeocoder,
  private val liveKitManager: LiveKitManager,
  private val childStatusDao: com.safenest.parent.data.local.dao.CachedChildStatusDao
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  // Live status from Realtime DB
  private val _liveStatus = MutableStateFlow(ChildStatus())
  val liveStatus: StateFlow<ChildStatus> = _liveStatus.asStateFlow()

  // Unread alert count
  private val _unreadAlertCount = MutableStateFlow(0)
  val unreadAlertCount: StateFlow<Int> = _unreadAlertCount.asStateFlow()

  // Alias for sidebar/nav graph
  val unreadAlerts: StateFlow<Int> get() = _unreadAlertCount

  // Loading state
  private val _isLoading = MutableStateFlow(true)
  val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

  private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
  val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

  private val _unifiedUiState = MutableStateFlow<UiState<DashboardData>>(UiState.Loading)
  val unifiedUiState: StateFlow<UiState<DashboardData>> = _unifiedUiState.asStateFlow()

  // Today's quick stats
  private val _todayStats = MutableStateFlow(TodayStats())
  val todayStats: StateFlow<TodayStats> = _todayStats.asStateFlow()

  // Today's timeline
  private val _timeline = MutableStateFlow<List<TimelineItem>>(emptyList())
  val timeline: StateFlow<List<TimelineItem>> = _timeline.asStateFlow()

  // Location + address
  private val _currentAddress = MutableStateFlow("")
  val currentAddress: StateFlow<String> = _currentAddress.asStateFlow()

  // Master Logs feed
  private val _masterLogs = MutableStateFlow<List<com.safenest.parent.data.remote.MasterLogEntry>>(emptyList())
  val masterLogs: StateFlow<List<com.safenest.parent.data.remote.MasterLogEntry>> = _masterLogs.asStateFlow()

  // Child profile
  private val _childProfile = MutableStateFlow(Child())
  val childProfile: StateFlow<Child> = _childProfile.asStateFlow()

  // Active pairing code
  val pairingCode: StateFlow<String> = dataStore.pairingCodeFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

  // Screen Time Rules (used for Instant Lock)
  private val _screenTimeRules = MutableStateFlow(ScreenTimeRules())
  val screenTimeRules: StateFlow<ScreenTimeRules> = _screenTimeRules.asStateFlow()

  private val _liveKitToken = MutableStateFlow<String?>(null)
  val liveKitToken: StateFlow<String?> = _liveKitToken.asStateFlow()

  val liveKitUrl = liveKitManager.liveKitUrl

  init {
    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      _childId.value = id
      
      try {
          _liveKitToken.value = liveKitManager.getLiveKitToken(id, "parent_dashboard_${System.currentTimeMillis()}")
      } catch (e: Exception) {
          _uiState.value = HomeUiState.Error("Couldn't connect — pull to retry")
      }
      
      loadTodayStats(id)
      loadTodayTimeline(id)

      // 1. Observe from local cache for instant load
      launch {
        childStatusDao.observeChildStatus(id).collect { cached ->
          if (cached != null) {
             _liveStatus.value = ChildStatus(
                online = cached.online,
                lastSeen = cached.lastSeen,
                batteryLevel = cached.batteryLevel,
                batteryCharging = cached.batteryCharging,
                networkType = cached.networkType,
                wifiName = cached.wifiName,
                latitude = cached.latitude,
                longitude = cached.longitude,
                accuracy = cached.accuracy,
                speed = cached.speed,
                locationUpdatedAt = cached.locationUpdatedAt,
                currentApp = cached.currentApp,
                screenOn = cached.screenOn,
                lastSync = cached.lastSync
             )
          }
        }
      }

      // 2. Observe remote and save to cache
      firestoreDataSource.observeLiveStatus(id)
        .collect { status ->
          // Save to cache
          childStatusDao.insertChildStatus(
             com.safenest.parent.data.local.entities.CachedChildStatusEntity(
                childId = id,
                online = status.online,
                lastSeen = status.lastSeen,
                batteryLevel = status.batteryLevel,
                batteryCharging = status.batteryCharging,
                networkType = status.networkType,
                wifiName = status.wifiName,
                latitude = status.latitude,
                longitude = status.longitude,
                accuracy = status.accuracy,
                speed = status.speed,
                locationUpdatedAt = status.locationUpdatedAt,
                currentApp = status.currentApp,
                screenOn = status.screenOn,
                lastSync = status.lastSync
             )
          )
          
          if (status.latitude != 0.0 && status.longitude != 0.0) {
            val address = geocoder.reverseGeocode(status.latitude, status.longitude)
            _currentAddress.value = address
          }
        }
    }

    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      firestoreDataSource.observeScreenTimeRules(id).collect { rules ->
        if (rules != null) _screenTimeRules.value = rules
      }
    }

    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      firestoreDataSource.observeAlerts(id)
        .map { alerts -> alerts.count { !it.isRead && it.severity != "info" } }
        .collect { _unreadAlertCount.value = it }
    }

    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      firestoreDataSource.observeChildProfile(id)
        .collect { _childProfile.value = it }
    }

    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      logRepository.observeAllLogs(id)
        .collect { _masterLogs.value = it }
    }
  }

  private suspend fun loadTodayStats(childId: String) {
    try {
      val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
      val usage = firestoreDataSource.getDailyUsage(childId, today)
      val totalScreenSeconds = usage.values.sumOf { it.totalSeconds }
      val appsUsed = usage.size

      // Count today's messages
      val (messages, _) = firestoreDataSource.getMessages(
        childId = childId,
        startDate = getStartOfDay(),
        endDate = System.currentTimeMillis(),
        limit = 500
      )

      // Count today's calls
      val (calls, _) = firestoreDataSource.getCalls(
        childId = childId,
        limit = 500
      )

      _todayStats.value = TodayStats(
        screenTimeSeconds = totalScreenSeconds,
        appsUsedCount = appsUsed,
        messagesCount = messages.size,
        callsCount = calls.size,
        topApps = usage.values.sortedByDescending { it.totalSeconds }.take(3)
      )
      _uiState.value = HomeUiState.Success(isOffline = false)
    } catch (e: Exception) {
      FirebaseCrashlytics.getInstance().recordException(e)
      _uiState.value = HomeUiState.Success(isOffline = true)
    } finally {
      _isLoading.value = false
    }
  }

  fun refresh() {
    _isLoading.value = true
    _uiState.value = HomeUiState.Loading
    viewModelScope.launch {
      loadTodayStats(childId)
      loadTodayTimeline(childId)
    }
  }

  private suspend fun loadTodayTimeline(childId: String) {
    try {
      val startOfDay = getStartOfDay()
      val now = System.currentTimeMillis()

      // Get all events for today from Firebase in parallel
      val sessions = firestoreDataSource.getAppSessionsForDate(childId, startOfDay, startOfDay + 86400000L)
      val locations = firestoreDataSource.getLocationHistory(childId, startOfDay, now)
      val (messages, _) = firestoreDataSource.getMessages(
        childId = childId, startDate = startOfDay, endDate = now, limit = 200
      )

      val sessionItems = sessions.map { session ->
        TimelineItem(
          type = "app",
          timestamp = session.startTime,
          title = "Opened ${session.appName}",
          subtitle = "${session.durationSeconds / 60} min session",
          icon = "app",
          packageName = session.packageName
        )
      }

      val locationItems = buildLocationItems(locations)

      val messageItems = messages.groupBy {
        (it.timestamp / (30 * 60 * 1000)) // Group by 30-min windows
      }.map { (_, msgs) ->
        val first = msgs.first()
        TimelineItem(
          type = "message",
          timestamp = first.timestamp,
          title = "${msgs.size} messages in ${first.platform.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }}",
          subtitle = msgs.map { it.contactName }.distinct().take(3).joinToString(", "),
          icon = "message",
          platform = first.platform
        )
      }

      val allItems = (sessionItems + locationItems + messageItems)
        .sortedBy { it.timestamp }

      _timeline.value = allItems
    } catch (e: Exception) {
      FirebaseCrashlytics.getInstance().recordException(e)
    }
  }

  private fun buildLocationItems(locations: List<LocationPoint>): List<TimelineItem> {
    if (locations.isEmpty()) return emptyList()
    val items = mutableListOf<TimelineItem>()
    var currentPlace = locations.first().address
    var arriveTime = locations.first().timestamp

    locations.forEachIndexed { index, point ->
      if (point.address != currentPlace && point.address.isNotEmpty()) {
        items.add(TimelineItem(
          type = "location",
          timestamp = arriveTime,
          title = "Arrived at ${point.address.take(40)}",
          subtitle = "Left ${currentPlace.take(30)}",
          icon = "location"
        ))
        currentPlace = point.address
        arriveTime = point.timestamp
      }
    }
    return items
  }

  fun toggleDeviceLock(lock: Boolean) {
      viewModelScope.launch {
          try {
              val currentRules = _screenTimeRules.value
              val updatedRules = currentRules.copy(deviceLocked = lock)
              firestoreDataSource.updateScreenTimeRules(childId, updatedRules)
          } catch (e: Exception) {
              FirebaseCrashlytics.getInstance().recordException(e)
          }
      }
  }
}