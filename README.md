# XOLO by AKSHARANVAY

A premium, tactile tic-tac-toe game for Android. Built natively in Kotlin with
custom Canvas rendering, a pure-Kotlin game engine, and a small MVVM layer.

> **A Little Game. A Lot of Play.**

---

## Build status

| Item | Result |
| --- | --- |
| Unit tests | **64 passed, 0 failed** |
| Release build | **BUILD SUCCESSFUL** (R8 + resource shrinking) |
| APK signature | **Verified** — APK Signature Scheme v2 |
| APK size | **1,315,326 bytes (~1.26 MiB)** — well under the 10 MB limit |
| Application ID | **`in.aksharanvay.tictactoe`** |
| Minimum Android | **7.0 (API 24)** |
| Target / compile SDK | 34 (Android 14) |
| Device test | Not run — no ADB device was attached to this machine |

---

## Download / install

The signed release APK is at:

```
dist/XOLO-1.0.0-release.apk
```

SHA-256:

```
762fbc401dc63ec8affa843196311aeb92ae9bbb457cb64e8506b133be12c709
```

Install with ADB:

```bash
adb install -r dist/XOLO-1.0.0-release.apk
```

Launch:

```bash
adb shell am start -n in.aksharanvay.tictactoe/.MainActivity
```

> Requires a connected device with USB debugging enabled (`adb devices` must
> list it). No device was available during this build, so on-device behaviour
> was not verified.

---

## Features

- **Two modes** — pass-and-play with a friend, or play the computer.
- **Three computer levels**
  - *Easy* — relaxed, random legal moves.
  - *Medium* — takes wins, blocks losses, prefers the centre.
  - *Hard* — full minimax with alpha-beta pruning. Provably never loses.
- **Choose your mark** in computer mode (X moves first, O moves second).
- **Score tracking** kept separately for friend mode and computer mode, and
  persisted across launches.
- **Persistent settings** — sound, vibration, theme, and difficulty.
- **Light / dark / system theme** with a full palette swap, including
  Canvas-drawn surfaces.
- **Original sound design** — six tiny synthesised WAV effects (tap, place X,
  place O, win, draw, start). No external audio libraries.
- **Haptic feedback** with graceful fallback on devices without a vibrator.
- **Animated splash, home, game, settings, about and contact screens.**
- **Mandatory Settings actions** — Rate Us, Share App, Contact Us, Privacy
  Policy, Terms & Conditions, and Delete All Data.
- **Central Token API** — one signed `POST /api/v1/token` per cold launch when a
  backend is configured. Never blocks gameplay.
- **Native Contact Us form** — signed `POST /api/v1/contact-us` with loading,
  success, and error states; a single attempt prevents duplicates.
- **Accessibility** — content descriptions, live turn announcements, 48dp touch
  targets, and screen-reader-friendly custom controls.
- **Offline-first.** Gameplay needs no network. No ads, no analytics, no
  trackers; `INTERNET` is used only for the optional backend calls above.

---

## Screens

| Screen | Purpose |
| --- | --- |
| Splash | Animated logo, wordmark and tagline. |
| Home | Brand hero, mode cards, settings and about entry points. |
| Game | Score strip, turn card, tactile board, restart and new game. |
| Setup overlay | Mark choice and difficulty for computer mode. |
| Settings | Feel, look, opponent, support, legal links, data controls. |
| Contact | Native name/email/phone/subject/message form. |
| About | Brand story, version, credits. |

---

## Architecture

