package com.safenest.parent.di

import android.content.Context
import androidx.room.Room
import com.safenest.parent.data.local.SafeNestDatabase
import com.safenest.parent.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SafeNestDatabase {
        return Room.databaseBuilder(
            context,
            SafeNestDatabase::class.java,
            "safenest_parent_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideMessageDao(db: SafeNestDatabase): CachedMessageDao = db.cachedMessageDao()

    @Provides
    fun provideLocationDao(db: SafeNestDatabase): CachedLocationDao = db.cachedLocationDao()

    @Provides
    fun provideAlertDao(db: SafeNestDatabase): CachedAlertDao = db.cachedAlertDao()

    @Provides
    fun provideAppSessionDao(db: SafeNestDatabase): CachedAppSessionDao = db.cachedAppSessionDao()

    @Provides
    fun provideReportDao(db: SafeNestDatabase): CachedReportDao = db.cachedReportDao()

    @Provides
    fun provideChildStatusDao(db: SafeNestDatabase): com.safenest.parent.data.local.dao.CachedChildStatusDao = db.cachedChildStatusDao()

    @Provides
    fun provideGeofenceDao(db: SafeNestDatabase): CachedGeofenceDao = db.cachedGeofenceDao()

    @Provides
    fun provideQueuedMutationDao(db: SafeNestDatabase): QueuedMutationDao = db.queuedMutationDao()

    @Provides
    fun provideCachedMasterLogDao(db: SafeNestDatabase): CachedMasterLogDao = db.cachedMasterLogDao()
}