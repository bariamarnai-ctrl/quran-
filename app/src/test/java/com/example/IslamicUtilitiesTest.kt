package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.core.AppBranding
import com.example.data.local.db.AlQuranDatabase
import com.example.utilities.data.CachedPrayerDayEntity
import com.example.utilities.data.HijriOfficialOverrideEntity
import com.example.utilities.data.PrayerCalcPrefsEntity
import com.example.utilities.data.UtilitiesRepository
import com.example.utilities.domain.AsrSchool
import com.example.utilities.domain.CalculationMethod
import com.example.utilities.domain.DefaultCities
import com.example.utilities.domain.HijriCalendarEngine
import com.example.utilities.domain.PrayerTimeEngine
import com.example.utilities.domain.PrayerTimeProvider
import com.example.utilities.domain.QiblaCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IslamicUtilitiesTest {

    @Test
    fun hijriRoundTripConversion_andMonthBoundaries_areConsistent() {
        val sampleDates = listOf(
            Triple(2025, 3, 1),
            Triple(2026, 2, 18),
            Triple(2026, 12, 29),
            Triple(2027, 1, 1)
        )
        for ((y, m, d) in sampleDates) {
            val jdn = HijriCalendarEngine.gregorianToJdn(y, m, d)
            val back = HijriCalendarEngine.jdnToGregorian(jdn)
            assertEquals("Gregorian round-trip failed for $y-$m-$d", Triple(y, m, d), back)

            val (hY, hM, hD) = HijriCalendarEngine.jdnToHijri(jdn)
            val hijriJdn = HijriCalendarEngine.hijriToJdn(hY, hM, hD)
            assertEquals("Hijri round-trip failed for $hY-$hM-$hD", jdn, hijriJdn)
        }

        // Verify EVERY day across a full 30-year tabular Hijri cycle (10,631 days)
        val cycleStart = HijriCalendarEngine.hijriToJdn(1440, 1, 1)
        for (offset in 0L until 10_631L) {
            val jdn = cycleStart + offset
            val (hY, hM, hD) = HijriCalendarEngine.jdnToHijri(jdn)
            assertEquals("Cycle round-trip failed at $hY-$hM-$hD", jdn, HijriCalendarEngine.hijriToJdn(hY, hM, hD))
        }

        // Odd months have 30 days, even months 29 except Dhul-Hijjah in leap year
        assertEquals(30, HijriCalendarEngine.calculatedMonthLength(1447, 1))
        assertEquals(29, HijriCalendarEngine.calculatedMonthLength(1447, 2))
        assertEquals(30, HijriCalendarEngine.calculatedMonthLength(1447, 9))
        val leapYear = (1440..1470).first { HijriCalendarEngine.isHijriLeapYear(it) }
        val nonLeapYear = (1440..1470).first { !HijriCalendarEngine.isHijriLeapYear(it) }
        assertEquals(30, HijriCalendarEngine.calculatedMonthLength(leapYear, 12))
        assertEquals(29, HijriCalendarEngine.calculatedMonthLength(nonLeapYear, 12))

        // Stepping across year boundary
        assertEquals(1448 to 1, HijriCalendarEngine.stepHijriMonth(1447, 12, 1))
        assertEquals(1447 to 12, HijriCalendarEngine.stepHijriMonth(1448, 1, -1))
    }

    @Test
    fun hijriAdjustmentAndOfficialOverride_behaveAccuratelyAndHonestly() {
        val base = HijriCalendarEngine.gregorianToHijri(2026, 3, 20, adjustmentDays = 0)
        val minusOne = HijriCalendarEngine.gregorianToHijri(2026, 3, 20, adjustmentDays = -1)
        val plusOne = HijriCalendarEngine.gregorianToHijri(2026, 3, 20, adjustmentDays = 1)

        assertFalse(base.isOfficialOverride)
        assertEquals(
            HijriCalendarEngine.hijriToJdn(base.year, base.month, base.day) - 1L,
            HijriCalendarEngine.hijriToJdn(minusOne.year, minusOne.month, minusOne.day)
        )
        assertEquals(
            HijriCalendarEngine.hijriToJdn(base.year, base.month, base.day) + 1L,
            HijriCalendarEngine.hijriToJdn(plusOne.year, plusOne.month, plusOne.day)
        )

        val override = HijriOfficialOverrideEntity(
            monthKey = "1447-10",
            hijriYear = 1447,
            hijriMonth = 10,
            gregorianStartIso = "2026-03-21",
            authorityNote = "User-recorded local moon sighting"
        )
        val overriddenDay1 = HijriCalendarEngine.gregorianToHijri(
            year = 2026,
            month = 3,
            day = 21,
            adjustmentDays = -1,
            overrides = listOf(override)
        )
        assertTrue(overriddenDay1.isOfficialOverride)
        assertEquals(1447, overriddenDay1.year)
        assertEquals(10, overriddenDay1.month)
        assertEquals(1, overriddenDay1.day)
        assertEquals("User-recorded local moon sighting", overriddenDay1.authorityNote)

        val overriddenDay5 = HijriCalendarEngine.gregorianToHijri(2026, 3, 25, overrides = listOf(override))
        assertTrue(overriddenDay5.isOfficialOverride)
        assertEquals(5, overriddenDay5.day)
    }

    @Test
    fun hijriMonthsAndEvents_coverAll12LanguagesMawlidToggleAndLaylatAlQadr() {
        assertEquals(12, HijriCalendarEngine.months.size)
        HijriCalendarEngine.months.forEachIndexed { idx, info ->
            assertEquals(idx + 1, info.number)
            assertTrue(info.nameBn.isNotBlank())
            assertTrue(info.nameAr.isNotBlank())
            assertTrue(info.nameEn.isNotBlank())
        }

        val qadrEvents = HijriCalendarEngine.allEvents.filter { it.id.startsWith("qadr_") }
        assertEquals(5, qadrEvents.size)
        assertTrue("Laylat al-Qadr must be marked as possible observance period", qadrEvents.all { it.isPossibleObservancePeriod })

        val rabiWithMawlid = HijriCalendarEngine.buildHijriMonthCells(1448, 3, showMawlid = true)
        val rabiWithoutMawlid = HijriCalendarEngine.buildHijriMonthCells(1448, 3, showMawlid = false)
        assertTrue(rabiWithMawlid.any { cell -> cell.events.any { it.isMawlid } })
        assertFalse(rabiWithoutMawlid.any { cell -> cell.events.any { it.isMawlid } })
    }

    @Test
    fun prayerTimes_dhakaDefaults_hanafiAsrIsLaterThanShafiAndOrderIsValid() {
        val dhaka = DefaultCities.presets.first { it.id == "bd_dhaka" }
        assertTrue(dhaka.isSelected)
        assertEquals("Asia/Dhaka", dhaka.timeZoneId)
        val defaultPrefs = PrayerCalcPrefsEntity()
        assertEquals("KARACHI", defaultPrefs.methodId)
        assertEquals("HANAFI", defaultPrefs.asrSchoolId)

        val hanafi = PrayerTimeEngine.calculateDay(
            year = 2026, month = 6, day = 15,
            latitude = dhaka.latitude, longitude = dhaka.longitude, timeZoneId = dhaka.timeZoneId,
            method = CalculationMethod.KARACHI, asrSchool = AsrSchool.HANAFI
        )
        val shafi = PrayerTimeEngine.calculateDay(
            year = 2026, month = 6, day = 15,
            latitude = dhaka.latitude, longitude = dhaka.longitude, timeZoneId = dhaka.timeZoneId,
            method = CalculationMethod.KARACHI, asrSchool = AsrSchool.SHAFI
        )

        val f = PrayerTimeEngine.parseMinutes(hanafi.fajr)
        val sr = PrayerTimeEngine.parseMinutes(hanafi.sunrise)
        val dh = PrayerTimeEngine.parseMinutes(hanafi.dhuhr)
        val asrH = PrayerTimeEngine.parseMinutes(hanafi.asr)
        val asrS = PrayerTimeEngine.parseMinutes(shafi.asr)
        val mg = PrayerTimeEngine.parseMinutes(hanafi.maghrib)
        val ish = PrayerTimeEngine.parseMinutes(hanafi.isha)

        assertTrue("Chronological order broken: $hanafi", f < sr && sr < dh && dh < asrS && asrS < asrH && asrH < mg && mg < ish)
        assertTrue("Hanafi Asr ($asrH) must be later than Shafi Asr ($asrS)", asrH > asrS)
    }

    @Test
    fun prayerTimes_minuteOffsets_shiftTimesAccurately() {
        val base = PrayerTimeEngine.calculateDay(2026, 4, 10, 23.8103, 90.4125, "Asia/Dhaka")
        val adjusted = PrayerTimeEngine.calculateDay(
            2026, 4, 10, 23.8103, 90.4125, "Asia/Dhaka",
            offsetFajrMin = 5,
            offsetMaghribMin = -3
        )
        assertEquals(PrayerTimeEngine.parseMinutes(base.fajr) + 5, PrayerTimeEngine.parseMinutes(adjusted.fajr))
        assertEquals(PrayerTimeEngine.parseMinutes(base.maghrib) - 3, PrayerTimeEngine.parseMinutes(adjusted.maghrib))
    }

    @Test
    fun nextPrayer_crossingMidnight_targetsTomorrowFajr() {
        val today = PrayerTimeEngine.calculateDay(2026, 12, 29, 23.8103, 90.4125, "Asia/Dhaka")
        val tomorrow = PrayerTimeEngine.calculateDay(2026, 12, 30, 23.8103, 90.4125, "Asia/Dhaka")

        val lateNight = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.DECEMBER, 29, 23, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val status = PrayerTimeEngine.resolveCurrentAndNextPrayer(today, tomorrow.fajr, lateNight, "Asia/Dhaka")
        assertEquals("isha", status.currentPrayerKey)
        assertEquals("fajr", status.nextPrayerKey)
        assertTrue(status.isNextTomorrow)
        assertEquals(tomorrow.fajr, status.nextTimeLabel)
        assertTrue("Remaining millis must be positive across midnight", status.remainingMillis > 0L)
        assertTrue(status.remainingMillis < 8 * 3_600_000L)
        assertEquals(8, PrayerTimeEngine.formatCountdown(status.remainingMillis).length)
    }

    @Test
    fun prayerTimes_timezoneAndDstShift_appliesProperlyForLondon() {
        val winter = PrayerTimeEngine.calculateDay(
            2026, 1, 15, 51.5074, -0.1278, "Europe/London",
            method = CalculationMethod.MWL, asrSchool = AsrSchool.SHAFI
        )
        val summer = PrayerTimeEngine.calculateDay(
            2026, 7, 15, 51.5074, -0.1278, "Europe/London",
            method = CalculationMethod.MWL, asrSchool = AsrSchool.SHAFI
        )
        val winterDhuhr = PrayerTimeEngine.parseMinutes(winter.dhuhr)
        val summerDhuhr = PrayerTimeEngine.parseMinutes(summer.dhuhr)
        // London GMT solar noon ~12:10, BST solar noon ~13:06 (~56 min DST jump)
        assertTrue("London winter Dhuhr expected around 12:10, got ${winter.dhuhr}", winterDhuhr in 720..745)
        assertTrue("London summer Dhuhr expected around 13:06, got ${summer.dhuhr}", summerDhuhr in 775..800)
    }

    @Test
    fun qiblaCalculator_knownCoordinates_declinationAndNormalization() {
        val dhakaBearing = QiblaCalculator.bearingToKaabaDegrees(23.8103, 90.4125)
        assertTrue("Dhaka Qibla should be ~277.6°, got $dhakaBearing", dhakaBearing in 275.0..280.0)
        assertEquals("W", QiblaCalculator.cardinalDirection(dhakaBearing).first)

        val londonBearing = QiblaCalculator.bearingToKaabaDegrees(51.5074, -0.1278)
        assertTrue("London Qibla should be ~118.9°, got $londonBearing", londonBearing in 116.0..122.0)

        val nycBearing = QiblaCalculator.bearingToKaabaDegrees(40.7128, -74.0060)
        assertTrue("New York Qibla should be ~58.5°, got $nycBearing", nycBearing in 56.0..61.0)

        val kaabaDistance = QiblaCalculator.distanceToKaabaKm(QiblaCalculator.KAABA_LATITUDE, QiblaCalculator.KAABA_LONGITUDE)
        assertEquals(0.0, kaabaDistance, 0.05)

        val dhakaDistance = QiblaCalculator.distanceToKaabaKm(23.8103, 90.4125)
        assertTrue("Dhaka to Kaaba should be ~5160 km, got $dhakaDistance", dhakaDistance in 5050.0..5300.0)

        // Declination & angle wrap-around normalization
        assertEquals(5.0, QiblaCalculator.applyMagneticDeclination(358.0, 7.0), 0.001)
        assertEquals(350.0, QiblaCalculator.relativeQiblaAngle(10.0, 20.0), 0.001)
    }

    @Test
    fun roomMigration2to3_createsAllUtilityTablesWithoutDroppingExistingData() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_2_3_test.db"
        context.deleteDatabase(dbName)

        // Create a v2 database snapshot with a mock pre-existing bookmark row
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(2) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS `bookmarks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `surahNumber` INTEGER NOT NULL, `ayahNumber` INTEGER NOT NULL)")
                    db.execSQL("INSERT INTO `bookmarks` (`surahNumber`, `ayahNumber`) VALUES (2, 255)")
                }
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()
        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val db = helper.writableDatabase
        AlQuranDatabase.MIGRATION_2_3.migrate(db)

        // Verify pre-existing v2 data survived
        db.query("SELECT surahNumber, ayahNumber FROM bookmarks").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(2, c.getInt(0))
            assertEquals(255, c.getInt(1))
        }

        // Verify all 6 new tables exist
        val expectedTables = listOf(
            "saved_locations",
            "cached_prayer_times",
            "hijri_official_overrides",
            "prayer_notification_prefs",
            "prayer_calc_prefs",
            "islamic_calendar_cache"
        )
        expectedTables.forEach { table ->
            db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { c ->
                assertTrue("Expected migrated table $table to exist", c.moveToFirst())
            }
        }
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun repositoryOfflineFallback_cachesAstronomicalTimetableWhenRemoteFails() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AlQuranDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        val failingRemote = object : PrayerTimeProvider {
            override val providerName: String = "Simulated Offline API"
            override suspend fun fetchMonthTimetable(
                locationId: String,
                year: Int,
                month: Int,
                latitude: Double,
                longitude: Double,
                timeZoneId: String,
                prefs: PrayerCalcPrefsEntity
            ): Result<List<CachedPrayerDayEntity>> = Result.failure(IllegalStateException("HTTP 429 rate limit"))
        }

        val repo = UtilitiesRepository(
            dao = db.utilitiesDao(),
            remoteProvider = failingRemote
        )
        repo.ensureDefaultsSeeded()
        val dhaka = db.utilitiesDao().getSelectedLocation()
        assertNotNull(dhaka)
        val prefs = PrayerCalcPrefsEntity()

        val msg = repo.ensureAndRefreshMonth(dhaka!!, 2026, 2, prefs, tryRemoteApi = true)
        assertTrue("Expected honest fallback message, got: $msg", msg.contains("Remote sync failed") && msg.contains("offline"))

        val cached = repo.observeMonthTimetable(dhaka.id, 2026, 2, prefs.methodId, prefs.asrSchoolId).first()
        assertEquals(28, cached.size)
        assertFalse(cached.first().isVerifiedAuthority)
        db.close()
    }

    @Test
    fun brandingConstants_remainUnchangedAfterStage27() {
        assertEquals("AL-QURAN DIGITAL", AppBranding.OFFICIAL_APP_NAME)
        assertEquals("IQRAFUL", AppBranding.BRAND_NAME)
        assertEquals("Powered by IQRAFUL", AppBranding.POWERED_BY_TEXT)
        assertEquals("MD Arif Bin Younus", AppBranding.DEVELOPER_NAME)
    }
}
