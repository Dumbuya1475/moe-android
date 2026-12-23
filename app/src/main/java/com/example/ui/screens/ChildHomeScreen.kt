package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.BedtimeClockHelper
import com.example.data.BuddyMessage
import com.example.data.DailyMissionAction
import com.example.data.MoeAdaptivePathEngine
import com.example.data.MoeAdaptiveQuizEngine
import com.example.data.MoeLearningExtrasEngine
import com.example.data.MoeStickersCatalog
import com.example.data.MoeStory
import com.example.data.MoeUserSession
import com.example.ui.ChildTab
import com.example.ui.components.AdaptiveDailyPathCard
import com.example.ui.components.AnimatedStarCounterPill
import com.example.ui.components.BedtimeLockScreen
import com.example.ui.components.DieCutStickerBadge
import com.example.ui.components.ExplorerLevelAndBadgesCard
import com.example.ui.components.InteractiveWordPicture
import com.example.ui.components.MoeStoryCoverImage
import com.example.ui.components.ReadingStreakSummaryCard
import com.example.ui.components.SparkleBurstOverlay
import com.example.ui.components.StickerBookSheet
import com.example.ui.components.WeeklyProgressSheet
import kotlinx.coroutines.delay
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeBorderSubtle
import com.example.ui.theme.MoeBottomBarBg
import com.example.ui.theme.MoeDividerBlue
import com.example.ui.theme.MoeGoldSoft
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeProgressTrack
import com.example.ui.theme.MoeTextMutedOnNavy
import com.example.ui.theme.MoeTileLavender
import com.example.ui.theme.MoeTileMint
import com.example.ui.theme.MoeTilePeach
import com.example.ui.theme.MoeTileSky
import com.example.ui.theme.MoeTileSurface
import com.example.ui.theme.PlusJakartaDisplay

