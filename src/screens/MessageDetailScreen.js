import React, { useState, useRef } from 'react';
import {
  View,
  Text,
  TouchableOpacity,
  StyleSheet,
  Alert,
  ScrollView,
} from 'react-native';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';
import { ReplyCard } from '../components/ReplyCard';
import { ModerationSheet } from '../components/ModerationSheet';
import { sharing } from '../services/sharing';
import { storage } from '../services/storage';
import { api } from '../services/supabase';

export const MessageDetailScreen = ({ message, onBack, onMessageDeleted }) => {
  const [isOptionsVisible, setIsOptionsVisible] = useState(false);
  const cardRef = useRef(null);

  const handleReplyToInstagram = async () => {
    try {
      let imageUri = null;
      if (cardRef.current?.capture) {
        imageUri = await cardRef.current.capture();
      }

      await sharing.shareToInstagram(imageUri);
    } catch (err) {
      console.error('Failed replying to Instagram', err);
      Alert.alert('Reply', 'Could not open Instagram story directly. Sharing via share sheet.');
      await sharing.shareLinkOrImage();
    }
  };

  const handleWhoSentThis = () => {
    Alert.alert(
      'Who sent this 👀',
      'This message was sent with 100% end-to-end anonymity. Sender hints are coming in the next update!',
      [{ text: 'OK' }]
    );
  };

  // Moderation Actions
  const handleDeleteMessage = async () => {
    setIsOptionsVisible(false);
    Alert.alert(
      'Delete Message',
      'Are you sure you want to delete this message?',
      [
        { text: 'Cancel', style: 'cancel' },
        {
          text: 'Delete',
          style: 'destructive',
          onPress: async () => {
            await storage.deleteMessage(message.id);
            if (onMessageDeleted) onMessageDeleted(message.id);
            onBack();
          },
        },
      ]
    );
  };

  const handleBlockSender = async () => {
    setIsOptionsVisible(false);
    Alert.alert(
      'Block Sender',
      'You will no longer receive any messages from this anonymous sender.',
      [
        { text: 'Cancel', style: 'cancel' },
        {
          text: 'Block',
          style: 'destructive',
          onPress: async () => {
            if (message.sender_ip_hash) {
              await storage.blockSender(message.sender_ip_hash);
              await api.blockSender(message.recipient_id, message.sender_ip_hash);
            }
            Alert.alert('Blocked', 'Sender has been blocked.');
            onBack();
          },
        },
      ]
    );
  };

  const handleReportMessage = async () => {
    setIsOptionsVisible(false);
    Alert.alert(
      'Report Message',
      'Why are you reporting this message?',
      [
        { text: 'Bullying / Harassment', onPress: () => sendReport('bullying') },
        { text: 'Inappropriate Content', onPress: () => sendReport('inappropriate') },
        { text: 'Spam', onPress: () => sendReport('spam') },
        { text: 'Cancel', style: 'cancel' },
      ]
    );
  };

  const sendReport = async (reason) => {
    await api.reportMessage(message.id, reason);
    Alert.alert('Report Received', 'Thank you. We take safety very seriously and will investigate.');
  };

  return (
    <View style={styles.container}>
      {/* Top Navigation Bar Matching Video Frame 105s */}
      <View style={styles.topBar}>
        <TouchableOpacity style={styles.backButton} onPress={onBack}>
          <Text style={styles.backArrow}>‹</Text>
        </TouchableOpacity>

        {/* Social Icons Selector Pill */}
        <View style={styles.socialPill}>
          <Text style={styles.socialIcon}>📸</Text>
          <Text style={styles.socialIcon}>👻</Text>
          <Text style={styles.socialIcon}>💬</Text>
          <Text style={styles.dropdownArrow}>⌄</Text>
        </View>

        {/* Alert Exclamation Options Icon */}
        <TouchableOpacity
          style={styles.optionsButton}
          onPress={() => setIsOptionsVisible(true)}
          activeOpacity={0.7}
        >
          <Text style={styles.alertIcon}>⚠️</Text>
        </TouchableOpacity>
      </View>

      <ScrollView contentContainerStyle={styles.scrollContent}>
        {/* Story Reply Card */}
        <ReplyCard
          ref={cardRef}
          message={message}
          prompt={message.prompt_text}
          onWhoSentThis={handleWhoSentThis}
          onReplyToInstagram={handleReplyToInstagram}
        />
      </ScrollView>

      {/* Moderation Bottom Sheet */}
      <ModerationSheet
        visible={isOptionsVisible}
        onClose={() => setIsOptionsVisible(false)}
        onDeleteMessage={handleDeleteMessage}
        onBlockSender={handleBlockSender}
        onReportMessage={handleReportMessage}
      />
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#111620',
  },
  topBar: {
    height: 60,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingHorizontal: 16,
  },
  backButton: {
    width: 44,
    height: 44,
    justifyContent: 'center',
    alignItems: 'center',
  },
  backArrow: {
    fontSize: 36,
    color: colors.white,
    fontWeight: '300',
  },
  socialPill: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: 'rgba(255, 255, 255, 0.1)',
    borderRadius: 22,
    paddingHorizontal: 14,
    paddingVertical: 8,
    gap: 10,
  },
  socialIcon: {
    fontSize: 18,
  },
  dropdownArrow: {
    fontSize: 14,
    color: 'rgba(255, 255, 255, 0.6)',
    fontWeight: '700',
  },
  optionsButton: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: 'rgba(255, 255, 255, 0.1)',
    justifyContent: 'center',
    alignItems: 'center',
  },
  alertIcon: {
    fontSize: 18,
  },
  scrollContent: {
    paddingVertical: 16,
    alignItems: 'center',
  },
});
