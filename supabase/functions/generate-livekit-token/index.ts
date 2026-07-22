import { serve } from "https://deno.land/std@0.168.0/http/server.ts"
import { AccessToken } from "npm:livekit-server-sdk"
import { createClient } from "https://esm.sh/@supabase/supabase-js@2"
import { corsPreflightResponse, createErrorResponse, createSuccessResponse, validatePayload } from "../_shared/response.ts"
import { checkRateLimit, rateLimitResponse } from "../_shared/rate_limit.ts"
import { withTelemetry } from "../_shared/telemetry.ts"

serve(withTelemetry("generate-livekit-token", async (req: Request) => {
  // Handle CORS preflight
  if (req.method === 'OPTIONS') {
    return corsPreflightResponse()
  }

  if (req.method !== 'POST') {
    return createErrorResponse("Method Not Allowed", 405, "METHOD_NOT_ALLOWED")
  }

  // 1. Enforce Sliding-Window Rate Limiting (20 requests per minute)
  const rl = checkRateLimit(req, { maxRequests: 20, windowMs: 60000, keyPrefix: "generate-livekit-token" })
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

  // 3. Body Parsing & Standard Input Validation
  let body: unknown
  try {
    body = await req.json()
  } catch (e) {
    return createErrorResponse("Invalid JSON body", 400, "INVALID_JSON")
  }

  const validation = validatePayload(body, [
    {
      field: "roomName",
      required: true,
      type: "string",
      pattern: /^[a-zA-Z0-9_-]{3,64}$/,
    },
    {
      field: "participantName",
      required: true,
      type: "string",
      pattern: /^[a-zA-Z0-9_-]{1,64}$/,
    },
  ])

  if (!validation.valid) {
    return createErrorResponse("Invalid input parameters", 400, "VALIDATION_FAILED", validation.errors)
  }

  const { roomName, participantName } = body as { roomName: string; participantName: string }

  // 4. Identity Hardening: Enforce participant identity binding to authenticated user
  if (participantName !== user.id) {
    return createErrorResponse(
      "participantName must match authenticated user identity",
      403,
      "IDENTITY_MISMATCH"
    )
  }

  // 5. Room Authorization & Bounded Read (Anti-Regression: orderBy + limit)
  const { data: session, error: sessionErr } = await supabaseClient
    .from('livekit_sessions')
    .select('id, room_name, created_by')
    .eq('room_name', roomName)
    .order('created_at', { ascending: false })
    .limit(1)
    .maybeSingle()

  if (session && session.created_by && session.created_by !== user.id) {
    // Check if user is parent of child who created the room
    const { data: child, error: childErr } = await supabaseClient
      .from('children')
      .select('id')
      .eq('parent_id', user.id)
      .eq('id', session.created_by)
      .order('updated_at', { ascending: false })
      .limit(1)
      .maybeSingle()

    if (!child) {
      return createErrorResponse("Access denied to requested LiveKit room", 403, "ROOM_ACCESS_DENIED")
    }
  } else if (!session) {
    // Record new room session creation
    await supabaseClient
      .from('livekit_sessions')
      .insert({ room_name: roomName, created_by: user.id })
  }

  // 6. Secret Validation & Token Generation
  const apiKey = Deno.env.get('LIVEKIT_API_KEY')
  const apiSecret = Deno.env.get('LIVEKIT_API_SECRET')

  if (!apiKey || !apiSecret) {
    return createErrorResponse("Server misconfiguration: missing LiveKit credentials", 500, "LIVEKIT_NOT_CONFIGURED")
  }

  try {
    const at = new AccessToken(apiKey, apiSecret, {
      identity: participantName,
      ttl: '1h',
    })
    at.addGrant({ roomJoin: true, room: roomName })
    const token = await at.toJwt()

    return createSuccessResponse({ token, remainingRequests: rl.remaining })
  } catch (error) {
    return createErrorResponse(
      "Failed to generate LiveKit token",
      500,
      "TOKEN_GENERATION_FAILED",
      error instanceof Error ? error.message : "Unknown error"
    )
  }
}))
