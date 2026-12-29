package com.example.utilities.domain

import com.example.utilities.data.CachedPrayerDayEntity
import com.example.utilities.data.PrayerCalcPrefsEntity
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

enum class CalculationMethod(
    val id: String,
    val labelEn: String,
    val labelBn: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaMinutesAfterMaghrib: Int? = null,
    val alAdhanMethodCode: Int
) {
    KARACHI("KARACHI", "University of Islamic Sciences, Karachi", "করাচি ইসলামিক ইউনিভার্সিটি (বাংলাদেশ ডিফল্ট)", 18.0, 18.0, null, 1),
    MWL("MWL", "Muslim World League", "মুসলিম ওয়ার্ল্ড লিগ", 18.0, 17.0, null, 3),
    ISNA("ISNA", "Islamic Society of North America", "ইসনা (উত্তর আমেরিকা)", 15.0, 15.0, null, 2),
    EGYPT("EGYPT", "Egyptian General Authority", "মিশরীয় জেনারেল অথরিটি", 19.5, 17.5, null, 5),
    UMM_AL_QURA("UMM_AL_QURA", "Umm al-Qura University, Makkah", "উম্মুল কুরা (মক্কা)", 18.5, null, 90, 4),
    SINGAPORE("SINGAPORE", "MUIS Singapore", "মুইস সিঙ্গাপুর", 20.0, 18.0, null, 11);

    companion object {
        fun fromId(id: String): CalculationMethod = entries.firstOrNull { it.id == id } ?: KARACHI
    }
}

enum class AsrSchool(
    val id: String,
    val labelEn: String,
    val labelBn: String,
    val shadowFactor: Int,
    val alAdhanSchoolCode: Int
) {
    HANAFI("HANAFI", "Hanafi", "হানাফি (বাংলাদেশ ডিফল্ট)", 2, 1),
    SHAFI("SHAFI", "Shafi'i / Standard", "শাফি'ঈ / সাধারণ", 1, 0);

    companion object {
        fun fromId(id: String): AsrSchool = entries.firstOrNull { it.id == id } ?: HANAFI
    }
}

data class DailyPrayerTimes(
    val dateIso: String,
    val imsak: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val midnight: String,
    val sourceLabel: String,
    val lastUpdatedAt: Long = System.currentTimeMillis()
)

data class NextPrayerStatus(
    val currentPrayerKey: String,
    val currentNameBn: String,
    val currentNameEn: String,
    val nextPrayerKey: String,
    val nextNameBn: String,
    val nextNameEn: String,
    val nextTimeLabel: String,
    val remainingMillis: Long,
    val isNextTomorrow: Boolean
)

/**
 * Replaceable prayer-time provider abstraction.
 * Allows switching cleanly between offline astronomical calculation and remote APIs
 * (such as AlAdhan or IslamicAPI) with zero API secrets embedded in source code.
 */
interface PrayerTimeProvider {
    val providerName: String
    suspend fun fetchMonthTimetable(
        locationId: String,
        year: Int,
        month: Int, // 1..12
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        prefs: PrayerCalcPrefsEntity
    ): Result<List<CachedPrayerDayEntity>>
}

/**
 * Offline astronomical prayer-time calculator based on standard solar declination
 * and equation of time formulas (Meeus). Safe on API 24+, timezone & DST aware.
 */
object PrayerTimeEngine {

    private const val D2R = PI / 180.0
    private const val R2D = 180.0 / PI

    fun calculateDay(
        year: Int,
        month: Int, // 1..12
        day: Int,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        method: CalculationMethod = CalculationMethod.KARACHI,
        asrSchool: AsrSchool = AsrSchool.HANAFI,
        offsetFajrMin: Int = 0,
        offsetSunriseMin: Int = 0,
        offsetDhuhrMin: Int = 0,
        offsetAsrMin: Int = 0,
        offsetMaghribMin: Int = 0,
        offsetIshaMin: Int = 0
    ): DailyPrayerTimes {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzOffsetHours = tz.getOffset(cal.timeInMillis) / 3_600_000.0
        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)

