package com.example.utilities.data

import com.example.utilities.domain.AlAdhanApiPrayerProvider
import com.example.utilities.domain.DefaultCities
import com.example.utilities.domain.HijriCalendarEngine
import com.example.utilities.domain.OfflineAstronomicalPrayerProvider
import com.example.utilities.domain.PrayerTimeProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone

class UtilitiesRepository(
    private val dao: UtilitiesDao,
    private val offlineProvider: PrayerTimeProvider = OfflineAstronomicalPrayerProvider(),
    private val remoteProvider: PrayerTimeProvider = AlAdhanApiPrayerProvider()
) {

    val locations: Flow<List<SavedLocationEntity>> = dao.observeLocations()
    val selectedLocation: Flow<SavedLocationEntity?> = dao.observeSelectedLocation()
    val calcPrefs: Flow<PrayerCalcPrefsEntity?> = dao.observeCalcPrefs()
    val notificationPrefs: Flow<PrayerNotificationPrefsEntity?> = dao.observeNotificationPrefs()
    val hijriOverrides: Flow<List<HijriOfficialOverrideEntity>> = dao.observeHijriOverrides()

    fun observeMonthTimetable(
        locationId: String,
        year: Int,
        month: Int,
        methodId: String,
        asrSchoolId: String
    ): Flow<List<CachedPrayerDayEntity>> {
        val prefix = "%04d-%02d".format(year, month)
        return dao.observeMonthTimetable(locationId, prefix, methodId, asrSchoolId)
    }

    suspend fun ensureDefaultsSeeded() = withContext(Dispatchers.IO) {
        if (dao.getLocationCount() == 0) {
            dao.upsertLocations(DefaultCities.presets)
        }
        if (dao.getCalcPrefs() == null) {
            dao.upsertCalcPrefs(PrayerCalcPrefsEntity())
        }
    }

    suspend fun selectLocation(locationId: String) = withContext(Dispatchers.IO) {
        dao.selectLocation(locationId)
    }

    suspend fun saveGpsLocation(latitude: Double, longitude: Double, label: String = "Current GPS Location") =
        withContext(Dispatchers.IO) {
            val tzId = TimeZone.getDefault().id
            val gps = SavedLocationEntity(
                id = "gps_current",
                name = label,
                country = "GPS ($tzId)",
                latitude = latitude,
                longitude = longitude,
                timeZoneId = tzId,
                isGps = true,
                isSelected = true,
                updatedAt = System.currentTimeMillis()
            )
            dao.upsertLocation(gps)
            dao.selectLocation(gps.id)
        }

    suspend fun saveCustomCity(name: String, country: String, latitude: Double, longitude: Double, timeZoneId: String) =
        withContext(Dispatchers.IO) {
            val id = "custom_${name.lowercase().replace(Regex("[^a-z0-9]+"), "_")}_${System.currentTimeMillis() % 10000}"
            val city = SavedLocationEntity(
                id = id,
                name = name.trim(),
                country = country.trim().ifEmpty { "Manual" },
                latitude = latitude,
                longitude = longitude,
                timeZoneId = timeZoneId.trim().ifEmpty { TimeZone.getDefault().id },
                isGps = false,
                isSelected = true
            )
            dao.upsertLocation(city)
            dao.selectLocation(city.id)
        }

    suspend fun updateCalcPrefs(prefs: PrayerCalcPrefsEntity) = withContext(Dispatchers.IO) {
        dao.upsertCalcPrefs(prefs.copy(id = 1, updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateNotificationPrefs(prefs: PrayerNotificationPrefsEntity) = withContext(Dispatchers.IO) {
        dao.upsertNotificationPrefs(prefs.copy(id = 1, updatedAt = System.currentTimeMillis()))
    }

    suspend fun upsertHijriOverride(
        hijriYear: Int,
        hijriMonth: Int,
        gregorianStartIso: String,
        authorityNote: String
    ) = withContext(Dispatchers.IO) {
        dao.upsertHijriOverride(
            HijriOfficialOverrideEntity(
                monthKey = "$hijriYear-$hijriMonth",
                hijriYear = hijriYear,
                hijriMonth = hijriMonth,
                gregorianStartIso = gregorianStartIso.trim(),
                authorityNote = authorityNote.trim().ifEmpty { "User-entered official moon-sighting date" },
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteHijriOverride(monthKey: String) = withContext(Dispatchers.IO) {
        dao.deleteHijriOverride(monthKey)
    }

    /**
     * Populates Room cache immediately with offline astronomical calculation if requested
     * or if remote API is unavailable. Returns a human-readable sync notice.
     */
    suspend fun ensureAndRefreshMonth(
        location: SavedLocationEntity,
        year: Int,
        month: Int,
        prefs: PrayerCalcPrefsEntity,
        tryRemoteApi: Boolean
    ): String = withContext(Dispatchers.IO) {
        if (tryRemoteApi) {
            val remoteResult = remoteProvider.fetchMonthTimetable(
                locationId = location.id,
                year = year,
                month = month,
                latitude = location.latitude,
                longitude = location.longitude,
                timeZoneId = location.timeZoneId,
                prefs = prefs
            )
            if (remoteResult.isSuccess) {
                val list = remoteResult.getOrNull().orEmpty()
                if (list.isNotEmpty()) {
                    dao.upsertPrayerDays(list)
                    return@withContext "Synced ${list.size} days from ${remoteProvider.providerName}."
                }
            }
            val fallback = offlineProvider.fetchMonthTimetable(
                locationId = location.id,
                year = year,
                month = month,
                latitude = location.latitude,
                longitude = location.longitude,
                timeZoneId = location.timeZoneId,
                prefs = prefs
            ).getOrDefault(emptyList())
            if (fallback.isNotEmpty()) {
                dao.upsertPrayerDays(fallback)
            }
            val errMsg = remoteResult.exceptionOrNull()?.message ?: "Network unavailable"
            return@withContext "Remote sync failed ($errMsg). Showing offline astronomical timetable."
        } else {
            val computed = offlineProvider.fetchMonthTimetable(
                locationId = location.id,
                year = year,
                month = month,
                latitude = location.latitude,
                longitude = location.longitude,
                timeZoneId = location.timeZoneId,
                prefs = prefs
            ).getOrDefault(emptyList())
            if (computed.isNotEmpty()) {
                dao.upsertPrayerDays(computed)
            }
            return@withContext "Offline timetable ready (${computed.size} days cached)."
        }
    }

    suspend fun cacheNearbyHijriMonths(
        hijriYear: Int,
        hijriMonth: Int,
        adjustmentDays: Int,
        overrides: List<HijriOfficialOverrideEntity>
    ) = withContext(Dispatchers.IO) {
        listOf(-1, 0, 1).forEach { delta ->
            val (y, m) = HijriCalendarEngine.stepHijriMonth(hijriYear, hijriMonth, delta)
            val cells = HijriCalendarEngine.buildHijriMonthCells(y, m, adjustmentDays, overrides)
            if (cells.isNotEmpty()) {
                dao.upsertCalendarCache(
                    IslamicCalendarCacheEntity(
                        monthKey = "$y-$m|$adjustmentDays",
                        hijriYear = y,
                        hijriMonth = m,
                        adjustmentDays = adjustmentDays,
                        startGregorianIso = cells.first().hijri.gregorianIso,
                        lengthDays = cells.size
                    )
                )
            }
        }
    }

    suspend fun refreshCurrentMonthFromBackground(): Boolean = withContext(Dispatchers.IO) {
        val loc = dao.getSelectedLocation() ?: return@withContext false
        val prefs = dao.getCalcPrefs() ?: PrayerCalcPrefsEntity()
        val cal = Calendar.getInstance(TimeZone.getTimeZone(loc.timeZoneId))
        ensureAndRefreshMonth(
            location = loc,
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            prefs = prefs,
            tryRemoteApi = true
        )
        true
    }
}
