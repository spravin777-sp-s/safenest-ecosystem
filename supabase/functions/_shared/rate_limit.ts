// Shared Rate Limiting Middleware for Deno Edge Functions
import { corsHeaders } from "./cors.ts";

interface RateLimitConfig {
  windowMs?: number;    // Window duration in ms (default 60000)
  maxRequests?: number; // Max requests per window (default 30)
  keyPrefix?: string;   // Optional key namespace
}

interface RateLimitRecord {
  count: number;
  resetTime: number;
}

const memoryStore = new Map<string, RateLimitRecord>();

// Periodic cleanup for expired entries (runs in isolate memory)
setInterval(() => {
  const now = Date.now();
  for (const [key, record] of memoryStore.entries()) {
    if (now > record.resetTime) {
      memoryStore.delete(key);
    }
  }
}, 30000);

export function checkRateLimit(
  req: Request,
  config: RateLimitConfig = {}
): { allowed: boolean; remaining: number; resetTime: number; total: number; key: string } {
  const windowMs = config.windowMs ?? 60000;
  const maxRequests = config.maxRequests ?? 30;
  const prefix = config.keyPrefix ?? "rl";

  // Identify client by Authorization token / sub or IP
  const authHeader = req.headers.get("Authorization");
  let identifier = req.headers.get("x-forwarded-for") || req.headers.get("cf-connecting-ip") || "anonymous";

  if (authHeader && authHeader.startsWith("Bearer ")) {
    try {
      const token = authHeader.split(" ")[1];
      const payload = JSON.parse(atob(token.split(".")[1]));
      if (payload.sub) {
        identifier = payload.sub;
      }
    } catch {
      // Fallback to IP if token parsing fails
    }
  }

  const key = `${prefix}:${identifier}`;
  const now = Date.now();
  let record = memoryStore.get(key);

  if (!record || now > record.resetTime) {
    record = { count: 1, resetTime: now + windowMs };
    memoryStore.set(key, record);
    return { allowed: true, remaining: maxRequests - 1, resetTime: record.resetTime, total: maxRequests, key };
  }

  if (record.count >= maxRequests) {
    return { allowed: false, remaining: 0, resetTime: record.resetTime, total: maxRequests, key };
  }

  record.count += 1;
  return { allowed: true, remaining: maxRequests - record.count, resetTime: record.resetTime, total: maxRequests, key };
}

export function rateLimitResponse(
  resetTime: number,
  remaining: number,
  total: number
): Response {
  const retryAfterSeconds = Math.max(1, Math.ceil((resetTime - Date.now()) / 1000));
  
  return new Response(
    JSON.stringify({
      error: "Rate limit exceeded. Please wait before retrying.",
      code: "RATE_LIMIT_EXCEEDED",
      retryAfterSeconds,
    }),
    {
      status: 429,
      headers: {
        ...corsHeaders,
        "Content-Type": "application/json",
        "Retry-After": String(retryAfterSeconds),
        "X-RateLimit-Limit": String(total),
        "X-RateLimit-Remaining": String(remaining),
        "X-RateLimit-Reset": String(resetTime),
      },
    }
  );
}
