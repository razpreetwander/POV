import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  TouchableOpacity,
  StyleSheet,
  ScrollView,
  RefreshControl,
} from 'react-native';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';
import { Header } from '../components/Header';
import { EmptyInbox } from '../components/EmptyInbox';
import { MessageItem } from '../components/MessageItem';
import { ProfileModal } from '../components/ProfileModal';
import { ProModal } from '../components/ProModal';
import { api } from '../services/supabase';
import { storage } from '../services/storage';

export const InboxScreen = ({
  user,
  onTabChange,
  onOpenSettings,
  onSelectMessage,
  onUpdateUser,
  onMessagesChanged,
  unreadCount = 0,
}) => {
  const [messages, setMessages] = useState([]);
  const [isRefreshing, setIsRefreshing] = useState(false);
  const [isProfileModalVisible, setIsProfileModalVisible] = useState(false);
  const [isProModalVisible, setIsProModalVisible] = useState(false);

  // Load messages from local cache and sync with Supabase
  const loadMessages = async () => {
    const cached = await storage.getMessages();
    if (cached && cached.length > 0) {
      setMessages(cached);
      if (onMessagesChanged) onMessagesChanged(cached);
    }

    if (user?.username) {
      const remote = await api.fetchMessages(user.username);
      if (remote && remote.length > 0) {
        setMessages(remote);
        await storage.saveMessages(remote);
        if (onMessagesChanged) onMessagesChanged(remote);
      }
    }
  };

  useEffect(() => {
    loadMessages();

    let subscription = null;
    if (user?.username) {
      subscription = api.subscribeToMessages(user.username, (newMsg) => {
        setMessages((prev) => {
          const updated = [newMsg, ...prev];
          storage.saveMessages(updated);
          if (onMessagesChanged) onMessagesChanged(updated);
          return updated;
        });
      });
    }

    return () => {
      if (subscription?.unsubscribe) {
        subscription.unsubscribe();
      }
    };
  }, [user?.username]);

  const handleRefresh = async () => {
    setIsRefreshing(true);
    await loadMessages();
    setIsRefreshing(false);
  };

  const handleOpenMessage = async (msg) => {
    if (!msg.is_read) {
      const updated = await storage.markMessageRead(msg.id);
      if (updated.length > 0) {
        setMessages(updated);
        if (onMessagesChanged) onMessagesChanged(updated);
      }
    }
    onSelectMessage({ ...msg, is_read: true });
  };

  const handleUpdateAvatar = (emoji, id) => {
    if (!onUpdateUser) return;
    onUpdateUser({
      avatarEmoji: emoji,
      avatarId: id,
      checklist: {
        ...(user?.checklist || {}),
        photoAdded: true,
      },
    });
  };

  const handleToggleChecklistItem = (key, val = true) => {
    if (!onUpdateUser) return;
    onUpdateUser({
      checklist: {
        ...(user?.checklist || {}),
        [key]: val,
      },
    });
  };

  return (
    <View style={styles.container}>
      <Header
        activeTab="inbox"
        onTabChange={onTabChange}
        onOpenSettings={onOpenSettings}
        onOpenProfile={() => setIsProfileModalVisible(true)}
        avatarEmoji={user?.avatarEmoji || '🐵'}
        unreadCount={unreadCount}
      />

      {messages.length === 0 ? (
        <EmptyInbox onGetMessages={() => onTabChange('play')} />
      ) : (
        <View style={styles.contentWrapper}>
          <ScrollView
            style={styles.messagesList}
            contentContainerStyle={styles.scrollPadding}
            refreshControl={
              <RefreshControl
                refreshing={isRefreshing}
                onRefresh={handleRefresh}
                tintColor={colors.white}
              />
            }
          >
            {messages.map((msg) => (
              <MessageItem
                key={msg.id}
                message={msg}
                onPress={() => handleOpenMessage(msg)}
              />
            ))}
          </ScrollView>

          {/* Bottom Floating "Who sent these? 👀" Button -> Opens POV PRO Paywall */}
          <View style={styles.bottomBar}>
            <TouchableOpacity
              style={styles.whoSentButton}
              onPress={() => setIsProModalVisible(true)}
              activeOpacity={0.85}
            >
              <Text style={styles.whoSentText}>Who sent these? 👀</Text>
            </TouchableOpacity>
          </View>
        </View>
      )}

      {/* Profile Checklist Modal */}
      <ProfileModal
        visible={isProfileModalVisible}
        onClose={() => setIsProfileModalVisible(false)}
        username={user?.username}
        avatarEmoji={user?.avatarEmoji || '🐵'}
        checklist={user?.checklist}
        onSelectGameMode={() => onTabChange('play')}
        onUpdateAvatar={handleUpdateAvatar}
        onToggleChecklistItem={handleToggleChecklistItem}
        onGoToInbox={() => setIsProfileModalVisible(false)}
      />

      {/* POV PRO Paywall Modal */}
      <ProModal
        visible={isProModalVisible}
        onClose={() => setIsProModalVisible(false)}
      />
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#121822',
  },
  contentWrapper: {
    flex: 1,
    justifyContent: 'space-between',
  },
  messagesList: {
    flex: 1,
  },
  scrollPadding: {
    paddingVertical: 14,
    paddingBottom: 90,
  },
  bottomBar: {
    position: 'absolute',
    bottom: 0,
    left: 0,
    right: 0,
    paddingVertical: 16,
    paddingHorizontal: 20,
    backgroundColor: '#121822',
    alignItems: 'center',
  },
  whoSentButton: {
    width: '100%',
    maxWidth: 340,
    height: 58,
    borderRadius: 29,
    backgroundColor: '#ff3366',
    justifyContent: 'center',
    alignItems: 'center',
    shadowColor: '#ff3366',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.3,
    shadowRadius: 8,
    elevation: 6,
  },
  whoSentText: {
    fontFamily: fonts.heading || 'System',
    fontSize: 20,
    fontWeight: '800',
    color: colors.white,
  },
});
