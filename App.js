import React, { useState, useEffect } from 'react';
import { StyleSheet, View, ActivityIndicator } from 'react-native';
import { StatusBar } from 'expo-status-bar';
import { SafeAreaProvider, SafeAreaView } from 'react-native-safe-area-context';
import * as Font from 'expo-font';

import { storage } from './src/services/storage';

// Screens
import { OnboardingScreen } from './src/screens/OnboardingScreen';
import { PlayScreen } from './src/screens/PlayScreen';
import { InboxScreen } from './src/screens/InboxScreen';
import { MessageDetailScreen } from './src/screens/MessageDetailScreen';
import { SettingsScreen } from './src/screens/SettingsScreen';

export default function App() {
  const [user, setUser] = useState(null);
  const [isLoading, setIsLoading] = useState(true);

  // Navigation states: 'play' | 'inbox' | 'detail' | 'settings'
  const [currentScreen, setCurrentScreen] = useState('play');
  const [previousTab, setPreviousTab] = useState('play');
  const [selectedMessage, setSelectedMessage] = useState(null);
  const [unreadCount, setUnreadCount] = useState(0);

  // 1. Load Custom Fonts & Stored User Profile
  useEffect(() => {
    async function prepare() {
      try {
        await Font.loadAsync({
          'PixelifySans-Regular': require('./assets/fonts/PixelifySans-Regular.ttf'),
          'LilitaOne-Regular': require('./assets/fonts/LilitaOne-Regular.ttf'),
          'Inter-Variable': require('./assets/fonts/Inter-Variable.ttf'),
          'GasoekOne-Regular': require('./assets/fonts/GasoekOne-Regular.ttf'),
        }).catch((err) => {
          console.warn('Non-blocking font load warning:', err.message);
        });

        const savedProfile = await storage.getProfile();
        if (savedProfile?.username) {
          setUser(savedProfile);
        }

        const messages = await storage.getMessages();
        setUnreadCount(messages.filter((m) => !m.is_read).length);
      } catch (e) {
        console.warn('Init error:', e);
      } finally {
        setIsLoading(false);
      }
    }

    prepare();
  }, []);

  const handleOnboardingComplete = (newProfile) => {
    setUser(newProfile);
    setCurrentScreen('play');
    setPreviousTab('play');
  };

  const handleUpdateUser = async (patch) => {
    setUser((prev) => {
      const next = { ...(prev || {}), ...patch };
      storage.saveProfile(next);
      return next;
    });
  };

  const handleMessagesChanged = (messagesList) => {
    setUnreadCount(messagesList.filter((m) => !m.is_read).length);
  };

  const handleTabChange = (tab) => {
    setPreviousTab(tab);
    setCurrentScreen(tab);
  };

  const handleOpenSettings = () => {
    if (currentScreen === 'play' || currentScreen === 'inbox') {
      setPreviousTab(currentScreen);
    }
    setCurrentScreen('settings');
  };

  const handleSelectMessage = (message) => {
    setSelectedMessage(message);
    setCurrentScreen('detail');
  };

  const handleMessageDeleted = async () => {
    const messages = await storage.getMessages();
    handleMessagesChanged(messages);
    setCurrentScreen('inbox');
  };

  const handleMessageReplied = async () => {
    handleUpdateUser({
      checklist: {
        ...(user?.checklist || {}),
        replied: true,
      },
    });
    const messages = await storage.getMessages();
    handleMessagesChanged(messages);
  };

  const handleLogout = async () => {
    await storage.clearProfile();
    setUser(null);
    setCurrentScreen('play');
    setPreviousTab('play');
  };

  if (isLoading) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#1a8be0" />
      </View>
    );
  }

  // Not logged in -> Show Onboarding / Username Registration / Avatar Picker
  if (!user) {
    return (
      <SafeAreaProvider>
        <StatusBar style="light" />
        <OnboardingScreen onComplete={handleOnboardingComplete} />
      </SafeAreaProvider>
    );
  }

  return (
    <SafeAreaProvider>
      <StatusBar style="light" />
      <SafeAreaView style={styles.appContainer} edges={['top', 'left', 'right']}>
        {currentScreen === 'play' && (
          <PlayScreen
            user={user}
            onTabChange={handleTabChange}
            onOpenSettings={handleOpenSettings}
            onUpdateUser={handleUpdateUser}
            unreadCount={unreadCount}
          />
        )}

        {currentScreen === 'inbox' && (
          <InboxScreen
            user={user}
            onTabChange={handleTabChange}
            onOpenSettings={handleOpenSettings}
            onSelectMessage={handleSelectMessage}
            onUpdateUser={handleUpdateUser}
            onMessagesChanged={handleMessagesChanged}
            unreadCount={unreadCount}
          />
        )}

        {currentScreen === 'detail' && selectedMessage && (
          <MessageDetailScreen
            message={selectedMessage}
            onBack={() => setCurrentScreen('inbox')}
            onMessageDeleted={handleMessageDeleted}
            onMessageReplied={handleMessageReplied}
          />
        )}

        {currentScreen === 'settings' && (
          <SettingsScreen
            user={user}
            onBack={() => setCurrentScreen(previousTab)}
            onLogout={handleLogout}
          />
        )}
      </SafeAreaView>
    </SafeAreaProvider>
  );
}

const styles = StyleSheet.create({
  loadingContainer: {
    flex: 1,
    backgroundColor: '#121822',
    justifyContent: 'center',
    alignItems: 'center',
  },
  appContainer: {
    flex: 1,
    backgroundColor: '#121822',
  },
});
