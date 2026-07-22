package com.safenest.parent.data.repository

import com.safenest.parent.data.cache.ParentCacheEngine
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.local.dao.*
import com.safenest.parent.data.local.entities.*
import com.safenest.parent.data.models.*
import com.safenest.parent.data.network.RetryManager
import com.safenest.parent.data.remote.SupabaseDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessageRepository @Inject constructor(
    private val messageDao: CachedMessageDao,
    private val remoteSource: SupabaseDataSource,
    private val dataStore: ParentDataStore,
    private val retryManager: RetryManager
) {
    fun getMessagesStream(childId: String, limit: Int = 100): Flow<List<Message>> {
        return messageDao.observeMessages(childId, limit)
            .map { entities -> entities.map { it.toDomainModel() } }
    }

    suspend fun syncRemoteMessages(childId: String): Result<Unit> = runCatching {
        val remoteMessages = retryManager.executeWithRetry {
            val (list, _) = remoteSource.getMessages(childId = childId, startAfter = 0, limit = 100)
            list
        }
        if (remoteMessages.isNotEmpty()) {
            messageDao.insertAll(remoteMessages.map { it.toEntity(childId) })
            val maxTs = remoteMessages.maxOf { it.timestamp }
            dataStore.setLastSyncTimestamp(childId, maxTs)
        }
    }
}
}

@Singleton
class AlertRepository @Inject constructor(
    private val alertDao: CachedAlertDao,
    private val remoteSource: SupabaseDataSource,
    private val dataStore: ParentDataStore,
    private val retryManager: RetryManager,
    private val cacheEngine: ParentCacheEngine
) {
    fun getAlertsStream(childId: String, limit: Int = 100): Flow<List<Alert>> {
        return alertDao.observeAlerts(childId, limit)
            .map { entities -> entities.map { it.toDomainModel() } }
    }

    suspend fun getCachedAlerts(childId: String): List<Alert> {
        return cacheEngine.getAlerts(childId)
    }

    suspend fun syncRemoteAlerts(childId: String): Result<Unit> = runCatching {
        val remoteAlerts = retryManager.executeWithRetry {
            val list = mutableListOf<Alert>()
            remoteSource.observeAlerts(childId).collect { alerts ->
                list.addAll(alerts)
            }
            list
        }
        if (remoteAlerts.isNotEmpty()) {
            cacheEngine.putAlerts(childId, remoteAlerts)
        }
    }
}

@Singleton
class LocationRepository @Inject constructor(
    private val locationDao: CachedLocationDao,
    private val remoteSource: SupabaseDataSource,
    private val dataStore: ParentDataStore,
    private val retryManager: RetryManager,
    private val cacheEngine: ParentCacheEngine
) {
    fun getLocationsStream(childId: String, limit: Int = 100): Flow<List<LocationPoint>> {
        return locationDao.observeLocations(childId, limit)
            .map { entities -> entities.map { it.toDomainModel() } }
    }

    suspend fun getCachedLocations(childId: String): List<LocationPoint> {
        return cacheEngine.getLocations(childId)
    }

    suspend fun syncRemoteLocations(childId: String): Result<Unit> = runCatching {
        val endTs = System.currentTimeMillis()
        val startTs = endTs - 7 * 86400000L
        val remoteLocations = retryManager.executeWithRetry {
            remoteSource.getLocationHistory(childId, startTs, endTs)
        }
        if (remoteLocations.isNotEmpty()) {
            cacheEngine.putLocations(childId, remoteLocations)
        }
    }
}

@Singleton
class AppSessionRepository @Inject constructor(
    private val appSessionDao: CachedAppSessionDao,
    private val remoteSource: SupabaseDataSource,
    private val dataStore: ParentDataStore,
    private val retryManager: RetryManager
) {
    fun getAppSessionsStream(childId: String, limit: Int = 100): Flow<List<AppSession>> {
        return appSessionDao.observeAppSessions(childId, limit)
            .map { entities -> entities.map { it.toDomainModel() } }
    }

    suspend fun syncRemoteAppSessions(childId: String): Result<Unit> = runCatching {
        val endTs = System.currentTimeMillis()
        val startTs = com.safenest.parent.data.models.getStartOfDay(endTs)
        val remoteSessions = retryManager.executeWithRetry {
            remoteSource.getAppSessionsForDate(childId, startTs, endTs + 86400000L)
        }
        if (remoteSessions.isNotEmpty()) {
            appSessionDao.insertAll(remoteSessions.map { it.toEntity(childId) })
        }
    }
}

@Singleton
class ChildStatusRepository @Inject constructor(
    private val childStatusDao: CachedChildStatusDao,
    private val remoteSource: SupabaseDataSource,
    private val retryManager: RetryManager
) {
    fun observeChildStatus(childId: String): Flow<ChildStatus?> {
        return childStatusDao.observeChildStatus(childId)
            .map { entity -> entity?.toDomainModel() }
    }

    suspend fun syncChildStatus(childId: String): Result<Unit> = runCatching {
        val status = retryManager.executeWithRetry {
            var fetchedStatus: ChildStatus? = null
            remoteSource.observeLiveStatus(childId).collect { s ->
                fetchedStatus = s
            }
            fetchedStatus
        }
        status?.let {
            childStatusDao.insertChildStatus(it.toEntity(childId))
        }
    }
}
