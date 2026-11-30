import React, { useState } from 'react';
import { View, Text, TouchableOpacity, StyleSheet, ActivityIndicator } from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';

const CARD_GRADIENTS = [
  ['#ff007f', '#ff7b00'], // Sunset Neon
  ['#8b5cf6', '#ec4899'], // Cyber Magenta
  ['#06b6d4', '#3b82f6'], // Ocean Blue
  ['#10b981', '#06b6d4'], // Mint Cyan
  ['#1e1b4b', '#f59e0b'], // Midnight Gold
];

export const ReplyCard = React.forwardRef(
  (
    {
      message,
      prompt,
      activeApp = 'instagram',
      isSharing = false,
      onWhoSentThis,
      onReply,
    },
    ref
  ) => {
    const [gradientIndex, setGradientIndex] = useState(0);

    const handleCycleGradient = () => {
      setGradientIndex((prev) => (prev + 1) % CARD_GRADIENTS.length);
    };

    const currentGradient = CARD_GRADIENTS[gradientIndex];

    const getAppIcon = () => {
      switch (activeApp) {
        case 'snapchat':
          return '👻';
        case 'whatsapp':
          return '💬';
        case 'instagram':
        default:
          return '📸';
      }
    };

    return (
      <View style={styles.container}>
        {/* The Capture Area for Story Share */}
        <View ref={ref} collapsable={false} style={styles.cardContainer}>
          {/* Top Header Card (Gradient) */}
          <LinearGradient
            colors={currentGradient}
            start={{ x: 0, y: 0 }}
            end={{ x: 1, y: 1 }}
            style={styles.headerGradient}
          >
            <Text style={styles.headerText}>
              {prompt || 'send me anonymous messages!'}
            </Text>
          </LinearGradient>

          {/* Bottom Card Body (Dark Surface with Anonymous Message) */}
          <View style={styles.bodyContainer}>
            <Text style={styles.messageContent}>
              {message?.content || 'No message content'}
            </Text>
          </View>
        </View>

        {/* Small Accessory Buttons (Color Wheel & Camera matching Frame 104s) */}
        <View style={styles.accessoriesRow}>
          <TouchableOpacity
            style={styles.accessoryCircle}
            onPress={handleCycleGradient}
            activeOpacity={0.7}
          >
            <Text style={styles.accessoryEmoji}>🎨</Text>
          </TouchableOpacity>
          <TouchableOpacity
            style={styles.accessoryCircle}
            onPress={handleCycleGradient}
            activeOpacity={0.7}
          >
            <Text style={styles.accessoryEmoji}>📷</Text>
          </TouchableOpacity>
        </View>

        {/* Who Sent This Button -> Opens Pro Paywall (Video Frame 108s) */}
        <TouchableOpacity
          style={styles.whoSentButton}
          onPress={onWhoSentThis}
          activeOpacity={0.85}
        >
          <Text style={styles.whoSentText}>Who sent this 👀</Text>
        </TouchableOpacity>

        {/* App Reply Button (With Loading Spinner matching Video Frame 116s) */}
        <TouchableOpacity
          style={styles.replyButton}
          onPress={onReply}
          disabled={isSharing}
          activeOpacity={0.85}
        >
          {isSharing ? (
            <ActivityIndicator color={colors.white} />
          ) : (
            <View style={styles.replyButtonInner}>
              <Text style={styles.appIcon}>{getAppIcon()}</Text>
              <Text style={styles.replyButtonText}>reply</Text>
            </View>
          )}
        </TouchableOpacity>
      </View>
    );
  }
);

const styles = StyleSheet.create({
  container: {
    width: '100%',
    alignItems: 'center',
    paddingHorizontal: 16,
  },
  cardContainer: {
    width: '92%',
    borderRadius: 36,
    overflow: 'hidden',
    backgroundColor: '#151d28',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 10 },
    shadowOpacity: 0.4,
    shadowRadius: 16,
    elevation: 8,
  },
  headerGradient: {
    paddingVertical: 32,
    paddingHorizontal: 24,
    alignItems: 'center',
    justifyContent: 'center',
    borderTopLeftRadius: 36,
    borderTopRightRadius: 36,
  },
  headerText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 26,
    fontWeight: '900',
    color: colors.white,
    textAlign: 'center',
    lineHeight: 32,
    textTransform: 'lowercase',
  },
  bodyContainer: {
    paddingVertical: 44,
    paddingHorizontal: 24,
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#181f2a',
    minHeight: 140,
  },
  messageContent: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 24,
    fontWeight: '700',
    color: colors.white,
    textAlign: 'center',
    lineHeight: 32,
  },
  accessoriesRow: {
    flexDirection: 'row',
    justifyContent: 'center',
    gap: 16,
    marginVertical: 18,
  },
  accessoryCircle: {
    width: 46,
    height: 46,
    borderRadius: 23,
    backgroundColor: 'rgba(255, 255, 255, 0.1)',
    justifyContent: 'center',
    alignItems: 'center',
  },
  accessoryEmoji: {
    fontSize: 22,
  },
  whoSentButton: {
    width: '88%',
    height: 60,
    borderRadius: 30,
    backgroundColor: '#ff3366',
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 12,
    shadowColor: '#ff3366',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.3,
    shadowRadius: 8,
    elevation: 4,
  },
  whoSentText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 20,
    fontWeight: '800',
    color: colors.white,
  },
  replyButton: {
    width: '88%',
    height: 60,
    borderRadius: 30,
    backgroundColor: '#0a0d12',
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 1,
    borderColor: 'rgba(255, 255, 255, 0.15)',
  },
  replyButtonInner: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  appIcon: {
    fontSize: 20,
  },
  replyButtonText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 20,
    fontWeight: '800',
    color: colors.white,
  },
});
