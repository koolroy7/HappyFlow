# MoonPhase Privacy Policy

**Effective date:** December 30, 2026

MoonPhase is a private cycle and wellness tracking app. Your health and personal logs belong solely to you.

## 1. Data We Collect & How It Is Stored

- **No developer servers:** MoonPhase does not operate a backend server and does not collect, sell, rent, or transmit your personal data to the developer or any third party.
- **No ads or analytics:** The app contains no advertising SDKs, trackers, or behavioral analytics.
- **On-device storage:** Cycle logs, moods, symptoms, notes, and profile details (such as name, age, height, weight, BMI, and water intake) are stored locally on your device. Sensitive log payloads are encrypted using AES-256-GCM with keys protected by the Android Keystore.
- **Optional photos:** If you choose a profile picture from your device gallery, it is stored locally inside the app's private storage.

## 2. Optional Google Account Backup

Google sign-in and backup are completely optional. If you connect your Google account:

- **Scope used:** MoonPhase requests only `https://www.googleapis.com/auth/drive.appdata`, which restricts access exclusively to MoonPhase's hidden, app-specific folder in your own Google Drive. It cannot read, edit, or see any other files in your Drive.
- **Client-side encryption:** Before any backup leaves your phone, it is encrypted locally using PBKDF2-HMAC-SHA256 and AES-256-GCM with your personal backup passphrase. MoonPhase cannot decrypt your backup without that passphrase.
- **Profile picture (optional):** If you choose to use your Google profile picture, the app fetches your basic profile photo URL and caches the image locally on your device.
- **Backup schedule:** You control whether backups run manually, on change, daily, or weekly (and optionally over Wi-Fi only).

## 3. Data Control & Deletion

- **Disconnect Google anytime:** Open **Privacy → Disconnect Google Account** in the app, or revoke access anytime in your Google Account security settings (`https://myaccount.google.com/permissions`).
- **Delete all local data:** Open **Privacy → Erase All Data** to wipe all local logs, profile data, cached photos, and the encryption key from your device.
- **Delete cloud backup:** Remove MoonPhase's hidden app data from Google Drive under **Settings → Manage apps → MoonPhase → Options → Delete hidden app data**.

## 4. Children's Privacy

MoonPhase is not intended for children under 13 and does not knowingly collect data from children.

## 5. Contact

If you have questions about this privacy policy or your data, please open an issue on the project repository:
https://github.com/koolroy7/MoonPhase/issues
