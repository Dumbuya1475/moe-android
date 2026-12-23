package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.audio.SoloVoiceRecorder
import com.example.audio.SoundEffectType
import com.example.audio.VoiceEngineSource
import androidx.compose.runtime.mutableStateMapOf
import com.example.data.AiStoryStudioGenerator
import com.example.data.MoeStickersCatalog
import com.example.data.MoeStory
import com.example.data.StoryPage
import com.example.ui.components.AnimatedStoryPageHero
import com.example.ui.components.SparkleBurstOverlay
import com.example.ui.components.StickerUnlockCelebrationDialog
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeDividerBlue
import com.example.ui.theme.MoeGoldSoft
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeMatchCoral
import com.example.ui.theme.MoeMatchMint
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoePageBadgeBlue
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeProgressTrack
import com.example.ui.theme.MoeQuestionCardBlue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

enum class ReadingMode {
    READ_ALOUD,
    TAP_HELP,
    SOLO_CHECK,
}

enum class SoloCheckMode {
    WORD,
    SENTENCE,
}

private data class StoryWordToken(
    val index: Int,
    val raw: String,
    val cleanWord: String,
    val startOffset: Int,
    val endOffset: Int,
)

private val WORD_TOKEN_REGEX = Regex("[A-Za-z0-9'’\\-]+")

private fun tokenizePassageWords(text: String): List<StoryWordToken> {
    val result = mutableListOf<StoryWordToken>()
    var tokenIndex = 0
    WORD_TOKEN_REGEX.findAll(text).forEach { match ->
        val clean = match.value.filter { it.isLetter() }.lowercase()
        if (clean.isNotEmpty()) {
            result += StoryWordToken(
                index = tokenIndex++,
                raw = match.value,
                cleanWord = clean,
                startOffset = match.range.first,
                endOffset = match.range.last + 1,
            )
        }
    }
    return result
}

