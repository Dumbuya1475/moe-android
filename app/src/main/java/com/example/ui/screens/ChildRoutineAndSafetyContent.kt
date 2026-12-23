package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreTime
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import java.util.Calendar
import java.util.Locale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import com.example.data.ChildProfile
import com.example.data.MoeUserSession
import com.example.ui.components.ChildAvatarThumbnail
import com.example.ui.components.ExplorerLevelAndBadgesCard
import com.example.ui.components.GoogleAccountSyncCard
import com.example.ui.components.WeeklyProgressGraphCard
import com.example.ui.components.WeeklyTeacherReportCard
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeBorderSubtle
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeMatchMint
import com.example.ui.theme.MoeMilPeach
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoePillGray
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeProgressTrack
import com.example.ui.theme.MoeTextMutedOnNavy

enum class RoutineTab {
    OVERVIEW,
    ANALYTICS,
    SETTING,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChildRoutineAndSafetyContent(
    children: List<ChildProfile>,
    session: MoeUserSession,
    focusedChildId: String?,
    onBackClick: () -> Unit,
    onAddChildClick: () -> Unit,
    onEditChild: (ChildProfile) -> Unit,
    onOpenChildMode: (String) -> Unit,
    onRemoveChild: (String) -> Unit,
    onUpdateRoutine: (
        childId: String,
        dailyMinutesGoal: Int,
        bedtimeLockEnabled: Boolean,
        offlineAutoDownloadEnabled: Boolean,
        autoReadAloudEnabled: Boolean,
        safeAiFilterEnabled: Boolean,
    ) -> Unit,
    onUpdateSensoryAudio: (soundEffects: Boolean, voicePrompts: Boolean) -> Unit = { _, _ -> },
    onOpenPinSettings: () -> Unit = {},
    onGrantExtraMinutes: (String) -> Unit = {},
    onPreviewBedtime: (String) -> Unit = {},
    onUpdateBedtimeWindow: (startHour: Int, endHour: Int) -> Unit = { _, _ -> },
    signedInEmail: String? = null,
    signedInName: String? = null,
    isCloudSyncing: Boolean = false,
    cloudSyncMessage: String? = null,
    onCloudAuthChanged: () -> Unit = {},
    onBackupNow: () -> Unit = {},
    onRestoreBackup: () -> Unit = {},
    onOpenContentStudio: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val audio = LocalMoeAudio.current
    var activeTab by rememberSaveable { mutableStateOf(RoutineTab.OVERVIEW) }

    if (children.isEmpty()) {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    text = stringResource(R.string.routine_screen_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MoeInkDark,
                )
            }
            item {
                Surface(
                    color = MoeLavenderChip.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.People,
                            contentDescription = null,
                            tint = MoeNavy,
                            modifier = Modifier.size(38.dp),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.profiles_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MoeInkDark,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.profiles_empty_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MoeInkMuted,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onAddChildClick,
                            colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("profiles_tab_add_child_button"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_add_child), color = Color.White)
                        }
                    }
                }
            }
            item {
                GoogleAccountSyncCard(
                    signedInEmail = signedInEmail,
                    signedInName = signedInName,
                    isSyncing = isCloudSyncing,
                    syncMessage = cloudSyncMessage,
                    onAuthChanged = onCloudAuthChanged,
                    onBackupNow = onBackupNow,
                    onRestoreBackup = onRestoreBackup,
                )
            }
            item {
                Button(
                    onClick = onOpenContentStudio,
                    colors = ButtonDefaults.buttonColors(containerColor = MoeNavy),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("empty_open_studio_btn"),
                ) {
                    Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.studio_open_btn), color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    val initialPage = remember(children, focusedChildId) {
        val idx = children.indexOfFirst { it.id == focusedChildId }
        if (idx >= 0) idx else 0
    }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { children.size },
    )
    LaunchedEffect(focusedChildId, children.size) {
        val target = children.indexOfFirst { it.id == focusedChildId }
        if (target >= 0 && target != pagerState.currentPage) {
            pagerState.animateScrollToPage(target)
        }
    }

    val currentChild = children[pagerState.currentPage.coerceIn(0, children.lastIndex)]
    val childProgress = session.progressForChild(currentChild.id)

    var draftDailyMinutes by remember(currentChild.id, currentChild.dailyMinutesGoal) {
        mutableIntStateOf(currentChild.dailyMinutesGoal)
    }
    var draftBedtimeLock by remember(currentChild.id, currentChild.bedtimeLockEnabled) {
        mutableStateOf(currentChild.bedtimeLockEnabled)
    }
    var draftOfflineDownload by remember(currentChild.id, currentChild.offlineAutoDownloadEnabled) {
        mutableStateOf(currentChild.offlineAutoDownloadEnabled)
    }
    var draftAutoRead by remember(currentChild.id, currentChild.autoReadAloudEnabled) {
        mutableStateOf(currentChild.autoReadAloudEnabled)
    }
    var draftSafeAi by remember(currentChild.id, currentChild.safeAiFilterEnabled) {
        mutableStateOf(currentChild.safeAiFilterEnabled)
    }
    var draftSoundEffects by remember(session.soundEffectsEnabled) {
        mutableStateOf(session.soundEffectsEnabled)
    }
    var draftVoicePrompts by remember(session.voicePromptsEnabled) {
        mutableStateOf(session.voicePromptsEnabled)
    }
    var showSavedBanner by remember(currentChild.id) { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("routine_list"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.routine_screen_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MoeInkDark,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    onClick = onAddChildClick,
                    color = MoeLavenderChip,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("profiles_tab_add_child_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = MoeInkDark, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.action_add_child),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = MoeInkDark,
                        )
                    }
                }
            }
        }

        // Horizontal swipeable Child Profile Carousel
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                HorizontalPager(
                    state = pagerState,
                    pageSpacing = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("routine_child_pager"),
                ) { page ->
                    val child = children[page]
                    RoutineNavyChildCard(
                        child = child,
                        onEditClick = { onEditChild(child) },
                        onOpenChildMode = { onOpenChildMode(child.id) },
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val dotCount = children.size.coerceAtLeast(1)
                    repeat(dotCount) { idx ->
                        val active = idx == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .size(if (active) 10.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (active) MoeAmberAccent else MoeLavenderChip),
                        )
                    }
                }
            }
        }

        // 3-Segment Tabs: Overview | Analytics | Setting
        item {
            Surface(
                color = MoeLavenderChip,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    RoutineTabPill(
                        label = stringResource(R.string.tab_overview),
                        selected = activeTab == RoutineTab.OVERVIEW,
                        onClick = {
                            audio.playEffect(SoundEffectType.TAP_POP)
                            activeTab = RoutineTab.OVERVIEW
                        },
                        testTag = "routine_tab_overview",
                        modifier = Modifier.weight(1f),
                    )
                    RoutineTabPill(
                        label = stringResource(R.string.tab_analytics),
                        selected = activeTab == RoutineTab.ANALYTICS,
                        onClick = {
                            audio.playEffect(SoundEffectType.TAP_POP)
                            activeTab = RoutineTab.ANALYTICS
                        },
                        testTag = "routine_tab_analytics",
                        modifier = Modifier.weight(1f),
                    )
                    RoutineTabPill(
                        label = stringResource(R.string.tab_setting),
                        selected = activeTab == RoutineTab.SETTING,
                        onClick = {
                            audio.playEffect(SoundEffectType.TAP_POP)
                            activeTab = RoutineTab.SETTING
                        },
                        testTag = "routine_tab_setting",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        when (activeTab) {
            RoutineTab.OVERVIEW -> {
                item {
                    val storiesStarted = childProgress.storyPageProgress.size
                    val goalTotal = currentChild.dailyMinutesGoal + childProgress.dailyBonusMinutes
                    val todayText = "${childProgress.dailyMinutesUsed}/${goalTotal}m"
                    val knownCount = childProgress.knownReadingWords.size
                    val trickyCount = childProgress.practiceSpellingWords.size

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = stringResource(R.string.analytics_child_badge, currentChild.firstName),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MoeInkDark,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OverviewMetricCard(
                                metric = todayText,
                                label = stringResource(R.string.stat_avg_time_label),
                                icon = Icons.Rounded.Schedule,
                                modifier = Modifier.weight(1f),
                            )
                            OverviewMetricCard(
                                metric = storiesStarted.toString(),
                                label = stringResource(R.string.stat_books_completed_label),
                                icon = Icons.Rounded.AutoStories,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OverviewMetricCard(
                                metric = knownCount.toString(),
                                label = stringResource(R.string.stat_known_words_label),
                                icon = Icons.Rounded.CheckCircle,
                                modifier = Modifier.weight(1f),
                            )
                            OverviewMetricCard(
                                metric = trickyCount.toString(),
                                label = stringResource(R.string.stat_tricky_words_label),
                                icon = Icons.Rounded.Spellcheck,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OverviewMetricCard(
                                metric = childProgress.gameStars.toString(),
                                label = stringResource(R.string.stat_points_label),
                                icon = Icons.Rounded.Star,
                                modifier = Modifier.weight(1f),
                            )
                            OverviewMetricCard(
                                metric = "${childProgress.streakDays.coerceAtLeast(0)}d",
                                label = stringResource(R.string.stat_streak_label),
                                icon = Icons.Rounded.LocalFireDepartment,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onOpenChildMode(currentChild.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("routine_open_child_mode_button"),
                        ) {
                            Icon(Icons.Rounded.ChildCare, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.action_open_child_view),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        OutlinedButton(
                            onClick = { onRemoveChild(currentChild.id) },
                            border = BorderStroke(1.dp, MoeBorderSubtle),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("routine_remove_child_button"),
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = MoeInkMuted, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_delete_profile), color = MoeInkMuted)
                        }
                    }
                }
            }

            RoutineTab.ANALYTICS -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = stringResource(R.string.analytics_child_badge, currentChild.name),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MoeInkDark,
                        )

                        WeeklyProgressGraphCard(
                            progress = childProgress,
                            dailyGoalMinutes = currentChild.dailyMinutesGoal + childProgress.dailyBonusMinutes,
                        )

                        ExplorerLevelAndBadgesCard(progress = childProgress)

                        val mathPct = if (childProgress.mathAttemptCount > 0) {
                            childProgress.mathCorrectCount.toFloat() / childProgress.mathAttemptCount.toFloat()
                        } else {
                            0f
                        }
                        val detectivePct = if (childProgress.detectiveAttemptCount > 0) {
                            childProgress.detectiveCorrectCount.toFloat() / childProgress.detectiveAttemptCount.toFloat()
                        } else {
                            0f
                        }

                        AnalyticsSkillBarCard(
                            title = stringResource(R.string.analytics_reading_fluency),
                            progress = (childProgress.storyPageProgress.size * 0.2f + childProgress.knownReadingWords.size * 0.03f).coerceIn(0.05f, 1f),
                            accentColor = MoeAmberAccent,
                        )
                        AnalyticsSkillBarCard(
                            title = stringResource(R.string.analytics_krio_vocab),
                            progress = (childProgress.gameStars * 0.08f).coerceIn(0.05f, 1f),
                            accentColor = MoeProgressGreen,
                        )
                        AnalyticsSkillBarCard(
                            title = stringResource(R.string.analytics_math_accuracy),
                            progress = mathPct.coerceIn(0f, 1f),
                            accentColor = MoeAmberAccent,
                        )
                        AnalyticsSkillBarCard(
                            title = stringResource(R.string.analytics_detective_accuracy),
                            progress = detectivePct.coerceIn(0f, 1f),
                            accentColor = MoeNavy,
                        )

                        // Known reading words chip shelf
                        Surface(
                            color = MoeMatchMint.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MoeProgressGreen.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("analytics_known_words_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.analytics_known_words_title, childProgress.knownReadingWords.size),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MoeInkDark,
                                )
                                if (childProgress.knownReadingWords.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.analytics_known_words_empty),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MoeInkMuted,
                                    )
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        childProgress.knownReadingWords.sorted().take(24).forEach { word ->
                                            Surface(
                                                color = Color.White,
                                                shape = RoundedCornerShape(50),
                                            ) {
                                                Text(
                                                    text = word,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MoeInkDark,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Tricky spelling words chip shelf
                        Surface(
                            color = MoeMilPeach.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MoeAmberAccent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("analytics_tricky_words_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.analytics_tricky_words_title, childProgress.practiceSpellingWords.size),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MoeInkDark,
                                )
                                if (childProgress.practiceSpellingWords.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.analytics_tricky_words_empty),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MoeInkMuted,
                                    )
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        childProgress.practiceSpellingWords.sorted().take(24).forEach { word ->
                                            Surface(
                                                color = Color.White,
                                                shape = RoundedCornerShape(50),
                                            ) {
                                                Text(
                                                    text = word,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MoeNavy,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        WeeklyTeacherReportCard(
                            child = currentChild,
                            progress = childProgress,
                        )
                    }
                }
            }

            RoutineTab.SETTING -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.setting_daily_pace_title),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MoeInkDark,
                        )

                        DailyPaceOptionCard(
                            title = stringResource(R.string.pace_15_title),
                            subtitle = stringResource(R.string.pace_15_sub),
                            badge = stringResource(R.string.pace_light_badge),
                            badgeBg = MoePillGray,
                            badgeFg = MoeInkDark,
                            cardBg = MoeLavenderChip,
                            selected = draftDailyMinutes == 15,
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                draftDailyMinutes = 15
                                showSavedBanner = false
                            },
                            testTag = "pace_option_15",
                        )

                        DailyPaceOptionCard(
                            title = stringResource(R.string.pace_25_title),
                            subtitle = stringResource(R.string.pace_25_sub),
                            badge = stringResource(R.string.pace_recommended_badge),
                            badgeBg = MoeAmberAccent,
                            badgeFg = Color.White,
                            cardBg = MoeMilPeach.copy(alpha = 0.45f),
                            selected = draftDailyMinutes == 25,
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                draftDailyMinutes = 25
                                showSavedBanner = false
                            },
                            testTag = "pace_option_25",
                        )

                        DailyPaceOptionCard(
                            title = stringResource(R.string.pace_45_title),
                            subtitle = stringResource(R.string.pace_45_sub),
                            badge = stringResource(R.string.pace_intensive_badge),
                            badgeBg = MoePillGray,
                            badgeFg = MoeInkDark,
                            cardBg = MoeLavenderChip,
                            selected = draftDailyMinutes == 45,
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                draftDailyMinutes = 45
                                showSavedBanner = false
                            },
                            testTag = "pace_option_45",
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.setting_safety_controls_title),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MoeInkDark,
                        )

                        SafetySwitchCard(
                            icon = Icons.Rounded.Bedtime,
                            title = stringResource(R.string.safety_bedtime_title),
                            subtitle = stringResource(R.string.safety_bedtime_sub),
                            checked = draftBedtimeLock,
                            onCheckedChange = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                draftBedtimeLock = it
                                showSavedBanner = false
                            },
                            testTag = "safety_switch_bedtime",
                        )
                        if (draftBedtimeLock) {
                            Surface(
                                color = MoeLavenderChip.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("setting_bedtime_hours_card"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.setting_bedtime_window_label,
                                            BedtimeClockHelper.formatHourLabel(session.bedtimeStartHour),
                                            BedtimeClockHelper.formatHourLabel(session.bedtimeEndHour),
                                        ),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MoeNavy,
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                val nextStart = if (session.bedtimeStartHour >= 23) 18 else session.bedtimeStartHour + 1
                                                onUpdateBedtimeWindow(nextStart, session.bedtimeEndHour)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("bedtime_start_cycle_btn"),
                                        ) {
                                            Text(
                                                text = "Start: ${BedtimeClockHelper.formatHourLabel(session.bedtimeStartHour)}",
                                                color = MoeNavy,
                                                maxLines = 1,
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val nextEnd = if (session.bedtimeEndHour >= 9) 5 else session.bedtimeEndHour + 1
                                                onUpdateBedtimeWindow(session.bedtimeStartHour, nextEnd)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("bedtime_end_cycle_btn"),
                                        ) {
                                            Text(
                                                text = "Wake: ${BedtimeClockHelper.formatHourLabel(session.bedtimeEndHour)}",
                                                color = MoeNavy,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        SafetySwitchCard(
                            icon = Icons.Rounded.CloudDownload,
                            title = stringResource(R.string.safety_offline_title),
                            subtitle = stringResource(R.string.safety_offline_sub),
                            checked = draftOfflineDownload,
                            onCheckedChange = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                draftOfflineDownload = it
                                showSavedBanner = false
                            },
                            testTag = "safety_switch_offline",
                        )
                        SafetySwitchCard(
                            icon = Icons.Rounded.RecordVoiceOver,
                            title = stringResource(R.string.safety_autoread_title),
                            subtitle = stringResource(R.string.safety_autoread_sub),
                            checked = draftAutoRead,
                            onCheckedChange = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                draftAutoRead = it
                                showSavedBanner = false
                            },
                            testTag = "safety_switch_autoread",
                        )
                        SafetySwitchCard(
                            icon = Icons.Rounded.Shield,
                            title = stringResource(R.string.safety_ai_filter_title),
                            subtitle = stringResource(R.string.safety_ai_filter_sub),
                            checked = draftSafeAi,
                            onCheckedChange = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                draftSafeAi = it
                                showSavedBanner = false
                            },
                            testTag = "safety_switch_safe_ai",
                        )
                        SafetySwitchCard(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            title = stringResource(R.string.safety_sfx_title),
                            subtitle = stringResource(R.string.safety_sfx_sub),
                            checked = draftSoundEffects,
                            onCheckedChange = {
                                draftSoundEffects = it
                                showSavedBanner = false
                                onUpdateSensoryAudio(it, draftVoicePrompts)
                                if (it) audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                            },
                            testTag = "safety_switch_sfx",
                        )
                        SafetySwitchCard(
                            icon = Icons.Rounded.GraphicEq,
                            title = stringResource(R.string.safety_voice_prompts_title),
                            subtitle = stringResource(R.string.safety_voice_prompts_sub),
                            checked = draftVoicePrompts,
                            onCheckedChange = {
                                draftVoicePrompts = it
                                showSavedBanner = false
                                onUpdateSensoryAudio(draftSoundEffects, it)
                                audio.playEffect(SoundEffectType.TAP_POP)
                                if (it) {
                                    audio.speakPrompt("Voice prompts are on!")
                                } else {
                                    audio.stopVoice()
                                }
                            },
                            testTag = "safety_switch_voice_prompts",
                        )

                        // Parent 4-digit PIN lock card
                        Surface(
                            color = MoeLavenderChip,
                            shape = RoundedCornerShape(16.dp),
                            border = if (session.parentPin != null) BorderStroke(1.5.dp, MoeProgressGreen) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("setting_parent_pin_card"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    color = Color(0xFFD9D9D9),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.size(42.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.setting_pin_title),
                                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                                        color = MoeInkDark,
                                    )
                                    Text(
                                        text = stringResource(
                                            if (session.parentPin != null) R.string.setting_pin_enabled_sub else R.string.setting_pin_disabled_sub,
                                        ),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                        color = MoeInkMuted,
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        audio.playEffect(SoundEffectType.TAP_POP)
                                        onOpenPinSettings()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MoeNavy),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("setting_pin_action_button"),
                                ) {
                                    Text(
                                        text = stringResource(
                                            if (session.parentPin != null) R.string.setting_pin_btn_change else R.string.setting_pin_btn_set,
                                        ),
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    )
                                }
                            }
                        }

                        // Optional Google Sign-In & Cloud Backup Card
                        GoogleAccountSyncCard(
                            signedInEmail = signedInEmail,
                            signedInName = signedInName,
                            isSyncing = isCloudSyncing,
                            syncMessage = cloudSyncMessage,
                            onAuthChanged = onCloudAuthChanged,
                            onBackupNow = onBackupNow,
                            onRestoreBackup = onRestoreBackup,
                        )

                        // Family Content Studio Launcher (Custom Stories, Word Lists & Offline Story Audio)
                        Button(
                            onClick = onOpenContentStudio,
                            colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("setting_open_studio_btn"),
                        ) {
                            Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.studio_open_btn),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        // Bedtime timer quick controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                    onGrantExtraMinutes(currentChild.id)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("setting_add_bonus_time_button"),
                            ) {
                                Icon(Icons.Rounded.MoreTime, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.setting_add_bonus_time_btn),
                                    color = MoeNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    audio.playEffect(SoundEffectType.BOOK_OPEN)
                                    onPreviewBedtime(currentChild.id)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("setting_preview_bedtime_button"),
                            ) {
                                Icon(Icons.Rounded.Visibility, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.setting_bedtime_preview_btn),
                                    color = MoeNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        AnimatedVisibility(visible = showSavedBanner) {
                            Surface(
                                color = MoeMatchMint.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MoeProgressGreen)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.routine_saved_feedback),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MoeInkDark,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                onClick = onBackClick,
                                color = MoeLavenderChip,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("routine_bottom_back_button"),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_back),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MoeInkDark,
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    onUpdateRoutine(
                                        currentChild.id,
                                        draftDailyMinutes,
                                        draftBedtimeLock,
                                        draftOfflineDownload,
                                        draftAutoRead,
                                        draftSafeAi,
                                    )
                                    onUpdateSensoryAudio(draftSoundEffects, draftVoicePrompts)
                                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                    showSavedBanner = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("routine_update_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.btn_update),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineNavyChildCard(
    child: ChildProfile,
    onEditClick: () -> Unit,
    onOpenChildMode: () -> Unit,
) {
    Surface(
        onClick = onOpenChildMode,
        color = MoeNavy,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("routine_child_card_${child.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(70.dp),
                ) {
                    if (!child.avatarFilePath.isNullOrBlank()) {
                        ChildAvatarThumbnail(
                            name = child.name,
                            avatarFilePath = child.avatarFilePath,
                            cornerRadius = 14.dp,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.hero_miticha_pals),
                            contentDescription = stringResource(R.string.cd_child_avatar, child.name),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = child.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            R.string.add_child_preview_meta,
                            child.age,
                            child.classLevel,
                        ),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                        color = MoeTextMutedOnNavy,
                    )
                }
            }

            Surface(
                onClick = onEditClick,
                color = MoeAmberAccent,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .heightIn(min = 48.dp)
                    .padding(top = 18.dp)
                    .testTag("routine_edit_child_${child.id}"),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.action_edit),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun RoutineTabPill(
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
private fun OverviewMetricCard(
    metric: String,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MoeLavenderChip,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.size(30.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MoeNavy,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = metric,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = MoeInkDark,
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = MoeInkMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AnalyticsSkillBarCard(
    title: String,
    progress: Float,
    accentColor: Color,
) {
    Surface(
        color = MoeLavenderChip,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MoeInkDark,
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MoeNavy,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = accentColor,
                trackColor = MoeProgressTrack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
            )
        }
    }
}

@Composable
private fun DailyPaceOptionCard(
    title: String,
    subtitle: String,
    badge: String,
    badgeBg: Color,
    badgeFg: Color,
    cardBg: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        color = cardBg,
        shape = RoundedCornerShape(16.dp),
        border = if (selected) BorderStroke(2.dp, MoeMatchMint) else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = Color(0xFFD9D9D9),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MoeInkDark,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MoeInkDark,
                    )
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MoeInkMuted,
                )
            }
        }
    }
}

@Composable
private fun SafetySwitchCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Surface(
        onClick = { onCheckedChange(!checked) },
        color = MoeLavenderChip,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = Color(0xFFD9D9D9),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MoeInkDark,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MoeInkDark,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MoeInkMuted,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = MoeProgressGreen,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = MoePillGray,
                    uncheckedBorderColor = Color.Transparent,
                ),
            )
        }
    }
}
