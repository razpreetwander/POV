import React, { useState, useEffect } from 'react';
import { StyleSheet, View, ActivityIndicator } from 'react-native';
import { StatusBar } from 'expo-status-bar';
import { SafeAreaProvider, SafeAreaView } from 'react-native-safe-area-context';
import * as Font from 'expo-font';

import { colors } from './src/theme/colors';
import { storage } from './src/services/storage';

// Screens
import { OnboardingScreen } from './src/screens/OnboardingScreen';
import { PlayScreen } from './src/screens/PlayScreen';
import { InboxScreen } from './src/screens/InboxScreen';
import { MessageDetailScreen } from './src/screens/MessageDetailScreen';
import { SettingsScreen } from './src/screens/SettingsScreen';

export default function App() {
  const [fontsLoaded, setFontsLoaded] = useState(false);
  const [user, setUser] = useState(null);
  const [isLoading, setIsLoading] = useState(true);

  // Navigation states: 'play' | 'inbox' | 'detail' | 'settings'
  const [currentScreen, setCurrentScreen] = useState('play');
  const [selectedMessage, setSelectedMessage] = useState(null);
  const [unreadCount, setUnreadCount] = useState(0);

  // 1. Load Custom Fonts & Stored User Profile
  useEffect(() => {
    async function prepare() {
      try {
        // Load fonts extracted from assets
        await Font.loadAsync({
          'PixelifySans-Regular': require('./assets/fonts/PixelifySans-Regular.ttf'),
          'LilitaOne-Regular': require('./assets/fonts/LilitaOne-Regular.ttf'),
          'Inter-Variable': require('./assets/fonts/Inter-Variable.ttf'),
          'Graphik-Bold': require('./assets/fonts/Graphik-Bold.ttf'),
          'GasoekOne-Regular': require('./assets/fonts/GasoekOne-Regular.ttf'),
        }).catch((err) => {
          console.warn('Non-blocking font load warning:', err.message);
        });

        // Load cached user profile
        const savedProfile = await storage.getProfile();
        if (savedProfile?.username) {
          setUser(savedProfile);
        }

        // Check unread messages count
        const messages = await storage.getMessages();
        const unread = messages.filter((m) => !m.is_read).length;
        setUnreadCount(unread);
      } catch (e) {
        console.warn('Init error:', e);
      } finally {
        setFontsLoaded(true);
        setIsLoading(false);
      }
    }

    prepare();
  }, []);

  // Handler when user finishes onboarding
  const handleOnboardingComplete = (newProfile) => {
    setUser(newProfile);
    setCurrentScreen('play');
  };

  // Handler when user selects a message to view
  const handleSelectMessage = (message) => {
    setSelectedMessage(message);
    setCurrentScreen('detail');
  };

  // Handler when a message is deleted from detail view
  const handleMessageDeleted = (deletedId) => {
    // Return to inbox
    setCurrentScreen('inbox');
  };

  // Handler for logout / account delete
  const handleLogout = async () => {
    await storage.clearProfile();
    setUser(null);
    setCurrentScreen('play');
  };

  if (isLoading) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#ff007f" />
      </View>
    );
  }

  // Not logged in -> Show Onboarding / Username Registration
  if (!user) {
    return (
      <SafeAreaProvider>
        <StatusBar style="light" />
        <OnboardingScreen onComplete={handleOnboardingComplete} />
      </SafeAreaProvider>
    );
  }

  // Main App Navigation
  return (
    <SafeAreaProvider>
      <StatusBar style="light" />
      <SafeAreaView style={styles.appContainer} edges={['top', 'left', 'right']}>
        {currentScreen === 'play' && (
          <PlayScreen
            user={user}
            onTabChange={(tab) => setCurrentScreen(tab)}
            onOpenSettings={() => setCurrentScreen('settings')}
            unreadCount={unreadCount}
          />
        )}

        {currentScreen === 'inbox' && (
          <InboxScreen
            user={user}
            onTabChange={(tab) => setCurrentScreen(tab)}
            onOpenSettings={() => setCurrentScreen('settings')}
            onSelectMessage={handleSelectMessage}
            unreadCount={unreadCount}
          />
        )}

        {currentScreen === 'detail' && selectedMessage && (
          <MessageDetailScreen
            message={selectedMessage}
            onBack={() => setCurrentScreen('inbox')}
            onMessageDeleted={handleMessageDeleted}
          />
        )}

        {currentScreen === 'settings' && (
          <SettingsScreen
            user={user}
            onBack={() => setCurrentScreen('play')}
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
