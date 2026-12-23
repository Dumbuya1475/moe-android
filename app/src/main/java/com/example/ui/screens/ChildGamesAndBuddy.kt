package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.audio.SoloVoiceRecorder
import com.example.audio.SoundEffectType
import com.example.data.BuddyMessage
import kotlinx.coroutines.launch
import com.example.data.LearningAgeTier
import com.example.data.MoeLearningExtrasEngine
import com.example.ui.components.AnimatedStarCounterPill
import com.example.ui.components.SparkleBurstOverlay
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeBorderSubtle
import com.example.ui.theme.MoeChatBubbleBlue
import com.example.ui.theme.MoeChatBubbleGreen
import com.example.ui.theme.MoeGoldSoft
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeMatchCoral
import com.example.ui.theme.MoeMatchMint
import com.example.ui.theme.MoeMilPeach
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen

@Composable
fun MediaDetectiveScreen(
    totalStars: Int,
    onAwardStar: () -> Unit,
    activeChildAge: Int? = null,
    detectiveCorrectCount: Int = 0,
    detectiveAttemptCount: Int = 0,
    onRecordDetectiveAnswer: (Boolean) -> Unit = { if (it) onAwardStar() },
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.mil_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MoeInkDark,
                )
                if (detectiveAttemptCount > 0) {
                    Text(
                        text = stringResource(R.string.mil_accuracy_pill, detectiveCorrectCount, detectiveAttemptCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = MoeInkMuted,
                        modifier = Modifier.testTag("mil_accuracy_pill"),
                    )
                }
            }
            AnimatedStarCounterPill(
                stars = totalStars,
                label = stringResource(R.string.games_score_label, totalStars),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        MediaDetectiveMilContent(
            totalStars = totalStars,
            onAwardStar = onAwardStar,
            activeChildAge = activeChildAge,
            onRecordDetectiveAnswer = onRecordDetectiveAnswer,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun MediaDetectiveMilContent(
    totalStars: Int,
    onAwardStar: () -> Unit,
    activeChildAge: Int? = null,
    onRecordDetectiveAnswer: (Boolean) -> Unit = { if (it) onAwardStar() },
    modifier: Modifier = Modifier,
) {
    val audio = LocalMoeAudio.current
    var selectedTier by rememberSaveable(activeChildAge) {
        mutableStateOf(LearningAgeTier.fromChildAge(activeChildAge))
    }
    var roundSeed by rememberSaveable { mutableIntStateOf(0) }
    var showQuiz by rememberSaveable { mutableStateOf(false) }
    var clueIndex by rememberSaveable { mutableIntStateOf(0) }

    val tierClues = remember(selectedTier, roundSeed) {
        MoeLearningExtrasEngine.cluesForTier(selectedTier, roundSeed)
    }
    val safeIndex = if (tierClues.isNotEmpty()) clueIndex % tierClues.size else 0
    val currentClue = tierClues[safeIndex]

    var selectedAnswer by remember(currentClue.id, showQuiz) { mutableStateOf<String?>(null) }
    var recordedAttempt by remember(currentClue.id, showQuiz) { mutableStateOf(false) }
    var tipRevealed by remember(currentClue.id) { mutableStateOf(false) }
    var owlBurstKey by remember(currentClue.id) { mutableIntStateOf(0) }
    var quizBurstKey by remember(currentClue.id, showQuiz) { mutableIntStateOf(0) }

    val owlTransition = rememberInfiniteTransition(label = "detective_owl_motion")
    val owlPulse by owlTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "owl_pulse",
    )
    val owlPop = remember { Animatable(1f) }
    LaunchedEffect(owlBurstKey) {
        if (owlBurstKey > 0) {
            owlPop.snapTo(1.07f)
            owlPop.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Age-tier selector + shuffle
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(LearningAgeTier.entries) { tier ->
                    val isSelected = selectedTier == tier
                    Surface(
                        onClick = {
                            audio.playEffect(SoundEffectType.TAP_POP)
                            selectedTier = tier
                            clueIndex = 0
                        },
                        color = if (isSelected) MoeNavy else MoeLavenderChip,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("mil_tier_${tier.name.lowercase()}"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
            OutlinedButton(
                onClick = {
                    audio.playEffect(SoundEffectType.BOOK_OPEN)
                    roundSeed++
                    clueIndex = 0
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("mil_shuffle_button"),
            ) {
                Icon(Icons.Rounded.Shuffle, contentDescription = stringResource(R.string.mil_shuffle_btn), tint = MoeNavy, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.mil_shuffle_btn), color = MoeNavy, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
        }

        // Illustrated Detective Owl Hero Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MoeNavy,
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp)
                .clickable(role = Role.Button) {
                    owlBurstKey++
                    tipRevealed = true
                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                }
                .testTag("mil_detective_owl_hero"),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_detective_owl_1797506573857),
                    contentDescription = stringResource(R.string.mil_tap_owl_hint),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val combined = owlPulse * owlPop.value
                            scaleX = combined
                            scaleY = combined
                        },
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, MoeNavy.copy(alpha = 0.78f)),
                            ),
                        ),
                )
                SparkleBurstOverlay(triggerKey = owlBurstKey)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.mil_tap_owl_hint),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        color = MoeAmberAccent,
                        shape = RoundedCornerShape(50),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Clue ${safeIndex + 1}/${tierClues.size}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }

        Surface(
            color = MoeLavenderChip,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                MilSegmentTab(
                    label = stringResource(R.string.mil_tab_lessons),
                    selected = !showQuiz,
                    onClick = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        showQuiz = false
                    },
                    testTag = "mil_tab_lessons",
                    modifier = Modifier.weight(1f),
                )
                MilSegmentTab(
                    label = stringResource(R.string.mil_tab_quiz),
                    selected = showQuiz,
                    onClick = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        showQuiz = true
                    },
                    testTag = "mil_tab_quiz",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Surface(
            color = MoeMilPeach,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 210.dp)
                .testTag("mil_peach_card"),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = MoeNavy,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Clue ${safeIndex + 1} of ${tierClues.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MoeNavy,
                            )
                        }
                        Text(
                            text = stringResource(R.string.games_score_label, totalStars),
                            style = MaterialTheme.typography.labelMedium,
                            color = MoeInkDark,
                        )
                    }

                    if (!showQuiz) {
                        Text(
                            text = "Clue ${safeIndex + 1}: ${currentClue.title}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MoeInkDark,
                        )
                        Text(
                            text = currentClue.lesson,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MoeInkDark,
                        )

                        Surface(
                            onClick = {
                                tipRevealed = !tipRevealed
                                if (tipRevealed) {
                                    owlBurstKey++
                                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                } else {
                                    audio.playEffect(SoundEffectType.TAP_POP)
                                }
                            },
                            color = Color.White.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("mil_flip_clue_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MoeAmberAccent,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.mil_flip_clue_btn),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MoeNavy,
                                )
                            }
                        }

                        AnimatedVisibility(visible = tipRevealed) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    color = MoeGoldSoft,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("mil_secret_tip_card"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = "${stringResource(R.string.mil_clue_revealed_prefix)} ${currentClue.secretTip}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MoeInkDark,
                                        )
                                        Text(
                                            text = "${stringResource(R.string.voice_tip_krio_prefix)} ${currentClue.krioTip}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = MoeNavy,
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        audio.playEffect(SoundEffectType.TAP_POP)
                                        audio.speakSlowPronunciation(currentClue.krioTip, "mil_krio_${currentClue.id}")
                                    },
                                    enabled = audio.ttsReady,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("mil_krio_tip_button"),
                                ) {
                                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.mil_krio_tip_btn), color = MoeNavy, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        Text(
                            text = currentClue.quizQuestion,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MoeInkDark,
                        )
                        currentClue.choices.forEach { option ->
                            val isPicked = selectedAnswer == option
                            val isRight = option == currentClue.correctChoice
                            val choiceScale by animateFloatAsState(
                                targetValue = if (isPicked) 1.03f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "mil_choice_scale_$option",
                            )
                            Surface(
                                onClick = {
                                    val wasSolved = selectedAnswer == currentClue.correctChoice
                                    selectedAnswer = option
                                    if (!recordedAttempt) {
                                        recordedAttempt = true
                                        onRecordDetectiveAnswer(isRight)
                                    } else if (isRight && !wasSolved) {
                                        onRecordDetectiveAnswer(true)
                                    }
                                    if (isRight) {
                                        quizBurstKey++
                                        audio.playAnswerPraise("Smart detective! Safe choice!")
                                    } else {
                                        audio.playGentleRetry("Hmm, let's think safe! Try another answer!")
                                    }
                                },
                                color = when {
                                    isPicked && isRight -> MoeProgressGreen
                                    isPicked -> MoeAmberAccent
                                    else -> Color.White
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .graphicsLayer {
                                        scaleX = choiceScale
                                        scaleY = choiceScale
                                    }
                                    .testTag("mil_choice_$option"),
                            ) {
                                Box(
                                    contentAlignment = Alignment.CenterStart,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isPicked) Color.White else MoeInkDark,
                                    )
                                }
                            }
                        }
                    }
                }

                SparkleBurstOverlay(
                    triggerKey = quizBurstKey,
                    modifier = Modifier.matchParentSize(),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = {
                    audio.playEffect(SoundEffectType.TAP_POP)
                    if (audio.ttsReady) {
                        val spoken = if (showQuiz) currentClue.quizQuestion else "${currentClue.title}. ${currentClue.lesson}"
                        audio.speakExplicitWord(spoken, "mil_${currentClue.id}")
                    } else if (safeIndex > 0) {
                        clueIndex--
                    }
                },
                color = MoeLavenderChip,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("mil_preview_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = MoeInkDark, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_preview),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MoeInkDark,
                    )
                }
            }

            Button(
                onClick = {
                    audio.playEffect(SoundEffectType.PAGE_SWISH)
                    clueIndex = (safeIndex + 1) % tierClues.size
                },
                colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("mil_next_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_next),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp),
                )
            }
        }
    }
}

