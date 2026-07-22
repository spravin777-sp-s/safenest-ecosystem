package com.safenest.child.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.safenest.child.core.data.local.entity.CallEntity
import com.safenest.child.core.data.local.entity.ClipboardEntity
import com.safenest.child.core.data.local.entity.DeviceEventEntity
import com.safenest.child.core.data.local.entity.LocationEntity
import com.safenest.child.core.data.local.entity.MessageEntity
import com.safenest.child.core.data.local.entity.SearchEntity
import com.safenest.child.core.data.local.entity.SessionEntity
import com.safenest.child.core.data.local.entity.WebHistoryEntity
import com.safenest.child.core.data.local.entity.MediaUploadQueueEntity
import com.safenest.child.core.data.local.entity.SosEventEntity
import com.safenest.child.core.data.local.entity.MonitoringRecordEntity
import com.safenest.child.core.data.local.entity.AlertEntity
import com.safenest.child.core.data.local.entity.KeywordHitEntity
import com.safenest.child.core.data.local.entity.GeofenceEventEntity
import com.safenest.child.core.data.local.entity.DailyReportEntity

@Dao
interface MessageDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(message: MessageEntity): Long

    @Query("SELECT * FROM messages WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<MessageEntity>

    @Query("UPDATE messages SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    
    @Query("SELECT * FROM messages WHERE timestamp >= :startOfDay AND timestamp < :endOfDay")
    suspend fun getMessagesBetween(startOfDay: Long, endOfDay: Long): List<MessageEntity>

    @Query("SELECT * FROM messages ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<MessageEntity>>

    @Query("DELETE FROM messages WHERE isUploaded = 1 AND timestamp < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
}

@Dao
interface SessionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(session: SessionEntity): Long

    @Query("SELECT * FROM app_sessions WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<SessionEntity>

    @Query("UPDATE app_sessions SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    
    @Query("SELECT SUM(durationSeconds) FROM app_sessions WHERE childId = :childId AND startTime >= :dayStart AND startTime < :dayEnd")
    suspend fun getDailyUsage(childId: String, dayStart: Long, dayEnd: Long): Long?

    @Query("SELECT SUM(durationSeconds) FROM app_sessions WHERE childId = :childId AND packageName = :packageName AND startTime >= :dayStart AND startTime < :dayEnd")
    suspend fun getAppDailyUsage(childId: String, packageName: String, dayStart: Long, dayEnd: Long): Long?

    @Query("SELECT * FROM app_sessions WHERE startTime >= :startOfDay AND startTime < :endOfDay")
    suspend fun getSessionsBetween(startOfDay: Long, endOfDay: Long): List<SessionEntity>

    @Query("SELECT * FROM app_sessions ORDER BY startTime DESC")
    fun getAllFlow(): Flow<List<SessionEntity>>

    @Query("DELETE FROM app_sessions WHERE isUploaded = 1 AND startTime < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
}

@Dao
interface LocationDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(location: LocationEntity): Long

    @Query("SELECT * FROM locations WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<LocationEntity>

    @Query("UPDATE locations SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    
    @Query("SELECT id FROM locations ORDER BY id DESC LIMIT 1")
    suspend fun getLastId(): Long

    @Query("UPDATE locations SET address = :address WHERE id = :id")
    suspend fun updateAddress(id: Long, address: String)

    @Query("SELECT * FROM locations ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatest(): LocationEntity?

    @Query("SELECT * FROM locations WHERE timestamp >= :startOfDay AND timestamp < :endOfDay")
    suspend fun getLocationsBetween(startOfDay: Long, endOfDay: Long): List<LocationEntity>

    @Query("SELECT * FROM locations ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<LocationEntity>>

    @Query("DELETE FROM locations WHERE isUploaded = 1 AND timestamp < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
}

@Dao
interface CallDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(call: CallEntity): Long

    @Query("SELECT * FROM calls WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<CallEntity>

    @Query("UPDATE calls SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    
    @Query("SELECT * FROM calls WHERE contactNumber = :number")
    suspend fun getCallsByNumber(number: String): List<CallEntity>

    @Query("SELECT * FROM calls WHERE startTime >= :startOfDay AND startTime < :endOfDay")
    suspend fun getCallsBetween(startOfDay: Long, endOfDay: Long): List<CallEntity>

    @Query("SELECT * FROM calls ORDER BY startTime DESC")
    fun getAllFlow(): Flow<List<CallEntity>>

    @Query("DELETE FROM calls WHERE isUploaded = 1 AND startTime < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
}

@Dao
interface WebHistoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: WebHistoryEntity): Long

    @Query("SELECT * FROM web_history WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<WebHistoryEntity>

    @Query("UPDATE web_history SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    
    @Query("SELECT * FROM web_history WHERE timestamp >= :startOfDay AND timestamp < :endOfDay")
    suspend fun getEntriesBetween(startOfDay: Long, endOfDay: Long): List<WebHistoryEntity>

    @Query("SELECT * FROM web_history ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<WebHistoryEntity>>

    @Query("DELETE FROM web_history WHERE isUploaded = 1 AND timestamp < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
}

@Dao
interface SearchDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(search: SearchEntity): Long

    @Query("SELECT * FROM searches WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<SearchEntity>

    @Query("UPDATE searches SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    
    @Query("SELECT * FROM searches ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<SearchEntity>>

    @Query("DELETE FROM searches WHERE isUploaded = 1 AND timestamp < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
}

@Dao
interface DeviceEventDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(event: DeviceEventEntity): Long

    @Query("SELECT * FROM device_events WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<DeviceEventEntity>

    @Query("UPDATE device_events SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    
    @Query("SELECT * FROM device_events ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<DeviceEventEntity>>

    @Query("DELETE FROM device_events WHERE isUploaded = 1 AND timestamp < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
}

@Dao
interface ClipboardDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(clip: ClipboardEntity): Long

    @Query("SELECT * FROM clipboard WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<ClipboardEntity>

    @Query("UPDATE clipboard SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    
    @Query("SELECT * FROM clipboard ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<ClipboardEntity>>

    @Query("DELETE FROM clipboard WHERE isUploaded = 1 AND timestamp < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
}

@Dao
interface MediaUploadQueueDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: MediaUploadQueueEntity): Long

    @Query("SELECT * FROM media_upload_queue WHERE isUploaded = 0")
    suspend fun getPendingUploads(): List<MediaUploadQueueEntity>

    @Update
    suspend fun update(entry: MediaUploadQueueEntity)

    
    @Query("SELECT * FROM media_upload_queue ORDER BY id DESC")
    fun getAllFlow(): Flow<List<MediaUploadQueueEntity>>
}

@Dao
interface SosEventDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(event: SosEventEntity): Long

    @Query("SELECT * FROM sos_events WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<SosEventEntity>

    @Query("UPDATE sos_events SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    @Query("SELECT * FROM sos_events ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<SosEventEntity>>

    @Query("DELETE FROM sos_events WHERE isUploaded = 1 AND timestamp < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
}

@Dao
interface MonitoringRecordDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(record: MonitoringRecordEntity): Long

    @Query("SELECT * FROM monitoring_records WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<MonitoringRecordEntity>

    @Query("UPDATE monitoring_records SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    @Query("UPDATE monitoring_records SET status = :status, fileUrl = :fileUrl, fileSize = :fileSize, durationMs = :durationMs, errorMessage = :errorMessage WHERE recordId = :recordId")
    suspend fun updateRecordStatus(
        recordId: String,
        status: String,
        fileUrl: String?,
        fileSize: Long?,
        durationMs: Long?,
        errorMessage: String?
    )

    @Query("SELECT * FROM monitoring_records ORDER BY id DESC")
    fun getAllFlow(): Flow<List<MonitoringRecordEntity>>

    @Query("DELETE FROM monitoring_records WHERE isUploaded = 1 AND scheduledAt < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
}

@Dao
interface AlertDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(alert: AlertEntity): Long

    @Query("SELECT * FROM alerts WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<AlertEntity>

    @Query("UPDATE alerts SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    @Query("SELECT * FROM alerts ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<AlertEntity>>

    @Query("DELETE FROM alerts WHERE isUploaded = 1 AND timestamp < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
}

@Dao
interface KeywordHitDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(hit: KeywordHitEntity): Long

    @Query("SELECT * FROM keyword_hits WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<KeywordHitEntity>

    @Query("UPDATE keyword_hits SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    @Query("SELECT * FROM keyword_hits ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<KeywordHitEntity>>

    @Query("DELETE FROM keyword_hits WHERE isUploaded = 1 AND timestamp < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
}

@Dao
interface GeofenceEventDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(event: GeofenceEventEntity): Long

    @Query("SELECT * FROM geofence_events WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<GeofenceEventEntity>

    @Query("UPDATE geofence_events SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    @Query("SELECT * FROM geofence_events ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<GeofenceEventEntity>>

    @Query("DELETE FROM geofence_events WHERE isUploaded = 1 AND timestamp < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
}

@Dao
interface DailyReportDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(report: DailyReportEntity): Long

    @Query("SELECT * FROM daily_reports WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<DailyReportEntity>

    @Query("UPDATE daily_reports SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    @Query("DELETE FROM daily_reports WHERE isUploaded = 1 AND :threshold >= 0")
    suspend fun deleteOldRecords(threshold: Long)
}

@Dao
interface LiveKitMetadataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(metadata: com.safenest.child.core.data.local.entity.LiveKitMetadataEntity)

    @Query("SELECT * FROM livekit_metadata ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatest(): com.safenest.child.core.data.local.entity.LiveKitMetadataEntity?
    
    @Query("DELETE FROM livekit_metadata WHERE timestamp < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
}
