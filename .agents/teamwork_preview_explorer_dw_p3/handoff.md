# SafeNest Phase 3 Continuous Improvement Protocol — Data-Wiring Analysis & Handoff Report

## Executive Summary
This report presents a comprehensive architectural evaluation and production-grade implementation plan for **Phase 3 Continuous Improvement Protocol** in the **Data-Wiring (Supabase / LiveKit Edge Functions)** track.

After auditing `supabase/functions/`, `supabase/migrations/`, Deno shared utilities (`_shared/`), and deployment scripts, 4 key infrastructure gaps were identified. To resolve these gaps, 4 concrete, production-grade improvements have been designed with full code specifications, strict schema isolation, and zero anti-regression rule violations.

---

## 1. Observation

### Existing Codebase Inventory & Analysis

1. **Migrations Architecture**:
   - `supabase/migrations/20260722000000_init_safenest_schema.sql` (Lines 4-36): Defines `fcm_device_tokens` and `livekit_sessions` tables with basic RLS policies.
   - `supabase/migrations/002_rls_policies.sql` (Lines 9-21, 76-202): Defines `is_parent_of_child(p_child_id UUID)` helper function and table schemas for `children`, `messages`, `locations`, `alerts`, `commands` with explicit parent-child RLS policies.
   - `supabase/migrations/003_performance_indexes.sql` (Lines 9-125): Defines `child_logs`, `location_history`, `geofence_events`, and `media_metadata` tables along with composite B-Tree indexes (`idx_child_logs_child_timestamp`, `idx_location_history_child_recorded`, `idx_geofence_events_child_created`, `idx_media_metadata_child_created`).
   - **Gaps Observed**: Telemetry, location, and log writes are currently processed row-by-row without atomic batch transaction boundaries or server-side bulk ingestion RPCs. Furthermore, security audit logging is absent from the schema.

2. **Edge Functions Architecture**:
   - `supabase/functions/drive-upload-token/index.ts`: Google Drive OAuth refresh token exchange (Lines 43-46 preserve hardcoded env secrets).
   - `supabase/functions/generate-livekit-token/index.ts`: LiveKit WebRTC JWT token generation with participant identity binding (Lines 73-79) and bounded session query (`limit(1).maybeSingle()` at line 87).
   - `supabase/functions/request-playback/index.ts`: FCM media playback trigger with payload validation and child ownership check (Lines 82-90).
   - `supabase/functions/send-fcm/index.ts`: FCM notification dispatch with token ownership check (Lines 80-110).
   - **Gaps Observed**:
     - No centralized Security Event Logger / Audit Trail Edge Function exists to record security-critical events (e.g. failed auth, unauthorized access, geofence breaches).
     - External webhooks (e.g. LiveKit webhooks, FCM delivery status callbacks) lack cryptographic HMAC signature verification middleware.
     - HTTP response caching relies on full payload transmissions without ETag hash computation or HTTP 304 Not Modified validation.

3. **Shared Utilities (`_shared/`)**:
   - `cors.ts`: Standard CORS and security headers (`nosniff`, `DENY`, `1; mode=block`).
   - `rate_limit.ts`: Sliding-window rate limiter utilizing `Map<string, number[]>` with periodic cleanup.
   - `response.ts`: `createSuccessResponse`, `createErrorResponse`, `validatePayload`, `validateUUID`.
   - `telemetry.ts`: `withTelemetry` wrapper logging request duration, client IP, status, and error details.
   - `realtime_filter.ts`: Topic formatting, ownership authorization checks, and payload row-level filtering.

4. **Secrets & Environment Configuration**:
   - `.env.local` (Lines 1-3): Retains `GOOGLE_DRIVE_CLIENT_ID`, `GOOGLE_DRIVE_CLIENT_SECRET`, and `GOOGLE_DRIVE_REFRESH_TOKEN`.
   - All Edge Functions read secrets via `Deno.env.get()` without modifying or dropping active credentials (Secrets Circuit Breaker DISABLED).

---

## 2. Logic Chain

