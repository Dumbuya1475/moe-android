package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeMatchCoral
import com.example.ui.theme.MoeMatchMint
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeTeal
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Celebratory star & confetti particle burst triggered whenever [triggerKey] increments (> 0).
 */
@Composable
fun SparkleBurstOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier,
    originFraction: Offset = Offset(0.5f, 0.45f),
) {
    val progress = remember { Animatable(1f) }
    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
            )
        }
    }

    val p = progress.value
    if (triggerKey > 0 && p < 0.99f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val origin = Offset(size.width * originFraction.x, size.height * originFraction.y)
            val maxR = minOf(size.width, size.height) * 0.48f
            val palette = listOf(
                MoeAmberAccent,
                MoeProgressGreen,
                MoeTeal,
                Color(0xFFFFD54F),
                MoeMatchCoral,
                MoeMatchMint,
            )
            repeat(14) { idx ->
                val angle = (idx * (360f / 14f) + p * 35f) * (PI.toFloat() / 180f)
                val dist = maxR * (0.18f + 0.82f * p) * (0.75f + (idx % 3) * 0.14f)
                val cx = origin.x + cos(angle) * dist
                val cy = origin.y + sin(angle) * dist - p * 16.dp.toPx()
                val alpha = (1f - p).coerceIn(0f, 1f)
                val r = (4f + (idx % 3) * 2.5f).dp.toPx() * (1f - p * 0.35f)
                val color = palette[idx % palette.size].copy(alpha = alpha)
                if (idx % 2 == 0) {
                    drawFourPointSparkle(center = Offset(cx, cy), radius = r * 1.45f, color = color)
                } else {
                    drawCircle(color = color, radius = r, center = Offset(cx, cy))
                }
            }
        }
    }
}

/**
 * Animated star counter pill that playfully pops when [stars] increases.
 */
@Composable
fun AnimatedStarCounterPill(
    stars: Int,
    label: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MoeLavenderChip,
    contentColor: Color = MoeNavy,
) {
    val popScale = remember { Animatable(1f) }
    LaunchedEffect(stars) {
        if (stars > 0) {
            popScale.snapTo(1.22f)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(50),
        modifier = modifier.graphicsLayer {
            scaleX = popScale.value
            scaleY = popScale.value
        },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = MoeAmberAccent,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
            )
        }
    }
}

/**
 * Rich, animated miniature storybook picture matched to every Word Match / Spelling / Quiz item.
 */
@Composable
fun InteractiveWordPicture(
    pictureId: String,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    animateMotion: Boolean = true,
) {
    val transition = rememberInfiniteTransition(label = "word_pic_$pictureId")
    val rawPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pic_phase",
    )
    val bounceScale by animateFloatAsState(
        targetValue = if (isHighlighted) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pic_bounce",
    )
    val phase = if (animateMotion) rawPhase else 0.25f

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = bounceScale
            scaleY = bounceScale
        },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawPictureById(pictureId = pictureId, phase = phase, isHighlighted = isHighlighted)
        }
    }
}

