package com.example.academy.data

/**
 * Complete beginner-to-advanced Quran Learning Academy curriculum (Levels 1–9).
 *
 * Religious Accuracy Notice:
 * - Standard classical Hafs 'an 'Asim Tajweed taxonomy.
 * - Marked for scholarly teacher review & licensed teacher-audio integration.
 * - No fabricated teacher recordings or guessed color annotations.
 */
object AcademyCurriculumData {

    val levels: List<LearningLevel> = listOf(
        LearningLevel(1, "শূন্য থেকে শুরু", "Absolute Beginner", "কুরআন শেখার সঠিক পদ্ধতি ও প্রস্তুতি", "intro", "academy/lesson/intro_start"),
        LearningLevel(2, "আরবি হরফ (২৮টি)", "Arabic Alphabet", "প্রতিটি হরফের নাম, উচ্চারণ ও বিভ্রান্তিকর জোড়া", "alphabet", "academy/letters"),
        LearningLevel(3, "হরকত ও যুক্তাক্ষর", "Harakat & Joining", "যবর, যের, পেশ, তানভীন, সুকূন, তাশদীদ ও হরফ যুক্ত করা", "harakat", "academy/lesson/harakat_basic"),
        LearningLevel(4, "প্রাথমিক কুরআন পাঠ", "Basic Quran Reading", "ছোট শব্দ থেকে পূর্ণ আয়াত পড়ার প্রথম ধাপ", "reading_basic", "academy/lesson/basic_words"),
        LearningLevel(5, "মাখারিজুল হুরূফ", "Makharijul Huruf", "উচ্চারণের ৫টি প্রধান স্থান ও বিস্তারিত নিয়ম", "makharij", "academy/makharij"),
        LearningLevel(6, "সিফাতুল হুরূফ", "Sifaatul Huruf", "বিপরীতসহ ও বিপরীতছাড়া হরফের গুণাবলি", "sifaat", "academy/sifaat"),
        LearningLevel(7, "মৌলিক তাজবীদ", "Essential Tajweed", "নূন-মীম সাকিনাহ, গুন্নাহ ও কলকলাহ", "tajweed_core", "academy/tajweed"),
        LearningLevel(8, "উচ্চতর তাজবীদ", "Advanced Tajweed", "মাদ্দ, তাফখীম-তারকীক, হামযাতুল ওয়াসল, ওয়াকফ ও সিজদা", "tajweed_adv", "academy/lesson/madd_rules"),
        LearningLevel(9, "বাস্তব কুরআন অনুশীলন", "Quran Reading Practice", "নির্বাচিত সূরা ও যাচাইকৃত অফলাইন মুসহাফে ধাপে ধাপে পাঠ", "practice", "academy/lesson/guided_practice_surahs")
    )

    val conventionNotes: List<TajweedConventionNote> = AcademySupplementalLessonsData.conventionNotes

