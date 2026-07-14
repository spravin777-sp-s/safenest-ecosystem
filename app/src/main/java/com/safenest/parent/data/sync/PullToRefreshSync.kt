package com.safenest.parent.data.sync

import com.safenest.parent.data.remote.SupabaseManager
import com.safenest.parent.data.local.ParentLocalDatabase
import com.safenest.parent.data.local.ParentDataStore
import javax.inject.Inject
import kotlinx.coroutines.delay

class PullToRefreshSync @Inject constructor(
  private val supabaseManager: SupabaseManager,
  private val localDb: ParentLocalDatabase,
  private val dataStore: ParentDataStore
) {
  suspend fun syncRemaining(childId: String) {
    val lastSyncTime = dataStore.getLastSyncTimestamp(childId)
    val now = System.currentTimeMillis()

    syncNewMessages(childId, lastSyncTime)
    syncNewAlerts(childId, lastSyncTime)
    syncNewLocations(childId, lastSyncTime)
    syncNewAppSessions(childId, lastSyncTime)
    syncNewCalls(childId, lastSyncTime)

    dataStore.setLastSyncTimestamp(childId, now)
  }

  private suspend fun syncNewMessages(childId: String, since: Long) {
      // Logic from prompt
      // val newMessages = supabaseManager.primary.from("messages").select().eq("child_id", childId).gt("created_at", formatTimestamp(since)).order("created_at", ascending = false).limit(100).decodeList<MessageRow>()
      // newMessages.forEach { msg -> localDb.messageDao().upsert(msg.toEntity()) }
  }
  
  private suspend fun syncNewAlerts(childId: String, since: Long) {}
  private suspend fun syncNewLocations(childId: String, since: Long) {}
  private suspend fun syncNewAppSessions(childId: String, since: Long) {}
  private suspend fun syncNewCalls(childId: String, since: Long) {}
}
