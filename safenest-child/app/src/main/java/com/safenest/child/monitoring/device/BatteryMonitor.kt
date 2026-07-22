package com.safenest.child.monitoring.device

import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Singleton
class BatteryMonitor @Inject constructor() {
    private var lastReportedLevel: Int = -1

    fun shouldReport(currentLevel: Int): Boolean {
        if (lastReportedLevel == -1) {
            lastReportedLevel = currentLevel
            return true
        }
        
        if (abs(currentLevel - lastReportedLevel) >= 5) {
            lastReportedLevel = currentLevel
            return true
        }
        
        return false
    }
}
