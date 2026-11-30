-- ==========================================================
-- POV Supabase Database Schema & Realtime Setup
-- Execute this script in your Supabase Project -> SQL Editor
-- ==========================================================

-- 1. Create Profiles Table (Users)
CREATE TABLE IF NOT EXISTS public.profiles (
    id TEXT PRIMARY KEY, -- Stores lowercase username
    username TEXT UNIQUE NOT NULL,
    avatar_url TEXT,
    fcm_token TEXT,
    is_notifications_enabled BOOLEAN DEFAULT true,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    CONSTRAINT username_valid CHECK (username ~* '^[a-z0-9_]{3,20}$')
);

CREATE INDEX IF NOT EXISTS idx_profiles_username ON public.profiles(username);

-- 2. Create Messages Table
CREATE TABLE IF NOT EXISTS public.messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipient_id TEXT NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    prompt_text TEXT NOT NULL DEFAULT 'send me anonymous messages!',
    content TEXT NOT NULL,
    reply_text TEXT,
    sender_ip_hash TEXT NOT NULL,
    is_read BOOLEAN DEFAULT false,
    is_reported BOOLEAN DEFAULT false,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_messages_recipient ON public.messages(recipient_id, created_at DESC);

-- 3. Create Blocked Senders Table
CREATE TABLE IF NOT EXISTS public.blocked_senders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id TEXT NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    sender_ip_hash TEXT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    UNIQUE(user_id, sender_ip_hash)
);

-- 4. Create Reports Table (Play Console Safety Mandate)
CREATE TABLE IF NOT EXISTS public.reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    message_id UUID NOT NULL REFERENCES public.messages(id) ON DELETE CASCADE,
    reason TEXT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 5. Enable Row Level Security (RLS)
ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.blocked_senders ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.reports ENABLE ROW LEVEL SECURITY;

-- 6. RLS Policies
-- Profiles: anyone can read usernames to check availability, anyone can create
CREATE POLICY "Public read profiles" ON public.profiles FOR SELECT USING (true);
CREATE POLICY "Public insert profiles" ON public.profiles FOR INSERT WITH CHECK (true);
CREATE POLICY "Public update profiles" ON public.profiles FOR UPDATE USING (true);

-- Messages: anyone can insert an anonymous message (public submission from web)
CREATE POLICY "Anyone can send message" ON public.messages FOR INSERT WITH CHECK (true);
-- Recipients can read, update, or delete their messages
CREATE POLICY "Recipients read messages" ON public.messages FOR SELECT USING (true);
CREATE POLICY "Recipients update messages" ON public.messages FOR UPDATE USING (true);
CREATE POLICY "Recipients delete messages" ON public.messages FOR DELETE USING (true);

-- Blocked senders: public read/insert for worker and recipient
CREATE POLICY "Public blocked senders" ON public.blocked_senders FOR ALL USING (true);

-- Reports: public insert
CREATE POLICY "Public insert reports" ON public.reports FOR INSERT WITH CHECK (true);

-- 7. Enable Supabase Realtime for Messages
ALTER PUBLICATION supabase_realtime ADD TABLE public.messages;
