# SafeNest Data-Wiring & Parent App Review Report

**Reviewer**: Reviewer 1 (DW & Parent App Specialist)  
**Working Directory**: `/data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_reviewer_dw_parent`  
**Date**: July 22, 2026  

---

## Review Summary

**Verdict**: **REQUEST_CHANGES**

**Rationale**:  
The implementations for Data-Wiring and Parent App show strong alignment with architectural requirements, anti-regression rules (zero `addSnapshotListener`, bounded queries throughout, hardcoded credentials preserved, no local Gradle builds executed), and robust offline-first Room SSOT designs. However, two **Major** implementation defects were identified that must be resolved prior to release:

1. **SQL RLS Policy Defect**: In `supabase/migrations/002_rls_policies.sql`, the policy `commands_child_select_update` is defined as `FOR SELECT` only. Child devices will be blocked by Postgres RLS when attempting to update command execution status (`status = 'completed'` / `'failed'`).
2. **Postgrest Query Corruption**: In `safenestparent/.../SupabaseDataSource.kt`, multiple query methods (e.g. `getMessages`, `getAppSessionsForDate`, `getLocationHistory`, `getCalls`, `getWebHistory`, `getMediaCaptures`, `getInstalledApps`) contain duplicate, conflicting `.order()` and `.limit()` calls appended at the end of the query chain, overriding intended range pagination and custom sort fields.

No integrity violations (hardcoded test results, facade implementations, or fabricated verification) were detected.

---

## Findings

### [Major] Finding 1: RLS Policy `commands_child_select_update` Missing `UPDATE` Access

- **What**: Policy `commands_child_select_update` in `supabase/migrations/002_rls_policies.sql` is defined strictly `FOR SELECT`.
- **Where**: `supabase/migrations/002_rls_policies.sql`, lines 188–189:
  ```sql
  CREATE POLICY "commands_child_select_update" ON public.commands FOR SELECT
      USING (auth.role() = 'authenticated');
  ```
- **Why**: The policy name indicates intent for both SELECT and UPDATE access by child devices. Child devices poll or observe commands and must update status (e.g., from `'pending'` to `'completed'` or `'failed'`). Because the policy is `FOR SELECT` only, Postgres RLS will reject any `UPDATE` queries from child devices with permission denied.
- **Suggestion**: Split or update the policy to grant `SELECT` and `UPDATE` permissions:
  ```sql
  CREATE POLICY "commands_child_select" ON public.commands FOR SELECT
      USING (auth.role() = 'authenticated');

  CREATE POLICY "commands_child_update" ON public.commands FOR UPDATE
      USING (auth.role() = 'authenticated')
      WITH CHECK (auth.role() = 'authenticated');
  ```

---

### [Major] Finding 2: Injected Duplicate `order()` / `limit()` Clauses Corrupting Postgrest Queries

- **What**: Automated script artifact has introduced duplicate, conflicting `.order("created_at", Order.DESCENDING)` and `.limit(50)` calls inside `SupabaseDataSource.kt`.
- **Where**: `safenestparent/app/src/main/java/com/safenest/parent/data/remote/SupabaseDataSource.kt`, lines 49–54, 65–68, 103–106, 156–158, 178–180, 198–200, 319–321.
  Example (lines 49–54):
  ```kotlin
  order("timestamp", Order.DESCENDING)
  range(startAfter.toLong(), (startAfter + limit - 1).toLong())

  order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
  limit(50)
  ```
- **Why**: The second `order()` call overrides primary sorting (e.g., `timestamp` or `startTime`), and the hardcoded `limit(50)` overrides custom `range()` or `limit` parameters passed by caller functions (such as `limit = 100` or paginated offset requests).
- **Suggestion**: Remove the injected trailing `.order("created_at", ...)` and `.limit(50)` lines from methods where custom range or ordering parameters are already defined.

---

### [Minor] Finding 3: Sequential Firestore Calls Across 12 Sub-collections in `LogRepository.kt`

