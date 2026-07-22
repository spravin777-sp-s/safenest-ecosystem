package com.safenest.parent.data.sync

import android.util.Log
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.local.dao.*
import com.safenest.parent.data.local.entities.*
import com.safenest.parent.data.models.getStartOfDay
import com.safenest.parent.data.network.RetryManager
import com.safenest.parent.data.remote.SupabaseDataSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UltimateSyncManager @Inject constructor(
    private val messageDao: CachedMessageDao,
    private val alertDao: CachedAlertDao,
    private val locationDao: CachedLocationDao,
    private val appSessionDao: CachedAppSessionDao,
    private val childStatusDao: CachedChildStatusDao,
    private val remoteSource: SupabaseDataSource,
    private val dataStore: ParentDataStore,
    private val retryManager: RetryManager
) {
    companion object {
        private const val TAG = "UltimateSyncManager"
        private const val TTL_DAYS_MS = 30L * 24 * 60 * 60 * 1000L // 30 days TTL
        private const val LRU_MAX_RECORDS = 1000
    }

    suspend fun syncChildData(childId: String): Result<Unit> = runCatching {
        Log.d(TAG, "Starting UltimateSync for childId=$childId")
        val now = System.currentTimeMillis()
        val lastSyncTs = dataStore.getLastSyncTimestamp(childId)

        // 1. Fetch and cache messages
        runCatching {
            val (remoteMessages, _) = retryManager.executeWithRetry {
                remoteSource.getMessages(childId = childId, startAfter = 0, limit = 100)
            }
            val freshMessages = if (lastSyncTs > 0) remoteMessages.filter { it.timestamp >= lastSyncTs } else remoteMessages
            if (freshMessages.isNotEmpty()) {
                messageDao.insertAll(freshMessages.map { it.toEntity(childId) })
            }
        }.onFailure { Log.e(TAG, "Error syncing messages: ${it.message}") }

        // 2. Fetch and cache alerts
        runCatching {
            val alerts = mutableListOf<com.safenest.parent.data.models.Alert>()
            retryManager.executeWithRetry {
                remoteSource.observeAlerts(childId).collect { alerts.addAll(it) }
            }
            if (alerts.isNotEmpty()) {
                alertDao.insertAll(alerts.map { it.toEntity(childId) })
            }
        }.onFailure { Log.e(TAG, "Error syncing alerts: ${it.message}") }

        // 3. Fetch and cache locations
        runCatching {
            val locations = retryManager.executeWithRetry {
                remoteSource.getLocationHistory(childId, now - 7 * 86400000L, now)
            }
            if (locations.isNotEmpty()) {
                locationDao.insertAll(locations.map { it.toEntity(childId) })
            }
        }.onFailure { Log.e(TAG, "Error syncing locations: ${it.message}") }

        // 4. Fetch and cache app sessions
        runCatching {
            val startOfDay = getStartOfDay(now)
            val sessions = retryManager.executeWithRetry {
                remoteSource.getAppSessionsForDate(childId, startOfDay, now)
            }
            if (sessions.isNotEmpty()) {
                appSessionDao.insertAll(sessions.map { it.toEntity(childId) })
            }
        }.onFailure { Log.e(TAG, "Error syncing app sessions: ${it.message}") }

        // 5. Eviction Policy: TTL & LRU Truncation
        val ttlCutoff = now - TTL_DAYS_MS
        runCatching {
            messageDao.pruneOldMessages(ttlCutoff)
            locationDao.pruneOldLocations(ttlCutoff)
            alertDao.pruneOldAlerts(ttlCutoff)
            appSessionDao.pruneOldAppSessions(ttlCutoff)

            messageDao.pruneLru(LRU_MAX_RECORDS)
            locationDao.pruneLru(LRU_MAX_RECORDS)
            alertDao.pruneLru(LRU_MAX_RECORDS)
            appSessionDao.pruneLru(LRU_MAX_RECORDS)
        }.onFailure { Log.e(TAG, "Error executing TTL & LRU eviction: ${it.message}") }

        // 6. Update Sync Checkpoints
        dataStore.setLastSyncTimestamp(childId, now)
        dataStore.setLastUltimateSyncTimestamp(childId, now)
        Log.d(TAG, "Completed UltimateSync for childId=$childId")
    }
}