@Composable
fun ChildReadingScreen(
    story: MoeStory,
    currentPageOneBased: Int,
    onBack: () -> Unit,
    onOpenMenu: () -> Unit,
    onGoToPage: (Int) -> Unit,
    onFinishStory: () -> Unit,
    modifier: Modifier = Modifier,
    autoPlayOnLaunch: Boolean = false,
    soundEnabled: Boolean = true,
    practiceSpellingWords: Set<String> = emptySet(),
    knownReadingWords: Set<String> = emptySet(),
    unlockedStickerIds: Set<String> = emptySet(),
    onToggleSensoryAudio: () -> Unit = {},
    onAwardStar: () -> Unit = {},
    onStoryCompleted: (String) -> Unit = {},
    onSavePracticeWord: (String) -> Unit = {},
    onRemovePracticeWord: (String) -> Unit = {},
    onMarkWordKnown: (String) -> Unit = {},
    onMarkWordNeedsHelp: (String) -> Unit = {},
    onRecordSoloCheckResult: (Boolean) -> Unit = {},
    onOpenSpellingPractice: () -> Unit = {},
    onRateStory: (stars: Int, comment: String) -> Unit = { _, _ -> },
) {
    BackHandler {
        onBack()
    }

    val audio = LocalMoeAudio.current
    val totalPages = story.pages.size.coerceAtLeast(1)
    val pageIndex = (currentPageOneBased - 1).coerceIn(0, totalPages - 1)
    val currentPage = story.pages[pageIndex]

    val pagerState = rememberPagerState(
        initialPage = pageIndex,
        pageCount = { totalPages },
    )

    val storySizesSp = listOf(22, 25, 28)
    var fontSizeTier by rememberSaveable { mutableIntStateOf(0) }
    val currentStorySp = storySizesSp[fontSizeTier.coerceIn(0, storySizesSp.lastIndex)]

    var readingMode by rememberSaveable(story.id) { mutableStateOf(ReadingMode.READ_ALOUD) }
    var showKrio by rememberSaveable(story.id) { mutableStateOf(false) }
    val krioCache = remember(story.id) { mutableStateMapOf<Int, String>() }
    var isTranslatingKrio by remember(story.id, pageIndex) { mutableStateOf(false) }
    var visualAloudPlaying by remember(story.id, pageIndex) { mutableStateOf(false) }

    val currentKrioText = currentPage.krioText ?: krioCache[pageIndex]
    val activeCurrentText = if (showKrio && !currentKrioText.isNullOrBlank()) currentKrioText else currentPage.text

    var autoPlayedOnce by remember(story.id) { mutableStateOf(false) }
    var showFinishRateDialog by remember(story.id) { mutableStateOf(false) }
    var wasStickerNewlyUnlocked by remember(story.id) { mutableStateOf(false) }

    // Keep HorizontalPager synced when Next/Back buttons update currentPageOneBased
    LaunchedEffect(pageIndex) {
        visualAloudPlaying = false
        if (pagerState.currentPage != pageIndex) {
            pagerState.animateScrollToPage(pageIndex)
        }
    }

    // Sync user's horizontal page swipe back to ViewModel + play swish & playful prompt
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { settled ->
                val targetOneBased = settled + 1
                if (targetOneBased != currentPageOneBased) {
                    visualAloudPlaying = false
                    audio.stopVoice()
                    audio.playPageTurn(story.title, targetOneBased, totalPages)
                    onGoToPage(targetOneBased)
                }
            }
    }

    LaunchedEffect(audio.ttsReady, autoPlayOnLaunch, story.id) {
        if (audio.ttsReady && autoPlayOnLaunch && !autoPlayedOnce) {
            autoPlayedOnce = true
            readingMode = ReadingMode.READ_ALOUD
            audio.speakPassage(currentPage.text, "${story.id}_auto_$currentPageOneBased")
        }
    }

    DisposableEffect(audio) {
        onDispose {
            audio.stopVoice()
        }
    }

    val isSpeakingOrVisualAloud = audio.isSpeakingPassage || visualAloudPlaying

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.White,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button) {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                audio.stopVoice()
                                visualAloudPlaying = false
                                onBack()
                            }
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                            .testTag("reading_top_back_button"),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = stringResource(R.string.action_back),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MoeInkDark,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                onToggleSensoryAudio()
                                if (!soundEnabled) {
                                    audio.soundEffectsEnabled = true
                                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                }
                            },
                            modifier = Modifier.testTag("reading_sound_toggle_button"),
                        ) {
                            Icon(
                                imageVector = if (soundEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = stringResource(
                                    if (soundEnabled) R.string.cd_sound_on else R.string.cd_sound_off,
                                ),
                                tint = if (soundEnabled) MoeNavy else MoeInkMuted,
                            )
                        }
                        IconButton(
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                onOpenMenu()
                            },
                            modifier = Modifier.testTag("reading_menu_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = stringResource(R.string.cd_menu),
                                tint = MoeInkDark,
                            )
                        }
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = MoeDividerBlue)
            }
        },
        bottomBar = {
            Surface(
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (currentPageOneBased > 1) {
                            Button(
                                onClick = {
                                    visualAloudPlaying = false
                                    audio.stopVoice()
                                    val prev = currentPageOneBased - 1
                                    audio.playPageTurn(story.title, prev, totalPages)
                                    onGoToPage(prev)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("reading_prev_page_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.page_button_format, currentPageOneBased - 1),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(88.dp))
                        }

                        IconButton(
                            onClick = {
                                if (readingMode != ReadingMode.READ_ALOUD) {
                                    readingMode = ReadingMode.READ_ALOUD
                                }
                                if (isSpeakingOrVisualAloud) {
                                    audio.stopVoice()
                                    visualAloudPlaying = false
                                    audio.playEffect(SoundEffectType.TAP_POP)
                                } else {
                                    audio.playEffect(SoundEffectType.TAP_POP)
                                    if (audio.ttsReady) {
                                        val langTag = if (showKrio && !currentKrioText.isNullOrBlank()) "krio" else "en"
                                        audio.speakPassage(
                                            activeCurrentText,
                                            "${story.id}_${currentPageOneBased}_$langTag",
                                        )
                                    } else {
                                        visualAloudPlaying = true
                                    }
                                }
                            },
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(MoeNavy)
                                .testTag("reading_audio_circle_button"),
                        ) {
                            if (audio.isSynthesizingVoice) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(24.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = if (isSpeakingOrVisualAloud) {
                                        Icons.Rounded.Pause
                                    } else {
                                        Icons.AutoMirrored.Rounded.VolumeUp
                                    },
                                    contentDescription = stringResource(
                                        if (isSpeakingOrVisualAloud) {
                                            R.string.cd_stop_reading_aloud
                                        } else {
                                            R.string.cd_read_page_aloud
                                        },
                                    ),
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }

                        Button(
                            onClick = {
                                visualAloudPlaying = false
                                audio.stopVoice()
                                if (currentPageOneBased < totalPages) {
                                    val next = currentPageOneBased + 1
                                    audio.playPageTurn(story.title, next, totalPages)
                                    onGoToPage(next)
                                } else {
                                    val sticker = MoeStickersCatalog.stickerForStory(story.id)
                                    wasStickerNewlyUnlocked = sticker.id !in unlockedStickerIds
                                    onStoryCompleted(story.id)
                                    audio.playCelebration("Hooray! You finished ${story.title}! You unlocked a sticker!")
                                    showFinishRateDialog = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reading_next_page_button"),
                        ) {
                            Text(
                                text = if (currentPageOneBased < totalPages) {
                                    stringResource(R.string.page_button_format, currentPageOneBased + 1)
                                } else {
                                    stringResource(R.string.btn_finish_book)
                                },
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = story.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MoeInkDark,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = MoePageBadgeBlue,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = stringResource(
                                R.string.page_badge_format,
                                currentPageOneBased,
                                totalPages,
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = MoeNavy,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                                .testTag("reading_page_badge"),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { currentPageOneBased.toFloat() / totalPages.toFloat() },
                    color = MoeProgressGreen,
                    trackColor = MoeProgressTrack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                )

                Spacer(modifier = Modifier.height(10.dp))

                ReadingModeSelectorRow(
                    selectedMode = readingMode,
                    onSelectMode = { nextMode ->
                        audio.playEffect(SoundEffectType.TAP_POP)
                        if (nextMode != ReadingMode.READ_ALOUD) {
                            audio.stopVoice()
                            visualAloudPlaying = false
                        }
                        readingMode = nextMode
                    },
                )

                Spacer(modifier = Modifier.height(8.dp))

                val scopeForKrio = rememberCoroutineScope()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = if (!showKrio) MoeNavy else MoeLavenderChip,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable(role = Role.RadioButton) {
                                audio.stopVoice()
                                visualAloudPlaying = false
                                showKrio = false
                            }
                            .testTag("reading_lang_en"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.reading_lang_english),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (!showKrio) Color.White else MoeInkDark,
                            )
                        }
                    }
                    Surface(
                        color = if (showKrio) MoeNavy else MoeLavenderChip,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable(role = Role.RadioButton) {
                                audio.stopVoice()
                                visualAloudPlaying = false
                                showKrio = true
                                if (currentPage.krioText.isNullOrBlank() && krioCache[pageIndex].isNullOrBlank() && !isTranslatingKrio) {
                                    isTranslatingKrio = true
                                    scopeForKrio.launch {
                                        val res = AiStoryStudioGenerator.translatePageToKrio(currentPage.text)
                                        isTranslatingKrio = false
                                        res.onSuccess { translated -> krioCache[pageIndex] = translated }
                                    }
                                }
                            }
                            .testTag("reading_lang_krio"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            if (isTranslatingKrio) {
                                CircularProgressIndicator(
                                    color = if (showKrio) Color.White else MoeNavy,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = stringResource(R.string.reading_lang_krio),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (showKrio) Color.White else MoeInkDark,
                            )
                        }
                    }
                    if (showKrio && currentKrioText.isNullOrBlank() && !isTranslatingKrio) {
                        Text(
                            text = stringResource(R.string.reading_krio_unavailable_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = MoeInkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Horizontal swiping across story pages + independent vertical scrolling within each page
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("reading_horizontal_pager"),
            ) { index ->
                val page = story.pages[index]
                val pageSpeaking = isSpeakingOrVisualAloud && index == pageIndex
                val resolvedDisplayText = if (showKrio) {
                    (page.krioText ?: krioCache[index])?.takeIf { it.isNotBlank() } ?: page.text
                } else {
                    page.text
                }
                ReadingStoryPageBody(
                    story = story,
                    page = page,
                    displayText = resolvedDisplayText,
                    pageIndex = index,
                    readingMode = readingMode,
                    currentStorySp = currentStorySp,
                    canDecreaseFont = fontSizeTier > 0,
                    canIncreaseFont = fontSizeTier < storySizesSp.lastIndex,
                    isSpeaking = pageSpeaking,
                    ttsReady = audio.ttsReady,
                    spokenRangeStart = if (index == pageIndex) audio.spokenRangeStart else -1,
                    spokenRangeEnd = if (index == pageIndex) audio.spokenRangeEnd else -1,
                    visualAloudPlaying = visualAloudPlaying && index == pageIndex,
                    onVisualAloudComplete = { visualAloudPlaying = false },
                    practiceSpellingWords = practiceSpellingWords,
                    knownReadingWords = knownReadingWords,
                    onDecreaseFont = {
                        if (fontSizeTier > 0) {
                            audio.playEffect(SoundEffectType.TAP_POP)
                            fontSizeTier--
                        }
                    },
                    onIncreaseFont = {
                        if (fontSizeTier < storySizesSp.lastIndex) {
                            audio.playEffect(SoundEffectType.TAP_POP)
                            fontSizeTier++
                        }
                    },
                    onSpeakVocab = { word, definition ->
                        audio.playEffect(SoundEffectType.TAP_POP)
                        audio.speakExplicitWord("$word. $definition", "vocab_$word")
                    },
                    onSavePracticeWord = onSavePracticeWord,
                    onRemovePracticeWord = onRemovePracticeWord,
                    onMarkWordKnown = onMarkWordKnown,
                    onMarkWordNeedsHelp = onMarkWordNeedsHelp,
                    onRecordSoloCheckResult = onRecordSoloCheckResult,
                    onOpenSpellingPractice = {
                        audio.stopVoice()
                        visualAloudPlaying = false
                        onOpenSpellingPractice()
                    },
                    onAwardStar = onAwardStar,
                )
            }
        }
    }

    if (showFinishRateDialog) {
        val storySticker = remember(story.id) { MoeStickersCatalog.stickerForStory(story.id) }
        StickerUnlockCelebrationDialog(
            sticker = storySticker,
            isNewlyUnlocked = wasStickerNewlyUnlocked,
            headlineTitle = stringResource(R.string.finish_rate_title),
            subtitleText = stringResource(R.string.sticker_unlock_story_sub, story.title),
            confirmLabel = stringResource(R.string.finish_rate_save),
            dismissLabel = stringResource(R.string.finish_rate_skip),
            showRatingStars = true,
            onConfirm = { stars ->
                audio.playCelebration("Awesome! Plus one star for rating!")
                onRateStory(stars, "Loved reading ${story.title}!")
                showFinishRateDialog = false
                onFinishStory()
            },
            onDismiss = {
                audio.playEffect(SoundEffectType.TAP_POP)
                showFinishRateDialog = false
                onFinishStory()
            },
        )
    }
}

@Composable
private fun ReadingModeSelectorRow(
    selectedMode: ReadingMode,
    onSelectMode: (ReadingMode) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ReadingModePill(
            label = stringResource(R.string.reading_mode_tts),
            icon = Icons.AutoMirrored.Rounded.VolumeUp,
            selected = selectedMode == ReadingMode.READ_ALOUD,
            activeColor = MoeNavy,
            onClick = { onSelectMode(ReadingMode.READ_ALOUD) },
            testTag = "reading_mode_tts",
            modifier = Modifier.weight(1f),
        )
        ReadingModePill(
            label = stringResource(R.string.reading_mode_tap_help),
            icon = Icons.Rounded.TouchApp,
            selected = selectedMode == ReadingMode.TAP_HELP,
            activeColor = MoeAmberAccent,
            onClick = { onSelectMode(ReadingMode.TAP_HELP) },
            testTag = "reading_mode_tap_help",
            modifier = Modifier.weight(1f),
        )
        ReadingModePill(
            label = stringResource(R.string.reading_mode_solo_check),
            icon = Icons.Rounded.Visibility,
            selected = selectedMode == ReadingMode.SOLO_CHECK,
            activeColor = MoeProgressGreen,
            onClick = { onSelectMode(ReadingMode.SOLO_CHECK) },
            testTag = "reading_mode_solo_check",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ReadingModePill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = if (selected) activeColor else MoeLavenderChip,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else MoeInkDark,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                ),
                color = if (selected) Color.White else MoeInkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReadingStoryPageBody(
    story: MoeStory,
    page: StoryPage,
    displayText: String,
    pageIndex: Int,
    readingMode: ReadingMode,
    currentStorySp: Int,
    canDecreaseFont: Boolean,
    canIncreaseFont: Boolean,
    isSpeaking: Boolean,
    ttsReady: Boolean,
    spokenRangeStart: Int,
    spokenRangeEnd: Int,
    visualAloudPlaying: Boolean,
    onVisualAloudComplete: () -> Unit,
    practiceSpellingWords: Set<String>,
    knownReadingWords: Set<String>,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onSpeakVocab: (String, String) -> Unit,
    onSavePracticeWord: (String) -> Unit,
    onRemovePracticeWord: (String) -> Unit,
    onMarkWordKnown: (String) -> Unit,
    onMarkWordNeedsHelp: (String) -> Unit,
    onRecordSoloCheckResult: (Boolean) -> Unit = {},
    onOpenSpellingPractice: () -> Unit,
    onAwardStar: () -> Unit,
) {
    val audio = LocalMoeAudio.current
    val tokens = remember(displayText) { tokenizePassageWords(displayText) }

    var showVocabHelper by remember(story.id, pageIndex) { mutableStateOf(false) }
    var selectedAnswer by remember(story.id, pageIndex) { mutableStateOf<String?>(null) }
    var awardedThisPage by remember(story.id, pageIndex) { mutableStateOf(false) }
    var answerBurstKey by remember(story.id, pageIndex) { mutableIntStateOf(0) }

    // Mode 1: TTS real-time highlight + fallback timer only while speaking without range callbacks
    var fallbackAloudWordIndex by remember(story.id, pageIndex) { mutableIntStateOf(-1) }
    LaunchedEffect(isSpeaking, audio.isSynthesizingVoice, spokenRangeStart, displayText, readingMode) {
        if (
            readingMode == ReadingMode.READ_ALOUD &&
            isSpeaking &&
            !audio.isSynthesizingVoice &&
            spokenRangeStart < 0 &&
            tokens.isNotEmpty()
        ) {
            for (i in tokens.indices) {
                if (!isSpeaking || spokenRangeStart >= 0) break
                fallbackAloudWordIndex = i
                val wLen = tokens[i].cleanWord.length
                delay((270L + wLen * 44L).coerceIn(310L, 780L))
            }
            if (visualAloudPlaying) {
                fallbackAloudWordIndex = -1
                onVisualAloudComplete()
            }
        } else if (!isSpeaking) {
            fallbackAloudWordIndex = -1
        }
    }

    val activeAloudWordIndex = remember(
        readingMode,
        isSpeaking,
        spokenRangeStart,
        spokenRangeEnd,
        fallbackAloudWordIndex,
        tokens,
    ) {
        if (readingMode != ReadingMode.READ_ALOUD || !isSpeaking) {
            -1
        } else if (spokenRangeStart >= 0) {
            tokens.firstOrNull { token ->
                spokenRangeStart in token.startOffset until token.endOffset ||
                    (spokenRangeEnd > token.startOffset && spokenRangeStart < token.endOffset)
            }?.index ?: fallbackAloudWordIndex
        } else {
            fallbackAloudWordIndex
        }
    }

    // Mode 2 & 3 per-page feedback & word tracking
    var wordFeedbackMessage by remember(story.id, pageIndex, readingMode) { mutableStateOf<String?>(null) }
    var wordFeedbackIsWarning by remember(story.id, pageIndex, readingMode) { mutableStateOf(false) }
    var tapHelpedIndices by remember(story.id, pageIndex) { mutableStateOf<Set<Int>>(emptySet()) }

    // Mode 3: Pronunciation-Gated Solo Check (words only turn green AFTER child pronounces them!)
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val voiceRecorder = remember { SoloVoiceRecorder() }
    var soloCheckMode by rememberSaveable(story.id, pageIndex) { mutableStateOf(SoloCheckMode.WORD) }
    var soloCursorIndex by remember(story.id, pageIndex) { mutableIntStateOf(0) }
    var soloKnownIndices by remember(story.id, pageIndex) { mutableStateOf<Set<Int>>(emptySet()) }
    var soloHelpTappedIndices by remember(story.id, pageIndex) { mutableStateOf<Set<Int>>(emptySet()) }
    var isSoloListening by remember(story.id, pageIndex) { mutableStateOf(false) }
    var isSoloChecking by remember(story.id, pageIndex) { mutableStateOf(false) }
    var soloMicLevel by remember(story.id, pageIndex) { mutableFloatStateOf(0f) }

    val permNeededMsg = stringResource(R.string.reading_solo_perm_needed)
    val errorPrefixFormat = stringResource(R.string.reading_solo_error_prefix)

    fun startSoloListening() {
        if (tokens.isEmpty() || isSoloChecking) return
        if (isSoloListening) {
            voiceRecorder.requestStop()
            return
        }
        val currentMode = soloCheckMode
        val targetIdx = soloCursorIndex.coerceIn(0, tokens.lastIndex)
        val targetToken = tokens[targetIdx]
        audio.stopVoice()
        isSoloListening = true
        wordFeedbackMessage = null
        wordFeedbackIsWarning = false

        coroutineScope.launch {
            try {
                val wavResult = if (currentMode == SoloCheckMode.SENTENCE) {
                    voiceRecorder.recordAudioWav(
                        maxRecordMs = 15_000L,
                        silenceAfterSpeechMs = 1_650L,
                        onLevelChanged = { level -> soloMicLevel = level },
                    )
                } else {
                    voiceRecorder.recordSingleWordWav { level ->
                        soloMicLevel = level
                    }
                }
                isSoloListening = false
                soloMicLevel = 0f

                wavResult.onSuccess { wavBytes ->
                    if (wavBytes.isEmpty()) {
                        wordFeedbackIsWarning = true
                        wordFeedbackMessage = if (currentMode == SoloCheckMode.SENTENCE) {
                            "Didn't catch that — tap Read Sentence and read the page aloud!"
                        } else {
                            "Didn't catch that — tap Say Word and read \"${targetToken.raw}\" aloud!"
                        }
                        return@onSuccess
                    }
                    isSoloChecking = true
                    if (currentMode == SoloCheckMode.SENTENCE) {
                        val evalResult = audio.listeningEngine.evaluateSpokenSentence(
                            targetSentence = displayText,
                            targetWords = tokens.map { it.cleanWord },
                            wavBytes = wavBytes,
                        )
                        isSoloChecking = false
                        evalResult.onSuccess { evaluation ->
                            val newKnown = evaluation.matchedIndices.filter { it !in soloHelpTappedIndices }.toSet()
                            soloKnownIndices = soloKnownIndices + newKnown
                            newKnown.forEach { idx ->
                                tokens.getOrNull(idx)?.cleanWord?.let(onMarkWordKnown)
                            }
                            val missedIdx = tokens.indices.filter { it !in evaluation.matchedIndices && it !in soloKnownIndices }.toSet()
                            soloHelpTappedIndices = missedIdx
                            val firstMissed = missedIdx.minOrNull()
                            if (firstMissed != null) {
                                soloCursorIndex = firstMissed
                            }
                            if (newKnown.isNotEmpty()) {
                                audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                            } else {
                                audio.playEffect(SoundEffectType.GENTLE_BOOP)
                            }
                            val sentenceRatio = if (tokens.isNotEmpty()) {
                                evaluation.matchedIndices.size.toFloat() / tokens.size.toFloat()
                            } else {
                                0f
                            }
                            onRecordSoloCheckResult(sentenceRatio >= 0.6f)
                            wordFeedbackIsWarning = evaluation.matchedIndices.size < tokens.size
                            wordFeedbackMessage = evaluation.feedback
                        }.onFailure { err ->
                            audio.playEffect(SoundEffectType.GENTLE_BOOP)
                            wordFeedbackIsWarning = true
                            wordFeedbackMessage = String.format(
                                errorPrefixFormat,
                                err.localizedMessage ?: "Check your internet connection and try again.",
                            )
                        }
                    } else {
                        val evalResult = audio.listeningEngine.evaluateSpokenWord(
                            targetWord = targetToken.cleanWord,
                            wavBytes = wavBytes,
                        )
                        isSoloChecking = false
                        evalResult.onSuccess { evaluation ->
                            onRecordSoloCheckResult(evaluation.pronounced)
                            if (evaluation.pronounced) {
                                audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                if (targetIdx !in soloHelpTappedIndices) {
                                    soloKnownIndices = soloKnownIndices + targetIdx
                                    onMarkWordKnown(targetToken.cleanWord)
                                }
                                wordFeedbackIsWarning = false
                                wordFeedbackMessage = evaluation.feedback
                                if (targetIdx < tokens.lastIndex) {
                                    soloCursorIndex = targetIdx + 1
                                }
                            } else {
                                audio.playEffect(SoundEffectType.GENTLE_BOOP)
                                wordFeedbackIsWarning = true
                                val heardNote = if (evaluation.heardText.isNotBlank()) {
                                    " (heard \"${evaluation.heardText}\")"
                                } else {
                                    ""
                                }
                                wordFeedbackMessage = "${evaluation.feedback}$heardNote"
                            }
                        }.onFailure { err ->
                            audio.playEffect(SoundEffectType.GENTLE_BOOP)
                            wordFeedbackIsWarning = true
                            wordFeedbackMessage = String.format(
                                errorPrefixFormat,
                                err.localizedMessage ?: "Check your internet connection and try again.",
                            )
                        }
                    }
                }.onFailure { err ->
                    isSoloListening = false
                    soloMicLevel = 0f
                    wordFeedbackIsWarning = true
                    wordFeedbackMessage = String.format(
                        errorPrefixFormat,
                        err.localizedMessage ?: "Microphone unavailable.",
                    )
                }
            } catch (e: CancellationException) {
                isSoloListening = false
                isSoloChecking = false
                soloMicLevel = 0f
                throw e
            }
        }
    }

    val recordAudioPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            startSoloListening()
        } else {
            wordFeedbackIsWarning = true
            wordFeedbackMessage = permNeededMsg
        }
    }

    DisposableEffect(readingMode, pageIndex) {
        onDispose {
            voiceRecorder.requestStop()
        }
    }

    fun skipSoloWordWithoutMarkingKnown() {
        if (tokens.isEmpty()) return
        val currentIdx = soloCursorIndex.coerceIn(0, tokens.lastIndex)
        if (currentIdx < tokens.lastIndex) {
            soloCursorIndex = currentIdx + 1
        }
        wordFeedbackMessage = null
    }

    var textLayoutResult by remember(displayText) { mutableStateOf<TextLayoutResult?>(null) }

    val savedFeedbackFormat = stringResource(R.string.reading_word_feedback_saved)
    val notKnownFeedbackFormat = stringResource(R.string.reading_word_feedback_not_known)

    fun handlePassageWordTap(token: StoryWordToken) {
        when (readingMode) {
            ReadingMode.READ_ALOUD -> {
                if (token.cleanWord.equals(page.highlightWord, ignoreCase = true)) {
                    showVocabHelper = !showVocabHelper
                    audio.playEffect(SoundEffectType.TAP_POP)
                } else {
                    audio.playEffect(SoundEffectType.TAP_POP)
                    audio.speakExplicitWord(token.cleanWord, "read_tap_${token.cleanWord}")
                }
            }
            ReadingMode.TAP_HELP -> {
                audio.playEffect(SoundEffectType.TAP_POP)
                audio.speakExplicitWord(token.cleanWord, "help_${token.cleanWord}")
                tapHelpedIndices = tapHelpedIndices + token.index
                onSavePracticeWord(token.cleanWord)
                wordFeedbackIsWarning = false
                wordFeedbackMessage = String.format(savedFeedbackFormat, token.raw)
            }
            ReadingMode.SOLO_CHECK -> {
                // Child is NOT allowed to tap words in Solo Check — tapping forfeits Known status!
                audio.playEffect(SoundEffectType.GENTLE_BOOP)
                audio.speakExplicitWord(token.cleanWord, "solo_help_${token.cleanWord}")
                soloHelpTappedIndices = soloHelpTappedIndices + token.index
                soloKnownIndices = soloKnownIndices - token.index
                onMarkWordNeedsHelp(token.cleanWord)
                wordFeedbackIsWarning = true
                wordFeedbackMessage = String.format(notKnownFeedbackFormat, token.raw)
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
        ) {
            AnimatedStoryPageHero(
                coverResId = story.coverResId ?: R.drawable.img_ola_ball_1797478454164,
                coverFilePath = story.coverFilePath,
                page = page,
                storyTitle = story.title,
                isSpeaking = isSpeaking,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Mode guidance strip
            Surface(
                color = when (readingMode) {
                    ReadingMode.READ_ALOUD -> MoePageBadgeBlue.copy(alpha = 0.65f)
                    ReadingMode.TAP_HELP -> MoeGoldSoft
                    ReadingMode.SOLO_CHECK -> MoeMatchMint.copy(alpha = 0.22f)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reading_mode_banner"),
            ) {
                Text(
                    text = stringResource(
                        when (readingMode) {
                            ReadingMode.READ_ALOUD -> R.string.reading_mode_tts_hint
                            ReadingMode.TAP_HELP -> R.string.reading_mode_tap_help_hint
                            ReadingMode.SOLO_CHECK -> R.string.reading_mode_solo_hint
                        },
                    ),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = MoeInkDark,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }

            if (readingMode == ReadingMode.READ_ALOUD && (isSpeaking || audio.isSynthesizingVoice || audio.lastVoiceError != null)) {
                Spacer(modifier = Modifier.height(6.dp))
                val sourceLabel = when (audio.activeVoiceSource) {
                    VoiceEngineSource.NATURAL_AI -> stringResource(R.string.reading_solo_voice_badge_ai)
                    VoiceEngineSource.NATURAL_CACHED -> stringResource(R.string.reading_solo_voice_badge_cached)
                    VoiceEngineSource.DEVICE_FALLBACK -> stringResource(R.string.reading_solo_voice_badge_fallback)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reading_voice_source_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = if (audio.activeVoiceSource == VoiceEngineSource.DEVICE_FALLBACK) {
                            MoeGoldSoft
                        } else {
                            MoeMatchMint.copy(alpha = 0.25f)
                        },
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = if (audio.isSynthesizingVoice) "Preparing voice…" else sourceLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MoeNavy,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            if (readingMode == ReadingMode.SOLO_CHECK) {
                Spacer(modifier = Modifier.height(8.dp))
                val currentTargetWord = tokens.getOrNull(soloCursorIndex.coerceIn(0, (tokens.size - 1).coerceAtLeast(0)))?.raw
                SoloCheckControlsBar(
                    soloCheckMode = soloCheckMode,
                    onSelectSoloCheckMode = { mode ->
                        voiceRecorder.requestStop()
                        isSoloListening = false
                        soloMicLevel = 0f
                        soloCheckMode = mode
                        wordFeedbackMessage = null
                    },
                    targetWord = if (soloCheckMode == SoloCheckMode.WORD) currentTargetWord else null,
                    soloKnownCount = soloKnownIndices.size,
                    totalWordsCount = tokens.size,
                    soloHelpCount = soloHelpTappedIndices.size,
                    isListening = isSoloListening,
                    isChecking = isSoloChecking,
                    micLevel = soloMicLevel,
                    onMicClick = {
                        if (isSoloListening) {
                            voiceRecorder.requestStop()
                        } else {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO,
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                startSoloListening()
                            } else {
                                recordAudioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    onSkipWord = { skipSoloWordWithoutMarkingKnown() },
                    onRestart = {
                        voiceRecorder.requestStop()
                        isSoloListening = false
                        isSoloChecking = false
                        soloMicLevel = 0f
                        soloCursorIndex = 0
                        soloKnownIndices = emptySet()
                        soloHelpTappedIndices = emptySet()
                        wordFeedbackMessage = null
                    },
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Swipe,
                        contentDescription = null,
                        tint = MoeInkMuted,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.reading_swipe_hint),
                        style = MaterialTheme.typography.labelMedium,
                        color = MoeInkMuted,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val decreaseDesc = stringResource(R.string.reading_text_size_smaller)
                    val increaseDesc = stringResource(R.string.reading_text_size_larger)
                    Surface(
                        onClick = onDecreaseFont,
                        enabled = canDecreaseFont,
                        color = MoeLavenderChip,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics { contentDescription = decreaseDesc }
                            .testTag("reading_font_decrease_button"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = "A-",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (canDecreaseFont) MoeInkDark else MoeInkMuted,
                            )
                        }
                    }
                    Surface(
                        onClick = onIncreaseFont,
                        enabled = canIncreaseFont,
                        color = MoeLavenderChip,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics { contentDescription = increaseDesc }
                            .testTag("reading_font_increase_button"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = "A+",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (canIncreaseFont) MoeInkDark else MoeInkMuted,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val annotatedPassage = remember(
                displayText,
                page.highlightWord,
                readingMode,
                activeAloudWordIndex,
                tapHelpedIndices,
                practiceSpellingWords,
                soloCursorIndex,
                soloKnownIndices,
                soloHelpTappedIndices,
                knownReadingWords,
                tokens,
            ) {
                buildAnnotatedString {
                    var cursor = 0
                    tokens.forEach { token ->
                        if (token.startOffset > cursor) {
                            append(displayText.substring(cursor, token.startOffset))
                        }

                        val isVocabHighlight = token.cleanWord.equals(page.highlightWord, ignoreCase = true)
                        val spanStyle = when (readingMode) {
                            ReadingMode.READ_ALOUD -> when {
                                token.index == activeAloudWordIndex -> SpanStyle(
                                    background = MoeAmberAccent.copy(alpha = 0.36f),
                                    color = MoeNavy,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                isVocabHighlight -> SpanStyle(
                                    color = MoeAmberAccent,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline,
                                )
                                else -> null
                            }
                            ReadingMode.TAP_HELP -> when {
                                token.index in tapHelpedIndices || token.cleanWord in practiceSpellingWords -> SpanStyle(
                                    background = MoeGoldSoft,
                                    color = MoeNavy,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline,
                                )
                                isVocabHighlight -> SpanStyle(
                                    color = MoeAmberAccent,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline,
                                )
                                else -> null
                            }
                            ReadingMode.SOLO_CHECK -> when {
                                token.index in soloHelpTappedIndices -> SpanStyle(
                                    background = MoeMatchCoral.copy(alpha = 0.28f),
                                    color = MoeMatchCoral,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline,
                                )
                                token.index in soloKnownIndices -> SpanStyle(
                                    background = MoeMatchMint.copy(alpha = 0.42f),
                                    color = MoeProgressGreen,
                                    fontWeight = FontWeight.Bold,
                                )
                                // Current target word is ONLY underlined subtly until child pronounces it!
                                token.index == soloCursorIndex -> SpanStyle(
                                    color = MoeNavy,
                                    fontWeight = FontWeight.ExtraBold,
                                    textDecoration = TextDecoration.Underline,
                                )
                                isVocabHighlight -> SpanStyle(
                                    color = MoeAmberAccent,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline,
                                )
                                else -> null
                            }
                        }

                        if (spanStyle != null) {
                            withStyle(spanStyle) {
                                append(token.raw)
                            }
                        } else {
                            append(token.raw)
                        }
                        cursor = token.endOffset
                    }
                    if (cursor < displayText.length) {
                        append(displayText.substring(cursor))
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .pointerInput(tokens, readingMode, pageIndex) {
                        detectTapGestures { tapOffset ->
                            val layout = textLayoutResult ?: return@detectTapGestures
                            val charOffset = layout.getOffsetForPosition(tapOffset)
                            val directToken = tokens.firstOrNull { charOffset in it.startOffset..it.endOffset }
                            val tappedToken = directToken ?: tokens.minByOrNull { token ->
                                when {
                                    charOffset < token.startOffset -> token.startOffset - charOffset
                                    charOffset > token.endOffset -> charOffset - token.endOffset
                                    else -> 0
                                }
                            }?.takeIf { nearest ->
                                val dist = when {
                                    charOffset < nearest.startOffset -> nearest.startOffset - charOffset
                                    charOffset > nearest.endOffset -> charOffset - nearest.endOffset
                                    else -> 0
                                }
                                dist <= 2
                            }
                            if (tappedToken != null) {
                                handlePassageWordTap(tappedToken)
                            }
                        }
                    }
                    .padding(vertical = 6.dp)
                    .testTag("reading_passage_text"),
            ) {
                Text(
                    text = annotatedPassage,
                    onTextLayout = { textLayoutResult = it },
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = currentStorySp.sp,
                        lineHeight = (currentStorySp * 1.48f).sp,
                    ),
                    color = MoeInkDark,
                )
            }

            AnimatedVisibility(visible = wordFeedbackMessage != null) {
                val msg = wordFeedbackMessage ?: ""
                Surface(
                    color = if (wordFeedbackIsWarning) MoeMatchCoral.copy(alpha = 0.16f) else MoeMatchMint.copy(alpha = 0.25f),
                    border = BorderStroke(
                        1.dp,
                        if (wordFeedbackIsWarning) MoeMatchCoral else MoeProgressGreen,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .testTag("reading_word_feedback_banner"),
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        color = MoeInkDark,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Dedicated Word Helper button (accessible across all 3 reading modes)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = {
                        showVocabHelper = !showVocabHelper
                        audio.playEffect(SoundEffectType.TAP_POP)
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("reading_vocab_toggle_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = MoeNavy,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.reading_word_helper_btn, page.highlightWord),
                        style = MaterialTheme.typography.labelLarge,
                        color = MoeNavy,
                    )
                }
            }

            AnimatedVisibility(visible = showVocabHelper) {
                Surface(
                    color = MoeGoldSoft,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .testTag("reading_vocab_helper_card"),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = MoeNavy,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${stringResource(R.string.vocab_meaning_label)}: ${page.highlightWord}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MoeNavy,
                                )
                            }
                            Surface(
                                onClick = { onSpeakVocab(page.highlightWord, page.highlightDefinition) },
                                enabled = ttsReady,
                                color = MoeNavy,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.btn_hear_word),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = page.highlightDefinition,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 17.sp,
                                lineHeight = 24.sp,
                            ),
                            color = MoeInkDark,
                        )
                    }
                }
            }

            // Saved for Spelling Practice shelf (populated in Tap Help or Solo Check help taps)
            AnimatedVisibility(visible = practiceSpellingWords.isNotEmpty()) {
                Surface(
                    color = MoeLavenderChip,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .testTag("reading_saved_spelling_card"),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Rounded.Spellcheck,
                                    contentDescription = null,
                                    tint = MoeNavy,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.reading_saved_spelling_title, practiceSpellingWords.size),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MoeNavy,
                                )
                            }
                            Button(
                                onClick = {
                                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                    onOpenSpellingPractice()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("reading_practice_spelling_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.reading_practice_spelling_cta),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            practiceSpellingWords.sorted().forEach { word ->
                                Surface(
                                    color = Color.White,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, MoeAmberAccent.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("saved_spelling_chip_$word"),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(start = 12.dp, end = 4.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .clickable {
                                                    audio.playEffect(SoundEffectType.TAP_POP)
                                                    audio.speakExplicitWord(word, "chip_$word")
                                                }
                                                .padding(vertical = 10.dp, horizontal = 4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.BookmarkAdded,
                                                contentDescription = null,
                                                tint = MoeAmberAccent,
                                                modifier = Modifier.size(15.dp),
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = word.replaceFirstChar { it.uppercase() },
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MoeInkDark,
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                audio.playEffect(SoundEffectType.TAP_POP)
                                                onRemovePracticeWord(word)
                                            },
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(R.string.cd_remove_item),
                                                tint = MoeInkMuted,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = MoeQuestionCardBlue,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reading_question_card"),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.question_heading),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MoeInkDark,
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val displayWord = selectedAnswer ?: page.answerWord
                        val questionAnnotated = buildAnnotatedString {
                            append(page.questionPromptPrefix)
                            if (page.questionPromptPrefix.endsWith(" ")) {
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.SemiBold,
                                        textDecoration = TextDecoration.Underline,
                                        color = if (selectedAnswer == page.answerWord) MoeProgressGreen else MoeInkMuted,
                                    ),
                                ) {
                                    append(selectedAnswer ?: "_______")
                                }
                            } else if (selectedAnswer != null) {
                                append("\nAnswer: $displayWord")
                            }
                        }

                        Text(
                            text = questionAnnotated,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 17.sp,
                                lineHeight = 25.sp,
                            ),
                            color = MoeInkDark,
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            page.choices.forEach { choice ->
                                val isPicked = selectedAnswer == choice
                                val isRight = choice == page.answerWord
                                val pillScale by animateFloatAsState(
                                    targetValue = if (isPicked) 1.05f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "choice_bounce_$choice",
                                )
                                Surface(
                                    onClick = {
                                        selectedAnswer = choice
                                        if (isRight) {
                                            answerBurstKey++
                                            if (!awardedThisPage) {
                                                awardedThisPage = true
                                                onAwardStar()
                                            }
                                            audio.playAnswerPraise("Awesome! You found ${page.answerWord}! Plus one star!")
                                        } else {
                                            audio.playGentleRetry("Ooh, almost! Tap Word Helper or try another word!")
                                        }
                                    },
                                    color = when {
                                        isPicked && isRight -> MoeProgressGreen
                                        isPicked -> MoeAmberAccent
                                        else -> Color.White
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .graphicsLayer {
                                            scaleX = pillScale
                                            scaleY = pillScale
                                        }
                                        .testTag("question_choice_$choice"),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                    ) {
                                        Text(
                                            text = choice,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = if (isPicked) Color.White else MoeInkDark,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                        )
                                    }
                                }
                            }
                        }

                        if (selectedAnswer != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            val correct = selectedAnswer == page.answerWord
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (correct) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = MoeAmberAccent,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = stringResource(
                                        if (correct) R.string.question_correct_feedback else R.string.question_try_again,
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (correct) MoeProgressGreen else MoeInkDark,
                                )
                            }
                        }
                    }

                    SparkleBurstOverlay(
                        triggerKey = answerBurstKey,
                        modifier = Modifier.matchParentSize(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SoloCheckControlsBar(
    soloCheckMode: SoloCheckMode,
    onSelectSoloCheckMode: (SoloCheckMode) -> Unit,
    targetWord: String?,
    soloKnownCount: Int,
    totalWordsCount: Int,
    soloHelpCount: Int,
    isListening: Boolean,
    isChecking: Boolean,
    micLevel: Float,
    onMicClick: () -> Unit,
    onSkipWord: () -> Unit,
    onRestart: () -> Unit,
) {
    val micScale by animateFloatAsState(
        targetValue = if (isListening) (1f + micLevel * 0.14f) else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "solo_mic_scale",
    )

    Surface(
        color = MoePageBadgeBlue.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("solo_controls_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Mode pill toggle: Word Check vs Full Sentence Read
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    onClick = { onSelectSoloCheckMode(SoloCheckMode.WORD) },
                    color = if (soloCheckMode == SoloCheckMode.WORD) MoeNavy else Color.White,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("solo_mode_word_tab"),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(
                            text = stringResource(R.string.reading_solo_mode_word),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (soloCheckMode == SoloCheckMode.WORD) Color.White else MoeInkDark,
                        )
                    }
                }
                Surface(
                    onClick = { onSelectSoloCheckMode(SoloCheckMode.SENTENCE) },
                    color = if (soloCheckMode == SoloCheckMode.SENTENCE) MoeNavy else Color.White,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("solo_mode_sentence_tab"),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(
                            text = stringResource(R.string.reading_solo_mode_sentence),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (soloCheckMode == SoloCheckMode.SENTENCE) Color.White else MoeInkDark,
                        )
                    }
                }
            }

            if (soloCheckMode == SoloCheckMode.SENTENCE) {
                Text(
                    text = stringResource(R.string.reading_solo_sentence_hint),
                    style = MaterialTheme.typography.labelMedium,
                    color = MoeNavy,
                )
            }

            if (!targetWord.isNullOrBlank()) {
                Surface(
                    color = Color.White,
                    border = BorderStroke(
                        width = if (isListening) 2.dp else 1.dp,
                        color = if (isListening) MoeAmberAccent else MoeDividerBlue,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("solo_target_word_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.reading_solo_target_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MoeInkMuted,
                            )
                            Text(
                                text = targetWord,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = MoeNavy,
                            )
                        }
                        if (isListening) {
                            Surface(
                                color = MoeAmberAccent.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = "Listening…",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MoeAmberAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        } else if (isChecking) {
                            CircularProgressIndicator(
                                color = MoeNavy,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    color = MoeMatchMint.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .semantics(mergeDescendants = true) {}
                        .testTag("solo_known_count_badge"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MoeProgressGreen,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.reading_solo_known_badge, soloKnownCount, totalWordsCount),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MoeInkDark,
                        )
                    }
                }
                Surface(
                    color = if (soloHelpCount > 0) MoeMatchCoral.copy(alpha = 0.22f) else Color.White,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .semantics(mergeDescendants = true) {}
                        .testTag("solo_help_count_badge"),
                ) {
                    Text(
                        text = stringResource(R.string.reading_solo_help_badge, soloHelpCount),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (soloHelpCount > 0) MoeMatchCoral else MoeInkMuted,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onMicClick,
                    enabled = !isChecking,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isListening) MoeMatchCoral else MoeNavy,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .graphicsLayer {
                            scaleX = micScale
                            scaleY = micScale
                        }
                        .testTag("solo_mic_button"),
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp),
                        )
                    } else {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            when {
                                isChecking -> R.string.reading_solo_checking
                                isListening -> R.string.reading_solo_pause
                                soloCheckMode == SoloCheckMode.SENTENCE -> R.string.reading_solo_read_sentence
                                else -> R.string.reading_solo_play
                            },
                        ),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }

                OutlinedButton(
                    onClick = onSkipWord,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("solo_next_word_button"),
                ) {
                    Text(
                        text = stringResource(R.string.reading_solo_next_word),
                        color = MoeInkDark,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MoeInkDark,
                        modifier = Modifier.size(16.dp),
                    )
                }

                OutlinedButton(
                    onClick = onRestart,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("solo_restart_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = MoeInkDark,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.reading_solo_restart),
                        color = MoeInkDark,
                    )
                }
            }
        }
    }
}