@Composable
private fun MilSegmentTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) MoeAmberAccent else Color.Transparent)
            .clickable(role = Role.Tab, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) Color.White else MoeInkDark,
        )
    }
}

@Composable
fun AskMiTichaContent(
    messages: List<BuddyMessage>,
    onSendQuestion: (String) -> Unit,
    onSendVoiceQuestion: (ByteArray) -> Unit = {},
    isBuddyThinking: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val audio = LocalMoeAudio.current
    val voiceRecorder = remember { SoloVoiceRecorder() }
    var inputText by rememberSaveable { mutableStateOf("") }
    var isVoiceRecording by remember { mutableStateOf(false) }
    var voiceLevel by remember { mutableFloatStateOf(0f) }
    var voiceHint by remember { mutableStateOf<String?>(null) }

    DisposableEffect(voiceRecorder) {
        onDispose { voiceRecorder.requestStop() }
    }

    fun startVoiceAsk() {
        if (isVoiceRecording || isBuddyThinking) return
        isVoiceRecording = true
        voiceHint = null
        audio.stopVoice()
        scope.launch {
            val wavResult = voiceRecorder.recordAudioWav(
                maxRecordMs = 12_000L,
                silenceAfterSpeechMs = 1_500L,
                onLevelChanged = { voiceLevel = it },
            )
            isVoiceRecording = false
            voiceLevel = 0f
            val wav = wavResult.getOrNull()
            if (wav != null && wav.isNotEmpty()) {
                onSendVoiceQuestion(wav)
            } else {
                voiceHint = wavResult.exceptionOrNull()?.message
                    ?: "I didn't hear a question. Tap the mic and speak clearly!"
            }
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) startVoiceAsk()
        else voiceHint = "Allow microphone access so you can talk to MiTicha."
    }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size + 1)
        }
    }
    val quickPrompts = listOf(
        "What does 'Luk watin ar fen!' mean?",
        "Tell me about Anansi",
        "Online safety tip",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        Text(
            text = stringResource(R.string.miticha_title),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MoeInkDark,
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    color = MoeGoldSoft,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.miticha_live_ai_notice),
                            style = MaterialTheme.typography.labelMedium,
                            color = MoeInkDark,
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickPrompts) { prompt ->
                        Surface(
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                onSendQuestion(prompt)
                            },
                            color = MoeLavenderChip,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MoeInkDark,
                                )
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.fromBuddy) Alignment.Start else Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        color = if (msg.fromBuddy) MoeChatBubbleGreen else MoeChatBubbleBlue,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(0.82f),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (msg.text.isEmpty() && msg.fromBuddy && isBuddyThinking) {
                                    stringResource(R.string.miticha_thinking)
                                } else {
                                    msg.text
                                },
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                ),
                                color = MoeInkDark,
                            )
                            if (msg.fromBuddy && msg.text.isNotBlank()) {
                                Surface(
                                    onClick = {
                                        audio.speakExplicitWord(msg.text, "miticha_${msg.id}")
                                    },
                                    color = Color.White.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("miticha_hear_answer_${msg.id}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = stringResource(R.string.miticha_hear_answer),
                                            tint = MoeNavy,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.miticha_hear_answer),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MoeNavy,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isVoiceRecording || voiceHint != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = if (isVoiceRecording) MoeMatchMint.copy(alpha = 0.25f) else MoeGoldSoft,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = if (isVoiceRecording) MoeNavy else MoeAmberAccent,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isVoiceRecording) {
                            stringResource(R.string.miticha_voice_listening)
                        } else {
                            voiceHint.orEmpty()
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MoeInkDark,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MoeBorderSubtle),
            color = Color.White,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.miticha_input_hint),
                            color = MoeInkMuted,
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("miticha_buddy_input"),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Surface(
                    onClick = {
                        if (isVoiceRecording) {
                            voiceRecorder.requestStop()
                        } else {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO,
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) startVoiceAsk()
                            else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    color = if (isVoiceRecording) MoeMatchCoral else MoeNavy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("miticha_voice_mic_btn"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isVoiceRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = stringResource(
                                if (isVoiceRecording) R.string.miticha_voice_stop else R.string.miticha_voice_mic,
                            ),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                        }
                        onSendQuestion(inputText)
                        inputText = ""
                    },
                    color = MoeAmberAccent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("miticha_buddy_send"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = stringResource(R.string.miticha_send),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
