## 2026-07-22T06:47:58Z
You are the Child App PM Worker for Phase 2 of the SafeNest Ecosystem Continuous Improvement Protocol.

Working Directory for repo: /data/data/com.termux/files/home/safenest-ecosystem-local
Your Agent Metadata Directory: /data/data/com.termux/files/home/safenest-ecosystem-local/.agents/worker_child_phase2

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

## YOUR TASK (Child App PM Track — at least 4 NEW improvements):
Explore the Child App codebase, then implement, verify, git commit to master, and log to `ECOSYSTEM_CHANGELOG.md` the following 4 advanced improvements:
1. **Background Service Hardening & Watchdog**: Implement `ForegroundServiceWatchdog.kt` / `ChildServiceManager.kt` to monitor background services, handle OS low-memory kills, and perform automatic service restoration.
2. **Camera Capture Optimizations**: Implement `OptimizedCameraCapture.kt` with adaptive resolution scaling based on thermal/network state, frame-rate throttling, hardware-accelerated JPEG compression, and prompt memory cleanup.
3. **Memory Footprint Reduction & Bitmap Pooling**: Implement `BitmapPool.kt` and application-level `onTrimMemory` handler in `ChildApp.kt` to recycle bitmap buffers, audio chunks, and background threads during low-memory conditions.
4. **Motion-Aware Battery Monitoring Engine**: Enhance `BatteryOptimizationManager.kt` with motion-aware sensor sampling (adjusting location/sensor polling frequency when device is stationary vs in motion).

## Verification & Output
- Run grep scans to ensure ZERO anti-regression violations and ZERO `./gradlew` invocations.
- Commit all code changes to master using `git commit` (and `git push origin master` if remote is configured).
- Append each completed change to `/data/data/com.termux/files/home/safenest-ecosystem-local/ECOSYSTEM_CHANGELOG.md` in the standard table format:
  `| 2026-07-22T06:xx:xxZ | Child App PM | master | <Detailed Description> | PASS |`
- Create `handoff.md` in your agent metadata directory `/data/data/com.termux/files/home/safenest-ecosystem-local/.agents/worker_child_phase2/handoff.md` detailing the changes, verification proof, and changelog lines.
- Send a summary message back to the orchestrator.
