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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayCircleOutline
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.ChildProfile
import com.example.data.MoeStory
import com.example.data.MoeUserSession
import com.example.data.SkillCategory
import com.example.ui.BookStoreSegment
import com.example.ui.ParentTab
import com.example.ui.components.ChildAvatarThumbnail
import com.example.ui.components.StoryReaderSheet
import com.example.ui.components.skillCategoryLabel
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeBackdropMid
import com.example.ui.theme.MoeBorderSubtle
import com.example.ui.theme.MoeBottomBarBg
import com.example.ui.theme.MoeCoralSoft
import com.example.ui.theme.MoeDividerBlue
import com.example.ui.theme.MoeGoldSoft
import com.example.ui.theme.MoeIndigoSoft
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeTealSoft
import com.example.ui.theme.MoeTextMutedOnNavy
import com.example.ui.theme.PlusJakartaDisplay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentHomeScreen(
    selectedTab: ParentTab,
    bookStoreSegment: BookStoreSegment,
    session: MoeUserSession,
    allStories: List<MoeStory>,
    recentlyViewedStories: List<MoeStory>,
    activeStory: MoeStory?,
    selectedChildDetail: ChildProfile?,
    isMenuOpen: Boolean,
    onSelectTab: (ParentTab) -> Unit,
    onSelectBookStoreSegment: (BookStoreSegment) -> Unit,
    onOpenAddChild: () -> Unit,
    onOpenChildDetail: (ChildProfile) -> Unit,
    onCloseChildDetail: () -> Unit,
    onRemoveChild: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenStory: (MoeStory) -> Unit,
    onCloseStory: () -> Unit,
    onOpenMenu: () -> Unit,
    onCloseMenu: () -> Unit,
    onOpenChildMode: (String?) -> Unit,
    onReplayIntro: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        activeStory != null -> BackHandler(onBack = onCloseStory)
        selectedChildDetail != null -> BackHandler(onBack = onCloseChildDetail)
        isMenuOpen -> BackHandler(onBack = onCloseMenu)
        selectedTab != ParentTab.HOME -> BackHandler { onSelectTab(ParentTab.HOME) }
    }

    val isBookStoreTab = selectedTab == ParentTab.STORIES || selectedTab == ParentTab.SAVED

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
                            start = if (isBookStoreTab) 12.dp else 20.dp,
                            end = 8.dp,
                            top = 8.dp,
                            bottom = 8.dp,
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isBookStoreTab) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(role = Role.Button) { onSelectTab(ParentTab.HOME) }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                                .testTag("bookstore_top_back_button"),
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
                        modifier = Modifier.testTag("parent_home_menu_button"),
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
                    Triple(ParentTab.HOME, Icons.Rounded.Home, R.string.nav_home),
                    Triple(ParentTab.STORIES, Icons.Rounded.AutoStories, R.string.nav_stories),
                    Triple(ParentTab.PROFILES, Icons.Rounded.People, R.string.nav_profiles),
                    Triple(ParentTab.SAVED, Icons.Rounded.Bookmark, R.string.nav_saved),
                )
                items.forEach { (tab, icon, labelRes) ->
                    val selected = selectedTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectTab(tab) },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = stringResource(labelRes),
                            )
                        },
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
                        modifier = Modifier.testTag("bottom_nav_${tab.name.lowercase()}"),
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

            when (selectedTab) {
                ParentTab.HOME -> ParentDashboardContent(
                    children = session.children,
                    allStories = allStories,
                    recentlyViewedStories = recentlyViewedStories,
                    onAddChildClick = onOpenAddChild,
                    onChildClick = onOpenChildDetail,
                    onViewAllProfiles = { onSelectTab(ParentTab.PROFILES) },
                    onShowAllStories = { onSelectTab(ParentTab.STORIES) },
                    onOpenStory = onOpenStory,
                    modifier = contentModifier,
                )
                ParentTab.STORIES, ParentTab.SAVED -> BookStoreContent(
                    segment = bookStoreSegment,
                    allStories = allStories,
                    bookmarkedIds = session.bookmarkedStoryIds,
                    onSelectSegment = onSelectBookStoreSegment,
                    onToggleBookmark = onToggleBookmark,
                    onOpenStory = onOpenStory,
                    modifier = contentModifier,
                )
                ParentTab.PROFILES -> ChildProfilesTab(
                    children = session.children,
                    onAddChildClick = onOpenAddChild,
                    onChildClick = onOpenChildDetail,
                    onRemoveChild = onRemoveChild,
                    modifier = contentModifier,
                )
            }
        }
    }

    if (activeStory != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onCloseStory,
            sheetState = sheetState,
            containerColor = Color.White,
        ) {
            StoryReaderSheet(
                story = activeStory,
                onClose = onCloseStory,
            )
        }
    }

    if (selectedChildDetail != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onCloseChildDetail,
            sheetState = sheetState,
            containerColor = Color.White,
        ) {
            ChildDetailSheet(
                child = selectedChildDetail,
                onOpenChildMode = { onOpenChildMode(selectedChildDetail.id) },
                onRemove = { onRemoveChild(selectedChildDetail.id) },
                onExploreStories = {
                    onCloseChildDetail()
                    onSelectTab(ParentTab.STORIES)
                },
            )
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
                    headlineContent = { Text(stringResource(R.string.nav_home)) },
                    leadingContent = { Icon(Icons.Rounded.Home, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTab(ParentTab.HOME) }
                        .testTag("menu_home"),
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.book_store_title)) },
                    leadingContent = { Icon(Icons.Rounded.AutoStories, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTab(ParentTab.STORIES) }
                        .testTag("menu_stories"),
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_add_child)) },
                    leadingContent = { Icon(Icons.Rounded.PersonAdd, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenAddChild() }
                        .testTag("menu_add_child"),
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_switch_to_child)) },
                    leadingContent = { Icon(Icons.Rounded.ChildCare, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenChildMode(null) }
                        .testTag("menu_switch_to_child"),
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.action_replay_intro)) },
                    leadingContent = { Icon(Icons.Rounded.PlayCircleOutline, contentDescription = null) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onReplayIntro() }
                        .testTag("menu_replay_intro"),
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ParentDashboardContent(
    children: List<ChildProfile>,
    allStories: List<MoeStory>,
    recentlyViewedStories: List<MoeStory>,
    onAddChildClick: () -> Unit,
    onChildClick: (ChildProfile) -> Unit,
    onViewAllProfiles: () -> Unit,
    onShowAllStories: () -> Unit,
    onOpenStory: (MoeStory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasChildren = children.isNotEmpty()

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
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
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                ) {
                    Text(
                        text = stringResource(R.string.parent_welcome_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            if (hasChildren) {
                                R.string.parent_welcome_active_subtitle
                            } else {
                                R.string.parent_welcome_empty_subtitle
                            },
                        ),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                        color = MoeTextMutedOnNavy,
                    )
                }
            }
        }

        if (!hasChildren) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.section_profile),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MoeInkDark,
                    )
                    Surface(
                        onClick = onAddChildClick,
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MoeBorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 112.dp)
                            .testTag("parent_home_empty_add_child_card"),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.action_add_child_plus),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MoeInkDark,
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderWithAction(
                        title = stringResource(R.string.section_explore_stories),
                        actionLabel = stringResource(R.string.action_show_all),
                        actionTestTag = "parent_home_show_all_stories",
                        onActionClick = onShowAllStories,
                    )
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MoeBorderSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        LazyRow(
                            contentPadding = PaddingValues(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(allStories, key = { it.id }) { story ->
                                CompactStoryPreviewCard(
                                    story = story,
                                    onClick = { onOpenStory(story) },
                                    modifier = Modifier.width(184.dp),
                                )
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderWithAction(
                        title = stringResource(R.string.section_recently_added_profile),
                        actionLabel = stringResource(R.string.action_view_all),
                        actionTestTag = "parent_home_view_all_profiles",
                        onActionClick = onViewAllProfiles,
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(children, key = { it.id }) { child ->
                            ChildMiniProfileTile(
                                child = child,
                                onClick = { onChildClick(child) },
                            )
                        }
                        item {
                            AddChildMiniTile(onClick = onAddChildClick)
                        }
                    }
                }
            }

            item {
                val featuredStories = if (recentlyViewedStories.isNotEmpty()) {
                    recentlyViewedStories
                } else {
                    allStories.take(2)
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderWithAction(
                        title = stringResource(R.string.section_recently_viewed),
                        actionLabel = stringResource(R.string.action_show_all),
                        actionTestTag = "parent_home_show_all_recent_stories",
                        onActionClick = onShowAllStories,
                    )
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MoeBorderSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val leadStory = featuredStories.first()
                        CompactStoryPreviewCard(
                            story = leadStory,
                            onClick = { onOpenStory(leadStory) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeaderWithAction(
    title: String,
    actionLabel: String,
    actionTestTag: String,
    onActionClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MoeInkDark,
        )
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = onActionClick)
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .testTag(actionTestTag),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = MoeAmberAccent,
            )
        }
    }
}

