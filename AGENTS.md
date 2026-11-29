# AksharAnvay — Common App Development Guidelines

**Applies to:** All AksharAnvay Android apps and games (Godot, Flutter or native Android). **Company:** AksharAnvay · [https\://aksharanvay.in](https://aksharanvay.in)

## 1\. Development workflow (mandatory)

- Read this file and the owner's app-specific feature list before writing code.  
- Create `TASKS.md` combining the applicable common requirements below and every requested app-specific feature. Use `- [ ]` for pending tasks and `- [x]` only for implemented and verified tasks. Break large features into actionable subtasks.  
- Update `TASKS.md` as development progresses; record blockers and mark non-applicable conditional tasks with a reason. Never claim completion for untested or missing functionality.  
- Use stable, compatible dependencies, reusable components and a simple architecture. Do not add unrequested features or overwrite unrelated code.  
- Run available build, lint and automated tests. Run the app only on a connected physical Android device; never launch an emulator. If no device is connected, report it.  
- Do not publish or deploy without the owner's approval. Document setup and remaining work in `README.md`.

## 2\. Common application configuration

- [ ] Centralize app name, `app_slug`, `package_name`, developer account (`AksharAnvay`), platform (`android`), environment and API base URL.  
- [ ] Use a unique package name, e.g. `in.aksharanvay.tictactoe`; retrieve installed version and build number dynamically.  
- [ ] Generate an app-specific random UUID as `device_id` and store it privately. Reuse it across launches, restarts and updates; a reinstall or local data reset may create a new ID. No session ID or hardware identifiers.  
- [ ] Configure an original app icon, consistent branding and a Play Store link generated from the package name.

## 3\. Central Token API (most important)

- [ ] Call `POST /api/v1/token` as the first AksharAnvay backend API on every cold launch, subject to applicable privacy/consent requirements. Do not block offline-capable gameplay if the backend is unavailable.  
- [ ] Use the same `device_id` for subsequent launches. The backend updates the existing app/device record.  
- [ ] Handle timeouts, offline mode, bounded retries and API errors gracefully. Securely store any returned access token; use the actual backend response contract, not invented fields.

**Local base URL:** `http://127.0.0.1:8000` (Postman). On a physical Android device, use ADB reverse or the development computer's LAN address. Production base URL must be supplied by the owner; use HTTPS. Keep URLs configurable per environment.

Example JSON body (from the supplied Postman contract):

```json
{
  "app_slug": "tic-tac-toe",
  "device_id": "550e8400-e29b-41d4-a716-446655440000",
  "package_name": "in.aksharanvay.tictactoe",
  "developer_account": "AksharAnvay",
  "platform": "android",
  "app_version": "1.0.0",
  "build_number": 1,
  "environment": "production",
  "os_version": "14",
  "region": "IN",
  "timezone": "+05:30",
  "language": "en-IN",
  "push_token": null,
  "push_token_type": null,
  "push_permission_status": "unknown"
}
```

Use real app/device values: region from locale (ISO country code), timezone as current UTC offset, language from locale, and OS version from Android. Omit unavailable optional fields or send null only if accepted by backend validation. Never send sample push tokens.

### Request signature and security

- [ ] For the existing Postman-compatible development API, send `Accept: application/json`, `Content-Type: application/json` and `X-Signature: {timestamp}:{hash}`.  
- Use Unix timestamp in seconds and lowercase hexadecimal `HMAC-SHA256(secret, timestamp + ":" + path)` (secret as key, concatenated string as message). The path includes the leading `/`, e.g. `/api/v1/token`, excluding host and query. Generate a fresh signature per request.  
- Obtain development configuration from the owner; never commit or embed a production shared secret in an APK. The current timestamp/path-only signature does not authenticate the body or prevent replay on its own. Before production, confirm secure installation authentication, request integrity, replay protection and rate limiting with the backend owner. Rotate any exposed real secret. Do not invent authentication details.

## 4\. Push notifications (when enabled)

- [ ] Integrate Firebase messaging, appropriate notification channels and Android notification permission. Respect user choices; do not block app usage when denied.  
- [ ] Send the latest available `push_token`, matching `push_token_type` and `push_permission_status` through the same Token API. Use the registration type supported by the SDK and backend (e.g. `fcm_token`). Never expose Firebase server credentials in the app.  
- [ ] On token rotation, reuse `POST /api/v1/token`; no separate push-token endpoint. Preserve valid server registrations when a token is temporarily unavailable. Confirm backend handling of refresh-only calls before enabling immediate rotation sync so these calls do not inflate launch counts; otherwise sync at next launch.

## 5\. Mandatory Settings screen (every app)

- [ ] **Rate Us:** Open the app's Google Play listing; no forced or rewarded positive reviews.  
- [ ] **Share App:** Open the native Android share sheet with app name and Play Store link.  
- [ ] **Contact Us:** Native contact form integrated with the central Contact Us API.  
- [ ] **Privacy Policy:** Open the actual app-specific public privacy policy URL.  
- [ ] **Terms & Conditions:** Open the actual app-specific public terms URL.  
- [ ] **Delete Local Data:** Show a confirmation warning and clear local app data only (see below).  
- [ ] Display app version/build number and AksharAnvay branding.  
- [ ] Include notification preferences, privacy choices, sound/music/vibration or restore purchases only where applicable.

Play Store link: `https://play.google.com/store/apps/details?id={package_name}`. Use confirmed legal URLs from the owner; do not invent routes or ship broken placeholders. Legal pages must be public, accessible without login and accurate for each app.

### Delete Local Data

Show: **“Delete Local Data? This permanently removes locally saved progress, scores, preferences and app data. This cannot be undone. Data stored on our servers is not deleted.”** Provide Cancel and Delete Data buttons; cancel must change nothing.

On confirmation, clear locally saved progress, settings, files, cached data, device ID and authentication credentials; reset to the initial state and safely reinitialize the app. Clear/reset local notification registration where supported and reconcile push preferences with the backend. No separate deletion API is required for local deletion. Provide a Contact Us route for server-side privacy/deletion requests; verify ownership before server-side deletion. If an app supports account creation, implement the separate in-app and external account deletion mechanisms required by Google Play before release.

## 6\. Contact Us API

- [ ] Submit the native form to `POST /api/v1/contact-us` using the same applicable API signature/authentication. Auto-populate `app_slug`, `device_id` and `source: mobile`.  
- [ ] Provide name, email, optional phone, subject and message; follow actual backend validation. Show loading, success and error states; prevent duplicate submissions and retain form input on failure.

```json
{
  "app_slug": "tic-tac-toe",
  "device_id": "550e8400-e29b-41d4-a716-446655440000",
  "source": "mobile",
  "name": "Example User",
  "email": "user@example.com",
  "phone": null,
  "subject": "Game feedback",
  "message": "I have a suggestion for the game."
}
```

## 7\. UI, performance and privacy

- [ ] Clean, responsive UI; readable text, accessible touch targets, proper Android back navigation, safe areas and pause/resume handling.  
- [ ] Save progress locally for applicable games; avoid unnecessary loading, permissions, trackers, libraries and background work.  
- [ ] Use original or commercially licensed assets. Never collect IMEI, MAC address or unnecessary personal data; never log credentials, tokens or sensitive information.  
- [ ] AdMob only when requested: test IDs during development, applicable consent (UMP), non-disruptive placements, voluntary rewarded ads and Families compliance where applicable.  
- [ ] Login, subscriptions, billing, analytics and crash reporting only when needed. Follow applicable Play policies, including Play Billing for eligible digital purchases.

## 8\. Google Play release checklist

- [ ] Recheck current Play policies and required target SDK before release; validate 64-bit and 16 KB page-size compatibility where applicable.  
- [ ] Test signed release build on a physical Android device; verify core features, settings, links, offline/error states and permissions. Prepare signed `.aab`; protect signing keys.  
- [ ] Prepare 512×512 store icon, 1024×500 feature graphic, genuine screenshots, descriptions and support details.  
- [ ] Complete accurate Data safety, ads, content rating, target audience and applicable account deletion/permission declarations; include SDK data collection. Provide reviewer access if needed.  
- [ ] Complete applicable Play testing requirements; review pre-launch reports. Publish only distinct, useful apps with no misleading or copied content.  
- [ ] Verify actual production API URL, authentication, responses, public legal links and privacy/deletion handling. Do not claim release readiness if these are unresolved.

References: [Google Play policies](https://play.google.com/about/developer-content-policy/), [Android developer documentation](https://developer.android.com/), [Firebase messaging](https://firebase.google.com/docs/cloud-messaging).

**Final rule:** Finish and verify every applicable checkbox in `TASKS.md` before reporting the app complete. Keep the app as simple as possible.