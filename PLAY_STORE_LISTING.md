# Google Play Store Listing & Release Details — XOLO

Complete metadata, store copy, compliance declarations, asset paths, and release build instructions ready for publishing on [Google Play Console](https://play.google.com/console).

---

## 1. Application Identity & Build Details

| Field | Value |
| :--- | :--- |
| **App Name (Play Store Title)** | `XOLO - Tic Tac Toe` *(18 / 30 chars)* or `XOLO` *(4 / 30 chars)* |
| **Package Name / Application ID** | `in.aksharanvay.tictactoe` |
| **App Slug** | `tic-tac-toe` |
| **Developer / Publisher** | `AksharAnvay` |
| **Platform** | `android` |
| **Version Name** | `1.0.0` |
| **Version Code** | `1` |
| **Minimum SDK** | `24` (Android 7.0 Nougat) |
| **Compile / Target SDK** | `36` (Android 16) |
| **App Bundle (`.aab`) for Upload** | `release/XOLO-v1.0.0-release.aab` *(built from `app/build/outputs/bundle/release/app-release.aab`)* |
| **Play Store Listing URL** | `https://play.google.com/store/apps/details?id=in.aksharanvay.tictactoe` |

---

## 2. Store Listing Copy

### App Name (Max 30 characters)
```text
XOLO - Tic Tac Toe
```
*(18 characters)*

### Short Description (Max 80 characters)
```text
Play Tic-Tac-Toe with friends or challenge the smart computer bot offline.
```
*(74 characters)*

### Full Description (Max 4,000 characters)
```text
XOLO — A Little Game. A Lot of Play.

Rediscover classic Tic-Tac-Toe in a calm, tactile, distraction-free mobile game crafted by AksharAnvay. Built from the ground up with crisp custom visuals, satisfying audio-haptic feedback, and nonstop gameplay, XOLO brings friends together on one phone or lets you test your strategy against the computer bot.

TWO WAYS TO PLAY
• Play Together (2 Players): Classic pass-and-play on one device. Hand the phone back and forth and keep score across every round.
• Play with Bot (Solo vs Computer): Choose your side (X goes first, O goes second) and pick your challenge level:
  - Easy: Relaxed play for quick warm-up rounds.
  - Medium: Smart tactical play that blocks threats and takes wins.
  - Hard: Master-level computer strategy built to test your sharpest moves.

CONTINUOUS GAMEPLAY
• Automatic Round Restart: Finish a round with a win or draw and jump straight into the next round without extra taps.
• Persistent Scoreboard: Track Wins, Losses, and Draws separately for Friend mode and Computer mode.

DESIGNED FOR PURE PLAY
• Tactile 3D-Style Board: Smooth animations, glowing winning lines, and dimensional X & O pieces.
• Light, Dark & System Themes: Seamlessly adapts to your device appearance or chosen theme.
• Custom Sound & Vibration: Crisp built-in sound effects and gentle haptic taps (both toggleable anytime in Settings).
• Offline-First & Ad-Free: Enjoy the full game anywhere with zero ads, zero tracking SDKs, and no internet connection required to play.

Have feedback or questions? Use the built-in Contact Us form right inside Settings to reach AksharAnvay directly.
```

---

## 3. Categorization & Store Contact Details

| Field | Value |
| :--- | :--- |
| **App or Game** | `Game` |
| **Category** | `Board` *(or `Puzzle`)* |
| **Tags (up to 5)** | `Tic-Tac-Toe`, `Board`, `Offline`, `Two Player`, `Casual` |
| **Free or Paid** | `Free` |
| **In-App Purchases / Ads** | `No` (No ads, no billing, no IAP) |
| **Website** | `https://www.aksharanvay.in` |
| **Support Email** | `<your verified AksharAnvay support email>` *(Pending owner fill-in)* |
| **Privacy Policy URL** | `https://app.aksharanvay.in/legal/tic-tac-toe/privacy-policy` |
| **Terms of Service URL** | `https://app.aksharanvay.in/legal/tic-tac-toe/terms-of-service` |

---

## 4. Visual Store Assets (`play_store_assets/`)

All assets are ready for direct upload in Play Console -> **Main store listing**:

| Asset Type | Dimensions | File Path |
| :--- | :--- | :--- |
| **App Icon** | `512 × 512` PNG | `play_store_assets/icon_512x512.png` |
| **Feature Graphic** | `1024 × 500` PNG | `play_store_assets/feature_graphic_1024x500.png` |
| **Phone Screenshot 1 (Home / Modes)** | `1080 × 1920` PNG | `play_store_assets/screenshots/01_choose_your_mode.png` |
| **Phone Screenshot 2 (Play Together)** | `1080 × 1920` PNG | `play_store_assets/screenshots/02_play_together.png` |
| **Phone Screenshot 3 (Play with Bot)** | `1080 × 1920` PNG | `play_store_assets/screenshots/03_play_with_bot.png` |
| **Phone Screenshot 4 (Side & Difficulty)** | `1080 × 1920` PNG | `play_store_assets/screenshots/04_pick_difficulty.png` |
| **Phone Screenshot 5 (Dark Mode)** | `1080 × 1920` PNG | `play_store_assets/screenshots/05_dark_mode.png` |
| **Phone Screenshot 6 (Settings & Controls)** | `1080 × 1920` PNG | `play_store_assets/screenshots/06_settings_themes.png` |

---

## 5. Play Console Declarations Checklist

### App Content
- **Privacy Policy:** `https://app.aksharanvay.in/legal/tic-tac-toe/privacy-policy`
- **App Access:** *All functionality is available without special access* (no login or paywall).
- **Ads:** *No, my app does not contain ads*.
- **Content Rating (IARC):** Board game with no violence, gambling, profanity, or user-generated content -> **Everyone / PEGI 3**.
- **Target Audience:** Select appropriate age groups (if including ages under 13, ensure Families Policy compliance and matching privacy text; otherwise select 13+ / 18+ as appropriate for your listing).
- **Government Apps / Financial Features / Health:** *No / Not applicable*.

### Data Safety Form Reference
Ensure your live Privacy Policy matches every item below:
- **Does your app collect or share any required user data types?** Yes (technical app registration & optional Contact Us submission over HTTPS):
  - **Device or other IDs:** App-generated random UUID (`device_id`) and Firebase Cloud Messaging `push_token` (used for app functionality / push notifications; not linked to hardware IMEI/MAC).
  - **App info and performance:** App version, build number, OS version, region, timezone, and language sent on cold launch (`POST /api/v1/token`).
  - **Personal info (Optional, user-initiated only):** Name, Email address, and optional Phone number if the user explicitly submits the Contact Us support form (`POST /api/v1/contact-us`).
- **Is data encrypted in transit?** Yes (all release network requests enforce `HTTPS`, `usesCleartextTraffic="false"`).
- **Can users request data deletion?** Yes — local data can be wiped from **Settings -> Delete all data**, and server-side deletion requests can be submitted via **Settings -> Contact us** (or your support email).

### Declared Android Permissions
- `android.permission.VIBRATE` — Haptic tap feedback during gameplay.
- `android.permission.INTERNET` — Cold-launch registration (`POST /api/v1/token`), optional Contact Us submission (`POST /api/v1/contact-us`), and Firebase Cloud Messaging.
- `android.permission.POST_NOTIFICATIONS` — Optional Android 13+ notification permission (gameplay is never blocked if denied).

---

## 6. Release Build & Upload Commands

Before generating your final production `.aab`:
1. Ensure production backend authentication (`xolo.signingSecret.release` in `local.properties` or finalized server auth scheme) is configured per `AGENTS.md` without committing secrets to Git (replace the current shared placeholder value before release).
2. Update hosted legal pages on `https://app.aksharanvay.in/legal/tic-tac-toe/*` per `docs/PRIVACY_AND_TERMS_AUDIT.md`.
3. Fill in `<your verified AksharAnvay support email>` in Section 3 above and in Play Console.
4. Verify `release/` build & unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest :app:bundleRelease
   ```
3. Upload `app/build/outputs/bundle/release/app-release.aab` (or `release/XOLO-v1.0.0-release.aab`) to **Google Play Console** -> **Release** (Closed Testing / Production) with **Play App Signing** enabled.
4. Keep `xolo-release.jks` and `keystore.properties` backed up securely offline (never commit them to Git).