```
app/src/main/java/in/aksharanvay/tictactoe/
├── MainActivity.kt            Activity, navigation, theme selection
├── XoloViewModel.kt           Game lifecycle, AI scheduling, persistence
├── AppConfig.kt               Central app/API/legal configuration
├── game/                      Pure Kotlin rules (no Android imports)
│   ├── Mark.kt  GameStatus.kt  GameState.kt
│   ├── GameEngine.kt          Win detection, move validation
│   ├── MoveOutcome.kt  Difficulty.kt  GameMode.kt
├── ai/
│   ├── XoloAi.kt  AiFactory.kt
│   ├── EasyAi.kt  MediumAi.kt  HardAi.kt
├── data/
│   ├── KeyValueStore.kt  SharedPreferences-backed storage
│   ├── SettingsRepository.kt  ScoreRepository.kt
│   ├── DeviceIdStore.kt  Persistent random UUID
│   ├── Storage.kt  Named preference files
│   ├── XoloSettings.kt  ThemeMode.kt
├── net/
│   ├── RequestSigner.kt  HMAC-SHA256 request signature
│   ├── Json.kt  Minimal request-body writer
│   ├── HttpTransport.kt  HttpURLConnection POST seam
│   ├── DeviceInfo.kt  Region, timezone, language, OS version
│   ├── TokenPayload.kt  Token API body + factory
│   ├── TokenApi.kt  Bounded-retry cold-launch registration
│   ├── TokenRegistrar.kt  Once-per-process orchestration
│   ├── TokenResponseParser.kt  Response token extraction
│   ├── SecureTokenStore.kt  Keystore AES/GCM token storage
│   ├── ContactPayload.kt  Contact body, factory, validation
│   └── ContactApi.kt  Single-attempt contact submission
├── audio/
│   ├── SoundManager.kt  Haptics.kt  FeedbackController.kt
└── ui/
    ├── XoloNavigator.kt  PlatformIntents.kt
    ├── state/XoloUiState.kt   UI state + one-shot events
    ├── state/ContactUiState.kt
    ├── screen/                Splash, Home, Game, Settings, Contact, About
    └── view/                  Custom Canvas views
        ├── GlyphPainter.kt    Dimensional X/O rendering
        ├── BoardView.kt       The board slab, wells and pieces
        ├── TactileButton.kt   Layered, springy cards
        ├── SegmentedControl.kt  ScoreStripView.kt
        ├── ToggleRowView.kt   XoloSwitch.kt
        ├── MarkGlyphView.kt   ThinkingIndicator.kt
        ├── AmbientPlaygroundView.kt  XoloDialog.kt
        └── XoloPalette.kt     Theme-aware colours for Canvas code
```

- **No XML data binding, no DI framework, no Compose, no Flutter.**
- Game rules are platform-free and unit tested directly on the JVM.
- Custom views read colours through `XoloPalette`, so both themes drive
  everything, including painted surfaces.
- `in` is a reserved Kotlin keyword, so Kotlin sources write the package as
  `` `in`.aksharanvay.tictactoe ``. The compiled package and installed
  application ID are both `in.aksharanvay.tictactoe`.

### Design tokens

Centralised in `app/src/main/res/values/`:

- `colors.xml` — raw brand palette.
- `themes.xml` — `Theme.Xolo.Light` / `Theme.Xolo.Dark` attribute mappings.
- `attrs.xml` — custom colour attributes.
- `dimens.xml` — spacing, radii, touch targets.
- `styles.xml` — typography and form-field styles.
- `integers.xml` — animation durations.

---

## Configuration

`local.properties` is gitignored. Add the backend values for your environment:

```properties
sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk

# Shared fallback, or override per build type.
xolo.apiBaseUrl=http://127.0.0.1:8000
xolo.apiBaseUrl.debug=http://127.0.0.1:8000
xolo.apiBaseUrl.release=https://your-production-host.example

# Development-only signature secret. Never commit it.
xolo.signingSecret=your-development-secret
```

| Build type | Base URL default | Signing secret |
| --- | --- | --- |
| `debug` | `http://127.0.0.1:8000` | `xolo.signingSecret` |
| `release` | `xolo.apiBaseUrl.release` (must be HTTPS) | **Always empty** |

- `AGENTS.md` forbids embedding a production shared secret in an APK. Release
  builds therefore leave `API_SIGNING_SECRET` empty until the backend owner
  supplies a secure installation-authentication scheme.
- Token and contact calls are skipped gracefully when either the base URL or
  secret is missing; the game remains fully playable.
