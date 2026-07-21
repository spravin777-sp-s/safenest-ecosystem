package com.safenest.parent.data.repository.schedule
import javax.inject.Inject
class ScheduleRepository @Inject constructor() {
    fun observeRecords(childId: String, type: com.safenest.parent.data.model.schedule.MonitoringType, limit: Int = 20): kotlinx.coroutines.flow.Flow<List<com.safenest.parent.data.model.schedule.MonitoringRecord>> = kotlinx.coroutines.flow.emptyFlow()
    fun observeSchedule(childId: String, type: com.safenest.parent.data.model.schedule.MonitoringType): kotlinx.coroutines.flow.Flow<com.safenest.parent.data.model.schedule.MonitoringSchedule?> = kotlinx.coroutines.flow.emptyFlow()
    fun observeSchedules(childId: String): kotlinx.coroutines.flow.Flow<List<com.safenest.parent.data.model.schedule.MonitoringSchedule>> = kotlinx.coroutines.flow.emptyFlow()
    suspend fun saveSchedule(childId: String, schedule: com.safenest.parent.data.model.schedule.MonitoringSchedule): Result<Unit> = Result.success(Unit)
}
