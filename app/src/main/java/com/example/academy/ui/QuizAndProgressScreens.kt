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
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.data.AcademyCurriculumData
import com.example.academy.data.ArabicLettersData
import com.example.data.local.entity.AcademyStatsEntity
import com.example.data.local.entity.LessonProgressEntity
import com.example.data.local.entity.QuizAttemptEntity
import com.example.ui.components.AdaptiveContentContainer
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalBrandTokens
import com.example.ui.theme.NotoSansBengaliFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademyQuizScreen(
    moduleId: String,
    onSubmitScore: (moduleId: String, lessonId: String, score: Int, total: Int) -> Unit,
    onOpenProgress: () -> Unit,
    onBack: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    val questions = remember(moduleId) {
        val filtered = if (moduleId == "all") {
            AcademyCurriculumData.quizQuestions
        } else {
            AcademyCurriculumData.quizQuestions.filter { it.moduleId == moduleId }
        }
        if (filtered.isNotEmpty()) filtered else AcademyCurriculumData.quizQuestions
    }

    var currentIndex by rememberSaveable(moduleId) { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable(moduleId, currentIndex) { mutableStateOf<Int?>(null) }
    var correctCount by rememberSaveable(moduleId) { mutableIntStateOf(0) }
    var finished by rememberSaveable(moduleId) { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "অনুশীলন কুইজ · Practice Quiz",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = if (finished) "ফলাফল সারাংশ" else "প্রশ্ন ${currentIndex + 1} / ${questions.size}",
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
                    .testTag("academy_quiz_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (finished) {
                    val percent = if (questions.isNotEmpty()) (correctCount * 100) / questions.size else 0
                    val passed = percent >= 70
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (passed) tokens.statusSuccess else tokens.goldAccent
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (passed) Icons.Outlined.CheckCircle else Icons.Outlined.Refresh,
                                    contentDescription = null,
                                    tint = if (passed) tokens.statusSuccess else tokens.goldAccent,
                                    modifier = Modifier.size(56.dp)
                                )
                                Text(
                                    text = "$correctCount / ${questions.size} ($percent%)",
                                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (passed) "মাশাআল্লাহ! দারুণ ফলাফল — পাঠটি সম্পন্ন হয়েছে।" else "আরও একটু অনুশীলন করুন — ৭০% পেলে মাস্টারি সম্পন্ন হবে।",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "আপনার স্কোরটি অফলাইন Room ডেটাবেসে সংরক্ষিত হয়েছে।",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    currentIndex = 0
                                    selectedOption = null
                                    correctCount = 0
                                    finished = false
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("আবার চেষ্টা করুন", style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoSansBengaliFontFamily))
                            }
                            Button(
                                onClick = onOpenProgress,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("অগ্রগতি দেখুন", style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoSansBengaliFontFamily))
                            }
                        }
                    }
                } else {
                    val q = questions[currentIndex]
                    item {
                        LinearProgressIndicator(
                            progress = { (currentIndex + 1).toFloat() / questions.size.coerceAtLeast(1) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary
                        )
                    }
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, tokens.cardBorder)
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (q.arabicHighlight != null) {
                                    Text(
                                        text = q.arabicHighlight,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFamily = tokens.arabicFontFamily,
                                            fontSize = 30.sp,
                                            textDirection = TextDirection.Rtl
                                        ),
                                        color = tokens.goldAccent,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Text(
                                    text = q.promptBn,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 25.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = q.promptEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    items(q.options.size) { optIdx ->
                        val isAnswered = selectedOption != null
                        val isChosen = selectedOption == optIdx
                        val isCorrect = optIdx == q.correctIndex
                        val borderColor = when {
                            isAnswered && isCorrect -> tokens.statusSuccess
                            isAnswered && isChosen && !isCorrect -> MaterialTheme.colorScheme.error
                            else -> tokens.cardBorder
                        }
                        val bgColor = when {
                            isAnswered && isCorrect -> tokens.statusSuccess.copy(alpha = 0.14f)
                            isAnswered && isChosen && !isCorrect -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.surface
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = !isAnswered) {
                                    selectedOption = optIdx
                                    if (optIdx == q.correctIndex) {
                                        correctCount += 1
                                    }
                                }
                                .testTag("quiz_option_$optIdx"),
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            border = BorderStroke(if (isAnswered && (isCorrect || isChosen)) 2.dp else 1.dp, borderColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = q.options[optIdx],
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isAnswered && isCorrect) {
                                    Icon(Icons.Outlined.CheckCircle, contentDescription = "Correct", tint = tokens.statusSuccess)
                                } else if (isAnswered && isChosen && !isCorrect) {
                                    Icon(Icons.Outlined.Cancel, contentDescription = "Incorrect", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }

                    if (selectedOption != null) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = tokens.goldSoftContainer.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, tokens.goldAccent.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (selectedOption == q.correctIndex) "সঠিক উত্তর!" else "সঠিক নয় — ব্যাখ্যা দেখুন:",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = NotoSansBengaliFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (selectedOption == q.correctIndex) tokens.statusSuccess else MaterialTheme.colorScheme.error
                                    )
                                    Text(
                                        text = q.explanationBn,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = {
                                    if (currentIndex < questions.lastIndex) {
                                        currentIndex += 1
                                        selectedOption = null
                                    } else {
                                        val finalScore = correctCount
                                        val targetLessonId = questions.first().lessonId
                                        onSubmitScore(moduleId, targetLessonId, finalScore, questions.size)
                                        finished = true
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_next_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = if (currentIndex < questions.lastIndex) "পরবর্তী প্রশ্ন" else "ফলাফল দেখুন",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    )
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademyProgressScreen(
    progressList: List<LessonProgressEntity>,
    attempts: List<QuizAttemptEntity>,
    stats: AcademyStatsEntity?,
    onOpenRoute: (String) -> Unit,
    onBack: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    val completedCount = remember(progressList) { progressList.count { it.isCompleted } }
    val lettersDone = remember(progressList) { progressList.count { it.lessonId.startsWith("letter_") && it.isCompleted } }
    val weakAreas = remember(progressList) { progressList.filter { it.needsRevision } }
    val totalTrackable = ArabicLettersData.allLetters.size + AcademyCurriculumData.lessons.size
    val avgQuiz = remember(attempts) {
        if (attempts.isEmpty()) 0 else attempts.map { it.scorePercent }.average().toInt()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "আমার শেখার অগ্রগতি",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "My Learning Progress & Revision Queue",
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
                    .testTag("academy_progress_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Summary KPI Row
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard("স্ট্রিক", "${stats?.streakDays ?: 0} দিন", Icons.Outlined.LocalFireDepartment, Modifier.weight(1f))
                        StatCard("সম্পন্ন পাঠ", "$completedCount/$totalTrackable", Icons.Outlined.School, Modifier.weight(1f))
                        StatCard("কুইজ গড়", "$avgQuiz%", Icons.Outlined.Quiz, Modifier.weight(1f))
                    }
                }

                // Alphabet Mastery Progress
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "আরবি হরফ আয়ত্ত (২৮টি)",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text("$lettersDone / 28", fontWeight = FontWeight.Bold, color = tokens.goldAccent)
                            }
                            LinearProgressIndicator(
                                progress = { (lettersDone / 28f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Weak Areas / Revision Queue
                item { SectionHeader(title = "পুনরায় অনুশীলন প্রয়োজন · Weak Areas") }
                if (weakAreas.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, tokens.cardBorder)
                        ) {
                            Text(
                                text = "কোনো দুর্বল অধ্যায় নেই! অনুশীলন চালিয়ে যেতে কুইজ দিন।",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(weakAreas, key = { it.lessonId }) { item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    when {
                                        item.lessonId.startsWith("letter_") -> onOpenRoute("academy/letter/${item.lessonId.removePrefix("letter_")}")
                                        else -> onOpenRoute("academy/lesson/${item.lessonId}")
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.lessonId,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "সেরা স্কোর: ${item.bestScorePercent}% · রিভিশন দিন",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                            }
                        }
                    }
                }

                // Recent Quiz Attempts
                item { SectionHeader(title = "সাম্প্রতিক কুইজ ফলাফল · Quiz History") }
                if (attempts.isEmpty()) {
                    item {
                        Button(
                            onClick = { onOpenRoute("academy/quiz/all") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("প্রথম কুইজ শুরু করুন", style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoSansBengaliFontFamily))
                        }
                    }
                } else {
                    items(attempts.take(10), key = { it.attemptId }) { attempt ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, tokens.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = attempt.moduleId.uppercase(),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${attempt.score} / ${attempt.totalQuestions} সঠিক",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${attempt.scorePercent}%",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (attempt.scorePercent >= 70) tokens.statusSuccess else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    val tokens = LocalBrandTokens.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, tokens.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tokens.goldAccent, modifier = Modifier.size(20.dp))
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
