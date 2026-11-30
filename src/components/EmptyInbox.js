import React from 'react';
import { View, Text, TouchableOpacity, StyleSheet } from 'react-native';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';

export const EmptyInbox = ({ onGetMessages }) => {
  return (
    <View style={styles.container}>
      <Text style={styles.title}>Your inbox is empty</Text>
      <Text style={styles.subtitle}>
        Share your link to get questions in your inbox!
      </Text>

      {/* 3x3 Skeleton Grid Placeholders from Video */}
      <View style={styles.grid}>
        {[...Array(9)].map((_, i) => (
          <View key={i} style={styles.placeholderCard} />
        ))}
      </View>

      {/* Bottom CTA Button */}
      <TouchableOpacity
        style={styles.ctaButton}
        onPress={onGetMessages}
        activeOpacity={0.85}
      >
        <Text style={styles.ctaText}>Get messages!</Text>
      </TouchableOpacity>
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingVertical: 24,
    paddingHorizontal: 20,
  },
  title: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 32,
    fontWeight: '900',
    color: '#ff4757',
    textAlign: 'center',
    marginTop: 10,
  },
  subtitle: {
    fontFamily: fonts.body || 'System',
    fontSize: 16,
    color: 'rgba(255, 255, 255, 0.65)',
    textAlign: 'center',
    marginTop: 8,
    marginBottom: 20,
    paddingHorizontal: 20,
  },
  grid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'center',
    gap: 16,
    maxWidth: 320,
  },
  placeholderCard: {
    width: 80,
    height: 80,
    borderRadius: 24,
    backgroundColor: 'rgba(255, 255, 255, 0.12)',
  },
  ctaButton: {
    width: '100%',
    maxWidth: 320,
    height: 60,
    borderRadius: 30,
    backgroundColor: colors.blackButton,
    justifyContent: 'center',
    alignItems: 'center',
    marginTop: 20,
    borderWidth: 1,
    borderColor: 'rgba(255, 255, 255, 0.15)',
    elevation: 4,
  },
  ctaText: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 20,
    fontWeight: '800',
    color: colors.white,
  },
});
