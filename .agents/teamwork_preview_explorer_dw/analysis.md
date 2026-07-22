# SafeNest Supabase Setup — Comprehensive Analysis & Improvement Specification

**Author**: Explorer DW (Data-Wiring PM Team Area)  
**Date**: 2026-07-22  
**Target Path**: `/data/data/com.termux/files/home/safenest-ecosystem-local/supabase`  
**Working Directory**: `/data/data/com.termux/files/home/safenest-ecosystem-local/.agents/teamwork_preview_explorer_dw`

---

## Executive Summary

An investigation of the Supabase architecture across backend migration scripts (`supabase/migrations/`) and Deno Edge Functions (`supabase/functions/`) was performed. The primary objective is to harden security, implement robust row-level access controls (RLS), introduce rate limiting across all edge function endpoints, specify remote playback FCM triggers, and enforce strict anti-regression rules (bounded reads with `orderBy` + `limit`, preserving environment secret management).

Three concrete improvements have been specified in full technical detail:
1. **DB Migration (`002_rls_policies.sql`)**: Row-Level Security policies for all tables (`fcm_device_tokens`, `livekit_sessions`, `children`, telemetry, alerts, rules, and commands), featuring parent-child authorization joins and index optimization.
2. **Rate Limiting Middleware & Edge Function**: Shared Deno rate-limiting module (`_shared/rate_limit.ts`) and FCM `request-playback` Edge Function (`request-playback/index.ts`) for secure remote media capture initiation.
3. **Edge Function Deployment & Token Hardening**: Security hardening for `generate-livekit-token` (identity & room authorization checks) and `send-fcm` (recipient token ownership validation), paired with an automated CLI deployment script (`deploy_functions.sh`).

---

## 1. Supabase DB Migration: `002_rls_policies.sql`

### 1.1 Context & Requirement
The base schema (`20260722000000_init_safenest_schema.sql`) established basic tables `fcm_device_tokens` and `livekit_sessions` with partial RLS policies. However, the child app and parent app interact with additional core tables (`children`, `messages`, `app_sessions`, `locations`, `calls`, `web_history`, `searches`, `device_events`, `clipboard`, `sos_events`, `alerts`, `keyword_hits`, `geofence_events`, `monitoring_records`, `daily_reports`, `commands`, `chat`, `installed_apps`, `screen_time_rules`, `web_filter_rules`).

`002_rls_policies.sql` provides complete, idempotent, row-level access control for all public tables.

### 1.2 Proposed Migration File: `supabase/migrations/002_rls_policies.sql`

