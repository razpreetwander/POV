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
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';
import { Header } from '../components/Header';
import { StoryCard, CARD_THEMES } from '../components/StoryCard';
import { ProfileModal } from '../components/ProfileModal';
import { sharing } from '../services/sharing';

export const PlayScreen = ({
  user,
  onTabChange,
  onOpenSettings,
  onUpdateUser,
  unreadCount = 0,
}) => {
  const [themeIndex, setThemeIndex] = useState(0);
  const [customPrompt, setCustomPrompt] = useState('');
  const [isCopied, setIsCopied] = useState(false);
  const [isEditModalVisible, setIsEditModalVisible] = useState(false);
  const [isProfileModalVisible, setIsProfileModalVisible] = useState(false);
  const [inputPrompt, setInputPrompt] = useState('');

  const cardRef = useRef(null);
  const currentTheme = CARD_THEMES[themeIndex % CARD_THEMES.length];

  const markChecklist = (key, value = true) => {
    if (!onUpdateUser) return;
    const currentChecklist = user?.checklist || {};
    if (currentChecklist[key] === value) return;
    onUpdateUser({
      checklist: {
        ...currentChecklist,
        [key]: value,
      },
    });
  };

  const handleCycleTheme = () => {
    const nextIndex = (themeIndex + 1) % CARD_THEMES.length;
    setThemeIndex(nextIndex);
    setCustomPrompt('');
  };

  const handleSelectGameMode = (slug) => {
    const foundIndex = CARD_THEMES.findIndex((t) => t.slug === slug);
    if (foundIndex !== -1) {
      setThemeIndex(foundIndex);
      setCustomPrompt('');
    }
  };

  const handleOpenEditModal = () => {
    setInputPrompt(customPrompt || currentTheme.defaultPrompt);
    setIsEditModalVisible(true);
  };

  const handleSavePrompt = () => {
    if (inputPrompt.trim()) {
      setCustomPrompt(inputPrompt.trim());
    }
    setIsEditModalVisible(false);
  };

  const formattedSlug = currentTheme.slug;
  const currentUsername = user?.username || 'user';
  const fullShareUrl = `POV.XSUPREME.WORLD/@${currentUsername.toUpperCase()}/${formattedSlug}`;

  const handleCopyLink = async () => {
    await sharing.copyLink(currentUsername, formattedSlug);
    markChecklist('linkShared', true);
    setIsCopied(true);
    setTimeout(() => setIsCopied(false), 2500);
  };

  const handleShareStory = async () => {
    try {
      const link = await sharing.copyLink(currentUsername, formattedSlug);
      markChecklist('linkShared', true);

      let imageUri = null;
      if (cardRef.current?.capture) {
        imageUri = await cardRef.current.capture();
      }

      await sharing.shareToInstagram(
        imageUri,
        `Send me anonymous POV messages! ${link}`
      );
    } catch (err) {
      console.error('Failed sharing story', err);
      Alert.alert('Link Copied!', 'Paste your POV link into your story sticker.');
    }
  };

  const handleUpdateAvatar = (emoji, id) => {
    if (!onUpdateUser) return;
    onUpdateUser({
      avatarEmoji: emoji,
      avatarId: id,
      checklist: {
        ...(user?.checklist || {}),
        photoAdded: true,
      },
    });
  };

  return (
    <View style={styles.container}>
      <Header
        activeTab="play"
        onTabChange={onTabChange}
        onOpenSettings={onOpenSettings}
        onOpenProfile={() => setIsProfileModalVisible(true)}
        avatarEmoji={user?.avatarEmoji || '🐵'}
        unreadCount={unreadCount}
      />

      <ScrollView
        contentContainerStyle={styles.scrollContent}
        showsVerticalScrollIndicator={false}
      >
        {/* Story Card Generator */}
        <StoryCard
          ref={cardRef}
          themeIndex={themeIndex}
          customPrompt={customPrompt}
          avatarEmoji={user?.avatarEmoji || '🐵'}
          onCycleTheme={handleCycleTheme}
          onEditPrompt={handleOpenEditModal}
          onPickAvatar={() => setIsProfileModalVisible(true)}
        />

        {/* Step 1 & Step 2 Share Instructions */}
        <View style={styles.bottomSheetCard}>
          {/* Step 1 */}
          <Text style={styles.stepTitle}>Step 1: Copy your link</Text>
          <Text style={styles.urlSubtitle}>{fullShareUrl}</Text>

          <TouchableOpacity
            style={[styles.copyPillButton, isCopied && styles.copyPillCopied]}
            onPress={handleCopyLink}
            activeOpacity={0.8}
          >
            <Text style={styles.copyIcon}>{isCopied ? '🎉' : '🔗'}</Text>
            <Text style={styles.copyButtonText}>
              {isCopied ? 'Link copied!' : 'copy link'}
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

      {/* Interactive Gamified Profile Modal */}
      <ProfileModal
        visible={isProfileModalVisible}
        onClose={() => setIsProfileModalVisible(false)}
        username={user?.username}
        avatarEmoji={user?.avatarEmoji || '🐵'}
        checklist={user?.checklist}
        onSelectGameMode={handleSelectGameMode}
        onUpdateAvatar={handleUpdateAvatar}
        onToggleChecklistItem={markChecklist}
        onGoToInbox={() => onTabChange('inbox')}
      />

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
                  value={inputPrompt}
                  onChangeText={setInputPrompt}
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
    fontFamily: fonts.heading || 'System',
    fontSize: 20,
    fontWeight: '800',
    color: colors.white,
    textAlign: 'center',
  },
  urlSubtitle: {
    fontFamily: fonts.heading || 'System',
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
    fontFamily: fonts.heading || 'System',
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
    fontFamily: fonts.heading || 'System',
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
    fontFamily: fonts.heading || 'System',
    fontSize: 20,
    fontWeight: '800',
    color: '#111827',
    marginBottom: 16,
  },
  modalInput: {
    fontFamily: fonts.body || 'System',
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
    fontFamily: fonts.heading || 'System',
    fontSize: 16,
    fontWeight: '700',
    color: colors.white,
  },
});
