package com.example.ui

import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.BuddyMessage
import com.example.data.ChildProfile
import com.example.data.MiTichaBuddyRepository
import com.example.data.MoePreferencesRepository
import com.example.data.MoeStory
import com.example.data.MoeStoryCatalog
import com.example.data.MoeUserSession
import com.example.data.SampleMiTichaBuddyRepository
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

data class MoeUiState(
    val currentScreen: AppScreen = AppScreen.Loading,
    val selectedTab: ParentTab = ParentTab.HOME,
    val childTab: ChildTab = ChildTab.HOME,
    val bookStoreSegment: BookStoreSegment = BookStoreSegment.BUY_BOOKS,
    val session: MoeUserSession = MoeUserSession(),
    val allStories: List<MoeStory> = MoeStoryCatalog.stories,
    val recentlyViewedStories: List<MoeStory> = emptyList(),
    val activeStory: MoeStory? = null,
    val readingStory: MoeStory = MoeStoryCatalog.stories.first(),
    val readingPageOneBased: Int = 1,
    val selectedChildDetail: ChildProfile? = null,
    val isSavingChild: Boolean = false,
    @param:StringRes val addChildErrorRes: Int? = null,
    val isMenuOpen: Boolean = false,
    val gamesModeIsMediaDetective: Boolean = false,
    val buddyMessages: List<BuddyMessage> = listOf(
        BuddyMessage(
            id = "welcome_buddy",
            fromBuddy = true,
            text = "Hi! I'm MiTicha, your learning pal. Ask me about Krio words, stories, online safety, or math puzzles!",
            isSampleNotice = true,
        ),
    ),
)

private data class ParentUiControls(
    val forcedScreen: AppScreen? = null,
    val selectedTab: ParentTab = ParentTab.HOME,
    val childTab: ChildTab = ChildTab.HOME,
    val bookStoreSegment: BookStoreSegment = BookStoreSegment.BUY_BOOKS,
    val activeStory: MoeStory? = null,
    val readingStory: MoeStory = MoeStoryCatalog.stories.first(),
    val readingPageOneBased: Int = 1,
    val selectedChildDetail: ChildProfile? = null,
    val isSavingChild: Boolean = false,
    @param:StringRes val addChildErrorRes: Int? = null,
    val isMenuOpen: Boolean = false,
    val gamesModeIsMediaDetective: Boolean = false,
    val buddyMessages: List<BuddyMessage> = listOf(
        BuddyMessage(
            id = "welcome_buddy",
            fromBuddy = true,
            text = "Hi! I'm MiTicha, your learning pal. Ask me about Krio words, stories, online safety, or math puzzles!",
            isSampleNotice = true,
        ),
    ),
)

class MoeViewModel(
    private val repository: MoePreferencesRepository,
    private val buddyRepository: MiTichaBuddyRepository = SampleMiTichaBuddyRepository(),
) : ViewModel() {

    private val controls = MutableStateFlow(ParentUiControls())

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
        val storyMap = MoeStoryCatalog.stories.associateBy { it.id }
        val recentStories = session.recentlyViewedStoryIds.mapNotNull { storyMap[it] }

        MoeUiState(
            currentScreen = resolvedScreen,
            selectedTab = ctrl.selectedTab,
            childTab = ctrl.childTab,
            bookStoreSegment = ctrl.bookStoreSegment,
            session = session,
            allStories = MoeStoryCatalog.stories,
            recentlyViewedStories = recentStories,
            activeStory = ctrl.activeStory,
            readingStory = ctrl.readingStory,
            readingPageOneBased = ctrl.readingPageOneBased,
            selectedChildDetail = ctrl.selectedChildDetail,
            isSavingChild = ctrl.isSavingChild,
            addChildErrorRes = ctrl.addChildErrorRes,
            isMenuOpen = ctrl.isMenuOpen,
            gamesModeIsMediaDetective = ctrl.gamesModeIsMediaDetective,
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
                )
            }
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
                )
            }
        }
    }

    fun selectChildTab(tab: ChildTab, mediaDetectiveFirst: Boolean = false) {
        controls.update {
            it.copy(
                forcedScreen = AppScreen.ChildShell,
                childTab = tab,
                gamesModeIsMediaDetective = mediaDetectiveFirst,
                isMenuOpen = false,
            )
        }
    }

    fun openChildReading(story: MoeStory, startPage: Int? = null) {
        val savedPage = uiState.value.session.storyPageProgress[story.id] ?: 1
        val resolvedPage = (startPage ?: savedPage).coerceIn(1, story.pages.size)
        viewModelScope.launch {
            repository.updateReadingProgress(story.id, resolvedPage)
        }
        controls.update {
            it.copy(
                forcedScreen = AppScreen.ChildReading,
                readingStory = story,
                readingPageOneBased = resolvedPage,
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
        controls.update { it.copy(readingPageOneBased = clamped) }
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

    fun askMiTicha(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) return
        val userMsg = BuddyMessage(
            id = "u_${System.currentTimeMillis()}",
            fromBuddy = false,
            text = trimmed,
        )
        controls.update { it.copy(buddyMessages = it.buddyMessages + userMsg) }
        viewModelScope.launch {
            val reply = buddyRepository.replyTo(trimmed)
            val buddyMsg = BuddyMessage(
                id = "b_${System.currentTimeMillis()}",
                fromBuddy = true,
                text = reply,
                isSampleNotice = true,
            )
            controls.update { it.copy(buddyMessages = it.buddyMessages + buddyMsg) }
        }
    }

    fun openAddChild() {
        controls.update {
            it.copy(
                forcedScreen = AppScreen.AddChild,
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
        viewModelScope.launch {
            controls.update { it.copy(isSavingChild = true, addChildErrorRes = null) }
            repository.addChildProfile(
                name = name,
                age = age,
                classLevel = classLevel,
                pickedPhotoUri = pickedPhotoUri,
            )
            controls.update {
                it.copy(
                    forcedScreen = AppScreen.ParentHome,
                    selectedTab = ParentTab.HOME,
                    isSavingChild = false,
                    addChildErrorRes = null,
                )
            }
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

    fun openStory(story: MoeStory) {
        viewModelScope.launch {
            repository.recordStoryViewed(story.id)
        }
        controls.update { it.copy(activeStory = story) }
    }

    fun closeStory() {
        controls.update { it.copy(activeStory = null) }
    }

    companion object {
        fun provideFactory(repository: MoePreferencesRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MoeViewModel(repository) as T
                }
            }
    }
}
