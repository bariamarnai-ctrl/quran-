package com.example

import com.example.academy.data.AcademyCurriculumData
import com.example.academy.data.ArabicLettersData
import com.example.academy.data.AudioVerificationStatus
import com.example.academy.data.AyahTajweedRecord
import com.example.academy.data.LessonReviewMetadata
import com.example.academy.data.TajweedAnnotationSpan
import com.example.academy.data.TajweedAnnotationValidator
import com.example.academy.data.TajweedDatasetManifest
import com.example.academy.data.TeacherReviewStatus
import com.example.core.AppBranding
import com.example.data.local.seed.SurahCatalog
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class AcademyDataIntegrityTest {

    private val surahAyahCounts = SurahCatalog.allSurahs.associate { it.number to it.ayahCount }

    private fun loadUthmaniAyahMap(): Map<Pair<Int, Int>, String> {
        val candidates = listOf(
            File("src/main/assets/quran/quran_uthmani.json"),
            File("app/src/main/assets/quran/quran_uthmani.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate quran_uthmani.json for integrity check")
        val json = JSONObject(file.readText(Charsets.UTF_8))
        val ayahs = json.getJSONArray("ayahs")
        val map = HashMap<Pair<Int, Int>, String>(6236)
        for (i in 0 until ayahs.length()) {
            val obj = ayahs.getJSONObject(i)
            map[obj.getInt("surah") to obj.getInt("ayah")] = obj.getString("text")
        }
        return map
    }

    @Test
    fun arabicAlphabet_hasAll28UniqueLettersWithValidFormsAndQuranRefs() {
        val letters = ArabicLettersData.allLetters
        assertEquals("Must have exactly 28 Arabic letters", 28, letters.size)
        assertEquals("Letter order must be 1..28", (1..28).toList(), letters.map { it.order })
        assertEquals("Letter codes must be unique", 28, letters.map { it.code }.toSet().size)
        assertEquals("Arabic glyphs must be unique", 28, letters.map { it.letter }.toSet().size)

        letters.forEach { info ->
            assertTrue("Isolated form non-empty for ${info.code}", info.isolatedForm.isNotBlank())
            assertTrue("Initial form non-empty for ${info.code}", info.initialForm.isNotBlank())
            assertTrue("Middle form non-empty for ${info.code}", info.middleForm.isNotBlank())
            assertTrue("Final form non-empty for ${info.code}", info.finalForm.isNotBlank())
            assertTrue("Bengali name non-empty for ${info.code}", info.nameBn.isNotBlank())
            assertTrue("English name non-empty for ${info.code}", info.nameEn.isNotBlank())
            assertTrue("Makharij detail non-empty for ${info.code}", info.makhrajDetailBn.isNotBlank())
            assertTrue("Sifaat tags non-empty for ${info.code}", info.sifaatTags.isNotEmpty())
            assertValidQuranRef(info.exampleRef.surahNumber, info.exampleRef.ayahNumber, "Letter ${info.code}")
            assertHonestReviewMetadata(info.review, "Letter ${info.code}")
        }
    }

    @Test
    fun nonConnectingLetters_matchExactClassicalSetOfSix() {
        val nonConnecting = ArabicLettersData.allLetters.filter { !it.connectsForward }.map { it.letter }.toSet()
        assertEquals(setOf("ا", "د", "ذ", "ر", "ز", "و"), nonConnecting)
    }

    @Test
    fun confusedPairs_has8UniquePairs() {
        val pairs = ArabicLettersData.confusedPairs
        assertEquals(8, pairs.size)
        assertEquals(8, pairs.map { it.id }.toSet().size)
        pairs.forEach { pair ->
            assertTrue(pair.keyDifferenceBn.isNotBlank())
            assertTrue(pair.keyDifferenceEn.isNotBlank())
            assertHonestReviewMetadata(pair.review, "Pair ${pair.id}")
        }
    }

    @Test
    fun curriculum_has9Levels5Makharij18Sifaat15Lessons16QuizzesAnd5Conventions() {
        val levels = AcademyCurriculumData.levels
        assertEquals(9, levels.size)
        assertEquals((1..9).toList(), levels.map { it.number })

        val makharij = AcademyCurriculumData.makharijAreas
        assertEquals(5, makharij.size)
        assertEquals(setOf("jawf", "halq", "lisan", "shafatan", "khayshum"), makharij.map { it.id }.toSet())
        makharij.forEach { assertHonestReviewMetadata(it.review, "Makharij ${it.id}") }

        val sifaat = AcademyCurriculumData.sifaatItems
        assertEquals(18, sifaat.size)
        assertEquals(10, sifaat.count { it.hasOpposite })
        assertEquals(8, sifaat.count { !it.hasOpposite })
        sifaat.forEach { item ->
            assertValidQuranRef(item.exampleRef.surahNumber, item.exampleRef.ayahNumber, "Sifah ${item.id}")
            assertHonestReviewMetadata(item.review, "Sifah ${item.id}")
        }

        assertEquals(15, AcademyCurriculumData.lessons.size)
        assertEquals(16, AcademyCurriculumData.quizQuestions.size)
        assertEquals(5, AcademyCurriculumData.conventionNotes.size)
        assertEquals(7, AcademyCurriculumData.tajweedColorLegend.size)
    }

    @Test
    fun everyNonInstructionalArabicExample_isVerbatimSubstringOfTanzilUthmaniDataset() {
        val ayahs = loadUthmaniAyahMap()
        assertEquals(6236, ayahs.size)

        val allRefs = mutableListOf<Triple<String, Pair<Int, Int>, String>>()
        ArabicLettersData.allLetters.forEach {
            if (!it.exampleRef.isInstructionalOnly) {
                allRefs.add(Triple("letter:${it.code}", it.exampleRef.surahNumber to it.exampleRef.ayahNumber, it.exampleRef.arabicSnippet))
            }
        }
        AcademyCurriculumData.sifaatItems.forEach {
            if (!it.exampleRef.isInstructionalOnly) {
                allRefs.add(Triple("sifah:${it.id}", it.exampleRef.surahNumber to it.exampleRef.ayahNumber, it.exampleRef.arabicSnippet))
            }
        }
        AcademyCurriculumData.lessons.forEach { lesson ->
            lesson.examples.forEach { ex ->
                if (!ex.isInstructionalOnly) {
                    allRefs.add(Triple("lesson:${lesson.id}", ex.surahNumber to ex.ayahNumber, ex.arabicSnippet))
                }
            }
        }

        assertTrue("Expected at least 70 verified Quran references", allRefs.size >= 70)
        val failures = mutableListOf<String>()
        allRefs.forEach { (origin, key, snippet) ->
            val realText = ayahs[key]
            if (realText == null || !realText.contains(snippet)) {
                failures.add("$origin @ ${key.first}:${key.second} snippet='$snippet' not found verbatim in Tanzil text")
            }
        }
        assertTrue("Verbatim Uthmani mismatches found:\n${failures.joinToString("\n")}", failures.isEmpty())
    }

    @Test
    fun lessonsAndQuizzes_haveValidCrossReferencesAndBounds() {
        val lessons = AcademyCurriculumData.lessons
        val lessonIds = lessons.map { it.id }.toSet()
        assertEquals("Lesson IDs must be unique", lessons.size, lessonIds.size)

        lessons.forEach { lesson ->
            assertTrue("Objectives non-empty for ${lesson.id}", lesson.objectivesBn.isNotEmpty())
            assertTrue("Steps non-empty for ${lesson.id}", lesson.stepsBn.isNotEmpty())
            assertHonestReviewMetadata(lesson.review, "Lesson ${lesson.id}")
            if (lesson.nextLessonId != null) {
                assertTrue(
                    "nextLessonId '${lesson.nextLessonId}' must exist for ${lesson.id}",
                    lesson.nextLessonId in lessonIds
                )
            }
            lesson.examples.forEach { ex ->
                if (!ex.isInstructionalOnly) {
                    assertValidQuranRef(ex.surahNumber, ex.ayahNumber, "Lesson ${lesson.id}")
                }
            }
        }

        val questions = AcademyCurriculumData.quizQuestions
        assertEquals("Quiz IDs must be unique", questions.size, questions.map { it.id }.toSet().size)
        questions.forEach { q ->
            assertTrue("At least 2 options for ${q.id}", q.options.size >= 2)
            assertTrue("correctIndex in bounds for ${q.id}", q.correctIndex in q.options.indices)
            assertTrue("Bengali explanation non-empty for ${q.id}", q.explanationBn.isNotBlank())
        }
    }

    @Test
    fun tajweedAnnotationValidator_enforcesLicensesOffsetsAndHonestAvailability() {
        assertFalse(TajweedAnnotationValidator.currentOverlayStatus.isAvailable)
        assertEquals(0, TajweedAnnotationValidator.currentOverlayStatus.coveredCount)
        assertFalse(TajweedAnnotationValidator.currentTeacherAudioStatus.isAvailable)
        assertEquals(0, TajweedAnnotationValidator.currentTeacherAudioStatus.coveredCount)

        val validManifest = TajweedDatasetManifest(
            datasetId = "sample_test",
            riwayah = "Hafs 'an 'Asim",
            source = "Licensed Test Source",
            license = "CC BY 4.0",
            version = "1.0",
            sha256 = "0".repeat(64),
            coveredAyahCount = 6236
        )
        assertTrue(TajweedAnnotationValidator.validateManifest(validManifest).isValid)

        val badManifest = validManifest.copy(license = "", sha256 = "bad", riwayah = "Unknown")
        assertFalse(TajweedAnnotationValidator.validateManifest(badManifest).isValid)

        val sampleAyah = "بِسْمِ ٱللَّهِ"
        val validRecord = AyahTajweedRecord(1, 1, listOf(TajweedAnnotationSpan(0, 6, "ghunnah")))
        assertTrue(TajweedAnnotationValidator.validateAyahSpans(sampleAyah, validRecord).isValid)

        val badSpan = AyahTajweedRecord(
            1, 1,
            listOf(
                TajweedAnnotationSpan(0, 6, "ghunnah"),
                TajweedAnnotationSpan(4, 99, "invalid_rule")
            )
        )
        val result = TajweedAnnotationValidator.validateAyahSpans(sampleAyah, badSpan)
        assertFalse(result.isValid)
        assertTrue(result.errors.size >= 3)
    }

    @Test
    fun officialBrandingConstants_remainExact() {
        assertEquals("AL-QURAN DIGITAL", AppBranding.OFFICIAL_APP_NAME)
        assertEquals("IQRAFUL", AppBranding.BRAND_NAME)
        assertEquals("Powered by IQRAFUL", AppBranding.POWERED_BY_TEXT)
        assertEquals("MD Arif Bin Younus", AppBranding.DEVELOPER_NAME)
    }

    private fun assertHonestReviewMetadata(meta: LessonReviewMetadata, context: String) {
        assertTrue("$context riwayah must mention Hafs", meta.riwayah.contains("Hafs", ignoreCase = true))
        if (meta.reviewStatus != TeacherReviewStatus.PENDING) {
            assertTrue("$context marked reviewed/approved without reviewerName", !meta.reviewerName.isNullOrBlank())
            assertTrue("$context marked reviewed/approved without reviewedDate", !meta.reviewedDate.isNullOrBlank())
        }
        if (meta.audioStatus == AudioVerificationStatus.VERIFIED_AVAILABLE) {
            assertTrue("$context audio missing source", !meta.audioSource.isNullOrBlank())
            assertTrue("$context audio missing teacher", !meta.audioTeacher.isNullOrBlank())
            assertTrue("$context audio missing license", !meta.audioLicense.isNullOrBlank())
        }
    }

    private fun assertValidQuranRef(surah: Int, ayah: Int, context: String) {
        val maxAyah = surahAyahCounts[surah]
        assertTrue("$context references invalid Surah $surah", maxAyah != null)
        assertTrue("$context references invalid Ayah $surah:$ayah (max $maxAyah)", ayah in 1..(maxAyah ?: 0))
    }
}
