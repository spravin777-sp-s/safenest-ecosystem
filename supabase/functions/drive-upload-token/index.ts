import { serve } from "https://deno.land/std@0.168.0/http/server.ts"

serve(async (req) => {
  return new Response(
    JSON.stringify({ error: "Drive credentials not configured", code: "DRIVE_NOT_CONFIGURED" }),
    { 
      headers: { "Content-Type": "application/json" },
      status: 503 
    }
  )
})
