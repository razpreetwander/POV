import { createClient } from '@supabase/supabase-js';

// Configure with your project's Supabase credentials
const SUPABASE_URL = process.env.EXPO_PUBLIC_SUPABASE_URL || 'https://your-project.supabase.co';
const SUPABASE_ANON_KEY = process.env.EXPO_PUBLIC_SUPABASE_ANON_KEY || 'your-anon-key';

export const isSupabaseConfigured = () => {
  return (
    SUPABASE_URL !== 'https://your-project.supabase.co' &&
    SUPABASE_ANON_KEY !== 'your-anon-key'
  );
};

export const supabase = createClient(SUPABASE_URL, SUPABASE_ANON_KEY, {
  auth: {
    persistSession: true,
    autoRefreshToken: true,
  },
});

export const api = {
  // Check if username is available (a-z, 0-9, _)
  async checkUsernameAvailable(username) {
    if (!username || username.length < 3) return false;
    const normalized = username.toLowerCase().trim();
    if (!isSupabaseConfigured()) {
      return !['admin', 'pov', 'official', 'support', 'root'].includes(normalized);
    }

    try {
      const { data, error } = await supabase
        .from('profiles')
        .select('username')
        .eq('username', normalized)
        .maybeSingle();

      if (error) throw error;
      return !data;
    } catch (err) {
      console.warn('Supabase check error, fallback to allowed:', err.message);
      return true;
    }
  },

  // Create or update profile (supports object or positional params)
  async saveProfile(profileOrUsername, avatarUrl = null, fcmToken = null) {
    const isObj = typeof profileOrUsername === 'object' && profileOrUsername !== null;
    const rawUsername = isObj ? profileOrUsername.username : profileOrUsername;
    const cleanUsername = (rawUsername || 'user').toLowerCase().trim();
    const avatarEmoji = isObj ? (profileOrUsername.avatarEmoji || '🐵') : '🐵';
    const avatarId = isObj ? (profileOrUsername.avatarId || 'monkey') : 'monkey';

    const profile = {
      id: cleanUsername,
      username: cleanUsername,
      avatar_url: isObj ? (profileOrUsername.avatarUrl || avatarEmoji) : (avatarUrl || avatarEmoji),
      fcm_token: isObj ? (profileOrUsername.fcmToken || null) : fcmToken,
      updated_at: new Date().toISOString(),
    };

    const clientProfile = {
      ...profile,
      avatarEmoji,
      avatarId,
      checklist: (isObj && profileOrUsername.checklist) || {
        photoAdded: avatarId !== 'monkey',
        linkShared: false,
        replied: false,
        instaBioAdded: false,
        confessionShared: false,
      },
    };

    if (!isSupabaseConfigured()) {
      return clientProfile;
    }

    try {
      const { data, error } = await supabase
        .from('profiles')
        .upsert(profile, { onConflict: 'username' })
        .select()
        .single();

      if (error) throw error;
      return { ...clientProfile, ...data };
    } catch (err) {
      console.warn('Failed saving profile to Supabase:', err.message);
      return clientProfile;
    }
  },

  // Fetch inbox messages
  async fetchMessages(username) {
    if (!isSupabaseConfigured()) {
      return [];
    }

    try {
      const { data, error } = await supabase
        .from('messages')
        .select('*')
        .eq('recipient_id', username.toLowerCase())
        .order('created_at', { ascending: false });

      if (error) throw error;
      return data || [];
    } catch (err) {
      console.warn('Failed fetching messages from Supabase:', err.message);
      return [];
    }
  },

  // Realtime subscription for instant new messages
  subscribeToMessages(username, onNewMessage) {
    if (!isSupabaseConfigured()) {
      return { unsubscribe: () => {} };
    }

    const channel = supabase
      .channel(`inbox:${username.toLowerCase()}`)
      .on(
        'postgres_changes',
        {
          event: 'INSERT',
          schema: 'public',
          table: 'messages',
          filter: `recipient_id=eq.${username.toLowerCase()}`,
        },
        (payload) => {
          if (payload.new) {
            onNewMessage(payload.new);
          }
        }
      )
      .subscribe();

    return {
      unsubscribe: () => {
        supabase.removeChannel(channel);
      },
    };
  },

  // Report message (Google Play safety requirement)
  async reportMessage(messageId, reason) {
    if (!isSupabaseConfigured()) {
      return { success: true };
    }

    try {
      await supabase.from('reports').insert({
        message_id: messageId,
        reason: reason,
        created_at: new Date().toISOString(),
      });
      return { success: true };
    } catch (e) {
      console.error('Report error:', e);
      return { success: false, error: e };
    }
  },

  // Block sender (IP Hash block)
  async blockSender(username, senderIpHash) {
    if (!isSupabaseConfigured()) {
      return { success: true };
    }

    try {
      await supabase.from('blocked_senders').insert({
        user_id: username.toLowerCase(),
        sender_ip_hash: senderIpHash,
      });
      return { success: true };
    } catch (e) {
      console.error('Block error:', e);
      return { success: false, error: e };
    }
  },
};
