package com.safenest.parent.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.safenest.parent.data.local.dao.*
import com.safenest.parent.data.local.entities.*

@Database(
    entities = [
        CachedMessageEntity::class,
        CachedLocationEntity::class,
        CachedAlertEntity::class,
        CachedAppSessionEntity::class,
        CachedReportEntity::class,
        CachedChildStatusEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SafeNestDatabase : RoomDatabase() {
    abstract fun cachedMessageDao(): CachedMessageDao
    abstract fun cachedLocationDao(): CachedLocationDao
    abstract fun cachedAlertDao(): CachedAlertDao
    abstract fun cachedAppSessionDao(): CachedAppSessionDao
    abstract fun cachedReportDao(): CachedReportDao
    abstract fun cachedChildStatusDao(): CachedChildStatusDao
}