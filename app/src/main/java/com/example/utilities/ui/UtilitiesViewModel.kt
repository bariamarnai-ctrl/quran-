package com.example.utilities.ui

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.utilities.data.CachedPrayerDayEntity
import com.example.utilities.data.HijriOfficialOverrideEntity
import com.example.utilities.data.PrayerCalcPrefsEntity
import com.example.utilities.data.PrayerNotificationPrefsEntity
import com.example.utilities.data.SavedLocationEntity
import com.example.utilities.data.UtilitiesRepository
import com.example.utilities.domain.DefaultCities
import com.example.utilities.domain.HijriCalendarEngine
import com.example.utilities.domain.PrayerTimeEngine
import com.example.utilities.notifications.PrayerAlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

class UtilitiesViewModel(
    private val repository: UtilitiesRepository
) : ViewModel() {

    val locations: StateFlow<List<SavedLocationEntity>> = repository.locations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DefaultCities.presets)

    val selectedLocation: StateFlow<SavedLocationEntity> = repository.selectedLocation
        .combine(MutableStateFlow(DefaultCities.presets.first())) { selected, fallback ->
            selected ?: fallback
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DefaultCities.presets.first())

    val calcPrefs: StateFlow<PrayerCalcPrefsEntity> = repository.calcPrefs
        .combine(MutableStateFlow(PrayerCalcPrefsEntity())) { stored, fallback ->
            stored ?: fallback
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PrayerCalcPrefsEntity())

    val notificationPrefs: StateFlow<PrayerNotificationPrefsEntity> = repository.notificationPrefs
        .combine(MutableStateFlow(PrayerNotificationPrefsEntity())) { stored, fallback ->
            stored ?: fallback
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PrayerNotificationPrefsEntity())

    val hijriOverrides: StateFlow<List<HijriOfficialOverrideEntity>> = repository.hijriOverrides
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _selectedYearMonth = MutableStateFlow(currentYearMonth())
    val selectedYearMonth: StateFlow<Pair<Int, Int>> = _selectedYearMonth.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val monthTimetable: StateFlow<List<CachedPrayerDayEntity>> =
        combine(selectedLocation, selectedYearMonth, calcPrefs) { loc, ym, prefs ->
            Triple(loc, ym, prefs)
        }.flatMapLatest { (loc, ym, prefs) ->
            repository.observeMonthTimetable(
                locationId = loc.id,
                year = ym.first,
                month = ym.second,
                methodId = prefs.methodId,
                asrSchoolId = prefs.asrSchoolId
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureDefaultsSeeded()
            ensureCurrentMonthCached(tryRemoteApi = false)
            val tz = TimeZone.getTimeZone(selectedLocation.value.timeZoneId)
            val cal = Calendar.getInstance(tz)
            val todayHijri = HijriCalendarEngine.gregorianToHijri(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH),
                calcPrefs.value.hijriAdjustmentDays,
                hijriOverrides.value
            )
            repository.cacheNearbyHijriMonths(
                todayHijri.year,
                todayHijri.month,
                calcPrefs.value.hijriAdjustmentDays,
                hijriOverrides.value
            )
        }
    }

    fun stepMonth(delta: Int) {
        val (y, m) = _selectedYearMonth.value
        var total = y * 12 + (m - 1) + delta
        if (total < 1970 * 12) total = 1970 * 12
        _selectedYearMonth.value = (total / 12) to ((total % 12) + 1)
        ensureCurrentMonthCached(tryRemoteApi = false)
    }

    fun ensureCurrentMonthCached(tryRemoteApi: Boolean) = viewModelScope.launch {
        _isSyncing.value = true
        val loc = selectedLocation.value
        val (y, m) = _selectedYearMonth.value
        val prefs = calcPrefs.value
        val msg = repository.ensureAndRefreshMonth(loc, y, m, prefs, tryRemoteApi)
        if (tryRemoteApi) _statusMessage.value = msg
        _isSyncing.value = false
    }

    fun selectLocation(locationId: String) = viewModelScope.launch {
        repository.selectLocation(locationId)
        val loc = locations.value.firstOrNull { it.id == locationId } ?: selectedLocation.value
        val (y, m) = _selectedYearMonth.value
        repository.ensureAndRefreshMonth(loc, y, m, calcPrefs.value, tryRemoteApi = false)
        _statusMessage.value = "Location updated to ${loc.name}."
    }

    fun addCustomLocation(name: String, country: String, lat: Double, lon: Double, tzId: String) =
        viewModelScope.launch {
            if (name.isBlank() || lat !in -90.0..90.0 || lon !in -180.0..180.0) {
                _statusMessage.value = "Enter a valid city name and coordinates (-90..90, -180..180)."
                return@launch
            }
            repository.saveCustomCity(name, country, lat, lon, tzId)
            ensureCurrentMonthCached(tryRemoteApi = false)
            _statusMessage.value = "Saved custom location: $name."
        }

    /**
     * Reads last known device GPS/network location once on explicit user action.
     * Never tracks location continuously in the background.
     */
    @SuppressLint("MissingPermission")
    fun captureSingleGpsFix(context: Context) {
        viewModelScope.launch {
            val lm = context.getSystemService(LocationManager::class.java)
            if (lm == null) {
                _statusMessage.value = "Location service unavailable on this device. Choose a city manually."
                return@launch
            }
            val best = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            ).mapNotNull { provider ->
                runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
            }.maxByOrNull { it.time }

            if (best == null) {
                _statusMessage.value = "No GPS fix available yet. Please turn on location or pick a city manually."
                return@launch
            }
            repository.saveGpsLocation(best.latitude, best.longitude)
            ensureCurrentMonthCached(tryRemoteApi = false)
            _statusMessage.value = "GPS location updated (%.4f°, %.4f°).".format(best.latitude, best.longitude)
        }
    }

    fun updateCalcPrefs(prefs: PrayerCalcPrefsEntity) = viewModelScope.launch {
        repository.updateCalcPrefs(prefs)
        val loc = selectedLocation.value
        val (y, m) = _selectedYearMonth.value
        repository.ensureAndRefreshMonth(loc, y, m, prefs, tryRemoteApi = false)
        val cal = Calendar.getInstance(TimeZone.getTimeZone(loc.timeZoneId))
        val h = HijriCalendarEngine.gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
            prefs.hijriAdjustmentDays,
            hijriOverrides.value
        )
        repository.cacheNearbyHijriMonths(h.year, h.month, prefs.hijriAdjustmentDays, hijriOverrides.value)
        _statusMessage.value = "Calculation settings saved."
    }

    fun updateNotificationPrefs(context: Context, prefs: PrayerNotificationPrefsEntity) = viewModelScope.launch {
        repository.updateNotificationPrefs(prefs)
        val loc = selectedLocation.value
        val cal = Calendar.getInstance(TimeZone.getTimeZone(loc.timeZoneId))
        val today = PrayerTimeEngine.calculateDay(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            latitude = loc.latitude,
            longitude = loc.longitude,
            timeZoneId = loc.timeZoneId,
            method = com.example.utilities.domain.CalculationMethod.fromId(calcPrefs.value.methodId),
            asrSchool = com.example.utilities.domain.AsrSchool.fromId(calcPrefs.value.asrSchoolId),
            offsetFajrMin = calcPrefs.value.offsetFajrMin,
            offsetSunriseMin = calcPrefs.value.offsetSunriseMin,
            offsetDhuhrMin = calcPrefs.value.offsetDhuhrMin,
            offsetAsrMin = calcPrefs.value.offsetAsrMin,
            offsetMaghribMin = calcPrefs.value.offsetMaghribMin,
            offsetIshaMin = calcPrefs.value.offsetIshaMin
        )
        PrayerAlarmScheduler.scheduleForToday(context, today, loc.timeZoneId, prefs)
        _statusMessage.value = if (prefs.enabled) {
            "Daily Salah reminders scheduled."
        } else {
            "Salah reminders paused."
        }
    }

    fun saveHijriOverride(hijriYear: Int, hijriMonth: Int, gregorianStartIso: String, authorityNote: String) =
        viewModelScope.launch {
            if (HijriCalendarEngine.parseIsoToJdn(gregorianStartIso) == null) {
                _statusMessage.value = "Use valid YYYY-MM-DD date format."
                return@launch
            }
            repository.upsertHijriOverride(hijriYear, hijriMonth, gregorianStartIso, authorityNote)
            _statusMessage.value = "Official override saved for $hijriYear-$hijriMonth."
        }

    fun removeHijriOverride(monthKey: String) = viewModelScope.launch {
        repository.deleteHijriOverride(monthKey)
        _statusMessage.value = "Override removed. Reverted to calculated date."
    }

    fun clearStatus() {
        _statusMessage.value = null
    }

    private fun currentYearMonth(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1)
    }

    class Factory(private val repository: UtilitiesRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return UtilitiesViewModel(repository) as T
        }
    }
}