        val dhuhrBase = computeMidDay(jd, 0.5)
        val sunriseBase = computeSunAngleTime(jd, 0.833, dhuhrBase, latitude, ccw = true)
        val sunsetBase = computeSunAngleTime(jd, 0.833, dhuhrBase, latitude, ccw = false)
        val fajrRaw = computeSunAngleTime(jd, method.fajrAngle, dhuhrBase, latitude, ccw = true)
        val asrBase = computeAsrTime(jd, asrSchool.shadowFactor, dhuhrBase, latitude)
        val ishaRaw = if (method.ishaMinutesAfterMaghrib != null) {
            sunsetBase + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            computeSunAngleTime(jd, method.ishaAngle ?: 18.0, dhuhrBase, latitude, ccw = false)
        }

        // High-latitude angle-based fallback if sun never reaches required depression
        val nightDuration = fixHour(sunriseBase + 24.0 - sunsetBase)
        val fajrBase = if (fajrRaw.isNaN()) {
            sunriseBase - nightDuration * (method.fajrAngle / 60.0)
        } else fajrRaw
        val ishaBase = if (ishaRaw.isNaN()) {
            sunsetBase + nightDuration * ((method.ishaAngle ?: 18.0) / 60.0)
        } else ishaRaw

        val shift = tzOffsetHours - longitude / 15.0
        val fajrMin = toMinutes(fajrBase + shift) + offsetFajrMin
        val sunriseMin = toMinutes(sunriseBase + shift) + offsetSunriseMin
        val dhuhrMin = toMinutes(dhuhrBase + shift) + 1 + offsetDhuhrMin
        val asrMin = toMinutes(asrBase + shift) + offsetAsrMin
        val maghribMin = toMinutes(sunsetBase + shift) + 1 + offsetMaghribMin
        val ishaMin = toMinutes(ishaBase + shift) + offsetIshaMin
        val imsakMin = fajrMin - 10
        val midnightMin = maghribMin + ((fixMinutes(fajrMin + 1440 - maghribMin)) / 2)

