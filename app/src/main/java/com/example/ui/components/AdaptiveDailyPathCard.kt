package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DailyMissionAction
import com.example.data.DailyMissionStep
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeBorderSubtle
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeMatchMint
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeTilePeach
import com.example.ui.theme.MoeTileSky

@Composable
fun AdaptiveDailyPathCard(
    childFirstName: String,
    steps: List<DailyMissionStep>,
    onStepClick: (DailyMissionStep) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (steps.isEmpty()) return
    val totalMinutes = steps.sumOf { it.estimatedMinutes }

    Surface(
        color = Color.White,
        border = BorderStroke(1.2.dp, MoeBorderSubtle),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("adaptive_daily_path_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        color = MoeAmberAccent.copy(alpha = 0.16f),
                        shape = CircleShape,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MoeAmberAccent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.daily_path_title, childFirstName),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MoeInkDark,
                        )
                        Text(
                            text = stringResource(R.string.daily_path_subtitle, steps.size, totalMinutes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MoeInkMuted,
                        )
                    }
                }
            }

            steps.forEach { step ->
                val badgeBg = when (step.action) {
                    DailyMissionAction.OPEN_STORY -> MoeTilePeach
                    DailyMissionAction.OPEN_SPELLING_SPRINT -> MoeMatchMint.copy(alpha = 0.3f)
                    DailyMissionAction.OPEN_MATH_SPRINT -> MoeAmberAccent.copy(alpha = 0.18f)
                    DailyMissionAction.OPEN_MEDIA_DETECTIVE -> MoeTileSky
                    DailyMissionAction.OPEN_WORD_PACKS -> MoeMatchMint.copy(alpha = 0.28f)
                    DailyMissionAction.OPEN_MITICHA -> MoeLavenderChip
                }
                val icon = when (step.action) {
                    DailyMissionAction.OPEN_STORY -> Icons.Rounded.AutoStories
                    DailyMissionAction.OPEN_SPELLING_SPRINT -> Icons.Rounded.Spellcheck
                    DailyMissionAction.OPEN_MATH_SPRINT -> Icons.Rounded.Calculate
                    DailyMissionAction.OPEN_MEDIA_DETECTIVE -> Icons.Rounded.Security
                    DailyMissionAction.OPEN_WORD_PACKS -> Icons.Rounded.Style
                    DailyMissionAction.OPEN_MITICHA -> Icons.Rounded.Mic
                }
                Surface(
                    color = if (step.isDoneToday) MoeMatchMint.copy(alpha = 0.16f) else Color(0xFFF8F9FC),
                    border = BorderStroke(
                        1.dp,
                        if (step.isDoneToday) MoeProgressGreen.copy(alpha = 0.45f) else MoeBorderSubtle,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable(role = Role.Button) { onStepClick(step) }
                        .testTag("daily_path_step_${step.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = badgeBg,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(38.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (step.isDoneToday) Icons.Rounded.CheckCircle else icon,
                                    contentDescription = null,
                                    tint = if (step.isDoneToday) MoeProgressGreen else MoeNavy,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MoeInkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Surface(
                                    color = MoeLavenderChip,
                                    shape = RoundedCornerShape(50),
                                ) {
                                    Text(
                                        text = step.reasonTag,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = MoeNavy,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = step.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MoeInkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = step.title,
                            tint = MoeNavy,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
