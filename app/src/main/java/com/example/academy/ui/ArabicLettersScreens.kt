package com.example.academy.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Hearing
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.data.ArabicLettersData
import com.example.data.local.entity.LessonProgressEntity
import com.example.ui.components.AdaptiveContentContainer
import com.example.ui.theme.LocalBrandTokens
import com.example.ui.theme.NotoSansBengaliFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArabicLettersGridScreen(
    progressList: List<LessonProgressEntity>,
    onOpenLetter: (String) -> Unit,
    onOpenConfused: () -> Unit,
    onOpenForms: () -> Unit,
    onBack: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    val completedSet = remember(progressList) {
        progressList.filter { it.isCompleted }.map { it.lessonId }.toSet()
    }
    val letters = ArabicLettersData.allLetters
    val completedLetters = letters.count { "letter_${it.code}" in completedSet }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "২৮টি আরবি হরফ",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Arabic Alphabet · $completedLetters / ${letters.size} সম্পন্ন",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                    .testTag("arabic_letters_grid"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenConfused,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_confused_pairs_btn"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Outlined.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "৮টি কঠিন জোড়া",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoSansBengaliFontFamily)
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenForms,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_letter_forms_btn"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Outlined.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "যুক্ত রূপ ছক",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoSansBengaliFontFamily)
                            )
                        }
                    }
                }

                items(letters.chunked(3)) { rowLetters ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowLetters.forEach { info ->
                            val isDone = "letter_${info.code}" in completedSet
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onOpenLetter(info.code) }
                                    .testTag("letter_tile_${info.code}"),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isDone) tokens.statusSuccess.copy(alpha = 0.65f) else tokens.cardBorder
                                )
                            ) {
                                Box(modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)) {
                                    if (isDone) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = "Completed",
                                            tint = tokens.statusSuccess,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(16.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = info.letter,
                                            style = MaterialTheme.typography.displaySmall.copy(
                                                fontFamily = tokens.arabicFontFamily,
                                                fontSize = 36.sp,
                                                textDirection = TextDirection.Rtl
                                            ),
                                            color = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = info.nameBn,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = NotoSansBengaliFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = info.nameEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                        repeat(3 - rowLetters.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ArabicLetterDetailScreen(
    letterCode: String,
    progressList: List<LessonProgressEntity>,
    onMarkVisited: (lessonId: String, levelNumber: Int, moduleId: String) -> Unit,
    onToggleComplete: (lessonId: String, levelNumber: Int, moduleId: String, completed: Boolean) -> Unit,
    onOpenLetter: (String) -> Unit,
    onOpenQuranVerse: (surah: Int, ayah: Int) -> Unit,
    onBack: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    val letters = ArabicLettersData.allLetters
    val index = letters.indexOfFirst { it.code == letterCode }.coerceAtLeast(0)
    val info = letters[index]
    val lessonId = "letter_${info.code}"
    val isDone = remember(progressList, lessonId) {
        progressList.firstOrNull { it.lessonId == lessonId }?.isCompleted == true
    }

    LaunchedEffect(lessonId) {
        onMarkVisited(lessonId, 2, "alphabet")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${info.nameBn} (${info.nameEn})",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "হরফ ${info.order} / ${letters.size} · ${info.transliteration}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                    .testTag("letter_detail_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Arabic Letter & 4 Positional Forms
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = info.letter,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = tokens.arabicFontFamily,
                                    fontSize = 84.sp,
                                    lineHeight = 98.sp,
                                    textDirection = TextDirection.Rtl
                                ),
                                color = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${info.nameBn} · ${info.nameEn} · /${info.transliteration}/",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (info.connectsForward) "পরের হরফের সাথে যুক্ত হয়" else "পরের হরফের সাথে যুক্ত হয় না",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FormMiniBox("বিচ্ছিন্ন", info.isolatedForm, Modifier.weight(1f))
                                FormMiniBox("শুরুতে", info.initialForm, Modifier.weight(1f))
                                FormMiniBox("মাঝে", info.middleForm, Modifier.weight(1f))
                                FormMiniBox("শেষে", info.finalForm, Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Honest Teacher Audio Status Card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = tokens.goldSoftContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, tokens.goldAccent.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Hearing,
                                contentDescription = null,
                                tint = tokens.goldAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "${info.review.audioStatus.labelEn} · ${info.review.reviewStatus.labelEn}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "সঠিক মাখরাজ শেখাতে কৃত্রিম কণ্ঠ ব্যবহার করা হয়নি। লাইসেন্সপ্রাপ্ত ক্বারীর রেকর্ডিং যুক্ত না হওয়া পর্যন্ত এই হরফটি কোনো স্থানীয় অভিজ্ঞ শিক্ষকের সাথে অনুশীলন করুন।",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Makharij & Tongue Position
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "মাখরাজ (উচ্চারণের স্থান)",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = info.makhrajAreaAr,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = tokens.arabicFontFamily,
                                        textDirection = TextDirection.Rtl
                                    ),
                                    color = tokens.goldAccent
                                )
                            }
                            Text(
                                text = info.makhrajAreaBn,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = info.makhrajDetailBn,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    lineHeight = 22.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = info.makhrajDetailEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Sifaat Tags
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "সিফাত (গুণাবলি)",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                info.sifaatTags.forEach { tag ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = tokens.goldSoftContainer,
                                        border = BorderStroke(1.dp, tokens.goldAccent.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = NotoSansBengaliFontFamily,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Common Mistake Card
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "সাধারণ উচ্চারণ ভুল (সতর্ক থাকুন)",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = info.commonMistakeBn,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        lineHeight = 20.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Verified Quran Example Word
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenQuranVerse(info.exampleRef.surahNumber, info.exampleRef.ayahNumber) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "যাচাইকৃত কুরআনি উদাহরণ",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${info.exampleRef.labelBn} · আয়াতে খুলুন",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = info.exampleRef.arabicSnippet,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = tokens.arabicFontFamily,
                                    fontSize = 28.sp,
                                    textDirection = TextDirection.Rtl
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Completion & Prev/Next Letter Controls
                item {
                    Button(
                        onClick = { onToggleComplete(lessonId, 2, "alphabet", !isDone) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("letter_complete_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Outlined.CheckCircle else Icons.Outlined.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isDone) "সম্পন্ন হয়েছে (পুনরায় অনুশীলনে রাখুন)" else "এই হরফটি শিখেছি — সম্পন্ন চিহ্ন দিন",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { if (index > 0) onOpenLetter(letters[index - 1].code) },
                            enabled = index > 0,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আগের হরফ", style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoSansBengaliFontFamily))
                        }
                        OutlinedButton(
                            onClick = { if (index < letters.lastIndex) onOpenLetter(letters[index + 1].code) },
                            enabled = index < letters.lastIndex,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("পরের হরফ", style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoSansBengaliFontFamily))
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormMiniBox(label: String, glyph: String, modifier: Modifier = Modifier) {
    val tokens = LocalBrandTokens.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, tokens.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = glyph,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = tokens.arabicFontFamily,
                    fontSize = 26.sp,
                    textDirection = TextDirection.Rtl
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfusedPairsScreen(onBack: () -> Unit) {
    val tokens = LocalBrandTokens.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "বিভ্রান্তিকর হরফ জোড়া (৮টি)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Common Confused Pairs for Bengali Speakers",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                    .testTag("confused_pairs_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(ArabicLettersData.confusedPairs, key = { it.id }) { pair ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .background(tokens.goldSoftContainer, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = pair.firstLetter,
                                            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = tokens.arabicFontFamily),
                                            color = tokens.goldAccent
                                        )
                                    }
                                    Text("↔", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = pair.secondLetter,
                                            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = tokens.arabicFontFamily),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Text(
                                    text = pair.contrastExample,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = tokens.arabicFontFamily,
                                        textDirection = TextDirection.Rtl
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "${pair.titleBn} · ${pair.titleEn}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = pair.keyDifferenceBn,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    lineHeight = 20.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = pair.keyDifferenceEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LetterFormsScreen(
    onOpenLetter: (String) -> Unit,
    onBack: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "হরফ যুক্ত করার ছক",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Isolated · Initial · Middle · Final",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                    .testTag("letter_forms_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = tokens.goldSoftContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, tokens.goldAccent.copy(alpha = 0.35f))
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = tokens.goldAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "৬টি হরফ (ا، د، ذ، ر، ز، و) কখনো পরের হরফের সাথে যুক্ত হয় না।",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                items(ArabicLettersData.allLetters, key = { it.code }) { info ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenLetter(info.code) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.width(78.dp)) {
                                Text(
                                    text = info.nameBn,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (info.connectsForward) "যুক্ত হয়" else "বিচ্ছিন্ন*",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                    color = if (info.connectsForward) tokens.statusSuccess else MaterialTheme.colorScheme.error
                                )
                            }
                            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceEvenly) {
                                listOf(info.isolatedForm, info.initialForm, info.middleForm, info.finalForm).forEach { form ->
                                    Text(
                                        text = form,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = tokens.arabicFontFamily,
                                            fontSize = 24.sp,
                                            textDirection = TextDirection.Rtl
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
