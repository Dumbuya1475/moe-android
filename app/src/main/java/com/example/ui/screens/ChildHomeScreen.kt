package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BookStoreSection
import com.example.data.BuddyMessage
import com.example.data.MoeStory
import com.example.data.MoeUserSession
import com.example.ui.ChildTab
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeBorderSubtle
import com.example.ui.theme.MoeBottomBarBg
import com.example.ui.theme.MoeDividerBlue
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeProgressTrack
import com.example.ui.theme.MoeTextMutedOnNavy
import com.example.ui.theme.MoeTileLavender
import com.example.ui.theme.MoeTileMint
import com.example.ui.theme.MoeTilePeach
import com.example.ui.theme.MoeTileSky
import com.example.ui.theme.MoeTileSurface
import com.example.ui.theme.PlusJakartaDisplay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildShellScreen(
    childTab: ChildTab,
    session: MoeUserSession,
    allStories: List<MoeStory>,
    gamesModeIsMediaDetective: Boolean,
    buddyMessages: List<BuddyMessage>,
    isMenuOpen: Boolean,
    onSelectChildTab: (ChildTab, Boolean) -> Unit,
    onOpenReading: (MoeStory) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onAwardGameStar: () -> Unit,
    onAskMiTicha: (String) -> Unit,
    onOpenMenu: () -> Unit,
    onCloseMenu: () -> Unit,
    onSwitchToParent: () -> Unit,
    onReplayIntro: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        isMenuOpen -> BackHandler(onBack = onCloseMenu)
        childTab != ChildTab.HOME -> BackHandler { onSelectChildTab(ChildTab.HOME, false) }
        else -> BackHandler(onBack = onSwitchToParent)
    }

    val showBackHeader = childTab == ChildTab.LIBRARY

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
                        .padding(
                            start = if (showBackHeader) 12.dp else 20.dp,
                            end = 8.dp,
                            top = 8.dp,
                            bottom = 8.dp,
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (showBackHeader) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(role = Role.Button) {
                                    onSelectChildTab(ChildTab.HOME, false)
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                                .testTag("child_library_top_back_button"),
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
                    } else {
                        Text(
                            text = stringResource(R.string.brand_wordmark),
                            fontFamily = PlusJakartaDisplay,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            letterSpacing = 0.4.sp,
                            color = MoeInkDark,
                        )
                    }

                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier.testTag("child_home_menu_button"),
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
            NavigationBar(
                containerColor = MoeBottomBarBg,
                windowInsets = WindowInsets(0, 0, 0, 0),
                modifier = Modifier.navigationBarsPadding(),
            ) {
                val items = listOf(
                    Triple(ChildTab.HOME, Icons.Rounded.Home, R.string.nav_home),
                    Triple(ChildTab.LIBRARY, Icons.Rounded.AutoStories, R.string.child_nav_library),
                    Triple(ChildTab.GAMES, Icons.Rounded.Extension, R.string.child_nav_games),
                    Triple(ChildTab.MITICHA, Icons.Rounded.SmartToy, R.string.child_nav_miticha),
                )
                items.forEach { (tab, icon, labelRes) ->
                    NavigationBarItem(
                        selected = childTab == tab,
                        onClick = { onSelectChildTab(tab, false) },
                        icon = { Icon(imageVector = icon, contentDescription = stringResource(labelRes)) },
                        label = {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MoeNavy,
                            selectedTextColor = MoeNavy,
                            indicatorColor = MoeLavenderChip,
                            unselectedIconColor = MoeInkMuted,
                            unselectedTextColor = MoeInkMuted,
                        ),
                        modifier = Modifier.testTag("child_nav_${tab.name.lowercase()}"),
                    )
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
            val contentModifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()

            when (childTab) {
                ChildTab.HOME -> ChildHomeContent(
                    session = session,
                    allStories = allStories,
                    onOpenLibrary = { onSelectChildTab(ChildTab.LIBRARY, false) },
                    onOpenWordGames = { onSelectChildTab(ChildTab.GAMES, false) },
                    onOpenMediaDetective = { onSelectChildTab(ChildTab.GAMES, true) },
                    onOpenMiTicha = { onSelectChildTab(ChildTab.MITICHA, false) },
                    onOpenReading = onOpenReading,
                    modifier = contentModifier,
                )
                ChildTab.LIBRARY -> ChildLibraryContent(
                    session = session,
                    allStories = allStories,
                    onOpenReading = onOpenReading,
                    onToggleBookmark = onToggleBookmark,
                    modifier = contentModifier,
                )
                ChildTab.GAMES -> ChildGamesContent(
                    startWithMediaDetective = gamesModeIsMediaDetective,
                    totalStars = session.gameStars,
                    onAwardStar = onAwardGameStar,
                    modifier = contentModifier,
                )
                ChildTab.MITICHA -> AskMiTichaContent(
                    messages = buddyMessages,
                    onSendQuestion = onAskMiTicha,
                    modifier = contentModifier,
                )
            }
        }
    }

    if (isMenuOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onCloseMenu,
            sheetState = sheetState,
            containerColor = Color.White,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = stringResource(R.string.brand_wordmark),
                    style = MaterialTheme.typography.titleLarge,
                    color = MoeNavy,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.storybook_library_title)) },
                    leadingContent = { Icon(Icons.Rounded.AutoStories, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectChildTab(ChildTab.LIBRARY, false) },
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_switch_to_parent)) },
                    leadingContent = { Icon(Icons.Rounded.SupervisorAccount, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onSwitchToParent)
                        .testTag("menu_switch_to_parent"),
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_replay_intro)) },
                    leadingContent = { Icon(Icons.Rounded.PlayCircleOutline, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onReplayIntro),
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ChildHomeContent(
    session: MoeUserSession,
    allStories: List<MoeStory>,
    onOpenLibrary: () -> Unit,
    onOpenWordGames: () -> Unit,
    onOpenMediaDetective: () -> Unit,
    onOpenMiTicha: () -> Unit,
    onOpenReading: (MoeStory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeBook = allStories.firstOrNull { it.id == session.currentReadingStoryId }
    val totalPages = allStories.sumOf { it.pages.size }.coerceAtLeast(1)
    val pagesRead = session.storyPageProgress.values.sum()
    val progressFraction = if (activeBook == null) {
        0.58f
    } else {
        (0.25f + (pagesRead.toFloat() / totalPages.toFloat()) * 0.75f).coerceIn(0.25f, 1f)
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Surface(
                color = MoeNavy,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                ) {
                    Text(
                        text = stringResource(R.string.child_welcome_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.child_welcome_subtitle),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                        color = MoeTextMutedOnNavy,
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MoeProgressTrack),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MoeProgressGreen),
                        )
                    }
                }
            }
        }

        if (activeBook != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.section_continue_learning),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MoeInkDark,
                    )
                    Surface(
                        color = MoeTileSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("child_continue_reading_card"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(
                                painter = painterResource(
                                    id = activeBook.coverResId ?: R.drawable.book_cover_anansi_hare,
                                ),
                                contentDescription = activeBook.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeBook.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = MoeInkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.continue_reading_subtitle),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = MoeInkMuted,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { onOpenReading(activeBook) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("child_home_continue_reading_button"),
                                ) {
                                    Text(
                                        text = stringResource(R.string.btn_continue_reading),
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(
                        if (activeBook == null) {
                            R.string.section_start_learning
                        } else {
                            R.string.section_continue_learning
                        },
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MoeInkDark,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ChildLearningTile(
                        title = stringResource(R.string.tile_reading_corner),
                        subtitle = stringResource(R.string.tile_reading_corner_sub, allStories.size),
                        badgeColor = MoeTilePeach,
                        icon = Icons.Rounded.MenuBook,
                        onClick = onOpenLibrary,
                        testTag = "tile_reading_corner",
                        modifier = Modifier.weight(1f),
                    )
                    ChildLearningTile(
                        title = stringResource(R.string.tile_word_games),
                        subtitle = stringResource(R.string.tile_word_games_sub),
                        badgeColor = MoeTileMint,
                        icon = Icons.Rounded.Extension,
                        onClick = onOpenWordGames,
                        testTag = "tile_word_games",
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ChildLearningTile(
                        title = stringResource(R.string.tile_media_detective),
                        subtitle = stringResource(R.string.tile_media_detective_sub, session.mediaLevel),
                        badgeColor = MoeTileSky,
                        icon = Icons.Rounded.Security,
                        onClick = onOpenMediaDetective,
                        testTag = "tile_media_detective",
                        modifier = Modifier.weight(1f),
                    )
                    ChildLearningTile(
                        title = stringResource(R.string.tile_ask_miticha),
                        subtitle = stringResource(R.string.tile_ask_miticha_sub),
                        badgeColor = MoeTileLavender,
                        icon = Icons.Rounded.AutoAwesome,
                        onClick = onOpenMiTicha,
                        testTag = "tile_ask_miticha",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        if (activeBook == null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.section_pick_story),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MoeInkDark,
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(allStories, key = { it.id }) { story ->
                            PickStoryCard(
                                story = story,
                                onClick = { onOpenReading(story) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChildLearningTile(
    title: String,
    subtitle: String,
    badgeColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = MoeTileSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.testTag(testTag),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Surface(
                color = badgeColor,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MoeInkDark,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MoeInkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                    color = MoeInkMuted,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MoeInkDark,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun PickStoryCard(
    story: MoeStory,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = MoeTileSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MoeNavy.copy(alpha = 0.55f)),
        modifier = Modifier
            .width(196.dp)
            .testTag("pick_story_${story.id}"),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Image(
                painter = painterResource(
                    id = story.coverResId ?: R.drawable.book_cover_anansi_hare,
                ),
                contentDescription = story.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = story.title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MoeInkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ChildLibraryContent(
    session: MoeUserSession,
    allStories: List<MoeStory>,
    onOpenReading: (MoeStory) -> Unit,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val featured = allStories.firstOrNull { it.id == session.currentReadingStoryId }
        ?: allStories.firstOrNull { it.id == "story_brave_girl" }
        ?: allStories.first()
    val folktales = allStories.filter {
        it.storeSection == BookStoreSection.FOLKTALES_HERITAGE || it.id == "story_brave_girl"
    }
    val scienceAdventures = allStories.filter { it.isScienceAdventure }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.storybook_library_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MoeInkDark,
                )

                Surface(
                    onClick = { onOpenReading(featured) },
                    color = MoeLavenderChip,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_featured_card"),
                ) {
                    Column {
                        Image(
                            painter = painterResource(
                                id = featured.coverResId ?: R.drawable.book_cover_brave_girl,
                            ),
                            contentDescription = featured.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(156.dp),
                        )
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = featured.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MoeInkDark,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { onOpenReading(featured) },
                                colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("library_featured_continue_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.btn_continue_reading),
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            LibraryShelfRow(
                title = stringResource(R.string.section_folktales_heritage),
                books = folktales,
                bookmarkedIds = session.bookmarkedStoryIds,
                onToggleBookmark = onToggleBookmark,
                onOpenReading = onOpenReading,
            )
        }

        item {
            LibraryShelfRow(
                title = stringResource(R.string.section_science_adventures),
                books = scienceAdventures,
                bookmarkedIds = session.bookmarkedStoryIds,
                onToggleBookmark = onToggleBookmark,
                onOpenReading = onOpenReading,
            )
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
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MoeInkDark,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(books, key = { it.id }) { book ->
                val isBookmarked = book.id in bookmarkedIds
                Surface(
                    onClick = { onOpenReading(book) },
                    color = MoeLavenderChip,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .width(166.dp)
                        .testTag("library_book_${book.id}"),
                ) {
                    Column {
                        Image(
                            painter = painterResource(
                                id = book.coverResId ?: R.drawable.book_cover_brave_girl,
                            ),
                            contentDescription = book.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp),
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
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MoeInkDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = book.summary,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = MoeInkMuted,
                                maxLines = 1,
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
