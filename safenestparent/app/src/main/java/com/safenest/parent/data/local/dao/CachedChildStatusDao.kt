package com.safenest.parent.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.safenest.parent.data.local.entities.CachedChildStatusEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedChildStatusDao {
    @Query("SELECT * FROM child_status WHERE childId = :childId")
    fun observeChildStatus(childId: String): Flow<CachedChildStatusEntity?>

    @Query("SELECT * FROM child_status WHERE childId = :childId")
    suspend fun getChildStatus(childId: String): CachedChildStatusEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChildStatus(status: CachedChildStatusEntity)

    @Query("DELETE FROM child_status")
    suspend fun clearAll()
}