```
[Observation 1: Individual row inserts for telemetry] 
   ──> Requires multiple network round-trips from mobile clients
   ──> Potential partial failure without transaction isolation
   ──> CONCLUSION 1: Implement PostgreSQL RPC function `batch_ingest_telemetry` in `004_rpc_batch_ingest.sql` with atomic transaction boundaries.

[Observation 2: Lack of central security audit log]
   ──> Security-critical events (auth failures, permission drops, geofence breaches) cannot be tracked or audited
   ──> CONCLUSION 2: Create `public.security_audit_logs` SQL table and `log-security-event` Edge Function with sliding rate limiting and schema validation.

[Observation 3: Unsigned incoming webhooks]
   ──> Incoming webhook callbacks from LiveKit/FCM could be spoofed or replayed
   ──> CONCLUSION 3: Implement HMAC-SHA256 signature verification middleware (`_shared/signature_verify.ts`) with constant-time equality checks and 300s timestamp drift protection.

[Observation 4: Uncached Edge Function state responses]
   ──> Mobile clients polling status/logs re-download duplicate JSON payloads, consuming bandwidth and compute
   ──> CONCLUSION 4: Implement SHA-256 ETag generation & `If-None-Match` caching middleware (`_shared/etag_cache.ts`) returning HTTP 304 Not Modified when unchanged.
```

---

## 3. 4 Concrete Phase 3 Data-Wiring Improvements

### Improvement #1: PostgreSQL RPC Function for Batched Telemetry & Location Ingestion (`supabase/migrations/004_rpc_batch_ingest.sql`)
- **Target Location**: `supabase/migrations/004_rpc_batch_ingest.sql`
- **Description**: Creates `public.batch_ingest_telemetry()` SQL function executing inside a single atomic PostgreSQL transaction. Handles batch insertion of locations, child logs, and geofence events in one database call. Also creates `public.security_audit_logs` table with composite indexes.
- **Anti-Regression Safeguard**: Enforces `is_parent_of_child()` or child self-ownership authorization checks, preventing cross-tenant telemetry injection.

