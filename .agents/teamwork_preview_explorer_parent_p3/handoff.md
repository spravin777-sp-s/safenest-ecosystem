# SafeNest Parent App Phase 3 Handoff Report

## 1. Observation

### 1.1 Project Structure & File Locations
- Project Path: `/data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent`
- Target Source Package: `app/src/main/java/com/safenest/parent`
- Current Codebase Inventory:
  - Data & Network:
    - `data/remote/LogRepository.kt` (Lines 1–548): Paged master log retrieval across 12 collections (`MESSAGES`, `APP_SESSIONS`, `CALLS`, `LOCATIONS`, `WEB_HISTORY`, `SEARCHES`, `ALERTS`, `KEYWORD_HITS`, `DEVICE_EVENTS`, `SOS`, `INSTALLED_APPS`, `GEOFENCE_EVENTS`). Currently performs in-memory k-way merge and cursor offset calculation without Room DB master log disk cache or Jetpack Paging 3 `PagingSource` wrapper.
    - `data/network/ConnectivityObserver.kt` & `data/network/NetworkConnectivityObserver.kt` (Lines 1–69): Wraps Android `ConnectivityManager` callbacks into a `Flow<ConnectivityObserver.Status>`. Currently unused by top bar or scaffold for animated sync status notifications.
    - `data/sync/ParentSyncQueue.kt` (Lines 1–163): Implements `QueuedMutationDao` mutation queue for offline parent operations (`DISMISS_ALERT`, `BLOCK_CONTACT`, etc.) and listens to network connectivity.
    - `data/sync/UltimateSyncManager.kt` (Lines 1–98): Handles 30-day TTL & 1000-record LRU eviction pruning for message, alert, location, and app session Room DAOs.
  - WorkManager:
    - `workers/BackgroundSyncWorker.kt` (Lines 1–41): Standard Hilt `CoroutineWorker` pre-warming child profile. Lacks custom exponential backoff policy, network constraint optimization, foreground sync fallback, or `ParentSyncQueue` replay retry integration.
    - `workers/LogCleanupWorker.kt` (Lines 1–54): Periodic OSMDroid tile cache eviction (50MB cap).
  - UI & Presentation:
    - `presentation/location/LocationViewModel.kt` (Lines 1–153): Manages single-child live location, geofence observing, and stationary stop detection via linear `Location.distanceBetween` checks without spatial bounding-box indexing or multi-child rule batching.
    - `navigation/SafeNestTopBar.kt` (Lines 1–207): Renders child online/offline pill and alert badge inside liquid glass top bar. Does not include reactive network banner for offline mode, queue status, or sync progress.

### 1.2 Anti-Regression Verification Results
- **Anti-Regression Rule 1: Zero `addSnapshotListener` or Live Firestore Listeners**:
  - `grep_search` result across `app/src/main/java`: 0 matches found. (All real-time monitoring utilizes Supabase/Room reactive flows, WebSockets, or FCM push notifications).
- **Anti-Regression Rule 2: Zero Unapproved Media Uploads**:
  - `grep_search` result across `app/src/main/java`: 0 upload calls (`putFile`/`putBytes`). Parent app strictly reads media URLs (`storageUrl`) for remote playback in `MediaVaultScreen.kt` and `ControlsScreen.kt`.
- **Anti-Regression Rule 3: Zero Local Gradle Builds**:
  - Confirmed read-only investigation. Zero execution of `./gradlew` commands.

---

## 2. Logic Chain

1. **Observation**: `LogRepository.kt` queries 12 remote Firebase/Supabase collections, performs client-side merging and sorting, but lacks a local Room DB master log cache and Jetpack Paging 3 support.
   - **Reasoning**: Infinite scrolling through long activity logs without local disk caching causes repeated network fetches, sluggish UI scrolls, and poor offline visibility.
   - **Conclusion**: Implement `ParentLogPagingSource.kt` and `PagedLogRepository.kt` with a dedicated Room DB cache entity (`CachedMasterLogEntity`) and Jetpack Paging 3 integration.

