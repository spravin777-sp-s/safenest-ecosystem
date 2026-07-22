# Explorer Handoff Report — Data-Wiring Domain

## 1. Observation
Direct findings from inspectable files in `/data/data/com.termux/files/home/safenest-ecosystem-local/supabase`:

- **File 1**: `supabase/functions/send-fcm/index.ts`
  - Lines 4–15:
    ```typescript
    serve(async (req) => {
      if (req.method !== 'POST') {
        return new Response(JSON.stringify({ error: "Method Not Allowed" }), { status: 405, headers: { "Content-Type": "application/json" } });
      }

      let body;
      try {
        body = await req.json();
      } catch (e) {
        return new Response(JSON.stringify({ error: "Invalid JSON body" }), { status: 400, headers: { "Content-Type": "application/json" } });
      }
    ```
    *Observation*: Does NOT check `Authorization` header, does NOT instantiate `supabaseClient.auth.getUser()`. Any request to this endpoint executes FCM send logic without authentication.
  - Line 5: Returns HTTP 405 for `OPTIONS` HTTP requests without standard CORS response headers (`Access-Control-Allow-Origin`, `Access-Control-Allow-Headers`, `Access-Control-Allow-Methods`).
  - Lines 50-55: Passes raw `data` object to `admin.messaging().send({ token: to, data: data })`. Non-string values in `data` trigger FCM SDK payload type errors.

- **File 2**: `supabase/functions/generate-livekit-token/index.ts`
  - Line 6: Rejects non-`POST` requests with 405 status without handling CORS `OPTIONS` preflight.
  - Lines 41–43: `participantName` check (`typeof participantName !== 'string'`) lacks regex sanitization or bounds check.
  - Lines 45–51: Instantiates `AccessToken` using `Deno.env.get('LIVEKIT_API_KEY')` and `Deno.env.get('LIVEKIT_API_SECRET')` without validating environment variables or setting an explicit TTL.

- **Directory**: `supabase/migrations/`
  - *Observation*: Directory does not exist in the repo. No schema definition or RLS policy exists for FCM device tokens or LiveKit session tracking.

---

## 2. Logic Chain
1. *Observation 1* shows `send-fcm/index.ts` lacks authentication checks, CORS handling, and FCM data payload stringification.
2. Therefore, any unauthenticated client can issue POST requests to send FCM notifications to arbitrary device tokens, and web/browser preflight requests will fail with 405 Method Not Allowed.
3. *Observation 2* shows `generate-livekit-token/index.ts` lacks CORS preflight handling, environment variable validation, participant identity input sanitization, and explicit token TTL bounds.
4. Therefore, missing environment secrets cause uncaught runtime exceptions, long-lived tokens remain active for 6 hours, and cross-origin requests fail.
5. *Observation 3* shows the absence of a `supabase/migrations/` directory.
6. Therefore, database tables for managing FCM device tokens and session logs with Row Level Security (RLS) policies are missing.

---

## 3. Caveats
- Edge function deployment to production Supabase requires deploying via Supabase CLI (`supabase functions deploy`) with valid `FIREBASE_SERVICE_ACCOUNT_JSON`, `LIVEKIT_API_KEY`, and `LIVEKIT_API_SECRET` secrets configured in Supabase project secrets.
- LiveKit Cloud credentials must be updated in Supabase secrets as noted in pre-flight findings.

---

## 4. Conclusion
The proposed hardening patches and schema migration address a critical unauthenticated endpoint vulnerability in `send-fcm`, add CORS preflight compliance, enforce FCM data stringification, sanitize LiveKit token generation with explicit 1h TTL, and establish database schema migrations with RLS policies. All changes strictly adhere to anti-regression rules.

---

## 5. Verification Method

### Proposed Artifacts in Working Directory
- Proposed edge function replacement: `.agents/teamwork_preview_explorer_data_wiring/proposed_send_fcm_index.ts`
- Proposed edge function replacement: `.agents/teamwork_preview_explorer_data_wiring/proposed_generate_livekit_token_index.ts`
- Proposed shared CORS module: `.agents/teamwork_preview_explorer_data_wiring/proposed_cors.ts`
- Proposed database migration: `.agents/teamwork_preview_explorer_data_wiring/proposed_20260722000000_init_safenest_schema.sql`
- Patch file 1: `.agents/teamwork_preview_explorer_data_wiring/send_fcm_security_hardening.patch`
- Patch file 2: `.agents/teamwork_preview_explorer_data_wiring/generate_livekit_token_hardening.patch`
- Analysis report: `.agents/teamwork_preview_explorer_data_wiring/analysis.md`

### Inspection Commands for Verification
1. Inspect patch compatibility:
   ```bash
   cat .agents/teamwork_preview_explorer_data_wiring/send_fcm_security_hardening.patch
   cat .agents/teamwork_preview_explorer_data_wiring/generate_livekit_token_hardening.patch
   ```
2. Verify zero secret leaks:
   ```bash
   grep -i -E "(api_key|secret|password)" .agents/teamwork_preview_explorer_data_wiring/*.ts .agents/teamwork_preview_explorer_data_wiring/*.patch
   ```
   *Expected result*: Only `Deno.env.get(...)` references, zero hardcoded secret values.
