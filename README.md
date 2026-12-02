<div align="center">

<img src="https://officialmelock.github.io/assets/icons/allinonebaby.png" alt="AllinOneBaby Icon" width="110" />

# AllinOneBaby

**Ultra-Clean Pastel-Luxury, 100% Offline All-in-One Baby Companion for Android (DE & EN)**  
Zero `INTERNET` Permission · Zero Accounts · Zero Subscriptions · Zero Ads

[![Release](https://img.shields.io/github/v/release/OfficialMelock/AllinOneBaby?style=for-the-badge&color=06b6d4)](https://github.com/OfficialMelock/AllinOneBaby/releases/latest)
[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(APK)-10b981?style=for-the-badge&logo=android&logoColor=white)](https://github.com/OfficialMelock/AllinOneBaby/releases/latest)
[![Offline](https://img.shields.io/badge/Network_Permission-ZERO_INTERNET-6366f1?style=for-the-badge)](#privacy-by-architecture)
[![License](https://img.shields.io/badge/License-GNU_GPL--3.0-f59e0b?style=for-the-badge)](LICENSE)
[![Ko-fi](https://img.shields.io/badge/Support-Ko--fi-ff5e5b?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/officialmelock)

<br />

<img src="docs/media/demo.gif" alt="AllinOneBaby Live Walkthrough" width="840" />

</div>

---

## Why AllinOneBaby?

Built natively in **Kotlin, Jetpack Compose, Material 3 & Room**, **AllinOneBaby** brings together everything new parents actually need during busy days and 3 AM wake-ups in a single calm, ad-free, 100% offline Android app — with instant **English ↔ German (`EN · DE`)** switching across every screen, story, checkup, and guide.

<p align="center">
  <img src="docs/media/01-home-health-feeding.png" alt="Home, Health & U-Heft, Feeding & Nursing" width="49%" />
  <img src="docs/media/02-lullabies-audiobooks-firstaid.png" alt="HQ Lullabies, Studio Audiobooks & Illustrated First Aid" width="49%" />
</p>

---

## Complete Feature Overview

### 1. Daily Care, Visual Diary Analytics, Nursing & Smart Alarm
- **1-Tap Quick Log** right from the Home dashboard (Temperature, Medicine, Feeding, and quick **Diaper Picker: Wet / Dirty / Both + Notes**) with exact timestamps.
- **Visual 7/14/30-Day Feeding, Sleep & Diaper Analytics:** Interactive trend bar charts, daily averages cockpit with % trend shift detection, Left/Right nursing balance, 24-hour day timeline, smart offline insights & grouped daily journal.
- **Live Left/Right Breastfeeding Timer** with automatic last-side indicator, Bottle, Solid-Food & Allergy Journal, Sleep Timer, Age-Aware Feeding Guide & **Offline Feeding Alarm** (`AlarmManager`).

### 2. Health, Baby Profile Photo, U-Heft & Doctor PDF
- **Private Baby Profile Photo:** EXIF-aware square-cropped offline child avatar shown on Home, Profile & right inside the **1-Tap Pediatrician PDF Report** (`PdfDocument`).
- **Timestamped Fever & Medication Log** (active ingredient, dosage, unit & next-dose interval countdown) & interactive Fever & Growth Charts.
- **German Gelbes U-Heft (U1–U9 + U7a) & STIKO Vaccination Schedule** — auto-calculated from your baby's birth date.

### 3. HQ Stereo Lullabies & Soothing Sleep Sound Mixer
- **5 Polyphonic Stereo Lullabies** (piano, concert harp, celesta): *Brahms' Lullaby, Mondschein, Schlaf Kindlein schlaf, Weißt du wieviel Sternlein stehen, Twinkle Twinkle Little Star*.
- **5 Organic HQ Sleep Loops**: *Gentle Rain, Ocean Waves, Womb Heartbeat, Warm Fireplace, Velvet Noise*.
- Seamless looping, volume control, **30-second gentle fade-out sleep timer**, and background playback via `ForegroundService` with screen off.

### 4. 4 × 30+ Min. Offline Studio Audiobooks & Mama/Papa Voice Studio
- **Four full bundled studio audiobooks** (~53 MB real audio, 6 chapters each in **German & English** — 100% offline with zero streaming!).
- **Mama/Papa Voice Studio**: record bedtime stories or lullabies in your own voice, or import local `.mp3` / `.m4a` files.

### 5. 12 Illustrated Offline First-Aid Guides & 110 BPM Baby CPR Metronome
- **12 medically structured emergency cards with custom illustrations**: Infant & Toddler Choking, Infant CPR, Recovery Position, Febrile Seizure, Croup, Poisoning, Burns, Head Injury, Bleeding, Allergic Reactions, Heat/Water emergencies & more.
- **Built-in 110 BPM Baby CPR Visual & Audio Metronome**.
- **1-Tap Emergency Dialers** (`112`, `116 117`, Poison Control) — works even in dead zones.

### 6. Private Photo Vault, MP4 Timelapse & Nightlight
- **Offline Photo Vault & On-Device MP4 Growth Timelapse**: daily close-up camera mode with a gentle head-alignment guide frame + local MP4 video export.
- **Melatonin-Friendly Nightlight & Nursing Lamp**: Red, Warm Amber, Candle Peach & Moon Lavender, vertical swipe dimming, breathing glow & accidental-touch lock.
- **TOG Sleepwear Temperature Guide**, **Newborn High-Contrast Visual Cards (0–6M)**, **Interactive 20-Tooth Teething Map**, **Baby Essentials Checklists**, and a searchable offline **Parent Handbook**.

---

## Privacy by Architecture

| Guarantee | Details |
| :--- | :--- |
| **Zero `INTERNET` Permission** | `AndroidManifest.xml` deliberately omits `android.permission.INTERNET` and `ACCESS_NETWORK_STATE`. |
| **Zero Tracking / Zero Ads** | No analytics SDKs, no crash reporters, no third-party ad libraries, no accounts. |
| **Optional Runtime Permissions** | `CAMERA` (Photo Vault / Timelapse), `RECORD_AUDIO` (Voice Studio), `POST_NOTIFICATIONS` (Feeding Alarm & Media Controls), `FOREGROUND_SERVICE_MEDIA_PLAYBACK` (Offline Audio). |
| **Local Security & Backups** | Optional **4-digit Offline PIN Lock** (salted SHA-256) + **1-Tap Local JSON Backup & Restore** + multi-child profiles. |

Full Privacy Policy: [officialmelock.github.io/privacy.html](https://officialmelock.github.io/privacy.html)

> **Medical Disclaimer:** AllinOneBaby is an organizational and informational companion for parents and does not replace professional medical advice, diagnosis, or treatment. In an emergency, always call `112` (or your local emergency number) immediately.

---

## Installation

1. Open the **[Latest GitHub Release](https://github.com/OfficialMelock/AllinOneBaby/releases/latest)**.
2. Download **`AllinOneBaby_1.1.0_Android.apk`** (and verify integrity with `SHA256SUMS.txt`).
3. Install on Android 8.0+ (API 26+).

---

## Building from Source

The project uses two Gradle product flavors under `flavorDimensions += "distribution"`:
- **`github`** — Open-source GitHub Release build (`ENABLE_EXTERNAL_DONATIONS = true`).
- **`play`** — Google Play Store compliant build (`ENABLE_EXTERNAL_DONATIONS = false`).

```bash
# Build GitHub Release APK
./gradlew assembleGithubRelease

# Build Google Play App Bundle (.aab)
./gradlew bundlePlayRelease

# Run Unit Tests
./gradlew testGithubDebugUnitTest testPlayDebugUnitTest
```

---

## License & Support

- **License:** [GNU GPL-3.0](LICENSE)
- **Portfolio:** [https://officialmelock.github.io](https://officialmelock.github.io)
- **Voluntary Support:** [https://ko-fi.com/officialmelock](https://ko-fi.com/officialmelock)
