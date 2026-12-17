package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.audio.SoundEffectType
import com.example.ui.components.MoeBrandHeader
import com.example.ui.theme.MoeBackdropBottom
import com.example.ui.theme.MoeBackdropMid
import com.example.ui.theme.MoeBackdropTop
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoePillGray
import com.example.ui.theme.MoeTextMutedOnNavy
import com.example.ui.theme.MoeTextOnNavy
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(pageCount = { 2 })
    val scope = rememberCoroutineScope()
    val audio = LocalMoeAudio.current

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .drop(1)
            .collect { settled ->
                audio.playEffect(SoundEffectType.PAGE_SWISH)
                if (settled == 1) {
                    audio.speakPrompt("Welcome! Fun stories and audiobooks await!")
                } else {
                    audio.speakPrompt("Read, listen, and enjoy!")
                }
            }
    }

    val backdropBrush = Brush.verticalGradient(
        colors = listOf(MoeBackdropTop, MoeBackdropMid, MoeBackdropBottom),
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(backdropBrush),
    ) {
        val isWideScreen = maxWidth >= 600.dp

        if (isWideScreen) {
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .navigationBarsPadding(),
                ) {
                    MoeBrandHeader(
                        actionLabel = if (pagerState.currentPage == 0) {
                            stringResource(R.string.action_skip)
                        } else {
                            stringResource(R.string.action_next)
                        },
                        actionTestTag = "onboarding_top_action_button",
                        onActionClick = {
                            audio.playEffect(SoundEffectType.BOOK_OPEN)
                            onFinishOnboarding()
                        },
                    )
                    OnboardingHeroArtwork(
                        pageProgress = pagerState.currentPage + pagerState.currentPageOffsetFraction,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(topStart = 32.dp, bottomStart = 32.dp))
                        .background(MoeNavy)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.Center,
                ) {
                    OnboardingNavyCardContent(
                        pagerState = pagerState,
                        onBack = {
                            audio.playEffect(SoundEffectType.TAP_POP)
                            scope.launch { pagerState.animateScrollToPage(0) }
                        },
                        onNext = {
                            if (pagerState.currentPage == 0) {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                scope.launch { pagerState.animateScrollToPage(1) }
                            } else {
                                audio.playEffect(SoundEffectType.BOOK_OPEN)
                                onFinishOnboarding()
                            }
                        },
                        modifier = Modifier
                            .widthIn(max = 460.dp)
                            .padding(horizontal = 32.dp, vertical = 32.dp),
                    )
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1.22f)
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars),
                ) {
                    MoeBrandHeader(
                        actionLabel = if (pagerState.currentPage == 0) {
                            stringResource(R.string.action_skip)
                        } else {
                            stringResource(R.string.action_next)
                        },
                        actionTestTag = "onboarding_top_action_button",
                        onActionClick = {
                            audio.playEffect(SoundEffectType.BOOK_OPEN)
                            onFinishOnboarding()
                        },
                    )
                    OnboardingHeroArtwork(
                        pageProgress = pagerState.currentPage + pagerState.currentPageOffsetFraction,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                }

                Surface(
                    color = MoeNavy,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    modifier = Modifier
                        .weight(0.78f)
                        .fillMaxWidth(),
                ) {
                    OnboardingNavyCardContent(
                        pagerState = pagerState,
                        onBack = {
                            audio.playEffect(SoundEffectType.TAP_POP)
                            scope.launch { pagerState.animateScrollToPage(0) }
                        },
                        onNext = {
                            if (pagerState.currentPage == 0) {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                scope.launch { pagerState.animateScrollToPage(1) }
                            } else {
                                audio.playEffect(SoundEffectType.BOOK_OPEN)
                                onFinishOnboarding()
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                            .padding(horizontal = 28.dp, vertical = 28.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingHeroArtwork(
    pageProgress: Float,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.clipToBounds(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val clamped = pageProgress.coerceIn(0f, 1f)
        // Splash-1 focuses on MiTicha (left half); Splash-2 pans smoothly to Leo (right half)
        Image(
            painter = painterResource(id = R.drawable.hero_miticha_pals),
            contentDescription = stringResource(R.string.cd_hero_illustration),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 12.dp)
                .graphicsLayer {
                    val zoom = 1.42f
                    scaleX = zoom
                    scaleY = zoom
                    val maxPan = size.width * 0.21f
                    translationX = maxPan * (1f - 2f * clamped)
                    translationY = size.height * 0.04f
                },
        )
    }
}

@Composable
private fun OnboardingNavyCardContent(
    pagerState: androidx.compose.foundation.pager.PagerState,
    onBack: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("onboarding_pager"),
        ) { page ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val titleRes = if (page == 0) R.string.splash_one_title else R.string.splash_two_title
                Text(
                    text = stringResource(titleRes),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MoeTextOnNavy,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.splash_subtitle),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                    ),
                    color = MoeTextMutedOnNavy,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 320.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedContent(
                targetState = pagerState.currentPage > 0,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(180)) },
                label = "back_button_visibility",
            ) { showBack ->
                if (showBack) {
                    OnboardingCircleArrowButton(
                        onClick = onBack,
                        isForward = false,
                        contentDescription = stringResource(R.string.cd_previous_page),
                        testTag = "onboarding_back_button",
                    )
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(2) { index ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .then(
                                if (isSelected) {
                                    Modifier.background(Color.White)
                                } else {
                                    Modifier.border(1.5.dp, Color.White, CircleShape)
                                },
                            ),
                    )
                }
            }

            OnboardingCircleArrowButton(
                onClick = onNext,
                isForward = true,
                contentDescription = stringResource(R.string.cd_next_page),
                testTag = "onboarding_next_button",
            )
        }
    }
}

@Composable
private fun OnboardingCircleArrowButton(
    onClick: () -> Unit,
    isForward: Boolean,
    contentDescription: String,
    testTag: String,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MoePillGray),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isForward) {
                    Icons.AutoMirrored.Rounded.ArrowForward
                } else {
                    Icons.AutoMirrored.Rounded.ArrowBack
                },
                contentDescription = contentDescription,
                tint = MoeInkDark,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
