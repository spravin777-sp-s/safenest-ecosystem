package com.safenest.child.schedule

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.safenest.parent.data.model.schedule.MonitoringSchedule
import com.safenest.parent.data.model.schedule.MonitoringType
import java.util.concurrent.TimeUnit

object ScheduleManager {
    private const val AMBIENT_WORK = "schedule_ambient_sound"
    private const val VIDEO_WORK = "schedule_dual_cam"
    private const val SCREEN_WORK = "schedule_screen_recording"

    fun syncSchedules(context: Context, childId: String, schedules: List<MonitoringSchedule>) {
        schedules.forEach { schedule ->
            when (schedule.type) {
                MonitoringType.AMBIENT_SOUND -> scheduleWork(context, AMBIENT_WORK, schedule, childId, AmbientSoundWorker::class.java)
                MonitoringType.DUAL_CAM_VIDEO -> scheduleWork(context, VIDEO_WORK, schedule, childId, DualCamVideoWorker::class.java)
                MonitoringType.SCREEN_RECORDING -> scheduleWork(context, SCREEN_WORK, schedule, childId, ScreenRecordingWorker::class.java)
            }
        }
    }

    private fun scheduleWork(
        context: Context,
        workName: String,
        schedule: MonitoringSchedule,
        childId: String,
        workerClass: Class<out ListenableWorker>
    ) {
        if (!schedule.enabled) {
            WorkManager.getInstance(context).cancelUniqueWork(workName)
            return
        }

        val safeInterval = maxOf(schedule.intervalMinutes.toLong(), 15L)
        val data = workDataOf(
            "childId" to childId,
            "monitoringType" to schedule.type.name
        )

        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(false)
            .build()

        val request = androidx.work.PeriodicWorkRequest.Builder(workerClass, safeInterval, TimeUnit.MINUTES)
            .setInputData(data)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.LINEAR, 5, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            workName,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelAll(context: Context) {
        listOf(AMBIENT_WORK, VIDEO_WORK, SCREEN_WORK).forEach {
            WorkManager.getInstance(context).cancelUniqueWork(it)
        }
    }
}
