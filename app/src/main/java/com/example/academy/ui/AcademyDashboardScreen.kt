package com.example.academy.ui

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Abc
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.data.AcademyCurriculumData
import com.example.academy.data.ArabicLettersData
import com.example.academy.data.TajweedAnnotationValidator
import com.example.data.local.entity.AcademyStatsEntity
import com.example.data.local.entity.LessonProgressEntity
import com.example.ui.components.AdaptiveContentContainer
import com.example.ui.components.IqrafulBrandingFooter
import com.example.ui.components.SectionHeader
import com.example.ui.components.ThemedHeroBanner
import com.example.ui.theme.LocalBrandTokens
import com.example.ui.theme.NotoSansBengaliFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademyDashboardScreen(
    progressList: List<LessonProgressEntity>,
    stats: AcademyStatsEntity?,
    onNavigateRoute: (String) -> Unit,
    onBack: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    var showTajweedSheet by rememberSaveable { mutableStateOf(false) }

    val completedCount = remember(progressList) { progressList.count { it.isCompleted } }
    val totalTrackable = ArabicLettersData.allLetters.size + AcademyCurriculumData.lessons.size
    val masteryFraction = if (totalTrackable > 0) (completedCount.toFloat() / totalTrackable).coerceIn(0f, 1f) else 0f
    val streakDays = stats?.streakDays ?: 0
    val hasStarted = stats?.lastLessonId != null

    val continueRoute = remember(stats?.lastLessonId) {
        val last = stats?.lastLessonId
        when {
            last == null -> "academy/lesson/intro_start"
            last.startsWith("letter_") -> "academy/letter/${last.removePrefix("letter_")}"
            last.startsWith("makharij_") -> "academy/makharij"
            last.startsWith("sifaat_") -> "academy/sifaat"
            AcademyCurriculumData.lessons.any { it.id == last } -> "academy/lesson/$last"
            else -> "academy/lesson/intro_start"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "কুরআন শিক্ষা",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Quran Learning Academy",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("academy_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showTajweedSheet = true },
                        modifier = Modifier.testTag("academy_tajweed_legend_button")
                    ) {
                        Icon(Icons.Outlined.Palette, contentDescription = "Tajweed Color Legend")
                    }
                    IconButton(
                        onClick = { onNavigateRoute("academy/progress") },
                        modifier = Modifier.testTag("academy_progress_button")
                    ) {
                        Icon(Icons.Outlined.BarChart, contentDescription = "My Learning Progress")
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
                    .testTag("academy_dashboard"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Banner
                item {
                    ThemedHeroBanner(height = 200.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "رَبِّ زِدْنِي عِلْمًا",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = tokens.arabicFontFamily,
                                        fontSize = 24.sp,
                                        textDirection = TextDirection.Rtl
                                    ),
                                    color = if (tokens.isPremiumIslamic) tokens.goldAccent else tokens.heroContent
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "শূন্য থেকে শুদ্ধ কুরআন পাঠ",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = tokens.heroContent
                                )
                                Text(
                                    text = "Step-by-step Beginner to Advanced · Hafs 'an 'Asim",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.heroContent.copy(alpha = 0.85f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "সম্পন্ন: $completedCount / $totalTrackable",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = tokens.heroContent
                                )
                                Button(
                                    onClick = { onNavigateRoute(continueRoute) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary,
                                        contentColor = if (tokens.isPremiumIslamic) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onPrimary
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("academy_primary_cta")
                                ) {
                                    Text(
                                        text = if (hasStarted) "চালিয়ে যান" else "শুরু করুন",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = NotoSansBengaliFontFamily,
                                            fontWeight = FontWeight.Bold
                                        )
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

                // Mastery & Streak Summary Card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onNavigateRoute("academy/progress") }
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "আমার শেখার অগ্রগতি · My Progress",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${(masteryFraction * 100).toInt()}%",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = tokens.goldAccent
                                )
                            }
                            LinearProgressIndicator(
                                progress = { masteryFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "স্ট্রিক: $streakDays দিন",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoSansBengaliFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "লেভেল: ${stats?.currentLevelNumber ?: 1} / 9",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoSansBengaliFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "বিস্তারিত দেখুন →",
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

                // Scholarly Review & Audio Transparency Banner (Stage 2.6 Honest Audit)
                item {
                    val reviewedCount = remember {
                        AcademyCurriculumData.lessons.count {
                            it.review.reviewStatus != com.example.academy.data.TeacherReviewStatus.PENDING
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = tokens.goldSoftContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, tokens.goldAccent.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Verified,
                                    contentDescription = null,
                                    tint = tokens.goldAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "যাচাইকরণ ও পর্যালোচনা অবস্থা · Audit Status",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "• পাঠ্যক্রম: হাফস আন আসিম (শাতিবিয়্যাহ) · ${AcademyCurriculumData.lessons.size}টি পাঠ, ২৮টি হরফ, ৫টি মাখারিজ, ১৮টি সিফাত।\n• কুরআনের উদাহরণ: Tanzil quran-uthmani v1.1 (CC BY 3.0) এর সাথে হুবহু যাচাইকৃত।\n• শিক্ষক পর্যালোচনা: $reviewedCount / ${AcademyCurriculumData.lessons.size} (বাকি মুলতুবি / Pending)।\n• অডিও: ${TajweedAnnotationValidator.currentTeacherAudioStatus.summaryEn}\n• রঙিন তাজবীদ ওভারলে: ${TajweedAnnotationValidator.currentOverlayStatus.coveredCount} / 6,236 আয়াত (মুলতুবি)।",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    lineHeight = 19.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Core Modules Grid (Quick Topics)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = "শিক্ষা বিভাগসমূহ · Core Topics")
                        val topics = listOf(
                            Triple("২৮ আরবি হরফ", "Alphabet", Icons.Outlined.Abc to "academy/letters"),
                            Triple("বিভ্রান্তিকর জোড়া", "8 Confused Pairs", Icons.Outlined.CompareArrows to "academy/confused"),
                            Triple("হরফ যুক্ত করা", "Joining Forms", Icons.Outlined.Link to "academy/forms"),
                            Triple("হরকত (স্বরচিহ্ন)", "Harakat", Icons.Outlined.AutoStories to "academy/lesson/harakat_basic"),
                            Triple("তানভীন", "Tanween", Icons.Outlined.AutoStories to "academy/lesson/tanween_lesson"),
                            Triple("সুকূন ও তাশদীদ", "Sukoon & Shaddah", Icons.Outlined.AutoStories to "academy/lesson/sukoon_shaddah"),
                            Triple("মাখারিজ (৫ স্থান)", "Makharij", Icons.Outlined.RecordVoiceOver to "academy/makharij"),
                            Triple("সিফাত (১৮টি)", "Sifaat", Icons.Outlined.Layers to "academy/sifaat"),
                            Triple("নূন সাকিনাহ", "Noon & Tanween", Icons.Outlined.MenuBook to "academy/lesson/noon_sakinah"),
                            Triple("মীম সাকিনাহ", "Meem Sakinah", Icons.Outlined.GraphicEq to "academy/lesson/meem_sakinah"),
                            Triple("গুন্নাহ (৪ স্তর)", "Ghunnah", Icons.Outlined.GraphicEq to "academy/lesson/ghunnah_rules"),
                            Triple("কলকলাহ", "Qalqalah", Icons.Outlined.GraphicEq to "academy/lesson/qalqalah_rules"),
                            Triple("মাদ্দের নিয়ম", "Madd (Hafs)", Icons.Outlined.School to "academy/lesson/madd_rules"),
                            Triple("রা ও লাম তাফখীম", "Raa & Laam", Icons.Outlined.School to "academy/lesson/raa_and_laam"),
                            Triple("হামযাতুল ওয়াসল", "Wasl & Sun/Moon", Icons.Outlined.MenuBook to "academy/lesson/hamzah_lam_rules"),
                            Triple("ওয়াকফ ও ১৫ সিজদা", "Waqf & Sajdah", Icons.Outlined.PauseCircle to "academy/lesson/waqf_ibtida"),
                            Triple("অনুশীলন কুইজ", "Practice Tests (16)", Icons.Outlined.Quiz to "academy/quiz/all"),
                            Triple("আমার অগ্রগতি", "Progress", Icons.Outlined.BarChart to "academy/progress")
                        )
                        topics.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { (titleBn, titleEn, iconRoute) ->
                                    TopicGridCard(
                                        titleBn = titleBn,
                                        titleEn = titleEn,
                                        icon = iconRoute.first,
                                        modifier = Modifier.weight(1f),
                                        onClick = { onNavigateRoute(iconRoute.second) }
                                    )
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // 9 Structured Levels
                item {
                    SectionHeader(title = "৯টি ধাপ · Beginner to Advanced")
                }
                items(AcademyCurriculumData.levels, key = { it.number }) { level ->
                    val levelCompleted = progressList.count { it.levelNumber == level.number && it.isCompleted }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onNavigateRoute(level.targetRoute) }
                            .testTag("academy_level_${level.number}"),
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
                                    .size(44.dp)
                                    .background(
                                        if (levelCompleted > 0) tokens.statusSuccess.copy(alpha = 0.16f)
                                        else tokens.goldSoftContainer,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (levelCompleted > 0 && level.number != 2) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = "Completed",
                                        tint = tokens.statusSuccess,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${level.number}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${level.titleBn} · ${level.titleEn}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = level.descriptionBn,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = NotoSansBengaliFontFamily
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Documented Hafs 'an 'Asim Teaching Conventions
                item {
                    SectionHeader(title = "হাফস আন আসিম শিক্ষণ নীতি · Conventions")
                }
                items(AcademyCurriculumData.conventionNotes, key = { it.id }) { note ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${note.topicBn} · ${note.topicEn}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = note.standardHafsShatibiyyah,
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.goldAccent
                            )
                            Text(
                                text = note.notableDifferenceBn,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    lineHeight = 19.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    IqrafulBrandingFooter(showDeveloper = false)
                }
                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }

    if (showTajweedSheet) {
        TajweedLegendSheet(onDismiss = { showTajweedSheet = false })
    }
}

@Composable
private fun TopicGridCard(
    titleBn: String,
    titleEn: String,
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
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(tokens.goldSoftContainer, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = titleEn,
                    tint = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleBn,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = NotoSansBengaliFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = titleEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
