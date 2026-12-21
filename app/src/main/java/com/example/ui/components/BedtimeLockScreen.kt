package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreTime
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeTextMutedOnNavy

@Composable
fun BedtimeLockScreen(
    childName: String,
    isGoalReached: Boolean,
    minutesReadToday: Int,
    starsEarned: Int,
    streakDays: Int,
    parentUnlocked: Boolean,
    onRequestParentUnlock: () -> Unit,
    onGrantExtraMinutes: () -> Unit,
    onExitToParent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val twinkle = rememberInfiniteTransition(label = "bedtime_stars")
    val moonFloat by twinkle.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "moon_float",
    )
    val starPulse by twinkle.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "star_pulse",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A1433), MoeNavy, Color(0xFF1A2A5E)),
                ),
            )
            .testTag("bedtime_lock_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pts = listOf(
                0.12f to 0.14f,
                0.28f to 0.09f,
                0.76f to 0.12f,
                0.88f to 0.22f,
                0.18f to 0.32f,
                0.84f to 0.38f,
                0.10f to 0.68f,
                0.90f to 0.72f,
                0.22f to 0.85f,
                0.78f to 0.84f,
            )
            pts.forEachIndexed { idx, (fx, fy) ->
                val alpha = if (idx % 2 == 0) starPulse else (1.35f - starPulse).coerceIn(0.3f, 1f)
                drawCircle(
                    color = Color(0xFFFFE590).copy(alpha = alpha),
                    radius = if (idx % 3 == 0) 6f else 4f,
                    center = Offset(size.width * fx, size.height * fy),
                )
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.14f),
                shape = CircleShape,
                modifier = Modifier
                    .size(104.dp)
                    .graphicsLayer { translationY = moonFloat },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = null,
                        tint = Color(0xFFFFD66B),
                        modifier = Modifier.size(56.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = if (isGoalReached) {
                    stringResource(R.string.bedtime_goal_title, childName)
                } else {
                    stringResource(R.string.bedtime_lock_title, childName)
                },
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                ),
                color = Color.White,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.bedtime_lock_sub),
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 23.sp),
                color = MoeTextMutedOnNavy,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                color = Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(
                        R.string.bedtime_stats_summary,
                        minutesReadToday,
                        starsEarned,
                        streakDays.coerceAtLeast(1),
                    ),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFFFE590),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            if (!parentUnlocked) {
                Button(
                    onClick = onRequestParentUnlock,
                    colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("bedtime_parent_unlock_button"),
                ) {
                    Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.bedtime_parent_unlock),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else {
                Button(
                    onClick = onGrantExtraMinutes,
                    colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("bedtime_grant_extra_button"),
                ) {
                    Icon(Icons.Rounded.MoreTime, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.bedtime_grant_extra_btn),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onExitToParent,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("bedtime_exit_parent_button"),
            ) {
                Icon(Icons.Rounded.SupervisorAccount, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.bedtime_exit_to_parent),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
