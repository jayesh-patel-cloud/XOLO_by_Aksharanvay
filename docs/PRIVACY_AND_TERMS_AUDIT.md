# XOLO by Aksharanvay — Privacy Policy & Terms & Conditions Audit

**Application:** XOLO - Tic Tac Toe (`in.aksharanvay.tictactoe`, slug: `tic-tac-toe`)  
**Hosted Privacy Policy URL:** `https://app.aksharanvay.in/legal/tic-tac-toe/privacy-policy`  
**Hosted Terms of Service URL:** `https://app.aksharanvay.in/legal/tic-tac-toe/terms-of-service`  
**Website:** `https://www.aksharanvay.in`

---

## 1. Audit of Current Hosted Documents (`app.aksharanvay.in`)

Both URLs return HTTP `200`, **but the hosted content currently uses generic template copy with inaccuracies**:

1. **Outdated / Incomplete App Name:** Displays `"Tic Tac Toe"` instead of `"XOLO - Tic Tac Toe"` (or `"XOLO"`).
2. **Inaccurate Third-Party Services Claim:** States `"Our application may integrate third-party services (such as Google AdMob or Firebase)"`.
   - **Actual Code Behavior:** XOLO has **no Google AdMob**, **no ads**, and **no Firebase Analytics**. It integrates **Firebase Cloud Messaging (`firebase-messaging`) only** for push notifications.
3. **Inaccurate Device Identifier Description:** Mentions `"IDFV / Android ID"`.
   - **Actual Code Behavior:** Generates a random RFC 4122 UUID v4 (`device_id`) locally and does not read hardware IDs, IMEI, MAC, or `ANDROID_ID`.
4. **Missing Actual Disclosures:**
   - **Permissions:** `android.permission.INTERNET` (backend telemetry, Contact Us, FCM, external links), `android.permission.VIBRATE` (optional gameplay haptics), and `android.permission.POST_NOTIFICATIONS` (Android 13+ optional push notifications; gameplay works if denied).
   - **Local Data Stored:** Game settings (`xolo_settings`), scores (`xolo_scores`), encrypted `access_token` (`xolo_auth` + Android Keystore alias `xolo_access_token`), FCM `push_token` & `notification_permission_asked` (`xolo_push`), and anonymous `device_id` (`xolo_identity`).
   - **Backend Communication:**
     - `POST /api/v1/token` on cold launch and app resume (after >= 30s backgrounding): sends `app_slug`, `device_id`, `package_name`, `developer_account`, `platform`, `app_version`, `build_number`, `environment`, `os_version`, `region`, `timezone`, `language`, optional `push_token` + `push_token_type` (`null` when no token exists), and `push_permission_status`.
     - `POST /api/v1/contact-us` (user-initiated only): sends `name`, `email`, optional `phone`, `subject`, `message`, `app_slug`, `device_id`, `source`.
   - **Data Deletion:** **Settings -> Delete all data** wipes settings, scores, encrypted auth token + Keystore key, and caches while preserving `device_id` (`xolo_identity`) and notification registration (`xolo_push`); Android Auto Backup `backup_rules.xml` / `data_extraction_rules.xml` backs up only `xolo_identity.xml` across reinstalls; OS Settings -> Clear Data wipes all storage including `device_id`. Server-side deletion requests can be submitted via Contact Us.

---

## 2. Recommended App-Specific Copy for Backend Update

Update the hosted pages in the AksharAnvay Console (`legal_documents` for `tic-tac-toe`) to match XOLO's branding and exact practices above before Play Store release.
