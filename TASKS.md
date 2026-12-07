# XOLO — Task Tracker

Source of truth: [`AGENTS.md`](AGENTS.md) plus the XOLO feature set in
[`README.md`](README.md). Every applicable checkbox must be finished and
verified before the app is reported complete.

**Status legend**

- `- [ ]` pending, blocked, or not yet verified.
- `- [x]` implemented **and** verified by a build, unit test, or on-device run.
- `N/A` not applicable; the reason is recorded inline.

**Current baseline (verified 2026-12-07)**

- Unit tests: **68 passed, 0 failed** (`0 errors, 0 skipped`).
- Lint: **0 errors, 122 warnings** (no blocking errors).
- Debug & Release builds: **SUCCESSFUL** (R8 + resource shrinking, `compileSdk = 36`, `targetSdk = 36`).
- Release App Bundle (`.aab`): **Generated & signed** (`release/XOLO-v1.0.0-release.aab`).
- Release APK: **Signed** (`release/XOLO-v1.0.0-release.apk`).
- Application ID: **`in.aksharanvay.tictactoe`**.
- Emulator verification: **Verified** on API 37 emulator (`emulator-5554`); physical Android device testing still required before production rollout.

---

## 1. Workflow and repository

- [x] Read `AGENTS.md`, `README.md`, and `BRANDING.md` before coding.
- [x] Create and maintain `TASKS.md` with actionable subtasks.
- [x] Keep the architecture simple; no unrequested features or unrelated
      rewrites.
- [x] Run build, lint, and unit tests after changes.
- [ ] Run the app on a **physical Android device** (never an emulator).
- [x] Update `README.md` with setup, configuration, and remaining work.
- [x] Do not publish/deploy without owner approval.

## 2. Common application configuration

- [x] Centralize app name, `app_slug` (`tic-tac-toe`), package name, developer
      account (`AksharAnvay`), platform, environment, and API base URL in
      `AppConfig` / `BuildConfig`.
- [x] Unique application ID `in.aksharanvay.tictactoe`.
- [x] Read version name and build number dynamically from `BuildConfig`.
- [x] Generate an app-specific random UUID `device_id` on first launch and
      persist it privately; reuse across launches/restarts/updates
      (`DeviceIdStoreTest`).
- [x] Original app icon, brand palette, and Play Store link derived from the
      package name.
- [x] Play Store link generated from the canonical package name in `AppConfig`.

## 3. Central Token API

- [x] `POST /api/v1/token` is wired to run once per cold launch with real
      app/device values; it is fire-and-forget and never blocks gameplay.
- [x] The same persisted `device_id` is reused on later launches.
- [x] Send `Accept`, `Content-Type`, and a fresh
      `X-Signature: {timestamp}:{HMAC-SHA256(secret, timestamp + ":" + path)}`
      (`RequestSignerTest`, `TokenApiTest`).
- [x] Use real `region`, `timezone`, `language`, and `os_version` values
      (`DeviceInfoTest`, `TokenPayloadTest`).
- [x] Handle timeouts, offline mode, bounded retries (3 attempts for
      `408`/`429`/`5xx`), and API errors without crashing or blocking the UI
      (`TokenApiTest`).
- [x] Store returned access tokens with an Android Keystore AES/GCM key
      (`SecureTokenStore`).
- [x] Never embed or commit a production shared secret; development
      configuration comes from untracked `local.properties`.
- [ ] **Live backend verification** — blocked: owner must supply the API base
      URL(s), development signing secret, and the actual token response JSON.
      The response parser is provisional until that contract is confirmed.
- [ ] Confirm production install authentication, request integrity, replay
      protection, and rate limiting with the backend owner before release.

## 4. Push notifications

- [x] Integrate Firebase Messaging, notification channels, and the Android 13+
      notification permission (`POST_NOTIFICATIONS`); respect denial.
- [x] Send the real `push_token`, matching `push_token_type` (`fcm_token`), and
      `push_permission_status` through the Token API.
- [x] Sync token rotation through the same `POST /api/v1/token` endpoint at the
      next cold launch; preserve the FCM token and registration during
      Delete All Data per the owner's requirement.
- [x] `com.google.gms.google-services` `4.6.0` + Firebase BoM `35.2.0`
      (Kotlin DSL); `app/google-services.json` required (not committed).
- [x] No Firebase analytics/crash reporting; no server credentials in the app.
- **Blocked (config):** supply `app/google-services.json`.
- **Blocked (backend):** confirm backend handling of refresh-only rotation
      calls; Sanctum token response key (no response example in the collection).
- [ ] On-device verification of notification delivery and permission.

## 5. Mandatory Settings screen

- [x] **Rate Us** — opens the Play listing; no forced or rewarded reviews.
- [x] **Share App** — native share sheet with app name and Play link.
- [x] **Contact Us** — native form posting to the central Contact Us API.
- [x] **Privacy Policy** — opens the confirmed public URL.
- [x] **Terms & Conditions** — opens the confirmed public URL.
- [x] **Delete All Data** — the single destructive data action in Settings.
      Shows a confirmation dialog with the consequences; Cancel changes nothing.
      After confirmation it clears progress, scores, settings, encrypted
      credentials, and caches, resets the launch guard, and restarts into a clean
      state. The `device_id` UUID (`Storage.IDENTITY`) and the FCM registration
      token / notification preferences (`Storage.PUSH`) are explicitly preserved
      (`LocalDataPolicyTest`); `FirebaseMessaging.deleteToken()` is never called.
      The former scores-only shortcut was consolidated into this one button per
      the owner's request; per-mode score reset remains available from the
      in-game New game flow.
