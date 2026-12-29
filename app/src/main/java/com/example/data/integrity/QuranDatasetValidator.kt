package com.example.data.integrity

import com.example.data.local.entity.AyahEntity
import com.example.data.local.entity.JuzEntity
import com.example.data.local.entity.PageEntity
import com.example.data.local.entity.TranslationEntity
import com.example.data.local.seed.SurahCatalog
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

sealed interface ValidationResult<out T> {
    data class Valid<T>(
        val items: T,
        val source: String,
        val editionId: String,
        val languageCode: String,
        val translator: String,
        val license: String,
        val version: String,
        val downloadDate: String,
        val sha256: String
    ) : ValidationResult<T>

    data class Invalid(val reason: String) : ValidationResult<Nothing>
}

data class IntegrityAuditReport(
    val surahCount: Int,
    val ayahCount: Int,
    val juzCount: Int,
    val pageCount: Int,
    val sajdahCount: Int,
    val bengaliCount: Int,
    val englishCount: Int,
    val isComplete: Boolean,
    val checkedAtMillis: Long = System.currentTimeMillis()
)

object QuranTextFormatter {
    private const val BISMILLAH_STANDARD = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ "
    private const val BISMILLAH_SHADDAH = "بِّسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ "
    private const val BISMILLAH_PLAIN = "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ "

    /**
     * Strips the repeated Bismillah prefix ONLY for visual display beneath the Surah header
     * ornament on Ayah 1 of Surahs 2–8 and 10–114. Stored Room text remains 100% verbatim.
     */
    fun formatAyahForDisplay(
        surahNumber: Int,
        ayahNumber: Int,
        rawArabicText: String,
        stripHeaderBismillah: Boolean = true
    ): String {
        if (!stripHeaderBismillah || ayahNumber != 1 || surahNumber == 1 || surahNumber == 9) {
            return rawArabicText
        }
        return when {
            rawArabicText.startsWith(BISMILLAH_STANDARD) -> rawArabicText.removePrefix(BISMILLAH_STANDARD).trimStart()
            rawArabicText.startsWith(BISMILLAH_SHADDAH) -> rawArabicText.removePrefix(BISMILLAH_SHADDAH).trimStart()
            rawArabicText.startsWith(BISMILLAH_PLAIN) -> rawArabicText.removePrefix(BISMILLAH_PLAIN).trimStart()
            else -> rawArabicText
        }
    }

    fun hasBismillahPrefix(text: String): Boolean {
        return text.startsWith(BISMILLAH_STANDARD) ||
            text.startsWith(BISMILLAH_SHADDAH) ||
            text.startsWith(BISMILLAH_PLAIN)
    }
}

object QuranDatasetValidator {

    const val EXPECTED_SURAH_COUNT = 114
    const val EXPECTED_AYAH_COUNT = 6236
    const val EXPECTED_JUZ_COUNT = 30
    const val EXPECTED_PAGE_COUNT = 604

    fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val sb = StringBuilder(digest.size * 2)
        for (b in digest) {
            sb.append(String.format("%02x", b))
        }
        return sb.toString()
    }

    fun validateQuranTextJson(
        rawBytes: ByteArray,
        expectedSha256: String? = null,
        requireFullDataset: Boolean = true
    ): ValidationResult<List<AyahEntity>> {
        val actualSha = sha256Hex(rawBytes)
        if (!expectedSha256.isNullOrBlank() && !actualSha.equals(expectedSha256, ignoreCase = true)) {
            return ValidationResult.Invalid("SHA-256 checksum mismatch. Expected $expectedSha256, got $actualSha.")
        }

        return try {
            val json = JSONObject(rawBytes.toString(Charsets.UTF_8))
            val type = json.optString("type", "").lowercase()
            if (type != "quran_text") {
                return ValidationResult.Invalid("Expected dataset type 'quran_text', found '$type'.")
            }

            val source = json.optString("source", "Verified Quran Dataset").ifBlank { "Verified Quran Dataset" }
            val editionId = json.optString("editionId", "quran-uthmani")
            val version = json.optString("version", "1.0")
            val license = json.optString("license", "")
            val downloadDate = json.optString("downloadDate", "")

            val array: JSONArray = json.optJSONArray("ayahs")
                ?: return ValidationResult.Invalid("Missing 'ayahs' array in Quran text JSON.")

            if (requireFullDataset && array.length() != EXPECTED_AYAH_COUNT) {
                return ValidationResult.Invalid(
                    "Incomplete Quran dataset: expected exactly $EXPECTED_AYAH_COUNT ayahs, found ${array.length()}."
                )
            }
            if (array.length() == 0) {
                return ValidationResult.Invalid("Dataset contains zero verses.")
            }

            val surahMap = SurahCatalog.allSurahs.associateBy { it.number }
            val seenIds = HashSet<String>(array.length())
            val perSurahLastAyah = HashMap<Int, Int>(114)
            val perSurahCounts = HashMap<Int, Int>(114)
            val juzSet = HashSet<Int>(32)
            val pageSet = HashSet<Int>(610)
            val entities = ArrayList<AyahEntity>(array.length())

            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val surah = obj.optInt("surah", -1)
                val ayah = obj.optInt("ayah", -1)
                val text = obj.optString("text", "")

                val meta = surahMap[surah]
                    ?: return ValidationResult.Invalid("Invalid surah number $surah at index $i.")
                if (ayah !in 1..meta.ayahCount) {
                    return ValidationResult.Invalid(
                        "Invalid verse reference $surah:$ayah (expected 1..${meta.ayahCount})."
                    )
                }
                if (text.isBlank()) {
                    return ValidationResult.Invalid("Empty Arabic text detected at $surah:$ayah.")
                }

                val key = "$surah:$ayah"
                if (!seenIds.add(key)) {
                    return ValidationResult.Invalid("Duplicate verse detected: $key.")
                }

                val prevAyah = perSurahLastAyah[surah] ?: 0
                if (ayah <= prevAyah) {
                    return ValidationResult.Invalid("Verse ordering violation at $surah:$ayah (after $prevAyah).")
                }
                perSurahLastAyah[surah] = ayah
                perSurahCounts[surah] = (perSurahCounts[surah] ?: 0) + 1

                val juz = obj.optInt("juz", meta.startJuz)
                val page = obj.optInt("page", meta.startPage)
                val hizbQuarter = obj.optInt("hizbQuarter", 1)
                val sajdah = obj.optBoolean("sajdah", false)

                if (juz !in 1..EXPECTED_JUZ_COUNT) {
                    return ValidationResult.Invalid("Invalid Juz number $juz at $surah:$ayah.")
                }
                if (page !in 1..EXPECTED_PAGE_COUNT) {
                    return ValidationResult.Invalid("Invalid page number $page at $surah:$ayah.")
                }
                juzSet.add(juz)
                pageSet.add(page)

                if (surah == 9 && ayah == 1 && QuranTextFormatter.hasBismillahPrefix(text)) {
                    return ValidationResult.Invalid("Surah At-Tawbah (9:1) must not begin with Bismillah.")
                }

                entities.add(
                    AyahEntity(
                        id = key,
                        surahNumber = surah,
                        ayahNumber = ayah,
                        juzNumber = juz,
                        pageNumber = page,
                        hizbQuarter = hizbQuarter,
                        arabicText = text,
                        sajdah = sajdah,
                        datasetSource = source
                    )
                )
            }

            if (requireFullDataset) {
                if (perSurahCounts.size != EXPECTED_SURAH_COUNT) {
                    return ValidationResult.Invalid(
                        "Expected all $EXPECTED_SURAH_COUNT Surahs, found ${perSurahCounts.size}."
                    )
                }
                for (surahMeta in SurahCatalog.allSurahs) {
                    val count = perSurahCounts[surahMeta.number] ?: 0
                    if (count != surahMeta.ayahCount) {
                        return ValidationResult.Invalid(
                            "Surah ${surahMeta.number} (${surahMeta.transliteration}) ayah count mismatch: expected ${surahMeta.ayahCount}, found $count."
                        )
                    }
                }
                if (juzSet.size != EXPECTED_JUZ_COUNT) {
                    return ValidationResult.Invalid("Expected all $EXPECTED_JUZ_COUNT Juz, found ${juzSet.size}.")
                }
                if (pageSet.size != EXPECTED_PAGE_COUNT) {
                    return ValidationResult.Invalid("Expected all $EXPECTED_PAGE_COUNT Mushaf pages, found ${pageSet.size}.")
                }
            }

            ValidationResult.Valid(
                items = entities,
                source = source,
                editionId = editionId,
                languageCode = "ar",
                translator = "Tanzil Uthmani",
                license = license,
                version = version,
                downloadDate = downloadDate,
                sha256 = actualSha
            )
        } catch (e: Exception) {
            ValidationResult.Invalid("JSON parsing error: ${e.localizedMessage ?: "Invalid format"}")
        }
    }

    fun validateTranslationJson(
        rawBytes: ByteArray,
        expectedSha256: String? = null,
        requireFullDataset: Boolean = true
    ): ValidationResult<List<TranslationEntity>> {
        val actualSha = sha256Hex(rawBytes)
        if (!expectedSha256.isNullOrBlank() && !actualSha.equals(expectedSha256, ignoreCase = true)) {
            return ValidationResult.Invalid("SHA-256 checksum mismatch. Expected $expectedSha256, got $actualSha.")
        }

        return try {
            val json = JSONObject(rawBytes.toString(Charsets.UTF_8))
            val type = json.optString("type", "").lowercase()
            if (type != "translation") {
                return ValidationResult.Invalid("Expected dataset type 'translation', found '$type'.")
            }

            val languageCode = json.optString("languageCode", "").lowercase().trim()
            if (languageCode.isBlank()) {
                return ValidationResult.Invalid("Missing 'languageCode' in translation JSON.")
            }

            val translator = json.optString("translator", "Verified Translator").ifBlank { "Verified Translator" }
            val source = json.optString("source", "User-imported translation").ifBlank { "User-imported translation" }
            val editionId = json.optString("editionId", languageCode)
            val version = json.optString("version", "1.0")
            val license = json.optString("license", "")
            val downloadDate = json.optString("downloadDate", "")

            val array: JSONArray = json.optJSONArray("ayahs")
                ?: return ValidationResult.Invalid("Missing 'ayahs' array in translation JSON.")

            if (requireFullDataset && array.length() != EXPECTED_AYAH_COUNT) {
                return ValidationResult.Invalid(
                    "Incomplete '$languageCode' translation: expected $EXPECTED_AYAH_COUNT ayahs, found ${array.length()}."
                )
            }
            if (array.length() == 0) {
                return ValidationResult.Invalid("Translation dataset contains zero entries.")
            }

            val surahMap = SurahCatalog.allSurahs.associateBy { it.number }
            val seenIds = HashSet<String>(array.length())
            val perSurahCounts = HashMap<Int, Int>(114)
            val entities = ArrayList<TranslationEntity>(array.length())

            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val surah = obj.optInt("surah", -1)
                val ayah = obj.optInt("ayah", -1)
                val text = obj.optString("text", "")

                val meta = surahMap[surah]
                    ?: return ValidationResult.Invalid("Invalid surah number $surah at index $i.")
                if (ayah !in 1..meta.ayahCount) {
                    return ValidationResult.Invalid(
                        "Invalid verse reference $surah:$ayah in '$languageCode' translation."
                    )
                }
                if (text.isBlank()) {
                    return ValidationResult.Invalid("Empty translation text at $surah:$ayah ($languageCode).")
                }

                val key = "$surah:$ayah"
                if (!seenIds.add(key)) {
                    return ValidationResult.Invalid("Duplicate translation entry at $key ($languageCode).")
                }
                perSurahCounts[surah] = (perSurahCounts[surah] ?: 0) + 1

                entities.add(
                    TranslationEntity(
                        ayahId = key,
                        surahNumber = surah,
                        ayahNumber = ayah,
                        languageCode = languageCode,
                        translatedText = text,
                        translatorName = translator,
                        sourceAttribution = source
                    )
                )
            }

            if (requireFullDataset) {
                for (surahMeta in SurahCatalog.allSurahs) {
                    val count = perSurahCounts[surahMeta.number] ?: 0
                    if (count != surahMeta.ayahCount) {
                        return ValidationResult.Invalid(
                            "Translation ($languageCode) Surah ${surahMeta.number} count mismatch: expected ${surahMeta.ayahCount}, found $count."
                        )
                    }
                }
            }

            ValidationResult.Valid(
                items = entities,
                source = source,
                editionId = editionId,
                languageCode = languageCode,
                translator = translator,
                license = license,
                version = version,
                downloadDate = downloadDate,
                sha256 = actualSha
            )
        } catch (e: Exception) {
            ValidationResult.Invalid("Translation JSON error: ${e.localizedMessage ?: "Invalid format"}")
        }
    }

    fun validateStructureJson(
        rawBytes: ByteArray,
        expectedSha256: String? = null
    ): Pair<List<JuzEntity>, List<PageEntity>>? {
        val actualSha = sha256Hex(rawBytes)
        if (!expectedSha256.isNullOrBlank() && !actualSha.equals(expectedSha256, ignoreCase = true)) {
            return null
        }
        return try {
            val json = JSONObject(rawBytes.toString(Charsets.UTF_8))
            val pagesArray = json.getJSONArray("pages")
            val juzArray = json.getJSONArray("juzBoundaries")
            if (pagesArray.length() != EXPECTED_PAGE_COUNT || juzArray.length() != EXPECTED_JUZ_COUNT) {
                return null
            }

            val juzNameMap = com.example.data.local.seed.JuzAndPageCatalog.allJuz.associateBy { it.number }
            val juzEntities = ArrayList<JuzEntity>(30)
            for (i in 0 until juzArray.length()) {
                val obj = juzArray.getJSONObject(i)
                val num = obj.getInt("juz")
                val names = juzNameMap[num]
                juzEntities.add(
                    JuzEntity(
                        number = num,
                        arabicName = names?.arabicName ?: "الجزء $num",
                        englishName = names?.englishName ?: "Juz $num",
                        startSurah = obj.getInt("startSurah"),
                        startAyah = obj.getInt("startAyah"),
                        endSurah = obj.getInt("endSurah"),
                        endAyah = obj.getInt("endAyah"),
                        startPage = obj.getInt("startPage")
                    )
                )
            }

            val pageEntities = ArrayList<PageEntity>(604)
            for (i in 0 until pagesArray.length()) {
                val obj = pagesArray.getJSONObject(i)
                pageEntities.add(
                    PageEntity(
                        pageNumber = obj.getInt("page"),
                        juzNumber = obj.getInt("juz"),
                        startSurah = obj.getInt("surah"),
                        startAyah = obj.getInt("ayah")
                    )
                )
            }
            juzEntities to pageEntities
        } catch (_: Exception) {
            null
        }
    }
}
