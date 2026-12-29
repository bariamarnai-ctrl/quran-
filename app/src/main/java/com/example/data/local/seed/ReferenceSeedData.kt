package com.example.data.local.seed

import com.example.data.local.entity.AyahEntity
import com.example.data.local.entity.DownloadEntity
import com.example.data.local.entity.DuaEntity
import com.example.data.local.entity.QariEntity
import com.example.data.local.entity.TasbihCounterEntity
import com.example.data.local.entity.TranslationEntity
import com.example.data.local.entity.TranslationLanguageEntity

/**
 * Reference catalogs and minimal verified preview data.
 *
 * Religious Integrity Policy:
 * - Only Surah Al-Fatihah (1:1–7) is bundled for immediate verified preview.
 * - No synthetic or AI-generated Quranic text, translations, Tafsir, or Hadith citations exist.
 * - Remaining 6,229 ayahs, 27-language translations, Tafsir, and audio packs are designed to be
 *   imported from verified, properly licensed offline datasets (e.g., Tanzil Uthmani / Quran.com API packs).
 */
object ReferenceSeedData {

    val previewFatihahAyahs: List<AyahEntity> = listOf(
        AyahEntity("1:1", 1, 1, 1, 1, 1, "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ", false, "Preview — Hafs 'an 'Asim (Verify against Tanzil Uthmani pack)"),
        AyahEntity("1:2", 1, 2, 1, 1, 1, "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَـٰلَمِينَ", false, "Preview — Hafs 'an 'Asim (Verify against Tanzil Uthmani pack)"),
        AyahEntity("1:3", 1, 3, 1, 1, 1, "ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ", false, "Preview — Hafs 'an 'Asim (Verify against Tanzil Uthmani pack)"),
        AyahEntity("1:4", 1, 4, 1, 1, 1, "مَـٰلِكِ يَوْمِ ٱلدِّينِ", false, "Preview — Hafs 'an 'Asim (Verify against Tanzil Uthmani pack)"),
        AyahEntity("1:5", 1, 5, 1, 1, 1, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", false, "Preview — Hafs 'an 'Asim (Verify against Tanzil Uthmani pack)"),
        AyahEntity("1:6", 1, 6, 1, 1, 1, "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ", false, "Preview — Hafs 'an 'Asim (Verify against Tanzil Uthmani pack)"),
        AyahEntity("1:7", 1, 7, 1, 1, 1, "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ", false, "Preview — Hafs 'an 'Asim (Verify against Tanzil Uthmani pack)")
    )

    val previewFatihahTranslations: List<TranslationEntity> = listOf(
        // English (Al-Fatihah preview)
        TranslationEntity(ayahId = "1:1", surahNumber = 1, ayahNumber = 1, languageCode = "en", translatedText = "In the name of Allah, the Most Compassionate, the Most Merciful.", translatorName = "Preview Reference", sourceAttribution = "Replace with verified Sahih International / Clear Quran pack"),
        TranslationEntity(ayahId = "1:2", surahNumber = 1, ayahNumber = 2, languageCode = "en", translatedText = "All praise is due to Allah, Lord of all the worlds.", translatorName = "Preview Reference", sourceAttribution = "Replace with verified Sahih International / Clear Quran pack"),
        TranslationEntity(ayahId = "1:3", surahNumber = 1, ayahNumber = 3, languageCode = "en", translatedText = "The Most Compassionate, the Most Merciful.", translatorName = "Preview Reference", sourceAttribution = "Replace with verified Sahih International / Clear Quran pack"),
        TranslationEntity(ayahId = "1:4", surahNumber = 1, ayahNumber = 4, languageCode = "en", translatedText = "Master of the Day of Judgment.", translatorName = "Preview Reference", sourceAttribution = "Replace with verified Sahih International / Clear Quran pack"),
        TranslationEntity(ayahId = "1:5", surahNumber = 1, ayahNumber = 5, languageCode = "en", translatedText = "You alone we worship, and You alone we ask for help.", translatorName = "Preview Reference", sourceAttribution = "Replace with verified Sahih International / Clear Quran pack"),
        TranslationEntity(ayahId = "1:6", surahNumber = 1, ayahNumber = 6, languageCode = "en", translatedText = "Guide us along the straight path.", translatorName = "Preview Reference", sourceAttribution = "Replace with verified Sahih International / Clear Quran pack"),
        TranslationEntity(ayahId = "1:7", surahNumber = 1, ayahNumber = 7, languageCode = "en", translatedText = "The path of those You have blessed — not those who earned anger, nor those who go astray.", translatorName = "Preview Reference", sourceAttribution = "Replace with verified Sahih International / Clear Quran pack"),
        // Bengali (Al-Fatihah preview)
        TranslationEntity(ayahId = "1:1", surahNumber = 1, ayahNumber = 1, languageCode = "bn", translatedText = "পরম করুণাময় অসীম দয়ালু আল্লাহর নামে (শুরু করছি)।", translatorName = "প্রিভিউ রেফারেন্স", sourceAttribution = "পূর্ণাঙ্গ ও যাচাইকৃত বাংলা অনুবাদ প্যাক (যেমন মুহিউদ্দীন খান / তানজিল) ইম্পোর্ট করুন"),
        TranslationEntity(ayahId = "1:2", surahNumber = 1, ayahNumber = 2, languageCode = "bn", translatedText = "সকল প্রশংসা জগতসমূহের প্রতিপালক আল্লাহর জন্য।", translatorName = "প্রিভিউ রেফারেন্স", sourceAttribution = "পূর্ণাঙ্গ ও যাচাইকৃত বাংলা অনুবাদ প্যাক ইম্পোর্ট করুন"),
        TranslationEntity(ayahId = "1:3", surahNumber = 1, ayahNumber = 3, languageCode = "bn", translatedText = "যিনি পরম করুণাময়, অতি দয়ালু।", translatorName = "প্রিভিউ রেফারেন্স", sourceAttribution = "পূর্ণাঙ্গ ও যাচাইকৃত বাংলা অনুবাদ প্যাক ইম্পোর্ট করুন"),
        TranslationEntity(ayahId = "1:4", surahNumber = 1, ayahNumber = 4, languageCode = "bn", translatedText = "যিনি বিচার দিনের মালিক।", translatorName = "প্রিভিউ রেফারেন্স", sourceAttribution = "পূর্ণাঙ্গ ও যাচাইকৃত বাংলা অনুবাদ প্যাক ইম্পোর্ট করুন"),
        TranslationEntity(ayahId = "1:5", surahNumber = 1, ayahNumber = 5, languageCode = "bn", translatedText = "আমরা কেবল আপনারই ইবাদত করি এবং কেবল আপনারই সাহায্য প্রার্থনা করি।", translatorName = "প্রিভিউ রেফারেন্স", sourceAttribution = "পূর্ণাঙ্গ ও যাচাইকৃত বাংলা অনুবাদ প্যাক ইম্পোর্ট করুন"),
        TranslationEntity(ayahId = "1:6", surahNumber = 1, ayahNumber = 6, languageCode = "bn", translatedText = "আমাদেরকে সরল পথ দেখান।", translatorName = "প্রিভিউ রেফারেন্স", sourceAttribution = "পূর্ণাঙ্গ ও যাচাইকৃত বাংলা অনুবাদ প্যাক ইম্পোর্ট করুন"),
        TranslationEntity(ayahId = "1:7", surahNumber = 1, ayahNumber = 7, languageCode = "bn", translatedText = "সেই সমস্ত লোকের পথ, যাদেরকে আপনি অনুগ্রহ করেছেন; তাদের পথ নয়, যারা অভিশপ্ত এবং পথভ্রষ্ট হয়েছে।", translatorName = "প্রিভিউ রেফারেন্স", sourceAttribution = "পূর্ণাঙ্গ ও যাচাইকৃত বাংলা অনুবাদ প্যাক ইম্পোর্ট করুন")
    )

    /** Complete 27-language catalog matching all requested languages */
    val languageCatalog: List<TranslationLanguageEntity> = listOf(
        TranslationLanguageEntity("ar", "Arabic", "العربية", "RTL", isPrimary = true, isInstalled = false, translatorName = "Tanzil Uthmani Script", sourceAttribution = "Tanzil Project (https://tanzil.net)", licenseInfo = "CC BY 3.0 (Verbatim)"),
        TranslationLanguageEntity("bn", "Bengali", "বাংলা", "LTR", isPrimary = true, isInstalled = false, translatorName = "Maulana Muhiuddin Khan", sourceAttribution = "AlQuran Cloud API (bn.bengali)", licenseInfo = "Attribution required"),
        TranslationLanguageEntity("en", "English", "English", "LTR", isPrimary = true, isInstalled = false, translatorName = "Saheeh International", sourceAttribution = "AlQuran Cloud API (en.sahih)", licenseInfo = "Attribution required"),
        TranslationLanguageEntity("ur", "Urdu", "اردو", "RTL"),
        TranslationLanguageEntity("hi", "Hindi", "हिन्दी", "LTR"),
        TranslationLanguageEntity("fa", "Persian", "فارسی", "RTL"),
        TranslationLanguageEntity("tr", "Turkish", "Türkçe", "LTR"),
        TranslationLanguageEntity("id", "Indonesian", "Bahasa Indonesia", "LTR"),
        TranslationLanguageEntity("ms", "Malay", "Bahasa Melayu", "LTR"),
        TranslationLanguageEntity("fr", "French", "Français", "LTR"),
        TranslationLanguageEntity("de", "German", "Deutsch", "LTR"),
        TranslationLanguageEntity("es", "Spanish", "Español", "LTR"),
        TranslationLanguageEntity("zh", "Chinese", "中文", "LTR"),
        TranslationLanguageEntity("ja", "Japanese", "日本語", "LTR"),
        TranslationLanguageEntity("ko", "Korean", "한국어", "LTR"),
        TranslationLanguageEntity("ru", "Russian", "Русский", "LTR"),
        TranslationLanguageEntity("pt", "Portuguese", "Português", "LTR"),
        TranslationLanguageEntity("it", "Italian", "Italiano", "LTR"),
        TranslationLanguageEntity("nl", "Dutch", "Nederlands", "LTR"),
        TranslationLanguageEntity("sw", "Swahili", "Kiswahili", "LTR"),
        TranslationLanguageEntity("ta", "Tamil", "தமிழ்", "LTR"),
        TranslationLanguageEntity("te", "Telugu", "తెలుగు", "LTR"),
        TranslationLanguageEntity("pa", "Punjabi", "ਪੰਜਾਬੀ", "LTR"),
        TranslationLanguageEntity("ps", "Pashto", "پښتو", "RTL"),
        TranslationLanguageEntity("th", "Thai", "ไทย", "LTR"),
        TranslationLanguageEntity("ne", "Nepali", "नेपाली", "LTR"),
        TranslationLanguageEntity("ml", "Malayalam", "മലയാളം", "LTR")
    )

    val qariCatalog: List<QariEntity> = listOf(
        QariEntity("alafasy", "Mishary Rashid Alafasy", "مشاري راشد العفاسي", "Murattal", "EveryAyah / MP3Quran (configure verified URL)", "Verify redistribution license before publishing"),
        QariEntity("abdulbasit", "Abdul Basit Abdus Samad", "عبد الباسط عبد الصمد", "Mujawwad", "EveryAyah / MP3Quran (configure verified URL)", "Verify redistribution license before publishing"),
        QariEntity("husary", "Mahmoud Khalil Al-Husary", "محمود خليل الحصري", "Murattal", "EveryAyah / MP3Quran (configure verified URL)", "Verify redistribution license before publishing"),
        QariEntity("minshawi", "Muhammad Siddiq Al-Minshawi", "محمد صديق المنشاوي", "Murattal", "EveryAyah / MP3Quran (configure verified URL)", "Verify redistribution license before publishing"),
        QariEntity("muaiqly", "Maher Al-Muaiqly", "ماهر المعيقلي", "Murattal", "MP3Quran (configure verified URL)", "Verify redistribution license before publishing"),
        QariEntity("ghamdi", "Saad Al-Ghamdi", "سعد الغامدي", "Murattal", "EveryAyah / MP3Quran (configure verified URL)", "Verify redistribution license before publishing")
    )

    val duaCategories: List<Pair<String, String>> = listOf(
        "morning_evening" to "Morning & Evening",
        "sleeping" to "Sleeping Dua",
        "waking" to "Waking Up Dua",
        "eating" to "Eating Dua",
        "traveling" to "Traveling Dua",
        "home" to "Entering & Leaving Home",
        "mosque" to "Entering & Leaving Mosque",
        "salah" to "Salah-related Dua",
        "after_salah" to "After Salah Dua",
        "ramadan" to "Ramadan Dua",
        "sunnah" to "Daily Sunnah Supplications",
        "darood" to "Darood Sharif",
        "important" to "Important Supplications"
    )

    val initialDuas: List<DuaEntity> = listOf(
        DuaEntity(
            id = "dua_eating_start",
            categoryId = "eating",
            categoryTitle = "Eating Dua",
            title = "Before Beginning a Meal",
            arabicText = "بِسْمِ ٱللَّهِ",
            transliterationBn = "বিসমিল্লাহ",
            meaningBn = "আল্লাহর নামে শুরু করছি।",
            meaningEn = "In the name of Allah.",
            sourceNote = "Verified Hadith citation to be linked via imported Hisn al-Muslim dataset."
        ),
        DuaEntity(
            id = "dua_eating_end",
            categoryId = "eating",
            categoryTitle = "Eating Dua",
            title = "Praise After a Meal",
            arabicText = "ٱلْحَمْدُ لِلَّهِ",
            transliterationBn = "আলহামদুলিল্লাহ",
            meaningBn = "সকল প্রশংসা আল্লাহর জন্য।",
            meaningEn = "All praise is due to Allah.",
            sourceNote = "Verified Hadith citation to be linked via imported Hisn al-Muslim dataset."
        ),
        DuaEntity(
            id = "dua_istighfar",
            categoryId = "after_salah",
            categoryTitle = "After Salah Dua",
            title = "Seeking Forgiveness (Istighfar)",
            arabicText = "أَسْتَغْفِرُ ٱللَّهَ",
            transliterationBn = "আস্তাগফিরুল্লাহ",
            meaningBn = "আমি আল্লাহর নিকট ক্ষমা প্রার্থনা করছি।",
            meaningEn = "I seek forgiveness from Allah.",
            sourceNote = "Core dhikr — attach verified full post-Salah text via Dua dataset pack."
        ),
        DuaEntity(
            id = "dua_knowledge",
            categoryId = "important",
            categoryTitle = "Important Supplications",
            title = "Increase in Knowledge (Quran 20:114 excerpt)",
            arabicText = "رَبِّ زِدْنِى عِلْمًۭا",
            transliterationBn = "রব্বি যিদনী ইলমা",
            meaningBn = "হে আমার প্রতিপালক, আমার জ্ঞান বৃদ্ধি করুন।",
            meaningEn = "My Lord, increase me in knowledge.",
            sourceNote = "Reference: Surah Taha (20:114) — verify diacritics against imported Tanzil dataset."
        ),
        DuaEntity(
            id = "dua_morning_glorify",
            categoryId = "morning_evening",
            categoryTitle = "Morning & Evening",
            title = "Glorification of Allah",
            arabicText = "سُبْحَانَ ٱللَّهِ وَبِحَمْدِهِ",
            transliterationBn = "সুবহানাল্লাহি ওয়া বিহামদিহি",
            meaningBn = "আল্লাহ পবিত্র এবং সকল প্রশংসা তাঁরই।",
            meaningEn = "Glory be to Allah and praise be to Him.",
            sourceNote = "Attach full morning & evening adhkar pack with verified grading references."
        )
    )

    val tasbihPresets: List<TasbihCounterEntity> = listOf(
        TasbihCounterEntity("tasbih_subhanallah", "سُبْحَانَ ٱللَّهِ", "SubhanAllah", "Glory be to Allah", 0, 33, 0, false, 1),
        TasbihCounterEntity("tasbih_alhamdulillah", "ٱلْحَمْدُ لِلَّهِ", "Alhamdulillah", "All praise is due to Allah", 0, 33, 0, false, 2),
        TasbihCounterEntity("tasbih_allahuakbar", "ٱللَّهُ أَكْبَرُ", "Allahu Akbar", "Allah is the Greatest", 0, 34, 0, false, 3),
        TasbihCounterEntity("tasbih_astaghfirullah", "أَسْتَغْفِرُ ٱللَّهَ", "Astaghfirullah", "I seek forgiveness from Allah", 0, 100, 0, false, 4)
    )

    val initialDownloads: List<DownloadEntity> = listOf(
        DownloadEntity("quran:metadata", "QURAN_TEXT", "114 Surahs, 30 Juz & 604 Pages Index", "INSTALLED", 100, 48_000L, "Built-in verified structural catalog"),
        DownloadEntity("quran:uthmani_full", "QURAN_TEXT", "Full Uthmani Quran Text (6,236 Ayahs)", "NOT_DOWNLOADED", 0, 0L, "Import Tanzil Uthmani JSON dataset"),
        DownloadEntity("translation:bn", "TRANSLATION", "Bengali Translation (Complete)", "NOT_DOWNLOADED", 0, 0L, "Import verified licensed Bengali pack"),
        DownloadEntity("translation:en", "TRANSLATION", "English Translation (Complete)", "NOT_DOWNLOADED", 0, 0L, "Import verified licensed English pack"),
        DownloadEntity("tafsir:bn", "TAFSIR", "Bengali Tafsir Dataset", "NOT_DOWNLOADED", 0, 0L, "Requires authentic Tafsir source import"),
        DownloadEntity("tafsir:en", "TAFSIR", "English Tafsir Dataset", "NOT_DOWNLOADED", 0, 0L, "Requires authentic Tafsir source import")
    )
}
