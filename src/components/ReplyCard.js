import React, { useState } from 'react';
import {
  View,
  Text,
  TouchableOpacity,
  StyleSheet,
  ActivityIndicator,
  TextInput,
} from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';

const CARD_GRADIENTS = [
  ['#ff007f', '#ff7b00'], // Sunset Neon
  ['#2a2cb0', '#1a8be0'], // POV Signature Blue
  ['#8b5cf6', '#ec4899'], // Cyber Magenta
  ['#10b981', '#06b6d4'], // Mint Cyan
  ['#1e1b4b', '#f59e0b'], // Midnight Gold
];

const CARD_BODY_BGS = ['#181f2a', '#ffffff', '#1d1b4d'];

export const ReplyCard = React.forwardRef(
  (
    {
      message,
      prompt,
      replyText = '',
      onChangeReplyText,
      onSaveLocalReply,
      activeApp = 'instagram',
      isSharing = false,
      onWhoSentThis,
      onReply,
    },
    ref
  ) => {
    const [gradientIndex, setGradientIndex] = useState(0);
    const [bodyBgIndex, setBodyBgIndex] = useState(0);
    const [isEditingReply, setIsEditingReply] = useState(false);

    const handleCycleGradient = () => {
      setGradientIndex((prev) => (prev + 1) % CARD_GRADIENTS.length);
    };

    const handleCycleBodyBg = () => {
      setBodyBgIndex((prev) => (prev + 1) % CARD_BODY_BGS.length);
    };

    const currentGradient = CARD_GRADIENTS[gradientIndex];
    const currentBodyBg = CARD_BODY_BGS[bodyBgIndex];
    const isLightBody = currentBodyBg === '#ffffff';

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
        {/* The Capture Area for Story Share (Question + Answer Card) */}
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

          {/* Bottom Card Body (Anonymous Message + Optional Reply) */}
          <View style={[styles.bodyContainer, { backgroundColor: currentBodyBg }]}>
            <Text
              style={[
                styles.messageContent,
                { color: isLightBody ? '#0f172a' : colors.white },
              ]}
            >
              {message?.content || 'No message content'}
            </Text>

            {!!replyText.trim() && (
              <View
                style={[
                  styles.replyBubble,
                  {
                    backgroundColor: isLightBody
                      ? 'rgba(42, 44, 176, 0.08)'
                      : 'rgba(255, 255, 255, 0.09)',
                  },
                ]}
              >
                <Text
                  style={[
                    styles.replyBubbleLabel,
                    { color: isLightBody ? '#2a2cb0' : '#60a5fa' },
                  ]}
                >
                  MY REPLY
                </Text>
                <Text
                  style={[
                    styles.replyBubbleText,
                    { color: isLightBody ? '#1e293b' : '#f8fafc' },
                  ]}
                >
                  {replyText.trim()}
                </Text>
              </View>
            )}
          </View>
        </View>

        {/* Small Accessory Buttons (Gradient Color Wheel, Card Theme, Write Answer) */}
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
            onPress={handleCycleBodyBg}
            activeOpacity={0.7}
          >
            <Text style={styles.accessoryEmoji}>🌓</Text>
          </TouchableOpacity>
          <TouchableOpacity
            style={[
              styles.accessoryCircle,
              isEditingReply && styles.accessoryCircleActive,
            ]}
            onPress={() => setIsEditingReply((prev) => !prev)}
            activeOpacity={0.7}
          >
            <Text style={styles.accessoryEmoji}>✍️</Text>
          </TouchableOpacity>
        </View>

        {/* Reply Composer (Save locally or attach to Story Card) */}
        {(isEditingReply || !!replyText.trim()) && (
          <View style={styles.replyComposer}>
            <TextInput
              style={styles.replyInput}
              value={replyText}
              onChangeText={onChangeReplyText}
              placeholder="Write your reply here..."
              placeholderTextColor="rgba(255,255,255,0.4)"
              multiline
              maxLength={240}
            />
            <TouchableOpacity
              style={styles.savePrivateBtn}
              onPress={onSaveLocalReply}
              activeOpacity={0.8}
            >
              <Text style={styles.savePrivateText}>Save reply</Text>
            </TouchableOpacity>
          </View>
        )}

        {/* Who Sent This Button -> Opens POV PRO Paywall */}
        <TouchableOpacity
          style={styles.whoSentButton}
          onPress={onWhoSentThis}
          activeOpacity={0.85}
        >
          <Text style={styles.whoSentText}>Who sent this 👀</Text>
        </TouchableOpacity>

        {/* Story Reply Button (With Loading Spinner) */}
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
              <Text style={styles.replyButtonText}>reply on story</Text>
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
    paddingVertical: 28,
    paddingHorizontal: 24,
    alignItems: 'center',
    justifyContent: 'center',
    borderTopLeftRadius: 36,
    borderTopRightRadius: 36,
  },
  headerText: {
    fontFamily: fonts.heading || 'System',
    fontSize: 24,
    fontWeight: '900',
    color: colors.white,
    textAlign: 'center',
    lineHeight: 30,
    textTransform: 'lowercase',
  },
  bodyContainer: {
    paddingVertical: 36,
    paddingHorizontal: 24,
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#181f2a',
    minHeight: 130,
  },
  messageContent: {
    fontFamily: fonts.heading || 'System',
    fontSize: 23,
    fontWeight: '700',
    color: colors.white,
    textAlign: 'center',
    lineHeight: 30,
  },
  replyBubble: {
    marginTop: 18,
    width: '100%',
    borderRadius: 18,
    paddingVertical: 12,
    paddingHorizontal: 14,
  },
  replyBubbleLabel: {
    fontFamily: fonts.heading || 'System',
    fontSize: 11,
    fontWeight: '900',
    letterSpacing: 1,
    marginBottom: 4,
    textAlign: 'center',
  },
  replyBubbleText: {
    fontFamily: fonts.heading || 'System',
    fontSize: 17,
    fontWeight: '700',
    textAlign: 'center',
    lineHeight: 22,
  },
  accessoriesRow: {
    flexDirection: 'row',
    justifyContent: 'center',
    gap: 16,
    marginVertical: 16,
  },
  accessoryCircle: {
    width: 46,
    height: 46,
    borderRadius: 23,
    backgroundColor: 'rgba(255, 255, 255, 0.1)',
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 1.5,
    borderColor: 'transparent',
  },
  accessoryCircleActive: {
    borderColor: '#3b82f6',
    backgroundColor: 'rgba(59, 130, 246, 0.25)',
  },
  accessoryEmoji: {
    fontSize: 22,
  },
  replyComposer: {
    width: '88%',
    backgroundColor: '#1a2230',
    borderRadius: 20,
    padding: 12,
    marginBottom: 14,
    borderWidth: 1,
    borderColor: 'rgba(255,255,255,0.12)',
  },
  replyInput: {
    color: colors.white,
    fontFamily: fonts.body || 'System',
    fontSize: 16,
    minHeight: 54,
    textAlignVertical: 'top',
  },
  savePrivateBtn: {
    alignSelf: 'flex-end',
    backgroundColor: '#2a2cb0',
    paddingVertical: 8,
    paddingHorizontal: 16,
    borderRadius: 14,
    marginTop: 8,
  },
  savePrivateText: {
    color: colors.white,
    fontWeight: '800',
    fontSize: 13,
  },
  whoSentButton: {
    width: '88%',
    height: 58,
    borderRadius: 29,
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
    fontFamily: fonts.heading || 'System',
    fontSize: 19,
    fontWeight: '800',
    color: colors.white,
  },
  replyButton: {
    width: '88%',
    height: 58,
    borderRadius: 29,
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
    fontFamily: fonts.heading || 'System',
    fontSize: 19,
    fontWeight: '800',
    color: colors.white,
  },
});
