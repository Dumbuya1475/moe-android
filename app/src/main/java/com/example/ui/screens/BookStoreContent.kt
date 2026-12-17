package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BookStoreSection
import com.example.data.MoeStory
import com.example.ui.BookStoreSegment
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeBackdropMid
import com.example.ui.theme.MoeBorderSubtle
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip

@Composable
fun BookStoreContent(
    segment: BookStoreSegment,
    allStories: List<MoeStory>,
    bookmarkedIds: Set<String>,
    onSelectSegment: (BookStoreSegment) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenStory: (MoeStory) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.book_store_title),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MoeInkDark,
        )
        Spacer(modifier = Modifier.height(14.dp))

        BookStoreSegmentedControl(
            selectedSegment = segment,
            onSelectSegment = onSelectSegment,
        )

        Spacer(modifier = Modifier.height(18.dp))

        when (segment) {
            BookStoreSegment.BUY_BOOKS -> {
                val recommended = allStories.filter { it.storeSection == BookStoreSection.RECOMMENDED }
                val folktales = allStories.filter { it.storeSection == BookStoreSection.FOLKTALES_HERITAGE }
                val funFamily = allStories.filter { it.storeSection == BookStoreSection.FUN_FAMILY }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    if (recommended.isNotEmpty()) {
                        item {
                            BookSectionRow(
                                title = stringResource(R.string.section_recommended),
                                books = recommended,
                                bookmarkedIds = bookmarkedIds,
                                onToggleBookmark = onToggleBookmark,
                                onOpenStory = onOpenStory,
                            )
                        }
                    }
                    if (folktales.isNotEmpty()) {
                        item {
                            BookSectionRow(
                                title = stringResource(R.string.section_folktales_heritage),
                                books = folktales,
                                bookmarkedIds = bookmarkedIds,
                                onToggleBookmark = onToggleBookmark,
                                onOpenStory = onOpenStory,
                            )
                        }
                    }
                    if (funFamily.isNotEmpty()) {
                        item {
                            BookSectionRow(
                                title = stringResource(R.string.section_fun_family),
                                books = funFamily,
                                bookmarkedIds = bookmarkedIds,
                                onToggleBookmark = onToggleBookmark,
                                onOpenStory = onOpenStory,
                            )
                        }
                    }
                }
            }

            BookStoreSegment.BOOKMARK -> {
                val bookmarkedStories = allStories.filter { it.id in bookmarkedIds }
                if (bookmarkedStories.isEmpty()) {
                    Surface(
                        onClick = { onSelectSegment(BookStoreSegment.BUY_BOOKS) },
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MoeBorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 210.dp)
                            .testTag("bookmark_empty_card"),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.bookmark_empty_message),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                ),
                                color = MoeInkDark,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_add_book_from_empty),
                                tint = MoeInkDark,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 154.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bookmark_grid"),
                        contentPadding = PaddingValues(bottom = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(bookmarkedStories, key = { it.id }) { book ->
                            BookStoreCard(
                                story = book,
                                isBookmarked = true,
                                coverHeight = 114.dp,
                                onToggleBookmark = { onToggleBookmark(book.id) },
                                onClick = { onOpenStory(book) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookStoreSegmentedControl(
    selectedSegment: BookStoreSegment,
    onSelectSegment: (BookStoreSegment) -> Unit,
) {
    Surface(
        color = MoeLavenderChip,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
        ) {
            BookStoreSegmentItem(
                label = stringResource(R.string.tab_buy_books),
                selected = selectedSegment == BookStoreSegment.BUY_BOOKS,
                onClick = { onSelectSegment(BookStoreSegment.BUY_BOOKS) },
                testTag = "bookstore_tab_buy_books",
                modifier = Modifier.weight(1f),
            )
            BookStoreSegmentItem(
                label = stringResource(R.string.tab_bookmark),
                selected = selectedSegment == BookStoreSegment.BOOKMARK,
                onClick = { onSelectSegment(BookStoreSegment.BOOKMARK) },
                testTag = "bookstore_tab_bookmark",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BookStoreSegmentItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) MoeAmberAccent else Color.Transparent)
            .clickable(role = Role.Tab, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) Color.White else MoeInkDark,
        )
    }
}

@Composable
private fun BookSectionRow(
    title: String,
    books: List<MoeStory>,
    bookmarkedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onOpenStory: (MoeStory) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MoeInkDark,
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(books, key = { it.id }) { book ->
                BookStoreCard(
                    story = book,
                    isBookmarked = book.id in bookmarkedIds,
                    coverHeight = 104.dp,
                    onToggleBookmark = { onToggleBookmark(book.id) },
                    onClick = { onOpenStory(book) },
                    modifier = Modifier.width(166.dp),
                )
            }
        }
    }
}

@Composable
private fun BookStoreCard(
    story: MoeStory,
    isBookmarked: Boolean,
    coverHeight: Dp,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = MoeLavenderChip,
        shape = RoundedCornerShape(14.dp),
        shadowElevation = 1.dp,
        modifier = modifier.testTag("bookstore_card_${story.id}"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(coverHeight)
                    .background(MoeBackdropMid),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(
                        id = story.coverResId ?: R.drawable.book_cover_brave_girl,
                    ),
                    contentDescription = story.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 4.dp, top = 10.dp, bottom = 4.dp),
            ) {
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MoeInkDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 6.dp),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = story.summary,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MoeInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 6.dp),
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
                            text = story.rating.toString(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = MoeInkDark,
                        )
                    }

                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookstore_bookmark_${story.id}"),
                    ) {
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