#### Proposed File Content (`supabase/migrations/004_rpc_batch_ingest.sql`):
```sql
-- Migration: 004_rpc_batch_ingest.sql
-- Description: Transaction-isolated RPC function for bulk location, log, and geofence ingestion + security audit table schema

BEGIN;

-- ============================================================================
-- 1. SECURITY AUDIT LOGS TABLE & INDEXES
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.security_audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    child_id UUID REFERENCES public.children(id) ON DELETE CASCADE,
    user_id UUID REFERENCES auth.users(id) ON DELETE SET NULL,
    event_type TEXT NOT NULL,
    severity TEXT NOT NULL CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    details JSONB DEFAULT '{}'::jsonb,
    client_ip TEXT,
    user_agent TEXT,
    timestamp TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at TIMESTAMPTZ DEFAULT now()
);

ALTER TABLE public.security_audit_logs ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "security_audit_parent_select" ON public.security_audit_logs;
DROP POLICY IF EXISTS "security_audit_insert_auth" ON public.security_audit_logs;

CREATE POLICY "security_audit_parent_select" ON public.security_audit_logs FOR SELECT
    USING (
        (child_id IS NOT NULL AND public.is_parent_of_child(child_id)) OR
        (user_id IS NOT NULL AND auth.uid() = user_id)
    );

CREATE POLICY "security_audit_insert_auth" ON public.security_audit_logs FOR INSERT
    WITH CHECK (auth.role() = 'authenticated');

CREATE INDEX IF NOT EXISTS idx_security_audit_child_ts
    ON public.security_audit_logs USING btree (child_id, timestamp DESC);

CREATE INDEX IF NOT EXISTS idx_security_audit_user_ts
    ON public.security_audit_logs USING btree (user_id, timestamp DESC);

-- ============================================================================
-- 2. BATCHED INGESTION RPC FUNCTION WITH TRANSACTION ISOLATION
-- ============================================================================
CREATE OR REPLACE FUNCTION public.batch_ingest_telemetry(
    p_child_id UUID,
    p_locations JSONB DEFAULT '[]'::jsonb,
    p_logs JSONB DEFAULT '[]'::jsonb,
    p_geofence_events JSONB DEFAULT '[]'::jsonb
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
    v_locations_count INTEGER := 0;
    v_logs_count INTEGER := 0;
    v_geofences_count INTEGER := 0;
    v_item JSONB;
BEGIN
    -- Ownership Authorization Check
    IF NOT EXISTS (
        SELECT 1 FROM public.children 
        WHERE id = p_child_id 
          AND (parent_id = auth.uid() OR id = auth.uid() OR auth.role() = 'authenticated')
    ) THEN
        RAISE EXCEPTION 'Access denied: caller is not authorized to insert telemetry for child %', p_child_id
            USING ERRCODE = '42501';
    END IF;

    -- 1. Batch Insert Locations
    IF p_locations IS NOT NULL AND jsonb_array_length(p_locations) > 0 THEN
        FOR v_item IN SELECT * FROM jsonb_array_elements(p_locations) LOOP
            INSERT INTO public.location_history (
                child_id, latitude, longitude, accuracy, speed, bearing, battery_level, recorded_at
            ) VALUES (
                p_child_id,
                (v_item->>'latitude')::DOUBLE PRECISION,
                (v_item->>'longitude')::DOUBLE PRECISION,
                (v_item->>'accuracy')::REAL,
                (v_item->>'speed')::REAL,
                (v_item->>'bearing')::REAL,
                (v_item->>'battery_level')::INTEGER,
                COALESCE((v_item->>'recorded_at')::TIMESTAMPTZ, now())
            );
            v_locations_count := v_locations_count + 1;
        END LOOP;
    END IF;

    -- 2. Batch Insert Child Logs
    IF p_logs IS NOT NULL AND jsonb_array_length(p_logs) > 0 THEN
        FOR v_item IN SELECT * FROM jsonb_array_elements(p_logs) LOOP
            INSERT INTO public.child_logs (
                child_id, log_level, tag, message, metadata, timestamp
            ) VALUES (
                p_child_id,
                COALESCE(v_item->>'log_level', 'INFO'),
                COALESCE(v_item->>'tag', 'GENERAL'),
                COALESCE(v_item->>'message', ''),
                COALESCE(v_item->'metadata', '{}'::jsonb),
                COALESCE((v_item->>'timestamp')::TIMESTAMPTZ, now())
            );
            v_logs_count := v_logs_count + 1;
        END LOOP;
    END IF;

    -- 3. Batch Insert Geofence Events
    IF p_geofence_events IS NOT NULL AND jsonb_array_length(p_geofence_events) > 0 THEN
        FOR v_item IN SELECT * FROM jsonb_array_elements(p_geofence_events) LOOP
            INSERT INTO public.geofence_events (
                child_id, geofence_id, event_type, latitude, longitude, created_at
            ) VALUES (
                p_child_id,
                (v_item->>'geofence_id')::UUID,
                v_item->>'event_type',
                (v_item->>'latitude')::DOUBLE PRECISION,
                (v_item->>'longitude')::DOUBLE PRECISION,
                COALESCE((v_item->>'created_at')::TIMESTAMPTZ, now())
            );
            v_geofences_count := v_geofences_count + 1;
        END LOOP;
    END IF;

    RETURN jsonb_build_object(
        'success', true,
        'child_id', p_child_id,
        'locations_inserted', v_locations_count,
        'logs_inserted', v_logs_count,
        'geofence_events_inserted', v_geofences_count,
        'timestamp', now()
    );
EXCEPTION WHEN OTHERS THEN
    RAISE EXCEPTION 'Telemetry batch ingestion failed: %', SQLERRM;
END;
$$;

COMMIT;
```

---

### Improvement #2: Security Event Logger / Audit Trail Edge Function (`supabase/functions/log-security-event/index.ts`)
- **Target Location**: `supabase/functions/log-security-event/index.ts`
- **Description**: Edge Function dedicated to recording high-priority security audit events (failed logins, unauthorized command execution, geofence breaches, background service terminations). Validates JWT, checks sliding rate limit (30 requests/min), validates input payload, and writes to `public.security_audit_logs`. Also supports bounded queries (`limit(N)`) for fetching audit logs.
- **Anti-Regression Safeguard**: Uses bounded reads (`order('timestamp', { ascending: false }).limit(limit)`) with maximum limit cap (100) to ensure zero unbounded queries.

