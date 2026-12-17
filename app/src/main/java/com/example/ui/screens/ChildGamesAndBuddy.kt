package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BuddyMessage
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeGoldSoft
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeQuestionCardBlue
import com.example.ui.theme.MoeTileMint
import com.example.ui.theme.MoeTileSky

private data class MiniQuizPrompt(
    val prompt: String,
    val choices: List<String>,
    val correctChoice: String,
    val explanation: String,
)

private val wordGamePrompts = listOf(
    MiniQuizPrompt(
        prompt = "What does 'Luk watin ar fen!' mean in Krio?",
        choices = listOf("Look what I found!", "Time for lunch!", "Go to sleep!"),
        correctChoice = "Look what I found!",
        explanation = "In 'Anansi & the magic pot', Samba calls out 'Luk watin ar fen!' when he spots his friends!",
    ),
    MiniQuizPrompt(
        prompt = "Which word rhymes with SUN and FUN?",
        choices = listOf("RUN", "MOON", "POT"),
        correctChoice = "RUN",
        explanation = "SUN, FUN, and RUN all share the '-un' ending sound.",
    ),
)

private val mediaDetectivePrompts = listOf(
    MiniQuizPrompt(
        prompt = "A pop-up asks for your home address to win a prize. What should a Media Detective do?",
        choices = listOf("Close it and tell a parent", "Type your address", "Share with a friend"),
        correctChoice = "Close it and tell a parent",
        explanation = "Keep personal information like your address private and always check with a parent!",
    ),
    MiniQuizPrompt(
        prompt = "Before downloading a new story app, what is the safest step?",
        choices = listOf("Ask your parent first", "Tap every bright button", "Guess a password"),
        correctChoice = "Ask your parent first",
        explanation = "Trusted adults help verify safe apps for learning and fun.",
    ),
)

@Composable
fun ChildGamesContent(
    startWithMediaDetective: Boolean,
    totalStars: Int,
    onAwardStar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isMediaDetective by rememberSaveable(startWithMediaDetective) {
        mutableStateOf(startWithMediaDetective)
    }
    var questionIdx by rememberSaveable(isMediaDetective) { mutableIntStateOf(0) }
    var pickedChoice by remember(isMediaDetective, questionIdx) { mutableStateOf<String?>(null) }

    val prompts = if (isMediaDetective) mediaDetectivePrompts else wordGamePrompts
    val current = prompts[questionIdx % prompts.size]

    LazyColumn(
        modifier = modifier,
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
                    text = stringResource(
                        if (isMediaDetective) R.string.tile_media_detective else R.string.tile_word_games,
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MoeInkDark,
                )
                Surface(color = MoeGoldSoft, shape = RoundedCornerShape(50)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = MoeAmberAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.games_score_label, totalStars),
                            style = MaterialTheme.typography.labelLarge,
                            color = MoeInkDark,
                        )
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    onClick = { isMediaDetective = false },
                    color = if (!isMediaDetective) MoeTileMint else MoeLavenderChip,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Extension, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.tile_word_games), fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    onClick = { isMediaDetective = true },
                    color = if (isMediaDetective) MoeTileSky else MoeLavenderChip,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.tile_media_detective), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Surface(
                color = MoeQuestionCardBlue,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = current.prompt,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MoeInkDark,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    current.choices.forEach { option ->
                        val isSelected = pickedChoice == option
                        val isCorrect = option == current.correctChoice
                        Surface(
                            onClick = {
                                if (pickedChoice != current.correctChoice && isCorrect) {
                                    onAwardStar()
                                }
                                pickedChoice = option
                            },
                            color = when {
                                isSelected && isCorrect -> MoeProgressGreen
                                isSelected -> MoeAmberAccent
                                else -> Color.White
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .heightIn(min = 48.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) Color.White else MoeInkDark,
                                )
                            }
                        }
                    }

                    if (pickedChoice != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = current.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MoeInkDark,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { questionIdx = (questionIdx + 1) % prompts.size },
                            colors = ButtonDefaults.buttonColors(containerColor = MoeNavy),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(R.string.action_next), color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AskMiTichaContent(
    messages: List<BuddyMessage>,
    onSendQuestion: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var inputText by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Surface(
            color = MoeGoldSoft,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.miticha_firebase_notice),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MoeInkDark,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.fromBuddy) Arrangement.Start else Arrangement.End,
                ) {
                    Surface(
                        color = if (msg.fromBuddy) MoeLavenderChip else MoeNavy,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(0.86f),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            if (msg.fromBuddy) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MoeNavy,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.fromBuddy) MoeInkDark else Color.White,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text(stringResource(R.string.miticha_input_hint)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("miticha_buddy_input"),
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    onSendQuestion(inputText)
                    inputText = ""
                },
                modifier = Modifier.testTag("miticha_buddy_send"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = stringResource(R.string.miticha_send),
                    tint = MoeNavy,
                )
            }
        }
    }
}
