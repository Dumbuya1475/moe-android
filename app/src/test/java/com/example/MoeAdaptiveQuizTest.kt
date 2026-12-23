package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasTestTag
import androidx.compose.runtime.CompositionLocalProvider
import androidx.test.core.app.ApplicationProvider
import com.example.audio.LocalMoeAudio
import com.example.audio.rememberMoeSensoryAudioController
import com.example.data.AdaptiveAdjustmentDirection
import com.example.data.AdaptiveQuizSubject
import com.example.data.ChildProgress
import com.example.data.LearningAgeTier
import com.example.data.MoeAdaptiveQuizEngine
import com.example.data.MoePreferencesRepository
import com.example.ui.screens.AdaptiveQuizScreen
import com.example.ui.theme.MoeTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MoeAdaptiveQuizTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun repository_tracksSoloCheckStreakAccuracyAndWindowCap() = runTest {
        val context: Context = ApplicationProvider.getApplicationContext()
        val repo = MoePreferencesRepository(context)
        repo.resetAllPreferences()
        repo.addChildProfile(name = "Sorie Kamara", age = 7, classLevel = 2, pickedPhotoUri = null)

        // 4 passes, 1 miss, then 10 passes -> window capped at 12, current streak = 10
        repeat(4) { repo.recordSoloCheckResult(true) }
        repo.recordSoloCheckResult(false)
        repeat(10) { repo.recordSoloCheckResult(true) }

        val progress = repo.sessionFlow.first().activeProgress
        assertEquals(12, progress.soloCheckRecentResults.size)
        assertEquals(10, progress.soloCheckCurrentStreak)
        assertEquals(10, progress.soloCheckBestStreak)
        assertEquals(14, progress.soloCheckCorrectCount)
        assertEquals(15, progress.soloCheckAttemptCount)
    }

    @Test
    fun readiness_stepsUpOnStreakOrHighAccuracyAndStepsDownOnLowAccuracy() {
        // Streak >= 3 steps EARLY -> MIDDLE
        val streakUp = MoeAdaptiveQuizEngine.resolveSoloCheckReadiness(
            childAge = 5,
            progress = ChildProgress(
                soloCheckRecentResults = listOf(true, true, true),
                soloCheckCurrentStreak = 3,
                soloCheckBestStreak = 3,
            ),
        )
        assertEquals(LearningAgeTier.EARLY, streakUp.baseTier)
        assertEquals(LearningAgeTier.MIDDLE, streakUp.adaptiveTier)
        assertEquals(AdaptiveAdjustmentDirection.STEP_UP, streakUp.direction)

        // Accuracy >= 80% over 5 attempts steps MIDDLE -> OLDER even if last attempt missed
        val accUp = MoeAdaptiveQuizEngine.resolveSoloCheckReadiness(
            childAge = 7,
            progress = ChildProgress(
                soloCheckRecentResults = listOf(true, true, true, true, false),
                soloCheckCurrentStreak = 0,
            ),
        )
        assertEquals(LearningAgeTier.MIDDLE, accUp.baseTier)
        assertEquals(LearningAgeTier.OLDER, accUp.adaptiveTier)
        assertEquals(80, accUp.recentAccuracyPct)

        // Accuracy < 50% over 4 attempts steps OLDER -> MIDDLE
        val accDown = MoeAdaptiveQuizEngine.resolveSoloCheckReadiness(
            childAge = 10,
            progress = ChildProgress(
                soloCheckRecentResults = listOf(false, true, false, false),
                soloCheckCurrentStreak = 0,
            ),
        )
        assertEquals(LearningAgeTier.OLDER, accDown.baseTier)
        assertEquals(LearningAgeTier.MIDDLE, accDown.adaptiveTier)
        assertEquals(AdaptiveAdjustmentDirection.STEP_DOWN, accDown.direction)
        assertEquals(25, accDown.recentAccuracyPct)

        // No attempts stays at baseline age tier
        val empty = MoeAdaptiveQuizEngine.resolveSoloCheckReadiness(
            childAge = 7,
            progress = ChildProgress(),
        )
        assertEquals(empty.baseTier, empty.adaptiveTier)
        assertEquals(AdaptiveAdjustmentDirection.BASELINE, empty.direction)
    }

    @Test
    fun midQuizAdjustment_stepsUpAfterThreeCorrectAndDownAfterTwoMissesInThree() {
        assertEquals(
            LearningAgeTier.MIDDLE,
            MoeAdaptiveQuizEngine.adjustTierMidQuiz(LearningAgeTier.EARLY, listOf(true, true, true), quizStreak = 3),
        )
        assertEquals(
            LearningAgeTier.EARLY,
            MoeAdaptiveQuizEngine.adjustTierMidQuiz(LearningAgeTier.MIDDLE, listOf(false, true, false), quizStreak = 0),
        )
        assertEquals(
            LearningAgeTier.MIDDLE,
            MoeAdaptiveQuizEngine.adjustTierMidQuiz(LearningAgeTier.MIDDLE, listOf(true, false, true), quizStreak = 1),
        )
    }

    @Test
    fun quizGenerator_blendsSoloCheckTrickyWordsAndCoversAllTiersAndSubjects() {
        val tricky = MoeAdaptiveQuizEngine.buildQuizQuestion(
            subject = AdaptiveQuizSubject.LITERACY,
            tier = LearningAgeTier.MIDDLE,
            questionIndex = 0,
            practiceSpellingWords = setOf("basket"),
        )
        assertTrue(tricky.prompt.contains("Solo Check"))
        assertTrue(tricky.options.contains(tricky.correctAnswer))
        assertEquals(AdaptiveQuizSubject.LITERACY, tricky.subject)

        LearningAgeTier.entries.forEach { tier ->
            val numQ = MoeAdaptiveQuizEngine.buildQuizQuestion(
                subject = AdaptiveQuizSubject.NUMERACY,
                tier = tier,
                questionIndex = 1,
            )
            assertEquals(AdaptiveQuizSubject.NUMERACY, numQ.subject)
            assertTrue(numQ.options.contains(numQ.correctAnswer))

            val litQ = MoeAdaptiveQuizEngine.buildQuizQuestion(
                subject = AdaptiveQuizSubject.LITERACY,
                tier = tier,
                questionIndex = 2,
            )
            assertEquals(AdaptiveQuizSubject.LITERACY, litQ.subject)
            assertTrue(litQ.options.contains(litQ.correctAnswer))
        }
    }

    @Test
    fun adaptiveQuizScreen_displaysReadinessSwitchesSubjectsAndAnswersQuestion() {
        val progress = ChildProgress(
            soloCheckRecentResults = listOf(true, true, true, true),
            soloCheckCurrentStreak = 4,
            soloCheckBestStreak = 4,
            soloCheckCorrectCount = 4,
            soloCheckAttemptCount = 4,
            practiceSpellingWords = setOf("mango"),
        )
        var starsAwarded = 0
        var mathRecorded = 0

        composeTestRule.setContent {
            val ctx = ApplicationProvider.getApplicationContext<Context>()
            val audioController = rememberMoeSensoryAudioController(
                context = ctx,
                soundEffectsEnabled = false,
                voicePromptsEnabled = false,
            )
            CompositionLocalProvider(LocalMoeAudio provides audioController) {
                MoeTheme {
                    AdaptiveQuizScreen(
                        totalStars = starsAwarded,
                        activeChildName = "Aminata",
                        activeChildAge = 7,
                        progress = progress,
                        onAwardStar = { starsAwarded++ },
                        onRecordMathAnswer = { if (it) mathRecorded++ },
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("adaptive_readiness_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Streak 4").assertIsDisplayed()
        composeTestRule.onNodeWithTag("adaptive_subject_literacy").performClick()
        composeTestRule.onNodeWithTag("adaptive_krio_hint_btn").performClick()

        val q = MoeAdaptiveQuizEngine.buildQuizQuestion(
            subject = AdaptiveQuizSubject.LITERACY,
            tier = LearningAgeTier.OLDER, // 7yo MIDDLE + 4 streak -> OLDER
            questionIndex = 0,
            practiceSpellingWords = setOf("mango"),
        )
        composeTestRule.onNodeWithTag("adaptive_quiz_list")
            .performScrollToNode(hasTestTag("adaptive_option_${q.correctAnswer}"))
        composeTestRule.onNodeWithTag("adaptive_option_${q.correctAnswer}").performClick()
        composeTestRule.waitForIdle()

        assertEquals(1, starsAwarded)
        assertEquals(0, mathRecorded)
    }
}
