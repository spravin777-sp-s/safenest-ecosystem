import { serve } from "https://deno.land/std@0.168.0/http/server.ts"
import admin from "npm:firebase-admin"

serve(async (req) => {
  if (req.method !== 'POST') {
    return new Response(JSON.stringify({ error: "Method Not Allowed" }), { status: 405, headers: { "Content-Type": "application/json" } });
  }

  let body;
  try {
    body = await req.json();
  } catch (e) {
    return new Response(JSON.stringify({ error: "Invalid JSON body" }), { status: 400, headers: { "Content-Type": "application/json" } });
  }

  const { to, data } = body;
  if (!to || typeof to !== 'string') {
    return new Response(JSON.stringify({ error: "Missing or invalid 'to' field" }), { status: 400, headers: { "Content-Type": "application/json" } });
  }

  if (!data || typeof data !== 'object') {
    return new Response(JSON.stringify({ error: "Missing or invalid 'data' field" }), { status: 400, headers: { "Content-Type": "application/json" } });
  }

  const allowedTypes = ["live_view", "request_playback", "alert", "pair_request"];
  if (!allowedTypes.includes(data.type)) {
    return new Response(JSON.stringify({ error: "Invalid 'data.type' field" }), { status: 400, headers: { "Content-Type": "application/json" } });
  }

  // Initialize firebase admin if not already initialized
  if (admin.apps.length === 0) {
    const serviceAccountJson = Deno.env.get('FIREBASE_SERVICE_ACCOUNT_JSON');
    if (!serviceAccountJson) {
      return new Response(JSON.stringify({ error: "Server misconfiguration: missing service account" }), { status: 500, headers: { "Content-Type": "application/json" } });
    }
    
    let serviceAccount;
    try {
      serviceAccount = JSON.parse(serviceAccountJson);
    } catch (e) {
      return new Response(JSON.stringify({ error: "Server misconfiguration: invalid service account format" }), { status: 500, headers: { "Content-Type": "application/json" } });
    }

    admin.initializeApp({
      credential: admin.credential.cert(serviceAccount)
    });
  }

  try {
    const message = {
      token: to,
      data: data
    };
    
    const response = await admin.messaging().send(message);
    return new Response(JSON.stringify({ success: true, messageId: response }), { headers: { "Content-Type": "application/json" } });
  } catch (error) {
    return new Response(JSON.stringify({ error: "Failed to send message", details: error instanceof Error ? error.message : "Unknown error" }), { status: 500, headers: { "Content-Type": "application/json" } });
  }
})
