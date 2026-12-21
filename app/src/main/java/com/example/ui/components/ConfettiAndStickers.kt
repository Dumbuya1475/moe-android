package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.audio.SoundEffectType
import com.example.data.MoeSticker
import com.example.data.MoeStickersCatalog
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeBorderSubtle
import com.example.ui.theme.MoeCoral
import com.example.ui.theme.MoeGold
import com.example.ui.theme.MoeGoldSoft
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeMatchMint
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeProgressTrack
import com.example.ui.theme.MoeTeal
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val startX: Float,
    val startY: Float,
    val velX: Float,
    val velY: Float,
    val spinSpeed: Float,
    val wobblePhase: Float,
    val sizeDp: Float,
    val shapeKind: Int, // 0 = ribbon rect, 1 = circle dot, 2 = 4-pt sparkle star, 3 = triangle pennant
    val colorIndex: Int,
)

/**
 * Full-screen celebratory confetti shower that bursts outward and flutters downward
 * with physics-inspired drift and rotation whenever [triggerKey] increments (> 0).
 */
@Composable
fun ConfettiCelebrationOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier,
    durationMs: Int = 2500,
    particleCount: Int = 72,
) {
    val progress = remember { Animatable(1f) }
    val particles = remember(triggerKey, particleCount) {
        val rng = Random(triggerKey * 997 + 13)
        List(particleCount) { idx ->
            val fromLeftCannon = idx % 3 == 0
            val fromRightCannon = idx % 3 == 1
            val startX = when {
                fromLeftCannon -> rng.nextFloat() * 0.25f
                fromRightCannon -> 0.75f + rng.nextFloat() * 0.25f
                else -> 0.15f + rng.nextFloat() * 0.70f
            }
            val startY = if (fromLeftCannon || fromRightCannon) {
                0.32f + rng.nextFloat() * 0.18f
            } else {
                -0.08f - rng.nextFloat() * 0.25f
            }
            val velX = when {
                fromLeftCannon -> 0.28f + rng.nextFloat() * 0.55f
                fromRightCannon -> -(0.28f + rng.nextFloat() * 0.55f)
                else -> (rng.nextFloat() - 0.5f) * 0.35f
            }
            val velY = if (fromLeftCannon || fromRightCannon) {
                -(0.45f + rng.nextFloat() * 0.42f)
            } else {
                0.08f + rng.nextFloat() * 0.22f
            }
            ConfettiParticle(
                startX = startX,
                startY = startY,
                velX = velX,
                velY = velY,
                spinSpeed = (rng.nextFloat() - 0.5f) * 900f,
                wobblePhase = rng.nextFloat() * 6.28f,
                sizeDp = 6f + rng.nextFloat() * 7f,
                shapeKind = idx % 4,
                colorIndex = idx,
            )
        }
    }

    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = durationMs, easing = LinearEasing),
            )
        }
    }

    val t = progress.value
    if (triggerKey > 0 && t < 0.995f) {
        Canvas(
            modifier = modifier
                .fillMaxSize()
                .testTag("confetti_celebration_overlay"),
        ) {
            val palette = listOf(
                MoeAmberAccent,
                MoeProgressGreen,
                MoeCoral,
                MoeTeal,
                MoeGold,
                MoeMatchMint,
                MoeNavy,
                Color(0xFF9C72F5),
            )
            val gravity = 1.65f
            val alpha = when {
                t < 0.72f -> 1f
                else -> ((1f - t) / 0.28f).coerceIn(0f, 1f)
            }
            particles.forEach { p ->
                val wobble = sin(t * 9f + p.wobblePhase) * 0.035f
                val px = (p.startX + p.velX * t * 0.85f + wobble) * size.width
                val py = (p.startY + p.velY * t + 0.5f * gravity * t * t) * size.height
                if (py in -40f..(size.height + 40f) && px in -40f..(size.width + 40f)) {
                    val unit = p.sizeDp.dp.toPx()
                    val color = palette[p.colorIndex % palette.size].copy(alpha = alpha)
                    val angle = p.spinSpeed * t
                    val flipScale = (0.35f + 0.65f * kotlin.math.abs(cos((t * 7f + p.wobblePhase))))
                    rotate(degrees = angle, pivot = Offset(px, py)) {
                        when (p.shapeKind) {
                            0 -> drawRoundRect(
                                color = color,
                                topLeft = Offset(px - unit * 0.7f, py - unit * 0.35f * flipScale),
                                size = Size(unit * 1.4f, unit * 0.7f * flipScale),
                                cornerRadius = CornerRadius(unit * 0.16f, unit * 0.16f),
                            )
                            1 -> drawCircle(
                                color = color,
                                radius = unit * 0.42f,
                                center = Offset(px, py),
                            )
                            2 -> drawStickerSparkle(
                                center = Offset(px, py),
                                radius = unit * 0.82f,
                                color = color,
                            )
                            else -> {
                                val tri = Path().apply {
                                    moveTo(px, py - unit * 0.65f)
                                    lineTo(px + unit * 0.58f, py + unit * 0.52f)
                                    lineTo(px - unit * 0.58f, py + unit * 0.52f)
                                    close()
                                }
                                drawPath(tri, color = color)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tactile die-cut scalloped sticker badge showing either the full-color illustrated
 * reward or a crisp locked silhouette.
 */
@Composable
fun DieCutStickerBadge(
    sticker: MoeSticker,
    unlocked: Boolean,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 88.dp,
    animatePopKey: Int = 0,
) {
    val popScale = remember { Animatable(1f) }
    LaunchedEffect(animatePopKey, unlocked) {
        if (animatePopKey > 0 && unlocked) {
            popScale.snapTo(0.72f)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
    }

    val shimmerTransition = rememberInfiniteTransition(label = "sticker_shimmer_${sticker.id}")
    val gentleFloat by shimmerTransition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "sticker_float",
    )

    Box(
        modifier = modifier
            .size(sizeDp)
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
                translationY = if (unlocked && animatePopKey > 0) gentleFloat else 0f
            },
        contentAlignment = Alignment.Center,
    ) {
        // Die-cut scalloped white sticker rim + warm colored core
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width * 0.5f, size.height * 0.5f)
            val outerR = minOf(size.width, size.height) * 0.48f
            val lobes = 12

            // Subtle drop shadow
            drawCircle(
                color = if (unlocked) MoeNavy.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.06f),
                radius = outerR * 0.99f,
                center = Offset(c.x, c.y + 3.dp.toPx()),
            )

            // Scalloped die-cut white border
            repeat(lobes) { i ->
                val ang = (i * (360f / lobes)) * PI.toFloat() / 180f
                val lx = c.x + cos(ang) * outerR * 0.72f
                val ly = c.y + sin(ang) * outerR * 0.72f
                drawCircle(
                    color = if (unlocked) Color.White else Color(0xFFF1F5F9),
                    radius = outerR * 0.28f,
                    center = Offset(lx, ly),
                )
            }
            drawCircle(
                color = if (unlocked) Color.White else Color(0xFFF1F5F9),
                radius = outerR * 0.88f,
                center = c,
            )

            // Glossy inner gradient disc
            if (unlocked) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White,
                            sticker.accentColor.copy(alpha = 0.22f),
                            sticker.accentColor.copy(alpha = 0.48f),
                        ),
                        center = Offset(c.x - outerR * 0.18f, c.y - outerR * 0.22f),
                        radius = outerR * 1.1f,
                    ),
                    radius = outerR * 0.79f,
                    center = c,
                )
                drawCircle(
                    color = sticker.accentColor,
                    radius = outerR * 0.79f,
                    center = c,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5.dp.toPx()),
                )
                // Glossy top arc highlight
                drawArc(
                    color = Color.White.copy(alpha = 0.65f),
                    startAngle = 205f,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = Offset(c.x - outerR * 0.66f, c.y - outerR * 0.66f),
                    size = Size(outerR * 1.32f, outerR * 1.32f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 3.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    ),
                )
            } else {
                drawCircle(
                    color = Color(0xFFE2E8F0),
                    radius = outerR * 0.78f,
                    center = c,
                )
            }
        }

        if (unlocked) {
            InteractiveWordPicture(
                pictureId = sticker.pictureId,
                isHighlighted = true,
                animateMotion = animatePopKey > 0,
                modifier = Modifier
                    .size(sizeDp * 0.60f)
                    .offset(y = (-2).dp),
            )
            // Corner sparkle glint
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MoeGold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-4).dp, y = 4.dp)
                    .size(sizeDp * 0.22f),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(sizeDp * 0.50f)
                    .alpha(0.32f),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = stringResource(R.string.sticker_locked_cd),
                    tint = MoeInkMuted,
                    modifier = Modifier.size(sizeDp * 0.28f),
                )
            }
        }
    }
}