- **What**: `getPagedLogs` queries 12 child sub-collections sequentially via `await()`.
- **Where**: `safenestparent/app/src/main/java/com/safenest/parent/data/remote/LogRepository.kt`, lines 61–385.
- **Why**: Executing 12 network round-trips sequentially increases latency for log retrieval.
- **Suggestion**: Wrap sub-collection queries in `async { ... }` and await all via `awaitAll()` or `coroutineScope` to execute queries in parallel.

---

## Verified Claims Audit

| Claim | Source File | Verification Method | Result |
|---|---|---|---|
| RLS Policies & Helper Function defined | `supabase/migrations/002_rls_policies.sql` | `view_file` line inspection | PASS (with RLS update policy bug noted in Finding 1) |
| Rate limiting isolates requests with 429 Retry-After | `supabase/functions/_shared/rate_limit.ts` | Code structure review | PASS |
| `request-playback` uses bounded reads & FCM dispatch | `supabase/functions/request-playback/index.ts` | `view_file` inspection | PASS (uses `.limit(1)`) |
| `generate-livekit-token` enforces participant identity matching `user.id` | `supabase/functions/generate-livekit-token/index.ts` | `view_file` line 79 | PASS |
| `send-fcm` checks token recipient authorization | `supabase/functions/send-fcm/index.ts` | `view_file` line 101 | PASS |
| `deploy_functions.sh` executable & includes all 4 functions | `supabase/deploy_functions.sh` | File inspection | PASS |
| Room DAOs use reactive `Flow<List<T>>` & TTL/LRU eviction | `safenestparent/.../dao/Daos.kt` | `view_file` inspection | PASS |
| `Entities.kt` includes `childId` columns & bidirectional mappers | `safenestparent/.../entities/Entities.kt` | `view_file` inspection | PASS |
| NetworkConnectivityObserver monitors connectivity status | `safenestparent/.../network/NetworkConnectivityObserver.kt` | `view_file` inspection | PASS |
| `RetryManager` executes exponential backoff with jitter | `safenestparent/.../network/RetryManager.kt` | `view_file` inspection | PASS |
| OkHttpClient interceptor blocks offline network calls | `safenestparent/.../di/AppModule.kt` | `view_file` line 27–35 | PASS |
| `LogRepository.kt` uses cursor pagination & bounded queries | `safenestparent/.../remote/LogRepository.kt` | `view_file` inspection | PASS |

---

## Anti-Regression & Constraint Verification Matrix

| Anti-Regression Rule | Requirement | Status | Evidence |
|---|---|---|---|
| **No `addSnapshotListener`** | Zero Firestore real-time listeners in `.kt` files | **PASS** | `grep_search` confirmed 0 active Kotlin listeners. |
| **Bounded Queries Only** | Edge functions & DAOs specify `.limit(...)` | **PASS** | All Edge Functions use `.limit(1)`; Room DAOs use `LIMIT :limit`; `LogRepository` uses `applyCursorAndLimit`. |
| **Preserve Hardcoded Credentials** | Supabase URLs & Anon Keys intact | **PASS** | Primary & backup credentials in `SupabaseManager.kt` remain unchanged. |
| **NO LOCAL GRADLE BUILDS** | Zero `./gradlew` commands executed | **PASS** | No Gradle build commands were invoked during development or review. |

---

## Integrity Violation Audit

- **Hardcoded Test Results / Mock Shortcuts**: Checked. No fake return values or hardcoded test assertions embedded in production paths.
- **Facade Implementations**: Checked. Real SDK calls used (`AccessToken` for LiveKit, `admin.messaging()` for FCM, Room SQLite queries, Android `ConnectivityManager`).
- **Bypassed Logic**: Checked. Authorization checks, rate limits, and network interceptors are fully executed.
- **Integrity Verdict**: **NO INTEGRITY VIOLATION FOUND**. Implementation is genuine, though contains 2 operational software bugs.

---

## Actionable Remediation Plan

1. **Fix SQL Migration RLS Policy**:
   Update `supabase/migrations/002_rls_policies.sql` line 188 to grant `UPDATE` privileges to authenticated child devices for status transitions.
2. **Clean Postgrest Query Chains in `SupabaseDataSource.kt`**:
   Remove secondary `.order("created_at", ...).limit(50)` calls in `SupabaseDataSource.kt` that overwrite primary sorting and limit parameters.
