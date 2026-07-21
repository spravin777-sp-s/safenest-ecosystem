package com.safenest.child.monitoring.appusage

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.SessionEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppUsageMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: SafeNestDatabase
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val pm = context.packageManager

    fun sync(childId: String) {
        scope.launch {
            try {
                val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
                val now = System.currentTimeMillis()
                val dayStart = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
                }.timeInMillis
                val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, dayStart, now)
                stats?.filter { it.totalTimeInForeground > 0 }?.forEach { stat ->
                    val appName = try { pm.getApplicationLabel(pm.getApplicationInfo(stat.packageName, 0)).toString() } catch (e: Exception) { stat.packageName }
                    val entity = SessionEntity(
                        childId = childId,
                        packageName = stat.packageName,
                        appName = appName,
                        startTime = stat.firstTimeStamp,
                        endTime = stat.lastTimeUsed,
                        durationSeconds = stat.totalTimeInForeground / 1000
                    )
                    db.sessionDao().insert(entity)
                }
                Log.d("AppUsageMonitor", "Synced ${stats?.size ?: 0} app sessions")
            } catch (e: Exception) {
                Log.e("AppUsageMonitor", "Failed to sync app usage: ${e.message}")
            }
        }
    }
}
