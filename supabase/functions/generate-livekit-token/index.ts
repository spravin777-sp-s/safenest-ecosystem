
import { serve } from "https://deno.land/std@0.168.0/http/server.ts"
import { AccessToken } from "npm:livekit-server-sdk"

serve(async (req) => {
  const { roomName, participantName } = await req.json()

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
