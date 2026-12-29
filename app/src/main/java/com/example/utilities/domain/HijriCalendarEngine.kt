package com.example.utilities.domain

import com.example.utilities.data.HijriOfficialOverrideEntity
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.floor

data class HijriMonthInfo(
    val number: Int, // 1..12
    val nameBn: String,
    val nameAr: String,
    val nameEn: String
)

data class IslamicEventInfo(
    val id: String,
    val hijriMonth: Int,
    val hijriDay: Int,
    val titleBn: String,
    val titleEn: String,
    val descriptionBn: String,
    val isPossibleObservancePeriod: Boolean = false,
    val isMawlid: Boolean = false
)

data class HijriDateInfo(
    val year: Int,
    val month: Int,
    val day: Int,
    val gregorianIso: String,
    val isOfficialOverride: Boolean = false,
    val adjustmentDays: Int = 0,
    val authorityNote: String? = null
) {
    val monthInfo: HijriMonthInfo get() = HijriCalendarEngine.months[(month - 1).coerceIn(0, 11)]
    val formattedEn: String get() = "$day ${monthInfo.nameEn} $year AH"
    val formattedBn: String get() = "$day ${monthInfo.nameBn} $year হিজরি"
}

data class CalendarDayCell(
    val hijri: HijriDateInfo,
    val gregorianYear: Int,
    val gregorianMonth: Int, // 1..12
    val gregorianDay: Int,
    val events: List<IslamicEventInfo>,
    val isToday: Boolean
)

/**
 * Pure Kotlin API 24+ safe Hijri <-> Gregorian converter using Julian Day Numbers
 * (Kuwaiti / Tabular Islamic arithmetic) with configurable moon-sighting adjustment
 * (-1, 0, +1) and explicit official-announcement overrides.
 *
 * Honesty Rule:
 * - Calculated dates are NEVER labeled as official Bangladesh Moon Sighting Committee announcements.
 */
object HijriCalendarEngine {

    val months: List<HijriMonthInfo> = listOf(
        HijriMonthInfo(1, "মুহাররম", "مُحَرَّم", "Muharram"),
        HijriMonthInfo(2, "সফর", "صَفَر", "Safar"),
        HijriMonthInfo(3, "রবিউল আউয়াল", "رَبِيعُ الْأَوَّل", "Rabi' al-Awwal"),
        HijriMonthInfo(4, "রবিউস সানি", "رَبِيعُ الثَّانِي", "Rabi' al-Thani"),
        HijriMonthInfo(5, "জুমাদাল উলা", "جُمَادَىٰ الْأُولَىٰ", "Jumada al-Ula"),
        HijriMonthInfo(6, "জুমাদাল উখরা", "جُمَادَىٰ الْآخِرَةِ", "Jumada al-Thani"),
        HijriMonthInfo(7, "রজব", "رَجَب", "Rajab"),
        HijriMonthInfo(8, "শা'বান", "شَعْبَان", "Sha'ban"),
        HijriMonthInfo(9, "রমজান", "رَمَضَان", "Ramadan"),
        HijriMonthInfo(10, "শাওয়াল", "شَوَّال", "Shawwal"),
        HijriMonthInfo(11, "জিলকদ", "ذُو الْقَعْدَةِ", "Dhul-Qa'dah"),
        HijriMonthInfo(12, "জিলহজ", "ذُو الْحِجَّةِ", "Dhul-Hijjah")
    )