    val makharijAreas: List<MakharijArea> = listOf(
        MakharijArea(
            id = "jawf",
            order = 1,
            arabicName = "الجوف",
            bengaliName = "আল-জাওফ (গলা ও মুখের খালি অংশ)",
            englishName = "The Oral & Throat Cavity",
            letters = listOf("ا", "و", "ي"),
            subPointsBn = listOf("একটি সাধারণ মাখরাজ: তিনটি মাদ্দ হরফ — আলিফ সাকিন (আগে ফাতহা), ওয়াও সাকিন (আগে দাম্মাহ), ইয়া সাকিন (আগে কাসরাহ)।"),
            descriptionBn = "মুখ ও গলার ভেতরের শূন্য অংশ থেকে মাদ্দের দীর্ঘ স্বর কোনো বাঁধা ছাড়াই স্বাভাবিকভাবে বের হয়।",
            descriptionEn = "Empty space inside the throat and mouth producing the three elongated vowel (Madd) letters.",
            commonMistakeBn = "স্বর দীর্ঘ করার সময় নাকের বাঁশিতে (গুন্নাহ) ধ্বনি নিয়ে যাওয়া।",
            correctVsWrongNoteBn = "সঠিক: পরিষ্কার মুখ-গলা দিয়ে দীর্ঘ স্বর। ভুল: নাক দিয়ে সুর টানা।"
        ),
        MakharijArea(
            id = "halq",
            order = 2,
            arabicName = "الحلق",
            bengaliName = "আল-হালক (গলা)",
            englishName = "The Throat",
            letters = listOf("ء", "ه", "ع", "ح", "غ", "خ"),
            subPointsBn = listOf(
                "গলার গভীর অংশ (আকসাল হালক): ء এবং ه",
                "গলার মধ্যভাগ (ওয়াসাতুল হালক): ع এবং ح",
                "গলার উপরের অংশ (আদনাল হালক): غ এবং خ"
            ),
            descriptionBn = "গলার তিনটি স্তর থেকে ৬টি হলকি হরফ উচ্চারিত হয়। এগুলো বাংলা ভাষায় সরাসরি না থাকায় শোনা ও অনুশীলন অত্যন্ত জরুরি।",
            descriptionEn = "Three throat levels producing the six pharyngeal/uvular letters.",
            commonMistakeBn = "ع-কে হামযাহ বা বাংলা 'আ', এবং ح-কে সাধারণ ه বানিয়ে ফেলা।",
            correctVsWrongNoteBn = "সঠিক: মধ্য-হলক থেকে স্পষ্ট ع ও ح। ভুল: আলিফ বা সাধারণ হা-তে মিশিয়ে দেওয়া।"
        ),
        MakharijArea(
            id = "lisan",
            order = 3,
            arabicName = "اللسان",
            bengaliName = "আল-লিসান (জিহ্বা)",
            englishName = "The Tongue",
            letters = listOf("ق", "ك", "ج", "ش", "ي", "ض", "ل", "ن", "ر", "ط", "د", "ت", "ص", "ز", "س", "ظ", "ذ", "ث"),
            subPointsBn = listOf(
                "জিহ্বার গোড়া: ق (পিছনে নরম তালু), ك (একটু সামনে)",
                "জিহ্বার মধ্যভাগ: ج، ش، ي (অ-মাদ্দ)",
                "জিহ্বার পার্শ্বভাগ: ض (মাড়ির দাঁতে)",
                "জিহ্বার সামনের কিনারা: ل، ن، ر",
                "জিহ্বার ডগা ও দাঁতের গোড়া: ط، د، ت",
                "জিহ্বার ডগা ও নিচের দাঁত: ص، ز، س",
                "জিহ্বার ডগা ও উপরের দাঁতের কিনারা: ظ، ذ، ث"
            ),
            descriptionBn = "আরবির বেশিরভাগ (১৮টি) হরফ জিহ্বার বিভিন্ন অংশ ও দাঁত/তালুর স্পর্শে উচ্চারিত হয়।",
            descriptionEn = "Produces 18 letters across 10 recognized tongue articulation points.",
            commonMistakeBn = "সব ভারী ও হালকা হরফ একই জিহ্বা-অবস্থান থেকে উচ্চারণ করা (যেমন ط ও ت বা ص ও س)।",
            correctVsWrongNoteBn = "সঠিক: প্রতিটি হরফের সুনির্দিষ্ট অবস্থান। ভুল: বাংলা 'ট/ত' বা 'স/ছ' দিয়ে অনুকরণ করা।"
        ),
        MakharijArea(
            id = "shafatan",
            order = 4,
            arabicName = "الشفتان",
            bengaliName = "আশ-শাফাতান (দুই ঠোঁট)",
            englishName = "The Two Lips",
            letters = listOf("ف", "و", "ب", "م"),
            subPointsBn = listOf(
                "উপরের দাঁতের আগা ও নিচের ঠোঁটের ভিজা অংশ: ف",
                "দুই ঠোঁট গোল করে (খোলা রেখে): و (অ-মাদ্দ)",
                "দুই ঠোঁট মিলিয়ে: ب (দৃঢ়ভাবে), م (নরমভাবে গুন্নাহসহ)"
            ),
            descriptionBn = "দুই ঠোঁটের মিলন, গোল করা বা দাঁতের সাথে স্পর্শের মাধ্যমে ৪টি হরফ উচ্চারিত হয়।",
            descriptionEn = "Produces 4 labial letters using lip closure, rounding, or upper-teeth contact.",
            commonMistakeBn = "ف-কে দুই ঠোঁটে পড়া অথবা و-কে ইংরেজি 'v'-এর মতো পড়া।",
            correctVsWrongNoteBn = "সঠিক: ف-তে উপরের দাঁত নিচের ঠোঁটে। ভুল: দুই ঠোঁটে বাংলা 'ফ'।"
        ),
        MakharijArea(
            id = "khayshum",
            order = 5,
            arabicName = "الخيشوم",
            bengaliName = "আল-খাইশূম (নাকের বাঁশি)",
            englishName = "The Nasal Passage",
            letters = listOf("ن", "م"),
            subPointsBn = listOf("মৌলিক গুন্নাহ নূন ও মীমের সাথে সর্বদা যুক্ত; বিশেষত মুশাদ্দাদ نّ/مّ, ইদগাম, ইখফা ও ইকলাবে স্পষ্ট ও দীর্ঘ হয়।"),
            descriptionBn = "নাকের ভেতরের গহ্বর থেকে যে সূক্ষ্ম গুঞ্জনধ্বনি (গুন্নাহ) বের হয়, তাই আল-খাইশূমের মাখরাজ।",
            descriptionEn = "Produces nasal resonance (Ghunnah) inherent to Noon and Meem.",
            commonMistakeBn = "সাধারণ মাদ্দের হরফে অকারণে নাক দিয়ে সুর টানা।",
            correctVsWrongNoteBn = "সঠিক: শুধু গুন্নাহর স্থানে নাকের ধ্বনি। ভুল: সব দীর্ঘস্বরে নাক ব্যবহার।"
        )
    )

