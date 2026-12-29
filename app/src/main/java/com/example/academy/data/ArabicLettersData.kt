package com.example.academy.data

/**
 * Complete 28 Arabic letters (Hijaiyyah order) with Bengali & English guidance,
 * Makharij/Sifaat classifications, 4 positional forms, common Bengali-speaker errors,
 * and verified Surah:Ayah links into the offline 6,236-ayah Room database.
 *
 * Review status: Standard classical curriculum — pending local qualified teacher audio & sign-off.
 */
object ArabicLettersData {

    val allLetters: List<ArabicLetterInfo> = listOf(
        ArabicLetterInfo(
            1, "alif", "ا", "আলিফ", "Alif", "a / ā", "ا", "ا", "ـا", "ـا", false,
            "الجوف", "আল-জাওফ (মুখের খালি অংশ)",
            "আলিফ যখন মাদ্দ রূপে আসে তখন মুখ ও গলার খালি অংশ থেকে স্বাভাবিকভাবে দীর্ঘ স্বর বের হয়।",
            "When elongated as a Madd letter, Alif sounds from the empty oral-throat space.",
            listOf("মাদ্দ হরফ (দীর্ঘস্বর)", "ইসতিফাল (নরম)"),
            "হামযাহ (ء) ও আলিফকে গুলিয়ে ফেলা; আলিফ সবসময় সাকিন ও তার আগে ফাতহা থাকে। (কিছু কায়দায় হামযাহসহ ২৯টি হরফ গণনা করা হয়।)",
            QuranExampleRef("ٱلْحَمْدُ", "সূরা আল-ফাতিহা ১:২", 1, 2)
        ),
        ArabicLetterInfo(
            2, "baa", "ب", "বা", "Baa", "b", "ب", "بـ", "ـبـ", "ـب", true,
            "الشفتان", "আশ-শাফাতান (দুই ঠোঁট)",
            "উপর ও নিচের ঠোঁটের ভিজা অংশ দৃঢ়ভাবে মিলিয়ে উচ্চারণ করতে হয়। সাকিন অবস্থায় কলকলাহ হবে।",
            "Produced by firmly closing the wet part of both lips; exhibits Qalqalah when sakin.",
            listOf("জাহর", "শিদ্দাহ", "ইসতিফাল", "কলকলাহ"),
            "সাকিন অবস্থায় কলকলাহ (প্রতিধ্বনি) বাদ দেওয়া বা অতিরিক্ত জোর দিয়ে অপ্রাকৃতিক স্বর যোগ করা।",
            QuranExampleRef("بِسْمِ", "সূরা আল-ফাতিহা ১:১", 1, 1)
        ),
        ArabicLetterInfo(
            3, "taa", "ت", "তা", "Taa", "t", "ت", "تـ", "ـتـ", "ـت", true,
            "اللسان", "আল-লিসান (জিহ্বার অগ্রভাগ)",
            "জিহ্বার অগ্রভাগ উপরের সামনের দাঁতের গোড়ায় আলতোভাবে লাগিয়ে নরমভাবে উচ্চারণ করতে হয়।",
            "Tip of the tongue touches the base of the upper front teeth with light airflow (Hams).",
            listOf("হামস", "শিদ্দাহ", "ইসতিফাল", "ইনফিতাহ"),
            "বাংলা 'ট'-এর মতো ভারী করে উচ্চারণ করা বা ط (ত্বা)-এর মতো মোটা শোনানো।",
            QuranExampleRef("تَبَّتْ", "সূরা আল-মাসাদ ১১১:১", 111, 1)
        ),
        ArabicLetterInfo(
            4, "thaa", "ث", "ছা", "Thaa", "th", "ث", "ثـ", "ـثـ", "ـث", true,
            "اللسان", "আল-লিসান (জিহ্বার ডগা ও দাঁতের আগা)",
            "জিহ্বার অগ্রভাগ উপরের সামনের দুই দাঁতের কিনারায় আলতোভাবে ছুঁয়ে নরম বাতাসসহ উচ্চারণ করতে হয়।",
            "Tip of the tongue gently touches the edges of the upper front incisors.",
            listOf("হামস", "রিখওয়াহ", "ইসতিফাল", "ইনফিতাহ"),
            "বাংলা 'স'-এর মতো শিস দিয়ে উচ্চারণ করা — এতে س বা ص হয়ে যায়।",
            QuranExampleRef("كَثِيرًۭا", "সূরা আন-নিসা ৪:১", 4, 1)
        ),
        ArabicLetterInfo(
            5, "jeem", "ج", "জীম", "Jeem", "j", "ج", "جـ", "ـجـ", "ـج", true,
            "اللسان", "আল-লিসান (জিহ্বার মধ্যভাগ)",
            "জিহ্বার মধ্যভাগ উপরের তালুর মধ্যভাগের সাথে মিলিয়ে দৃঢ়ভাবে উচ্চারণ হয়; সাকিনে কলকলাহ।",
            "Middle of the tongue presses firmly against the hard palate; Qalqalah when sakin.",
            listOf("জাহর", "শিদ্দাহ", "ইসতিফাল", "কলকলাহ"),
            "অতিরিক্ত বাতাস ছেড়ে বাংলা 'চ' বা নরম 'জ়'-এর মতো উচ্চারণ করা।",
            QuranExampleRef("جَآءَ", "সূরা আন-নাসর ১১০:১", 110, 1)
        ),
        ArabicLetterInfo(
            6, "haa", "ح", "হা (বড়/হলকি)", "Haa", "ḥ", "ح", "حـ", "ـحـ", "ـح", true,
            "الحلق", "আল-হালক (গলার মধ্যভাগ)",
            "গলার ঠিক মাঝখান থেকে পরিষ্কার, মসৃণ ও উষ্ণ বাতাসসহ উচ্চারণ করতে হয়।",
            "Clear, friction-rich breath sound emerging from the middle of the throat.",
            listOf("হামস", "রিখওয়াহ", "ইসতিফাল", "ইনফিতাহ"),
            "হালকা ه (হা)-এর মতো উচ্চারণ করা অথবা খসখসে خ (খা)-এর মতো ঘর্ষণ তৈরি করা।",
            QuranExampleRef("ٱلْحَمْدُ", "সূরা আল-ফাতিহা ১:২", 1, 2)
        ),
        ArabicLetterInfo(
            7, "khaa", "خ", "খা", "Khaa", "kh", "خ", "خـ", "ـخـ", "ـخ", true,
            "الحلق", "আল-হালক (গলার উপরের অংশ)",
            "মুখের কাছাকাছি গলার উপরের অংশ থেকে মোটা ও ঘর্ষণযুক্ত ধ্বনিতে উচ্চারণ হয়।",
            "Heavy fricative from the upper part of the throat closest to the mouth.",
            listOf("হামস", "রিখওয়াহ", "ইসতি'লা (মোটা)", "ইনফিতাহ"),
            "বাংলা 'খ' বা 'ক'-এর মতো শুষ্ক ও পাতলা করে বলা।",
            QuranExampleRef("خَلَقَ", "সূরা আল-আলাক ৯৬:১", 96, 1)
        ),
        ArabicLetterInfo(
            8, "dal", "د", "দাল", "Dal", "d", "د", "د", "ـد", "ـد", false,
            "اللسان", "আল-লিসান (জিহ্বার অগ্রভাগ)",
            "জিহ্বার ডগা উপরের সামনের দাঁতের গোড়ায় শক্তভাবে লাগিয়ে নরমভাবে উচ্চারণ হয়; সাকিনে কলকলাহ।",
            "Tip of the tongue presses the base of upper front teeth; Qalqalah when sakin.",
            listOf("জাহর", "শিদ্দাহ", "ইসতিফাল", "কলকলাহ"),
            "মোটা ض (দ্বাদ) বা 'ড'-এর মতো ভারী করে উচ্চারণ করা।",
            QuranExampleRef("ٱلدِّينِ", "সূরা আল-ফাতিহা ১:৪", 1, 4)
        ),
        ArabicLetterInfo(
            9, "dhal", "ذ", "যাল", "Dhal", "dh", "ذ", "ذ", "ـذ", "ـذ", false,
            "اللسان", "আল-লিসান (জিহ্বার ডগা ও দাঁতের আগা)",
            "জিহ্বার অগ্রভাগ উপরের সামনের দাঁতের কিনারায় রেখে আওয়াজসহ নরমভাবে উচ্চারণ হয়।",
            "Voiced interdental sound; tongue tip gently meets upper incisor edges.",
            listOf("জাহর", "রিখওয়াহ", "ইসতিফাল", "ইনফিতাহ"),
            "বাংলা 'জ' বা শিসযুক্ত ز (যা)-এর মতো উচ্চারণ করা।",
            QuranExampleRef("ٱلَّذِينَ", "সূরা আল-ফাতিহা ১:৭", 1, 7)
        ),
        ArabicLetterInfo(
            10, "raa", "ر", "রা", "Raa", "r", "ر", "ر", "ـر", "ـر", false,
            "اللسان", "আল-লিসান (জিহ্বার অগ্রভাগ ও তালু)",
            "জিহ্বার ডগা ও উপরের অংশ দাঁতের গোড়ার ঠিক পিছনের তালুতে আলতো কম্পনসহ লাগে।",
            "Tongue tip taps gently against the upper gum ridge; heavy or light depending on vowel.",
            listOf("জাহর", "বায়নিয়্যাহ", "ইনহিরাফ", "তাকরীর"),
            "অতিরিক্ত কাঁপানো (বারবার ররর বলা) অথবা ভুল জায়গায় তাফখীম/তারকীক করা।",
            QuranExampleRef("ٱلرَّحْمَٰنِ", "সূরা আল-ফাতিহা ১:১", 1, 1)
        ),
        ArabicLetterInfo(
            11, "zay", "ز", "যা", "Zay", "z", "ز", "ز", "ـز", "ـز", false,
            "اللسان", "আল-লিসান (জিহ্বার ডগা ও নিচের দাঁত)",
            "জিহ্বার অগ্রভাগ নিচের সামনের দাঁতের ভেতরের দিকের কাছে রেখে স্পষ্ট শিস ধ্বনিসহ উচ্চারণ।",
            "Voiced sibilant (Safir) with tongue tip near the lower front teeth.",
            listOf("জাহর", "রিখওয়াহ", "ইসতিফাল", "সাফীর"),
            "বাংলা 'জ'-এর মতো শিসবিহীন উচ্চারণ বা ভারী ظ-এর সাথে মিশিয়ে ফেলা।",
            QuranExampleRef("زُلْزِلَتِ", "সূরা আয-যালযালাহ ৯৯:১", 99, 1)
        ),
        ArabicLetterInfo(
            12, "seen", "س", "সীন", "Seen", "s", "س", "سـ", "ـسـ", "ـس", true,
            "اللسان", "আল-লিসান (জিহ্বার ডগা ও নিচের দাঁত)",
            "নরম ও পাতলা শিস ধ্বনিতে উচ্চারণ হয়; মুখ গোল বা ভারী হবে না।",
            "Light unemphatic sibilant (Safir) from the tongue tip near lower incisors.",
            listOf("হামস", "রিখওয়াহ", "ইসতিফাল", "সাফীর"),
            "ভারী ص (সাদ)-এর মতো উচ্চারণ করা বা শিস কমিয়ে ث-এর মতো করা।",
            QuranExampleRef("نَسْتَعِينُ", "সূরা আল-ফাতিহা ১:৫", 1, 5)
        ),
        ArabicLetterInfo(
            13, "sheen", "ش", "শীন", "Sheen", "sh", "ش", "شـ", "ـشـ", "ـش", true,
            "اللسان", "আল-লিসান (জিহ্বার মধ্যভাগ)",
            "জিহ্বার মধ্যভাগ তালুর কাছে এনে মুখের ভেতর বাতাস ছড়িয়ে (তাফাশশী) উচ্চারণ করতে হয়।",
            "Middle tongue approaches hard palate spreading airflow softly (Tafashshi).",
            listOf("হামস", "রিখওয়াহ", "ইসতিফাল", "তাফাশশী"),
            "বাতাসের বিস্তৃতি কমিয়ে 'স'-এর মতো চিকন করা বা অপ্রয়োজনীয় ঠোঁট গোল করা।",
            QuranExampleRef("شَرِّ", "সূরা আল-ফালাক ১১৩:২", 113, 2)
        ),
        ArabicLetterInfo(
            14, "sad", "ص", "সাদ", "Sad", "ṣ", "ص", "صـ", "ـصـ", "ـص", true,
            "اللسان", "আল-লিসান (জিহ্বার ডগা + পিছন উঁচু)",
            "শিস ধ্বনিসহ জিহ্বার পিছন অংশ উপরের তালুর দিকে তুলে মোটা ও পূর্ণ ধ্বনিতে উচ্চারণ।",
            "Emphatic heavy sibilant (Isti'la + Itbaq + Safir).",
            listOf("হামস", "রিখওয়াহ", "ইসতি'লা", "ইতবাক", "সাফীর"),
            "সাধারণ س (সীন)-এর মতো পাতলা করে পড়া বা শুরুতে ঠোঁট গোল করা।",
            QuranExampleRef("ٱلصِّرَٰطَ", "সূরা আল-ফাতিহা ১:৬", 1, 6)
        ),
        ArabicLetterInfo(
            15, "dad", "ض", "দ্বাদ", "Dad", "ḍ", "ض", "ضـ", "ـضـ", "ـض", true,
            "اللسان", "আল-লিসান (জিহ্বার পাশ্বভাগ ও মাড়ির দাঁত)",
            "জিহ্বার এক বা দুই পাশ উপরের মাড়ির দাঁতের সাথে চাপ দিয়ে দীর্ঘ প্রবাহসহ (ইসতিতালাহ) ভারী ধ্বনি।",
            "Side edge(s) of the tongue press upper molars with elongation (Istitalah).",
            listOf("জাহর", "রিখওয়াহ", "ইসতি'লা", "ইতবাক", "ইসতিতালাহ"),
            "সাধারণ দ (د) বা য (ظ)-এর মতো উচ্চারণ করা; আরবির অনন্য হরফ হওয়ায় শিক্ষক থেকে শোনা জরুরি।",
            QuranExampleRef("ٱلضَّآلِّينَ", "সূরা আল-ফাতিহা ১:৭", 1, 7)
        ),
        ArabicLetterInfo(
            16, "taa_heavy", "ط", "ত্বা", "Taa (Heavy)", "ṭ", "ط", "طـ", "ـطـ", "ـط", true,
            "اللسان", "আল-লিসান (জিহ্বার ডগা + পিছন উঁচু)",
            "জিহ্বার ডগা উপরের দাঁতের গোড়ায় ও পিছন অংশ তালুতে তুলে সবচেয়ে ভারী ধ্বনিতে; সাকিনে কলকলাহ।",
            "Heaviest emphatic stop with Qalqalah when sakin.",
            listOf("জাহর", "শিদ্দাহ", "ইসতি'লা", "ইতবাক", "কলকলাহ"),
            "পাতলা ت (তা)-এর মতো বাতাস ছেড়ে পড়া।",
            QuranExampleRef("صِرَٰطَ", "সূরা আল-ফাতিহা ১:৭", 1, 7)
        ),
        ArabicLetterInfo(
            17, "dhaa_heavy", "ظ", "যোয়া", "Dhaa (Heavy)", "ẓ", "ظ", "ظـ", "ـظـ", "ـظ", true,
            "اللسان", "আল-লিসান (জিহ্বার ডগা + দাঁতের আগা, ভারী)",
            "জিহ্বার ডগা উপরের দাঁতের কিনারায় রেখে পিছনের অংশ উঁচু করে মোটা ও গম্ভীর ধ্বনিতে উচ্চারণ।",
            "Emphatic voiced interdental sound with Isti'la and Itbaq.",
            listOf("জাহর", "রিখওয়াহ", "ইসতি'লা", "ইতবাক"),
            "শিস দিয়ে ز (যা) বা পাতলা ذ (যাল) বানিয়ে ফেলা।",
            QuranExampleRef("عَظِيمٌۭ", "সূরা আল-বাকারাহ ২:৭", 2, 7)
        ),
        ArabicLetterInfo(
            18, "ayn", "ع", "আইন", "Ayn", "ʿ", "ع", "عـ", "ـعـ", "ـع", true,
            "الحلق", "আল-হালক (গলার মধ্যভাগ)",
            "গলার মাঝখানে হালকা সংকোচন তৈরি করে গভীর ও পরিষ্কার আওয়াজে উচ্চারণ করতে হয়।",
            "Deep voiced pharyngeal sound emerging from the middle throat.",
            listOf("জাহর", "বায়নিয়্যাহ", "ইসতিফাল", "ইনফিতাহ"),
            "বাংলায় সাধারণ 'আ' বা হামযাহ (ء/ا)-এর মতো উচ্চারণ করলে অর্থ বদলে যেতে পারে।",
            QuranExampleRef("ٱلْعَٰلَمِينَ", "সূরা আল-ফাতিহা ১:২", 1, 2)
        ),
        ArabicLetterInfo(
            19, "ghayn", "غ", "গাইন", "Ghayn", "gh", "غ", "غـ", "ـغـ", "ـغ", true,
            "الحلق", "আল-হালক (গলার উপরের অংশ)",
            "গলার উপরের অংশ থেকে হালকা ঘর্ষণযুক্ত মোটা ও গম্ভীর ধ্বনি (কুলকুচি করার স্থানের কাছে)।",
            "Heavy voiced fricative from the upper throat.",
            listOf("জাহর", "রিখওয়াহ", "ইসতি'লা", "ইনফিতাহ"),
            "সাধারণ বাংলা 'গ'-এর মতো জিহ্বার পিছন থেকে উচ্চারণ করা।",
            QuranExampleRef("غَيْرِ", "সূরা আল-ফাতিহা ১:৭", 1, 7)
        ),
        ArabicLetterInfo(
            20, "faa", "ف", "ফা", "Faa", "f", "ف", "فـ", "ـفـ", "ـف", true,
            "الشفتان", "আশ-শাফাতান (নিচের ঠোঁট ও উপরের দাঁত)",
            "উপরের সামনের দাঁতের কিনারা নিচের ঠোঁটের ভিজা ভেতরের অংশে আলতো রেখে নরম বাতাসসহ উচ্চারণ।",
            "Edges of the upper front teeth lightly touch the inner lower lip.",
            listOf("হামস", "রিখওয়াহ", "ইসতিফাল", "ইনফিতাহ"),
            "দুই ঠোঁট বন্ধ করে বাংলা 'ফ' (প-এর মহাপ্রাণ) উচ্চারণ করা।",
            QuranExampleRef("فِيهِ", "সূরা আল-বাকারাহ ২:২", 2, 2)
        ),
        ArabicLetterInfo(
            21, "qaf", "ق", "ক্বাফ", "Qaf", "q", "ق", "قـ", "ـقـ", "ـق", true,
            "اللسان", "আল-লিসান (জিহ্বার একদম গোড়া ও নরম তালু)",
            "জিহ্বার একদম গোড়া উপরের নরম তালুতে দৃঢ়ভাবে লাগিয়ে গভীর ও মোটা ধ্বনি; সাকিনে কলকলাহ।",
            "Deepest back of the tongue strikes the soft palate; strong Qalqalah when sakin.",
            listOf("জাহর", "শিদ্দাহ", "ইসতি'লা", "কলকলাহ"),
            "সামনে এনে সাধারণ ك (কাফ)-এর মতো পাতলা করে পড়া।",
            QuranExampleRef("قُلْ", "সূরা আল-ইখলাস ১১২:১", 112, 1)
        ),
        ArabicLetterInfo(
            22, "kaf", "ك", "কাফ", "Kaf", "k", "ك", "كـ", "ـكـ", "ـك", true,
            "اللسان", "আল-লিসান (জিহ্বার গোড়ার একটু সামনে)",
            "ق-এর মাখরাজ থেকে একটু সামনে শক্ত ও নরম তালুর সংযোগস্থল থেকে পাতলা ও হালকা বাতাসসহ উচ্চারণ।",
            "Slightly forward from Qaf, meeting the junction of soft and hard palate with light Hams.",
            listOf("হামস", "শিদ্দাহ", "ইসতিফাল", "ইনফিতাহ"),
            "ভারী করে ق (ক্বাফ) বা খসখসে خ (খা)-এর মতো উচ্চারণ করা।",
            QuranExampleRef("مَٰلِكِ", "সূরা আল-ফাতিহা ১:৪", 1, 4)
        ),
        ArabicLetterInfo(
            23, "lam", "ل", "লাম", "Lam", "l", "ل", "لـ", "ـلـ", "ـل", true,
            "اللسان", "আল-লিসান (জিহ্বার সামনের কিনারা)",
            "জিহ্বার অগ্রভাগের পাশ উপরের দাঁতের মাড়ির সাথে মিলিয়ে মসৃণভাবে উচ্চারণ; আল্লাহ শব্দে বিশেষ নিয়ম আছে।",
            "Front edges of the tongue press upper gum ridge; heavy only in Allah's name after Fathah/Dammah.",
            listOf("জাহর", "বায়নিয়্যাহ", "ইনহিরাফ", "ইসতিফাল"),
            "সাধারণ ক্ষেত্রে অপ্রয়োজনীয়ভাবে লামকে মোটা করা।",
            QuranExampleRef("لِلَّهِ", "সূরা আল-ফাতিহা ১:২", 1, 2)
        ),
        ArabicLetterInfo(
            24, "meem", "م", "মীম", "Meem", "m", "م", "مـ", "ـمـ", "ـم", true,
            "الشفتان", "আশ-শাফাতান (দুই ঠোঁট ও নাক)",
            "দুই ঠোঁটের শুষ্ক অংশ আলতোভাবে মিলিয়ে নাকের গুন্নাহর সহযোগিতায় উচ্চারণ হয়।",
            "Lightly closing the dry portion of both lips with nasal resonance (Ghunnah).",
            listOf("জাহর", "বায়নিয়্যাহ", "গুন্নাহ"),
            "ইদগাম/ইখফা শাফাবীর ক্ষেত্রে গুন্নাহর সময়কাল ঠিক না রাখা।",
            QuranExampleRef("مِنَ", "সূরা আন-নাস ১১৪:৬", 114, 6)
        ),
        ArabicLetterInfo(
            25, "noon", "ن", "নূন", "Noon", "n", "ن", "نـ", "ـنـ", "ـن", true,
            "اللسان", "আল-লিসান ও আল-খাইশূম",
            "জিহ্বার ডগা উপরের দাঁতের মাড়িতে এবং নাকের বাঁশি থেকে সূক্ষ্ম গুন্নাহসহ উচ্চারণ হয়।",
            "Tongue tip touches upper gum ridge accompanied by nasal resonance (Ghunnah).",
            listOf("জাহর", "বায়নিয়্যাহ", "গুন্নাহ"),
            "নূন সাকিন বা মুশাদ্দাদ নূনে গুন্নাহ ছেড়ে দেওয়া।",
            QuranExampleRef("نَعْبُدُ", "সূরা আল-ফাতিহা ১:৫", 1, 5)
        ),
        ArabicLetterInfo(
            26, "haa_soft", "ه", "হা (গোল/নরম)", "Haa (Soft)", "h", "ه", "هـ", "ـهـ", "ـه", true,
            "الحلق", "আল-হালক (গলার একদম নিচের অংশ)",
            "গলার একদম গভীর থেকে কোমল ও স্বাভাবিক নিঃশ্বাসের সাথে উচ্চারণ হয়।",
            "Soft breathy sound originating from the deepest part of the throat.",
            listOf("হামস", "রিখওয়াহ", "ইসতিফাল", "ইনফিতাহ"),
            "শব্দশেষে দুর্বল করে ফেলে দেওয়া বা মধ্য-হলকের ح বানিয়ে ফেলা।",
            QuranExampleRef("ٱهْدِنَا", "সূরা আল-ফাতিহা ১:৬", 1, 6)
        ),
        ArabicLetterInfo(
            27, "waw", "و", "ওয়াও", "Waw", "w / ū", "و", "و", "ـو", "ـو", false,
            "الشفتان", "আশ-শাফাতান (দুই ঠোঁট গোল করে)",
            "দুই ঠোঁট সামনের দিকে গোল করে (ফাঁক রেখে) উচ্চারণ হয়; মাদ্দ অবস্থায় আল-জাওফ থেকে আসে।",
            "Both lips round forward with a small opening; from Al-Jawf when acting as a Madd letter.",
            listOf("জাহর", "রিখওয়াহ", "ইসতিফাল", "লীন"),
            "বাংলা 'ভ' বা নিচের ঠোঁট দাঁতে লাগিয়ে ইংরেজি 'v'-এর মতো পড়া।",
            QuranExampleRef("وَإِيَّاكَ", "সূরা আল-ফাতিহা ১:৫", 1, 5)
        ),
        ArabicLetterInfo(
            28, "yaa", "ي", "ইয়া", "Yaa", "y / ī", "ي", "يـ", "ـيـ", "ـي", true,
            "اللسان", "আল-লিসান (জিহ্বার মধ্যভাগ)",
            "জিহ্বার মধ্যভাগ উপরের তালুর কাছে তুলে নরমভাবে উচ্চারণ হয়; মাদ্দ অবস্থায় আল-জাওফ থেকে আসে।",
            "Middle of the tongue rises toward the hard palate; Al-Jawf when acting as a Madd letter.",
            listOf("জাহর", "রিখওয়াহ", "ইসতিফাল", "লীন"),
            "শক্তভাবে চেপে বাংলা 'জ' বা ইংরেজি 'j'-এর মতো করে ফেলা।",
            QuranExampleRef("يَوْمِ", "সূরা আল-ফাতিহা ১:৪", 1, 4)
        )
    )

