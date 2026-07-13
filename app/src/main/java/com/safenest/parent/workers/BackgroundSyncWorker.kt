package com.safenest.parent.workers

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.remote.FirestoreDataSource
import com.safenest.parent.data.remote.NominatimGeocoder
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class BackgroundSyncWorker @AssistedInject constructor(
  @Assisted context: Context,
  @Assisted params: WorkerParameters,
  private val dataStore: ParentDataStore,
  private val firestoreDataSource: FirestoreDataSource
) : CoroutineWorker(context, params) {

  companion object {
    private const val TAG = "BackgroundSyncWorker"
  }

  override suspend fun doWork(): Result {
    return try {
      val childId = dataStore.getActiveChildId()
      if (childId.isEmpty()) return Result.success()

      // Pre-warm Firestore by fetching child profile (ensures data is accessible)
      firestoreDataSource.observeChildProfile(childId)

      Log.d(TAG, "Background sync completed for child: $childId")
      Result.success()
    } catch (e: Exception) {
      Log.e(TAG, "Background sync failed", e)
      Result.retry()
    }
  }
}