    val sifaatItems: List<SifahItem> = listOf(
        // A. Sifaat with opposites
        SifahItem("hams", "الهمس", "হামস (বাতাস প্রবাহ)", "Whispered breath", true, "Hams ↔ Jahr", "فَحَثَّهُ شَخْصٌ سَكَتَ", "উচ্চারণের সময় শ্বাস স্বাভাবিকভাবে বের হয়।", "Breath flows gently when articulating these 10 letters.", "বাতাস একেবারে বন্ধ করে কঠিন উচ্চারণ।", QuranExampleRef("نَسْتَعِينُ", "১:৫", 1, 5)),
        SifahItem("jahr", "الجهر", "জাহর (স্পষ্ট ধ্বনি)", "Clear voicing", true, "Hams ↔ Jahr", "বাকি ১৯টি হরফ", "শ্বাস আটকে স্পষ্ট ও ভরাট কণ্ঠধ্বনি বের হয়।", "Strong voicing without excess airy breath.", "বেশি বাতাস ছেড়ে ফেলা।", QuranExampleRef("ٱلْحَمْدُ", "১:২", 1, 2)),
        SifahItem("shiddah", "الشدة", "শিদ্দাহ (ধ্বনি বন্ধ)", "Strength / stop", true, "Shiddah ↔ Bayniyyah ↔ Rikhwah", "أَجِدْ قَطٍ بَكَتْ", "মাখরাজে আওয়াজ দৃঢ়ভাবে থেমে যায়।", "Sound halts firmly at the articulation point.", "সাকিনে আওয়াজ টেনে দেওয়া।", QuranExampleRef("تَبَّتْ", "১১১:১", 111, 1)),
        SifahItem("bayniyyah", "البينية", "বায়নিয়্যাহ / তাওয়াসসুত", "Intermediate", true, "Shiddah ↔ Bayniyyah ↔ Rikhwah", "لِنْ عُمَرَ", "আওয়াজ পুরো থামেও না আবার পুরো প্রবাহিতও হয় না।", "Partial, balanced sound flow in 5 letters.", "একেবারে কেটে দেওয়া বা অতিরিক্ত টানা।", QuranExampleRef("ٱلْعَٰلَمِينَ", "১:২", 1, 2)),
        SifahItem("rikhwah", "الرخاوة", "রিখওয়াহ (কোমল প্রবাহ)", "Softness / flow", true, "Shiddah ↔ Bayniyyah ↔ Rikhwah", "বাকি ১৬টি হরফ", "মাখরাজে আওয়াজ স্বাভাবিকভাবে প্রবাহিত থাকে।", "Continuous sound flow through the articulation point.", "ঝাঁকি দিয়ে দ্রুত কেটে দেওয়া।", QuranExampleRef("ٱلرَّحِيمِ", "১:১", 1, 1)),
        SifahItem("istila", "الاستعلاء", "ইসতি'লা (মোটা/ভারী)", "Elevation / heavy", true, "Isti'la ↔ Istifal", "خُصَّ ضَغْطٍ قِظْ", "জিহ্বার পিছনের অংশ উপরের তালুর দিকে উঠে ভারী ধ্বনি হয়।", "Back of tongue elevates, producing heavy (Tafkheem) tone.", "পাতলা করে পড়া।", QuranExampleRef("ٱلصِّرَٰطَ", "১:৬", 1, 6)),
        SifahItem("istifal", "الاستفال", "ইসতিফাল (পাতলা/নরম)", "Lowering / light", true, "Isti'la ↔ Istifal", "বাকি ২২টি হরফ", "জিহ্বা নিচে স্বাভাবিক অবস্থায় থেকে পাতলা ধ্বনি দেয় (ব্যতিক্রম: কিছু অবস্থায় ر ও আল্লাহ শব্দের ل)।", "Tongue remains lowered, creating light (Tarqeeq) sound.", "পাশের ভারী হরফের প্রভাবে পাতলা হরফকেও ভারী করা।", QuranExampleRef("مَٰلِكِ", "১:৪", 1, 4)),
        SifahItem("itbaq", "الإطباق", "ইতবাক (পূর্ণ আবরণ)", "Adhesion / emphatic", true, "Itbaq ↔ Infitah", "ص ض ط ظ", "জিহ্বার বড় অংশ তালুর সাথে চেপে থেকে সবচেয়ে ভারী ধ্বনি তৈরি করে।", "Maximum tongue-to-palate compression for the 4 heaviest letters.", "ইসতি'লা ও ইতবাকের মধ্যে পার্থক্য না রাখা।", QuranExampleRef("ٱلضَّآلِّينَ", "১:৭", 1, 7)),
        SifahItem("infitah", "الانفتاح", "ইনফিতাহ (উন্মুক্ত)", "Openness", true, "Itbaq ↔ Infitah", "বাকি ২৫টি হরফ", "জিহ্বা ও তালুর মাঝে ফাঁকা জায়গা খোলা থাকে।", "Space stays open between tongue and palate.", "অপ্রয়োজনীয় মুখ চাপা রাখা।", QuranExampleRef("إِيَّاكَ", "১:৫", 1, 5)),
        SifahItem("idhlaq_ismat", "الإذلاق والإصمات", "ইযলাক ও ইসমাৎ", "Fluency vs Restraint", true, "Idhlaq ↔ Ismat", "فِرَّ مِنْ لُبّ (ইযলাক)", "শব্দগঠন ও ভাষাতাত্ত্বিক প্রবাহের শ্রেণিবিভাগ (পাঠের মৌলিক উচ্চারণ নয়, বরং ধ্রুপদী তাজবীদে বর্ণিত বৈশিষ্ট্য)।", "Classical morphological fluency/restraint classification included in traditional Tajweed texts.", "এটিকে ভারী/পাতলা নিয়ম হিসেবে ভুল করা।", QuranExampleRef("رَبِّ", "১:২", 1, 2)),
        // B. Sifaat without opposites
        SifahItem("safir", "الصفير", "সাফীর (শিস ধ্বনি)", "Whistling", false, null, "ص ز س", "সূক্ষ্ম ও পরিষ্কার শিসের মতো ধ্বনি।", "Sharp sibilant whistle produced by these 3 letters.", "সাফীর বাদ দিয়ে ث/ذ বানিয়ে ফেলা।", QuranExampleRef("ٱلْمُسْتَقِيمَ", "১:৬", 1, 6)),
        SifahItem("qalqalah", "القلقلة", "কলকলাহ (প্রতিধ্বনি)", "Echoing bounce", false, null, "قُطْبُ جَدّ (ق ط ب ج د)", "সাকিন অবস্থায় মাখরাজ থেকে সূক্ষ্ম প্রতিধ্বনিসহ ছাড়া।", "Slight release bounce when any of the 5 letters carries a Sukoon.", "বেশি স্বর (আ-কার বা অ-কার) যোগ করা।", QuranExampleRef("قُلْ هُوَ ٱللَّهُ أَحَدٌ", "১১২:১", 112, 1)),
        SifahItem("leen", "اللين", "লীন (নমনীয়তা)", "Soft glide", false, null, "وْ এবং يْ (আগে ফাতহা)", "যবরের পরে ওয়াও বা ইয়া সাকিন এলে কোমলভাবে পড়া।", "Easy, gentle articulation of Waw/Yaa sakin preceded by Fathah.", "ঝটকা দিয়ে কাটা।", QuranExampleRef("خَوْفٍۭ", "সূরা কুরাইশ ১০৬:৪", 106, 4)),
        SifahItem("inhiraf", "الانحراف", "ইনহিরাফ (বিচ্যুতি)", "Deviation", false, null, "ل এবং ر", "মাখরাজ থেকে আওয়াজের পথ সামান্য ঘুরে বের হওয়া।", "Airflow/sound shifts slightly off center in Lam and Raa.", "র-তে অতিরিক্ত কম্পন।", QuranExampleRef("لِلَّهِ", "১:২", 1, 2)),
        SifahItem("takrir", "التكرير", "তাকরীর (সূক্ষ্ম কম্পন)", "Gentle trill", false, null, "ر", "জিহ্বার ডগার অতি সূক্ষ্ম কম্পন — এটি শেখা হয় যাতে বেশি কাঁপানো এড়ানো যায়।", "Inherent subtle trill of Raa learned to prevent over-rolling.", "র-কে ৩–৪ বার জোর করে কাঁপানো।", QuranExampleRef("ٱلرَّحْمَٰنِ", "১:৩", 1, 3)),
        SifahItem("tafashshi", "التفشي", "তাফাশশী (বাতাস ছড়ানো)", "Air spreading", false, null, "ش", "মুখের ভেতর শীন উচ্চারণে বাতাস ছড়িয়ে পড়া।", "Air spreads broadly across the oral cavity for Sheen.", "শীনকে পাতলা সীন বানানো।", QuranExampleRef("شَرِّ", "১১৩:২", 113, 2)),
        SifahItem("istitalah", "الاستطالة", "ইসতিতালাহ (দীর্ঘ প্রবাহ)", "Elongation of sound", false, null, "ض", "জিহ্বার পাশ মাড়ির দাঁতের গোড়া থেকে সামনের দিকে সামান্য প্রসারিত হওয়া।", "Unique lengthening glide along the molars exclusive to Dad.", "সাধারণ د বা ظ-এর মতো উচ্চারণ।", QuranExampleRef("ٱلضَّآلِّينَ", "১:৭", 1, 7)),
        SifahItem("ghunnah", "الغنة", "গুন্নাহ (নাসিকা ধ্বনি)", "Nasal resonance", false, null, "ن এবং م", "নাকের বাঁশি থেকে বের হওয়া কোমল গুঞ্জনধ্বনি।", "Nasal resonance intrinsic to Noon and Meem.", "মৌখিক ধ্বনির মধ্যে গুন্নাহ মিশিয়ে ফেলা।", QuranExampleRef("إِنَّ", "১০৮:১", 108, 1))
    )

