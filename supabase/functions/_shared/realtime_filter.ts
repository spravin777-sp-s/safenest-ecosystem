// Supabase Realtime Security & Row-Level Filtering Utilities
import { validateUUID } from "./response.ts";

export type RealtimeTopicType = "child" | "parent" | "room" | "alerts" | "telemetry" | "commands";

export interface ParsedTopic {
  type: RealtimeTopicType;
  entityId: string;
  rawTopic: string;
}

export interface RealtimeFilterCondition {
  field: string;
  operator: "eq" | "neq" | "in" | "gt" | "gte" | "lt" | "lte";
  value: string;
}

const TOPIC_REGEX = /^realtime:(child|parent|room|alerts|telemetry|commands):([a-zA-Z0-9_-]{3,64})$/;

/**
 * Validates whether a given topic string conforms to SafeNest Realtime topic conventions.
 */
export function validateTopicFormat(topic: string): boolean {
  if (typeof topic !== "string") return false;
  return TOPIC_REGEX.test(topic.trim());
}

/**
 * Parses a Realtime topic into structured component fields.
 */
export function parseRealtimeTopic(topic: string): ParsedTopic | null {
  if (!validateTopicFormat(topic)) return null;

  const match = topic.trim().match(TOPIC_REGEX);
  if (!match) return null;

  return {
    type: match[1] as RealtimeTopicType,
    entityId: match[2],
    rawTopic: topic.trim(),
  };
}

/**
 * Verifies if an authenticated user is authorized to subscribe/publish to a Realtime topic.
 */
export async function validateTopicAuthorization(
  topic: string,
  authenticatedUserId: string,
  isParentCheck?: (parentId: string, childId: string) => Promise<boolean>
): Promise<{ authorized: boolean; reason?: string }> {
  const parsed = parseRealtimeTopic(topic);
  if (!parsed) {
    return { authorized: false, reason: "Invalid topic format" };
  }

  const { type, entityId } = parsed;

  // Direct user topic match (e.g. parent reading parent topic or child reading own child topic)
  if (entityId === authenticatedUserId) {
    return { authorized: true };
  }

  // Room topics are open to authenticated users
  if (type === "room") {
    return { authorized: true };
  }

  // Child-bound topics (child, alerts, telemetry, commands): check parent relationship
  if (["child", "alerts", "telemetry", "commands"].includes(type)) {
    if (isParentCheck) {
      const isParent = await isParentCheck(authenticatedUserId, entityId);
      if (isParent) {
        return { authorized: true };
      }
    }
    return {
      authorized: false,
      reason: `Access denied: User '${authenticatedUserId}' is not authorized for target ${type} '${entityId}'`,
    };
  }

  return { authorized: false, reason: "Unauthorized topic type" };
}

/**
 * Builds a Supabase Realtime topic filter string (e.g., "child_id=eq.uuid-1234").
 */
export function buildRealtimeFilter(
  field: string,
  operator: "eq" | "neq" | "in" | "gt" | "gte" | "lt" | "lte",
  value: unknown
): string {
  let formattedValue = String(value);
  if (Array.isArray(value)) {
    formattedValue = `(${value.map(String).join(",")})`;
  }
  return `${field}=${operator}.${formattedValue}`;
}

/**
 * Parses a Supabase Realtime filter string into structured field, operator, and value.
 */
export function parseRealtimeFilter(filterString: string): RealtimeFilterCondition | null {
  if (typeof filterString !== "string" || !filterString.includes("=")) return null;

  const [field, rest] = filterString.split("=");
  if (!field || !rest || !rest.includes(".")) return null;

  const dotIndex = rest.indexOf(".");
  const operator = rest.substring(0, dotIndex) as RealtimeFilterCondition["operator"];
  const value = rest.substring(dotIndex + 1);

  const validOperators = ["eq", "neq", "in", "gt", "gte", "lt", "lte"];
  if (!validOperators.includes(operator)) return null;

  return {
    field: field.trim(),
    operator,
    value: value.trim(),
  };
}

/**
 * Evaluates whether a row payload matches a given Realtime row-level filter condition.
 */
export function evaluateRowLevelFilter(
  record: Record<string, unknown>,
  filterString: string
): boolean {
  const parsedFilter = parseRealtimeFilter(filterString);
  if (!parsedFilter) return false;

  const { field, operator, value } = parsedFilter;
  const recordValue = record[field];

  if (recordValue === undefined || recordValue === null) return false;

  const strRecordVal = String(recordValue);

  switch (operator) {
    case "eq":
      return strRecordVal === value;
    case "neq":
      return strRecordVal !== value;
    case "in": {
      const cleanVal = value.startsWith("(") && value.endsWith(")")
        ? value.slice(1, -1)
        : value;
      const allowedList = cleanVal.split(",").map((v) => v.trim());
      return allowedList.includes(strRecordVal);
    }
    case "gt":
      return Number(recordValue) > Number(value);
    case "gte":
      return Number(recordValue) >= Number(value);
    case "lt":
      return Number(recordValue) < Number(value);
    case "lte":
      return Number(recordValue) <= Number(value);
    default:
      return false;
  }
}

/**
 * Sanitizes real-time payload to ensure only authorized fields are broadcast.
 */
export function sanitizeRealtimePayload<T extends Record<string, unknown>>(
  payload: T,
  allowedFields: (keyof T)[]
): Partial<T> {
  const sanitized: Partial<T> = {};
  for (const field of allowedFields) {
    if (Object.prototype.hasOwnProperty.call(payload, field)) {
      sanitized[field] = payload[field];
    }
  }
  return sanitized;
}

/**
 * Validates real-time payload structure against required child ID or user ID ownership.
 */
export function validateRealtimeBroadcastPayload(
  payload: Record<string, unknown>,
  expectedChildId?: string
): boolean {
  if (!payload || typeof payload !== "object") return false;

  if (expectedChildId) {
    const payloadChildId = payload.child_id || payload.childId;
    if (payloadChildId !== expectedChildId) return false;
  }

  return true;
}
