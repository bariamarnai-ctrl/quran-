# AL-QURAN DIGITAL — সহজ বাংলা গাইড (Android Studio ছাড়াই Signed APK)

**অ্যাপের নাম:** AL-QURAN DIGITAL  
**ব্র্যান্ড:** Powered by IQRAFUL  
**ডেভেলপার:** MD Arif Bin Younus  
**GitHub রিপোজিটরি:** `https://github.com/bariamarnai-ctrl/myquran`

> **নিরাপত্তা নিয়ম:** আপনার পাসওয়ার্ড, OTP বা `my-upload-key.jks` ফাইল কখনোই AI Studio, চ্যাট বা GitHub কোডে দেবেন না।

---

## যা ইতিমধ্যেই প্রস্তুত আছে (স্বয়ংক্রিয়)
1. **Release Signing Configuration** (`app/build.gradle.kts`) — `my-upload-key.jks`, alias `upload`, `STORE_PASSWORD`, `KEY_PASSWORD` পড়ার জন্য প্রস্তুত।
2. **Upload Keystore তৈরির সহজ স্ক্রিপ্ট** (`distribution/scripts/setup-upload-key.sh`) — কোনো Android Studio লাগবে না!
3. **GitHub Actions Build System** (`.github/workflows/release-apk.yml`) — স্বয়ংক্রিয়ভাবে টেস্ট, সাইনকৃত APK ও AAB তৈরি, সিগনেচার যাচাই, SHA-256 হিসাব করে **Artifacts**-এ রাখবে। ডিফল্টভাবে **`publish_release = false`** থাকায় কোনো Public Release তৈরি হবে না।

---

## Android Studio ছাড়াই মাত্র ৪টি সহজ ধাপ

### ধাপ ১: ব্রাউজারে ফ্রি টার্মিনালে Upload Keystore তৈরি করুন (একবারই)
1. ব্রাউজারে খুলুন: **`https://shell.cloud.google.com`** *(আপনার Google অ্যাকাউন্টেই ফ্রি চালু হবে — কোনো সফটওয়্যার ইনস্টল করতে হবে না)*।
2. এই ফাইলটি আপলোড করে অথবা GitHub-এ push করার পর নিচের **একটি লাইন** চালিয়ে দিন:
   ```bash
   bash distribution/scripts/setup-upload-key.sh
   ```
   *(যদি রিপোজিটরি আগে clone করা না থাকে, আগে লিখুন: `git clone https://github.com/bariamarnai-ctrl/myquran.git && cd myquran && bash distribution/scripts/setup-upload-key.sh`)*
3. স্ক্রিপ্টটি আপনার কাছে একটি শক্তিশালী পাসওয়ার্ড চাইবে (টাইপ করার সময় দেখা যাবে না)।
4. তৈরি হয়ে যাবে:
   - `~/alquran-signing/my-upload-key.jks` *(নিরাপদে ডাউনলোড করে USB বা ব্যক্তিগত ড্রাইভে ব্যাকআপ রাখুন!)*
   - `~/alquran-signing/ANDROID_KEYSTORE_BASE64.txt` *(শুধু পরের ধাপে কপি করার জন্য)*

### ধাপ ২: GitHub Secrets-এ ৩টি তথ্য যোগ করুন
GitHub-এ যান: `bariamarnai-ctrl/myquran` → **Settings** → **Secrets and variables** → **Actions** → **New repository secret**

1. **`ANDROID_KEYSTORE_BASE64`** → `ANDROID_KEYSTORE_BASE64.txt` ফাইলের ভেতরের পুরো লেখা পেস্ট করুন।
2. **`STORE_PASSWORD`** → ধাপ ১-এ আপনার দেওয়া পাসওয়ার্ড।
3. **`KEY_PASSWORD`** → একই পাসওয়ার্ড।

*(কপি করা শেষ হলে `ANDROID_KEYSTORE_BASE64.txt` ফাইলটি ডিলিট করে দেবেন — শুধু `my-upload-key.jks` ও পাসওয়ার্ড ব্যাকআপে রাখবেন।)*

### ধাপ ৩: এক ক্লিকে Signed APK তৈরি করুন (Public Release হবে না)
1. GitHub-এ **`Actions`** ট্যাবে যান।
2. বাম পাশ থেকে **`Build Signed Release APK`** ক্লিক করুন।
3. **`Run workflow`** বাটনে ক্লিক করুন:
   - `release_tag`: `v1.0.0`
   - `publish_release`: **`false`** *(এভাবেই রাখুন — কোনো Public Release হবে না)*
4. সবুজ **`Run workflow`** বাটনে চাপ দিন।
5. কাজ শেষ হলে (সবুজ টিক ✓) নিচের **Artifacts** অংশ থেকে:
   - **`al-quran-digital-apk-v1.0.0`** (সাইনকৃত Release APK — আগে নিজের ফোনে টেস্ট করুন)
   - **`al-quran-digital-aab-v1.0.0`** (ভবিষ্যতের Google Play Store-এর জন্য)
   ডাউনলোড করতে পারবেন।

> **নোট:** রিপোজিটরি Public হলে GitHub-এ লগইন করা অন্য ব্যবহারকারীরাও Actions Artifacts দেখতে পারে। তবে আপনার **`my-upload-key.jks`** কখনোই Artifacts বা রিপোজিটরিতে রাখা হয় না — এটি সম্পূর্ণ নিরাপদ থাকে।

### ধাপ ৪: পরে যখন সবার জন্য প্রকাশ করতে চাইবেন
1. নিজের ফোনে APK টেস্ট করে সব ঠিক মনে হলে **Actions → `Build Signed Release APK` → Run workflow**-এ গিয়ে `publish_release` **`true`** করে দিন।
2. তখন **`v1.0.0` Public Release** তৈরি হবে এবং আসল Download URL ও SHA-256 পাবেন।
3. সেই মানগুলো `website/public/config.js`-এ বসিয়ে Firebase Hosting Spark-এ `firebase deploy --only hosting` চালালেই ডাউনলোড ওয়েবসাইটের বাটন চালু হবে।
