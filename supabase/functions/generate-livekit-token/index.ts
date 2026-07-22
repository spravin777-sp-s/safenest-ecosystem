import { serve } from "https://deno.land/std@0.168.0/http/server.ts"
import { AccessToken } from "npm:livekit-server-sdk"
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

  // 1. Enforce Rate Limiting (20 requests per minute)
  const rl = checkRateLimit(req, { maxRequests: 20, windowMs: 60000, keyPrefix: "generate-livekit-token" })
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

  // 3. Body Parsing & Format Validation
  let body
  try {
    body = await req.json()
  } catch (e) {
    return new Response(
      JSON.stringify({ error: "Invalid JSON body" }),
      { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  const { roomName, participantName } = body

  if (!roomName || typeof roomName !== 'string' || !/^[a-zA-Z0-9_-]{3,64}$/.test(roomName)) {
    return new Response(
      JSON.stringify({ error: "Invalid roomName format (must be 3-64 alphanumeric/underscore/hyphen chars)" }),
      { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  if (!participantName || typeof participantName !== 'string' || !/^[a-zA-Z0-9_-]{1,64}$/.test(participantName)) {
    return new Response(
      JSON.stringify({ error: "Invalid participantName format (must be 1-64 alphanumeric/underscore/hyphen chars)" }),
      { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  // 4. Identity Hardening: Enforce participant identity binding to authenticated user
  if (participantName !== user.id) {
    return new Response(
      JSON.stringify({ error: "participantName must match authenticated user identity" }),
      { status: 403, headers: { ...corsHeaders, "Content-Type": "application/json" } }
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
      return new Response(
        JSON.stringify({ error: "Access denied to requested LiveKit room" }),
        { status: 403, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      )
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
    return new Response(
      JSON.stringify({ error: "Server misconfiguration: missing LiveKit credentials" }),
      { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }

  try {
    const at = new AccessToken(apiKey, apiSecret, {
      identity: participantName,
      ttl: '1h',
    })
    at.addGrant({ roomJoin: true, room: roomName })
    const token = await at.toJwt()

    return new Response(
      JSON.stringify({ token, remainingRequests: rl.remaining }),
      { headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  } catch (error) {
    return new Response(
      JSON.stringify({
        error: "Failed to generate LiveKit token",
        details: error instanceof Error ? error.message : "Unknown error"
      }),
      { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    )
  }
})
