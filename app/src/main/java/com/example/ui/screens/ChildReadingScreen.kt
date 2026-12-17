package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.example.audio.SoundEffectType
import com.example.data.MoeStory
import com.example.data.StoryPage
import com.example.ui.components.AnimatedStoryPageHero
import com.example.ui.components.SparkleBurstOverlay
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged

enum class ReadingMode {
    READ_ALOUD,
    TAP_HELP,
    SOLO_CHECK,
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
    onToggleSensoryAudio: () -> Unit = {},
    onAwardStar: () -> Unit = {},
    onSavePracticeWord: (String) -> Unit = {},
    onRemovePracticeWord: (String) -> Unit = {},
    onMarkWordKnown: (String) -> Unit = {},
    onMarkWordNeedsHelp: (String) -> Unit = {},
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
    var visualAloudPlaying by remember(story.id, pageIndex) { mutableStateOf(false) }

    var autoPlayedOnce by remember(story.id) { mutableStateOf(false) }
    var showFinishRateDialog by remember(story.id) { mutableStateOf(false) }
    var finishStars by remember(story.id) { mutableIntStateOf(5) }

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
                                    audio.voicePromptsEnabled = true
                                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                    audio.speakPrompt("Sounds on!")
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
                                        audio.speakPassage(
                                            currentPage.text,
                                            "${story.id}_$currentPageOneBased",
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

                        Button(
                            onClick = {
                                visualAloudPlaying = false
                                audio.stopVoice()
                                if (currentPageOneBased < totalPages) {
                                    val next = currentPageOneBased + 1
                                    audio.playPageTurn(story.title, next, totalPages)
                                    onGoToPage(next)
                                } else {
                                    audio.playCelebration("Hooray! You finished ${story.title}! How many stars?")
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
                ReadingStoryPageBody(
                    story = story,
                    page = page,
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
        AlertDialog(
            onDismissRequest = {
                showFinishRateDialog = false
                onFinishStory()
            },
            containerColor = Color.White,
            title = {
                Text(
                    text = stringResource(R.string.finish_rate_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MoeNavy,
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.finish_rate_subtitle, story.title),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MoeInkDark,
                    )
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        (1..5).forEach { star ->
                            val filled = star <= finishStars
                            IconButton(
                                onClick = {
                                    finishStars = star
                                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                    audio.speakPrompt("$star stars!")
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
            },
            confirmButton = {
                Button(
                    onClick = {
                        audio.playCelebration("Awesome! Plus one star for rating!")
                        onRateStory(finishStars, "Loved reading ${story.title}!")
                        showFinishRateDialog = false
                        onFinishStory()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("finish_rate_save_button"),
                ) {
                    Text(
                        text = stringResource(R.string.finish_rate_save),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        showFinishRateDialog = false
                        onFinishStory()
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("finish_rate_skip_button"),
                ) {
                    Text(stringResource(R.string.finish_rate_skip))
                }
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
    onOpenSpellingPractice: () -> Unit,
    onAwardStar: () -> Unit,
) {
    val audio = LocalMoeAudio.current
    val tokens = remember(page.text) { tokenizePassageWords(page.text) }

    var showVocabHelper by remember(story.id, pageIndex) { mutableStateOf(false) }
    var selectedAnswer by remember(story.id, pageIndex) { mutableStateOf<String?>(null) }
    var awardedThisPage by remember(story.id, pageIndex) { mutableStateOf(false) }
    var answerBurstKey by remember(story.id, pageIndex) { mutableIntStateOf(0) }

    // Mode 1: TTS real-time highlight + fallback timer when engine does not emit onRangeStart
    var fallbackAloudWordIndex by remember(story.id, pageIndex) { mutableIntStateOf(-1) }
    LaunchedEffect(isSpeaking, spokenRangeStart, page.text, readingMode) {
        if (readingMode == ReadingMode.READ_ALOUD && isSpeaking && spokenRangeStart < 0 && tokens.isNotEmpty()) {
            for (i in tokens.indices) {
                if (!isSpeaking) break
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

    // Mode 3: Solo Check word-by-word highlight pacer + Known vs Tapped-Help tracking
    var soloCursorIndex by remember(story.id, pageIndex) { mutableIntStateOf(0) }
    var soloGuidePlaying by remember(story.id, pageIndex) { mutableStateOf(false) }
    var soloKnownIndices by remember(story.id, pageIndex) { mutableStateOf<Set<Int>>(emptySet()) }
    var soloHelpTappedIndices by remember(story.id, pageIndex) { mutableStateOf<Set<Int>>(emptySet()) }

    LaunchedEffect(readingMode) {
        if (readingMode != ReadingMode.SOLO_CHECK) {
            soloGuidePlaying = false
        }
    }

    fun advanceSoloStep() {
        if (tokens.isEmpty()) return
        val currentIdx = soloCursorIndex.coerceIn(0, tokens.lastIndex)
        val currentToken = tokens[currentIdx]
        if (currentIdx !in soloHelpTappedIndices) {
            soloKnownIndices = soloKnownIndices + currentIdx
            onMarkWordKnown(currentToken.cleanWord)
        }
        if (currentIdx < tokens.lastIndex) {
            soloCursorIndex = currentIdx + 1
        } else {
            soloGuidePlaying = false
        }
    }

    LaunchedEffect(soloGuidePlaying, readingMode, pageIndex, soloCursorIndex) {
        if (readingMode == ReadingMode.SOLO_CHECK && soloGuidePlaying && tokens.isNotEmpty()) {
            val currentIdx = soloCursorIndex.coerceIn(0, tokens.lastIndex)
            val wLen = tokens[currentIdx].cleanWord.length
            delay((850L + wLen * 65L).coerceIn(900L, 1500L))
            if (soloGuidePlaying && readingMode == ReadingMode.SOLO_CHECK) {
                advanceSoloStep()
            }
        }
    }

    var textLayoutResult by remember(page.text) { mutableStateOf<TextLayoutResult?>(null) }

    val savedFeedbackFormat = stringResource(R.string.reading_word_feedback_saved)
    val notKnownFeedbackFormat = stringResource(R.string.reading_word_feedback_not_known)

    fun handlePassageWordTap(token: StoryWordToken) {
        when (readingMode) {
            ReadingMode.READ_ALOUD -> {
                if (token.cleanWord.equals(page.highlightWord, ignoreCase = true)) {
                    showVocabHelper = !showVocabHelper
                    audio.playEffect(SoundEffectType.TAP_POP)
                    if (showVocabHelper) {
                        audio.speakPrompt("Word clue for ${page.highlightWord}!")
                    }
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

            if (readingMode == ReadingMode.SOLO_CHECK) {
                Spacer(modifier = Modifier.height(8.dp))
                SoloCheckControlsBar(
                    soloKnownCount = soloKnownIndices.size,
                    totalWordsCount = tokens.size,
                    soloHelpCount = soloHelpTappedIndices.size,
                    isGuidePlaying = soloGuidePlaying,
                    onToggleGuide = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        soloGuidePlaying = !soloGuidePlaying
                    },
                    onNextWord = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        advanceSoloStep()
                    },
                    onRestart = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        soloGuidePlaying = false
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
                page.text,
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
                            append(page.text.substring(cursor, token.startOffset))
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
                                token.index == soloCursorIndex -> SpanStyle(
                                    background = MoePageBadgeBlue,
                                    color = MoeNavy,
                                    fontWeight = FontWeight.ExtraBold,
                                    textDecoration = TextDecoration.Underline,
                                )
                                token.index in soloKnownIndices -> SpanStyle(
                                    background = MoeMatchMint.copy(alpha = 0.34f),
                                    color = MoeProgressGreen,
                                    fontWeight = FontWeight.SemiBold,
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
                    if (cursor < page.text.length) {
                        append(page.text.substring(cursor))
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
                        if (showVocabHelper) {
                            audio.speakPrompt("Word clue for ${page.highlightWord}!")
                        }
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
    soloKnownCount: Int,
    totalWordsCount: Int,
    soloHelpCount: Int,
    isGuidePlaying: Boolean,
    onToggleGuide: () -> Unit,
    onNextWord: () -> Unit,
    onRestart: () -> Unit,
) {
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
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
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
                    onClick = onToggleGuide,
                    colors = ButtonDefaults.buttonColors(containerColor = MoeNavy),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("solo_guide_toggle_button"),
                ) {
                    Icon(
                        imageVector = if (isGuidePlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(
                            if (isGuidePlaying) R.string.reading_solo_pause else R.string.reading_solo_play,
                        ),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Button(
                    onClick = onNextWord,
                    colors = ButtonDefaults.buttonColors(containerColor = MoeProgressGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("solo_next_word_button"),
                ) {
                    Text(
                        text = stringResource(R.string.reading_solo_next_word),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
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
