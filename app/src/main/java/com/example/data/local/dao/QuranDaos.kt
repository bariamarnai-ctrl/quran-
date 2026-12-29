package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.AcademyStatsEntity
import com.example.data.local.entity.AudioEntity
import com.example.data.local.entity.AyahEntity
import com.example.data.local.entity.BookmarkEntity
import com.example.data.local.entity.DownloadEntity
import com.example.data.local.entity.DuaEntity
import com.example.data.local.entity.JuzEntity
import com.example.data.local.entity.LessonProgressEntity
import com.example.data.local.entity.PageEntity
import com.example.data.local.entity.QariEntity
import com.example.data.local.entity.QuizAttemptEntity
import com.example.data.local.entity.ReadingProgressEntity
import com.example.data.local.entity.SearchHistoryEntity
import com.example.data.local.entity.SurahEntity
import com.example.data.local.entity.TafsirEntity
import com.example.data.local.entity.TasbihCounterEntity
import com.example.data.local.entity.TranslationEntity
import com.example.data.local.entity.TranslationLanguageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT * FROM surahs ORDER BY number ASC")
    fun observeAllSurahs(): Flow<List<SurahEntity>>

    @Query("SELECT * FROM surahs WHERE number = :surahNumber LIMIT 1")
    suspend fun getSurah(surahNumber: Int): SurahEntity?

    @Query("SELECT * FROM surahs WHERE transliteration LIKE '%' || :query || '%' OR englishName LIKE '%' || :query || '%' OR arabicName LIKE '%' || :query || '%' OR CAST(number AS TEXT) = :query ORDER BY number ASC")
    suspend fun searchSurahs(query: String): List<SurahEntity>

    @Query("SELECT COUNT(*) FROM surahs")
    suspend fun getSurahCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurahs(surahs: List<SurahEntity>)

    @Query("SELECT * FROM juz_list ORDER BY number ASC")
    fun observeAllJuz(): Flow<List<JuzEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJuzList(juzList: List<JuzEntity>)

    @Query("SELECT * FROM pages ORDER BY pageNumber ASC")
    fun observeAllPages(): Flow<List<PageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPages(pages: List<PageEntity>)

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    fun observeAyahsBySurah(surahNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE juzNumber = :juzNumber ORDER BY surahNumber ASC, ayahNumber ASC")
    fun observeAyahsByJuz(juzNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE pageNumber = :pageNumber ORDER BY surahNumber ASC, ayahNumber ASC")
    fun observeAyahsByPage(pageNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE arabicText LIKE '%' || :query || '%' ORDER BY surahNumber ASC, ayahNumber ASC LIMIT 100")
    suspend fun searchAyahsByArabic(query: String): List<AyahEntity>

    @Query("SELECT COUNT(*) FROM ayahs")
    fun observeTotalAyahsInstalled(): Flow<Int>

    @Query("SELECT COUNT(*) FROM ayahs")
    suspend fun getAyahCount(): Int

    @Query("SELECT COUNT(DISTINCT juzNumber) FROM ayahs")
    suspend fun getDistinctJuzCount(): Int

    @Query("SELECT COUNT(DISTINCT pageNumber) FROM ayahs")
    suspend fun getDistinctPageCount(): Int

    @Query("SELECT COUNT(*) FROM ayahs WHERE sajdah = 1")
    suspend fun getSajdahCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<AyahEntity>)
}

@Dao
interface TranslationDao {
    @Query("SELECT * FROM translation_languages ORDER BY isPrimary DESC, englishName ASC")
    fun observeAllLanguages(): Flow<List<TranslationLanguageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLanguages(languages: List<TranslationLanguageEntity>)

    @Query("UPDATE translation_languages SET isInstalled = :installed, translatorName = :translator, sourceAttribution = :source, datasetVersion = :version WHERE code = :code")
    suspend fun updateLanguageStatus(
        code: String,
        installed: Boolean,
        translator: String,
        source: String,
        version: String
    )

    @Query("SELECT * FROM translations WHERE surahNumber = :surahNumber AND languageCode = :languageCode ORDER BY ayahNumber ASC")
    fun observeTranslationsForSurah(surahNumber: Int, languageCode: String): Flow<List<TranslationEntity>>

    @Query("""
        SELECT t.* FROM translations t
        INNER JOIN ayahs a ON t.ayahId = a.id
        WHERE a.juzNumber = :juzNumber AND t.languageCode = :languageCode
        ORDER BY t.surahNumber ASC, t.ayahNumber ASC
    """)
    fun observeTranslationsForJuz(juzNumber: Int, languageCode: String): Flow<List<TranslationEntity>>

    @Query("""
        SELECT t.* FROM translations t
        INNER JOIN ayahs a ON t.ayahId = a.id
        WHERE a.pageNumber = :pageNumber AND t.languageCode = :languageCode
        ORDER BY t.surahNumber ASC, t.ayahNumber ASC
    """)
    fun observeTranslationsForPage(pageNumber: Int, languageCode: String): Flow<List<TranslationEntity>>

    @Query("SELECT * FROM translations WHERE languageCode = :languageCode AND ayahId IN (:ayahIds)")
    fun observeTranslationsForAyahIds(languageCode: String, ayahIds: List<String>): Flow<List<TranslationEntity>>

    @Query("DELETE FROM translations WHERE languageCode = :languageCode")
    suspend fun deleteTranslationsForLanguage(languageCode: String)

    @Query("SELECT * FROM translations WHERE translatedText LIKE '%' || :query || '%' ORDER BY surahNumber ASC, ayahNumber ASC LIMIT 100")
    suspend fun searchTranslations(query: String): List<TranslationEntity>

    @Query("SELECT COUNT(*) FROM translations WHERE languageCode = :languageCode")
    suspend fun countForLanguage(languageCode: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTranslations(translations: List<TranslationEntity>)
}

@Dao
interface UserDataDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE ayahId = :ayahId LIMIT 1")
    suspend fun getBookmark(ayahId: String): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE ayahId = :ayahId")
    suspend fun deleteBookmark(ayahId: String)

    @Query("SELECT * FROM reading_progress WHERE id = 1 LIMIT 1")
    fun observeReadingProgress(): Flow<ReadingProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingProgress(progress: ReadingProgressEntity)

    @Query("SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT 12")
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchQuery(item: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE query = :query")
    suspend fun deleteSearchQuery(query: String)

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()
}

@Dao
interface MediaAndContentDao {
    @Query("SELECT * FROM qaris ORDER BY name ASC")
    fun observeQaris(): Flow<List<QariEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQaris(qaris: List<QariEntity>)

    @Query("SELECT * FROM audio_files WHERE qariId = :qariId ORDER BY surahNumber ASC")
    fun observeAudioForQari(qariId: String): Flow<List<AudioEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudioFiles(files: List<AudioEntity>)

    @Query("DELETE FROM audio_files WHERE id = :id")
    suspend fun deleteAudioFile(id: String)

    @Query("SELECT * FROM duas ORDER BY categoryTitle ASC, title ASC")
    fun observeAllDuas(): Flow<List<DuaEntity>>

    @Query("SELECT * FROM duas WHERE isBookmarked = 1 ORDER BY title ASC")
    fun observeBookmarkedDuas(): Flow<List<DuaEntity>>

    @Query("UPDATE duas SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setDuaBookmarked(id: String, bookmarked: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDuas(duas: List<DuaEntity>)

    @Query("SELECT * FROM tafsir_entries WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber ORDER BY languageCode ASC")
    fun observeTafsirForAyah(surahNumber: Int, ayahNumber: Int): Flow<List<TafsirEntity>>

    @Query("SELECT * FROM tafsir_entries WHERE content LIKE '%' || :query || '%' OR title LIKE '%' || :query || '%' LIMIT 50")
    suspend fun searchTafsir(query: String): List<TafsirEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTafsirEntries(entries: List<TafsirEntity>)

    @Query("SELECT * FROM downloads ORDER BY contentType ASC, title ASC")
    fun observeDownloads(): Flow<List<DownloadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownload(download: DownloadEntity)

    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun deleteDownload(id: String)

    @Query("SELECT * FROM tasbih_counters ORDER BY sortOrder ASC, transliteration ASC")
    fun observeTasbihCounters(): Flow<List<TasbihCounterEntity>>

    @Query("SELECT COUNT(*) FROM tasbih_counters")
    suspend fun getTasbihCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasbihCounter(counter: TasbihCounterEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasbihCounters(counters: List<TasbihCounterEntity>)

    @Update
    suspend fun updateTasbihCounter(counter: TasbihCounterEntity)

    @Query("DELETE FROM tasbih_counters WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomTasbih(id: String)
}

@Dao
interface AcademyDao {
    @Query("SELECT * FROM academy_lesson_progress ORDER BY lastStudiedAt DESC")
    fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM academy_lesson_progress WHERE lessonId = :lessonId LIMIT 1")
    suspend fun getLessonProgress(lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Query("SELECT * FROM academy_quiz_attempts ORDER BY attemptedAt DESC LIMIT 50")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    @Query("SELECT * FROM academy_stats WHERE id = 1 LIMIT 1")
    fun observeStats(): Flow<AcademyStatsEntity?>

    @Query("SELECT * FROM academy_stats WHERE id = 1 LIMIT 1")
    suspend fun getStats(): AcademyStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStats(stats: AcademyStatsEntity)
}
