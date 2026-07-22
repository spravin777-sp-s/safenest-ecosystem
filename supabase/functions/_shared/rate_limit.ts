// Sliding-Window IP/User Rate Limiter Middleware for Deno Edge Functions
import { corsHeaders, securityHeaders } from "./cors.ts";

export interface RateLimitConfig {
  windowMs?: number;    // Window duration in ms (default 60000)
  maxRequests?: number; // Max requests per window (default 30)
  keyPrefix?: string;   // Key namespace / identifier prefix
}

export interface RateLimitResult {
  allowed: boolean;
  remaining: number;
  resetTime: number;
  total: number;
  key: string;
  currentCount: number;
}

// Stores sliding window request timestamps per key
const slidingWindowStore = new Map<string, number[]>();

// Periodic cleanup of stale timestamp windows
setInterval(() => {
  const now = Date.now();
  for (const [key, timestamps] of slidingWindowStore.entries()) {
    const validTimestamps = timestamps.filter((ts) => ts > now - 300000); // 5 min max TTL retention
    if (validTimestamps.length === 0) {
      slidingWindowStore.delete(key);
    } else {
      slidingWindowStore.set(key, validTimestamps);
    }
  }
}, 30000);

function decodeBase64Url(str: string): string {
  let base64 = str.replace(/-/g, "+").replace(/_/g, "/");
  while (base64.length % 4 !== 0) {
    base64 += "=";
  }
  return atob(base64);
}

export function extractClientIdentifier(req: Request): { identifier: string; userId?: string; ip: string } {
  const ip = req.headers.get("x-forwarded-for")?.split(",")[0]?.trim() ||
    req.headers.get("cf-connecting-ip") ||
    req.headers.get("x-real-ip") ||
    "127.0.0.1";

  let userId: string | undefined = undefined;
  const authHeader = req.headers.get("Authorization");

  if (authHeader && authHeader.startsWith("Bearer ")) {
    try {
      const token = authHeader.split(" ")[1];
      const parts = token ? token.split(".") : [];
      if (parts.length === 3 && parts[1]) {
        const payloadStr = decodeBase64Url(parts[1]);
        const payload = JSON.parse(payloadStr);
        if (payload && typeof payload === "object" && typeof payload.sub === "string" && payload.sub.trim() !== "") {
          userId = payload.sub;
        }
      }
    } catch {
      // Fallback to IP identifier if token decoding fails
    }
  }

  const identifier = userId ? `user:${userId}` : `ip:${ip}`;
  return { identifier, userId, ip };
}

export function checkRateLimit(
  req: Request,
  config: RateLimitConfig = {}
): RateLimitResult {
  const windowMs = config.windowMs ?? 60000;
  const maxRequests = config.maxRequests ?? 30;
  const prefix = config.keyPrefix ?? "rl";

  const { identifier } = extractClientIdentifier(req);
  const key = `${prefix}:${identifier}`;
  const now = Date.now();
  const windowStart = now - windowMs;

  const existingTimestamps = slidingWindowStore.get(key) || [];
  // Filter out timestamps outside the current sliding window
  const activeTimestamps = existingTimestamps.filter((ts) => ts > windowStart);

  if (activeTimestamps.length >= maxRequests) {
    const oldestTimestamp = activeTimestamps[0] || now;
    const resetTime = oldestTimestamp + windowMs;
    return {
      allowed: false,
      remaining: 0,
      resetTime,
      total: maxRequests,
      key,
      currentCount: activeTimestamps.length,
    };
  }

  // Record current request timestamp
  activeTimestamps.push(now);
  slidingWindowStore.set(key, activeTimestamps);

  const oldestTimestamp = activeTimestamps[0];
  const resetTime = oldestTimestamp + windowMs;
  const remaining = Math.max(0, maxRequests - activeTimestamps.length);

  return {
    allowed: true,
    remaining,
    resetTime,
    total: maxRequests,
    key,
    currentCount: activeTimestamps.length,
  };
}

export function rateLimitResponse(
  resetTime: number,
  remaining: number,
  total: number
): Response {
  const retryAfterSeconds = Math.max(1, Math.ceil((resetTime - Date.now()) / 1000));

  return new Response(
    JSON.stringify({
      success: false,
      error: "Rate limit exceeded. Please wait before retrying.",
      code: "RATE_LIMIT_EXCEEDED",
      retryAfterSeconds,
      timestamp: new Date().toISOString(),
    }),
    {
      status: 429,
      headers: {
        ...corsHeaders,
        ...securityHeaders,
        "Content-Type": "application/json",
        "Retry-After": String(retryAfterSeconds),
        "X-RateLimit-Limit": String(total),
        "X-RateLimit-Remaining": String(remaining),
        "X-RateLimit-Reset": String(resetTime),
      },
    }
  );
}
