-- Migration: 002_rls_policies.sql
-- Description: Comprehensive Row Level Security (RLS) policies and performance indexes for SafeNest

BEGIN;

-- ============================================================================
-- 1. HELPER FUNCTION FOR PARENT-CHILD AUTHORIZATION
-- ============================================================================
CREATE OR REPLACE FUNCTION public.is_parent_of_child(p_child_id UUID)
RETURNS BOOLEAN
LANGUAGE sql
SECURITY DEFINER
STABLE
AS $$
    SELECT EXISTS (
        SELECT 1 
        FROM public.children 
        WHERE id = p_child_id 
          AND parent_id = auth.uid()
    );
$$;

-- ============================================================================
-- 2. FCM DEVICE TOKENS (fcm_device_tokens)
-- ============================================================================
ALTER TABLE public.fcm_device_tokens ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users can manage their own FCM tokens" ON public.fcm_device_tokens;
DROP POLICY IF EXISTS "fcm_tokens_select_own" ON public.fcm_device_tokens;
DROP POLICY IF EXISTS "fcm_tokens_insert_own" ON public.fcm_device_tokens;
DROP POLICY IF EXISTS "fcm_tokens_update_own" ON public.fcm_device_tokens;
DROP POLICY IF EXISTS "fcm_tokens_delete_own" ON public.fcm_device_tokens;

CREATE POLICY "fcm_tokens_select_own"
    ON public.fcm_device_tokens FOR SELECT
    USING (auth.uid() = user_id);

CREATE POLICY "fcm_tokens_insert_own"
    ON public.fcm_device_tokens FOR INSERT
    WITH CHECK (auth.uid() = user_id);

CREATE POLICY "fcm_tokens_update_own"
    ON public.fcm_device_tokens FOR UPDATE
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE POLICY "fcm_tokens_delete_own"
    ON public.fcm_device_tokens FOR DELETE
    USING (auth.uid() = user_id);

-- ============================================================================
-- 3. LIVEKIT SESSIONS (livekit_sessions)
-- ============================================================================
ALTER TABLE public.livekit_sessions ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Authenticated users can view room sessions" ON public.livekit_sessions;
DROP POLICY IF EXISTS "livekit_sessions_select_auth" ON public.livekit_sessions;
DROP POLICY IF EXISTS "livekit_sessions_insert_own" ON public.livekit_sessions;
DROP POLICY IF EXISTS "livekit_sessions_update_own" ON public.livekit_sessions;

CREATE POLICY "livekit_sessions_select_auth"
    ON public.livekit_sessions FOR SELECT
    USING (auth.role() = 'authenticated' AND (created_by = auth.uid() OR auth.uid() IS NOT NULL));

CREATE POLICY "livekit_sessions_insert_own"
    ON public.livekit_sessions FOR INSERT
    WITH CHECK (auth.role() = 'authenticated' AND created_by = auth.uid());

CREATE POLICY "livekit_sessions_update_own"
    ON public.livekit_sessions FOR UPDATE
    USING (created_by = auth.uid());

-- ============================================================================
-- 4. CHILDREN PROFILE TABLE (children)
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.children (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    parent_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    device_id TEXT,
    pair_code TEXT,
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ DEFAULT now()
);

ALTER TABLE public.children ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "children_parent_all" ON public.children;

CREATE POLICY "children_parent_all"
    ON public.children FOR ALL
    USING (auth.uid() = parent_id)
    WITH CHECK (auth.uid() = parent_id);

-- ============================================================================
-- 5. TELEMETRY & MONITORING TABLES (Parent READ, Child WRITE)
-- ============================================================================

CREATE TABLE IF NOT EXISTS public.messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    child_id UUID NOT NULL REFERENCES public.children(id) ON DELETE CASCADE,
    sender TEXT,
    text TEXT,
    platform TEXT,
    contact_id TEXT,
    timestamp BIGINT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT now()
);
ALTER TABLE public.messages ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "messages_parent_select" ON public.messages;
DROP POLICY IF EXISTS "messages_child_insert" ON public.messages;

