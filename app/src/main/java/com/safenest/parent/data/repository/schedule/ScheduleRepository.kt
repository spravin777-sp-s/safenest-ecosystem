package com.safenest.parent.data.repository.schedule

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.safenest.parent.data.model.schedule.MonitoringRecord
import com.safenest.parent.data.model.schedule.MonitoringSchedule
import com.safenest.parent.data.model.schedule.MonitoringType
import com.safenest.parent.data.model.schedule.RecordStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

@Singleton
class ScheduleRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    suspend fun saveSchedule(childId: String, schedule: MonitoringSchedule): Result<Unit> {
        return try {
            if (childId.isEmpty()) return Result.failure(Exception("childId is empty"))
            if (schedule.dayPattern == com.safenest.parent.data.model.schedule.DayPattern.CUSTOM && schedule.customDays.isEmpty()) {
                return Result.failure(Exception("customDays cannot be empty when CUSTOM pattern is selected"))
            }

            val updatedSchedule = schedule.copy(
                updatedAt = System.currentTimeMillis(),
                updatedBy = auth.currentUser?.uid ?: ""
            )

            val scheduleMap = ScheduleMapper.mapToScheduleMap(updatedSchedule)

            db.collection("children").document(childId)
                .collection("schedules").document(schedule.type.firestoreKey)
                .set(scheduleMap, SetOptions.merge())
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSchedule(childId: String, type: MonitoringType): Result<MonitoringSchedule?> {
        return try {
            val doc = db.collection("children").document(childId)
                .collection("schedules").document(type.firestoreKey)
                .get()
                .await()
            Result.success(ScheduleMapper.mapToMonitoringSchedule(doc))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeSchedules(childId: String): Flow<List<MonitoringSchedule>> = callbackFlow {
        if (childId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val listener = db.collection("children").document(childId)
            .collection("schedules")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val schedules = snapshot.documents.mapNotNull { ScheduleMapper.mapToMonitoringSchedule(it) }
                    trySend(schedules)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { listener.remove() }
    }

    fun observeSchedule(childId: String, type: MonitoringType): Flow<MonitoringSchedule?> = callbackFlow {
        if (childId.isBlank()) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val listener = db.collection("children").document(childId)
            .collection("schedules").document(type.firestoreKey)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(ScheduleMapper.mapToMonitoringSchedule(snapshot))
                } else {
                    trySend(null)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun getAllSchedules(childId: String): Result<List<MonitoringSchedule>> = coroutineScope {
        try {
            val results = MonitoringType.values().map { type ->
                async { getSchedule(childId, type).getOrNull() ?: MonitoringSchedule(childId = childId, type = type) }
            }.awaitAll()
            Result.success(results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveRecord(record: MonitoringRecord): Result<Unit> {
        return try {
            if (record.childId.isEmpty() || record.recordId.isEmpty()) return Result.failure(Exception("Invalid record"))
            
            db.collection("children").document(record.childId)
                .collection("records").document(record.recordId)
                .set(record)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeRecords(childId: String, type: MonitoringType, limit: Int = 50): Flow<List<MonitoringRecord>> = callbackFlow {
        if (childId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val listener = db.collection("children").document(childId)
            .collection("records")
            .whereEqualTo("type", type.name)
            .orderBy("startedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(limit.toLong())
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val records = snapshot.documents.mapNotNull { ScheduleMapper.mapToMonitoringRecord(it) }
                    trySend(records)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun updateRecordStatus(
        childId: String, 
        recordId: String, 
        status: RecordStatus, 
        fileUrl: String = "", 
        errorMessage: String = ""
    ): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>(
                "status" to status.name,
                "endedAt" to System.currentTimeMillis()
            )
            if (fileUrl.isNotEmpty()) updates["fileUrl"] = fileUrl
            if (errorMessage.isNotEmpty()) updates["errorMessage"] = errorMessage

            db.collection("children").document(childId)
                .collection("records").document(recordId)
                .update(updates)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
