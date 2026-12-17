package com.example.ui.screens

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MoeStory
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeDividerBlue
import com.example.ui.theme.MoeGoldSoft
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoePageBadgeBlue
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeQuestionCardBlue
import java.util.Locale

@Composable
fun ChildReadingScreen(
    story: MoeStory,
    currentPageOneBased: Int,
    onBack: () -> Unit,
    onOpenMenu: () -> Unit,
    onGoToPage: (Int) -> Unit,
    onFinishStory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val totalPages = story.pages.size.coerceAtLeast(1)
    val pageIndex = (currentPageOneBased - 1).coerceIn(0, totalPages - 1)
    val page = story.pages[pageIndex]

    var showVocabHelper by remember(story.id, pageIndex) { mutableStateOf(false) }
    var selectedAnswer by remember(story.id, pageIndex) { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    var ttsReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }

    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                engine?.setOnUtteranceProgressListener(
                    object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            isSpeaking = true
                        }
                        override fun onDone(utteranceId: String?) {
                            isSpeaking = false
                        }
                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            isSpeaking = false
                        }
                    },
                )
                ttsReady = true
            }
        }
        engine
    }

    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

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
                                tts.stop()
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
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier.testTag("reading_menu_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = stringResource(R.string.cd_menu),
                            tint = MoeInkDark,
                        )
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
                                    tts.stop()
                                    isSpeaking = false
                                    onGoToPage(currentPageOneBased - 1)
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
                                if (isSpeaking) {
                                    tts.stop()
                                    isSpeaking = false
                                } else if (ttsReady) {
                                    tts.speak(page.text, TextToSpeech.QUEUE_FLUSH, null, "${story.id}_$currentPageOneBased")
                                }
                            },
                            enabled = ttsReady,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(MoeNavy)
                                .testTag("reading_audio_circle_button"),
                        ) {
                            Icon(
                                imageVector = when {
                                    isSpeaking -> Icons.Rounded.Pause
                                    else -> Icons.Rounded.VolumeUp
                                },
                                contentDescription = stringResource(
                                    if (isSpeaking) R.string.cd_stop_reading_aloud else R.string.cd_read_page_aloud,
                                ),
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }

                        Button(
                            onClick = {
                                tts.stop()
                                isSpeaking = false
                                if (currentPageOneBased < totalPages) {
                                    onGoToPage(currentPageOneBased + 1)
                                } else {
                                    onFinishStory()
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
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

                Spacer(modifier = Modifier.height(12.dp))

                Image(
                    painter = painterResource(
                        id = story.coverResId ?: R.drawable.book_cover_anansi_hare,
                    ),
                    contentDescription = story.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp)
                        .clip(RoundedCornerShape(16.dp)),
                )

                Spacer(modifier = Modifier.height(16.dp))

                val annotatedPassage = remember(page.text, page.highlightWord) {
                    val idx = page.text.indexOf(page.highlightWord, ignoreCase = true)
                    buildAnnotatedString {
                        if (idx >= 0) {
                            append(page.text.substring(0, idx))
                            withStyle(
                                SpanStyle(
                                    color = MoeAmberAccent,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline,
                                ),
                            ) {
                                append(page.text.substring(idx, idx + page.highlightWord.length))
                            }
                            append(page.text.substring(idx + page.highlightWord.length))
                        } else {
                            append(page.text)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showVocabHelper = !showVocabHelper }
                        .testTag("reading_passage_text"),
                ) {
                    Text(
                        text = annotatedPassage,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 18.sp,
                            lineHeight = 27.sp,
                        ),
                        color = MoeInkDark,
                    )
                }

                AnimatedVisibility(visible = showVocabHelper) {
                    Surface(
                        color = MoeGoldSoft,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .testTag("reading_vocab_helper_card"),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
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
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = page.highlightDefinition,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MoeInkDark,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Surface(
                    color = MoeQuestionCardBlue,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reading_question_card"),
                ) {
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
                                Surface(
                                    onClick = { selectedAnswer = choice },
                                    color = when {
                                        isPicked && isRight -> MoeProgressGreen
                                        isPicked -> MoeAmberAccent
                                        else -> Color.White
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("question_choice_$choice"),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                    ) {
                                        Text(
                                            text = choice,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = if (isPicked) Color.White else MoeInkDark,
                                            maxLines = 1,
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
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MoeProgressGreen,
                                        modifier = Modifier.size(18.dp),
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
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
