package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AppBranding
import com.example.ui.components.AdaptiveContentContainer
import com.example.ui.components.IqrafulBrandingFooter
import com.example.ui.components.ThemedHeroBanner
import com.example.ui.theme.LocalBrandTokens
import com.example.ui.theme.NotoSansBengaliFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreditsScreen(onBack: () -> Unit) {
    val tokens = LocalBrandTokens.current
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.ic_quran_logo_fg) else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.about_screen_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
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
                    .testTag("about_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Official Identity Hero Banner
                item {
                    ThemedHeroBanner(height = 236.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape),
                                shape = CircleShape,
                                color = Color(0xFF063525),
                                border = BorderStroke(1.5.dp, tokens.goldAccent)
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
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = AppBranding.officialAppName(),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.6.sp
                                ),
                                color = tokens.heroContent,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = AppBranding.poweredByText(),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.sp
                                ),
                                color = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = tokens.goldSoftContainer.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, tokens.goldAccent.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = AppBranding.versionLabel(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Official Brand & Developer Details Card
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Official Identity",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            IdentityDetailRow(
                                icon = Icons.Outlined.Verified,
                                label = "Brand",
                                value = AppBranding.brandName()
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 10.dp),
                                color = tokens.cardBorder.copy(alpha = 0.6f)
                            )
                            IdentityDetailRow(
                                icon = Icons.Outlined.Info,
                                label = "Branding",
                                value = AppBranding.poweredByText()
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 10.dp),
                                color = tokens.cardBorder.copy(alpha = 0.6f)
                            )
                            IdentityDetailRow(
                                icon = Icons.Outlined.Code,
                                label = "Developer",
                                value = AppBranding.developerName()
                            )
                        }
                    }
                }

                // Bilingual App Description
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "About ${AppBranding.officialAppName()}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.about_app_description),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.about_app_description_bn),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    lineHeight = 20.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    InfoBlock(
                        title = "Religious Accuracy Commitment",
                        body = "${AppBranding.officialAppName()} strictly forbids AI-generated Quran verses, synthetic audio recitation, fabricated translations, and invented Hadith grading references. Only verified, properly licensed offline datasets may populate the full 6,236-ayah Mushaf, translations, Tafsir, and audio library.",
                        border = tokens.cardBorder
                    )
                }
                item {
                    val context = LocalContext.current
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Verified Quran Dataset Sources & Licenses",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "• Uthmani Arabic Quran Text (114 Surahs, 6,236 Ayahs): Tanzil Project (Copyright © 2007–2021 Tanzil Project), distributed verbatim without modification under Creative Commons Attribution 3.0 (CC BY 3.0).\n• Bengali Translation (bn.bengali, 6,236 Ayahs): Maulana Muhiuddin Khan via AlQuran Cloud API — original wording and attribution preserved.\n• English Translation (en.sahih, 6,236 Ayahs): Saheeh International via AlQuran Cloud API — original wording and attribution preserved.\n• 30 Juz & 604 Mushaf Page Boundaries: Verified Madinah Mushaf mapping via AlQuran Cloud API.\n• Additional 24 languages in catalog remain pending verified, licensed datasets.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                            TextButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://tanzil.net"))
                                    context.startActivity(intent)
                                }
                            ) {
                                Text("Visit Tanzil Project (https://tanzil.net)")
                            }
                        }
                    }
                }
                item {
                    InfoBlock(
                        title = "Stage 2.8 Status & Roadmap",
                        body = "• Stage 1 Completed: Official IQRAFUL Branding & Islamic Splash Screen, Dual Themes (Premium Islamic & Simple & Clean), Light/Dark/System modes, local fonts, Room schema, DataStore preferences, 114 Surah / 30 Juz / 604 Page index, 27-language catalog, Audio Hub, 13 Dua Categories, Digital Tasbih Counter, and Settings.\n• Stage 2 Completed: Complete verified Tanzil Uthmani Quran text (6,236 ayahs, 15 Sajdah markers), verified Bengali (Maulana Muhiuddin Khan) & English (Saheeh International) translations, SHA-256 manifest verification, atomic Room transactions, Juz/Page translation joins, Bismillah handling, and automated integrity test suite.\n• Stage 2.6 / Stage 3 Academy Audit: কুরআন শিক্ষা / Quran Learning Academy expanded to 15 lessons across 9 levels, 28 Arabic letters, 8 confused pairs, 5 Makharij areas, 18 Sifaat items, 16 quizzes, and 5 documented Hafs 'an 'Asim convention notes. Non-instructional Arabic snippets audited byte-for-byte against Tanzil quran-uthmani v1.1 (CC BY 3.0). Teacher Review Status (Pending), licensed teacher pronunciation audio (Audio pending verification), and verified per-ayah Tajweed overlay annotations (0 / 6,236 ayahs) remain honestly marked pending.\n• Stage 2.7 Completed: Islamic Calendar (ইসলামিক ক্যালেন্ডার), Prayer Times (নামাজের সময়) with offline Meeus engine (Karachi/Hanafi/Dhaka defaults) & replaceable AlAdhan API sync, Qibla Compass (কিবলা কম্পাস) with DisplayManager rotation remapping & declination correction, and non-destructive Room v2 → v3 migration.\n• Stage 2.8 Prepared: Free public APK distribution architecture (GitHub Releases APK hosting + static bilingual Firebase Hosting Spark website), ProGuard/R8 rules, Auto Backup rules, release build script, Privacy Policy, and Play Store readiness documentation. Note: AL-QURAN DIGITAL is not yet published on or approved by Google Play.",
                        border = tokens.cardBorder
                    )
                }
                item {
                    InfoBlock(
                        title = "Privacy & Offline-First Policy",
                        body = "No account, login, or tracking permissions are required. Bookmarks, reading progress, Tasbih counters, search history, and theme preferences remain strictly on your device using Room Database and Jetpack DataStore.",
                        border = tokens.cardBorder
                    )
                }
                item {
                    IqrafulBrandingFooter(showDeveloper = true)
                }
            }
        }
    }
}

@Composable
private fun IdentityDetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    val tokens = LocalBrandTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tokens.goldAccent,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun InfoBlock(title: String, body: String, border: Color) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}
