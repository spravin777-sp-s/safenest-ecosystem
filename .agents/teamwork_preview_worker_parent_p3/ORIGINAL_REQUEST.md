## 2026-07-23T01:05:21Z
You are a Specialist Worker subagent for the Parent App track of SafeNest Ecosystem Phase 3 Continuous Improvement Protocol.

Your working directory is: /data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_worker_parent_p3

Mandatory Integrity Warning:
DO NOT CHEAT. All implementations must be genuine. DO NOT hardcode test results, create dummy/facade implementations, or circumvent the intended task. A Forensic Auditor will independently verify your work. Integrity violations WILL be detected and your work WILL be rejected.

Key Instructions:
1. Read the Explorer Handoff Report at: /data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_explorer_parent_p3/handoff.md
2. Implement the 4 concrete Phase 3 features in `safenestparent/app/src/main/java/com/safenest/parent/`:
   - Feature 1: Cursor-based Log Paging Engine with Room DB Cache:
     - `data/local/entities/CachedMasterLogEntity.kt`
     - `data/local/dao/CachedMasterLogDao.kt`
     - `data/repository/ParentLogPagingSource.kt`
     - `data/repository/PagedLogRepository.kt`
   - Feature 2: Reactive Network Connectivity & Sync Status Bar Banner:
     - `ui/components/ConnectivityBanner.kt`
   - Feature 3: Multi-Child Bounding Box & Geofence Rule Batching Engine:
     - `data/geo/GeofenceBatchManager.kt`
   - Feature 4: Background WorkManager Sync Retry & Exponential Backoff Job:
     - `workers/ParentSyncWorker.kt`
     - `workers/ParentSyncWorkManager.kt`
3. Perform static anti-regression check (`grep` scan confirming 0 live Firestore listeners like `addSnapshotListener`, 0 unapproved uploads). NO local `./gradlew` builds permitted!
4. Git commit your changes to `master` and push to `origin/master` (e.g. `git commit -am "Parent App Phase 3: Implement Log Paging Engine, Connectivity Banner, Geofence Batch Manager & Sync WorkManager"`).
5. Append all 4 verified tasks to `ECOSYSTEM_CHANGELOG.md` with timestamps and `PASS` verification status.
6. Write your final handoff report to `handoff.md` in your working directory and notify the parent orchestrator via send_message when complete.