@Composable
private fun ChildMiniProfileTile(
    child: ChildProfile,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = MoeLavenderChip,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(104.dp)
            .testTag("child_tile_${child.id}"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ChildAvatarThumbnail(
                name = child.name,
                avatarFilePath = child.avatarFilePath,
                cornerRadius = 12.dp,
                modifier = Modifier.size(68.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = child.firstName,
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
private fun AddChildMiniTile(
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = MoeLavenderChip,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(104.dp)
            .testTag("parent_home_recent_add_child_card"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(68.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.action_add_child),
                        tint = MoeInkDark,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.action_add_child),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MoeInkDark,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CompactStoryPreviewCard(
    story: MoeStory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (artBg, badgeFg) = storyAccentColors(story.category)

    Surface(
        onClick = onClick,
        color = Color(0xFFF6F7F9),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.testTag("preview_story_${story.id}"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(artBg, MoeBackdropMid),
                        ),
                    ),
            ) {
                Image(
                    painter = painterResource(
                        id = story.coverResId ?: R.drawable.hero_miticha_pals,
                    ),
                    contentDescription = story.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Surface(
                    color = Color.White.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                ) {
                    Text(
                        text = skillCategoryLabel(story.category),
                        style = MaterialTheme.typography.labelMedium,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MoeInkDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${story.weekLabel} · ${story.durationMinutes} min",
                    style = MaterialTheme.typography.labelMedium,
                    color = MoeInkMuted,
                )
            }
        }
    }
}

@Composable
private fun ChildProfilesTab(
    children: List<ChildProfile>,
    onAddChildClick: () -> Unit,
    onChildClick: (ChildProfile) -> Unit,
    onRemoveChild: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.section_recently_added_profile),
                    style = MaterialTheme.typography.titleLarge,
                    color = MoeInkDark,
                )
                Button(
                    onClick = onAddChildClick,
                    colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("profiles_tab_add_child_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_add_child), color = Color.White)
                }
            }
        }

        if (children.isEmpty()) {
            item {
                Surface(
                    color = MoeLavenderChip.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.People,
                            contentDescription = null,
                            tint = MoeNavy,
                            modifier = Modifier.size(36.dp),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.profiles_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MoeInkDark,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.profiles_empty_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MoeInkMuted,
                        )
                    }
                }
            }
        } else {
            items(children, key = { it.id }) { child ->
                Surface(
                    onClick = { onChildClick(child) },
                    color = MoeLavenderChip,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ChildAvatarThumbnail(
                            name = child.name,
                            avatarFilePath = child.avatarFilePath,
                            cornerRadius = 12.dp,
                            modifier = Modifier.size(56.dp),
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = child.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MoeInkDark,
                            )
                            Text(
                                text = stringResource(
                                    R.string.add_child_preview_meta,
                                    child.age,
                                    child.classLevel,
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MoeInkMuted,
                            )
                        }
                        IconButton(onClick = { onRemoveChild(child.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.action_delete_profile),
                                tint = MoeInkMuted,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChildDetailSheet(
    child: ChildProfile,
    onOpenChildMode: () -> Unit,
    onRemove: () -> Unit,
    onExploreStories: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 8.dp),
    ) {
        Surface(
            color = MoeNavy,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ChildAvatarThumbnail(
                    name = child.name,
                    avatarFilePath = child.avatarFilePath,
                    cornerRadius = 14.dp,
                    modifier = Modifier.size(64.dp),
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = child.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            R.string.add_child_preview_meta,
                            child.age,
                            child.classLevel,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MoeTextMutedOnNavy,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onOpenChildMode,
            colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("child_detail_open_child_mode"),
        ) {
            Icon(Icons.Rounded.ChildCare, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.action_open_child_view), color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onRemove,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_delete_profile))
            }
            OutlinedButton(
                onClick = onExploreStories,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.book_store_title))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun storyAccentColors(category: SkillCategory): Pair<Color, Color> = when (category) {
    SkillCategory.SOFT_SKILLS -> MoeTealSoft to MoeInkDark
    SkillCategory.VALUES -> MoeGoldSoft to MoeInkDark
    SkillCategory.READING -> MoeIndigoSoft to MoeNavy
    SkillCategory.NUMERACY -> MoeCoralSoft to MoeInkDark
    SkillCategory.ALL -> MoeIndigoSoft to MoeNavy
}