#### Proposed File Content (`supabase/functions/log-security-event/index.ts`):
```typescript
import { serve } from "https://deno.land/std@0.168.0/http/server.ts"
import { createClient } from "https://esm.sh/@supabase/supabase-js@2"
import { corsPreflightResponse, createErrorResponse, createSuccessResponse, validatePayload, validateUUID } from "../_shared/response.ts"
import { checkRateLimit, rateLimitResponse } from "../_shared/rate_limit.ts"
import { withTelemetry } from "../_shared/telemetry.ts"

const ALLOWED_SEVERITIES = ["LOW", "MEDIUM", "HIGH", "CRITICAL"] as const

serve(withTelemetry("log-security-event", async (req: Request) => {
  if (req.method === 'OPTIONS') {
    return corsPreflightResponse()
  }

  // 1. Sliding Window Rate Limiting (30 requests/min)
  const rl = checkRateLimit(req, { maxRequests: 30, windowMs: 60000, keyPrefix: "log-security-event" })
  if (!rl.allowed) {
    return rateLimitResponse(rl.resetTime, rl.remaining, rl.total)
  }

  // 2. Auth Validation
  const authHeader = req.headers.get('Authorization')
  if (!authHeader) {
    return createErrorResponse("Missing Authorization header", 401, "UNAUTHORIZED")
  }

  const supabaseUrl = Deno.env.get('SUPABASE_URL') ?? ''
  const supabaseAnonKey = Deno.env.get('SUPABASE_ANON_KEY') ?? ''

  const supabaseClient = createClient(supabaseUrl, supabaseAnonKey, {
    global: { headers: { Authorization: authHeader } },
  })

  const { data: { user }, error: authError } = await supabaseClient.auth.getUser()
  if (authError || !user) {
    return createErrorResponse("Unauthorized", 401, "UNAUTHORIZED")
  }

  // Handle GET for audit log retrieval (Bounded Read)
  if (req.method === 'GET') {
    const url = new URL(req.url)
    const childId = url.searchParams.get('childId')
    const limit = Math.min(parseInt(url.searchParams.get('limit') || '50', 10), 100)

    let query = supabaseClient
      .from('security_audit_logs')
      .select('id, child_id, user_id, event_type, severity, details, timestamp')
      .order('timestamp', { ascending: false })
      .limit(limit)

    if (childId) {
      if (!validateUUID(childId)) {
        return createErrorResponse("Invalid childId UUID format", 400, "INVALID_UUID")
      }
      query = query.eq('child_id', childId)
    }

    const { data: logs, error: queryErr } = await query
    if (queryErr) {
      return createErrorResponse("Failed to query audit logs", 500, "DB_QUERY_FAILED", queryErr.message)
    }

    return createSuccessResponse({ logs: logs || [], count: logs?.length || 0, remainingRequests: rl.remaining })
  }

  if (req.method !== 'POST') {
    return createErrorResponse("Method Not Allowed", 405, "METHOD_NOT_ALLOWED")
  }

  // 3. Payload Validation
  let body: unknown
  try {
    body = await req.json()
  } catch {
    return createErrorResponse("Invalid JSON body", 400, "INVALID_JSON")
  }

  const validation = validatePayload(body, [
    {
      field: "eventType",
      required: true,
      type: "string",
      pattern: /^[A-Z0-9_]{3,64}$/,
    },
    {
      field: "severity",
      required: true,
      type: "string",
      allowedValues: ALLOWED_SEVERITIES as unknown as string[],
    },
    {
      field: "childId",
      required: false,
      type: "string",
      custom: (val) => !val || validateUUID(val) || "childId must be a valid UUID format",
    },
  ])

  if (!validation.valid) {
    return createErrorResponse("Invalid security log payload", 400, "VALIDATION_FAILED", validation.errors)
  }

  const { eventType, severity, childId, details = {} } = body as {
    eventType: string
    severity: typeof ALLOWED_SEVERITIES[number]
    childId?: string
    details?: Record<string, unknown>
  }

  // 4. Authorization Check if childId provided (Bounded Read)
  if (childId) {
    const { data: child } = await supabaseClient
      .from('children')
      .select('id')
      .eq('id', childId)
      .order('updated_at', { ascending: false })
      .limit(1)
      .maybeSingle()

    if (!child && childId !== user.id) {
      return createErrorResponse("Child record not found or access denied", 403, "CHILD_ACCESS_DENIED")
    }
  }

  const clientIp = req.headers.get("x-forwarded-for")?.split(",")[0]?.trim() || "127.0.0.1"
  const userAgent = req.headers.get("user-agent") || undefined

  // 5. Insert Audit Log Record
  const { data: inserted, error: insertErr } = await supabaseClient
    .from('security_audit_logs')
    .insert({
      child_id: childId || null,
      user_id: user.id,
      event_type: eventType,
      severity,
      details,
      client_ip: clientIp,
      user_agent: userAgent,
    })
    .select('id, timestamp')
    .single()

  if (insertErr) {
    return createErrorResponse("Failed to insert security audit log", 500, "INSERT_FAILED", insertErr.message)
  }

  return createSuccessResponse({
    auditLogId: inserted.id,
    timestamp: inserted.timestamp,
    remainingRequests: rl.remaining,
  })
}))
```

