import { serve } from "https://deno.land/std@0.168.0/http/server.ts"
import { AccessToken } from "npm:livekit-server-sdk"
import { createClient } from "https://esm.sh/@supabase/supabase-js@2"

serve(async (req) => {
  if (req.method !== 'POST') {
    return new Response(JSON.stringify({ error: "Method Not Allowed" }), { status: 405, headers: { "Content-Type": "application/json" } });
  }

  const authHeader = req.headers.get('Authorization');
  if (!authHeader) {
    return new Response(JSON.stringify({ error: "Missing Authorization header" }), { status: 401, headers: { "Content-Type": "application/json" } });
  }

  const supabaseUrl = Deno.env.get('SUPABASE_URL') ?? '';
  const supabaseAnonKey = Deno.env.get('SUPABASE_ANON_KEY') ?? '';
  
  const supabaseClient = createClient(supabaseUrl, supabaseAnonKey, {
    global: { headers: { Authorization: authHeader } },
  });

  const { data: { user }, error: authError } = await supabaseClient.auth.getUser();

  if (authError || !user) {
    return new Response(JSON.stringify({ error: "Unauthorized" }), { status: 401, headers: { "Content-Type": "application/json" } });
  }

  let body;
  try {
    body = await req.json();
  } catch (e) {
    return new Response(JSON.stringify({ error: "Invalid JSON body" }), { status: 400, headers: { "Content-Type": "application/json" } });
  }

  const { roomName, participantName } = body;

  if (!roomName || typeof roomName !== 'string' || !/^[a-zA-Z0-9_-]{3,64}$/.test(roomName)) {
    return new Response(JSON.stringify({ error: "Invalid roomName" }), { status: 400, headers: { "Content-Type": "application/json" } });
  }
  
  if (!participantName || typeof participantName !== 'string') {
    return new Response(JSON.stringify({ error: "Invalid participantName" }), { status: 400, headers: { "Content-Type": "application/json" } });
  }

  const at = new AccessToken(
    Deno.env.get('LIVEKIT_API_KEY'),
    Deno.env.get('LIVEKIT_API_SECRET'),
    {
      identity: participantName,
    }
  )
  at.addGrant({ roomJoin: true, room: roomName })
  const token = await at.toJwt()

  return new Response(
    JSON.stringify({ token }),
    { headers: { "Content-Type": "application/json" } },
  )
})