private fun DrawScope.drawPictureById(
    pictureId: String,
    phase: Float,
    isHighlighted: Boolean,
) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * 0.5f)
    val r = minOf(w, h) * 0.46f
    val bob = sin(phase * 2f * PI.toFloat()) * (r * 0.08f)

    when (pictureId) {
        "sun" -> {
            // Warm sunny sky glow + spinning rays + smiling sun
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF59D), Color(0xFFFFE082).copy(alpha = 0.25f), Color.Transparent),
                    center = c,
                    radius = r * 1.15f,
                ),
                radius = r * 1.15f,
                center = c,
            )
            repeat(8) { i ->
                val ang = (i * 45f + phase * 360f * 0.25f) * PI.toFloat() / 180f
                val inner = r * 0.62f
                val outer = r * (0.88f + 0.08f * sin((phase + i * 0.1f) * 2f * PI.toFloat()))
                drawLine(
                    color = MoeAmberAccent,
                    start = Offset(c.x + cos(ang) * inner, c.y + sin(ang) * inner),
                    end = Offset(c.x + cos(ang) * outer, c.y + sin(ang) * outer),
                    strokeWidth = (r * 0.11f).coerceAtLeast(2f),
                    cap = StrokeCap.Round,
                )
            }
            drawCircle(color = Color(0xFFFFCA28), radius = r * 0.54f, center = c)
            drawCuteFace(center = c, faceRadius = r * 0.52f)
        }

        "pot" -> {
            // Warm clay pot with rising golden steam & sparkles
            repeat(3) { i ->
                val steamY = h * (0.28f - 0.12f * ((phase + i * 0.33f) % 1f))
                val steamX = w * (0.36f + i * 0.14f) + sin((phase + i * 0.3f) * 2f * PI.toFloat()) * r * 0.08f
                drawCircle(
                    color = Color(0xFFFFD54F).copy(alpha = 0.72f),
                    radius = r * 0.11f,
                    center = Offset(steamX, steamY),
                )
            }
            drawRoundRect(
                color = Color(0xFFD86B27),
                topLeft = Offset(c.x - r * 0.62f, c.y - r * 0.18f + bob * 0.4f),
                size = Size(r * 1.24f, r * 0.88f),
                cornerRadius = CornerRadius(r * 0.42f, r * 0.42f),
            )
            drawRoundRect(
                color = Color(0xFFA94A16),
                topLeft = Offset(c.x - r * 0.70f, c.y - r * 0.28f + bob * 0.4f),
                size = Size(r * 1.40f, r * 0.20f),
                cornerRadius = CornerRadius(r * 0.1f, r * 0.1f),
            )
            drawCircle(color = Color(0xFFFFE082), radius = r * 0.12f, center = Offset(c.x, c.y + r * 0.24f))
        }

        "fun", "smile" -> {
            // Joyful smiling face with floating star sparkles
            drawCircle(
                color = if (pictureId == "fun") Color(0xFFFFD54F) else Color(0xFFFFE082),
                radius = r * 0.74f,
                center = Offset(c.x, c.y + bob * 0.6f),
            )
            drawCircle(
                color = MoeAmberAccent,
                radius = r * 0.74f,
                center = Offset(c.x, c.y + bob * 0.6f),
                style = Stroke(width = (r * 0.07f).coerceAtLeast(1.5f)),
            )
            drawCuteFace(center = Offset(c.x, c.y + bob * 0.6f), faceRadius = r * 0.72f)
            drawFourPointSparkle(
                center = Offset(c.x + r * 0.66f, c.y - r * 0.60f - bob * 0.4f),
                radius = r * 0.22f,
                color = MoeTeal,
            )
        }

        "bag" -> {
            // School backpack in navy & amber with swaying strap
            drawArc(
                color = MoeNavy,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.34f, c.y - r * 0.86f + bob * 0.4f),
                size = Size(r * 0.68f, r * 0.45f),
                style = Stroke(width = (r * 0.13f).coerceAtLeast(2f), cap = StrokeCap.Round),
            )
            drawRoundRect(
                color = MoeNavy,
                topLeft = Offset(c.x - r * 0.58f, c.y - r * 0.52f + bob * 0.4f),
                size = Size(r * 1.16f, r * 1.16f),
                cornerRadius = CornerRadius(r * 0.28f, r * 0.28f),
            )
            drawRoundRect(
                color = MoeAmberAccent,
                topLeft = Offset(c.x - r * 0.40f, c.y + r * 0.04f + bob * 0.4f),
                size = Size(r * 0.80f, r * 0.44f),
                cornerRadius = CornerRadius(r * 0.15f, r * 0.15f),
            )
            drawCircle(color = Color.White, radius = r * 0.08f, center = Offset(c.x, c.y - r * 0.18f + bob * 0.4f))
        }

        "pet", "chimp" -> {
            // Friendly cute animal character face with wiggling ears
            val earWiggle = sin(phase * 4f * PI.toFloat()) * r * 0.07f
            val mainColor = if (pictureId == "chimp") Color(0xFF5D4037) else Color(0xFFC68642)
            val faceTint = if (pictureId == "chimp") Color(0xFFFFCCBC) else Color(0xFFFFE0B2)
            drawCircle(color = mainColor, radius = r * 0.28f, center = Offset(c.x - r * 0.58f, c.y - r * 0.22f + earWiggle))
            drawCircle(color = mainColor, radius = r * 0.28f, center = Offset(c.x + r * 0.58f, c.y - r * 0.22f - earWiggle))
            drawCircle(color = mainColor, radius = r * 0.62f, center = Offset(c.x, c.y + bob * 0.35f))
            drawCircle(color = faceTint, radius = r * 0.42f, center = Offset(c.x, c.y + r * 0.14f + bob * 0.35f))
            drawCircle(color = MoeInkDark, radius = r * 0.08f, center = Offset(c.x - r * 0.18f, c.y - r * 0.08f + bob * 0.35f))
            drawCircle(color = MoeInkDark, radius = r * 0.08f, center = Offset(c.x + r * 0.18f, c.y - r * 0.08f + bob * 0.35f))
            drawArc(
                color = MoeInkDark,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.22f, c.y + r * 0.06f + bob * 0.35f),
                size = Size(r * 0.44f, r * 0.28f),
                style = Stroke(width = (r * 0.08f).coerceAtLeast(1.5f), cap = StrokeCap.Round),
            )
        }

        "fin", "river" -> {
            // Sparkling river wave + bright swimming orange/teal fish
            drawCircle(color = Color(0xFFE1F5FE), radius = r * 0.90f, center = c)
            val swimX = c.x + sin(phase * 2f * PI.toFloat()) * r * 0.18f
            val fishCenter = Offset(swimX, c.y - r * 0.10f + bob * 0.5f)
            val tailPath = Path().apply {
                moveTo(fishCenter.x - r * 0.32f, fishCenter.y)
                lineTo(fishCenter.x - r * 0.64f, fishCenter.y - r * 0.26f)
                lineTo(fishCenter.x - r * 0.64f, fishCenter.y + r * 0.26f)
                close()
            }
            drawPath(tailPath, color = MoeAmberAccent)
            drawOval(
                color = if (pictureId == "fin") Color(0xFFFF7043) else MoeTeal,
                topLeft = Offset(fishCenter.x - r * 0.38f, fishCenter.y - r * 0.26f),
                size = Size(r * 0.82f, r * 0.52f),
            )
            drawCircle(color = Color.White, radius = r * 0.09f, center = Offset(fishCenter.x + r * 0.22f, fishCenter.y - r * 0.05f))
            drawCircle(color = MoeNavy, radius = r * 0.045f, center = Offset(fishCenter.x + r * 0.24f, fishCenter.y - r * 0.05f))
            // Water wave line
            val wave = Path().apply {
                moveTo(c.x - r * 0.72f, c.y + r * 0.44f)
                lineTo(c.x - r * 0.25f, c.y + r * 0.34f + bob * 0.3f)
                lineTo(c.x + r * 0.25f, c.y + r * 0.48f - bob * 0.3f)
                lineTo(c.x + r * 0.72f, c.y + r * 0.36f)
            }
            drawPath(wave, color = Color(0xFF0288D1), style = Stroke(width = (r * 0.09f).coerceAtLeast(2f), cap = StrokeCap.Round))
        }

        "friend" -> {
            // Pulsing glowing heart + friendship sparkles
            val heartScale = 0.86f + 0.16f * abs(sin(phase * 2f * PI.toFloat()))
            val hr = r * 0.44f * heartScale
            drawCircle(color = Color(0xFFE91E63), radius = hr, center = Offset(c.x - hr * 0.65f, c.y - hr * 0.25f))
            drawCircle(color = Color(0xFFE91E63), radius = hr, center = Offset(c.x + hr * 0.65f, c.y - hr * 0.25f))
            val heartTip = Path().apply {
                moveTo(c.x - hr * 1.56f, c.y - hr * 0.02f)
                lineTo(c.x + hr * 1.56f, c.y - hr * 0.02f)
                lineTo(c.x, c.y + hr * 1.68f)
                close()
            }
            drawPath(heartTip, color = Color(0xFFE91E63))
            drawFourPointSparkle(
                center = Offset(c.x + r * 0.56f, c.y - r * 0.56f),
                radius = r * 0.20f,
                color = MoeAmberAccent,
            )
        }

        "story", "book" -> {
            // Open glowing colorful storybook with rising golden magic stars
            drawRoundRect(
                color = MoeNavy,
                topLeft = Offset(c.x - r * 0.74f, c.y - r * 0.26f + bob * 0.35f),
                size = Size(r * 1.48f, r * 0.96f),
                cornerRadius = CornerRadius(r * 0.16f, r * 0.16f),
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(c.x - r * 0.64f, c.y - r * 0.18f + bob * 0.35f),
                size = Size(r * 0.60f, r * 0.78f),
                cornerRadius = CornerRadius(r * 0.08f, r * 0.08f),
            )
            drawRoundRect(
                color = Color(0xFFFFF8E1),
                topLeft = Offset(c.x + r * 0.04f, c.y - r * 0.18f + bob * 0.35f),
                size = Size(r * 0.60f, r * 0.78f),
                cornerRadius = CornerRadius(r * 0.08f, r * 0.08f),
            )
            drawFourPointSparkle(
                center = Offset(c.x, c.y - r * 0.56f - abs(bob)),
                radius = r * 0.24f,
                color = MoeAmberAccent,
            )
        }

        "food" -> {
            // Warm Sierra Leone mango / market basket illustration
            drawCircle(color = Color(0xFFFFF3E0), radius = r * 0.90f, center = c)
            drawOval(
                color = Color(0xFFFFB300),
                topLeft = Offset(c.x - r * 0.56f, c.y - r * 0.34f + bob * 0.5f),
                size = Size(r * 1.12f, r * 0.78f),
            )
            drawOval(
                color = Color(0xFFFF8F00),
                topLeft = Offset(c.x - r * 0.16f, c.y - r * 0.24f + bob * 0.5f),
                size = Size(r * 0.60f, r * 0.54f),
            )
            drawOval(
                color = MoeProgressGreen,
                topLeft = Offset(c.x - r * 0.04f, c.y - r * 0.60f + bob * 0.5f),
                size = Size(r * 0.48f, r * 0.26f),
            )
            drawFourPointSparkle(
                center = Offset(c.x - r * 0.52f, c.y - r * 0.48f - bob * 0.3f),
                radius = r * 0.18f,
                color = MoeAmberAccent,
            )
        }

        "home" -> {
            // Cozy family house with sunny roof and door
            drawCircle(color = Color(0xFFE3F2FD), radius = r * 0.90f, center = c)
            val roof = Path().apply {
                moveTo(c.x, c.y - r * 0.72f + bob * 0.3f)
                lineTo(c.x - r * 0.72f, c.y - r * 0.06f + bob * 0.3f)
                lineTo(c.x + r * 0.72f, c.y - r * 0.06f + bob * 0.3f)
                close()
            }
            drawPath(roof, color = Color(0xFFD86B27))
            drawRoundRect(
                color = Color(0xFFFFF8E1),
                topLeft = Offset(c.x - r * 0.54f, c.y - r * 0.08f + bob * 0.3f),
                size = Size(r * 1.08f, r * 0.72f),
                cornerRadius = CornerRadius(r * 0.08f, r * 0.08f),
            )
            drawRoundRect(
                color = MoeNavy,
                topLeft = Offset(c.x - r * 0.16f, c.y + r * 0.16f + bob * 0.3f),
                size = Size(r * 0.32f, r * 0.48f),
                cornerRadius = CornerRadius(r * 0.06f, r * 0.06f),
            )
            drawCircle(color = MoeAmberAccent, radius = r * 0.045f, center = Offset(c.x + r * 0.08f, c.y + r * 0.42f + bob * 0.3f))
        }

        "school" -> {
            // Cheerful school bell & pencil badge
            drawCircle(color = Color(0xFFE8EAF6), radius = r * 0.90f, center = c)
            drawRoundRect(
                color = MoeNavy,
                topLeft = Offset(c.x - r * 0.60f, c.y - r * 0.42f + bob * 0.35f),
                size = Size(r * 1.20f, r * 0.84f),
                cornerRadius = CornerRadius(r * 0.16f, r * 0.16f),
            )
            drawRoundRect(
                color = Color(0xFF1B5E20),
                topLeft = Offset(c.x - r * 0.48f, c.y - r * 0.30f + bob * 0.35f),
                size = Size(r * 0.96f, r * 0.60f),
                cornerRadius = CornerRadius(r * 0.10f, r * 0.10f),
            )
            drawLine(
                color = Color.White,
                start = Offset(c.x - r * 0.32f, c.y - r * 0.10f + bob * 0.35f),
                end = Offset(c.x + r * 0.24f, c.y - r * 0.10f + bob * 0.35f),
                strokeWidth = (r * 0.08f).coerceAtLeast(2f),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = MoeAmberAccent,
                start = Offset(c.x - r * 0.32f, c.y + r * 0.12f + bob * 0.35f),
                end = Offset(c.x + r * 0.12f, c.y + r * 0.12f + bob * 0.35f),
                strokeWidth = (r * 0.08f).coerceAtLeast(2f),
                cap = StrokeCap.Round,
            )
        }

        "star" -> {
            // Twinkling golden reward star
            drawCircle(color = Color(0xFFFFF8E1), radius = r * 0.90f, center = c)
            drawFourPointSparkle(
                center = Offset(c.x, c.y + bob * 0.35f),
                radius = r * 0.72f,
                color = MoeAmberAccent,
            )
            drawFourPointSparkle(
                center = Offset(c.x, c.y + bob * 0.35f),
                radius = r * 0.42f,
                color = Color(0xFFFFE082),
            )
            drawFourPointSparkle(
                center = Offset(c.x + r * 0.56f, c.y - r * 0.50f - bob * 0.3f),
                radius = r * 0.18f,
                color = MoeTeal,
            )
        }

        "heart" -> {
            // Warm kindness heart with gentle pulse
            val heartScale = 0.88f + 0.12f * abs(sin(phase * 2f * PI.toFloat()))
            val hr = r * 0.42f * heartScale
            drawCircle(color = Color(0xFFFCE4EC), radius = r * 0.90f, center = c)
            drawCircle(color = Color(0xFFE91E63), radius = hr, center = Offset(c.x - hr * 0.65f, c.y - hr * 0.22f))
            drawCircle(color = Color(0xFFE91E63), radius = hr, center = Offset(c.x + hr * 0.65f, c.y - hr * 0.22f))
            val tip = Path().apply {
                moveTo(c.x - hr * 1.56f, c.y + hr * 0.02f)
                lineTo(c.x + hr * 1.56f, c.y + hr * 0.02f)
                lineTo(c.x, c.y + hr * 1.66f)
                close()
            }
            drawPath(tip, color = Color(0xFFE91E63))
        }

        "family" -> {
            // Warm smiling parent and child silhouettes
            drawCircle(color = Color(0xFFF3E5F5), radius = r * 0.90f, center = c)
            drawCircle(color = MoeNavy, radius = r * 0.24f, center = Offset(c.x - r * 0.26f, c.y - r * 0.26f + bob * 0.25f))
            drawOval(
                color = MoeNavy,
                topLeft = Offset(c.x - r * 0.56f, c.y + r * 0.04f + bob * 0.25f),
                size = Size(r * 0.60f, r * 0.58f),
            )
            drawCircle(color = MoeAmberAccent, radius = r * 0.19f, center = Offset(c.x + r * 0.30f, c.y - r * 0.08f - bob * 0.25f))
            drawOval(
                color = MoeAmberAccent,
                topLeft = Offset(c.x + r * 0.06f, c.y + r * 0.14f - bob * 0.25f),
                size = Size(r * 0.48f, r * 0.48f),
            )
        }

        "bird" -> {
            // Fluttering tropical songbird
            val wingY = sin(phase * 4f * PI.toFloat()) * r * 0.14f
            drawCircle(color = Color(0xFFE0F7FA), radius = r * 0.90f, center = c)
            drawOval(
                color = MoeTeal,
                topLeft = Offset(c.x - r * 0.46f, c.y - r * 0.24f + bob * 0.45f),
                size = Size(r * 0.90f, r * 0.56f),
            )
            drawOval(
                color = MoeNavy,
                topLeft = Offset(c.x - r * 0.26f, c.y - r * 0.34f + wingY),
                size = Size(r * 0.46f, r * 0.34f),
            )
            val beak = Path().apply {
                moveTo(c.x + r * 0.40f, c.y - r * 0.08f + bob * 0.45f)
                lineTo(c.x + r * 0.68f, c.y + r * 0.02f + bob * 0.45f)
                lineTo(c.x + r * 0.40f, c.y + r * 0.12f + bob * 0.45f)
                close()
            }
            drawPath(beak, color = MoeAmberAccent)
            drawCircle(color = Color.White, radius = r * 0.08f, center = Offset(c.x + r * 0.24f, c.y - r * 0.08f + bob * 0.45f))
            drawCircle(color = MoeInkDark, radius = r * 0.04f, center = Offset(c.x + r * 0.26f, c.y - r * 0.08f + bob * 0.45f))
        }

        "music" -> {
            // Bouncing colorful music note & drum sparkle
            drawCircle(color = Color(0xFFFFF3E0), radius = r * 0.90f, center = c)
            drawLine(
                color = MoeNavy,
                start = Offset(c.x - r * 0.18f, c.y + r * 0.34f + bob * 0.5f),
                end = Offset(c.x - r * 0.18f, c.y - r * 0.44f + bob * 0.5f),
                strokeWidth = (r * 0.11f).coerceAtLeast(2.5f),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = MoeNavy,
                start = Offset(c.x + r * 0.34f, c.y + r * 0.22f - bob * 0.4f),
                end = Offset(c.x + r * 0.34f, c.y - r * 0.56f - bob * 0.4f),
                strokeWidth = (r * 0.11f).coerceAtLeast(2.5f),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = MoeAmberAccent,
                start = Offset(c.x - r * 0.18f, c.y - r * 0.44f + bob * 0.5f),
                end = Offset(c.x + r * 0.34f, c.y - r * 0.56f - bob * 0.4f),
                strokeWidth = (r * 0.14f).coerceAtLeast(3f),
                cap = StrokeCap.Round,
            )
            drawCircle(color = MoeNavy, radius = r * 0.20f, center = Offset(c.x - r * 0.30f, c.y + r * 0.34f + bob * 0.5f))
            drawCircle(color = MoeAmberAccent, radius = r * 0.20f, center = Offset(c.x + r * 0.22f, c.y + r * 0.22f - bob * 0.4f))
        }

        "water" -> {
            // Fresh raindrop over sparkling waves
            drawCircle(color = Color(0xFFE1F5FE), radius = r * 0.90f, center = c)
            val drop = Path().apply {
                moveTo(c.x, c.y - r * 0.68f + bob * 0.6f)
                lineTo(c.x + r * 0.44f, c.y + r * 0.08f + bob * 0.6f)
                lineTo(c.x - r * 0.44f, c.y + r * 0.08f + bob * 0.6f)
                close()
            }
            drawPath(drop, color = Color(0xFF0288D1))
            drawCircle(color = Color(0xFF0288D1), radius = r * 0.44f, center = Offset(c.x, c.y + r * 0.12f + bob * 0.6f))
            drawCircle(color = Color(0xFFB3E5FC), radius = r * 0.12f, center = Offset(c.x - r * 0.14f, c.y + r * 0.04f + bob * 0.6f))
        }

        "salone" -> {
            // Sierra Leone green, white, and blue flag emblem badge
            drawCircle(color = Color(0xFF1EB53A), radius = r * 0.88f, center = c)
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(c.x - r * 0.62f, c.y - r * 0.46f + bob * 0.3f),
                size = Size(r * 1.24f, r * 0.92f),
                cornerRadius = CornerRadius(r * 0.16f, r * 0.16f),
            )
            drawRoundRect(
                color = Color(0xFF1EB53A),
                topLeft = Offset(c.x - r * 0.56f, c.y - r * 0.40f + bob * 0.3f),
                size = Size(r * 1.12f, r * 0.27f),
                cornerRadius = CornerRadius(r * 0.08f, r * 0.08f),
            )
            drawRoundRect(
                color = Color(0xFF0072C6),
                topLeft = Offset(c.x - r * 0.56f, c.y + r * 0.13f + bob * 0.3f),
                size = Size(r * 1.12f, r * 0.27f),
                cornerRadius = CornerRadius(r * 0.08f, r * 0.08f),
            )
            drawFourPointSparkle(
                center = Offset(c.x, c.y + bob * 0.3f),
                radius = r * 0.14f,
                color = MoeAmberAccent,
            )
        }

        else -> {
            // "nature" — swaying Sierra Leone palm forest + green leaves + flutter
            val sway = sin(phase * 2f * PI.toFloat()) * r * 0.10f
            drawLine(
                color = Color(0xFF8D6E63),
                start = Offset(c.x, c.y + r * 0.74f),
                end = Offset(c.x + sway * 0.5f, c.y - r * 0.16f),
                strokeWidth = (r * 0.18f).coerceAtLeast(3f),
                cap = StrokeCap.Round,
            )
            drawCircle(color = MoeProgressGreen, radius = r * 0.38f, center = Offset(c.x - r * 0.24f + sway, c.y - r * 0.20f))
            drawCircle(color = Color(0xFF66BB6A), radius = r * 0.38f, center = Offset(c.x + r * 0.24f + sway, c.y - r * 0.20f))
            drawCircle(color = Color(0xFF43A047), radius = r * 0.36f, center = Offset(c.x + sway, c.y - r * 0.44f))
        }
    }

    if (isHighlighted) {
        drawFourPointSparkle(
            center = Offset(c.x - r * 0.68f, c.y - r * 0.64f),
            radius = r * 0.22f,
            color = MoeProgressGreen,
        )
    }
}

private fun DrawScope.drawCuteFace(center: Offset, faceRadius: Float) {
    val eyeR = (faceRadius * 0.11f).coerceAtLeast(1.8f)
    drawCircle(
        color = MoeInkDark,
        radius = eyeR,
        center = Offset(center.x - faceRadius * 0.28f, center.y - faceRadius * 0.14f),
    )
    drawCircle(
        color = MoeInkDark,
        radius = eyeR,
        center = Offset(center.x + faceRadius * 0.28f, center.y - faceRadius * 0.14f),
    )
    drawArc(
        color = MoeInkDark,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(center.x - faceRadius * 0.34f, center.y - faceRadius * 0.04f),
        size = Size(faceRadius * 0.68f, faceRadius * 0.44f),
        style = Stroke(width = (faceRadius * 0.10f).coerceAtLeast(1.5f), cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawFourPointSparkle(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius * 0.28f, center.y - radius * 0.28f)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + radius * 0.28f, center.y + radius * 0.28f)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius * 0.28f, center.y + radius * 0.28f)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - radius * 0.28f, center.y - radius * 0.28f)
        close()
    }
    drawPath(path = path, color = color)
}

private val MoeInkDark = Color(0xFF1A1D2B)
