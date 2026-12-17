package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.BookReview
import com.example.data.MoeStory
import com.example.data.MoeStoryCatalog
import com.example.data.MoeUserSession
import com.example.data.formatPriceSle
import com.example.ui.components.skillCategoryLabel
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeBorderSubtle
import com.example.ui.theme.MoeDividerBlue
import com.example.ui.theme.MoeGoldSoft
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeMatchMint
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen
import com.example.ui.theme.MoeProgressTrack
import com.example.ui.theme.MoeTileSky
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookPurchaseScreen(
    story: MoeStory,
    allStories: List<MoeStory>,
    session: MoeUserSession,
    onBack: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleCartItem: (String) -> Unit,
    onBuyNow: (MoeStory) -> Unit,
    onOpenTermPassCheckout: () -> Unit = {},
    onOpenVoucherSheet: () -> Unit = {},
    onOpenBagCheckout: () -> Unit,
    onPreviewOrReadBook: (MoeStory) -> Unit,
    onToggleOfflineDownload: (String) -> Unit,
    onSubmitReview: (storyId: String, reviewerName: String, stars: Int, comment: String, tags: List<String>) -> Unit,
    onSelectRelatedBook: (MoeStory) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val audio = LocalMoeAudio.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val isOwned = session.isStoryOwned(story)
    val isBookmarked = story.id in session.bookmarkedStoryIds
    val isInBag = story.id in session.cartStoryIds
    val isDownloaded = story.id in session.downloadedStoryIds

    val (avgRating, totalReviews) = remember(story.id, session.userReviews) {
        MoeStoryCatalog.effectiveRating(story, session.userReviews)
    }
    val combinedReviews = remember(story.id, session.userReviews) {
        MoeStoryCatalog.combinedReviewsFor(story, session.userReviews)
    }
    val existingUserReview = session.userReviews[story.id]

    var draftStars by rememberSaveable(story.id, existingUserReview?.stars) {
        mutableIntStateOf(existingUserReview?.stars ?: 5)
    }
    var draftComment by rememberSaveable(story.id, existingUserReview?.comment) {
        mutableStateOf(existingUserReview?.comment.orEmpty())
    }
    val quickTags = listOf("Fun Story", "Great Audio", "Teaches Values", "Easy to Read")
    var selectedTags by rememberSaveable(story.id, existingUserReview?.tags) {
        mutableStateOf(existingUserReview?.tags ?: listOf("Fun Story"))
    }
    var ratingSavedBanner by remember(story.id) { mutableStateOf(false) }

    val relatedBooks = remember(story.id, allStories) {
        allStories.filter { it.id != story.id }.take(6)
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
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                onBack()
                            },
                            modifier = Modifier.testTag("book_detail_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back_button),
                                tint = MoeInkDark,
                            )
                        }
                        Text(
                            text = stringResource(R.string.book_detail_title),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MoeInkDark,
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                audio.playEffect(
                                    if (!isBookmarked) SoundEffectType.SPARKLE_SUCCESS else SoundEffectType.TAP_POP,
                                )
                                onToggleBookmark(story.id)
                            },
                            modifier = Modifier.testTag("book_detail_bookmark_button"),
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = stringResource(R.string.cd_bookmark_story),
                                tint = if (isBookmarked) MoeAmberAccent else MoeInkDark,
                            )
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
                                .padding(end = 6.dp)
                                .testTag("book_detail_bag_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingBag,
                                    contentDescription = stringResource(R.string.cd_open_bag),
                                    tint = if (session.cartStoryIds.isNotEmpty()) Color.White else MoeInkDark,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.bookstore_bag_label, session.cartStoryIds.size),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (session.cartStoryIds.isNotEmpty()) Color.White else MoeInkDark,
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = MoeDividerBlue)
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .imePadding()
                    .testTag("book_purchase_list"),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Hero Cover Card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(228.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MoeNavy),
                    ) {
                        Image(
                            painter = painterResource(
                                id = story.coverResId ?: R.drawable.img_ola_ball_1797478454164,
                            ),
                            contentDescription = story.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.25f),
                                            Color.Transparent,
                                            MoeNavy.copy(alpha = 0.72f),
                                        ),
                                    ),
                                ),
                        )

                        // Top badges
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = story.badgeLabel ?: skillCategoryLabel(story.category),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MoeNavy,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }

                            Surface(
                                color = if (isOwned) MoeProgressGreen else MoeAmberAccent,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("book_detail_price_badge"),
                            ) {
                                Text(
                                    text = when {
                                        story.isFree -> stringResource(R.string.price_free_starter)
                                        isOwned -> stringResource(R.string.badge_owned)
                                        else -> formatPriceSle(story.priceCents)
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                )
                            }
                        }

                        // Bottom info strip on cover
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomStart)
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MetaPill(text = story.classLevelTag)
                            if (story.hasAudiobook) {
                                MetaPill(
                                    text = "${story.durationMinutes} min audio",
                                    icon = Icons.Rounded.Headphones,
                                )
                            }
                            MetaPill(
                                text = "0 MB Offline",
                                icon = Icons.Rounded.MenuBook,
                            )
                        }
                    }
                }

                // Title, Author, Rating Anchor
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = story.title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = MoeInkDark,
                        )
                        Text(
                            text = stringResource(R.string.book_detail_by_author, story.author),
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                            color = MoeInkMuted,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                scope.launch { listState.animateScrollToItem(5) }
                            },
                            color = MoeGoldSoft.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("book_detail_rating_summary_pill"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                repeat(5) { idx ->
                                    Icon(
                                        imageVector = if (idx < avgRating.toInt()) Icons.Rounded.Star else Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (idx + 0.4 <= avgRating) MoeAmberAccent else MoeBorderSubtle,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "$avgRating",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MoeInkDark,
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.book_detail_reviews_count, totalReviews),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MoeInkMuted,
                                )
                            }
                        }
                    }
                }

                // Purchase & Sample Action Card
                item {
                    Surface(
                        color = MoeLavenderChip.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MoeBorderSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (isOwned) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MoeProgressGreen,
                                    )
                                    Text(
                                        text = if (story.isFree) {
                                            "Included free in your family library"
                                        } else {
                                            "Purchased & unlocked for all child profiles"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MoeProgressGreen,
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Button(
                                        onClick = {
                                            audio.playEffect(SoundEffectType.BOOK_OPEN)
                                            audio.speakPrompt("Opening ${story.title}!")
                                            onPreviewOrReadBook(story)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("book_detail_read_full_button"),
                                    ) {
                                        Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = Color.White)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.book_detail_read_full),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            audio.playEffect(
                                                if (!isDownloaded) SoundEffectType.SPARKLE_SUCCESS else SoundEffectType.TAP_POP,
                                            )
                                            onToggleOfflineDownload(story.id)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("book_detail_offline_button"),
                                    ) {
                                        Icon(
                                            imageVector = if (isDownloaded) Icons.Rounded.CloudDone else Icons.Rounded.CloudDownload,
                                            contentDescription = null,
                                            tint = if (isDownloaded) MoeProgressGreen else MoeNavy,
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(
                                                if (isDownloaded) R.string.book_detail_saved_offline else R.string.book_detail_save_offline,
                                            ),
                                            color = if (isDownloaded) MoeProgressGreen else MoeNavy,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(
                                            text = formatPriceSle(story.priceCents),
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                            ),
                                            color = MoeInkDark,
                                        )
                                        Text(
                                            text = stringResource(R.string.checkout_promo_hint),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MoeProgressGreen,
                                        )
                                    }
                                    Surface(
                                        color = MoeTileSky,
                                        shape = RoundedCornerShape(50),
                                    ) {
                                        Text(
                                            text = "Full Story + Audio · Offline",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MoeNavy,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            audio.playEffect(
                                                if (!isInBag) SoundEffectType.SPARKLE_SUCCESS else SoundEffectType.TAP_POP,
                                            )
                                            audio.speakPrompt(
                                                if (!isInBag) "Added ${story.title} to bag!" else "Removed from bag.",
                                            )
                                            onToggleCartItem(story.id)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(
                                            1.5.dp,
                                            if (isInBag) MoeProgressGreen else MoeNavy,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("book_detail_add_to_bag_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ShoppingBag,
                                            contentDescription = null,
                                            tint = if (isInBag) MoeProgressGreen else MoeNavy,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(
                                                if (isInBag) R.string.book_detail_in_bag else R.string.book_detail_add_to_bag,
                                            ),
                                            color = if (isInBag) MoeProgressGreen else MoeNavy,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            audio.playEffect(SoundEffectType.BOOK_OPEN)
                                            onBuyNow(story)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1.15f)
                                            .heightIn(min = 48.dp)
                                            .testTag("book_detail_buy_now_button"),
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.book_detail_buy_now,
                                                formatPriceSle(story.priceCents),
                                            ),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            audio.playEffect(SoundEffectType.BOOK_OPEN)
                                            onOpenTermPassCheckout()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .heightIn(min = 48.dp)
                                            .testTag("book_detail_term_pass_button"),
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.bookstore_term_pass_cta,
                                                formatPriceSle(MoeStoryCatalog.TERM_PASS_PRICE_UNITS),
                                            ),
                                            color = MoeNavy,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            audio.playEffect(SoundEffectType.TAP_POP)
                                            onOpenVoucherSheet()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(0.9f)
                                            .heightIn(min = 48.dp)
                                            .testTag("book_detail_voucher_button"),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.bookstore_redeem_label),
                                            color = MoeProgressGreen,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            audio.playEffect(SoundEffectType.BOOK_OPEN)
                                            onPreviewOrReadBook(story)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .heightIn(min = 48.dp)
                                            .testTag("book_detail_preview_sample_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MenuBook,
                                            contentDescription = null,
                                            tint = MoeNavy,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.book_detail_preview_sample),
                                            color = MoeNavy,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            audio.playEffect(SoundEffectType.TAP_POP)
                                            val sampleLine = story.pages.firstOrNull()?.text ?: story.summary
                                            audio.speakPassage("${story.title}. $sampleLine", "sample_${story.id}")
                                        },
                                        enabled = audio.ttsReady,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(0.9f)
                                            .heightIn(min = 48.dp)
                                            .testTag("book_detail_listen_sample_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = null,
                                            tint = MoeNavy,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.book_detail_listen_sample),
                                            color = MoeNavy,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // About & What Kids Learn
                item {
                    Surface(
                        color = Color(0xFFF7F8FA),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.book_detail_about),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MoeInkDark,
                            )
                            Text(
                                text = story.summary,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, lineHeight = 22.sp),
                                color = MoeInkDark,
                            )
                            if (story.learningHighlights.isNotEmpty()) {
                                HorizontalDivider(color = MoeDividerBlue)
                                Text(
                                    text = stringResource(R.string.book_detail_what_kids_learn),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MoeNavy,
                                )
                                story.learningHighlights.forEach { bullet ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = MoeProgressGreen,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = bullet,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MoeInkDark,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Rating Distribution Summary Card
                item {
                    RatingBreakdownCard(
                        avgRating = avgRating,
                        totalReviews = totalReviews,
                        userStars = existingUserReview?.stars,
                    )
                }

                // Interactive Rate & Review Card
                item {
                    Surface(
                        color = MoeLavenderChip.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MoeBorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rate_book_section"),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.book_detail_rate_heading),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MoeInkDark,
                            )
                            Text(
                                text = stringResource(R.string.book_detail_your_rating),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MoeInkMuted,
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                (1..5).forEach { star ->
                                    val filled = star <= draftStars
                                    IconButton(
                                        onClick = {
                                            draftStars = star
                                            ratingSavedBanner = false
                                            audio.playEffect(
                                                if (star >= 4) SoundEffectType.SPARKLE_SUCCESS else SoundEffectType.TAP_POP,
                                            )
                                            audio.speakPrompt("$star stars!")
                                        },
                                        modifier = Modifier.testTag("rate_star_$star"),
                                    ) {
                                        Icon(
                                            imageVector = if (filled) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                            contentDescription = stringResource(R.string.cd_star_rating, star),
                                            tint = if (filled) MoeAmberAccent else MoeInkMuted,
                                            modifier = Modifier.size(34.dp),
                                        )
                                    }
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                quickTags.forEach { tag ->
                                    val selected = tag in selectedTags
                                    Surface(
                                        onClick = {
                                            audio.playEffect(SoundEffectType.TAP_POP)
                                            selectedTags = if (selected) selectedTags - tag else selectedTags + tag
                                        },
                                        color = if (selected) MoeNavy else Color.White,
                                        shape = RoundedCornerShape(50),
                                        border = if (selected) null else BorderStroke(1.dp, MoeBorderSubtle),
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        ) {
                                            Text(
                                                text = tag,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) Color.White else MoeInkDark,
                                            )
                                        }
                                    }
                                }
                            }

                            TextField(
                                value = draftComment,
                                onValueChange = {
                                    draftComment = it
                                    ratingSavedBanner = false
                                },
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.book_detail_review_hint),
                                        color = MoeInkMuted,
                                    )
                                },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("rate_review_input"),
                            )

                            AnimatedVisibility(visible = ratingSavedBanner) {
                                Surface(
                                    color = MoeMatchMint.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MoeProgressGreen)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.book_detail_rating_saved),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MoeInkDark,
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    val reviewer = session.children.firstOrNull()?.firstName?.let {
                                        "$it's Family"
                                    } ?: "Parent Reviewer"
                                    onSubmitReview(
                                        story.id,
                                        reviewer,
                                        draftStars,
                                        draftComment,
                                        selectedTags,
                                    )
                                    ratingSavedBanner = true
                                    audio.playCelebration("Thank you for rating ${story.title}!")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("submit_rating_button"),
                            ) {
                                Text(
                                    text = stringResource(
                                        if (existingUserReview != null) {
                                            R.string.book_detail_update_rating
                                        } else {
                                            R.string.book_detail_submit_rating
                                        },
                                    ),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                // Family & Teacher Reviews List
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.book_detail_reviews_heading),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MoeInkDark,
                        )
                        combinedReviews.forEach { review ->
                            ReviewCard(review = review)
                        }
                    }
                }

                // You May Also Like horizontal carousel
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.book_detail_more_like_this),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MoeInkDark,
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            items(relatedBooks, key = { it.id }) { related ->
                                val relatedOwned = session.isStoryOwned(related)
                                Surface(
                                    onClick = {
                                        audio.playEffect(SoundEffectType.TAP_POP)
                                        onSelectRelatedBook(related)
                                    },
                                    color = MoeLavenderChip,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .width(166.dp)
                                        .testTag("related_book_${related.id}"),
                                ) {
                                    Column {
                                        Image(
                                            painter = painterResource(
                                                id = related.coverResId ?: R.drawable.img_ola_ball_1797478454164,
                                            ),
                                            contentDescription = related.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(92.dp),
                                        )
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = related.title,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MoeInkDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = when {
                                                    related.isFree -> "Free"
                                                    relatedOwned -> "Owned ✓"
                                                    else -> formatPriceSle(related.priceCents)
                                                },
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (relatedOwned) MoeProgressGreen else MoeAmberAccent,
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
    }
}

@Composable
private fun MetaPill(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    Surface(
        color = Color.Black.copy(alpha = 0.56f),
        shape = RoundedCornerShape(50),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                color = Color.White,
            )
        }
    }
}

