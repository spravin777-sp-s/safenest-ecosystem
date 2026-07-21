package com.safenest.parent.presentation.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.model.schedule.MonitoringRecord
import com.safenest.parent.data.model.schedule.MonitoringType
import com.safenest.parent.data.repository.schedule.ScheduleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecordsViewModel @Inject constructor(
    private val scheduleRepo: ScheduleRepository,
    private val dataStore: ParentDataStore
) : ViewModel() {

    private val _childId = MutableStateFlow("")
    private val childId: String get() = _childId.value

    private val _records = MutableStateFlow<List<MonitoringRecord>>(emptyList())
    val records: StateFlow<List<MonitoringRecord>> = _records.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedType = MutableStateFlow<MonitoringType?>(null)
    val selectedType: StateFlow<MonitoringType?> = _selectedType.asStateFlow()

    init {
        viewModelScope.launch {
            _childId.value = dataStore.getActiveChildId()
            if (_childId.value.isNotEmpty()) {
                loadRecords()
            }
        }
    }

    fun setTypeFilter(type: MonitoringType?) {
        _selectedType.value = type
        loadRecords()
    }

    fun loadRecords() {
        val cid = childId
        val type = _selectedType.value
        if (cid.isEmpty()) return
        viewModelScope.launch {
            _isLoading.value = true
            val limit = 20
            val flow = if (type != null) {
//                 scheduleRepo.observeRecords(cid, type, limit)
            } else {
                combine(
//                     MonitoringType.values().map { t -> scheduleRepo.observeRecords(cid, t, limit) }
                ) { arrays: Array<List<MonitoringRecord>> -> arrays.flatMap { it }.sortedByDescending { it.startedAt } }
            }
            flow.collect { list ->
                _records.value = list
                _isLoading.value = false
            }
        }
    }
}
