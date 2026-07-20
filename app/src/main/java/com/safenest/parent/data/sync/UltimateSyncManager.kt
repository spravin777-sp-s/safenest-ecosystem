package com.safenest.parent.data.sync

import com.safenest.parent.data.remote.SupabaseManager
import com.safenest.parent.data.remote.FcmDataSource
import com.safenest.parent.data.local.SafeNestDatabase
import com.safenest.parent.data.local.ParentDataStore
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.delay
import java.util.UUID
import io.github.jan.supabase.realtime.realtime
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.PostgresAction
import kotlinx.coroutines.async

data class UltimateSyncProgress(
  val isRunning: Boolean = false,
  val step: String = "",
  val percent: Int = 0,
  val totalSynced: Int = 0
)

class UltimateSyncManager @Inject constructor(
  private val supabaseManager: SupabaseManager,
  private val fcmDataSource: FcmDataSource,
  private val localDb: SafeNestDatabase,
  private val dataStore: ParentDataStore
) {
  private val _progress = MutableStateFlow(UltimateSyncProgress())
  val progress = _progress.asStateFlow()

  suspend fun ultimateSync(childId: String, childFcmToken: String) {
    _progress.value = UltimateSyncProgress(isRunning = true, step = "Starting...")

    val channel = supabaseManager.primaryClient.channel("sync_$childId")
    val statusFlow = channel.postgresChangeFlow<PostgresAction.Insert>(
        schema = "public"
    ) {
        table = "sync_logs"
        filter("child_id", io.github.jan.supabase.realtime.FilterOperator.EQ, childId)
    }

    try {
        // Subscribe before sending FCM to prevent race conditions.
        // Use blockUntilSubscribed = false for poor 3G networks to not block the main flow.
        channel.subscribe(blockUntilSubscribed = false)
    } catch (e: Exception) {
        // Ignored
    }

    
    val syncDeferred = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).async {
        statusFlow.first()
    }

    fcmDataSource.sendCommandToChild(

      childFcmToken = childFcmToken,
      commandId = UUID.randomUUID().toString(),
      commandType = "ultimateSync",
      params = mapOf("syncType" to "all")
    )

    _progress.value = _progress.value.copy(step = "Uploading from child...", percent = 10)
    
    try {
      kotlinx.coroutines.withTimeout(60_000L) {
        syncDeferred.await()
      }
    } catch(e: kotlinx.coroutines.TimeoutCancellationException) {
      // Ignored for now, fallback to completion
    } finally {
      channel.unsubscribe()
    }

    _progress.value = UltimateSyncProgress(isRunning = false, step = "Complete", percent = 100)
    dataStore.setLastUltimateSyncTimestamp(childId, System.currentTimeMillis())
  }
}
