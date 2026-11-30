# POV — Anonymous Q&A Android App

POV is a Gen-Z anonymous questions and answers platform inspired by NGL. Users can claim a `@username`, generate customizable holographic story cards, share their personal link (`pov.xsupreme.world/@username`), receive real-time anonymous messages, and share beautiful reply cards directly to Instagram Stories, Snapchat, and WhatsApp.

---

## 📱 Features

- **Onboarding & Username Claim**: Instant registration with debounced availability check (`a-z`, `0-9`, `_`).
- **Play (Story Generator)**: Iridescent holographic cards with customizable prompts, shuffle dice (🎲), avatar with edit badge, and one-tap **Copy link** / **Share!** to Instagram Stories.
- **Inbox Feed**: Real-time incoming messages, unread badge indicators, time-elapsed timestamps, and animated empty states.
- **Message Viewer & Story Reply**: Two-tone reply cards rendered directly into shareable images using `react-native-view-shot`.
- **Safety & Moderation (Play Store Mandate)**: Delete message, Block sender (IP hash blacklist), and Report message options sheet.
- **Settings & Profile**: Personal link copy, push notifications toggle, blocked count, privacy policy, terms of service, and account deletion.

---

## 🛠️ Tech Stack

- **Mobile Framework**: React Native 0.76 with Expo SDK 52
- **Backend & Database**: Supabase (PostgreSQL, Realtime pub/sub, Row Level Security)
- **Local Storage**: AsyncStorage for offline-first caching
- **Edge Routing & Web Asking**: Cloudflare Worker (`pov.xsupreme.world/@username`)
- **Typography**: `Pixelify Sans`, `Lilita One`, `Inter`, `Gasoek One`, `Graphik`
- **Branding**: Gen-Z palette (`#cdd0ee`, `#2a2cb0`, `#1a8be0`, `#1d1b4d`)

---

## 🚀 Getting Started

### 1. Install Dependencies
```bash
pnpm install
```

### 2. Configure Environment
Copy `.env.example` to `.env`:
```bash
cp .env.example .env
```
Fill in your `EXPO_PUBLIC_SUPABASE_URL` and `EXPO_PUBLIC_SUPABASE_ANON_KEY`.

### 3. Run Development Server
```bash
pnpm start
```
Scan the displayed QR code with the Expo Go app on your Android device.

---

## 🗄️ Supabase Setup

1. Create a project at [supabase.com](https://supabase.com).
2. Go to **SQL Editor** in the Supabase Dashboard.
3. Open [`supabase/schema.sql`](./supabase/schema.sql), paste the SQL code, and click **Run**.
4. Realtime updates and Row Level Security (RLS) policies will be automatically activated.

---

## 🌐 Cloudflare Edge Worker (`pov.xsupreme.world/@username`)

The worker serves the anonymous message submission page and handles anti-spam rate limiting:

1. Navigate to the worker folder:
   ```bash
   cd cloudflare_worker
   ```
2. Configure credentials in [`cloudflare_worker/wrangler.toml`](./cloudflare_worker/wrangler.toml).
3. Deploy to Cloudflare:
   ```bash
   npx wrangler deploy
   ```

---

## 📦 Building Android APK (Production)

To build a standalone `.apk` for installation on Android devices:
```bash
pnpm exec eas build -p android --profile preview
```
Or for Google Play Store release:
```bash
pnpm exec eas build -p android --profile production
```
