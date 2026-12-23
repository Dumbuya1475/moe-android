package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.audio.SoundEffectType
import com.example.data.LearningAgeTier
import com.example.data.MoeLearningExtrasEngine
import com.example.data.MoeStory
import com.example.data.MoeStoryCatalog
import com.example.data.MoeWordLearningEngine
import com.example.data.SpellingOrigin
import com.example.data.WordTheme
import com.example.ui.components.AnimatedStarCounterPill
import com.example.ui.components.InteractiveWordPicture
import com.example.ui.components.SparkleBurstOverlay
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeMatchCoral
import com.example.ui.theme.MoeMatchMint
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeProgressTrack
import com.example.ui.theme.PlusJakartaDisplay
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class WordGameMode {
    WORD_MATCH,
    SPELLING_SPRINT,
    KRIO_QUIZ,
}

@Composable
fun WordMatchAndSpellScreen(
    initialMode: WordGameMode = WordGameMode.WORD_MATCH,
    preferStoryWords: Boolean = false,
    totalStars: Int,
    activeChildName: String? = null,
    activeChildAge: Int? = null,
    allStories: List<MoeStory> = MoeStoryCatalog.stories,
    touchedStoryIds: List<String> = emptyList(),
    practiceSpellingWords: Set<String> = emptySet(),
    onRemovePracticeWord: (String) -> Unit = {},
    onAwardStar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val audio = LocalMoeAudio.current
    val pagerState = rememberPagerState(
        initialPage = initialMode.ordinal,
        pageCount = { WordGameMode.entries.size },
    )
    LaunchedEffect(initialMode) {
        if (pagerState.currentPage != initialMode.ordinal) {
            pagerState.animateScrollToPage(initialMode.ordinal)
        }
    }
    var selectedTier by rememberSaveable(activeChildAge) {
        mutableStateOf(LearningAgeTier.fromChildAge(activeChildAge))
    }
    val scope = rememberCoroutineScope()
    val currentMode = WordGameMode.entries[pagerState.currentPage]

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.word_match_spell_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MoeInkDark,
                )
                Text(
                    text = if (!activeChildName.isNullOrBlank() && activeChildAge != null) {
                        stringResource(R.string.games_tailored_for_child, activeChildName, activeChildAge)
                    } else {
                        stringResource(R.string.games_tailored_default)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MoeInkMuted,
                    modifier = Modifier.testTag("games_tailored_banner"),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            AnimatedStarCounterPill(
                stars = totalStars,
                label = stringResource(R.string.games_score_label, totalStars),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(LearningAgeTier.entries) { tier ->
                val isSelected = selectedTier == tier
                Surface(
                    onClick = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        selectedTier = tier
                    },
                    color = if (isSelected) MoeNavy else MoeLavenderChip,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("age_tier_${tier.name.lowercase()}"),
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

        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                GameModePill(
                    label = stringResource(R.string.tab_word_match),
                    selected = currentMode == WordGameMode.WORD_MATCH,
                    onClick = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        scope.launch { pagerState.animateScrollToPage(WordGameMode.WORD_MATCH.ordinal) }
                    },
                    testTag = "game_pill_word_match",
                )
            }
            item {
                GameModePill(
                    label = stringResource(R.string.tab_spelling_sprint),
                    selected = currentMode == WordGameMode.SPELLING_SPRINT,
                    onClick = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        scope.launch { pagerState.animateScrollToPage(WordGameMode.SPELLING_SPRINT.ordinal) }
                    },
                    testTag = "game_pill_spelling_sprint",
                )
            }
            item {
                GameModePill(
                    label = stringResource(R.string.tab_krio_quiz),
                    selected = currentMode == WordGameMode.KRIO_QUIZ,
                    onClick = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        scope.launch { pagerState.animateScrollToPage(WordGameMode.KRIO_QUIZ.ordinal) }
                    },
                    testTag = "game_pill_krio_quiz",
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("word_games_pager"),
        ) { page ->
            when (WordGameMode.entries[page]) {
                WordGameMode.WORD_MATCH -> WordMatchBoard(
                    tier = selectedTier,
                    onAwardStar = onAwardStar,
                    modifier = Modifier.fillMaxSize(),
                )
                WordGameMode.SPELLING_SPRINT -> SpellingSprintBoard(
                    tier = selectedTier,
                    allStories = allStories,
                    touchedStoryIds = touchedStoryIds,
                    practiceSpellingWords = practiceSpellingWords,
                    preferStoryWords = preferStoryWords,
                    onRemovePracticeWord = onRemovePracticeWord,
                    onAwardStar = onAwardStar,
                    modifier = Modifier.fillMaxSize(),
                )
                WordGameMode.KRIO_QUIZ -> KrioQuizBoard(
                    tier = selectedTier,
                    onAwardStar = onAwardStar,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun GameModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.04f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pill_scale_$testTag",
    )
    Surface(
        onClick = onClick,
        color = if (selected) MoeAmberAccent else MoeLavenderChip,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag(testTag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) Color.White else MoeInkDark,
            )
        }
    }
}

