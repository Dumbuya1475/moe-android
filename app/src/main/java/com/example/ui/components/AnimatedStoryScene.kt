package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.audio.SoundEffectType
import com.example.data.StoryPage
import com.example.data.StorySceneType
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeMatchMint
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeTeal
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedStoryPageHero(
    @DrawableRes coverResId: Int,
    page: StoryPage,
    storyTitle: String,
    isSpeaking: Boolean,
    modifier: Modifier = Modifier,
) {
    val audio = LocalMoeAudio.current
    var animateMotion by rememberSaveable { mutableStateOf(true) }
    var tapBurstKey by remember(page.sceneType, page.sceneCaption) { mutableIntStateOf(0) }
    val tapBounce = remember { Animatable(1f) }

    LaunchedEffect(tapBurstKey) {
        if (tapBurstKey > 0) {
            tapBounce.snapTo(1.06f)
            tapBounce.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "story_scene_motion")
    val rawPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "scene_phase",
    )
    val rawPulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scene_pulse",
    )

    val phase = if (animateMotion) rawPhase else 0.35f
    val pulse = if (animateMotion) rawPulse else 0.5f

    val panX = if (animateMotion) sin(phase * 2f * PI.toFloat()) * 14f else 0f
    val backdropScale = (if (animateMotion) 1.04f + pulse * 0.05f else 1.02f) * tapBounce.value

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(216.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(MoeNavy)
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.reading_tap_picture_hint),
            ) {
                tapBurstKey++
                audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                audio.speakPrompt(page.sceneCaption, interruptPassage = false)
            }
            .testTag("reading_animated_scene"),
    ) {
        // Living Ken-Burns backdrop matched to this story
        Image(
            painter = painterResource(id = coverResId),
            contentDescription = "$storyTitle: ${page.sceneCaption}",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = backdropScale
                    scaleY = backdropScale
                    translationX = panX
                },
        )

        // Warm top-to-bottom readability tint
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MoeNavy.copy(alpha = 0.24f),
                            Color.Transparent,
                            MoeNavy.copy(alpha = 0.74f),
                        ),
                    ),
                ),
        )

        // Animated GIF-style per-page storytelling visual overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawPageStoryMotion(
                sceneType = page.sceneType,
                phase = phase,
                pulse = pulse,
                isSpeaking = isSpeaking,
            )
        }

        // Celebratory sparkle burst when the child taps the picture
        SparkleBurstOverlay(triggerKey = tapBurstKey)

        // Top bar overlays: Live Scene pill & Play/Pause motion control
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = if (isSpeaking) MoeProgressGreen.copy(alpha = 0.92f) else MoeNavy.copy(alpha = 0.84f),
                shape = RoundedCornerShape(50),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Rounded.GraphicEq else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.reading_animated_scene_badge),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                    )
                }
            }

            IconButton(
                onClick = {
                    val next = !animateMotion
                    animateMotion = next
                    audio.playEffect(SoundEffectType.TAP_POP)
                    audio.speakPrompt(
                        if (next) "Live scene playing!" else "Scene paused!",
                        interruptPassage = false,
                    )
                },
                modifier = Modifier.testTag("reading_scene_motion_toggle"),
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.45f),
                    shape = CircleShape,
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (animateMotion) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(
                                if (animateMotion) R.string.reading_scene_pause else R.string.reading_scene_play,
                            ),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Bottom caption + playful "Tap picture!" badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.56f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f, fill = false),
            ) {
                Text(
                    text = page.sceneCaption,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("reading_scene_caption"),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = MoeAmberAccent.copy(alpha = 0.94f),
                shape = RoundedCornerShape(50),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.reading_tap_picture_hint),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                    )
                }
            }
        }
    }
}