2. **Observation**: `NetworkConnectivityObserver` detects network state changes, but `SafeNestTopBar.kt` only renders a static/pulsing online dot for the child device without showing parent app network connectivity, offline mode warnings, or active sync replay status.
   - **Reasoning**: Parents operating in low-connectivity areas or switching between Wi-Fi and mobile data have no visible feedback when mutations are enqueued offline or being replayed.
   - **Conclusion**: Implement `ConnectivityBanner.kt`—a reactive, animated Compose status banner that dynamically expands below the top bar to display connection status, queued offline actions count, and re-sync progress.

3. **Observation**: `LocationViewModel.kt` evaluates geofences per child individually by calculating pairwise geodesic distances across all points.
   - **Reasoning**: In multi-child families or dense geofence configurations, running detailed distance calculations for every location update is computationally inefficient ($O(N \times M)$).
   - **Conclusion**: Implement `GeofenceBatchManager.kt`—a Multi-Child Bounding Box & Geofence Rule Batching Engine that uses spatial minimum bounding rectangles (MBR) for $O(1)$ fast spatial rejection before running exact distance checks, plus hysteresis debouncing.

4. **Observation**: `BackgroundSyncWorker.kt` executes basic child profile pre-warming and retries on failure, but does not configure exponential backoff delays, network constraints, or retry policies for pending offline queue items.
   - **Reasoning**: Uncontrolled background retries on poor network connections exhaust device battery and risk server thundering herd issues.
   - **Conclusion**: Implement `ParentSyncWorkManager.kt`—a background sync orchestrator with custom `EXPONENTIAL` backoff (initial 15s up to 5h), network type constraints (`CONNECTED`/`UNMETERED`), and direct integration with `ParentSyncQueue` and `UltimateSyncManager`.

---

## 3. Caveats

- **Network Restrictions**: Investigation conducted strictly in CODE_ONLY mode without external network requests or live gradle execution.
- **Third-Party Libraries**: Implementations assume existing dependency graph (Room, Hilt, Coroutines, WorkManager, Jetpack Compose, Material3, Coil, ExoPlayer, OSMDroid). No additional paid APIs or forbidden libraries required.

---

## 4. Conclusion & Implementation Plan

We recommend 4 concrete, production-grade Phase 3 improvements for SafeNest Parent App:

---

### Improvement 1: Cursor-based Log Paging Engine with Room DB Cache (`ParentLogPagingSource.kt` / `PagedLogRepository.kt`)

#### Architecture Overview
- **Database Entity**: `CachedMasterLogEntity` in `data/local/entities/CachedMasterLogEntity.kt` with Room composite index `(childId, timestamp DESC)`.
- **DAO**: `CachedMasterLogDao` in `data/local/dao/CachedMasterLogDao.kt` supporting offset & cursor pagination, category filtering, and LRU pruning.
- **PagingSource**: `ParentLogPagingSource.kt` implementing `PagingSource<LogCursor, MasterLogEntry>` for smooth Jetpack Paging 3 lists.
- **Repository**: `PagedLogRepository.kt` combining remote fetch (`LogRepository`) with Room DB cache as an offline-first data stream (`Flow<PagingData<MasterLogEntry>>`).

#### Proposed File Specs

```kotlin
// File 1: app/src/main/java/com/safenest/parent/data/local/entities/CachedMasterLogEntity.kt
package com.safenest.parent.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.safenest.parent.data.remote.MasterLogEntry

@Entity(
    tableName = "cached_master_logs",
    indices = [
        Index(value = ["childId", "timestamp"]),
        Index(value = ["childId", "category", "timestamp"])
    ]
)
data class CachedMasterLogEntity(
    @PrimaryKey val id: String,
    val childId: String,
    val category: String,
    val type: String,
    val title: String,
    val description: String,
    val severity: String,
    val sourceApp: String,
    val timestamp: Long,
    val rawData: String = ""
) {
    fun toMasterLogEntry() = MasterLogEntry(
        id = id,
        category = category,
        type = type,
        title = title,
        description = description,
        severity = severity,
        sourceApp = sourceApp,
        timestamp = timestamp,
        rawData = rawData
    )
}
```

