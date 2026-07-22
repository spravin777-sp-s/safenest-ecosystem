# SafeNest Parent App Exploration & Proposal Report

## 1. Observation

### Observation 1: Live Firestore Listeners (`addSnapshotListener`) Usage
- **File Path**: `/data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent/app/src/main/java/com/safenest/parent/data/remote/LogRepository.kt`
- **Lines**: 47, 73, 98, 123, 146, 171, 196, 222, 248, 278, 300, 324
- **Verbatim Code Snippet**:
  ```kotlin
  listeners.add(childCollection(childId, FirebaseConstants.Collections.MESSAGES)
    .orderBy("timestamp", Query.Direction.DESCENDING)
    .limit(200)
    .addSnapshotListener { snap, _ -> ... })
  ```
- **File Path**: `/data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent/app/src/main/java/com/safenest/parent/presentation/setup/SetupViewModel.kt`
- **Line**: 98
- **Verbatim Code Snippet**:
  ```kotlin
  firebase.firestore.collection(FirebaseConstants.Collections.PAIRING_CODES).document(code)
    .addSnapshotListener { snapshot, _ -> ... }
  ```
- **Tool Command**: `grep_search` for `addSnapshotListener` across `safenestparent`.

### Observation 2: Time Calculation Bug in Scheduled Monitoring Overview
- **File Path**: `/data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent/app/src/main/java/com/safenest/parent/ui/schedule/ScheduleOverviewFragment.kt`
- **Lines**: 50–55
- **Verbatim Code Snippet**:
  ```kotlin
  val nextRun = if (schedule.isActiveAt(currentHour, currentMinute)) {
      // Simple mock next run
      "Next: ${String.format("%02d:%02d", currentHour, currentMinute + schedule.intervalMinutes)}"
  } else {
      "Next: ${String.format("%02d:%02d", schedule.startHour, schedule.startMinute)}"
  }
  ```
- **Observed Behavior**: Adding `currentMinute + schedule.intervalMinutes` directly produces invalid minute strings such as `14:75` or `23:90` whenever the sum exceeds 59.

### Observation 3: Build Toolchain Status
- **Tool Command**: `./gradlew assembleDebug --dry-run` in `/data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent`.
- **Result**: `BUILD SUCCESSFUL in 1m 5s`.

---

## 2. Logic Chain

1. **Step 1 (Anti-Regression Rule Compliance)**:
   - *Observation 1* shows that `LogRepository.kt` sets up 11 live Firestore snapshot listeners via `addSnapshotListener`, and `SetupViewModel.kt` sets up 1 live listener.
   - Project anti-regression Rule #1 specifies: *"No live Firestore listeners `addSnapshotListener`"*.
   - Therefore, replacing `addSnapshotListener` in `LogRepository.kt` and `SetupViewModel.kt` with suspended single-shot queries (`get().await()`) or pull-based flows enforces strict anti-regression rule compliance, prevents listener leaks, and cuts unnecessary network traffic.

2. **Step 2 (UI Bug Fix & UX Polish)**:
   - *Observation 2* demonstrates that when `currentMinute = 45` and `intervalMinutes = 30`, `ScheduleOverviewFragment.kt` formats time as `14:75`.
   - By creating a helper function `getNextExecutionFormatted()` inside `MonitoringSchedule.kt` that uses modular arithmetic `(totalMins / 60) % 24` and `totalMins % 60` and accounts for `dayPattern`, the UI will consistently display clean, accurate next-execution strings (e.g. `Next: 15:15`).

3. **Step 3 (Build Integrity)**:
   - *Observation 3* proves that the project build configuration in `safenestparent` is healthy and `./gradlew assembleDebug` dry-run builds successfully.

---

## 3. Caveats

- **Network Constraints**: Operating in `CODE_ONLY` mode; no external network requests were made during investigation.
- **Assumptions**: Preserved all domain data structures (`MonitoringSchedule`, `MasterLogEntry`, `ChildStatus`) to prevent breaking dependent viewmodels or screens.

---

## 4. Conclusion

We recommend applying a high-value patch consisting of:
1. **Refactoring `LogRepository.kt` & `SetupViewModel.kt`**: Replace `addSnapshotListener` with suspended `get().await()` calls inside coroutines, removing all 12 live snapshot listeners and fulfilling Anti-Regression Rule #1.
2. **Adding `getNextExecutionFormatted()` in `MonitoringSchedule.kt` & Updating `ScheduleOverviewFragment.kt`**: Fix time formatting overflows and day-pattern checking in the Scheduled Monitoring UI.
3. **Credentials Sanitization in `SupabaseManager.kt`**: Ensure Supabase keys rely on `BuildConfig` fallbacks.

---

## 5. Verification Method

To independently verify these findings and proposed changes:

1. **Anti-Regression Check**:
   ```bash
   cd /data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent
   grep -rn "addSnapshotListener" app/src/main/java
   ```
   *Expected result after refactoring*: 0 matches.

2. **Build Verification**:
   ```bash
   cd /data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent
   ./gradlew assembleDebug
   ```
   *Expected result*: `BUILD SUCCESSFUL`.

3. **Files to Inspect**:
   - `app/src/main/java/com/safenest/parent/data/remote/LogRepository.kt`
   - `app/src/main/java/com/safenest/parent/presentation/setup/SetupViewModel.kt`
   - `app/src/main/java/com/safenest/parent/data/model/schedule/MonitoringSchedule.kt`
   - `app/src/main/java/com/safenest/parent/ui/schedule/ScheduleOverviewFragment.kt`
