import React, { useState } from 'react';
import {
  View,
  Text,
  Modal,
  TouchableOpacity,
  StyleSheet,
  ScrollView,
  Alert,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';
import { sharing } from '../services/sharing';

const AVATAR_OPTIONS = [
  { id: 'monkey', emoji: '🐵', label: 'Monkey' },
  { id: 'cat', emoji: '🐱', label: 'Cool Cat' },
  { id: 'panda', emoji: '🐼', label: 'Panda' },
  { id: 'lion', emoji: '🦁', label: 'Lion' },
  { id: 'fox', emoji: '🦊', label: 'Fox' },
  { id: 'unicorn', emoji: '🦄', label: 'Unicorn' },
  { id: 'bear', emoji: '🐻', label: 'Bear' },
  { id: 'ghost', emoji: '👻', label: 'Ghost' },
  { id: 'lightning', emoji: '⚡', label: 'Lightning' },
];

export const ProfileModal = ({
  visible,
  onClose,
  username,
  avatarEmoji = '🐵',
  checklist = {
    photoAdded: true,
    linkShared: false,
    replied: false,
    instaBioAdded: false,
    confessionShared: false,
  },
  onSelectGameMode,
  onUpdateAvatar,
  onToggleChecklistItem,
  onGoToInbox,
}) => {
  const [showAvatarPicker, setShowAvatarPicker] = useState(false);

  // Calculate total score percentage
  let score = 0;
  if (checklist.photoAdded) score += 10;
  if (checklist.linkShared) score += 30;
  if (checklist.replied) score += 20;
  if (checklist.instaBioAdded) score += 10;
  if (checklist.confessionShared) score += 30;

  const handleCopyBioLink = async () => {
    const link = await sharing.copyLink(username || 'user');
    if (onToggleChecklistItem) onToggleChecklistItem('instaBioAdded', true);
    Alert.alert(
      'Bio Link Copied! 📋',
      `Copied ${link} to clipboard. Paste it into your Instagram bio website link!`
    );
  };

  const handleShareLinkTask = async () => {
    await sharing.copyLink(username || 'user');
    if (onToggleChecklistItem) onToggleChecklistItem('linkShared', true);
    Alert.alert('Link Copied!', 'Now share your link card on your story to earn +30%!');
    onClose();
  };

  return (
    <Modal
      visible={visible}
      animationType="slide"
      presentationStyle="pageSheet"
      onRequestClose={onClose}
    >
      <SafeAreaView style={styles.safeArea}>
        <View style={styles.container}>
          {/* Top Bar */}
          <View style={styles.header}>
            <TouchableOpacity onPress={onClose} style={styles.backButton} activeOpacity={0.7}>
              <Text style={styles.backArrow}>‹</Text>
            </TouchableOpacity>
            <Text style={styles.headerTitle}>Profile</Text>
            <TouchableOpacity
              style={styles.viewBadge}
              onPress={() => setShowAvatarPicker((prev) => !prev)}
              activeOpacity={0.7}
            >
              <Text style={styles.viewEye}>{avatarEmoji || '🐵'}</Text>
            </TouchableOpacity>
          </View>

          <ScrollView
            contentContainerStyle={styles.scrollContent}
            showsVerticalScrollIndicator={false}
          >
            {/* Inline Avatar Picker when toggled */}
            {showAvatarPicker && (
              <View style={styles.avatarPickerBox}>
                <Text style={styles.avatarPickerTitle}>Choose Your Avatar</Text>
                <View style={styles.avatarGrid}>
                  {AVATAR_OPTIONS.map((item) => {
                    const selected = item.emoji === avatarEmoji;
                    return (
                      <TouchableOpacity
                        key={item.id}
                        style={[styles.avatarChip, selected && styles.avatarChipSelected]}
                        onPress={() => {
                          if (onUpdateAvatar) onUpdateAvatar(item.emoji, item.id);
                          setShowAvatarPicker(false);
                        }}
                      >
                        <Text style={styles.avatarChipEmoji}>{item.emoji}</Text>
                      </TouchableOpacity>
                    );
                  })}
                </View>
              </View>
            )}

            {/* Encouragement Banner */}
            <View style={styles.banner}>
              <Text style={styles.bannerText}>
                {score >= 100
                  ? '🔥 Legend! Your POV profile is 100% complete!'
                  : 'Complete your POV basics below to unlock maximum replies!'}
              </Text>
            </View>

            {/* Overall Gamified Progress */}
            <View style={styles.progressCard}>
              <View style={styles.progressHeader}>
                <Text style={styles.progressLabel}>Profile Strength</Text>
                <Text style={styles.progressPercent}>{score}%</Text>
              </View>
              <View style={styles.progressBarBg}>
                <View style={[styles.progressBarFill, { width: `${Math.min(100, score)}%` }]} />
              </View>
            </View>

            {/* Section: Basics */}
            <View style={styles.sectionHeader}>
              <Text style={styles.sectionTitle}>💡 Basics</Text>
            </View>

            {/* Task 1: Add profile photo */}
            <TouchableOpacity
              style={styles.taskCard}
              onPress={() => setShowAvatarPicker(true)}
              activeOpacity={0.7}
            >
              <View style={styles.taskLeft}>
                <View style={[styles.checkCircle, checklist.photoAdded && styles.checkDone]}>
                  <Text style={styles.checkText}>{checklist.photoAdded ? '✓' : ''}</Text>
                </View>
                <Text style={[styles.taskLabel, checklist.photoAdded && styles.taskLabelDone]}>
                  Add profile photo
                </Text>
              </View>
              <View style={styles.taskRight}>
                <View style={styles.bonusBadge}>
                  <Text style={styles.bonusText}>+10%</Text>
                </View>
                <Text style={styles.arrowIcon}>›</Text>
              </View>
            </TouchableOpacity>

            {/* Task 2: Share anonymous link */}
            <TouchableOpacity
              style={styles.taskCard}
              onPress={handleShareLinkTask}
              activeOpacity={0.7}
            >
              <View style={styles.taskLeft}>
                <View style={[styles.checkCircle, checklist.linkShared && styles.checkDone]}>
                  <Text style={styles.checkText}>{checklist.linkShared ? '✓' : '🔗'}</Text>
                </View>
                <Text style={[styles.taskLabel, checklist.linkShared && styles.taskLabelDone]}>
                  Share anonymous link
                </Text>
              </View>
              <View style={styles.taskRight}>
                <View style={styles.bonusBadge}>
                  <Text style={styles.bonusText}>+30%</Text>
                </View>
                <Text style={styles.arrowIcon}>›</Text>
              </View>
            </TouchableOpacity>

            {/* Task 3: Reply to a message */}
            <TouchableOpacity
              style={styles.taskCard}
              onPress={() => {
                onClose();
                if (onGoToInbox) onGoToInbox();
              }}
              activeOpacity={0.7}
            >
              <View style={styles.taskLeft}>
                <View style={[styles.checkCircle, checklist.replied && styles.checkDone]}>
                  <Text style={styles.checkText}>{checklist.replied ? '✓' : '💬'}</Text>
                </View>
                <Text style={[styles.taskLabel, checklist.replied && styles.taskLabelDone]}>
                  Reply to a message
                </Text>
              </View>
              <View style={styles.taskRight}>
                <View style={styles.bonusBadge}>
                  <Text style={styles.bonusText}>+20%</Text>
                </View>
                <Text style={styles.arrowIcon}>›</Text>
              </View>
            </TouchableOpacity>

            {/* Task 4: Add link to your Insta bio */}
            <TouchableOpacity
              style={styles.taskCard}
              onPress={handleCopyBioLink}
              activeOpacity={0.7}
            >
              <View style={styles.taskLeft}>
                <View style={[styles.checkCircle, checklist.instaBioAdded && styles.checkDone]}>
                  <Text style={styles.checkText}>{checklist.instaBioAdded ? '✓' : '⭕'}</Text>
                </View>
                <Text style={[styles.taskLabel, checklist.instaBioAdded && styles.taskLabelDone]}>
                  Add link to your Insta bio
                </Text>
              </View>
              <View style={styles.taskRight}>
                <View style={styles.bonusBadge}>
                  <Text style={styles.bonusText}>+10%</Text>
                </View>
                <Text style={styles.arrowIcon}>›</Text>
              </View>
            </TouchableOpacity>

            {/* Section: Level up your hustle! */}
            <View style={[styles.sectionHeader, { marginTop: 28 }]}>
              <Text style={styles.sectionTitle}>↗️ Level up your hustle!</Text>
            </View>

            {/* Confessions Game Card */}
            <View style={styles.confessionsCard}>
              <View style={styles.confessionsTop}>
                <Text style={styles.lockIcon}>{checklist.confessionShared ? '🔓' : '🔒'}</Text>
                <View style={styles.bonusBadgeOrange}>
                  <Text style={styles.bonusTextOrange}>+30%</Text>
                </View>
              </View>
              <Text style={styles.confessionsLogo}>Confessions</Text>
              <Text style={styles.confessionsDesc}>
                Know your friend's deepest secrets
              </Text>
              <TouchableOpacity
                style={styles.shareGameButton}
                onPress={() => {
                  if (onToggleChecklistItem) onToggleChecklistItem('confessionShared', true);
                  if (onSelectGameMode) onSelectGameMode('CONF');
                  onClose();
                }}
                activeOpacity={0.8}
              >
                <Text style={styles.shareGameButtonText}>Share game</Text>
              </TouchableOpacity>
            </View>
          </ScrollView>
        </View>
      </SafeAreaView>
    </Modal>
  );
};

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: '#0c1017',
  },
  container: {
    flex: 1,
    backgroundColor: '#0c1017',
  },
  header: {
    height: 60,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingHorizontal: 18,
    borderBottomWidth: 1,
    borderBottomColor: 'rgba(255, 255, 255, 0.08)',
  },
  backButton: {
    width: 40,
    height: 40,
    justifyContent: 'center',
  },
  backArrow: {
    fontSize: 32,
    color: colors.white,
    fontWeight: '300',
    marginTop: -4,
  },
  headerTitle: {
    fontFamily: fonts.heading || 'System',
    fontSize: 20,
    fontWeight: '800',
    color: colors.white,
  },
  viewBadge: {
    width: 40,
    height: 40,
    borderRadius: 20,
    backgroundColor: 'rgba(255,255,255,0.12)',
    justifyContent: 'center',
    alignItems: 'center',
  },
  viewEye: {
    fontSize: 22,
  },
  scrollContent: {
    padding: 18,
    paddingBottom: 40,
  },
  avatarPickerBox: {
    backgroundColor: '#161e2b',
    borderRadius: 22,
    padding: 16,
    marginBottom: 18,
    borderWidth: 1,
    borderColor: 'rgba(59, 130, 246, 0.4)',
  },
  avatarPickerTitle: {
    fontFamily: fonts.heading || 'System',
    fontSize: 15,
    fontWeight: '800',
    color: colors.white,
    marginBottom: 12,
    textAlign: 'center',
  },
  avatarGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'center',
    gap: 10,
  },
  avatarChip: {
    width: 52,
    height: 52,
    borderRadius: 26,
    backgroundColor: 'rgba(255,255,255,0.08)',
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 2,
    borderColor: 'transparent',
  },
  avatarChipSelected: {
    borderColor: '#3b82f6',
    backgroundColor: 'rgba(59, 130, 246, 0.25)',
  },
  avatarChipEmoji: {
    fontSize: 26,
  },
  banner: {
    backgroundColor: '#fed7aa',
    borderRadius: 20,
    paddingVertical: 14,
    paddingHorizontal: 16,
    marginBottom: 20,
  },
  bannerText: {
    fontFamily: fonts.heading || 'System',
    fontSize: 15,
    fontWeight: '700',
    color: '#7c2d12',
    lineHeight: 20,
  },
  progressCard: {
    backgroundColor: '#161e2b',
    borderRadius: 20,
    padding: 16,
    marginBottom: 24,
  },
  progressHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 10,
  },
  progressLabel: {
    fontFamily: fonts.heading || 'System',
    fontSize: 14,
    fontWeight: '700',
    color: 'rgba(255, 255, 255, 0.7)',
  },
  progressPercent: {
    fontFamily: fonts.heading || 'System',
    fontSize: 16,
    fontWeight: '900',
    color: colors.white,
  },
  progressBarBg: {
    height: 10,
    backgroundColor: 'rgba(255, 255, 255, 0.12)',
    borderRadius: 5,
    overflow: 'hidden',
  },
  progressBarFill: {
    height: '100%',
    backgroundColor: '#3b82f6',
    borderRadius: 5,
  },
  sectionHeader: {
    marginBottom: 12,
  },
  sectionTitle: {
    fontFamily: fonts.heading || 'System',
    fontSize: 17,
    fontWeight: '800',
    color: colors.white,
  },
  taskCard: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    backgroundColor: '#161e2b',
    borderRadius: 18,
    paddingVertical: 16,
    paddingHorizontal: 16,
    marginBottom: 10,
  },
  taskLeft: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  checkCircle: {
    width: 26,
    height: 26,
    borderRadius: 13,
    backgroundColor: 'rgba(255, 255, 255, 0.15)',
    justifyContent: 'center',
    alignItems: 'center',
  },
  checkDone: {
    backgroundColor: '#ec4899',
  },
  checkText: {
    color: colors.white,
    fontSize: 14,
    fontWeight: '900',
  },
  taskLabel: {
    fontFamily: fonts.heading || 'System',
    fontSize: 16,
    fontWeight: '700',
    color: colors.white,
  },
  taskLabelDone: {
    color: 'rgba(255, 255, 255, 0.5)',
    textDecorationLine: 'line-through',
  },
  taskRight: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  bonusBadge: {
    backgroundColor: 'rgba(236, 72, 153, 0.25)',
    borderRadius: 12,
    paddingVertical: 4,
    paddingHorizontal: 8,
  },
  bonusText: {
    fontFamily: fonts.heading || 'System',
    fontSize: 12,
    fontWeight: '800',
    color: '#f472b6',
  },
  arrowIcon: {
    fontSize: 20,
    color: 'rgba(255, 255, 255, 0.3)',
  },
  confessionsCard: {
    backgroundColor: '#f1f5f9',
    borderRadius: 24,
    padding: 20,
    marginTop: 6,
  },
  confessionsTop: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  lockIcon: {
    fontSize: 20,
    color: '#64748b',
  },
  bonusBadgeOrange: {
    backgroundColor: '#ffedd5',
    borderRadius: 12,
    paddingVertical: 4,
    paddingHorizontal: 8,
  },
  bonusTextOrange: {
    fontFamily: fonts.heading || 'System',
    fontSize: 12,
    fontWeight: '800',
    color: '#ea580c',
  },
  confessionsLogo: {
    fontFamily: fonts.logo || 'System',
    fontSize: 28,
    fontWeight: '900',
    color: '#1e40af',
    marginTop: 12,
  },
  confessionsDesc: {
    fontFamily: fonts.heading || 'System',
    fontSize: 14,
    fontWeight: '600',
    color: '#475569',
    marginTop: 4,
    marginBottom: 16,
  },
  shareGameButton: {
    alignSelf: 'flex-start',
    backgroundColor: '#1e40af',
    borderRadius: 18,
    paddingVertical: 10,
    paddingHorizontal: 18,
  },
  shareGameButtonText: {
    fontFamily: fonts.heading || 'System',
    fontSize: 14,
    fontWeight: '800',
    color: colors.white,
  },
});
