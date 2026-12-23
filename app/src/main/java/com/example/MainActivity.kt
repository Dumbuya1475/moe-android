package com.example

import android.net.ConnectivityManager
import android.net.Network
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.LocalMoeAudio
import com.example.audio.configureAppCheck
import com.example.audio.rememberMoeSensoryAudioController
import com.example.data.FirestoreSyncRepository
import com.example.data.GeminiMiTichaBuddyRepository
import com.example.data.MoePreferencesRepository
import com.example.ui.AppScreen
import com.example.ui.MoeViewModel
import com.example.ui.components.BookCheckoutModalSheet
import com.example.ui.components.OrdersHistoryModalSheet
import com.example.ui.components.ParentPinGateDialog
import com.example.ui.components.PinGateMode
import com.example.ui.components.VoucherRedeemModalSheet
import com.example.ui.screens.AddChildScreen
import com.example.ui.screens.BookPurchaseScreen
import com.example.ui.screens.ChildReadingScreen
import com.example.ui.screens.ChildShellScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ParentContentStudioSheet
import com.example.ui.screens.ParentHomeScreen
import com.example.ui.theme.MoeBackdropMid
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val repository = remember(applicationContext) {
                MoePreferencesRepository(applicationContext)
            }
            val buddyRepository = remember { GeminiMiTichaBuddyRepository() }
            val syncRepository = remember(applicationContext) {
                FirestoreSyncRepository(applicationContext)
            }
            val viewModel: MoeViewModel = viewModel(
                factory = MoeViewModel.provideFactory(
                    repository = repository,
                    buddyRepository = buddyRepository,
                    syncRepository = syncRepository,
                ),
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val audioController = rememberMoeSensoryAudioController(
                context = applicationContext,
                soundEffectsEnabled = uiState.session.soundEffectsEnabled,
                voicePromptsEnabled = uiState.session.voicePromptsEnabled,
            )

            DisposableEffect(applicationContext, viewModel) {
                val cm = applicationContext.getSystemService(ConnectivityManager::class.java)
                val callback = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        viewModel.onNetworkAvailableAutoSync()
                    }
                }
                runCatching { cm?.registerDefaultNetworkCallback(callback) }
                onDispose {
                    runCatching { cm?.unregisterNetworkCallback(callback) }
                }
            }

            CompositionLocalProvider(LocalMoeAudio provides audioController) {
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
                                    activeStorySampleOnly = uiState.activeStorySampleOnly,
                                    selectedChildDetail = uiState.selectedChildDetail,
                                    isMenuOpen = uiState.isMenuOpen,
                                    onSelectTab = viewModel::selectTab,
                                    onSelectBookStoreSegment = viewModel::selectBookStoreSegment,
                                    onOpenAddChild = viewModel::openAddChild,
                                    onOpenEditChild = viewModel::openEditChild,
                                    onOpenChildDetail = viewModel::openChildDetail,
                                    onCloseChildDetail = viewModel::closeChildDetail,
                                    onUpdateChildRoutine = viewModel::updateChildRoutine,
                                    onUpdateSensoryAudio = viewModel::setSensoryAudio,
                                    onOpenPinSettings = viewModel::openPinSettings,
                                    onGrantExtraMinutes = { childId ->
                                        viewModel.grantExtraDailyMinutes(childId, 10)
                                    },
                                    onPreviewBedtime = viewModel::previewBedtimeScreen,
                                    onUpdateBedtimeWindow = viewModel::setBedtimeWindow,
                                    onRemoveChild = viewModel::removeChildProfile,
                                    onToggleBookmark = viewModel::toggleBookmark,
                                    onOpenStory = viewModel::openStory,
                                    onOpenBookDetail = viewModel::openBookPurchasePage,
                                    onOpenBagCheckout = viewModel::openBagCheckout,
                                    onOpenBundleCheckout = viewModel::openBundleCheckout,
                                    onOpenTermPassCheckout = viewModel::openTermPassCheckout,
                                    onOpenVoucherSheet = viewModel::openVoucherSheet,
                                    onOpenOrdersHistory = viewModel::openOrdersSheet,
                                    onCloseStory = viewModel::closeStory,
                                    onOpenMenu = viewModel::openMenu,
                                    onCloseMenu = viewModel::closeMenu,
                                    onOpenChildMode = viewModel::enterChildMode,
                                    onReplayIntro = viewModel::replayIntro,
                                    signedInEmail = uiState.signedInEmail,
                                    signedInName = uiState.signedInName,
                                    isCloudSyncing = uiState.isCloudSyncing,
                                    cloudSyncMessage = uiState.cloudSyncMessage,
                                    onCloudAuthChanged = viewModel::refreshCloudAuthState,
                                    onBackupNow = viewModel::backupToCloud,
                                    onRestoreBackup = viewModel::restoreFromCloud,
                                    onOpenContentStudio = viewModel::openContentStudio,
                                )
                            }
                            AppScreen.BookPurchase -> {
                                BookPurchaseScreen(
                                    story = uiState.purchaseDetailStory,
                                    allStories = uiState.allStories,
                                    session = uiState.session,
                                    onBack = viewModel::closeBookPurchasePage,
                                    onToggleBookmark = viewModel::toggleBookmark,
                                    onToggleCartItem = viewModel::toggleCartItem,
                                    onBuyNow = viewModel::openBuyNowCheckout,
                                    onOpenTermPassCheckout = viewModel::openTermPassCheckout,
                                    onOpenVoucherSheet = viewModel::openVoucherSheet,
                                    onOpenBagCheckout = viewModel::openBagCheckout,
                                    onPreviewOrReadBook = { story ->
                                        viewModel.closeBookPurchasePage()
                                        viewModel.openStory(story)
                                    },
                                    onToggleOfflineDownload = viewModel::toggleOfflineDownload,
                                    onSubmitReview = { storyId, reviewerName, stars, comment, tags ->
                                        viewModel.submitBookReview(
                                            storyId = storyId,
                                            reviewerName = reviewerName,
                                            stars = stars,
                                            comment = comment,
                                            tags = tags,
                                        )
                                    },
                                    onSelectRelatedBook = viewModel::openBookPurchasePage,
                                )
                            }
                            AppScreen.AddChild -> {
                                AddChildScreen(
                                    initialChild = uiState.editingChild,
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
                                    gamesDestination = uiState.gamesDestination,
                                    gamesInitialWordMode = uiState.gamesInitialWordMode,
                                    preferStorySpelling = uiState.preferStorySpelling,
                                    buddyMessages = uiState.buddyMessages,
                                    isBuddyThinking = uiState.isBuddyThinking,
                                    isMenuOpen = uiState.isMenuOpen,
                                    isBedtimePreviewForced = uiState.isBedtimePreviewForced,
                                    bedtimeParentUnlocked = uiState.bedtimeParentUnlocked,
                                    onSelectChildTab = viewModel::selectChildTab,
                                    onOpenGamesDestination = viewModel::openGamesDestination,
                                    onOpenReading = { story, autoPlay ->
                                        viewModel.openChildReading(story, autoPlay = autoPlay)
                                    },
                                    onToggleBookmark = viewModel::toggleBookmark,
                                    onToggleSensoryAudio = viewModel::toggleSensoryAudio,
                                    onAwardGameStar = viewModel::awardGameStar,
                                    onRecordMathAnswer = viewModel::recordMathAnswer,
                                    onRecordDetectiveAnswer = viewModel::recordDetectiveAnswer,
                                    onToggleInstallWordPack = viewModel::toggleInstalledWordPack,
                                    onCompleteWordPack = viewModel::markWordPackCompleted,
                                    onAddLearningMinute = viewModel::addLearningMinute,
                                    onRequestBedtimeUnlock = viewModel::requestBedtimeUnlock,
                                    onGrantExtraMinutes = { viewModel.grantExtraDailyMinutes() },
                                    onRemovePracticeWord = viewModel::removePracticeWord,
                                    onAskMiTicha = viewModel::askMiTicha,
                                    onAskMiTichaWithAudio = viewModel::askMiTichaWithAudio,
                                    onOpenMenu = viewModel::openMenu,
                                    onCloseMenu = viewModel::closeMenu,
                                    onSwitchToParent = viewModel::requestSwitchToParent,
                                    onReplayIntro = viewModel::replayIntro,
                                )
                            }
                            AppScreen.ChildReading -> {
                                val childProgress = uiState.session.activeProgress
                                ChildReadingScreen(
                                    story = uiState.readingStory,
                                    currentPageOneBased = uiState.readingPageOneBased,
                                    autoPlayOnLaunch = uiState.readingAutoPlay,
                                    soundEnabled = uiState.session.soundEffectsEnabled || uiState.session.voicePromptsEnabled,
                                    practiceSpellingWords = childProgress.practiceSpellingWords,
                                    knownReadingWords = childProgress.knownReadingWords,
                                    unlockedStickerIds = childProgress.unlockedStickerIds,
                                    onToggleSensoryAudio = viewModel::toggleSensoryAudio,
                                    onAwardStar = viewModel::awardGameStar,
                                    onStoryCompleted = viewModel::markStoryCompleted,
                                    onSavePracticeWord = viewModel::savePracticeWord,
                                    onRemovePracticeWord = viewModel::removePracticeWord,
                                    onMarkWordKnown = viewModel::markWordKnown,
                                    onMarkWordNeedsHelp = viewModel::markWordNeedsHelp,
                                    onRecordSoloCheckResult = viewModel::recordSoloCheckResult,
                                    onOpenSpellingPractice = viewModel::openSpellingPracticeFromReading,
                                    onRateStory = { stars, comment ->
                                        val childName = uiState.session.activeChild?.firstName ?: "Young Reader"
                                        viewModel.submitBookReview(
                                            storyId = uiState.readingStory.id,
                                            reviewerName = childName,
                                            stars = stars,
                                            comment = comment,
                                            tags = listOf("Kid Rated"),
                                            awardBonusStar = true,
                                        )
                                    },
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

                    if (uiState.isCheckoutSheetOpen) {
                        val storyMap = remember(uiState.allStories) {
                            uiState.allStories.associateBy { it.id }
                        }
                        val checkoutItems = uiState.checkoutStoryIds.mapNotNull { storyMap[it] }
                        BookCheckoutModalSheet(
                            items = checkoutItems,
                            isBundleCheckout = uiState.isBundleCheckout,
                            isTermPassCheckout = uiState.isTermPassCheckout,
                            session = uiState.session,
                            latestReceipt = uiState.latestReceipt,
                            onDismiss = viewModel::closeCheckoutSheet,
                            onRemoveItem = viewModel::removeFromCart,
                            onTopUpWallet = viewModel::topUpFamilyWallet,
                            onConfirmPurchase = viewModel::confirmPurchase,
                            onStartReadingFirstBook = { firstBook ->
                                viewModel.closeCheckoutSheet()
                                viewModel.closeBookPurchasePage()
                                viewModel.openStory(firstBook)
                            },
                        )
                    }

                    if (uiState.isVoucherSheetOpen) {
                        VoucherRedeemModalSheet(
                            invalidError = uiState.voucherInvalidError,
                            latestVoucherReceipt = uiState.latestVoucherReceipt,
                            onDismiss = viewModel::closeVoucherSheet,
                            onRedeemCode = viewModel::redeemVoucherCode,
                        )
                    }

                    if (uiState.isOrdersSheetOpen) {
                        OrdersHistoryModalSheet(
                            receipts = uiState.session.orderReceipts,
                            allStories = uiState.allStories,
                            onDismiss = viewModel::closeOrdersSheet,
                            onOpenBook = { book ->
                                viewModel.closeOrdersSheet()
                                viewModel.openBookPurchasePage(book)
                            },
                        )
                    }

                    if (uiState.isPinGateOpen) {
                        ParentPinGateDialog(
                            mode = uiState.pinGateMode,
                            expectedPin = uiState.session.parentPin,
                            onSuccess = viewModel::onPinGateSuccess,
                            onRemovePin = if (uiState.pinGateMode == PinGateMode.SET_NEW && uiState.session.parentPin != null) {
                                viewModel::removeParentPin
                            } else {
                                null
                            },
                            onDismiss = viewModel::dismissPinGate,
                        )
                    }

                    if (uiState.isContentStudioOpen) {
                        ParentContentStudioSheet(
                            allStories = uiState.allStories,
                            customStories = uiState.session.customStories,
                            customWordLists = uiState.session.customWordLists,
                            onSaveCustomStory = viewModel::saveCustomStory,
                            onDeleteCustomStory = viewModel::deleteCustomStory,
                            onSaveCustomWordList = viewModel::saveCustomWordList,
                            onDeleteCustomWordList = viewModel::deleteCustomWordList,
                            onDismiss = viewModel::closeContentStudio,
                        )
                    }
                }
            }
        }
    }
}
