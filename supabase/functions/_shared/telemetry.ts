// Structured Request Telemetry Logging for Supabase Deno Edge Functions
import { extractClientIdentifier } from "./rate_limit.ts";

export interface TelemetryLogEntry {
  timestamp: string;
  requestId: string;
  functionName: string;
  method: string;
  path: string;
  status: number;
  durationMs: number;
  clientIp: string;
  userId?: string;
  userAgent?: string;
  rateLimitRemaining?: number;
  errorCode?: string;
  errorMessage?: string;
}

export function logTelemetry(entry: TelemetryLogEntry): void {
  const jsonLog = JSON.stringify({
    level: entry.status >= 500 ? "ERROR" : entry.status >= 400 ? "WARN" : "INFO",
    telemetry: entry,
  });
  console.log(jsonLog);
}

export function recordTelemetry(
  req: Request,
  functionName: string,
  status: number,
  startTime: number,
  rateLimitRemaining?: number,
  error?: { code?: string; message?: string }
): TelemetryLogEntry {
  const durationMs = Math.round(performance.now() - startTime);
  const { userId, ip } = extractClientIdentifier(req);
  const url = new URL(req.url);

  const entry: TelemetryLogEntry = {
    timestamp: new Date().toISOString(),
    requestId: req.headers.get("x-request-id") || crypto.randomUUID(),
    functionName,
    method: req.method,
    path: url.pathname,
    status,
    durationMs,
    clientIp: ip,
    userId,
    userAgent: req.headers.get("user-agent") || undefined,
    rateLimitRemaining,
    errorCode: error?.code,
    errorMessage: error?.message,
  };

  logTelemetry(entry);
  return entry;
}

export function withTelemetry(
  functionName: string,
  handler: (req: Request) => Promise<Response>
): (req: Request) => Promise<Response> {
  return async (req: Request): Promise<Response> => {
    const startTime = performance.now();
    let response: Response;
    let errorInfo: { code?: string; message?: string } | undefined = undefined;

    try {
      response = await handler(req);
      if (response.status >= 400) {
        // Try parsing error body clone without consuming stream
        try {
          const cloned = response.clone();
          const body = await cloned.json();
          if (body && typeof body === "object") {
            errorInfo = {
              code: body.code || `HTTP_${response.status}`,
              message: body.error || body.message || "Request failed",
            };
          }
        } catch {
          // Ignore JSON parse error for non-json error responses
        }
      }
    } catch (err) {
      const errMsg = err instanceof Error ? err.message : String(err);
      errorInfo = { code: "UNHANDLED_EXCEPTION", message: errMsg };
      response = new Response(
        JSON.stringify({
          success: false,
          error: "Internal Server Error",
          code: "INTERNAL_SERVER_ERROR",
          timestamp: new Date().toISOString(),
        }),
        { status: 500, headers: { "Content-Type": "application/json" } }
      );
    }

    const remainingHeader = response.headers.get("X-RateLimit-Remaining");
    const rateLimitRemaining = remainingHeader ? parseInt(remainingHeader, 10) : undefined;

    recordTelemetry(req, functionName, response.status, startTime, rateLimitRemaining, errorInfo);

    return response;
  };
}