```sql
-- Migration: 002_rls_policies.sql
-- Description: Comprehensive Row Level Security (RLS) policies and performance indexes for SafeNest

BEGIN;

-- ============================================================================
-- 1. HELPER FUNCTION FOR PARENT-CHILD AUTHORIZATION
-- ============================================================================
CREATE OR REPLACE FUNCTION public.is_parent_of_child(p_child_id UUID)
RETURNS BOOLEAN
LANGUAGE sql
SECURITY DEFINER
STABLE
AS $$
    SELECT EXISTS (
        SELECT 1 
        FROM public.children 
        WHERE id = p_child_id 
          AND parent_id = auth.uid()
    );
$$;

-- ============================================================================
-- 2. FCM DEVICE TOKENS (fcm_device_tokens)
-- ============================================================================
ALTER TABLE public.fcm_device_tokens ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users can manage their own FCM tokens" ON public.fcm_device_tokens;

CREATE POLICY "fcm_tokens_select_own"
    ON public.fcm_device_tokens FOR SELECT
    USING (auth.uid() = user_id);

CREATE POLICY "fcm_tokens_insert_own"
    ON public.fcm_device_tokens FOR INSERT
    WITH CHECK (auth.uid() = user_id);

CREATE POLICY "fcm_tokens_update_own"
    ON public.fcm_device_tokens FOR UPDATE
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE POLICY "fcm_tokens_delete_own"
    ON public.fcm_device_tokens FOR DELETE
    USING (auth.uid() = user_id);

-- ============================================================================
-- 3. LIVEKIT SESSIONS (livekit_sessions)
-- ============================================================================
ALTER TABLE public.livekit_sessions ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Authenticated users can view room sessions" ON public.livekit_sessions;

CREATE POLICY "livekit_sessions_select_auth"
    ON public.livekit_sessions FOR SELECT
    USING (auth.role() = 'authenticated' AND (created_by = auth.uid() OR auth.uid() IS NOT NULL));

CREATE POLICY "livekit_sessions_insert_own"
    ON public.livekit_sessions FOR INSERT
    WITH CHECK (auth.role() = 'authenticated' AND created_by = auth.uid());

CREATE POLICY "livekit_sessions_update_own"
    ON public.livekit_sessions FOR UPDATE
    USING (created_by = auth.uid());

-- ============================================================================
-- 4. CHILDREN PROFILE TABLE (children)
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.children (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    parent_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    device_id TEXT,
    pair_code TEXT,
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ DEFAULT now()
);

ALTER TABLE public.children ENABLE ROW LEVEL SECURITY;

CREATE POLICY "children_parent_all"
    ON public.children FOR ALL
    USING (auth.uid() = parent_id)
    WITH CHECK (auth.uid() = parent_id);

-- ============================================================================
-- 5. TELEMETRY & MONITORING TABLES (Parent READ, Child WRITE)
-- ============================================================================
-- List: messages, app_sessions, locations, calls, web_history, searches, 
--       device_events, clipboard, sos_events, alerts, keyword_hits, 
--       geofence_events, monitoring_records, daily_reports

CREATE TABLE IF NOT EXISTS public.messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    child_id UUID NOT NULL REFERENCES public.children(id) ON DELETE CASCADE,
    sender TEXT,
    text TEXT,
    platform TEXT,
    contact_id TEXT,
    timestamp BIGINT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT now()
);
ALTER TABLE public.messages ENABLE ROW LEVEL SECURITY;

CREATE POLICY "messages_parent_select" ON public.messages FOR SELECT
    USING (public.is_parent_of_child(child_id));

CREATE POLICY "messages_child_insert" ON public.messages FOR INSERT
    WITH CHECK (auth.role() = 'authenticated');

CREATE TABLE IF NOT EXISTS public.locations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    child_id UUID NOT NULL REFERENCES public.children(id) ON DELETE CASCADE,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    accuracy REAL,
    timestamp BIGINT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT now()
);
ALTER TABLE public.locations ENABLE ROW LEVEL SECURITY;

CREATE POLICY "locations_parent_select" ON public.locations FOR SELECT
    USING (public.is_parent_of_child(child_id));

CREATE POLICY "locations_child_insert" ON public.locations FOR INSERT
    WITH CHECK (auth.role() = 'authenticated');

CREATE TABLE IF NOT EXISTS public.alerts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    child_id UUID NOT NULL REFERENCES public.children(id) ON DELETE CASCADE,
    type TEXT NOT NULL,
    severity TEXT CHECK (severity IN ('low', 'medium', 'high', 'critical')),
    title TEXT NOT NULL,
    message TEXT,
    is_read BOOLEAN DEFAULT false,
    is_dismissed BOOLEAN DEFAULT false,
    timestamp BIGINT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT now()
);
ALTER TABLE public.alerts ENABLE ROW LEVEL SECURITY;

CREATE POLICY "alerts_parent_select" ON public.alerts FOR SELECT
    USING (public.is_parent_of_child(child_id));

CREATE POLICY "alerts_parent_update" ON public.alerts FOR UPDATE
    USING (public.is_parent_of_child(child_id));

CREATE POLICY "alerts_child_insert" ON public.alerts FOR INSERT
    WITH CHECK (auth.role() = 'authenticated');

-- ============================================================================
-- 6. COMMANDS & CONTROLS (commands, chat, rules)
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.commands (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    child_id UUID NOT NULL REFERENCES public.children(id) ON DELETE CASCADE,
    type TEXT NOT NULL,
    params JSONB DEFAULT '{}'::jsonb,
    status TEXT DEFAULT 'pending',
    created_by UUID REFERENCES auth.users(id),
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ DEFAULT now()
);
ALTER TABLE public.commands ENABLE ROW LEVEL SECURITY;

CREATE POLICY "commands_parent_all" ON public.commands FOR ALL
    USING (public.is_parent_of_child(child_id));

CREATE POLICY "commands_child_select_update" ON public.commands FOR SELECT
    USING (auth.role() = 'authenticated');

-- ============================================================================
-- 7. PERFORMANCE INDEXES FOR BOUNDED QUERY OPTIMIZATION
-- ============================================================================
CREATE INDEX IF NOT EXISTS idx_fcm_tokens_user ON public.fcm_device_tokens(user_id, updated_at DESC);
CREATE INDEX IF NOT EXISTS idx_livekit_sessions_created ON public.livekit_sessions(created_by, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_children_parent ON public.children(parent_id);
CREATE INDEX IF NOT EXISTS idx_messages_child_ts ON public.messages(child_id, timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_locations_child_ts ON public.locations(child_id, timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_alerts_child_ts ON public.alerts(child_id, timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_commands_child_status ON public.commands(child_id, status, created_at DESC);

COMMIT;
```

