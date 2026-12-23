package com.example.ui

import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.BookOrderReceipt
import com.example.data.BuddyMessage
import com.example.data.ChildProfile
import com.example.data.CustomStory
import com.example.data.CustomWordList
import com.example.data.FirestoreSyncRepository
import com.example.data.MiTichaBuddyRepository
import com.example.data.MoePreferencesRepository
import com.example.data.MoeStory
import com.example.data.MoeStoryCatalog
import com.example.data.MoeUserSession
import com.example.data.SampleMiTichaBuddyRepository
import com.example.data.VoucherRedeemResult
import kotlinx.coroutines.CancellationException
import com.example.ui.components.PinGateMode
import com.example.ui.screens.ChildGamesDestination
import com.example.ui.screens.WordGameMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Loading : AppScreen
    data object Onboarding : AppScreen
    data object ParentHome : AppScreen
    data object BookPurchase : AppScreen
    data object AddChild : AppScreen
    data object ChildShell : AppScreen
    data object ChildReading : AppScreen
}

enum class ParentTab {
    HOME,
    STORIES,
    PROFILES,
    SAVED,
}

enum class ChildTab {
    HOME,
    LIBRARY,
    GAMES,
    MITICHA,
}

enum class BookStoreSegment {
    BUY_BOOKS,
    BOOKMARK,
}

enum class PinGateAction {
    EXIT_TO_PARENT,
    UNLOCK_BEDTIME,
    SET_NEW_PIN,
}

data class MoeUiState(
    val currentScreen: AppScreen = AppScreen.Loading,
    val selectedTab: ParentTab = ParentTab.HOME,
    val childTab: ChildTab = ChildTab.HOME,
    val bookStoreSegment: BookStoreSegment = BookStoreSegment.BUY_BOOKS,
    val session: MoeUserSession = MoeUserSession(),
    val allStories: List<MoeStory> = MoeStoryCatalog.stories,
    val recentlyViewedStories: List<MoeStory> = emptyList(),
    val activeStory: MoeStory? = null,
    val activeStorySampleOnly: Boolean = false,
    val purchaseDetailStory: MoeStory = MoeStoryCatalog.stories.first(),
    val isCheckoutSheetOpen: Boolean = false,
    val checkoutStoryIds: List<String> = emptyList(),
    val isBundleCheckout: Boolean = false,
    val isTermPassCheckout: Boolean = false,
    val latestReceipt: BookOrderReceipt? = null,
    val isVoucherSheetOpen: Boolean = false,
    val voucherInvalidError: Boolean = false,
    val latestVoucherReceipt: BookOrderReceipt? = null,
    val isOrdersSheetOpen: Boolean = false,
    val readingStory: MoeStory = MoeStoryCatalog.stories.first(),
    val readingPageOneBased: Int = 1,
    val readingAutoPlay: Boolean = false,
    val selectedChildDetail: ChildProfile? = null,
    val editingChild: ChildProfile? = null,
    val isSavingChild: Boolean = false,
    @param:StringRes val addChildErrorRes: Int? = null,
    val isMenuOpen: Boolean = false,
    val gamesDestination: ChildGamesDestination = ChildGamesDestination.WORD_GAMES,
    val gamesInitialWordMode: WordGameMode = WordGameMode.WORD_MATCH,
    val preferStorySpelling: Boolean = false,
    val isPinGateOpen: Boolean = false,
    val pinGateMode: PinGateMode = PinGateMode.VERIFY,
    val pinGateAction: PinGateAction = PinGateAction.EXIT_TO_PARENT,
    val isBedtimePreviewForced: Boolean = false,
    val bedtimeParentUnlocked: Boolean = false,
    val isBuddyThinking: Boolean = false,
    val isContentStudioOpen: Boolean = false,
    val signedInEmail: String? = null,
    val signedInName: String? = null,
    val isCloudSyncing: Boolean = false,
    val cloudSyncMessage: String? = null,
    val buddyMessages: List<BuddyMessage> = listOf(
        BuddyMessage(
            id = "welcome_buddy",
            fromBuddy = true,
            text = "Hi! I'm MiTicha, your learning pal. Ask me about Krio words, stories, online safety, or math puzzles!",
            isSampleNotice = false,
        ),
    ),
)

