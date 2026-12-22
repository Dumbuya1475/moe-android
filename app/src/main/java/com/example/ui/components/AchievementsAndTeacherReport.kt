package com.example.ui.components

import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AchievementBadge
import com.example.data.ChildProfile
import com.example.data.ChildProgress
import com.example.data.MoeAchievementsCatalog
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeBorderSubtle
import com.example.ui.theme.MoeGoldSoft
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeMatchMint
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoePageBadgeBlue
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeProgressTrack

@Composable
fun ExplorerLevelAndBadgesCard(
    progress: ChildProgress,
    modifier: Modifier = Modifier,
) {
    val levelInfo = remember(progress) { MoeAchievementsCatalog.computeLevel(progress) }
    val badges = remember(progress) { MoeAchievementsCatalog.badgesFor(progress) }
    val unlockedCount = remember(badges) { badges.count { it.isUnlocked } }
    val barProgress by animateFloatAsState(
        targetValue = levelInfo.progressFraction,
        animationSpec = tween(durationMillis = 550),
        label = "xp_progress",
    )

    Surface(
        color = MoeGoldSoft.copy(alpha = 0.7f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MoeAmberAccent.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("explorer_level_badges_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MoeAmberAccent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${levelInfo.level}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.explorer_level_title, levelInfo.level, levelInfo.title),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MoeInkDark,
                        )
                        Text(
                            text = if (levelInfo.level >= 10) {
                                stringResource(R.string.explorer_level_max, levelInfo.totalXp)
                            } else {
                                stringResource(
                                    R.string.explorer_xp_progress,
                                    levelInfo.totalXp,
                                    levelInfo.nextLevelXp,
                                )
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MoeInkMuted,
                        )
                    }
                }
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(50),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = MoeAmberAccent,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$unlockedCount/${badges.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MoeNavy,
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MoeProgressTrack.copy(alpha = 0.55f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barProgress)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MoeProgressGreen),
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(badges, key = { it.id }) { badge ->
                    BadgeMiniTile(badge = badge)
                }
            }
        }
    }
}

@Composable
private fun BadgeMiniTile(badge: AchievementBadge) {
    Surface(
        color = if (badge.isUnlocked) Color.White else Color.White.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (badge.isUnlocked) 1.5.dp else 1.dp,
            color = if (badge.isUnlocked) badge.accentColor else MoeBorderSubtle,
        ),
        modifier = Modifier.width(92.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(
                        if (badge.isUnlocked) badge.accentColor.copy(alpha = 0.16f) else MoeLavenderChip,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (badge.isUnlocked) badge.icon else Icons.Rounded.Lock,
                    contentDescription = badge.title,
                    tint = if (badge.isUnlocked) badge.accentColor else MoeInkMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = badge.title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (badge.isUnlocked) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 10.sp,
                ),
                color = if (badge.isUnlocked) MoeInkDark else MoeInkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Text(
                text = if (badge.isUnlocked) "Earned" else badge.progressLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = if (badge.isUnlocked) MoeProgressGreen else MoeInkMuted,
            )
        }
    }
}

@Composable
fun WeeklyTeacherReportCard(
    child: ChildProfile,
    progress: ChildProgress,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val levelInfo = remember(progress) { MoeAchievementsCatalog.computeLevel(progress) }
    val badges = remember(progress) { MoeAchievementsCatalog.badgesFor(progress) }
    val unlockedBadges = remember(badges) { badges.count { it.isUnlocked } }
    val weekMins = progress.dailyMinutesByDay.values.sum().coerceAtLeast(progress.dailyMinutesUsed)
    val mathPct = if (progress.mathAttemptCount > 0) "${(progress.mathCorrectCount * 100) / progress.mathAttemptCount}%" else "—"
    val detPct = if (progress.detectiveAttemptCount > 0) "${(progress.detectiveCorrectCount * 100) / progress.detectiveAttemptCount}%" else "—"

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, MoeNavy.copy(alpha = 0.25f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("weekly_teacher_report_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.analytics_share_card_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MoeNavy,
                    )
                    Text(
                        text = "${child.name} · Age ${child.age} · Class ${child.classLevel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoeInkMuted,
                    )
                }
                Surface(
                    color = MoePageBadgeBlue,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "Lv ${levelInfo.level}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MoeNavy,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            HorizontalDivider(color = MoeBorderSubtle)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ReportStatPill("Minutes", "${weekMins}m", Modifier.weight(1f))
                ReportStatPill("Words", "${progress.knownReadingWords.size}", Modifier.weight(1f))
                ReportStatPill("Streak", "${progress.streakDays}d", Modifier.weight(1f))
                ReportStatPill("Badges", "$unlockedBadges/${badges.size}", Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ReportStatPill("Stories", "${progress.completedStoryIds.size}", Modifier.weight(1f))
                ReportStatPill("Math", mathPct, Modifier.weight(1f))
                ReportStatPill("Safety", detPct, Modifier.weight(1f))
            }

            Text(
                text = stringResource(R.string.analytics_share_card_sub),
                style = MaterialTheme.typography.labelSmall,
                color = MoeInkMuted,
            )

            Button(
                onClick = {
                    val reportText = MoeAchievementsCatalog.formatWeeklyTeacherReport(child, progress)
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "MOE Weekly Report: ${child.name}")
                        putExtra(Intent.EXTRA_TEXT, reportText)
                    }
                    runCatching {
                        context.startActivity(
                            Intent.createChooser(sendIntent, "Share Teacher Report")
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MoeNavy),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("analytics_share_progress_button"),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.analytics_share_btn),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun ReportStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MoeMatchMint.copy(alpha = 0.16f),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MoeInkDark,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MoeInkMuted,
                maxLines = 1,
            )
        }
    }
}