    val allEvents: List<IslamicEventInfo> = listOf(
        IslamicEventInfo(
            "new_year", 1, 1, "ইসলামি নববর্ষ", "Islamic New Year",
            "হিজরি বর্ষপঞ্জির প্রথম দিন (মুহাররম ১)।"
        ),
        IslamicEventInfo(
            "ashura", 1, 10, "আশুরা", "Day of Ashura",
            "মুহাররমের ১০ তারিখ — নফল রোজার জন্য বিশেষ মর্যাদাপূর্ণ দিন।"
        ),
        IslamicEventInfo(
            "mawlid", 3, 12, "ঈদে মিলাদুন্নবী (সীরাত/মাওলিদ)", "Mawlid an-Nabi",
            "প্রচলিতভাবে রবিউল আউয়াল ১২ তারিখ হিসেবে পরিচিত (প্রদর্শনযোগ্য/লুকানো সেটিংস থেকে পরিবর্তনযোগ্য)।",
            isMawlid = true
        ),
        IslamicEventInfo(
            "ramadan_start", 9, 1, "পবিত্র রমজান শুরু", "Start of Ramadan",
            "সিয়াম সাধনার মাস। স্থানীয় চাঁদ দেখার ঘোষণার ওপর ভিত্তি করে তারিখ ভিন্ন হতে পারে।"
        ),
        IslamicEventInfo(
            "qadr_21", 9, 21, "সম্ভাব্য লাইলাতুল কদর (২১তম রাত)", "Possible Laylat al-Qadr (Night 21)",
            "রমজানের শেষ দশকের বিজোড় রাত — নিশ্চিত নির্দিষ্ট তারিখ নয়, সম্ভাব্য ইবাদতের রাত।",
            isPossibleObservancePeriod = true
        ),
        IslamicEventInfo(
            "qadr_23", 9, 23, "সম্ভাব্য লাইলাতুল কদর (২৩তম রাত)", "Possible Laylat al-Qadr (Night 23)",
            "রমজানের শেষ দশকের বিজোড় রাত — নিশ্চিত নির্দিষ্ট তারিখ নয়, সম্ভাব্য ইবাদতের রাত।",
            isPossibleObservancePeriod = true
        ),
        IslamicEventInfo(
            "qadr_25", 9, 25, "সম্ভাব্য লাইলাতুল কদর (২৫তম রাত)", "Possible Laylat al-Qadr (Night 25)",
            "রমজানের শেষ দশকের বিজোড় রাত — নিশ্চিত নির্দিষ্ট তারিখ নয়, সম্ভাব্য ইবাদতের রাত।",
            isPossibleObservancePeriod = true
        ),
        IslamicEventInfo(
            "qadr_27", 9, 27, "সম্ভাব্য লাইলাতুল কদর (২৭তম রাত)", "Possible Laylat al-Qadr (Night 27)",
            "রমজানের শেষ দশকের বিজোড় রাত — নিশ্চিত নির্দিষ্ট তারিখ নয়, সম্ভাব্য ইবাদতের রাত।",
            isPossibleObservancePeriod = true
        ),
        IslamicEventInfo(
            "qadr_29", 9, 29, "সম্ভাব্য লাইলাতুল কদর (২৯তম রাত)", "Possible Laylat al-Qadr (Night 29)",
            "রমজানের শেষ দশকের বিজোড় রাত — নিশ্চিত নির্দিষ্ট তারিখ নয়, সম্ভাব্য ইবাদতের রাত।",
            isPossibleObservancePeriod = true
        ),
        IslamicEventInfo(
            "eid_fitr", 10, 1, "ঈদুল ফিতর", "Eid al-Fitr",
            "শাওয়ালের চাঁদ দেখার ভিত্তিতে উদযাপিত আনন্দ উৎসব।"
        ),
        IslamicEventInfo(
            "arafah", 12, 9, "আরাফাহ দিবস", "Day of Arafah",
            "জিলহজের ৯ তারিখ — হাজিদের জন্য আরাফাহর দিন এবং অন্যদের জন্য নফল রোজা।"
        ),
        IslamicEventInfo(
            "eid_adha", 12, 10, "ঈদুল আজহা", "Eid al-Adha",
            "জিলহজের ১০ তারিখ — কুরবানির ঈদ।"
        )
    )

    fun gregorianToJdn(year: Int, month: Int, day: Int): Long {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day.toLong() + (153 * m + 2) / 5 + 365L * y + y / 4 - y / 100 + y / 400 - 32045
    }

    fun jdnToGregorian(jdn: Long): Triple<Int, Int, Int> {
        val a = jdn + 32044
        val b = (4 * a + 3) / 146097
        val c = a - (146097 * b) / 4
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = (e - (153 * m + 2) / 5 + 1).toInt()
        val month = (m + 3 - 12 * (m / 10)).toInt()
        val year = (100 * b + d - 4800 + (m / 10)).toInt()
        return Triple(year, month, day)
    }

    fun hijriToJdn(hijriYear: Int, hijriMonth: Int, hijriDay: Int): Long {
        return ((11L * hijriYear + 3L) / 30L) +
            354L * hijriYear +
            30L * hijriMonth -
            ((hijriMonth - 1L) / 2L) +
            hijriDay.toLong() +
            1948440L -
            385L
    }

    fun jdnToHijri(jdn: Long): Triple<Int, Int, Int> {
        val l = jdn - 1948440L + 10632L
        val n = ((l - 1) / 10631L)
        val l2 = l - 10631L * n + 354L
        val j = ((10985L - l2) / 5316L) * ((50L * l2) / 17719L) + (l2 / 5670L) * ((43L * l2) / 15238L)
        val l3 = l2 - ((30L - j) / 15L) * ((17719L * j) / 50L) - (j / 16L) * ((15238L * j) / 43L) + 29L
        val month = ((24L * l3) / 709L).toInt()
        val day = (l3 - (709L * month) / 24L).toInt()
        val year = (30L * n + j - 30L).toInt()
        return Triple(year, month, day)
    }

