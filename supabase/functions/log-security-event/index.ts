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