private fun DrawScope.drawPageStoryMotion(
    sceneType: StorySceneType,
    phase: Float,
    pulse: Float,
    isSpeaking: Boolean,
) {
    val w = size.width
    val h = size.height

    if (isSpeaking) {
        val ringRadius = 18.dp.toPx() + pulse * 14.dp.toPx()
        drawCircle(
            color = MoeProgressGreen.copy(alpha = 0.35f * (1f - pulse)),
            radius = ringRadius,
            center = Offset(48.dp.toPx(), 24.dp.toPx()),
            style = Stroke(width = 3.dp.toPx()),
        )
    }

    when (sceneType) {
        StorySceneType.OLA_KICKING -> {
            val ballX = w * (0.20f + 0.62f * abs(sin(phase * PI.toFloat())))
            val ballY = h * (0.68f - 0.34f * abs(sin(phase * 2f * PI.toFloat())))
            drawSoccerBall(center = Offset(ballX, ballY), radius = 16.dp.toPx(), spinAngle = phase * 360f)
            drawMotionTrail(start = Offset(ballX - 36.dp.toPx(), ballY + 12.dp.toPx()), count = 3)
        }

        StorySceneType.OLA_GARDEN_CRASH -> {
            val arcX = w * (0.16f + 0.64f * phase)
            val arcY = h * (0.58f - 0.38f * sin(phase * PI.toFloat()))
            drawTomatoBush(center = Offset(w * 0.80f, h * 0.64f), wobble = sin(phase * 6f * PI.toFloat()) * 6.dp.toPx())
            drawSoccerBall(center = Offset(arcX, arcY), radius = 14.dp.toPx(), spinAngle = phase * 540f)
        }

        StorySceneType.OLA_TRUTH_COURAGE -> {
            drawGlowingHeart(
                center = Offset(w * 0.78f, h * (0.44f - 0.08f * pulse)),
                scale = 0.85f + 0.25f * pulse,
                tint = Color(0xFFFFD166),
            )
            drawSparkles(phase = phase, color = Color.White, count = 6)
        }

        StorySceneType.OLA_TEAM_PASSING -> {
            val passX = w * (0.22f + 0.56f * (0.5f - 0.5f * cos(phase * 2f * PI.toFloat())))
            val passY = h * (0.64f - 0.16f * abs(sin(phase * 2f * PI.toFloat())))
            drawCircle(color = MoeAmberAccent.copy(alpha = 0.88f), radius = 13.dp.toPx(), center = Offset(w * 0.20f, h * 0.68f))
            drawCircle(color = MoeTeal.copy(alpha = 0.88f), radius = 13.dp.toPx(), center = Offset(w * 0.80f, h * 0.68f))
            drawSoccerBall(center = Offset(passX, passY), radius = 13.dp.toPx(), spinAngle = phase * 360f)
        }

        StorySceneType.DOG_TROTTING -> {
            val bounceY = h * (0.58f - 0.12f * abs(sin(phase * 4f * PI.toFloat())))
            val trotX = w * (0.25f + 0.45f * phase)
            drawBone(center = Offset(trotX, bounceY), rotationDeg = sin(phase * 4f * PI.toFloat()) * 12f)
            drawSparkles(phase = phase, color = Color(0xFFFFE082), count = 5)
        }

        StorySceneType.DOG_BRIDGE_REFLECTION -> {
            drawRiverWaves(baseY = h * 0.68f, phase = phase)
            val bob = sin(phase * 2f * PI.toFloat()) * 4.dp.toPx()
            drawBone(center = Offset(w * 0.52f, h * 0.42f + bob), rotationDeg = 0f, alpha = 0.95f)
            drawBone(center = Offset(w * 0.52f, h * 0.72f - bob), rotationDeg = 4f, alpha = 0.42f)
        }

        StorySceneType.DOG_SPLASH_RIPPLE -> {
            drawRiverWaves(baseY = h * 0.66f, phase = phase)
            val dropY = h * (0.34f + 0.36f * phase)
            drawBone(center = Offset(w * 0.54f, dropY), rotationDeg = phase * 220f, alpha = 1f - phase * 0.5f)
            val rippleR = 14.dp.toPx() + phase * 42.dp.toPx()
            drawOval(
                color = Color(0xFFB3E5FC).copy(alpha = (1f - phase) * 0.85f),
                topLeft = Offset(w * 0.54f - rippleR, h * 0.70f - rippleR * 0.32f),
                size = Size(rippleR * 2f, rippleR * 0.64f),
                style = Stroke(width = 3.dp.toPx()),
            )
        }

        StorySceneType.DOG_GRATEFUL_HOME -> {
            drawGlowingHeart(
                center = Offset(w * 0.76f, h * (0.42f - 0.06f * pulse)),
                scale = 0.9f + 0.18f * pulse,
                tint = MoeAmberAccent,
            )
            drawSparkles(phase = phase, color = Color(0xFFFFF59D), count = 7)
        }

        StorySceneType.ANANSI_GOLDEN_POT,
        StorySceneType.ANANSI_FAMILY_FEAST -> {
            val glowR = 24.dp.toPx() + pulse * 18.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFD54F).copy(alpha = 0.65f), Color.Transparent),
                    center = Offset(w * 0.50f, h * 0.56f),
                    radius = glowR * 1.8f,
                ),
                radius = glowR * 1.8f,
                center = Offset(w * 0.50f, h * 0.56f),
            )
            drawSparkles(phase = phase, color = Color(0xFFFFE082), count = 8)
        }

        StorySceneType.ANANSI_RIVERBANK -> {
            drawRiverWaves(baseY = h * 0.72f, phase = phase)
            drawSparkles(phase = phase, color = Color(0xFFA7FFEB), count = 5)
        }

        StorySceneType.ANANSI_MANGO_CORN -> {
            repeat(4) { idx ->
                val itemX = w * (0.24f + idx * 0.17f)
                val itemY = h * (0.38f + 0.14f * sin((phase + idx * 0.25f) * 2f * PI.toFloat()))
                drawCircle(color = MoeAmberAccent, radius = 9.dp.toPx(), center = Offset(itemX, itemY))
                drawCircle(color = Color(0xFF4CAF50), radius = 3.5.dp.toPx(), center = Offset(itemX + 4.dp.toPx(), itemY - 8.dp.toPx()))
            }
        }

        StorySceneType.ANANSI_ROPE_TREE -> {
            val climbY = h * (0.72f - 0.36f * abs(sin(phase * PI.toFloat())))
            drawLine(
                color = Color(0xFFFFE082),
                start = Offset(w * 0.74f, h * 0.16f),
                end = Offset(w * 0.74f, h * 0.78f),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(color = MoeAmberAccent, radius = 12.dp.toPx(), center = Offset(w * 0.74f, climbY))
        }

        StorySceneType.BRAVE_PANGOLIN_PATH,
        StorySceneType.BRAVE_LANTERN_WHISPER,
        StorySceneType.BRAVE_CLEAR_TRAIL,
        StorySceneType.BRAVE_VILLAGE_CHEER -> {
            // Dancing lantern glow + fireflies
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFD54F).copy(alpha = 0.42f + pulse * 0.2f), Color.Transparent),
                    center = Offset(w * 0.28f, h * 0.56f),
                    radius = 52.dp.toPx(),
                ),
                radius = 52.dp.toPx(),
                center = Offset(w * 0.28f, h * 0.56f),
            )
            drawSparkles(phase = phase, color = Color(0xFFDCE775), count = 9)
        }

        StorySceneType.BRIDGE_STEPPING_STONES,
        StorySceneType.BRIDGE_WOBBLY_RHYTHM,
        StorySceneType.BRIDGE_PAUSING,
        StorySceneType.BRIDGE_BUILDING -> {
            drawRiverWaves(baseY = h * 0.70f, phase = phase)
            repeat(4) { idx ->
                val stoneX = w * (0.20f + idx * 0.20f)
                val wobble = if (sceneType == StorySceneType.BRIDGE_WOBBLY_RHYTHM) {
                    sin((phase + idx * 0.3f) * 6f * PI.toFloat()) * 7.dp.toPx()
                } else {
                    0f
                }
                val isLinked = sceneType == StorySceneType.BRIDGE_BUILDING
                val yPos = if (isLinked) h * 0.62f else h * 0.65f + wobble
                drawRoundRect(
                    color = if (isLinked) MoeMatchMint else Color(0xFFE0E0E0),
                    topLeft = Offset(stoneX - 18.dp.toPx(), yPos),
                    size = Size(36.dp.toPx(), 14.dp.toPx()),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                )
            }
        }

        StorySceneType.RHYME_GATE,
        StorySceneType.RHYME_SOUNDING,
        StorySceneType.RHYME_MATCHING,
        StorySceneType.RHYME_OPENING -> {
            repeat(4) { idx ->
                val tileX = w * (0.16f + idx * 0.22f)
                val lift = sin((phase + idx * 0.22f) * 2f * PI.toFloat()) * 8.dp.toPx()
                val tileColor = if (idx < 3) MoeAmberAccent else MoeTeal
                drawRoundRect(
                    color = tileColor.copy(alpha = 0.92f),
                    topLeft = Offset(tileX - 16.dp.toPx(), h * 0.42f + lift),
                    size = Size(32.dp.toPx(), 32.dp.toPx()),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                )
            }
            drawSparkles(phase = phase, color = Color.White, count = 5)
        }

        StorySceneType.MATH_MUFFIN_GRID,
        StorySceneType.MATH_BLANKET_FRIENDS,
        StorySceneType.MATH_ONE_EACH,
        StorySceneType.MATH_SHARING_FAIRLY -> {
            // 8 muffins pulsing in groups of 2 across 4 plates!
            repeat(8) { idx ->
                val row = idx / 4
                val col = idx % 4
                val activeStep = ((phase * 8f).toInt() % 8) == idx
                val cx = w * (0.23f + col * 0.18f)
                val cy = h * (0.42f + row * 0.18f)
                drawCircle(
                    color = if (activeStep) MoeAmberAccent else Color(0xFFFFECB3),
                    radius = if (activeStep) 11.dp.toPx() else 8.5.dp.toPx(),
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = MoeNavy,
                    radius = 2.5.dp.toPx(),
                    center = Offset(cx - 2.dp.toPx(), cy - 2.dp.toPx()),
                )
            }
        }

        StorySceneType.MATH_MANGO_ADDITION,
        StorySceneType.MATH_ORANGE_BAGS,
        StorySceneType.MATH_MANGO_SUBTRACTION -> {
            val count = when (sceneType) {
                StorySceneType.MATH_MANGO_ADDITION -> 8
                StorySceneType.MATH_ORANGE_BAGS -> 5
                else -> 4
            }
            repeat(count) { idx ->
                val cx = w * (0.16f + (idx % 5) * 0.16f)
                val cy = h * (0.42f + (idx / 5) * 0.18f) + sin((phase + idx * 0.15f) * 2f * PI.toFloat()) * 4.dp.toPx()
                drawCircle(
                    color = if (sceneType == StorySceneType.MATH_ORANGE_BAGS) Color(0xFFFF9800) else Color(0xFFFFC107),
                    radius = 10.dp.toPx(),
                    center = Offset(cx, cy),
                )
            }
        }

        StorySceneType.MATH_SKIP_STONES,
        StorySceneType.MATH_BRIDGE_TENS,
        StorySceneType.MATH_SCOREBOARD_TENS,
        StorySceneType.MATH_SCOREBOARD_BONUS,
        StorySceneType.MATH_SCOREBOARD_TROPHY -> {
            drawRiverWaves(baseY = h * 0.72f, phase = phase)
            val hopProgress = (phase * 4f) % 4f
            val activeIdx = hopProgress.toInt()
            val hopFraction = hopProgress - activeIdx
            repeat(4) { idx ->
                val sx = w * (0.18f + idx * 0.21f)
                val sy = h * 0.62f
                drawRoundRect(
                    color = if (idx == activeIdx) MoeMatchMint else Color.White.copy(alpha = 0.88f),
                    topLeft = Offset(sx - 15.dp.toPx(), sy),
                    size = Size(30.dp.toPx(), 16.dp.toPx()),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                )
            }
            val jumperX = w * (0.18f + (activeIdx + hopFraction).coerceAtMost(3f) * 0.21f)
            val jumperY = h * 0.56f - sin(hopFraction * PI.toFloat()) * 26.dp.toPx()
            drawCircle(color = MoeAmberAccent, radius = 9.dp.toPx(), center = Offset(jumperX, jumperY))
        }
    }
}

