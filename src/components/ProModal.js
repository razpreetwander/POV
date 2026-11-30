import React from 'react';
import {
  View,
  Text,
  Modal,
  TouchableOpacity,
  StyleSheet,
  Alert,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';

export const ProModal = ({ visible, onClose, onSubscribe }) => {
  const handleContinue = () => {
    Alert.alert(
      'POV PRO',
      'POV PRO Subscription activated! You now have unlimited sender hints and exclusive game modes.',
      [{ text: 'Awesome!', onPress: onClose }]
    );
    if (onSubscribe) onSubscribe();
  };

  return (
    <Modal
      visible={visible}
      animationType="slide"
      presentationStyle="fullScreen"
      onRequestClose={onClose}
    >
      <SafeAreaView style={styles.safeArea}>
        <View style={styles.container}>
          {/* Top Curved Banner (Matching Video Frame 16s) */}
          <View style={styles.topBanner}>
            <TouchableOpacity onPress={onClose} style={styles.topNavLeft} activeOpacity={0.7}>
              <Text style={styles.backArrow}>‹</Text>
            </TouchableOpacity>

            <View style={styles.logoBadgeContainer}>
              <Text style={styles.brandTitle}>POV</Text>
              <View style={styles.proPill}>
                <Text style={styles.proPillText}>PRO</Text>
              </View>
            </View>

            <TouchableOpacity onPress={onClose} style={styles.topNavRight} activeOpacity={0.7}>
              <Text style={styles.skipText}>skip</Text>
            </TouchableOpacity>
          </View>

          {/* Main Card Content */}
          <View style={styles.content}>
            <Text style={styles.mainHeading}>Unlock Unlimited Access</Text>

            {/* Feature List Card */}
            <View style={styles.featuresCard}>
              {/* Feature 1 */}
              <View style={styles.featureRow}>
                <Text style={styles.featureEmoji}>👀</Text>
                <View style={styles.featureTextWrapper}>
                  <Text style={styles.featureTitle}>Viewer Hints</Text>
                  <Text style={styles.featureDesc}>
                    Get hints to help you reveal your viewers
                  </Text>
                </View>
              </View>

              {/* Feature 2 */}
              <View style={styles.featureRow}>
                <Text style={styles.featureEmoji}>💌</Text>
                <View style={styles.featureTextWrapper}>
                  <Text style={styles.featureTitle}>Sender Hints</Text>
                  <Text style={styles.featureDesc}>
                    Get hints to help you reveal your senders
                  </Text>
                </View>
              </View>

              {/* Feature 3 */}
              <View style={styles.featureRow}>
                <Text style={styles.featureEmoji}>🕹️</Text>
                <View style={styles.featureTextWrapper}>
                  <Text style={styles.featureTitle}>Exclusive Games</Text>
                  <Text style={styles.featureDesc}>
                    Get access to exclusive Q&A and secret game cards
                  </Text>
                </View>
              </View>
            </View>

            {/* Bottom Sticky Action */}
            <View style={styles.footerSection}>
              <TouchableOpacity
                style={styles.continueButton}
                onPress={handleContinue}
                activeOpacity={0.85}
              >
                <Text style={styles.continueButtonText}>Continue</Text>
              </TouchableOpacity>

              <Text style={styles.pricingFootnote}>
                pro renews for ₹99.99 / week
              </Text>

              <View style={styles.legalLinks}>
                <TouchableOpacity onPress={() => Alert.alert('Privacy Policy', 'Your data is 100% private and protected.')}>
                  <Text style={styles.legalLinkText}>Privacy</Text>
                </TouchableOpacity>
                <TouchableOpacity onPress={() => Alert.alert('Restore Purchases', 'No prior active purchases found.')}>
                  <Text style={styles.legalLinkText}>Restore</Text>
                </TouchableOpacity>
                <TouchableOpacity onPress={() => Alert.alert('Terms of Service', 'Standard weekly auto-renewing terms apply.')}>
                  <Text style={styles.legalLinkText}>Terms</Text>
                </TouchableOpacity>
              </View>
            </View>
          </View>
        </View>
      </SafeAreaView>
    </Modal>
  );
};

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: '#ffffff',
  },
  container: {
    flex: 1,
    backgroundColor: '#ffffff',
  },
  topBanner: {
    height: 110,
    backgroundColor: '#ff0055',
    borderBottomLeftRadius: 36,
    borderBottomRightRadius: 36,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingHorizontal: 20,
    paddingTop: 10,
  },
  topNavLeft: {
    width: 44,
    height: 44,
    justifyContent: 'center',
  },
  backArrow: {
    fontSize: 36,
    color: colors.white,
    fontWeight: '300',
  },
  logoBadgeContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  brandTitle: {
    fontFamily: fonts.logo || 'System',
    fontSize: 32,
    fontWeight: '900',
    color: colors.white,
    letterSpacing: -1,
  },
  proPill: {
    backgroundColor: colors.white,
    paddingHorizontal: 12,
    paddingVertical: 3,
    borderRadius: 14,
  },
  proPillText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 14,
    fontWeight: '900',
    color: '#ff0055',
  },
  topNavRight: {
    paddingHorizontal: 8,
    paddingVertical: 4,
  },
  skipText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 18,
    fontWeight: '700',
    color: colors.white,
  },
  content: {
    flex: 1,
    paddingHorizontal: 24,
    paddingTop: 32,
    justifyContent: 'space-between',
    paddingBottom: 24,
  },
  mainHeading: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 34,
    fontWeight: '900',
    color: '#000000',
    textAlign: 'center',
    lineHeight: 40,
    letterSpacing: -0.5,
  },
  featuresCard: {
    backgroundColor: '#fff0f3',
    borderRadius: 28,
    padding: 24,
    marginVertical: 20,
    gap: 22,
  },
  featureRow: {
    flexDirection: 'row',
    alignItems: 'flex-start',
    gap: 16,
  },
  featureEmoji: {
    fontSize: 30,
    marginTop: 2,
  },
  featureTextWrapper: {
    flex: 1,
  },
  featureTitle: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 18,
    fontWeight: '800',
    color: '#111827',
  },
  featureDesc: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 14,
    fontWeight: '500',
    color: '#6b7280',
    marginTop: 2,
    lineHeight: 19,
  },
  footerSection: {
    alignItems: 'center',
    gap: 12,
  },
  continueButton: {
    width: '100%',
    height: 60,
    borderRadius: 30,
    backgroundColor: '#ff0055',
    justifyContent: 'center',
    alignItems: 'center',
    shadowColor: '#ff0055',
    shadowOffset: { width: 0, height: 6 },
    shadowOpacity: 0.35,
    shadowRadius: 10,
    elevation: 6,
  },
  continueButtonText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 22,
    fontWeight: '900',
    color: colors.white,
  },
  pricingFootnote: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 14,
    fontWeight: '600',
    color: '#9ca3af',
  },
  legalLinks: {
    flexDirection: 'row',
    justifyContent: 'center',
    gap: 32,
    marginTop: 8,
  },
  legalLinkText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 13,
    fontWeight: '600',
    color: '#9ca3af',
  },
});
