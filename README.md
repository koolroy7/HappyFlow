# MoonPhase

A cozy, cat-themed, **100% offline** Android period & cycle tracker built with Jetpack Compose, Material 3, Room, and Android Keystore encryption.

## Features

- **Completely Offline & Private**: Zero network permissions, no accounts, no analytics, and cloud/device backups disabled (`allowBackup="false"`).
- **On-Device Encryption**: Daily logs (flow, moods, symptoms, wellness metrics, and journal notes) are encrypted field-by-field with **AES-256-GCM** using a non-exportable key in `AndroidKeyStore`.
- **Optional 4-Digit PIN Lock**: Salted **PBKDF2-HMAC-SHA256** verification with auto-lock on backgrounding (preserving state across screen rotation) and cooldown after repeated failed attempts.
- **Statistical Cycle Prediction**:
  - Groups period bleeding days into episodes (tolerating a 1-day mid-period pause).
  - Filters physiological and IQR statistical outliers automatically.
  - Uses exponential recency weighting to predict upcoming cycles, ovulation, fertile windows, and Ogino-Knaus variability ranges.
- **Daily Check-in & Calendar**: Track flow intensity, moods, symptoms, water intake, sleep hours, basal body temperature (with validation), and private notes alongside real lunar phase calculations.
- **Trends & Insights**: Cycle regularity gauge, cycle length history chart, 6-cycle forecast, wellness averages (water, sleep, BBT), symptom/mood patterns, and recorded history.
- **Local Backup & Restore**: Export and import JSON backups directly on-device via Android's Storage Access Framework (no storage permissions required).
- **Comfort & Customization**: Light (*Cream*), Dark (*Midnight*), and System themes, discreet header mode (`MP`), and screenshot/recents protection (`FLAG_SECURE`).

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt               # Edge-to-edge host, lifecycle lock & SAF backup/restore
├── data/
│   ├── CycleRepository.kt        # Room <-> CryptoManager bridge + JSON import/export
│   ├── PreferencesStore.kt       # DataStore user preferences & PIN hash/salt
│   └── db/                       # Room database, DAO, and encrypted entity
├── domain/
│   ├── CycleDate.kt              # Pure-Kotlin Gregorian date math (API 24+)
│   ├── CyclePredictionEngine.kt  # Episode grouping, IQR filtering, forecasting & wellness stats
│   └── Models.kt                 # Flow/mood/symptom enums, phase copy, LunarCalculator
├── security/
│   └── CryptoManager.kt          # AES-256-GCM Android Keystore & PBKDF2 PIN hashing
└── ui/
    ├── MainViewModel.kt          # Reactive state holder & actions
    ├── components/               # CycleOrbitRing, MoonPhaseGlyph, LogEditorSheet
    ├── screens/                  # Today, Calendar, Insights, Privacy, Lock, Onboarding
    └── theme/                    # Material 3 Cream/Midnight themes & semantic phase colors
```

## Build & Test

Prerequisites: **JDK 17+** (JDK 21 recommended) and Android SDK (API 37).

```bash
# Run unit tests (including Robolectric)
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Every push and pull request targeting `main` automatically runs unit tests and builds the debug APK via [`.github/workflows/build.yml`](.github/workflows/build.yml).
