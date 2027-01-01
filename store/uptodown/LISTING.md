# Uptodown Publishing Kit — Happy Flow

Everything ready to copy-paste and upload in [Uptodown Developers Console](https://en.uptodown.com/developers-console).

## Files to Upload

- **APK (`v1.5.4`, 2.8 MB):** `HappyFlow-v1.5.4.apk`
  - Direct download: https://github.com/koolroy7/HappyFlow/raw/refs/heads/apk-builds/HappyFlow-v1.5.4.apk
  - SHA-256: `0a4928063320f12c8fe573330aec0053623efc4f3241ac1b663f97d9018ac659`
  - Signing note: Currently signed with `debug.keystore` (`SHA-1: 4F:60:2C:0A:BC:BE:AA:C7:7E:73:36:41:10:3A:07:7F:0E:8D:DA:0B`) so existing installs and Google Sign-In upgrade seamlessly. Keep using the same keystore for future updates (or switch to a dedicated release keystore and add its SHA-1 to Google Cloud Console).
- **App Icon (`512×512` PNG):** `store/uptodown/icon-512x512.png`
- **Featured Banner (`1024×500` PNG):** `store/uptodown/feature-1024x500.png`
- **Screenshots (vertical phone, recommended 4+):** Capture on your phone from **Welcome**, **Today** (showing all 6 Indian seasons), **Calendar**, **Trends/Insights**, and **Profile** or **Privacy**.

---

## General Information Fields

| Field | Value |
| --- | --- |
| **App Name** | `Happy Flow` |
| **Operating System** | `Android` |
| **Category** | `Health & Fitness` / `Wellness` (or `Lifestyle → Health`) |
| **Package Name** | `com.aistudio.moonphase.xqvrmz` *(auto-filled on APK upload)* |
| **Version** | `1.5.4` (`versionCode: 13`) |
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

## Version Changelog (`1.5.4`)

```text
- Google Drive backup & restore now works in one tap without requiring a backup passphrase (optional passphrase lock remains available and removable).
- Auto-backup when connecting a Google account with no existing backup, plus passphrase-free background sync schedules.
- Faster, non-blocking app launch with cached Keystore key and safe startup fallbacks.
- All 6 Indian season themes (Ritus) with Light/Dark palettes and privacy-first coarse location region detection.
- Improved Privacy screen layout and accurate backup status reporting.
```

---

## Step-by-Step Upload Checklist

1. Create a free developer account / sign in at **https://en.uptodown.com/developers-console**.
2. Open **Apps → Add new app**.
3. Upload **`HappyFlow-v1.5.4.apk`** (attached in this project or downloadable from GitHub above).
4. Upload **`icon-512x512.png`** as the Icon and **`feature-1024x500.png`** as the Featured Image.
5. Paste the **General Information**, **Short Description**, **Full Description**, and **Changelog** from above.
6. Upload 4+ vertical phone screenshots (Welcome, Today, Calendar, Trends, Profile/Privacy) and submit for review!
7. Uptodown automatically runs a VirusTotal security scan and reviews the listing before publishing.
