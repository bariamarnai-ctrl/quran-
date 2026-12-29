package com.example.utilities.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_locations")
data class SavedLocationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val isGps: Boolean = false,
    val isSelected: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_prayer_times")
data class CachedPrayerDayEntity(
    @PrimaryKey val cacheKey: String, // "$locationId|$dateIso|$methodId|$asrSchoolId"
    val locationId: String,
    val dateIso: String, // YYYY-MM-DD
    val methodId: String,
    val asrSchoolId: String,
    val imsak: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val midnight: String,
    val sourceLabel: String, // e.g., "Offline Astronomical" or "AlAdhan API"
    val isVerifiedAuthority: Boolean = false,
    val lastUpdatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hijri_official_overrides")
data class HijriOfficialOverrideEntity(
    @PrimaryKey val monthKey: String, // "$hijriYear-$hijriMonth" e.g. "1448-9" (Ramadan)
    val hijriYear: Int,
    val hijriMonth: Int,
    val gregorianStartIso: String, // YYYY-MM-DD
    val authorityNote: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "prayer_notification_prefs")
data class PrayerNotificationPrefsEntity(
    @PrimaryKey val id: Int = 1,
    val enabled: Boolean = false,
    val adhanSoundMode: String = "SYSTEM_DEFAULT", // "SILENT", "SYSTEM_DEFAULT"
    val notifyFajr: Boolean = true,
    val notifyDhuhr: Boolean = true,
    val notifyAsr: Boolean = true,
    val notifyMaghrib: Boolean = true,
    val notifyIsha: Boolean = true,
    val notifySehriMinutesBefore: Int = 30,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "prayer_calc_prefs")
data class PrayerCalcPrefsEntity(
    @PrimaryKey val id: Int = 1,
    val methodId: String = "KARACHI",
    val asrSchoolId: String = "HANAFI",
    val hijriAdjustmentDays: Int = 0, // -1, 0, +1
    val showMawlidEvent: Boolean = true,
    val showImsakAndMidnight: Boolean = true,
    val offsetFajrMin: Int = 0,
    val offsetSunriseMin: Int = 0,
    val offsetDhuhrMin: Int = 0,
    val offsetAsrMin: Int = 0,
    val offsetMaghribMin: Int = 0,
    val offsetIshaMin: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "islamic_calendar_cache")
data class IslamicCalendarCacheEntity(
    @PrimaryKey val monthKey: String, // "$hijriYear-$hijriMonth|$adjustmentDays"
    val hijriYear: Int,
    val hijriMonth: Int,
    val adjustmentDays: Int,
    val startGregorianIso: String,
    val lengthDays: Int,
    val cachedAt: Long = System.currentTimeMillis()
)

@Dao
interface UtilitiesDao {
    // Locations
    @Query("SELECT * FROM saved_locations ORDER BY isSelected DESC, isGps DESC, name ASC")
    fun observeLocations(): Flow<List<SavedLocationEntity>>

    @Query("SELECT * FROM saved_locations WHERE isSelected = 1 LIMIT 1")
    fun observeSelectedLocation(): Flow<SavedLocationEntity?>

    @Query("SELECT * FROM saved_locations WHERE isSelected = 1 LIMIT 1")
    suspend fun getSelectedLocation(): SavedLocationEntity?

    @Query("SELECT COUNT(*) FROM saved_locations")
    suspend fun getLocationCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocations(locations: List<SavedLocationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocation(location: SavedLocationEntity)

    @Query("UPDATE saved_locations SET isSelected = CASE WHEN id = :locationId THEN 1 ELSE 0 END")
    suspend fun selectLocation(locationId: String)

    // Prayer times cache
    @Query(
        "SELECT * FROM cached_prayer_times WHERE locationId = :locationId AND dateIso LIKE :yearMonthPrefix || '%' " +
            "AND methodId = :methodId AND asrSchoolId = :asrSchoolId ORDER BY dateIso ASC"
    )
    fun observeMonthTimetable(
        locationId: String,
        yearMonthPrefix: String,
        methodId: String,
        asrSchoolId: String
    ): Flow<List<CachedPrayerDayEntity>>

    @Query("SELECT * FROM cached_prayer_times WHERE cacheKey = :cacheKey LIMIT 1")
    suspend fun getCachedDay(cacheKey: String): CachedPrayerDayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrayerDays(days: List<CachedPrayerDayEntity>)

    // Official Hijri overrides
    @Query("SELECT * FROM hijri_official_overrides ORDER BY hijriYear DESC, hijriMonth DESC")
    fun observeHijriOverrides(): Flow<List<HijriOfficialOverrideEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHijriOverride(override: HijriOfficialOverrideEntity)

    @Query("DELETE FROM hijri_official_overrides WHERE monthKey = :monthKey")
    suspend fun deleteHijriOverride(monthKey: String)

    // Calculation & notification preferences
    @Query("SELECT * FROM prayer_calc_prefs WHERE id = 1 LIMIT 1")
    fun observeCalcPrefs(): Flow<PrayerCalcPrefsEntity?>

    @Query("SELECT * FROM prayer_calc_prefs WHERE id = 1 LIMIT 1")
    suspend fun getCalcPrefs(): PrayerCalcPrefsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCalcPrefs(prefs: PrayerCalcPrefsEntity)

    @Query("SELECT * FROM prayer_notification_prefs WHERE id = 1 LIMIT 1")
    fun observeNotificationPrefs(): Flow<PrayerNotificationPrefsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotificationPrefs(prefs: PrayerNotificationPrefsEntity)

    // Calendar cache
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCalendarCache(entry: IslamicCalendarCacheEntity)

    @Query("SELECT * FROM islamic_calendar_cache WHERE monthKey = :monthKey LIMIT 1")
    suspend fun getCalendarCache(monthKey: String): IslamicCalendarCacheEntity?
}
