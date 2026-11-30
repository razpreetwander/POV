import AsyncStorage from '@react-native-async-storage/async-storage';

const KEYS = {
  USER_PROFILE: '@pov_user_profile',
  MESSAGES: '@pov_cached_messages',
  BLOCKED_SENDERS: '@pov_blocked_senders',
  SETTINGS: '@pov_user_settings',
};

export const storage = {
  // User Profile
  async saveProfile(profile) {
    try {
      await AsyncStorage.setItem(KEYS.USER_PROFILE, JSON.stringify(profile));
    } catch (e) {
      console.error('Failed saving profile', e);
    }
  },

  async getProfile() {
    try {
      const data = await AsyncStorage.getItem(KEYS.USER_PROFILE);
      return data ? JSON.parse(data) : null;
    } catch (e) {
      console.error('Failed getting profile', e);
      return null;
    }
  },

  async clearProfile() {
    try {
      await AsyncStorage.removeItem(KEYS.USER_PROFILE);
    } catch (e) {
      console.error('Failed clearing profile', e);
    }
  },

  // Messages (Local storage / Offline cache)
  async saveMessages(messages) {
    try {
      await AsyncStorage.setItem(KEYS.MESSAGES, JSON.stringify(messages));
    } catch (e) {
      console.error('Failed saving messages', e);
    }
  },

  async getMessages() {
    try {
      const data = await AsyncStorage.getItem(KEYS.MESSAGES);
      if (data) {
        return JSON.parse(data);
      }
      // Initial sample messages for first launch
      const initial = [
        {
          id: 'msg_sample_1',
          content: 'Tere sath sab thik hai na?',
          prompt_text: 'send me anonymous messages!',
          created_at: new Date(Date.now() - 1000 * 60 * 15).toISOString(),
          is_read: false,
          sender_ip_hash: 'sample_hash_1',
          reply_text: null,
        },
        {
          id: 'msg_sample_2',
          content: 'i secretly admire your style so much 😭',
          prompt_text: 'what is your honest pov of me?',
          created_at: new Date(Date.now() - 1000 * 60 * 60).toISOString(),
          is_read: false,
          sender_ip_hash: 'sample_hash_2',
          reply_text: null,
        },
        {
          id: 'msg_sample_3',
          content: 'drop your lockscreen wallpaper 👀',
          prompt_text: 'send me confessions!',
          created_at: new Date(Date.now() - 1000 * 60 * 60 * 3).toISOString(),
          is_read: true,
          sender_ip_hash: 'sample_hash_3',
          reply_text: null,
        },
      ];
      await this.saveMessages(initial);
      return initial;
    } catch (e) {
      console.error('Failed getting messages', e);
      return [];
    }
  },

  async markMessageRead(messageId) {
    try {
      const messages = await this.getMessages();
      const updated = messages.map((m) =>
        m.id === messageId ? { ...m, is_read: true } : m
      );
      await this.saveMessages(updated);
      return updated;
    } catch (e) {
      console.error('Failed marking message read', e);
      return [];
    }
  },

  async saveMessageReply(messageId, replyText) {
    try {
      const messages = await this.getMessages();
      const updated = messages.map((m) =>
        m.id === messageId
          ? { ...m, is_read: true, reply_text: replyText, replied_at: new Date().toISOString() }
          : m
      );
      await this.saveMessages(updated);
      return updated;
    } catch (e) {
      console.error('Failed saving message reply', e);
      return [];
    }
  },

  async deleteMessage(messageId) {
    try {
      const messages = await this.getMessages();
      const filtered = messages.filter((m) => m.id !== messageId);
      await this.saveMessages(filtered);
      return filtered;
    } catch (e) {
      console.error('Failed deleting message', e);
      return [];
    }
  },

  // Blocked Senders
  async blockSender(senderHash) {
    try {
      const blocked = await this.getBlockedSenders();
      if (!blocked.includes(senderHash)) {
        blocked.push(senderHash);
        await AsyncStorage.setItem(KEYS.BLOCKED_SENDERS, JSON.stringify(blocked));
      }
      return blocked;
    } catch (e) {
      console.error('Failed blocking sender', e);
      return [];
    }
  },

  async unblockSender(senderHash) {
    try {
      const blocked = await this.getBlockedSenders();
      const filtered = blocked.filter((h) => h !== senderHash);
      await AsyncStorage.setItem(KEYS.BLOCKED_SENDERS, JSON.stringify(filtered));
      return filtered;
    } catch (e) {
      console.error('Failed unblocking sender', e);
      return [];
    }
  },

  async getBlockedSenders() {
    try {
      const data = await AsyncStorage.getItem(KEYS.BLOCKED_SENDERS);
      return data ? JSON.parse(data) : [];
    } catch (e) {
      console.error('Failed getting blocked senders', e);
      return [];
    }
  },

  // Settings
  async saveSettings(settings) {
    try {
      await AsyncStorage.setItem(KEYS.SETTINGS, JSON.stringify(settings));
    } catch (e) {
      console.error('Failed saving settings', e);
    }
  },

  async getSettings() {
    try {
      const data = await AsyncStorage.getItem(KEYS.SETTINGS);
      return data ? JSON.parse(data) : { notifications: true };
    } catch (e) {
      return { notifications: true };
    }
  },
};
