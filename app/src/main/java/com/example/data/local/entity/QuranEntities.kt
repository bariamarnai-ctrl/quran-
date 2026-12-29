package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val number: Int,
    val arabicName: String,
    val transliteration: String,
    val englishName: String,
    val revelationType: String, // "Meccan" or "Medinan"
    val ayahCount: Int,
    val startJuz: Int,
    val startPage: Int,
    val revelationOrder: Int = 0
)

@Entity(
    tableName = "ayahs",
    indices = [
        Index(value = ["surahNumber", "ayahNumber"], unique = true),
        Index(value = ["juzNumber"]),
        Index(value = ["pageNumber"])
    ]
)
data class AyahEntity(
    @PrimaryKey val id: String, // Stable key: "surah:ayah", e.g., "1:1"
    val surahNumber: Int,
    val ayahNumber: Int,
    val juzNumber: Int,
    val pageNumber: Int,
    val hizbQuarter: Int = 1,
    val arabicText: String,
    val sajdah: Boolean = false,
    val datasetSource: String
)

@Entity(tableName = "juz_list")
data class JuzEntity(
    @PrimaryKey val number: Int,
    val arabicName: String,
    val englishName: String,
    val startSurah: Int,
    val startAyah: Int,
    val endSurah: Int,
    val endAyah: Int,
    val startPage: Int
)

@Entity(tableName = "pages")
data class PageEntity(
    @PrimaryKey val pageNumber: Int,
    val juzNumber: Int,
    val startSurah: Int,
    val startAyah: Int
)

@Entity(tableName = "translation_languages")
data class TranslationLanguageEntity(
    @PrimaryKey val code: String, // ISO 639-1 / locale code
    val englishName: String,
    val nativeName: String,
    val direction: String, // "LTR" or "RTL"
    val isPrimary: Boolean = false,
    val isInstalled: Boolean = false,
    val translatorName: String = "",
    val sourceAttribution: String = "",
    val licenseInfo: String = "",
    val datasetVersion: String = ""
)

@Entity(
    tableName = "translations",
    indices = [
        Index(value = ["languageCode", "surahNumber", "ayahNumber"], unique = true),
        Index(value = ["ayahId"])
    ]
)
data class TranslationEntity(
    @PrimaryKey(autoGenerate = true) val rowId: Long = 0,
    val ayahId: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val languageCode: String,
    val translatedText: String,
    val translatorName: String,
    val sourceAttribution: String
)

@Entity(tableName = "qaris")
data class QariEntity(
    @PrimaryKey val id: String,
    val name: String,
    val arabicName: String,
    val style: String, // e.g., "Murattal", "Mujawwad"
    val sourceAttribution: String,
    val licenseNote: String,
    val baseAudioUrl: String = "" // Left empty until verified CDN is configured
)

@Entity(
    tableName = "audio_files",
    indices = [Index(value = ["qariId", "surahNumber"], unique = true)]
)
data class AudioEntity(
    @PrimaryKey val id: String, // "$qariId:$surahNumber"
    val qariId: String,
    val surahNumber: Int,
    val durationSeconds: Int = 0,
    val localFilePath: String? = null,
    val remoteUrl: String? = null,
    val isDownloaded: Boolean = false,
    val sizeBytes: Long = 0L,
    val hasVerseTimings: Boolean = false
)

@Entity(
    tableName = "tafsir_entries",
    indices = [Index(value = ["surahNumber", "ayahNumber", "languageCode"])]
)
data class TafsirEntity(
    @PrimaryKey val id: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val languageCode: String,
    val title: String,
    val content: String,
    val author: String,
    val sourceReference: String
)

@Entity(tableName = "duas")
data class DuaEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val categoryTitle: String,
    val title: String,
    val arabicText: String,
    val transliterationBn: String,
    val meaningBn: String,
    val meaningEn: String,
    val sourceNote: String,
    val isBookmarked: Boolean = false,
    val audioPath: String? = null
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val ayahId: String, // "surah:ayah"
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahName: String,
    val arabicSnippet: String,
    val note: String = "",
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey val id: Int = 1,
    val lastSurahNumber: Int = 1,
    val lastAyahNumber: Int = 1,
    val lastJuzNumber: Int = 1,
    val lastPageNumber: Int = 1,
    val totalAyahsReadToday: Int = 0,
    val completedSurahsCount: Int = 0,
    val lastReadTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val id: String, // e.g., "translation:bn", "audio:alafasy:1"
    val contentType: String, // "QURAN_TEXT", "TRANSLATION", "AUDIO", "TAFSIR", "DUA"
    val title: String,
    val status: String, // "NOT_DOWNLOADED", "QUEUED", "DOWNLOADING", "INSTALLED", "ERROR"
    val progressPercent: Int = 0,
    val sizeBytes: Long = 0L,
    val sourceInfo: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbih_counters")
data class TasbihCounterEntity(
    @PrimaryKey val id: String,
    val arabicPhrase: String,
    val transliteration: String,
    val meaning: String,
    val count: Int = 0,
    val target: Int = 33,
    val totalLifetime: Long = 0L,
    val isCustom: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val searchedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "academy_lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val levelNumber: Int,
    val moduleId: String,
    val isCompleted: Boolean = false,
    val audioCompleted: Boolean = false,
    val bestScorePercent: Int = 0,
    val needsRevision: Boolean = false,
    val lastStudiedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "academy_quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val attemptId: Long = 0,
    val moduleId: String,
    val lessonId: String,
    val score: Int,
    val totalQuestions: Int,
    val scorePercent: Int,
    val attemptedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "academy_stats")
data class AcademyStatsEntity(
    @PrimaryKey val id: Int = 1,
    val currentLevelNumber: Int = 1,
    val lastLessonId: String = "letter_alif",
    val streakDays: Int = 0,
    val lastStudyEpochDay: Long = 0L,
    val totalAudioLessonsCompleted: Int = 0
)
