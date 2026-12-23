package com.example

import com.example.data.AiStoryStudioGenerator
import com.example.data.AvatarSyncHelper
import com.example.data.BedtimeClockHelper
import com.example.data.ChildProfile
import com.example.data.ChildProgress
import com.example.data.DailyMissionAction
import com.example.data.MoeAdaptivePathEngine
import com.example.data.MoeStoryCatalog
import com.example.data.SkillCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MoeUpgradeFeaturesTest {

    @Test
    fun adaptiveDailyPath_prioritizesUnfinishedStoryTrickyWordsAndWeakestSkill() {
        val child = ChildProfile(id = "c1", name = "Aminata Kamara", age = 7, classLevel = 2)
        val firstStory = MoeStoryCatalog.stories.first()
        val progress = ChildProgress(
            currentReadingStoryId = firstStory.id,
            storyPageProgress = mapOf(firstStory.id to 1),
            practiceSpellingWords = setOf("basket", "mango"),
            mathCorrectCount = 4,
            mathAttemptCount = 5, // 80%
            detectiveCorrectCount = 1,
            detectiveAttemptCount = 4, // 25% -> weaker than math
        )

        val steps = MoeAdaptivePathEngine.buildDailyMission(
            child = child,
            progress = progress,
            allStories = MoeStoryCatalog.stories,
        )

        assertEquals(4, steps.size)
        assertEquals(DailyMissionAction.OPEN_STORY, steps[0].action)
        assertEquals(firstStory.id, steps[0].targetStoryId)
        assertTrue(steps[0].title.startsWith("Finish"))
        assertEquals(DailyMissionAction.OPEN_SPELLING_SPRINT, steps[1].action)
        assertTrue(steps[1].subtitle.contains("basket"))
        assertEquals(DailyMissionAction.OPEN_MEDIA_DETECTIVE, steps[2].action)
        assertEquals(DailyMissionAction.OPEN_MITICHA, steps[3].action)
    }

    @Test
    fun adaptiveDailyPath_picksWordPackAndMathWhenNoTrickyWordsAndMathWeaker() {
        val child = ChildProfile(id = "c2", name = "Sorie Conteh", age = 8, classLevel = 3)
        val progress = ChildProgress(
            practiceSpellingWords = emptySet(),
            mathCorrectCount = 1,
            mathAttemptCount = 5, // 20%
            detectiveCorrectCount = 5,
            detectiveAttemptCount = 5, // 100%
        )

        val steps = MoeAdaptivePathEngine.buildDailyMission(
            child = child,
            progress = progress,
            allStories = MoeStoryCatalog.stories,
        )

        assertEquals(4, steps.size)
        assertEquals(DailyMissionAction.OPEN_WORD_PACKS, steps[1].action)
        assertEquals(DailyMissionAction.OPEN_MATH_SPRINT, steps[2].action)
    }

    @Test
    fun bedtimeClockHelper_handlesOvernightDaytimeDisabledAndBoundaries() {
        // Overnight window 20:00 (8 PM) -> 06:00 (6 AM)
        assertTrue(BedtimeClockHelper.isWithinBedtimeWindow(20, 20, 6))
        assertTrue(BedtimeClockHelper.isWithinBedtimeWindow(23, 20, 6))
        assertTrue(BedtimeClockHelper.isWithinBedtimeWindow(0, 20, 6))
        assertTrue(BedtimeClockHelper.isWithinBedtimeWindow(5, 20, 6))
        assertFalse(BedtimeClockHelper.isWithinBedtimeWindow(6, 20, 6))
        assertFalse(BedtimeClockHelper.isWithinBedtimeWindow(14, 20, 6))
        assertFalse(BedtimeClockHelper.isWithinBedtimeWindow(19, 20, 6))

        // Daytime window 9:00 -> 17:00
        assertTrue(BedtimeClockHelper.isWithinBedtimeWindow(9, 9, 17))
        assertTrue(BedtimeClockHelper.isWithinBedtimeWindow(16, 9, 17))
        assertFalse(BedtimeClockHelper.isWithinBedtimeWindow(17, 9, 17))
        assertFalse(BedtimeClockHelper.isWithinBedtimeWindow(8, 9, 17))

        // Disabled window when start == end
        assertFalse(BedtimeClockHelper.isWithinBedtimeWindow(0, 8, 8))
        assertFalse(BedtimeClockHelper.isWithinBedtimeWindow(8, 8, 8))
        assertFalse(BedtimeClockHelper.isWithinBedtimeWindow(22, 8, 8))

        // Labels
        assertEquals("12 AM", BedtimeClockHelper.formatHourLabel(0))
        assertEquals("6 AM", BedtimeClockHelper.formatHourLabel(6))
        assertEquals("12 PM", BedtimeClockHelper.formatHourLabel(12))
        assertEquals("8 PM", BedtimeClockHelper.formatHourLabel(20))
    }

    @Test
    fun avatarSyncHelper_validatesBase64SizeLimit() {
        assertTrue(AvatarSyncHelper.isBase64WithinLimit(null))
        assertTrue(AvatarSyncHelper.isBase64WithinLimit("A".repeat(1200)))
        assertTrue(AvatarSyncHelper.isBase64WithinLimit("A".repeat(AvatarSyncHelper.MAX_AVATAR_BASE64_LENGTH)))
        assertFalse(AvatarSyncHelper.isBase64WithinLimit("A".repeat(AvatarSyncHelper.MAX_AVATAR_BASE64_LENGTH + 1)))
    }

    @Test
    fun aiStoryStudioGenerator_parseDraftJsonExtractsKrioAndRejectsInvalidJson() {
        val validJson = """
            {
              "title": "Mangoes at Bo Market",
              "summary": "Two friends share sweet mangoes with their neighbor.",
              "takeaway": "Sharing makes everyone smile.",
              "pages": [
                {
                  "text": "Aminata carried sweet mangoes to Bo market.",
                  "krioText": "Aminata bin kɛr swit mangro go na Bo makit.",
                  "highlightWord": "mangoes",
                  "highlightDefinition": "Sweet yellow fruit."
                },
                {
                  "text": "She shared two with her friend Sorie.",
                  "krioText": "I bin she tu wit in padi Sorie.",
                  "highlightWord": "shared",
                  "highlightDefinition": "Gave part to someone else."
                },
                {
                  "text": "They laughed together under the cotton tree.",
                  "krioText": "Dɛn bin laf togɛda ɔnda di kɔtin tri.",
                  "highlightWord": "together",
                  "highlightDefinition": "With each other."
                },
                {
                  "text": "Extra fourth page should be trimmed.",
                  "krioText": "Dis na pɛj fɔ.",
                  "highlightWord": "extra",
                  "highlightDefinition": "More than needed."
                }
              ]
            }
        """.trimIndent()

        val draft = AiStoryStudioGenerator.parseDraftJson(validJson, SkillCategory.VALUES)
        assertNotNull(draft)
        assertEquals("Mangoes at Bo Market", draft!!.title)
        assertEquals(SkillCategory.VALUES, draft.category)
        assertEquals(3, draft.pages.size)
        assertEquals("Aminata bin kɛr swit mangro go na Bo makit.", draft.pages[0].krioText)
        assertEquals("mangoes", draft.pages[0].highlightWord)

        assertNull(AiStoryStudioGenerator.parseDraftJson("not json at all", SkillCategory.VALUES))
        assertNull(AiStoryStudioGenerator.parseDraftJson("{\"title\":\"Empty\"}", SkillCategory.VALUES))
        assertNull(AiStoryStudioGenerator.parseDraftJson("   ", SkillCategory.VALUES))
    }

    @Test
    fun starterStories_includeBundledKrioTranslations() {
        val starterIds = listOf(
            "story_ola_and_ball",
            "story_dog_and_bone",
            "story_anansi_magic_pot",
            "story_bakery_fractions",
        )
        starterIds.forEach { id ->
            val story = MoeStoryCatalog.stories.firstOrNull { it.id == id }
            assertNotNull("Missing starter story $id", story)
            assertTrue("Story $id has no pages", story!!.pages.isNotEmpty())
            story.pages.forEachIndexed { index, page ->
                assertFalse(
                    "Story $id page ${index + 1} missing krioText",
                    page.krioText.isNullOrBlank(),
                )
            }
        }
    }
}
