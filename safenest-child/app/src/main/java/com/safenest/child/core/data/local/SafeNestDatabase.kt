package com.safenest.child.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.safenest.child.core.data.local.dao.*
import com.safenest.child.core.data.local.entity.*
import com.safenest.child.vault.data.VaultConfigEntity
import com.safenest.child.vault.data.VaultDao

@Database(
    entities = [
        MessageEntity::class,
        SessionEntity::class,
        LocationEntity::class,
        CallEntity::class,
        WebHistoryEntity::class,
        SearchEntity::class,
        DeviceEventEntity::class,
        ClipboardEntity::class,
        MediaUploadQueueEntity::class,
        SosEventEntity::class,
        MonitoringRecordEntity::class,
        AlertEntity::class,
        KeywordHitEntity::class,
        GeofenceEventEntity::class,
        DailyReportEntity::class,
        VaultConfigEntity::class
    ,
    com.safenest.child.core.data.local.entity.LiveKitMetadataEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SafeNestDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
    abstract fun sessionDao(): SessionDao
    abstract fun locationDao(): LocationDao
    abstract fun callDao(): CallDao
    abstract fun webHistoryDao(): WebHistoryDao
    abstract fun searchDao(): SearchDao
    abstract fun eventDao(): DeviceEventDao
    abstract fun clipboardDao(): ClipboardDao
    abstract fun mediaUploadQueueDao(): MediaUploadQueueDao
    abstract fun sosEventDao(): SosEventDao
    abstract fun monitoringRecordDao(): MonitoringRecordDao
    abstract fun alertDao(): AlertDao
    abstract fun keywordHitDao(): KeywordHitDao
    abstract fun geofenceEventDao(): GeofenceEventDao
    abstract fun dailyReportDao(): DailyReportDao
    abstract fun vaultDao(): VaultDao
    abstract fun liveKitMetadataDao(): LiveKitMetadataDao
}

