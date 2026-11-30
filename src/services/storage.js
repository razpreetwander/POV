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
      return data ? JSON.parse(data) : [];
    } catch (e) {
      console.error('Failed getting messages', e);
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
