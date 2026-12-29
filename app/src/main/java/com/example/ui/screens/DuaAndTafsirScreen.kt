package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppBranding
import com.example.data.local.entity.DuaEntity
import com.example.data.local.entity.SurahEntity
import com.example.data.local.entity.TasbihCounterEntity
import com.example.data.local.seed.ReferenceSeedData
import com.example.data.preferences.UserPreferences
import com.example.ui.components.AdaptiveContentContainer
import com.example.ui.components.DatasetIntegrityCard
import com.example.ui.theme.LocalBrandTokens
import com.example.ui.theme.NotoSansBengaliFontFamily

@Composable
fun DuaAndTafsirScreen(
    initialTab: Int,
    preferences: UserPreferences,
    duas: List<DuaEntity>,
    surahs: List<SurahEntity>,
    tasbihCounters: List<TasbihCounterEntity>,
    onToggleDuaBookmark: (DuaEntity) -> Unit,
    onIncrementTasbih: (TasbihCounterEntity) -> Unit,
    onResetTasbih: (TasbihCounterEntity) -> Unit,
    onAddCustomTasbih: (arabic: String, transliteration: String, meaning: String, target: Int) -> Unit,
    onDeleteCustomTasbih: (String) -> Unit,
    onOpenDownloads: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var selectedTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    var selectedCategory by rememberSaveable { mutableStateOf("all") }
    var activeTasbihId by rememberSaveable { mutableStateOf("tasbih_subhanallah") }
    var showAddTasbihDialog by remember { mutableStateOf(false) }
    var tafsirLang by rememberSaveable { mutableStateOf("bn") }

    val tabs = listOf("Duas", "Tasbih", "Tafsir", "Saved")
    val filteredDuas = remember(duas, selectedCategory) {
        if (selectedCategory == "all") duas else duas.filter { it.categoryId == selectedCategory }
    }
    val savedDuas = remember(duas) { duas.filter { it.isBookmarked } }
    val activeCounter = tasbihCounters.firstOrNull { it.id == activeTasbihId } ?: tasbihCounters.firstOrNull()

    AdaptiveContentContainer {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Dua, Tasbih & Tafsir",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "13 supplication categories · Digital Dhikr counter",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        )
                    }
                }

                when (selectedTab) {
                    0 -> {
                        // Duas with 13 categories
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        FilterChip(
                                            selected = selectedCategory == "all",
                                            onClick = { selectedCategory = "all" },
                                            label = { Text("All (13)") }
                                        )
                                    }
                                    items(ReferenceSeedData.duaCategories, key = { it.first }) { (id, title) ->
                                        FilterChip(
                                            selected = selectedCategory == id,
                                            onClick = { selectedCategory = id },
                                            label = { Text(title) }
                                        )
                                    }
                                }
                            }

                            if (filteredDuas.isEmpty()) {
                                item {
                                    DatasetIntegrityCard(
                                        title = "Category Dataset Pending Import",
                                        description = "No unverified or fabricated Hadith references are bundled. Import a verified Dua collection pack (such as Hisn al-Muslim with authenticated grading) to populate this category offline.",
                                        ctaLabel = "Open Dataset Manager",
                                        onCtaClick = onOpenDownloads
                                    )
                                }
                            } else {
                                items(filteredDuas, key = { it.id }) { dua ->
                                    DuaCard(
                                        dua = dua,
                                        onToggleBookmark = { onToggleDuaBookmark(dua) },
                                        onShare = {
                                            val shareText = "${dua.title}\n\n${dua.arabicText}\n\n${dua.transliterationBn}\n${dua.meaningBn}\n${dua.meaningEn}\n\n— ${AppBranding.OFFICIAL_APP_NAME} · ${AppBranding.POWERED_BY_TEXT}"
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Share Dua"))
                                        }
                                    )
                                }
                            }

                            item {
                                DatasetIntegrityCard(
                                    title = "Expand Verified Dua Library",
                                    description = "Additional morning/evening adhkar, Salah supplications, Darood Sharif & authentic references can be imported via Offline Downloads.",
                                    ctaLabel = "Manage Content Packs",
                                    onCtaClick = onOpenDownloads
                                )
                            }
                            item { Spacer(modifier = Modifier.height(16.dp)) }
                        }
                    }

                    1 -> {
                        // Interactive Digital Tasbih Counter
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(tasbihCounters, key = { it.id }) { counter ->
                                        FilterChip(
                                            selected = counter.id == activeCounter?.id,
                                            onClick = { activeTasbihId = counter.id },
                                            label = { Text(counter.transliteration) }
                                        )
                                    }
                                }
                            }

                            if (activeCounter != null) {
                                item {
                                    val target = activeCounter.target.coerceAtLeast(1)
                                    val progress = ((activeCounter.count % target).toFloat() / target.toFloat())
                                        .let { if (activeCounter.count > 0 && activeCounter.count % target == 0) 1f else it }
                                    val animatedSweep by animateFloatAsState(
                                        targetValue = progress * 360f,
                                        animationSpec = spring(dampingRatio = 0.72f),
                                        label = "tasbihSweep"
                                    )

                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(28.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, tokens.cardBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = activeCounter.arabicPhrase,
                                                style = MaterialTheme.typography.headlineLarge.copy(
                                                    fontFamily = tokens.arabicFontFamily,
                                                    fontSize = 32.sp,
                                                    textDirection = TextDirection.Rtl
                                                ),
                                                color = tokens.goldAccent,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = activeCounter.transliteration,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = activeCounter.meaning,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center
                                            )

                                            Spacer(modifier = Modifier.height(24.dp))

                                            // Interactive Ring Button
                                            Box(
                                                modifier = Modifier
                                                    .size(220.dp)
                                                    .clip(CircleShape)
                                                    .clickable {
                                                        if (preferences.tasbihHapticsEnabled) {
                                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        }
                                                        onIncrementTasbih(activeCounter)
                                                    }
                                                    .testTag("tasbih_tap_button"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                                                val activeColor = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary
                                                Canvas(modifier = Modifier.fillMaxSize()) {
                                                    val stroke = 14.dp.toPx()
                                                    drawArc(
                                                        color = trackColor,
                                                        startAngle = 0f,
                                                        sweepAngle = 360f,
                                                        useCenter = false,
                                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                                    )
                                                    drawArc(
                                                        color = activeColor,
                                                        startAngle = -90f,
                                                        sweepAngle = animatedSweep.coerceAtLeast(4f),
                                                        useCenter = false,
                                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                                    )
                                                }
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(
                                                        text = activeCounter.count.toString(),
                                                        style = MaterialTheme.typography.displayLarge.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 54.sp
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "of ${activeCounter.target} · Tap",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(20.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceEvenly,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(
                                                        text = "${activeCounter.count / target}",
                                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = "Cycles",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(
                                                        text = "${activeCounter.totalLifetime}",
                                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = tokens.goldAccent
                                                    )
                                                    Text(
                                                        text = "Lifetime",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { onResetTasbih(activeCounter) },
                                                    modifier = Modifier.testTag("tasbih_reset_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Refresh,
                                                        contentDescription = "Reset counter",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                if (activeCounter.isCustom) {
                                                    IconButton(
                                                        onClick = {
                                                            onDeleteCustomTasbih(activeCounter.id)
                                                            activeTasbihId = "tasbih_subhanallah"
                                                        }
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.DeleteOutline,
                                                            contentDescription = "Delete custom counter",
                                                            tint = MaterialTheme.colorScheme.error
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(72.dp)) }
                        }
                    }

                    2 -> {
                        // Tafsir Module
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = tafsirLang == "bn",
                                        onClick = { tafsirLang = "bn" },
                                        label = { Text("বাংলা তাফসীর (Bengali)") }
                                    )
                                    FilterChip(
                                        selected = tafsirLang == "en",
                                        onClick = { tafsirLang = "en" },
                                        label = { Text("English Tafsir") }
                                    )
                                }
                            }
                            item {
                                DatasetIntegrityCard(
                                    title = if (tafsirLang == "bn") "Bengali Tafsir Source Setup" else "English Tafsir Source Setup",
                                    description = "No AI-generated or fabricated Tafsir commentary is displayed. Connect or import an authenticated, properly licensed Tafsir source (e.g., Tafsir Ibn Kathir or Ma'ariful Quran) via Offline Downloads to browse verse-by-verse offline commentary for all ${surahs.size} Surahs.",
                                    ctaLabel = "Open Offline Downloads",
                                    onCtaClick = onOpenDownloads
                                )
                            }
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, tokens.cardBorder)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "Planned Authentic Sources",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "• Tafsir Ibn Kathir (English / Bengali — verify edition license)\n• Ma'ariful Quran (Reference edition)\n• Tafsir Jalalayn (Classical concise reference)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Saved Duas
                        if (savedDuas.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No bookmarked Duas yet. Tap the bookmark icon on any Dua card to save it here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(savedDuas, key = { it.id }) { dua ->
                                    DuaCard(
                                        dua = dua,
                                        onToggleBookmark = { onToggleDuaBookmark(dua) },
                                        onShare = {
                                            val shareText = "${dua.title}\n\n${dua.arabicText}\n\n${dua.meaningBn}\n${dua.meaningEn}"
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Share Dua"))
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedTab == 1) {
                FloatingActionButton(
                    onClick = { showAddTasbihDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .testTag("add_tasbih_fab")
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "Add custom Tasbih")
                }
            }
        }
    }

    if (showAddTasbihDialog) {
        AddTasbihDialog(
            onDismiss = { showAddTasbihDialog = false },
            onConfirm = { arabic, translit, meaning, target ->
                onAddCustomTasbih(arabic, translit, meaning, target)
                showAddTasbihDialog = false
            }
        )
    }
}

@Composable
private fun DuaCard(
    dua: DuaEntity,
    onToggleBookmark: () -> Unit,
    onShare: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, tokens.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dua.categoryTitle.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.7.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = dua.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (dua.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark Dua",
                            tint = if (dua.isBookmarked) tokens.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share Dua",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = dua.arabicText,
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
                text = "উচ্চারণ: ${dua.transliterationBn}",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = NotoSansBengaliFontFamily,
                    fontWeight = FontWeight.Medium
                ),
                color = tokens.goldAccent
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = dua.meaningBn,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoSansBengaliFontFamily),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = dua.meaningEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = dua.sourceNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun AddTasbihDialog(
    onDismiss: () -> Unit,
    onConfirm: (arabic: String, transliteration: String, meaning: String, target: Int) -> Unit
) {
    var arabic by remember { mutableStateOf("") }
    var translit by remember { mutableStateOf("") }
    var meaning by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("33") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom Tasbih Counter") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = translit,
                    onValueChange = { translit = it },
                    label = { Text("Phrase Name *") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = arabic,
                    onValueChange = { arabic = it },
                    label = { Text("Arabic (optional)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = meaning,
                    onValueChange = { meaning = it },
                    label = { Text("Meaning (optional)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it.filter(Char::isDigit).take(4) },
                    label = { Text("Cycle Target") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = targetText.toIntOrNull()?.coerceAtLeast(1) ?: 33
                    onConfirm(arabic, translit, meaning, target)
                },
                enabled = translit.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
