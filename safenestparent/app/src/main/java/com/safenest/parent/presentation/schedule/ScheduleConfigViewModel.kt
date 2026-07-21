package com.safenest.parent.presentation.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.model.schedule.DayPattern
import com.safenest.parent.data.model.schedule.FrequencyOption
import com.safenest.parent.data.model.schedule.MonitoringSchedule
import com.safenest.parent.data.model.schedule.MonitoringType
import com.safenest.parent.data.repository.schedule.ScheduleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScheduleUiState(
    val schedule: MonitoringSchedule = MonitoringSchedule(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ScheduleConfigViewModel @Inject constructor(
    private val scheduleRepo: ScheduleRepository,
    private val dataStore: ParentDataStore
) : ViewModel() {

    private val _childId = MutableStateFlow("")
    private val childId: String get() = _childId.value

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _childId.value = dataStore.getActiveChildId()
        }
    }

    fun loadSchedule(type: MonitoringType) {
        if (childId.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
//             scheduleRepo.observeSchedule(childId, type).collect { schedule ->
                _uiState.update {
                    it.copy(
                        schedule = schedule ?: MonitoringSchedule(childId = childId, type = type),
                        isLoading = false
                    )
                }
            }
        }
    }

    fun setEnabled(enabled: Boolean) {
        _uiState.update { it.copy(schedule = it.schedule.copy(enabled = enabled)) }
    }

    fun setDayPattern(pattern: DayPattern) {
        _uiState.update { it.copy(schedule = it.schedule.copy(dayPattern = pattern)) }
    }

    fun setCustomDays(days: List<Int>) {
        _uiState.update { it.copy(schedule = it.schedule.copy(customDays = days)) }
    }

    fun setTimeRange(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) {
        _uiState.update {
            it.copy(schedule = it.schedule.copy(
                startHour = startHour, startMinute = startMinute,
                endHour = endHour, endMinute = endMinute
            ))
        }
    }

    fun setFrequency(option: FrequencyOption) {
        _uiState.update { it.copy(schedule = it.schedule.copy(frequencyOption = option)) }
    }

    fun setCustomInterval(minutes: Int) {
        _uiState.update { it.copy(schedule = it.schedule.copy(customIntervalMinutes = minutes)) }
    }

    fun setDuration(seconds: Int) {
        _uiState.update { it.copy(schedule = it.schedule.copy(durationSeconds = seconds)) }
    }

    fun setCameraMode(mode: String) {
        _uiState.update { it.copy(schedule = it.schedule.copy(cameraMode = mode)) }
    }

    fun saveSchedule() {
        val schedule = _uiState.value.schedule.copy(childId = childId)
        if (childId.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, saveSuccess = false, error = null) }
//             val result = scheduleRepo.saveSchedule(childId, schedule)
//             result.fold(
//                 onSuccess = { _uiState.update { it.copy(isSaving = false, saveSuccess = true) } },
                onFailure = { e -> _uiState.update { it.copy(isSaving = false, error = e.message) } }
//             )
        }
    }

    fun resetSaveState() {
        _uiState.update { it.copy(saveSuccess = false, error = null) }
    }
// }
