## 2026-07-22T05:52:56Z
You are Worker DW for the Data-Wiring PM team area.
Working directory: /data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_worker_dw

Objective: Implement the 3 Data-Wiring improvements defined in /data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_explorer_dw/analysis.md:
1. Create /data/data/com.termux/files/home/safenest-ecosystem-local/supabase/migrations/002_rls_policies.sql with complete RLS policies and performance indexes for all tables.
2. Create /data/data/com.termux/files/home/safenest-ecosystem-local/supabase/functions/_shared/rate_limit.ts (rate limiting middleware) and /data/data/com.termux/files/home/safenest-ecosystem-local/supabase/functions/request-playback/index.ts (FCM request-playback edge function).
3. Harden generate-livekit-token/index.ts and send-fcm/index.ts with rate limiting and bounded reads, and create deployment script /data/data/com.termux/files/home/safenest-ecosystem-local/supabase/deploy_functions.sh.

MANDATORY INTEGRITY WARNING:
DO NOT CHEAT. All implementations must be genuine. DO NOT hardcode test results, create dummy/facade implementations, or circumvent the intended task. A Forensic Auditor will independently verify your work. Integrity violations WILL be detected and your work WILL be rejected.

CRITICAL RULES:
- NO LOCAL GRADLE BUILDS! Never run `./gradlew` anything.
- DO NOT REMOVE ANY API KEYS, SECRETS, OR CREDENTIALS. Hardcoded keys stay. Secrets circuit breaker is DISABLED.
- ZERO Anti-Regression Violations (bounded DB queries with orderBy + limit).

Write changes.md and handoff.md in your working directory, verify implementation syntax/layout, and send completion report.
