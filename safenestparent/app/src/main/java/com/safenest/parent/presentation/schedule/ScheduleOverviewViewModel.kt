package com.safenest.parent.presentation.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.model.schedule.MonitoringSchedule
import com.safenest.parent.data.model.schedule.MonitoringType
import com.safenest.parent.data.repository.schedule.ScheduleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScheduleOverviewViewModel @Inject constructor(
    private val scheduleRepo: ScheduleRepository,
    private val dataStore: ParentDataStore
) : ViewModel() {

    private val _childId = MutableStateFlow("")
    private val childId: String get() = _childId.value

    private val _schedules = MutableStateFlow<Map<MonitoringType, MonitoringSchedule>>(emptyMap())
    val schedules: StateFlow<Map<MonitoringType, MonitoringSchedule>> = _schedules.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            _childId.value = dataStore.getActiveChildId()
            if (_childId.value.isNotEmpty()) {
                loadAllSchedules()
            }
        }
    }

    private fun loadAllSchedules() {
        viewModelScope.launch {
            _isLoading.value = true
//             scheduleRepo.observeSchedules(childId).collect { list ->
//                 _schedules.value = list.associateBy { it.type }
                _isLoading.value = false
            }
        }
    }

    fun toggleSchedule(type: MonitoringType, enabled: Boolean) {
        val current = _schedules.value[type] ?: MonitoringSchedule(childId = childId, type = type)
        val updated = current.copy(enabled = enabled)
        viewModelScope.launch {
//             scheduleRepo.saveSchedule(childId, updated)
        }
    }
// }
