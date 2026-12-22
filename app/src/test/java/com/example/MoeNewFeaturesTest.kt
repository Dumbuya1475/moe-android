package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.audio.GeminiVoiceAndListeningEngine
import com.example.data.ChildProfile
import com.example.data.ChildProgress
import com.example.data.CustomStory
import com.example.data.CustomStoryPage
import com.example.data.CustomWordList
import com.example.data.MoeAchievementsCatalog
import com.example.data.MoePreferencesRepository
import com.example.data.SkillCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MoeNewFeaturesTest {

    @Test
    fun parseSentenceEvaluationJson_filtersOutOfBoundsIndicesAndExtractsFeedback() {
        val json = """
            {
              "matchedIndices": [0, 1, 3, 99, -2],
              "missedWords": ["courtyard"],
              "heardText": "Ola ran the ball",
              "feedback": "Great effort! Try courtyard next."
            }
        """.trimIndent()
        val parsed = GeminiVoiceAndListeningEngine.parseSentenceEvaluationJson(
            jsonString = json,
            targetWords = listOf("ola", "ran", "courtyard", "ball"),
        )
        assertEquals(setOf(0, 1, 3), parsed.matchedIndices)
        assertEquals(listOf("courtyard"), parsed.missedWords)
        assertEquals("Great effort! Try courtyard next.", parsed.feedback)
    }

    @Test
    fun achievementsCatalog_computesXpLevelsBadgesAndTeacherReport() {
        val child = ChildProfile(id = "c1", name = "Kadiatu Barrie", age = 8, classLevel = 3)
        val progress = ChildProgress(
            completedStoryIds = setOf("s1", "s2", "s3"),
            storyPageProgress = mapOf("s1" to 4, "s2" to 4, "s3" to 4),
            knownReadingWords = (1..12).map { "word$it" }.toSet(),
            gameStars = 16,
            streakDays = 4,
            bestStreakDays = 7,
            mathCorrectCount = 6,
            mathAttemptCount = 8,
            detectiveCorrectCount = 5,
            detectiveAttemptCount = 5,
            dailyMinutesByDay = mapOf("2026-12-22" to 20),
        )
        val levelInfo = MoeAchievementsCatalog.computeLevel(progress)
        assertTrue(levelInfo.totalXp >= 400)
        assertTrue(levelInfo.level >= 5)

        val badges = MoeAchievementsCatalog.badgesFor(progress)
        assertTrue(badges.first { it.id == "badge_first_story" }.isUnlocked)
        assertTrue(badges.first { it.id == "badge_bookworm" }.isUnlocked)
        assertTrue(badges.first { it.id == "badge_voice_star" }.isUnlocked)
        assertTrue(badges.first { it.id == "badge_streak_7" }.isUnlocked)
        assertTrue(badges.first { it.id == "badge_math_whiz" }.isUnlocked)
        assertTrue(badges.first { it.id == "badge_safety_scout" }.isUnlocked)
        assertFalse(badges.first { it.id == "badge_word_wizard" }.isUnlocked)

        val report = MoeAchievementsCatalog.formatWeeklyTeacherReport(child, progress)
        assertTrue(report.contains("Kadiatu Barrie"))
        assertTrue(report.contains("Lv ${levelInfo.level}"))
        assertTrue(report.contains("Math Sprint: 6/8 (75%)"))
        assertTrue(report.contains("Media Detective: 5/5 (100%)"))
    }

    @Test
    fun customStoryAndWordList_persistOfflineAndConvertToMoeStory() = runTest {
        val context: Context = ApplicationProvider.getApplicationContext()
        val repo = MoePreferencesRepository(context)
        repo.resetAllPreferences()

        val story = CustomStory(
            id = "custom_market_1",
            title = "Mama's Market Day",
            category = SkillCategory.VALUES,
            pages = listOf(
                CustomStoryPage(
                    text = "Aminata carried bright mangoes in a basket.",
                    highlightWord = "mangoes",
                    highlightDefinition = "Sweet tropical fruit.",
                ),
            ),
        )
        val moeStory = story.toMoeStory()
        assertEquals("custom_market_1", moeStory.id)
        assertEquals("Mama's Market Day", moeStory.title)
        assertEquals("mangoes", moeStory.pages.first().highlightWord)
        assertTrue(moeStory.isFree)

        repo.upsertCustomStory(story)
        repo.upsertCustomWordList(
            CustomWordList(
                id = "wl_friday",
                title = "Friday Spelling",
                words = listOf("Mango!", "River", "a", "mango", "School"),
            ),
        )

        val session = repo.sessionFlow.first()
        assertEquals(1, session.customStories.size)
        assertEquals("Mama's Market Day", session.customStories.first().title)
        assertEquals(1, session.customWordLists.size)
        assertEquals(listOf("mango", "river", "school"), session.customWordLists.first().words)

        repo.deleteCustomStory("custom_market_1")
        repo.deleteCustomWordList("wl_friday")
        val afterDelete = repo.sessionFlow.first()
        assertTrue(afterDelete.customStories.isEmpty())
        assertTrue(afterDelete.customWordLists.isEmpty())
    }
}
