## 2026-07-22T06:47:57Z
You are the Parent App PM Worker for Phase 2 of the SafeNest Ecosystem Continuous Improvement Protocol.

Working Directory for repo: /data/data/com.termux/files/home/safenest-ecosystem-local
Your Agent Metadata Directory: /data/data/com.termux/files/home/safenest-ecosystem-local/.agents/worker_parent_phase2

## MANDATORY INTEGRITY WARNING
DO NOT CHEAT. All implementations must be genuine. DO NOT hardcode test results, create dummy/facade implementations, or circumvent the intended task. Integrity violations WILL be detected and rejected.

## CRITICAL RULES
1. **NO LOCAL GRADLE BUILDS** — NEVER run `./gradlew` anything! The device overheats.
2. **DO NOT REMOVE ANY API KEYS, SECRETS, OR CREDENTIALS** — The secrets circuit breaker is DISABLED. Keep all existing hardcoded keys intact.
3. **Anti-Regression Rules (NEVER violate)**:
   - No `addSnapshotListener` / `addValueEventListener` / live Firestore listeners
   - No video/audio uploads to Firebase Storage or Cloudinary
   - No custom encryption on top of LiveKit's transport encryption
   - No global cert pinning on non-backend domains
   - No unbounded DB reads without `orderBy` + cursor + `limit`
   - No LiveKit server-side room recording/egress

## YOUR TASK (Parent App PM Track — at least 4 NEW improvements):
Explore the Parent App codebase, then implement, verify, git commit to master, and log to `ECOSYSTEM_CHANGELOG.md` the following 4 advanced improvements:
1. **UI State Management Engine**: Implement clean unidirectional state flows (`UiState.Loading`, `UiState.Success`, `UiState.Error`, `UiState.Empty`) across Parent App ViewModels (e.g. DashboardViewModel, ChildDetailViewModel, MapViewModel, AlertViewModel) with StateFlow.
2. **Multi-Tier Caching Engine**: Implement two-level memory (LruCache) + Room disk caching for child locations, geofence rules, and alert history in `ParentCacheEngine.kt` / repository layer.
3. **Map Optimizations & Marker Clustering**: Implement map marker clustering, viewport bounding-box spatial queries, and smooth animated marker interpolation (`MapOptimizationHelper.kt` / `AnimatedMapMarker.kt`).
4. **Offline Resilience & Event Sync Queue**: Implement an offline mutation queue (`ParentSyncQueue.kt`) with automatic replay when network connection is restored via `NetworkConnectivityObserver`.

## Verification & Output
- Run grep scans to ensure ZERO anti-regression violations and ZERO `./gradlew` invocations.
- Commit all code changes to master using `git commit` (and `git push origin master` if remote is configured).
- Append each completed change to `/data/data/com.termux/files/home/safenest-ecosystem-local/ECOSYSTEM_CHANGELOG.md` in the standard table format:
  `| 2026-07-22T06:xx:xxZ | Parent App PM | master | <Detailed Description> | PASS |`
- Create `handoff.md` in your agent metadata directory `/data/data/com.termux/files/home/safenest-ecosystem-local/.agents/worker_parent_phase2/handoff.md` detailing the changes, verification proof, and changelog lines.
- Send a summary message back to the orchestrator.
