# SafeNest Reviewer DW & Parent Handoff Report

## 1. Observation

Direct observations from file inspection and verification:
- Data-Wiring files reviewed:
  - `supabase/migrations/002_rls_policies.sql` (203 lines)
  - `supabase/functions/_shared/rate_limit.ts` (95 lines)
  - `supabase/functions/request-playback/index.ts` (173 lines)
  - `supabase/functions/generate-livekit-token/index.ts` (152 lines)
  - `supabase/functions/send-fcm/index.ts` (174 lines)
  - `supabase/deploy_functions.sh` (34 lines)
- Parent App files reviewed:
  - Room SSOT: `Daos.kt` (111 lines), `Entities.kt` (187 lines), `CachedChildStatusDao.kt` (24 lines), `OfflineFirstRepositories.kt` (137 lines), `UltimateSyncManager.kt` (98 lines)
  - Network & Resilience: `ConnectivityObserver.kt` (12 lines), `NetworkConnectivityObserver.kt` (69 lines), `OfflineException.kt` (6 lines), `RetryManager.kt` (58 lines), `SupabaseManager.kt` (78 lines), `AppModule.kt` (43 lines)
  - Pagination: `LogRepository.kt` (544 lines)

Anti-Regression & Anti-Violation Observations:
- Zero active `addSnapshotListener` calls in Kotlin source code (verified via `grep_search`).
- All Edge Functions use `.limit(1)` for single-entity queries.
- Primary and backup Supabase URLs and anon keys in `SupabaseManager.kt` are intact.
- Zero local Gradle builds executed (`NO LOCAL GRADLE BUILDS` rule observed).

Defects Identified:
- `002_rls_policies.sql` line 188: `commands_child_select_update` policy is defined `FOR SELECT` only, lacking `FOR UPDATE` permissions for child status updates.
- `SupabaseDataSource.kt` lines 49–54, 65–68, 103–106, 156–158, 178–180, 198–200, 319–321: Injected duplicate `order("created_at", ...).limit(50)` calls conflict with custom range/ordering parameters.

## 2. Logic Chain

1. **Anti-Regression Verification**: Inspected source files and performed pattern searches. Edge functions constrain DB lookups with `limit(1)`. Room DAOs and Firestore log queries apply pagination limits. Zero snapshot listeners are used, satisfying all anti-regression constraints.
2. **Integrity Verification**: Audited implementation details in edge functions, rate limiters, network observers, DAOs, and log repositories. The implementations contain actual Deno/Supabase/Firebase/Room logic without facade, mock shortcuts, or hardcoded test assertions.
3. **Defect Evaluation**:
   - In `002_rls_policies.sql`, RLS blocks UPDATE on commands for authenticated child devices due to missing `FOR UPDATE` grant.
   - In `SupabaseDataSource.kt`, appended `order("created_at", ...).limit(50)` overrides primary ordering and pagination limits.
4. **Verdict Rationale**: Due to the two major operational defects, the review verdict is `REQUEST_CHANGES` to ensure data access and command execution operate correctly.

## 3. Caveats

- No Gradle builds were executed per explicit project rules (`NO LOCAL GRADLE BUILDS!`).
- Syntax and contract validation were performed using static code analysis and inspection against standard Deno/Kotlin/Android SDK rules.

## 4. Conclusion

Review of Data-Wiring and Parent App is complete. Final verdict: **REQUEST_CHANGES**. Full details, verified claims matrix, anti-regression audit, and actionable remediation steps have been recorded in `review.md`.

## 5. Verification Method

To independently verify findings:
1. Check missing RLS update policy on `commands`:
   `grep -n -C 5 "commands_child_select_update" /data/data/com.termux/files/home/safenest-ecosystem-local/supabase/migrations/002_rls_policies.sql`
2. Check duplicate Postgrest order/limit calls:
   `grep -n -C 5 "order(\"created_at" /data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent/app/src/main/java/com/safenest/parent/data/remote/SupabaseDataSource.kt`
3. Verify zero `addSnapshotListener` in `.kt` files:
   `grep -rn "addSnapshotListener" /data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent/app/src/`