private data class ParentUiControls(
    val forcedScreen: AppScreen? = null,
    val selectedTab: ParentTab = ParentTab.HOME,
    val childTab: ChildTab = ChildTab.HOME,
    val bookStoreSegment: BookStoreSegment = BookStoreSegment.BUY_BOOKS,
    val activeStory: MoeStory? = null,
    val activeStorySampleOnly: Boolean = false,
    val purchaseDetailStory: MoeStory = MoeStoryCatalog.stories.first(),
    val isCheckoutSheetOpen: Boolean = false,
    val checkoutStoryIds: List<String> = emptyList(),
    val isBundleCheckout: Boolean = false,
    val isTermPassCheckout: Boolean = false,
    val latestReceipt: BookOrderReceipt? = null,
    val isVoucherSheetOpen: Boolean = false,
    val voucherInvalidError: Boolean = false,
    val latestVoucherReceipt: BookOrderReceipt? = null,
    val isOrdersSheetOpen: Boolean = false,
    val readingStory: MoeStory = MoeStoryCatalog.stories.first(),
    val readingPageOneBased: Int = 1,
    val readingAutoPlay: Boolean = false,
    val selectedChildDetail: ChildProfile? = null,
    val editingChild: ChildProfile? = null,
    val isSavingChild: Boolean = false,
    @param:StringRes val addChildErrorRes: Int? = null,
    val isMenuOpen: Boolean = false,
    val gamesDestination: ChildGamesDestination = ChildGamesDestination.WORD_GAMES,
    val gamesInitialWordMode: WordGameMode = WordGameMode.WORD_MATCH,
    val preferStorySpelling: Boolean = false,
    val isPinGateOpen: Boolean = false,
    val pinGateMode: PinGateMode = PinGateMode.VERIFY,
    val pinGateAction: PinGateAction = PinGateAction.EXIT_TO_PARENT,
    val isBedtimePreviewForced: Boolean = false,
    val bedtimeParentUnlocked: Boolean = false,
    val isBuddyThinking: Boolean = false,
    val isContentStudioOpen: Boolean = false,
    val signedInEmail: String? = null,
    val signedInName: String? = null,
    val isCloudSyncing: Boolean = false,
    val cloudSyncMessage: String? = null,
    val buddyMessages: List<BuddyMessage> = listOf(
        BuddyMessage(
            id = "welcome_buddy",
            fromBuddy = true,
            text = "Hi! I'm MiTicha, your learning pal. Ask me about Krio words, stories, online safety, or math puzzles!",
            isSampleNotice = false,
        ),
    ),
)

