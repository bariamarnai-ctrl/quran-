package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.integrity.IntegrityAuditReport
import com.example.data.integrity.QuranDatasetValidator
import com.example.data.integrity.ValidationResult
import com.example.data.local.dao.MediaAndContentDao
import com.example.data.local.dao.QuranDao
import com.example.data.local.dao.TranslationDao
import com.example.data.local.dao.UserDataDao
import com.example.data.local.db.AlQuranDatabase
import com.example.data.local.entity.AyahEntity
import com.example.data.local.entity.BookmarkEntity
import com.example.data.local.entity.DownloadEntity
import com.example.data.local.entity.DuaEntity
import com.example.data.local.entity.JuzEntity
import com.example.data.local.entity.PageEntity
import com.example.data.local.entity.QariEntity
import com.example.data.local.entity.ReadingProgressEntity
import com.example.data.local.entity.SearchHistoryEntity
import com.example.data.local.entity.SurahEntity
import com.example.data.local.entity.TafsirEntity
import com.example.data.local.entity.TasbihCounterEntity
import com.example.data.local.entity.TranslationEntity
import com.example.data.local.entity.TranslationLanguageEntity
import com.example.data.local.seed.JuzAndPageCatalog
import com.example.data.local.seed.ReferenceSeedData
import com.example.data.local.seed.SurahCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class SearchResultGroup(
    val surahNumber: Int,
    val surahName: String,
    val surahArabicName: String,
    val matches: List<SearchMatchItem>
)

data class SearchMatchItem(
    val surahNumber: Int,
    val ayahNumber: Int,
    val matchType: String, // "Surah", "Arabic", "Translation"
    val snippet: String,
    val languageCode: String? = null
)

sealed interface ImportResult {
    data class Success(val message: String, val importedCount: Int) : ImportResult
    data class Error(val reason: String) : ImportResult
}

