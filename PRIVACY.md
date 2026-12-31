# Happy Flow Privacy Policy

**Effective date:** December 31, 2026

Happy Flow (repository `koolroy7/MoonPhase`, package `com.aistudio.moonphase.xqvrmz`) is a private cycle and wellness tracking app. Your health and personal logs belong solely to you.

## 1. Data We Collect & How It Is Stored

- **No developer servers:** Happy Flow does not operate a backend server and does not collect, sell, rent, or transmit your personal data to the developer or any third party.
- **No ads or analytics:** The app contains no advertising SDKs, trackers, or behavioral analytics.
- **On-device storage:** Cycle logs, moods, symptoms, notes, and profile details (such as name, age, height, weight, BMI, and water intake) are stored locally on your device. Sensitive log payloads are encrypted using AES-256-GCM with keys protected by the Android Keystore.
- **Optional photos:** If you choose a profile picture from your device gallery, it is stored locally inside the app's private storage.

## 2. Optional Coarse Location (Indian Seasonal Themes)

- **Permission:** `ACCESS_COARSE_LOCATION` (optional).
- **Purpose:** Used strictly on-device to identify your broad Indian climate region (such as *North India*, *West Coast*, *South India*, *East & Northeast*, or *North Hills*) so the app can match seasonal timing automatically.
- **No coordinate storage:** Raw latitude and longitude are converted immediately into a broad region label and discarded — coordinates are never saved, logged, or uploaded.
- **Graceful fallback:** If you decline location permission, Happy Flow falls back to India's standard seasonal calendar, and you can also select any of the 6 seasons manually anytime.

## 3. Optional Google Account Backup

Google sign-in and backup are completely optional. If you connect your Google account:

- **Scope used:** Happy Flow requests only `https://www.googleapis.com/auth/drive.appdata`, which is a non-sensitive scope restricting access exclusively to the app's hidden, app-specific folder in your own Google Drive. It cannot read, edit, or see any other files in your Drive.
- **Client-side encryption:** Before any backup leaves your phone, it is encrypted locally using PBKDF2-HMAC-SHA256 and AES-256-GCM with your personal backup passphrase. Happy Flow cannot decrypt your backup without that passphrase.
- **Profile picture (optional):** If you choose to use your Google profile picture, the app fetches your basic profile photo URL and caches the image locally on your device.
- **Backup schedule:** You control whether backups run manually, on change, daily, or weekly (and optionally over Wi-Fi only).

## 4. Data Control & Deletion

- **Disconnect Google anytime:** Open **Privacy → Disconnect Google Account** in the app, or revoke access anytime in your Google Account security settings (`https://myaccount.google.com/permissions`).
- **Delete all local data:** Open **Privacy → Erase All Data** to wipe all local logs, profile data, cached photos, region preferences, and the encryption key from your device.
- **Delete cloud backup:** Remove Happy Flow's hidden app data from Google Drive under **Settings → Manage apps → Options → Delete hidden app data**.

## 5. Children's Privacy

Happy Flow is not intended for children under 13 and does not knowingly collect data from children.

## 6. Contact

If you have questions about this privacy policy or your data, please open an issue on the project repository:
https://github.com/koolroy7/MoonPhase/issues