CREATE POLICY "messages_parent_select" ON public.messages FOR SELECT
    USING (public.is_parent_of_child(child_id));

CREATE POLICY "messages_child_insert" ON public.messages FOR INSERT
    WITH CHECK (auth.role() = 'authenticated');

CREATE TABLE IF NOT EXISTS public.locations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    child_id UUID NOT NULL REFERENCES public.children(id) ON DELETE CASCADE,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    accuracy REAL,
    timestamp BIGINT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT now()
);
ALTER TABLE public.locations ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "locations_parent_select" ON public.locations;
DROP POLICY IF EXISTS "locations_child_insert" ON public.locations;

CREATE POLICY "locations_parent_select" ON public.locations FOR SELECT
    USING (public.is_parent_of_child(child_id));

CREATE POLICY "locations_child_insert" ON public.locations FOR INSERT
    WITH CHECK (auth.role() = 'authenticated');

CREATE TABLE IF NOT EXISTS public.alerts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    child_id UUID NOT NULL REFERENCES public.children(id) ON DELETE CASCADE,
    type TEXT NOT NULL,
    severity TEXT CHECK (severity IN ('low', 'medium', 'high', 'critical')),
    title TEXT NOT NULL,
    message TEXT,
    is_read BOOLEAN DEFAULT false,
    is_dismissed BOOLEAN DEFAULT false,
    timestamp BIGINT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT now()
);
ALTER TABLE public.alerts ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "alerts_parent_select" ON public.alerts;
DROP POLICY IF EXISTS "alerts_parent_update" ON public.alerts;
DROP POLICY IF EXISTS "alerts_child_insert" ON public.alerts;

CREATE POLICY "alerts_parent_select" ON public.alerts FOR SELECT
    USING (public.is_parent_of_child(child_id));

CREATE POLICY "alerts_parent_update" ON public.alerts FOR UPDATE
    USING (public.is_parent_of_child(child_id));

CREATE POLICY "alerts_child_insert" ON public.alerts FOR INSERT
    WITH CHECK (auth.role() = 'authenticated');

-- ============================================================================
-- 6. COMMANDS & CONTROLS (commands, chat, rules)
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.commands (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    child_id UUID NOT NULL REFERENCES public.children(id) ON DELETE CASCADE,
    type TEXT NOT NULL,
    params JSONB DEFAULT '{}'::jsonb,
    status TEXT DEFAULT 'pending',
    created_by UUID REFERENCES auth.users(id),
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ DEFAULT now()
);
ALTER TABLE public.commands ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "commands_parent_all" ON public.commands;
DROP POLICY IF EXISTS "commands_child_select_update" ON public.commands;

CREATE POLICY "commands_parent_all" ON public.commands FOR ALL
    USING (public.is_parent_of_child(child_id));

CREATE POLICY "commands_child_select_update" ON public.commands FOR ALL
    USING (auth.role() = 'authenticated')
    WITH CHECK (auth.role() = 'authenticated');

-- ============================================================================
-- 7. PERFORMANCE INDEXES FOR BOUNDED QUERY OPTIMIZATION
-- ============================================================================
CREATE INDEX IF NOT EXISTS idx_fcm_tokens_user ON public.fcm_device_tokens(user_id, updated_at DESC);
CREATE INDEX IF NOT EXISTS idx_livekit_sessions_created ON public.livekit_sessions(created_by, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_children_parent ON public.children(parent_id);
CREATE INDEX IF NOT EXISTS idx_messages_child_ts ON public.messages(child_id, timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_locations_child_ts ON public.locations(child_id, timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_alerts_child_ts ON public.alerts(child_id, timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_commands_child_status ON public.commands(child_id, status, created_at DESC);

COMMIT;
