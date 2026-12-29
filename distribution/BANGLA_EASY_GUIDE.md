# AL-QURAN DIGITAL — সহজ বাংলা গাইড (GitHub + ফ্রি APK ডাউনলোড)

**অ্যাপের নাম:** AL-QURAN DIGITAL  
**ব্র্যান্ড:** Powered by IQRAFUL  
**ডেভেলপার:** MD Arif Bin Younus  
**আপনার GitHub রিপোজিটরি:** `https://github.com/bariamarnai-ctrl/myquran`

> **গুরুত্বপূর্ণ নিরাপত্তা কথা:** আপনার পাসওয়ার্ড, OTP বা প্রাইভেট কীস্টোর ফাইল কখনোই AI Studio বা অন্য কাউকে দেবেন না।

---

## যা প্রস্তুত করে দেওয়া হয়েছে
1. **GitHub অটো-রিলিজ সিস্টেম** (`.github/workflows/release-apk.yml`) — এটি চালু করলে GitHub নিজেই সাইনকৃত Release APK ও AAB তৈরি করবে এবং সরাসরি `v1.0.0` Release-এ APK আপলোড করে আসল ডাউনলোড লিংক ও SHA-256 তৈরি করে দেবে।
2. **ডাউনলোড ওয়েবসাইট** (`website/public/`) — `https://github.com/bariamarnai-ctrl/myquran/releases` লিংক যুক্ত করা হয়েছে। আসল APK আপলোড হওয়ার আগ পর্যন্ত ডাউনলোড বাটনটি সঠিকভাবে “অপেক্ষমাণ” অবস্থা দেখাবে (কোনো নকল লিংক নেই)।
3. **ভবিষ্যৎ আপডেট ও Google Play প্রস্তুতি** — `applicationId` (`com.aistudio.alqurandigital.kqzmpn`), Backup নিয়ম ও AAB ফাইল তৈরির ব্যবস্থা প্রস্তুত।

---

## এখন আপনাকে যে সহজ ৫টি ধাপ করতে হবে

### ধাপ ১: AI Studio থেকে প্রজেক্ট GitHub-এ পাঠান
1. চ্যাটে দেখানো **GitHub** বাটনে ক্লিক করুন।
2. আপনার GitHub অ্যাকাউন্ট অনুমোদন করে **`bariamarnai-ctrl/myquran`** রিপোজিটরিতে কোড পাঠিয়ে দিন (Push/Sync)।

### ধাপ ২: নিজের সাইনিং কী (Keystore) তৈরি করে নিরাপদে রাখুন
এটি শুধু **একবার** করতে হবে (নিজের কম্পিউটারে বা Android Studio-র Build → Generate Signed Bundle/APK থেকেও করা যায়):
```bash
keytool -genkeypair -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```
- এই `my-upload-key.jks` ফাইল এবং এর পাসওয়ার্ড অবশ্যই একটি নিরাপদ USB ড্রাইভে / পাসওয়ার্ড ম্যানেজারে ব্যাকআপ রাখবেন।
- GitHub-এ বা চ্যাটে কখনোই `.jks` ফাইলটি আপলোড করবেন না।

### ধাপ ৩: GitHub Secrets-এ ৩টি তথ্য যোগ করুন
আপনার রিপোজিটরিতে যান:  
`Settings → Secrets and variables → Actions → New repository secret`

এই ৩টি Secret যোগ করুন:
1. **`ANDROID_KEYSTORE_BASE64`** — আপনার `my-upload-key.jks` ফাইলের Base64 টেক্সট (কম্পিউটারে `base64 -w 0 my-upload-key.jks` লিখে কপি করা যায়)।
2. **`STORE_PASSWORD`** — কীস্টোরের পাসওয়ার্ড।
3. **`KEY_PASSWORD`** — কী-এর পাসওয়ার্ড।

### ধাপ ৪: এক ক্লিকে v1.0.0 Release APK তৈরি করুন
1. GitHub রিপোজিটরির **Actions** ট্যাবে যান।
2. বাম পাশ থেকে **`Build & Publish Signed Release APK`** নির্বাচন করুন।
3. ডান পাশের **`Run workflow`** বাটনে ক্লিক করুন → `release_tag` ঘরে `v1.0.0` লিখুন → সবুজ **`Run workflow`** বাটনে চাপ দিন।
4. কয়েক মিনিট অপেক্ষা করলে:
   - আপনার **Releases** পেজে (`https://github.com/bariamarnai-ctrl/myquran/releases`) `v1.0.0` তৈরি হয়ে যাবে।
   - সাইনকৃত APK আপলোড থাকবে।
   - রিলিজ নোটের নিচে **আসল Download URL**, **ফাইলের সাইজ**, **তারিখ** এবং **SHA-256** কপি করার জন্য প্রস্তুত থাকবে।
   - ভবিষ্যতের Google Play Store-এর জন্য `.aab` ফাইলটি Actions → Artifacts-এ ৯০ দিনের জন্য সংরক্ষিত থাকবে (সেখান থেকে ডাউনলোড করে ব্যাকআপ রাখুন)।

### ধাপ ৫: ওয়েবসাইটের Download বাটনে আসল লিংক যুক্ত করুন ও Firebase-এ প্রকাশ করুন
1. GitHub Release-এ তৈরি হওয়া ৪টি লাইন (`releaseDate`, `fileSizeLabel`, `sha256`, `apkDownloadUrl`) **`website/public/config.js`** ফাইলে বসান।
2. Firebase Console (`https://console.firebase.google.com`) থেকে একটি ফ্রি **Spark** প্রজেক্ট তৈরি করুন।
3. কম্পিউটারে `.firebaserc.example` ফাইলটি কপি করে `.firebaserc` নামে সেভ করুন এবং `<YOUR_FIREBASE_PROJECT_ID>`-এর জায়গায় আপনার আসল Project ID বসান।
4. টার্মিনালে চালান:
   ```bash
   firebase login
   firebase deploy --only hosting
   ```
   *(শুধুমাত্র ওয়েবসাইট Firebase Hosting-এ যাবে; APK ফাইল সবসময় GitHub Releases-এই থাকবে।)*

---

## ভবিষ্যতে নতুন আপডেট (v1.1.0, v1.2.0...) প্রকাশের নিয়ম
1. **একই** `my-upload-key.jks` এবং **একই** `applicationId` ব্যবহার করবেন।
2. `app/build.gradle.kts` ফাইলে `versionCode` ১ করে বাড়ান (যেমন: `1` → `2`) এবং `versionName` আপডেট করুন (যেমন: `"1.1.0"`)।
3. কোড GitHub-এ পাঠিয়ে **Actions → Run workflow** থেকে নতুন ট্যাগ (`v1.1.0`) দিয়ে রান করুন।
4. নতুন লিংক ও SHA-256 `website/public/config.js`-এ বসিয়ে আবার `firebase deploy --only hosting` চালান।
5. ব্যবহারকারীদের জানিয়ে দিন: **“পুরোনো অ্যাপ আনইনস্টল করবেন না, সরাসরি নতুন APK ওপরে ইনস্টল করুন।”**
