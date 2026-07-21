package com.safenest.child.schedule

import com.safenest.parent.data.model.schedule.DayPattern
import com.safenest.parent.data.model.schedule.FrequencyOption
import com.safenest.parent.data.model.schedule.MonitoringSchedule
import org.junit.Assert.*
import org.junit.Test

class MonitoringScheduleTest {

    @Test
    fun testIntervalMinutes_customOption_returnsCustomIntervalMinutes() {
        val schedule = MonitoringSchedule(
            frequencyOption = FrequencyOption.CUSTOM,
            customIntervalMinutes = 45
        )
        assertEquals(45, schedule.intervalMinutes)
    }

    @Test
    fun testIntervalMinutes_presetOption_returnsPresetMinutes() {
        val schedule = MonitoringSchedule(
            frequencyOption = FrequencyOption.EVERY_30_MIN
        )
        assertEquals(30, schedule.intervalMinutes)
    }

    @Test
    fun testScheduleDisplay_formatsCorrectly() {
        val schedule = MonitoringSchedule(
            startHour = 8,
            startMinute = 5,
            endHour = 15,
            endMinute = 30
        )
        assertEquals("08:05 - 15:30", schedule.scheduleDisplay)
    }

    @Test
    fun testSpansMidnight_18to07_returnsTrue() {
        val schedule = MonitoringSchedule(
            startHour = 18,
            startMinute = 0,
            endHour = 7,
            endMinute = 0
        )
        assertTrue(schedule.spansMidnight)
    }

    @Test
    fun testSpansMidnight_08to18_returnsFalse() {
        val schedule = MonitoringSchedule(
            startHour = 8,
            startMinute = 0,
            endHour = 18,
            endMinute = 0
        )
        assertFalse(schedule.spansMidnight)
    }

    @Test
    fun testIsActiveDay_everyDay_allDaysReturn_true() {
        val schedule = MonitoringSchedule(
            dayPattern = DayPattern.EVERY_DAY
        )
        for (day in 1..7) {
            assertTrue(schedule.isActiveDay(day))
        }
    }
}