        return DailyPrayerTimes(
            dateIso = HijriCalendarEngine.formatIso(year, month, day),
            imsak = formatMinutes(imsakMin),
            fajr = formatMinutes(fajrMin),
            sunrise = formatMinutes(sunriseMin),
            dhuhr = formatMinutes(dhuhrMin),
            asr = formatMinutes(asrMin),
            maghrib = formatMinutes(maghribMin),
            isha = formatMinutes(ishaMin),
            midnight = formatMinutes(midnightMin),
            sourceLabel = "Offline Astronomical (${method.id} · ${asrSchool.id})"
        )
    }

    fun calculateMonth(
        locationId: String,
        year: Int,
        month: Int,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        prefs: PrayerCalcPrefsEntity
    ): List<CachedPrayerDayEntity> {
        val method = CalculationMethod.fromId(prefs.methodId)
        val school = AsrSchool.fromId(prefs.asrSchoolId)
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val now = System.currentTimeMillis()
        return (1..daysInMonth).map { day ->
            val d = calculateDay(
                year = year,
                month = month,
                day = day,
                latitude = latitude,
                longitude = longitude,
                timeZoneId = timeZoneId,
                method = method,
                asrSchool = school,
                offsetFajrMin = prefs.offsetFajrMin,
                offsetSunriseMin = prefs.offsetSunriseMin,
                offsetDhuhrMin = prefs.offsetDhuhrMin,
                offsetAsrMin = prefs.offsetAsrMin,
                offsetMaghribMin = prefs.offsetMaghribMin,
                offsetIshaMin = prefs.offsetIshaMin
            )
            CachedPrayerDayEntity(
                cacheKey = "$locationId|${d.dateIso}|${method.id}|${school.id}",
                locationId = locationId,
                dateIso = d.dateIso,
                methodId = method.id,
                asrSchoolId = school.id,
                imsak = d.imsak,
                fajr = d.fajr,
                sunrise = d.sunrise,
                dhuhr = d.dhuhr,
                asr = d.asr,
                maghrib = d.maghrib,
                isha = d.isha,
                midnight = d.midnight,
                sourceLabel = d.sourceLabel,
                isVerifiedAuthority = false,
                lastUpdatedAt = now
            )
        }
    }

    /**
     * Resolves active & next prayer and handles crossing midnight cleanly (Isha -> next day's Fajr).
     */
    fun resolveCurrentAndNextPrayer(
        today: DailyPrayerTimes,
        tomorrowFajr: String,
        nowMillis: Long,
        timeZoneId: String
    ): NextPrayerStatus {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            timeInMillis = nowMillis
        }
        val nowSeconds =
            cal.get(Calendar.HOUR_OF_DAY) * 3600L + cal.get(Calendar.MINUTE) * 60L + cal.get(Calendar.SECOND)

        val entries = listOf(
            Triple("fajr", "ফজর" to "Fajr", parseMinutes(today.fajr) * 60L),
            Triple("sunrise", "সূর্যোদয়" to "Sunrise", parseMinutes(today.sunrise) * 60L),
            Triple("dhuhr", "যোহর" to "Dhuhr", parseMinutes(today.dhuhr) * 60L),
            Triple("asr", "আসর" to "Asr", parseMinutes(today.asr) * 60L),
            Triple("maghrib", "মাগরিব" to "Maghrib", parseMinutes(today.maghrib) * 60L),
            Triple("isha", "এশা" to "Isha", parseMinutes(today.isha) * 60L)
        )

        val nextIdx = entries.indexOfFirst { it.third > nowSeconds }
        return if (nextIdx == -1) {
            // After Isha -> next prayer is tomorrow's Fajr
            val tomorrowFajrSec = parseMinutes(tomorrowFajr) * 60L + 86_400L
            NextPrayerStatus(
                currentPrayerKey = "isha",
                currentNameBn = "এশা",
                currentNameEn = "Isha",
                nextPrayerKey = "fajr",
                nextNameBn = "ফজর",
                nextNameEn = "Fajr",
                nextTimeLabel = tomorrowFajr,
                remainingMillis = (tomorrowFajrSec - nowSeconds).coerceAtLeast(0L) * 1000L,
                isNextTomorrow = true
            )
        } else {
            val next = entries[nextIdx]
            val current = if (nextIdx == 0) entries.last() else entries[nextIdx - 1]
            NextPrayerStatus(
                currentPrayerKey = current.first,
                currentNameBn = current.second.first,
                currentNameEn = current.second.second,
                nextPrayerKey = next.first,
                nextNameBn = next.second.first,
                nextNameEn = next.second.second,
                nextTimeLabel = formatMinutes((next.third / 60L).toInt()),
                remainingMillis = (next.third - nowSeconds).coerceAtLeast(0L) * 1000L,
                isNextTomorrow = false
            )
        }
    }

    fun formatCountdown(remainingMillis: Long): String {
        val totalSec = (remainingMillis / 1000L).coerceAtLeast(0L)
        val h = totalSec / 3600L
        val m = (totalSec % 3600L) / 60L
        val s = totalSec % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    fun parseMinutes(hhMm: String): Int {
        val clean = hhMm.substringBefore(" ").trim()
        val parts = clean.split(":")
        if (parts.size != 2) return 0
        val h = parts[0].toIntOrNull() ?: 0
        val m = parts[1].toIntOrNull() ?: 0
        return h * 60 + m
    }

    private fun toMinutes(hours: Double): Int = (fixHour(hours) * 60.0).roundToInt() % 1440

    private fun fixMinutes(minutes: Int): Int {
        val m = minutes % 1440
        return if (m < 0) m + 1440 else m
    }

    fun formatMinutes(minutes: Int): String {
        val m = fixMinutes(minutes)
        return String.format(Locale.US, "%02d:%02d", m / 60, m % 60)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(g * D2R) + 0.020 * sin(2 * g * D2R))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2(cos(e * D2R) * sin(l * D2R), cos(l * D2R)) * R2D / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = asin(sin(e * D2R) * sin(l * D2R)) * R2D
        return decl to eqt
    }

    private fun computeMidDay(jd: Double, t: Double): Double {
        val eqt = sunPosition(jd + t).second
        return fixHour(12.0 - eqt)
    }

    private fun computeSunAngleTime(
        jd: Double,
        angle: Double,
        noon: Double,
        lat: Double,
        ccw: Boolean
    ): Double {
        val decl = sunPosition(jd + noon / 24.0).first
        val numerator = -sin(angle * D2R) - sin(decl * D2R) * sin(lat * D2R)
        val denominator = cos(decl * D2R) * cos(lat * D2R)
        val cosVal = numerator / denominator
        if (cosVal < -1.0 || cosVal > 1.0) return Double.NaN
        val t = acos(cosVal) * R2D / 15.0
        return noon + if (ccw) -t else t
    }

    private fun computeAsrTime(jd: Double, factor: Int, noon: Double, lat: Double): Double {
        val decl = sunPosition(jd + noon / 24.0).first
        val angle = -atan(1.0 / (factor + tan(abs(lat - decl) * D2R))) * R2D
        return computeSunAngleTime(jd, angle, noon, lat, ccw = false)
    }

    private fun fixAngle(a: Double): Double {
        val r = a - 360.0 * floor(a / 360.0)
        return if (r < 0) r + 360.0 else r
    }

    private fun fixHour(h: Double): Double {
        val r = h - 24.0 * floor(h / 24.0)
        return if (r < 0) r + 24.0 else r
    }
}