enum class ChildGamesDestination {
    WORD_GAMES,
    MEDIA_DETECTIVE,
    MATH_SPRINT,
    WORD_PACKS,
    ADAPTIVE_QUIZ,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildShellScreen(
    childTab: ChildTab,
    session: MoeUserSession,
    allStories: List<MoeStory>,
    gamesDestination: ChildGamesDestination = ChildGamesDestination.WORD_GAMES,
    gamesInitialWordMode: WordGameMode = WordGameMode.WORD_MATCH,
    preferStorySpelling: Boolean = false,
    buddyMessages: List<BuddyMessage>,
    isBuddyThinking: Boolean = false,
    isMenuOpen: Boolean,
    isBedtimePreviewForced: Boolean = false,
    bedtimeParentUnlocked: Boolean = false,
    onSelectChildTab: (ChildTab, Boolean) -> Unit,
    onOpenGamesDestination: (ChildGamesDestination) -> Unit = { dest ->
        onSelectChildTab(ChildTab.GAMES, dest == ChildGamesDestination.MEDIA_DETECTIVE)
    },
    onOpenReading: (MoeStory, Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleSensoryAudio: () -> Unit = {},
    onAwardGameStar: () -> Unit,
    onRecordMathAnswer: (Boolean) -> Unit = {},
    onRecordDetectiveAnswer: (Boolean) -> Unit = {},
    onToggleInstallWordPack: (String) -> Unit = {},
    onCompleteWordPack: (String) -> Unit = {},
    onAddLearningMinute: () -> Unit = {},
    onRequestBedtimeUnlock: () -> Unit = {},
    onGrantExtraMinutes: () -> Unit = {},
    onRemovePracticeWord: (String) -> Unit = {},
    onAskMiTicha: (String) -> Unit,
    onAskMiTichaWithAudio: (ByteArray) -> Unit = {},
    onOpenMenu: () -> Unit,
    onCloseMenu: () -> Unit,
    onSwitchToParent: () -> Unit,
    onReplayIntro: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val audio = LocalMoeAudio.current
    val soundEnabled = session.soundEffectsEnabled || session.voicePromptsEnabled
    val activeChild = session.activeChild
    val activeProgress = session.activeProgress
    var isStickerBookOpen by remember { mutableStateOf(false) }
    var isWeeklyProgressOpen by remember { mutableStateOf(false) }
    val goalTotal = (activeChild?.dailyMinutesGoal ?: 25) + activeProgress.dailyBonusMinutes
    val isGoalReached = activeChild != null &&
        activeChild.bedtimeLockEnabled &&
        activeProgress.dailyMinutesUsed >= goalTotal
    val isBedtimeHoursActive = activeChild != null &&
        activeChild.bedtimeLockEnabled &&
        BedtimeClockHelper.isBedtimeRightNow(
            startHour = session.bedtimeStartHour,
            endHour = session.bedtimeEndHour,
        )
    val showBedtimeLock = isBedtimePreviewForced ||
        (!bedtimeParentUnlocked && (isGoalReached || isBedtimeHoursActive))

    LaunchedEffect(activeChild?.id, showBedtimeLock) {
        if (!showBedtimeLock && activeChild != null) {
            while (true) {
                delay(60_000L)
                onAddLearningMinute()
            }
        }
    }

    if (showBedtimeLock) {
        BackHandler(onBack = onSwitchToParent)
        BedtimeLockScreen(
            childName = activeChild?.firstName ?: "Explorer",
            isGoalReached = isGoalReached,
            minutesReadToday = activeProgress.dailyMinutesUsed,
            starsEarned = activeProgress.gameStars,
            streakDays = activeProgress.streakDays,
            parentUnlocked = bedtimeParentUnlocked,
            onRequestParentUnlock = onRequestBedtimeUnlock,
            onGrantExtraMinutes = onGrantExtraMinutes,
            onExitToParent = onSwitchToParent,
            modifier = modifier,
        )
        return
    }

    when {
        isMenuOpen -> BackHandler(onBack = onCloseMenu)
        childTab != ChildTab.HOME -> BackHandler { onSelectChildTab(ChildTab.HOME, false) }
        else -> BackHandler(onBack = onSwitchToParent)
    }

    val showBackHeader = childTab != ChildTab.HOME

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
                        .padding(
                            start = if (showBackHeader) 12.dp else 20.dp,
                            end = 8.dp,
                            top = 8.dp,
                            bottom = 8.dp,
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (showBackHeader) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(role = Role.Button) {
                                    onSelectChildTab(ChildTab.HOME, false)
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                                .testTag("child_library_top_back_button"),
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
                    } else {
                        Text(
                            text = stringResource(R.string.brand_wordmark),
                            fontFamily = PlusJakartaDisplay,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            letterSpacing = 0.4.sp,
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
                            modifier = Modifier.testTag("child_sound_toggle_button"),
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
                            modifier = Modifier.testTag("child_home_menu_button"),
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
            NavigationBar(
                containerColor = MoeBottomBarBg,
                windowInsets = WindowInsets(0, 0, 0, 0),
                modifier = Modifier.navigationBarsPadding(),
            ) {
                val items = listOf(
                    Triple(ChildTab.HOME, Icons.Rounded.Home, R.string.nav_home),
                    Triple(ChildTab.LIBRARY, Icons.Rounded.AutoStories, R.string.child_nav_library),
                    Triple(ChildTab.GAMES, Icons.Rounded.Extension, R.string.child_nav_games),
                    Triple(ChildTab.MITICHA, Icons.Rounded.SmartToy, R.string.child_nav_miticha),
                )
                items.forEach { (tab, icon, labelRes) ->
                    NavigationBarItem(
                        selected = childTab == tab,
                        onClick = {
                            audio.playEffect(SoundEffectType.TAP_POP)
                            onSelectChildTab(tab, false)
                        },
                        icon = { Icon(imageVector = icon, contentDescription = stringResource(labelRes)) },
                        label = {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MoeNavy,
                            selectedTextColor = MoeNavy,
                            indicatorColor = MoeLavenderChip,
                            unselectedIconColor = MoeInkMuted,
                            unselectedTextColor = MoeInkMuted,
                        ),
                        modifier = Modifier.testTag("child_nav_${tab.name.lowercase()}"),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val contentModifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()

            when (childTab) {
                ChildTab.HOME -> ChildHomeContent(
                    session = session,
                    allStories = allStories,
                    onOpenLibrary = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        onSelectChildTab(ChildTab.LIBRARY, false)
                    },
                    onOpenWordGames = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        onOpenGamesDestination(ChildGamesDestination.WORD_GAMES)
                    },
                    onOpenMediaDetective = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        onOpenGamesDestination(ChildGamesDestination.MEDIA_DETECTIVE)
                    },
                    onOpenMathSprint = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        onOpenGamesDestination(ChildGamesDestination.MATH_SPRINT)
                    },
                    onOpenWordPacks = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        onOpenGamesDestination(ChildGamesDestination.WORD_PACKS)
                    },
                    onOpenAdaptiveQuiz = {
                        onOpenGamesDestination(ChildGamesDestination.ADAPTIVE_QUIZ)
                    },
                    onOpenMiTicha = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        onSelectChildTab(ChildTab.MITICHA, false)
                    },
                    onOpenReading = { story ->
                        audio.playEffect(SoundEffectType.BOOK_OPEN)
                        onOpenReading(story, false)
                    },
                    onOpenStickerBook = {
                        audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                        isStickerBookOpen = true
                    },
                    onOpenWeeklyProgress = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        isWeeklyProgressOpen = true
                    },
                    modifier = contentModifier,
                )
                ChildTab.LIBRARY -> ChildLibraryContent(
                    session = session,
                    allStories = allStories,
                    onOpenReading = onOpenReading,
                    onToggleBookmark = onToggleBookmark,
                    modifier = contentModifier,
                )
                ChildTab.GAMES -> when (gamesDestination) {
                    ChildGamesDestination.MEDIA_DETECTIVE -> MediaDetectiveScreen(
                        totalStars = activeProgress.gameStars,
                        onAwardStar = onAwardGameStar,
                        activeChildAge = activeChild?.age,
                        detectiveCorrectCount = activeProgress.detectiveCorrectCount,
                        detectiveAttemptCount = activeProgress.detectiveAttemptCount,
                        onRecordDetectiveAnswer = onRecordDetectiveAnswer,
                        modifier = contentModifier,
                    )
                    ChildGamesDestination.MATH_SPRINT -> MathSprintScreen(
                        totalStars = activeProgress.gameStars,
                        activeChildName = activeChild?.firstName,
                        activeChildAge = activeChild?.age,
                        mathCorrectCount = activeProgress.mathCorrectCount,
                        mathAttemptCount = activeProgress.mathAttemptCount,
                        soloCheckProgress = activeProgress,
                        onRecordMathAnswer = onRecordMathAnswer,
                        modifier = contentModifier,
                    )
                    ChildGamesDestination.ADAPTIVE_QUIZ -> AdaptiveQuizScreen(
                        totalStars = activeProgress.gameStars,
                        activeChildName = activeChild?.firstName,
                        activeChildAge = activeChild?.age,
                        progress = activeProgress,
                        onAwardStar = onAwardGameStar,
                        onRecordMathAnswer = onRecordMathAnswer,
                        modifier = contentModifier,
                    )
                    ChildGamesDestination.WORD_PACKS -> WordPacksScreen(
                        installedPackIds = session.installedWordPackIds,
                        completedPackIds = activeProgress.completedWordPackIds,
                        unlockedStickerIds = activeProgress.unlockedStickerIds,
                        onToggleInstallPack = onToggleInstallWordPack,
                        onCompletePack = onCompleteWordPack,
                        onOpenStickerBook = { isStickerBookOpen = true },
                        onAwardStar = onAwardGameStar,
                        modifier = contentModifier,
                    )
                    ChildGamesDestination.WORD_GAMES -> {
                        val touchedIds = (listOfNotNull(activeProgress.currentReadingStoryId) + activeProgress.recentlyViewedStoryIds).distinct()
                        val customWords = remember(session.customWordLists) {
                            session.customWordLists.flatMap { it.words }.toSet()
                        }
                        WordMatchAndSpellScreen(
                            initialMode = gamesInitialWordMode,
                            preferStoryWords = preferStorySpelling || customWords.isNotEmpty(),
                            totalStars = activeProgress.gameStars,
                            activeChildName = activeChild?.firstName,
                            activeChildAge = activeChild?.age,
                            allStories = allStories,
                            touchedStoryIds = touchedIds,
                            practiceSpellingWords = activeProgress.practiceSpellingWords + customWords,
                            onRemovePracticeWord = onRemovePracticeWord,
                            onAwardStar = onAwardGameStar,
                            modifier = contentModifier,
                        )
                    }
                }
                ChildTab.MITICHA -> AskMiTichaContent(
                    messages = buddyMessages,
                    isBuddyThinking = isBuddyThinking,
                    onSendQuestion = onAskMiTicha,
                    onSendVoiceQuestion = onAskMiTichaWithAudio,
                    modifier = contentModifier,
                )
            }
        }
    }

    if (isMenuOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onCloseMenu,
            sheetState = sheetState,
            containerColor = Color.White,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = stringResource(R.string.brand_wordmark),
                    style = MaterialTheme.typography.titleLarge,
                    color = MoeNavy,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.storybook_library_title)) },
                    leadingContent = { Icon(Icons.Rounded.AutoStories, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectChildTab(ChildTab.LIBRARY, false) },
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.tile_media_detective)) },
                    leadingContent = { Icon(Icons.Rounded.Security, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenGamesDestination(ChildGamesDestination.MEDIA_DETECTIVE) }
                        .testTag("menu_media_detective"),
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.tile_math_sprint)) },
                    leadingContent = { Icon(Icons.Rounded.Calculate, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenGamesDestination(ChildGamesDestination.MATH_SPRINT) }
                        .testTag("menu_math_sprint"),
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.tile_word_packs)) },
                    leadingContent = { Icon(Icons.Rounded.Style, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenGamesDestination(ChildGamesDestination.WORD_PACKS) }
                        .testTag("menu_word_packs"),
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.tile_adaptive_quiz)) },
                    leadingContent = { Icon(Icons.Rounded.Psychology, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenGamesDestination(ChildGamesDestination.ADAPTIVE_QUIZ) }
                        .testTag("menu_adaptive_quiz"),
                )
                ListItem(
                    headlineContent = {
                        Text(
                            "${stringResource(R.string.sticker_book_title)} (${activeProgress.unlockedStickerIds.size}/${MoeStickersCatalog.allStickers.size})",
                        )
                    },
                    leadingContent = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onCloseMenu()
                            isStickerBookOpen = true
                        }
                        .testTag("menu_sticker_book"),
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.streak_sheet_title)) },
                    leadingContent = { Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onCloseMenu()
                            isWeeklyProgressOpen = true
                        }
                        .testTag("menu_reading_habits"),
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_switch_to_parent)) },
                    leadingContent = { Icon(Icons.Rounded.SupervisorAccount, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onSwitchToParent)
                        .testTag("menu_switch_to_parent"),
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_replay_intro)) },
                    leadingContent = { Icon(Icons.Rounded.PlayCircleOutline, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onReplayIntro),
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (isStickerBookOpen) {
        StickerBookSheet(
            unlockedStickerIds = activeProgress.unlockedStickerIds,
            childName = activeChild?.firstName,
            onDismiss = { isStickerBookOpen = false },
        )
    }

    if (isWeeklyProgressOpen) {
        WeeklyProgressSheet(
            progress = activeProgress,
            dailyGoalMinutes = goalTotal,
            childName = activeChild?.firstName,
            onDismiss = { isWeeklyProgressOpen = false },
        )
    }
}