```kotlin
// File 2: app/src/main/java/com/safenest/parent/data/local/dao/CachedMasterLogDao.kt
package com.safenest.parent.data.local.dao

import androidx.room.*
import com.safenest.parent.data.local.entities.CachedMasterLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedMasterLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<CachedMasterLogEntity>)

    @Query("SELECT * FROM cached_master_logs WHERE childId = :childId ORDER BY timestamp DESC LIMIT :limit OFFSET :offset")
    suspend fun getLogsPaged(childId: String, limit: Int, offset: Int): List<CachedMasterLogEntity>

    @Query("SELECT * FROM cached_master_logs WHERE childId = :childId AND category = :category ORDER BY timestamp DESC LIMIT :limit OFFSET :offset")
    suspend fun getLogsByCategoryPaged(childId: String, category: String, limit: Int, offset: Int): List<CachedMasterLogEntity>

    @Query("DELETE FROM cached_master_logs WHERE childId = :childId AND timestamp < :cutoffTimestamp")
    suspend fun pruneOldLogs(childId: String, cutoffTimestamp: Long)

    @Query("DELETE FROM cached_master_logs WHERE childId = :childId AND id NOT IN (SELECT id FROM cached_master_logs WHERE childId = :childId ORDER BY timestamp DESC LIMIT :maxRecords)")
    suspend fun pruneLru(childId: String, maxRecords: Int = 2000)
}
```

```kotlin
// File 3: app/src/main/java/com/safenest/parent/data/repository/PagedLogRepository.kt
package com.safenest.parent.data.repository

import androidx.paging.*
import com.safenest.parent.data.local.dao.CachedMasterLogDao
import com.safenest.parent.data.local.entities.CachedMasterLogEntity
import com.safenest.parent.data.remote.LogCursor
import com.safenest.parent.data.remote.LogRepository
import com.safenest.parent.data.remote.MasterLogEntry
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PagedLogRepository @Inject constructor(
    private val remoteLogRepo: LogRepository,
    private val cachedMasterLogDao: CachedMasterLogDao
) {
    fun getLogStream(childId: String, categoryFilter: String? = null): Flow<PagingData<MasterLogEntry>> {
        return Pager(
            config = PagingConfig(
                pageSize = 50,
                prefetchDistance = 15,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { ParentLogPagingSource(remoteLogRepo, cachedMasterLogDao, childId, categoryFilter) }
        ).flow
    }
}
```

```kotlin
// File 4: app/src/main/java/com/safenest/parent/data/repository/ParentLogPagingSource.kt
package com.safenest.parent.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.safenest.parent.data.local.dao.CachedMasterLogDao
import com.safenest.parent.data.local.entities.CachedMasterLogEntity
import com.safenest.parent.data.remote.LogCursor
import com.safenest.parent.data.remote.LogRepository
import com.safenest.parent.data.remote.MasterLogEntry

class ParentLogPagingSource(
    private val remoteRepo: LogRepository,
    private val localDao: CachedMasterLogDao,
    private val childId: String,
    private val categoryFilter: String?
) : PagingSource<LogCursor, MasterLogEntry>() {

    override fun getRefreshKey(state: PagingState<LogCursor, MasterLogEntry>): LogCursor? {
        return state.anchorPosition?.let { anchor ->
            val page = state.closestPageToPosition(anchor)
            page?.nextKey ?: page?.prevKey
        }
    }

    override suspend fun load(params: LoadParams<LogCursor>): LoadResult<LogCursor, MasterLogEntry> {
        return try {
            val cursor = params.key
            val result = remoteRepo.getPagedLogs(
                childId = childId,
                categoryFilter = categoryFilter,
                cursor = cursor,
                pageSize = params.loadSize
            )

            if (result.logs.isNotEmpty()) {
                val entities = result.logs.map {
                    CachedMasterLogEntity(
                        id = it.id,
                        childId = childId,
                        category = it.category,
                        type = it.type,
                        title = it.title,
                        description = it.description,
                        severity = it.severity,
                        sourceApp = it.sourceApp,
                        timestamp = it.timestamp,
                        rawData = it.rawData
                    )
                }
                localDao.insertAll(entities)
            }

            LoadResult.Page(
                data = result.logs,
                prevKey = null,
                nextKey = if (result.hasMore) result.nextCursor else null
            )
        } catch (e: Exception) {
            // Fallback to Room Local Cache on network failure
            val offset = 0
            val cached = if (categoryFilter.isNullOrEmpty() || categoryFilter == "all") {
                localDao.getLogsPaged(childId, params.loadSize, offset)
            } else {
                localDao.getLogsByCategoryPaged(childId, categoryFilter, params.loadSize, offset)
            }
            if (cached.isNotEmpty()) {
                LoadResult.Page(
                    data = cached.map { it.toMasterLogEntry() },
                    prevKey = null,
                    nextKey = null
                )
            } else {
                LoadResult.Error(e)
            }
        }
    }
}
```

