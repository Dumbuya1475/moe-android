package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.audio.SoundEffectType
import com.example.data.ChildProgress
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
import com.example.ui.theme.MoePageBadgeBlue
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeProgressTrack
import com.example.ui.theme.MoeTeal
import java.util.Calendar
import java.util.Locale
import kotlin.math.max
import kotlin.math.sin

data class WeeklyHabitDay(
    val dayKey: String,
    val shortLabel: String,
    val singleLetter: String,
    val isToday: Boolean,
    val isActive: Boolean,
    val minutes: Int,
    val activities: Int,
)

enum class WeeklyGraphMetric {
    MINUTES,
    ACTIVITIES,
}

/**
 * Builds the last 7 calendar days ending today using exact per-child offline data.
 */
fun buildLastSevenHabitDays(progress: ChildProgress): List<WeeklyHabitDay> {
    val todayCal = Calendar.getInstance()
    val todayKey = formatDayKey(todayCal)
    val startCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -6) }
    return List(7) {
        val key = formatDayKey(startCal)
        val shortLabel = startCal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.getDefault()) ?: "Day"
        val singleLetter = shortLabel.take(1).uppercase(Locale.getDefault())
        val isToday = key == todayKey
        val recordedMins = progress.dailyMinutesByDay[key]
            ?: if (isToday) progress.dailyMinutesUsed else 0
        val recordedActs = progress.dailyActivityByDay[key] ?: 0
        val isActive = key in progress.activeDaysHistory || recordedMins > 0 || recordedActs > 0
        val item = WeeklyHabitDay(
            dayKey = key,
            shortLabel = shortLabel,
            singleLetter = singleLetter,
            isToday = isToday,
            isActive = isActive,
            minutes = recordedMins.coerceAtLeast(0),
            activities = recordedActs.coerceAtLeast(0),
        )
        startCal.add(Calendar.DAY_OF_YEAR, 1)
        item
    }
}

private fun formatDayKey(cal: Calendar): String = String.format(
    Locale.US,
    "%04d-%02d-%02d",
    cal.get(Calendar.YEAR),
    cal.get(Calendar.MONTH) + 1,
    cal.get(Calendar.DAY_OF_MONTH),
)

private fun todayAndYesterdayKeys(): Pair<String, String> {
    val todayCal = Calendar.getInstance()
    val today = formatDayKey(todayCal)
    todayCal.add(Calendar.DAY_OF_YEAR, -1)
    val yesterday = formatDayKey(todayCal)
    return today to yesterday
}

/**
 * Compact, tactile flame icon animated via Compose Canvas that glows brightly when active
 * and sits gently muted when the child hasn't started today's streak yet.
 */
@Composable
fun AnimatedStreakFlame(
    isLit: Boolean,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 44.dp,
) {
    val transition = rememberInfiniteTransition(label = "streak_flame")
    val flicker by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "flame_flicker",
    )

    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val sway = if (isLit) sin(flicker * Math.PI.toFloat()) * w * 0.03f else 0f
        val stretch = if (isLit) 1f + flicker * 0.06f else 1f

        if (isLit) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(MoeAmberAccent.copy(alpha = 0.36f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.58f),
                    radius = w * 0.52f,
                ),
                radius = w * 0.52f,
                center = Offset(w * 0.5f, h * 0.58f),
            )
        }

        val outerFlame = Path().apply {
            moveTo(w * 0.5f + sway, h * (0.10f / stretch))
            cubicTo(
                w * 0.78f, h * 0.36f,
                w * 0.88f, h * 0.64f,
                w * 0.50f, h * 0.90f,
            )
            cubicTo(
                w * 0.12f, h * 0.64f,
                w * 0.22f, h * 0.36f,
                w * 0.5f + sway, h * (0.10f / stretch),
            )
            close()
        }
        drawPath(
            path = outerFlame,
            brush = if (isLit) {
                Brush.verticalGradient(listOf(MoeCoral, MoeAmberAccent))
            } else {
                Brush.verticalGradient(listOf(Color(0xFFCBD5E1), Color(0xFF94A3B8)))
            },
        )

        val innerFlame = Path().apply {
            moveTo(w * 0.5f - sway * 0.5f, h * 0.36f)
            cubicTo(
                w * 0.68f, h * 0.52f,
                w * 0.72f, h * 0.74f,
                w * 0.50f, h * 0.86f,
            )
            cubicTo(
                w * 0.28f, h * 0.74f,
                w * 0.32f, h * 0.52f,
                w * 0.5f - sway * 0.5f, h * 0.36f,
            )
            close()
        }
        drawPath(
            path = innerFlame,
            color = if (isLit) MoeGold else Color(0xFFE2E8F0),
        )
    }
}