    fun isHijriLeapYear(year: Int): Boolean {
        return ((11 * year + 14) % 30) < 11
    }

    fun calculatedMonthLength(hijriYear: Int, hijriMonth: Int): Int {
        return when {
            hijriMonth % 2 == 1 -> 30
            hijriMonth == 12 && isHijriLeapYear(hijriYear) -> 30
            else -> 29
        }
    }

    fun gregorianToHijri(
        year: Int,
        month: Int,
        day: Int,
        adjustmentDays: Int = 0,
        overrides: List<HijriOfficialOverrideEntity> = emptyList()
    ): HijriDateInfo {
        val adj = adjustmentDays.coerceIn(-1, 1)
        val gJdn = gregorianToJdn(year, month, day)
        val gIso = formatIso(year, month, day)

        // Check if an official announcement override covers this Gregorian date (day 1..30)
        for (ov in overrides.sortedByDescending { parseIsoToJdn(it.gregorianStartIso) ?: 0L }) {
            val startJdn = parseIsoToJdn(ov.gregorianStartIso) ?: continue
            val delta = gJdn - startJdn
            if (delta in 0L..29L) {
                return HijriDateInfo(
                    year = ov.hijriYear,
                    month = ov.hijriMonth,
                    day = (delta + 1).toInt(),
                    gregorianIso = gIso,
                    isOfficialOverride = true,
                    adjustmentDays = adj,
                    authorityNote = ov.authorityNote
                )
            }
        }

        val (hY, hM, hD) = jdnToHijri(gJdn + adj)
        return HijriDateInfo(
            year = hY,
            month = hM,
            day = hD,
            gregorianIso = gIso,
            isOfficialOverride = false,
            adjustmentDays = adj,
            authorityNote = null
        )
    }

    fun buildHijriMonthCells(
        hijriYear: Int,
        hijriMonth: Int,
        adjustmentDays: Int = 0,
        overrides: List<HijriOfficialOverrideEntity> = emptyList(),
        showMawlid: Boolean = true,
        timeZoneId: String = "Asia/Dhaka",
        todayMillis: Long = System.currentTimeMillis()
    ): List<CalendarDayCell> {
        val adj = adjustmentDays.coerceIn(-1, 1)
        val overrideKey = "$hijriYear-$hijriMonth"
        val matchingOverride = overrides.firstOrNull { it.monthKey == overrideKey }
        val startJdn = matchingOverride?.let { parseIsoToJdn(it.gregorianStartIso) }
            ?: (hijriToJdn(hijriYear, hijriMonth, 1) - adj)

        val length = calculatedMonthLength(hijriYear, hijriMonth)
        val todayCal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            timeInMillis = todayMillis
        }
        val todayIso = formatIso(
            todayCal.get(Calendar.YEAR),
            todayCal.get(Calendar.MONTH) + 1,
            todayCal.get(Calendar.DAY_OF_MONTH)
        )

        return (1..length).map { hDay ->
            val cellJdn = startJdn + (hDay - 1)
            val (gY, gM, gD) = jdnToGregorian(cellJdn)
            val iso = formatIso(gY, gM, gD)
            val events = allEvents.filter {
                it.hijriMonth == hijriMonth && it.hijriDay == hDay && (showMawlid || !it.isMawlid)
            }
            CalendarDayCell(
                hijri = HijriDateInfo(
                    year = hijriYear,
                    month = hijriMonth,
                    day = hDay,
                    gregorianIso = iso,
                    isOfficialOverride = matchingOverride != null,
                    adjustmentDays = adj,
                    authorityNote = matchingOverride?.authorityNote
                ),
                gregorianYear = gY,
                gregorianMonth = gM,
                gregorianDay = gD,
                events = events,
                isToday = iso == todayIso
            )
        }
    }

    fun stepHijriMonth(year: Int, month: Int, delta: Int): Pair<Int, Int> {
        var totalMonths = (year * 12) + (month - 1) + delta
        if (totalMonths < 12) totalMonths = 12
        val newYear = totalMonths / 12
        val newMonth = (totalMonths % 12) + 1
        return newYear to newMonth
    }

    fun formatIso(year: Int, month: Int, day: Int): String =
        "%04d-%02d-%02d".format(year, month, day)

    fun parseIsoToJdn(iso: String): Long? {
        val parts = iso.trim().split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        return gregorianToJdn(y, m, d)
    }

    fun parseIsoTriple(iso: String): Triple<Int, Int, Int>? {
        val parts = iso.trim().split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        return Triple(y, m, d)
    }
}
