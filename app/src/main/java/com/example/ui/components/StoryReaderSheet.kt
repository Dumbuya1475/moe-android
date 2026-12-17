package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.audio.SoundEffectType
import com.example.data.MoeStory
import com.example.data.SkillCategory
import com.example.data.formatPriceSle
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeCoral
import com.example.ui.theme.MoeGoldSoft
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeTeal

@Composable
fun StoryReaderSheet(
    story: MoeStory,
    onClose: () -> Unit,
    isSampleOnly: Boolean = false,
    onUnlockBook: ((MoeStory) -> Unit)? = null,
) {
    val audio = LocalMoeAudio.current
    val ttsReady = audio.ttsReady
    val isSpeaking = audio.isSpeakingPassage

    DisposableEffect(story.id) {
        onDispose {
            audio.stopVoice()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${story.weekLabel} · ${skillCategoryLabel(story.category)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            IconButton(
                onClick = {
                    audio.playEffect(SoundEffectType.TAP_POP)
                    audio.stopVoice()
                    onClose()
                },
                modifier = Modifier.testTag("story_reader_close_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_close_reader),
                )
            }
        }

        Text(
            text = story.title,
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(12.dp))

        Image(
            painter = painterResource(
                id = story.coverResId ?: R.drawable.img_ola_ball_1797478454164,
            ),
            contentDescription = story.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp)
                .clip(RoundedCornerShape(14.dp)),
        )
        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = {
                audio.playEffect(SoundEffectType.TAP_POP)
                if (isSpeaking) {
                    audio.stopVoice()
                } else if (ttsReady) {
                    val fullText = buildString {
                        append(story.title).append(". ")
                        story.paragraphs.forEach { append(it).append(" ") }
                        append(story.takeaway)
                    }
                    audio.speakPassage(fullText, "passage_sheet_${story.id}")
                }
            },
            enabled = ttsReady,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isSpeaking) MoeCoral else MoeTeal,
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("story_tts_toggle_button"),
        ) {
            Icon(
                imageVector = if (isSpeaking) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = null,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(
                    if (isSpeaking) R.string.action_pause_mode else R.string.action_listen_mode,
                ),
            )
            if (isSpeaking) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        val displayedParagraphs = if (isSampleOnly) {
            story.paragraphs.take(1)
        } else {
            story.paragraphs
        }

        displayedParagraphs.forEach { paragraph ->
            Text(
                text = paragraph,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 21.sp,
                    lineHeight = 31.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (isSampleOnly) {
            Surface(
                color = MoeLavenderChip,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("story_sample_upsell_card"),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.sample_preview_banner, story.pages.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MoeNavy,
                    )
                    if (onUnlockBook != null) {
                        Button(
                            onClick = {
                                audio.playEffect(SoundEffectType.BOOK_OPEN)
                                audio.stopVoice()
                                onUnlockBook(story)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("story_sample_unlock_button"),
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.sample_preview_unlock_btn,
                                    formatPriceSle(story.priceCents),
                                ),
                                color = androidx.compose.ui.graphics.Color.White,
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        } else {
            Surface(
                color = MoeGoldSoft,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.reader_moral_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MoeInkDark,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = story.takeaway,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 17.sp,
                            lineHeight = 25.sp,
                        ),
                        color = MoeInkDark,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun skillCategoryLabel(category: SkillCategory): String = when (category) {
    SkillCategory.ALL -> stringResource(R.string.category_all)
    SkillCategory.SOFT_SKILLS -> stringResource(R.string.category_soft_skills)
    SkillCategory.VALUES -> stringResource(R.string.category_values)
    SkillCategory.READING -> stringResource(R.string.category_reading)
    SkillCategory.NUMERACY -> stringResource(R.string.category_numeracy)
}
