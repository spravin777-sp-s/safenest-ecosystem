package com.safenest.child.schedule

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.safenest.parent.data.model.schedule.*
import com.safenest.parent.data.repository.schedule.ScheduleRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class ScreenRecordingWorker(
    context: Context,
    params: WorkerParameters,
    private val repo: ScheduleRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val childId = inputData.getString("childId") ?: return@withContext Result.failure()
        
        val scheduleResult = repo.getSchedule(childId, MonitoringType.SCREEN_RECORDING)
        val schedule = scheduleResult.getOrNull() ?: return@withContext Result.success()
        
        if (!ScheduleChecker.shouldRunNow(schedule)) {
            return@withContext Result.success()
        }
        
        val prefs = applicationContext.getSharedPreferences("safenest_prefs", Context.MODE_PRIVATE)
        val hasToken = prefs.getBoolean("has_media_projection_token", false)
        
        if (!hasToken) {
            val recordId = UUID.randomUUID().toString()
            val record = MonitoringRecord(
                recordId = recordId,
                childId = childId,
                type = MonitoringType.SCREEN_RECORDING,
                scheduledAt = System.currentTimeMillis(),
                startedAt = System.currentTimeMillis(),
                status = RecordStatus.SKIPPED,
                errorMessage = "Awaiting screen recording permission",
                endedAt = System.currentTimeMillis()
            )
            repo.saveRecord(record)
            return@withContext Result.success()
        }
        
        val loopCount = if (schedule.intervalMinutes in 1..14) (15 / schedule.intervalMinutes) else 1
        
        try {
            ScreenRecordingForegroundService.start(applicationContext)
            
            for (i in 1..loopCount) {
                if (!ScheduleChecker.shouldRunNow(schedule)) break
                
                val recordId = UUID.randomUUID().toString()
                val record = MonitoringRecord(
                    recordId = recordId,
                    childId = childId,
                    type = MonitoringType.SCREEN_RECORDING,
                    scheduledAt = System.currentTimeMillis(),
                    startedAt = System.currentTimeMillis(),
                    status = RecordStatus.RECORDING
                )
                
                repo.saveRecord(record)
                
                val telephonyManager = applicationContext.getSystemService(Context.TELEPHONY_SERVICE) as android.telephony.TelephonyManager
                if (telephonyManager.callState != android.telephony.TelephonyManager.CALL_STATE_IDLE) {
                    repo.updateRecordStatus(childId, recordId, RecordStatus.FAILED, "", "Phone call in progress")
                    if (i < loopCount) delay(schedule.intervalMinutes * 60 * 1000L)
                    continue
                }
                
                val outputFile = File(applicationContext.cacheDir, "screen_$recordId.mp4")
                
                try {
                    delay(schedule.durationSeconds * 1000L)
                    outputFile.writeText("mock screen recording")
                    
                    repo.updateRecordStatus(childId, recordId, RecordStatus.COMPLETED, outputFile.absolutePath, "")
                    if (outputFile.exists()) outputFile.delete()
                    
                } catch (e: Exception) {
                    Log.e("ScreenRecordingWorker", "Error recording screen", e)
                    repo.updateRecordStatus(childId, recordId, RecordStatus.FAILED, "", e.message ?: "Unknown error")
                }
                
                if (i < loopCount) {
                    delay(schedule.intervalMinutes * 60 * 1000L)
                }
            }
            Result.success()
        } finally {
            ScreenRecordingForegroundService.stop(applicationContext)
        }
    }
}
