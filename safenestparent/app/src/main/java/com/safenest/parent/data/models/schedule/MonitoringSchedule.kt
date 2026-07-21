package com.safenest.parent.data.models.schedule

data class MonitoringSchedule(
    val childId: String = "",
    val type: MonitoringType = MonitoringType.AMBIENT_SOUND,
    val enabled: Boolean = false,
    val dayPattern: DayPattern = DayPattern.EVERY_DAY,
    val customDays: List<Int> = emptyList(),
    val startHour: Int = 18,
    val startMinute: Int = 0,
    val endHour: Int = 7,
    val endMinute: Int = 0,
    val frequencyOption: FrequencyOption = FrequencyOption.EVERY_30_MIN,
    val customIntervalMinutes: Int = 30,
    val durationSeconds: Int = 30,
    val cameraMode: String = "DUAL",
    val lastUpdated: Long = 0L,
    val featureId: String = type.firestoreKey
) {
    val intervalMinutes: Int
        get() = if (frequencyOption == FrequencyOption.CUSTOM) customIntervalMinutes
        else frequencyOption.minutes

    val scheduleDisplay: String
        get() = "%02d:%02d - %02d:%02d".format(startHour, startMinute, endHour, endMinute)

    val spansMidnight: Boolean
        get() = (startHour * 60 + startMinute) > (endHour * 60 + endMinute)

    fun isActiveAt(hour: Int, minute: Int): Boolean {
        val nowMins = hour * 60 + minute
        val startMins = startHour * 60 + startMinute
        val endMins = endHour * 60 + endMinute
        return if (spansMidnight) nowMins >= startMins || nowMins < endMins
        else nowMins in startMins until endMins
    }

    fun isActiveDay(dayOfWeek: Int): Boolean = when (dayPattern) {
        DayPattern.EVERY_DAY -> true
        DayPattern.WEEKDAYS -> dayOfWeek in 1..5
        DayPattern.WEEKENDS -> dayOfWeek in 6..7
        DayPattern.CUSTOM -> customDays.contains(dayOfWeek)
    }
}