@Composable
private fun WordMatchBoard(
    tier: LearningAgeTier,
    onAwardStar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val audio = LocalMoeAudio.current
    var roundKey by rememberSaveable { mutableIntStateOf(0) }
    var selectedTheme by rememberSaveable { mutableStateOf<WordTheme?>(null) }

    val currentRoundPairs = remember(tier, roundKey, selectedTheme) {
        MoeWordLearningEngine.buildWordMatchRound(
            tier = tier,
            roundSeed = roundKey,
            themeFilter = selectedTheme,
        )
    }

    val shuffledKrio = remember(currentRoundPairs, roundKey, tier) {
        if (currentRoundPairs.size <= 1) {
            currentRoundPairs
        } else if (roundKey == 0) {
            // Deterministic non-aligned arrangement on initial load
            val rotated = currentRoundPairs.drop(1) + currentRoundPairs.take(1)
            rotated
        } else {
            val rng = Random(roundKey * 613 + tier.ordinal * 29)
            val candidate = currentRoundPairs.shuffled(rng)
            if (candidate == currentRoundPairs) {
                currentRoundPairs.drop(1) + currentRoundPairs.take(1)
            } else {
                candidate
            }
        }
    }

    var selectedEnglishId by remember(roundKey, tier, selectedTheme) { mutableStateOf<String?>(null) }
    var matchedIds by remember(roundKey, tier, selectedTheme) { mutableStateOf<Set<String>>(emptySet()) }
    var wrongPair by remember(roundKey, tier, selectedTheme) { mutableStateOf<Pair<String, String>?>(null) }
    var matchBurstKey by remember(roundKey, tier, selectedTheme) { mutableIntStateOf(0) }

    LaunchedEffect(wrongPair) {
        if (wrongPair != null) {
            delay(650)
            wrongPair = null
            selectedEnglishId = null
        }
    }

    val matchProgress by animateFloatAsState(
        targetValue = if (currentRoundPairs.isEmpty()) 0f else matchedIds.size.toFloat() / currentRoundPairs.size.toFloat(),
        animationSpec = tween(durationMillis = 360),
        label = "word_match_progress",
    )

    Box(modifier = modifier.fillMaxWidth()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("word_match_list"),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MoeNavy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                                .clickable(role = Role.Button) {
                                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                },
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_krio_pals_1797506574434),
                                contentDescription = stringResource(R.string.word_match_banner_caption),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, MoeNavy.copy(alpha = 0.80f)),
                                        ),
                                    ),
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.word_match_banner_caption),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                )
                                Text(
                                    text = stringResource(R.string.games_word_match_pool_note, MoeWordLearningEngine.lexicon.size),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { matchProgress },
                            color = MoeProgressGreen,
                            trackColor = MoeProgressTrack,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = tier.title,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MoeInkMuted,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(
                        onClick = {
                            audio.playEffect(SoundEffectType.BOOK_OPEN)
                            roundKey++
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("word_match_shuffle_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = null,
                            tint = MoeNavy,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.games_random_mix_btn),
                            color = MoeNavy,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        ThemeFilterChip(
                            label = stringResource(R.string.category_all),
                            selected = selectedTheme == null,
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                selectedTheme = null
                                roundKey++
                            },
                            testTag = "word_match_theme_all",
                        )
                    }
                    items(WordTheme.entries) { theme ->
                        ThemeFilterChip(
                            label = theme.label,
                            selected = selectedTheme == theme,
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                selectedTheme = theme
                                roundKey++
                            },
                            testTag = "word_match_theme_${theme.name.lowercase()}",
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.col_english),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MoeInkDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(R.string.col_krio),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MoeInkDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            items(currentRoundPairs.indices.toList()) { rowIdx ->
                val englishItem = currentRoundPairs[rowIdx]
                val krioItem = shuffledKrio[rowIdx]

                val englishState = when {
                    englishItem.id in matchedIds -> MatchVisualState.MATCHED
                    wrongPair?.first == englishItem.id -> MatchVisualState.WRONG
                    selectedEnglishId == englishItem.id -> MatchVisualState.SELECTED
                    else -> MatchVisualState.IDLE
                }
                val krioState = when {
                    krioItem.id in matchedIds -> MatchVisualState.MATCHED
                    wrongPair?.second == krioItem.id -> MatchVisualState.WRONG
                    else -> MatchVisualState.IDLE
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MatchWordTile(
                        pictureId = englishItem.pictureId,
                        label = englishItem.english,
                        state = englishState,
                        onClick = {
                            if (englishItem.id !in matchedIds && wrongPair == null) {
                                selectedEnglishId = englishItem.id
                                audio.playEffect(SoundEffectType.TAP_POP)
                                audio.speakExplicitWord(englishItem.english, "wm_${englishItem.id}")
                            }
                        },
                        testTag = "match_en_${englishItem.id}",
                        modifier = Modifier.weight(1f),
                    )

                    MatchWordTile(
                        pictureId = krioItem.pictureId,
                        label = krioItem.krio,
                        state = krioState,
                        onClick = {
                            val pickedEn = selectedEnglishId
                            if (pickedEn != null && krioItem.id !in matchedIds && wrongPair == null) {
                                if (pickedEn == krioItem.id) {
                                    val nextMatched = matchedIds + krioItem.id
                                    matchedIds = nextMatched
                                    selectedEnglishId = null
                                    matchBurstKey++
                                    onAwardStar()
                                    if (nextMatched.size == currentRoundPairs.size) {
                                        audio.playCelebration("Hooray! You matched all ${currentRoundPairs.size} Krio pairs!")
                                    } else {
                                        audio.playAnswerPraise("Nice match!")
                                    }
                                } else {
                                    wrongPair = pickedEn to krioItem.id
                                    audio.playGentleRetry("Oops! Try a different match!")
                                }
                            } else if (krioItem.id !in matchedIds) {
                                audio.playEffect(SoundEffectType.TAP_POP)
                            }
                        },
                        testTag = "match_krio_${krioItem.id}",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            if (matchedIds.size == currentRoundPairs.size && currentRoundPairs.isNotEmpty()) {
                item {
                    Surface(
                        color = MoeMatchMint.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MoeProgressGreen)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.word_match_complete, currentRoundPairs.size),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MoeInkDark,
                                )
                            }
                            Button(
                                onClick = {
                                    audio.playEffect(SoundEffectType.BOOK_OPEN)
                                    roundKey++
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.btn_play_again), color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        SparkleBurstOverlay(
            triggerKey = matchBurstKey,
            modifier = Modifier.matchParentSize(),
        )
    }
}

@Composable
private fun ThemeFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        color = if (selected) MoeMatchMint.copy(alpha = 0.45f) else MoeLavenderChip,
        shape = RoundedCornerShape(50),
        border = if (selected) BorderStroke(1.5.dp, MoeProgressGreen) else null,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = MoeInkDark,
            )
        }
    }
}