@Composable
private fun ChildHomeContent(
    session: MoeUserSession,
    allStories: List<MoeStory>,
    onOpenLibrary: () -> Unit,
    onOpenWordGames: () -> Unit,
    onOpenMediaDetective: () -> Unit,
    onOpenMathSprint: () -> Unit,
    onOpenWordPacks: () -> Unit,
    onOpenAdaptiveQuiz: () -> Unit = {},
    onOpenMiTicha: () -> Unit,
    onOpenReading: (MoeStory) -> Unit,
    onOpenStickerBook: () -> Unit = {},
    onOpenWeeklyProgress: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val audio = LocalMoeAudio.current
    val activeChild = session.activeChild
    val activeProgress = session.activeProgress
    val activeBook = allStories.firstOrNull { it.id == activeProgress.currentReadingStoryId }
    val totalPages = allStories.sumOf { it.pages.size }.coerceAtLeast(1)
    val pagesRead = activeProgress.storyPageProgress.values.sum()
    val targetFraction = if (activeBook == null) {
        0.25f
    } else {
        (0.25f + (pagesRead.toFloat() / totalPages.toFloat()) * 0.75f).coerceIn(0.25f, 1f)
    }
    val progressFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 600),
        label = "child_home_progress",
    )

    var heroBurstKey by remember { mutableIntStateOf(0) }
    val heroTransition = rememberInfiniteTransition(label = "child_hero_motion")
    val heroZoom by heroTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "child_hero_zoom",
    )
    val heroPop = remember { Animatable(1f) }
    LaunchedEffect(heroBurstKey) {
        if (heroBurstKey > 0) {
            heroPop.snapTo(1.04f)
            heroPop.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            )
        }
    }

    LazyColumn(
        modifier = modifier.testTag("child_home_vertical_list"),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Surface(
                color = MoeNavy,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clickable(role = Role.Button) {
                        heroBurstKey++
                        audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                    }
                    .testTag("child_welcome_hero_card"),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_child_welcome_hero_1797506574543),
                        contentDescription = stringResource(R.string.child_welcome_title),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer {
                                val combined = heroZoom * heroPop.value
                                scaleX = combined
                                scaleY = combined
                            },
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MoeNavy.copy(alpha = 0.56f),
                                        MoeNavy.copy(alpha = 0.86f),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.child_welcome_title),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color.White,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            AnimatedStarCounterPill(
                                stars = activeProgress.gameStars,
                                label = stringResource(R.string.games_score_label, activeProgress.gameStars),
                                containerColor = Color.White.copy(alpha = 0.18f),
                                contentColor = Color.White,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val dailyGoal = (activeChild?.dailyMinutesGoal ?: 25) + activeProgress.dailyBonusMinutes
                        Text(
                            text = if (activeChild != null) {
                                "${activeChild.firstName} · Today: ${activeProgress.dailyMinutesUsed}/$dailyGoal min · ${activeProgress.streakDays.coerceAtLeast(1)}-day streak"
                            } else {
                                stringResource(R.string.child_welcome_subtitle)
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                            color = MoeTextMutedOnNavy,
                        )
                        Spacer(modifier = Modifier.height(22.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(9.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MoeProgressTrack.copy(alpha = 0.45f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressFraction)
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(MoeProgressGreen),
                            )
                        }
                    }
                    SparkleBurstOverlay(
                        triggerKey = heroBurstKey,
                        modifier = Modifier.matchParentSize(),
                    )
                }
            }
        }

        if (activeBook != null) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.section_continue_learning),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MoeInkDark,
                    )
                    Surface(
                        color = MoeTileSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("child_continue_reading_card"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MoeStoryCoverImage(
                                coverResId = activeBook.coverResId ?: R.drawable.img_ola_ball_1797478454164,
                                coverFilePath = activeBook.coverFilePath,
                                contentDescription = activeBook.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeBook.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = MoeInkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.continue_reading_subtitle),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = MoeInkMuted,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { onOpenReading(activeBook) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("child_home_continue_reading_button"),
                                ) {
                                    Text(
                                        text = stringResource(R.string.btn_continue_reading),
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Visual Sticker Book Preview Card
        item {
            val allStickers = MoeStickersCatalog.allStickers
            val unlockedIds = activeProgress.unlockedStickerIds
            val unlockedCount = allStickers.count { it.id in unlockedIds }
            val previewStickers = remember(unlockedIds) {
                val unlockedFirst = allStickers.filter { it.id in unlockedIds }
                val lockedNext = allStickers.filterNot { it.id in unlockedIds }
                (unlockedFirst + lockedNext).take(3)
            }
            Surface(
                onClick = onOpenStickerBook,
                color = MoeGoldSoft,
                border = BorderStroke(1.2.dp, MoeAmberAccent.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("child_home_sticker_book_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.sticker_tile_title),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = MoeNavy,
                        )
                        Text(
                            text = stringResource(R.string.sticker_tile_sub, unlockedCount, allStickers.size),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MoeAmberAccent,
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy((-8).dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        previewStickers.forEach { sticker ->
                            DieCutStickerBadge(
                                sticker = sticker,
                                unlocked = sticker.id in unlockedIds,
                                sizeDp = 48.dp,
                            )
                        }
                    }
                }
            }
        }

        // Daily Reading Streak Tracker Card (tapping opens Weekly Progress Graph sheet)
        item {
            val dailyGoal = (activeChild?.dailyMinutesGoal ?: 25) + activeProgress.dailyBonusMinutes
            ReadingStreakSummaryCard(
                progress = activeProgress,
                dailyGoalMinutes = dailyGoal,
                onClick = onOpenWeeklyProgress,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        // Explorer Level XP & Unlockable Achievement Badges
        item {
            ExplorerLevelAndBadgesCard(
                progress = activeProgress,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        // Personalized Adaptive Daily Learning Path
        item {
            val missionSteps = remember(activeChild, activeProgress, allStories) {
                MoeAdaptivePathEngine.buildDailyMission(
                    child = activeChild,
                    progress = activeProgress,
                    allStories = allStories,
                )
            }
            AdaptiveDailyPathCard(
                childFirstName = activeChild?.firstName ?: "Explorer",
                steps = missionSteps,
                onStepClick = { step ->
                    when (step.action) {
                        DailyMissionAction.OPEN_STORY -> {
                            val target = allStories.firstOrNull { it.id == step.targetStoryId }
                                ?: allStories.firstOrNull()
                            if (target != null) onOpenReading(target)
                        }
                        DailyMissionAction.OPEN_SPELLING_SPRINT -> onOpenWordGames()
                        DailyMissionAction.OPEN_MATH_SPRINT -> onOpenMathSprint()
                        DailyMissionAction.OPEN_MEDIA_DETECTIVE -> onOpenMediaDetective()
                        DailyMissionAction.OPEN_WORD_PACKS -> onOpenWordPacks()
                        DailyMissionAction.OPEN_MITICHA -> onOpenMiTicha()
                    }
                },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(
                        if (activeBook == null) {
                            R.string.section_start_learning
                        } else {
                            R.string.section_continue_learning
                        },
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MoeInkDark,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ChildLearningTile(
                        title = stringResource(R.string.tile_reading_corner),
                        subtitle = stringResource(R.string.tile_reading_corner_sub, allStories.size),
                        badgeColor = MoeTilePeach,
                        pictureId = "story",
                        icon = Icons.Rounded.MenuBook,
                        onClick = onOpenLibrary,
                        testTag = "tile_reading_corner",
                        modifier = Modifier.weight(1f),
                    )
                    ChildLearningTile(
                        title = stringResource(R.string.tile_word_games),
                        subtitle = stringResource(R.string.tile_word_games_sub),
                        badgeColor = MoeTileMint,
                        pictureId = "fun",
                        icon = Icons.Rounded.Extension,
                        onClick = onOpenWordGames,
                        testTag = "tile_word_games",
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ChildLearningTile(
                        title = stringResource(R.string.tile_media_detective),
                        subtitle = stringResource(R.string.tile_media_detective_sub, activeProgress.mediaLevel),
                        badgeColor = MoeTileSky,
                        pictureId = "bag",
                        icon = Icons.Rounded.Security,
                        onClick = onOpenMediaDetective,
                        testTag = "tile_media_detective",
                        modifier = Modifier.weight(1f),
                    )
                    ChildLearningTile(
                        title = stringResource(R.string.tile_ask_miticha),
                        subtitle = stringResource(R.string.tile_ask_miticha_sub),
                        badgeColor = MoeTileLavender,
                        pictureId = "friend",
                        icon = Icons.Rounded.AutoAwesome,
                        onClick = onOpenMiTicha,
                        testTag = "tile_ask_miticha",
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ChildLearningTile(
                        title = stringResource(R.string.tile_math_sprint),
                        subtitle = stringResource(R.string.tile_math_sprint_sub),
                        badgeColor = MoeTilePeach,
                        pictureId = "star",
                        icon = Icons.Rounded.Calculate,
                        onClick = onOpenMathSprint,
                        testTag = "tile_math_sprint",
                        modifier = Modifier.weight(1f),
                    )
                    ChildLearningTile(
                        title = stringResource(R.string.tile_word_packs),
                        subtitle = stringResource(
                            R.string.tile_word_packs_sub,
                            MoeLearningExtrasEngine.wordPacks.size,
                        ),
                        badgeColor = MoeTileMint,
                        pictureId = "book",
                        icon = Icons.Rounded.Style,
                        onClick = onOpenWordPacks,
                        testTag = "tile_word_packs",
                        modifier = Modifier.weight(1f),
                    )
                }

                val quizReadiness = remember(activeChild?.age, activeProgress.soloCheckRecentResults, activeProgress.soloCheckCurrentStreak) {
                    MoeAdaptiveQuizEngine.resolveSoloCheckReadiness(activeChild?.age, activeProgress)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ChildLearningTile(
                        title = stringResource(R.string.tile_adaptive_quiz),
                        subtitle = stringResource(
                            R.string.tile_adaptive_quiz_sub,
                            quizReadiness.badgeLabel,
                        ),
                        badgeColor = MoeTileLavender,
                        pictureId = "star",
                        icon = Icons.Rounded.Psychology,
                        onClick = onOpenAdaptiveQuiz,
                        testTag = "tile_adaptive_quiz",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.section_pick_story),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MoeInkDark,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("child_home_pick_story_row"),
                ) {
                    items(allStories, key = { it.id }) { story ->
                        PickStoryCard(
                            story = story,
                            onClick = { onOpenReading(story) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChildLearningTile(
    title: String,
    subtitle: String,
    badgeColor: Color,
    pictureId: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = MoeTileSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.testTag(testTag),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = badgeColor,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(44.dp),
                ) {
                    InteractiveWordPicture(
                        pictureId = pictureId,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(5.dp),
                    )
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MoeInkMuted.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MoeInkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                    color = MoeInkMuted,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MoeInkDark,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun PickStoryCard(
    story: MoeStory,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = MoeTileSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MoeNavy.copy(alpha = 0.55f)),
        modifier = Modifier
            .width(196.dp)
            .testTag("pick_story_${story.id}"),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            MoeStoryCoverImage(
                coverResId = story.coverResId ?: R.drawable.img_ola_ball_1797478454164,
                coverFilePath = story.coverFilePath,
                contentDescription = story.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = story.title,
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