/**
 * Playful daily streak summary card for Child Home showing the flame counter,
 * best streak badge, and 7-day dot tracker. Tapping opens the interactive weekly chart sheet.
 */
@Composable
fun ReadingStreakSummaryCard(
    progress: ChildProgress,
    dailyGoalMinutes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (todayKey, yesterdayKey) = remember { todayAndYesterdayKeys() }
    val streakDays = progress.effectiveStreakDays(todayKey, yesterdayKey)
    val bestStreak = maxOf(progress.bestStreakDays, streakDays)
    val days = remember(progress, todayKey) { buildLastSevenHabitDays(progress) }
    val activeCount = days.count { it.isActive }
    val isLitToday = days.lastOrNull()?.isActive == true

    Surface(
        onClick = onClick,
        color = MoePageBadgeBlue.copy(alpha = 0.45f),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (isLitToday) MoeProgressGreen.copy(alpha = 0.55f) else MoeBorderSubtle,
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("child_home_streak_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    color = Color.White,
                    shape = CircleShape,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(50.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AnimatedStreakFlame(isLit = streakDays > 0, sizeDp = 36.dp)
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (streakDays == 1) {
                                stringResource(R.string.streak_day_single)
                            } else {
                                stringResource(R.string.streak_days_plural, streakDays)
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = MoeNavy,
                            modifier = Modifier.testTag("streak_days_label"),
                        )
                        if (bestStreak > 0) {
                            Surface(
                                color = MoeGoldSoft,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = stringResource(R.string.streak_best_badge, bestStreak),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MoeAmberAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = if (isLitToday) {
                            stringResource(R.string.streak_active_today_msg, activeCount)
                        } else {
                            stringResource(R.string.streak_encourage_msg, dailyGoalMinutes)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MoeInkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.streak_open_graph_cd),
                    tint = MoeNavy,
                )
            }

            // 7-day check strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                days.forEach { day ->
                    StreakDayDot(day = day)
                }
            }
        }
    }
}

@Composable
private fun StreakDayDot(day: WeeklyHabitDay) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        val bgColor = when {
            day.isActive -> MoeProgressGreen
            day.isToday -> Color.White
            else -> Color.White.copy(alpha = 0.72f)
        }
        val borderColor = when {
            day.isToday && day.isActive -> MoeGold
            day.isToday -> MoeAmberAccent
            day.isActive -> MoeProgressGreen
            else -> MoeBorderSubtle
        }
        Surface(
            color = bgColor,
            border = BorderStroke(if (day.isToday) 2.dp else 1.dp, borderColor),
            shape = CircleShape,
            modifier = Modifier.size(30.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (day.isActive) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                } else {
                    Text(
                        text = day.singleLetter,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (day.isToday) FontWeight.ExtraBold else FontWeight.Medium,
                        ),
                        color = if (day.isToday) MoeAmberAccent else MoeInkMuted,
                    )
                }
            }
        }
        Text(
            text = if (day.isToday) stringResource(R.string.streak_today_short) else day.shortLabel.take(2),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (day.isToday) MoeNavy else MoeInkMuted,
        )
    }
}

/**
 * Interactive 7-day progress bar graph showing real offline Minutes or Activities
 * per child profile, with animated growing bars, a daily goal line, and tap-to-inspect details.
 */
