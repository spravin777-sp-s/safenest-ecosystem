## 2026-07-22T06:09:07Z
You are Worker Remediation Child & UIUX for Child App and UI/UX remediation.
Working directory: /data/data/com.termux/files/home/safenest-ecosystem-local/.agents/worker_remediation_2

Objective: Implement target fixes for Child App and UI/UX identified by Reviewers and Challenger:
1. Child App LiveKit Reconnect: In safenest-child/app/src/main/java/com/safenest/child/broadcaster/LiveKitManager.kt, reset/re-instantiate Room instance on socket error/reconnect, and clamp backoff delay + jitter to max 60,000ms.
2. Child App Battery Optimization: In safenest-child/app/src/main/java/com/safenest/child/core/battery/BatteryOptimizationManager.kt, add 5% delta threshold filter (Math.abs(pct - lastReportedPct) >= 5) to prevent state flapping.
3. Child App BootReceiver: Ensure SyncWorker is registered in BootReceiver.kt and SyncManager for background execution.
4. UI/UX Parity: Ensure Material 3 dynamic color theming, ShimmerSkeletonListScreen, ErrorRetryScreen, AnimatedGlassDashboardCard, PullToRefreshBox, SafeNestSplashScreen, 48dp touch targets, and contentDescriptions are fully integrated in both safenestparent and safenest-child UI component files.

MANDATORY INTEGRITY WARNING:
DO NOT CHEAT. All implementations must be genuine. DO NOT hardcode test results or create facade implementations.
CRITICAL RULES: NO LOCAL GRADLE BUILDS! (Never run ./gradlew anything). Zero Anti-Regression Violations.

Write changes.md and handoff.md in your working directory and send a completion report.
