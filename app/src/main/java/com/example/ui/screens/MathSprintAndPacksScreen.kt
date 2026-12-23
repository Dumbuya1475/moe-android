package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.audio.SoundEffectType
import com.example.data.ChildProgress
import com.example.data.LearningAgeTier
import com.example.data.MoeAdaptiveQuizEngine
import com.example.data.MoeLearningExtrasEngine
import com.example.data.MoeStickersCatalog
import com.example.data.OfflineWordPack
import com.example.ui.components.AnimatedStarCounterPill
import com.example.ui.components.DieCutStickerBadge
import com.example.ui.components.InteractiveWordPicture
import com.example.ui.components.SparkleBurstOverlay
import com.example.ui.components.StickerUnlockCelebrationDialog
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeBorderSubtle
import com.example.ui.theme.MoeGoldSoft
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeMatchCoral
import com.example.ui.theme.MoeMatchMint
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeProgressTrack

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MathSprintScreen(
    totalStars: Int,
    activeChildName: String?,
    activeChildAge: Int?,
    mathCorrectCount: Int,
    mathAttemptCount: Int,
    onRecordMathAnswer: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    soloCheckProgress: ChildProgress? = null,
) {
    val audio = LocalMoeAudio.current
    val soloReadiness = remember(activeChildAge, soloCheckProgress?.soloCheckRecentResults, soloCheckProgress?.soloCheckCurrentStreak) {
        soloCheckProgress?.let { MoeAdaptiveQuizEngine.resolveSoloCheckReadiness(activeChildAge, it) }
    }
    val initialTier = soloReadiness?.adaptiveTier ?: LearningAgeTier.fromChildAge(activeChildAge)
    var selectedTier by rememberSaveable(activeChildAge, initialTier) {
        mutableStateOf(initialTier)
    }
    var problemIdx by rememberSaveable { mutableIntStateOf(0) }
    var roundSeed by rememberSaveable { mutableIntStateOf(0) }

    val problem = remember(selectedTier, problemIdx, roundSeed) {
        MoeLearningExtrasEngine.buildMathSprintProblem(
            tier = selectedTier,
            problemIndex = problemIdx,
            roundSeed = roundSeed,
        )
    }

    var selectedOption by remember(problem.id) { mutableStateOf<String?>(null) }
    var recordedAttempt by remember(problem.id) { mutableStateOf(false) }
    var burstKey by remember(problem.id) { mutableIntStateOf(0) }
    val isSolved = selectedOption == problem.correctAnswer

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("math_sprint_list"),
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.math_sprint_title),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MoeInkDark,
                        )
                        val accuracyText = if (mathAttemptCount > 0) {
                            "${(mathCorrectCount * 100) / mathAttemptCount}% accuracy · $mathCorrectCount/$mathAttemptCount"
                        } else {
                            activeChildName?.let { "Tailored for $it" } ?: "Salone story math problems"
                        }
                        Text(
                            text = accuracyText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MoeInkMuted,
                        )
                    }
                    AnimatedStarCounterPill(
                        stars = totalStars,
                        label = stringResource(R.string.games_score_label, totalStars),
                    )
                }
            }

            if (soloReadiness != null && soloReadiness.recentAttempts > 0) {
                item {
                    Surface(
                        color = MoeMatchMint.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("math_solo_tuned_chip"),
                    ) {
                        Text(
                            text = stringResource(
                                R.string.math_solo_tuned_chip,
                                soloReadiness.adaptiveTier.shortLabel,
                                soloReadiness.badgeLabel,
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MoeNavy,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LearningAgeTier.entries) { tier ->
                        val isSelected = selectedTier == tier
                        Surface(
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                selectedTier = tier
                                problemIdx = 0
                            },
                            color = if (isSelected) MoeNavy else MoeLavenderChip,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("math_tier_${tier.name.lowercase()}"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = tier.shortLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (isSelected) Color.White else MoeInkDark,
                                )
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    color = MoeGoldSoft,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("math_problem_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                color = Color.White,
                                shape = CircleShape,
                                modifier = Modifier.size(64.dp),
                            ) {
                                InteractiveWordPicture(
                                    pictureId = problem.pictureId,
                                    isHighlighted = isSolved,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    color = Color.White,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.semantics(mergeDescendants = true) {},
                                ) {
                                    Text(
                                        text = problem.storyTitle,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MoeNavy,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = problem.tierLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MoeInkMuted,
                                )
                            }
                        }

                        Text(
                            text = problem.question,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                lineHeight = 23.sp,
                            ),
                            color = MoeInkDark,
                        )

                        AnimatedVisibility(visible = selectedOption != null) {
                            Surface(
                                color = if (isSolved) MoeMatchMint.copy(alpha = 0.35f) else MoeMatchCoral.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = if (isSolved) {
                                        stringResource(R.string.math_sprint_correct, problem.explanation)
                                    } else {
                                        stringResource(R.string.math_sprint_retry)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MoeInkDark,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }
                    }
                }
            }

            items(problem.options, key = { "${problem.id}_$it" }) { option ->
                val picked = selectedOption == option
                val isCorrect = option == problem.correctAnswer
                val optionScale by animateFloatAsState(
                    targetValue = if (picked) 1.03f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "math_opt_$option",
                )
                Surface(
                    onClick = {
                        selectedOption = option
                        if (!recordedAttempt) {
                            recordedAttempt = true
                            onRecordMathAnswer(isCorrect)
                        } else if (isCorrect && !isSolved) {
                            onRecordMathAnswer(true)
                        }
                        if (isCorrect) {
                            burstKey++
                            audio.playAnswerPraise("Spot on! ${problem.explanation}")
                        } else {
                            audio.playGentleRetry("Good try! Count carefully and try again!")
                        }
                    },
                    color = when {
                        picked && isCorrect -> MoeMatchMint
                        picked -> MoeMatchCoral
                        else -> MoeLavenderChip
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .graphicsLayer {
                            scaleX = optionScale
                            scaleY = optionScale
                        }
                        .testTag("math_option_$option"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MoeInkDark,
                        )
                        if (picked && isCorrect) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MoeProgressGreen)
                        }
                    }
                }
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            audio.playEffect(SoundEffectType.TAP_POP)
                            audio.speakSlowPronunciation(problem.question, "math_${problem.id}")
                        },
                        enabled = audio.ttsReady,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("math_hear_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.math_sprint_hear_btn), color = MoeNavy)
                    }
                    OutlinedButton(
                        onClick = {
                            audio.playEffect(SoundEffectType.BOOK_OPEN)
                            roundSeed++
                            problemIdx = 0
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("math_shuffle_button"),
                    ) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.games_random_mix_btn), color = MoeNavy)
                    }
                    Button(
                        onClick = {
                            audio.playEffect(SoundEffectType.PAGE_SWISH)
                            problemIdx++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("math_next_button"),
                    ) {
                        Text(stringResource(R.string.action_next), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        SparkleBurstOverlay(
            triggerKey = burstKey,
            modifier = Modifier.matchParentSize(),
        )
    }
}

@Composable
fun WordPacksScreen(
    installedPackIds: Set<String>,
    onToggleInstallPack: (String) -> Unit,
    onAwardStar: () -> Unit,
    modifier: Modifier = Modifier,
    completedPackIds: Set<String> = emptySet(),
    unlockedStickerIds: Set<String> = emptySet(),
    onCompletePack: (String) -> Unit = {},
    onOpenStickerBook: () -> Unit = {},
) {
    val audio = LocalMoeAudio.current
    var openedPack by remember { mutableStateOf<OfflineWordPack?>(null) }

    if (openedPack != null) {
        val pack = openedPack!!
        PackFlashcardsViewer(
            pack = pack,
            isStickerAlreadyUnlocked = MoeStickersCatalog.stickerForPack(pack.id).id in unlockedStickerIds,
            onBack = { openedPack = null },
            onAwardStar = onAwardStar,
            onCompletePack = { onCompletePack(pack.id) },
            onOpenStickerBook = {
                openedPack = null
                onOpenStickerBook()
            },
            modifier = modifier,
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .testTag("word_packs_list"),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.packs_screen_title),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MoeInkDark,
                        )
                        Text(
                            text = stringResource(R.string.packs_screen_sub),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MoeInkMuted,
                        )
                    }
                    val totalPackStickers = MoeStickersCatalog.packStickers.size
                    val unlockedPackStickers = MoeStickersCatalog.packStickers.count { it.id in unlockedStickerIds }
                    Surface(
                        onClick = {
                            audio.playEffect(SoundEffectType.TAP_POP)
                            onOpenStickerBook()
                        },
                        color = MoeGoldSoft,
                        border = BorderStroke(1.dp, MoeAmberAccent),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("packs_open_sticker_book_button"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = "$unlockedPackStickers/$totalPackStickers",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = MoeNavy,
                            )
                        }
                    }
                }
            }
        }

        items(MoeLearningExtrasEngine.wordPacks, key = { it.id }) { pack ->
            val isInstalled = pack.id in installedPackIds
            val packSticker = remember(pack.id) { MoeStickersCatalog.stickerForPack(pack.id) }
            val isCompleted = pack.id in completedPackIds || packSticker.id in unlockedStickerIds
            Surface(
                color = if (isInstalled) MoeMatchMint.copy(alpha = 0.22f) else MoeLavenderChip,
                border = if (isInstalled) BorderStroke(1.5.dp, MoeProgressGreen) else BorderStroke(1.dp, MoeBorderSubtle),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("word_pack_card_${pack.id}"),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(56.dp),
                        ) {
                            InteractiveWordPicture(
                                pictureId = pack.accentPictureId,
                                isHighlighted = isInstalled,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pack.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MoeInkDark,
                            )
                            Text(
                                text = "${pack.cards.size} cards · ${pack.sizeLabel} · ${pack.minTier.shortLabel}+",
                                style = MaterialTheme.typography.labelSmall,
                                color = MoeInkMuted,
                            )
                            if (isCompleted) {
                                Text(
                                    text = stringResource(R.string.sticker_pack_badge_done),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MoeProgressGreen,
                                )
                            }
                        }
                        DieCutStickerBadge(
                            sticker = packSticker,
                            unlocked = isCompleted,
                            sizeDp = 50.dp,
                        )
                    }

                    Text(
                        text = pack.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MoeInkDark,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (!isInstalled) {
                            Button(
                                onClick = {
                                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                    onToggleInstallPack(pack.id)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MoeNavy),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("pack_install_${pack.id}"),
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.packs_install_btn), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = {
                                    audio.playEffect(SoundEffectType.BOOK_OPEN)
                                    openedPack = pack
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("pack_open_${pack.id}"),
                            ) {
                                Icon(Icons.Rounded.Style, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.packs_open_cards_btn), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    audio.playEffect(SoundEffectType.TAP_POP)
                                    onToggleInstallPack(pack.id)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(R.string.packs_remove_btn), tint = MoeInkMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PackFlashcardsViewer(
    pack: OfflineWordPack,
    isStickerAlreadyUnlocked: Boolean,
    onBack: () -> Unit,
    onAwardStar: () -> Unit,
    onCompletePack: () -> Unit,
    onOpenStickerBook: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val audio = LocalMoeAudio.current
    var cardIndex by rememberSaveable(pack.id) { mutableIntStateOf(0) }
    var practicedIndices by remember(pack.id) { mutableStateOf(setOf(0)) }
    var showStickerDialog by remember(pack.id) { mutableStateOf(false) }
    var wasNewlyUnlocked by remember(pack.id) { mutableStateOf(false) }
    val card = pack.cards[cardIndex % pack.cards.size]
    val isLastCard = cardIndex >= pack.cards.lastIndex
    val packSticker = remember(pack.id) { MoeStickersCatalog.stickerForPack(pack.id) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back_button), modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pack.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MoeInkDark,
                )
                Text(
                    text = stringResource(
                        R.string.pack_cards_progress,
                        cardIndex + 1,
                        pack.cards.size,
                        practicedIndices.size,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MoeInkMuted,
                )
            }
        }

        LinearProgressIndicator(
            progress = { practicedIndices.size.toFloat() / pack.cards.size.coerceAtLeast(1).toFloat() },
            color = MoeProgressGreen,
            trackColor = MoeProgressTrack,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
        )

        Surface(
            color = MoeLavenderChip,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pack_flashcard_surface"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    color = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.size(96.dp),
                ) {
                    InteractiveWordPicture(
                        pictureId = card.pictureId,
                        isHighlighted = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                    )
                }

                Text(
                    text = card.english,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MoeNavy,
                    textAlign = TextAlign.Center,
                )
                Surface(
                    color = MoeAmberAccent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "Krio: ${card.krio}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MoeAmberAccent,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }

                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.voice_tip_syllables_label, card.syllables),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MoeNavy,
                        )
                        Text(
                            text = "English sounds like: ${card.englishSayIt}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoeInkDark,
                        )
                        Text(
                            text = "Krio sounds like: ${card.krioSayIt}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoeInkDark,
                        )
                        Text(
                            text = "“${card.exampleSentence}”",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MoeInkMuted,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = {
                            if (cardIndex !in practicedIndices) {
                                practicedIndices = practicedIndices + cardIndex
                                onAwardStar()
                            }
                            audio.playEffect(SoundEffectType.TAP_POP)
                            audio.speakSlowPronunciation(
                                "In English: ${card.english}, say ${card.englishSayIt}. In Krio: ${card.krio}, say ${card.krioSayIt}. ${card.exampleSentence}",
                                "card_${card.id}",
                            )
                        },
                        enabled = audio.ttsReady,
                        colors = ButtonDefaults.buttonColors(containerColor = MoeNavy),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("pack_card_voice_tip_btn"),
                    ) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.voice_tip_btn), color = Color.White)
                    }
                    Button(
                        onClick = {
                            if (!isLastCard) {
                                audio.playEffect(SoundEffectType.PAGE_SWISH)
                                val nextIndex = cardIndex + 1
                                cardIndex = nextIndex
                                practicedIndices = practicedIndices + nextIndex
                            } else {
                                practicedIndices = practicedIndices + cardIndex
                                wasNewlyUnlocked = !isStickerAlreadyUnlocked
                                if (!isStickerAlreadyUnlocked) {
                                    onAwardStar()
                                }
                                onCompletePack()
                                audio.playCelebration("Hooray! You finished ${pack.title}!")
                                showStickerDialog = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLastCard) MoeProgressGreen else MoeAmberAccent,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag(if (isLastCard) "pack_finish_btn" else "pack_card_next_btn"),
                    ) {
                        Text(
                            text = stringResource(if (isLastCard) R.string.pack_finish_btn else R.string.action_next),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }

    if (showStickerDialog) {
        StickerUnlockCelebrationDialog(
            sticker = packSticker,
            isNewlyUnlocked = wasNewlyUnlocked,
            headlineTitle = stringResource(R.string.sticker_unlock_pack_title),
            subtitleText = stringResource(R.string.sticker_unlock_pack_sub, pack.title),
            confirmLabel = stringResource(R.string.sticker_pack_complete_btn),
            onConfirm = {
                showStickerDialog = false
                onBack()
            },
            onDismiss = {
                showStickerDialog = false
            },
            onOpenStickerBook = {
                showStickerDialog = false
                onOpenStickerBook()
            },
        )
    }
}
