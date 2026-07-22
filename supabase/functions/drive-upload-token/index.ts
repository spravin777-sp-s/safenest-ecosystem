import { serve } from "https://deno.land/std@0.168.0/http/server.ts"
import { createClient } from "https://esm.sh/@supabase/supabase-js@2"
import { corsPreflightResponse, createErrorResponse, createSuccessResponse } from "../_shared/response.ts"
import { checkRateLimit, rateLimitResponse } from "../_shared/rate_limit.ts"
import { withTelemetry } from "../_shared/telemetry.ts"

serve(withTelemetry("drive-upload-token", async (req: Request) => {
  // Handle CORS preflight
  if (req.method === 'OPTIONS') {
    return corsPreflightResponse()
  }

  if (req.method !== 'POST') {
    return createErrorResponse("Method Not Allowed", 405, "METHOD_NOT_ALLOWED")
  }

  // 1. Enforce Sliding-Window Rate Limiting (15 requests per minute per User/IP)
  const rl = checkRateLimit(req, { maxRequests: 15, windowMs: 60000, keyPrefix: "drive-upload-token" })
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

  // 3. Secret Credentials Circuit Breaker Validation (Keep all hardcoded secrets intact)
  const clientId = Deno.env.get('GOOGLE_DRIVE_CLIENT_ID')
  const clientSecret = Deno.env.get('GOOGLE_DRIVE_CLIENT_SECRET')
  const refreshToken = Deno.env.get('GOOGLE_DRIVE_REFRESH_TOKEN')

  if (!clientId || !clientSecret || !refreshToken) {
    return createErrorResponse(
      "Server misconfiguration: missing Google Drive credentials",
      500,
      "DRIVE_NOT_CONFIGURED"
    )
  }

  try {
    const tokenResponse = await fetch('https://oauth2.googleapis.com/token', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
      },
      body: new URLSearchParams({
        client_id: clientId,
        client_secret: clientSecret,
        refresh_token: refreshToken,
        grant_type: 'refresh_token'
      })
    })

    if (!tokenResponse.ok) {
      const errorData = await tokenResponse.text()
      throw new Error(`Google OAuth API error: ${tokenResponse.status} ${errorData}`)
    }

    const data = await tokenResponse.json()

    return createSuccessResponse({ 
      access_token: data.access_token,
      expires_in: data.expires_in,
      remainingRequests: rl.remaining
    })
  } catch (error) {
    return createErrorResponse(
      "Failed to generate Google Drive access token",
      500,
      "TOKEN_GENERATION_FAILED",
      error instanceof Error ? error.message : "Unknown error"
    )
  }
}))
