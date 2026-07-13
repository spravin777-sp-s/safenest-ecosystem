package com.safenest.parent.data.repository.schedule

import com.google.firebase.firestore.DocumentSnapshot
import com.safenest.parent.data.model.schedule.*

object ScheduleMapper {
    fun mapToMonitoringSchedule(document: DocumentSnapshot): MonitoringSchedule? {
        if (!document.exists()) return null
        
        val typeStr = document.getString("type") ?: return null
        val type = MonitoringType.values().find { it.name == typeStr } ?: MonitoringType.AMBIENT_SOUND
        
        val dayPatternStr = document.getString("dayPattern") ?: DayPattern.EVERY_DAY.name
        val dayPattern = DayPattern.values().find { it.name == dayPatternStr } ?: DayPattern.EVERY_DAY
        
        val freqOptStr = document.getString("frequencyOption") ?: FrequencyOption.EVERY_30_MIN.name
        val frequencyOption = FrequencyOption.values().find { it.name == freqOptStr } ?: FrequencyOption.EVERY_30_MIN

        val customDaysRaw = document.get("customDays") as? List<*>
        val customDays = customDaysRaw?.mapNotNull { (it as? Number)?.toInt() } ?: emptyList()

        return MonitoringSchedule(
            childId = document.getString("childId") ?: "",
            type = type,
            enabled = document.getBoolean("enabled") ?: false,
            dayPattern = dayPattern,
            customDays = customDays,
            startHour = document.getLong("startHour")?.toInt() ?: 18,
            startMinute = document.getLong("startMinute")?.toInt() ?: 0,
            endHour = document.getLong("endHour")?.toInt() ?: 7,
            endMinute = document.getLong("endMinute")?.toInt() ?: 0,
            frequencyOption = frequencyOption,
            customIntervalMinutes = document.getLong("customIntervalMinutes")?.toInt() ?: 30,
            durationSeconds = document.getLong("durationSeconds")?.toInt() ?: 30,
            updatedAt = document.getLong("updatedAt") ?: 0L,
            updatedBy = document.getString("updatedBy") ?: ""
        )
    }

    fun mapToMonitoringRecord(document: DocumentSnapshot): MonitoringRecord? {
        if (!document.exists()) return null
        
        val typeStr = document.getString("type") ?: return null
        val type = MonitoringType.values().find { it.name == typeStr } ?: MonitoringType.AMBIENT_SOUND
        
        val statusStr = document.getString("status") ?: RecordStatus.PENDING.name
        val status = RecordStatus.values().find { it.name == statusStr } ?: RecordStatus.PENDING

        return MonitoringRecord(
            recordId = document.getString("recordId") ?: document.id,
            childId = document.getString("childId") ?: "",
            type = type,
            scheduledAt = document.getLong("scheduledAt") ?: 0L,
            startedAt = document.getLong("startedAt") ?: 0L,
            endedAt = document.getLong("endedAt") ?: 0L,
            durationMs = document.getLong("durationMs") ?: 0L,
            fileUrl = document.getString("fileUrl") ?: "",
            fileSize = document.getLong("fileSize") ?: 0L,
            status = status,
            errorMessage = document.getString("errorMessage") ?: "",
            peakDecibels = document.getDouble("peakDecibels")?.toFloat() ?: 0f,
            avgDecibels = document.getDouble("avgDecibels")?.toFloat() ?: 0f,
            cameraMode = document.getString("cameraMode") ?: "",
            resolution = document.getString("resolution") ?: "",
            frameCount = document.getLong("frameCount")?.toInt() ?: 0,
            fps = document.getLong("fps")?.toInt() ?: 0
        )
    }
    
    fun mapToScheduleMap(schedule: MonitoringSchedule): Map<String, Any> {
        return mapOf(
            "childId" to schedule.childId,
            "type" to schedule.type.name,
            "enabled" to schedule.enabled,
            "dayPattern" to schedule.dayPattern.name,
            "customDays" to schedule.customDays,
            "startHour" to schedule.startHour,
            "startMinute" to schedule.startMinute,
            "endHour" to schedule.endHour,
            "endMinute" to schedule.endMinute,
            "frequencyOption" to schedule.frequencyOption.name,
            "customIntervalMinutes" to schedule.customIntervalMinutes,
            "durationSeconds" to schedule.durationSeconds,
            "updatedAt" to schedule.updatedAt,
            "updatedBy" to schedule.updatedBy
        )
    }
}
