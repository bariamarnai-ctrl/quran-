package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.LinearProgressIndicator
import com.example.core.AppBranding
import com.example.data.local.entity.DuaEntity
import com.example.data.local.entity.JuzEntity
import com.example.data.local.entity.ReadingProgressEntity
import com.example.data.local.entity.SurahEntity
import com.example.data.preferences.AppThemeStyle
import com.example.data.preferences.UserPreferences
import com.example.data.repository.BundledImportProgress
import com.example.ui.components.AdaptiveContentContainer
import com.example.ui.components.DatasetIntegrityCard
import com.example.ui.components.IqrafulBrandingFooter
import com.example.ui.components.IslamicStarBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.ThemedHeroBanner
import com.example.ui.theme.LocalBrandTokens
import com.example.ui.theme.NotoSansBengaliFontFamily

@Composable
fun HomeScreen(
    preferences: UserPreferences,
    surahs: List<SurahEntity>,
    juzList: List<JuzEntity>,
    duas: List<DuaEntity>,
    progress: ReadingProgressEntity?,
    totalAyahsInstalled: Int,
    datasetProgress: BundledImportProgress,
    bookmarkCount: Int,
    onOpenReader: (mode: String, id: Int, ayah: Int) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenQuranTab: (initialTab: Int) -> Unit,
    onOpenAudioTab: () -> Unit,
    onOpenDuaTab: (initialTab: Int) -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenAcademy: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onOpenQibla: () -> Unit,
    onToggleThemeStyle: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    val lastSurahNumber = progress?.lastSurahNumber ?: 1
    val lastAyahNumber = progress?.lastAyahNumber ?: 1
    val lastSurah = surahs.firstOrNull { it.number == lastSurahNumber }
    val ayahsReadToday = progress?.totalAyahsReadToday ?: 0
    val goalFraction = (ayahsReadToday.toFloat() / preferences.dailyAyahGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    val quickSurahNumbers = listOf(1, 2, 18, 36, 55, 67, 112, 113, 114)
    val quickSurahs = surahs.filter { it.number in quickSurahNumbers }
    val dailyDua = duas.firstOrNull { it.id == "dua_knowledge" } ?: duas.firstOrNull()

    AdaptiveContentContainer {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Brand Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppBranding.officialAppName(),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (preferences.themeStyle == AppThemeStyle.PREMIUM_ISLAMIC) {
                                "Premium Islamic · Offline Ready"
                            } else {
                                "Simple & Clean · Offline Ready"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleThemeStyle,
                            modifier = Modifier.testTag("home_theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = "Switch visual theme",
                                tint = tokens.goldAccent
                            )
                        }
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier.testTag("home_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search Quran",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            // Atmospheric Hero Banner with Bismillah & Continue Reading
            item {
                ThemedHeroBanner(height = 192.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = tokens.arabicFontFamily,
                                    fontSize = 24.sp,
                                    lineHeight = 36.sp,
                                    textDirection = TextDirection.Rtl
                                ),
                                color = if (tokens.isPremiumIslamic) tokens.goldAccent else tokens.heroContent
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Continue Reading",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    letterSpacing = 0.6.sp
                                ),
                                color = tokens.heroContent.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "${lastSurah?.transliteration ?: "Al-Fatihah"} · Ayah $lastAyahNumber",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = tokens.heroContent
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Juz ${progress?.lastJuzNumber ?: 1} · Page ${progress?.lastPageNumber ?: 1}",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.heroContent.copy(alpha = 0.85f)
                            )
                            Button(
                                onClick = { onOpenReader("surah", lastSurahNumber, lastAyahNumber) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary,
                                    contentColor = if (tokens.isPremiumIslamic) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("continue_reading_button")
                            ) {
                                Text(
                                    text = "Resume",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Reading Progress & Bookmarks Summary
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                                val arcColor = MaterialTheme.colorScheme.primary
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawArc(
                                        color = trackColor,
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = arcColor,
                                        startAngle = -90f,
                                        sweepAngle = (goalFraction * 360f).coerceAtLeast(6f),
                                        useCenter = false,
                                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                                Text(
                                    text = "$ayahsReadToday",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Daily Goal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${preferences.dailyAyahGoal} ayahs",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenQuranTab(3) }
                            .testTag("home_bookmarks_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(tokens.goldSoftContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Bookmarks",
                                    tint = tokens.goldAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Bookmarks",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$bookmarkCount saved",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Featured Quran Learning Academy Entry Card (কুরআন শিক্ষা)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenAcademy)
                        .testTag("home_academy_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, tokens.goldAccent.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .background(tokens.goldSoftContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.School,
                                contentDescription = "Quran Learning Academy",
                                tint = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "কুরআন শিক্ষা",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Quran Learning Academy · 28 Letters, Makharij, Sifaat & Tajweed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Academy",
                            tint = tokens.goldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Islamic Utilities Row (Calendar, Prayer Times, Qibla)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UtilityEntryCard(
                        titleBn = "ইসলামিক ক্যালেন্ডার",
                        subtitleEn = "Hijri Calendar",
                        icon = Icons.Outlined.CalendarMonth,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_calendar_card"),
                        onClick = onOpenCalendar
                    )
                    UtilityEntryCard(
                        titleBn = "নামাজের সময়",
                        subtitleEn = "Salah Times",
                        icon = Icons.Outlined.Schedule,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_prayer_times_card"),
                        onClick = onOpenPrayerTimes
                    )
                    UtilityEntryCard(
                        titleBn = "কিবলা কম্পাস",
                        subtitleEn = "Qibla Compass",
                        icon = Icons.Outlined.Explore,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_qibla_card"),
                        onClick = onOpenQibla
                    )
                }
            }

            // Quick Access Action Grid (2 rows × 4 columns)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickAccessTile("Surahs", Icons.Outlined.MenuBook, Modifier.weight(1f)) { onOpenQuranTab(0) }
                        QuickAccessTile("Juz (30)", Icons.Outlined.LibraryBooks, Modifier.weight(1f)) { onOpenQuranTab(1) }
                        QuickAccessTile("Search", Icons.Outlined.Search, Modifier.weight(1f), onClick = onOpenSearch)
                        QuickAccessTile("Audio", Icons.Outlined.GraphicEq, Modifier.weight(1f), onClick = onOpenAudioTab)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickAccessTile("Duas", Icons.Outlined.VolunteerActivism, Modifier.weight(1f)) { onOpenDuaTab(0) }
                        QuickAccessTile("Tasbih", Icons.Outlined.TouchApp, Modifier.weight(1f)) { onOpenDuaTab(1) }
                        QuickAccessTile("Tafsir", Icons.Outlined.AutoAwesome, Modifier.weight(1f)) { onOpenDuaTab(2) }
                        QuickAccessTile("Offline", Icons.Outlined.CloudDownload, Modifier.weight(1f), onClick = onOpenDownloads)
                    }
                }
            }

            // Daily Quran Verse (verified preview Al-Fatihah 1:2)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenReader("surah", 1, 2) },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "FEATURED VERSE",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                ),
                                color = tokens.goldAccent
                            )
                            Text(
                                text = "Al-Fatihah 1:2",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَـٰلَمِينَ",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = tokens.arabicFontFamily,
                                fontSize = 26.sp,
                                lineHeight = 42.sp,
                                textDirection = TextDirection.Rtl
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "সকল প্রশংসা জগতসমূহের প্রতিপালক আল্লাহর জন্য।",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "All praise is due to Allah, Lord of all the worlds.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Daily Dua Card
            if (dailyDua != null) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onOpenDuaTab(0) },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "DAILY SUPPLICATION",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = dailyDua.categoryTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = dailyDua.arabicText,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = tokens.arabicFontFamily,
                                    fontSize = 24.sp,
                                    textDirection = TextDirection.Rtl
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = dailyDua.meaningBn,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = NotoSansBengaliFontFamily
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = dailyDua.meaningEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Quick Surah Access
            item {
                Column {
                    SectionHeader(
                        title = "Quick Surah Access",
                        actionLabel = "All 114",
                        onActionClick = { onOpenQuranTab(0) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(quickSurahs, key = { it.number }) { surah ->
                            Surface(
                                modifier = Modifier
                                    .width(142.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onOpenReader("surah", surah.number, 1) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, tokens.cardBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IslamicStarBadge(number = surah.number, size = 34.dp)
                                        Text(
                                            text = surah.arabicName,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = tokens.arabicFontFamily,
                                                textDirection = TextDirection.Rtl
                                            ),
                                            color = tokens.goldAccent,
                                            maxLines = 1
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = surah.transliteration,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${surah.ayahCount} verses",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Juz Access
            item {
                Column {
                    SectionHeader(
                        title = "Quick Juz Access",
                        actionLabel = "All 30",
                        onActionClick = { onOpenQuranTab(1) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(juzList.take(15), key = { it.number }) { juz ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenReader("juz", juz.number, 1) },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, tokens.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Juz ${juz.number}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "p.${juz.startPage}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Verification Progress OR Verified Complete Offline Status
            if (datasetProgress.isLoading) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = datasetProgress.statusText,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { datasetProgress.progressFraction },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else if (totalAyahsInstalled == 6236) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenDownloads),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.statusSuccess.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudDownload,
                                contentDescription = null,
                                tint = tokens.statusSuccess,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Complete Quran Verified Offline",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "114 Surahs · 6,236 Ayahs · BN & EN Ready · Tanzil CC BY 3.0",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    DatasetIntegrityCard(
                        title = "Verified Dataset Setup ($totalAyahsInstalled / 6,236 ayahs)",
                        description = datasetProgress.errorMessage
                            ?: "Tap below to verify or import the complete Tanzil Uthmani Quran JSON dataset and translations.",
                        ctaLabel = "Manage Offline Datasets",
                        onCtaClick = onOpenDownloads
                    )
                }
            }

            item {
                IqrafulBrandingFooter(
                    modifier = Modifier.testTag("home_branding_footer"),
                    showDeveloper = false
                )
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun QuickAccessTile(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, tokens.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun UtilityEntryCard(
    titleBn: String,
    subtitleEn: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, tokens.goldAccent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(tokens.goldSoftContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = subtitleEn,
                    tint = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = titleBn,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = NotoSansBengaliFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitleEn,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
