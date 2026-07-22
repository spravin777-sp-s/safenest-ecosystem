import { serve } from "https://deno.land/std@0.168.0/http/server.ts"
import admin from "npm:firebase-admin"
import { createClient } from "https://esm.sh/@supabase/supabase-js@2"
import { corsPreflightResponse, createErrorResponse, createSuccessResponse, validatePayload, validateUUID } from "../_shared/response.ts"
import { checkRateLimit, rateLimitResponse } from "../_shared/rate_limit.ts"
import { withTelemetry } from "../_shared/telemetry.ts"

const VALID_MEDIA_TYPES = ["audio", "video", "front_camera", "back_camera", "screen"] as const

serve(withTelemetry("request-playback", async (req: Request) => {
  // Handle CORS preflight
  if (req.method === 'OPTIONS') {
    return corsPreflightResponse()
  }

  if (req.method !== 'POST') {
    return createErrorResponse("Method Not Allowed", 405, "METHOD_NOT_ALLOWED")
  }

  // 1. Enforce Sliding-Window Rate Limiting (10 requests per minute per user)
  const rl = checkRateLimit(req, { maxRequests: 10, windowMs: 60000, keyPrefix: "request-playback" })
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

  // 3. Body Parsing & Payload Validation
  let body: unknown
  try {
    body = await req.json()
  } catch (e) {
    return createErrorResponse("Invalid JSON body", 400, "INVALID_JSON")
  }

  const validation = validatePayload(body, [
    {
      field: "childId",
      required: true,
      type: "string",
      custom: (val) => validateUUID(val) || "childId must be a valid UUID format",
    },
    {
      field: "mediaType",
      required: true,
      type: "string",
      allowedValues: VALID_MEDIA_TYPES as unknown as string[],
    },
    {
      field: "durationSeconds",
      required: false,
      type: "number",
    },
  ])

  if (!validation.valid) {
    return createErrorResponse("Invalid payload parameters", 400, "VALIDATION_FAILED", validation.errors)
  }

  const { childId, mediaType, durationSeconds = 30 } = body as {
    childId: string
    mediaType: typeof VALID_MEDIA_TYPES[number]
    durationSeconds?: number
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
    return createErrorResponse("Child not found or access denied", 403, "CHILD_ACCESS_DENIED")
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
    return createErrorResponse("Child device FCM token not registered", 404, "FCM_TOKEN_NOT_FOUND")
  }

  // 5. Firebase Admin Initialization (Circuit breaker safe: preserve env secrets)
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

    return createSuccessResponse({
      playbackId,
      messageId: response,
      remainingRequests: rl.remaining
    })
  } catch (error) {
    return createErrorResponse(
      "Failed to dispatch request playback message",
      500,
      "FCM_DISPATCH_FAILED",
      error instanceof Error ? error.message : "Unknown error"
    )
  }
}))
