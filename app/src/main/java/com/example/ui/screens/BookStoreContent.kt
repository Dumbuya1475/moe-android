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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.audio.LocalMoeAudio
import com.example.audio.SoundEffectType
import com.example.data.BookStoreSection
import com.example.data.MoeStory
import com.example.data.MoeStoryCatalog
import com.example.data.MoeUserSession
import com.example.data.SkillCategory
import com.example.data.formatPriceSle
import com.example.ui.BookStoreSegment
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeBackdropMid
import com.example.ui.theme.MoeBorderSubtle
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeMatchMint
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen

private enum class StoreFilter {
    ALL,
    FREE,
    UNDER_3,
    OWNED,
    AUDIOBOOKS,
    NUMERACY,
}

@Composable
fun BookStoreContent(
    segment: BookStoreSegment,
    allStories: List<MoeStory>,
    session: MoeUserSession,
    onSelectSegment: (BookStoreSegment) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenBookDetail: (MoeStory) -> Unit,
    onOpenBagCheckout: () -> Unit,
    onOpenBundleCheckout: () -> Unit,
    onOpenTermPassCheckout: () -> Unit = {},
    onOpenVoucherSheet: () -> Unit = {},
    onOpenOrdersHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val audio = LocalMoeAudio.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var activeFilter by rememberSaveable { mutableStateOf(StoreFilter.ALL) }

    val unownedPaidBooks = remember(allStories, session.purchasedStoryIds, session.hasActiveTermPass) {
        allStories.filter { !session.isStoryOwned(it) }
    }
    val bundleDiscountedTotal = remember(unownedPaidBooks) {
        val raw = unownedPaidBooks.sumOf { it.priceCents }
        raw - (raw * 25) / 100
    }

    val filteredStories = remember(allStories, searchQuery, activeFilter, session.purchasedStoryIds) {
        val q = searchQuery.trim().lowercase()
        allStories.filter { book ->
            val matchesQuery = q.isEmpty() ||
                book.title.lowercase().contains(q) ||
                book.summary.lowercase().contains(q) ||
                book.author.lowercase().contains(q)
            val matchesFilter = when (activeFilter) {
                StoreFilter.ALL -> true
                StoreFilter.FREE -> book.isFree
                StoreFilter.UNDER_3 -> book.priceCents in 1..299
                StoreFilter.OWNED -> session.isStoryOwned(book)
                StoreFilter.AUDIOBOOKS -> book.hasAudiobook
                StoreFilter.NUMERACY -> book.category == SkillCategory.NUMERACY
            }
            matchesQuery && matchesFilter
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.book_store_title),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MoeInkDark,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        onOpenOrdersHistory()
                    },
                    color = MoeLavenderChip,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("bookstore_orders_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = MoeNavy,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.bookstore_orders_label),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MoeNavy,
                        )
                    }
                }

                Surface(
                    onClick = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        onOpenBagCheckout()
                    },
                    color = if (session.cartStoryIds.isNotEmpty()) MoeAmberAccent else MoeLavenderChip,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("bookstore_open_bag_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = stringResource(R.string.cd_open_bag),
                            tint = if (session.cartStoryIds.isNotEmpty()) Color.White else MoeInkDark,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.bookstore_bag_label, session.cartStoryIds.size),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (session.cartStoryIds.isNotEmpty()) Color.White else MoeInkDark,
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        BookStoreSegmentedControl(
            selectedSegment = segment,
            onSelectSegment = {
                audio.playEffect(SoundEffectType.TAP_POP)
                onSelectSegment(it)
            },
        )

        Spacer(modifier = Modifier.height(14.dp))

        when (segment) {
            BookStoreSegment.BUY_BOOKS -> {
                val recommended = filteredStories.filter { it.storeSection == BookStoreSection.RECOMMENDED }
                val folktales = filteredStories.filter { it.storeSection == BookStoreSection.FOLKTALES_HERITAGE }
                val funFamily = filteredStories.filter { it.storeSection == BookStoreSection.FUN_FAMILY }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("bookstore_list"),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Search bar
                    item {
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.bookstore_search_hint),
                                    color = MoeInkMuted,
                                    fontSize = 14.sp,
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = MoeNavy)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = null, tint = MoeInkMuted)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MoeLavenderChip,
                                unfocusedContainerColor = MoeLavenderChip,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bookstore_search_input"),
                        )
                    }

                    // Filter Pills + Wallet Balance
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            item {
                                Surface(
                                    color = MoeNavy,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.bookstore_wallet_pill,
                                                formatPriceSle(session.walletCreditCents),
                                            ),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                        )
                                    }
                                }
                            }
                            item {
                                Surface(
                                    onClick = {
                                        audio.playEffect(SoundEffectType.TAP_POP)
                                        onOpenVoucherSheet()
                                    },
                                    color = MoeMatchMint.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("bookstore_redeem_voucher_button"),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ConfirmationNumber,
                                            contentDescription = null,
                                            tint = MoeProgressGreen,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.bookstore_redeem_label),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MoeProgressGreen,
                                        )
                                    }
                                }
                            }
                            item {
                                Surface(
                                    color = MoeLavenderChip,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = MoeProgressGreen,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.bookstore_offline_pill),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MoeInkDark,
                                        )
                                    }
                                }
                            }
                            val filters = listOf(
                                StoreFilter.ALL to R.string.bookstore_filter_all,
                                StoreFilter.FREE to R.string.bookstore_filter_free,
                                StoreFilter.UNDER_3 to R.string.bookstore_filter_under_3,
                                StoreFilter.OWNED to R.string.bookstore_filter_owned,
                                StoreFilter.AUDIOBOOKS to R.string.bookstore_filter_audiobooks,
                                StoreFilter.NUMERACY to R.string.bookstore_filter_numeracy,
                            )
                            items(filters) { (filter, labelRes) ->
                                val selected = activeFilter == filter
                                Surface(
                                    onClick = {
                                        audio.playEffect(SoundEffectType.TAP_POP)
                                        activeFilter = filter
                                    },
                                    color = if (selected) MoeAmberAccent else MoeLavenderChip,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("bookstore_filter_${filter.name.lowercase()}"),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    ) {
                                        Text(
                                            text = stringResource(labelRes),
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            ),
                                            color = if (selected) Color.White else MoeInkDark,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Active Term Pass celebration OR Salone Term Pass & Bundle Offer
                    if (session.hasActiveTermPass && activeFilter == StoreFilter.ALL && searchQuery.isBlank()) {
                        item {
                            Surface(
                                color = MoeMatchMint.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, MoeProgressGreen.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("bookstore_term_pass_active_card"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.School,
                                        contentDescription = null,
                                        tint = MoeProgressGreen,
                                        modifier = Modifier.size(28.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.bookstore_term_pass_active_title),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MoeInkDark,
                                        )
                                        Text(
                                            text = stringResource(R.string.bookstore_term_pass_active_sub),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MoeInkMuted,
                                        )
                                    }
                                }
                            }
                        }
                    } else if (unownedPaidBooks.size >= 2 && activeFilter == StoreFilter.ALL && searchQuery.isBlank()) {
                        item {
                            Surface(
                                color = MoeNavy,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("bookstore_bundle_banner"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = MoeAmberAccent,
                                        )
                                        Text(
                                            text = stringResource(R.string.bookstore_bundle_title),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color.White,
                                        )
                                    }
                                    Text(
                                        text = stringResource(R.string.bookstore_bundle_subtitle),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.85f),
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Button(
                                            onClick = {
                                                audio.playEffect(SoundEffectType.BOOK_OPEN)
                                                onOpenTermPassCheckout()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("bookstore_term_pass_button"),
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    R.string.bookstore_term_pass_cta,
                                                    formatPriceSle(MoeStoryCatalog.TERM_PASS_PRICE_UNITS),
                                                ),
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                audio.playEffect(SoundEffectType.BOOK_OPEN)
                                                onOpenBundleCheckout()
                                            },
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("bookstore_bundle_buy_button"),
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    R.string.bookstore_bundle_cta,
                                                    formatPriceSle(bundleDiscountedTotal),
                                                ),
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (recommended.isNotEmpty()) {
                        item {
                            BookSectionRow(
                                title = stringResource(R.string.section_recommended),
                                books = recommended,
                                session = session,
                                onToggleBookmark = { id ->
                                    val added = id !in session.bookmarkedStoryIds
                                    audio.playEffect(
                                        if (added) SoundEffectType.SPARKLE_SUCCESS else SoundEffectType.TAP_POP,
                                    )
                                    onToggleBookmark(id)
                                },
                                onOpenBookDetail = { story ->
                                    audio.playEffect(SoundEffectType.BOOK_OPEN)
                                    onOpenBookDetail(story)
                                },
                            )
                        }
                    }
                    if (folktales.isNotEmpty()) {
                        item {
                            BookSectionRow(
                                title = stringResource(R.string.section_folktales_heritage),
                                books = folktales,
                                session = session,
                                onToggleBookmark = { id ->
                                    val added = id !in session.bookmarkedStoryIds
                                    audio.playEffect(
                                        if (added) SoundEffectType.SPARKLE_SUCCESS else SoundEffectType.TAP_POP,
                                    )
                                    onToggleBookmark(id)
                                },
                                onOpenBookDetail = { story ->
                                    audio.playEffect(SoundEffectType.BOOK_OPEN)
                                    onOpenBookDetail(story)
                                },
                            )
                        }
                    }
                    if (funFamily.isNotEmpty()) {
                        item {
                            BookSectionRow(
                                title = stringResource(R.string.section_fun_family),
                                books = funFamily,
                                session = session,
                                onToggleBookmark = { id ->
                                    val added = id !in session.bookmarkedStoryIds
                                    audio.playEffect(
                                        if (added) SoundEffectType.SPARKLE_SUCCESS else SoundEffectType.TAP_POP,
                                    )
                                    onToggleBookmark(id)
                                },
                                onOpenBookDetail = { story ->
                                    audio.playEffect(SoundEffectType.BOOK_OPEN)
                                    onOpenBookDetail(story)
                                },
                            )
                        }
                    }

                    if (filteredStories.isEmpty()) {
                        item {
                            Surface(
                                color = MoeLavenderChip.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "No matching books found. Try clearing your filter or search.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MoeInkDark,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(24.dp),
                                )
                            }
                        }
                    }
                }
            }

            BookStoreSegment.BOOKMARK -> {
                val bookmarkedStories = allStories.filter { it.id in session.bookmarkedStoryIds }
                if (bookmarkedStories.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Surface(
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                onSelectSegment(BookStoreSegment.BUY_BOOKS)
                            },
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
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 154.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("bookmark_grid"),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(bookmarkedStories, key = { it.id }) { book ->
                            BookStoreCard(
                                story = book,
                                session = session,
                                isBookmarked = true,
                                coverHeight = 114.dp,
                                onToggleBookmark = {
                                    audio.playEffect(SoundEffectType.TAP_POP)
                                    onToggleBookmark(book.id)
                                },
                                onClick = {
                                    audio.playEffect(SoundEffectType.BOOK_OPEN)
                                    onOpenBookDetail(book)
                                },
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
    session: MoeUserSession,
    onToggleBookmark: (String) -> Unit,
    onOpenBookDetail: (MoeStory) -> Unit,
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
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(books, key = { it.id }) { book ->
                BookStoreCard(
                    story = book,
                    session = session,
                    isBookmarked = book.id in session.bookmarkedStoryIds,
                    coverHeight = 112.dp,
                    onToggleBookmark = { onToggleBookmark(book.id) },
                    onClick = { onOpenBookDetail(book) },
                    modifier = Modifier.width(196.dp),
                )
            }
        }
    }
}

@Composable
private fun BookStoreCard(
    story: MoeStory,
    session: MoeUserSession,
    isBookmarked: Boolean,
    coverHeight: Dp,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isOwned = session.isStoryOwned(story)
    val (avgRating, totalReviews) = remember(story.id, session.userReviews) {
        MoeStoryCatalog.effectiveRating(story, session.userReviews)
    }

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
                        id = story.coverResId ?: R.drawable.img_ola_ball_1797478454164,
                    ),
                    contentDescription = story.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Surface(
                    color = if (isOwned) MoeProgressGreen else MoeAmberAccent,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                ) {
                    Text(
                        text = when {
                            story.isFree -> stringResource(R.string.price_free_starter)
                            isOwned -> stringResource(R.string.badge_owned)
                            else -> formatPriceSle(story.priceCents)
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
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
                    text = "${story.classLevelTag} · ${story.summary}",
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
                            text = "$avgRating ($totalReviews)",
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

