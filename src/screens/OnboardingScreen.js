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
} from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';
import { api } from '../services/supabase';
import { storage } from '../services/storage';

export const OnboardingScreen = ({ onComplete }) => {
  const [step, setStep] = useState('splash'); // 'splash' | 'username'
  const [username, setUsername] = useState('');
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

  const handleSubmitUsername = async () => {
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

      // Save to Supabase and Local Storage
      const profile = await api.saveProfile(username);
      await storage.saveProfile(profile);

      setIsChecking(false);
      onComplete(profile);
    } catch (err) {
      console.error(err);
      setErrorMessage('Something went wrong. Please try again.');
      setIsChecking(false);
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

  // 2. Choose Username Screen Mode (matching Video Frame 10s)
  return (
    <KeyboardAvoidingView
      behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
      style={styles.darkContainer}
    >
      <View style={styles.usernameHeader}>
        <TouchableOpacity
          onPress={() => setStep('splash')}
          style={styles.backButton}
        >
          <Text style={styles.backArrow}>‹</Text>
        </TouchableOpacity>
      </View>

      <View style={styles.usernameContent}>
        <Text style={styles.usernameTitle}>Choose a username</Text>

        {/* Input Field with @ icon pill */}
        <View style={styles.inputPill}>
          <Text style={styles.atSymbol}>@</Text>
          <TextInput
            style={styles.textInput}
            value={username}
            onChangeText={handleUsernameChange}
            placeholder=""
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
          onPress={handleSubmitUsername}
          disabled={username.length < 3 || isChecking}
          activeOpacity={0.85}
        >
          {isChecking ? (
            <ActivityIndicator color={colors.white} />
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
    marginTop: 40,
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
});
