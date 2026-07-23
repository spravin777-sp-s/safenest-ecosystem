package com.safenest.parent.workers

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.sync.ParentSyncQueue
import com.safenest.parent.data.sync.UltimateSyncManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ParentSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val dataStore: ParentDataStore,
    private val syncQueue: ParentSyncQueue,
    private val ultimateSyncManager: UltimateSyncManager
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "ParentSyncWorker"
    }

    override suspend fun doWork(): Result {
        Log.d(TAG, "Starting ParentSyncWorker execution attempt #${runAttemptCount + 1}")
        return try {
            val childId = dataStore.getActiveChildId()
            if (childId.isNotEmpty()) {
                // 1. Replay any pending offline mutations
                syncQueue.replayPendingMutations()

                // 2. Execute full background cache sync
                ultimateSyncManager.syncChildData(childId)
            }
            Log.d(TAG, "ParentSyncWorker completed successfully")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "ParentSyncWorker attempt failed", e)
            if (runAttemptCount < 5) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}
