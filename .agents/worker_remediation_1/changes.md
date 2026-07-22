# Summary of Changes

## 1. Data-Wiring: RLS Policies & Rate Limit Middleware
- **File**: `supabase/migrations/002_rls_policies.sql`
  - Updated RLS policy `commands_child_select_update` on `public.commands` table from `FOR SELECT` to `FOR ALL` with `USING (auth.role() = 'authenticated')` and `WITH CHECK (auth.role() = 'authenticated')`.
  - Reason: Allows child devices to both SELECT commands and UPDATE command execution status (e.g. status='executed' / 'completed').
- **File**: `supabase/functions/_shared/rate_limit.ts`
  - Added `decodeBase64Url(str)` helper to handle Base64URL characters (`-`, `_`) and automatic padding (`=`).
  - Added validation for token format (checking 3 JWT parts) and type-safe `sub` claim extraction (`typeof payload === "object" && typeof payload.sub === "string"`).
  - Reason: Prevents `atob()` exceptions on Base64URL JWT strings and safely parses `sub` claim without runtime errors.

## 2. Parent App LiveKit Secrets Removal
- **File**: `safenestparent/app/src/main/java/com/safenest/parent/services/LiveKitManager.kt`
  - Removed hardcoded credentials `liveKitApiKey` and `liveKitApiSecret`.
  - Replaced local token generation (`LiveKitTokenGenerator.generateToken`) with remote invocation of `generate-livekit-token` Supabase Edge Function using `supabaseManager.primaryClient.functions.invoke`.
  - Reason: Prevents credential exposure in the client application and enforces server-side LiveKit token issuance.

## 3. Parent App LogRepository Pagination Fix
- **File**: `safenestparent/app/src/main/java/com/safenest/parent/data/remote/LogRepository.kt`
  - Updated `Query.applyCursorAndLimit(timestampField: String)` to pass `lastTimestamp` and `lastDocId` to `startAfter(cursor.lastTimestamp, cursor.lastDocId)` instead of `whereLessThan(timestampField, cursor.lastTimestamp)`.
  - Reason: Prevents dropped/skipped log entries when multiple log records share identical timestamp values.

## 4. Parent App SupabaseDataSource Duplicate Queries Clean-up
- **File**: `safenestparent/app/src/main/java/com/safenest/parent/data/remote/SupabaseDataSource.kt`
  - Removed duplicate trailing `.order("created_at", ...).limit(50)` blocks from 8 methods (`getMessages`, `getAppSessionsForDate`, `getLocationHistory`, `getCalls`, `getWebHistory`, `getMediaCaptures`, `observeChat`, `getInstalledApps`).
  - Reason: Restores primary query sorting (e.g., by `timestamp` / `startTime` / `installedAt`) and fixes range/limit parameter conflicts.
