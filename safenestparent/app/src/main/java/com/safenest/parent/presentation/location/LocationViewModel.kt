package com.safenest.parent.presentation.location

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.ChildStatus
import com.safenest.parent.data.models.GeofenceData
import com.safenest.parent.data.models.LocationPoint
import com.safenest.parent.data.models.getStartOfDay
import com.safenest.parent.data.remote.SupabaseDataSource
import com.safenest.parent.data.remote.NominatimGeocoder
import com.safenest.parent.presentation.models.LocationStop
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.safenest.parent.presentation.common.UiState

data class LocationUiStateData(
    val liveStatus: ChildStatus = ChildStatus(),
    val geofences: List<GeofenceData> = emptyList(),
    val locationHistory: List<LocationPoint> = emptyList(),
    val stops: List<LocationStop> = emptyList(),
    val totalDistanceKm: Double = 0.0
)

@HiltViewModel
class LocationViewModel @Inject constructor(
  private val firestoreDataSource: SupabaseDataSource,
  private val dataStore: ParentDataStore,
  private val geocoder: NominatimGeocoder
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  // UI State Flow
  private val _uiState = MutableStateFlow<UiState<LocationUiStateData>>(UiState.Loading)
  val uiState: StateFlow<UiState<LocationUiStateData>> = _uiState.asStateFlow()

  // Live location from Realtime DB
  private val _liveStatus = MutableStateFlow(ChildStatus())
  val liveStatus = _liveStatus.asStateFlow()

  // Geofences
  private val _geofences = MutableStateFlow<List<GeofenceData>>(emptyList())
  val geofences = _geofences.asStateFlow()

  // History for selected date
  private val _selectedDate = MutableStateFlow(System.currentTimeMillis())
  private val _locationHistory = MutableStateFlow<List<LocationPoint>>(emptyList())
  val locationHistory = _locationHistory.asStateFlow()

  // Detected stops (places visited)
  private val _stops = MutableStateFlow<List<LocationStop>>(emptyList())
  val stops = _stops.asStateFlow()

  // Total distance for selected day
  private val _totalDistanceKm = MutableStateFlow(0.0)
  val totalDistanceKm = _totalDistanceKm.asStateFlow()

  init {
    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      _childId.value = id
      firestoreDataSource.observeLiveStatus(id).collect { _liveStatus.value = it }
    }
    viewModelScope.launch {
      val id = dataStore.getActiveChildId()
      firestoreDataSource.observeGeofences(id).collect { _geofences.value = it }
    }
    viewModelScope.launch {
      _childId.value = dataStore.getActiveChildId()
      loadHistoryForDate(System.currentTimeMillis())
    }
  }

  fun selectDate(timestamp: Long) {
    _selectedDate.value = timestamp
    loadHistoryForDate(timestamp)
  }

  private fun loadHistoryForDate(timestamp: Long) {
    viewModelScope.launch {
      try {
        val startOfDay = getStartOfDay(timestamp)
        val endOfDay = startOfDay + 86400000L
        val history = firestoreDataSource.getLocationHistory(childId, startOfDay, endOfDay)
        _locationHistory.value = history

        // Calculate total distance
        var totalMeters = 0.0
        history.zipWithNext { a, b ->
          val results = FloatArray(1)
          Location.distanceBetween(a.latitude, a.longitude, b.latitude, b.longitude, results)
          totalMeters += results[0]
        }
        _totalDistanceKm.value = totalMeters / 1000.0

        // Detect stops (stationary for >5 minutes)
        _stops.value = detectStops(history)

      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }

  private fun detectStops(history: List<LocationPoint>): List<LocationStop> {
    if (history.size < 2) return emptyList()
    val stops = mutableListOf<LocationStop>()
    var stopStart = history.first()
    var stopLat = stopStart.latitude
    var stopLng = stopStart.longitude

    history.forEach { point ->
      val results = FloatArray(1)
      Location.distanceBetween(stopLat, stopLng, point.latitude, point.longitude, results)
      if (results[0] > 100) {  // Moved more than 100m = new stop
        val duration = point.timestamp - stopStart.timestamp
        if (duration > 5 * 60 * 1000) {  // At this place for >5 min
          stops.add(LocationStop(
            latitude = stopLat,
            longitude = stopLng,
            address = stopStart.address,
            arriveTime = stopStart.timestamp,
            leaveTime = point.timestamp,
            durationMinutes = (duration / 60000).toInt()
          ))
        }
        stopStart = point
        stopLat = point.latitude
        stopLng = point.longitude
      }
    }
    return stops
  }

  suspend fun addGeofence(zone: GeofenceData) {
    firestoreDataSource.addGeofence(childId, zone)
  }

  suspend fun deleteGeofence(zoneId: String) {
    firestoreDataSource.deleteGeofence(childId, zoneId)
  }

  suspend fun toggleGeofence(zoneId: String, isActive: Boolean) {
    firestoreDataSource.updateGeofence(childId, zoneId, mapOf("isActive" to isActive))
  }
}