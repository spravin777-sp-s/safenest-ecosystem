package com.safenest.parent.presentation.locationhistory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.LocationPoint
import com.safenest.parent.data.remote.FirestoreDataSource
import com.safenest.parent.presentation.models.LocationStop
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class LocationHistoryViewModel @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource,
    private val dataStore: ParentDataStore
) : ViewModel() {

    private val _childId = MutableStateFlow("")
    private val childId: String get() = _childId.value

    private val _currentDate = MutableStateFlow(System.currentTimeMillis())
    val currentDate = _currentDate.asStateFlow()

    private val _locations = MutableStateFlow<List<LocationPoint>>(emptyList())
    val locations = _locations.asStateFlow()

    private val _stops = MutableStateFlow<List<LocationStop>>(emptyList())
    val stops = _stops.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            _childId.value = dataStore.getActiveChildId()
            loadDataForDate(_currentDate.value)
        }
    }

    fun setDate(timestamp: Long) {
        _currentDate.value = timestamp
        loadDataForDate(timestamp)
    }

    fun nextDay() {
        val cal = Calendar.getInstance().apply { timeInMillis = _currentDate.value }
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val next = cal.timeInMillis
        if (next <= System.currentTimeMillis()) {
            setDate(next)
        }
    }

    fun previousDay() {
        val cal = Calendar.getInstance().apply { timeInMillis = _currentDate.value }
        cal.add(Calendar.DAY_OF_YEAR, -1)
        setDate(cal.timeInMillis)
    }

    private fun loadDataForDate(timestamp: Long) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val startOfDay = cal.timeInMillis
                cal.add(Calendar.DAY_OF_YEAR, 1)
                val endOfDay = cal.timeInMillis

                val history = firestoreDataSource.getLocationHistory(childId, startOfDay, endOfDay)
                _locations.value = history
                _stops.value = calculateStops(history)
            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun calculateStops(points: List<LocationPoint>): List<LocationStop> {
        if (points.isEmpty()) return emptyList()
        val stops = mutableListOf<LocationStop>()
        var currentStopStart = points.first()
        var lastPoint = points.first()

        for (i in 1 until points.size) {
            val pt = points[i]
            val distance = distanceInMeters(
                lastPoint.latitude, lastPoint.longitude,
                pt.latitude, pt.longitude
            )
            val timeDiffMs = pt.timestamp - lastPoint.timestamp

            if (distance > 100) { // Moved more than 100m
                val stopDuration = (lastPoint.timestamp - currentStopStart.timestamp) / 60000
                if (stopDuration >= 5) { // Stopped for at least 5 mins
                    stops.add(
                        LocationStop(
                            latitude = currentStopStart.latitude,
                            longitude = currentStopStart.longitude,
                            address = currentStopStart.address,
                            arriveTime = currentStopStart.timestamp,
                            leaveTime = lastPoint.timestamp,
                            durationMinutes = stopDuration.toInt()
                        )
                    )
                }
                currentStopStart = pt
            }
            lastPoint = pt
        }

        // Check final stop
        val finalDuration = (lastPoint.timestamp - currentStopStart.timestamp) / 60000
        if (finalDuration >= 5) {
            stops.add(
                LocationStop(
                    latitude = currentStopStart.latitude,
                    longitude = currentStopStart.longitude,
                    address = currentStopStart.address,
                    arriveTime = currentStopStart.timestamp,
                    leaveTime = lastPoint.timestamp,
                    durationMinutes = finalDuration.toInt()
                )
            )
        }

        return stops.reversed()
    }

    private fun distanceInMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val results = FloatArray(1)
        android.location.Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return results[0]
    }
}
