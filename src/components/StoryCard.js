import React from 'react';
import { View, Text, TouchableOpacity, StyleSheet } from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';

export const CARD_THEMES = [
  {
    id: 'PUB',
    slug: 'PUB',
    name: 'Holographic Classic',
    gradient: ['#e0c3fc', '#8ec5fc', '#fbc2eb', '#a6c1ee'],
    sticker: '💖',
    defaultPrompt: 'send me anonymous messages!',
    fontFamily: fonts.logo || 'System',
    textColor: '#ff2d55',
    textShadow: { color: '#ffeb3b', width: 2, height: 2 },
  },
  {
    id: 'PIX',
    slug: 'PIX',
    name: 'Pixel Nyan',
    gradient: ['#fff59d', '#ffee58', '#fff176', '#fdd835'],
    sticker: '🐱',
    defaultPrompt: 'send me anonymous messages!',
    fontFamily: fonts.pixel || 'System',
    textColor: '#000000',
    textShadow: null,
  },
  {
    id: 'CONF',
    slug: 'CONF',
    name: 'Confessions',
    gradient: ['#1e1b4b', '#312e81', '#1e293b', '#0f172a'],
    sticker: '🔒',
    defaultPrompt: 'send me confessions!',
    fontFamily: fonts.logo || 'System',
    textColor: '#38bdf8',
    textShadow: { color: '#1e3a8a', width: 2, height: 2 },
  },
  {
    id: 'CRUSH',
    slug: 'CRUSH',
    name: 'Secret Crush',
    gradient: ['#fb7185', '#f43f5e', '#fda4af', '#e11d48'],
    sticker: '💘',
    defaultPrompt: 'who is your secret crush?',
    fontFamily: fonts.logo || 'System',
    textColor: '#ffffff',
    textShadow: { color: 'rgba(0,0,0,0.3)', width: 2, height: 2 },
  },
  {
    id: 'ROAST',
    slug: 'ROAST',
    name: 'Roast Me',
    gradient: ['#ea580c', '#f97316', '#fdba74', '#c2410c'],
    sticker: '🔥',
    defaultPrompt: 'roast me brutally!',
    fontFamily: fonts.gasoek || 'System',
    textColor: '#ffffff',
    textShadow: { color: 'rgba(0,0,0,0.4)', width: 2, height: 2 },
  },
];

export const StoryCard = React.forwardRef(
  (
    {
      themeIndex = 0,
      customPrompt,
      avatarEmoji = '🐵',
      onCycleTheme,
      onEditPrompt,
      onPickAvatar,
    },
    ref
  ) => {
    const currentTheme = CARD_THEMES[themeIndex % CARD_THEMES.length];
    const displayPrompt = customPrompt || currentTheme.defaultPrompt;

    return (
      <View ref={ref} collapsable={false} style={styles.cardWrapper}>
        <LinearGradient
          colors={currentTheme.gradient}
          start={{ x: 0, y: 0 }}
          end={{ x: 1, y: 1 }}
          style={styles.cardBackground}
        >
          {/* Top Right Sticker (Heart / Nyan Cat / Lock / Fire) */}
          <Text style={styles.topSticker}>{currentTheme.sticker}</Text>

          {/* User Avatar Circle with Edit Badge */}
          <View style={styles.avatarContainer}>
            <TouchableOpacity
              style={styles.avatarInner}
              onPress={onPickAvatar}
              activeOpacity={0.8}
            >
              <Text style={styles.avatarEmoji}>{avatarEmoji || '🐵'}</Text>
              <Text style={styles.avatarSubtext}>POV</Text>
            </TouchableOpacity>
            <TouchableOpacity
              style={styles.avatarEditPencil}
              onPress={onPickAvatar}
              activeOpacity={0.8}
            >
              <Text style={styles.pencilIcon}>✏️</Text>
            </TouchableOpacity>
          </View>

          {/* Prompt Text */}
          <View style={styles.promptContainer}>
            <Text
              style={[
                styles.promptText,
                {
                  fontFamily: currentTheme.fontFamily,
                  color: currentTheme.textColor,
                  textShadowColor: currentTheme.textShadow?.color || 'transparent',
                  textShadowOffset: currentTheme.textShadow
                    ? { width: currentTheme.textShadow.width, height: currentTheme.textShadow.height }
                    : { width: 0, height: 0 },
                },
              ]}
            >
              {displayPrompt}
            </Text>
          </View>

          {/* Bottom Card Controls (Dice to cycle theme + Wand to edit text) */}
          <View style={styles.cardControls}>
            <TouchableOpacity
              style={styles.controlCircle}
              onPress={onCycleTheme}
              activeOpacity={0.7}
            >
              <Text style={styles.controlIcon}>🎲</Text>
            </TouchableOpacity>
            <TouchableOpacity
              style={styles.controlCircle}
              onPress={onEditPrompt}
              activeOpacity={0.7}
            >
              <Text style={styles.controlIcon}>🪄</Text>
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
  topSticker: {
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
    backgroundColor: 'rgba(255, 255, 255, 0.85)',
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
    fontSize: 34,
    fontWeight: '900',
    textAlign: 'center',
    lineHeight: 40,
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
