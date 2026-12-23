package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.audio.SoundEffectType
import com.example.data.AdaptiveAdjustmentDirection
import com.example.data.AdaptiveQuizSubject
import com.example.data.ChildProgress
import com.example.data.LearningAgeTier
import com.example.data.MoeAdaptiveQuizEngine
import com.example.data.SoloCheckReadiness
import com.example.ui.components.AnimatedStarCounterPill
import com.example.ui.components.InteractiveWordPicture
import com.example.ui.components.SparkleBurstOverlay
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
fun AdaptiveQuizScreen(
    totalStars: Int,
    activeChildName: String?,
    activeChildAge: Int?,
    progress: ChildProgress,
    onAwardStar: () -> Unit,
    onRecordMathAnswer: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val audio = LocalMoeAudio.current
    val readiness = remember(activeChildAge, progress.soloCheckRecentResults, progress.soloCheckCurrentStreak, progress.soloCheckBestStreak) {
        MoeAdaptiveQuizEngine.resolveSoloCheckReadiness(activeChildAge, progress)
    }

    var selectedSubject by rememberSaveable { mutableStateOf(AdaptiveQuizSubject.MIXED) }
    var activeTier by rememberSaveable(readiness.adaptiveTier) {
        mutableStateOf(readiness.adaptiveTier)
    }
    var questionIdx by rememberSaveable { mutableIntStateOf(0) }
    var roundSeed by rememberSaveable { mutableIntStateOf(0) }
    var quizStreak by rememberSaveable { mutableIntStateOf(0) }
    var quizCorrect by rememberSaveable { mutableIntStateOf(0) }
    var quizAttempts by rememberSaveable { mutableIntStateOf(0) }
    val recentQuizResults = remember { mutableStateListOf<Boolean>() }
    var shiftMessage by remember { mutableStateOf<String?>(null) }

    val question = remember(
        selectedSubject,
        activeTier,
        questionIdx,
        roundSeed,
        progress.practiceSpellingWords,
        progress.knownReadingWords,
    ) {
        MoeAdaptiveQuizEngine.buildQuizQuestion(
            subject = selectedSubject,
            tier = activeTier,
            questionIndex = questionIdx,
            roundSeed = roundSeed,
            practiceSpellingWords = progress.practiceSpellingWords,
            knownReadingWords = progress.knownReadingWords,
        )
    }

    var selectedOption by remember(question.id) { mutableStateOf<String?>(null) }
    var hasRecordedFirstAttempt by remember(question.id) { mutableStateOf(false) }
    var showKrioHint by remember(question.id) { mutableStateOf(false) }
    var burstKey by remember(question.id) { mutableIntStateOf(0) }
    val isSolved = selectedOption == question.correctAnswer

    fun advanceToNextQuestion() {
        val nextTier = MoeAdaptiveQuizEngine.adjustTierMidQuiz(
            currentTier = activeTier,
            recentQuizResults = recentQuizResults.toList(),
            quizStreak = quizStreak,
        )
        shiftMessage = when {
            nextTier.ordinal > activeTier.ordinal -> {
                quizStreak = 0
                "Level Up! Moving to ${nextTier.shortLabel}."
            }
            nextTier.ordinal < activeTier.ordinal -> {
                recentQuizResults.clear()
                "Warm-up support active · ${nextTier.shortLabel}."
            }
            else -> null
        }
        activeTier = nextTier
        questionIdx++
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("adaptive_quiz_list"),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.adaptive_quiz_title),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MoeInkDark,
                        )
                        Text(
                            text = activeChildName?.let {
                                stringResource(R.string.adaptive_quiz_subtitle_child, it)
                            } ?: stringResource(R.string.adaptive_quiz_subtitle_default),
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

            // Solo Check Readiness & Difficulty Adjustment Card
            item {
                SoloCheckReadinessCard(
                    readiness = readiness,
                    activeTier = activeTier,
                    quizStreak = quizStreak,
                    quizCorrect = quizCorrect,
                    quizAttempts = quizAttempts,
                )
            }

            // Subject Filter Pills
            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AdaptiveQuizSubject.entries.forEach { subject ->
                        val isSelected = selectedSubject == subject
                        Surface(
                            onClick = {
                                selectedSubject = subject
                                questionIdx = 0
                                shiftMessage = null
                            },
                            color = if (isSelected) MoeNavy else MoeLavenderChip,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("adaptive_subject_${subject.name.lowercase()}"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = subject.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (isSelected) Color.White else MoeInkDark,
                                )
                            }
                        }
                    }
                }
            }

            // Live mid-quiz difficulty shift toast
            item {
                AnimatedVisibility(
                    visible = shiftMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Surface(
                        color = MoeMatchMint.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MoeProgressGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("adaptive_shift_banner"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MoeProgressGreen,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = shiftMessage.orEmpty(),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MoeInkDark,
                            )
                        }
                    }
                }
            }

            // Question Card
            item {
                val cardBg = if (question.subject == AdaptiveQuizSubject.NUMERACY) {
                    MoeGoldSoft
                } else {
                    MoeLavenderChip
                }
                Surface(
                    color = cardBg,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("adaptive_question_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                color = Color.White,
                                shape = CircleShape,
                                modifier = Modifier.size(62.dp),
                            ) {
                                InteractiveWordPicture(
                                    pictureId = question.pictureId,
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
                                        text = question.skillBadge,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MoeNavy,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(
                                        R.string.adaptive_quiz_tier_label,
                                        question.tier.shortLabel,
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MoeInkMuted,
                                    modifier = Modifier.testTag("adaptive_question_tier_text"),
                                )
                            }
                        }

                        Text(
                            text = question.prompt,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                lineHeight = 23.sp,
                            ),
                            color = MoeInkDark,
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { audio.speakExplicitWord(question.prompt, question.id) },
                                enabled = audio.ttsReady,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = MoeNavy,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.adaptive_quiz_hear_btn),
                                    color = MoeNavy,
                                )
                            }

                            if (!question.krioHint.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = { showKrioHint = !showKrioHint },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("adaptive_krio_hint_btn"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        tint = MoeAmberAccent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.adaptive_quiz_hint_btn),
                                        color = MoeNavy,
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = showKrioHint && !question.krioHint.isNullOrBlank()) {
                            Surface(
                                color = Color.White.copy(alpha = 0.88f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = question.krioHint.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = MoeNavy,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }

                        AnimatedVisibility(visible = selectedOption != null) {
                            Surface(
                                color = if (isSolved) {
                                    MoeMatchMint.copy(alpha = 0.35f)
                                } else {
                                    MoeMatchCoral.copy(alpha = 0.18f)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("adaptive_feedback_banner"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (isSolved) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = MoeProgressGreen,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = if (isSolved) {
                                            stringResource(R.string.adaptive_quiz_correct, question.explanation)
                                        } else {
                                            stringResource(R.string.adaptive_quiz_try_again)
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MoeInkDark,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Answer Options
            items(question.options, key = { "${question.id}_$it" }) { option ->
                val picked = selectedOption == option
                val isCorrect = option == question.correctAnswer
                val optionScale by animateFloatAsState(
                    targetValue = if (picked) 1.03f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "adaptive_opt_$option",
                )
                Surface(
                    onClick = {
                        selectedOption = option
                        if (!hasRecordedFirstAttempt) {
                            hasRecordedFirstAttempt = true
                            quizAttempts++
                            recentQuizResults += isCorrect
                            if (isCorrect) {
                                quizCorrect++
                                quizStreak++
                            } else {
                                quizStreak = 0
                            }
                            if (question.subject == AdaptiveQuizSubject.NUMERACY) {
                                onRecordMathAnswer(isCorrect)
                            } else if (isCorrect) {
                                onAwardStar()
                            }
                        } else if (isCorrect && !isSolved) {
                            if (question.subject == AdaptiveQuizSubject.NUMERACY) {
                                onRecordMathAnswer(true)
                            } else {
                                onAwardStar()
                            }
                        }
                        if (isCorrect) {
                            burstKey++
                            audio.playAnswerPraise(question.explanation)
                        } else {
                            audio.playGentleRetry("Good try! Give another answer a go.")
                        }
                    },
                    color = when {
                        picked && isCorrect -> MoeMatchMint
                        picked -> MoeMatchCoral
                        else -> Color.White
                    },
                    border = BorderStroke(
                        width = if (picked) 0.dp else 1.dp,
                        color = if (picked) Color.Transparent else MoeBorderSubtle,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = if (picked) 4.dp else 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .graphicsLayer {
                            scaleX = optionScale
                            scaleY = optionScale
                        }
                        .testTag("adaptive_option_$option"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = if (picked && !isCorrect) Color.White else MoeInkDark,
                            modifier = Modifier.weight(1f),
                        )
                        if (picked && isCorrect) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MoeNavy,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            // Footer Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            roundSeed++
                            questionIdx = 0
                            shiftMessage = null
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("adaptive_shuffle_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = null,
                            tint = MoeNavy,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.adaptive_quiz_shuffle_btn), color = MoeNavy)
                    }
                    Button(
                        onClick = { advanceToNextQuestion() },
                        colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("adaptive_next_btn"),
                    ) {
                        Text(
                            text = stringResource(R.string.action_next),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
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
private fun SoloCheckReadinessCard(
    readiness: SoloCheckReadiness,
    activeTier: LearningAgeTier,
    quizStreak: Int,
    quizCorrect: Int,
    quizAttempts: Int,
) {
    val badgeBg = when (readiness.direction) {
        AdaptiveAdjustmentDirection.STEP_UP -> MoeMatchMint
        AdaptiveAdjustmentDirection.STEP_DOWN -> MoeGoldSoft
        AdaptiveAdjustmentDirection.BASELINE -> MoeLavenderChip
    }
    val badgeIcon = when (readiness.direction) {
        AdaptiveAdjustmentDirection.STEP_UP -> Icons.Rounded.TrendingUp
        AdaptiveAdjustmentDirection.STEP_DOWN -> Icons.Rounded.TrendingDown
        AdaptiveAdjustmentDirection.BASELINE -> Icons.Rounded.Psychology
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MoeBorderSubtle),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("adaptive_readiness_card"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MoeNavy.copy(alpha = 0.06f),
                            badgeBg.copy(alpha = 0.25f),
                        ),
                    ),
                )
                .padding(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.semantics(mergeDescendants = true) {},
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = badgeIcon,
                                contentDescription = null,
                                tint = MoeNavy,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${readiness.badgeLabel} · ${activeTier.shortLabel}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MoeNavy,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = MoeAmberAccent,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.adaptive_quiz_streak_pill, readiness.currentStreak),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MoeInkDark,
                            modifier = Modifier.testTag("adaptive_solo_streak_text"),
                        )
                    }
                }

                Text(
                    text = readiness.reasonSummary,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = MoeInkDark,
                )

                val pct = readiness.recentAccuracyPct
                if (pct != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.adaptive_quiz_solo_accuracy,
                                    pct,
                                    readiness.recentAttempts,
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MoeNavy,
                            )
                            if (quizAttempts > 0) {
                                Text(
                                    text = stringResource(
                                        R.string.adaptive_quiz_session_score,
                                        quizCorrect,
                                        quizAttempts,
                                        quizStreak,
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MoeInkMuted,
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (pct / 100f).coerceIn(0f, 1f) },
                            color = when {
                                pct >= 80 -> MoeProgressGreen
                                pct >= 50 -> MoeAmberAccent
                                else -> MoeMatchCoral
                            },
                            trackColor = MoeProgressTrack,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                        )
                    }
                }
            }
        }
    }
}
