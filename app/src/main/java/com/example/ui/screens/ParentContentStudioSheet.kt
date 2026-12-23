package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.data.AiStoryStudioGenerator
import com.example.data.CustomStory
import com.example.data.CustomStoryPage
import com.example.data.CustomWordList
import com.example.data.MoeStory
import com.example.data.SkillCategory
import com.example.ui.components.MoeStoryCoverImage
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var storyIdea by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var takeaway by remember { mutableStateOf("") }
    var page1Text by remember { mutableStateOf("") }
    var page1Krio by remember { mutableStateOf("") }
    var page1Word by remember { mutableStateOf("") }
    var page1Def by remember { mutableStateOf("") }
    var page2Text by remember { mutableStateOf("") }
    var page2Krio by remember { mutableStateOf("") }
    var page2Word by remember { mutableStateOf("") }
    var page2Def by remember { mutableStateOf("") }
    var page3Text by remember { mutableStateOf("") }
    var page3Krio by remember { mutableStateOf("") }
    var coverFilePath by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf(SkillCategory.VALUES) }

    var isDraftingAi by remember { mutableStateOf(false) }
    var isGeneratingCover by remember { mutableStateOf(false) }
    var aiErrorMsg by remember { mutableStateOf<String?>(null) }
    var savedMsg by remember { mutableStateOf<String?>(null) }

    val coverPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = AiStoryStudioGenerator.copyPickedCoverToStorage(context, uri)
                if (savedPath != null) {
                    coverFilePath = savedPath
                    aiErrorMsg = null
                } else {
                    aiErrorMsg = "Could not load selected cover image."
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.studio_new_story_heading),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MoeInkDark,
        )

        // AI Story Draft Assistant card
        Surface(
            color = MoeLavenderChip.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MoeBorderSubtle),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MoeAmberAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.studio_ai_draft_heading),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MoeNavy,
                    )
                }
                OutlinedTextField(
                    value = storyIdea,
                    onValueChange = {
                        storyIdea = it
                        aiErrorMsg = null
                    },
                    label = { Text(stringResource(R.string.studio_ai_topic_hint)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_ai_topic_input"),
                )
                Button(
                    onClick = {
                        isDraftingAi = true
                        aiErrorMsg = null
                        savedMsg = null
                        scope.launch {
                            val result = AiStoryStudioGenerator.generateStoryDraft(
                                topic = storyIdea.ifBlank { title },
                                category = selectedCategory,
                            )
                            isDraftingAi = false
                            result.onSuccess { draft ->
                                title = draft.title
                                summary = draft.summary
                                takeaway = draft.takeaway
                                val p1 = draft.pages.getOrNull(0)
                                val p2 = draft.pages.getOrNull(1)
                                val p3 = draft.pages.getOrNull(2)
                                page1Text = p1?.text.orEmpty()
                                page1Krio = p1?.krioText.orEmpty()
                                page1Word = p1?.highlightWord.orEmpty()
                                page1Def = p1?.highlightDefinition.orEmpty()
                                page2Text = p2?.text.orEmpty()
                                page2Krio = p2?.krioText.orEmpty()
                                page2Word = p2?.highlightWord.orEmpty()
                                page2Def = p2?.highlightDefinition.orEmpty()
                                page3Text = p3?.text.orEmpty()
                                page3Krio = p3?.krioText.orEmpty()
                                savedMsg = "AI draft ready with Krio lines! Review and save below."
                            }.onFailure { err ->
                                aiErrorMsg = err.localizedMessage ?: "Could not draft story right now."
                            }
                        }
                    },
                    enabled = !isDraftingAi && (storyIdea.isNotBlank() || title.isNotBlank()),
                    colors = ButtonDefaults.buttonColors(containerColor = MoeNavy),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("studio_ai_draft_btn"),
                ) {
                    if (isDraftingAi) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.studio_ai_drafting), color = Color.White)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.studio_ai_draft_btn), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Custom Cover preview & controls (AI Cover OR Device Photo Picker)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MoeStoryCoverImage(
                coverResId = R.drawable.img_ola_ball_1797478454164,
                coverFilePath = coverFilePath,
                contentDescription = stringResource(R.string.studio_cover_preview_cd),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        isGeneratingCover = true
                        aiErrorMsg = null
                        scope.launch {
                            val result = AiStoryStudioGenerator.generateStoryCoverPng(
                                context = context,
                                title = title.ifBlank { storyIdea },
                                summary = summary.ifBlank { page1Text },
                            )
                            isGeneratingCover = false
                            result.onSuccess { path ->
                                coverFilePath = path
                            }.onFailure { err ->
                                aiErrorMsg = err.localizedMessage ?: "Cover generation failed."
                            }
                        }
                    },
                    enabled = !isGeneratingCover && (title.isNotBlank() || storyIdea.isNotBlank()),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("studio_generate_cover_btn"),
                ) {
                    if (isGeneratingCover) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp), color = MoeNavy)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.studio_generating_cover), color = MoeNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MoeAmberAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.studio_generate_cover_btn), color = MoeNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                OutlinedButton(
                    onClick = {
                        coverPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("studio_pick_cover_btn"),
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.studio_pick_cover_btn), color = MoeNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        if (aiErrorMsg != null) {
            Text(
                text = aiErrorMsg!!,
                style = MaterialTheme.typography.bodySmall,
                color = MoeMatchCoral,
            )
        }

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
            value = page1Krio,
            onValueChange = { page1Krio = it },
            label = { Text(stringResource(R.string.studio_page_krio_optional_hint)) },
            minLines = 1,
            maxLines = 3,
            modifier = Modifier.fillMaxWidth(),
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
                        add(
                            CustomStoryPage(
                                text = page1Text.trim(),
                                krioText = page1Krio.trim().ifBlank { null },
                                highlightWord = page1Word.trim(),
                                highlightDefinition = page1Def.trim(),
                            ),
                        )
                    }
                    if (page2Text.isNotBlank()) {
                        add(
                            CustomStoryPage(
                                text = page2Text.trim(),
                                krioText = page2Krio.trim().ifBlank { null },
                                highlightWord = page2Word.trim(),
                                highlightDefinition = page2Def.trim(),
                            ),
                        )
                    }
                    if (page3Text.isNotBlank()) {
                        add(
                            CustomStoryPage(
                                text = page3Text.trim(),
                                krioText = page3Krio.trim().ifBlank { null },
                            ),
                        )
                    }
                }
                if (title.isNotBlank() && pages.isNotEmpty()) {
                    onSaveCustomStory(
                        CustomStory(
                            title = title.trim(),
                            category = selectedCategory,
                            summary = summary.trim(),
                            takeaway = takeaway.trim().ifBlank { "Reading together builds strong minds!" },
                            pages = pages,
                            coverFilePath = coverFilePath,
                        ),
                    )
                    storyIdea = ""
                    title = ""
                    summary = ""
                    takeaway = ""
                    page1Text = ""
                    page1Krio = ""
                    page1Word = ""
                    page1Def = ""
                    page2Text = ""
                    page2Krio = ""
                    page2Word = ""
                    page2Def = ""
                    page3Text = ""
                    page3Krio = ""
                    coverFilePath = null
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
                        MoeStoryCoverImage(
                            coverResId = R.drawable.img_ola_ball_1797478454164,
                            coverFilePath = s.coverFilePath,
                            contentDescription = s.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.title, style = MaterialTheme.typography.titleSmall, color = MoeInkDark)
                            Text(
                                "${s.pages.size} page(s) · ${s.category.name.lowercase().replaceFirstChar { it.uppercase() }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MoeInkMuted,
                            )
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