- Debug builds allow cleartext traffic for the local Postman host. Release
  builds set `usesCleartextTraffic="false"`.
- Confirmed legal pages:
  - Privacy: `https://app.aksharanvay.in/legal/tic-tac-toe/privacy-policy`
  - Terms: `https://app.aksharanvay.in/legal/tic-tac-toe/terms-of-service`

### Backend behaviour

- `POST /api/v1/token` runs once per cold launch, off the main thread, with a
  fresh `X-Signature: {timestamp}:{HMAC-SHA256(secret, timestamp + ":" + path)}`.
- Retries are bounded to three attempts for timeouts, `408`, `429`, and `5xx`;
  `4xx` responses fail immediately.
- The `device_id` is a private random UUID reused across launches and updates.
- Returned access tokens are encrypted with an Android Keystore AES/GCM key.
- Contact Us is single-attempt by design. A successful submit shows an animated
  confirmation, clears the form, and briefly locks the button against duplicate
  sends; a failed submit keeps the entered text.

### Push notifications (Firebase Cloud Messaging)

FCM is implemented. Requires **`app/google-services.json`** (not committed) and
the **Google Services Gradle plugin `4.6.0`** + **Firebase BoM `35.2.0`**.
Only `com.google.firebase:firebase-messaging` is added; **no analytics or crash
reporting** (AGENTS.md).

- `com.google.gms.google-services` (root, `apply false`) + applied in `:app`.
- **`POST_NOTIFICATIONS`** on Android 13+; a Settings → **Notifications** entry
  opens system notification settings. App usage is never blocked on denial.
- `push_token`, `push_token_type = "fcm_token"`, `push_permission_status`
  (`granted`/`denied`/`unknown`) are sent through `POST /api/v1/token`.
- `XoloMessagingService` persists `onNewToken`; **rotation syncs at the next
  cold launch** (no separate endpoint, no inflated launch counts). Valid server
  registrations are preserved when a token is temporarily unavailable.
- Notification channel `xolo_game_updates` + `ic_notification` small icon.
- **Delete All Data** is the single destructive Settings action. After the
  confirmation dialog it clears `Storage.SETTINGS`, `Storage.SCORES`, and
  `Storage.AUTH`, clears the encrypted `SecureTokenStore`, resets the launch
  guard, and wipes cache directories before restarting. The `device_id` UUID in
  `Storage.IDENTITY` and the FCM token plus notification preferences in
  `Storage.PUSH` are explicitly preserved (`LocalDataPolicy`), so identity and
  push registration survive a local wipe; `FirebaseMessaging.deleteToken()` is
  never called. No Firebase server credentials are embedded in the app.

---

## Backend contract

Confirmed in **`AksharAnvay_Console.postman_collection.json`** (read it; do not
invent values):

- **Base URL:** `https://app.aksharanvay.in`
- **Signature:** `X-Signature: {timestamp}:{hex HMAC-SHA256(secret, timestamp + ":" + path)}`,
  path e.g. `/api/v1/token`, `/api/v1/contact-us`; `Accept` + `Content-Type: application/json`.
- **Signing secret default (development only):** `aksharanvay_hmac_secret_2026`.
  **Never embed a production secret in an APK;** release `API_SIGNING_SECRET`
  stays empty until a secure installation-auth scheme is provided.
- **`POST /api/v1/token`** body: `app_slug` (`tic-tac-toe`), `device_id`,
  `package_name`, `developer_account` (`AksharAnvay`), `platform` (`android`),
  `app_version`, `build_number`, `environment`, `os_version`, `region`,
  `timezone`, `language`, `push_token`, `push_token_type`, `push_permission_status`.
  Returns a **Sanctum access token** (parser accepts `access_token`/`token`, root
  or `data`; no response example in the collection, so confirm exact key).
- **`POST /api/v1/contact-us`** body: `app_slug`, `device_id`, `source=mobile`,
  `name`, `email`, `phone` (optional), `subject`, `message`.

---

## Build

