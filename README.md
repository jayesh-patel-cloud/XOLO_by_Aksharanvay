# XOLO by AKSHARANVAY

A premium, tactile Tic-Tac-Toe game for Android. Built natively with modern Kotlin, custom Canvas rendering, a pure-Kotlin deterministic game engine, and a clean MVVM architecture.

> **A Little Game. A Lot of Play.**

---

## Overview & Highlights

- **Native Android Experience:** Lightweight, fast, and responsive with high-frame-rate tactile animations.
- **Continuous Gameplay:** Automatic game restart after win/draw for both local two-player and single-player modes with smooth board resets and preserved statistics.
- **Offline First:** Fully functional without an active network connection. No third-party ad networks, trackers, or telemetry.
- **Two Distinct Game Modes:**
  - **Play with Friends:** Local pass-and-play on a single device.
  - **Play with Computer:** Three difficulty levels (Easy, Medium, Hard with provable minimax strategy).
- **Tactile Canvas Engine:** Custom-rendered slab board, inset wells, and dimensional 3D glyphs with light and dark theme palette adaptation.
- **Full Settings Suite:** Audio and haptic controls, theme toggle (Light / Dark / System), legal disclosures, native Contact Us form, and safe local data reset.

---

## Application Specifications

| Specification | Value |
| :--- | :--- |
| **Package Name** | `in.aksharanvay.tictactoe` |
| **Min SDK** | Android 7.0 (API 24) |
| **Target SDK / Compile SDK** | Android 14 (API 34) |
| **Architecture** | MVVM (Pure Kotlin Game Engine + ViewModel) |
| **Release Artifact** | Signed APK (R8 minified + resource shrunk) |
| **Release Location** | `release/XOLO-v1.0.0-release.apk` |

---

## Project Structure

```
app/src/main/java/in/aksharanvay/tictactoe/
├── MainActivity.kt            Main Activity & navigation container
├── XoloViewModel.kt           Lifecycle, board state, automatic reset & turn scheduling
├── AppConfig.kt               Central app configuration, legal URLs & API endpoints
├── game/                      Pure Kotlin rules & game logic (platform independent)
│   ├── GameEngine.kt          Turn validation, win detection & move history
│   ├── GameState.kt           Immutable board state representations
│   ├── Mark.kt                Player marks (X / O / None)
│   └── Difficulty.kt          Bot difficulty definitions (Easy, Medium, Hard)
├── ai/                        Computer opponent algorithms
│   ├── EasyAi.kt              Random legal moves
│   ├── MediumAi.kt            Win-seeking & block-oriented heuristic
│   └── HardAi.kt              Provably unbeatable Minimax with Alpha-Beta pruning
├── audio/                     Native synthesised audio effects & haptic feedback
├── data/                      Local persistence & secure storage
│   ├── SettingsRepository.kt  User preferences (sound, haptics, theme)
│   ├── ScoreRepository.kt     Lifetime and session score tracking
│   └── DeviceIdStore.kt       Unique, privacy-safe local UUID
├── net/                       AksharAnvay backend integration
│   ├── TokenApi.kt            Cold-launch Token registration
│   ├── ContactApi.kt          Signed native Contact Us form submission
│   └── RequestSigner.kt       HMAC-SHA256 request authentication
└── ui/                        Custom UI layer & rendering
    ├── screen/                Splash, Home, Game, Settings, About, Contact
    └── view/                  Custom Canvas views (BoardView, GlyphPainter, TactileButton)
```

---

## Getting Started

### Prerequisites
- Android Studio Ladybug or newer
- JDK 17 or JDK 21
- Android SDK 34 (API 34)

### Building from Source

To build and run unit tests:

```bash
# Run all unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build optimized release APK
./gradlew assembleRelease
```

The compiled release APK will be generated at:
```
app/build/outputs/apk/release/app-release.apk
```
A ready-to-share copy is also kept in the `release/` directory.

### Installing via ADB

To install on a connected physical device or emulator:

```bash
adb install -r release/XOLO-v1.0.0-release.apk
adb shell am start -n in.aksharanvay.tictactoe/.MainActivity
```

---

## Configuration

Environment variables and local configuration can be set in `local.properties` (gitignored):

```properties
sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk

# Backend API Base URLs (Optional)
xolo.apiBaseUrl.debug=http://127.0.0.1:8000
xolo.apiBaseUrl.release=https://app.aksharanvay.in

# Development signing secret (never committed to repository)
xolo.signingSecret=your-development-secret
```

> **Note on Firebase:** Place your local `google-services.json` inside the `app/` directory for Firebase messaging. This file is excluded from Git tracking via `.gitignore` to prevent credential exposure.

---

## Legal & Brand

- **Publisher:** [AksharAnvay](https://aksharanvay.in)
- **Privacy Policy:** `https://app.aksharanvay.in/legal/tic-tac-toe/privacy-policy`
- **Terms of Service:** `https://app.aksharanvay.in/legal/tic-tac-toe/terms-of-service`

Copyright © 2026 AksharAnvay. All rights reserved.