private fun DrawScope.drawSoccerBall(
    center: Offset,
    radius: Float,
    spinAngle: Float,
) {
    drawCircle(color = Color.White, radius = radius, center = center)
    drawCircle(
        color = Color(0xFF212121),
        radius = radius * 0.34f,
        center = center,
    )
    repeat(4) { idx ->
        val rad = (spinAngle + idx * 90f) * PI.toFloat() / 180f
        drawCircle(
            color = MoeAmberAccent,
            radius = radius * 0.22f,
            center = Offset(
                center.x + cos(rad) * radius * 0.66f,
                center.y + sin(rad) * radius * 0.66f,
            ),
        )
    }
}

private fun DrawScope.drawMotionTrail(start: Offset, count: Int) {
    repeat(count) { idx ->
        drawCircle(
            color = Color.White.copy(alpha = 0.55f - idx * 0.14f),
            radius = (4 - idx).dp.toPx(),
            center = Offset(start.x - idx * 11.dp.toPx(), start.y + idx * 3.dp.toPx()),
        )
    }
}

private fun DrawScope.drawTomatoBush(center: Offset, wobble: Float) {
    drawCircle(
        color = Color(0xFF2E7D32).copy(alpha = 0.90f),
        radius = 22.dp.toPx(),
        center = Offset(center.x + wobble * 0.5f, center.y),
    )
    drawCircle(
        color = Color(0xFFE53935),
        radius = 6.dp.toPx(),
        center = Offset(center.x - 8.dp.toPx() + wobble, center.y - 4.dp.toPx()),
    )
    drawCircle(
        color = Color(0xFFE53935),
        radius = 5.5.dp.toPx(),
        center = Offset(center.x + 9.dp.toPx() + wobble, center.y + 3.dp.toPx()),
    )
}