The project builds with the Gradle wrapper. On this machine the Windows
toolchain was used from WSL, pinned to Android Studio's bundled JDK 21.

**Windows (recommended helper):**

```bat
tools\gradle.bat :app:testDebugUnitTest
tools\gradle.bat :app:lintDebug
tools\gradle.bat :app:assembleRelease
```

`tools\gradle.bat` sets `JAVA_HOME` to Android Studio's JBR and forwards all
arguments to `gradlew.bat`. If your JDK/SDK paths differ, either edit that file
or set `JAVA_HOME` yourself and call `gradlew.bat` directly.

**Plain Gradle:**

```bat
set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
gradlew.bat :app:testDebugUnitTest :app:assembleRelease
```

Outputs:

```
app/build/outputs/apk/release/app-release.apk
app/build/test-results/testDebugUnitTest/
app/build/reports/lint-results-debug.html
```

---

## Testing

Run the JVM suite:

```bat
tools\gradle.bat :app:testDebugUnitTest
```

Coverage:

- **`GameEngineTest` (11)** — empty board, turn order, all 8 winning lines for
  both X and O, draws, occupied cells, out-of-range moves, no moves after a
  win, shrinking move lists, clean restart, `findWin` for every line.
- **`AiTest` (12)** — legal moves for Easy; Easy returns null when finished;
  Medium wins/blocks/centre; Hard wins/blocks/centre; Hard returns null on a
  full board; **exhaustive proof** that Hard never loses as X or O against every
  possible human reply.
- **`SettingsRepositoryTest` (3)** — defaults, round-trip persistence, invalid
  stored enums fall back safely.
- **`ScoreRepositoryTest` (6)** — zeroed start, friend/computer accumulation,
  persistence, reset-all, per-mode reset, label mapping.
- **`DeviceIdStoreTest` (3)** — UUID creation, reuse, and regeneration after
  clearing.
- **`RequestSignerTest` (3)** — known HMAC-SHA256 vector, header format, and
  freshness across timestamp/path.
- **`JsonTest` (3)** — field order, escaping, nested objects and arrays.
- **`DeviceInfoTest` (3)** — positive, negative, and UTC offset formatting.
- **`TokenPayloadTest` (2)** — real app/device fields and null region handling.
- **`TokenResponseParserTest` (4)** — root/nested token keys and malformed
  responses.
- **`TokenApiTest` (5)** — signed request, transient retry, no retry on `401`,
  bounded retries, and unconfigured no-op.
- **`ContactPayloadTest` (2)** — trimming, mobile source, optional phone.
- **`ContactValidatorTest` (4)** — required fields, email format, optional phone.
- **`ContactApiTest` (3)** — signed mobile payload, backend errors, and
  unconfigured no-op.

Current result: **64 tests, 0 failures, 0 errors, 0 skipped.**

---

## APK verification

```bash
# size
stat -c%s dist/XOLO-1.0.0-release.apk      # 1315326

# signature
apksigner verify --verbose --print-certs dist/XOLO-1.0.0-release.apk

# manifest summary
aapt dump badging dist/XOLO-1.0.0-release.apk
```

Signing certificate:

```
CN=XOLO by AKSHARANVAY, OU=AKSHARANVAY, O=AKSHARANVAY, L=Pune, ST=Maharashtra, C=IN
SHA-256: 42a89f6fd2ae183f9de92b1fc7cf9428cda6c488438ae04a488ac83187166689
```

The signing keystore (`xolo-release.jks`) and `keystore.properties` are
**gitignored** and stay local. Keep them safe: the same key is required to ship
updates. See `BRANDING.md` for regenerating signing material.

---

## Rebranding

XOLO ships with a placeholder brand that is intentionally easy to replace.
See **[BRANDING.md](BRANDING.md)** for:

- Replacing the logo and launcher icons.
- Updating brand colours for light and dark themes.
- Changing the wordmark and signature.

---

## License / ownership

XOLO is a product of **AKSHARANVAY**. The name, wordmark and visual identity are
placeholders for the brand and may be replaced.
