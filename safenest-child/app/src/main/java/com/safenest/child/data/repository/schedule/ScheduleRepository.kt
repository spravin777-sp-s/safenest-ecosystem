package com.safenest.child.data.repository.schedule

import com.safenest.child.core.data.local.dao.MonitoringRecordDao
import com.safenest.child.core.data.local.entity.MonitoringRecordEntity
import com.safenest.child.data.model.schedule.MonitoringRecord
import com.safenest.child.data.model.schedule.RecordStatus
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleRepository @Inject constructor(
    private val monitoringRecordDao: MonitoringRecordDao
) {
    suspend fun saveRecord(record: MonitoringRecord) {
        val entity = MonitoringRecordEntity(
            recordId = record.recordId,
            childId = record.childId,
            type = record.type.name,
            scheduledAt = record.scheduledAt,
            startedAt = record.startedAt,
            endedAt = record.endedAt,
            durationMs = record.durationMs,
            fileUrl = record.fileUrl,
            fileSize = record.fileSize,
            status = record.status.name,
            errorMessage = record.errorMessage,
            peakDecibels = record.peakDecibels,
            avgDecibels = record.avgDecibels,
            cameraMode = record.cameraMode,
            resolution = record.resolution,
            frameCount = record.frameCount,
            fps = record.fps,
            isUploaded = false
        )
        monitoringRecordDao.insert(entity)
    }
    
    suspend fun updateRecordStatus(
        childId: String,
        recordId: String,
        status: RecordStatus,
        fileUrl: String? = null,
        fileSize: Long? = null,
        durationMs: Long? = null,
        errorMessage: String? = null
    ) {
        monitoringRecordDao.updateRecordStatus(
            recordId = recordId,
            status = status.name,
            fileUrl = fileUrl,
            fileSize = fileSize,
            durationMs = durationMs,
            errorMessage = errorMessage
        )
    }
}