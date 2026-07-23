package com.safenest.parent.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.safenest.parent.data.local.entities.CachedMasterLogEntity

@Dao
interface CachedMasterLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<CachedMasterLogEntity>)

    @Query("SELECT * FROM cached_master_logs WHERE childId = :childId ORDER BY timestamp DESC LIMIT :limit OFFSET :offset")
    suspend fun getLogsPaged(childId: String, limit: Int, offset: Int): List<CachedMasterLogEntity>

    @Query("SELECT * FROM cached_master_logs WHERE childId = :childId AND category = :category ORDER BY timestamp DESC LIMIT :limit OFFSET :offset")
    suspend fun getLogsByCategoryPaged(childId: String, category: String, limit: Int, offset: Int): List<CachedMasterLogEntity>

    @Query("DELETE FROM cached_master_logs WHERE childId = :childId AND timestamp < :cutoffTimestamp")
    suspend fun pruneOldLogs(childId: String, cutoffTimestamp: Long)

    @Query("DELETE FROM cached_master_logs WHERE childId = :childId AND id NOT IN (SELECT id FROM cached_master_logs WHERE childId = :childId ORDER BY timestamp DESC LIMIT :maxRecords)")
    suspend fun pruneLru(childId: String, maxRecords: Int = 2000)

    @Query("DELETE FROM cached_master_logs WHERE childId = :childId")
    suspend fun deleteForChild(childId: String)

    @Query("DELETE FROM cached_master_logs")
    suspend fun deleteAll()
}
