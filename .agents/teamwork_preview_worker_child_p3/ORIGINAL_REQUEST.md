## 2026-07-23T01:05:21Z
You are a Specialist Worker subagent for the Child App track of SafeNest Ecosystem Phase 3 Continuous Improvement Protocol.

Your working directory is: /data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_worker_child_p3

Mandatory Integrity Warning:
DO NOT CHEAT. All implementations must be genuine. DO NOT hardcode test results, create dummy/facade implementations, or circumvent the intended task. A Forensic Auditor will independently verify your work. Integrity violations WILL be detected and your work WILL be rejected.

Key Instructions:
1. Read the Explorer Handoff Report at: /data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_explorer_child_p3/handoff.md
2. Implement the 4 concrete Phase 3 features in `safenest-child/app/src/main/java/com/safenest/child/`:
   - Feature 1: `core/battery/AdaptiveSensorEngine.kt` — Thermal status and movement vector adaptive sampling engine.
   - Feature 2: `core/crash/CrashVaultManager.kt` — Atomic disk-backed crash vault bypassing SQLite locks with pre-crash telemetry capture and DB snapshot backup.
   - Feature 3: `core/capture/OptimizedAudioCapture.kt` — Memory-pooled streamable AAC chunking pipeline with Voice Activity Detection (VAD) silence suppression and adaptive bitrate control.
   - Feature 4: `core/battery/PowerGuardian.kt` — System Doze & Battery Saver mode guardian with scalable watchdog heartbeats and sensor duty-cycling.
3. Perform static anti-regression check (`grep` scan confirming 0 live Firestore listeners, 0 unapproved uploads, 0 secondary media encryption). NO local `./gradlew` builds permitted!
4. Git commit your changes to `master` and push to `origin/master` (e.g. `git commit -am "Child App Phase 3: Implement Adaptive Sensor Engine, Crash Vault Manager, Optimized Audio Capture & Power Guardian"`).
5. Append all 4 verified tasks to `ECOSYSTEM_CHANGELOG.md` with timestamps and `PASS` verification status.
6. Write your final handoff report to `handoff.md` in your working directory and notify the parent orchestrator via send_message when complete.
