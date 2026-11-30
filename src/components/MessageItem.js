import React from 'react';
import { View, Text, TouchableOpacity, StyleSheet } from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';

const formatTimeAgo = (isoString) => {
  if (!isoString) return 'just now';
  const diffSec = Math.max(0, Math.floor((Date.now() - new Date(isoString).getTime()) / 1000));
  if (diffSec < 60) return 'just now';
  const mins = Math.floor(diffSec / 60);
  if (mins < 60) return `${mins}m ago`;
  const hrs = Math.floor(mins / 60);
  if (hrs < 24) return `${hrs}h ago`;
  const days = Math.floor(hrs / 24);
  return `${days}d ago`;
};

export const MessageItem = ({ message, onPress }) => {
  const isUnread = !message.is_read;
  const hasReply = Boolean(message.reply_text);

  return (
    <TouchableOpacity
      style={[styles.container, isUnread && styles.containerUnread]}
      onPress={onPress}
      activeOpacity={0.8}
    >
      {/* Envelope Badge */}
      <LinearGradient
        colors={isUnread ? ['#ff007f', '#ff7b00'] : ['#2a2cb0', '#1a8be0']}
        style={styles.iconCircle}
        start={{ x: 0, y: 0 }}
        end={{ x: 1, y: 1 }}
      >
        <Text style={styles.envelopeIcon}>{isUnread ? '💌' : '💬'}</Text>
      </LinearGradient>

      {/* Message Info */}
      <View style={styles.textContainer}>
        <Text
          style={[styles.title, !isUnread && styles.titleRead]}
          numberOfLines={1}
        >
          {isUnread ? 'New Message!' : message.content}
        </Text>
        <View style={styles.metaRow}>
          <Text style={styles.timestamp}>
            {message.timeAgo || formatTimeAgo(message.created_at)}
          </Text>
          {hasReply && <Text style={styles.repliedBadge}>• Replied ✓</Text>}
        </View>
      </View>

      {/* Unread Dot or Right Chevron */}
      {isUnread ? (
        <View style={styles.unreadDot} />
      ) : (
        <Text style={styles.chevron}>›</Text>
      )}
    </TouchableOpacity>
  );
};

const styles = StyleSheet.create({
  container: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingVertical: 14,
    paddingHorizontal: 18,
    backgroundColor: 'rgba(255, 255, 255, 0.05)',
    borderRadius: 24,
    marginVertical: 6,
    marginHorizontal: 16,
    borderWidth: 1,
    borderColor: 'rgba(255, 255, 255, 0.04)',
  },
  containerUnread: {
    backgroundColor: 'rgba(255, 51, 102, 0.09)',
    borderColor: 'rgba(255, 51, 102, 0.25)',
  },
  iconCircle: {
    width: 54,
    height: 54,
    borderRadius: 27,
    justifyContent: 'center',
    alignItems: 'center',
  },
  envelopeIcon: {
    fontSize: 26,
  },
  textContainer: {
    flex: 1,
    marginLeft: 14,
    justifyContent: 'center',
  },
  title: {
    fontFamily: fonts.heading || 'System',
    fontSize: 18,
    fontWeight: '800',
    color: '#ff4757',
  },
  titleRead: {
    color: colors.white,
    fontSize: 16,
    fontWeight: '700',
  },
  metaRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    marginTop: 3,
  },
  timestamp: {
    fontFamily: fonts.body || 'System',
    fontSize: 13,
    color: 'rgba(255, 255, 255, 0.5)',
  },
  repliedBadge: {
    fontFamily: fonts.body || 'System',
    fontSize: 12,
    fontWeight: '700',
    color: '#2ed573',
  },
  unreadDot: {
    width: 10,
    height: 10,
    borderRadius: 5,
    backgroundColor: '#ff3366',
    marginRight: 6,
  },
  chevron: {
    fontSize: 26,
    color: 'rgba(255, 255, 255, 0.35)',
    fontWeight: '300',
    marginRight: 4,
  },
});
