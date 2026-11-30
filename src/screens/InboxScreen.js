import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  TouchableOpacity,
  StyleSheet,
  ScrollView,
  RefreshControl,
  Alert,
} from 'react-native';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';
import { Header } from '../components/Header';
import { EmptyInbox } from '../components/EmptyInbox';
import { MessageItem } from '../components/MessageItem';
import { api } from '../services/supabase';
import { storage } from '../services/storage';

export const InboxScreen = ({
  user,
  onTabChange,
  onOpenSettings,
  onSelectMessage,
  unreadCount = 0,
}) => {
  const [messages, setMessages] = useState([]);
  const [isRefreshing, setIsRefreshing] = useState(false);

  // Load messages from local cache and sync with Supabase
  const loadMessages = async () => {
    // 1. Load locally cached messages first
    const cached = await storage.getMessages();
    if (cached && cached.length > 0) {
      setMessages(cached);
    }

    // 2. Fetch latest from Supabase if configured
    if (user?.username) {
      const remote = await api.fetchMessages(user.username);
      if (remote && remote.length > 0) {
        setMessages(remote);
        await storage.saveMessages(remote);
      }
    }
  };

  useEffect(() => {
    loadMessages();

    // Setup Supabase Realtime subscription
    let subscription = null;
    if (user?.username) {
      subscription = api.subscribeToMessages(user.username, (newMsg) => {
        setMessages((prev) => {
          const updated = [newMsg, ...prev];
          storage.saveMessages(updated);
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

  const handleWhoSentThese = () => {
    Alert.alert(
      'Who sent these? 👀',
      'POV messages are 100% anonymous! Reveal features & viewer hints will be unlocked in PRO mode.',
      [{ text: 'Got it!' }]
    );
  };

  return (
    <View style={styles.container}>
      <Header
        activeTab="inbox"
        onTabChange={onTabChange}
        onOpenSettings={onOpenSettings}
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
                onPress={() => onSelectMessage(msg)}
              />
            ))}
          </ScrollView>

          {/* Bottom Floating "Who sent these? 👀" Button (Matching Video Frame 91s) */}
          <View style={styles.bottomBar}>
            <TouchableOpacity
              style={styles.whoSentButton}
              onPress={handleWhoSentThese}
              activeOpacity={0.85}
            >
              <Text style={styles.whoSentText}>Who sent these? 👀</Text>
            </TouchableOpacity>
          </View>
        </View>
      )}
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
    fontFamily: fonts.graphik || 'System',
    fontSize: 20,
    fontWeight: '800',
    color: colors.white,
  },
});
