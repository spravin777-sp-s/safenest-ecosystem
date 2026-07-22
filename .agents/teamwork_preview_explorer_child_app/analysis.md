# Child App Domain Exploration & High-Value Improvement Analysis

## 1. Executive Summary

- **Target Domain**: `/data/data/com.termux/files/home/safenest-ecosystem-local/safenest-child`
- **Application Scope**: Single-module Android application (`com.safenest.child`) running background monitoring services, WorkManager background sync workers, Room local storage database, Hilt DI, and Supabase / Firebase integrations.
- **Identified Improvement Opportunity**: Full-Spectrum Telemetry Synchronization & Local Vault Retention Alignment in `SyncWorker.kt`.

---

## 2. Codebase Investigation Findings

### 2.1 Architecture Overview
- **Entry Points & Foreground Services**:
  - `MainMonitoringService`: Foreground service keeping monitoring engines active (`safenest_monitoring_channel`).
  - `SafeNestAccessibilityService`: Accessibility event interceptor.
  - `BootReceiver`: Restarts foreground services on device reboot.
- **Data Persistence**:
  - `SafeNestDatabase` (Room Database version 1) tracking 17 local entities.
  - `DataStoreManager`: Local preferences (child ID, auth tokens, device status).
- **Background Workers**:
  - `WatchdogWorker`: Periodically verifies and revives `MainMonitoringService`.
  - `LocalDbCleanupWorker`: Explicitly documents **Permanent Retention Policy** — preserving all vault data locally forever without automatic deletion.
  - `SyncWorker`: Periodic Hilt-injected CoroutineWorker syncing local Room DB entities to Supabase tables.

### 2.2 Critical Gaps Identified in `SyncWorker.kt`

#### Gap 1: Incomplete Telemetry Synchronization Coverage
`SyncWorker` currently syncs 9 entities:
1. Messages (`MessageEntity`)
2. App Sessions (`SessionEntity`)
3. Locations (`LocationEntity`)
4. Calls (`CallEntity`)
5. Web History (`WebHistoryEntity`)
6. Searches (`SearchEntity`)
7. Device Events (`DeviceEventEntity`)
8. Clipboard (`ClipboardEntity`)
9. SOS Events (`SosEventEntity`)

However, it **omits 5 critical safety and telemetry entities** defined in `SafeNestDatabase`:
1. **Alerts (`AlertEntity` / `AlertDao`)**: Critical security/parental alerts (e.g. tamper attempt, runtime violation) are stored locally but never synced to Supabase.
2. **Keyword Hits (`KeywordHitEntity` / `KeywordHitDao`)**: Intercepted sensitive keywords and threat classifications remain isolated on child device.
3. **Geofence Events (`GeofenceEventEntity` / `GeofenceEventDao`)**: Zone entry and exit events are not uploaded.
4. **Monitoring Records (`MonitoringRecordEntity` / `MonitoringRecordDao`)**: Ambient audio, screen capture, and camera snapshot execution metadata are not synced.
5. **Daily Reports (`DailyReportEntity` / `DailyReportDao`)**: Daily wellness scores and screen time summaries are not uploaded for parent dashboard consumption.

#### Gap 2: Contradictory Data Retention & Auto-Purge Policy
Lines 189-204 of `SyncWorker.kt` perform explicit record deletion:
```kotlin
db.messageDao().deleteOldRecords(sevenDaysAgo)
db.sessionDao().deleteOldRecords(sevenDaysAgo)
db.locationDao().deleteOldRecords(sevenDaysAgo)
...
```
This directly violates the core design specification in `LocalDbCleanupWorker.kt`:
> *"DATA RETENTION POLICY: All monitoring data is stored PERMANENTLY in the local Room database. No automatic deletion is performed. Data is only removed when the user explicitly clears app data or uninstalls the app. This worker is intentionally a NO-OP to preserve all vault data forever."*

Automatically purging records after 7 days causes permanent loss of local history in the child app's local data vault screens (`com.safenest.child.vault.ui.*`).

---

## 3. Anti-Regression & Safety Compliance Verification

The proposed enhancement strictly complies with all anti-regression constraints:

1. **No Live Firestore Listeners (`addSnapshotListener`)**:
   - `SyncWorker` uses Supabase Postgrest REST upsert API (`client.from(table).upsert(payload)`). No Firestore snapshot listeners are introduced.
2. **No Hardcoded Credentials**:
   - `SupabaseManager` instance is injected via Hilt (`@AssistedInject` constructor), utilizing centralized build configuration constants.
3. **No Secondary Media Encryption**:
   - Metadata payload objects (alert titles, timestamps, coordinates, frame counts) are transmitted directly via structured JSON objects without custom secondary media cipher wraps.
4. **No Unapproved Media Uploads**:
   - `SyncWorker` only syncs text/numeric database metadata rows. Binary media uploads remain isolated in `MediaUploadQueueEntity` / `SupabaseStorageManager`.

---

## 4. Proposed Code Changes (`SyncWorker.kt`)

### Target File
- `/data/data/com.termux/files/home/safenest-ecosystem-local/safenest-child/app/src/main/java/com/safenest/child/workers/SyncWorker.kt`

### Concrete Changes Required

