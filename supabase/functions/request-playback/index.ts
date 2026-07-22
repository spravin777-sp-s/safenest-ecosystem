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