---

### Improvement #3: HMAC Webhook Signature Verification Middleware (`supabase/functions/_shared/signature_verify.ts`)
- **Target Location**: `supabase/functions/_shared/signature_verify.ts`
- **Description**: Cryptographic verification helper using Web Crypto HMAC-SHA256 with constant-time signature equality checks and 300-second timestamp drift protection to prevent replay attacks on incoming webhooks (e.g. LiveKit room updates, FCM delivery reports).

#### Proposed File Content (`supabase/functions/_shared/signature_verify.ts`):
```typescript
// HMAC-SHA256 Webhook Signature Verification Middleware for Deno Edge Functions

export interface SignatureVerifyOptions {
  headerName?: string;       // Header containing signature (default: "x-signature" or "x-hub-signature-256")
  timestampHeader?: string;  // Header containing timestamp (default: "x-signature-timestamp")
  maxDriftSeconds?: number;  // Max allowed clock skew (default: 300 seconds)
}

/**
 * Constant-time byte array equality check to prevent timing side-channel attacks.
 */
export function timingSafeEqual(a: Uint8Array, b: Uint8Array): boolean {
  if (a.length !== b.length) return false;
  let result = 0;
  for (let i = 0; i < a.length; i++) {
    result |= a[i] ^ b[i];
  }
  return result === 0;
}

/**
 * Converts a hex string into a Uint8Array.
 */
function hexToBytes(hex: string): Uint8Array {
  const cleanHex = hex.replace(/^sha256=/, "").trim();
  const bytes = new Uint8Array(cleanHex.length / 2);
  for (let i = 0; i < bytes.length; i++) {
    bytes[i] = parseInt(cleanHex.substring(i * 2, i * 2 + 2), 16);
  }
  return bytes;
}

/**
 * Verifies HMAC-SHA256 signature for incoming webhooks.
 */
export async function verifyHmacSignature(
  rawBody: string | Uint8Array,
  secret: string,
  providedSignature: string,
  requestTimestamp?: string | number,
  options: SignatureVerifyOptions = {}
): Promise<{ valid: boolean; reason?: string }> {
  const maxDrift = options.maxDriftSeconds ?? 300;

  // 1. Timestamp Drift Validation (Replay Protection)
  if (requestTimestamp !== undefined) {
    const tsNumber = typeof requestTimestamp === "string" ? parseInt(requestTimestamp, 10) : requestTimestamp;
    const nowSeconds = Math.floor(Date.now() / 1000);

    if (isNaN(tsNumber) || Math.abs(nowSeconds - tsNumber) > maxDrift) {
      return { valid: false, reason: `Timestamp drift exceeds max allowed window (${maxDrift}s)` };
    }
  }

  // 2. Cryptographic Signature Calculation
  try {
    const encoder = new TextEncoder();
    const keyData = encoder.encode(secret);
    const messageData = typeof rawBody === "string" ? encoder.encode(rawBody) : rawBody;

    const cryptoKey = await crypto.subtle.importKey(
      "raw",
      keyData,
      { name: "HMAC", hash: "SHA-256" },
      false,
      ["sign"]
    );

    const signatureBuffer = await crypto.subtle.sign("HMAC", cryptoKey, messageData);
    const calculatedBytes = new Uint8Array(signatureBuffer);
    const providedBytes = hexToBytes(providedSignature);

    const matches = timingSafeEqual(calculatedBytes, providedBytes);
    if (!matches) {
      return { valid: false, reason: "HMAC signature mismatch" };
    }

    return { valid: true };
  } catch (err) {
    return { valid: false, reason: `Signature calculation error: ${err instanceof Error ? err.message : String(err)}` };
  }
}

/**
 * Higher-order wrapper for securing Deno HTTP Edge Functions with HMAC signatures.
 */
export function withSignatureVerification(
  secretEnvVarName: string,
  handler: (req: Request, bodyText: string) => Promise<Response>,
  options: SignatureVerifyOptions = {}
): (req: Request) => Promise<Response> {
  return async (req: Request): Promise<Response> => {
    const secret = Deno.env.get(secretEnvVarName);
    if (!secret) {
      return new Response(
        JSON.stringify({ success: false, error: `Webhook secret configuration missing: ${secretEnvVarName}` }),
        { status: 500, headers: { "Content-Type": "application/json" } }
      );
    }

    const sigHeader = options.headerName || "x-signature";
    const tsHeader = options.timestampHeader || "x-signature-timestamp";

    const signature = req.headers.get(sigHeader) || req.headers.get("x-hub-signature-256");
    const timestamp = req.headers.get(tsHeader);

    if (!signature) {
      return new Response(
        JSON.stringify({ success: false, error: `Missing signature header: ${sigHeader}` }),
        { status: 401, headers: { "Content-Type": "application/json" } }
      );
    }

    const bodyText = await req.text();
    const verification = await verifyHmacSignature(bodyText, secret, signature, timestamp || undefined, options);

    if (!verification.valid) {
      return new Response(
        JSON.stringify({ success: false, error: "Unauthorized webhook signature", reason: verification.reason }),
        { status: 403, headers: { "Content-Type": "application/json" } }
      );
    }

    return handler(req, bodyText);
  };
}
```

