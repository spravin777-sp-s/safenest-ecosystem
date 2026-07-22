-- Migration: SafeNest Data-Wiring Base Schema
-- Description: Sets up FCM device tokens, LiveKit room logs, and Row Level Security (RLS) policies

CREATE TABLE IF NOT EXISTS public.fcm_device_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    device_id TEXT NOT NULL,
    fcm_token TEXT NOT NULL,
    platform TEXT CHECK (platform IN ('android', 'ios', 'web')),
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ DEFAULT now(),
    UNIQUE(user_id, device_id)
);

ALTER TABLE public.fcm_device_tokens ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can manage their own FCM tokens"
    ON public.fcm_device_tokens
    FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

CREATE TABLE IF NOT EXISTS public.livekit_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    room_name TEXT NOT NULL,
    created_by UUID REFERENCES auth.users(id) ON DELETE SET NULL,
    status TEXT DEFAULT 'active',
    created_at TIMESTAMPTZ DEFAULT now()
);

ALTER TABLE public.livekit_sessions ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Authenticated users can view room sessions"
    ON public.livekit_sessions
    FOR SELECT
    USING (auth.role() = 'authenticated');
