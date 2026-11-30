import React from 'react';
import {
  View,
  Text,
  TouchableOpacity,
  Modal,
  StyleSheet,
  TouchableWithoutFeedback,
} from 'react-native';
import { colors } from '../theme/colors';
import { fonts } from '../theme/fonts';

export const ModerationSheet = ({
  visible,
  onClose,
  onDeleteMessage,
  onBlockSender,
  onReportMessage,
}) => {
  return (
    <Modal
      visible={visible}
      transparent
      animationType="slide"
      onRequestClose={onClose}
    >
      <TouchableWithoutFeedback onPress={onClose}>
        <View style={styles.overlay}>
          <TouchableWithoutFeedback>
            <View style={styles.sheetContainer}>
              {/* Handle bar */}
              <View style={styles.handle} />

              <Text style={styles.sheetTitle}>Options</Text>

              {/* Options List */}
              <View style={styles.optionsList}>
                {/* 1. Delete Message */}
                <TouchableOpacity
                  style={styles.optionRow}
                  onPress={onDeleteMessage}
                  activeOpacity={0.7}
                >
                  <View style={styles.iconCircle}>
                    <Text style={styles.optionEmoji}>🗑️</Text>
                  </View>
                  <Text style={styles.optionLabelDark}>Delete message</Text>
                  <Text style={styles.chevron}>›</Text>
                </TouchableOpacity>

                {/* 2. Block Sender */}
                <TouchableOpacity
                  style={styles.optionRow}
                  onPress={onBlockSender}
                  activeOpacity={0.7}
                >
                  <View style={[styles.iconCircle, styles.iconCircleRed]}>
                    <Text style={styles.optionEmoji}>✋</Text>
                  </View>
                  <Text style={styles.optionLabelRed}>Block sender</Text>
                  <Text style={styles.chevron}>›</Text>
                </TouchableOpacity>

                {/* 3. Report Message */}
                <TouchableOpacity
                  style={styles.optionRow}
                  onPress={onReportMessage}
                  activeOpacity={0.7}
                >
                  <View style={[styles.iconCircle, styles.iconCircleRed]}>
                    <Text style={styles.optionEmoji}>🚩</Text>
                  </View>
                  <Text style={styles.optionLabelRed}>Report message</Text>
                  <Text style={styles.chevron}>›</Text>
                </TouchableOpacity>
              </View>
            </View>
          </TouchableWithoutFeedback>
        </View>
      </TouchableWithoutFeedback>
    </Modal>
  );
};

const styles = StyleSheet.create({
  overlay: {
    flex: 1,
    backgroundColor: 'rgba(0, 0, 0, 0.65)',
    justifyContent: 'flex-end',
  },
  sheetContainer: {
    backgroundColor: colors.white,
    borderTopLeftRadius: 36,
    borderTopRightRadius: 36,
    paddingTop: 12,
    paddingBottom: 40,
    paddingHorizontal: 20,
    alignItems: 'center',
  },
  handle: {
    width: 44,
    height: 5,
    borderRadius: 3,
    backgroundColor: '#d1d5db',
    marginBottom: 16,
  },
  sheetTitle: {
    fontFamily: fonts.graphik || 'System',
    fontSize: 22,
    fontWeight: '800',
    color: '#111827',
    marginBottom: 18,
  },
  optionsList: {
    width: '100%',
    backgroundColor: '#f8fafc',
    borderRadius: 24,
    overflow: 'hidden',
    paddingVertical: 4,
  },
  optionRow: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingVertical: 14,
    paddingHorizontal: 16,
    borderBottomWidth: 1,
    borderBottomColor: '#f1f5f9',
  },
  iconCircle: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: '#f1f5f9',
    justifyContent: 'center',
    alignItems: 'center',
    marginRight: 14,
  },
  iconCircleRed: {
    backgroundColor: '#fee2e2',
  },
  optionEmoji: {
    fontSize: 20,
  },
  optionLabelDark: {
    flex: 1,
    fontFamily: fonts.graphik || 'System',
    fontSize: 18,
    fontWeight: '700',
    color: '#1e293b',
  },
  optionLabelRed: {
    flex: 1,
    fontFamily: fonts.graphik || 'System',
    fontSize: 18,
    fontWeight: '700',
    color: '#ef4444',
  },
  chevron: {
    fontSize: 24,
    color: '#94a3b8',
    fontWeight: '400',
  },
});
