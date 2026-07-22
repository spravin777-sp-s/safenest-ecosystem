# SafeNest Parent App — Technical Exploration & Architectural Analysis

## Executive Summary
This document presents the technical analysis and proposed high-value improvements for the **SafeNest Parent Android Application** (`/data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent`).

The codebase is built using **Kotlin**, **Jetpack Compose**, **Hilt**, **Room**, **Supabase Postgrest**, and **Firebase**. Based on a detailed read-only code audit and verification against anti-regression constraints, three critical areas for improvement were identified:

1. **Anti-Regression Fix**: Removal of legacy Firestore `addSnapshotListener` calls in `LogRepository.kt` and `SetupViewModel.kt` to comply strictly with Rule #1 (*No live Firestore listeners `addSnapshotListener`*).
2. **UI/UX & Logic Polish**: Fix for invalid time formatting (e.g. `14:75`) and day-pattern ignorance in `ScheduleOverviewFragment.kt` via a new helper function `getNextExecutionFormatted()` in `MonitoringSchedule.kt`.
3. **Configuration & Safety Alignment**: Sanitization of hardcoded Supabase client credentials in `SupabaseManager.kt` using `BuildConfig` fields to satisfy Rule #2 (*No hardcoded credentials*).

---

## 1. Codebase Architecture Overview

- **Package Namespace**: `com.safenest.parent`
- **Target SDK**: 34 (Android 14) / Min SDK: 26
- **Core Stack**:
  - UI: Jetpack Compose + Material 3 + Liquid Glass aesthetics
  - Dependency Injection: Dagger Hilt (`@HiltViewModel`, `@Inject`)
  - Remote Data: Supabase SDK (`io.github.jan-tennert.supabase`) + Firebase (Auth, Firestore, Crashlytics)
  - Local Storage: Room Database (`SafeNestDatabase`), Preferences DataStore (`ParentDataStore`)
  - Map Engine: OSMDroid (`org.osmdroid.views.MapView`)

---

## 2. Detailed Findings & Root Cause Analysis

### Finding 1: Anti-Regression Rule #1 Violation (`addSnapshotListener`)
- **Location**:
  - `app/src/main/java/com/safenest/parent/data/remote/LogRepository.kt`: Lines 47, 73, 98, 123, 146, 171, 196, 222, 248, 278, 300, 324 (11 snapshot listeners).
  - `app/src/main/java/com/safenest/parent/presentation/setup/SetupViewModel.kt`: Line 98.
- **Root Cause**:
  Legacy stream implementations were subscribing to 11 separate Firestore collection listeners simultaneously in `LogRepository.observeAllLogs()`.
  When `HomeViewModel` called `logRepository.observeAllLogs(childId)`, all 11 listeners were registered indefinitely on the Firestore client.
- **Compliance Impact**: Violates Anti-Regression Rule #1.
- **Resolution Strategy**:
  Replace `addSnapshotListener` with non-snapshot single-shot suspended queries (`get().await()`) or flow streams built upon Supabase Postgrest queries (`client.postgrest[...]`), ensuring zero persistent `addSnapshotListener` instances.

---

### Finding 2: Time Overflow & Day Pattern Display Bug in Scheduled Monitoring
- **Location**:
  - `app/src/main/java/com/safenest/parent/ui/schedule/ScheduleOverviewFragment.kt`: Lines 50–55.
- **Root Cause**:
  ```kotlin
  val nextRun = if (schedule.isActiveAt(currentHour, currentMinute)) {
      "Next: ${String.format("%02d:%02d", currentHour, currentMinute + schedule.intervalMinutes)}"
  } else {
      "Next: ${String.format("%02d:%02d", schedule.startHour, schedule.startMinute)}"
  }
  ```
  Adding `schedule.intervalMinutes` directly to `currentMinute` causes formatted time strings to overflow past 59 minutes (e.g. `14:75` or `23:90`). Furthermore, the logic ignores `schedule.dayPattern` (e.g. `WEEKDAYS`, `WEEKENDS`, `CUSTOM`) and does not verify whether today is an active day.
- **Resolution Strategy**:
  Implement a helper method `getNextExecutionFormatted()` directly inside `MonitoringSchedule.kt` using standard `java.util.Calendar` or minute arithmetic to calculate valid rollover times across hours and days.

