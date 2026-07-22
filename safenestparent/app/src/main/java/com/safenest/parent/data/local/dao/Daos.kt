package com.safenest.parent.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.safenest.parent.data.local.entities.CachedAlertEntity
import com.safenest.parent.data.local.entities.CachedAppSessionEntity
import com.safenest.parent.data.local.entities.CachedLocationEntity
import com.safenest.parent.data.local.entities.CachedMessageEntity
import com.safenest.parent.data.local.entities.CachedReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedMessageDao {
    @Query("SELECT * FROM messages WHERE childId = :childId OR childId = '' ORDER BY timestamp DESC LIMIT :limit")
    fun observeMessages(childId: String, limit: Int = 100): Flow<List<CachedMessageEntity>>

    @Query("SELECT * FROM messages ORDER BY timestamp DESC")
    suspend fun getAll(): List<CachedMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<CachedMessageEntity>)

    @Query("DELETE FROM messages")
    suspend fun deleteAll()

    @Query("DELETE FROM messages WHERE timestamp < :thresholdTimestamp")
    suspend fun pruneOldMessages(thresholdTimestamp: Long)

    @Query("DELETE FROM messages WHERE id NOT IN (SELECT id FROM messages ORDER BY timestamp DESC LIMIT :maxRecords)")
    suspend fun pruneLru(maxRecords: Int = 1000)
}

@Dao
interface CachedLocationDao {
    @Query("SELECT * FROM locations WHERE childId = :childId OR childId = '' ORDER BY timestamp DESC LIMIT :limit")
    fun observeLocations(childId: String, limit: Int = 100): Flow<List<CachedLocationEntity>>

    @Query("SELECT * FROM locations ORDER BY timestamp DESC")
    suspend fun getAll(): List<CachedLocationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(locations: List<CachedLocationEntity>)

    @Query("DELETE FROM locations")
    suspend fun deleteAll()

    @Query("DELETE FROM locations WHERE timestamp < :thresholdTimestamp")
    suspend fun pruneOldLocations(thresholdTimestamp: Long)

    @Query("DELETE FROM locations WHERE id NOT IN (SELECT id FROM locations ORDER BY timestamp DESC LIMIT :maxRecords)")
    suspend fun pruneLru(maxRecords: Int = 1000)
}

@Dao
interface CachedAlertDao {
    @Query("SELECT * FROM alerts WHERE childId = :childId OR childId = '' ORDER BY timestamp DESC LIMIT :limit")
    fun observeAlerts(childId: String, limit: Int = 100): Flow<List<CachedAlertEntity>>

    @Query("SELECT * FROM alerts ORDER BY timestamp DESC")
    suspend fun getAll(): List<CachedAlertEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(alerts: List<CachedAlertEntity>)

    @Query("DELETE FROM alerts")
    suspend fun deleteAll()

    @Query("DELETE FROM alerts WHERE timestamp < :thresholdTimestamp")
    suspend fun pruneOldAlerts(thresholdTimestamp: Long)

    @Query("DELETE FROM alerts WHERE id NOT IN (SELECT id FROM alerts ORDER BY timestamp DESC LIMIT :maxRecords)")
    suspend fun pruneLru(maxRecords: Int = 1000)
}

@Dao
interface CachedAppSessionDao {
    @Query("SELECT * FROM app_sessions WHERE childId = :childId OR childId = '' ORDER BY startTime DESC LIMIT :limit")
    fun observeAppSessions(childId: String, limit: Int = 100): Flow<List<CachedAppSessionEntity>>

    @Query("SELECT * FROM app_sessions ORDER BY startTime DESC")
    suspend fun getAll(): List<CachedAppSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<CachedAppSessionEntity>)

    @Query("DELETE FROM app_sessions")
    suspend fun deleteAll()

    @Query("DELETE FROM app_sessions WHERE startTime < :thresholdTimestamp")
    suspend fun pruneOldAppSessions(thresholdTimestamp: Long)

    @Query("DELETE FROM app_sessions WHERE id NOT IN (SELECT id FROM app_sessions ORDER BY startTime DESC LIMIT :maxRecords)")
    suspend fun pruneLru(maxRecords: Int = 1000)
}

@Dao
interface CachedReportDao {
    @Query("SELECT * FROM reports WHERE childId = :childId OR childId = '' ORDER BY date DESC")
    fun observeReports(childId: String): Flow<List<CachedReportEntity>>

    @Query("SELECT * FROM reports ORDER BY date DESC")
    suspend fun getAll(): List<CachedReportEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reports: List<CachedReportEntity>)

    @Query("DELETE FROM reports")
    suspend fun deleteAll()
}

@Dao
interface CachedGeofenceDao {
    @Query("SELECT * FROM geofences WHERE childId = :childId OR childId = '' ORDER BY name ASC")
    fun observeGeofences(childId: String): Flow<List<com.safenest.parent.data.local.entities.CachedGeofenceEntity>>

    @Query("SELECT * FROM geofences WHERE childId = :childId OR childId = '' ORDER BY name ASC")
    suspend fun getGeofencesForChild(childId: String): List<com.safenest.parent.data.local.entities.CachedGeofenceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(geofences: List<com.safenest.parent.data.local.entities.CachedGeofenceEntity>)

    @Query("DELETE FROM geofences WHERE childId = :childId")
    suspend fun deleteForChild(childId: String)

    @Query("DELETE FROM geofences")
    suspend fun deleteAll()
}

@Dao
interface QueuedMutationDao {
    @Query("SELECT * FROM queued_mutations WHERE status = 'PENDING' ORDER BY timestamp ASC")
    suspend fun getPendingMutations(): List<com.safenest.parent.data.local.entities.QueuedMutationEntity>

    @Query("SELECT * FROM queued_mutations ORDER BY timestamp DESC")
    fun observeAllMutations(): Flow<List<com.safenest.parent.data.local.entities.QueuedMutationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mutation: com.safenest.parent.data.local.entities.QueuedMutationEntity)

    @Query("DELETE FROM queued_mutations WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE queued_mutations SET status = :status, retryCount = :retryCount WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, retryCount: Int)
}