    /** 8 commonly confused letter pairs for Bengali-speaking beginners */
    val confusedPairs: List<ConfusedLetterPair> = listOf(
        ConfusedLetterPair(
            "alif_ayn", "ا", "ع", "আলিফ (হামযাহ) বনাম আইন", "Alif/Hamzah vs Ayn",
            "হামযাহ/আলিফ গলার নিচ থেকে স্পষ্ট ঝাঁকুনিতে আসে; আর আইন (ع) গলার মধ্যভাগ থেকে গভীর ও মসৃণ সংকোচনে আসে।",
            "Hamzah starts sharply from the deepest throat; Ayn resonates smoothly from the middle throat.",
            "أَلَمْ — عَلِمَ"
        ),
        ConfusedLetterPair(
            "haa_soft_haa", "ح", "ه", "বড় হা (ح) বনাম গোল হা (ه)", "Haa (ḥ) vs Haa (h)",
            "ح গলার মাঝখান থেকে পরিষ্কার ঘর্ষণযুক্ত বাতাস; আর ه গলার একদম নিচ থেকে কোমল নিঃশ্বাস।",
            "ح is crisp from the middle throat; ه is soft from the deepest throat.",
            "حَمْدُ — هُدًى"
        ),
        ConfusedLetterPair(
            "khaa_kaf", "خ", "ك", "খা (خ) বনাম কাফ (ك)", "Khaa vs Kaf",
            "خ গলার উপরের অংশ থেকে ঘর্ষণসহ ভারী; আর ك মুখের ভেতর তালুতে লেগে পাতলা ধ্বনি।",
            "خ is a heavy throat fricative; ك is a light palatal stop.",
            "خَلَقَ — كَتَبَ"
        ),
        ConfusedLetterPair(
            "qaf_kaf", "ق", "ك", "ক্বাফ (ق) বনাম কাফ (ك)", "Qaf vs Kaf",
            "ق জিহ্বার একদম গোড়া নরম তালুতে লেগে ভারী হয় (সাকিনে কলকলাহ); ك একটু সামনে থেকে পাতলা হয়।",
            "ق is deep and emphatic (with Qalqalah); ك is further forward and light.",
            "قُلْ — كُلّ"
        ),
        ConfusedLetterPair(
            "sad_seen", "ص", "س", "সাদ (ص) বনাম সীন (س)", "Sad vs Seen",
            "দুটোতেই শিস আছে, কিন্তু ص-এ জিহ্বার পিছন উঁচু হয়ে ভারী হয়; س একদম পাতলা ও নরম।",
            "Both carry Safir; ص is heavy/emphatic while س is light.",
            "صَبْر — سَمِعَ"
        ),
        ConfusedLetterPair(
            "dad_dal", "ض", "د", "দ্বাদ (ض) বনাম দাল (د)", "Dad vs Dal",
            "ض জিহ্বার পাশ উপরের মাড়ির দাঁতে চেপে দীর্ঘ প্রবাহসহ ভারী; د জিহ্বার ডগায় ও পাতলা (সাকিনে কলকলাহ)।",
            "ض presses tongue side against molars with Istitalah; د uses the tongue tip with Qalqalah.",
            "ضَلَّ — دَلَّ"
        ),
        ConfusedLetterPair(
            "taa_heavy_taa", "ط", "ت", "ত্বা (ط) বনাম তা (ت)", "Heavy Taa (ṭ) vs Taa (t)",
            "ط সবচেয়ে ভারী ও বাতাসহীন (সাকিনে কলকলাহ); ت পাতলা এবং হালকা বাতাসসহ (হামস)।",
            "ط is maximally heavy with Qalqalah; ت is light with soft breath (Hams).",
            "طَابَ — تَابَ"
        ),
        ConfusedLetterPair(
            "dhaa_zay", "ظ", "ز", "যোয়া (ظ) বনাম যা (ز)", "Heavy Dhaa (ẓ) vs Zay (z)",
            "ظ জিহ্বার ডগা দাঁতের কিনারায় রেখে ভারী ও শিসবিহীন; ز দাঁতের পেছন থেকে শিসযুক্ত ও পাতলা।",
            "ظ is emphatic interdental without whistle; ز is light sibilant with Safir.",
            "ظَلَمَ — زَعَمَ"
        )
    )
}
