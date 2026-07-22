// Standardized HTTP Response Wrappers and Input Validation Schemas for Edge Functions
import { corsHeaders, securityHeaders, getStandardHeaders } from "./cors.ts";

export interface ApiResponse<T = unknown> {
  success: boolean;
  data?: T;
  error?: string;
  code?: string;
  details?: unknown;
  timestamp: string;
}

export interface ValidationRule {
  field: string;
  required?: boolean;
  type?: "string" | "number" | "boolean" | "object" | "array";
  pattern?: RegExp;
  allowedValues?: string[];
  custom?: (val: unknown) => boolean | string;
}

export function corsPreflightResponse(): Response {
  return new Response("ok", {
    status: 200,
    headers: {
      ...corsHeaders,
      ...securityHeaders,
    },
  });
}

export function createSuccessResponse<T>(
  data: T,
  status = 200,
  extraHeaders: Record<string, string> = {}
): Response {
  const payload: ApiResponse<T> = {
    success: true,
    data,
    timestamp: new Date().toISOString(),
  };

  return new Response(JSON.stringify(payload), {
    status,
    headers: getStandardHeaders(extraHeaders),
  });
}

export function createErrorResponse(
  message: string,
  status = 400,
  code = "BAD_REQUEST",
  details?: unknown,
  extraHeaders: Record<string, string> = {}
): Response {
  const payload: ApiResponse = {
    success: false,
    error: message,
    code,
    ...(details !== undefined ? { details } : {}),
    timestamp: new Date().toISOString(),
  };

  return new Response(JSON.stringify(payload), {
    status,
    headers: getStandardHeaders(extraHeaders),
  });
}

// Input Validation Helpers
export function validateUUID(value: unknown): boolean {
  if (typeof value !== "string") return false;
  const uuidRegex = /^[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i;
  return uuidRegex.test(value);
}

export function validateString(
  value: unknown,
  minLength = 1,
  maxLength = 255,
  pattern?: RegExp
): { valid: boolean; reason?: string } {
  if (typeof value !== "string") {
    return { valid: false, reason: "Must be a string" };
  }
  const trimmed = value.trim();
  if (trimmed.length < minLength) {
    return { valid: false, reason: `Must be at least ${minLength} character(s)` };
  }
  if (trimmed.length > maxLength) {
    return { valid: false, reason: `Must be at most ${maxLength} character(s)` };
  }
  if (pattern && !pattern.test(trimmed)) {
    return { valid: false, reason: "Failed pattern match" };
  }
  return { valid: true };
}

export function validateEnum<T extends string>(
  value: unknown,
  allowedValues: readonly T[]
): value is T {
  return typeof value === "string" && allowedValues.includes(value as T);
}

export function validatePayload(
  payload: unknown,
  rules: ValidationRule[]
): { valid: boolean; errors: Record<string, string> } {
  const errors: Record<string, string> = {};

  if (!payload || typeof payload !== "object" || Array.isArray(payload)) {
    return { valid: false, errors: { _body: "Request payload must be a JSON object" } };
  }

  const obj = payload as Record<string, unknown>;

  for (const rule of rules) {
    const val = obj[rule.field];

    if (val === undefined || val === null || (typeof val === "string" && val.trim() === "")) {
      if (rule.required) {
        errors[rule.field] = `Field '${rule.field}' is required`;
      }
      continue;
    }

    if (rule.type) {
      if (rule.type === "array") {
        if (!Array.isArray(val)) {
          errors[rule.field] = `Field '${rule.field}' must be an array`;
          continue;
        }
      } else if (typeof val !== rule.type) {
        errors[rule.field] = `Field '${rule.field}' must be of type ${rule.type}`;
        continue;
      }
    }

    if (rule.pattern && typeof val === "string" && !rule.pattern.test(val)) {
      errors[rule.field] = `Field '${rule.field}' format is invalid`;
      continue;
    }

    if (rule.allowedValues && typeof val === "string" && !rule.allowedValues.includes(val)) {
      errors[rule.field] = `Field '${rule.field}' must be one of: ${rule.allowedValues.join(", ")}`;
      continue;
    }

    if (rule.custom) {
      const customRes = rule.custom(val);
      if (typeof customRes === "string") {
        errors[rule.field] = customRes;
      } else if (!customRes) {
        errors[rule.field] = `Field '${rule.field}' failed custom validation`;
      }
    }
  }

  return {
    valid: Object.keys(errors).length === 0,
    errors,
  };
}