class MoeViewModel(
    private val repository: MoePreferencesRepository,
    private val buddyRepository: MiTichaBuddyRepository = SampleMiTichaBuddyRepository(),
    private val syncRepository: FirestoreSyncRepository? = null,
) : ViewModel() {

    private val controls = MutableStateFlow(
        ParentUiControls(
            signedInEmail = syncRepository?.currentUserEmail,
            signedInName = syncRepository?.currentUserDisplayName,
        ),
    )

    val uiState: StateFlow<MoeUiState> = combine(
        repository.sessionFlow,
        controls,
    ) { session, ctrl ->
        val resolvedScreen = when {
            ctrl.forcedScreen != null -> ctrl.forcedScreen
            !session.hasCompletedOnboarding -> AppScreen.Onboarding
            session.activeChildId != null -> AppScreen.ChildShell
            else -> AppScreen.ParentHome
        }
        val combinedStories = session.customStories.map { it.toMoeStory() } + MoeStoryCatalog.stories
        val storyMap = combinedStories.associateBy { it.id }
        val recentStories = session.recentlyViewedStoryIds.mapNotNull { storyMap[it] }

        MoeUiState(
            currentScreen = resolvedScreen,
            selectedTab = ctrl.selectedTab,
            childTab = ctrl.childTab,
            bookStoreSegment = ctrl.bookStoreSegment,
            session = session,
            allStories = combinedStories,
            recentlyViewedStories = recentStories,
            activeStory = ctrl.activeStory,
            activeStorySampleOnly = ctrl.activeStorySampleOnly,
            purchaseDetailStory = ctrl.purchaseDetailStory,
            isCheckoutSheetOpen = ctrl.isCheckoutSheetOpen,
            checkoutStoryIds = ctrl.checkoutStoryIds,
            isBundleCheckout = ctrl.isBundleCheckout,
            isTermPassCheckout = ctrl.isTermPassCheckout,
            latestReceipt = ctrl.latestReceipt,
            isVoucherSheetOpen = ctrl.isVoucherSheetOpen,
            voucherInvalidError = ctrl.voucherInvalidError,
            latestVoucherReceipt = ctrl.latestVoucherReceipt,
            isOrdersSheetOpen = ctrl.isOrdersSheetOpen,
            readingStory = ctrl.readingStory,
            readingPageOneBased = ctrl.readingPageOneBased,
            readingAutoPlay = ctrl.readingAutoPlay,
            selectedChildDetail = ctrl.selectedChildDetail,
            editingChild = ctrl.editingChild,
            isSavingChild = ctrl.isSavingChild,
            addChildErrorRes = ctrl.addChildErrorRes,
            isMenuOpen = ctrl.isMenuOpen,
            gamesDestination = ctrl.gamesDestination,
            gamesInitialWordMode = ctrl.gamesInitialWordMode,
            preferStorySpelling = ctrl.preferStorySpelling,
            isPinGateOpen = ctrl.isPinGateOpen,
            pinGateMode = ctrl.pinGateMode,
            pinGateAction = ctrl.pinGateAction,
            isBedtimePreviewForced = ctrl.isBedtimePreviewForced,
            bedtimeParentUnlocked = ctrl.bedtimeParentUnlocked,
            isBuddyThinking = ctrl.isBuddyThinking,
            isContentStudioOpen = ctrl.isContentStudioOpen,
            signedInEmail = ctrl.signedInEmail,
            signedInName = ctrl.signedInName,
            isCloudSyncing = ctrl.isCloudSyncing,
            cloudSyncMessage = ctrl.cloudSyncMessage,
            buddyMessages = ctrl.buddyMessages,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MoeUiState(),
    )

    fun completeOnboarding() {
        viewModelScope.launch {
            repository.markOnboardingComplete()
            controls.update { it.copy(forcedScreen = AppScreen.ParentHome) }
        }
    }

    fun replayIntro() {
        controls.update {
            it.copy(
                forcedScreen = AppScreen.Onboarding,
                isMenuOpen = false,
                activeStory = null,
            )
        }
    }

    fun enterChildMode(childId: String? = null) {
        viewModelScope.launch {
            val targetId = childId ?: uiState.value.session.children.firstOrNull()?.id ?: "explorer"
            repository.setActiveChild(targetId)
            controls.update {
                it.copy(
                    forcedScreen = AppScreen.ChildShell,
                    childTab = ChildTab.HOME,
                    selectedChildDetail = null,
                    isMenuOpen = false,
                    isBedtimePreviewForced = false,
                    bedtimeParentUnlocked = false,
                )
            }
        }
    }

    fun requestSwitchToParent() {
        val pin = uiState.value.session.parentPin
        if (!pin.isNullOrEmpty()) {
            controls.update {
                it.copy(
                    isPinGateOpen = true,
                    pinGateMode = PinGateMode.VERIFY,
                    pinGateAction = PinGateAction.EXIT_TO_PARENT,
                    isMenuOpen = false,
                )
            }
        } else {
            exitToParentMode()
        }
    }

    fun exitToParentMode() {
        viewModelScope.launch {
            repository.setActiveChild(null)
            controls.update {
                it.copy(
                    forcedScreen = AppScreen.ParentHome,
                    selectedTab = ParentTab.HOME,
                    isMenuOpen = false,
                    isPinGateOpen = false,
                    isBedtimePreviewForced = false,
                    bedtimeParentUnlocked = false,
                )
            }
        }
    }

    fun openPinSettings() {
        controls.update {
            it.copy(
                isPinGateOpen = true,
                pinGateMode = PinGateMode.SET_NEW,
                pinGateAction = PinGateAction.SET_NEW_PIN,
            )
        }
    }

    fun dismissPinGate() {
        controls.update { it.copy(isPinGateOpen = false) }
    }

    fun onPinGateSuccess(pin: String) {
        val action = controls.value.pinGateAction
        when (action) {
            PinGateAction.SET_NEW_PIN -> {
                viewModelScope.launch { repository.setParentPin(pin) }
                controls.update { it.copy(isPinGateOpen = false) }
            }
            PinGateAction.EXIT_TO_PARENT -> {
                exitToParentMode()
            }
            PinGateAction.UNLOCK_BEDTIME -> {
                controls.update {
                    it.copy(
                        isPinGateOpen = false,
                        bedtimeParentUnlocked = true,
                    )
                }
            }
        }
    }

    fun removeParentPin() {
        viewModelScope.launch { repository.setParentPin(null) }
        controls.update { it.copy(isPinGateOpen = false) }
    }

    fun requestBedtimeUnlock() {
        val pin = uiState.value.session.parentPin
        if (!pin.isNullOrEmpty()) {
            controls.update {
                it.copy(
                    isPinGateOpen = true,
                    pinGateMode = PinGateMode.VERIFY,
                    pinGateAction = PinGateAction.UNLOCK_BEDTIME,
                )
            }
        } else {
            controls.update { it.copy(bedtimeParentUnlocked = true) }
        }
    }

    fun previewBedtimeScreen(childId: String) {
        viewModelScope.launch {
            repository.setActiveChild(childId)
            controls.update {
                it.copy(
                    forcedScreen = AppScreen.ChildShell,
                    isBedtimePreviewForced = true,
                    bedtimeParentUnlocked = false,
                    isMenuOpen = false,
                )
            }
        }
    }

    fun grantExtraDailyMinutes(childId: String? = null, extraMinutes: Int = 10) {
        val targetId = childId ?: uiState.value.session.activeChild?.id ?: return
        viewModelScope.launch {
            repository.grantExtraDailyMinutes(targetId, extraMinutes)
            controls.update {
                it.copy(
                    isBedtimePreviewForced = false,
                    bedtimeParentUnlocked = it.bedtimeParentUnlocked,
                )
            }
        }
    }

    fun addLearningMinute() {
        viewModelScope.launch {
            repository.addLearningMinutes(1)
        }
    }

    fun selectChildTab(
        tab: ChildTab,
        mediaDetectiveFirst: Boolean = false,
        wordGameMode: WordGameMode = WordGameMode.WORD_MATCH,
    ) {
        controls.update {
            it.copy(
                forcedScreen = AppScreen.ChildShell,
                childTab = tab,
                gamesDestination = if (mediaDetectiveFirst) {
                    ChildGamesDestination.MEDIA_DETECTIVE
                } else {
                    ChildGamesDestination.WORD_GAMES
                },
                gamesInitialWordMode = wordGameMode,
                preferStorySpelling = false,
                isMenuOpen = false,
            )
        }
    }

    fun openGamesDestination(destination: ChildGamesDestination) {
        controls.update {
            it.copy(
                forcedScreen = AppScreen.ChildShell,
                childTab = ChildTab.GAMES,
                gamesDestination = destination,
                preferStorySpelling = false,
                isMenuOpen = false,
            )
        }
    }

    fun openSpellingPracticeFromReading() {
        controls.update {
            it.copy(
                forcedScreen = AppScreen.ChildShell,
                childTab = ChildTab.GAMES,
                gamesDestination = ChildGamesDestination.WORD_GAMES,
                gamesInitialWordMode = WordGameMode.SPELLING_SPRINT,
                preferStorySpelling = true,
                isMenuOpen = false,
            )
        }
    }

    fun openChildReading(
        story: MoeStory,
        startPage: Int? = null,
        autoPlay: Boolean = false,
    ) {
        val savedPage = uiState.value.session.activeProgress.storyPageProgress[story.id] ?: 1
        val resolvedPage = (startPage ?: savedPage).coerceIn(1, story.pages.size)
        viewModelScope.launch {
            repository.updateReadingProgress(story.id, resolvedPage)
        }
        controls.update {
            it.copy(
                forcedScreen = AppScreen.ChildReading,
                readingStory = story,
                readingPageOneBased = resolvedPage,
                readingAutoPlay = autoPlay,
                isMenuOpen = false,
            )
        }
    }

    fun goToReadingPage(pageOneBased: Int) {
        val story = controls.value.readingStory
        val clamped = pageOneBased.coerceIn(1, story.pages.size)
        viewModelScope.launch {
            repository.updateReadingProgress(story.id, clamped)
        }
        controls.update {
            it.copy(
                readingPageOneBased = clamped,
                readingAutoPlay = false,
            )
        }
    }

    fun closeChildReading() {
        controls.update {
            it.copy(
                forcedScreen = AppScreen.ChildShell,
                isMenuOpen = false,
            )
        }
    }

    fun awardGameStar() {
        viewModelScope.launch {
            repository.addGameStar(1)
        }
    }

    fun recordMathAnswer(correct: Boolean) {
        viewModelScope.launch {
            repository.recordMathAnswer(correct)
        }
    }

    fun recordDetectiveAnswer(correct: Boolean) {
        viewModelScope.launch {
            repository.recordDetectiveAnswer(correct)
        }
    }

    fun recordSoloCheckResult(passed: Boolean) {
        viewModelScope.launch {
            repository.recordSoloCheckResult(passed)
        }
    }

    fun toggleInstalledWordPack(packId: String) {
        viewModelScope.launch {
            repository.toggleInstalledWordPack(packId)
        }
    }

    fun markStoryCompleted(storyId: String) {
        viewModelScope.launch {
            repository.markStoryCompleted(storyId)
        }
    }

    fun markWordPackCompleted(packId: String) {
        viewModelScope.launch {
            repository.markWordPackCompleted(packId)
        }
    }

    fun savePracticeWord(word: String) {
        viewModelScope.launch {
            repository.savePracticeSpellingWord(word)
        }
    }

    fun removePracticeWord(word: String) {
        viewModelScope.launch {
            repository.removePracticeSpellingWord(word)
        }
    }

    fun markWordKnown(word: String) {
        viewModelScope.launch {
            repository.markReadingWordKnown(word)
        }
    }

    fun markWordNeedsHelp(word: String) {
        viewModelScope.launch {
            repository.markReadingWordNeedsHelp(word)
        }
    }

    fun askMiTicha(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || controls.value.isBuddyThinking) return
        val now = System.currentTimeMillis()
        val userMsg = BuddyMessage(
            id = "u_$now",
            fromBuddy = false,
            text = trimmed,
        )
        val buddyId = "b_${now + 1}"
        val placeholder = BuddyMessage(
            id = buddyId,
            fromBuddy = true,
            text = "",
            isSampleNotice = false,
        )
        val activeChild = uiState.value.session.activeChild
        controls.update {
            it.copy(
                isBuddyThinking = true,
                buddyMessages = it.buddyMessages + userMsg + placeholder,
            )
        }
        viewModelScope.launch {
            val buffer = StringBuilder()
            try {
                buddyRepository.streamReplyTo(
                    question = trimmed,
                    childAge = activeChild?.age ?: 7,
                    childName = activeChild?.firstName,
                ).collect { chunk ->
                    buffer.append(chunk)
                    val currentText = buffer.toString()
                    controls.update { state ->
                        state.copy(
                            buddyMessages = state.buddyMessages.map { m ->
                                if (m.id == buddyId) m.copy(text = currentText) else m
                            },
                        )
                    }
                }
                if (buffer.isBlank()) {
                    controls.update { state ->
                        state.copy(
                            buddyMessages = state.buddyMessages.map { m ->
                                if (m.id == buddyId) m.copy(text = "Hmm, I didn't get an answer just now. Try asking again!") else m
                            },
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val friendlyError = "I couldn't reach MiTicha right now (${e.localizedMessage ?: "check internet"}). Try again when you're online!"
                controls.update { state ->
                    state.copy(
                        buddyMessages = state.buddyMessages.map { m ->
                            if (m.id == buddyId) m.copy(text = friendlyError) else m
                        },
                    )
                }
            } finally {
                controls.update { it.copy(isBuddyThinking = false) }
            }
        }
    }

    fun askMiTichaWithAudio(wavBytes: ByteArray) {
        if (wavBytes.isEmpty() || controls.value.isBuddyThinking) return
        val now = System.currentTimeMillis()
        val userMsg = BuddyMessage(
            id = "u_voice_$now",
            fromBuddy = false,
            text = "Spoken question",
        )
        val buddyId = "b_voice_${now + 1}"
        val placeholder = BuddyMessage(
            id = buddyId,
            fromBuddy = true,
            text = "",
            isSampleNotice = false,
        )
        val activeChild = uiState.value.session.activeChild
        controls.update {
            it.copy(
                isBuddyThinking = true,
                buddyMessages = it.buddyMessages + userMsg + placeholder,
            )
        }
        viewModelScope.launch {
            try {
                val result = buddyRepository.askWithAudio(
                    wavBytes = wavBytes,
                    childAge = activeChild?.age ?: 7,
                    childName = activeChild?.firstName,
                )
                val replyText = result.getOrElse { err ->
                    "I couldn't hear that clearly (${err.localizedMessage ?: "check internet"}). Tap the mic and try again!"
                }
                controls.update { state ->
                    state.copy(
                        buddyMessages = state.buddyMessages.map { m ->
                            if (m.id == buddyId) m.copy(text = replyText) else m
                        },
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                controls.update { it.copy(isBuddyThinking = false) }
            }
        }
    }

    fun setBedtimeWindow(startHour: Int, endHour: Int) {
        viewModelScope.launch {
            repository.setBedtimeWindow(startHour, endHour)
        }
    }

    fun openContentStudio() {
        controls.update { it.copy(isContentStudioOpen = true, isMenuOpen = false) }
    }

    fun closeContentStudio() {
        controls.update { it.copy(isContentStudioOpen = false) }
    }

    fun saveCustomStory(story: CustomStory) {
        viewModelScope.launch {
            repository.upsertCustomStory(story)
            syncIfSignedIn()
        }
    }

    fun deleteCustomStory(storyId: String) {
        viewModelScope.launch {
            repository.deleteCustomStory(storyId)
            syncRepository?.deleteCustomStoryRemote(storyId)
        }
    }

    fun saveCustomWordList(wordList: CustomWordList) {
        viewModelScope.launch {
            repository.upsertCustomWordList(wordList)
            syncIfSignedIn()
        }
    }

    fun deleteCustomWordList(listId: String) {
        viewModelScope.launch {
            repository.deleteCustomWordList(listId)
            syncRepository?.deleteCustomWordListRemote(listId)
        }
    }

    fun refreshCloudAuthState() {
        controls.update {
            it.copy(
                signedInEmail = syncRepository?.currentUserEmail,
                signedInName = syncRepository?.currentUserDisplayName,
                cloudSyncMessage = if (syncRepository?.currentUserUid != null) {
                    "Signed in! Auto-sync is ready whenever you're online."
                } else {
                    "Offline mode active."
                },
            )
        }
        onNetworkAvailableAutoSync()
    }

    fun onNetworkAvailableAutoSync() {
        val repo = syncRepository ?: return
        if (repo.currentUserUid == null) return
        if (controls.value.isCloudSyncing) return
        val session = uiState.value.session
        if (!session.hasPendingCloudSync) return
        viewModelScope.launch {
            controls.update { it.copy(isCloudSyncing = true, cloudSyncMessage = "Auto-syncing changes…") }
            val result = repo.uploadFamilyBackup(session)
            if (result.isSuccess) {
                repository.setPendingCloudSync(false)
            }
            controls.update { state ->
                state.copy(
                    isCloudSyncing = false,
                    cloudSyncMessage = result.fold(
                        onSuccess = { count -> "Auto-synced $count item(s) to cloud." },
                        onFailure = { "Changes saved offline — will retry online." },
                    ),
                )
            }
        }
    }

    fun backupToCloud() {
        val repo = syncRepository ?: return
        if (repo.currentUserUid == null) {
            controls.update { it.copy(cloudSyncMessage = "Sign in with Google first to back up.") }
            return
        }
        viewModelScope.launch {
            controls.update { it.copy(isCloudSyncing = true, cloudSyncMessage = "Backing up family progress…") }
            val result = repo.uploadFamilyBackup(uiState.value.session)
            if (result.isSuccess) {
                repository.setPendingCloudSync(false)
            }
            controls.update { state ->
                state.copy(
                    isCloudSyncing = false,
                    cloudSyncMessage = result.fold(
                        onSuccess = { count -> "Backed up $count item(s) safely to the cloud." },
                        onFailure = { err -> "Backup paused: ${err.localizedMessage ?: "check internet"}" },
                    ),
                )
            }
        }
    }

    fun restoreFromCloud() {
        val repo = syncRepository ?: return
        if (repo.currentUserUid == null) {
            controls.update { it.copy(cloudSyncMessage = "Sign in with Google first to restore.") }
            return
        }
        viewModelScope.launch {
            controls.update { it.copy(isCloudSyncing = true, cloudSyncMessage = "Restoring cloud backup…") }
            val result = repo.downloadFamilyBackup()
            result.onSuccess { snapshot ->
                repository.mergeCloudBackup(snapshot)
                controls.update {
                    it.copy(
                        isCloudSyncing = false,
                        cloudSyncMessage = "Restored ${snapshot.children.size} child profile(s) & ${snapshot.customStories.size} custom story(ies).",
                    )
                }
            }.onFailure { err ->
                controls.update {
                    it.copy(
                        isCloudSyncing = false,
                        cloudSyncMessage = "Restore paused: ${err.localizedMessage ?: "check internet"}",
                    )
                }
            }
        }
    }

    private fun syncIfSignedIn() {
        val repo = syncRepository ?: return
        if (repo.currentUserUid != null) {
            viewModelScope.launch {
                val res = repo.uploadFamilyBackup(uiState.value.session)
                if (res.isSuccess) {
                    repository.setPendingCloudSync(false)
                }
            }
        }
    }

    fun openAddChild() {
        controls.update {
            it.copy(
                forcedScreen = AppScreen.AddChild,
                editingChild = null,
                addChildErrorRes = null,
                isMenuOpen = false,
                selectedChildDetail = null,
            )
        }
    }

    fun openEditChild(child: ChildProfile) {
        controls.update {
            it.copy(
                forcedScreen = AppScreen.AddChild,
                editingChild = child,
                addChildErrorRes = null,
                isMenuOpen = false,
                selectedChildDetail = null,
            )
        }
    }

    fun closeAddChild() {
        controls.update {
            it.copy(
                forcedScreen = AppScreen.ParentHome,
                editingChild = null,
                addChildErrorRes = null,
                isSavingChild = false,
            )
        }
    }

    fun saveChildProfile(
        name: String,
        age: Int,
        classLevel: Int,
        pickedPhotoUri: Uri?,
    ) {
        if (name.trim().length < 2) {
            controls.update { it.copy(addChildErrorRes = R.string.error_child_name_required) }
            return
        }
        val targetEdit = controls.value.editingChild
        viewModelScope.launch {
            controls.update { it.copy(isSavingChild = true, addChildErrorRes = null) }
            if (targetEdit != null) {
                repository.updateChildProfile(
                    childId = targetEdit.id,
                    name = name,
                    age = age,
                    classLevel = classLevel,
                    pickedPhotoUri = pickedPhotoUri,
                )
            } else {
                repository.addChildProfile(
                    name = name,
                    age = age,
                    classLevel = classLevel,
                    pickedPhotoUri = pickedPhotoUri,
                )
            }
            controls.update {
                it.copy(
                    forcedScreen = AppScreen.ParentHome,
                    selectedTab = if (targetEdit != null) ParentTab.PROFILES else ParentTab.HOME,
                    editingChild = null,
                    isSavingChild = false,
                    addChildErrorRes = null,
                )
            }
        }
    }

    fun updateChildRoutine(
        childId: String,
        dailyMinutesGoal: Int,
        bedtimeLockEnabled: Boolean,
        offlineAutoDownloadEnabled: Boolean,
        autoReadAloudEnabled: Boolean,
        safeAiFilterEnabled: Boolean,
    ) {
        viewModelScope.launch {
            repository.updateChildRoutine(
                childId = childId,
                dailyMinutesGoal = dailyMinutesGoal,
                bedtimeLockEnabled = bedtimeLockEnabled,
                offlineAutoDownloadEnabled = offlineAutoDownloadEnabled,
                autoReadAloudEnabled = autoReadAloudEnabled,
                safeAiFilterEnabled = safeAiFilterEnabled,
            )
        }
    }

    fun removeChildProfile(childId: String) {
        viewModelScope.launch {
            repository.removeChildProfile(childId)
            controls.update { it.copy(selectedChildDetail = null) }
        }
    }

    fun selectTab(tab: ParentTab) {
        controls.update { current ->
            val nextSegment = when (tab) {
                ParentTab.STORIES -> BookStoreSegment.BUY_BOOKS
                ParentTab.SAVED -> BookStoreSegment.BOOKMARK
                else -> current.bookStoreSegment
            }
            current.copy(
                forcedScreen = AppScreen.ParentHome,
                selectedTab = tab,
                bookStoreSegment = nextSegment,
                isMenuOpen = false,
            )
        }
    }

    fun selectBookStoreSegment(segment: BookStoreSegment) {
        controls.update {
            it.copy(
                forcedScreen = AppScreen.ParentHome,
                selectedTab = if (segment == BookStoreSegment.BUY_BOOKS) ParentTab.STORIES else ParentTab.SAVED,
                bookStoreSegment = segment,
            )
        }
    }

    fun openMenu() {
        controls.update { it.copy(isMenuOpen = true) }
    }

    fun closeMenu() {
        controls.update { it.copy(isMenuOpen = false) }
    }

    fun openChildDetail(child: ChildProfile) {
        controls.update { it.copy(selectedChildDetail = child) }
    }

    fun closeChildDetail() {
        controls.update { it.copy(selectedChildDetail = null) }
    }

    fun toggleBookmark(storyId: String) {
        viewModelScope.launch {
            repository.toggleBookmark(storyId)
        }
    }

    fun toggleSensoryAudio() {
        val current = uiState.value.session
        val anyOn = current.soundEffectsEnabled || current.voicePromptsEnabled
        if (anyOn) {
            setSensoryAudio(soundEffects = false, voicePrompts = false)
        } else {
            setSensoryAudio(soundEffects = true, voicePrompts = false)
        }
    }

    fun setSensoryAudio(soundEffects: Boolean, voicePrompts: Boolean) {
        viewModelScope.launch {
            repository.setSensoryAudio(soundEffects = soundEffects, voicePrompts = voicePrompts)
        }
    }

    fun openStory(story: MoeStory) {
        viewModelScope.launch {
            repository.recordStoryViewed(story.id)
        }
        val owned = uiState.value.session.isStoryOwned(story)
        controls.update { it.copy(activeStory = story, activeStorySampleOnly = !owned) }
    }

    fun closeStory() {
        controls.update { it.copy(activeStory = null, activeStorySampleOnly = false) }
    }

    fun openBookPurchasePage(story: MoeStory) {
        viewModelScope.launch {
            repository.recordStoryViewed(story.id)
        }
        controls.update {
            it.copy(
                forcedScreen = AppScreen.BookPurchase,
                purchaseDetailStory = story,
                activeStory = null,
                isMenuOpen = false,
            )
        }
    }

    fun closeBookPurchasePage() {
        controls.update {
            it.copy(
                forcedScreen = AppScreen.ParentHome,
                isMenuOpen = false,
            )
        }
    }

    fun toggleCartItem(storyId: String) {
        viewModelScope.launch {
            repository.toggleCartItem(storyId)
        }
    }

    fun removeFromCart(storyId: String) {
        viewModelScope.launch {
            repository.removeFromCart(storyId)
        }
        controls.update { ctrl ->
            ctrl.copy(checkoutStoryIds = ctrl.checkoutStoryIds.filterNot { it == storyId })
        }
    }

    fun openBuyNowCheckout(story: MoeStory) {
        controls.update {
            it.copy(
                isCheckoutSheetOpen = true,
                checkoutStoryIds = listOf(story.id),
                isBundleCheckout = false,
                isTermPassCheckout = false,
                latestReceipt = null,
            )
        }
    }

    fun openBagCheckout() {
        val bagIds = uiState.value.session.cartStoryIds.toList()
        controls.update {
            it.copy(
                isCheckoutSheetOpen = true,
                checkoutStoryIds = bagIds,
                isBundleCheckout = false,
                isTermPassCheckout = false,
                latestReceipt = null,
            )
        }
    }

    fun openBundleCheckout() {
        val session = uiState.value.session
        val unownedPaidIds = MoeStoryCatalog.stories
            .filter { !session.isStoryOwned(it) }
            .map { it.id }
        controls.update {
            it.copy(
                isCheckoutSheetOpen = true,
                checkoutStoryIds = unownedPaidIds,
                isBundleCheckout = true,
                isTermPassCheckout = false,
                latestReceipt = null,
            )
        }
    }

    fun openTermPassCheckout() {
        val allIds = MoeStoryCatalog.stories.map { it.id }
        controls.update {
            it.copy(
                isCheckoutSheetOpen = true,
                checkoutStoryIds = allIds,
                isBundleCheckout = false,
                isTermPassCheckout = true,
                latestReceipt = null,
            )
        }
    }

    fun closeCheckoutSheet() {
        controls.update {
            it.copy(
                isCheckoutSheetOpen = false,
                latestReceipt = null,
                isBundleCheckout = false,
                isTermPassCheckout = false,
            )
        }
    }

    fun openVoucherSheet() {
        controls.update {
            it.copy(
                isVoucherSheetOpen = true,
                voucherInvalidError = false,
                latestVoucherReceipt = null,
            )
        }
    }

    fun closeVoucherSheet() {
        controls.update {
            it.copy(
                isVoucherSheetOpen = false,
                voucherInvalidError = false,
                latestVoucherReceipt = null,
            )
        }
    }

    fun redeemVoucherCode(code: String) {
        viewModelScope.launch {
            val result = repository.redeemVoucherCode(
                rawCode = code,
                allStoryIds = MoeStoryCatalog.stories.map { it.id },
            )
            when (result) {
                is VoucherRedeemResult.Success -> {
                    controls.update {
                        it.copy(
                            voucherInvalidError = false,
                            latestVoucherReceipt = result.receipt,
                        )
                    }
                }
                VoucherRedeemResult.InvalidCode -> {
                    controls.update { it.copy(voucherInvalidError = true) }
                }
            }
        }
    }

    fun topUpFamilyWallet() {
        viewModelScope.launch {
            repository.topUpWallet(1000)
        }
    }

    fun confirmPurchase(
        storyIds: List<String>,
        subtotalCents: Int,
        discountCents: Int,
        totalCents: Int,
        paymentMethod: String,
        promoCode: String?,
        deductWallet: Boolean,
    ) {
        val isTermPass = controls.value.isTermPassCheckout
        if (storyIds.isEmpty() && !isTermPass) return
        viewModelScope.launch {
            val receipt = if (isTermPass) {
                repository.purchaseTermPass(
                    allStoryIds = MoeStoryCatalog.stories.map { it.id },
                    totalUnits = totalCents,
                    discountUnits = discountCents,
                    paymentMethod = paymentMethod,
                    promoCode = promoCode,
                    deductWallet = deductWallet,
                )
            } else {
                repository.completePurchase(
                    storyIds = storyIds,
                    totalCents = totalCents,
                    discountCents = discountCents,
                    paymentMethod = paymentMethod,
                    promoCode = promoCode,
                    deductWallet = deductWallet,
                )
            }
            controls.update { it.copy(latestReceipt = receipt) }
        }
    }

    fun submitBookReview(
        storyId: String,
        reviewerName: String,
        stars: Int,
        comment: String,
        tags: List<String>,
        awardBonusStar: Boolean = false,
    ) {
        viewModelScope.launch {
            repository.submitBookReview(
                storyId = storyId,
                reviewerName = reviewerName,
                stars = stars,
                comment = comment,
                tags = tags,
            )
            if (awardBonusStar) {
                repository.addGameStar(1)
            }
        }
    }

    fun toggleOfflineDownload(storyId: String) {
        viewModelScope.launch {
            repository.toggleOfflineDownload(storyId)
        }
    }

    fun openOrdersSheet() {
        controls.update { it.copy(isOrdersSheetOpen = true) }
    }

    fun closeOrdersSheet() {
        controls.update { it.copy(isOrdersSheetOpen = false) }
    }

    companion object {
        fun provideFactory(
            repository: MoePreferencesRepository,
            buddyRepository: MiTichaBuddyRepository = SampleMiTichaBuddyRepository(),
            syncRepository: FirestoreSyncRepository? = null,
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MoeViewModel(repository, buddyRepository, syncRepository) as T
                }
            }
    }
}
