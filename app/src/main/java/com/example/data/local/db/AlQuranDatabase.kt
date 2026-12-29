package com.example.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.AcademyDao
import com.example.data.local.dao.MediaAndContentDao
import com.example.data.local.dao.QuranDao
import com.example.data.local.dao.TranslationDao
import com.example.data.local.dao.UserDataDao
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

import com.example.utilities.data.CachedPrayerDayEntity
import com.example.utilities.data.HijriOfficialOverrideEntity
import com.example.utilities.data.IslamicCalendarCacheEntity
import com.example.utilities.data.PrayerCalcPrefsEntity
import com.example.utilities.data.PrayerNotificationPrefsEntity
import com.example.utilities.data.SavedLocationEntity
import com.example.utilities.data.UtilitiesDao

@Database(
    entities = [
        SurahEntity::class,
        AyahEntity::class,
        JuzEntity::class,
        PageEntity::class,
        TranslationLanguageEntity::class,
        TranslationEntity::class,
        QariEntity::class,
        AudioEntity::class,
        TafsirEntity::class,
        DuaEntity::class,
        BookmarkEntity::class,
        ReadingProgressEntity::class,
        DownloadEntity::class,
        TasbihCounterEntity::class,
        SearchHistoryEntity::class,
        LessonProgressEntity::class,
        QuizAttemptEntity::class,
        AcademyStatsEntity::class,
        SavedLocationEntity::class,
        CachedPrayerDayEntity::class,
        HijriOfficialOverrideEntity::class,
        PrayerNotificationPrefsEntity::class,
        PrayerCalcPrefsEntity::class,
        IslamicCalendarCacheEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AlQuranDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
    abstract fun translationDao(): TranslationDao
    abstract fun userDataDao(): UserDataDao
    abstract fun mediaAndContentDao(): MediaAndContentDao
    abstract fun academyDao(): AcademyDao
    abstract fun utilitiesDao(): UtilitiesDao

    companion object {
        private const val DB_NAME = "al_quran_digital.db"

        /**
         * Safe non-destructive migration v1 -> v2 adding Quran Learning Academy tables.
         * Preserves all 6,236 ayahs, translations, bookmarks, progress, Tasbih, and downloads.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `academy_lesson_progress` (
                        `lessonId` TEXT NOT NULL,
                        `levelNumber` INTEGER NOT NULL,
                        `moduleId` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `audioCompleted` INTEGER NOT NULL,
                        `bestScorePercent` INTEGER NOT NULL,
                        `needsRevision` INTEGER NOT NULL,
                        `lastStudiedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`lessonId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `academy_quiz_attempts` (
                        `attemptId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `moduleId` TEXT NOT NULL,
                        `lessonId` TEXT NOT NULL,
                        `score` INTEGER NOT NULL,
                        `totalQuestions` INTEGER NOT NULL,
                        `scorePercent` INTEGER NOT NULL,
                        `attemptedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `academy_stats` (
                        `id` INTEGER NOT NULL,
                        `currentLevelNumber` INTEGER NOT NULL,
                        `lastLessonId` TEXT NOT NULL,
                        `streakDays` INTEGER NOT NULL,
                        `lastStudyEpochDay` INTEGER NOT NULL,
                        `totalAudioLessonsCompleted` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Safe non-destructive migration v2 -> v3 adding Islamic Calendar, Prayer Times,
         * official Hijri override, saved location, and notification preference tables.
         * Preserves ALL existing Quran, Academy, bookmarks, Tasbih, and progress data.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_locations` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `country` TEXT NOT NULL,
                        `latitude` REAL NOT NULL,
                        `longitude` REAL NOT NULL,
                        `timeZoneId` TEXT NOT NULL,
                        `isGps` INTEGER NOT NULL,
                        `isSelected` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cached_prayer_times` (
                        `cacheKey` TEXT NOT NULL,
                        `locationId` TEXT NOT NULL,
                        `dateIso` TEXT NOT NULL,
                        `methodId` TEXT NOT NULL,
                        `asrSchoolId` TEXT NOT NULL,
                        `imsak` TEXT NOT NULL,
                        `fajr` TEXT NOT NULL,
                        `sunrise` TEXT NOT NULL,
                        `dhuhr` TEXT NOT NULL,
                        `asr` TEXT NOT NULL,
                        `maghrib` TEXT NOT NULL,
                        `isha` TEXT NOT NULL,
                        `midnight` TEXT NOT NULL,
                        `sourceLabel` TEXT NOT NULL,
                        `isVerifiedAuthority` INTEGER NOT NULL,
                        `lastUpdatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`cacheKey`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `hijri_official_overrides` (
                        `monthKey` TEXT NOT NULL,
                        `hijriYear` INTEGER NOT NULL,
                        `hijriMonth` INTEGER NOT NULL,
                        `gregorianStartIso` TEXT NOT NULL,
                        `authorityNote` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`monthKey`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `prayer_notification_prefs` (
                        `id` INTEGER NOT NULL,
                        `enabled` INTEGER NOT NULL,
                        `adhanSoundMode` TEXT NOT NULL,
                        `notifyFajr` INTEGER NOT NULL,
                        `notifyDhuhr` INTEGER NOT NULL,
                        `notifyAsr` INTEGER NOT NULL,
                        `notifyMaghrib` INTEGER NOT NULL,
                        `notifyIsha` INTEGER NOT NULL,
                        `notifySehriMinutesBefore` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `prayer_calc_prefs` (
                        `id` INTEGER NOT NULL,
                        `methodId` TEXT NOT NULL,
                        `asrSchoolId` TEXT NOT NULL,
                        `hijriAdjustmentDays` INTEGER NOT NULL,
                        `showMawlidEvent` INTEGER NOT NULL,
                        `showImsakAndMidnight` INTEGER NOT NULL,
                        `offsetFajrMin` INTEGER NOT NULL,
                        `offsetSunriseMin` INTEGER NOT NULL,
                        `offsetDhuhrMin` INTEGER NOT NULL,
                        `offsetAsrMin` INTEGER NOT NULL,
                        `offsetMaghribMin` INTEGER NOT NULL,
                        `offsetIshaMin` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `islamic_calendar_cache` (
                        `monthKey` TEXT NOT NULL,
                        `hijriYear` INTEGER NOT NULL,
                        `hijriMonth` INTEGER NOT NULL,
                        `adjustmentDays` INTEGER NOT NULL,
                        `startGregorianIso` TEXT NOT NULL,
                        `lengthDays` INTEGER NOT NULL,
                        `cachedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`monthKey`)
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var instance: AlQuranDatabase? = null

        fun getInstance(context: Context): AlQuranDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AlQuranDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