class AlQuranRepository(
    private val database: AlQuranDatabase,
    private val quranDao: QuranDao,
    private val translationDao: TranslationDao,
    private val userDataDao: UserDataDao,
    private val mediaDao: MediaAndContentDao,
    val bundledLoader: BundledQuranLoader
) {
    val allSurahs: Flow<List<SurahEntity>> = quranDao.observeAllSurahs()
    val allJuz: Flow<List<JuzEntity>> = quranDao.observeAllJuz()
    val allPages: Flow<List<PageEntity>> = quranDao.observeAllPages()
    val totalAyahsInstalled: Flow<Int> = quranDao.observeTotalAyahsInstalled()

    val allLanguages: Flow<List<TranslationLanguageEntity>> = translationDao.observeAllLanguages()
    val bookmarks: Flow<List<BookmarkEntity>> = userDataDao.observeBookmarks()
    val readingProgress: Flow<ReadingProgressEntity?> = userDataDao.observeReadingProgress()
    val searchHistory: Flow<List<SearchHistoryEntity>> = userDataDao.observeSearchHistory()

    val qaris: Flow<List<QariEntity>> = mediaDao.observeQaris()
    val allDuas: Flow<List<DuaEntity>> = mediaDao.observeAllDuas()
    val bookmarkedDuas: Flow<List<DuaEntity>> = mediaDao.observeBookmarkedDuas()
    val downloads: Flow<List<DownloadEntity>> = mediaDao.observeDownloads()
    val tasbihCounters: Flow<List<TasbihCounterEntity>> = mediaDao.observeTasbihCounters()

    fun observeAyahsBySurah(surahNumber: Int): Flow<List<AyahEntity>> =
        quranDao.observeAyahsBySurah(surahNumber)

    fun observeAyahsByJuz(juzNumber: Int): Flow<List<AyahEntity>> =
        quranDao.observeAyahsByJuz(juzNumber)

    fun observeAyahsByPage(pageNumber: Int): Flow<List<AyahEntity>> =
        quranDao.observeAyahsByPage(pageNumber)

    fun observeTranslationsForSurah(surahNumber: Int, languageCode: String): Flow<List<TranslationEntity>> =
        translationDao.observeTranslationsForSurah(surahNumber, languageCode)

    fun observeTranslationsForJuz(juzNumber: Int, languageCode: String): Flow<List<TranslationEntity>> =
        translationDao.observeTranslationsForJuz(juzNumber, languageCode)

    fun observeTranslationsForPage(pageNumber: Int, languageCode: String): Flow<List<TranslationEntity>> =
        translationDao.observeTranslationsForPage(pageNumber, languageCode)

    fun observeTafsirForAyah(surahNumber: Int, ayahNumber: Int): Flow<List<TafsirEntity>> =
        mediaDao.observeTafsirForAyah(surahNumber, ayahNumber)

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (quranDao.getSurahCount() < 114) {
            quranDao.insertSurahs(SurahCatalog.allSurahs)
            quranDao.insertJuzList(JuzAndPageCatalog.allJuz)
            quranDao.insertPages(JuzAndPageCatalog.allPages)
        }
        // Seed language catalog without overwriting installed statuses
        val existingLangs = translationDao.observeAllLanguages().firstOrNull().orEmpty().associateBy { it.code }
        val toInsertLangs = ReferenceSeedData.languageCatalog.filter { it.code !in existingLangs }
        if (toInsertLangs.isNotEmpty()) {
            translationDao.insertLanguages(toInsertLangs)
        }
        mediaDao.insertQaris(ReferenceSeedData.qariCatalog)
        mediaDao.insertDuas(ReferenceSeedData.initialDuas)
        if (mediaDao.getTasbihCount() == 0) {
            mediaDao.insertTasbihCounters(ReferenceSeedData.tasbihPresets)
        }
        val existingDownloads = mediaDao.observeDownloads().firstOrNull().orEmpty().associateBy { it.id }
        ReferenceSeedData.initialDownloads.forEach { dl ->
            if (dl.id !in existingDownloads) {
                mediaDao.upsertDownload(dl)
            }
        }
        // Load & SHA-256 verify complete bundled 6,236-ayah Uthmani + Bengali + English datasets
        bundledLoader.ensureBundledDatasetsLoaded()
    }

    suspend fun runIntegrityAudit(): IntegrityAuditReport = withContext(Dispatchers.IO) {
        val surahs = quranDao.getSurahCount()
        val ayahs = quranDao.getAyahCount()
        val juz = quranDao.getDistinctJuzCount()
        val pages = quranDao.getDistinctPageCount()
        val sajdah = quranDao.getSajdahCount()
        val bn = translationDao.countForLanguage("bn")
        val en = translationDao.countForLanguage("en")
        IntegrityAuditReport(
            surahCount = surahs,
            ayahCount = ayahs,
            juzCount = juz,
            pageCount = pages,
            sajdahCount = sajdah,
            bengaliCount = bn,
            englishCount = en,
            isComplete = surahs == QuranDatasetValidator.EXPECTED_SURAH_COUNT &&
                ayahs == QuranDatasetValidator.EXPECTED_AYAH_COUNT &&
                juz == QuranDatasetValidator.EXPECTED_JUZ_COUNT &&
                pages == QuranDatasetValidator.EXPECTED_PAGE_COUNT &&
                bn == QuranDatasetValidator.EXPECTED_AYAH_COUNT &&
                en == QuranDatasetValidator.EXPECTED_AYAH_COUNT
        )
    }

    suspend fun toggleBookmark(
        surahNumber: Int,
        ayahNumber: Int,
        surahName: String,
        arabicSnippet: String
    ): Boolean = withContext(Dispatchers.IO) {
        val ayahId = "$surahNumber:$ayahNumber"
        val existing = userDataDao.getBookmark(ayahId)
        if (existing != null) {
            userDataDao.deleteBookmark(ayahId)
            false
        } else {
            userDataDao.upsertBookmark(
                BookmarkEntity(
                    ayahId = ayahId,
                    surahNumber = surahNumber,
                    ayahNumber = ayahNumber,
                    surahName = surahName,
                    arabicSnippet = arabicSnippet
                )
            )
            true
        }
    }

    suspend fun removeBookmark(ayahId: String) = withContext(Dispatchers.IO) {
        userDataDao.deleteBookmark(ayahId)
    }

    suspend fun updateLastRead(
        surahNumber: Int,
        ayahNumber: Int,
        juzNumber: Int,
        pageNumber: Int,
        incrementTodayCount: Boolean = false
    ) = withContext(Dispatchers.IO) {
        val current = ReadingProgressEntity()
        userDataDao.upsertReadingProgress(
            current.copy(
                id = 1,
                lastSurahNumber = surahNumber,
                lastAyahNumber = ayahNumber,
                lastJuzNumber = juzNumber,
                lastPageNumber = pageNumber,
                totalAyahsReadToday = if (incrementTodayCount) current.totalAyahsReadToday + 1 else current.totalAyahsReadToday,
                lastReadTimestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleDuaBookmark(id: String, bookmarked: Boolean) = withContext(Dispatchers.IO) {
        mediaDao.setDuaBookmarked(id, bookmarked)
    }

    suspend fun incrementTasbih(counter: TasbihCounterEntity) = withContext(Dispatchers.IO) {
        val nextCount = counter.count + 1
        mediaDao.updateTasbihCounter(
            counter.copy(
                count = nextCount,
                totalLifetime = counter.totalLifetime + 1L
            )
        )
    }

    suspend fun resetTasbih(counter: TasbihCounterEntity) = withContext(Dispatchers.IO) {
        mediaDao.updateTasbihCounter(counter.copy(count = 0))
    }

    suspend fun addCustomTasbih(
        arabicPhrase: String,
        transliteration: String,
        meaning: String,
        target: Int
    ) = withContext(Dispatchers.IO) {
        val id = "custom_${System.currentTimeMillis()}"
        mediaDao.upsertTasbihCounter(
            TasbihCounterEntity(
                id = id,
                arabicPhrase = arabicPhrase.ifBlank { transliteration },
                transliteration = transliteration.trim(),
                meaning = meaning.trim(),
                count = 0,
                target = target.coerceAtLeast(1),
                totalLifetime = 0L,
                isCustom = true,
                sortOrder = 99
            )
        )
    }

    suspend fun deleteCustomTasbih(id: String) = withContext(Dispatchers.IO) {
        mediaDao.deleteCustomTasbih(id)
    }

    suspend fun saveSearchQuery(query: String) = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) {
            userDataDao.insertSearchQuery(SearchHistoryEntity(trimmed, System.currentTimeMillis()))
        }
    }

    suspend fun deleteSearchQuery(query: String) = withContext(Dispatchers.IO) {
        userDataDao.deleteSearchQuery(query)
    }

    suspend fun clearSearchHistory() = withContext(Dispatchers.IO) {
        userDataDao.clearSearchHistory()
    }

    suspend fun searchOffline(rawQuery: String): List<SearchResultGroup> = withContext(Dispatchers.IO) {
        val query = rawQuery.trim()
        if (query.isBlank()) return@withContext emptyList()

        val surahMap = SurahCatalog.allSurahs.associateBy { it.number }
        val results = mutableListOf<SearchMatchItem>()

        // Support "surah:ayah" jump format like "2:255"
        val refMatch = Regex("^(\\d{1,3})\\s*:\\s*(\\d{1,3})$").matchEntire(query)
        if (refMatch != null) {
            val s = refMatch.groupValues[1].toIntOrNull()
            val a = refMatch.groupValues[2].toIntOrNull()
            val surah = s?.let { surahMap[it] }
            if (surah != null && a != null && a in 1..surah.ayahCount) {
                results.add(
                    SearchMatchItem(
                        surahNumber = surah.number,
                        ayahNumber = a,
                        matchType = "Verse Ref",
                        snippet = "Jump directly to ${surah.transliteration} $s:$a (${surah.englishName})"
                    )
                )
            }
        }

        // Surah name / number search
        quranDao.searchSurahs(query).forEach { surah ->
            results.add(
                SearchMatchItem(
                    surahNumber = surah.number,
                    ayahNumber = 1,
                    matchType = "Surah",
                    snippet = "${surah.englishName} · ${surah.revelationType} · ${surah.ayahCount} verses"
                )
            )
        }

        // Arabic text search
        quranDao.searchAyahsByArabic(query).forEach { ayah ->
            results.add(
                SearchMatchItem(
                    surahNumber = ayah.surahNumber,
                    ayahNumber = ayah.ayahNumber,
                    matchType = "Arabic",
                    snippet = ayah.arabicText,
                    languageCode = "ar"
                )
            )
        }

        // Translation search
        translationDao.searchTranslations(query).forEach { tr ->
            results.add(
                SearchMatchItem(
                    surahNumber = tr.surahNumber,
                    ayahNumber = tr.ayahNumber,
                    matchType = "Translation (${tr.languageCode.uppercase()})",
                    snippet = tr.translatedText,
                    languageCode = tr.languageCode
                )
            )
        }

        results.groupBy { it.surahNumber }.map { (surahNum, items) ->
            val surah = surahMap[surahNum]
            SearchResultGroup(
                surahNumber = surahNum,
                surahName = surah?.transliteration ?: "Surah $surahNum",
                surahArabicName = surah?.arabicName ?: "",
                matches = items.distinctBy { "${it.matchType}:${it.ayahNumber}" }
            )
        }.sortedBy { it.surahNumber }
    }

    /**
     * Strictly validates (114 Surahs, 6,236 Ayahs, 30 Juz, 604 Pages, no duplicates/blanks,
     * optional SHA-256) and atomically imports a Quran or Translation JSON dataset.
     * Never overwrites a valid dataset with an invalid or incomplete file.
     */
    suspend fun importDatasetJson(jsonString: String): ImportResult = withContext(Dispatchers.IO) {
        try {
            val rawBytes = jsonString.toByteArray(Charsets.UTF_8)
            val root = JSONObject(jsonString)
            val type = root.optString("type", "").lowercase()
            val expectedSha = root.optString("sha256", "").takeIf { it.isNotBlank() }

            when (type) {
                "quran_text" -> {
                    when (val result = QuranDatasetValidator.validateQuranTextJson(
                        rawBytes = rawBytes,
                        expectedSha256 = expectedSha,
                        requireFullDataset = true
                    )) {
                        is ValidationResult.Invalid -> ImportResult.Error("Import rejected: ${result.reason}")
                        is ValidationResult.Valid -> {
                            database.withTransaction {
                                quranDao.insertAyahs(result.items)
                                translationDao.updateLanguageStatus(
                                    code = "ar",
                                    installed = true,
                                    translator = result.translator,
                                    source = result.source,
                                    version = result.version
                                )
                                mediaDao.upsertDownload(
                                    DownloadEntity(
                                        id = "quran:uthmani_full",
                                        contentType = "QURAN_TEXT",
                                        title = "Quran Text (${result.source})",
                                        status = "INSTALLED",
                                        progressPercent = 100,
                                        sizeBytes = rawBytes.size.toLong(),
                                        sourceInfo = "${result.source} · v${result.version} · SHA-256 ${result.sha256.take(12)}…"
                                    )
                                )
                            }
                            ImportResult.Success(
                                "Verified & installed all ${result.items.size} ayahs (SHA-256 ${result.sha256.take(8)}…).",
                                result.items.size
                            )
                        }
                    }
                }

                "translation" -> {
                    when (val result = QuranDatasetValidator.validateTranslationJson(
                        rawBytes = rawBytes,
                        expectedSha256 = expectedSha,
                        requireFullDataset = true
                    )) {
                        is ValidationResult.Invalid -> ImportResult.Error("Import rejected: ${result.reason}")
                        is ValidationResult.Valid -> {
                            database.withTransaction {
                                translationDao.deleteTranslationsForLanguage(result.languageCode)
                                translationDao.insertTranslations(result.items)
                                translationDao.updateLanguageStatus(
                                    code = result.languageCode,
                                    installed = true,
                                    translator = result.translator,
                                    source = result.source,
                                    version = result.version
                                )
                                mediaDao.upsertDownload(
                                    DownloadEntity(
                                        id = "translation:${result.languageCode}",
                                        contentType = "TRANSLATION",
                                        title = "${result.languageCode.uppercase()} Translation (${result.translator})",
                                        status = "INSTALLED",
                                        progressPercent = 100,
                                        sizeBytes = rawBytes.size.toLong(),
                                        sourceInfo = "${result.translator} · ${result.source} · v${result.version} · SHA-256 ${result.sha256.take(12)}…"
                                    )
                                )
                            }
                            ImportResult.Success(
                                "Verified & imported ${result.items.size} verses for ${result.languageCode.uppercase()} (${result.translator}).",
                                result.items.size
                            )
                        }
                    }
                }

                else -> ImportResult.Error("Unsupported dataset type '$type'. Use 'quran_text' or 'translation'.")
            }
        } catch (e: Exception) {
            ImportResult.Error("Import rolled back: ${e.localizedMessage ?: "Invalid JSON format"}")
        }
    }
}
