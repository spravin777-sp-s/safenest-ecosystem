import { serve } from "https://deno.land/std@0.168.0/http/server.ts"
import admin from "npm:firebase-admin"
import { createClient } from "https://esm.sh/@supabase/supabase-js@2"
import { corsPreflightResponse, createErrorResponse, createSuccessResponse, validatePayload } from "../_shared/response.ts"
import { checkRateLimit, rateLimitResponse } from "../_shared/rate_limit.ts"
import { withTelemetry } from "../_shared/telemetry.ts"

const ALLOWED_NOTIFICATION_TYPES = ["live_view", "request_playback", "alert", "pair_request"] as const

serve(withTelemetry("send-fcm", async (req: Request) => {
  // Handle CORS preflight
  if (req.method === 'OPTIONS') {
    return corsPreflightResponse()
  }

  if (req.method !== 'POST') {
    return createErrorResponse("Method Not Allowed", 405, "METHOD_NOT_ALLOWED")
  }

  // 1. Enforce Sliding-Window Rate Limiting (15 requests per minute)
  const rl = checkRateLimit(req, { maxRequests: 15, windowMs: 60000, keyPrefix: "send-fcm" })
  if (!rl.allowed) {
    return rateLimitResponse(rl.resetTime, rl.remaining, rl.total)
  }

  // 2. Authenticate Request via Supabase Auth JWT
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

  // 3. Parse JSON body & Schema Validation
  let body: unknown
  try {
    body = await req.json()
  } catch (e) {
    return createErrorResponse("Invalid JSON body", 400, "INVALID_JSON")
  }

  const validation = validatePayload(body, [
    {
      field: "to",
      required: true,
      type: "string",
    },
    {
      field: "data",
      required: true,
      type: "object",
      custom: (val) => {
        if (!val || typeof val !== "object" || Array.isArray(val)) return "Field 'data' must be an object"
        const type = (val as Record<string, unknown>).type
        if (!type || typeof type !== "string" || !ALLOWED_NOTIFICATION_TYPES.includes(type as any)) {
          return `Invalid 'data.type'. Must be one of: ${ALLOWED_NOTIFICATION_TYPES.join(", ")}`
        }
        return true
      },
    },
  ])

  if (!validation.valid) {
    return createErrorResponse("Invalid notification payload", 400, "VALIDATION_FAILED", validation.errors)
  }

  const { to, data } = body as { to: string; data: Record<string, unknown> }

  // 4. Target Token Authorization Check (Bounded Read: orderBy + limit)
  const { data: tokenRecord, error: tokenErr } = await supabaseClient
    .from('fcm_device_tokens')
    .select('user_id, fcm_token')
    .eq('fcm_token', to)
    .order('updated_at', { ascending: false })
    .limit(1)
    .maybeSingle()

  if (tokenErr || !tokenRecord) {
    return createErrorResponse("Target FCM device token not registered", 404, "FCM_TOKEN_NOT_FOUND")
  }

  // Token ownership check: recipient user_id is either user.id or a child owned by user.id
  if (tokenRecord.user_id !== user.id) {
    const { data: child, error: childErr } = await supabaseClient
      .from('children')
      .select('id')
      .eq('id', tokenRecord.user_id)
      .eq('parent_id', user.id)
      .order('updated_at', { ascending: false })
      .limit(1)
      .maybeSingle()

    if (childErr || !child) {
      return createErrorResponse(
        "Access denied: recipient token does not belong to user or authorized child",
        403,
        "FCM_TOKEN_ACCESS_DENIED"
      )
    }
  }

  // Convert all data map values to String for FCM compatibility
  const sanitizedData: Record<string, string> = {}
  for (const [key, value] of Object.entries(data)) {
    if (value !== null && value !== undefined) {
      sanitizedData[key] = String(value)
    }
  }

  // 5. Initialize Firebase Admin
  if (admin.apps.length === 0) {
    const serviceAccountJson = Deno.env.get('FIREBASE_SERVICE_ACCOUNT_JSON')
    if (!serviceAccountJson) {
      return createErrorResponse("Server misconfiguration: missing service account", 500, "FCM_NOT_CONFIGURED")
    }

    let serviceAccount
    try {
      serviceAccount = JSON.parse(serviceAccountJson)
    } catch (e) {
      return createErrorResponse("Server misconfiguration: invalid service account format", 500, "FCM_INVALID_CONFIG")
    }

    admin.initializeApp({
      credential: admin.credential.cert(serviceAccount)
    })
  }

  // 6. Send FCM Message
  try {
    const message = {
      token: to,
      data: sanitizedData
    }

    const response = await admin.messaging().send(message)
    return createSuccessResponse({ messageId: response, remainingRequests: rl.remaining })
  } catch (error) {
    return createErrorResponse(
      "Failed to send message",
      500,
      "FCM_SEND_FAILED",
      error instanceof Error ? error.message : "Unknown error"
    )
  }
}))
