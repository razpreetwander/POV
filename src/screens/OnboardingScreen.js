import React, { useState } from 'react';
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  StyleSheet,
  ActivityIndicator,
  KeyboardAvoidingView,
  Platform,
  Linking,
  ScrollView,
} from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';
import { api } from '../services/supabase';
import { storage } from '../services/storage';

export const AVATAR_PRESETS = [
  { id: 'monkey', emoji: '🐵', label: 'Monkey (POV Mascot)' },
  { id: 'cat', emoji: '🐱', label: 'Cool Cat' },
  { id: 'panda', emoji: '🐼', label: 'Panda' },
  { id: 'lion', emoji: '🦁', label: 'Lion' },
  { id: 'fox', emoji: '🦊', label: 'Fox' },
  { id: 'unicorn', emoji: '🦄', label: 'Unicorn' },
  { id: 'bear', emoji: '🐻', label: 'Bear' },
  { id: 'ghost', emoji: '👻', label: 'Ghost' },
  { id: 'lightning', emoji: '⚡', label: 'Lightning' },
];

export const OnboardingScreen = ({ onComplete }) => {
  const [step, setStep] = useState('splash'); // 'splash' | 'username' | 'avatar'
  const [username, setUsername] = useState('');
  const [selectedAvatar, setSelectedAvatar] = useState(AVATAR_PRESETS[0]);
  const [isChecking, setIsChecking] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');

  const handleGetStarted = () => {
    setStep('username');
  };

  const handleUsernameChange = (text) => {
    // Only allow a-z, 0-9, and underscore
    const cleaned = text.toLowerCase().replace(/[^a-z0-9_]/g, '');
    setUsername(cleaned);
    setErrorMessage('');
  };

  const handleUsernameNext = async () => {
    if (!username || username.length < 3) {
      setErrorMessage('Username must be at least 3 characters');
      return;
    }

    setIsChecking(true);
    setErrorMessage('');

    try {
      const isAvailable = await api.checkUsernameAvailable(username);
      if (!isAvailable) {
        setErrorMessage('Username is already taken. Try another!');
        setIsChecking(false);
        return;
      }

      setIsChecking(false);
      // Move to Choose a profile picture step (matching Video Frame 24s)
      setStep('avatar');
    } catch (err) {
      console.error(err);
      setErrorMessage('Something went wrong. Please try again.');
      setIsChecking(false);
    }
  };

  const handleFinishOnboarding = async (avatar = selectedAvatar) => {
    setIsChecking(true);
    try {
      // Save to Supabase and Local Storage
      const profileData = {
        username,
        avatarEmoji: avatar?.emoji || '🐵',
        avatarId: avatar?.id || 'monkey',
      };

      const profile = await api.saveProfile(profileData);
      await storage.saveProfile(profile);

      setIsChecking(false);
      onComplete(profile);
    } catch (err) {
      console.error('Failed saving profile', err);
      // Fallback local save if network is offline
      const fallbackProfile = {
        id: 'local_' + Date.now(),
        username,
        avatarEmoji: avatar?.emoji || '🐵',
      };
      await storage.saveProfile(fallbackProfile);
      setIsChecking(false);
      onComplete(fallbackProfile);
    }
  };

  // 1. Splash Screen Mode
  if (step === 'splash') {
    return (
      <LinearGradient
        colors={['#ff007f', '#ff5e62', '#ff9966']}
        style={styles.splashContainer}
      >
        <View style={styles.splashContent}>
          {/* POV Logo with Border & Shadow (Lilita One / Bubble) */}
          <Text style={styles.splashLogo}>POV</Text>
        </View>

        <View style={styles.splashBottom}>
          <TouchableOpacity
            style={styles.getStartedButton}
            onPress={handleGetStarted}
            activeOpacity={0.85}
          >
            <Text style={styles.getStartedText}>Get Started!</Text>
          </TouchableOpacity>

          <View style={styles.legalNotice}>
            <Text style={styles.legalText}>
              By continuing, you agree to our{' '}
              <Text
                style={styles.legalLink}
                onPress={() => Linking.openURL('https://pov.xsupreme.world')}
              >
                Terms of Use
              </Text>{' '}
              and have read and agreed to our{' '}
              <Text
                style={styles.legalLink}
                onPress={() => Linking.openURL('https://pov.xsupreme.world')}
              >
                Privacy Policy
              </Text>
            </Text>
          </View>
        </View>
      </LinearGradient>
    );
  }

  // 2. Choose Profile Picture Screen (matching Video Frame 24s)
  if (step === 'avatar') {
    return (
      <View style={styles.darkContainer}>
        {/* Top Header with Back and Skip */}
        <View style={styles.avatarHeader}>
          <TouchableOpacity
            onPress={() => setStep('username')}
            style={styles.backButton}
            activeOpacity={0.7}
          >
            <Text style={styles.backArrow}>‹</Text>
          </TouchableOpacity>

          <TouchableOpacity
            onPress={() => handleFinishOnboarding(AVATAR_PRESETS[0])}
            style={styles.skipButton}
            activeOpacity={0.7}
          >
            <Text style={styles.skipText}>skip</Text>
          </TouchableOpacity>
        </View>

        <ScrollView
          contentContainerStyle={styles.avatarScrollContent}
          showsVerticalScrollIndicator={false}
        >
          <Text style={styles.avatarTitle}>Choose a{'\n'}profile picture</Text>

          {/* Currently Selected Avatar Preview */}
          <View style={styles.selectedAvatarWrapper}>
            <View style={styles.selectedAvatarCircle}>
              <Text style={styles.selectedAvatarEmoji}>
                {selectedAvatar.emoji}
              </Text>
            </View>
            <Text style={styles.selectedAvatarName}>{selectedAvatar.label}</Text>
          </View>

          {/* Avatar Presets Grid */}
          <Text style={styles.gridHeading}>Pick your Gen-Z character:</Text>
          <View style={styles.avatarGrid}>
            {AVATAR_PRESETS.map((item) => {
              const isSelected = selectedAvatar.id === item.id;
              return (
                <TouchableOpacity
                  key={item.id}
                  style={[
                    styles.avatarGridItem,
                    isSelected && styles.avatarGridItemSelected,
                  ]}
                  onPress={() => setSelectedAvatar(item)}
                  activeOpacity={0.8}
                >
                  <Text style={styles.gridEmoji}>{item.emoji}</Text>
                </TouchableOpacity>
              );
            })}
          </View>

          {/* Continue Button */}
          <TouchableOpacity
            style={styles.continueButton}
            onPress={() => handleFinishOnboarding(selectedAvatar)}
            disabled={isChecking}
            activeOpacity={0.85}
          >
            {isChecking ? (
              <ActivityIndicator color="#0d1117" />
            ) : (
              <Text style={styles.continueButtonText}>Continue</Text>
            )}
          </TouchableOpacity>
        </ScrollView>
      </View>
    );
  }

  // 3. Choose Username Screen Mode (matching Video Frame 10s)
  return (
    <KeyboardAvoidingView
      behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
      style={styles.darkContainer}
    >
      <View style={styles.usernameHeader}>
        <TouchableOpacity
          onPress={() => setStep('splash')}
          style={styles.backButton}
          activeOpacity={0.7}
        >
          <Text style={styles.backArrow}>‹</Text>
        </TouchableOpacity>
      </View>

      <View style={styles.usernameContent}>
        <Text style={styles.usernameTitle}>What's your{'\n'}Instagram handle?</Text>

        {/* Input Field with @ icon pill */}
        <View style={styles.inputPill}>
          <Text style={styles.atSymbol}>@</Text>
          <TextInput
            style={styles.textInput}
            value={username}
            onChangeText={handleUsernameChange}
            placeholder="username"
            placeholderTextColor="rgba(255, 255, 255, 0.4)"
            autoCapitalize="none"
            autoCorrect={false}
            autoFocus
            maxLength={20}
          />
        </View>

        {errorMessage ? (
          <Text style={styles.errorText}>{errorMessage}</Text>
        ) : (
          <Text style={styles.previewText}>
            pov.xsupreme.world/@{username || 'username'}
          </Text>
        )}

        {/* Continue Button */}
        <TouchableOpacity
          style={[
            styles.continueButton,
            username.length < 3 && styles.continueButtonDisabled,
          ]}
          onPress={handleUsernameNext}
          disabled={username.length < 3 || isChecking}
          activeOpacity={0.85}
        >
          {isChecking ? (
            <ActivityIndicator color="#0d1117" />
          ) : (
            <Text style={styles.continueButtonText}>Continue</Text>
          )}
        </TouchableOpacity>
      </View>
    </KeyboardAvoidingView>
  );
};