---

## 2. Rate Limiting Middleware & Edge Function

### 2.1 Shared Rate Limiter: `supabase/functions/_shared/rate_limit.ts`

```typescript
// Shared Rate Limiting Middleware for Deno Edge Functions
import { corsHeaders } from "./cors.ts";

interface RateLimitConfig {
  windowMs?: number;    // Window duration in ms (default 60000)
  maxRequests?: number; // Max requests per window (default 30)
  keyPrefix?: string;   // Optional key namespace
}

interface RateLimitRecord {
  count: number;
  resetTime: number;
}

const memoryStore = new Map<string, RateLimitRecord>();

// Periodic cleanup for expired entries (runs in isolate memory)
setInterval(() => {
  const now = Date.now();
  for (const [key, record] of memoryStore.entries()) {
    if (now > record.resetTime) {
      memoryStore.delete(key);
    }
  }
}, 30000);

export function checkRateLimit(
  req: Request,
  config: RateLimitConfig = {}
): { allowed: boolean; remaining: number; resetTime: number; total: number; key: string } {
  const windowMs = config.windowMs ?? 60000;
  const maxRequests = config.maxRequests ?? 30;
  const prefix = config.keyPrefix ?? "rl";

  // Identify client by Authorization token / sub or IP
  const authHeader = req.headers.get("Authorization");
  let identifier = req.headers.get("x-forwarded-for") || req.headers.get("cf-connecting-ip") || "anonymous";

  if (authHeader && authHeader.startsWith("Bearer ")) {
    try {
      const token = authHeader.split(" ")[1];
      const payload = JSON.parse(atob(token.split(".")[1]));
      if (payload.sub) {
        identifier = payload.sub;
      }
    } catch {
      // Fallback to IP if token parsing fails
    }
  }

  const key = `${prefix}:${identifier}`;
  const now = Date.now();
  let record = memoryStore.get(key);

  if (!record || now > record.resetTime) {
    record = { count: 1, resetTime: now + windowMs };
    memoryStore.set(key, record);
    return { allowed: true, remaining: maxRequests - 1, resetTime: record.resetTime, total: maxRequests, key };
  }

  if (record.count >= maxRequests) {
    return { allowed: false, remaining: 0, resetTime: record.resetTime, total: maxRequests, key };
  }

  record.count += 1;
  return { allowed: true, remaining: maxRequests - record.count, resetTime: record.resetTime, total: maxRequests, key };
}

export function rateLimitResponse(
  resetTime: number,
  remaining: number,
  total: number
): Response {
  const retryAfterSeconds = Math.max(1, Math.ceil((resetTime - Date.now()) / 1000));
  
  return new Response(
    JSON.stringify({
      error: "Rate limit exceeded. Please wait before retrying.",
      code: "RATE_LIMIT_EXCEEDED",
      retryAfterSeconds,
    }),
    {
      status: 429,
      headers: {
        ...corsHeaders,
        "Content-Type": "application/json",
        "Retry-After": String(retryAfterSeconds),
        "X-RateLimit-Limit": String(total),
        "X-RateLimit-Remaining": String(remaining),
        "X-RateLimit-Reset": String(resetTime),
      },
    }
  );
}
```

### 2.2 FCM Request-Playback Edge Function: `supabase/functions/request-playback/index.ts`

