# MoonPhase

A cozy, cat-themed, privacy-first Android period & cycle tracker built with Jetpack Compose, Material 3, Room, Android Keystore encryption, and optional zero-knowledge encrypted Google Account backup.

## Features

- **Welcome & Personalized Greeting**: Animated moon-cat welcome screen showing the real lunar phase, warm time-of-day greetings (`Good morning` / `Good afternoon` / `Good evening` / `Quiet night`), optional greeting name, and direct restore actions for returning users.
- **On-Device Encryption**: Daily logs (flow, moods, symptoms, wellness metrics, and journal notes) are encrypted field-by-field with **AES-256-GCM** using a non-exportable key in `AndroidKeyStore`.
- **Encrypted Google Account Backup & Restore**:
  - Opt-in backup to your own Google account's hidden **Google Drive `appDataFolder`** — invisible to other apps and zero-knowledge encrypted client-side with **PBKDF2-HMAC-SHA256 (120,000 iterations) + AES-256-GCM** before upload.
  - **Single rolling backup** updated in place with your latest logs (no duplicate clutter).
  - **Always prompts before restoring**: Shows the backup timestamp, entry count, and encryption status so you always decide whether to restore or keep your current data.
  - **Configurable backup schedule** via AndroidX WorkManager: `Manual`, `On change`, `Daily`, or `Weekly`, plus a `Wi-Fi only` toggle.
  - Local JSON backup/restore via Storage Access Framework (supports both encrypted backup envelopes and legacy JSON files).
- **Optional 4-Digit PIN Lock**: Salted **PBKDF2-HMAC-SHA256** verification with auto-lock on backgrounding (preserving state across screen rotation) and a 15-second cooldown after 5 consecutive failed attempts.
- **Statistical Cycle Prediction**:
  - Groups period bleeding days into episodes (tolerating a 1-day mid-period pause).
  - Filters physiological and IQR statistical outliers automatically.
  - Uses exponential recency weighting to predict upcoming cycles, ovulation, fertile windows, and Ogino-Knaus variability ranges.
- **Daily Check-in, Calendar & Trends**: Track flow intensity, moods, symptoms, water intake (with `+1 cup` quick-add on Today), sleep hours, basal body temperature (with inline validation), and private notes alongside real lunar phases, wellness averages, and a 6-cycle forecast.
- **Comfort & Customization**: Light (*Cream*), Dark (*Midnight*), and System themes, discreet header mode (`MP`), and screenshot/recents protection (`FLAG_SECURE`).

## Enabling Live Google Drive Backup

Google Drive OAuth (`drive.appdata` scope via Google Play Services `Identity.getAuthorizationClient`) requires **no embedded API key or `google-services.json`**, only one-time registration in Google Cloud Console:

1. Open [Google Cloud Console](https://console.cloud.google.com/) and create/select a project.
2. Enable the **Google Drive API**.
3. Configure the **OAuth consent screen** (add scope `https://www.googleapis.com/auth/drive.appdata`).
4. Create an **OAuth 2.0 Client ID** of type **Android**:
   - **Package name**: `com.aistudio.moonphase.xqvrmz`
   - **SHA-1 certificate fingerprint**: the SHA-1 of your debug or release signing keystore (you can copy it directly from the in-app setup dialog if Google shows `UNREGISTERED_ON_API_CONSOLE`).
   - *Tip for GitHub Actions builds*: To keep the same SHA-1 across every CI build, store your base64-encoded `debug.keystore` as a repository secret named `DEBUG_KEYSTORE_BASE64`.

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt               # Edge-to-edge host, OAuth consent, backup dialogs & SAF
├── backup/
│   ├── BackupCrypto.kt           # Pure-Kotlin PBKDF2-HMAC-SHA256 + AES-256-GCM envelope
│   ├── BackupModels.kt           # BackupFrequency, RemoteBackupInfo, RestorePromptState
│   ├── BackupScheduler.kt        # WorkManager periodic & on-change scheduler
│   ├── EncryptedBackupWorker.kt  # Background encrypted Drive backup worker
│   └── GoogleDriveBackupClient.kt # Play Services auth + Drive v3 appDataFolder REST client
├── data/
│   ├── CycleRepository.kt        # Room <-> CryptoManager bridge + backup export/import
│   ├── PreferencesStore.kt       # DataStore preferences, display name & backup metadata
│   └── db/                       # Room database, DAO, and encrypted entity
├── domain/
│   ├── CycleDate.kt              # Pure-Kotlin Gregorian date math (API 24+)
│   ├── CyclePredictionEngine.kt  # Episode grouping, IQR filtering, forecasting & wellness stats
│   └── Models.kt                 # Flow/mood/symptom enums, phase copy, LunarCalculator
├── security/
│   └── CryptoManager.kt          # AES-256-GCM Android Keystore & PBKDF2 PIN hashing
└── ui/
    ├── MainViewModel.kt          # Reactive state holder, welcome & backup actions
    ├── components/               # CycleOrbitRing, MoonPhaseGlyph, LogEditorSheet, BackupDialogs
    ├── screens/                  # Welcome, Onboarding, Today, Calendar, Insights, Privacy, Lock
    └── theme/                    # Material 3 Cream/Midnight themes & semantic phase colors
```

## Build & Test

Prerequisites: **JDK 17+** (JDK 21 recommended) and Android SDK (API 37).

```bash
# Run unit tests (including Robolectric and BackupCrypto tests)
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
