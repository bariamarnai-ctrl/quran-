package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AppBranding
import com.example.ui.theme.LocalBrandTokens
import kotlin.math.cos
import kotlin.math.sin

/**
 * Eight-pointed Islamic star (Rub el Hizb) badge displaying a Surah or Juz number.
 */
@Composable
fun IslamicStarBadge(
    number: Int,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    accentColor: Color = LocalBrandTokens.current.goldAccent,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val isPremium = LocalBrandTokens.current.isPremiumIslamic
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val outerR = minOf(w, h) / 2f - 2f
            val strokeWidth = if (isPremium) 1.6.dp.toPx() else 1.2.dp.toPx()

            if (isPremium) {
                val path = Path()
                val points = 8
                val innerR = outerR * 0.74f
                for (i in 0 until points * 2) {
                    val angle = Math.toRadians((i * 22.5) - 90.0)
                    val r = if (i % 2 == 0) outerR else innerR
                    val x = cx + (r * cos(angle)).toFloat()
                    val y = cy + (r * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path = path, color = accentColor.copy(alpha = 0.14f))
                drawPath(path = path, color = accentColor, style = Stroke(width = strokeWidth))
            } else {
                drawCircle(
                    color = accentColor.copy(alpha = 0.12f),
                    radius = outerR,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = accentColor.copy(alpha = 0.45f),
                    radius = outerR,
                    center = Offset(cx, cy),
                    style = Stroke(width = strokeWidth)
                )
            }
        }
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (number >= 100) 11.sp else 13.sp
            ),
            color = textColor,
            maxLines = 1
        )
    }
}

/**
 * Dual-theme atmospheric hero banner backed by pre-generated static drawable assets loaded via Coil.
 */
@Composable
fun ThemedHeroBanner(
    modifier: Modifier = Modifier,
    height: Dp = 178.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalBrandTokens.current
    val bannerRes = if (tokens.isPremiumIslamic) {
        R.drawable.img_islamic_hero_banner
    } else {
        R.drawable.img_clean_hero_banner
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(bannerRes) else null

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, tokens.cardBorder),
        shadowElevation = if (tokens.isPremiumIslamic) 6.dp else 1.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = bannerRes,
                contentDescription = "Decorative geometric banner",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                tokens.heroTintStart,
                                tokens.heroTintEnd
                            )
                        )
                    )
            )
            content()
        }
    }
}

@Composable
fun BismillahOrnament(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val tokens = LocalBrandTokens.current
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = tokens.arabicFontFamily,
                fontSize = if (compact) 22.sp else 28.sp,
                lineHeight = if (compact) 34.sp else 44.sp,
                textDirection = TextDirection.Rtl
            ),
            color = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        if (!compact) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "In the name of Allah, the Most Compassionate, the Most Merciful",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun DatasetIntegrityCard(
    title: String,
    description: String,
    ctaLabel: String,
    onCtaClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalBrandTokens.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = tokens.goldSoftContainer.copy(alpha = if (tokens.isDark) 0.72f else 0.9f),
        border = BorderStroke(1.dp, tokens.goldAccent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = tokens.goldAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onCtaClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudDownload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = ctaLabel)
            }
        }
    }
}

@Composable
fun AdaptiveContentContainer(
    modifier: Modifier = Modifier,
    maxWidth: Dp = 760.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .fillMaxWidth()
                .clip(RoundedCornerShape(0.dp))
        ) {
            content()
        }
    }
}

/**
 * Subtle, non-intrusive footer showing official IQRAFUL branding.
 */
@Composable
fun IqrafulBrandingFooter(
    modifier: Modifier = Modifier,
    showDeveloper: Boolean = false
) {
    val tokens = LocalBrandTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(1.dp)
                .background(tokens.cardBorder)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = AppBranding.poweredByText(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.9.sp
            ),
            color = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        if (showDeveloper) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = AppBranding.developerLabel(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