private fun DrawScope.drawBone(
    center: Offset,
    rotationDeg: Float,
    alpha: Float = 1f,
) {
    val rad = rotationDeg * PI.toFloat() / 180f
    val dx = cos(rad) * 16.dp.toPx()
    val dy = sin(rad) * 16.dp.toPx()
    val c = Color(0xFFFFF8E1).copy(alpha = alpha)
    drawLine(
        color = c,
        start = Offset(center.x - dx, center.y - dy),
        end = Offset(center.x + dx, center.y + dy),
        strokeWidth = 9.dp.toPx(),
        cap = StrokeCap.Round,
    )
    drawCircle(color = c, radius = 6.dp.toPx(), center = Offset(center.x - dx, center.y - dy - 4.dp.toPx()))
    drawCircle(color = c, radius = 6.dp.toPx(), center = Offset(center.x - dx, center.y - dy + 4.dp.toPx()))
    drawCircle(color = c, radius = 6.dp.toPx(), center = Offset(center.x + dx, center.y + dy - 4.dp.toPx()))
    drawCircle(color = c, radius = 6.dp.toPx(), center = Offset(center.x + dx, center.y + dy + 4.dp.toPx()))
}

private fun DrawScope.drawRiverWaves(baseY: Float, phase: Float) {
    val path = Path()
    val step = 18.dp.toPx()
    var x = 0f
    path.moveTo(0f, baseY)
    while (x <= size.width + step) {
        val y = baseY + sin((x / 55f) + phase * 2f * PI.toFloat()) * 4.dp.toPx()
        path.lineTo(x, y)
        x += step
    }
    drawPath(
        path = path,
        color = Color(0xFF81D4FA).copy(alpha = 0.72f),
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawGlowingHeart(
    center: Offset,
    scale: Float,
    tint: Color,
) {
    val r = 9.dp.toPx() * scale
    drawCircle(color = tint, radius = r, center = Offset(center.x - r * 0.65f, center.y - r * 0.3f))
    drawCircle(color = tint, radius = r, center = Offset(center.x + r * 0.65f, center.y - r * 0.3f))
    val triangle = Path().apply {
        moveTo(center.x - r * 1.55f, center.y)
        lineTo(center.x + r * 1.55f, center.y)
        lineTo(center.x, center.y + r * 1.75f)
        close()
    }
    drawPath(path = triangle, color = tint)
}

private fun DrawScope.drawSparkles(
    phase: Float,
    color: Color,
    count: Int,
) {
    repeat(count) { idx ->
        val fx = size.width * ((0.12f + idx * 0.13f + phase * 0.08f) % 0.90f + 0.05f)
        val fy = size.height * (0.24f + 0.42f * abs(sin((phase + idx * 0.19f) * 2f * PI.toFloat())))
        val alpha = 0.35f + 0.55f * abs(sin((phase * 2f + idx * 0.3f) * PI.toFloat()))
        drawCircle(
            color = color.copy(alpha = alpha),
            radius = (2.5f + (idx % 3)).dp.toPx(),
            center = Offset(fx, fy),
        )
    }
}
