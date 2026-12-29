package com.example.academy.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MakharijScreen(
    progressList: List<LessonProgressEntity>,
    onMarkVisited: (lessonId: String, levelNumber: Int, moduleId: String) -> Unit,
    onToggleComplete: (lessonId: String, levelNumber: Int, moduleId: String, completed: Boolean) -> Unit,
    onOpenQuiz: () -> Unit,
    onBack: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    val areas = AcademyCurriculumData.makharijAreas
    var selectedId by rememberSaveable { mutableStateOf(areas.first().id) }
    val selected = areas.firstOrNull { it.id == selectedId } ?: areas.first()
    val completedSet = remember(progressList) {
        progressList.filter { it.isCompleted }.map { it.lessonId }.toSet()
    }

    LaunchedEffect(selected.id) {
        onMarkVisited("makharij_${selected.id}", 5, "makharij")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "মাখারিজুল হুরূফ (৫ স্থান)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "5 Principal Articulation Areas",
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
                    .testTag("makharij_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Clean schematic zone map (honest non-anatomical diagram)
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "প্রতীকী উচ্চারণ-অঞ্চল চিত্র (Schematic Map)",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "নন-অ্যানাটমিকাল গাইড",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            MakharijSchematicCanvas(
                                selectedAreaId = selected.id,
                                goldAccent = tokens.goldAccent,
                                primaryColor = MaterialTheme.colorScheme.primary,
                                surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                areas.forEach { area ->
                                    val isDone = "makharij_${area.id}" in completedSet
                                    FilterChip(
                                        selected = area.id == selected.id,
                                        onClick = { selectedId = area.id },
                                        label = {
                                            Text(
                                                text = "${area.order}. ${area.arabicName}",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = tokens.arabicFontFamily
                                                )
                                            )
                                        },
                                        leadingIcon = if (isDone) {
                                            { Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                        } else null,
                                        modifier = Modifier.testTag("makharij_chip_${area.id}")
                                    )
                                }
                            }
                        }
                    }
                }

                // Selected Area Detail
                item {
                    val isDone = "makharij_${selected.id}" in completedSet
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = selected.bengaliName,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = NotoSansBengaliFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = selected.englishName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = selected.arabicName,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = tokens.arabicFontFamily,
                                        textDirection = TextDirection.Rtl
                                    ),
                                    color = tokens.goldAccent
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                selected.letters.forEach { glyph ->
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(tokens.goldSoftContainer, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = glyph,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = tokens.arabicFontFamily
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Text(
                                text = selected.descriptionBn,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    lineHeight = 22.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = selected.descriptionEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            selected.subPointsBn.forEach { point ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Text("• ", color = tokens.goldAccent, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = point,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = NotoSansBengaliFontFamily,
                                            lineHeight = 19.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "সাধারণ ভুল: ${selected.commonMistakeBn}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = selected.correctVsWrongNoteBn,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoSansBengaliFontFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = { onToggleComplete("makharij_${selected.id}", 5, "makharij", !isDone) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = if (isDone) "সম্পন্ন হয়েছে (আনমার্ক করুন)" else "এই মাখরাজটি সম্পন্ন চিহ্ন দিন",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoSansBengaliFontFamily)
                                )
                            }
                        }
                    }
                }

                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenQuiz),
                        shape = RoundedCornerShape(16.dp),
                        color = tokens.goldSoftContainer.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, tokens.goldAccent.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "মাখারিজ কুইজ দিয়ে যাচাই করুন",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text("শুরু →", color = tokens.goldAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MakharijSchematicCanvas(
    selectedAreaId: String,
    goldAccent: Color,
    primaryColor: Color,
    surfaceVariant: Color
) {
    // Simple conceptual 5-zone cross-section block schematic (non-anatomical by design).
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        val w = size.width
        val h = size.height

        fun fillFor(id: String) = if (id == selectedAreaId) goldAccent.copy(alpha = 0.35f) else surfaceVariant.copy(alpha = 0.65f)
        fun strokeFor(id: String) = if (id == selectedAreaId) goldAccent else primaryColor.copy(alpha = 0.35f)
        fun strokeWidth(id: String) = if (id == selectedAreaId) 5f else 2f

        // 5. Khayshum (top nasal channel)
        drawRoundRect(
            color = fillFor("khayshum"),
            topLeft = Offset(w * 0.14f, h * 0.08f),
            size = Size(w * 0.56f, h * 0.2f),
            cornerRadius = CornerRadius(24f, 24f)
        )
        drawRoundRect(
            color = strokeFor("khayshum"),
            topLeft = Offset(w * 0.14f, h * 0.08f),
            size = Size(w * 0.56f, h * 0.2f),
            cornerRadius = CornerRadius(24f, 24f),
            style = Stroke(width = strokeWidth("khayshum"))
        )

        // 4. Shafatan (front lips)
        drawRoundRect(
            color = fillFor("shafatan"),
            topLeft = Offset(w * 0.05f, h * 0.36f),
            size = Size(w * 0.14f, h * 0.34f),
            cornerRadius = CornerRadius(22f, 22f)
        )
        drawRoundRect(
            color = strokeFor("shafatan"),
            topLeft = Offset(w * 0.05f, h * 0.36f),
            size = Size(w * 0.14f, h * 0.34f),
            cornerRadius = CornerRadius(22f, 22f),
            style = Stroke(width = strokeWidth("shafatan"))
        )

        // 3. Lisan (center tongue zone)
        drawRoundRect(
            color = fillFor("lisan"),
            topLeft = Offset(w * 0.23f, h * 0.48f),
            size = Size(w * 0.45f, h * 0.24f),
            cornerRadius = CornerRadius(22f, 22f)
        )
        drawRoundRect(
            color = strokeFor("lisan"),
            topLeft = Offset(w * 0.23f, h * 0.48f),
            size = Size(w * 0.45f, h * 0.24f),
            cornerRadius = CornerRadius(22f, 22f),
            style = Stroke(width = strokeWidth("lisan"))
        )

        // 1. Jawf (open oral-throat cavity)
        drawRoundRect(
            color = fillFor("jawf"),
            topLeft = Offset(w * 0.23f, h * 0.32f),
            size = Size(w * 0.58f, h * 0.13f),
            cornerRadius = CornerRadius(18f, 18f)
        )
        drawRoundRect(
            color = strokeFor("jawf"),
            topLeft = Offset(w * 0.23f, h * 0.32f),
            size = Size(w * 0.58f, h * 0.13f),
            cornerRadius = CornerRadius(18f, 18f),
            style = Stroke(width = strokeWidth("jawf"))
        )

        // 2. Halq (throat channel on right)
        drawRoundRect(
            color = fillFor("halq"),
            topLeft = Offset(w * 0.74f, h * 0.36f),
            size = Size(w * 0.2f, h * 0.56f),
            cornerRadius = CornerRadius(24f, 24f)
        )
        drawRoundRect(
            color = strokeFor("halq"),
            topLeft = Offset(w * 0.74f, h * 0.36f),
            size = Size(w * 0.2f, h * 0.56f),
            cornerRadius = CornerRadius(24f, 24f),
            style = Stroke(width = strokeWidth("halq"))
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SifaatScreen(
    onOpenQuranVerse: (surah: Int, ayah: Int) -> Unit,
    onOpenQuiz: () -> Unit,
    onBack: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    var filterMode by rememberSaveable { mutableStateOf("ALL") } // ALL, OPPOSITE, SOLO
    val itemsList = remember(filterMode) {
        when (filterMode) {
            "OPPOSITE" -> AcademyCurriculumData.sifaatItems.filter { it.hasOpposite }
            "SOLO" -> AcademyCurriculumData.sifaatItems.filter { !it.hasOpposite }
            else -> AcademyCurriculumData.sifaatItems
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "সিফাতুল হুরূফ (১৮টি)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Characteristics of Arabic Letters",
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
                    .testTag("sifaat_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = filterMode == "ALL",
                            onClick = { filterMode = "ALL" },
                            label = { Text("সব (১৮)", style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoSansBengaliFontFamily)) }
                        )
                        FilterChip(
                            selected = filterMode == "OPPOSITE",
                            onClick = { filterMode = "OPPOSITE" },
                            label = { Text("বিপরীতসহ", style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoSansBengaliFontFamily)) }
                        )
                        FilterChip(
                            selected = filterMode == "SOLO",
                            onClick = { filterMode = "SOLO" },
                            label = { Text("বিপরীতছাড়া", style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoSansBengaliFontFamily)) }
                        )
                    }
                }

                items(itemsList, key = { it.id }) { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenQuranVerse(item.exampleRef.surahNumber, item.exampleRef.ayahNumber) },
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.bengaliName} · ${item.englishName}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = NotoSansBengaliFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (item.pairLabel != null) {
                                        Text(
                                            text = item.pairLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Text(
                                    text = item.arabicName,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = tokens.arabicFontFamily,
                                        textDirection = TextDirection.Rtl
                                    ),
                                    color = tokens.goldAccent
                                )
                            }
                            Text(
                                text = "হরফসমূহ: ${item.letters}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = tokens.arabicFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = item.explanationBn,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    lineHeight = 20.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.explanationEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Info, contentDescription = null, tint = tokens.goldAccent, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "উদাহরণ (${item.exampleRef.labelBn}): ${item.exampleRef.arabicSnippet}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = tokens.arabicFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = onOpenQuiz,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "সিফাত কুইজ শুরু করুন",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoSansBengaliFontFamily)
                        )
                    }
                }
            }
        }
    }
}
