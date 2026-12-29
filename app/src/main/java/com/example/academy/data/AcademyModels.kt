package com.example.academy.data

/**
 * Qualified Tajweed teacher review lifecycle.
 * Never fabricate reviewer identities, credentials, or approval dates.
 */
enum class TeacherReviewStatus(val labelBn: String, val labelEn: String) {
    PENDING("পর্যালোচনা মুলতুবি", "Pending"),
    REVIEWED("পর্যালোচিত", "Reviewed"),
    APPROVED("অনুমোদিত", "Approved")
}

/**
 * Verification status for pronunciation & recitation audio.
 * Never mark synthetic or unverified audio as VERIFIED_AVAILABLE.
 */
enum class AudioVerificationStatus(val labelBn: String, val labelEn: String) {
    PENDING_VERIFICATION("অডিও যাচাই মুলতুবি", "Audio pending verification"),
    VERIFIED_AVAILABLE("যাচাইকৃত অডিও প্রস্তুত", "Verified audio available")
}

data class LessonReviewMetadata(
    val reviewStatus: TeacherReviewStatus = TeacherReviewStatus.PENDING,
    val reviewerName: String? = null,
    val reviewerCredentials: String? = null,
    val reviewedDate: String? = null,
    val riwayah: String = "Hafs 'an 'Asim (via ash-Shatibiyyah)",
    val audioStatus: AudioVerificationStatus = AudioVerificationStatus.PENDING_VERIFICATION,
    val audioSource: String? = null,
    val audioTeacher: String? = null,
    val audioLicense: String? = null,
    val audioFormatNote: String? = null,
    val curriculumNoteBn: String? = null
)

data class QuranExampleRef(
    val arabicSnippet: String,
    val labelBn: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val isInstructionalOnly: Boolean = false,
    val verifiedSource: String = "Tanzil quran-uthmani v1.1 (CC BY 3.0)"
)

data class ArabicLetterInfo(
    val order: Int,
    val code: String,
    val letter: String,
    val nameBn: String,
    val nameEn: String,
    val transliteration: String,
    val isolatedForm: String,
    val initialForm: String,
    val middleForm: String,
    val finalForm: String,
    val connectsForward: Boolean,
    val makhrajAreaAr: String,
    val makhrajAreaBn: String,
    val makhrajDetailBn: String,
    val makhrajDetailEn: String,
    val sifaatTags: List<String>,
    val commonMistakeBn: String,
    val exampleRef: QuranExampleRef,
    val review: LessonReviewMetadata = LessonReviewMetadata()
)

data class ConfusedLetterPair(
    val id: String,
    val firstLetter: String,
    val secondLetter: String,
    val titleBn: String,
    val titleEn: String,
    val keyDifferenceBn: String,
    val keyDifferenceEn: String,
    val contrastExample: String,
    val isInstructionalComparison: Boolean = true,
    val review: LessonReviewMetadata = LessonReviewMetadata()
)

data class MakharijArea(
    val id: String,
    val order: Int,
    val arabicName: String,
    val bengaliName: String,
    val englishName: String,
    val letters: List<String>,
    val subPointsBn: List<String>,
    val descriptionBn: String,
    val descriptionEn: String,
    val commonMistakeBn: String,
    val correctVsWrongNoteBn: String,
    val review: LessonReviewMetadata = LessonReviewMetadata()
)

data class SifahItem(
    val id: String,
    val arabicName: String,
    val bengaliName: String,
    val englishName: String,
    val hasOpposite: Boolean,
    val pairLabel: String?,
    val letters: String,
    val explanationBn: String,
    val explanationEn: String,
    val mistakeNoteBn: String,
    val exampleRef: QuranExampleRef,
    val review: LessonReviewMetadata = LessonReviewMetadata()
)

data class AcademyLesson(
    val id: String,
    val levelNumber: Int,
    val moduleId: String,
    val titleBn: String,
    val titleEn: String,
    val arabicTerm: String,
    val objectivesBn: List<String>,
    val explanationBn: String,
    val explanationEn: String,
    val stepsBn: List<String>,
    val correctVsIncorrectBn: String,
    val examples: List<QuranExampleRef>,
    val nextLessonId: String? = null,
    val requiresMastery: Boolean = false,
    val review: LessonReviewMetadata = LessonReviewMetadata()
)

data class TajweedConventionNote(
    val id: String,
    val topicBn: String,
    val topicEn: String,
    val standardHafsShatibiyyah: String,
    val notableDifferenceBn: String
)

data class QuizQuestion(
    val id: String,
    val moduleId: String,
    val lessonId: String,
    val promptBn: String,
    val promptEn: String,
    val arabicHighlight: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanationBn: String
)

data class LearningLevel(
    val number: Int,
    val titleBn: String,
    val titleEn: String,
    val descriptionBn: String,
    val moduleId: String,
    val targetRoute: String
)

data class TajweedColorRule(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val colorHex: Long,
    val shortRuleBn: String
)