- [x] Display version **and** build number plus AksharAnvay branding.
- [x] Notification preferences — opens system notification settings.
- N/A — sound/music/vibration already exist as gameplay settings.
- N/A — restore purchases (no billing).
- [ ] On-device verification of every Settings action and link.

## 6. Contact Us API

- [x] Submit to `POST /api/v1/contact-us` with the same signature scheme
      (`ContactApiTest`).
- [x] Auto-populate `app_slug`, `device_id`, and `source: mobile`
      (`ContactPayloadTest`).
- [x] Fields: name, email, optional phone, subject, message.
- [x] Loading, success, and error states; prevent duplicate submissions; retain
      input on failure.
- [x] Successful submission fades in a mint check-mark card, announces the
      result to accessibility services, clears every field, and briefly disables
      the button so a second tap cannot resend. Failed submissions keep the
      entered text.
- [x] Client-side validation for required fields and email format
      (`ContactValidatorTest`).
- [ ] **Live backend verification** — blocked on the API base URL and signing
      secret. The form is disabled with a clear message until configured.
- [ ] Confirm backend validation rules and error contract.

## 7. UI, performance, and privacy

- [x] Clean, responsive custom UI with 48dp touch targets and content
      descriptions.
- [x] Proper back navigation and pause/resume handling for gameplay.
- [x] Local persistence of scores and settings.
- [x] Original Canvas-drawn assets and synthesised audio; no external assets.
- [x] No ads, analytics, trackers, IMEI/MAC collection, or credential logging.
- [x] Only `INTERNET` and `VIBRATE` permissions are declared.
- [x] Release traffic is HTTPS-only; cleartext is limited to debug builds for
      the local Postman host.
- [x] Gameplay remains fully playable when the backend is unreachable or
      unconfigured.
- [x] Backups are disabled so the encrypted token and device ID are not
      restored onto another install.
- [ ] Review accessibility with TalkBack on a physical device.

## 8. Google Play release checklist

- [x] Recheck current Play policies and raise `compileSdk` / `targetSdk` to `36` (Android 16).
- [x] Validate 64-bit and 16 KB page-size compatibility (pure Kotlin/Java; no custom native `.so` libraries).
- [ ] Test the signed release build on a physical device.
- [x] Produce a signed `.aab` (`release/XOLO-v1.0.0-release.aab`) and APK locally; signing keys remain untracked.
- [x] Prepare 512×512 icon, 1024×500 feature graphic, genuine framed screenshots, descriptions, and metadata (`play_store_assets/`, `PLAY_STORE_LISTING.md`).
- [ ] Complete Data safety, ads, content rating, target audience, and account deletion/permission declarations in Play Console.
- [ ] Verify production API URL, authentication (rotate exposed dev secret), responses, legal links, and privacy/deletion handling.
- **Blocked:** production backend verification and physical Android device testing.

## 9. XOLO app-specific features (existing)

- [x] Pass-and-play friend mode.
- [x] Computer mode with Easy, Medium, and Hard opponents.
- [x] Hard AI proven never to lose by exhaustive unit test.
- [x] Mark selection (X first / O second) in computer mode.
- [x] Separate persistent scores for friend and computer modes.
- [x] Persistent sound, vibration, theme, and difficulty settings.
- [x] Light, dark, and system themes across Canvas-drawn surfaces.
- [x] Original synthesised sound effects and haptic feedback.
- [x] Animated splash, home, game, settings, about, and contact screens.
- [x] Accessibility labels, live turn announcements, and 48dp targets.
- [ ] On-device walkthrough of every screen and both themes.
- [ ] Offline/error-state walkthrough once networking is live.

## 10. Requested Features (Current Iteration)

### Feature 1: Automatic Game Restart — VS Friends & VS Bot
- [x] Schedule automatic restart upon game completion (Player X win, Player O win, or Draw).
- [x] Apply to both VS Friends and VS Computer modes.
- [x] Preserve game mode, player mark, difficulty level, and settings.
- [x] Ensure winner/draw result and score tracking are registered before resetting.
- [x] Provide smooth board transition when resetting.
- [x] Prevent multiple resets or race conditions (cancellation on back/new game/new mode).
- [x] Verify both win and draw scenarios on emulator.

### Feature 2: Home Screen — Replace Third Card with Large XOLO Title
- [x] Remove existing third card from Home screen layout.
- [x] Display `XOLO` in large, bold, prominent typography at the top.
- [x] Display two prominent cards below: "Play with friend" and "Play with computer".
- [x] Effective space distribution adhering to purple/lavender visual identity and theme.
- [x] Verify layout balance and aesthetics on emulator.

---

## Owner inputs

**Resolved**

1. `app_slug` = `tic-tac-toe`.
2. Application ID = `in.aksharanvay.tictactoe`.
3. Privacy policy URL = `https://app.aksharanvay.in/legal/tic-tac-toe/privacy-policy`.
4. Terms URL = `https://app.aksharanvay.in/legal/tic-tac-toe/terms-of-service`.
5. Push notifications are required (implementation deferred until the Firebase
   configuration is available).

**Still required (blocking live backend work)**

1. Development API base URL (confirm `http://127.0.0.1:8000` or provide the
   actual host) and the **production HTTPS** base URL.
2. Development signing secret for `X-Signature` (place it in
   `local.properties` as `xolo.signingSecret=…`; never commit it).
3. Actual `POST /api/v1/token` success and error response JSON.
4. Actual `POST /api/v1/contact-us` validation rules and error contract.
5. `google-services.json` for Firebase push notifications.
