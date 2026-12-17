package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MoePreferencesRepository
import com.example.ui.AppScreen
import com.example.ui.MoeViewModel
import com.example.ui.screens.AddChildScreen
import com.example.ui.screens.ChildReadingScreen
import com.example.ui.screens.ChildShellScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ParentHomeScreen
import com.example.ui.theme.MoeBackdropMid
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val repository = remember(applicationContext) {
                MoePreferencesRepository(applicationContext)
            }
            val viewModel: MoeViewModel = viewModel(
                factory = MoeViewModel.provideFactory(repository),
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MoeTheme {
                AnimatedContent(
                    targetState = uiState.currentScreen,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith
                            fadeOut(animationSpec = tween(220))
                    },
                    label = "moe_screen_transition",
                ) { screen ->
                    when (screen) {
                        AppScreen.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MoeBackdropMid),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = MoeNavy)
                            }
                        }
                        AppScreen.Onboarding -> {
                            OnboardingScreen(
                                onFinishOnboarding = viewModel::completeOnboarding,
                            )
                        }
                        AppScreen.ParentHome -> {
                            ParentHomeScreen(
                                selectedTab = uiState.selectedTab,
                                bookStoreSegment = uiState.bookStoreSegment,
                                session = uiState.session,
                                allStories = uiState.allStories,
                                recentlyViewedStories = uiState.recentlyViewedStories,
                                activeStory = uiState.activeStory,
                                selectedChildDetail = uiState.selectedChildDetail,
                                isMenuOpen = uiState.isMenuOpen,
                                onSelectTab = viewModel::selectTab,
                                onSelectBookStoreSegment = viewModel::selectBookStoreSegment,
                                onOpenAddChild = viewModel::openAddChild,
                                onOpenChildDetail = viewModel::openChildDetail,
                                onCloseChildDetail = viewModel::closeChildDetail,
                                onRemoveChild = viewModel::removeChildProfile,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onOpenStory = viewModel::openStory,
                                onCloseStory = viewModel::closeStory,
                                onOpenMenu = viewModel::openMenu,
                                onCloseMenu = viewModel::closeMenu,
                                onOpenChildMode = viewModel::enterChildMode,
                                onReplayIntro = viewModel::replayIntro,
                            )
                        }
                        AppScreen.AddChild -> {
                            AddChildScreen(
                                isSaving = uiState.isSavingChild,
                                errorRes = uiState.addChildErrorRes,
                                onBack = viewModel::closeAddChild,
                                onOpenMenu = {
                                    viewModel.closeAddChild()
                                    viewModel.openMenu()
                                },
                                onSaveProfile = viewModel::saveChildProfile,
                            )
                        }
                        AppScreen.ChildShell -> {
                            ChildShellScreen(
                                childTab = uiState.childTab,
                                session = uiState.session,
                                allStories = uiState.allStories,
                                gamesModeIsMediaDetective = uiState.gamesModeIsMediaDetective,
                                buddyMessages = uiState.buddyMessages,
                                isMenuOpen = uiState.isMenuOpen,
                                onSelectChildTab = viewModel::selectChildTab,
                                onOpenReading = { story -> viewModel.openChildReading(story) },
                                onToggleBookmark = viewModel::toggleBookmark,
                                onAwardGameStar = viewModel::awardGameStar,
                                onAskMiTicha = viewModel::askMiTicha,
                                onOpenMenu = viewModel::openMenu,
                                onCloseMenu = viewModel::closeMenu,
                                onSwitchToParent = viewModel::exitToParentMode,
                                onReplayIntro = viewModel::replayIntro,
                            )
                        }
                        AppScreen.ChildReading -> {
                            ChildReadingScreen(
                                story = uiState.readingStory,
                                currentPageOneBased = uiState.readingPageOneBased,
                                onBack = viewModel::closeChildReading,
                                onOpenMenu = {
                                    viewModel.closeChildReading()
                                    viewModel.openMenu()
                                },
                                onGoToPage = viewModel::goToReadingPage,
                                onFinishStory = viewModel::closeChildReading,
                            )
                        }
                    }
                }
            }
        }
    }
}
