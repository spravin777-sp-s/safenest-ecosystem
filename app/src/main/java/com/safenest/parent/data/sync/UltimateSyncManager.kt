package com.safenest.parent.data.sync

import com.safenest.parent.data.remote.SupabaseManager
import com.safenest.parent.data.repository.FcmRepository
import com.safenest.parent.data.local.ParentLocalDatabase
import com.safenest.parent.data.local.ParentDataStore
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.delay
import java.util.UUID

data class UltimateSyncProgress(
  val isRunning: Boolean = false,
  val step: String = "",
  val percent: Int = 0,
  val totalSynced: Int = 0
)

class UltimateSyncManager @Inject constructor(
  private val supabaseManager: SupabaseManager,
  private val fcmRepository: FcmRepository,
  private val localDb: ParentLocalDatabase,
  private val dataStore: ParentDataStore
) {
  private val _progress = MutableStateFlow(UltimateSyncProgress())
  val progress = _progress.asStateFlow()

  suspend fun ultimateSync(childId: String, childFcmToken: String) {
    _progress.value = UltimateSyncProgress(isRunning = true, step = "Starting...")

    fcmRepository.sendCommandToChild(
      childFcmToken = childFcmToken,
      commandId = UUID.randomUUID().toString(),
      commandType = "ultimateSync",
      params = mapOf("syncType" to "all")
    )

    _progress.value = _progress.value.copy(step = "Uploading from child device...", percent = 10)
    delay(30_000)

    var totalSynced = 0

    _progress.value = _progress.value.copy(step = "Syncing messages...", percent = 20)
    // syncAllPaginated for messages
    
    _progress.value = _progress.value.copy(step = "Syncing locations...", percent = 35)
    // syncAllPaginated for locations
    
    _progress.value = _progress.value.copy(step = "Checking backup...", percent = 95)
    syncFromBackup(childId)

    _progress.value = UltimateSyncProgress(
      isRunning = false,
      step = "Complete",
      percent = 100,
      totalSynced = totalSynced
    )
    dataStore.setLastUltimateSyncTimestamp(childId, System.currentTimeMillis())
  }
  
  private suspend fun syncFromBackup(childId: String) {
      // Sync from backup logic
  }
}
