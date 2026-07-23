// ETag Generation and HTTP Conditional Response (RFC 7232) Caching Middleware

import { getStandardHeaders } from "./cors.ts";

export interface ETagCacheOptions {
  maxAgeSeconds?: number;           // Default 60 seconds
  staleWhileRevalidateSeconds?: number; // Default 30 seconds
  isPrivate?: boolean;              // Default true
}

/**
 * Computes a weak ETag (W/"<sha256_hash_prefix>") for a string or Uint8Array payload.
 */
export async function generateETag(content: string | Uint8Array): Promise<string> {
  const encoder = new TextEncoder();
  const data = typeof content === "string" ? encoder.encode(content) : content;
  const hashBuffer = await crypto.subtle.digest("SHA-256", data);
  const hashArray = Array.from(new Uint8Array(hashBuffer));
  const hexHash = hashArray.map((b) => b.toString(16).padStart(2, "0")).join("");
  return `W/"${hexHash.substring(0, 16)}"`;
}

/**
 * Generates an HTTP Response with ETag validation and 304 Not Modified support.
 */
export async function applyETagCache(
  req: Request,
  responseData: unknown,
  status = 200,
  options: ETagCacheOptions = {}
): Promise<Response> {
  const maxAge = options.maxAgeSeconds ?? 60;
  const stale = options.staleWhileRevalidateSeconds ?? 30;
  const isPrivate = options.isPrivate ?? true;

  const jsonString = typeof responseData === "string" ? responseData : JSON.stringify(responseData);
  const eTag = await generateETag(jsonString);

  const cacheControl = `${isPrivate ? "private" : "public"}, max-age=${maxAge}, stale-while-revalidate=${stale}`;

  const ifNoneMatch = req.headers.get("if-none-match");

  // Check if client ETag matches server ETag
  if (ifNoneMatch && (ifNoneMatch === eTag || ifNoneMatch.includes(eTag))) {
    return new Response(null, {
      status: 304,
      headers: getStandardHeaders({
        "ETag": eTag,
        "Cache-Control": cacheControl,
      }),
    });
  }

  return new Response(jsonString, {
    status,
    headers: getStandardHeaders({
      "ETag": eTag,
      "Cache-Control": cacheControl,
    }),
  });
}