    val lessons: List<AcademyLesson> = listOf(
        AcademyLesson(
            id = "intro_start",
            levelNumber = 1,
            moduleId = "intro",
            titleBn = "শূন্য থেকে কুরআন শেখার শুরু",
            titleEn = "Starting from Zero",
            arabicTerm = "تَعَلُّمُ الْقُرْآنِ",
            objectivesBn = listOf("কুরআন শেখার সঠিক ক্রম জানা", "উচ্চারণ ও তাজবীদের গুরুত্ব বোঝা", "বাংলা ট্রান্সলিটারেশনের সীমাবদ্ধতা জানা"),
            explanationBn = "আরবি ভাষা না জেনেও ধাপে ধাপে পবিত্র কুরআন শুদ্ধভাবে পড়া শেখা সম্ভব। প্রথমে ২৮টি হরফ চেনা, এরপর হরকত ও যুক্তাক্ষর, তারপর মাখারিজ-সিফাত ও তাজবীদের নিয়ম আয়ত্ত করে বাস্তব আয়াত অনুশীলন করবেন।",
            explanationEn = "Even with zero Arabic background, you can progress systematically from the 28 letters to Harakat, joining, Makharij, Sifaat, Tajweed rules, and full Mushaf reading.",
            stepsBn = listOf(
                "১. নিয়মিত অল্প হলেও প্রতিদিন ১০–১৫ মিনিট অনুশীলন করুন।",
                "২. শুধু বাংলা বানান দেখে উচ্চারণ শিখবেন না — অভিজ্ঞ শিক্ষকের অডিও ও মাখরাজ নির্দেশনা অনুসরণ করুন।",
                "৩. প্রতিটি পাঠের শেষে কুইজ দিয়ে নিজের বোঝাপড়া যাচাই করুন।"
            ),
            correctVsIncorrectBn = "সঠিক: ধীরে, স্পষ্ট মাখরাজ ও নিয়মে পড়া। ভুল: কেবল বাংলা উচ্চারণ মুখস্থ করে তাড়াহুড়ো করে পড়া।",
            examples = listOf(QuranExampleRef("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "সূরা আল-ফাতিহা ১:১", 1, 1)),
            nextLessonId = "harakat_basic"
        ),
        AcademyLesson(
            id = "harakat_basic",
            levelNumber = 3,
            moduleId = "harakat",
            titleBn = "হরকত, তানভীন, সুকূন ও তাশদীদ",
            titleEn = "Harakat, Tanween, Sukoon & Shaddah",
            arabicTerm = "الْحَرَكَاتُ وَالسُّكُونُ",
            objectivesBn = listOf("ফাতহা, কাসরাহ ও দাম্মাহ চেনা", "তানভীন (দুই যবর/যের/পেশ) পড়া", "সুকূন ও তাশদীদের পার্থক্য বোঝা"),
            explanationBn = "আরবি হরফের স্বরবর্ণ নির্দেশ করতে হরকত ব্যবহার হয়: ফাতহা (ـَ) আ/অ-কার, কাসরাহ (ـِ) ই-কার, দাম্মাহ (ـُ) উ-কার। দুই ফাতহা (ـً), দুই কাসরাহ (ـٍ), দুই দাম্মাহ (ـٌ) হলে শেষে 'ন' ধ্বনি যুক্ত হয় (তানভীন)। সুকূন (ـْ) মানে হরফটি থেমে থাকবে এবং তাশদীদ (ـّ) মানে দুবার উচ্চারণ (প্রথমটি সাকিন, পরেরটি হরকতযুক্ত)।",
            explanationEn = "Vowels are marked with Fathah (a), Kasrah (i), Dammah (u). Double marks (Tanween) append an 'n' sound. Sukoon marks a vowelless stop; Shaddah doubles the consonant.",
            stepsBn = listOf(
                "ফাতহা (بَ), কাসরাহ (بِ), দাম্মাহ (بُ) আলাদা করে পড়ুন।",
                "তানভীন: بً (বান), بٍ (বিন), بٌ (বুন) — দীর্ঘ করবেন না।",
                "সুকূন (أَبْ) ও তাশদীদ (رَبِّ) — প্রথমটি থেমে, পরেরটি দুবার চাপে পড়ুন।"
            ),
            correctVsIncorrectBn = "সঠিক: প্রতিটি হরকত ১ আলিফেরও কম সময়ে স্পষ্ট করে পড়া। ভুল: ফাতহা/কাসরাহ/দাম্মাহ অতিরিক্ত টেনে মাদ্দ বানিয়ে ফেলা।",
            examples = listOf(
                QuranExampleRef("كَتَبَ", "শিক্ষামূলক উদাহরণ (কাতাবা)", 1, 1, isInstructionalOnly = true),
                QuranExampleRef("رَبِّ", "সূরা আল-ফাতিহা ১:২ (তাশদীদ উদাহরণ)", 1, 2),
                QuranExampleRef("عَظِيمٌۭ", "সূরা আল-বাকারাহ ২:৭ (তানভীন উদাহরণ)", 2, 7)
            ),
            nextLessonId = "tanween_lesson"
        ),
        AcademyLesson(
            id = "basic_words",
            levelNumber = 4,
            moduleId = "reading_basic",
            titleBn = "যুক্তাক্ষর ও প্রাথমিক কুরআন শব্দ পাঠ",
            titleEn = "Letter Joining & Basic Quran Words",
            arabicTerm = "وَصْلُ الْحُرُوفِ",
            objectivesBn = listOf("বিচ্ছিন্ন, শুরু, মধ্য ও শেষ রূপ চেনা", "কোন ৬টি হরফ পরে যুক্ত হয় না তা জানা", "সহজ কুরআনি শব্দ পড়া"),
            explanationBn = "আরবি লেখা হয় ডান থেকে বামে এবং বেশিরভাগ হরফ পরের হরফের সাথে যুক্ত হয়। তবে ৬টি হরফ — ا، د، ذ، ر، ز، و — শুধুমাত্র আগের হরফের সাথে যুক্ত হয়, পরের হরফের সাথে হয় না।",
            explanationEn = "Arabic reads right-to-left. Most letters connect on both sides except ا, د, ذ, ر, ز, و which never connect forward.",
            stepsBn = listOf(
                "শব্দের প্রতিটি হরফ আগে আলাদা করে শনাক্ত করুন।",
                "তারপর হরকতসহ ডান থেকে বামে একে একে যুক্ত করে পড়ুন।"
            ),
            correctVsIncorrectBn = "সঠিক: হরফের নুকতা (বিন্দু) দেখে চেনা। ভুল: তাড়াহুড়ো করে ب/ت/ث/ن/ي গুলিয়ে ফেলা।",
            examples = listOf(
                QuranExampleRef("بِسْمِ", "সূরা আল-ফাতিহা ১:১", 1, 1),
                QuranExampleRef("نَعْبُدُ", "সূরা আল-ফাতিহা ১:৫", 1, 5),
                QuranExampleRef("ٱهْدِنَا", "সূরা আল-ফাতিহা ১:৬", 1, 6)
            ),
            nextLessonId = "noon_sakinah"
        ),
        AcademyLesson(
            id = "noon_sakinah",
            levelNumber = 7,
            moduleId = "tajweed_core",
            titleBn = "নূন সাকিনাহ ও তানভীনের ৫টি নিয়ম",
            titleEn = "Noon Sakinah & Tanween",
            arabicTerm = "أَحْكَامُ النُّونِ السَّاكِنَةِ وَالتَّنْوِينِ",
            objectivesBn = listOf("ইযহার, ইদগাম, ইকলাব ও ইখফা আলাদা করা", "গুন্নাহসহ ও গুন্নাহছাড়া ইদগাম চেনা"),
            explanationBn = "নূন সাকিন (نْ) বা তানভীনের পর কোন হরফ এসেছে তার ওপর ৪টি প্রধান বিধান নির্ভর করে:\n• ইযহার হালকি (স্পষ্ট পড়া): ء ه ع ح غ خ\n• ইদগাম বি-গুন্নাহ (মিলিয়ে গুন্নাহসহ): ي ن م و (يَنْمُو)\n• ইদগাম বিলা-গুন্নাহ (মিলিয়ে গুন্নাহছাড়া): ل ر\n• ইকলাব (মীমে রূপান্তর + গুন্নাহ): ب\n• ইখফা হাকিকি (গোপন করে গুন্নাহসহ): বাকি ১৫টি হরফ।",
            explanationEn = "Depending on the letter following Noon Sakinah or Tanween: Izhar (6 throat letters), Idgham with Ghunnah (ي ن م و), Idgham without Ghunnah (ل ر), Iqlab (ب), or Ikhfa (remaining 15 letters).",
            stepsBn = listOf(
                "প্রথমে শব্দের নূন সাকিন বা তানভীন চিহ্নিত করুন।",
                "ঠিক পরের হরফ দেখে কোন নিয়ম প্রযোজ্য তা ঠিক করুন।",
                "ইদগাম বি-গুন্নাহ, ইকলাব ও ইখফায় প্রায় ২ হরকত পরিমাণ গুন্নাহ বজায় রাখুন।"
            ),
            correctVsIncorrectBn = "সঠিক: ইখফায় জিহ্বা পুরো না লাগিয়ে হালকা গুন্নাহ। ভুল: ইযহারে অকারণে গুন্নাহ টানা।",
            examples = listOf(
                QuranExampleRef("أَنْعَمْتَ", "সূরা আল-ফাতিহা ১:৭ (ইযহার হালকি)", 1, 7),
                QuranExampleRef("مِنۢ بَعْدِ", "সূরা আল-বাকারাহ ২:২৭ (ইকলাব)", 2, 27)
            ),
            nextLessonId = "meem_sakinah",
            requiresMastery = true
        ),
        AcademyLesson(
            id = "meem_sakinah",
            levelNumber = 7,
            moduleId = "tajweed_core",
            titleBn = "মীম সাকিনাহ, গুন্নাহ ও কলকলাহ",
            titleEn = "Meem Sakinah, Ghunnah & Qalqalah",
            arabicTerm = "أَحْكَامُ الْمِيمِ السَّاكِنَةِ",
            objectivesBn = listOf("ইখফা শাফাবী, ইদগাম শাফাবী ও ইযহার শাফাবী জানা", "কলকলাহর সুগরা ও কুবরা পার্থক্য জানা"),
            explanationBn = "মীম সাকিনের (مْ) ৩টি বিধান:\n• ইখফা শাফাবী: পরে ب এলে গুন্নাহসহ গোপন করে পড়া।\n• ইদগাম শাফাবী: পরে م এলে মিলিয়ে গুন্নাহসহ পড়া।\n• ইযহার শাফাবী: বাকি ২৬টি হরফে স্পষ্ট পড়া।\n\nগুন্নাহ: نّ ও مّ (মুশাদ্দাদ) সর্বদা পূর্ণ গুন্নাহসহ পড়তে হয়।\nকলকলাহ (ق ط ب ج د): শব্দের মাঝে সাকিন হলে সুগরা; আয়াতের শেষে ওয়াকফ করে থামলে কুবরা।",
            explanationEn = "Meem Sakinah has 3 rules: Ikhfa Shafawi (before ب), Idgham Shafawi (before م), Izhar Shafawi (all other 26 letters). Qalqalah (ق ط ب ج د) has Sughra (mid-word) and Kubra (pausing).",
            stepsBn = listOf(
                "মুশাদ্দাদ নূন ও মীমে (نّ/مّ) সর্বদা সুস্পষ্ট গুন্নাহ রাখুন।",
                "কলকলাহ হরফে অতিরিক্ত স্বরবর্ণ যোগ না করে ছোট প্রতিধ্বনি দিন।"
            ),
            correctVsIncorrectBn = "সঠিক: ইখফা শাফাবীতে ঠোঁটে কোমল স্পর্শ। ভুল: ইযহার শাফাবীতে و বা ف এর আগে গুন্নাহ করা।",
            examples = listOf(
                QuranExampleRef("عَلَيْهِمْ غَيْرِ", "সূরা আল-ফাতিহা ১:৭ (ইযহার শাফাবী)", 1, 7),
                QuranExampleRef("أَحَدٌ", "সূরা আল-ইখলাস ১১২:১ (কলকলাহ কুবরা)", 112, 1)
            ),
            nextLessonId = "ghunnah_rules",
            requiresMastery = true
        ),
        AcademyLesson(
            id = "madd_rules",
            levelNumber = 8,
            moduleId = "tajweed_adv",
            titleBn = "মাদ্দ (টেনে পড়ার পূর্ণাঙ্গ নিয়ম — হাফস)",
            titleEn = "Madd Rules (Hafs 'an 'Asim)",
            arabicTerm = "أَحْكَامُ الْمَدِّ",
            objectivesBn = listOf("মাদ্দ আসলি ও ফর'ঈ চেনা", "মাদ্দ মুত্তাসিল, মুনফাসিল, লাযিম ও আরিদের পরিমাণ জানা"),
            explanationBn = "হাফস আন আসিম (শাতিবিয়্যাহ পথ) অনুযায়ী প্রধান মাদ্দ ও টানের পরিমাণ:\n• মাদ্দ আসলি/তাবি'ঈ: ২ হরকত।\n• মাদ্দ বদল, মাদ্দ আওয়াদ ও সিলাহ সুগরা: ২ হরকত।\n• মাদ্দ ওয়াজিব মুত্তাসিল (একই শব্দে হামযাহ): ৪ বা ৫ হরকত।\n• মাদ্দ জায়িয মুনফাসিল (পরের শব্দে হামযাহ) ও সিলাহ কুবরা: ৪ বা ৫ হরকত (শাতিবিয়্যাহ)। *নোট: তাইয়্যিবাতুন নাশর পথে ২ হরকত (কসর) জায়েয হলেও এর সাথে সংশ্লিষ্ট নিয়ম অনুসরণীয়।*\n• মাদ্দ লাযিম (স্থায়ী সাকিন/তাশদীদ): ৬ হরকত।\n• মাদ্দ আরিদ লিস-সুকূন (ওয়াকফে অস্থায়ী সাকিন): ২, ৪ বা ৬ হরকত।\n• মাদ্দ লীন (ওয়াকফে): ২, ৪ বা ৬ হরকত।",
            explanationEn = "Core Madd counts (Hafs 'an 'Asim via ash-Shatibiyyah): Asli/Badal/Iwad/Silah Sughra (2), Wajib Muttasil (4–5), Jaiz Munfasil/Silah Kubra (4–5; 2 only via Tayyibat an-Nashr with matching rules), Lazim (6), Arid Lissukun (2/4/6), Leen (2/4/6).",
            stepsBn = listOf(
                "একই তিলাওয়াতে মুত্তাসিল/মুনফাসিল ও আরিদের পরিমাণ সামঞ্জস্যপূর্ণ রাখুন।",
                "মাদ্দে তাশদীদ দেখলে ৬ হরকত পূর্ণ করে তাশদীদ স্পষ্ট করুন।"
            ),
            correctVsIncorrectBn = "সঠিক: ধারাবাহিক ও স্থির পরিমাণ। ভুল: মাদ্দ আসলিকে ৪–৬ টানা অথবা মাদ্দ লাযিমকে ২ হরকতে কাটা।",
            examples = listOf(
                QuranExampleRef("ٱلضَّآلِّينَ", "সূরা আল-ফাতিহা ১:৭ (মাদ্দ লাযিম ৬ হরকত)", 1, 7),
                QuranExampleRef("ٱلْعَٰلَمِينَ", "সূরা আল-ফাতিহা ১:২ (মাদ্দ আরিদ লিস-সুকূন)", 1, 2),
                QuranExampleRef("إِنَّآ أَعْطَيْنَٰكَ", "সূরা আল-কাওসার ১০৮:১ (মাদ্দ মুনফাসিল)", 108, 1)
            ),
            nextLessonId = "raa_and_laam",
            requiresMastery = true
        ),
        AcademyLesson(
            id = "tafkheem_waqf",
            levelNumber = 8,
            moduleId = "tajweed_adv",
            titleBn = "তাফখীম-তারকীক, হামযাতুল ওয়াসল, ওয়াকফ ও সিজদা",
            titleEn = "Heavy/Light, Hamzatul Wasl, Waqf & Sajdah",
            arabicTerm = "التَّفْخِيمُ وَالوَقْفُ وَالابْتِدَاءُ",
            objectivesBn = listOf("ر ও আল্লাহ শব্দের ل ভারী/পাতলা করার নিয়ম জানা", "লাম শামসিয়্যাহ ও কামারিয়্যাহ জানা", "ওয়াকফের চিহ্ন ও সিজদা তিলাওয়াত চেনা"),
            explanationBn = "• র-এর নিয়ম: ফাতহা/দাম্মাহ হলে ভারী; কাসরাহ হলে পাতলা; সাকিন হলে আগের হরকত অনুযায়ী।\n• আল্লাহ শব্দের লাম: আগে ফাতহা বা দাম্মাহ থাকলে ভারী; কাসরাহ থাকলে পাতলা।\n• লাম শামসিয়্যাহ (লুকায়িত: যেমন ٱلرَّحْمَٰن) ও কামারিয়্যাহ (স্পষ্ট: যেমন ٱلْحَمْدُ)।\n• হামযাতুল ওয়াসল (ٱ) মিলিয়ে পড়লে পড়ে না; শুরুতে পড়লে হরকত পায়।\n• ওয়াকফ চিহ্ন: مـ (অবশ্যই থামা), لا (থামবেন না), ج (থামা/চলা উভয়ই জায়েয), صلى (চলা উত্তম), قلى (থামা উত্তম)।\n• সিজদা তিলাওয়াত: পবিত্র কুরআনে ১৫টি সিজদার আয়াত চিহ্নিত আছে।",
            explanationEn = "Covers Raa and Allah's Laam rules, Lam Shamsiyyah vs Qamariyyah, Hamzatul Wasl/Qat', standard Mushaf pause signs, and the 15 Sajdah Tilawah verses.",
            stepsBn = listOf(
                "থামার সময় শেষ হরফে সুকূন দিন (তানভীন ফাতহাতাইনে ১ আলিফ মাদ্দ আওয়াদ)।",
                "কুরআন রিডারে গিয়ে 'Sajdah Tilawah' ব্যাজযুক্ত আয়াতগুলো লক্ষ্য করুন।"
            ),
            correctVsIncorrectBn = "সঠিক: অর্থ অক্ষুণ্ণ রেখে উপযুক্ত স্থানে থামা। ভুল: ভুল স্থানে থেমে অর্থ বিঘ্নিত করা।",
            examples = listOf(
                QuranExampleRef("لِلَّهِ", "সূরা আল-ফাতিহা ১:২ (পাতলা লাম)", 1, 2),
                QuranExampleRef("رَبِّ", "সূরা আল-ফাতিহা ১:২ (ভারী রা)", 1, 2)
            ),
            nextLessonId = "guided_practice_surahs"
        )
    ) + AcademySupplementalLessonsData.extraLessons

    val quizQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            "q_letter_1", "alphabet", "letter_ayn",
            "কোন হরফটি গলার মধ্যভাগ (ওয়াসাতুল হালক) থেকে গভীরভাবে উচ্চারিত হয়?",
            "Which letter emerges from the middle of the throat?",
            "ع / ا",
            listOf("ا (আলিফ)", "ع (আইন)", "ك (কাফ)", "س (সীন)"),
            1,
            "ع (আইন) ও ح (হা) গলার মধ্যভাগ থেকে উচ্চারিত হয়।"
        ),
        QuizQuestion(
            "q_letter_2", "alphabet", "letter_qaf",
            "সাকিন অবস্থায় কলকলাহ (প্রতিধ্বনি) হয় কোন হরফে?",
            "Which letter exhibits Qalqalah when sakin?",
            "قُطْبُ جَدّ",
            listOf("ك", "س", "ق", "ه"),
            2,
            "কলকলাহর ৫টি হরফ হলো: ق ط ب ج د।"
        ),
        QuizQuestion(
            "q_harakat_1", "harakat", "harakat_basic",
            "কোন চিহ্নের ফলে হরফ দুবার উচ্চারিত হয় (প্রথমটি সাকিন, পরেরটি হরকতযুক্ত)?",
            "Which diacritic doubles the consonant sound?",
            "رَبِّ",
            listOf("সুকূন (ـْ)", "ফাতহা (ـَ)", "তাশদীদ (ـّ)", "কাসরাহ (ـِ)"),
            2,
            "তাশদীদ (ـّ) থাকলে প্রথম অংশ সাকিন ও দ্বিতীয় অংশ হরকতসহ পড়তে হয়।"
        ),
        QuizQuestion(
            "q_makharij_1", "makharij", "makharij_jawf",
            "মাদ্দের তিনটি হরফ (ا، و، ي) কোন মাখরাজ থেকে বের হয়?",
            "From which articulation area do the 3 Madd letters originate?",
            "الجوف",
            listOf("আশ-শাফাতান", "আল-জাওফ", "আল-খাইশূম", "আল-লিসান"),
            1,
            "মুখ ও গলার খালি অংশ (আল-জাওফ) থেকে তিনটি মাদ্দ হরফ উচ্চারিত হয়।"
        ),
        QuizQuestion(
            "q_makharij_2", "makharij", "makharij_khayshum",
            "গুন্নাহর ধ্বনি কোন স্থান থেকে বের হয়?",
            "From which area does Ghunnah resonance emerge?",
            "الخيشوم",
            listOf("আল-হালক", "আল-লিসান", "আল-খাইশূম (নাকের বাঁশি)", "আল-জাওফ"),
            2,
            "নাকের বাঁশি বা আল-খাইশূম হলো গুন্নাহর মাখরাজ।"
        ),
        QuizQuestion(
            "q_sifaat_1", "sifaat", "sifaat_itbaq",
            "নিচের কোন ৪টি হরফ ইতবাক (সর্বাধিক ভারী)?",
            "Which 4 letters possess Itbaq?",
            "الإطباق",
            listOf("ص ض ط ظ", "ب ت ث ج", "س ز ش ص", "ء ه ع ح"),
            0,
            "ইতবাকের ৪টি হরফ হলো: ص، ض، ط، ظ।"
        ),
        QuizQuestion(
            "q_tajweed_1", "tajweed_core", "noon_sakinah",
            "নূন সাকিন বা তানভীনের পর ب (বা) এলে কোন নিয়ম হয়?",
            "What rule applies when ب follows Noon Sakinah or Tanween?",
            "مِنۢ بَعْدِ",
            listOf("ইযহার হালকি", "ইদগাম বিলা-গুন্নাহ", "ইকলাব", "ইখফা শাফাবী"),
            2,
            "নূন সাকিন/তানভীনের পর ب এলে নূন মীমে রূপান্তরিত হয়ে গুন্নাহসহ পড়া হয় — একে ইকলাব বলে।"
        ),
        QuizQuestion(
            "q_tajweed_2", "tajweed_core", "noon_sakinah",
            "ইদগাম বিলা-গুন্নাহ (গুন্নাহ ছাড়া মিলিয়ে পড়া)-এর হরফ কয়টি ও কী কী?",
            "Which letters trigger Idgham without Ghunnah?",
            "إدغام بلا غنة",
            listOf("ي ن م و", "ل এবং ر", "ق ط ب ج د", "ء ه ع ح غ خ"),
            1,
            "নূন সাকিন বা তানভীনের পর ل বা ر এলে গুন্নাহ ছাড়াই মিলিয়ে পড়তে হয়।"
        ),
        QuizQuestion(
            "q_tajweed_3", "tajweed_adv", "madd_rules",
            "মাদ্দ লাযিম (যেমন ٱلضَّآلِّينَ)-এর সঠিক পরিমাণ কত হরকত?",
            "What is the required duration of Madd Lazim?",
            "ٱلضَّآلِّينَ",
            listOf("২ হরকত", "৩ হরকত", "৪ হরকত", "৬ হরকত"),
            3,
            "মাদ্দ লাযিম সর্বদা ৬ হরকত দীর্ঘ করে পড়তে হয়।"
        ),
        QuizQuestion(
            "q_tajweed_4", "tajweed_adv", "tafkheem_waqf",
            "পবিত্র কুরআনে সিজদা তিলাওয়াতের মোট আয়াত কয়টি?",
            "How many Sajdah Tilawah verses are in our verified Mushaf dataset?",
            "سَجْدَةُ التِّلَاوَة",
            listOf("১০টি", "১২টি", "১৪টি", "১৫টি"),
            3,
            "যাচাইকৃত হাফস মুসহাফ অনুযায়ী মোট ১৫টি সিজদার আয়াত রয়েছে।"
        )
    ) + AcademySupplementalLessonsData.extraQuizQuestions

