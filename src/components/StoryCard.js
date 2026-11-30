import React from 'react';
import { View, Text, TouchableOpacity, StyleSheet, Image } from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';

export const RANDOM_PROMPTS = [
  'send me anonymous messages!',
  'what is your honest pov of me?',
  'drop your best secret 🤫',
  'what should i never change about me?',
  'be brutally honest: what vibes do i give?',
  'tell me something you never told me irl',
  'describe me in 3 emojis only 🧐',
  'who is your secret crush?',
];

export const StoryCard = React.forwardRef(
  ({ prompt, username, onShufflePrompt, onEditPrompt }, ref) => {
    return (
      <View ref={ref} collapsable={false} style={styles.cardWrapper}>
        <LinearGradient
          colors={['#e0c3fc', '#8ec5fc', '#fbc2eb', '#a6c1ee']}
          start={{ x: 0, y: 0 }}
          end={{ x: 1, y: 1 }}
          style={styles.cardBackground}
        >
          {/* Top Heart Sticker */}
          <Text style={styles.heartSticker}>💖</Text>

          {/* User Avatar Circle */}
          <View style={styles.avatarContainer}>
            <View style={styles.avatarInner}>
              <Text style={styles.avatarEmoji}>🐵</Text>
              <Text style={styles.avatarSubtext}>POV</Text>
            </View>
            <TouchableOpacity
              style={styles.avatarEditPencil}
              onPress={onEditPrompt}
              activeOpacity={0.8}
            >
              <Text style={styles.pencilIcon}>✏️</Text>
            </TouchableOpacity>
          </View>

          {/* Dynamic Card Prompt */}
          <View style={styles.promptContainer}>
            <Text style={styles.promptText}>{prompt || RANDOM_PROMPTS[0]}</Text>
          </View>

          {/* Bottom Card Controls (Shuffle Dice & Edit) */}
          <View style={styles.cardControls}>
            <TouchableOpacity
              style={styles.controlCircle}
              onPress={onShufflePrompt}
              activeOpacity={0.7}
            >
              <Text style={styles.controlIcon}>🎲</Text>
            </TouchableOpacity>
            <TouchableOpacity
              style={styles.controlCircle}
              onPress={onEditPrompt}
              activeOpacity={0.7}
            >
              <Text style={styles.controlIcon}>✏️</Text>
            </TouchableOpacity>
          </View>
        </LinearGradient>
      </View>
    );
  }
);

const styles = StyleSheet.create({
  cardWrapper: {
    width: '90%',
    aspectRatio: 0.85,
    alignSelf: 'center',
    borderRadius: 36,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 12 },
    shadowOpacity: 0.35,
    shadowRadius: 18,
    elevation: 10,
    marginVertical: 12,
  },
  cardBackground: {
    flex: 1,
    borderRadius: 36,
    padding: 24,
    justifyContent: 'space-between',
    alignItems: 'center',
    overflow: 'hidden',
    borderWidth: 2,
    borderColor: 'rgba(255, 255, 255, 0.6)',
  },
  heartSticker: {
    position: 'absolute',
    top: 24,
    right: 28,
    fontSize: 28,
  },
  avatarContainer: {
    marginTop: 10,
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatarInner: {
    width: 90,
    height: 90,
    borderRadius: 45,
    backgroundColor: 'rgba(255, 255, 255, 0.75)',
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 3,
    borderColor: colors.white,
  },
  avatarEmoji: {
    fontSize: 34,
  },
  avatarSubtext: {
    fontFamily: fonts.pixel || 'System',
    fontSize: 10,
    fontWeight: '800',
    color: colors.deep,
    marginTop: -2,
  },
  avatarEditPencil: {
    position: 'absolute',
    bottom: -2,
    right: -4,
    width: 30,
    height: 30,
    borderRadius: 15,
    backgroundColor: colors.white,
    justifyContent: 'center',
    alignItems: 'center',
    elevation: 4,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.2,
  },
  pencilIcon: {
    fontSize: 14,
  },
  promptContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    paddingHorizontal: 12,
  },
  promptText: {
    fontFamily: fonts.gasoek || fonts.logo || 'System',
    fontSize: 34,
    fontWeight: '900',
    textAlign: 'center',
    lineHeight: 40,
    color: '#ff2d55',
    textShadowColor: '#ffeb3b',
    textShadowOffset: { width: 2, height: 2 },
    textShadowRadius: 1,
    textTransform: 'lowercase',
  },
  cardControls: {
    flexDirection: 'row',
    justifyContent: 'flex-end',
    width: '100%',
    gap: 12,
    marginBottom: 4,
  },
  controlCircle: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: 'rgba(0, 0, 0, 0.45)',
    justifyContent: 'center',
    alignItems: 'center',
  },
  controlIcon: {
    fontSize: 18,
  },
});
