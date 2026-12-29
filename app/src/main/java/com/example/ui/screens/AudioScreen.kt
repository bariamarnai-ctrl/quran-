package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.QariEntity
import com.example.data.local.entity.SurahEntity
import com.example.data.preferences.UserPreferences
import com.example.ui.components.AdaptiveContentContainer
import com.example.ui.components.IslamicStarBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.ThemedHeroBanner
import com.example.ui.state.AudioPlayerUiState
import com.example.ui.theme.LocalBrandTokens

@Composable
fun AudioScreen(
    preferences: UserPreferences,
    audioState: AudioPlayerUiState,
    surahs: List<SurahEntity>,
    qaris: List<QariEntity>,
    onSelectQari: (String) -> Unit,
    onSelectSurah: (Int) -> Unit,
    onStepSurah: (Int) -> Unit,
    onTogglePlayback: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onOpenDownloads: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    val currentSurah = surahs.firstOrNull { it.number == audioState.selectedSurahNumber }
    val currentQari = qaris.firstOrNull { it.id == audioState.selectedQariId } ?: qaris.firstOrNull()
    val speedOptions = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

    AdaptiveContentContainer {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Audio Recitation",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Verified Qaris · Media3-ready architecture",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Now Playing Showcase Card
            item {
                ThemedHeroBanner(height = 240.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "SELECTED SURAH",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                    color = if (tokens.isPremiumIslamic) tokens.goldAccent else tokens.heroContent.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = currentSurah?.transliteration ?: "Al-Fatihah",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = tokens.heroContent
                                )
                                Text(
                                    text = currentQari?.name ?: "Mishary Rashid Alafasy",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.heroContent.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = currentSurah?.arabicName ?: "الفاتحة",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = tokens.arabicFontFamily,
                                    textDirection = TextDirection.Rtl
                                ),
                                color = if (tokens.isPremiumIslamic) tokens.goldAccent else tokens.heroContent
                            )
                        }

                        Column {
                            Slider(
                                value = 0f,
                                onValueChange = {},
                                enabled = false,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "00:00",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.heroContent.copy(alpha = 0.75f)
                                )
                                Text(
                                    text = "Offline audio not downloaded",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.heroContent.copy(alpha = 0.75f)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = onCycleRepeat) {
                                    Icon(
                                        imageVector = if (preferences.repeatMode == "VERSE") Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                                        contentDescription = "Repeat mode",
                                        tint = if (preferences.repeatMode == "NONE") tokens.heroContent.copy(alpha = 0.7f) else tokens.goldAccent
                                    )
                                }
                                IconButton(onClick = { onStepSurah(-1) }) {
                                    Icon(
                                        imageVector = Icons.Filled.SkipPrevious,
                                        contentDescription = "Previous Surah",
                                        tint = tokens.heroContent,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                FilledIconButton(
                                    onClick = onTogglePlayback,
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary,
                                        contentColor = if (tokens.isPremiumIslamic) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .size(56.dp)
                                        .testTag("audio_play_pause_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Play recitation",
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                IconButton(onClick = { onStepSurah(1) }) {
                                    Icon(
                                        imageVector = Icons.Filled.SkipNext,
                                        contentDescription = "Next Surah",
                                        tint = tokens.heroContent,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                IconButton(onClick = onOpenDownloads) {
                                    Icon(
                                        imageVector = Icons.Outlined.CloudDownload,
                                        contentDescription = "Manage audio downloads",
                                        tint = tokens.heroContent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Honest Status Notice (Never claims audio is offline/playing when unconfigured!)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = tokens.goldSoftContainer.copy(alpha = if (tokens.isDark) 0.65f else 0.9f),
                    border = BorderStroke(1.dp, tokens.goldAccent.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = tokens.goldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = audioState.noticeMessage
                                ?: "Audio integrity policy: No synthetic recitation is generated. Background playback (Media3) & WorkManager downloads activate in Stage 5 once a licensed Qari CDN endpoint is connected.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Playback speed selector
            item {
                Column {
                    SectionHeader(title = "Playback Speed & Repeat (${preferences.repeatMode})")
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(speedOptions) { speed ->
                            FilterChip(
                                selected = preferences.playbackSpeed == speed,
                                onClick = { onSelectSpeed(speed) },
                                label = { Text("${speed}x") }
                            )
                        }
                    }
                }
            }

            // Verified Qaris selector
            item {
                Column {
                    SectionHeader(title = "Verified Qari Catalog")
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(qaris, key = { it.id }) { qari ->
                            val selected = qari.id == audioState.selectedQariId
                            Surface(
                                modifier = Modifier
                                    .width(190.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectQari(qari.id) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    if (selected) 1.5.dp else 1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else tokens.cardBorder
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = qari.arabicName,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = tokens.arabicFontFamily,
                                            textDirection = TextDirection.Rtl
                                        ),
                                        color = if (selected) MaterialTheme.colorScheme.primary else tokens.goldAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = qari.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = qari.style,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "Surah Audio Library (114)")
            }

            items(surahs, key = { it.number }) { surah ->
                val isSelected = surah.number == audioState.selectedSurahNumber
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectSurah(surah.number) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else tokens.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IslamicStarBadge(number = surah.number, size = 40.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = surah.transliteration,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${surah.ayahCount} verses · Not downloaded",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Stream Pending",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