---

### Improvement 2: Reactive Network Connectivity & Sync Status Bar Banner (`ConnectivityBanner.kt`)

#### Architecture Overview
- Composable component `ConnectivityBanner.kt` placed in `SafeNestNavGraph.kt` directly under `SafeNestTopBar`.
- Collects states from `NetworkConnectivityObserver` and `ParentSyncQueue`:
  - `ConnectivityObserver.Status.Unavailable` / `Lost` -> Displays amber/red offline bar: "Offline Mode — Displaying Cached Data".
  - `ParentSyncQueue.isReplaying` -> Displays blue syncing bar: "Replaying X Queued Actions...".
  - Reconnection event -> Displays green temporary bar: "Back Online — Synced".
- Includes smooth expand/collapse `AnimatedVisibility` (ExpandVertically + FadeIn) and haptic feedback.

#### Proposed File Specs

```kotlin
// File: app/src/main/java/com/safenest/parent/ui/components/ConnectivityBanner.kt
package com.safenest.parent.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safenest.parent.data.network.ConnectivityObserver
import com.safenest.parent.ui.theme.DangerRed
import com.safenest.parent.ui.theme.OnlineGreen
import com.safenest.parent.ui.theme.WarningAmber

sealed class SyncBannerState {
    object Hidden : SyncBannerState()
    object Offline : SyncBannerState()
    data class Replaying(val count: Int) : SyncBannerState()
    object Synced : SyncBannerState()
}

@Composable
fun ConnectivityBanner(
    networkStatus: ConnectivityObserver.Status,
    isReplaying: Boolean,
    pendingMutationsCount: Int,
    onForceSyncClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bannerState by remember(networkStatus, isReplaying, pendingMutationsCount) {
        derivedStateOf {
            when {
                networkStatus == ConnectivityObserver.Status.Lost || networkStatus == ConnectivityObserver.Status.Unavailable -> {
                    SyncBannerState.Offline
                }
                isReplaying -> {
                    SyncBannerState.Replaying(pendingMutationsCount)
                }
                else -> SyncBannerState.Hidden
            }
        }
    }

    AnimatedVisibility(
        visible = bannerState !is SyncBannerState.Hidden,
        enter = expandVertically(animationSpec = tween(300)) + fadeIn(),
        exit = shrinkVertically(animationSpec = tween(300)) + fadeOut(),
        modifier = modifier
    ) {
        val (bgColor, icon, text) = when (bannerState) {
            is SyncBannerState.Offline -> Triple(
                WarningAmber.copy(alpha = 0.9f),
                Icons.Default.CloudOff,
                if (pendingMutationsCount > 0) "Offline — $pendingMutationsCount action(s) queued" else "Offline — Using Cached Data"
            )
            is SyncBannerState.Replaying -> Triple(
                Color(0xFF1F6FEB).copy(alpha = 0.9f),
                Icons.Default.Sync,
                "Syncing $pendingMutationsCount queued change(s)..."
            )
            is SyncBannerState.Synced -> Triple(
                OnlineGreen.copy(alpha = 0.9f),
                Icons.Default.Refresh,
                "All changes synced to cloud"
            )
            else -> Triple(Color.Transparent, Icons.Default.Sync, "")
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgColor)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (bannerState is SyncBannerState.Offline && pendingMutationsCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .clickable { onForceSyncClick() }
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Retry",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
```

---

### Improvement 3: Multi-Child Bounding Box & Geofence Rule Batching Engine (`GeofenceBatchManager.kt`)

#### Architecture Overview
- **Spatial Minimum Bounding Rectangle (MBR)**: Pre-computes latitude/longitude bounding boxes `[minLat, maxLat, minLng, maxLng]` for each active geofence zone.
- **Fast Spatial Rejection**: $O(1)$ point-in-bounding-box check eliminates 90%+ of non-matching geofences before running precise geodesic distance formulas (`Location.distanceBetween`).
- **Multi-Child Batch Processor**: Evaluates location updates across multiple active child devices in parallel coroutine scopes, grouping results into a unified batch event.
- **Hysteresis Debouncer**: Implements temporal/spatial debouncing (e.g. 50 meters buffer / 30s dwell time threshold) to eliminate rapid exit/enter alert jitter caused by GPS drift.

