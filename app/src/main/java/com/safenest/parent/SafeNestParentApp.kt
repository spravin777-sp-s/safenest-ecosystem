package com.safenest.parent

import com.safenest.child.schedule.ScheduleChangeListener
import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.workers.BackgroundSyncWorker
import com.safenest.parent.workers.LogCleanupWorker
import dagger.hilt.android.HiltAndroidApp
import org.osmdroid.config.Configuration
import java.io.File
import java.util.concurrent.TimeUnit

import com.safenest.parent.data.repository.schedule.ScheduleRepository
import javax.inject.Inject

@HiltAndroidApp
class SafeNestParentApp : Application() {
    
    @Inject lateinit var repo: ScheduleRepository

  override fun onCreate() {
    super.onCreate()
        ScheduleChangeListener.start(this, "default_child_id", repo) // In a real app we would get the active child id

    // Initialize OSMDroid (free maps)
    Configuration.getInstance().apply {
      userAgentValue = packageName
      osmdroidBasePath = filesDir
      osmdroidTileCache = File(cacheDir, "osmdroid")
    }

    // Firebase Crashlytics
    FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true)

    // Schedule background sync
    WorkManager.getInstance(this).enqueueUniquePeriodicWork(
      "background_sync",
      ExistingPeriodicWorkPolicy.KEEP,
      PeriodicWorkRequestBuilder<BackgroundSyncWorker>(30, TimeUnit.MINUTES)
        .setConstraints(Constraints.Builder()
          .setRequiredNetworkType(NetworkType.CONNECTED).build())
        .build()
    )

    // Schedule log cleanup daily
    WorkManager.getInstance(this).enqueueUniquePeriodicWork(
      "log_cleanup",
      ExistingPeriodicWorkPolicy.KEEP,
      PeriodicWorkRequestBuilder<LogCleanupWorker>(1, TimeUnit.DAYS)
        .build()
    )
  }
}