# POV — Anonymous Q&A Android App

POV is a Gen-Z anonymous questions and answers Android app & web platform (`pov.xsupreme.world/@username`). Users can claim a `@username`, pick a custom avatar, generate multi-theme holographic and pixel story cards, receive real-time anonymous messages, write answers, and share custom story cards directly to Instagram Stories, Snapchat, and WhatsApp.

---

## 📱 Features

- **Onboarding & Avatar Picker**: Username registration with live availability check (`a-z`, `0-9`, `_`) and Gen-Z avatar selector.
- **Play (Multi-Theme Story Generator)**: 5 dynamic themes (`/PUB`, `/PIX`, `/CONF`, `/CRUSH`, `/ROAST`) with customizable prompts, dice switcher (🎲), and one-tap **Copy link** / **Share!** to Instagram Stories.
- **Gamified Profile Checklist**: Profile strength progress bar (`+10%`, `+30%`, `+20%`) with interactive avatar change, bio link copy, and Confessions mode.
- **Inbox Feed**: Real-time incoming messages, unread dot indicators, relative timestamps, and empty states.
- **Message Viewer & Story Reply**: Type your reply, save privately on device, or export combined question + reply cards into Instagram/Snapchat/WhatsApp stories using `react-native-view-shot`.
- **Safety & Moderation**: Delete message, Block/Unblock sender (IP hash blacklist), and Report message options sheet.
- **Settings & Account**: Personal link copy & share, push notifications toggle, blocked senders manager, privacy policy, terms of service, and account deletion.

---

## 🛠️ Tech Stack

- **Mobile Framework**: React Native 0.76 with Expo SDK 52
- **Backend & Database**: Supabase (PostgreSQL, Realtime pub/sub, Row Level Security)
- **Local Storage**: AsyncStorage for offline-first caching
- **Edge Routing & Web Asking**: Cloudflare Worker (`pov.xsupreme.world/@username`)
- **Typography**: `Pixelify Sans`, `Lilita One`, `Inter`, `Gasoek One`
- **Branding**: Gen-Z blue palette (`#cdd0ee`, `#2a2cb0`, `#1a8be0`, `#1d1b4d`)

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
