# BRIEFING — 2026-07-22T04:00:20Z

## Mission
Implement the Data-Wiring security hardening and schema migration in `/data/data/com.termux/files/home/safenest-ecosystem-local/supabase`.

## 🔒 My Identity
- Archetype: implementer
- Roles: implementer, qa, specialist
- Working directory: /data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_worker_data_wiring
- Original parent: aa673e6f-133e-473d-97e1-2f91ca08166d
- Milestone: Data-Wiring Hardening and Schema Migration

## 🔒 Key Constraints
- Anti-Regression Rules: Ensure zero hardcoded credentials, zero live Firestore listeners, zero secondary media encryption, zero unapproved media uploads.
- Do NOT cheat or hardcode test results.
- Minimal change principle.

## Current Parent
- Conversation ID: aa673e6f-133e-473d-97e1-2f91ca08166d
- Updated: 2026-07-22T04:00:20Z

## Task Summary
- **What to build**: Create/update Supabase edge functions and migration based on proposed files from Explorer.
  1. `supabase/functions/_shared/cors.ts` from Explorer `proposed_cors.ts`
  2. `supabase/functions/send-fcm/index.ts` from Explorer `proposed_send_fcm_index.ts`
  3. `supabase/functions/generate-livekit-token/index.ts` from Explorer `proposed_generate_livekit_token_index.ts`
  4. `supabase/migrations/20260722000000_init_safenest_schema.sql` from Explorer `proposed_20260722000000_init_safenest_schema.sql`
- **Success criteria**: Files copied/integrated properly, verified, tested, clean handoff report written, message sent to parent.

## Change Tracker
- **Files modified**: [TBD]
- **Build status**: [TBD]
- **Pending issues**: None

## Quality Status
- **Build/test result**: [TBD]
- **Lint status**: [TBD]
- **Tests added/modified**: [TBD]

## Loaded Skills
- None

## Artifact Index
- ORIGINAL_REQUEST.md — Original request instructions
- BRIEFING.md — Working context and memory
- progress.md — Task execution heartbeat
- handoff.md — Final handoff report