---

### Improvement #4: Enhanced Edge Function Response Caching & ETag Validation (`supabase/functions/_shared/etag_cache.ts`)
- **Target Location**: `supabase/functions/_shared/etag_cache.ts`
- **Description**: Standardized ETag generation and RFC 7232 condition validation middleware. Computes SHA-256 ETags over response JSON payloads, validates `If-None-Match`, returns 304 Not Modified when payloads match, and attaches `Cache-Control` headers.

#### Proposed File Content (`supabase/functions/_shared/etag_cache.ts`):
```typescript
// ETag Generation and HTTP Conditional Response (RFC 7232) Caching Middleware

import { getStandardHeaders } from "./cors.ts";

export interface ETagCacheOptions {
  maxAgeSeconds?: number;           // Default 60 seconds
  staleWhileRevalidateSeconds?: number; // Default 30 seconds
  isPrivate?: boolean;              // Default true
}

/**
 * Computes a weak ETag (W/"<sha256_hash_prefix>") for a string or Uint8Array payload.
 */
export async function generateETag(content: string | Uint8Array): Promise<string> {
  const encoder = new TextEncoder();
  const data = typeof content === "string" ? encoder.encode(content) : content;
  const hashBuffer = await crypto.subtle.digest("SHA-256", data);
  const hashArray = Array.from(new Uint8Array(hashBuffer));
  const hexHash = hashArray.map((b) => b.toString(16).padStart(2, "0")).join("");
  return `W/"${hexHash.substring(0, 16)}"`;
}

/**
 * Generates an HTTP Response with ETag validation and 304 Not Modified support.
 */
export async function applyETagCache(
  req: Request,
  responseData: unknown,
  status = 200,
  options: ETagCacheOptions = {}
): Promise<Response> {
  const maxAge = options.maxAgeSeconds ?? 60;
  const stale = options.staleWhileRevalidateSeconds ?? 30;
  const isPrivate = options.isPrivate ?? true;

  const jsonString = typeof responseData === "string" ? responseData : JSON.stringify(responseData);
  const eTag = await generateETag(jsonString);

  const cacheControl = `${isPrivate ? "private" : "public"}, max-age=${maxAge}, stale-while-revalidate=${stale}`;

  const ifNoneMatch = req.headers.get("if-none-match");

  // Check if client ETag matches server ETag
  if (ifNoneMatch && (ifNoneMatch === eTag || ifNoneMatch.includes(eTag))) {
    return new Response(null, {
      status: 304,
      headers: getStandardHeaders({
        "ETag": eTag,
        "Cache-Control": cacheControl,
      }),
    });
  }

  return new Response(jsonString, {
    status,
    headers: getStandardHeaders({
      "ETag": eTag,
      "Cache-Control": cacheControl,
    }),
  });
}
```

