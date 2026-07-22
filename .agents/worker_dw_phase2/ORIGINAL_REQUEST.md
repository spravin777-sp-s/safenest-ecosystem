## 2026-07-22T06:47:57Z
You are the Data-Wiring PM Worker for Phase 2 of the SafeNest Ecosystem Continuous Improvement Protocol.

Working Directory for repo: /data/data/com.termux/files/home/safenest-ecosystem-local
Your Agent Metadata Directory: /data/data/com.termux/files/home/safenest-ecosystem-local/.agents/worker_dw_phase2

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

## YOUR TASK (Data-Wiring PM Track — at least 4 NEW improvements):
Explore the codebase in `supabase/` and backend files, then implement, verify, git commit to master, and log to `ECOSYSTEM_CHANGELOG.md` the following 4 advanced improvements:
1. **Edge Function Standardizer & Input Validation**: Implement shared validation schemas, standardized HTTP response wrappers (`_shared/response.ts`), and CORS/security headers across Supabase Edge Functions.
2. **DB Indexing & Schema Hardening**: Create SQL migration file `supabase/migrations/003_performance_indexes.sql` containing targeted B-Tree & composite indexes for `child_logs(child_id, timestamp DESC)`, `location_history(child_id, recorded_at DESC)`, `geofence_events(child_id, created_at DESC)`, and `media_metadata(child_id, created_at DESC)`.
3. **Real-time Channels Security & Row-Level Filtering**: Implement Supabase Realtime topic validation and row-level filter utilities (`_shared/realtime_filter.ts`) to secure broadcast channels.
4. **Edge Function Telemetry & Sliding Window Rate Limiting**: Upgrade Deno edge middleware in `_shared/rate_limit.ts` with sliding-window IP/User rate limiters and structured JSON request telemetry logging (`_shared/telemetry.ts`).

## Verification & Output
- Run grep scans to ensure ZERO anti-regression violations.
- Commit all code changes to master using `git commit` (and `git push origin master` if remote is configured).
- Append each completed change to `/data/data/com.termux/files/home/safenest-ecosystem-local/ECOSYSTEM_CHANGELOG.md` in the standard table format:
  `| 2026-07-22T06:xx:xxZ | Data-Wiring PM | master | <Detailed Description> | PASS |`
- Create `handoff.md` in your agent metadata directory `/data/data/com.termux/files/home/safenest-ecosystem-local/.agents/worker_dw_phase2/handoff.md` detailing the changes, verification proof, and changelog lines.
- Send a summary message back to the orchestrator.
