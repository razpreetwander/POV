import React from 'react';
import { View, Text, TouchableOpacity, StyleSheet } from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';

export const MessageItem = ({ message, onPress }) => {
  const isUnread = !message.is_read;

  return (
    <TouchableOpacity
      style={styles.container}
      onPress={onPress}
      activeOpacity={0.8}
    >
      {/* Envelope Badge */}
      <LinearGradient
        colors={['#ff5e7e', '#ff9966']}
        style={styles.iconCircle}
        start={{ x: 0, y: 0 }}
        end={{ x: 1, y: 1 }}
      >
        <Text style={styles.envelopeIcon}>💌</Text>
      </LinearGradient>

      {/* Message Info */}
      <View style={styles.textContainer}>
        <Text style={[styles.title, isUnread && styles.titleUnread]}>
          New Message!
        </Text>
        <Text style={styles.timestamp}>
          {message.timeAgo || 'a few seconds ago'}
        </Text>
      </View>

      {/* Right Chevron */}
      <Text style={styles.chevron}>›</Text>
    </TouchableOpacity>
  );
};

const styles = StyleSheet.create({
  container: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingVertical: 14,
    paddingHorizontal: 20,
    backgroundColor: 'rgba(255, 255, 255, 0.05)',
    borderRadius: 24,
    marginVertical: 6,
    marginHorizontal: 16,
  },
  iconCircle: {
    width: 58,
    height: 58,
    borderRadius: 29,
    justifyContent: 'center',
    alignItems: 'center',
  },
  envelopeIcon: {
    fontSize: 28,
  },
  textContainer: {
    flex: 1,
    marginLeft: 16,
    justifyContent: 'center',
  },
  title: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 19,
    fontWeight: '800',
    color: '#ff4757',
  },
  titleUnread: {
    color: '#ff3838',
  },
  timestamp: {
    fontFamily: fonts.body || 'System',
    fontSize: 14,
    color: 'rgba(255, 255, 255, 0.5)',
    marginTop: 2,
  },
  chevron: {
    fontSize: 28,
    color: 'rgba(255, 255, 255, 0.35)',
    fontWeight: '300',
    marginRight: 4,
  },
});
