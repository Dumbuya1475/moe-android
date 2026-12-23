package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.audio.GeminiVoiceAndListeningEngine
import com.example.data.LearningAgeTier
import com.example.data.MoeLearningExtrasEngine
import com.example.data.MoePreferencesRepository
import com.example.ui.components.buildLastSevenHabitDays
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MoeChildProgressAndExtrasTest {

    private val resetPrefsRule = object : TestWatcher() {
        override fun starting(description: Description) {
            runBlocking {
                val repo = MoePreferencesRepository(ApplicationProvider.getApplicationContext())
                repo.resetAllPreferences()
                repo.setBedtimeWindow(8, 8)
            }
        }
    }

    private val composeTestRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(resetPrefsRule).around(composeTestRule)

    private fun waitForTag(tag: String, timeoutMs: Long = 5000L) {
        composeTestRule.waitUntil(timeoutMs) {
            composeTestRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForText(text: String, timeoutMs: Long = 5000L) {
        composeTestRule.waitUntil(timeoutMs) {
            composeTestRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun `repository isolates progress, stars, words, and stats per child profile`() = runBlocking {
        val repo = MoePreferencesRepository(ApplicationProvider.getApplicationContext())
        repo.addChildProfile(name = "Aminata Kamara", age = 6, classLevel = 1, pickedPhotoUri = null)
        repo.addChildProfile(name = "Samba Sesay", age = 9, classLevel = 4, pickedPhotoUri = null)

        val children = repo.sessionFlow.first().children
        assertEquals(2, children.size)
        val aminata = children[0]
        val samba = children[1]

        // Switch to Aminata and record progress
        repo.setActiveChild(aminata.id)
        repo.addGameStar(3)
        repo.markReadingWordKnown("banana")
        repo.savePracticeSpellingWord("mango")
        repo.updateReadingProgress("story_ola_and_ball", 3)
        repo.recordMathAnswer(true)
        repo.recordDetectiveAnswer(false)
        repo.addLearningMinutes(5)

        // Switch to Samba and record distinct progress
        repo.setActiveChild(samba.id)
        repo.addGameStar(1)
        repo.markReadingWordKnown("wisdom")
        repo.savePracticeSpellingWord("riverbank")
        repo.recordMathAnswer(true)
        repo.recordMathAnswer(true)
        repo.recordDetectiveAnswer(true)
        repo.grantExtraDailyMinutes(samba.id, 10)

        val session = repo.sessionFlow.first()
        val pA = session.progressForChild(aminata.id)
        val pS = session.progressForChild(samba.id)

        assertEquals(4, pA.gameStars) // 3 direct + 1 correct Math Sprint
        assertEquals(setOf("banana"), pA.knownReadingWords)
        assertEquals(setOf("mango"), pA.practiceSpellingWords)
        assertEquals(3, pA.storyPageProgress["story_ola_and_ball"])
        assertEquals(1, pA.mathCorrectCount)
        assertEquals(1, pA.mathAttemptCount)
        assertEquals(0, pA.detectiveCorrectCount)
        assertEquals(1, pA.detectiveAttemptCount)
        assertEquals(5, pA.dailyMinutesUsed)

        assertEquals(4, pS.gameStars) // 1 direct + 2 correct Math Sprint + 1 correct Media Detective
        assertEquals(setOf("wisdom"), pS.knownReadingWords)
        assertEquals(setOf("riverbank"), pS.practiceSpellingWords)
        assertTrue(pS.storyPageProgress.isEmpty())
        assertEquals(2, pS.mathCorrectCount)
        assertEquals(1, pS.detectiveCorrectCount)
        assertEquals(10, pS.dailyBonusMinutes)

        // Test PIN & offline word packs persistence
        repo.setParentPin("2580")
        repo.toggleInstalledWordPack("pack_krio_greetings")
        val updated = repo.sessionFlow.first()
        assertEquals("2580", updated.parentPin)
        assertTrue("pack_krio_greetings" in updated.installedWordPackIds)

        repo.toggleInstalledWordPack("pack_krio_greetings")
        repo.setParentPin(null)
        val cleared = repo.sessionFlow.first()
        assertFalse("pack_krio_greetings" in cleared.installedWordPackIds)
        assertNull(cleared.parentPin)

        // Removing child removes orphaned progress entry
        repo.removeChildProfile(aminata.id)
        val afterRemove = repo.sessionFlow.first()
        assertNull(afterRemove.childProgressById[aminata.id])
        assertNotNull(afterRemove.childProgressById[samba.id])
    }

    @Test
    fun `offline extras engine provides tiered clues, math stories, packs, and voice tips`() {
        assertEquals(12, MoeLearningExtrasEngine.mediaDetectiveClues.size)
        val earlyClues = MoeLearningExtrasEngine.cluesForTier(LearningAgeTier.EARLY)
        val olderClues = MoeLearningExtrasEngine.cluesForTier(LearningAgeTier.OLDER)
        assertTrue(earlyClues.isNotEmpty())
        assertTrue(olderClues.size >= earlyClues.size)
        assertEquals(12, olderClues.size)

        LearningAgeTier.entries.forEach { tier ->
            val p = MoeLearningExtrasEngine.buildMathSprintProblem(tier, problemIndex = 0, roundSeed = 1)
            assertTrue(p.options.contains(p.correctAnswer))
            assertTrue(p.options.size >= 4)
        }

        assertEquals(5, MoeLearningExtrasEngine.wordPacks.size)
        val tip = MoeLearningExtrasEngine.buildPronunciationTip("Thank you", "Tenki")
        assertTrue(tip.spokenPrompt.contains("Tenki"))
        assertEquals("Ten-ki", tip.syllables)
    }

    @Test
    fun `parent PIN gate protects child exit and bedtime preview unlocks cleanly`() {
        waitForTag("onboarding_top_action_button")
        composeTestRule.onNodeWithTag("onboarding_top_action_button").performClick()
        waitForText("Welcome parent")

        // Create a child profile
        composeTestRule.onNodeWithTag("parent_home_empty_add_child_card").performClick()
        waitForTag("add_child_name_input")
        composeTestRule.onNodeWithTag("add_child_name_input").performTextInput("Kadiatu Bangura")
        composeTestRule.onNodeWithTag("add_child_save_profile_button").performClick()
        waitForText("Welcome parent")

        // Open Profiles -> Setting -> Set 4-digit PIN (1234)
        composeTestRule.onNodeWithTag("bottom_nav_profiles").performClick()
        waitForTag("routine_tab_setting")
        composeTestRule.onNodeWithTag("routine_tab_setting").performClick()
        composeTestRule.onNodeWithTag("routine_list")
            .performScrollToNode(hasTestTag("setting_pin_action_button"))
        composeTestRule.onNodeWithTag("setting_pin_action_button").performClick()

        waitForTag("parent_pin_dialog")
        composeTestRule.onNodeWithTag("pin_key_1").performClick()
        composeTestRule.onNodeWithTag("pin_key_2").performClick()
        composeTestRule.onNodeWithTag("pin_key_3").performClick()
        composeTestRule.onNodeWithTag("pin_key_4").performClick()
        composeTestRule.waitForIdle()

        // Preview Bedtime Screen
        composeTestRule.onNodeWithTag("routine_list")
            .performScrollToNode(hasTestTag("setting_preview_bedtime_button"))
        composeTestRule.onNodeWithTag("setting_preview_bedtime_button").performClick()
        waitForTag("bedtime_lock_screen")
        composeTestRule.onNodeWithTag("bedtime_lock_screen").assertIsDisplayed()

        // Request parent unlock -> enter wrong PIN -> verify error -> enter correct PIN
        composeTestRule.onNodeWithTag("bedtime_parent_unlock_button").performClick()
        waitForTag("parent_pin_dialog")
        composeTestRule.onNodeWithTag("pin_key_9").performClick()
        composeTestRule.onNodeWithTag("pin_key_9").performClick()
        composeTestRule.onNodeWithTag("pin_key_9").performClick()
        composeTestRule.onNodeWithTag("pin_key_9").performClick()
        waitForTag("parent_pin_error_text")
        composeTestRule.onNodeWithTag("parent_pin_error_text").assertIsDisplayed()

        composeTestRule.onNodeWithTag("pin_key_1").performClick()
        composeTestRule.onNodeWithTag("pin_key_2").performClick()
        composeTestRule.onNodeWithTag("pin_key_3").performClick()
        composeTestRule.onNodeWithTag("pin_key_4").performClick()
        waitForTag("bedtime_grant_extra_button")
        composeTestRule.onNodeWithTag("bedtime_grant_extra_button").performClick()

        // Back inside Child Home -> open Math Sprint and Word Packs
        waitForTag("child_home_vertical_list")
        composeTestRule.onNodeWithTag("child_home_vertical_list")
            .performScrollToNode(hasTestTag("tile_math_sprint"))
        composeTestRule.onNodeWithTag("tile_math_sprint").performClick()
        waitForTag("math_problem_card")
        composeTestRule.onNodeWithTag("math_problem_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("child_nav_home").performClick()
        waitForTag("child_home_vertical_list")
        composeTestRule.onNodeWithTag("child_home_vertical_list")
            .performScrollToNode(hasTestTag("tile_word_packs"))
        composeTestRule.onNodeWithTag("tile_word_packs").performClick()
        waitForTag("pack_install_pack_krio_greetings")
        composeTestRule.onNodeWithTag("pack_install_pack_krio_greetings").performClick()
        waitForTag("pack_open_pack_krio_greetings")
        composeTestRule.onNodeWithTag("pack_open_pack_krio_greetings").performClick()
        waitForTag("pack_flashcard_surface")
        composeTestRule.onNodeWithTag("pack_flashcard_surface").assertIsDisplayed()

        // Step through the 5 flashcards in Krio Greetings pack to trigger confetti + sticker unlock
        repeat(4) {
            waitForTag("pack_card_next_btn")
            composeTestRule.onNodeWithTag("pack_card_next_btn").performScrollTo().performClick()
            composeTestRule.waitForIdle()
        }
        waitForTag("pack_finish_btn")
        composeTestRule.onNodeWithTag("pack_finish_btn").performScrollTo().performClick()
        waitForTag("sticker_unlock_dialog")
        composeTestRule.onNodeWithTag("sticker_unlock_title").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sticker_unlock_view_book_button").performScrollTo().performClick()
        waitForTag("sticker_book_grid")
        composeTestRule.onNodeWithTag("sticker_book_grid").assertIsDisplayed()
    }

    @Test
    fun `stickers persist per child offline for completed stories and phonics packs`() = runBlocking {
        val repo = MoePreferencesRepository(ApplicationProvider.getApplicationContext())
        repo.addChildProfile(name = "Fatmata Koroma", age = 7, classLevel = 2, pickedPhotoUri = null)
        repo.addChildProfile(name = "Ibrahim Conteh", age = 9, classLevel = 4, pickedPhotoUri = null)

        val children = repo.sessionFlow.first().children
        val fatmata = children[0]
        val ibrahim = children[1]

        repo.setActiveChild(fatmata.id)
        val storyNewFirst = repo.markStoryCompleted("story_ola_and_ball")
        val storyNewSecond = repo.markStoryCompleted("story_ola_and_ball")
        val packNewFirst = repo.markWordPackCompleted("pack_krio_greetings")
        assertTrue(storyNewFirst)
        assertFalse(storyNewSecond)
        assertTrue(packNewFirst)

        val session = repo.sessionFlow.first()
        val pF = session.progressForChild(fatmata.id)
        val pI = session.progressForChild(ibrahim.id)

        assertEquals(setOf("story_ola_and_ball"), pF.completedStoryIds)
        assertEquals(setOf("pack_krio_greetings"), pF.completedWordPackIds)
        assertEquals(
            setOf("sticker_story_ola_and_ball", "sticker_pack_krio_greetings"),
            pF.unlockedStickerIds,
        )
        assertTrue(pI.unlockedStickerIds.isEmpty())
    }

    @Test
    fun `daily reading streaks and weekly habit history track accurately per child offline`() = runBlocking {
        val repo = MoePreferencesRepository(ApplicationProvider.getApplicationContext())
        repo.addChildProfile(name = "Binta Jalloh", age = 7, classLevel = 2, pickedPhotoUri = null)
        repo.addChildProfile(name = "Mohamed Turay", age = 10, classLevel = 5, pickedPhotoUri = null)

        val children = repo.sessionFlow.first().children
        val binta = children[0]
        val mohamed = children[1]

        fun dayKeyOffset(offsetDays: Int): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, offsetDays)
            return String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH),
            )
        }

        val twoDaysAgo = dayKeyOffset(-2)
        val yesterday = dayKeyOffset(-1)
        val today = dayKeyOffset(0)

        repo.recordHabitForDay(binta.id, twoDaysAgo, minutesDelta = 15, activityDelta = 3)
        repo.recordHabitForDay(binta.id, yesterday, minutesDelta = 25, activityDelta = 5)
        repo.recordHabitForDay(binta.id, today, minutesDelta = 10, activityDelta = 2)

        val session = repo.sessionFlow.first()
        val pB = session.progressForChild(binta.id)
        val pM = session.progressForChild(mohamed.id)

        assertEquals(3, pB.streakDays)
        assertEquals(3, pB.bestStreakDays)
        assertEquals(3, pB.effectiveStreakDays(today, yesterday))
        assertEquals(15, pB.dailyMinutesByDay[twoDaysAgo])
        assertEquals(25, pB.dailyMinutesByDay[yesterday])
        assertEquals(10, pB.dailyMinutesByDay[today])
        assertEquals(2, pB.dailyActivityByDay[today])
        assertEquals(0, pM.streakDays)
        assertTrue(pM.dailyMinutesByDay.isEmpty())

        val week = buildLastSevenHabitDays(pB)
        assertEquals(7, week.size)
        assertTrue(week.last().isToday)
        assertEquals(10, week.last().minutes)
        assertEquals(2, week.last().activities)
        assertEquals(3, week.count { it.isActive })

        // Verify broken streak falls back cleanly when last active day was older than yesterday
        val stale = pB.copy(lastActiveDayKey = twoDaysAgo)
        assertEquals(0, stale.effectiveStreakDays(today, yesterday))
    }

    @Test
    fun `child home streak card opens weekly progress sheet with metric toggles and bar selection`() {
        waitForTag("onboarding_top_action_button")
        composeTestRule.onNodeWithTag("onboarding_top_action_button").performClick()
        waitForText("Welcome parent")

        composeTestRule.onNodeWithTag("parent_home_empty_add_child_card").performClick()
        waitForTag("add_child_name_input")
        composeTestRule.onNodeWithTag("add_child_name_input").performTextInput("Mariama Mansaray")
        composeTestRule.onNodeWithTag("add_child_save_profile_button").performClick()
        waitForText("Welcome parent")

        // Open child mode
        composeTestRule.onNodeWithTag("bottom_nav_profiles").performClick()
        waitForTag("routine_list")
        composeTestRule.onNodeWithTag("routine_list")
            .performScrollToNode(hasTestTag("routine_open_child_mode_button"))
        composeTestRule.onNodeWithTag("routine_open_child_mode_button").performClick()
        waitForTag("child_home_vertical_list")

        // Scroll to streak card and open Weekly Progress sheet
        composeTestRule.onNodeWithTag("child_home_vertical_list")
            .performScrollToNode(hasTestTag("child_home_streak_card"))
        composeTestRule.onNodeWithTag("child_home_streak_card").performClick()

        waitForTag("weekly_progress_sheet")
        composeTestRule.onNodeWithTag("weekly_progress_graph_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("weekly_metric_minutes").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("weekly_metric_activities").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("weekly_bar_day_6").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("weekly_selected_day_banner").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `gemini audio wav encoder and decoder preserve 16-bit pcm payload and sample rate`() {
        val samplePcm = ByteArray(1600) { i -> (i % 127).toByte() }
        val wav = GeminiVoiceAndListeningEngine.encodePcm16ToWav(samplePcm, sampleRateHz = 16000)
        assertEquals(44 + samplePcm.size, wav.size)
        assertEquals('R'.code.toByte(), wav[0])
        assertEquals('W'.code.toByte(), wav[8])

        val (decodedPcm, decodedRate) = GeminiVoiceAndListeningEngine.decodeAudioToPcm16(wav, "audio/wav")
        assertEquals(16000, decodedRate)
        assertEquals(samplePcm.size, decodedPcm.size)
        assertEquals(samplePcm[42], decodedPcm[42])

        val (rawPcm, rawRate) = GeminiVoiceAndListeningEngine.decodeAudioToPcm16(samplePcm, "audio/L16;rate=24000")
        assertEquals(24000, rawRate)
        assertEquals(samplePcm.size, rawPcm.size)
    }
}