#### A. Add Sync Logic for Missing Entities
1. **Alerts (`alerts`)**:
   ```kotlin
   db.alertDao().getPendingUploads(100).takeIf { it.isNotEmpty() }?.let { rows ->
       rows.chunked(50).forEach { chunk ->
           try {
               val payload = chunk.map { a ->
                   mapOf(
                       "child_id" to a.childId,
                       "type" to a.type,
                       "severity" to a.severity,
                       "title" to a.title,
                       "description" to a.description,
                       "source_app" to a.sourceApp,
                       "source_data" to a.sourceData,
                       "timestamp" to a.timestamp
                   )
               }
               client.from("alerts").upsert(payload)
           } catch (e: Exception) { Log.w("SyncWorker", "alert upload fail: ${e.message}") }
       }
       db.alertDao().markUploaded(rows.map { it.id })
       Log.d("SyncWorker", "Synced ${rows.size} alerts")
   }
   ```

2. **Keyword Hits (`keyword_hits`)**:
   ```kotlin
   db.keywordHitDao().getPendingUploads(100).takeIf { it.isNotEmpty() }?.let { rows ->
       rows.chunked(50).forEach { chunk ->
           try {
               val payload = chunk.map { k ->
                   mapOf(
                       "child_id" to k.childId,
                       "keyword" to k.keyword,
                       "category" to k.category,
                       "context" to k.context,
                       "source_app" to k.sourceApp,
                       "contact_name" to k.contactName,
                       "severity" to k.severity,
                       "timestamp" to k.timestamp
                   )
               }
               client.from("keyword_hits").upsert(payload)
           } catch (e: Exception) { Log.w("SyncWorker", "keyword hit upload fail: ${e.message}") }
       }
       db.keywordHitDao().markUploaded(rows.map { it.id })
       Log.d("SyncWorker", "Synced ${rows.size} keyword hits")
   }
   ```

3. **Geofence Events (`geofence_events`)**:
   ```kotlin
   db.geofenceEventDao().getPendingUploads(100).takeIf { it.isNotEmpty() }?.let { rows ->
       rows.chunked(50).forEach { chunk ->
           try {
               val payload = chunk.map { g ->
                   mapOf(
                       "child_id" to g.childId,
                       "zone_id" to g.zoneId,
                       "zone_name" to g.zoneName,
                       "type" to g.type,
                       "latitude" to g.latitude,
                       "longitude" to g.longitude,
                       "timestamp" to g.timestamp
                   )
               }
               client.from("geofence_events").upsert(payload)
           } catch (e: Exception) { Log.w("SyncWorker", "geofence upload fail: ${e.message}") }
       }
       db.geofenceEventDao().markUploaded(rows.map { it.id })
       Log.d("SyncWorker", "Synced ${rows.size} geofence events")
   }
   ```

4. **Monitoring Records (`monitoring_records`)**:
   ```kotlin
   db.monitoringRecordDao().getPendingUploads(100).takeIf { it.isNotEmpty() }?.let { rows ->
       rows.chunked(50).forEach { chunk ->
           try {
               val payload = chunk.map { m ->
                   mapOf(
                       "child_id" to m.childId,
                       "record_id" to m.recordId,
                       "type" to m.type,
                       "scheduled_at" to m.scheduledAt,
                       "started_at" to m.startedAt,
                       "ended_at" to m.endedAt,
                       "duration_ms" to m.durationMs,
                       "file_url" to m.fileUrl,
                       "file_size" to m.fileSize,
                       "status" to m.status,
                       "error_message" to m.errorMessage
                   )
               }
               client.from("monitoring_records").upsert(payload)
           } catch (e: Exception) { Log.w("SyncWorker", "monitoring record upload fail: ${e.message}") }
       }
       db.monitoringRecordDao().markUploaded(rows.map { it.id })
       Log.d("SyncWorker", "Synced ${rows.size} monitoring records")
   }
   ```

5. **Daily Reports (`daily_reports`)**:
   ```kotlin
   db.dailyReportDao().getPendingUploads(100).takeIf { it.isNotEmpty() }?.let { rows ->
       rows.chunked(50).forEach { chunk ->
           try {
               val payload = chunk.map { r ->
                   mapOf(
                       "child_id" to r.childId,
                       "date" to r.date,
                       "wellness_score" to r.wellnessScore,
                       "total_screen_seconds" to r.totalScreenSeconds,
                       "total_messages" to r.totalMessages,
                       "total_calls" to r.totalCalls,
                       "total_alerts" to r.totalAlerts,
                       "locations_visited" to r.locationsVisited,
                       "sites_visited" to r.sitesVisited,
                       "ai_summary" to r.aiSummary,
                       "recommendations" to r.recommendations
                   )
               }
               client.from("daily_reports").upsert(payload)
           } catch (e: Exception) { Log.w("SyncWorker", "daily report upload fail: ${e.message}") }
       }
       db.dailyReportDao().markUploaded(rows.map { it.id })
       Log.d("SyncWorker", "Synced ${rows.size} daily reports")
   }
   ```

#### B. Remove Auto-Purge Section
Delete lines 189-204 from `SyncWorker.kt` so local Room DB records are retained permanently, matching `LocalDbCleanupWorker.kt`.

---

## 5. Verification & Test Plan

1. **Static Analysis & Verification**:
   - Verify `SyncWorker.kt` references existing DAOs available on `db`: `db.alertDao()`, `db.keywordHitDao()`, `db.geofenceEventDao()`, `db.monitoringRecordDao()`, `db.dailyReportDao()`.
2. **Build Verification**:
   - Run `./gradlew compileDebugKotlin` in `/data/data/com.termux/files/home/safenest-ecosystem-local/safenest-child`.
   - Confirm zero Kotlin compilation errors.