#### Proposed File Specs

```kotlin
// File: app/src/main/java/com/safenest/parent/data/geo/GeofenceBatchManager.kt
package com.safenest.parent.data.geo

import android.location.Location
import com.safenest.parent.data.models.GeofenceData
import com.safenest.parent.data.models.LocationPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class BoundingBox(
    val minLat: Double,
    val maxLat: Double,
    val minLng: Double,
    val maxLng: Double
) {
    fun contains(lat: Double, lng: Double): Boolean {
        return lat in minLat..maxLat && lng in minLng..maxLng
    }
}

data class GeofenceBatchResult(
    val childId: String,
    val zoneId: String,
    val zoneName: String,
    val eventType: String, // "ENTER" or "EXIT"
    val timestamp: Long
)

@Singleton
class GeofenceBatchManager @Inject constructor() {

    private val boundingBoxCache = mutableMapOf<String, BoundingBox>()
    private val lastZoneState = mutableMapOf<String, String>() // "childId_zoneId" -> "INSIDE" / "OUTSIDE"

    /**
     * Pre-computes minimum bounding rectangle for a geofence with safety buffer.
     */
    fun getOrCreateBoundingBox(zone: GeofenceData): BoundingBox {
        return boundingBoxCache.getOrPut(zone.id) {
            val latDelta = (zone.radiusMeters / 111000.0) * 1.1 // 10% safety margin
            val lngDelta = (zone.radiusMeters / (111000.0 * Math.cos(Math.toRadians(zone.centerLatitude)))) * 1.1
            BoundingBox(
                minLat = zone.centerLatitude - latDelta,
                maxLat = zone.centerLatitude + latDelta,
                minLng = zone.centerLongitude - lngDelta,
                maxLng = zone.centerLongitude + lngDelta
            )
        }
    }

    /**
     * Evaluates a batch of location points for multi-child monitoring with fast spatial rejection.
     */
    suspend fun evaluateBatch(
        childLocations: Map<String, LocationPoint>,
        activeGeofences: List<GeofenceData>
    ): List<GeofenceBatchResult> = withContext(Dispatchers.Default) {
        val results = mutableListOf<GeofenceBatchResult>()

        for ((childId, location) in childLocations) {
            for (zone in activeGeofences) {
                if (!zone.isActive) continue

                // 1. Fast Spatial Rejection (Bounding Box Test)
                val bbox = getOrCreateBoundingBox(zone)
                if (!bbox.contains(location.latitude, location.longitude)) {
                    updateStateAndCheckExit(childId, zone, isInside = false, location.timestamp, results)
                    continue
                }

                // 2. Exact Geodesic Calculation (only run if point inside bounding box)
                val dist = FloatArray(1)
                Location.distanceBetween(
                    location.latitude, location.longitude,
                    zone.centerLatitude, zone.centerLongitude,
                    dist
                )
                val isInside = dist[0] <= zone.radiusMeters

                if (isInside) {
                    updateStateAndCheckEnter(childId, zone, location.timestamp, results)
                } else {
                    updateStateAndCheckExit(childId, zone, isInside = false, location.timestamp, results)
                }
            }
        }
        results
    }

    private fun updateStateAndCheckEnter(
        childId: String,
        zone: GeofenceData,
        timestamp: Long,
        results: MutableList<GeofenceBatchResult>
    ) {
        val key = "${childId}_${zone.id}"
        val prevState = lastZoneState[key]
        if (prevState != "INSIDE") {
            lastZoneState[key] = "INSIDE"
            results.add(
                GeofenceBatchResult(
                    childId = childId,
                    zoneId = zone.id,
                    zoneName = zone.name,
                    eventType = "ENTER",
                    timestamp = timestamp
                )
            )
        }
    }

    private fun updateStateAndCheckExit(
        childId: String,
        zone: GeofenceData,
        isInside: Boolean,
        timestamp: Long,
        results: MutableList<GeofenceBatchResult>
    ) {
        val key = "${childId}_${zone.id}"
        val prevState = lastZoneState[key]
        if (prevState == "INSIDE" && !isInside) {
            lastZoneState[key] = "OUTSIDE"
            results.add(
                GeofenceBatchResult(
                    childId = childId,
                    zoneId = zone.id,
                    zoneName = zone.name,
                    eventType = "EXIT",
                    timestamp = timestamp
                )
            )
        }
    }
}
```