private enum class MatchVisualState {
    IDLE,
    SELECTED,
    MATCHED,
    WRONG,
}

@Composable
private fun MatchWordTile(
    pictureId: String,
    label: String,
    state: MatchVisualState,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = when (state) {
            MatchVisualState.IDLE -> MoeLavenderChip
            MatchVisualState.SELECTED -> MoeMatchMint.copy(alpha = 0.72f)
            MatchVisualState.MATCHED -> MoeMatchMint
            MatchVisualState.WRONG -> MoeMatchCoral
        },
        label = "match_tile_bg",
    )

    val tileScale by animateFloatAsState(
        targetValue = when (state) {
            MatchVisualState.SELECTED -> 1.04f
            MatchVisualState.MATCHED -> 1.02f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "match_tile_scale",
    )

    val border = if (state == MatchVisualState.SELECTED) {
        BorderStroke(2.dp, MoeNavy)
    } else {
        null
    }

    Surface(
        onClick = onClick,
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = border,
        modifier = modifier
            .heightIn(min = 56.dp)
            .graphicsLayer {
                scaleX = tileScale
                scaleY = tileScale
            }
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier.size(36.dp),
            ) {
                InteractiveWordPicture(
                    pictureId = pictureId,
                    isHighlighted = state == MatchVisualState.SELECTED || state == MatchVisualState.MATCHED,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MoeInkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpellingSprintBoard(
    tier: LearningAgeTier,
    allStories: List<MoeStory>,
    touchedStoryIds: List<String>,
    practiceSpellingWords: Set<String>,
    preferStoryWords: Boolean,
    onRemovePracticeWord: (String) -> Unit,
    onAwardStar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val audio = LocalMoeAudio.current
    var roundSeed by rememberSaveable { mutableIntStateOf(0) }
    var storyWordsOnly by rememberSaveable(preferStoryWords) {
        mutableStateOf(preferStoryWords)
    }
    LaunchedEffect(preferStoryWords) {
        if (preferStoryWords) {
            storyWordsOnly = true
        }
    }

    val storyDeckCount = remember(tier, practiceSpellingWords, allStories, touchedStoryIds, roundSeed) {
        MoeWordLearningEngine.buildSpellingDeck(
            tier = tier,
            practiceSpellingWords = practiceSpellingWords,
            allStories = allStories,
            touchedStoryIds = touchedStoryIds,
            storyWordsOnly = true,
            roundSeed = roundSeed,
        ).size
    }

    val activeDeck = remember(tier, practiceSpellingWords, allStories, touchedStoryIds, storyWordsOnly, roundSeed) {
        MoeWordLearningEngine.buildSpellingDeck(
            tier = tier,
            practiceSpellingWords = practiceSpellingWords,
            allStories = allStories,
            touchedStoryIds = touchedStoryIds,
            storyWordsOnly = storyWordsOnly,
            roundSeed = roundSeed,
        )
    }

    var challengeIdx by rememberSaveable { mutableIntStateOf(0) }
    val safeIndex = if (activeDeck.isNotEmpty()) challengeIdx % activeDeck.size else 0
    val current = activeDeck[safeIndex]
    var selectedVowel by remember(safeIndex, current.id, storyWordsOnly, roundSeed, tier) { mutableStateOf<String?>(null) }
    var solveBurstKey by remember(safeIndex, current.id, storyWordsOnly, roundSeed, tier) { mutableIntStateOf(0) }
    var pictureTapKey by remember(safeIndex, current.id) { mutableIntStateOf(0) }

    val baseVowels = listOf("A", "U", "O", "E", "I")
    val vowels = remember(current.missingLetter) {
        if (current.missingLetter in baseVowels) baseVowels else baseVowels + current.missingLetter
    }
    val isSolved = selectedVowel == current.missingLetter
    val scope = rememberCoroutineScope()
    var audioCacheRevision by remember { mutableIntStateOf(0) }
    var isCachingList by remember { mutableStateOf(false) }
    var cacheStatusText by remember { mutableStateOf<String?>(null) }
    val isCurrentWordCached by produceState(
        initialValue = false,
        key1 = current.fullWord,
        key2 = audioCacheRevision,
    ) {
        value = audio.listeningEngine.isClipCached(current.fullWord, slowPace = false)
    }

    val picPop = remember { Animatable(1f) }
    LaunchedEffect(pictureTapKey) {
        if (pictureTapKey > 0) {
            picPop.snapTo(1.14f)
            picPop.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            )
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("spelling_sprint_list"),
            contentPadding = PaddingValues(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                ) {
                    GameModePill(
                        label = stringResource(R.string.spelling_filter_all),
                        selected = !storyWordsOnly,
                        onClick = {
                            audio.playEffect(SoundEffectType.TAP_POP)
                            storyWordsOnly = false
                            challengeIdx = 0
                        },
                        testTag = "spelling_filter_all",
                    )
                    GameModePill(
                        label = stringResource(R.string.spelling_filter_story, storyDeckCount),
                        selected = storyWordsOnly,
                        onClick = {
                            audio.playEffect(SoundEffectType.TAP_POP)
                            storyWordsOnly = true
                            challengeIdx = 0
                        },
                        testTag = "spelling_filter_story_words",
                    )
                }
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (current.prefix.isNotEmpty()) {
                        LetterDisplayTile(letter = current.prefix)
                    }
                    LetterDisplayTile(
                        letter = selectedVowel ?: "+",
                        highlighted = isSolved,
                        isBlankSlot = selectedVowel == null,
                    )
                    if (current.suffix.isNotEmpty()) {
                        LetterDisplayTile(letter = current.suffix)
                    }
                }
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    vowels.forEach { vowel ->
                        val isPicked = selectedVowel == vowel
                        val vowelScale by animateFloatAsState(
                            targetValue = if (isPicked) 1.09f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "vowel_scale_$vowel",
                        )
                        Surface(
                            onClick = {
                                val wasAlreadySolved = selectedVowel == current.missingLetter
                                selectedVowel = vowel
                                if (vowel == current.missingLetter) {
                                    solveBurstKey++
                                    if (!wasAlreadySolved) {
                                        onAwardStar()
                                    }
                                    audio.playAnswerPraise("Well done! You spelled ${current.fullWord}!")
                                } else {
                                    audio.playGentleRetry("Ooh, almost! Try another letter!")
                                }
                            },
                            color = if (isPicked) MoeAmberAccent else MoeLavenderChip,
                            shape = RoundedCornerShape(10.dp),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .size(width = 48.dp, height = 48.dp)
                                .graphicsLayer {
                                    scaleX = vowelScale
                                    scaleY = vowelScale
                                }
                                .testTag("spelling_vowel_$vowel"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = vowel,
                                    fontFamily = PlusJakartaDisplay,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = if (isPicked) Color.White else MoeInkDark,
                                )
                            }
                        }
                    }
                }
            }

            item {
                val isStoryOrigin = current.origin == SpellingOrigin.TAPPED_IN_STORY ||
                    current.origin == SpellingOrigin.FEATURED_IN_STORY
                Surface(
                    color = MoeLavenderChip,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 230.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Surface(
                            color = if (isStoryOrigin) MoeMatchMint.copy(alpha = 0.25f) else Color.White,
                            shape = RoundedCornerShape(50),
                            border = if (isStoryOrigin) BorderStroke(1.dp, MoeProgressGreen) else null,
                            modifier = Modifier
                                .semantics(mergeDescendants = true) {}
                                .testTag(
                                    if (isStoryOrigin) "spelling_from_story_badge" else "spelling_phonics_badge",
                                ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = when (current.origin) {
                                        SpellingOrigin.TAPPED_IN_STORY -> Icons.Rounded.BookmarkAdded
                                        SpellingOrigin.FEATURED_IN_STORY -> Icons.Rounded.AutoStories
                                        SpellingOrigin.PHONICS_MIX -> Icons.Rounded.AutoAwesome
                                    },
                                    contentDescription = null,
                                    tint = if (isStoryOrigin) MoeProgressGreen else MoeNavy,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when (current.origin) {
                                        SpellingOrigin.TAPPED_IN_STORY -> stringResource(R.string.spelling_from_story_badge)
                                        SpellingOrigin.FEATURED_IN_STORY -> stringResource(
                                            R.string.spelling_story_featured_badge,
                                            current.storyTitle ?: "Storybook",
                                        )
                                        SpellingOrigin.PHONICS_MIX -> stringResource(R.string.spelling_phonics_badge)
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MoeInkDark,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            onClick = {
                                pictureTapKey++
                                audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                audio.speakExplicitWord(current.fullWord, "spell_pic_${current.id}")
                            },
                            color = Color.White,
                            shape = CircleShape,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(88.dp)
                                .graphicsLayer {
                                    scaleX = picPop.value
                                    scaleY = picPop.value
                                }
                                .testTag("spelling_picture_card"),
                        ) {
                            InteractiveWordPicture(
                                pictureId = current.pictureId,
                                isHighlighted = isSolved,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = MoeAmberAccent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TouchApp,
                                    contentDescription = null,
                                    tint = MoeNavy,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.spelling_tap_picture_hint),
                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                    color = MoeNavy,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.spelling_hint_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MoeInkMuted,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = current.clue,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MoeInkDark,
                            textAlign = TextAlign.Center,
                        )

                        if (selectedVowel != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (isSolved) {
                                    stringResource(R.string.spelling_correct, current.fullWord)
                                } else {
                                    stringResource(R.string.spelling_try_again)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSolved) MoeProgressGreen else MoeMatchCoral,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("spelling_feedback_text"),
                            )
                        }

                        if (isCurrentWordCached || cacheStatusText != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                color = MoeMatchMint.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, MoeProgressGreen),
                                modifier = Modifier
                                    .semantics(mergeDescendants = true) {}
                                    .testTag("spelling_saved_offline_badge"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.OfflinePin,
                                        contentDescription = null,
                                        tint = MoeProgressGreen,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = cacheStatusText ?: stringResource(R.string.spelling_saved_offline_badge),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = MoeNavy,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = {
                                    audio.playEffect(SoundEffectType.TAP_POP)
                                    audio.speakExplicitWord(current.fullWord, current.id)
                                },
                                enabled = audio.ttsReady,
                                colors = ButtonDefaults.buttonColors(containerColor = MoeNavy),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.btn_hear_word), color = Color.White)
                            }

                            OutlinedButton(
                                onClick = {
                                    if (isCachingList) return@OutlinedButton
                                    isCachingList = true
                                    val wordsToCache = activeDeck.map { it.fullWord }.distinct()
                                    cacheStatusText = "0/${wordsToCache.size}"
                                    scope.launch {
                                        val res = audio.listeningEngine.precacheStoryAudio(
                                            pageTexts = wordsToCache,
                                            onProgress = { done, total ->
                                                cacheStatusText = "$done/$total"
                                            },
                                        )
                                        isCachingList = false
                                        audioCacheRevision++
                                        cacheStatusText = if (res.isSuccess) null else "Offline save paused"
                                    }
                                },
                                enabled = !isCachingList && activeDeck.isNotEmpty(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("spelling_save_audio_btn"),
                            ) {
                                Icon(
                                    imageVector = if (isCurrentWordCached && !isCachingList) {
                                        Icons.Rounded.OfflinePin
                                    } else {
                                        Icons.Rounded.Download
                                    },
                                    contentDescription = null,
                                    tint = if (isCurrentWordCached) MoeProgressGreen else MoeNavy,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isCachingList) {
                                        stringResource(R.string.spelling_saving_audio)
                                    } else {
                                        stringResource(R.string.spelling_save_audio_btn)
                                    },
                                    color = MoeNavy,
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    val tip = MoeLearningExtrasEngine.buildPronunciationTip(current.fullWord)
                                    audio.playEffect(SoundEffectType.TAP_POP)
                                    audio.speakSlowPronunciation(tip.spokenPrompt, "spell_tip_${current.id}")
                                },
                                enabled = audio.ttsReady,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("spelling_voice_tip_button"),
                            ) {
                                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.voice_tip_btn), color = MoeNavy)
                            }

                            OutlinedButton(
                                onClick = {
                                    audio.playEffect(SoundEffectType.BOOK_OPEN)
                                    roundSeed++
                                    challengeIdx = 0
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("spelling_random_button"),
                            ) {
                                Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.spelling_random_btn), color = MoeNavy)
                            }

                            if (current.origin == SpellingOrigin.TAPPED_IN_STORY && isSolved) {
                                OutlinedButton(
                                    onClick = {
                                        audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                        onRemovePracticeWord(current.fullWord)
                                        challengeIdx = 0
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("spelling_mastered_button"),
                                ) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MoeProgressGreen,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.spelling_mastered_btn), color = MoeNavy)
                                }
                            }

                            Button(
                                onClick = {
                                    audio.playEffect(SoundEffectType.PAGE_SWISH)
                                    challengeIdx = (safeIndex + 1) % activeDeck.size
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("spelling_next_word_button"),
                            ) {
                                Text(stringResource(R.string.action_next), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        SparkleBurstOverlay(
            triggerKey = solveBurstKey,
            modifier = Modifier.matchParentSize(),
        )
    }
}

@Composable
private fun LetterDisplayTile(
    letter: String,
    highlighted: Boolean = false,
    isBlankSlot: Boolean = false,
) {
    val tileScale by animateFloatAsState(
        targetValue = if (highlighted) 1.10f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "letter_tile_scale",
    )
    Surface(
        color = if (highlighted) MoeMatchMint else MoeLavenderChip,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 3.dp,
        modifier = Modifier
            .widthIn(min = 56.dp)
            .heightIn(min = 58.dp)
            .graphicsLayer {
                scaleX = tileScale
                scaleY = tileScale
            },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = if (letter.length > 1) 14.dp else 8.dp, vertical = 10.dp),
        ) {
            Text(
                text = letter,
                fontFamily = PlusJakartaDisplay,
                fontWeight = if (isBlankSlot) FontWeight.Normal else FontWeight.ExtraBold,
                fontSize = if (letter.length > 3) 20.sp else 26.sp,
                color = if (isBlankSlot) MoeInkMuted else MoeInkDark,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KrioQuizBoard(
    tier: LearningAgeTier,
    onAwardStar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val audio = LocalMoeAudio.current
    var questionIdx by rememberSaveable { mutableIntStateOf(0) }
    var roundSeed by rememberSaveable { mutableIntStateOf(0) }

    val question = remember(tier, questionIdx, roundSeed) {
        MoeWordLearningEngine.buildKrioQuizQuestion(
            tier = tier,
            questionIndex = questionIdx,
            roundSeed = roundSeed,
        )
    }

    var selectedOption by remember(question.id) { mutableStateOf<String?>(null) }
    var quizBurstKey by remember(question.id) { mutableIntStateOf(0) }
    val isSolved = selectedOption == question.correctAnswer

    Box(modifier = modifier.fillMaxWidth()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("krio_quiz_list"),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Surface(
                    color = MoeLavenderChip,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.semantics(mergeDescendants = true) {},
                        ) {
                            Text(
                                text = question.themeLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MoeNavy,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Surface(
                                onClick = {
                                    audio.playEffect(SoundEffectType.TAP_POP)
                                    audio.speakExplicitWord(question.promptWord, "krio_pic_${question.id}")
                                },
                                color = Color.White,
                                shape = CircleShape,
                                shadowElevation = 3.dp,
                                modifier = Modifier.size(68.dp),
                            ) {
                                InteractiveWordPicture(
                                    pictureId = question.pictureId,
                                    isHighlighted = isSolved,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp),
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.Start,
                            ) {
                                Text(
                                    text = if (question.askKrioToEnglish) {
                                        stringResource(R.string.krio_quiz_prompt)
                                    } else {
                                        stringResource(R.string.krio_quiz_prompt_en_to_krio, question.promptWord)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MoeInkMuted,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = question.promptWord,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MoeInkDark,
                                    modifier = Modifier.testTag("krio_quiz_prompt_word"),
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = question.promptHelper,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoeInkMuted,
                                )
                                val voiceTip = remember(question.promptWord, question.correctAnswer) {
                                    val en = if (question.askKrioToEnglish) question.correctAnswer else question.promptWord
                                    val kr = if (question.askKrioToEnglish) question.promptWord else question.correctAnswer
                                    MoeLearningExtrasEngine.buildPronunciationTip(en, kr)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.voice_tip_syllables_label, voiceTip.syllables),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MoeNavy,
                                )
                            }
                        }
                    }
                }
            }

            items(question.options, key = { "${question.id}_$it" }) { option ->
                val picked = selectedOption == option
                val correct = option == question.correctAnswer
                val optionScale by animateFloatAsState(
                    targetValue = if (picked) 1.03f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "krio_quiz_scale_$option",
                )
                Surface(
                    onClick = {
                        if (!isSolved && correct) {
                            onAwardStar()
                        }
                        selectedOption = option
                        if (correct) {
                            quizBurstKey++
                            audio.playAnswerPraise("Super! ${question.promptWord} matches $option!")
                        } else {
                            audio.playGentleRetry("Good try! Pick another answer!")
                        }
                    },
                    color = when {
                        picked && correct -> MoeMatchMint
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
                        .testTag("krio_quiz_option_$option"),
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
                        if (picked && correct) {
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
                            audio.speakExplicitWord(question.promptWord, "krio_btn_${question.id}")
                        },
                        enabled = audio.ttsReady,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("krio_quiz_hear_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.krio_quiz_hear_krio), color = MoeNavy)
                    }

                    OutlinedButton(
                        onClick = {
                            val en = if (question.askKrioToEnglish) question.correctAnswer else question.promptWord
                            val kr = if (question.askKrioToEnglish) question.promptWord else question.correctAnswer
                            val tip = MoeLearningExtrasEngine.buildPronunciationTip(en, kr)
                            audio.playEffect(SoundEffectType.TAP_POP)
                            audio.speakSlowPronunciation(tip.spokenPrompt, "krio_tip_${question.id}")
                        },
                        enabled = audio.ttsReady,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("krio_quiz_pronunciation_tip_button"),
                    ) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.voice_tip_btn), color = MoeNavy)
                    }

                    OutlinedButton(
                        onClick = {
                            audio.playEffect(SoundEffectType.BOOK_OPEN)
                            roundSeed++
                            questionIdx = 0
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("krio_quiz_shuffle_button"),
                    ) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.games_random_mix_btn), color = MoeNavy)
                    }

                    Button(
                        onClick = {
                            audio.playEffect(SoundEffectType.PAGE_SWISH)
                            questionIdx++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("krio_quiz_next_button"),
                    ) {
                        Text(stringResource(R.string.action_next), color = Color.White, fontWeight = FontWeight.Bold)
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
