import React from 'react';
import { View, Text, TouchableOpacity, StyleSheet } from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';

export const ReplyCard = React.forwardRef(
  ({ message, prompt, onWhoSentThis, onReplyToInstagram, onColorChange }, ref) => {
    return (
      <View style={styles.container}>
        {/* The Capture Area for Story Share */}
        <View ref={ref} collapsable={false} style={styles.cardContainer}>
          {/* Top Header Card (Gradient) */}
          <LinearGradient
            colors={['#ff007f', '#ff7b00']}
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

        {/* Small Accessory Buttons (Color Wheel & Camera) */}
        <View style={styles.accessoriesRow}>
          <TouchableOpacity
            style={styles.accessoryCircle}
            onPress={onColorChange}
            activeOpacity={0.7}
          >
            <Text style={styles.accessoryEmoji}>🎨</Text>
          </TouchableOpacity>
          <TouchableOpacity
            style={styles.accessoryCircle}
            onPress={() => {}}
            activeOpacity={0.7}
          >
            <Text style={styles.accessoryEmoji}>📷</Text>
          </TouchableOpacity>
        </View>

        {/* Who Sent This Button */}
        <TouchableOpacity
          style={styles.whoSentButton}
          onPress={onWhoSentThis}
          activeOpacity={0.85}
        >
          <Text style={styles.whoSentText}>Who sent this 👀</Text>
        </TouchableOpacity>

        {/* Instagram Reply Button */}
        <TouchableOpacity
          style={styles.replyButton}
          onPress={onReplyToInstagram}
          activeOpacity={0.85}
        >
          <Text style={styles.instagramIcon}>📸</Text>
          <Text style={styles.replyButtonText}>reply</Text>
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
    flexDirection: 'row',
    justifyContent: 'center',
    alignItems: 'center',
    gap: 8,
    borderWidth: 1,
    borderColor: 'rgba(255, 255, 255, 0.15)',
  },
  instagramIcon: {
    fontSize: 20,
  },
  replyButtonText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 20,
    fontWeight: '800',
    color: colors.white,
  },
});
