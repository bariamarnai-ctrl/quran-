package com.example.academy.data

/**
 * Supplemental verified-reference lessons completing all 9 levels of the
 * AL-QURAN DIGITAL Quran Learning Academy (Hafs 'an 'Asim via ash-Shatibiyyah).
 *
 * Every non-instructional QuranExampleRef arabicSnippet is a byte-for-byte
 * substring of bundled Tanzil quran-uthmani v1.1 (CC BY 3.0).
 * TeacherReviewStatus remains PENDING until reviewed by a qualified scholar.
 * AudioVerificationStatus remains PENDING_VERIFICATION until licensed recordings are verified.
 */
object AcademySupplementalLessonsData {

    val conventionNotes: List<TajweedConventionNote> = listOf(
        TajweedConventionNote(
            id = "riwayah_primary",
            topicBn = "মূল কিরাআত ও রেওয়ায়াত",
            topicEn = "Primary Qira'ah & Riwayah",
            standardHafsShatibiyyah = "Hafs 'an 'Asim via Tariq ash-Shatibiyyah",
            notableDifferenceBn = "এই অ্যাপের Tanzil উসমানি টেক্সট ও পাঠ্যক্রম হাফস আন আসিম (শাতিবিয়্যাহ) অনুযায়ী সাজানো; অন্য কিরাআতে (যেমন ওয়ারশ/কালূন) নিয়ম ভিন্ন হয়।"
        ),
        TajweedConventionNote(
            id = "madd_munfasil",
            topicBn = "মাদ্দ জায়িয মুনফাসিল ও সিলাহ কুবরা",
            topicEn = "Madd Jaiz Munfasil Count",
            standardHafsShatibiyyah = "4 or 5 harakat (consistent within a sitting)",
            notableDifferenceBn = "শাতিবিয়্যাহ পথে ৪ বা ৫ হরকত; তাইয়্যিবাতুন নাশর পথে ২ হরকত (কসর) জায়েয হলেও এর সাথে সংশ্লিষ্ট অন্যান্য নিয়ম মেনে পড়তে হয়।"
        ),
        TajweedConventionNote(
            id = "alphabet_count",
            topicBn = "আরবি হরফের সংখ্যা (২৮ বনাম ২৯)",
            topicEn = "Alphabet Count (28 vs 29)",
            standardHafsShatibiyyah = "28 letters (Alif/Hamzah grouped) in Hijaiyyah learning",
            notableDifferenceBn = "নূরানি কায়দা ও মাখারিজ গ্রন্থে আলিফ (মাদ্দ) ও হামযাহকে আলাদা ধরে ২৯টি হরফ বলা হয়; এখানে ২৮টি হরফ তালিকায় হামযাহর পার্থক্য স্পষ্ট করা হয়েছে।"
        ),
        TajweedConventionNote(
            id = "iqlab_ikhfa_lips",
            topicBn = "ইকলাব ও ইখফা শাফাবীতে ঠোঁটের স্পর্শ",
            topicEn = "Labial Contact in Iqlab & Ikhfa Shafawi",
            standardHafsShatibiyyah = "Light, unforced lip closure without pressing tightly",
            notableDifferenceBn = "সমকালীন শিক্ষকদের মাঝে অতি হালকা স্পর্শ বনাম অতি সূক্ষ্ম ফাঁক—দুটো শিক্ষণ পদ্ধতি প্রচলিত; মূল লক্ষ্য অতিরিক্ত চাপ এড়িয়ে মসৃণ গুন্নাহ রাখা।"
        ),
        TajweedConventionNote(
            id = "sajdah_count",
            topicBn = "সিজদা তিলাওয়াতের আয়াত সংখ্যা",
            topicEn = "Sajdah Tilawah Count",
            standardHafsShatibiyyah = "15 Sajdah markers in bundled Tanzil Uthmani Mushaf",
            notableDifferenceBn = "হানাফি ও অন্যান্য মাযহাবে কোনটি ওয়াজিব আর কোনটি মুস্তাহাব তা ফিকহি মতভেদপূর্ণ; আমাদের মুসহাফ ডেটাসেটে ১৫টি চিহ্নিত আয়াতই সংরক্ষিত আছে।"
        )
    )

