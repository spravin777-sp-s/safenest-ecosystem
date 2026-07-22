## 2026-07-22T04:00:13Z
You are Worker 1 (Data-Wiring domain).
Working directory: `/data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_worker_data_wiring`
Project root: `/data/data/com.termux/files/home/safenest-ecosystem-local`

MANDATORY INTEGRITY WARNING:
DO NOT CHEAT. All implementations must be genuine. DO NOT hardcode test results, create dummy/facade implementations, or circumvent the intended task. A Forensic Auditor will independently verify your work. Integrity violations WILL be detected and your work WILL be rejected.

Your Task:
Implement the Data-Wiring security hardening and schema migration in `/data/data/com.termux/files/home/safenest-ecosystem-local/supabase`:

1. Read Explorer report at `/data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_explorer_data_wiring/handoff.md` and reference proposed files:
   - Proposed CORS module: `/data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_explorer_data_wiring/proposed_cors.ts` -> create `supabase/functions/_shared/cors.ts`
   - Proposed send-fcm function: `/data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_explorer_data_wiring/proposed_send_fcm_index.ts` -> write `supabase/functions/send-fcm/index.ts`
   - Proposed generate-livekit-token function: `/data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_explorer_data_wiring/proposed_generate_livekit_token_index.ts` -> write `supabase/functions/generate-livekit-token/index.ts`
   - Proposed SQL migration: `/data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_explorer_data_wiring/proposed_20260722000000_init_safenest_schema.sql` -> write `supabase/migrations/20260722000000_init_safenest_schema.sql`

2. Anti-Regression Rules: Ensure zero hardcoded credentials, zero live Firestore listeners, zero secondary media encryption, zero unapproved media uploads.

3. Verify files are created/updated correctly and report results in `handoff.md` in your working directory. Send a message to parent when done.
