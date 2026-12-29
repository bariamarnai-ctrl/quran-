# AL-QURAN DIGITAL — Free Public APK Distribution & Hosting Guide

**Application Name:** AL-QURAN DIGITAL  
**Brand:** Powered by IQRAFUL  
**Developer:** MD Arif Bin Younus  
**Package ID (`applicationId`):** `com.aistudio.alqurandigital.kqzmpn` (NEVER change for future updates!)  
**Current Version:** `versionName = "1.0.0"`, `versionCode = 1`  
**Google Play Status:** **Not yet published on or approved by Google Play.**

> **Security Rule:** Never share your keystore file, keystore password, key password, GitHub password, OTPs, Firebase login credentials, or identity documents with AI Studio or anyone else. Always run signing commands on your own trusted computer.

---

## Architecture Overview (100% Free Tier)

| Component | Service | Purpose |
|---|---|---|
| Static download website & Privacy Policy | **Firebase Hosting (Spark plan)** | Fast HTTPS static site (`website/public`) only. **Do NOT upload APK/AAB files to Firebase Hosting or Cloud Storage on Spark.** |
| Android APK downloads & release history | **GitHub Releases (Public repo)** | Hosts the signed `.apk` release asset and previous versions for free with direct HTTPS download URLs. |
| Future Play Store bundle | Local encrypted backup | Keep each signed `.aab` ready for when a Google Play Console account is created later. |

---

## Step 1: Create a Free GitHub Account
1. Go to `https://github.com/signup` and create a free account.
2. Enable **Two-Factor Authentication (2FA)** under **Settings → Password and authentication**.

## Step 2: Create a Public Release Repository
1. On GitHub, click **New repository**.
2. Choose a clear name, for example: `al-quran-digital-releases`.
3. Set visibility to **Public** (required for free public APK downloads without login).
   - *Tip:* This repository can hold **only** your Releases (APK downloads & changelog notes) if you prefer to keep your full Android source code in a separate private repo.
4. Click **Create repository**.

## Step 3: Create & Back Up Your Release Signing Key (One-Time Setup)
Every future update (and eventual Google Play upload) **must** use the exact same signing key.

Run this command once on your own computer (requires JDK `keytool`):

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload
```

- Keep `alias` as `upload` (matches `app/build.gradle.kts`).
- Choose strong, unique passwords and save them in a trusted password manager (e.g., Bitwarden / 1Password).
- **Backup Checklist (Do ALL 3):**
  1. Keep one encrypted copy on your primary computer (outside the Git repository).
  2. Keep a second copy on an offline USB drive stored safely.
  3. Store the keystore password, key password, and alias (`upload`) in a password manager (never in source code, `.env.example`, GitHub, or chat).
- Losing this keystore means you **cannot** publish seamless updates over existing installs.

## Step 4: Build Your Signed Release APK & AAB
On your computer, inside the project root, set environment variables **in your terminal session only** (never commit them):

```bash
export KEYSTORE_PATH="/secure/path/to/my-upload-key.jks"
export STORE_PASSWORD="<enter-your-store-password>"
export KEY_PASSWORD="<enter-your-key-password>"

chmod +x distribution/scripts/build-release.sh
./distribution/scripts/build-release.sh
```

*Note:* If you prefer, you can also clear shell history or pass secrets via your OS keychain. The script runs all unit tests, builds both `assembleRelease` (APK) and `bundleRelease` (AAB), verifies signatures (if `apksigner` / `jarsigner` are installed), and prints:
- Output file paths under `release-outputs/v<versionName>/`
- Exact file size
- Exact **SHA-256 checksum**

*(Alternative: You can also export an APK/AAB via AI Studio's export/settings menu if you configured your upload key there.)*

## Step 5: Upload the Signed APK to GitHub Releases
1. Open your public GitHub release repository.
2. Click **Releases → Create a new release** (or **Draft a new release**).
3. Create tag: `v1.0.0` (matching `versionName`).
4. Release title: `AL-QURAN DIGITAL v1.0.0 (Build 1)`.
5. Paste the release notes from `distribution/CHANGELOG.md` **and** paste the exact **SHA-256 checksum**.
6. Drag and drop your signed APK (rename clearly, e.g., `al-quran-digital-v1.0.0.apk`).
   - Do **not** upload `my-upload-key.jks` or any passwords!
   - Keep the `.aab` file backed up locally (and optionally attach it only if you want it publicly archived; usually keeping `.aab` private until Play Store upload is cleaner).
7. Click **Publish release**.
8. Right-click the uploaded `.apk` asset → **Copy link address**. It will look like:
   `https://github.com/<your-username>/<your-repo>/releases/download/v1.0.0/al-quran-digital-v1.0.0.apk`

