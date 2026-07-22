package com.safenest.parent.data.model.schedule

data class MonitoringSchedule(
    val childId: String = "",
    val type: MonitoringType = MonitoringType.AMBIENT_SOUND,
    val enabled: Boolean = false,
    val dayPattern: DayPattern = DayPattern.EVERY_DAY,
    val customDays: List<Int> = emptyList(), // 1=Mon ... 7=Sun (ISO)
    val startHour: Int = 18,
    val startMinute: Int = 0,
    val endHour: Int = 7,
    val endMinute: Int = 0,
    val frequencyOption: FrequencyOption = FrequencyOption.EVERY_30_MIN,
    val customIntervalMinutes: Int = 30, // used when frequencyOption == CUSTOM
    val durationSeconds: Int = 30,       // how long each recording lasts
    val cameraMode: String = "DUAL",     // for dual cam
    val updatedAt: Long = 0L,
    val updatedBy: String = ""           // parentId who last saved
) {
    // Effective interval in minutes
    val intervalMinutes: Int get() =
        if (frequencyOption == FrequencyOption.CUSTOM) customIntervalMinutes
        else frequencyOption.minutes

    // Format display: "18:00 - 07:00"
    val scheduleDisplay: String get() =
        "%02d:%02d - %02d:%02d".format(startHour, startMinute, endHour, endMinute)

    // Does the window span midnight?
    val spansMidnight: Boolean get() =
        (startHour * 60 + startMinute) > (endHour * 60 + endMinute)

    // Is a given hour:minute inside the active window?
    fun isActiveAt(hour: Int, minute: Int): Boolean {
        val nowMins = hour * 60 + minute
        val startMins = startHour * 60 + startMinute
        val endMins = endHour * 60 + endMinute
        return if (spansMidnight) nowMins >= startMins || nowMins < endMins
        else nowMins in startMins until endMins
    }

    // Is today an active day?
    fun isActiveDay(dayOfWeek: Int): Boolean = when (dayPattern) {
        DayPattern.EVERY_DAY -> true
        DayPattern.WEEKDAYS -> dayOfWeek in 1..5
        DayPattern.WEEKENDS -> dayOfWeek in 6..7
        DayPattern.CUSTOM -> customDays.contains(dayOfWeek)
    }

    // Returns formatted next execution time HH:mm avoiding minute overflow
    fun getNextExecutionFormatted(
        currentHour: Int = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY),
        currentMinute: Int = java.util.Calendar.getInstance().get(java.util.Calendar.MINUTE)
    ): String {
        return if (isActiveAt(currentHour, currentMinute)) {
            val totalMins = currentHour * 60 + currentMinute + intervalMinutes
            val nextHour = (totalMins / 60) % 24
            val nextMin = totalMins % 60
            String.format("%02d:%02d", nextHour, nextMin)
        } else {
            String.format("%02d:%02d", startHour, startMinute)
        }
    }
}
