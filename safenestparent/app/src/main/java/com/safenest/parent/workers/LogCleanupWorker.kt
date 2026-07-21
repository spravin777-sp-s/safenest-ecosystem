package com.safenest.parent.workers

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.safenest.parent.data.local.ParentDataStore
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.File

@HiltWorker
class LogCleanupWorker @AssistedInject constructor(
  @Assisted context: Context,
  @Assisted workerParams: WorkerParameters,
  private val dataStore: ParentDataStore
) : CoroutineWorker(context, workerParams) {

  companion object {
    private const val TAG = "LogCleanupWorker"
    private const val MAX_TILE_CACHE_SIZE_MB = 50L * 1024 * 1024 // 50 MB
  }

  override suspend fun doWork(): Result {
    return try {
      // Clean up OSMDroid tile cache if it exceeds 50MB
      val tileCacheDir = File(applicationContext.cacheDir, "osmdroid")
      if (tileCacheDir.exists()) {
        val totalSize = tileCacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        if (totalSize > MAX_TILE_CACHE_SIZE_MB) {
          val sortedFiles = tileCacheDir.listFiles()
            ?.filter { it.isFile }
            ?.sortedBy { it.lastModified() } ?: emptyList()

          var freed = 0L
          for (file in sortedFiles) {
            if (freed >= totalSize - MAX_TILE_CACHE_SIZE_MB) break
            freed += file.length()
            file.delete()
          }
          Log.d(TAG, "Cleaned ${(freed / 1024 / 1024)}MB from tile cache")
        }
      }

      Log.d(TAG, "Log cleanup completed")
      Result.success()
    } catch (e: Exception) {
      Log.e(TAG, "Log cleanup failed", e)
      Result.success()
    }
  }
}
