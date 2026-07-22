# SafeNest Data-Wiring Implementation Changes

## Summary of Changes

### 1. DB Migration: `supabase/migrations/002_rls_policies.sql` (Created)
- Added `public.is_parent_of_child(p_child_id UUID)` helper function with `SECURITY DEFINER` and `STABLE` attributes.
- Configured fine-grained RLS policies for `fcm_device_tokens` (`select_own`, `insert_own`, `update_own`, `delete_own`).
- Configured fine-grained RLS policies for `livekit_sessions` (`select_auth`, `insert_own`, `update_own`).
- Created `public.children` table schema and RLS policy (`children_parent_all`) allowing full management by the parent.
- Created telemetry & monitoring tables (`messages`, `locations`, `alerts`) with parent SELECT policies based on parent-child authorization and child authenticated INSERT policies.
- Created `commands` table with parent full control (`commands_parent_all`) and child SELECT policy (`commands_child_select_update`).
- Created performance indexes for bounded query optimization (`idx_fcm_tokens_user`, `idx_livekit_sessions_created`, `idx_children_parent`, `idx_messages_child_ts`, `idx_locations_child_ts`, `idx_alerts_child_ts`, `idx_commands_child_status`).

### 2. Rate Limiting Middleware & FCM Request-Playback Edge Function (Created)
- **`supabase/functions/_shared/rate_limit.ts`**:
  - Implemented `checkRateLimit` and `rateLimitResponse` middleware.
  - In-memory rate limiting store with 30-second interval automatic garbage collection.
  - Client identification via JWT payload `sub` with fallback to `x-forwarded-for`/`cf-connecting-ip`.
  - HTTP 429 response formatter returning `Retry-After`, `X-RateLimit-Limit`, `X-RateLimit-Remaining`, `X-RateLimit-Reset` headers.
- **`supabase/functions/request-playback/index.ts`**:
  - Implemented Deno edge function handling remote media playback requests.
  - Enforced rate limiting at 10 requests per minute per user.
  - Supabase JWT Auth validation.
  - Body payload validation for `childId`, `mediaType` ("audio", "video", "front_camera", "back_camera", "screen"), and `durationSeconds`.
  - Bounded database queries (`.order('updated_at', { ascending: false }).limit(1)`) on `children` and `fcm_device_tokens` tables.
  - Firebase Admin SDK messaging dispatch sending `type: "request_playback"` data payload to target child device token.

### 3. Edge Function Hardening & Deployment Script (Modified / Created)
- **`supabase/functions/generate-livekit-token/index.ts`**:
  - Integrated `checkRateLimit` middleware (max 20 requests per minute).
  - Enforced identity hardening: `participantName` must match authenticated `user.id`.
  - Enforced room authorization check: bounded read on `livekit_sessions` (`.order('created_at', { ascending: false }).limit(1)`), verifying parent-child ownership if room created by child. Automatically records new room sessions.
  - Preserved LiveKit API key/secret environment variable retrieval (`LIVEKIT_API_KEY`, `LIVEKIT_API_SECRET`).
- **`supabase/functions/send-fcm/index.ts`**:
  - Integrated `checkRateLimit` middleware (max 15 requests per minute).
  - Implemented target token authorization check: bounded lookup on `fcm_device_tokens` (`.order('updated_at', { ascending: false }).limit(1)`), verifying recipient token belongs to authenticated `user.id` or child owned by `user.id`.
  - Enforced payload type schema validation (`"live_view"`, `"request_playback"`, `"alert"`, `"pair_request"`).
  - Preserved Firebase service account JSON environment variable retrieval (`FIREBASE_SERVICE_ACCOUNT_JSON`).
- **`supabase/deploy_functions.sh`**:
  - Created executable deployment script for Edge Functions (`generate-livekit-token`, `send-fcm`, `drive-upload-token`, `request-playback`).
  - Added CLI presence check for `supabase` and automated non-JWT-verifying function deployment commands.