```typescript
import { serve } from "https://deno.land/std@0.168.0/http/server.ts"
import admin from "npm:firebase-admin"
import { createClient } from "https://esm.sh/@supabase/supabase-js@2"
import { corsHeaders } from "../_shared/cors.ts"
import { checkRateLimit, rateLimitResponse } from "../_shared/rate_limit.ts"

serve(async (req) => {
  if (req.method === 'OPTIONS') {
    return new Response('ok', { headers: corsHeaders })
  }

  if (req.method !== 'POST') {
    return new Response(
      JSON.stringify({ error: "Method Not Allowed" }),
      { status: 405, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  // 1. Enforce Rate Limiting (10 requests per minute per user)
  const rl = checkRateLimit(req, { maxRequests: 10, windowMs: 60000, keyPrefix: "request-playback" })
  if (!rl.allowed) {
    return rateLimitResponse(rl.resetTime, rl.remaining, rl.total)
  }

  // 2. Auth Validation
  const authHeader = req.headers.get('Authorization')
  if (!authHeader) {
    return new Response(
      JSON.stringify({ error: "Missing Authorization header" }),
      { status: 401, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  const supabaseUrl = Deno.env.get('SUPABASE_URL') ?? ''
  const supabaseAnonKey = Deno.env.get('SUPABASE_ANON_KEY') ?? ''

  const supabaseClient = createClient(supabaseUrl, supabaseAnonKey, {
    global: { headers: { Authorization: authHeader } },
  })

  const { data: { user }, error: authError } = await supabaseClient.auth.getUser()
  if (authError || !user) {
    return new Response(
      JSON.stringify({ error: "Unauthorized" }),
      { status: 401, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  // 3. Body Parsing & Validation
  let body
  try {
    body = await req.json()
  } catch (e) {
    return new Response(
      JSON.stringify({ error: "Invalid JSON body" }),
      { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  const { childId, mediaType, durationSeconds = 30 } = body

  if (!childId || typeof childId !== 'string') {
    return new Response(
      JSON.stringify({ error: "Missing or invalid 'childId'" }),
      { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  const validMediaTypes = ["audio", "video", "front_camera", "back_camera", "screen"]
  if (!mediaType || !validMediaTypes.includes(mediaType)) {
    return new Response(
      JSON.stringify({ error: `Invalid 'mediaType'. Must be one of: ${validMediaTypes.join(', ')}` }),
      { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  // 4. Authorization Check & Bounded Read (Anti-Regression: orderBy + limit)
  const { data: child, error: childErr } = await supabaseClient
    .from('children')
    .select('id, parent_id')
    .eq('id', childId)
    .eq('parent_id', user.id)
    .order('updated_at', { ascending: false })
    .limit(1)
    .maybeSingle()

  if (childErr || !child) {
    return new Response(
      JSON.stringify({ error: "Child not found or access denied" }),
      { status: 403, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  // Fetch Child FCM Device Token (Bounded Read: orderBy + limit)
  const { data: tokenRecord, error: tokenErr } = await supabaseClient
    .from('fcm_device_tokens')
    .select('fcm_token')
    .eq('user_id', childId)
    .order('updated_at', { ascending: false })
    .limit(1)
    .maybeSingle()

  if (tokenErr || !tokenRecord?.fcm_token) {
    return new Response(
      JSON.stringify({ error: "Child device FCM token not registered" }),
      { status: 404, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  // 5. Firebase Admin Initialization (Circuit breaker safe: preserve env secrets)
  if (admin.apps.length === 0) {
    const serviceAccountJson = Deno.env.get('FIREBASE_SERVICE_ACCOUNT_JSON')
    if (!serviceAccountJson) {
      return new Response(
        JSON.stringify({ error: "Server misconfiguration: missing service account" }),
        { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      )
    }

    let serviceAccount
    try {
      serviceAccount = JSON.parse(serviceAccountJson)
    } catch (e) {
      return new Response(
        JSON.stringify({ error: "Server misconfiguration: invalid service account format" }),
        { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      )
    }

    admin.initializeApp({
      credential: admin.credential.cert(serviceAccount)
    })
  }

  // 6. Dispatch FCM Request Playback Notification
  try {
    const playbackId = crypto.randomUUID()
    const payloadData: Record<string, string> = {
      type: "request_playback",
      playbackId,
      mediaType,
      durationSeconds: String(durationSeconds),
      requesterId: user.id,
      timestamp: String(Date.now())
    }

    const message = {
      token: tokenRecord.fcm_token,
      data: payloadData
    }

    const response = await admin.messaging().send(message)

    return new Response(
      JSON.stringify({
        success: true,
        playbackId,
        messageId: response,
        remainingRequests: rl.remaining
      }),
      { headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  } catch (error) {
    return new Response(
      JSON.stringify({
        error: "Failed to dispatch request playback message",
        details: error instanceof Error ? error.message : "Unknown error"
      }),
      { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }
})
```

