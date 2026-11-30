import React, { useState, useRef } from 'react';
import {
  View,
  Text,
  TouchableOpacity,
  StyleSheet,
  Alert,
  Modal,
  TextInput,
  TouchableWithoutFeedback,
  ScrollView,
} from 'react-native';
import ViewShot from 'react-native-view-shot';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';
import { Header } from '../components/Header';
import { StoryCard, RANDOM_PROMPTS } from '../components/StoryCard';
import { sharing } from '../services/sharing';

export const PlayScreen = ({
  user,
  onTabChange,
  onOpenSettings,
  unreadCount = 0,
}) => {
  const [prompt, setPrompt] = useState(RANDOM_PROMPTS[0]);
  const [isCopied, setIsCopied] = useState(false);
  const [isEditModalVisible, setIsEditModalVisible] = useState(false);
  const [customPrompt, setCustomPrompt] = useState(prompt);

  const cardRef = useRef(null);

  const handleShufflePrompt = () => {
    const nextPrompts = RANDOM_PROMPTS.filter((p) => p !== prompt);
    const randomIndex = Math.floor(Math.random() * nextPrompts.length);
    setPrompt(nextPrompts[randomIndex]);
  };

  const handleOpenEditModal = () => {
    setCustomPrompt(prompt);
    setIsEditModalVisible(true);
  };

  const handleSavePrompt = () => {
    if (customPrompt.trim()) {
      setPrompt(customPrompt.trim());
    }
    setIsEditModalVisible(false);
  };

  const handleCopyLink = async () => {
    const link = await sharing.copyLink(user?.username || 'user');
    setIsCopied(true);
    setTimeout(() => setIsCopied(false), 2500);
  };

  const handleShareStory = async () => {
    try {
      // 1. Copy link automatically to clipboard (just like NGL does in video frame 50s!)
      await sharing.copyLink(user?.username || 'user');

      // 2. Capture card as image
      let imageUri = null;
      if (cardRef.current?.capture) {
        imageUri = await cardRef.current.capture();
      }

      // 3. Share to Instagram Stories
      await sharing.shareToInstagram(imageUri);
    } catch (err) {
      console.error('Failed sharing story', err);
      Alert.alert('Share', 'Link copied to clipboard! Paste it into your story sticker.');
    }
  };

  const formattedUrl = `POV.XSUPREME.WORLD/@${(user?.username || 'user').toUpperCase()}`;

  return (
    <View style={styles.container}>
      <Header
        activeTab="play"
        onTabChange={onTabChange}
        onOpenSettings={onOpenSettings}
        unreadCount={unreadCount}
      />

      <ScrollView
        contentContainerStyle={styles.scrollContent}
        showsVerticalScrollIndicator={false}
      >
        {/* Story Card Generator */}
        <StoryCard
          ref={cardRef}
          prompt={prompt}
          username={user?.username}
          onShufflePrompt={handleShufflePrompt}
          onEditPrompt={handleOpenEditModal}
        />

        {/* Step 1 & Step 2 Share Instructions (Matching Video Frame 90s) */}
        <View style={styles.bottomSheetCard}>
          {/* Step 1 */}
          <Text style={styles.stepTitle}>Step 1: Copy your link</Text>
          <Text style={styles.urlSubtitle}>{formattedUrl}</Text>

          <TouchableOpacity
            style={[styles.copyPillButton, isCopied && styles.copyPillCopied]}
            onPress={handleCopyLink}
            activeOpacity={0.8}
          >
            <Text style={styles.copyIcon}>🔗</Text>
            <Text style={styles.copyButtonText}>
              {isCopied ? 'copied!' : 'copy link'}
            </Text>
          </TouchableOpacity>

          {/* Step 2 */}
          <Text style={[styles.stepTitle, { marginTop: 22 }]}>
            Step 2: Share link on your story
          </Text>

          <TouchableOpacity
            style={styles.shareBlackButton}
            onPress={handleShareStory}
            activeOpacity={0.85}
          >
            <Text style={styles.shareBlackButtonText}>Share!</Text>
          </TouchableOpacity>
        </View>
      </ScrollView>

      {/* Edit Custom Prompt Modal */}
      <Modal
        visible={isEditModalVisible}
        transparent
        animationType="fade"
        onRequestClose={() => setIsEditModalVisible(false)}
      >
        <TouchableWithoutFeedback onPress={() => setIsEditModalVisible(false)}>
          <View style={styles.modalOverlay}>
            <TouchableWithoutFeedback>
              <View style={styles.modalCard}>
                <Text style={styles.modalTitle}>Edit Question</Text>
                <TextInput
                  style={styles.modalInput}
                  value={customPrompt}
                  onChangeText={setCustomPrompt}
                  placeholder="Ask me anything..."
                  placeholderTextColor="#9ca3af"
                  multiline
                  autoFocus
                  maxLength={100}
                />
                <View style={styles.modalActions}>
                  <TouchableOpacity
                    style={styles.modalCancel}
                    onPress={() => setIsEditModalVisible(false)}
                  >
                    <Text style={styles.modalCancelText}>Cancel</Text>
                  </TouchableOpacity>
                  <TouchableOpacity
                    style={styles.modalSave}
                    onPress={handleSavePrompt}
                  >
                    <Text style={styles.modalSaveText}>Save</Text>
                  </TouchableOpacity>
                </View>
              </View>
            </TouchableWithoutFeedback>
          </View>
        </TouchableWithoutFeedback>
      </Modal>
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#121822',
  },
  scrollContent: {
    paddingBottom: 40,
    alignItems: 'center',
  },
  bottomSheetCard: {
    width: '92%',
    backgroundColor: '#1a222d',
    borderRadius: 36,
    paddingVertical: 24,
    paddingHorizontal: 22,
    alignItems: 'center',
    marginTop: 8,
  },
  stepTitle: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 20,
    fontWeight: '800',
    color: colors.white,
    textAlign: 'center',
  },
  urlSubtitle: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 13,
    fontWeight: '700',
    color: 'rgba(255, 255, 255, 0.65)',
    textAlign: 'center',
    marginTop: 4,
    marginBottom: 14,
    letterSpacing: 0.5,
  },
  copyPillButton: {
    height: 48,
    borderRadius: 24,
    borderWidth: 2,
    borderColor: 'rgba(255, 255, 255, 0.6)',
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: 28,
    gap: 8,
  },
  copyPillCopied: {
    borderColor: '#2ed573',
    backgroundColor: 'rgba(46, 213, 115, 0.15)',
  },
  copyIcon: {
    fontSize: 16,
  },
  copyButtonText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 16,
    fontWeight: '800',
    color: colors.white,
  },
  shareBlackButton: {
    width: '100%',
    height: 60,
    borderRadius: 30,
    backgroundColor: colors.blackButton,
    justifyContent: 'center',
    alignItems: 'center',
    marginTop: 14,
    elevation: 4,
  },
  shareBlackButtonText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 22,
    fontWeight: '900',
    color: colors.white,
  },
  modalOverlay: {
    flex: 1,
    backgroundColor: 'rgba(0, 0, 0, 0.7)',
    justifyContent: 'center',
    alignItems: 'center',
    paddingHorizontal: 24,
  },
  modalCard: {
    width: '100%',
    maxWidth: 360,
    backgroundColor: colors.white,
    borderRadius: 28,
    padding: 24,
  },
  modalTitle: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 20,
    fontWeight: '800',
    color: '#111827',
    marginBottom: 16,
  },
  modalInput: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 18,
    color: '#111827',
    borderWidth: 1,
    borderColor: '#e5e7eb',
    borderRadius: 16,
    padding: 14,
    minHeight: 80,
    textAlignVertical: 'top',
  },
  modalActions: {
    flexDirection: 'row',
    justifyContent: 'flex-end',
    gap: 12,
    marginTop: 20,
  },
  modalCancel: {
    paddingVertical: 10,
    paddingHorizontal: 16,
  },
  modalCancelText: {
    fontFamily: fonts.body || 'System',
    fontSize: 16,
    fontWeight: '600',
    color: '#6b7280',
  },
  modalSave: {
    backgroundColor: '#111827',
    paddingVertical: 10,
    paddingHorizontal: 22,
    borderRadius: 20,
  },
  modalSaveText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 16,
    fontWeight: '700',
    color: colors.white,
  },
});
