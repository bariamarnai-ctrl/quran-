package com.example.utilities.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AdaptiveContentContainer
import com.example.ui.components.IqrafulBrandingFooter
import com.example.ui.components.SectionHeader
import com.example.ui.components.ThemedHeroBanner
import com.example.ui.theme.LocalBrandTokens
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.utilities.data.HijriOfficialOverrideEntity
import com.example.utilities.data.PrayerCalcPrefsEntity
import com.example.utilities.data.SavedLocationEntity
import com.example.utilities.domain.AsrSchool
import com.example.utilities.domain.CalculationMethod
import com.example.utilities.domain.CalendarDayCell
import com.example.utilities.domain.HijriCalendarEngine
import com.example.utilities.domain.PrayerTimeEngine
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslamicCalendarScreen(
    location: SavedLocationEntity,
    calcPrefs: PrayerCalcPrefsEntity,
    overrides: List<HijriOfficialOverrideEntity>,
    onUpdateCalcPrefs: (PrayerCalcPrefsEntity) -> Unit,
    onSaveOverride: (hijriYear: Int, hijriMonth: Int, gregorianStartIso: String, note: String) -> Unit,
    onDeleteOverride: (String) -> Unit,
    onBack: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    val tz = remember(location.timeZoneId) { TimeZone.getTimeZone(location.timeZoneId) }
    val todayCal = remember(tz) { Calendar.getInstance(tz) }
    val todayHijri = remember(calcPrefs.hijriAdjustmentDays, overrides, location.timeZoneId) {
        HijriCalendarEngine.gregorianToHijri(
            todayCal.get(Calendar.YEAR),
            todayCal.get(Calendar.MONTH) + 1,
            todayCal.get(Calendar.DAY_OF_MONTH),
            calcPrefs.hijriAdjustmentDays,
            overrides
        )
    }

    var viewYear by rememberSaveable { mutableIntStateOf(todayHijri.year) }
    var viewMonth by rememberSaveable { mutableIntStateOf(todayHijri.month) }
    var selectedCell by remember { mutableStateOf<CalendarDayCell?>(null) }
    var showOverrideDialog by rememberSaveable { mutableStateOf(false) }

    val monthInfo = HijriCalendarEngine.months[(viewMonth - 1).coerceIn(0, 11)]
    val cells = remember(viewYear, viewMonth, calcPrefs.hijriAdjustmentDays, overrides, calcPrefs.showMawlidEvent) {
        HijriCalendarEngine.buildHijriMonthCells(
            hijriYear = viewYear,
            hijriMonth = viewMonth,
            adjustmentDays = calcPrefs.hijriAdjustmentDays,
            overrides = overrides,
            showMawlid = calcPrefs.showMawlidEvent,
            timeZoneId = location.timeZoneId
        )
    }
    val activeOverride = overrides.firstOrNull { it.monthKey == "$viewYear-$viewMonth" }
    val monthEvents = remember(cells) { cells.flatMap { cell -> cell.events.map { cell to it } } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "ইসলামিক ক্যালেন্ডার",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Islamic Hijri Calendar",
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
                    IconButton(
                        onClick = { showOverrideDialog = true },
                        modifier = Modifier.testTag("calendar_override_button")
                    ) {
                        Icon(Icons.Outlined.EditCalendar, contentDescription = "Official Moon Sighting Override")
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
                    .testTag("islamic_calendar_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Today Hijri + Gregorian Hero
                item {
                    ThemedHeroBanner(height = 172.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = tokens.goldSoftContainer.copy(alpha = 0.85f)
                                ) {
                                    Text(
                                        text = if (todayHijri.isOfficialOverride) "Official Override" else "Calculated · Adj ${if (calcPrefs.hijriAdjustmentDays >= 0) "+${calcPrefs.hijriAdjustmentDays}" else "${calcPrefs.hijriAdjustmentDays}"}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = location.timeZoneId,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.heroContent.copy(alpha = 0.8f)
                                )
                            }
                            Column {
                                Text(
                                    text = todayHijri.formattedBn,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (tokens.isPremiumIslamic) tokens.goldAccent else tokens.heroContent
                                )
                                Text(
                                    text = "${todayHijri.formattedEn}  ·  ${todayHijri.gregorianIso}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.heroContent.copy(alpha = 0.9f)
                                )
                                if (todayHijri.month == 9) {
                                    Text(
                                        text = "পবিত্র রমজান — দিন ${todayHijri.day} / 30",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = NotoSansBengaliFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = tokens.goldAccent
                                    )
                                }
                            }
                        }
                    }
                }

                // Bangladesh Moon Sighting Disclaimer & Adjustment
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Outlined.Info, contentDescription = null, tint = tokens.goldAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "বাংলাদেশ চাঁদ দেখা নীতি: গণনাকৃত হিজরি তারিখকে কখনো সরকারি ঘোষণা হিসেবে ধরা হয় না। স্থানীয় চাঁদ দেখার সাথে মিলিয়ে -১, ০ বা +১ দিন সমন্বয় করুন অথবা রমজান/শাওয়াল/জিলহজের সরকারি তারিখ দিন।",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        lineHeight = 18.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "স্থানীয় সমন্বয় (দিন):",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoSansBengaliFontFamily)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(-1, 0, 1).forEach { adj ->
                                        FilterChip(
                                            selected = calcPrefs.hijriAdjustmentDays == adj,
                                            onClick = { onUpdateCalcPrefs(calcPrefs.copy(hijriAdjustmentDays = adj)) },
                                            label = { Text(if (adj > 0) "+$adj" else "$adj") },
                                            modifier = Modifier.testTag("hijri_adj_$adj")
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "মাওলিদ (১২ রবিউল আউয়াল) দেখান",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoSansBengaliFontFamily)
                                )
                                Switch(
                                    checked = calcPrefs.showMawlidEvent,
                                    onCheckedChange = { onUpdateCalcPrefs(calcPrefs.copy(showMawlidEvent = it)) }
                                )
                            }
                        }
                    }
                }

                // Month Navigator + Grid
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        val (y, m) = HijriCalendarEngine.stepHijriMonth(viewYear, viewMonth, -1)
                                        viewYear = y; viewMonth = m
                                    },
                                    modifier = Modifier.testTag("calendar_prev_month")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${monthInfo.nameAr}  ·  ${monthInfo.nameBn}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = NotoSansBengaliFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${monthInfo.nameEn} $viewYear AH · ${if (activeOverride != null) "Official Override" else "Calculated"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (activeOverride != null) tokens.statusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val (y, m) = HijriCalendarEngine.stepHijriMonth(viewYear, viewMonth, 1)
                                        viewYear = y; viewMonth = m
                                    },
                                    modifier = Modifier.testTag("calendar_next_month")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                                }
                            }

                            cells.chunked(5).forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    row.forEach { cell ->
                                        val hasEvent = cell.events.isNotEmpty()
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { selectedCell = cell }
                                                .testTag("cal_day_${cell.hijri.day}"),
                                            shape = RoundedCornerShape(12.dp),
                                            color = when {
                                                cell.isToday -> if (tokens.isPremiumIslamic) tokens.goldAccent.copy(alpha = 0.25f) else MaterialTheme.colorScheme.primaryContainer
                                                hasEvent -> tokens.goldSoftContainer.copy(alpha = 0.5f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                            },
                                            border = BorderStroke(
                                                if (cell.isToday) 1.5.dp else 0.5.dp,
                                                if (cell.isToday) tokens.goldAccent else tokens.cardBorder
                                            )
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = "${cell.hijri.day}",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "${cell.gregorianDay}/${cell.gregorianMonth}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (hasEvent) {
                                                    Box(
                                                        modifier = Modifier
                                                            .padding(top = 2.dp)
                                                            .size(6.dp)
                                                            .background(tokens.goldAccent, CircleShape)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    repeat(5 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }

                // Events in current month
                if (monthEvents.isNotEmpty()) {
                    item { SectionHeader(title = "এই মাসের গুরুত্বপূর্ণ দিনসমূহ · Events") }
                    items(monthEvents, key = { "${it.first.hijri.day}_${it.second.id}" }) { (cell, event) ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedCell = cell },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, tokens.cardBorder)
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Event, contentDescription = null, tint = tokens.goldAccent)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = event.titleBn,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = NotoSansBengaliFontFamily,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = "${event.titleEn} · ${cell.hijri.day} ${monthInfo.nameEn} (${cell.hijri.gregorianIso})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (event.isPossibleObservancePeriod) {
                                        Text(
                                            text = "সম্ভাব্য রাত — নির্দিষ্ট তারিখ নিশ্চিত নয়",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                            color = tokens.goldAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Saved official overrides
                item {
                    OutlinedButton(
                        onClick = { showOverrideDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Outlined.EditCalendar, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "রমজান / শাওয়াল / জিলহজ সরকারি তারিখ যোগ করুন",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoSansBengaliFontFamily)
                        )
                    }
                }
                if (overrides.isNotEmpty()) {
                    item { SectionHeader(title = "সংরক্ষিত সরকারি তারিখ · Saved Overrides") }
                    items(overrides, key = { it.monthKey }) { ov ->
                        val mName = HijriCalendarEngine.months[(ov.hijriMonth - 1).coerceIn(0, 11)].nameEn
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, tokens.statusSuccess.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("$mName ${ov.hijriYear} AH → ${ov.gregorianStartIso}", fontWeight = FontWeight.Bold)
                                    Text(ov.authorityNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteOverride(ov.monthKey) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove override", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                // All 12 Hijri Months reference
                item { SectionHeader(title = "১২টি হিজরি মাস · 12 Hijri Months") }
                items(HijriCalendarEngine.months, key = { it.number }) { m ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewMonth = m.number },
                        shape = RoundedCornerShape(12.dp),
                        color = if (m.number == viewMonth) tokens.goldSoftContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${m.number}. ${m.nameBn} (${m.nameEn})",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontWeight = if (m.number == viewMonth) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                            Text(
                                text = m.nameAr,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = tokens.arabicFontFamily,
                                    textDirection = TextDirection.Rtl
                                ),
                                color = tokens.goldAccent
                            )
                        }
                    }
                }

                item { IqrafulBrandingFooter(showDeveloper = false) }
            }
        }
    }

    if (selectedCell != null) {
        val cell = selectedCell!!
        val prayers = remember(cell.hijri.gregorianIso, location.id, calcPrefs) {
            PrayerTimeEngine.calculateDay(
                cell.gregorianYear, cell.gregorianMonth, cell.gregorianDay,
                location.latitude, location.longitude, location.timeZoneId,
                CalculationMethod.fromId(calcPrefs.methodId),
                AsrSchool.fromId(calcPrefs.asrSchoolId),
                calcPrefs.offsetFajrMin, calcPrefs.offsetSunriseMin, calcPrefs.offsetDhuhrMin,
                calcPrefs.offsetAsrMin, calcPrefs.offsetMaghribMin, calcPrefs.offsetIshaMin
            )
        }
        ModalBottomSheet(onDismissRequest = { selectedCell = null }, containerColor = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(cell.hijri.formattedBn, style = MaterialTheme.typography.titleLarge.copy(fontFamily = NotoSansBengaliFontFamily, fontWeight = FontWeight.Bold))
                Text("${cell.hijri.formattedEn}  ·  ${cell.hijri.gregorianIso}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = if (cell.hijri.isOfficialOverride) "Source: Official Override (${cell.hijri.authorityNote})"
                    else "Source: Calculated (Adjustment ${cell.hijri.adjustmentDays} day(s) — verify locally)",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (cell.hijri.isOfficialOverride) tokens.statusSuccess else tokens.goldAccent
                )
                if (cell.hijri.month == 9) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = tokens.goldSoftContainer.copy(alpha = 0.55f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("রমজান দিন ${cell.hijri.day} · সেহরি ও ইফতার (গণনাকৃত)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoSansBengaliFontFamily))
                            Text("Sehri ends (Imsak): ${prayers.imsak}  ·  Fajr: ${prayers.fajr}")
                            Text("Iftar (Maghrib): ${prayers.maghrib}  ·  ${location.name}")
                        }
                    }
                }
                cell.events.forEach { ev ->
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(ev.titleBn, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall.copy(fontFamily = NotoSansBengaliFontFamily))
                            Text(ev.descriptionBn, style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansBengaliFontFamily))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showOverrideDialog) {
        var monthChoice by remember { mutableIntStateOf(if (viewMonth in listOf(9, 10, 12)) viewMonth else 9) }
        var yearText by remember { mutableStateOf("$viewYear") }
        var dateIso by remember { mutableStateOf(cells.firstOrNull()?.hijri?.gregorianIso ?: "") }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showOverrideDialog = false },
            title = { Text("Official Month Start Override") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Only enter dates confirmed by an official announcement (e.g., Bangladesh National Moon Sighting Committee). This app never fabricates official announcements.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(9 to "Ramadan", 10 to "Shawwal", 12 to "Dhul-Hijjah").forEach { (m, label) ->
                            FilterChip(
                                selected = monthChoice == m,
                                onClick = { monthChoice = m },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(value = yearText, onValueChange = { yearText = it }, label = { Text("Hijri Year (e.g. 1448)") }, singleLine = true)
                    OutlinedTextField(value = dateIso, onValueChange = { dateIso = it }, label = { Text("Gregorian 1st Day (YYYY-MM-DD)") }, singleLine = true)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Announcement Source Note") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val y = yearText.toIntOrNull()
                    if (y != null && dateIso.isNotBlank()) {
                        onSaveOverride(y, monthChoice, dateIso, note)
                        showOverrideDialog = false
                    }
                }) { Text("Save Override") }
            },
            dismissButton = {
                TextButton(onClick = { showOverrideDialog = false }) { Text("Cancel") }
            }
        )
    }
}