## Step 6: Create a Free Firebase Project & Deploy Website (Spark Plan)
1. Go to `https://console.firebase.google.com/` and sign in with your Google account.
2. Click **Create a project** (stays on the free **Spark** plan — no billing card required for Hosting!).
3. Note your real **Project ID** from Project Settings.
4. Copy `.firebaserc.example` to `.firebaserc` and replace `<YOUR_FIREBASE_PROJECT_ID>` with your real Project ID:
   ```json
   {
     "projects": {
       "default": "your-real-firebase-project-id"
     }
   }
   ```
5. Install the Firebase CLI on your computer and log in:
   ```bash
   npm install -g firebase-tools
   firebase login
   firebase deploy --only hosting
   ```
   - `firebase.json` deploys **only** `website/public` and explicitly ignores `*.apk`, `*.aab`, `*.jks`, and `*.keystore`.
   - Do **not** claim deployment is live until `firebase deploy --only hosting` succeeds and you open the real `https://<project-id>.web.app` URL in a browser.

## Step 7: Connect the Real APK Download Link to the Website
1. Open `website/public/config.js`.
2. Fill in the real, verified values from Steps 4 & 5:
   - `releaseDate`: e.g. `"2026-12-30"`
   - `fileSizeLabel`: exact APK size printed by the script
   - `sha256`: exact 64-character lowercase SHA-256 hex string
   - `githubReleasesPageUrl`: your real `https://github.com/<owner>/<repo>/releases` URL
   - `apkDownloadUrl`: your real `https://github.com/<owner>/<repo>/releases/download/v1.0.0/...apk` URL
   - `supportEmail` or `supportUrl`: your chosen public support contact
3. Re-deploy the static website:
   ```bash
   firebase deploy --only hosting
   ```
4. Test on an Android phone:
   - Open the public website → tap **Download** → verify the APK downloads from GitHub Releases.
   - Verify the **Privacy Policy** page (`/privacy.html`) loads cleanly on mobile.

---

## Publishing Future Updates (Repeat Checklist)
1. **Never change** `applicationId` (`com.aistudio.alqurandigital.kqzmpn`) or your upload keystore (`my-upload-key.jks`).
2. In `app/build.gradle.kts`, **increment `versionCode`** (e.g. `1 → 2`) and update `versionName` (e.g. `"1.0.0" → "1.1.0"`).
3. If the Room schema changes, always add a non-destructive `Migration(old, new)` and test it with Robolectric.
4. Run `./distribution/scripts/build-release.sh` to create the new signed APK and AAB and verify signatures + SHA-256.
5. Upload the new APK as a new **GitHub Release** (`v1.1.0`).
6. Move the previous release entry into `previousReleases` in `website/public/config.js`, update the new version/date/size/SHA-256/URL/changelog, and run `firebase deploy --only hosting`.
7. **Always remind users:** *"DO NOT uninstall the old version before updating — install the new APK directly over it to keep bookmarks, progress, Tasbih, and Academy history."*

## Manual Upgrade & Offline Testing Checklist
Before publishing every release, test on a real Android device:
1. Fresh install on Android 7.0+ (or current phone) → splash screen, branding (`AL-QURAN DIGITAL` / `Powered by IQRAFUL` / `Developer: MD Arif Bin Younus`), full 6,236-ayah offline reading.
2. Add a bookmark, advance Tasbih count, complete an Academy lesson, add a Hijri override, and save a city.
3. Install the newer signed APK (`versionCode + 1`) **without uninstalling** the previous version → confirm upgrade succeeds and **all user data remains intact**.
4. Turn on **Airplane Mode** → verify Quran reader, BN/EN translations, search, Academy, Hijri calendar, offline prayer times, and Qibla static/sensor views still work.