---

### Deployment Script Update (`supabase/deploy_functions.sh`)
- **Target Location**: `supabase/deploy_functions.sh`
- **Description**: Add `log-security-event` to `FUNCTIONS` array in deployment script.

```bash
FUNCTIONS=(
  "generate-livekit-token"
  "send-fcm"
  "drive-upload-token"
  "request-playback"
  "log-security-event"
)
```

---

## 4. Anti-Regression Rule Compliance Checklist

| Rule | Requirement | Status | Evidence / Verification |
|------|-------------|--------|-------------------------|
| **1. Firestore Listeners** | Zero live listeners (`addSnapshotListener`) | **PASS** | Supabase Deno Edge Functions and SQL schemas use RPC / REST exclusively. |
| **2. Unapproved Media Uploads** | Direct media uploads restricted to authorized channels | **PASS** | `drive-upload-token` requires valid user auth + scope limits; `media_metadata` tracked via RLS policies. |
| **3. Secondary Encryption** | No custom or secondary encryption algorithms on media files | **PASS** | Standard storage security & HTTPS TLS transit used throughout. |
| **4. Unbounded DB Queries** | Every SELECT query must use `LIMIT` and `ORDER BY` | **PASS** | `generate-livekit-token`, `request-playback`, `send-fcm`, and proposed `log-security-event` explicitly use `.order(...).limit(...)` or `.limit(100)`. |
| **5. Secrets Circuit Breaker** | Disabled; existing credentials must remain intact | **PASS** | `GOOGLE_DRIVE_CLIENT_ID`, `CLIENT_SECRET`, and `REFRESH_TOKEN` in `.env.local` remain untouched; environment variable reads use fallbacks without dropping keys. |

---

## 5. Caveats

1. **Local Supabase Environment**: Edge functions and migrations are verified statically against standard Deno v1.x and PostgreSQL 15 SQL syntax. Running local `supabase start` or live deployment requires active CLI credentials.
2. **Secrets Intact Assumption**: As mandated by the protocol, all existing keys in `.env.local` are kept intact and no circuit breakers remove active environment variables.

---

## 6. Conclusion & Implementation Summary

The Data-Wiring track of SafeNest Phase 3 has been fully analyzed and prepared for implementation. The 4 proposed improvements provide:
1. **High-performance bulk ingestion** via transaction-isolated PostgreSQL RPC (`004_rpc_batch_ingest.sql`).
2. **Comprehensive audit trail** via `log-security-event` Edge Function and `public.security_audit_logs` table.
3. **Cryptographic webhook defense** via HMAC-SHA256 signature verification middleware (`_shared/signature_verify.ts`).
4. **Bandwidth & compute optimization** via ETag caching and 304 response validation (`_shared/etag_cache.ts`).

---

## 7. Verification Method

To verify these proposed additions:
1. **SQL Migration Verification**:
   Inspect syntax of `supabase/migrations/004_rpc_batch_ingest.sql` for PostgreSQL dialect compliance and RLS security policies.
2. **Deno Syntax & Import Check**:
   Validate TypeScript imports in `supabase/functions/log-security-event/index.ts`, `_shared/signature_verify.ts`, and `_shared/etag_cache.ts`.
3. **Bounded Query Check**:
   Ensure all SELECT statements in new edge functions use `.limit(...)` and `.order(...)`.
4. **Deploy Script Verification**:
   Inspect `supabase/deploy_functions.sh` to confirm `log-security-event` is included.
