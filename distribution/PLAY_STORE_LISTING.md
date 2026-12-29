# Google Play Store Readiness Kit — AL-QURAN DIGITAL

> **Current Status:** **NOT published on or approved by Google Play.**  
> This document keeps metadata, privacy disclosures, and asset checklists ready for future Google Play Console registration.

## 1. Identity & Package Configuration
- **App Title (≤ 30 chars, Play Policy Compliant):** `Al-Quran Digital` *(16 characters — no emojis, no ALL CAPS, no buzzwords)*
- **Official In-App Identity:** `AL-QURAN DIGITAL` · `Powered by IQRAFUL` · `Developer: MD Arif Bin Younus`
- **Package Name (`applicationId`):** `com.aistudio.alqurandigital.kqzmpn` *(must match forever)*
- **Category:** Books & Reference *(or Education)*
- **Content Rating Target:** Everyone (no ads, no UGC, no violence, no gambling, no IAP)
- **Target API:** API 37 · **Min API:** API 24 (Android 7.0)
- **Artifact Format for Play:** Signed **Android App Bundle (`.aab`)** built with the exact same upload keystore used for GitHub Releases APKs.

## 2. Store Listing Drafts
### Short Description (≤ 80 chars)
- **EN (76 chars):** `Offline Quran (6,236 ayahs), BN/EN translation, Academy, Salah times & Qibla`
- **BN:** `অফলাইন কুরআন (৬,২৩৬ আয়াত), বাংলা অনুবাদ, শিক্ষা, নামাজের সময় ও কিবলা কম্পাস`

### Full Description (Key Points)
- Complete verified Tanzil Uthmani Quran (114 Surahs, 30 Juz, 604 Mushaf pages, 6,236 ayahs, CC BY 3.0).
- Offline Bengali (Maulana Muhiuddin Khan) and English (Saheeh International) translations.
- Quran Learning Academy (কুরআন শিক্ষা) with 28 letters, Makharij, Sifaat, Tajweed rules, and quizzes (clearly distinguishing pending teacher audio/review).
- Islamic Calendar with Bangladesh `-1/0/+1` moon-sighting adjustment and user-entered official overrides.
- Offline astronomical Prayer Times (editable Karachi/Hanafi/Dhaka defaults), midnight-safe countdown, and optional AlAdhan sync.
- Qibla Compass with magnetic declination, display rotation remapping, and non-sensor fallback.
- Dual visual themes (Premium Islamic & Simple & Clean), Light/Dark/System modes, Duas, Digital Tasbih, and zero ads/tracking.

## 3. Data Safety Form Preparation
- **Does your app collect or share any required user data types?** No accounts, no analytics, no ad SDKs.
- **Approximate / Precise Location:** Optional, single-shot read only when user taps GPS for Prayer Times / Qibla; coordinates sent over HTTPS only if user chooses AlAdhan API sync.
- **Data stored locally:** Bookmarks, reading progress, Tasbih counters, Academy progress, preferences (Room DB + DataStore).
- **Encryption in transit:** Yes — `cleartextTrafficPermitted="false"` enforced via `network_security_config.xml`.
- **Account deletion request:** N/A (no user accounts). Users clear all data via Android App Storage settings or uninstall.
- **Privacy Policy URL (after Firebase Hosting deploy):** `https://<your-firebase-project-id>.web.app/privacy.html`

## 4. Permission Justification (Play Policy Compliant)
| Permission | Type | Justification |
|---|---|---|
| `INTERNET`, `ACCESS_NETWORK_STATE` | Normal | Optional AlAdhan API prayer timetable sync and user-tapped external links (e.g., Tanzil attribution). |
| `VIBRATE` | Normal | Optional haptic tick on digital Tasbih counter. |
| `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION` | Runtime (Optional) | Single-shot GPS lookup on explicit button tap for Prayer Times & Qibla. No background location. |
| `POST_NOTIFICATIONS` | Runtime (Optional, API 33+) | User-enabled Salah & Sehri reminders using `setAndAllowWhileIdle` (no `SCHEDULE_EXACT_ALARM`). |

*Storage permissions (`READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`), background location, and exact alarm permissions are intentionally NOT declared.*

## 5. Graphic Assets Still to Prepare Before Play Submission
- [ ] High-res Store Icon: **512 × 512 px** PNG (32-bit, no alpha) — generate from adaptive launcher emblem
- [ ] Feature Graphic: **1024 × 500 px** PNG/JPG
- [ ] Phone Screenshots: **2–8** screenshots (16:9 or 9:16, e.g., Home, Quran Reader, Academy, Calendar, Prayer Times, Qibla)
- [ ] Optional 7" & 10" Tablet Screenshots
- [ ] Published HTTPS Privacy Policy URL (`privacy.html` on Firebase Hosting Spark)
