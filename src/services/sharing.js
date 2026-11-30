import * as Clipboard from 'expo-clipboard';
import * as Sharing from 'expo-sharing';
import { Linking, Share } from 'react-native';

export const BASE_URL = 'https://pov.xsupreme.world';

export const sharing = {
  // Generate user personal link (supports optional theme slug)
  getUserLink(username, slug = '') {
    const cleanUser = (username || '').replace(/^@/, '');
    const suffix = slug ? `/${slug}` : '';
    return `${BASE_URL}/@${cleanUser}${suffix}`;
  },

  // Copy link to clipboard
  async copyLink(username, slug = '') {
    const link = this.getUserLink(username, slug);
    await Clipboard.setStringAsync(link);
    return link;
  },

  // Share image or text to native share sheet
  async shareLinkOrImage(options = {}) {
    const { imageUri, message } = options;
    try {
      if (imageUri && (await Sharing.isAvailableAsync())) {
        await Sharing.shareAsync(imageUri, {
          dialogTitle: 'Share your POV Story',
          mimeType: 'image/png',
        });
        return true;
      }
      if (message) {
        await Share.share({ message });
        return true;
      }
    } catch (e) {
      console.warn('Native share error:', e);
    }
    return false;
  },

  // Direct Instagram Story Sharing (falls back to native share sheet)
  async shareToInstagram(imageUri, fallbackText = '') {
    try {
      const instagramUrl = 'instagram://story-camera';
      const canOpen = await Linking.canOpenURL(instagramUrl);
      if (canOpen && !imageUri) {
        await Linking.openURL(instagramUrl);
        return true;
      }
    } catch (e) {
      console.warn('Cannot open Instagram directly, falling back to share sheet', e);
    }

    // Share captured story card image via Android Share Sheet (user picks Instagram Stories)
    return this.shareLinkOrImage({ imageUri, message: fallbackText });
  },

  // Direct Snapchat Sharing
  async shareToSnapchat(imageUri, fallbackText = '') {
    try {
      const snapchatUrl = 'snapchat://';
      const canOpen = await Linking.canOpenURL(snapchatUrl);
      if (canOpen && !imageUri) {
        await Linking.openURL(snapchatUrl);
        return true;
      }
    } catch (e) {
      console.warn('Cannot open Snapchat directly', e);
    }
    return this.shareLinkOrImage({ imageUri, message: fallbackText });
  },

  // Direct WhatsApp Sharing
  async shareToWhatsApp(text, imageUri = null) {
    if (imageUri) {
      const shared = await this.shareLinkOrImage({ imageUri, message: text });
      if (shared) return true;
    }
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
    return this.shareLinkOrImage({ message: text });
  },
};
