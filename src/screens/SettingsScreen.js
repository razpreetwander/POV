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
} from 'react-native';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';
import { storage } from '../services/storage';
import { sharing } from '../services/sharing';

export const SettingsScreen = ({ user, onBack, onLogout }) => {
  const [notificationsEnabled, setNotificationsEnabled] = useState(true);
  const [blockedSendersCount, setBlockedSendersCount] = useState(0);

  useEffect(() => {
    const loadSettings = async () => {
      const settings = await storage.getSettings();
      setNotificationsEnabled(settings.notifications ?? true);

      const blocked = await storage.getBlockedSenders();
      setBlockedSendersCount(blocked.length);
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
          <Text style={styles.username}>@{user?.username || 'user'}</Text>
          <Text style={styles.linkText}>
            pov.xsupreme.world/@{user?.username || 'user'}
          </Text>
          <TouchableOpacity
            style={styles.copyButton}
            onPress={handleCopyLink}
            activeOpacity={0.8}
          >
            <Text style={styles.copyButtonText}>Copy Link</Text>
          </TouchableOpacity>
        </View>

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
          <View style={styles.row}>
            <Text style={styles.rowLabel}>Blocked Senders</Text>
            <Text style={styles.rowValue}>{blockedSendersCount}</Text>
          </View>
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
    fontFamily: fonts.graphik || 'System',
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
  username: {
    fontFamily: fonts.graphik || 'System',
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
  copyButton: {
    paddingVertical: 10,
    paddingHorizontal: 28,
    borderRadius: 20,
    backgroundColor: 'rgba(255, 255, 255, 0.1)',
  },
  copyButtonText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 15,
    fontWeight: '700',
    color: colors.white,
  },
  sectionHeader: {
    fontFamily: fonts.graphik || 'System',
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
  rowLabel: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 16,
    fontWeight: '600',
    color: colors.white,
  },
  rowLabelWarning: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 16,
    fontWeight: '700',
    color: '#fbbf24',
  },
  rowLabelDanger: {
    fontFamily: fonts.graphik || 'System',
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
    color: 'rgba(255, 255, 255, 0.3)',
  },
  divider: {
    height: 1,
    backgroundColor: 'rgba(255, 255, 255, 0.06)',
    marginLeft: 18,
  },
});
