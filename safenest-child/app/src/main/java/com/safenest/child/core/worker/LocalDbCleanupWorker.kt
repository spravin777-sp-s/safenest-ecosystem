package com.safenest.child.core.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.safenest.child.core.data.local.SafeNestDatabase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class LocalDbCleanupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val db: SafeNestDatabase
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // DATA RETENTION POLICY: All monitoring data is stored PERMANENTLY in the local
        // Room database. No automatic deletion is performed. Data is only removed when
        // the user explicitly clears app data or uninstalls the app.
        // This worker is intentionally a NO-OP to preserve all vault data forever.
        Log.d(TAG, "LocalDbCleanupWorker: Permanent retention mode — no data deleted.")
        return Result.success()
    }

    companion object {
        private const val TAG = "LocalDbCleanupWorker"
    }
}
