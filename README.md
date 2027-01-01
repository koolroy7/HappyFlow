# Happy Flow

A warm, privacy-first Android cycle & wellness tracker dedicated to thoughtful everyday care — featuring a cheerful **snowman with a red muffler** icon, **all 6 Indian seasonal themes (*Ritus*)**, a personal **Profile** tab with BMI & hydration tracking, **AES-256-GCM** on-device encryption, and optional encrypted **Google Drive** & local backup.

## Latest Release Download

- **Latest Release-Signed APK (v1.5.5):** [Download HappyFlow-v1.5.5.apk](https://github.com/koolroy7/HappyFlow/raw/refs/heads/apk-builds/HappyFlow-v1.5.5.apk) *(dedicated release key; see [Uptodown Kit](store/uptodown/LISTING.md))*
- **All APK Builds:** [apk-builds branch](https://github.com/koolroy7/HappyFlow/tree/apk-builds)
- **Privacy Policy:** [PRIVACY.md](PRIVACY.md)
- **Package ID:** `com.aistudio.moonphase.xqvrmz` (kept consistent across updates)
- **SHA-256 (`v1.5.5`):** `bdb50d191bc9f91cb278df6a324b2fc596172955cadd8c09e4c810bd9e56f79b`

## Features

- **Welcome & Personalized Greeting**: Friendly snowman-themed welcome screen with live Indian seasonal atmosphere, time-of-day greetings (`Good morning` / `Good afternoon` / `Good evening` / `Quiet night`), mandatory display name for personalized greetings, and one-tap Google or local backup restore.
- **India Season-Sensitive Themes (All 6 *Ritus* Visible)**:
  - Live **Light** and **Dark** Material 3 palettes plus subtle ambient seasonal particles across every hero banner:
    - **Spring** (*Basant*) — blossom pink & drifting petals
    - **Summer** (*Grishma*) — golden sunshine & warm sparkles
    - **Monsoon** (*Varsha*) — misty teal & gentle raindrops
    - **Autumn** (*Sharad*) — warm amber & falling leaves
    - **Pre-Winter** (*Hemant*) — cozy lavender & twilight mist
    - **Winter** (*Shishir*) — frosty sky-blue, falling snow & crimson red-muffler accents
  - **All 6 seasons are visible & selectable** right on the **Today** tab strip and in **Privacy → Comfort & Look → India Season Theme**, alongside **Auto (Location & Date)**.
  - **Privacy-first coarse location (`ACCESS_COARSE_LOCATION`)**: Detects your broad Indian climate zone on-device (**North Hills**, **North India**, **West India**, **Central India**, **East & Northeast**, **West Coast**, **South India**) to tune monsoon/winter timing — raw coordinates are never stored or uploaded. Falls back gracefully to India's seasonal calendar if location permission is declined.
- **Profile Tab**: Personalize your profile with a custom gallery photo (zero-permission Photo Picker) or optional Google profile picture, initials fallback (`HF`), age/date of birth, blood group, height & weight with **auto-calculated BMI**, daily water goal & progress, sleep/BBT averages, and medical notes.
- **On-Device Encryption**: Daily logs (flow, moods, symptoms, wellness metrics, and private notes) are encrypted field-by-field with **AES-256-GCM** using a non-exportable key in `AndroidKeyStore`.
- **Encrypted Google Account Backup & Restore**:
  - Opt-in backup to your own Google account's hidden **Google Drive `appDataFolder`** — encrypted client-side with **PBKDF2-HMAC-SHA256 (120,000 iterations) + AES-256-GCM** before upload.
  - **Single rolling backup** updated in place with your latest logs (no duplicates).
  - **Always prompts before restoring** with the backup timestamp and entry count.
  - **Configurable backup schedule** via AndroidX WorkManager: `Manual`, `On change`, `Daily`, or `Weekly`, plus a `Wi-Fi only` toggle.
  - **Reliable local backup & restore** via Storage Access Framework (`*/*` file filter for all Android file managers, UTF-8 BOM handling, 5 MB safety cap, filename preview, and PIN auto-lock suppression during picking). Supports both passphrase-protected and legacy unencrypted JSON backups.
- **Optional 4-Digit PIN Lock**: Salted **PBKDF2-HMAC-SHA256** verification with auto-lock on backgrounding (preserving state across rotation and system pickers) and a 15-second cooldown after 5 failed attempts.
- **Statistical Cycle Prediction**: Episode grouping (tolerating a 1-day mid-period pause), physiological & IQR outlier filtering, exponential recency weighting, ovulation & fertile windows, and a 6-cycle forecast.
- **Comfort & Privacy Controls**: `System` / `Light` / `Dark` themes, discreet short header mode (`HF`), screenshot & recents protection (`FLAG_SECURE`), and clean, jargon-free UI copy.

## Enabling Live Google Drive Backup

Google Drive OAuth (`drive.appdata` non-sensitive scope via Google Play Services `Identity.getAuthorizationClient`) requires **no embedded API key or `google-services.json`**, only one-time registration in Google Cloud Console:

1. Open [Google Cloud Console](https://console.cloud.google.com/) and create/select a project.
2. Enable the **Google Drive API**.
3. Configure **Google Auth Platform**:
   - **Branding:** App name (`Happy Flow`), support email, developer contact email, homepage URL, privacy policy URL (`PRIVACY.md`), and matching authorized domain.
   - **Data Access:** Add the non-sensitive scope `https://www.googleapis.com/auth/drive.appdata`.
   - **Audience:** Set to **External** and publish to **In production** (so any Google account can sign in).
4. Under **Clients**, create an **OAuth 2.0 Client ID** of type **Android**:
   - **Package name**: `com.aistudio.moonphase.xqvrmz`
   - **SHA-1 certificate fingerprint**: the SHA-1 of your debug or release signing keystore.
   - *Tip for GitHub Actions builds*: Store your base64-encoded `debug.keystore` as a repository secret named `DEBUG_KEYSTORE_BASE64` to keep the same SHA-1 across every CI build.

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt               # Edge-to-edge host, location/OAuth/SAF launchers, root snackbars
├── backup/
│   ├── AppSignatureHelper.kt     # Signing SHA-1 helper
│   ├── BackupCrypto.kt           # Pure-Kotlin PBKDF2-HMAC-SHA256 + AES-256-GCM envelope
│   ├── BackupModels.kt           # BackupFrequency, RemoteBackupInfo, RestorePromptState
│   ├── BackupScheduler.kt        # WorkManager periodic & on-change scheduler
│   ├── EncryptedBackupWorker.kt  # Background encrypted Drive backup worker
│   └── GoogleDriveBackupClient.kt # Play Services auth + Drive v3 appDataFolder REST client
├── data/
│   ├── CycleRepository.kt        # Room <-> CryptoManager bridge + backup export/import
│   ├── PreferencesStore.kt       # DataStore preferences, profile, season & backup metadata
│   ├── ProfilePhotoStore.kt      # Private local storage for custom/Google avatars
│   └── db/                       # Room database, DAO, and encrypted entity
├── domain/
│   ├── CycleDate.kt              # Pure-Kotlin Gregorian date math (API 24+)
│   ├── CyclePredictionEngine.kt  # Episode grouping, IQR filtering, forecasting & wellness stats
│   ├── IndianSeasonEngine.kt     # India climate zones & 6-season (Ritu) theme resolver
│   ├── Models.kt                 # Flow/mood/symptom enums, phase copy, LunarCalculator
│   └── ProfileModels.kt          # UserProfile, BloodGroup, BMI & hydration helpers
├── location/
│   └── RegionLocationHelper.kt   # Privacy-first coarse location -> IndiaRegion mapper
├── security/
│   └── CryptoManager.kt          # AES-256-GCM Android Keystore & PBKDF2 PIN hashing
└── ui/
    ├── MainViewModel.kt          # Reactive state holder, profile, season & backup actions
    ├── components/               # CycleOrbitRing, SeasonVisuals, ProfileAvatar, LogEditorSheet, BackupDialogs
    ├── screens/                  # Welcome, Onboarding, Today, Calendar, Insights, Profile, Privacy, Lock
    └── theme/                    # 6 Indian season Light/Dark Material 3 palettes & typography
```

## Build & Test

Prerequisites: **JDK 17+** (JDK 21 recommended) and Android SDK (API 37).

```bash
# Run unit tests (including Robolectric, BackupCrypto, ProfileModels & IndianSeasonEngine tests)
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build signed shrunk release APK
KEYSTORE_PATH=/path/to/keystore STORE_PASSWORD=... KEY_ALIAS=... KEY_PASSWORD=... ./gradlew assembleRelease
```

The release APK is generated at `app/build/outputs/apk/release/app-release.apk`.

## Note

The repository was renamed from `koolroy7/MoonPhase` to `koolroy7/HappyFlow` (GitHub automatically redirects old links). The Android package ID (`com.aistudio.moonphase.xqvrmz`) remains unchanged so existing installations and Google Sign-In continue working seamlessly.