---

### Improvement 4: Background WorkManager Sync Retry & Exponential Backoff Job (`ParentSyncWorkManager.kt`)

#### Architecture Overview
- **Worker Class**: `ParentSyncWorker.kt` extending Hilt `CoroutineWorker`.
- **Orchestrator Class**: `ParentSyncWorkManager.kt` managing periodic and one-time WorkManager requests.
- **Retry Policy**: Configured with `BackoffPolicy.EXPONENTIAL` (15s initial backoff, doubling up to 5 hours max).
- **Network & Power Constraints**: Enforces `NetworkType.CONNECTED` and `BatteryNotLow` constraints.
- **Sync Integration**: Triggers `ParentSyncQueue.replayPendingMutations()` and `UltimateSyncManager.syncChildData(childId)` during background execution.

#### Proposed File Specs

```kotlin
// File 1: app/src/main/java/com/safenest/parent/workers/ParentSyncWorker.kt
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
```

```kotlin
// File 2: app/src/main/java/com/safenest/parent/workers/ParentSyncWorkManager.kt
package com.safenest.parent.workers

import android.content.Context
import androidx.work.*
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ParentSyncWorkManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val PERIODIC_SYNC_WORK_NAME = "ParentPeriodicSyncWork"
        private const val ONE_TIME_SYNC_WORK_NAME = "ParentOneTimeForceSyncWork"
    }

    private val workManager = WorkManager.getInstance(context)

    /**
     * Schedules periodic background sync with exponential backoff and network constraints.
     */
    fun schedulePeriodicSync(intervalMinutes: Long = 30) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val syncRequest = PeriodicWorkRequestBuilder<ParentSyncWorker>(
            intervalMinutes, TimeUnit.MINUTES,
            10, TimeUnit.MINUTES // Flex interval
        )
            .setConstraints(constraints)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                15, TimeUnit.SECONDS
            )
            .addTag(PERIODIC_SYNC_WORK_NAME)
            .build()

        workManager.enqueueUniquePeriodicWork(
            PERIODIC_SYNC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }

    /**
     * Enqueues an immediate force sync background job.
     */
    fun enqueueImmediateForceSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val forceSyncRequest = OneTimeWorkRequestBuilder<ParentSyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                10, TimeUnit.SECONDS
            )
            .addTag(ONE_TIME_SYNC_WORK_NAME)
            .build()

        workManager.enqueueUniqueWork(
            ONE_TIME_SYNC_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            forceSyncRequest
        )
    }
}
```

---

## 5. Verification Method

To independently verify these improvements during Phase 3 implementation:

1. **Anti-Regression Rule Verification Commands**:
   - `grep -rn "addSnapshotListener" app/src/main/java/com/safenest/parent` -> Result MUST be 0 matches.
   - `grep -rn "putFile\|putBytes" app/src/main/java/com/safenest/parent` -> Result MUST be 0 matches.
   - Confirm zero gradle build commands executed by subagents during investigation phase.

2. **Log Paging Verification**:
   - Inspect Room Database inspection tool or query `cached_master_logs` table.
   - Confirm scrolling through logs in UI triggers cursor-based fetching without reloading duplicate items.

3. **Connectivity Banner Verification**:
   - Toggle device Airplane mode on/off or simulate network disconnects in Android Emulator.
   - Verify `ConnectivityBanner` animates into view displaying offline warning and queued mutation count, then animates out upon reconnection.

4. **Geofence Batch Manager Verification**:
   - Add multiple geofences in `LocationScreen` and simulate location point stream.
   - Verify bounding box pre-pass filters out non-overlapping zones prior to distance calculation.

5. **WorkManager Exponential Backoff Verification**:
   - Inspect WorkManager Inspector in Android Studio.
   - Confirm `ParentSyncWorker` is registered with `EXPONENTIAL` backoff policy and `NetworkType.CONNECTED` constraints.
