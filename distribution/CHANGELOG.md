# Changelog — AL-QURAN DIGITAL

**Brand:** Powered by IQRAFUL  
**Developer:** MD Arif Bin Younus  
**Package ID:** `com.aistudio.alqurandigital.kqzmpn`

## v1.0.0 (versionCode 1) — Prepared for First Public Release
Status: **Ready for owner signing & GitHub Releases upload** (not yet published on Google Play).

### Highlights
- **Complete Verified Quran (Stage 2):** 114 Surahs, 6,236 ayahs, 30 Juz, 604 Mushaf pages, 15 Sajdah markers from Tanzil `quran-uthmani` v1.1 (CC BY 3.0) with bundled Bengali (Maulana Muhiuddin Khan) & English (Saheeh International) translations and SHA-256 manifest verification.
- **Quran Learning Academy — কুরআন শিক্ষা (Stage 2.6 / Stage 3):** 9 levels, 15 lessons, 28 Arabic letters, 8 confused-letter pairs, 5 Makharij areas, 18 Sifaat items, 16 quizzes, 5 Hafs 'an 'Asim convention notes, strict Tajweed annotation validator. Teacher review, licensed pronunciation audio (`Audio pending verification`), and verified per-ayah Tajweed overlays (`0 / 6,236`) remain honestly marked pending.
- **Islamic Utilities (Stage 2.7):**
  - Islamic Calendar (`ইসলামিক ক্যালেন্ডার`) with Gregorian/Hijri display, 12 bilingual months, `-1/0/+1` Bangladesh moon-sighting adjustment, official-announcement overrides, and offline cache.
  - Prayer Times (`নামাজের সময়`) with offline Meeus astronomical calculator (editable Bangladesh defaults: Karachi, Hanafi, `Asia/Dhaka`), replaceable AlAdhan public API sync, live countdown across midnight, monthly timetable, and Play-compliant reminders.
  - Qibla Compass (`কিবলা কম্পাস`) with great-circle bearing & distance to Kaaba (`21.4225° N, 39.8262° E`), `DisplayManager` rotation remapping, `GeomagneticField` declination correction, Figure-8 calibration guide, interference warnings, and static fallback.
- **Release & Distribution Readiness (Stage 2.8):**
  - Semantic versioning (`1.0.0`, code `1`), explicit Android Auto Backup & Device Transfer rules for Room DB + DataStore, ProGuard/R8 keep rules for future minified Play releases, and `.gitignore` protection for keystores and secrets.
  - Bilingual static download website (`website/public`) + Privacy Policy (`website/public/privacy.html`) configured for **Firebase Hosting Spark** with APK links served exclusively via **GitHub Releases**.
  - Local release build helper (`distribution/scripts/build-release.sh`) and full Play Store readiness documentation.
