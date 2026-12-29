package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppBranding
import com.example.data.integrity.QuranTextFormatter
import com.example.data.local.entity.AyahEntity
import com.example.data.local.entity.BookmarkEntity
import com.example.data.local.entity.SurahEntity
import com.example.data.preferences.ArabicFontOption
import com.example.data.preferences.UserPreferences
import com.example.ui.components.AdaptiveContentContainer
import com.example.ui.components.BismillahOrnament
import com.example.ui.components.DatasetIntegrityCard
import com.example.ui.components.IslamicStarBadge
import com.example.academy.ui.TajweedLegendSheet
import com.example.ui.state.MainViewModel
import com.example.ui.theme.LocalBrandTokens
import com.example.ui.theme.NotoSansBengaliFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranReaderScreen(
    mode: String, // "surah", "juz", "page"
    id: Int,
    targetAyah: Int,
    preferences: UserPreferences,
    surahs: List<SurahEntity>,
    bookmarks: List<BookmarkEntity>,
    viewModel: MainViewModel,
    onNavigate: (mode: String, id: Int, targetAyah: Int) -> Unit,
    onOpenDownloads: () -> Unit,
    onBack: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

    var showFontSheet by remember { mutableStateOf(false) }
    var showTajweedSheet by remember { mutableStateOf(false) }
    var detailAyah by remember { mutableStateOf<AyahEntity?>(null) }
    var displayMode by remember { mutableStateOf(if (preferences.showDualTranslation) "BOTH" else "PRIMARY") }

    val ayahsFlow = remember(mode, id) {
        when (mode) {
            "juz" -> viewModel.observeAyahsByJuz(id)
            "page" -> viewModel.observeAyahsByPage(id)
            else -> viewModel.observeAyahsBySurah(id)
        }
    }
    val ayahs by ayahsFlow.collectAsState(initial = emptyList())

    val primaryTransFlow = remember(mode, id, preferences.primaryLanguageCode) {
        viewModel.observeTranslations(mode, id, preferences.primaryLanguageCode)
    }
    val secondaryTransFlow = remember(mode, id, preferences.secondaryLanguageCode) {
        viewModel.observeTranslations(mode, id, preferences.secondaryLanguageCode)
    }
    val primaryTranslations by primaryTransFlow.collectAsState(initial = emptyList())
    val secondaryTranslations by secondaryTransFlow.collectAsState(initial = emptyList())

    val primaryMap = remember(primaryTranslations) { primaryTranslations.associateBy { it.ayahId } }
    val secondaryMap = remember(secondaryTranslations) { secondaryTranslations.associateBy { it.ayahId } }
    val bookmarkSet = remember(bookmarks) { bookmarks.map { it.ayahId }.toSet() }
    val surahMap = remember(surahs) { surahs.associateBy { it.number } }
    val currentSurah = if (mode == "surah") surahMap[id] else null

    val maxId = when (mode) {
        "juz" -> 30
        "page" -> 604
        else -> 114
    }

    LaunchedEffect(mode, id, ayahs.size) {
        val first = ayahs.firstOrNull()
        if (mode == "surah") {
            val s = surahMap[id]
            viewModel.markLastRead(
                surahNumber = id,
                ayahNumber = targetAyah.coerceAtLeast(1),
                juzNumber = first?.juzNumber ?: s?.startJuz ?: 1,
                pageNumber = first?.pageNumber ?: s?.startPage ?: 1
            )
        }
        if (targetAyah > 1 && ayahs.isNotEmpty()) {
            val idx = ayahs.indexOfFirst { it.ayahNumber == targetAyah }
            if (idx >= 0) listState.animateScrollToItem(idx + 1)
        }
    }

    val titleText = when (mode) {
        "juz" -> "Juz $id"
        "page" -> "Page $id"
        else -> currentSurah?.transliteration ?: "Surah $id"
    }
    val subtitleText = when (mode) {
        "juz" -> "Juz-based reading · 30 total"
        "page" -> "Mushaf page view · 604 total"
        else -> currentSurah?.let { "${it.englishName} · ${it.ayahCount} ayahs · ${it.revelationType}" } ?: ""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = titleText, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        if (subtitleText.isNotEmpty()) {
                            Text(
                                text = subtitleText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showTajweedSheet = true },
                        modifier = Modifier.testTag("reader_tajweed_legend_button")
                    ) {
                        Icon(Icons.Outlined.Palette, contentDescription = "Tajweed color legend")
                    }
                    IconButton(onClick = { showFontSheet = true }) {
                        Icon(Icons.Outlined.FormatSize, contentDescription = "Typography settings")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                border = BorderStroke(0.5.dp, tokens.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { if (id > 1) onNavigate(mode, id - 1, 1) },
                        enabled = id > 1
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                        Text("Previous")
                    }
                    Text(
                        text = "$mode ${id} / $maxId".replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = { if (id < maxId) onNavigate(mode, id + 1, 1) },
                        enabled = id < maxId
                    ) {
                        Text("Next")
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
        }
    ) { innerPadding ->
        AdaptiveContentContainer(modifier = Modifier.padding(innerPadding)) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Ornament
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (currentSurah != null) {
                                Text(
                                    text = currentSurah.arabicName,
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontFamily = tokens.arabicFontFamily,
                                        textDirection = TextDirection.Rtl
                                    ),
                                    color = tokens.goldAccent,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "${currentSurah.transliteration} · ${currentSurah.englishName}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${currentSurah.revelationType} · ${currentSurah.ayahCount} verses · Juz ${currentSurah.startJuz} · Page ${currentSurah.startPage}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (currentSurah.number != 9 && currentSurah.number != 1) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    HorizontalDivider(color = tokens.cardBorder)
                                    Spacer(modifier = Modifier.height(14.dp))
                                    BismillahOrnament(compact = true)
                                }
                            } else {
                                Text(
                                    text = titleText,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = tokens.goldAccent
                                )
                                Text(
                                    text = subtitleText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Inline Translation Quick Switcher (keeps scroll position intact!)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "BOTH" to "${preferences.primaryLanguageCode.uppercase()} + ${preferences.secondaryLanguageCode.uppercase()}",
                            "PRIMARY" to preferences.primaryLanguageCode.uppercase(),
                            "SECONDARY" to preferences.secondaryLanguageCode.uppercase(),
                            "AR" to "Arabic"
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = displayMode == key,
                                onClick = { displayMode = key },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                if (ayahs.isEmpty()) {
                    item {
                        DatasetIntegrityCard(
                            title = "Loading or Verifying $titleText",
                            description = "${AppBranding.OFFICIAL_APP_NAME} loads verified Uthmani Quran text from your offline Room database. If the dataset is still verifying or was cleared, open Offline Downloads & Import.",
                            ctaLabel = "Offline Dataset Manager",
                            onCtaClick = onOpenDownloads
                        )
                    }
                } else {
                    items(ayahs, key = { it.id }) { ayah ->
                        val isBookmarked = ayah.id in bookmarkSet
                        val primaryTr = primaryMap[ayah.id]
                        val secondaryTr = secondaryMap[ayah.id]
                        val surahName = surahMap[ayah.surahNumber]?.transliteration ?: "Surah ${ayah.surahNumber}"

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, tokens.cardBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // Verse Top Action Bar
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IslamicStarBadge(number = ayah.ayahNumber, size = 34.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = if (mode == "surah") {
                                                    "${ayah.surahNumber}:${ayah.ayahNumber} · p.${ayah.pageNumber}"
                                                } else {
                                                    "$surahName ${ayah.surahNumber}:${ayah.ayahNumber} · p.${ayah.pageNumber}"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            if (ayah.sajdah) {
                                                Text(
                                                    text = "Sajdah Tilawah",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = tokens.goldAccent
                                                )
                                            }
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = { viewModel.toggleBookmark(ayah, surahName) }) {
                                            Icon(
                                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                                contentDescription = "Bookmark verse",
                                                tint = if (isBookmarked) tokens.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        IconButton(onClick = {
                                            val displayArabic = QuranTextFormatter.formatAyahForDisplay(
                                                ayah.surahNumber, ayah.ayahNumber, ayah.arabicText
                                            )
                                            val clipText = buildString {
                                                appendLine("$surahName (${ayah.surahNumber}:${ayah.ayahNumber})")
                                                appendLine(displayArabic)
                                                if (displayMode != "AR" && displayMode != "SECONDARY") {
                                                    primaryTr?.let { appendLine("${it.translatedText} [${it.translatorName}]") }
                                                }
                                                if ((displayMode == "BOTH" || displayMode == "SECONDARY") && secondaryTr != null) {
                                                    appendLine("${secondaryTr.translatedText} [${secondaryTr.translatorName}]")
                                                }
                                                append("Source: Tanzil Project (tanzil.net)")
                                            }
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("Quran Verse", clipText))
                                        }) {
                                            Icon(
                                                imageVector = Icons.Outlined.ContentCopy,
                                                contentDescription = "Copy verse",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                        IconButton(onClick = {
                                            val displayArabic = QuranTextFormatter.formatAyahForDisplay(
                                                ayah.surahNumber, ayah.ayahNumber, ayah.arabicText
                                            )
                                            val shareText = buildString {
                                                appendLine("$surahName (${ayah.surahNumber}:${ayah.ayahNumber})")
                                                appendLine(displayArabic)
                                                if (displayMode != "AR" && displayMode != "SECONDARY") {
                                                    primaryTr?.let { appendLine("${it.translatedText} [${it.translatorName}]") }
                                                }
                                                if ((displayMode == "BOTH" || displayMode == "SECONDARY") && secondaryTr != null) {
                                                    appendLine("${secondaryTr.translatedText} [${secondaryTr.translatorName}]")
                                                }
                                                appendLine("Arabic: Tanzil Project (tanzil.net)")
                                                append("— ${AppBranding.OFFICIAL_APP_NAME} · ${AppBranding.POWERED_BY_TEXT}")
                                            }
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Share Verse"))
                                        }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Share,
                                                contentDescription = "Share verse",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                        IconButton(onClick = { detailAyah = ayah }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Info,
                                                contentDescription = "Verse details",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Original Arabic Verse Text (RTL with diacritics; repeated header Bismillah omitted visually only)
                                val displayArabic = QuranTextFormatter.formatAyahForDisplay(
                                    surahNumber = ayah.surahNumber,
                                    ayahNumber = ayah.ayahNumber,
                                    rawArabicText = ayah.arabicText,
                                    stripHeaderBismillah = (mode == "surah")
                                )
                                Text(
                                    text = displayArabic,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = tokens.arabicFontFamily,
                                        fontSize = preferences.arabicFontSizeSp.sp,
                                        lineHeight = (preferences.arabicFontSizeSp * 1.65f).sp,
                                        textDirection = TextDirection.Rtl
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // Primary Translation
                                if (displayMode in listOf("BOTH", "PRIMARY") && primaryTr != null) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = tokens.cardBorder.copy(alpha = 0.5f))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = primaryTr.translatedText,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = if (preferences.primaryLanguageCode == "bn") NotoSansBengaliFontFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                                            fontSize = preferences.translationFontSizeSp.sp,
                                            lineHeight = (preferences.translationFontSizeSp * 1.5f).sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                // Secondary Translation
                                if (displayMode in listOf("BOTH", "SECONDARY") && secondaryTr != null &&
                                    (displayMode == "SECONDARY" || preferences.secondaryLanguageCode != preferences.primaryLanguageCode)
                                ) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = secondaryTr.translatedText,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = if (preferences.secondaryLanguageCode == "bn") NotoSansBengaliFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
                                            fontSize = (preferences.translationFontSizeSp - 0.5f).coerceAtLeast(12f).sp,
                                            lineHeight = (preferences.translationFontSizeSp * 1.45f).sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    if (showFontSheet) {
        ModalBottomSheet(onDismissRequest = { showFontSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Reading Typography",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ArabicFontOption.entries.forEach { opt ->
                        FilterChip(
                            selected = preferences.arabicFont == opt,
                            onClick = { viewModel.setArabicFont(opt) },
                            label = { Text(opt.label) }
                        )
                    }
                }
                Text("Arabic Size: ${preferences.arabicFontSizeSp.toInt()} sp", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = preferences.arabicFontSizeSp,
                    onValueChange = { viewModel.setArabicFontSize(it) },
                    valueRange = 18f..42f
                )
                Text("Translation Size: ${preferences.translationFontSizeSp.toInt()} sp", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = preferences.translationFontSizeSp,
                    onValueChange = { viewModel.setTranslationFontSize(it) },
                    valueRange = 12f..24f
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dual Translations (${preferences.primaryLanguageCode.uppercase()} + ${preferences.secondaryLanguageCode.uppercase()})")
                    Switch(
                        checked = preferences.showDualTranslation,
                        onCheckedChange = { viewModel.setShowDualTranslation(it) }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (detailAyah != null) {
        val ayah = detailAyah!!
        AlertDialog(
            onDismissRequest = { detailAyah = null },
            title = { Text("Verse Details · ${ayah.surahNumber}:${ayah.ayahNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Surah: ${surahMap[ayah.surahNumber]?.transliteration ?: ayah.surahNumber}")
                    Text("Ayah Number: ${ayah.ayahNumber}")
                    Text("Juz / Para: ${ayah.juzNumber}")
                    Text("Mushaf Page: ${ayah.pageNumber}")
                    Text("Dataset Source: ${ayah.datasetSource}")
                    Text("Sajdah: ${if (ayah.sajdah) "Yes" else "No"}")
                }
            },
            confirmButton = {
                TextButton(onClick = { detailAyah = null }) { Text("Close") }
            }
        )
    }

    if (showTajweedSheet) {
        TajweedLegendSheet(onDismiss = { showTajweedSheet = false })
    }
}
