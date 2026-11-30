# POV — Native Android App (Kotlin + Jetpack Compose)

POV is a Gen-Z anonymous Q&A and story replies Android app (`pov.xsupreme.world/@username`), written 100% natively in **Kotlin + Jetpack Compose** with smooth spring animations, midnight-indigo UI, bundled pixel/display typography (`Pixelify Sans`, `Lilita One`, `Inter`, `Gasoek One`), Supabase REST + Realtime WebSocket sync, and native Canvas PNG story-card generation.

---

## 📱 Features & Screens

- **Animated Splash**: Indigo `#3B3DB4` screen with bouncy spring-pop `POV` outline logo (`Lilita One`) and `point of view` subtitle (`Pixelify Sans`).
- **Onboarding (Username & Profile Picture)**:
  - Live regex validation (`a-z`, `0-9`, `_`) and Supabase username availability check (`pov.xsupreme.world/@username`).
  - Native Android Photo Picker with automatic center-square cropping, 6 color swatches, and Gen-Z mascot emoji presets.
- **Main Screen (`play` & `inbox` tabs)**:
  - **Play**: Fixed glassmorphism stage with **52 custom card styles** (pixel paper, clouds, neon grids, spider-webs, sakura, matrix, CRT, halftone, sunburst, dino, cosmos, etc.), 18 native vector sticker artworks, 7 bundled Google Fonts (`Pixelify Sans`, `Lilita One`, `Press Start 2P`, `Permanent Marker`, `Bungee`, `Playfair Display`, `Caveat`), `"Aa"` horizontal mini-card switcher, drifting ambient background glow, prompt shuffler with spin animation, Edit Question bottom sheet (`max 60 chars`), Copy Link toast pill, and high-res `1080x1350` PNG story card sharing.
  - **Inbox**: Pull-to-refresh + Supabase Realtime WebSocket feed, frosted glass message cards, pulsing unread indicator dot, empty state, and `Who sent these? 👀` PRO sheet.
- **Message Detail & Reply Sheet**:
  - Customizable gradient bubble, Instagram/Snapchat/WhatsApp target selector, private reply saver, high-res Question + Reply PNG card export, Delete, and Report & Block sender.
- **Profile & Gamified Checklist**:
  - Animated profile strength bar (`+10%`, `+30%`, `+20%`, `+10%`, `+20%`), interactive checklist tasks, bio link copy, and Confessions mode shortcut.
- **Settings & Safety**:
  - Animated pill toggles (`New message alerts`, `Product updates`, `Filter offensive words`), Blocked Senders manager, `Send a test message`, legal links, Log out & reset, and Delete account confirmation sheets.

---

## 🛠️ Tech Stack

- **Language & UI**: Kotlin 2.0 + Jetpack Compose (Material 3, Compose Animation)
- **Networking & Realtime**: OkHttp 4 + Kotlinx Serialization (Supabase REST & Phoenix WebSocket)
- **Image Loading & Rendering**: Coil Compose + Native Android Canvas PNG Card Renderer
- **Edge & Database**: Cloudflare Worker (`cloudflare_worker/`) + Supabase (`supabase/schema.sql`)

---

## 📦 Building APK

Open in Android Studio (AGP 8.7+, JDK 17) or run via Gradle 8.9:

```bash
gradle assembleRelease
```

Optional Supabase credentials via environment variables or `gradle.properties`:
- `SUPABASE_URL`
- `SUPABASE_ANON_KEY`
