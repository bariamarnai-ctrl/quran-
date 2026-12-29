// AL-QURAN DIGITAL — Public Release Configuration
// IMPORTANT:
// - Do NOT commit real secrets, keystore passwords, or private signing keys here.
// - Never point apkDownloadUrl to Firebase Hosting or Cloud Storage on the Spark plan.
// - After uploading your signed release APK to GitHub Releases, fill in the REAL values below.
// - Leave external fields empty ("") until genuinely published and verified.

window.AL_QURAN_RELEASE_CONFIG = {
  appName: "AL-QURAN DIGITAL",
  brandName: "IQRAFUL",
  poweredByText: "Powered by IQRAFUL",
  developerName: "MD Arif Bin Younus",

  // Verified Android package identity (must match app/build.gradle.kts forever)
  applicationId: "com.aistudio.alqurandigital.kqzmpn",
  versionName: "1.0.0",
  versionCode: 1,
  minAndroid: "Android 7.0 (API 24)",
  targetAndroid: "Android (API 37)",

  // External public release metadata — leave unpublished fields blank until v1.0.0 APK is uploaded
  releaseDate: "",            // e.g. "2026-12-30"
  fileSizeLabel: "",          // e.g. "24.8 MB"
  sha256: "",                 // 64-character lowercase hex SHA-256 of the signed release APK
  githubReleasesPageUrl: "https://github.com/bariamarnai-ctrl/myquran/releases",
  apkDownloadUrl: "",         // fill after GitHub Release v1.0.0 APK is uploaded (e.g. "https://github.com/bariamarnai-ctrl/myquran/releases/download/v1.0.0/al-quran-digital-v1.0.0.apk")

  // Optional public support contact (leave empty until owner configures a public support address)
  supportEmail: "",
  supportUrl: "",

  // Store status transparency
  googlePlayPublished: false,

  // Release history (latest first)
  changelog: [
    {
      version: "1.0.0 (Stage 2.8)",
      date: "Prepared — Pending owner release upload",
      highlightsEn: [
        "Complete verified Tanzil Uthmani Quran (114 Surahs, 6,236 Ayahs, 15 Sajdah markers) with CC BY 3.0 attribution.",
        "Bundled verified Bengali (Maulana Muhiuddin Khan) & English (Saheeh International) translations.",
        "Quran Learning Academy (কুরআন শিক্ষা): 9 levels, 15 lessons, 28 letters, 8 confused pairs, 5 Makharij areas, 18 Sifaat items, 16 quizzes.",
        "Islamic Calendar (Hijri/Gregorian, Bangladesh -1/0/+1 moon-sighting adjustment & official-announcement overrides).",
        "Prayer Times (offline Meeus calculator, Karachi/Hanafi/Dhaka defaults, optional AlAdhan API sync, midnight-safe countdown).",
        "Qibla Compass (Kaaba 21.4225° N, 39.8262° E, DisplayManager rotation remapping, GeomagneticField declination, static fallback).",
        "Dual themes (Premium Islamic emerald/gold & Simple & Clean), Light/Dark/System modes, offline Room v3 DB, DataStore prefs.",
        "Free GitHub Releases + Firebase Hosting Spark distribution kit & Play Store readiness documentation."
      ],
      highlightsBn: [
        "সম্পূর্ণ যাচাইকৃত তানজিল উসমানি কুরআন (১১৪ সূরা, ৬,২৩৬ আয়াত, ১৫ সিজদাহ) — CC BY 3.0 অ্যাট্রিবিউশন সহ।",
        "বাংলা (মাওলানা মুহিউদ্দীন খান) ও ইংরেজি (সাহিহ ইন্টারন্যাশনাল) অফলাইন অনুবাদ।",
        "কুরআন শিক্ষা একাডেমি: ৯টি ধাপ, ১৫টি পাঠ, ২৮টি আরবি হরফ, ৮টি সদৃশ জোড়া, ৫টি মাখরাজ, ১৮টি সিফাত, ১৬টি কুইজ।",
        "ইসলামিক ক্যালেন্ডার (হিজরি/গ্রেগরিয়ান, বাংলাদেশের জন্য -১/০/+১ চাঁদ দেখার সমন্বয় ও অফিশিয়াল ওভাররাইড)।",
        "নামাজের সময়সূচি (অফলাইন জ্যোতির্বৈজ্ঞানিক হিসাব, করাচি/হানাফি/ঢাকা ডিফল্ট, ঐচ্ছিক AlAdhan সিঙ্ক ও কাউন্টডাউন)।",
        "কিবলা কম্পাস (কাবা ২১.৪২২৫° উত্তর, ৩৯.৮২৬২° পূর্ব, স্ক্রিন রোটেশন, ডিক্লিনেশন ও ফলব্যাক সহ)।",
        "দুইটি থিম (প্রিমিয়াম ইসলামিক ও সিম্পল অ্যান্ড ক্লিন), ডার্ক/লাইট মোড, অফলাইন Room v3 ডেটাবেস।",
        "ফ্রি GitHub Releases + Firebase Hosting Spark ডিস্ট্রিবিউশন ওয়েবসাইট ও ভবিষ্যৎ প্লে স্টোর প্রস্তুতি।"
      ]
    }
  ],

  previousReleases: [
    // Add older published releases here when updating versionCode, e.g.:
    // { version: "1.0.0", versionCode: 1, date: "YYYY-MM-DD", url: "https://github.com/...", sha256: "..." }
  ]
};
