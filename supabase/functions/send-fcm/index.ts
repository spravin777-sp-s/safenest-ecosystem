import { serve } from "https://deno.land/std@0.168.0/http/server.ts"
import admin from "npm:firebase-admin"
import { createClient } from "https://esm.sh/@supabase/supabase-js@2"
import { corsHeaders } from "../_shared/cors.ts"
import { checkRateLimit, rateLimitResponse } from "../_shared/rate_limit.ts"

serve(async (req) => {
  // Handle CORS preflight
  if (req.method === 'OPTIONS') {
    return new Response('ok', { headers: corsHeaders })
  }

  if (req.method !== 'POST') {
    return new Response(
      JSON.stringify({ error: "Method Not Allowed" }),
      { status: 405, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  // 1. Enforce Rate Limiting (15 requests per minute)
  const rl = checkRateLimit(req, { maxRequests: 15, windowMs: 60000, keyPrefix: "send-fcm" })
  if (!rl.allowed) {
    return rateLimitResponse(rl.resetTime, rl.remaining, rl.total)
  }

  // 2. Authenticate Request via Supabase Auth JWT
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

  // 3. Parse JSON body & Schema Validation
  let body
  try {
    body = await req.json()
  } catch (e) {
    return new Response(
      JSON.stringify({ error: "Invalid JSON body" }),
      { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  const { to, data } = body
  if (!to || typeof to !== 'string' || to.trim() === '') {
    return new Response(
      JSON.stringify({ error: "Missing or invalid 'to' field" }),
      { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  if (!data || typeof data !== 'object' || Array.isArray(data)) {
    return new Response(
      JSON.stringify({ error: "Missing or invalid 'data' field" }),
      { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  const allowedTypes = ["live_view", "request_playback", "alert", "pair_request"]
  if (!allowedTypes.includes(data.type)) {
    return new Response(
      JSON.stringify({ error: `Invalid 'data.type' field. Must be one of: ${allowedTypes.join(', ')}` }),
      { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  // 4. Target Token Authorization Check (Bounded Read: orderBy + limit)
  const { data: tokenRecord, error: tokenErr } = await supabaseClient
    .from('fcm_device_tokens')
    .select('user_id, fcm_token')
    .eq('fcm_token', to)
    .order('updated_at', { ascending: false })
    .limit(1)
    .maybeSingle()

  if (tokenErr || !tokenRecord) {
    return new Response(
      JSON.stringify({ error: "Target FCM device token not registered" }),
      { status: 404, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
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
      return new Response(
        JSON.stringify({ error: "Access denied: recipient token does not belong to user or authorized child" }),
        { status: 403, headers: { ...corsHeaders, "Content-Type": "application/json" } }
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

  // 6. Send FCM Message
  try {
    const message = {
      token: to,
      data: sanitizedData
    }

    const response = await admin.messaging().send(message)
    return new Response(
      JSON.stringify({ success: true, messageId: response, remainingRequests: rl.remaining }),
      { headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  } catch (error) {
    return new Response(
      JSON.stringify({
        error: "Failed to send message",
        details: error instanceof Error ? error.message : "Unknown error"
      }),
      { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }
})