@Composable
fun WeeklyProgressGraphCard(
    progress: ChildProgress,
    dailyGoalMinutes: Int,
    modifier: Modifier = Modifier,
    title: String? = null,
) {
    val audio = LocalMoeAudio.current
    val days = remember(progress) { buildLastSevenHabitDays(progress) }
    val hasMinutes = days.any { it.minutes > 0 }
    var metric by remember(progress.dailyMinutesByDay.size, progress.dailyActivityByDay.size) {
        mutableStateOf(if (hasMinutes) WeeklyGraphMetric.MINUTES else WeeklyGraphMetric.ACTIVITIES)
    }
    var selectedIndex by remember { mutableIntStateOf(days.lastIndex) }

    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(metric, progress.dailyMinutesByDay, progress.dailyActivityByDay) {
        animProgress.snapTo(0f)
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        )
    }

    val safeGoal = dailyGoalMinutes.coerceAtLeast(5)
    val values = days.map { day ->
        if (metric == WeeklyGraphMetric.MINUTES) day.minutes else day.activities
    }
    val maxVal = max(
        if (metric == WeeklyGraphMetric.MINUTES) safeGoal else 5,
        values.maxOrNull() ?: 0,
    ).coerceAtLeast(1)
    val weeklyTotal = values.sum()
    val activeDaysCount = days.count { it.isActive }
    val bestDay = days.maxByOrNull { if (metric == WeeklyGraphMetric.MINUTES) it.minutes else it.activities }
    val selectedDay = days[selectedIndex.coerceIn(0, days.lastIndex)]

    Surface(
        color = Color.White,
        border = BorderStroke(1.dp, MoeBorderSubtle),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("weekly_progress_graph_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title ?: stringResource(R.string.weekly_graph_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = MoeNavy,
                    modifier = Modifier.weight(1f),
                )
            }

            // Metric switcher pills (Minutes vs Activities)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricTogglePill(
                    label = stringResource(R.string.weekly_metric_minutes),
                    selected = metric == WeeklyGraphMetric.MINUTES,
                    onClick = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        metric = WeeklyGraphMetric.MINUTES
                    },
                    testTag = "weekly_metric_minutes",
                    modifier = Modifier.weight(1f),
                )
                MetricTogglePill(
                    label = stringResource(R.string.weekly_metric_activities),
                    selected = metric == WeeklyGraphMetric.ACTIVITIES,
                    onClick = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        metric = WeeklyGraphMetric.ACTIVITIES
                    },
                    testTag = "weekly_metric_activities",
                    modifier = Modifier.weight(1f),
                )
            }

            // Animated rounded bar chart + clickable day columns
            val chartHeight = 144.dp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chartHeight + 36.dp),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(chartHeight)
                        .padding(horizontal = 4.dp),
                ) {
                    val topPad = 20.dp.toPx()
                    val usableH = (size.height - topPad).coerceAtLeast(1f)
                    val colCount = days.size
                    val slotW = size.width / colCount
                    val barW = (slotW * 0.56f).coerceAtMost(32.dp.toPx())

                    // Subtle baseline
                    drawLine(
                        color = MoeBorderSubtle,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.5.dp.toPx(),
                    )

                    // Goal dashed line for Minutes view
                    if (metric == WeeklyGraphMetric.MINUTES) {
                        val goalFraction = (safeGoal.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                        val goalY = size.height - usableH * goalFraction
                        drawLine(
                            color = MoeAmberAccent.copy(alpha = 0.72f),
                            start = Offset(0f, goalY),
                            end = Offset(size.width, goalY),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                        )
                    }

                    days.forEachIndexed { idx, day ->
                        val v = if (metric == WeeklyGraphMetric.MINUTES) day.minutes else day.activities
                        val fraction = (v.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) * animProgress.value
                        val cx = slotW * idx + slotW * 0.5f
                        val left = cx - barW * 0.5f

                        // Soft track behind each bar
                        drawRoundRect(
                            color = if (idx == selectedIndex) MoeLavenderChip else MoeProgressTrack.copy(alpha = 0.55f),
                            topLeft = Offset(left, topPad),
                            size = Size(barW, usableH),
                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                        )

                        if (v > 0) {
                            val barH = (usableH * fraction).coerceAtLeast(8.dp.toPx())
                            val barTop = size.height - barH
                            val hitGoal = metric == WeeklyGraphMetric.MINUTES && day.minutes >= safeGoal
                            val topColor = when {
                                hitGoal -> MoeProgressGreen
                                metric == WeeklyGraphMetric.MINUTES -> MoeAmberAccent
                                else -> MoeTeal
                            }
                            val bottomColor = when {
                                hitGoal -> MoeMatchMint
                                metric == WeeklyGraphMetric.MINUTES -> MoeGold
                                else -> MoeNavy.copy(alpha = 0.85f)
                            }
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(topColor, bottomColor),
                                    startY = barTop,
                                    endY = size.height,
                                ),
                                topLeft = Offset(left, barTop),
                                size = Size(barW, barH),
                                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                            )

                            if (hitGoal) {
                                drawGoalStar(
                                    center = Offset(cx, (barTop - 10.dp.toPx()).coerceAtLeast(8.dp.toPx())),
                                    radius = 5.5.dp.toPx(),
                                    color = MoeGold,
                                )
                            }
                        }
                    }
                }

                // Tappable day hit columns + labels underneath
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    days.forEachIndexed { idx, day ->
                        val isSelected = idx == selectedIndex
                        val v = if (metric == WeeklyGraphMetric.MINUTES) day.minutes else day.activities
                        val desc = if (metric == WeeklyGraphMetric.MINUTES) {
                            "${day.shortLabel}: $v minutes"
                        } else {
                            "${day.shortLabel}: $v activities"
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(chartHeight + 36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .semantics { contentDescription = desc }
                                .clickable(role = Role.Button) {
                                    selectedIndex = idx
                                    audio.playEffect(SoundEffectType.TAP_POP)
                                }
                                .testTag("weekly_bar_day_$idx"),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(bottom = 4.dp),
                            ) {
                                Text(
                                    text = if (day.isToday) stringResource(R.string.streak_today_short) else day.shortLabel.take(3),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected || day.isToday) FontWeight.ExtraBold else FontWeight.Medium,
                                        fontSize = 11.sp,
                                    ),
                                    color = when {
                                        isSelected -> MoeNavy
                                        day.isToday -> MoeAmberAccent
                                        else -> MoeInkMuted
                                    },
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // Selected day detail banner
            val selectedVal = if (metric == WeeklyGraphMetric.MINUTES) selectedDay.minutes else selectedDay.activities
            val goalHit = metric == WeeklyGraphMetric.MINUTES && selectedDay.minutes >= safeGoal
            Surface(
                color = if (goalHit) MoeMatchMint.copy(alpha = 0.25f) else MoeLavenderChip.copy(alpha = 0.72f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("weekly_selected_day_banner"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (goalHit) Icons.Rounded.Star else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (goalHit) MoeProgressGreen else MoeAmberAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = when {
                            selectedVal == 0 -> stringResource(
                                R.string.weekly_day_empty_hint,
                                if (selectedDay.isToday) "Today" else selectedDay.shortLabel,
                            )
                            metric == WeeklyGraphMetric.MINUTES && goalHit -> stringResource(
                                R.string.weekly_day_goal_hit,
                                if (selectedDay.isToday) "Today" else selectedDay.shortLabel,
                                selectedDay.minutes,
                            )
                            metric == WeeklyGraphMetric.MINUTES -> stringResource(
                                R.string.weekly_day_minutes_detail,
                                if (selectedDay.isToday) "Today" else selectedDay.shortLabel,
                                selectedDay.minutes,
                                safeGoal,
                            )
                            else -> stringResource(
                                R.string.weekly_day_activities_detail,
                                if (selectedDay.isToday) "Today" else selectedDay.shortLabel,
                                selectedDay.activities,
                            )
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MoeInkDark,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Bottom summary trio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                WeeklySummaryStatChip(
                    label = stringResource(R.string.weekly_stat_total),
                    value = if (metric == WeeklyGraphMetric.MINUTES) "${weeklyTotal}m" else "$weeklyTotal",
                    modifier = Modifier.weight(1f),
                )
                WeeklySummaryStatChip(
                    label = stringResource(R.string.weekly_stat_active_days),
                    value = "$activeDaysCount/7",
                    modifier = Modifier.weight(1f),
                )
                WeeklySummaryStatChip(
                    label = stringResource(R.string.weekly_stat_best_day),
                    value = if (bestDay != null && (if (metric == WeeklyGraphMetric.MINUTES) bestDay.minutes else bestDay.activities) > 0) {
                        bestDay.shortLabel.take(3)
                    } else {
                        "—"
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MetricTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = if (selected) MoeNavy else MoeLavenderChip,
        shape = RoundedCornerShape(50),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) Color.White else MoeInkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun WeeklySummaryStatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, MoeBorderSubtle),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MoeNavy,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MoeInkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Full modal sheet opened when a child taps their streak card or menu item,
 * celebrating their streak flame, 7-day habit dots, and interactive weekly bar chart.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyProgressSheet(
    progress: ChildProgress,
    dailyGoalMinutes: Int,
    childName: String?,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val (todayKey, yesterdayKey) = remember { todayAndYesterdayKeys() }
    val streakDays = progress.effectiveStreakDays(todayKey, yesterdayKey)
    val bestStreak = maxOf(progress.bestStreakDays, streakDays)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .testTag("weekly_progress_sheet"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (childName.isNullOrBlank()) {
                            stringResource(R.string.streak_sheet_title)
                        } else {
                            stringResource(R.string.streak_sheet_title_for_child, childName)
                        },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MoeNavy,
                    )
                    Text(
                        text = stringResource(R.string.streak_sheet_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = MoeInkMuted,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("weekly_progress_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_back_button),
                        tint = MoeInkDark,
                    )
                }
            }

            // Warm hero streak banner
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MoeNavy,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(MoeNavy, Color(0xFF1A4B77)),
                            ),
                        )
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = CircleShape,
                        modifier = Modifier.size(64.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedStreakFlame(isLit = streakDays > 0, sizeDp = 46.dp)
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (streakDays == 1) {
                                stringResource(R.string.streak_day_single)
                            } else {
                                stringResource(R.string.streak_days_plural, streakDays)
                            },
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                        )
                        Text(
                            text = stringResource(
                                R.string.streak_best_and_goal,
                                bestStreak,
                                dailyGoalMinutes,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MoeGold,
                        )
                    }
                }
            }

            WeeklyProgressGraphCard(
                progress = progress,
                dailyGoalMinutes = dailyGoalMinutes,
            )
        }
    }
}

private fun DrawScope.drawGoalStar(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius * 0.32f, center.y - radius * 0.32f)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + radius * 0.32f, center.y + radius * 0.32f)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius * 0.32f, center.y + radius * 0.32f)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - radius * 0.32f, center.y - radius * 0.32f)
        close()
    }
    drawPath(path = path, color = color)
}
