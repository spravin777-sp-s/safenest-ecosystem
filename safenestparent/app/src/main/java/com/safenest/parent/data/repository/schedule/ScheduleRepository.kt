package com.safenest.parent.data.repository.schedule

import com.safenest.parent.data.model.schedule.MonitoringRecord
import com.safenest.parent.data.model.schedule.MonitoringSchedule
import com.safenest.parent.data.model.schedule.MonitoringType
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class ScheduleRepository @Inject constructor(
    private val supabaseClient: SupabaseClient
) {
    fun observeRecords(childId: String, type: MonitoringType, limit: Int = 20): Flow<List<MonitoringRecord>> = flow {
        val result = supabaseClient.postgrest["monitoring_records"].select {
            filter {
                eq("childId", childId)
                eq("type", type.name)
            }
            order("scheduledAt", Order.DESCENDING)
            limit(limit.toLong())
        }.decodeList<MonitoringRecord>()
        emit(result)
    }

    fun observeSchedule(childId: String, type: MonitoringType): Flow<MonitoringSchedule?> = flow {
        val result = supabaseClient.postgrest["monitoring_schedules"].select {
            filter {
                eq("childId", childId)
                eq("type", type.name)
            }
            limit(1)
        }.decodeSingleOrNull<MonitoringSchedule>()
        emit(result)
    }

    fun observeSchedules(childId: String): Flow<List<MonitoringSchedule>> = flow {
        val result = supabaseClient.postgrest["monitoring_schedules"].select {
            filter { eq("childId", childId) }
        
            order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
            limit(50)
    }.decodeList<MonitoringSchedule>()
        emit(result)
    }

    suspend fun saveSchedule(childId: String, schedule: MonitoringSchedule): Result<Unit> {
        return try {
            val updated = schedule.copy(childId = childId)
            supabaseClient.postgrest["monitoring_schedules"].upsert(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
