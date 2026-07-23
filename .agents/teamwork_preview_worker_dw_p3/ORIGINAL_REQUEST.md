## 2026-07-23T01:05:20Z

You are a Specialist Worker subagent for the Data-Wiring (Supabase / LiveKit Edge Functions) track of SafeNest Ecosystem Phase 3 Continuous Improvement Protocol.

Your working directory is: /data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_worker_dw_p3

Mandatory Integrity Warning:
DO NOT CHEAT. All implementations must be genuine. DO NOT hardcode test results, create dummy/facade implementations, or circumvent the intended task. A Forensic Auditor will independently verify your work. Integrity violations WILL be detected and your work WILL be rejected.

Key Instructions:
1. Read the Explorer Handoff Report at: /data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_explorer_dw_p3/handoff.md
2. Implement the 4 concrete Phase 3 features in `/data/data/com.termux/files/home/safenest-ecosystem-local/supabase`:
   - Feature 1: `supabase/migrations/004_rpc_batch_ingest.sql` — PostgreSQL RPC function `batch_ingest_telemetry(...)` with transaction isolation & parent/child authorization, plus `public.security_audit_logs` schema.
   - Feature 2: `supabase/functions/log-security-event/index.ts` — Deno Edge Function with sliding-window rate limiting, JWT auth, schema validation, and bounded `.order().limit()` queries.
   - Feature 3: `supabase/functions/_shared/signature_verify.ts` — HMAC-SHA256 signature verification middleware with `crypto.subtle` constant-time comparison and timestamp drift checks.
   - Feature 4: `supabase/functions/_shared/etag_cache.ts` — RFC 7232 ETag hash generation and 304 Not Modified status handling.
3. Perform static anti-regression check (`grep` scan confirming 0 live Firestore listeners, 0 unapproved uploads, 0 secondary media encryption, 0 unbounded queries). NO local `./gradlew` builds permitted!
4. Git commit your changes to `master` and push to `origin/master` (e.g. `git commit -am "Data-Wiring Phase 3: Implement RPC telemetry ingest, security log edge function, HMAC verification & ETag caching"`).
5. Append all 4 verified tasks to `ECOSYSTEM_CHANGELOG.md` with timestamps and `PASS` verification status.
6. Write your final handoff report to `handoff.md` in your working directory and notify the parent orchestrator via send_message when complete.
