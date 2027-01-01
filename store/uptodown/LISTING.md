# Uptodown Publishing Kit — Happy Flow

Everything ready to copy-paste and upload in [Uptodown Developers Console](https://en.uptodown.com/developers-console).

## Files to Upload

- **APK (`v1.5.5`, 2.8 MB, release-signed):** `HappyFlow-v1.5.5.apk`
  - Direct download: https://github.com/koolroy7/HappyFlow/raw/refs/heads/apk-builds/HappyFlow-v1.5.5.apk
  - SHA-256: `bdb50d191bc9f91cb278df6a324b2fc596172955cadd8c09e4c810bd9e56f79b`
  - Signing cert: `CN=Happy Flow, O=koolroy7, L=India, C=IN` (`SHA-1: EF:18:A4:F4:E0:A4:F7:3B:BB:DC:53:87:97:0B:F1:DD:ED:87:55:B9`) — dedicated PKCS12 release keystore (valid until May 2054). Keep the `.jks` file and password backed up privately; never commit them to Git.
  - Note for Google Backup: Add the new release SHA-1 above as an Android OAuth client in Google Cloud Console (`com.aistudio.moonphase.xqvrmz`) before publishing so Google Drive backup works on `v1.5.5+`.
- **App Icon (`512×512`):** `store/uptodown/icon-512x512.png` (223 KB) or `store/uptodown/icon-512x512.jpg` (32 KB)
- **Featured Banner (`1024×500` exact):** `store/uptodown/feature-1024x500.jpg` (**117 KB**, recommended!) or `store/uptodown/feature-1024x500.png` (**224 KB** compact PNG)
- **Screenshots (`1080×2268` vertical JPEG, 5 ready):**
  1. `store/uptodown/screenshots/01-welcome.jpg` — Welcome screen (Winter dark snowman hero)
  2. `store/uptodown/screenshots/02-today-winter.jpg` — Today screen with cycle ring & Indian season strip
  3. `store/uptodown/screenshots/03-calendar-spring.jpg` — Calendar view (Spring pink theme)
  4. `store/uptodown/screenshots/04-trends-monsoon.jpg` — Cycle Trends & history chart (Monsoon teal theme)
  5. `store/uptodown/screenshots/05-profile-spring.jpg` — Profile tab with BMI & body metrics

---

## General Information Fields

| Field | Value |
| --- | --- |
| **App Name** | `Happy Flow` |
| **Operating System** | `Android` |
| **Category** | `Health & Fitness` / `Wellness` (or `Lifestyle → Health`) |
| **Package Name** | `com.aistudio.moonphase.xqvrmz` *(auto-filled on APK upload)* |
| **Version** | `1.5.5` (`versionCode: 14`) |
| **Development Stage** | `Final Release` |
| **Min SDK** | `24` (Android 7.0+) |
| **Target SDK** | `37` |
| **Official Website** | `https://github.com/koolroy7/HappyFlow` |
| **Privacy Policy** | `https://github.com/koolroy7/HappyFlow/blob/main/PRIVACY.md` |
| **Author** | `koolroy7` |
| **Nationality / Country** | `India` (no country restriction) |
| **Age Rating (PEGI)** | `PEGI 3` |
| **Language** | `English` |
| **License / Price** | `Free` (no ads, no in-app purchases) |

---

## Short Description (64 / 70 characters)

```text
Private cycle & wellness tracker with all 6 Indian season themes
```

---

## Full Description

```markdown
**Happy Flow** is a calm, private Android cycle and wellness tracker built with everyday comfort and strong on-device privacy — with no ads, no analytics, and no third-party tracking servers.

### Key Features

- **Cycle & Wellness Tracking:** Log flow levels, moods, symptoms, water intake, sleep hours, basal body temperature, and private notes in seconds.
- **Smart Cycle Predictions:** Episode grouping (handling brief mid-period pauses), outlier filtering, recency-weighted cycle averages, fertile & ovulation windows, and a 6-cycle forecast.
- **All 6 Indian Seasons (*Ritus*):** Live Light and Dark Material 3 palettes with subtle ambient seasonal animations across **Spring (Basant)**, **Summer (Grishma)**, **Monsoon (Varsha)**, **Autumn (Sharad)**, **Pre-Winter (Hemant)**, and **Winter (Shishir)** — all visible and switchable anytime. Optional coarse location detects your Indian climate zone strictly on-device (coordinates are never stored or uploaded).
- **Personal Profile Tab:** Track height, weight, auto-calculated BMI, blood group, age, daily water goal, medical notes, and a custom profile photo (or optional Google profile picture).
- **Privacy First:** Daily logs are encrypted on your phone with **AES-256-GCM** using a non-exportable key in Android Keystore. Includes an optional 4-digit PIN lock, screenshot/recents protection (`FLAG_SECURE`), and a discreet short header mode (`HF`).
- **Simple Google & Local Backups:** Back up and restore directly to your own Google Drive private app folder with one tap (or add an optional passphrase for extra protection). Full local JSON/encrypted file export and import also work offline across Android file managers.
```

---

## Version Changelog (`1.5.5`)

```text
- Signed with a dedicated production PKCS12 release certificate for store publishing.
- Google Drive backup & restore now works in one tap without requiring a backup passphrase (optional passphrase lock remains available and removable).
- Auto-backup when connecting a Google account with no existing backup, plus passphrase-free background sync schedules.
- Faster, non-blocking app launch with cached Keystore key and safe startup fallbacks.
- All 6 Indian season themes (Ritus) with Light/Dark palettes and privacy-first coarse location region detection.
- Improved Privacy screen layout and accurate backup status reporting.
```

---

## Step-by-Step Upload Checklist

1. Add the new release SHA-1 (`EF:18:A4:F4:E0:A4:F7:3B:BB:DC:53:87:97:0B:F1:DD:ED:87:55:B9`) as an Android OAuth client in Google Cloud Console (`com.aistudio.moonphase.xqvrmz`).
2. Create a free developer account / sign in at **https://en.uptodown.com/developers-console**.
3. Open **Apps → Add new app**.
4. Upload **`HappyFlow-v1.5.5.apk`**, **`icon-512x512.png`** as the Icon, and **`feature-1024x500.png`** as the Featured Image.
5. Paste the **General Information**, **Short Description**, **Full Description**, and **Changelog** from above.
6. Upload 4+ vertical phone screenshots (Welcome, Today, Calendar, Trends, Profile/Privacy) and submit for review.
7. Uptodown automatically runs a VirusTotal security scan and reviews the listing before publishing.
