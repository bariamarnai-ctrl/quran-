package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AppBranding
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryText
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Branded Islamic geometric launch screen displaying AL-QURAN DIGITAL
 * and official "Powered by IQRAFUL" attribution.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    var revealed by remember { mutableStateOf(false) }

    val contentAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "splashAlpha"
    )
    val emblemScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.86f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "splashScale"
    )

    LaunchedEffect(Unit) {
        revealed = true
        delay(1650L)
        onFinished()
    }

    val splashDesc = stringResource(R.string.cd_splash_branding)
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.ic_quran_logo_fg) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        EmeraldDeep,
                        Color(0xFF073328),
                        EmeraldDeep
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .semantics { contentDescription = splashDesc }
            .testTag("splash_screen")
    ) {
        // Subtle Islamic geometric rosette & lattice pattern
        IslamicSplashGeometry(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 32.dp, vertical = 28.dp)
                .alpha(contentAlpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top subtle Bismillah
            Text(
                text = stringResource(R.string.bismillah_arabic),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = 22.sp,
                    textDirection = TextDirection.Rtl
                ),
                color = GoldBright.copy(alpha = 0.82f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp)
            )

            // Centerpiece: Golden double-ring emblem + AL-QURAN DIGITAL
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.scale(emblemScale)
            ) {
                Box(
                    modifier = Modifier.size(144.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = size.minDimension / 2f
                        val c = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            color = GoldPrimary.copy(alpha = 0.16f),
                            radius = r,
                            center = c
                        )
                        drawCircle(
                            color = GoldPrimary.copy(alpha = 0.55f),
                            radius = r - 2.dp.toPx(),
                            center = c,
                            style = Stroke(width = 1.4.dp.toPx())
                        )
                        drawCircle(
                            color = GoldBright.copy(alpha = 0.35f),
                            radius = r - 10.dp.toPx(),
                            center = c,
                            style = Stroke(width = 0.9.dp.toPx())
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .size(106.dp)
                            .clip(CircleShape),
                        shape = CircleShape,
                        color = Color(0xFF063525)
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
                }

                Spacer(modifier = Modifier.height(26.dp))

                Text(
                    text = AppBranding.officialAppName(),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.4.sp,
                        fontSize = 27.sp
                    ),
                    color = IvoryText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("splash_app_name")
                )

                Spacer(modifier = Modifier.height(10.dp))

                HorizontalDivider(
                    modifier = Modifier.width(88.dp),
                    thickness = 1.2.dp,
                    color = GoldPrimary.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = AppBranding.poweredByText(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = GoldBright,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("splash_powered_by")
                )
            }

            // Bottom tasteful developer credit
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Text(
                    text = AppBranding.developerLabel(),
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.5.sp),
                    color = IvoryMuted.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun IslamicSplashGeometry(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseRadius = size.minDimension * 0.62f

        // Large subtle radial halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(EmeraldMid.copy(alpha = 0.42f), Color.Transparent),
                center = Offset(cx, cy),
                radius = baseRadius * 1.15f
            ),
            center = Offset(cx, cy),
            radius = baseRadius * 1.15f
        )

        // Concentric 8-pointed Rub el Hizb inspired geometric stars
        val goldLine = GoldPrimary.copy(alpha = 0.11f)
        val stroke = 1.2.dp.toPx()

        listOf(0.55f, 0.78f, 1.02f).forEachIndexed { idx, factor ->
            val outer = baseRadius * factor
            val inner = outer * 0.76f
            val rotationOffset = if (idx % 2 == 0) 0.0 else 22.5
            val starPath = Path()
            for (i in 0 until 16) {
                val angle = Math.toRadians(i * 22.5 + rotationOffset - 90.0)
                val r = if (i % 2 == 0) outer else inner
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
            }
            starPath.close()
            drawPath(path = starPath, color = goldLine, style = Stroke(width = stroke))
        }

        // Subtle delicate corner arcs
        drawCircle(
            color = GoldPrimary.copy(alpha = 0.06f),
            radius = size.minDimension * 0.44f,
            center = Offset(cx, 0f),
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = GoldPrimary.copy(alpha = 0.06f),
            radius = size.minDimension * 0.44f,
            center = Offset(cx, size.height),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}
