import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  TouchableOpacity,
  StyleSheet,
  Switch,
  Alert,
  ScrollView,
  Linking,
  Modal,
} from 'react-native';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';
import { storage } from '../services/storage';
import { sharing } from '../services/sharing';
import { ProModal } from '../components/ProModal';

export const SettingsScreen = ({ user, onBack, onLogout }) => {
  const [notificationsEnabled, setNotificationsEnabled] = useState(true);
  const [blockedSenders, setBlockedSenders] = useState([]);
  const [showBlockedModal, setShowBlockedModal] = useState(false);
  const [showProModal, setShowProModal] = useState(false);

  useEffect(() => {
    const loadSettings = async () => {
      const settings = await storage.getSettings();
      setNotificationsEnabled(settings.notifications ?? true);

      const blocked = await storage.getBlockedSenders();
      setBlockedSenders(blocked);
    };
    loadSettings();
  }, []);

  const handleToggleNotifications = async (val) => {
    setNotificationsEnabled(val);
    await storage.saveSettings({ notifications: val });
  };

  const handleCopyLink = async () => {
    await sharing.copyLink(user?.username || 'user');
    Alert.alert('Copied!', 'Your POV link was copied to your clipboard.');
  };

  const handleShareProfileLink = async () => {
    const link = sharing.getUserLink(user?.username || 'user');
    await sharing.shareLinkOrImage({
      message: `Send me anonymous messages on POV! 👀\n${link}`,
    });
  };

  const handleUnblockSender = async (hash) => {
    const updated = await storage.unblockSender(hash);
    setBlockedSenders(updated);
  };

  const handleDeleteAccount = () => {
    Alert.alert(
      'Delete Account',
      'This will permanently delete your username, all received messages, and history. This action cannot be undone.',
      [
        { text: 'Cancel', style: 'cancel' },
        {
          text: 'Delete Forever',
          style: 'destructive',
          onPress: async () => {
            await storage.clearProfile();
            await storage.saveMessages([]);
            Alert.alert('Deleted', 'Your account has been deleted.');
            if (onLogout) onLogout();
          },
        },
      ]
    );
  };

  return (
    <View style={styles.container}>
      {/* Top Header */}
      <View style={styles.header}>
        <TouchableOpacity style={styles.backButton} onPress={onBack}>
          <Text style={styles.backArrow}>‹</Text>
        </TouchableOpacity>
        <Text style={styles.headerTitle}>Settings</Text>
        <View style={{ width: 44 }} />
      </View>

      <ScrollView contentContainerStyle={styles.scrollContent}>
        {/* User Profile Card */}
        <View style={styles.card}>
          <Text style={styles.avatarLarge}>{user?.avatarEmoji || '🐵'}</Text>
          <Text style={styles.username}>@{user?.username || 'user'}</Text>
          <Text style={styles.linkText}>
            pov.xsupreme.world/@{user?.username || 'user'}
          </Text>
          <View style={styles.cardButtonsRow}>
            <TouchableOpacity
              style={styles.copyButton}
              onPress={handleCopyLink}
              activeOpacity={0.8}
            >
              <Text style={styles.copyButtonText}>Copy Link</Text>
            </TouchableOpacity>
            <TouchableOpacity
              style={[styles.copyButton, styles.shareButtonPrimary]}
              onPress={handleShareProfileLink}
              activeOpacity={0.8}
            >
              <Text style={styles.copyButtonText}>Share Link</Text>
            </TouchableOpacity>
          </View>
        </View>

        {/* POV PRO Membership Card */}
        <TouchableOpacity
          style={styles.proBanner}
          onPress={() => setShowProModal(true)}
          activeOpacity={0.85}
        >
          <View style={styles.proBannerLeft}>
            <Text style={styles.proBadge}>POV PRO</Text>
            <Text style={styles.proSub}>Unlock Sender Hints & Exclusive Games</Text>
          </View>
          <Text style={styles.chevron}>›</Text>
        </TouchableOpacity>

        {/* Preferences Section */}
        <Text style={styles.sectionHeader}>Preferences</Text>
        <View style={styles.sectionCard}>
          <View style={styles.row}>
            <Text style={styles.rowLabel}>Push Notifications</Text>
            <Switch
              value={notificationsEnabled}
              onValueChange={handleToggleNotifications}
              trackColor={{ false: '#374151', true: '#10b981' }}
              thumbColor={colors.white}
            />
          </View>
          <View style={styles.divider} />
          <TouchableOpacity
            style={styles.row}
            onPress={() => setShowBlockedModal(true)}
            activeOpacity={0.7}
          >
            <Text style={styles.rowLabel}>Blocked Senders</Text>
            <View style={styles.rowRight}>
              <Text style={styles.rowValue}>{blockedSenders.length}</Text>
              <Text style={styles.chevron}>›</Text>
            </View>
          </TouchableOpacity>
        </View>

        {/* Legal & About Section */}
        <Text style={styles.sectionHeader}>Legal & Support</Text>
        <View style={styles.sectionCard}>
          <TouchableOpacity
            style={styles.row}
            onPress={() => Linking.openURL('https://pov.xsupreme.world')}
          >
            <Text style={styles.rowLabel}>Privacy Policy</Text>
            <Text style={styles.chevron}>›</Text>
          </TouchableOpacity>
          <View style={styles.divider} />
          <TouchableOpacity
            style={styles.row}
            onPress={() => Linking.openURL('https://pov.xsupreme.world')}
          >
            <Text style={styles.rowLabel}>Terms of Service</Text>
            <Text style={styles.chevron}>›</Text>
          </TouchableOpacity>
          <View style={styles.divider} />
          <TouchableOpacity
            style={styles.row}
            onPress={() => Linking.openURL('https://pov.xsupreme.world')}
          >
            <Text style={styles.rowLabel}>Safety & Guidelines</Text>
            <Text style={styles.chevron}>›</Text>
          </TouchableOpacity>
        </View>

        {/* Danger Zone */}
        <Text style={styles.sectionHeader}>Account</Text>
        <View style={styles.sectionCard}>
          <TouchableOpacity style={styles.row} onPress={onLogout}>
            <Text style={styles.rowLabelWarning}>Log Out</Text>
            <Text style={styles.chevron}>›</Text>
          </TouchableOpacity>
          <View style={styles.divider} />
          <TouchableOpacity style={styles.row} onPress={handleDeleteAccount}>
            <Text style={styles.rowLabelDanger}>Delete Account</Text>
            <Text style={styles.chevron}>›</Text>
          </TouchableOpacity>
        </View>
      </ScrollView>

      {/* Blocked Senders Management Modal */}
      <Modal
        visible={showBlockedModal}
        transparent
        animationType="slide"
        onRequestClose={() => setShowBlockedModal(false)}
      >
        <View style={styles.modalOverlay}>
          <View style={styles.modalSheet}>
            <View style={styles.modalHeader}>
              <Text style={styles.modalTitle}>Blocked Senders</Text>
              <TouchableOpacity onPress={() => setShowBlockedModal(false)}>
                <Text style={styles.modalClose}>Done</Text>
              </TouchableOpacity>
            </View>
            {blockedSenders.length === 0 ? (
              <Text style={styles.emptyBlockedText}>
                You haven't blocked any senders yet.
              </Text>
            ) : (
              <ScrollView style={{ maxHeight: 300 }}>
                {blockedSenders.map((hash, idx) => (
                  <View key={hash} style={styles.blockedRow}>
                    <Text style={styles.blockedLabel}>
                      Anonymous Sender #{idx + 1}
                    </Text>
                    <TouchableOpacity
                      style={styles.unblockBtn}
                      onPress={() => handleUnblockSender(hash)}
                    >
                      <Text style={styles.unblockBtnText}>Unblock</Text>
                    </TouchableOpacity>
                  </View>
                ))}
              </ScrollView>
            )}
          </View>
        </View>
      </Modal>

      {/* POV PRO Modal */}
      <ProModal
        visible={showProModal}
        onClose={() => setShowProModal(false)}
      />
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#121822',
  },
  header: {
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
  headerTitle: {
    fontFamily: fonts.heading || 'System',
    fontSize: 20,
    fontWeight: '800',
    color: colors.white,
  },
  scrollContent: {
    paddingHorizontal: 20,
    paddingBottom: 40,
  },
  card: {
    backgroundColor: '#1c2432',
    borderRadius: 24,
    padding: 20,
    alignItems: 'center',
    marginVertical: 12,
  },
  avatarLarge: {
    fontSize: 42,
    marginBottom: 6,
  },
  username: {
    fontFamily: fonts.heading || 'System',
    fontSize: 24,
    fontWeight: '800',
    color: colors.white,
  },
  linkText: {
    fontFamily: fonts.body || 'System',
    fontSize: 14,
    color: colors.blue,
    marginTop: 4,
    marginBottom: 16,
  },
  cardButtonsRow: {
    flexDirection: 'row',
    gap: 10,
  },
  copyButton: {
    paddingVertical: 10,
    paddingHorizontal: 22,
    borderRadius: 20,
    backgroundColor: 'rgba(255, 255, 255, 0.1)',
  },
  shareButtonPrimary: {
    backgroundColor: '#2a2cb0',
  },
  copyButtonText: {
    fontFamily: fonts.heading || 'System',
    fontSize: 15,
    fontWeight: '700',
    color: colors.white,
  },
  proBanner: {
    backgroundColor: '#ff0055',
    borderRadius: 20,
    paddingVertical: 16,
    paddingHorizontal: 18,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    marginTop: 4,
  },
  proBannerLeft: {
    flex: 1,
  },
  proBadge: {
    fontFamily: fonts.logo || 'System',
    fontSize: 18,
    fontWeight: '900',
    color: colors.white,
  },
  proSub: {
    fontFamily: fonts.body || 'System',
    fontSize: 13,
    color: 'rgba(255,255,255,0.9)',
    marginTop: 2,
  },
  sectionHeader: {
    fontFamily: fonts.heading || 'System',
    fontSize: 14,
    fontWeight: '700',
    color: 'rgba(255, 255, 255, 0.45)',
    textTransform: 'uppercase',
    marginTop: 22,
    marginBottom: 8,
    marginLeft: 6,
    letterSpacing: 0.5,
  },
  sectionCard: {
    backgroundColor: '#1c2432',
    borderRadius: 20,
    overflow: 'hidden',
  },
  row: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingVertical: 16,
    paddingHorizontal: 18,
  },
  rowRight: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  rowLabel: {
    fontFamily: fonts.heading || 'System',
    fontSize: 16,
    fontWeight: '600',
    color: colors.white,
  },
  rowLabelWarning: {
    fontFamily: fonts.heading || 'System',
    fontSize: 16,
    fontWeight: '700',
    color: '#fbbf24',
  },
  rowLabelDanger: {
    fontFamily: fonts.heading || 'System',
    fontSize: 16,
    fontWeight: '700',
    color: '#ef4444',
  },
  rowValue: {
    fontFamily: fonts.body || 'System',
    fontSize: 15,
    color: 'rgba(255, 255, 255, 0.5)',
  },
  chevron: {
    fontSize: 22,
    color: 'rgba(255, 255, 255, 0.4)',
  },
  divider: {
    height: 1,
    backgroundColor: 'rgba(255, 255, 255, 0.06)',
    marginLeft: 18,
  },
  modalOverlay: {
    flex: 1,
    backgroundColor: 'rgba(0,0,0,0.65)',
    justifyContent: 'flex-end',
  },
  modalSheet: {
    backgroundColor: '#1c2432',
    borderTopLeftRadius: 28,
    borderTopRightRadius: 28,
    padding: 20,
    paddingBottom: 36,
  },
  modalHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 16,
  },
  modalTitle: {
    fontSize: 18,
    fontWeight: '800',
    color: colors.white,
  },
  modalClose: {
    fontSize: 16,
    fontWeight: '700',
    color: '#60a5fa',
  },
  emptyBlockedText: {
    color: 'rgba(255,255,255,0.55)',
    textAlign: 'center',
    paddingVertical: 24,
    fontSize: 15,
  },
  blockedRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingVertical: 12,
    borderBottomWidth: 1,
    borderBottomColor: 'rgba(255,255,255,0.06)',
  },
  blockedLabel: {
    color: colors.white,
    fontSize: 15,
    fontWeight: '600',
  },
  unblockBtn: {
    backgroundColor: 'rgba(255,255,255,0.12)',
    paddingHorizontal: 14,
    paddingVertical: 6,
    borderRadius: 12,
  },
  unblockBtnText: {
    color: colors.white,
    fontSize: 13,
    fontWeight: '700',
  },
});