    val tajweedColorLegend: List<TajweedColorRule> = listOf(
        TajweedColorRule("ghunnah", "গুন্নাহ (২ হরকত)", "Ghunnah (Nasalization)", 0xFF1B8A5A, "মুশাদ্দাদ নূন ও মীম এবং ইদগাম/ইখফায় নাসিকা ধ্বনি"),
        TajweedColorRule("ikhfa", "ইখফা", "Ikhfa (Concealment)", 0xFF2E7D32, "নূন সাকিন/তানভীনের পর ১৫টি হরফে গোপন করে গুন্নাহ"),
        TajweedColorRule("idgham", "ইদগাম", "Idgham (Merging)", 0xFF00838F, "পরের হরফের সাথে মিলিয়ে পড়া (গুন্নাহসহ / ছাড়া)"),
        TajweedColorRule("iqlab", "ইকলাব", "Iqlab (Conversion)", 0xFF1565C0, "ب এর আগে নূনকে মীমে রূপান্তর করে গুন্নাহ"),
        TajweedColorRule("qalqalah", "কলকলাহ", "Qalqalah (Echo)", 0xFFC62828, "সাকিন অবস্থায় ق ط ب ج د প্রতিধ্বনিসহ উচ্চারণ"),
        TajweedColorRule("madd", "মাদ্দ (টেনে পড়া)", "Madd (Elongation)", 0xFF8E24AA, "৪–৬ হরকত দীর্ঘ স্বর (মুত্তাসিল, মুনফাসিল, লাযিম)"),
        TajweedColorRule("silent", "অনুচ্চারিত / ওয়াকফ", "Silent / Hamzatul Wasl", 0xFF757575, "মিলিয়ে পড়ার সময় যে হরফ বা হামযাহ উচ্চারিত হয় না")
    )
}
