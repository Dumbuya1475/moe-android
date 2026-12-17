package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.audio.SoundEffectType
import com.example.data.BookStoreSection
import com.example.data.MoeStory
import com.example.data.MoeUserSession
import com.example.data.SkillCategory
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeTileMint
import com.example.ui.theme.MoeTilePeach
import com.example.ui.theme.MoeTileSky

enum class LibraryTrackFilter {
    ALL,
    STORIES,
    AUDIOBOOKS,
    NUMERACY,
}

@Composable
fun ChildLibraryContent(
    session: MoeUserSession,
    allStories: List<MoeStory>,
    onOpenReading: (MoeStory, Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeFilter by rememberSaveable { mutableStateOf(LibraryTrackFilter.ALL) }
    val audio = LocalMoeAudio.current

    val featured = allStories.firstOrNull { it.id == session.currentReadingStoryId }
        ?: allStories.firstOrNull { it.id == "story_ola_and_ball" }
        ?: allStories.first()
    val storyBooks = allStories.filter { it.category != SkillCategory.NUMERACY }
    val audioBooks = allStories.filter { it.hasAudiobook }
    val numeracyModules = allStories.filter { it.category == SkillCategory.NUMERACY }
    val folktales = allStories.filter {
        it.storeSection == BookStoreSection.FOLKTALES_HERITAGE || it.id == "story_brave_girl"
    }
    val scienceAdventures = allStories.filter { it.isScienceAdventure }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("child_library_vertical_list"),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.storybook_library_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MoeInkDark,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_filter_row"),
                ) {
                    item {
                        LibraryFilterPill(
                            label = stringResource(R.string.library_filter_all),
                            icon = Icons.Rounded.AutoStories,
                            selected = activeFilter == LibraryTrackFilter.ALL,
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                audio.speakPrompt("All books and adventures!")
                                activeFilter = LibraryTrackFilter.ALL
                            },
                            testTag = "library_filter_all",
                        )
                    }
                    item {
                        LibraryFilterPill(
                            label = stringResource(R.string.library_filter_stories),
                            icon = Icons.Rounded.MenuBook,
                            selected = activeFilter == LibraryTrackFilter.STORIES,
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                audio.speakPrompt("Showing storybooks for you!")
                                activeFilter = LibraryTrackFilter.STORIES
                            },
                            testTag = "library_filter_stories",
                        )
                    }
                    item {
                        LibraryFilterPill(
                            label = stringResource(R.string.library_filter_audiobooks),
                            icon = Icons.Rounded.Headphones,
                            selected = activeFilter == LibraryTrackFilter.AUDIOBOOKS,
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                audio.speakPrompt("Listen and enjoy audiobooks!")
                                activeFilter = LibraryTrackFilter.AUDIOBOOKS
                            },
                            testTag = "library_filter_audiobooks",
                        )
                    }
                    item {
                        LibraryFilterPill(
                            label = stringResource(R.string.library_filter_numeracy),
                            icon = Icons.Rounded.Calculate,
                            selected = activeFilter == LibraryTrackFilter.NUMERACY,
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                audio.speakPrompt("Let's play with numbers!")
                                activeFilter = LibraryTrackFilter.NUMERACY
                            },
                            testTag = "library_filter_numeracy",
                        )
                    }
                }
            }
        }

        if (activeFilter == LibraryTrackFilter.ALL) {
            item {
                Surface(
                    onClick = {
                        audio.playEffect(SoundEffectType.BOOK_OPEN)
                        audio.speakPrompt("Let's read ${featured.title}!")
                        onOpenReading(featured, false)
                    },
                    color = MoeLavenderChip,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("library_featured_card"),
                ) {
                    Column {
                        Image(
                            painter = painterResource(
                                id = featured.coverResId ?: R.drawable.img_ola_ball_1797478454164,
                            ),
                            contentDescription = featured.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(164.dp),
                        )
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = featured.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MoeInkDark,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = featured.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MoeInkMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    audio.playEffect(SoundEffectType.BOOK_OPEN)
                                    audio.speakPrompt("Continuing ${featured.title}!")
                                    onOpenReading(featured, false)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("library_featured_continue_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.btn_continue_reading),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeFilter == LibraryTrackFilter.ALL || activeFilter == LibraryTrackFilter.STORIES) {
            item {
                LibraryShelfRow(
                    title = stringResource(R.string.section_stories_carousel),
                    books = storyBooks,
                    bookmarkedIds = session.bookmarkedStoryIds,
                    onToggleBookmark = { id ->
                        audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                        onToggleBookmark(id)
                    },
                    onOpenReading = { story ->
                        audio.playEffect(SoundEffectType.BOOK_OPEN)
                        audio.speakPrompt("Let's read ${story.title}!")
                        onOpenReading(story, false)
                    },
                    rowTag = "carousel_stories_row",
                )
            }
        }

        if (activeFilter == LibraryTrackFilter.ALL || activeFilter == LibraryTrackFilter.AUDIOBOOKS) {
            item {
                AudiobooksCarouselRow(
                    title = stringResource(R.string.section_audiobooks_carousel),
                    books = audioBooks,
                    onListenBook = { story ->
                        audio.playEffect(SoundEffectType.BOOK_OPEN)
                        audio.speakPrompt("Listen along to ${story.title}!")
                        onOpenReading(story, true)
                    },
                )
            }
        }

        if (activeFilter == LibraryTrackFilter.ALL || activeFilter == LibraryTrackFilter.NUMERACY) {
            item {
                NumeracyModulesCarouselRow(
                    title = stringResource(R.string.section_numeracy_carousel),
                    modules = numeracyModules,
                    onOpenModule = { story ->
                        audio.playEffect(SoundEffectType.BOOK_OPEN)
                        audio.speakPrompt("Math adventure! Let's explore ${story.title}!")
                        onOpenReading(story, false)
                    },
                )
            }
        }

        if (activeFilter == LibraryTrackFilter.ALL) {
            item {
                LibraryShelfRow(
                    title = stringResource(R.string.section_folktales_heritage),
                    books = folktales,
                    bookmarkedIds = session.bookmarkedStoryIds,
                    onToggleBookmark = { id ->
                        audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                        onToggleBookmark(id)
                    },
                    onOpenReading = { story ->
                        audio.playEffect(SoundEffectType.BOOK_OPEN)
                        audio.speakPrompt("Storytime! ${story.title}!")
                        onOpenReading(story, false)
                    },
                    rowTag = "carousel_folktales_row",
                )
            }

            item {
                LibraryShelfRow(
                    title = stringResource(R.string.section_science_adventures),
                    books = scienceAdventures,
                    bookmarkedIds = session.bookmarkedStoryIds,
                    onToggleBookmark = { id ->
                        audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                        onToggleBookmark(id)
                    },
                    onOpenReading = { story ->
                        audio.playEffect(SoundEffectType.BOOK_OPEN)
                        audio.speakPrompt("Adventure time! ${story.title}!")
                        onOpenReading(story, false)
                    },
                    rowTag = "carousel_science_row",
                )
            }
        }
    }
}

@Composable
private fun LibraryFilterPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        color = if (selected) MoeAmberAccent else MoeLavenderChip,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else MoeInkDark,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) Color.White else MoeInkDark,
            )
        }
    }
}