@Composable
private fun RatingBreakdownCard(
    avgRating: Double,
    totalReviews: Int,
    userStars: Int?,
) {
    val bars = listOf(
        5 to 0.78f,
        4 to 0.16f,
        3 to 0.04f,
        2 to 0.01f,
        1 to 0.01f,
    )
    Surface(
        color = Color(0xFFF7F8FA),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$avgRating",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = MoeInkDark,
                )
                Row {
                    repeat(5) { idx ->
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (idx + 0.4 <= avgRating) MoeAmberAccent else MoeBorderSubtle,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$totalReviews ratings",
                    style = MaterialTheme.typography.labelMedium,
                    color = MoeInkMuted,
                )
                if (userStars != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "You: $userStars★",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MoeProgressGreen,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                bars.forEach { (starNum, fraction) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "$starNum★",
                            style = MaterialTheme.typography.labelSmall,
                            color = MoeInkMuted,
                            modifier = Modifier.width(24.dp),
                        )
                        LinearProgressIndicator(
                            progress = { fraction },
                            color = MoeAmberAccent,
                            trackColor = MoeProgressTrack,
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReviewCard(review: BookReview) {
    Surface(
        color = if (review.isUserReview) MoeGoldSoft.copy(alpha = 0.55f) else MoeLavenderChip.copy(alpha = 0.4f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(if (review.isUserReview) "user_submitted_review_card" else "review_card_${review.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = MoeNavy,
                        shape = CircleShape,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = review.reviewerName.firstOrNull()?.uppercase() ?: "R",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }
                    Text(
                        text = review.reviewerName,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MoeInkDark,
                    )
                    if (review.isUserReview) {
                        Surface(
                            color = MoeProgressGreen,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = stringResource(R.string.book_detail_your_review_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Row {
                    repeat(5) { idx ->
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (idx < review.stars) MoeAmberAccent else MoeBorderSubtle,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }

            if (review.comment.isNotBlank()) {
                Text(
                    text = review.comment,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MoeInkDark,
                )
            }

            if (review.tags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    review.tags.forEach { tag ->
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MoeNavy,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
