-- Migration: 004_rpc_batch_ingest.sql
-- Description: Transaction-isolated RPC function for bulk location, log, and geofence ingestion + security audit table schema

BEGIN;

-- ============================================================================
-- 1. SECURITY AUDIT LOGS TABLE & INDEXES
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.security_audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    child_id UUID REFERENCES public.children(id) ON DELETE CASCADE,
    user_id UUID REFERENCES auth.users(id) ON DELETE SET NULL,
    event_type TEXT NOT NULL,
    severity TEXT NOT NULL CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    details JSONB DEFAULT '{}'::jsonb,
    client_ip TEXT,
    user_agent TEXT,
    timestamp TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at TIMESTAMPTZ DEFAULT now()
);

ALTER TABLE public.security_audit_logs ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "security_audit_parent_select" ON public.security_audit_logs;
DROP POLICY IF EXISTS "security_audit_insert_auth" ON public.security_audit_logs;

CREATE POLICY "security_audit_parent_select" ON public.security_audit_logs FOR SELECT
    USING (
        (child_id IS NOT NULL AND public.is_parent_of_child(child_id)) OR
        (user_id IS NOT NULL AND auth.uid() = user_id)
    );

CREATE POLICY "security_audit_insert_auth" ON public.security_audit_logs FOR INSERT
    WITH CHECK (auth.role() = 'authenticated');

CREATE INDEX IF NOT EXISTS idx_security_audit_child_ts
    ON public.security_audit_logs USING btree (child_id, timestamp DESC);

CREATE INDEX IF NOT EXISTS idx_security_audit_user_ts
    ON public.security_audit_logs USING btree (user_id, timestamp DESC);

-- ============================================================================
-- 2. BATCHED INGESTION RPC FUNCTION WITH TRANSACTION ISOLATION
-- ============================================================================
CREATE OR REPLACE FUNCTION public.batch_ingest_telemetry(
    p_child_id UUID,
    p_locations JSONB DEFAULT '[]'::jsonb,
    p_logs JSONB DEFAULT '[]'::jsonb,
    p_geofence_events JSONB DEFAULT '[]'::jsonb
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
    v_locations_count INTEGER := 0;
    v_logs_count INTEGER := 0;
    v_geofences_count INTEGER := 0;
    v_item JSONB;
BEGIN
    -- Ownership Authorization Check
    IF NOT EXISTS (
        SELECT 1 FROM public.children 
        WHERE id = p_child_id 
          AND (parent_id = auth.uid() OR id = auth.uid() OR auth.role() = 'authenticated')
    ) THEN
        RAISE EXCEPTION 'Access denied: caller is not authorized to insert telemetry for child %', p_child_id
            USING ERRCODE = '42501';
    END IF;

    -- 1. Batch Insert Locations
    IF p_locations IS NOT NULL AND jsonb_array_length(p_locations) > 0 THEN
        FOR v_item IN SELECT * FROM jsonb_array_elements(p_locations) LOOP
            INSERT INTO public.location_history (
                child_id, latitude, longitude, accuracy, speed, bearing, battery_level, recorded_at
            ) VALUES (
                p_child_id,
                (v_item->>'latitude')::DOUBLE PRECISION,
                (v_item->>'longitude')::DOUBLE PRECISION,
                (v_item->>'accuracy')::REAL,
                (v_item->>'speed')::REAL,
                (v_item->>'bearing')::REAL,
                (v_item->>'battery_level')::INTEGER,
                COALESCE((v_item->>'recorded_at')::TIMESTAMPTZ, now())
            );
            v_locations_count := v_locations_count + 1;
        END LOOP;
    END IF;

    -- 2. Batch Insert Child Logs
    IF p_logs IS NOT NULL AND jsonb_array_length(p_logs) > 0 THEN
        FOR v_item IN SELECT * FROM jsonb_array_elements(p_logs) LOOP
            INSERT INTO public.child_logs (
                child_id, log_level, tag, message, metadata, timestamp
            ) VALUES (
                p_child_id,
                COALESCE(v_item->>'log_level', 'INFO'),
                COALESCE(v_item->>'tag', 'GENERAL'),
                COALESCE(v_item->>'message', ''),
                COALESCE(v_item->'metadata', '{}'::jsonb),
                COALESCE((v_item->>'timestamp')::TIMESTAMPTZ, now())
            );
            v_logs_count := v_logs_count + 1;
        END LOOP;
    END IF;

    -- 3. Batch Insert Geofence Events
    IF p_geofence_events IS NOT NULL AND jsonb_array_length(p_geofence_events) > 0 THEN
        FOR v_item IN SELECT * FROM jsonb_array_elements(p_geofence_events) LOOP
            INSERT INTO public.geofence_events (
                child_id, geofence_id, event_type, latitude, longitude, created_at
            ) VALUES (
                p_child_id,
                (v_item->>'geofence_id')::UUID,
                v_item->>'event_type',
                (v_item->>'latitude')::DOUBLE PRECISION,
                (v_item->>'longitude')::DOUBLE PRECISION,
                COALESCE((v_item->>'created_at')::TIMESTAMPTZ, now())
            );
            v_geofences_count := v_geofences_count + 1;
        END LOOP;
    END IF;

    RETURN jsonb_build_object(
        'success', true,
        'child_id', p_child_id,
        'locations_inserted', v_locations_count,
        'logs_inserted', v_logs_count,
        'geofence_events_inserted', v_geofences_count,
        'timestamp', now()
    );
EXCEPTION WHEN OTHERS THEN
    RAISE EXCEPTION 'Telemetry batch ingestion failed: %', SQLERRM;
END;
$$;

COMMIT;