/**
 * Full-screen celebration dialog shown when a child finishes a story or completes an
 * offline phonics pack, complete with fluttering confetti and an animated sticker unlock.
 */
@Composable
fun StickerUnlockCelebrationDialog(
    sticker: MoeSticker,
    isNewlyUnlocked: Boolean,
    headlineTitle: String,
    subtitleText: String,
    confirmLabel: String,
    onConfirm: (ratingStars: Int) -> Unit,
    onDismiss: () -> Unit,
    showRatingStars: Boolean = false,
    dismissLabel: String? = null,
    onOpenStickerBook: (() -> Unit)? = null,
) {
    val audio = LocalMoeAudio.current
    var confettiKey by remember(sticker.id) { mutableIntStateOf(1) }
    var selectedStars by remember(sticker.id) { mutableIntStateOf(5) }
    val cardScale = remember(sticker.id) { Animatable(0.84f) }

    LaunchedEffect(sticker.id) {
        cardScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MoeNavy.copy(alpha = 0.58f)),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
                    .graphicsLayer {
                        scaleX = cardScale.value
                        scaleY = cardScale.value
                    }
                    .testTag("sticker_unlock_dialog"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 22.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                        // Top celebratory ribbon pill
                        Surface(
                            color = if (isNewlyUnlocked) MoeAmberAccent else MoeProgressGreen,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.rotate(-2f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = if (isNewlyUnlocked) Icons.Rounded.AutoAwesome else Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = stringResource(
                                        if (isNewlyUnlocked) R.string.sticker_new_badge else R.string.sticker_earned_badge,
                                    ),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp,
                                    ),
                                    color = Color.White,
                                )
                            }
                        }

                        // Tappable popping die-cut sticker (replays confetti on tap!)
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    confettiKey++
                                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                }
                                .padding(4.dp)
                                .testTag("sticker_unlock_badge"),
                            contentAlignment = Alignment.Center,
                        ) {
                            DieCutStickerBadge(
                                sticker = sticker,
                                unlocked = true,
                                sizeDp = 128.dp,
                                animatePopKey = confettiKey,
                            )
                        }

                        Text(
                            text = headlineTitle,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MoeNavy,
                            textAlign = TextAlign.Center,
                        )

                        Surface(
                            color = MoeGoldSoft,
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = sticker.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MoeInkDark,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("sticker_unlock_title"),
                                )
                                Text(
                                    text = sticker.krioCheer,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MoeAmberAccent,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }

                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MoeInkMuted,
                            textAlign = TextAlign.Center,
                        )

                        if (showRatingStars) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                (1..5).forEach { star ->
                                    val filled = star <= selectedStars
                                    IconButton(
                                        onClick = {
                                            selectedStars = star
                                            audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                        },
                                        modifier = Modifier.testTag("finish_rate_star_$star"),
                                    ) {
                                        Icon(
                                            imageVector = if (filled) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                            contentDescription = stringResource(R.string.cd_star_rating, star),
                                            tint = if (filled) MoeAmberAccent else MoeInkMuted,
                                            modifier = Modifier.size(34.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Button(
                            onClick = { onConfirm(selectedStars) },
                            colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag(if (showRatingStars) "finish_rate_save_button" else "sticker_unlock_confirm_button"),
                        ) {
                            Text(
                                text = confirmLabel,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            )
                        }

                        if (onOpenStickerBook != null) {
                            TextButton(
                                onClick = onOpenStickerBook,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("sticker_unlock_view_book_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.sticker_view_book_btn),
                                    color = MoeNavy,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        } else if (dismissLabel != null) {
                            TextButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("finish_rate_skip_button"),
                            ) {
                                Text(dismissLabel, color = MoeInkMuted)
                            }
                        }
                    }
                }

            // Confetti showers cleanly across the full overlay above the card edges
            ConfettiCelebrationOverlay(
                triggerKey = confettiKey,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/**
 * Interactive Sticker Book modal bottom sheet displaying every story & phonics sticker
 * unlocked offline for the active child profile.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StickerBookSheet(
    unlockedStickerIds: Set<String>,
    childName: String?,
    onDismiss: () -> Unit,
) {
    val audio = LocalMoeAudio.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val all = MoeStickersCatalog.allStickers
    val storyList = MoeStickersCatalog.storyStickers
    val packList = MoeStickersCatalog.packStickers
    val unlockedCount = all.count { it.id in unlockedStickerIds }
    var selectedSticker by remember { mutableStateOf<MoeSticker?>(null) }
    var burstKey by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (childName.isNullOrBlank()) {
                                stringResource(R.string.sticker_book_title)
                            } else {
                                stringResource(R.string.sticker_book_title_for_child, childName)
                            },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MoeNavy,
                        )
                        Text(
                            text = stringResource(R.string.sticker_book_progress, unlockedCount, all.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MoeProgressGreen,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("sticker_book_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_back_button),
                            tint = MoeInkDark,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { unlockedCount.toFloat() / all.size.coerceAtLeast(1).toFloat() },
                    color = MoeProgressGreen,
                    trackColor = MoeProgressTrack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                )

                selectedSticker?.let { sticker ->
                    val isUnlocked = sticker.id in unlockedStickerIds
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = if (isUnlocked) MoeGoldSoft else MoeLavenderChip,
                        border = BorderStroke(
                            1.dp,
                            if (isUnlocked) MoeAmberAccent else MoeBorderSubtle,
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sticker_detail_banner"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            DieCutStickerBadge(
                                sticker = sticker,
                                unlocked = isUnlocked,
                                sizeDp = 56.dp,
                                animatePopKey = if (isUnlocked) burstKey else 0,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sticker.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MoeInkDark,
                                )
                                Text(
                                    text = if (isUnlocked) {
                                        "${sticker.subtitle} · ${sticker.krioCheer}"
                                    } else {
                                        stringResource(R.string.sticker_how_to_unlock, sticker.subtitle)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoeInkMuted,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .testTag("sticker_book_grid"),
                ) {
                    item(span = { GridItemSpan(3) }) {
                        Text(
                            text = stringResource(R.string.sticker_section_stories),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MoeNavy,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    items(storyList, key = { it.id }) { sticker ->
                        StickerGridTile(
                            sticker = sticker,
                            unlocked = sticker.id in unlockedStickerIds,
                            onClick = {
                                selectedSticker = sticker
                                if (sticker.id in unlockedStickerIds) {
                                    burstKey++
                                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                } else {
                                    audio.playEffect(SoundEffectType.TAP_POP)
                                }
                            },
                        )
                    }
                    item(span = { GridItemSpan(3) }) {
                        Text(
                            text = stringResource(R.string.sticker_section_packs),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MoeNavy,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    items(packList, key = { it.id }) { sticker ->
                        StickerGridTile(
                            sticker = sticker,
                            unlocked = sticker.id in unlockedStickerIds,
                            onClick = {
                                selectedSticker = sticker
                                if (sticker.id in unlockedStickerIds) {
                                    burstKey++
                                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                } else {
                                    audio.playEffect(SoundEffectType.TAP_POP)
                                }
                            },
                        )
                    }
                }
            }

            ConfettiCelebrationOverlay(
                triggerKey = burstKey,
                modifier = Modifier.matchParentSize(),
                durationMs = 1600,
                particleCount = 38,
            )
        }
    }
}

@Composable
private fun StickerGridTile(
    sticker: MoeSticker,
    unlocked: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (unlocked) MoeMatchMint.copy(alpha = 0.14f) else Color(0xFFF8FAFC),
        border = BorderStroke(
            width = if (unlocked) 1.5.dp else 1.dp,
            color = if (unlocked) sticker.accentColor.copy(alpha = 0.7f) else MoeBorderSubtle,
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sticker_tile_${sticker.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DieCutStickerBadge(
                sticker = sticker,
                unlocked = unlocked,
                sizeDp = 64.dp,
            )
            Text(
                text = if (unlocked) sticker.title else stringResource(R.string.sticker_locked_label),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (unlocked) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 11.sp,
                ),
                color = if (unlocked) MoeInkDark else MoeInkMuted,
                maxLines = 2,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun DrawScope.drawStickerSparkle(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius * 0.30f, center.y - radius * 0.30f)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + radius * 0.30f, center.y + radius * 0.30f)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius * 0.30f, center.y + radius * 0.30f)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - radius * 0.30f, center.y - radius * 0.30f)
        close()
    }
    drawPath(path = path, color = color)
}
