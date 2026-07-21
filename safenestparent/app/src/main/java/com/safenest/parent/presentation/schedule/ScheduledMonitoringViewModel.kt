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
class ScheduledMonitoringViewModel @Inject constructor(
    private val repo: ScheduleRepository,
    private val dataStore: ParentDataStore
) : ViewModel() {

    private val _schedules = MutableStateFlow<Map<MonitoringType, MonitoringSchedule>>(emptyMap())
    val schedules: StateFlow<Map<MonitoringType, MonitoringSchedule>> = _schedules.asStateFlow()

    private var currentChildId: String = ""

    init {
        viewModelScope.launch {
            dataStore.activeChildIdFlow.collect { childId ->
                currentChildId = childId
                if (childId.isNotEmpty()) {
                    loadSchedules()
                }
            }
        }
    }

    private fun loadSchedules() {
        MonitoringType.values().forEach { type ->
            viewModelScope.launch {
//                 repo.observeSchedule(currentChildId, type).collect { schedule ->
                    _schedules.update { current ->
                        current.toMutableMap().apply {
                            this[type] = schedule ?: MonitoringSchedule(childId = currentChildId, type = type)
                        }
                    }
                }
            }
        }
    }

    fun saveSchedule(schedule: MonitoringSchedule) {
        if (currentChildId.isEmpty()) return
        viewModelScope.launch {
//             repo.saveSchedule(currentChildId, schedule)
        }
    }

    fun getScheduleFor(type: MonitoringType): MonitoringSchedule {
        return _schedules.value[type] ?: MonitoringSchedule(childId = currentChildId, type = type)
    }
// }
