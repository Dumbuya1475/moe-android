package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.data.CustomStory
import com.example.data.CustomStoryPage
import com.example.data.CustomWordList
import com.example.data.MoeStory
import com.example.data.SkillCategory
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeBorderSubtle
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeMatchCoral
import com.example.ui.theme.MoeMatchMint
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen
import kotlinx.coroutines.launch

private enum class StudioTab {
    STORIES,
    WORD_LISTS,
    OFFLINE_AUDIO,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentContentStudioSheet(
    allStories: List<MoeStory>,
    customStories: List<CustomStory>,
    customWordLists: List<CustomWordList>,
    onSaveCustomStory: (CustomStory) -> Unit,
    onDeleteCustomStory: (String) -> Unit,
    onSaveCustomWordList: (CustomWordList) -> Unit,
    onDeleteCustomWordList: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember { mutableStateOf(StudioTab.STORIES) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.studio_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MoeInkDark,
                    )
                    Text(
                        text = stringResource(R.string.studio_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MoeInkMuted,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("studio_close_btn"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_back_button))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StudioTabPill(
                    label = stringResource(R.string.studio_tab_stories),
                    selected = activeTab == StudioTab.STORIES,
                    onClick = { activeTab = StudioTab.STORIES },
                    testTag = "studio_tab_stories",
                    modifier = Modifier.weight(1f),
                )
                StudioTabPill(
                    label = stringResource(R.string.studio_tab_words),
                    selected = activeTab == StudioTab.WORD_LISTS,
                    onClick = { activeTab = StudioTab.WORD_LISTS },
                    testTag = "studio_tab_words",
                    modifier = Modifier.weight(1f),
                )
                StudioTabPill(
                    label = stringResource(R.string.studio_tab_audio),
                    selected = activeTab == StudioTab.OFFLINE_AUDIO,
                    onClick = { activeTab = StudioTab.OFFLINE_AUDIO },
                    testTag = "studio_tab_audio",
                    modifier = Modifier.weight(1f),
                )
            }

            HorizontalDivider(color = MoeBorderSubtle)

            when (activeTab) {
                StudioTab.STORIES -> CustomStoriesStudioSection(
                    customStories = customStories,
                    onSaveCustomStory = onSaveCustomStory,
                    onDeleteCustomStory = onDeleteCustomStory,
                )
                StudioTab.WORD_LISTS -> CustomWordListsStudioSection(
                    customWordLists = customWordLists,
                    onSaveCustomWordList = onSaveCustomWordList,
                    onDeleteCustomWordList = onDeleteCustomWordList,
                )
                StudioTab.OFFLINE_AUDIO -> OfflineStoryAudioSection(
                    allStories = allStories,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun StudioTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (selected) MoeNavy else MoeLavenderChip,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(role = Role.Tab, onClick = onClick)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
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
private fun CustomStoriesStudioSection(
    customStories: List<CustomStory>,
    onSaveCustomStory: (CustomStory) -> Unit,
    onDeleteCustomStory: (String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var page1Text by remember { mutableStateOf("") }
    var page1Word by remember { mutableStateOf("") }
    var page2Text by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(SkillCategory.VALUES) }
    var savedMsg by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.studio_new_story_heading),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MoeInkDark,
        )
        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                savedMsg = null
            },
            label = { Text(stringResource(R.string.studio_story_title_hint)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_story_title_input"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                SkillCategory.VALUES to "Values",
                SkillCategory.READING to "Reading",
                SkillCategory.SOFT_SKILLS to "Kindness",
                SkillCategory.NUMERACY to "Math",
            ).forEach { (cat, label) ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(label) },
                )
            }
        }
        OutlinedTextField(
            value = page1Text,
            onValueChange = {
                page1Text = it
                savedMsg = null
            },
            label = { Text(stringResource(R.string.studio_page_1_hint)) },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_story_page1_input"),
        )
        OutlinedTextField(
            value = page1Word,
            onValueChange = { page1Word = it },
            label = { Text(stringResource(R.string.studio_highlight_word_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = page2Text,
            onValueChange = { page2Text = it },
            label = { Text(stringResource(R.string.studio_page_2_optional_hint)) },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = {
                val pages = buildList {
                    if (page1Text.isNotBlank()) {
                        add(CustomStoryPage(text = page1Text.trim(), highlightWord = page1Word.trim()))
                    }
                    if (page2Text.isNotBlank()) {
                        add(CustomStoryPage(text = page2Text.trim()))
                    }
                }
                if (title.isNotBlank() && pages.isNotEmpty()) {
                    onSaveCustomStory(
                        CustomStory(
                            title = title.trim(),
                            category = selectedCategory,
                            pages = pages,
                        ),
                    )
                    title = ""
                    page1Text = ""
                    page1Word = ""
                    page2Text = ""
                    savedMsg = "Family story saved! It's now in Child Library."
                }
            },
            enabled = title.isNotBlank() && page1Text.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("studio_save_story_btn"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.studio_save_story_btn), color = Color.White, fontWeight = FontWeight.Bold)
        }
        if (savedMsg != null) {
            Text(savedMsg!!, style = MaterialTheme.typography.labelMedium, color = MoeProgressGreen)
        }

        if (customStories.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your Family Stories (${customStories.size})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MoeInkDark,
            )
            customStories.forEach { s ->
                Surface(
                    color = MoeLavenderChip.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.title, style = MaterialTheme.typography.titleSmall, color = MoeInkDark)
                            Text("${s.pages.size} page(s) · ${s.category.name.lowercase().replaceFirstChar { it.uppercase() }}", style = MaterialTheme.typography.bodySmall, color = MoeInkMuted)
                        }
                        IconButton(onClick = { onDeleteCustomStory(s.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete story", tint = MoeInkMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomWordListsStudioSection(
    customWordLists: List<CustomWordList>,
    onSaveCustomWordList: (CustomWordList) -> Unit,
    onDeleteCustomWordList: (String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var rawWords by remember { mutableStateOf("") }
    var savedMsg by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.studio_new_wordlist_heading),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MoeInkDark,
        )
        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                savedMsg = null
            },
            label = { Text(stringResource(R.string.studio_wordlist_title_hint)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_wordlist_title_input"),
        )
        OutlinedTextField(
            value = rawWords,
            onValueChange = {
                rawWords = it
                savedMsg = null
            },
            label = { Text(stringResource(R.string.studio_wordlist_words_hint)) },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_wordlist_words_input"),
        )
        Button(
            onClick = {
                val parsedWords = rawWords.split(Regex("[,;\\n\\s]+"))
                    .map { it.trim().filter { ch -> ch.isLetter() }.lowercase() }
                    .filter { it.length >= 2 }
                    .distinct()
                if (title.isNotBlank() && parsedWords.isNotEmpty()) {
                    onSaveCustomWordList(CustomWordList(title = title.trim(), words = parsedWords))
                    title = ""
                    rawWords = ""
                    savedMsg = "Word list saved! Kids will see these words in Spelling Sprint."
                }
            },
            enabled = title.isNotBlank() && rawWords.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("studio_save_wordlist_btn"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.studio_save_wordlist_btn), color = Color.White, fontWeight = FontWeight.Bold)
        }
        if (savedMsg != null) {
            Text(savedMsg!!, style = MaterialTheme.typography.labelMedium, color = MoeProgressGreen)
        }

        if (customWordLists.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your Spelling Lists (${customWordLists.size})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MoeInkDark,
            )
            customWordLists.forEach { list ->
                Surface(
                    color = MoeLavenderChip.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(list.title, style = MaterialTheme.typography.titleSmall, color = MoeInkDark)
                            Text(list.words.joinToString(", "), style = MaterialTheme.typography.bodySmall, color = MoeInkMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { onDeleteCustomWordList(list.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete word list", tint = MoeInkMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineStoryAudioSection(
    allStories: List<MoeStory>,
) {
    val audio = LocalMoeAudio.current
    val scope = rememberCoroutineScope()
    val downloadProgress = remember { mutableStateMapOf<String, Pair<Int, Int>>() }
    val cachedFlags = remember { mutableStateMapOf<String, Boolean>() }
    val errorMessages = remember { mutableStateMapOf<String, String>() }
    var refreshTick by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.studio_audio_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MoeInkMuted,
        )
        allStories.forEach { story ->
            val pageTexts = remember(story.id, story.pages) { story.pages.map { it.text } }
            val isCached = cachedFlags[story.id] ?: remember(story.id, refreshTick) {
                audio.listeningEngine.isStoryAudioCached(pageTexts)
            }
            val progress = downloadProgress[story.id]
            val err = errorMessages[story.id]

            Surface(
                color = if (isCached) MoeMatchMint.copy(alpha = 0.2f) else MoeLavenderChip.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (isCached) MoeProgressGreen.copy(alpha = 0.5f) else MoeBorderSubtle,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_audio_card_${story.id}"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = story.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MoeInkDark,
                            )
                            Text(
                                text = "${story.pages.size} pages · ${story.badgeLabel ?: story.weekLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MoeInkMuted,
                            )
                        }
                        if (isCached) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MoeProgressGreen, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.studio_audio_saved_badge),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MoeProgressGreen,
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    errorMessages.remove(story.id)
                                    downloadProgress[story.id] = 0 to pageTexts.size
                                    scope.launch {
                                        val res = audio.listeningEngine.precacheStoryAudio(pageTexts) { done, total ->
                                            downloadProgress[story.id] = done to total
                                        }
                                        downloadProgress.remove(story.id)
                                        res.onSuccess {
                                            cachedFlags[story.id] = true
                                            refreshTick++
                                        }.onFailure { ex ->
                                            errorMessages[story.id] = ex.localizedMessage ?: "Download paused. Check connection."
                                        }
                                    }
                                },
                                enabled = progress == null,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("studio_audio_download_${story.id}"),
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.studio_audio_download_btn),
                                    color = MoeNavy,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }

                    if (progress != null) {
                        val (done, total) = progress
                        LinearProgressIndicator(
                            progress = { if (total > 0) done.toFloat() / total.toFloat() else 0f },
                            color = MoeNavy,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = "Saving natural voice audio: $done of $total pages…",
                            style = MaterialTheme.typography.labelSmall,
                            color = MoeNavy,
                        )
                    }

                    if (!err.isNullOrBlank()) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.labelSmall,
                            color = MoeMatchCoral,
                        )
                    }
                }
            }
        }
    }
}
