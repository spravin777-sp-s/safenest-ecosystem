// HMAC-SHA256 Webhook Signature Verification Middleware for Deno Edge Functions

export interface SignatureVerifyOptions {
  headerName?: string;       // Header containing signature (default: "x-signature" or "x-hub-signature-256")
  timestampHeader?: string;  // Header containing timestamp (default: "x-signature-timestamp")
  maxDriftSeconds?: number;  // Max allowed clock skew (default: 300 seconds)
}

/**
 * Constant-time byte array equality check to prevent timing side-channel attacks.
 */
export function timingSafeEqual(a: Uint8Array, b: Uint8Array): boolean {
  if (a.length !== b.length) return false;
  let result = 0;
  for (let i = 0; i < a.length; i++) {
    result |= a[i] ^ b[i];
  }
  return result === 0;
}

/**
 * Converts a hex string into a Uint8Array.
 */
function hexToBytes(hex: string): Uint8Array {
  const cleanHex = hex.replace(/^sha256=/, "").trim();
  const bytes = new Uint8Array(cleanHex.length / 2);
  for (let i = 0; i < bytes.length; i++) {
    bytes[i] = parseInt(cleanHex.substring(i * 2, i * 2 + 2), 16);
  }
  return bytes;
}

/**
 * Verifies HMAC-SHA256 signature for incoming webhooks.
 */
export async function verifyHmacSignature(
  rawBody: string | Uint8Array,
  secret: string,
  providedSignature: string,
  requestTimestamp?: string | number,
  options: SignatureVerifyOptions = {}
): Promise<{ valid: boolean; reason?: string }> {
  const maxDrift = options.maxDriftSeconds ?? 300;

  // 1. Timestamp Drift Validation (Replay Protection)
  if (requestTimestamp !== undefined) {
    const tsNumber = typeof requestTimestamp === "string" ? parseInt(requestTimestamp, 10) : requestTimestamp;
    const nowSeconds = Math.floor(Date.now() / 1000);

    if (isNaN(tsNumber) || Math.abs(nowSeconds - tsNumber) > maxDrift) {
      return { valid: false, reason: `Timestamp drift exceeds max allowed window (${maxDrift}s)` };
    }
  }

  // 2. Cryptographic Signature Calculation
  try {
    const encoder = new TextEncoder();
    const keyData = encoder.encode(secret);
    const messageData = typeof rawBody === "string" ? encoder.encode(rawBody) : rawBody;

    const cryptoKey = await crypto.subtle.importKey(
      "raw",
      keyData,
      { name: "HMAC", hash: "SHA-256" },
      false,
      ["sign"]
    );

    const signatureBuffer = await crypto.subtle.sign("HMAC", cryptoKey, messageData);
    const calculatedBytes = new Uint8Array(signatureBuffer);
    const providedBytes = hexToBytes(providedSignature);

    const matches = timingSafeEqual(calculatedBytes, providedBytes);
    if (!matches) {
      return { valid: false, reason: "HMAC signature mismatch" };
    }

    return { valid: true };
  } catch (err) {
    return { valid: false, reason: `Signature calculation error: ${err instanceof Error ? err.message : String(err)}` };
  }
}

/**
 * Higher-order wrapper for securing Deno HTTP Edge Functions with HMAC signatures.
 */
export function withSignatureVerification(
  secretEnvVarName: string,
  handler: (req: Request, bodyText: string) => Promise<Response>,
  options: SignatureVerifyOptions = {}
): (req: Request) => Promise<Response> {
  return async (req: Request): Promise<Response> => {
    const secret = Deno.env.get(secretEnvVarName);
    if (!secret) {
      return new Response(
        JSON.stringify({ success: false, error: `Webhook secret configuration missing: ${secretEnvVarName}` }),
        { status: 500, headers: { "Content-Type": "application/json" } }
      );
    }

    const sigHeader = options.headerName || "x-signature";
    const tsHeader = options.timestampHeader || "x-signature-timestamp";

    const signature = req.headers.get(sigHeader) || req.headers.get("x-hub-signature-256");
    const timestamp = req.headers.get(tsHeader);

    if (!signature) {
      return new Response(
        JSON.stringify({ success: false, error: `Missing signature header: ${sigHeader}` }),
        { status: 401, headers: { "Content-Type": "application/json" } }
      );
    }

    const bodyText = await req.text();
    const verification = await verifyHmacSignature(bodyText, secret, signature, timestamp || undefined, options);

    if (!verification.valid) {
      return new Response(
        JSON.stringify({ success: false, error: "Unauthorized webhook signature", reason: verification.reason }),
        { status: 403, headers: { "Content-Type": "application/json" } }
      );
    }

    return handler(req, bodyText);
  };
}
