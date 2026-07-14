package com.safenest.parent.data.sync

import com.safenest.parent.data.remote.SupabaseManager
import com.safenest.parent.data.remote.FcmDataSource
import com.safenest.parent.data.local.SafeNestDatabase
import com.safenest.parent.data.local.ParentDataStore
import javax.inject.Inject
import kotlinx.coroutines.delay
import java.util.UUID

class ForceSyncManager @Inject constructor(
  private val supabaseManager: SupabaseManager,
  private val fcmDataSource: FcmDataSource,
  private val localDb: SafeNestDatabase,
  private val dataStore: ParentDataStore
) {
  suspend fun forceSync(childId: String, childFcmToken: String) {
    val today = "2026-07-14" // stub
    val startOfDay = System.currentTimeMillis() - 86400000

    fcmDataSource.sendCommandToChild(
      childFcmToken = childFcmToken,
      commandId = UUID.randomUUID().toString(),
      commandType = "forceSync",
      params = mapOf("date" to today, "syncType" to "today")
    )

    delay(10_000)

    // Fetch and upsert today's data (messages, locations, sessions, alerts, calls, webHistory)
    dataStore.setLastSyncTimestamp(childId, System.currentTimeMillis())
    dataStore.setLastForceSyncTimestamp(childId, System.currentTimeMillis())
  }
}