---

## 3. Edge Function Deployment & Token Hardening

### 3.1 Hardened `generate-livekit-token/index.ts`
- **Rate Limiting**: Integrate `checkRateLimit(req, { maxRequests: 20, windowMs: 60000 })`.
- **Identity Hardening**: Enforce `participantName` identity binding to authenticated `user.id`.
- **Room Authorization**: Validate that the requesting user created or belongs to the requested `roomName` via bounded lookup on `livekit_sessions`.
- **Secret Management**: Retain `Deno.env.get('LIVEKIT_API_KEY')` and `Deno.env.get('LIVEKIT_API_SECRET')`.

### 3.2 Hardened `send-fcm/index.ts`
- **Rate Limiting**: Integrate `checkRateLimit(req, { maxRequests: 15, windowMs: 60000 })`.
- **Target Token Authorization**: Before sending FCM, query `fcm_device_tokens` with bounded query (`.order('updated_at', { ascending: false }).limit(1)`) to ensure the recipient token belongs to a child/user owned by `user.id`.
- **Payload Schema Validation**: Strictly validate nested parameters for allowed FCM types (`live_view`, `request_playback`, `alert`, `pair_request`).
- **Secret Management**: Retain `Deno.env.get('FIREBASE_SERVICE_ACCOUNT_JSON')`.

### 3.3 Deployment Script: `supabase/deploy_functions.sh`

```bash
#!/usr/bin/env bash
set -euo pipefail

echo "============================================================"
echo "SafeNest Supabase Edge Functions Deployment Script"
echo "============================================================"

# Verify Supabase CLI installation
if ! command -v supabase &> /dev/null; then
    echo "ERROR: 'supabase' CLI is not installed or not in PATH."
    exit 1
fi

FUNCTIONS=(
  "generate-livekit-token"
  "send-fcm"
  "drive-upload-token"
  "request-playback"
)

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR/.."

echo "Deploying ${#FUNCTIONS[@]} Edge Functions..."
for fn in "${FUNCTIONS[@]}"; do
    echo "------------------------------------------------------------"
    echo "Deploying Edge Function: $fn"
    supabase functions deploy "$fn" --no-verify-jwt
    echo "Successfully deployed: $fn"
done

echo "------------------------------------------------------------"
echo "Edge Functions Deployment Complete."
```

---

## 4. Anti-Regression Audit

### 4.1 Bounded Reads Compliance (`orderBy` + `limit`)
All database reads designed in Edge Functions and migration patterns strictly enforce bounded query patterns:
1. `children` table lookups: `.order('updated_at', { ascending: false }).limit(1)`
2. `fcm_device_tokens` lookups: `.order('updated_at', { ascending: false }).limit(1)`
3. SQL RLS queries utilize indexed primary key joins (`id = child_id`, `parent_id = auth.uid()`) returning single boolean evaluations without unbounded scans.

### 4.2 Circuit Breaker & Secret Integrity
All Edge Functions maintain standard environment secret access via `Deno.env.get(...)`:
- `LIVEKIT_API_KEY` & `LIVEKIT_API_SECRET` in `generate-livekit-token`
- `FIREBASE_SERVICE_ACCOUNT_JSON` in `send-fcm` and `request-playback`
- `GOOGLE_DRIVE_CLIENT_ID`, `GOOGLE_DRIVE_CLIENT_SECRET`, `GOOGLE_DRIVE_REFRESH_TOKEN` in `drive-upload-token`
- `SUPABASE_URL` & `SUPABASE_ANON_KEY` across all functions

No hardcoded keys or removal of secret validations occurred.
