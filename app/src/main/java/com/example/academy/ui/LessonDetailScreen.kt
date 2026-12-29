package com.example.academy.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Hearing
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.SlowMotionVideo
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.data.AcademyCurriculumData
import com.example.data.local.entity.LessonProgressEntity
import com.example.ui.components.AdaptiveContentContainer
import com.example.ui.theme.LocalBrandTokens
import com.example.ui.theme.NotoSansBengaliFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TajweedHubScreen(
    progressList: List<LessonProgressEntity>,
    onOpenLesson: (String) -> Unit,
    onOpenQuiz: (String) -> Unit,
    onBack: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    var showLegend by rememberSaveable { mutableStateOf(false) }
    val completedSet = remember(progressList) { progressList.filter { it.isCompleted }.map { it.lessonId }.toSet() }
    val tajweedLessons = AcademyCurriculumData.lessons.filter {
        it.moduleId == "tajweed_core" || it.moduleId == "tajweed_adv"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "তাজবীদ শিক্ষা কেন্দ্র",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Core & Advanced Tajweed (Hafs 'an 'Asim)",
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
                    IconButton(onClick = { showLegend = true }) {
                        Icon(Icons.Outlined.Palette, contentDescription = "Tajweed Color Legend")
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
                    .testTag("tajweed_hub_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(tajweedLessons, key = { it.id }) { lesson ->
                    val done = lesson.id in completedSet
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenLesson(lesson.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (done) tokens.statusSuccess.copy(alpha = 0.6f) else tokens.cardBorder
                        )
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = lesson.arabicTerm,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = tokens.arabicFontFamily,
                                        textDirection = TextDirection.Rtl
                                    ),
                                    color = tokens.goldAccent
                                )
                                Text(
                                    text = lesson.titleBn,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = lesson.titleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (done) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = "Completed", tint = tokens.statusSuccess)
                            } else {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { showLegend = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Outlined.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("তাজবীদ রঙের নির্দেশিকা দেখুন", style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoSansBengaliFontFamily))
                    }
                }
                item {
                    Button(
                        onClick = { onOpenQuiz("tajweed_core") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Outlined.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("তাজবীদ কুইজ দিন", style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoSansBengaliFontFamily))
                    }
                }
            }
        }
    }

    if (showLegend) {
        TajweedLegendSheet(onDismiss = { showLegend = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    lessonId: String,
    progressList: List<LessonProgressEntity>,
    onMarkVisited: (lessonId: String, levelNumber: Int, moduleId: String) -> Unit,
    onToggleComplete: (lessonId: String, levelNumber: Int, moduleId: String, completed: Boolean) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenQuiz: (String) -> Unit,
    onOpenQuranVerse: (surah: Int, ayah: Int) -> Unit,
    onBack: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    val lesson = remember(lessonId) {
        AcademyCurriculumData.lessons.firstOrNull { it.id == lessonId } ?: AcademyCurriculumData.lessons.first()
    }
    val progress = remember(progressList, lesson.id) {
        progressList.firstOrNull { it.lessonId == lesson.id }
    }
    val isDone = progress?.isCompleted == true
    var showLegend by rememberSaveable { mutableStateOf(false) }
    var audioNotice by rememberSaveable(lesson.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(lesson.id) {
        onMarkVisited(lesson.id, lesson.levelNumber, lesson.moduleId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = lesson.titleBn,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = "লেভেল ${lesson.levelNumber} · ${lesson.titleEn}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily),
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
                    IconButton(onClick = { showLegend = true }) {
                        Icon(Icons.Outlined.Palette, contentDescription = "Tajweed Legend")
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
                    .testTag("lesson_detail_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header with Arabic Term & Best Score
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = lesson.arabicTerm,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = tokens.arabicFontFamily,
                                    fontSize = 26.sp,
                                    textDirection = TextDirection.Rtl
                                ),
                                color = tokens.goldAccent,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = lesson.titleBn,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = lesson.titleEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = tokens.goldSoftContainer,
                                    border = BorderStroke(1.dp, tokens.goldAccent.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = "Review: ${lesson.review.reviewStatus.labelEn} (${lesson.review.reviewStatus.labelBn})",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = NotoSansBengaliFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Riwayah: ${lesson.review.riwayah}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (lesson.requiresMastery || (progress?.bestScorePercent ?: 0) > 0) {
                                Text(
                                    text = buildString {
                                        if (lesson.requiresMastery) append("মাস্টারি পাঠ (কুইজে ৭০%+ লক্ষ্য) · ")
                                        append("সেরা স্কোর: ${progress?.bestScorePercent ?: 0}%")
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // Learning Objectives
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "শিখনফল (Learning Objectives)",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            lesson.objectivesBn.forEach { obj ->
                                Text(
                                    text = "• $obj",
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

                // Honest Teacher Audio Player Bar
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = tokens.goldSoftContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, tokens.goldAccent.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Hearing, contentDescription = null, tint = tokens.goldAccent)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = lesson.review.audioStatus.labelEn + " · " + lesson.review.audioStatus.labelBn,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        audioNotice = "লাইসেন্সপ্রাপ্ত অভিজ্ঞ ক্বারীর অডিও এখনো যুক্ত হয়নি। কৃত্রিম বা ভুয়া কণ্ঠ চালানো হয় না।"
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.PlayCircleOutline, contentDescription = "Play", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("চালান", style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily))
                                }
                                OutlinedButton(
                                    onClick = {
                                        audioNotice = "ধীরগতি (0.75x) অনুশীলন মোড লাইসেন্সপ্রাপ্ত শিক্ষক অডিও যুক্ত হলে সক্রিয় হবে।"
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.SlowMotionVideo, contentDescription = "Slow", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("ধীরে", style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily))
                                }
                                OutlinedButton(
                                    onClick = {
                                        audioNotice = "পুনরাবৃত্তি (Repeat) মোড লাইসেন্সপ্রাপ্ত শিক্ষক অডিও যুক্ত হলে সক্রিয় হবে।"
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.Repeat, contentDescription = "Repeat", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("আবার", style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily))
                                }
                            }
                            Text(
                                text = audioNotice ?: "উচ্চারণ ও তাজবীদ নিখুঁত করতে এই পাঠটি একজন যোগ্য শিক্ষকের কাছে শুনে অনুশীলন করুন।",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Bengali & English Explanation
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "বিস্তারিত ব্যাখ্যা",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = lesson.explanationBn,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    lineHeight = 23.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = lesson.explanationEn,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Step-by-step Practice
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "ধাপে ধাপে অনুশীলন",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            lesson.stepsBn.forEach { step ->
                                Text(
                                    text = "• $step",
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

                // Correct vs Incorrect Comparison
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = lesson.correctVsIncorrectBn,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    lineHeight = 20.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Verified Quran Examples
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "উদাহরণসমূহ (কুরআনে সরাসরি দেখুন)",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        lesson.examples.forEach { ref ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        if (!ref.isInstructionalOnly) {
                                            onOpenQuranVerse(ref.surahNumber, ref.ayahNumber)
                                        }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, tokens.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ref.labelBn,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = NotoSansBengaliFontFamily,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (ref.isInstructionalOnly) {
                                                "শিক্ষামূলক শব্দ (আয়াত নয়)"
                                            } else {
                                                "ট্যাপ করে আয়াতে খুলুন · ${ref.verifiedSource}"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = ref.arabicSnippet,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = tokens.arabicFontFamily,
                                            fontSize = 26.sp,
                                            textDirection = TextDirection.Rtl
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Actions: Quiz, Mark Complete, Next Lesson
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { onOpenQuiz(lesson.moduleId) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Outlined.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "এই অধ্যায়ের কুইজ দিন",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoSansBengaliFontFamily)
                            )
                        }
                        Button(
                            onClick = { onToggleComplete(lesson.id, lesson.levelNumber, lesson.moduleId, !isDone) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lesson_complete_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Outlined.CheckCircle else Icons.Outlined.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isDone) "সম্পন্ন হয়েছে (আনমার্ক করুন)" else "পাঠটি সম্পন্ন চিহ্ন দিন",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        if (lesson.nextLessonId != null) {
                            OutlinedButton(
                                onClick = { onOpenLesson(lesson.nextLessonId) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = "পরবর্তী পাঠ",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoSansBengaliFontFamily)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLegend) {
        TajweedLegendSheet(onDismiss = { showLegend = false })
    }
}
