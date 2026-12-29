package com.example

import com.example.data.integrity.QuranDatasetValidator
import com.example.data.integrity.QuranTextFormatter
import com.example.data.integrity.ValidationResult
import com.example.data.local.seed.JuzAndPageCatalog
import com.example.data.local.seed.ReferenceSeedData
import com.example.data.local.seed.SurahCatalog
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class QuranDatasetIntegrityTest {

    private fun assetFile(name: String): File {
        val candidate = File("src/main/assets/quran/$name")
        return if (candidate.exists()) candidate else File("app/src/main/assets/quran/$name")
    }

    @Test
    fun surahCatalog_hasAll114SurahsAndExact6236Ayahs() {
        val surahs = SurahCatalog.allSurahs
        assertEquals(114, surahs.size)
        assertEquals((1..114).toList(), surahs.map { it.number })
        assertEquals(6236, surahs.sumOf { it.ayahCount })
        assertTrue(surahs.all { it.startJuz in 1..30 })
        assertTrue(surahs.all { it.startPage in 1..604 })
    }

    @Test
    fun juzAndPageCatalog_has30JuzAnd604Pages() {
        val juzList = JuzAndPageCatalog.allJuz
        assertEquals(30, juzList.size)
        assertEquals((1..30).toList(), juzList.map { it.number })

        val pages = JuzAndPageCatalog.allPages
        assertEquals(604, pages.size)
        assertEquals((1..604).toList(), pages.map { it.pageNumber })
    }

    @Test
    fun languageCatalog_has27LanguagesIncludingBengaliAndEnglish() {
        val languages = ReferenceSeedData.languageCatalog
        assertEquals(27, languages.size)
        val codes = languages.map { it.code }.toSet()
        assertEquals(27, codes.size)
        assertTrue(codes.containsAll(listOf("ar", "bn", "en", "ur", "hi", "fa", "tr", "id", "ms")))
    }

    @Test
    fun bundledDatasets_passSha256AndFullStructuralIntegrity() {
        val manifestBytes = assetFile("manifest.json").readBytes()
        val manifest = JSONObject(manifestBytes.toString(Charsets.UTF_8))
        val datasets = manifest.getJSONArray("datasets")
        val hashes = mutableMapOf<String, String>()
        for (i in 0 until datasets.length()) {
            val d = datasets.getJSONObject(i)
            hashes[d.getString("fileName")] = d.getString("sha256")
        }

        // Verify structure (30 Juz & 604 Mushaf pages)
        val structBytes = assetFile("quran_structure.json").readBytes()
        val structure = QuranDatasetValidator.validateStructureJson(structBytes, hashes["quran_structure.json"])
        assertNotNull("Structure JSON failed validation or SHA-256", structure)
        assertEquals(30, structure!!.first.size)
        assertEquals(604, structure.second.size)

        // Verify complete Uthmani Quran text (114 Surahs, 6,236 Ayahs, 30 Juz, 604 Pages)
        val arBytes = assetFile("quran_uthmani.json").readBytes()
        val arRes = QuranDatasetValidator.validateQuranTextJson(arBytes, hashes["quran_uthmani.json"], true)
        assertTrue("Uthmani failed: $arRes", arRes is ValidationResult.Valid)
        val arAyahs = (arRes as ValidationResult.Valid).items
        assertEquals(6236, arAyahs.size)
        assertEquals(15, arAyahs.count { it.sajdah })

        // Verify Bismillah rules (Surah 1:1 retains Bismillah, Surah 9:1 has NONE, Surah 95/97 strip cleanly)
        val fatihah1 = arAyahs.first { it.surahNumber == 1 && it.ayahNumber == 1 }
        assertTrue(QuranTextFormatter.formatAyahForDisplay(1, 1, fatihah1.arabicText).isNotBlank())
        assertEquals(fatihah1.arabicText, QuranTextFormatter.formatAyahForDisplay(1, 1, fatihah1.arabicText))

        val tawbah1 = arAyahs.first { it.surahNumber == 9 && it.ayahNumber == 1 }
        assertFalse(QuranTextFormatter.hasBismillahPrefix(tawbah1.arabicText))

        val tin1 = arAyahs.first { it.surahNumber == 95 && it.ayahNumber == 1 }
        assertFalse(QuranTextFormatter.hasBismillahPrefix(QuranTextFormatter.formatAyahForDisplay(95, 1, tin1.arabicText)))

        val qadr1 = arAyahs.first { it.surahNumber == 97 && it.ayahNumber == 1 }
        assertFalse(QuranTextFormatter.hasBismillahPrefix(QuranTextFormatter.formatAyahForDisplay(97, 1, qadr1.arabicText)))

        // Verify Bengali translation (Maulana Muhiuddin Khan) exact 1:1 alignment
        val bnBytes = assetFile("translation_bn.json").readBytes()
        val bnRes = QuranDatasetValidator.validateTranslationJson(bnBytes, hashes["translation_bn.json"], true)
        assertTrue("Bengali failed: $bnRes", bnRes is ValidationResult.Valid)
        val bnItems = (bnRes as ValidationResult.Valid).items
        assertEquals(6236, bnItems.size)
        assertEquals(arAyahs.map { it.id }, bnItems.map { it.ayahId })

        // Verify English translation (Saheeh International) exact 1:1 alignment
        val enBytes = assetFile("translation_en.json").readBytes()
        val enRes = QuranDatasetValidator.validateTranslationJson(enBytes, hashes["translation_en.json"], true)
        assertTrue("English failed: $enRes", enRes is ValidationResult.Valid)
        val enItems = (enRes as ValidationResult.Valid).items
        assertEquals(6236, enItems.size)
        assertEquals(arAyahs.map { it.id }, enItems.map { it.ayahId })
    }

    @Test
    fun validator_rejectsIncompleteDuplicateEmptyAndTamperedPayloads() {
        val incomplete = """{"type":"quran_text","ayahs":[{"surah":1,"ayah":1,"juz":1,"page":1,"text":"test"}]}""".toByteArray()
        assertTrue(QuranDatasetValidator.validateQuranTextJson(incomplete, requireFullDataset = true) is ValidationResult.Invalid)

        val duplicate = """{"type":"quran_text","ayahs":[{"surah":1,"ayah":1,"juz":1,"page":1,"text":"a"},{"surah":1,"ayah":1,"juz":1,"page":1,"text":"b"}]}""".toByteArray()
        assertTrue(QuranDatasetValidator.validateQuranTextJson(duplicate, requireFullDataset = false) is ValidationResult.Invalid)

        val emptyArabic = """{"type":"quran_text","ayahs":[{"surah":1,"ayah":1,"juz":1,"page":1,"text":"   "}]}""".toByteArray()
        assertTrue(QuranDatasetValidator.validateQuranTextJson(emptyArabic, requireFullDataset = false) is ValidationResult.Invalid)

        val badChecksum = """{"type":"quran_text","ayahs":[{"surah":1,"ayah":1,"juz":1,"page":1,"text":"a"}]}""".toByteArray()
        assertTrue(QuranDatasetValidator.validateQuranTextJson(badChecksum, expectedSha256 = "0000", requireFullDataset = false) is ValidationResult.Invalid)

        val tawbahWithBism = """{"type":"quran_text","ayahs":[{"surah":9,"ayah":1,"juz":10,"page":187,"text":"بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ test"}]}""".toByteArray()
        assertTrue(QuranDatasetValidator.validateQuranTextJson(tawbahWithBism, requireFullDataset = false) is ValidationResult.Invalid)
    }
}