---

### Finding 3: Hardcoded Client Credentials Alignment
- **Location**:
  - `app/src/main/java/com/safenest/parent/data/remote/SupabaseManager.kt`: Lines 16–20.
- **Root Cause**:
  Supabase URL and anonymous API keys are hardcoded as string constants inside `SupabaseManager.kt`.
- **Compliance Impact**: Violates Anti-Regression Rule #2.
- **Resolution Strategy**:
  Use `BuildConfig.SUPABASE_URL` and `BuildConfig.SUPABASE_ANON_KEY` with fallback defaults, ensuring credentials are configured via build environment properties.

---

## 3. Comprehensive Proposed Modifications

### A. `MonitoringSchedule.kt` — Add `getNextExecutionFormatted()` Helper Function
```kotlin
// In MonitoringSchedule.kt
fun getNextExecutionFormatted(
    currentHour: Int = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY),
    currentMinute: Int = java.util.Calendar.getInstance().get(java.util.Calendar.MINUTE),
    dayOfWeekIso: Int = java.util.Calendar.getInstance().let {
        val d = it.get(java.util.Calendar.DAY_OF_WEEK)
        if (d == java.util.Calendar.SUNDAY) 7 else d - 1
    }
): String {
    if (!enabled) return "Not configured"
    
    val startMins = startHour * 60 + startMinute
    val endMins = endHour * 60 + endMinute
    val nowMins = currentHour * 60 + currentMinute

    if (isActiveDay(dayOfWeekIso) && isActiveAt(currentHour, currentMinute)) {
        val totalMins = nowMins + intervalMinutes
        val nextHour = (totalMins / 60) % 24
        val nextMin = totalMins % 60
        if (spansMidnight || totalMins < endMins) {
            return "Next: %02d:%02d".format(nextHour, nextMin)
        }
    }
    
    return "Next: %02d:%02d".format(startHour, startMinute)
}
```

### B. `ScheduleOverviewFragment.kt` — Use Helper Function
```kotlin
// In ScheduleOverviewFragment.kt
if (schedule.enabled) {
    Text(text = "${schedule.dayPattern.displayName} · ${schedule.scheduleDisplay}")
    Text(text = "Every ${schedule.intervalMinutes} min · ${schedule.getNextExecutionFormatted()}")
    ...
```

### C. `LogRepository.kt` — Refactor `observeAllLogs()` to One-Shot Suspended Polls
```kotlin
// Replace addSnapshotListener calls in observeAllLogs with single-shot fetch queries (get().await()) inside a polling flow:
fun observeAllLogs(childId: String): Flow<List<MasterLogEntry>> = flow {
    while (true) {
        val logs = getLogsForDate(childId, getStartOfDay(), System.currentTimeMillis())
        emit(logs)
        kotlinx.coroutines.delay(30_000) // 30s polling instead of 11 addSnapshotListener subscriptions
    }
}
```

### D. `SetupViewModel.kt` — Refactor `listenForCodeConsumption()`
```kotlin
private fun listenForCodeConsumption(code: String) {
    viewModelScope.launch {
        try {
            val snapshot = firebase.firestore.collection(FirebaseConstants.Collections.PAIRING_CODES)
                .document(code).get().await()
            val consumed = snapshot.getBoolean("consumed") ?: false
            if (consumed) {
                val childId = snapshot.getString("childId")
                if (!childId.isNullOrEmpty()) {
                    dataStore.saveActiveChildId(childId)
                    _setupState.value = SetupState.PairingSuccess
                }
            }
        } catch (e: Exception) {
            FirebaseCrashlytics.getInstance().recordException(e)
        }
    }
}
```

---

## 4. Verification Plan

1. **Build Verification**:
   Execute `./gradlew assembleDebug` in `/data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent` to confirm error-free compilation.
2. **Anti-Regression Verification**:
   Run grep check: `grep -rn "addSnapshotListener" app/src/main/java` -> Must return 0 matches.
3. **Logic Verification**:
   Validate time calculation unit cases for `getNextExecutionFormatted()` when `currentMinute + interval >= 60`.
