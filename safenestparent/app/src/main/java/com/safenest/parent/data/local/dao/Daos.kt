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

@Dao
interface CachedMessageDao {
    @Query("SELECT * FROM messages ORDER BY timestamp DESC")
    suspend fun getAll(): List<CachedMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<CachedMessageEntity>)

    @Query("DELETE FROM messages")
    suspend fun deleteAll()
}

@Dao
interface CachedLocationDao {
    @Query("SELECT * FROM locations ORDER BY timestamp DESC")
    suspend fun getAll(): List<CachedLocationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(locations: List<CachedLocationEntity>)

    @Query("DELETE FROM locations")
    suspend fun deleteAll()
}

@Dao
interface CachedAlertDao {
    @Query("SELECT * FROM alerts ORDER BY timestamp DESC")
    suspend fun getAll(): List<CachedAlertEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(alerts: List<CachedAlertEntity>)

    @Query("DELETE FROM alerts")
    suspend fun deleteAll()
}

@Dao
interface CachedAppSessionDao {
    @Query("SELECT * FROM app_sessions ORDER BY startTime DESC")
    suspend fun getAll(): List<CachedAppSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<CachedAppSessionEntity>)

    @Query("DELETE FROM app_sessions")
    suspend fun deleteAll()
}

@Dao
interface CachedReportDao {
    @Query("SELECT * FROM reports ORDER BY date DESC")
    suspend fun getAll(): List<CachedReportEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reports: List<CachedReportEntity>)

    @Query("DELETE FROM reports")
    suspend fun deleteAll()
}