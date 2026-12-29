package com.example.utilities.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.components.AdaptiveContentContainer
import com.example.ui.components.IqrafulBrandingFooter
import com.example.ui.components.ThemedHeroBanner
import com.example.ui.theme.LocalBrandTokens
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.utilities.data.CachedPrayerDayEntity
import com.example.utilities.data.HijriOfficialOverrideEntity
import com.example.utilities.data.PrayerCalcPrefsEntity
import com.example.utilities.data.PrayerNotificationPrefsEntity
import com.example.utilities.data.SavedLocationEntity
import com.example.utilities.domain.AsrSchool
import com.example.utilities.domain.CalculationMethod
import com.example.utilities.domain.DailyPrayerTimes
import com.example.utilities.domain.HijriCalendarEngine
import com.example.utilities.domain.PrayerTimeEngine
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PrayerTimesScreen(
    locations: List<SavedLocationEntity>,
    selectedLocation: SavedLocationEntity,
    calcPrefs: PrayerCalcPrefsEntity,
    notificationPrefs: PrayerNotificationPrefsEntity,
    hijriOverrides: List<HijriOfficialOverrideEntity>,
    monthTimetable: List<CachedPrayerDayEntity>,
    isSyncing: Boolean,
    onSelectLocation: (String) -> Unit,
    onRequestGpsFix: () -> Unit,
    onAddCustomCity: (name: String, country: String, lat: Double, lon: Double, tzId: String) -> Unit,
    onUpdateCalcPrefs: (PrayerCalcPrefsEntity) -> Unit,
    onUpdateNotificationPrefs: (PrayerNotificationPrefsEntity) -> Unit,
    onSyncRemote: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalBrandTokens.current
    var activeTab by rememberSaveable { mutableIntStateOf(0) } // 0=Today, 1=Monthly
    var showLocationSheet by rememberSaveable { mutableStateOf(false) }
    var showSettingsSheet by rememberSaveable { mutableStateOf(false) }
    var showNotifSheet by rememberSaveable { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val tz = remember(selectedLocation.timeZoneId) { TimeZone.getTimeZone(selectedLocation.timeZoneId) }
    val todayCal = remember(nowMillis / 60_000L, tz) {
        Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
    }
    val todayIso = HijriCalendarEngine.formatIso(
        todayCal.get(Calendar.YEAR),
        todayCal.get(Calendar.MONTH) + 1,
        todayCal.get(Calendar.DAY_OF_MONTH)
    )
    val todayHijri = remember(todayIso, calcPrefs.hijriAdjustmentDays, hijriOverrides) {
        HijriCalendarEngine.gregorianToHijri(
            todayCal.get(Calendar.YEAR),
            todayCal.get(Calendar.MONTH) + 1,
            todayCal.get(Calendar.DAY_OF_MONTH),
            calcPrefs.hijriAdjustmentDays,
            hijriOverrides
        )
    }

    val cachedToday = remember(monthTimetable, todayIso) { monthTimetable.firstOrNull { it.dateIso == todayIso } }
    val todayTimes = remember(cachedToday, selectedLocation, calcPrefs, todayIso) {
        if (cachedToday != null) {
            DailyPrayerTimes(
                dateIso = cachedToday.dateIso,
                imsak = cachedToday.imsak,
                fajr = cachedToday.fajr,
                sunrise = cachedToday.sunrise,
                dhuhr = cachedToday.dhuhr,
                asr = cachedToday.asr,
                maghrib = cachedToday.maghrib,
                isha = cachedToday.isha,
                midnight = cachedToday.midnight,
                sourceLabel = cachedToday.sourceLabel,
                lastUpdatedAt = cachedToday.lastUpdatedAt
            )
        } else {
            PrayerTimeEngine.calculateDay(
                todayCal.get(Calendar.YEAR), todayCal.get(Calendar.MONTH) + 1, todayCal.get(Calendar.DAY_OF_MONTH),
                selectedLocation.latitude, selectedLocation.longitude, selectedLocation.timeZoneId,
                CalculationMethod.fromId(calcPrefs.methodId), AsrSchool.fromId(calcPrefs.asrSchoolId),
                calcPrefs.offsetFajrMin, calcPrefs.offsetSunriseMin, calcPrefs.offsetDhuhrMin,
                calcPrefs.offsetAsrMin, calcPrefs.offsetMaghribMin, calcPrefs.offsetIshaMin
            )
        }
    }

    val tomorrowFajr = remember(todayIso, selectedLocation, calcPrefs) {
        val tCal = Calendar.getInstance(tz).apply {
            timeInMillis = todayCal.timeInMillis
            add(Calendar.DAY_OF_YEAR, 1)
        }
        PrayerTimeEngine.calculateDay(
            tCal.get(Calendar.YEAR), tCal.get(Calendar.MONTH) + 1, tCal.get(Calendar.DAY_OF_MONTH),
            selectedLocation.latitude, selectedLocation.longitude, selectedLocation.timeZoneId,
            CalculationMethod.fromId(calcPrefs.methodId), AsrSchool.fromId(calcPrefs.asrSchoolId),
            calcPrefs.offsetFajrMin, calcPrefs.offsetSunriseMin, calcPrefs.offsetDhuhrMin,
            calcPrefs.offsetAsrMin, calcPrefs.offsetMaghribMin, calcPrefs.offsetIshaMin
        ).fajr
    }

    val nextStatus = remember(todayTimes, tomorrowFajr, nowMillis, selectedLocation.timeZoneId) {
        PrayerTimeEngine.resolveCurrentAndNextPrayer(todayTimes, tomorrowFajr, nowMillis, selectedLocation.timeZoneId)
    }
    val updatedLabel = remember(todayTimes.lastUpdatedAt) {
        SimpleDateFormat("dd MMM, HH:mm", Locale.US).format(Date(todayTimes.lastUpdatedAt))
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onUpdateNotificationPrefs(notificationPrefs.copy(enabled = true))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "নামাজের সময়সূচি",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Prayer Times · ${selectedLocation.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showNotifSheet = true }, modifier = Modifier.testTag("prayer_notif_button")) {
                        Icon(Icons.Outlined.NotificationsActive, contentDescription = "Prayer notifications")
                    }
                    IconButton(onClick = { showSettingsSheet = true }, modifier = Modifier.testTag("prayer_settings_button")) {
                        Icon(Icons.Outlined.Tune, contentDescription = "Calculation settings")
                    }
                    IconButton(onClick = onSyncRemote, enabled = !isSyncing, modifier = Modifier.testTag("prayer_sync_button")) {
                        Icon(Icons.Outlined.CloudSync, contentDescription = "Sync timetable from AlAdhan API")
                    }
                }
            )
        }
    ) { innerPadding ->
        AdaptiveContentContainer(modifier = Modifier.padding(innerPadding)) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .testTag("prayer_times_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (isSyncing) {
                    item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                }

                // Hero Live Countdown Card
                item {
                    ThemedHeroBanner(height = 198.dp) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier.clickable { showLocationSheet = true }.testTag("prayer_location_chip"),
                                    shape = RoundedCornerShape(50),
                                    color = tokens.goldSoftContainer.copy(alpha = 0.85f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurface)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(selectedLocation.name, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                                Text(todayHijri.formattedEn, style = MaterialTheme.typography.labelSmall, color = tokens.heroContent.copy(alpha = 0.85f))
                            }
                            Column {
                                Text(
                                    text = "পরবর্তী নামাজ: ${nextStatus.nextNameBn} (${nextStatus.nextNameEn})${if (nextStatus.isNextTomorrow) " · আগামীকাল" else ""}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                    color = tokens.heroContent.copy(alpha = 0.9f)
                                )
                                Text(
                                    text = "${nextStatus.nextTimeLabel}  ·  ${PrayerTimeEngine.formatCountdown(nextStatus.remainingMillis)}",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (tokens.isPremiumIslamic) tokens.goldAccent else tokens.heroContent
                                )
                                Text(
                                    text = "বর্তমান ওয়াক্ত: ${nextStatus.currentNameBn} · $todayIso · Updated $updatedLabel",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                    color = tokens.heroContent.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                // Ramadan Sehri / Iftar Banner (distinct from Fajr/Maghrib)
                if (todayHijri.month == 9) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = tokens.goldSoftContainer.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, tokens.goldAccent.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("সেহরি শেষ (ইমসাক)", style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily))
                                    Text(todayTimes.imsak, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = tokens.goldAccent)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("ইফতার (মাগরিব)", style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily))
                                    Text(todayTimes.maghrib, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }

                item {
                    TabRow(selectedTabIndex = activeTab) {
                        Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("আজ · Today") })
                        Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("মাসিক · Monthly") })
                    }
                }

                if (activeTab == 0) {
                    val rows = buildList {
                        if (calcPrefs.showImsakAndMidnight) add(Triple("imsak", "ইমসাক (সতর্কতা)" to "Imsak (Sehri buffer)", todayTimes.imsak))
                        add(Triple("fajr", "ফজর" to "Fajr", todayTimes.fajr))
                        add(Triple("sunrise", "সূর্যোদয়" to "Sunrise", todayTimes.sunrise))
                        add(Triple("dhuhr", "যোহর" to "Dhuhr", todayTimes.dhuhr))
                        add(Triple("asr", "আসর (${AsrSchool.fromId(calcPrefs.asrSchoolId).labelBn.substringBefore(" ")})" to "Asr", todayTimes.asr))
                        add(Triple("maghrib", "মাগরিব" to "Maghrib", todayTimes.maghrib))
                        add(Triple("isha", "এশা" to "Isha", todayTimes.isha))
                        if (calcPrefs.showImsakAndMidnight) add(Triple("midnight", "মধ্যরাত (গণনাকৃত)" to "Islamic Midnight", todayTimes.midnight))
                    }
                    items(rows, key = { it.first }) { (key, names, time) ->
                        val isNext = key == nextStatus.nextPrayerKey
                        val isCurrent = key == nextStatus.currentPrayerKey
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                isNext -> tokens.goldSoftContainer.copy(alpha = 0.7f)
                                isCurrent -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                if (isNext) 1.5.dp else 1.dp,
                                if (isNext) tokens.goldAccent else tokens.cardBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = names.first,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = NotoSansBengaliFontFamily,
                                            fontWeight = if (isNext || isCurrent) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                    Text(
                                        text = names.second + when {
                                            isNext -> " · Next"
                                            isCurrent -> " · Current"
                                            else -> ""
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = time,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isNext) tokens.goldAccent else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                } else {
                    items(monthTimetable, key = { it.cacheKey }) { day ->
                        val isToday = day.dateIso == todayIso
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isToday) tokens.goldSoftContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (isToday) tokens.goldAccent else tokens.cardBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(day.dateIso + if (isToday) " · Today" else "", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("F ${day.fajr}", style = MaterialTheme.typography.labelSmall)
                                    Text("S ${day.sunrise}", style = MaterialTheme.typography.labelSmall)
                                    Text("D ${day.dhuhr}", style = MaterialTheme.typography.labelSmall)
                                    Text("A ${day.asr}", style = MaterialTheme.typography.labelSmall)
                                    Text("M ${day.maghrib}", style = MaterialTheme.typography.labelSmall)
                                    Text("I ${day.isha}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                // Accuracy Disclaimer
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = tokens.goldAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "সতর্কতা: ${todayTimes.sourceLabel}। গণনাকৃত সময় স্থানীয় মসজিদ বা সরকারি সময়সূচির তুলনায় ১–৩ মিনিট ভিন্ন হতে পারে।",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansBengaliFontFamily, lineHeight = 18.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item { IqrafulBrandingFooter(showDeveloper = false) }
            }
        }
    }

    if (showLocationSheet) {
        LocationPickerSheet(
            locations = locations,
            selectedLocationId = selectedLocation.id,
            onSelectLocation = onSelectLocation,
            onRequestGpsFix = onRequestGpsFix,
            onAddCustomCity = onAddCustomCity,
            onDismiss = { showLocationSheet = false }
        )
    }

    if (showSettingsSheet) {
        ModalBottomSheet(onDismissRequest = { showSettingsSheet = false }, containerColor = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Calculation Settings", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Text("Calculation Method", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CalculationMethod.entries.forEach { m ->
                        FilterChip(
                            selected = calcPrefs.methodId == m.id,
                            onClick = { onUpdateCalcPrefs(calcPrefs.copy(methodId = m.id)) },
                            label = { Text(m.id) }
                        )
                    }
                }
                Text("Asr Juristic Method", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsrSchool.entries.forEach { s ->
                        FilterChip(
                            selected = calcPrefs.asrSchoolId == s.id,
                            onClick = { onUpdateCalcPrefs(calcPrefs.copy(asrSchoolId = s.id)) },
                            label = { Text(s.labelEn) }
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Show Imsak & Islamic Midnight")
                    Switch(
                        checked = calcPrefs.showImsakAndMidnight,
                        onCheckedChange = { onUpdateCalcPrefs(calcPrefs.copy(showImsakAndMidnight = it)) }
                    )
                }
                Text("Minute Offsets (-15 to +15)", style = MaterialTheme.typography.labelLarge)
                OffsetSlider("Fajr", calcPrefs.offsetFajrMin) { onUpdateCalcPrefs(calcPrefs.copy(offsetFajrMin = it)) }
                OffsetSlider("Dhuhr", calcPrefs.offsetDhuhrMin) { onUpdateCalcPrefs(calcPrefs.copy(offsetDhuhrMin = it)) }
                OffsetSlider("Asr", calcPrefs.offsetAsrMin) { onUpdateCalcPrefs(calcPrefs.copy(offsetAsrMin = it)) }
                OffsetSlider("Maghrib", calcPrefs.offsetMaghribMin) { onUpdateCalcPrefs(calcPrefs.copy(offsetMaghribMin = it)) }
                OffsetSlider("Isha", calcPrefs.offsetIshaMin) { onUpdateCalcPrefs(calcPrefs.copy(offsetIshaMin = it)) }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showNotifSheet) {
        ModalBottomSheet(onDismissRequest = { showNotifSheet = false }, containerColor = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Prayer Reminders", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Enable Daily Salah Alerts")
                    Switch(
                        checked = notificationPrefs.enabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onUpdateNotificationPrefs(notificationPrefs.copy(enabled = enable))
                            }
                        }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = notificationPrefs.adhanSoundMode == "SYSTEM_DEFAULT",
                        onClick = { onUpdateNotificationPrefs(notificationPrefs.copy(adhanSoundMode = "SYSTEM_DEFAULT")) },
                        label = { Text("Sound Alert") }
                    )
                    FilterChip(
                        selected = notificationPrefs.adhanSoundMode == "SILENT",
                        onClick = { onUpdateNotificationPrefs(notificationPrefs.copy(adhanSoundMode = "SILENT")) },
                        label = { Text("Silent") }
                    )
                }
                Text("Per-prayer toggles", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = notificationPrefs.notifyFajr, onClick = { onUpdateNotificationPrefs(notificationPrefs.copy(notifyFajr = !notificationPrefs.notifyFajr)) }, label = { Text("Fajr") })
                    FilterChip(selected = notificationPrefs.notifyDhuhr, onClick = { onUpdateNotificationPrefs(notificationPrefs.copy(notifyDhuhr = !notificationPrefs.notifyDhuhr)) }, label = { Text("Dhuhr") })
                    FilterChip(selected = notificationPrefs.notifyAsr, onClick = { onUpdateNotificationPrefs(notificationPrefs.copy(notifyAsr = !notificationPrefs.notifyAsr)) }, label = { Text("Asr") })
                    FilterChip(selected = notificationPrefs.notifyMaghrib, onClick = { onUpdateNotificationPrefs(notificationPrefs.copy(notifyMaghrib = !notificationPrefs.notifyMaghrib)) }, label = { Text("Maghrib") })
                    FilterChip(selected = notificationPrefs.notifyIsha, onClick = { onUpdateNotificationPrefs(notificationPrefs.copy(notifyIsha = !notificationPrefs.notifyIsha)) }, label = { Text("Isha") })
                }
                Text(
                    "Uses Play-compliant power-saving alarms (no exact-alarm permission required). Always verify with your local mosque timetable.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun OffsetSlider(label: String, value: Int, onChange: (Int) -> Unit) {
    Column {
        Text("$label offset: ${if (value > 0) "+$value" else "$value"} min", style = MaterialTheme.typography.labelMedium)
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = -15f..15f
        )
    }
}
