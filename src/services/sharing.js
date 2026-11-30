import * as Clipboard from 'expo-clipboard';
import * as Sharing from 'expo-sharing';
import { Linking, Platform } from 'react-native';

export const BASE_URL = 'https://pov.xsupreme.world';

export const sharing = {
  // Generate user personal link
  getUserLink(username) {
    const cleanUser = (username || '').replace(/^@/, '');
    return `${BASE_URL}/@${cleanUser}`;
  },

  // Copy link to clipboard
  async copyLink(username) {
    const link = this.getUserLink(username);
    await Clipboard.setStringAsync(link);
    return link;
  },

  // Share to native share sheet
  async shareLinkOrImage(options = {}) {
    const { imageUri, message } = options;
    if (imageUri && (await Sharing.isAvailableAsync())) {
      await Sharing.shareAsync(imageUri, {
        dialogTitle: 'Share your POV Story',
        mimeType: 'image/png',
      });
      return true;
    }
    return false;
  },

  // Direct Instagram Story Sharing (matching NGL flow in video)
  async shareToInstagram(imageUri) {
    try {
      const instagramUrl = 'instagram://story-camera';
      const canOpen = await Linking.canOpenURL(instagramUrl);
      if (canOpen) {
        await Linking.openURL(instagramUrl);
        return true;
      }
    } catch (e) {
      console.warn('Cannot open Instagram directly, falling back to share sheet', e);
    }

    // Fallback to native sharing
    return this.shareLinkOrImage({ imageUri });
  },

  // Direct Snapchat Sharing
  async shareToSnapchat(imageUri) {
    try {
      const snapchatUrl = 'snapchat://';
      const canOpen = await Linking.canOpenURL(snapchatUrl);
      if (canOpen) {
        await Linking.openURL(snapchatUrl);
        return true;
      }
    } catch (e) {
      console.warn('Cannot open Snapchat directly', e);
    }
    return this.shareLinkOrImage({ imageUri });
  },

  // Direct WhatsApp Sharing
  async shareToWhatsApp(text) {
    try {
      const whatsappUrl = `whatsapp://send?text=${encodeURIComponent(text)}`;
      const canOpen = await Linking.canOpenURL(whatsappUrl);
      if (canOpen) {
        await Linking.openURL(whatsappUrl);
        return true;
      }
    } catch (e) {
      console.warn('Cannot open WhatsApp', e);
    }
    return false;
  },
};
