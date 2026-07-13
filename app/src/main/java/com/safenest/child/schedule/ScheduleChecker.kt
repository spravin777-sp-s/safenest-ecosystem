package com.safenest.child.schedule

import com.safenest.parent.data.model.schedule.MonitoringSchedule
import java.util.Calendar

object ScheduleChecker {
    fun shouldRunNow(schedule: MonitoringSchedule): Boolean {
        if (!schedule.enabled) return false

        val calendar = Calendar.getInstance()
        val currentDay = calendar.get(Calendar.DAY_OF_WEEK) // 1=Sun, 2=Mon...7=Sat
        
        // Convert to ISO day (1=Mon ... 7=Sun)
        val isoDay = if (currentDay == Calendar.SUNDAY) 7 else currentDay - 1
        
        if (!schedule.isActiveDay(isoDay)) return false

        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
        val currentMinute = calendar.get(Calendar.MINUTE)

        return schedule.isActiveAt(currentHour, currentMinute)
    }
}
