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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AppBranding
import com.example.data.local.entity.TranslationLanguageEntity
import com.example.data.preferences.AppThemeStyle
import com.example.data.preferences.AppearanceMode
import com.example.data.preferences.ArabicFontOption
import com.example.data.preferences.UserPreferences
import com.example.ui.components.AdaptiveContentContainer
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CleanAccentLight
import com.example.ui.theme.CleanBgLight
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalBrandTokens
import com.example.ui.theme.NotoSansBengaliFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    languages: List<TranslationLanguageEntity>,
    onSetThemeStyle: (AppThemeStyle) -> Unit,
    onSetAppearanceMode: (AppearanceMode) -> Unit,
    onSetArabicFont: (ArabicFontOption) -> Unit,
    onSetArabicFontSize: (Float) -> Unit,
    onSetTranslationFontSize: (Float) -> Unit,
    onSetPrimaryLanguage: (String) -> Unit,
    onSetSecondaryLanguage: (String) -> Unit,
    onSetShowDualTranslation: (Boolean) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onSetTasbihHaptics: (Boolean) -> Unit,
    onSetRemindersEnabled: (Boolean) -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenCredits: () -> Unit
) {
    val tokens = LocalBrandTokens.current
    var pickerTarget by remember { mutableStateOf<String?>(null) } // "primary" or "secondary"

    val primaryLang = languages.firstOrNull { it.code == preferences.primaryLanguageCode }
    val secondaryLang = languages.firstOrNull { it.code == preferences.secondaryLanguageCode }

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
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Themes, typography, 27-language packs & offline controls",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Dual Visual Theme Selector (Theme A vs Theme B)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Visual Theme")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ThemePreviewCard(
                            title = "Premium Islamic",
                            subtitle = "Emerald & Gold",
                            swatchBg = EmeraldDeep,
                            swatchAccent = GoldPrimary,
                            selected = preferences.themeStyle == AppThemeStyle.PREMIUM_ISLAMIC,
                            onClick = { onSetThemeStyle(AppThemeStyle.PREMIUM_ISLAMIC) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_premium_card")
                        )
                        ThemePreviewCard(
                            title = "Simple & Clean",
                            subtitle = "White & Minimal",
                            swatchBg = CleanBgLight,
                            swatchAccent = CleanAccentLight,
                            selected = preferences.themeStyle == AppThemeStyle.SIMPLE_CLEAN,
                            onClick = { onSetThemeStyle(AppThemeStyle.SIMPLE_CLEAN) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_clean_card")
                        )
                    }
                }
            }

            // Appearance Mode (System / Light / Dark)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = "Appearance Mode")
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        AppearanceMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = AppearanceMode.entries.size),
                                onClick = { onSetAppearanceMode(mode) },
                                selected = preferences.appearanceMode == mode
                            ) {
                                Text(mode.label)
                            }
                        }
                    }
                }
            }

            // Typography + Live Preview
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Reading Typography",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ArabicFontOption.entries.forEach { option ->
                                FilterChip(
                                    selected = preferences.arabicFont == option,
                                    onClick = { onSetArabicFont(option) },
                                    label = { Text(option.label) }
                                )
                            }
                        }
                        // Live Sample Box
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = tokens.arabicFontFamily,
                                        fontSize = preferences.arabicFontSizeSp.sp,
                                        lineHeight = (preferences.arabicFontSizeSp * 1.55f).sp,
                                        textDirection = TextDirection.Rtl
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "পরম করুণাময় অসীম দয়ালু আল্লাহর নামে।",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontSize = preferences.translationFontSizeSp.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "Arabic Font Size: ${preferences.arabicFontSizeSp.toInt()} sp",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Slider(
                                value = preferences.arabicFontSizeSp,
                                onValueChange = onSetArabicFontSize,
                                valueRange = 18f..42f
                            )
                        }

                        Column {
                            Text(
                                text = "Translation Font Size: ${preferences.translationFontSizeSp.toInt()} sp",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Slider(
                                value = preferences.translationFontSizeSp,
                                onValueChange = onSetTranslationFontSize,
                                valueRange = 12f..24f
                            )
                        }
                    }
                }
            }

            // Multilingual Translations (27 Languages)
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = "Translations (${languages.size} Languages)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        SettingsRow(
                            icon = Icons.Outlined.Translate,
                            title = "Primary Translation",
                            subtitle = "${primaryLang?.englishName ?: "Bengali"} (${primaryLang?.nativeName ?: "বাংলা"})",
                            onClick = { pickerTarget = "primary" }
                        )
                        SettingsRow(
                            icon = Icons.Outlined.Translate,
                            title = "Secondary Translation",
                            subtitle = "${secondaryLang?.englishName ?: "English"} (${secondaryLang?.nativeName ?: "English"})",
                            onClick = { pickerTarget = "secondary" }
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Show Dual Translations",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Display Arabic + two translations together",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = preferences.showDualTranslation,
                                onCheckedChange = onSetShowDualTranslation
                            )
                        }
                    }
                }
            }

            // Daily Goal & Preferences
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Reading Goal & Feedback",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Daily Goal: ${preferences.dailyAyahGoal} ayahs",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = preferences.dailyAyahGoal.toFloat(),
                            onValueChange = { onSetDailyGoal(it.toInt()) },
                            valueRange = 5f..100f
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Tasbih Haptic Vibration", style = MaterialTheme.typography.titleSmall)
                            Switch(
                                checked = preferences.tasbihHapticsEnabled,
                                onCheckedChange = onSetTasbihHaptics
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Reading Reminder Preference", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Scheduled notifications prepared in Stage 7",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = preferences.remindersEnabled,
                                onCheckedChange = onSetRemindersEnabled
                            )
                        }
                    }
                }
            }

            // Offline, Cloud & Legal
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        SettingsRow(
                            icon = Icons.Outlined.CloudDownload,
                            title = "Offline Downloads & Dataset Import",
                            subtitle = "Import verified Uthmani & translation JSON packs",
                            onClick = onOpenDownloads
                        )
                        SettingsRow(
                            icon = Icons.Outlined.CloudOff,
                            title = "Cloud Backup (Optional — Stage 7)",
                            subtitle = "Local reading works fully without signing in",
                            onClick = {}
                        )
                        SettingsRow(
                            icon = Icons.Outlined.Info,
                            title = "About, Privacy & Data Sources",
                            subtitle = "Religious integrity policy & dataset licenses",
                            onClick = onOpenCredits
                        )
                    }
                }
            }

            // Clearly visible About AL-QURAN DIGITAL Branding Card
            item {
                val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.ic_quran_logo_fg) else null
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenCredits)
                        .testTag("settings_about_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape),
                            shape = CircleShape,
                            color = Color(0xFF063525),
                            border = BorderStroke(1.dp, tokens.goldAccent.copy(alpha = 0.6f))
                        ) {
                            AsyncImage(
                                model = R.drawable.ic_quran_logo_fg,
                                contentDescription = stringResource(R.string.cd_app_emblem),
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.about_screen_title),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = AppBranding.poweredByText(),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = AppBranding.developerLabel(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = AppBranding.versionLabel(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Text(
                    text = "${AppBranding.officialAppName()} · ${AppBranding.versionLabel()} · ${AppBranding.poweredByText()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (pickerTarget != null) {
        val currentCode = if (pickerTarget == "primary") preferences.primaryLanguageCode else preferences.secondaryLanguageCode
        ModalBottomSheet(onDismissRequest = { pickerTarget = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = if (pickerTarget == "primary") "Select Primary Language (27)" else "Select Secondary Language (27)",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Bengali and English are defaults. Non-installed languages await verified offline dataset packs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(languages, key = { it.code }) { lang ->
                        val isSelected = lang.code == currentCode
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    if (pickerTarget == "primary") onSetPrimaryLanguage(lang.code)
                                    else onSetSecondaryLanguage(lang.code)
                                    pickerTarget = null
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${lang.englishName} · ${lang.nativeName}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Text(
                                        text = "${lang.direction} · ${if (lang.isInstalled) "Installed" else "Pending verified dataset"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
                TextButton(
                    onClick = { pickerTarget = null },
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(vertical = 8.dp)
                ) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    title: String,
    subtitle: String,
    swatchBg: Color,
    swatchAccent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalBrandTokens.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else tokens.cardBorder
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(swatchBg)
                    .padding(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(swatchAccent, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .width(46.dp)
                            .height(8.dp)
                            .background(swatchAccent.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Selected theme",
                        tint = swatchAccent,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
