package com.safenest.parent.data.sync

import com.safenest.parent.data.remote.SupabaseManager
import com.safenest.parent.data.local.SafeNestDatabase
import com.safenest.parent.data.local.ParentDataStore
import javax.inject.Inject

class PullToRefreshSync @Inject constructor(
  private val supabaseManager: SupabaseManager,
  private val localDb: SafeNestDatabase,
  private val dataStore: ParentDataStore
) {
  suspend fun syncRemaining(childId: String) {
    val now = System.currentTimeMillis()
    dataStore.setLastSyncTimestamp(childId, now)
  }
}
