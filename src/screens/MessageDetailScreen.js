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
import { ReplyCard } from '../components/ReplyCard';
import { ModerationSheet } from '../components/ModerationSheet';
import { ProModal } from '../components/ProModal';
import { sharing } from '../services/sharing';
import { storage } from '../services/storage';
import { api } from '../services/supabase';

export const MessageDetailScreen = ({
  message,
  onBack,
  onMessageDeleted,
  onMessageReplied,
}) => {
  const [activeApp, setActiveApp] = useState('instagram'); // 'instagram' | 'snapchat' | 'whatsapp'
  const [replyText, setReplyText] = useState(message?.reply_text || '');
  const [isOptionsVisible, setIsOptionsVisible] = useState(false);
  const [isProModalVisible, setIsProModalVisible] = useState(false);
  const [isSharing, setIsSharing] = useState(false);
  const cardRef = useRef(null);

  const handleSaveLocalReply = async () => {
    const trimmed = replyText.trim();
    if (!trimmed) {
      Alert.alert('Reply Empty', 'Please type your reply first.');
      return;
    }
    await storage.saveMessageReply(message.id, trimmed);
    if (onMessageReplied) onMessageReplied(message.id, trimmed);
    Alert.alert('Saved!', 'Your reply has been saved privately on this device.');
  };

  const handleReply = async () => {
    setIsSharing(true);
    try {
      if (replyText.trim()) {
        await storage.saveMessageReply(message.id, replyText.trim());
        if (onMessageReplied) onMessageReplied(message.id, replyText.trim());
      } else if (onMessageReplied) {
        onMessageReplied(message.id, '');
      }

      let imageUri = null;
      if (cardRef.current?.capture) {
        imageUri = await cardRef.current.capture();
      }

      const fallbackText = replyText.trim()
        ? `Q: ${message.content}\nA: ${replyText.trim()} — pov.xsupreme.world`
        : `${message.content} — pov.xsupreme.world`;

      if (activeApp === 'instagram') {
        await sharing.shareToInstagram(imageUri, fallbackText);
      } else if (activeApp === 'snapchat') {
        await sharing.shareToSnapchat(imageUri, fallbackText);
      } else {
        await sharing.shareToWhatsApp(fallbackText, imageUri);
      }
    } catch (err) {
      console.error('Failed replying', err);
      await sharing.shareLinkOrImage({ message: message?.content });
    } finally {
      setIsSharing(false);
    }
  };

  const handleWhoSentThis = () => {
    setIsProModalVisible(true);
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
              if (message.recipient_id) {
                await api.blockSender(message.recipient_id, message.sender_ip_hash);
              }
            }
            await storage.deleteMessage(message.id);
            if (onMessageDeleted) onMessageDeleted(message.id);
            Alert.alert('Blocked', 'Sender has been blocked and message removed.');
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
    Alert.alert('Report Received', 'Thank you. Our safety team will review this message.');
  };

  return (
    <View style={styles.container}>
      {/* Top Navigation Bar */}
      <View style={styles.topBar}>
        <TouchableOpacity style={styles.backButton} onPress={onBack}>
          <Text style={styles.backArrow}>‹</Text>
        </TouchableOpacity>

        {/* Social Apps Selector */}
        <View style={styles.socialPill}>
          <TouchableOpacity
            style={[
              styles.socialIconBtn,
              activeApp === 'instagram' && styles.socialIconBtnActive,
            ]}
            onPress={() => setActiveApp('instagram')}
            activeOpacity={0.7}
          >
            <Text style={styles.socialEmoji}>📸</Text>
          </TouchableOpacity>

          <TouchableOpacity
            style={[
              styles.socialIconBtn,
              activeApp === 'snapchat' && styles.socialIconBtnActive,
            ]}
            onPress={() => setActiveApp('snapchat')}
            activeOpacity={0.7}
          >
            <Text style={styles.socialEmoji}>👻</Text>
          </TouchableOpacity>

          <TouchableOpacity
            style={[
              styles.socialIconBtn,
              activeApp === 'whatsapp' && styles.socialIconBtnActive,
            ]}
            onPress={() => setActiveApp('whatsapp')}
            activeOpacity={0.7}
          >
            <Text style={styles.socialEmoji}>💬</Text>
          </TouchableOpacity>
        </View>

        {/* Alert Exclamation Options Icon -> Opens Moderation Sheet */}
        <TouchableOpacity
          style={styles.optionsButton}
          onPress={() => setIsOptionsVisible(true)}
          activeOpacity={0.7}
        >
          <Text style={styles.alertIcon}>⚠️</Text>
        </TouchableOpacity>
      </View>

      <ScrollView contentContainerStyle={styles.scrollContent} keyboardShouldPersistTaps="handled">
        {/* Story Reply Card */}
        <ReplyCard
          ref={cardRef}
          message={message}
          prompt={message.prompt_text}
          replyText={replyText}
          onChangeReplyText={setReplyText}
          onSaveLocalReply={handleSaveLocalReply}
          activeApp={activeApp}
          isSharing={isSharing}
          onWhoSentThis={handleWhoSentThis}
          onReply={handleReply}
        />
      </ScrollView>

      {/* POV PRO Paywall Modal */}
      <ProModal
        visible={isProModalVisible}
        onClose={() => setIsProModalVisible(false)}
      />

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
    borderRadius: 24,
    paddingHorizontal: 6,
    paddingVertical: 4,
    gap: 6,
  },
  socialIconBtn: {
    width: 38,
    height: 38,
    borderRadius: 19,
    justifyContent: 'center',
    alignItems: 'center',
  },
  socialIconBtnActive: {
    backgroundColor: 'rgba(255, 255, 255, 0.25)',
  },
  socialEmoji: {
    fontSize: 18,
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
    paddingBottom: 40,
    alignItems: 'center',
  },
});
