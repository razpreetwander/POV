const { getDefaultConfig } = require('expo/metro-config');

const config = getDefaultConfig(__dirname);

// Ensure custom font and image formats are bundled properly
config.resolver.assetExts.push('ttf', 'otf', 'webp', 'png', 'jpg');

module.exports = config;
