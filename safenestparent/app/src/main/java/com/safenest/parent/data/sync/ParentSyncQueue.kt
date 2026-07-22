package com.safenest.parent.data.sync

import android.util.Log
import com.safenest.parent.data.local.dao.QueuedMutationDao
import com.safenest.parent.data.local.entities.QueuedMutationEntity
import com.safenest.parent.data.network.ConnectivityObserver
import com.safenest.parent.data.network.NetworkConnectivityObserver
import com.safenest.parent.data.remote.SupabaseDataSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline Resilience & Event Sync Queue for Parent App.
 * Automatically enqueues parent mutations when offline and replays queued events
 * when network connection is restored via NetworkConnectivityObserver.
 */
@Singleton
class ParentSyncQueue @Inject constructor(
    private val mutationDao: QueuedMutationDao,
    private val networkObserver: NetworkConnectivityObserver,
    private val remoteSource: SupabaseDataSource
) {
    companion object {
        private const val TAG = "ParentSyncQueue"
        private const val MAX_RETRIES = 5
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val replayMutex = Mutex()

    private val _isReplaying = MutableStateFlow(false)
    val isReplaying: StateFlow<Boolean> = _isReplaying.asStateFlow()

    val queuedMutationsStream: Flow<List<QueuedMutationEntity>> = mutationDao.observeAllMutations()

    init {
        // Automatically listen to network connectivity state changes
        scope.launch {
            networkObserver.observe().collect { status ->
                Log.d(TAG, "Network status changed to: $status")
                if (status == ConnectivityObserver.Status.Available) {
                    replayPendingMutations()
                }
            }
        }
    }

    /**
     * Enqueues an offline mutation action for automatic sync replay.
     */
    suspend fun enqueueMutation(
        childId: String,
        actionType: String,
        payloadJson: String = ""
    ) {
        val mutation = QueuedMutationEntity(
            id = UUID.randomUUID().toString(),
            childId = childId,
            actionType = actionType,
            payloadJson = payloadJson,
            timestamp = System.currentTimeMillis(),
            status = "PENDING",
            retryCount = 0
        )
        mutationDao.insert(mutation)
        Log.d(TAG, "Enqueued mutation action=$actionType for childId=$childId (id=${mutation.id})")

        // If currently online, trigger immediate replay attempt
        if (networkObserver.isConnected()) {
            scope.launch { replayPendingMutations() }
        }
    }

    /**
     * Replays all pending offline mutations in order.
     */
    suspend fun replayPendingMutations() {
        if (!replayMutex.tryLock()) {
            Log.d(TAG, "Replay already in progress, skipping duplicate call.")
            return
        }

        try {
            _isReplaying.value = true
            val pendingList = mutationDao.getPendingMutations()
            if (pendingList.isEmpty()) {
                Log.d(TAG, "No pending mutations to replay.")
                return
            }

            Log.d(TAG, "Starting replay of ${pendingList.size} pending mutations.")
            for (mutation in pendingList) {
                if (!networkObserver.isConnected()) {
                    Log.w(TAG, "Network lost during replay. Pausing queue processing.")
                    break
                }

                val success = executeMutation(mutation)
                if (success) {
                    mutationDao.deleteById(mutation.id)
                    Log.d(TAG, "Successfully replayed and removed mutation ${mutation.id}")
                } else {
                    val newRetryCount = mutation.retryCount + 1
                    val newStatus = if (newRetryCount >= MAX_RETRIES) "FAILED" else "PENDING"
                    mutationDao.updateStatus(mutation.id, newStatus, newRetryCount)
                    Log.e(TAG, "Failed replay for mutation ${mutation.id}, retryCount=$newRetryCount, status=$newStatus")
                }
            }
        } finally {
            _isReplaying.value = false
            replayMutex.unlock()
        }
    }

    /**
     * Executes a single mutation action against the remote backend.
     */
    private suspend fun executeMutation(mutation: QueuedMutationEntity): Boolean = runCatching {
        when (mutation.actionType) {
            "DISMISS_ALERT" -> {
                remoteSource.dismissAlert(mutation.childId, mutation.payloadJson)
            }
            "MARK_ALERT_READ" -> {
                remoteSource.markAlertRead(mutation.childId, mutation.payloadJson)
            }
            "BLOCK_CONTACT" -> {
                remoteSource.blockContact(mutation.childId, mutation.payloadJson)
            }
            "APPROVE_APP" -> {
                remoteSource.approveApp(mutation.childId, mutation.payloadJson)
            }
            "BLOCK_APP" -> {
                remoteSource.blockApp(mutation.childId, mutation.payloadJson)
            }
            "SEND_COMMAND" -> {
                remoteSource.sendCommand(
                    childId = mutation.childId,
                    type = "offlineCommand",
                    params = mapOf("payload" to mutation.payloadJson)
                )
            }
            else -> {
                Log.w(TAG, "Unknown actionType: ${mutation.actionType}, defaulting to success")
            }
        }
        true
    }.getOrElse { e ->
        Log.e(TAG, "Error executing mutation ${mutation.id}: ${e.message}", e)
        false
    }
}