@Composable
private fun AudiobooksCarouselRow(
    title: String,
    books: List<MoeStory>,
    onListenBook: (MoeStory) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MoeInkDark,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("carousel_audiobooks_row"),
        ) {
            items(books, key = { "audio_${it.id}" }) { book ->
                Surface(
                    onClick = { onListenBook(book) },
                    color = MoeTileSky.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .width(204.dp)
                        .testTag("audiobook_card_${book.id}"),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Box {
                            Image(
                                painter = painterResource(
                                    id = book.coverResId ?: R.drawable.img_ola_ball_1797478454164,
                                ),
                                contentDescription = book.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(104.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                            Surface(
                                color = MoeNavy.copy(alpha = 0.90f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Headphones,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.badge_audiobook_minutes, book.durationMinutes),
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MoeInkDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = MoeAmberAccent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.btn_listen_now),
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                                    color = Color.White,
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
private fun NumeracyModulesCarouselRow(
    title: String,
    modules: List<MoeStory>,
    onOpenModule: (MoeStory) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MoeInkDark,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("carousel_numeracy_row"),
        ) {
            items(modules.indices.toList(), key = { idx -> "num_${modules[idx].id}" }) { idx ->
                val module = modules[idx]
                val cardBg = if (idx % 2 == 0) MoeTilePeach.copy(alpha = 0.55f) else MoeTileMint.copy(alpha = 0.35f)
                Surface(
                    onClick = { onOpenModule(module) },
                    color = cardBg,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .width(214.dp)
                        .testTag("numeracy_card_${module.id}"),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Box {
                            Image(
                                painter = painterResource(
                                    id = module.coverResId ?: R.drawable.img_bakery_muffins_1797478455838,
                                ),
                                contentDescription = module.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(82.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                            Surface(
                                color = MoeNavy.copy(alpha = 0.90f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.badge_numeracy_module, module.pages.size),
                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                )
                            }
                            Surface(
                                color = Color.White,
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(6.dp)
                                    .size(30.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Calculate,
                                        contentDescription = null,
                                        tint = MoeNavy,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = module.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MoeInkDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = module.summary,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                            color = MoeInkMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = MoeProgressGreen,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(R.string.btn_practice_math),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = Color.White,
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
private fun LibraryShelfRow(
    title: String,
    books: List<MoeStory>,
    bookmarkedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onOpenReading: (MoeStory) -> Unit,
    rowTag: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MoeInkDark,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(rowTag),
        ) {
            items(books, key = { it.id }) { book ->
                val isBookmarked = book.id in bookmarkedIds
                Surface(
                    onClick = { onOpenReading(book) },
                    color = MoeLavenderChip,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .width(192.dp)
                        .testTag("library_book_${book.id}"),
                ) {
                    Column {
                        Image(
                            painter = painterResource(
                                id = book.coverResId ?: R.drawable.img_ola_ball_1797478454164,
                            ),
                            contentDescription = book.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(108.dp),
                        )
                        Column(
                            modifier = Modifier.padding(
                                start = 10.dp,
                                end = 4.dp,
                                top = 10.dp,
                                bottom = 4.dp,
                            ),
                        ) {
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MoeInkDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = book.summary,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = MoeInkMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = MoeAmberAccent,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = book.rating.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MoeInkDark,
                                    )
                                }
                                IconButton(onClick = { onToggleBookmark(book.id) }) {
                                    Icon(
                                        imageVector = if (isBookmarked) {
                                            Icons.Rounded.Bookmark
                                        } else {
                                            Icons.Outlined.BookmarkBorder
                                        },
                                        contentDescription = stringResource(R.string.cd_bookmark_story),
                                        tint = if (isBookmarked) MoeAmberAccent else MoeInkDark,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
