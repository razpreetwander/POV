import React from 'react';
import { View, Text, TouchableOpacity, StyleSheet } from 'react-native';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';

export const Header = ({
  activeTab,
  onTabChange,
  onOpenSettings,
  onOpenProfile,
  avatarEmoji = '🐵',
  unreadCount = 0,
}) => {
  return (
    <View style={styles.container}>
      {/* Left Avatar Button -> Opens Profile Modal (Frame 36s/48s) */}
      <TouchableOpacity
        style={styles.avatarButton}
        onPress={onOpenProfile}
        activeOpacity={0.7}
      >
        <View style={styles.avatarInner}>
          <Text style={styles.avatarEmojiText}>{avatarEmoji || '🐵'}</Text>
        </View>
        <View style={styles.lightningBadge}>
          <Text style={styles.lightningBadgeText}>⚡</Text>
        </View>
      </TouchableOpacity>

      {/* Center Tab Switcher */}
      <View style={styles.tabsContainer}>
        <TouchableOpacity
          style={styles.tab}
          onPress={() => onTabChange('play')}
          activeOpacity={0.8}
        >
          <Text
            style={[
              styles.tabText,
              activeTab === 'play' ? styles.tabTextActive : styles.tabTextInactive,
            ]}
          >
            play
          </Text>
        </TouchableOpacity>

        <TouchableOpacity
          style={styles.tab}
          onPress={() => onTabChange('inbox')}
          activeOpacity={0.8}
        >
          <View style={styles.inboxWrapper}>
            <Text
              style={[
                styles.tabText,
                activeTab === 'inbox' ? styles.tabTextActive : styles.tabTextInactive,
              ]}
            >
              inbox
            </Text>
            {unreadCount > 0 && <View style={styles.redDot} />}
          </View>
        </TouchableOpacity>
      </View>

      {/* Right Settings Gear Icon */}
      <TouchableOpacity
        style={styles.iconCircle}
        onPress={onOpenSettings}
        activeOpacity={0.7}
      >
        <Text style={styles.gearEmoji}>⚙️</Text>
      </TouchableOpacity>
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    height: 60,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingHorizontal: 18,
    backgroundColor: 'transparent',
  },
  avatarButton: {
    position: 'relative',
    width: 44,
    height: 44,
    justifyContent: 'center',
    alignItems: 'center',
  },
  avatarInner: {
    width: 42,
    height: 42,
    borderRadius: 21,
    backgroundColor: 'rgba(255, 255, 255, 0.18)',
    borderWidth: 2,
    borderColor: '#3b82f6',
    justifyContent: 'center',
    alignItems: 'center',
  },
  avatarEmojiText: {
    fontSize: 22,
  },
  lightningBadge: {
    position: 'absolute',
    bottom: -2,
    right: -2,
    width: 18,
    height: 18,
    borderRadius: 9,
    backgroundColor: '#ffb300',
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 1.5,
    borderColor: '#121822',
  },
  lightningBadgeText: {
    fontSize: 10,
    fontWeight: '900',
    color: '#000',
  },
  iconCircle: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: 'rgba(255, 255, 255, 0.12)',
    justifyContent: 'center',
    alignItems: 'center',
  },
  gearEmoji: {
    fontSize: 20,
  },
  tabsContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 22,
  },
  tab: {
    paddingVertical: 6,
    paddingHorizontal: 8,
  },
  inboxWrapper: {
    flexDirection: 'row',
    alignItems: 'center',
  },
  tabText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 24,
    fontWeight: '900',
    letterSpacing: -0.5,
  },
  tabTextActive: {
    color: colors.white,
  },
  tabTextInactive: {
    color: 'rgba(255, 255, 255, 0.4)',
  },
  redDot: {
    width: 8,
    height: 8,
    borderRadius: 4,
    backgroundColor: colors.unreadDot,
    marginLeft: 6,
    alignSelf: 'center',
  },
});
