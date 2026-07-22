# Data-Wiring Domain Exploration & Architectural Analysis Report

## Executive Summary
This report presents an in-depth audit of the Supabase backend configuration, Edge Functions, and data-wiring components within `/data/data/com.termux/files/home/safenest-ecosystem-local/supabase`. 

Our investigation identified **one critical security vulnerability** (unauthenticated FCM message dispatch), **two cross-cutting integration flaws** (missing CORS headers/preflight handling and raw non-string FCM payload values), **robustness improvements** (missing environment safeguards and participant name sanitization in LiveKit token generation), and **infrastructure gaps** (missing SQL migrations for device tokens and room logs).

All findings and proposed enhancements have been verified against strict anti-regression rules (zero hardcoded credentials, zero live Firestore listeners, zero secondary media encryption, zero unapproved media uploads).

---

## 1. Problem Boundary & Scope
- **Target Domain**: `/data/data/com.termux/files/home/safenest-ecosystem-local/supabase`
- **Key Artifacts Examined**:
  - `supabase/functions/generate-livekit-token/index.ts` (LiveKit WebRTC Access Token issuer)
  - `supabase/functions/send-fcm/index.ts` (Firebase Cloud Messaging push dispatcher)
  - Client connections in `safenestparent` and `safenest-child` repositories (`SupabaseManager.kt`)

---

## 2. Detailed Findings & Evidence Chains

### Finding 1: Unauthenticated FCM Endpoint (`send-fcm/index.ts`) [CRITICAL SECURITY BUG]
- **Observation**:
  - `supabase/functions/send-fcm/index.ts` parses `req.json()` at line 11 and directly processes message sending without checking any HTTP `Authorization` header or validating the caller's identity via `supabaseClient.auth.getUser()`.
- **Source Code Verification**:
  ```typescript
  // send-fcm/index.ts lines 4-18
  serve(async (req) => {
    if (req.method !== 'POST') { ... }
    let body = await req.json();
    const { to, data } = body;
    ...
  ```
- **Impact**: Any unauthenticated client or malicious actor on the internet with the public Supabase URL can invoke `send-fcm` to send push notifications to arbitrary device tokens.
- **Resolution**: Enforce Supabase Auth JWT validation using `createClient` and `supabaseClient.auth.getUser()` identical to `generate-livekit-token/index.ts`.

### Finding 2: Missing CORS Preflight (`OPTIONS`) Support across Edge Functions
- **Observation**:
  - Both `send-fcm/index.ts` (line 5) and `generate-livekit-token/index.ts` (line 6) reject non-`POST` requests with HTTP status `405 Method Not Allowed`.
- **Impact**: Web applications, browser extensions, or hybrid web clients making cross-origin requests trigger CORS preflight `OPTIONS` checks, which fail with HTTP 405. Additionally, standard CORS headers (`Access-Control-Allow-Origin: *`, `Access-Control-Allow-Headers`, `Access-Control-Allow-Methods`) are omitted.
- **Resolution**: Introduce `corsHeaders` and handle `OPTIONS` requests gracefully by returning HTTP `200 OK`.

### Finding 3: FCM Data Payload Type Crash Risk
- **Observation**:
  - `send-fcm/index.ts` passes `data` directly to `admin.messaging().send({ token: to, data: data })`.
  - The Firebase Admin SDK requires all key-value entries in the `data` map to be string values (`Record<string, string>`). If clients send boolean or numeric fields (e.g. `{ "type": "alert", "timestamp": 1783085679, "isUrgent": true }`), FCM throws a runtime `MessagingPayloadError`.
- **Resolution**: Iterate over `data` key-value pairs and convert all defined values to `String(value)` prior to calling `admin.messaging().send()`.

### Finding 4: LiveKit Token Generation Robustness & Expiration Control
- **Observation**:
  - `generate-livekit-token/index.ts` reads `LIVEKIT_API_KEY` and `LIVEKIT_API_SECRET` from environment variables without checking if they exist before instantiating `AccessToken`.
  - `participantName` is validated only for `typeof participantName !== 'string'`, allowing empty strings, control characters, or excessively large strings.
  - No explicit TTL is configured, causing LiveKit to issue default 6-hour tokens.
- **Resolution**: Validate presence of environment credentials with explicit 500 error response, sanitize `participantName` with regex `/^[a-zA-Z0-9_-]{1,64}$/`, set explicit 1-hour expiration `ttl: '1h'`, and wrap token generation in `try...catch`.

### Finding 5: Database Infrastructure Schema Gap
- **Observation**:
  - The `supabase/` folder currently lacks a `migrations/` directory for table schema definition and Row Level Security (RLS) policies.
- **Resolution**: Provide a modular migration script `20260722000000_init_safenest_schema.sql` defining `fcm_device_tokens` and `livekit_sessions` tables with full RLS policy protection.

---

## 3. Anti-Regression Rules Compliance Audit

| Rule | Requirement | Compliance Status | Verification |
|---|---|---|---|
| 1 | No Hardcoded Credentials | **PASS** | Credentials read exclusively via `Deno.env.get()` |
| 2 | No Live Firestore Listeners | **PASS** | Communication strictly via HTTP Edge Functions & Supabase Realtime |
| 3 | No Secondary Media Encryption | **PASS** | LiveKit standard DTLS-SRTP WebRTC encryption maintained |
| 4 | No Unapproved Media Uploads | **PASS** | Operations restricted to token generation & push signaling |

---

## 4. Summary of Proposed Artifacts

All proposed fixes are stored in `.agents/teamwork_preview_explorer_data_wiring/`:

1. `proposed_send_fcm_index.ts` — Hardened `send-fcm` edge function with Supabase Auth JWT verification, CORS, payload stringification, and error handling.
2. `proposed_generate_livekit_token_index.ts` — Hardened `generate-livekit-token` edge function with CORS, credential validation, participant regex, 1h TTL, and error handling.
3. `proposed_cors.ts` — Shared CORS header definitions module.
4. `proposed_20260722000000_init_safenest_schema.sql` — Schema migration for FCM token management & LiveKit session logs.
5. `send_fcm_security_hardening.patch` — Unified diff patch for `send-fcm/index.ts`.
6. `generate_livekit_token_hardening.patch` — Unified diff patch for `generate-livekit-token/index.ts`.

---

## 5. Verification Steps for Implementer

1. **Apply Patches**:
   ```bash
   patch -p0 < .agents/teamwork_preview_explorer_data_wiring/send_fcm_security_hardening.patch
   patch -p0 < .agents/teamwork_preview_explorer_data_wiring/generate_livekit_token_hardening.patch
   ```
2. **Copy Shared Utilities & Migration**:
   ```bash
   mkdir -p supabase/functions/_shared supabase/migrations
   cp .agents/teamwork_preview_explorer_data_wiring/proposed_cors.ts supabase/functions/_shared/cors.ts
   cp .agents/teamwork_preview_explorer_data_wiring/proposed_20260722000000_init_safenest_schema.sql supabase/migrations/20260722000000_init_safenest_schema.sql
   ```
3. **Local Edge Function Testing (Supabase CLI)**:
   - Test OPTIONS preflight: `curl -i -X OPTIONS http://localhost:54321/functions/v1/send-fcm` -> Expect HTTP 200 with CORS headers.
   - Test Unauthenticated POST: `curl -i -X POST http://localhost:54321/functions/v1/send-fcm` -> Expect HTTP 401 Unauthorized.