class OfflineAstronomicalPrayerProvider : PrayerTimeProvider {
    override val providerName: String = "Offline Astronomical Calculator"

    override suspend fun fetchMonthTimetable(
        locationId: String,
        year: Int,
        month: Int,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        prefs: PrayerCalcPrefsEntity
    ): Result<List<CachedPrayerDayEntity>> {
        return runCatching {
            PrayerTimeEngine.calculateMonth(locationId, year, month, latitude, longitude, timeZoneId, prefs)
        }
    }
}

/**
 * Optional replaceable remote provider using AlAdhan public API (https://api.aladhan.com).
 * Requires NO API key/secret. Gracefully fails on network errors, 429 rate limits, or timeouts
 * so callers seamlessly retain offline cached/astronomical data.
 */
class AlAdhanApiPrayerProvider : PrayerTimeProvider {
    override val providerName: String = "AlAdhan API"

    override suspend fun fetchMonthTimetable(
        locationId: String,
        year: Int,
        month: Int,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        prefs: PrayerCalcPrefsEntity
    ): Result<List<CachedPrayerDayEntity>> = runCatching {
        val method = CalculationMethod.fromId(prefs.methodId)
        val school = AsrSchool.fromId(prefs.asrSchoolId)
        val tune = listOf(
            0, prefs.offsetFajrMin, prefs.offsetSunriseMin, prefs.offsetDhuhrMin,
            prefs.offsetAsrMin, prefs.offsetMaghribMin, 0, prefs.offsetIshaMin, 0
        ).joinToString(",")
        val urlStr =
            "https://api.aladhan.com/v1/calendar/$year/$month?latitude=$latitude&longitude=$longitude" +
                "&method=${method.alAdhanMethodCode}&school=${school.alAdhanSchoolCode}&tune=$tune"
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            if (code == 429) error("AlAdhan API rate limited (HTTP 429). Using cached offline timetable.")
            if (code !in 200..299) error("AlAdhan API unavailable (HTTP $code).")
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(body)
            val data = json.getJSONArray("data")
            val now = System.currentTimeMillis()
            val list = ArrayList<CachedPrayerDayEntity>(data.length())
            for (i in 0 until data.length()) {
                val item = data.getJSONObject(i)
                val timings = item.getJSONObject("timings")
                val gDate = item.getJSONObject("date").getJSONObject("gregorian").getString("date") // DD-MM-YYYY
                val parts = gDate.split("-")
                val iso = if (parts.size == 3) "${parts[2]}-${parts[1]}-${parts[0]}" else gDate
                list.add(
                    CachedPrayerDayEntity(
                        cacheKey = "$locationId|$iso|${method.id}|${school.id}",
                        locationId = locationId,
                        dateIso = iso,
                        methodId = method.id,
                        asrSchoolId = school.id,
                        imsak = timings.getString("Imsak").substringBefore(" "),
                        fajr = timings.getString("Fajr").substringBefore(" "),
                        sunrise = timings.getString("Sunrise").substringBefore(" "),
                        dhuhr = timings.getString("Dhuhr").substringBefore(" "),
                        asr = timings.getString("Asr").substringBefore(" "),
                        maghrib = timings.getString("Maghrib").substringBefore(" "),
                        isha = timings.getString("Isha").substringBefore(" "),
                        midnight = timings.getString("Midnight").substringBefore(" "),
                        sourceLabel = "AlAdhan API (${method.id} · ${school.id})",
                        isVerifiedAuthority = false,
                        lastUpdatedAt = now
                    )
                )
            }
            list
        } finally {
            conn.disconnect()
        }
    }
}