    val extraLessons: List<AcademyLesson> = listOf(
        AcademyLesson(
            id = "tanween_lesson",
            levelNumber = 3,
            moduleId = "harakat",
            titleBn = "তানভীন (দুই যবর, দুই যের, দুই পেশ)",
            titleEn = "Tanween (Double Vowel Marks)",
            arabicTerm = "التَّنْوِينُ",
            objectivesBn = listOf(
                "ফাতহাতাইন, কাসরাতাইন ও দাম্মাতাইন চেনা",
                "তানভীনের শেষে অতিরিক্ত 'ন' ধ্বনি স্পষ্ট করা",
                "ওয়াকফের সময় দুই যবরকে ১ আলিফ মাদ্দ আওয়াদ করে থামা"
            ),
            explanationBn = "তানভীন হলো কোনো শব্দের শেষ হরফে বসা দুইটি সমান হরকত: দুই যবর (-ান), দুই যের (-ইন), দুই পেশ (-উন)। এটি উচ্চারণে অতিরিক্ত সাকিন নূন (نْ)-এর মতো শোনায়, তবে লেখায় নূন লেখা হয় না। থামার সময় (ওয়াকফ) দুই পেশ ও দুই যের সুকূন হয়ে যায়, কিন্তু দুই যবর ১ আলিফ মাদ্দ আওয়াদ হয়ে যায় (যেমন أَفْوَاجًۭا → আফওয়াজা)।",
            explanationEn = "Tanween doubles the final vowel mark producing an appended '-n' sound (an, in, un). At a pause (Waqf), Dammatayn and Kasratayn become Sukoon, while Fathatayn becomes Madd 'Iwad (2 harakat long 'a').",
            stepsBn = listOf(
                "১. প্রথমে সাধারণ হরকত (أَحَـدَ) এবং তানভীন (أَحَدٌ) তুলনা করুন।",
                "২. দুই যবরযুক্ত শব্দের শেষে থামার অনুশীলন করুন (২ হরকত দীর্ঘ স্বর)।",
                "৩. তানভীনের পরের হরফ দেখে নূন সাকিনাহর নিয়ম (ইযহার/ইদগাম/ইকলাব/ইখফা) প্রয়োগ করুন।"
            ),
            correctVsIncorrectBn = "সঠিক: খাঁটি স্বর + স্পষ্ট তানভীন ধ্বনি (বা প্রযোজ্য গুন্নাহ)। ভুল: দুই যবরকে নূন বলে থেমে যাওয়া ('আফওয়াজান' বলে ওয়াকফ করা)।",
            examples = listOf(
                QuranExampleRef("أَحَدٌ", "সূরা আল-ইখলাস ১১২:১ (দাম্মাতাইন)", 112, 1),
                QuranExampleRef("خَوْفٍۭ", "সূরা কুরাইশ ১০৬:৪ (কাসরাতাইন)", 106, 4),
                QuranExampleRef("أَفْوَاجًۭا", "সূরা আন-নাসর ১১০:২ (ফাতহাতাইন)", 110, 2)
            ),
            nextLessonId = "sukoon_shaddah"
        ),
        AcademyLesson(
            id = "sukoon_shaddah",
            levelNumber = 3,
            moduleId = "harakat",
            titleBn = "সুকূন (জযম) ও তাশদীদ (শাদ্দাহ)",
            titleEn = "Sukoon & Shaddah",
            arabicTerm = "السُّكُونُ وَالشَّدَّةُ",
            objectivesBn = listOf(
                "সুকূনযুক্ত হরফ আগের হরফের সাথে মিলিয়ে পড়া",
                "তাশদীদযুক্ত হরফ দুবার (সাকিন + হরকত) উচ্চারণ করা",
                "কলকলাহ ও গুন্নাহযুক্ত তাশদীদ শনাক্ত করা"
            ),
            explanationBn = "সুকূন বা জযম (ـْ) বোঝায় হরফটির কোনো স্বরবর্ণ নেই; তাই এটিকে ঠিক আগের হরকতযুক্ত হরফের সাথে মিলিয়ে পড়তে হয় (যেমন قُلْ)। তাশদীদ (ـّ) বোঝায় একই হরফ পরপর দুবার আছে—প্রথমটি সাকিন, দ্বিতীয়টি হরকতযুক্ত (যেমন رَبِّ = رَبْ + بِ)। বিশেষত نّ এবং مّ-এ তাশদীদ হলে পূর্ণ গুন্নাহ দিতে হয়।",
            explanationEn = "Sukoon marks a vowelless consonant joined to the preceding vowel. Shaddah doubles a consonant (first sakin, second vowelled). Shaddah on Noon or Meem always carries full Ghunnah.",
            stepsBn = listOf(
                "১. سাকিন হরফকে ঝটকা না দিয়ে কেবল থামান (শুধু ৫টি কলকলাহ হরফে প্রতিধ্বনি)।",
                "২. তাশদীদের প্রথম সাকিন অংশে মুহূর্ত ধরে রেখে দ্বিতীয় হরকতে যান।",
                "৩. নূন ও মীম মুশাদ্দাদ (إِنَّ) হলে ২ হরকত গুন্নাহ বজায় রাখুন।"
            ),
            correctVsIncorrectBn = "সঠিক: তাশদীদে সুস্পষ্ট দ্বিত্ব ও স্থির ছন্দ। ভুল: তাশদীদকে হালকা করে একক হরফের মতো পড়ে যাওয়া।",
            examples = listOf(
                QuranExampleRef("قُلْ", "সূরা আল-ইখলাস ১১২:১ (সুকূন)", 112, 1),
                QuranExampleRef("رَبِّ", "সূরা আল-ফাতিহা ১:২ (তাশদীদ)", 1, 2),
                QuranExampleRef("إِنَّآ", "সূরা আল-কাওসার ১০৮:১ (নূন মুশাদ্দাদ)", 108, 1)
            ),
            nextLessonId = "basic_words"
        ),
        AcademyLesson(
            id = "ghunnah_rules",
            levelNumber = 7,
            moduleId = "tajweed_core",
            titleBn = "গুন্নাহ ও নূন-মীম মুশাদ্দাদার স্তরসমূহ",
            titleEn = "Ghunnah & Noon/Meem Mushaddadah",
            arabicTerm = "الْغُنَّةُ",
            objectivesBn = listOf(
                "গুন্নাহর মাখরাজ আল-খাইশূম বোঝা",
                "নূন ও মীম মুশাদ্দাদে পূর্ণ গুন্নাহ অনুশীলন করা",
                "গুন্নাহর ৪টি স্তর (আকমাল → আনকাস) জানা"
            ),
            explanationBn = "গুন্নাহ হলো নাকের বাঁশি (আল-খাইশূম) থেকে বের হওয়া কোমল ও সুরেলা গুঞ্জনধ্বনি, যা কেবল নূন (ن) ও মীম (م) হরফে থাকে। শাতিবিয়্যাহ তাজবীদ অনুযায়ী গুন্নাহর ৪টি স্তর রয়েছে:\n১. সর্বাধিক পূর্ণ (আকমাল): মুশাদ্দাদ নূন/মীম (إِنَّ, ثُمَّ) ও পূর্ণ ইদগাম বি-গুন্নাহ।\n২. পূর্ণ (কামিলাহ): ইখফা হাকিকি, ইখফা শাফাবী ও ইকলাব।\n৩. অসম্পূর্ণ (নাকিসাহ): সাধারণ ইযহারকৃত নূন ও মীম সাকিন।\n৪. ন্যূনতম (আনকাস): হরকতযুক্ত সাধারণ নূন ও মীম।",
            explanationEn = "Ghunnah is the intrinsic nasal resonance of Noon and Meem emerging from Al-Khayshum. Classical scholars list 4 ranks from Akmal (Mushaddad & Idgham bi-Ghunnah) down to Anqas (vowelled Noon/Meem).",
            stepsBn = listOf(
                "১. নাক হালকা চেপে ধরে দেখুন কোন ধ্বনিটি বন্ধ হয়ে যায়—সেটিই গুন্নাহ।",
                "২. إِنَّ এবং ٱلنَّاسِ পড়ার সময় স্পষ্ট ২ হরকত পরিমাণ গুন্নাহ রাখুন।",
                "৩. ইযহারকৃত নূন-মীমে দীর্ঘ গুন্নাহ টানবেন না।"
            ),
            correctVsIncorrectBn = "সঠিক: নির্ধারিত স্থানে মসৃণ ও স্থির নাসিকা ধ্বনি। ভুল: সব মাদ্দের হরফে অকারণে নাক দিয়ে সুর টানা।",
            examples = listOf(
                QuranExampleRef("ٱلنَّاسِ", "সূরা আন-নাস ১১৪:১ (নূন মুশাদ্দাদ)", 114, 1),
                QuranExampleRef("وَمِمَّا", "সূরা আল-বাকারাহ ২:৩ (মীম মুশাদ্দাদ)", 2, 3),
                QuranExampleRef("حَمَّالَةَ", "সূরা আল-মাসাদ ১১১:৪ (মীম মুশাদ্দাদ)", 111, 4)
            ),
            nextLessonId = "qalqalah_rules",
            requiresMastery = true
        ),
        AcademyLesson(
            id = "qalqalah_rules",
            levelNumber = 7,
            moduleId = "tajweed_core",
            titleBn = "কলকলাহ (সুগরা ও কুবরা)",
            titleEn = "Qalqalah (Minor & Major Echo)",
            arabicTerm = "الْقَلْقَلَةُ",
            objectivesBn = listOf(
                "কলকলাহর ৫টি হরফ (ق ط ب ج د) মুখস্থ করা",
                "সুগরা (শব্দের মাঝে) ও কুবরা (ওয়াকফে) আলাদা করা",
                "তাশদীদযুক্ত হরফে থামার নিয়ম বোঝা"
            ),
            explanationBn = "قُطْبُ جَدّ (ق، ط، ب، ج، د) — এই ৫টি হরফ যখন সাকিন হয়, তখন মাখরাজের দৃঢ়তা ছাড়ানোর সময় সূক্ষ্ম প্রতিধ্বনি (কলকলাহ) তৈরি হয়।\n• কলকলাহ সুগরা: শব্দের মাঝে বা মিলিয়ে পড়ার সময় সাকিন হলে (যেমন ٱلْأَبْتَرُ বা যতিহীনভাবে)।\n• কলকলাহ কুবরা: আয়াতের শেষে বা ওয়াকফ করে থামলে সাকিন হলে (যেমন أَحَدٌ → আহাদ্‌)।\n• তাশদীদসহ থামলে (আকবার স্তর): যেমন وَتَبَّ — প্রথমে একটু স্থির থেকে তারপর স্পষ্ট কলকলাহ হয়।",
            explanationEn = "The 5 Qalqalah letters (ق ط ب ج د) carry a brief echoing release when vowelless: Sughra (mid-word/continuing), Kubra (at a pause), and strongest when pausing on a Shaddah (e.g., 111:1 وَتَبَّ).",
            stepsBn = listOf(
                "১. হরকতযোগ না করে কেবল মাখরাজ ছেড়ে দেওয়ার মুহূর্তের প্রতিধ্বনি অনুশীলন করুন।",
                "২. ভারী কলকলাহ (ق، ط) ও পাতলা কলকলাহ (ب، ج، د) এর পার্থক্য বজায় রাখুন।"
            ),
            correctVsIncorrectBn = "সঠিক: কোনো বাড়তি স্বর (যেমন 'আহাদা' বা 'আহাদু') যোগ না করে প্রতিধ্বনি। ভুল: কলকলাহকে ফাতহা বা দাম্মাহ বানিয়ে ফেলা।",
            examples = listOf(
                QuranExampleRef("ٱلْأَبْتَرُ", "সূরা আল-কাওসার ১০৮:৩ (সুগরা)", 108, 3),
                QuranExampleRef("أَحَدٌ", "সূরা আল-ইখলাস ১১২:১ (কুবরা — ওয়াকফে)", 112, 1),
                QuranExampleRef("وَتَبَّ", "সূরা আল-মাসাদ ১১১:১ (তাশদীদে ওয়াকফ)", 111, 1)
            ),
            nextLessonId = "madd_rules",
            requiresMastery = true
        ),
        AcademyLesson(
            id = "raa_and_laam",
            levelNumber = 8,
            moduleId = "tajweed_adv",
            titleBn = "তাফখীম ও তারকীক: রা (ر) ও আল্লাহ শব্দের লাম (ل)",
            titleEn = "Heavy & Light Rules: Raa & Laam of Allah",
            arabicTerm = "التَّفْخِيمُ وَالتَّرْقِيقُ",
            objectivesBn = listOf(
                "রা (ر) কখন ভারী (তাফখীম) ও কখন পাতলা (তারকীক) হয় তা জানা",
                "আল্লাহ শব্দের লাম ভারী/পাতলা করার নিয়ম জানা",
                "ইসতি'লা হরফের প্রভাব বোঝা"
            ),
            explanationBn = "• রা (ر)-এর প্রধান নিয়ম:\n  – ফাতহা বা দাম্মাহ হলে ভারী (যেমন رَبِّ)।\n  – কাসরাহ হলে পাতলা (যেমন غَيْرِ)।\n  – সাকিন হলে আগের হরফের হরকত দেখুন: ফাতহা/দাম্মাহ হলে ভারী (وَٱنْحَرْ); স্থায়ী কাসরাহ হলে পাতলা (যদি পরে একই শব্দে ইসতি'লা হরফ না থাকে)।\n• আল্লাহ (ٱللَّه) শব্দের লাম:\n  – আগে ফাতহা বা দাম্মাহ থাকলে ভারী (هُوَ ٱللَّهُ)।\n  – আগে কাসরাহ থাকলে পাতলা (بِسْمِ ٱللَّهِ, لِلَّهِ)।",
            explanationEn = "Raa is heavy with Fathah/Dammah and light with Kasrah (when sakin, look at the preceding vowel and exceptions). The Laam of Lafz al-Jalalah (Allah) is heavy after Fathah/Dammah and light after Kasrah.",
            stepsBn = listOf(
                "১. 'بِسْمِ ٱللَّهِ' পাতলা লাম এবং 'هُوَ ٱللَّهُ' ভারী লাম পাশাপাশি তুলনা করুন।",
                "২. র-এ জিহ্বার অতি-কম্পন (তাকরীর) এড়িয়ে একটানা পরিষ্কার ধ্বনি দিন।"
            ),
            correctVsIncorrectBn = "সঠিক: কাসরাহর পরে পাতলা লাম (লিল্লাহি)। ভুল: সর্বত্র আল্লাহ শব্দের লাম ভারী করে পড়া।",
            examples = listOf(
                QuranExampleRef("رَبِّ", "সূরা আল-ফাতিহা ১:২ (ভারী রা)", 1, 2),
                QuranExampleRef("غَيْرِ", "সূরা আল-ফাতিহা ১:৭ (পাতলা রা)", 1, 7),
                QuranExampleRef("بِسْمِ ٱللَّهِ", "সূরা আল-ফাতিহা ১:১ (পাতলা লাম)", 1, 1),
                QuranExampleRef("هُوَ ٱللَّهُ", "সূরা আল-ইখলাস ১১২:১ (ভারী লাম)", 112, 1)
            ),
            nextLessonId = "hamzah_lam_rules",
            requiresMastery = true
        ),
        AcademyLesson(
            id = "hamzah_lam_rules",
            levelNumber = 8,
            moduleId = "tajweed_adv",
            titleBn = "হামযাতুল ওয়াসল, হামযাতুল কাত' এবং লাম শামসিয়্যাহ-কামারিয়্যাহ",
            titleEn = "Hamzatul Wasl/Qat' & Sun/Moon Laam",
            arabicTerm = "هَمْزَةُ الْوَصْلِ وَلَامُ التَّعْرِيفِ",
            objectivesBn = listOf(
                "উসমানি মুসহাফে হামযাতুল ওয়াসল (ٱ) চিহ্ন শনাক্ত করা",
                "মিলিয়ে পড়া বনাম শুরু করার সময় হামযাতুল ওয়াসলের হরকত জানা",
                "লাম শামসিয়্যাহ ও লাম কামারিয়্যাহ আলাদা করা"
            ),
            explanationBn = "• হামযাতুল ওয়াসল (ٱ): মিলিয়ে পড়লে উচ্চারিত হয় না; কেবল শুরু থেকে পড়লে হরকত পায়। যেমন 'ٱلْ' দিয়ে শুরু হলে ফাতহা (ٱلْحَمْدُ); ক্রিয়াপদের ৩য় হরফে দাম্মাহ হলে দাম্মাহ, নতুবা কাসরাহ (ٱهْدِنَا)।\n• হামযাতুল কাত' (ءَ/أ/إ): সবসময়—শুরুতেও এবং মাঝেও—স্পষ্টভাবে উচ্চারিত হয়।\n• লাম কামারিয়্যাহ (১৪টি হরফ): লাম স্পষ্ট পড়া হয় (ٱلْحَمْدُ, ٱلْعَٰلَمِينَ)।\n• লাম শামসিয়্যাহ (১৪টি হরফ): লাম অনুচ্চারিত হয়ে পরের হরফে তাশদীদ হয় (ٱلرَّحْمَٰنِ, ٱلنَّاسِ)।",
            explanationEn = "Hamzatul Wasl (ٱ) drops when connected and takes a vowel only when starting. Hamzatul Qat' is always pronounced. Laam Qamariyyah is pronounced clearly; Laam Shamsiyyah assimilates into the following sun letter.",
            stepsBn = listOf(
                "১. উসমানি মুসহাফের 'ٱ' চিহ্নের ওপর ছোট সাদ দেখে ওয়াসল চিনুন।",
                "২. 'ٱلْ' যুক্ত শব্দে পরের হরফে তাশদীদ দেখলে বুঝবেন সেটি লাম শামসিয়্যাহ।"
            ),
            correctVsIncorrectBn = "সঠিক: লাম শামসিয়্যাহতে লাম বাদ দিয়ে পরের হরফে তাশদীদ। ভুল: 'আল-নাস' বা 'আল-রাহমান' পড়া।",
            examples = listOf(
                QuranExampleRef("ٱلْحَمْدُ", "সূরা আল-ফাতিহা ১:২ (কামারিয়্যাহ)", 1, 2),
                QuranExampleRef("ٱلرَّحْمَٰنِ", "সূরা আল-ফাতিহা ১:১ (শামসিয়্যাহ)", 1, 1),
                QuranExampleRef("ٱهْدِنَا", "সূরা আল-ফাতিহা ১:৬ (হামযাতুল ওয়াসল)", 1, 6)
            ),
            nextLessonId = "waqf_ibtida"
        ),
        AcademyLesson(
            id = "waqf_ibtida",
            levelNumber = 8,
            moduleId = "tajweed_adv",
            titleBn = "ওয়াকফ-ইবতিদা চিহ্ন ও ১৫টি সিজদা তিলাওয়াত",
            titleEn = "Waqf/Ibtida Signs & 15 Sajdah Tilawah",
            arabicTerm = "الْوَقْفُ وَالِابْتِدَاءُ وَالسَّجْدَةُ",
            objectivesBn = listOf(
                "উসমানি মুসহাফের প্রধান ওয়াকফ চিহ্নগুলো চেনা",
                "অর্থ অক্ষুণ্ণ রেখে কোথায় থামা ও শুরু করা যায় তা বোঝা",
                "যাচাইকৃত ১৫টি সিজদা তিলাওয়াত চিহ্নের অবস্থান জানা"
            ),
            explanationBn = "প্রধান উসমানি ওয়াকফ চিহ্নসমূহ:\n• ۚ (জীম): থামা ও চলা উভয়ই জায়েয।\n• ۖ (সাদ-লাম-ইয়া / সিলি): মিলিয়ে চলা উত্তম, থামাও জায়েয।\n• ۗ (ক্বাফ-লাম-ইয়া / কিলি): থামা উত্তম, চলাও জায়েয।\n• ۛ ۛ (মুআনাকাহ — দুই জোড়া তিন বিন্দু): দুইটির যেকোনো এক জায়গায় থামুন, দুটিতে নয় (উদাহরণ: ২:২)।\n• ۩ (সিজদা তিলাওয়াত): আমাদের যাচাইকৃত Tanzil মুসহাফে মোট ১৫টি সিজদার আয়াত চিহ্নিত রয়েছে: ৭:২০৬, ১৩:১৫, ১৬:৫০, ১৭:১০৯, ১৯:৫৮, ২২:১৮, ২২:৭৭, ২৫:৬০, ২৭:২৬, ৩২:১৫, ৩৮:২৪, ৪১:৩৮, ৫৩:৬২, ৮৪:২১, ৯৬:১৯।",
            explanationEn = "Recognize standard Uthmani pause signs (ج, صلى, قلى, Mu'anaqah ۛ ۛ) and pause where meaning stays complete. The bundled Tanzil Uthmani Mushaf marks 15 Sajdah Tilawah verses.",
            stepsBn = listOf(
                "১. থামার সময় শেষ হরফে সুকূন দিন (ফাতহাতাইন হলে ২ হরকত মাদ্দ আওয়াদ)।",
                "২. শ্বাস ফুরিয়ে গেলে শেষ ১–২টি অর্থবোধক শব্দ থেকে পুনরায় শুরু (ইবতিদা) করুন।"
            ),
            correctVsIncorrectBn = "সঠিক: অর্থের ধারাবাহিকতা রক্ষা করে ওয়াকফ করা। ভুল: মুআনাকাহ চিহ্নের উভয় স্থানে থেমে যাওয়া।",
            examples = listOf(
                QuranExampleRef("لَا رَيْبَ ۛ فِيهِ ۛ", "সূরা আল-বাকারাহ ২:২ (মুআনাকাহ)", 2, 2),
                QuranExampleRef("وَلَهُۥ يَسْجُدُونَ ۩", "সূরা আল-আ'রাফ ৭:২০৬ (সিজদা তিলাওয়াত)", 7, 206),
                QuranExampleRef("وَٱقْتَرِب ۩", "সূরা আল-আলাক ৯৬:১৯ (সিজদা তিলাওয়াত)", 96, 19)
            ),
            nextLessonId = "guided_practice_surahs"
        ),
        AcademyLesson(
            id = "guided_practice_surahs",
            levelNumber = 9,
            moduleId = "practice",
            titleBn = "বাস্তব কুরআন পাঠ অনুশীলন (নির্বাচিত সূরাসমূহ)",
            titleEn = "Guided Quran Reading Practice",
            arabicTerm = "تَطْبِيقُ التِّلَاوَةِ",
            objectivesBn = listOf(
                "মাখারিজ, সিফাত ও তাজবীদের নিয়মগুলো ছোট সূরায় প্রয়োগ করা",
                "যাচাইকৃত অফলাইন মুসহাফ থেকে ধাপে ধাপে তিলাওয়াত করা"
            ),
            explanationBn = "অভিজ্ঞ শিক্ষকের সাথে অনুশীলনের জন্য ক্রমানুসারে নিচের সূরাগুলো বেছে নিন:\n১. সূরা আল-ফাতিহা (১:১–৭) — মাদ্দ, শামসিয়্যাহ-কামারিয়্যাহ, ইযহার ও মাদ্দ লাযিম।\n২. সূরা আল-ইখলাস (১১২:১–৪) — কলকলাহ কুবরা ও লাম তাফখীম/তারকীক।\n৩. সূরা আল-আসর (১০৩:১–৩) — ইখফা ও ওয়াকফ অনুশীলন।\n৪. সূরা কুরাইশ (১০৬:১–৪) — মাদ্দ লীন ও ইকলাব।\n৫. সূরা আল-কাওসার (১০৮:১–৩) — নূন মুশাদ্দাদ ও মাদ্দ মুনফাসিল।\n৬. সূরা আল-ফালাক (১১৩) ও আন-নাস (১১৪) — ইখফা, কলকলাহ ও গুন্নাহ।\n৭. আয়াতুল কুরসি (২:২৫৫) — দীর্ঘ আয়াতে ওয়াকফ ও ইবতিদা।",
            explanationEn = "Apply every learned rule directly on the verified offline Uthmani Mushaf starting from Al-Fatihah, short Juz Amma surahs, and Ayatul Kursi (2:255).",
            stepsBn = listOf(
                "১. প্রতিটি সূরা প্রথমে ধীরে পড়ুন এবং প্রতিটি নিয়ম মনে মনে চিহ্নিত করুন।",
                "২. নিচের উদাহরণ কার্ডে ট্যাপ করে সরাসরি পূর্ণ অফলাইন আয়াতে যান।"
            ),
            correctVsIncorrectBn = "সঠিক: ধীরে ও শুদ্ধ মাখরাজসহ নিয়মিত অনুশীলন। ভুল: কেবল গতি বাড়িয়ে ভুল তাজবীদে তিলাওয়াত।",
            examples = listOf(
                QuranExampleRef("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "সূরা আল-ফাতিহা ১:১", 1, 1),
                QuranExampleRef("إِنَّ ٱلْإِنسَٰنَ لَفِى خُسْرٍ", "সূরা আল-আসর ১০৩:২", 103, 2),
                QuranExampleRef("قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ", "সূরা আল-ফালাক ১১৩:১", 113, 1),
                QuranExampleRef("قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ", "সূরা আন-নাস ১১৪:১", 114, 1),
                QuranExampleRef("ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ", "আয়াতুল কুরসি ২:২৫৫", 2, 255)
            ),
            nextLessonId = null
        )
    )

    val extraQuizQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            "q_tanween_1", "harakat", "tanween_lesson",
            "দুই যবর (ফাতহাতাইন) যুক্ত শব্দের শেষে ওয়াকফ করলে কীভাবে থামতে হয়?",
            "How do you pause on a word ending in Fathatayn (e.g. أَفْوَاجًۭا)?",
            "أَفْوَاجًۭا",
            listOf("সুকূন দিয়ে থামা", "১ আলিফ (২ হরকত) মাদ্দ আওয়াদ করে থামা", "'ন' ধ্বনি স্পষ্ট রেখে থামা", "৬ হরকত টানা"),
            1,
            "দুই যবর (ফাতহাতাইন) যুক্ত শব্দের শেষে ওয়াকফ করলে ২ হরকত দীর্ঘ স্বর (মাদ্দ আওয়াদ) করে থামতে হয়।"
        ),
        QuizQuestion(
            "q_ghunnah_1", "tajweed_core", "ghunnah_rules",
            "গুন্নাহর সর্বোচ্চ পূর্ণ স্তর (আকমাল) কোন ক্ষেত্রে হয়?",
            "Which case holds the fullest rank (Akmal) of Ghunnah?",
            "إِنَّ",
            listOf("ইযহার হালকিতে", "হরকতযুক্ত সাধারণ নূনে", "মুশাদ্দাদ নূন ও মীমে (نّ / مّ)", "ওয়াকফ চিহ্নে"),
            2,
            "নূন মুশাদ্দাদ (نّ), মীম মুশাদ্দাদ (مّ) এবং পূর্ণ ইদগাম বি-গুন্নাহে গুন্নাহর সর্বোচ্চ স্তর (আকমাল) হয়।"
        ),
        QuizQuestion(
            "q_qalqalah_1", "tajweed_core", "qalqalah_rules",
            "শব্দের শেষে ওয়াকফ করে থামার সময় সাকিন কলকলাহ হলে তাকে কী বলে?",
            "What is Qalqalah called when pausing on a letter at the end of an ayah?",
            "أَحَدٌ",
            listOf("কলকলাহ সুগরা", "কলকলাহ কুবরা", "ইদগাম", "মাদ্দ লীন"),
            1,
            "আয়াতের শেষে বা ওয়াকফে সাকিন কলকলাহ হরফকে কলকলাহ কুবরা বলে (আর শব্দের মাঝে হলে সুগরা)।"
        ),
        QuizQuestion(
            "q_raa_laam_1", "tajweed_adv", "raa_and_laam",
            "'بِسْمِ ٱللَّهِ' — এখানে আল্লাহ শব্দের লাম (ل) কীভাবে উচ্চারিত হবে?",
            "How is the Laam of 'Allah' pronounced in 'بِسْمِ ٱللَّهِ'?",
            "بِسْمِ ٱللَّهِ",
            listOf("ভারী (তাফখীম)", "পাতলা (তারকীক)", "কলকলাহসহ", "অনুচ্চারিত"),
            1,
            "আল্লাহ শব্দের আগে কাসরাহ (যের) থাকলে লাম পাতলা (তারকীক) হয়; আর ফাতহা বা দাম্মাহ থাকলে ভারী হয়।"
        ),
        QuizQuestion(
            "q_hamzah_1", "tajweed_adv", "hamzah_lam_rules",
            "'ٱلرَّحْمَٰنِ' শব্দটি কোন ধরনের লাম-এর উদাহরণ?",
            "Which Laam rule appears in 'ٱلرَّحْمَٰنِ'?",
            "ٱلرَّحْمَٰنِ",
            listOf("লাম কামারিয়্যাহ", "লাম শামসিয়্যাহ", "ইকলাব", "মাদ্দ লাযিম"),
            1,
            "ٱلرَّحْمَٰنِ-এ লাম অনুচ্চারিত হয়ে পরের ر হরফে তাশদীদ হয় — এটি লাম শামসিয়্যাহ।"
        ),
        QuizQuestion(
            "q_waqf_1", "tajweed_adv", "waqf_ibtida",
            "উসমানি মুসহাফে মুআনাকাহ চিহ্ন (ۛ ۛ) দেখলে কী করতে হয়?",
            "What is the rule for the paired Mu'anaqah pause dots (ۛ ۛ)?",
            "لَا رَيْبَ ۛ فِيهِ ۛ",
            listOf("উভয় জায়গায় থামতে হয়", "কোনোটিতেই থামা নিষেধ", "দুইটির যেকোনো এক জায়গায় থামতে হয়", "সিজদা করতে হয়"),
            2,
            "মুআনাকাহ চিহ্নের দুইটির যেকোনো একটিতে থামা যায়, তবে দুটিতে একসাথে থামা যাবে না।"
        )
    )
}