const styles = StyleSheet.create({
  splashContainer: {
    flex: 1,
    justifyContent: 'space-between',
    paddingVertical: 48,
    paddingHorizontal: 24,
  },
  splashContent: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  splashLogo: {
    fontFamily: fonts.logo || 'System',
    fontSize: 90,
    fontWeight: '900',
    color: colors.white,
    textShadowColor: 'rgba(0, 0, 0, 0.5)',
    textShadowOffset: { width: 4, height: 4 },
    textShadowRadius: 6,
    letterSpacing: 2,
    transform: [{ rotate: '-4deg' }],
  },
  splashBottom: {
    alignItems: 'center',
    width: '100%',
  },
  getStartedButton: {
    width: '100%',
    height: 64,
    borderRadius: 32,
    backgroundColor: colors.white,
    justifyContent: 'center',
    alignItems: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.25,
    shadowRadius: 8,
    elevation: 6,
  },
  getStartedText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 22,
    fontWeight: '900',
    color: '#111827',
  },
  legalNotice: {
    marginTop: 24,
    paddingHorizontal: 16,
  },
  legalText: {
    fontFamily: fonts.body || 'System',
    fontSize: 13,
    color: 'rgba(255, 255, 255, 0.85)',
    textAlign: 'center',
    lineHeight: 18,
  },
  legalLink: {
    textDecorationLine: 'underline',
    fontWeight: '700',
  },
  darkContainer: {
    flex: 1,
    backgroundColor: '#171e27',
    paddingHorizontal: 24,
    paddingVertical: 36,
  },
  usernameHeader: {
    height: 48,
    justifyContent: 'center',
  },
  avatarHeader: {
    height: 48,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  backButton: {
    width: 44,
    height: 44,
    justifyContent: 'center',
  },
  backArrow: {
    fontSize: 38,
    color: colors.white,
    fontWeight: '300',
  },
  skipButton: {
    paddingHorizontal: 12,
    paddingVertical: 6,
  },
  skipText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 18,
    fontWeight: '700',
    color: 'rgba(255, 255, 255, 0.65)',
  },
  usernameContent: {
    flex: 1,
    alignItems: 'center',
    paddingTop: 40,
  },
  usernameTitle: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 32,
    fontWeight: '900',
    color: colors.white,
    marginBottom: 36,
    textAlign: 'center',
    lineHeight: 38,
  },
  inputPill: {
    width: '100%',
    height: 64,
    borderRadius: 32,
    backgroundColor: 'rgba(255, 255, 255, 0.12)',
    flexDirection: 'row',
    alignItems: 'center',
    paddingHorizontal: 24,
  },
  atSymbol: {
    fontSize: 24,
    color: 'rgba(255, 255, 255, 0.6)',
    fontWeight: '700',
    marginRight: 6,
  },
  textInput: {
    flex: 1,
    height: '100%',
    fontSize: 22,
    fontWeight: '700',
    color: colors.white,
    fontFamily: fonts.graphik || 'System',
  },
  previewText: {
    fontFamily: fonts.body || 'System',
    fontSize: 14,
    color: 'rgba(255, 255, 255, 0.5)',
    marginTop: 12,
  },
  errorText: {
    fontFamily: fonts.body || 'System',
    fontSize: 14,
    color: '#ff4757',
    marginTop: 12,
    fontWeight: '600',
  },
  continueButton: {
    width: '100%',
    height: 64,
    borderRadius: 32,
    backgroundColor: '#8b9bb4',
    justifyContent: 'center',
    alignItems: 'center',
    marginTop: 36,
  },
  continueButtonDisabled: {
    opacity: 0.5,
  },
  continueButtonText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 22,
    fontWeight: '800',
    color: '#0d1117',
  },
  avatarScrollContent: {
    alignItems: 'center',
    paddingTop: 20,
    paddingBottom: 40,
  },
  avatarTitle: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 34,
    fontWeight: '900',
    color: colors.white,
    textAlign: 'center',
    lineHeight: 40,
    marginBottom: 24,
  },
  selectedAvatarWrapper: {
    alignItems: 'center',
    marginBottom: 28,
  },
  selectedAvatarCircle: {
    width: 100,
    height: 100,
    borderRadius: 50,
    backgroundColor: 'rgba(255, 255, 255, 0.15)',
    borderWidth: 3,
    borderColor: '#3b82f6',
    justifyContent: 'center',
    alignItems: 'center',
  },
  selectedAvatarEmoji: {
    fontSize: 54,
  },
  selectedAvatarName: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 15,
    fontWeight: '700',
    color: 'rgba(255, 255, 255, 0.8)',
    marginTop: 10,
  },
  gridHeading: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 15,
    fontWeight: '700',
    color: 'rgba(255, 255, 255, 0.6)',
    alignSelf: 'flex-start',
    marginBottom: 12,
  },
  avatarGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 12,
    justifyContent: 'center',
    marginBottom: 10,
  },
  avatarGridItem: {
    width: 68,
    height: 68,
    borderRadius: 34,
    backgroundColor: 'rgba(255, 255, 255, 0.1)',
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 2,
    borderColor: 'transparent',
  },
  avatarGridItemSelected: {
    borderColor: '#3b82f6',
    backgroundColor: 'rgba(59, 130, 246, 0.25)',
  },
  gridEmoji: {
    fontSize: 32,
  },
});
