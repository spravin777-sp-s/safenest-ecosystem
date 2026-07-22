-- Migration: 003_performance_indexes.sql
-- Description: Targeted B-Tree & composite indexes and schema hardening for SafeNest telemetry, location history, geofence, and media metadata tables

BEGIN;

-- ============================================================================
-- 1. CHILD LOGS TABLE (child_logs)
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.child_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    child_id UUID NOT NULL REFERENCES public.children(id) ON DELETE CASCADE,
    log_level TEXT NOT NULL CHECK (log_level IN ('DEBUG', 'INFO', 'WARN', 'ERROR', 'FATAL')),
    tag TEXT NOT NULL,
    message TEXT NOT NULL,
    metadata JSONB DEFAULT '{}'::jsonb,
    timestamp TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at TIMESTAMPTZ DEFAULT now()
);

ALTER TABLE public.child_logs ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "child_logs_parent_select" ON public.child_logs;
DROP POLICY IF EXISTS "child_logs_child_insert" ON public.child_logs;

CREATE POLICY "child_logs_parent_select" ON public.child_logs FOR SELECT
    USING (public.is_parent_of_child(child_id));

CREATE POLICY "child_logs_child_insert" ON public.child_logs FOR INSERT
    WITH CHECK (auth.role() = 'authenticated');

-- Composite B-Tree Index for child_logs(child_id, timestamp DESC)
CREATE INDEX IF NOT EXISTS idx_child_logs_child_timestamp
    ON public.child_logs USING btree (child_id, timestamp DESC);


-- ============================================================================
-- 2. LOCATION HISTORY TABLE (location_history)
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.location_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    child_id UUID NOT NULL REFERENCES public.children(id) ON DELETE CASCADE,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    accuracy REAL,
    speed REAL,
    bearing REAL,
    battery_level INTEGER,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at TIMESTAMPTZ DEFAULT now()
);

ALTER TABLE public.location_history ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "location_history_parent_select" ON public.location_history;
DROP POLICY IF EXISTS "location_history_child_insert" ON public.location_history;

CREATE POLICY "location_history_parent_select" ON public.location_history FOR SELECT
    USING (public.is_parent_of_child(child_id));

CREATE POLICY "location_history_child_insert" ON public.location_history FOR INSERT
    WITH CHECK (auth.role() = 'authenticated');

-- Composite B-Tree Index for location_history(child_id, recorded_at DESC)
CREATE INDEX IF NOT EXISTS idx_location_history_child_recorded
    ON public.location_history USING btree (child_id, recorded_at DESC);


-- ============================================================================
-- 3. GEOFENCE EVENTS TABLE (geofence_events)
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.geofence_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    child_id UUID NOT NULL REFERENCES public.children(id) ON DELETE CASCADE,
    geofence_id UUID,
    event_type TEXT NOT NULL CHECK (event_type IN ('enter', 'exit', 'dwell')),
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

ALTER TABLE public.geofence_events ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "geofence_events_parent_select" ON public.geofence_events;
DROP POLICY IF EXISTS "geofence_events_child_insert" ON public.geofence_events;

CREATE POLICY "geofence_events_parent_select" ON public.geofence_events FOR SELECT
    USING (public.is_parent_of_child(child_id));

CREATE POLICY "geofence_events_child_insert" ON public.geofence_events FOR INSERT
    WITH CHECK (auth.role() = 'authenticated');

-- Composite B-Tree Index for geofence_events(child_id, created_at DESC)
CREATE INDEX IF NOT EXISTS idx_geofence_events_child_created
    ON public.geofence_events USING btree (child_id, created_at DESC);


-- ============================================================================
-- 4. MEDIA METADATA TABLE (media_metadata)
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.media_metadata (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    child_id UUID NOT NULL REFERENCES public.children(id) ON DELETE CASCADE,
    media_type TEXT NOT NULL CHECK (media_type IN ('audio', 'video', 'photo', 'screen')),
    file_path TEXT NOT NULL,
    file_size_bytes BIGINT,
    duration_seconds INTEGER,
    mime_type TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

ALTER TABLE public.media_metadata ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "media_metadata_parent_select" ON public.media_metadata;
DROP POLICY IF EXISTS "media_metadata_child_insert" ON public.media_metadata;

CREATE POLICY "media_metadata_parent_select" ON public.media_metadata FOR SELECT
    USING (public.is_parent_of_child(child_id));

CREATE POLICY "media_metadata_child_insert" ON public.media_metadata FOR INSERT
    WITH CHECK (auth.role() = 'authenticated');

-- Composite B-Tree Index for media_metadata(child_id, created_at DESC)
CREATE INDEX IF NOT EXISTS idx_media_metadata_child_created
    ON public.media_metadata USING btree (child_id, created_at DESC);

COMMIT;
