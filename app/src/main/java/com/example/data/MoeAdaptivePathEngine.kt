package com.example.data

enum class DailyMissionAction {
    OPEN_STORY,
    OPEN_SPELLING_SPRINT,
    OPEN_MATH_SPRINT,
    OPEN_MEDIA_DETECTIVE,
    OPEN_WORD_PACKS,
    OPEN_MITICHA,
}

data class DailyMissionStep(
    val id: String,
    val title: String,
    val subtitle: String,
    val reasonTag: String,
    val action: DailyMissionAction,
    val targetStoryId: String? = null,
    val estimatedMinutes: Int = 4,
    val isDoneToday: Boolean = false,
)

object MoeAdaptivePathEngine {

    /**
     * Generates a personalized daily mission of up to 4 activities for a child based on
     * their reading progress, tricky spelling words, math & safety accuracy, and age/class level.
     */
    fun buildDailyMission(
        child: ChildProfile?,
        progress: ChildProgress,
        allStories: List<MoeStory>,
    ): List<DailyMissionStep> {
        val steps = mutableListOf<DailyMissionStep>()
        val firstName = child?.firstName?.ifBlank { "Explorer" } ?: "Explorer"
        val classLevel = (child?.classLevel ?: 1).coerceIn(1, 6)
        val hasTrickyWords = progress.practiceSpellingWords.isNotEmpty()
        val hasActivityToday = progress.dailyMinutesUsed >= 5

        // 1. Continue or start next best unread story
        val inProgressStory = progress.currentReadingStoryId
            ?.let { id -> allStories.firstOrNull { it.id == id && it.id !in progress.completedStoryIds } }
        val nextStory = inProgressStory
            ?: allStories.firstOrNull { it.id !in progress.completedStoryIds }
            ?: allStories.firstOrNull()

        if (nextStory != null) {
            val savedPage = progress.storyPageProgress[nextStory.id] ?: 0
            val isContinuing = savedPage in 1 until nextStory.pages.size && nextStory.id !in progress.completedStoryIds
            val alreadyFinished = nextStory.id in progress.completedStoryIds
            steps += DailyMissionStep(
                id = "mission_story_${nextStory.id}",
                title = if (isContinuing) "Finish ${nextStory.title}" else "Read ${nextStory.title}",
                subtitle = if (isContinuing) {
                    "Pick up at page ${savedPage + 1} of ${nextStory.pages.size}"
                } else {
                    "Class $classLevel pick · ${nextStory.durationMinutes} min read"
                },
                reasonTag = if (isContinuing) "Continue" else "Story Pick",
                action = DailyMissionAction.OPEN_STORY,
                targetStoryId = nextStory.id,
                estimatedMinutes = nextStory.durationMinutes.coerceIn(2, 8),
                isDoneToday = alreadyFinished && hasActivityToday,
            )
        }

        // 2. Prioritize tricky spelling words whenever the child has saved/missed words
        if (hasTrickyWords) {
            val sampleWord = progress.practiceSpellingWords.first()
            steps += DailyMissionStep(
                id = "mission_spelling_tricky",
                title = "Practice ${progress.practiceSpellingWords.size} tricky words",
                subtitle = "Start with \"$sampleWord\" in Spelling Sprint",
                reasonTag = "Boost Spelling",
                action = DailyMissionAction.OPEN_SPELLING_SPRINT,
                estimatedMinutes = 3,
                isDoneToday = false,
            )
        } else {
            val nextPack = MoeLearningExtrasEngine.wordPacks.firstOrNull {
                it.id !in progress.completedWordPackIds
            }
            if (nextPack != null) {
                steps += DailyMissionStep(
                    id = "mission_pack_${nextPack.id}",
                    title = "Explore ${nextPack.title}",
                    subtitle = "Learn ${nextPack.cards.size} new phonics words offline",
                    reasonTag = "New Words",
                    action = DailyMissionAction.OPEN_WORD_PACKS,
                    estimatedMinutes = 3,
                    isDoneToday = nextPack.id in progress.completedWordPackIds,
                )
            }
        }

        // 3. Pick whichever skill needs more practice between Math Sprint and Media Detective
        val mathAccuracy = if (progress.mathAttemptCount > 0) {
            progress.mathCorrectCount.toFloat() / progress.mathAttemptCount.toFloat()
        } else {
            -1f
        }
        val detectiveAccuracy = if (progress.detectiveAttemptCount > 0) {
            progress.detectiveCorrectCount.toFloat() / progress.detectiveAttemptCount.toFloat()
        } else {
            -1f
        }

        val prioritizeMath = when {
            mathAccuracy < 0f -> true
            detectiveAccuracy < 0f -> false
            else -> mathAccuracy <= detectiveAccuracy
        }

        if (prioritizeMath) {
            val subtitle = if (progress.mathAttemptCount == 0) {
                "Quick Class $classLevel number warm-up"
            } else {
                val pct = (mathAccuracy * 100f).toInt().coerceIn(0, 100)
                "Current score: $pct% — try one quick round"
            }
            steps += DailyMissionStep(
                id = "mission_math",
                title = "Math Sprint warm-up",
                subtitle = subtitle,
                reasonTag = if (mathAccuracy in 0f..0.7f) "Practice Focus" else "Brain Boost",
                action = DailyMissionAction.OPEN_MATH_SPRINT,
                estimatedMinutes = 3,
                isDoneToday = progress.mathCorrectCount >= 5 && hasActivityToday,
            )
        } else {
            val subtitle = if (progress.detectiveAttemptCount == 0) {
                "Stay smart and safe online, $firstName"
            } else {
                val pct = (detectiveAccuracy * 100f).toInt().coerceIn(0, 100)
                "Level ${progress.mediaLevel} · $pct% safe picks"
            }
            steps += DailyMissionStep(
                id = "mission_detective",
                title = "Media Detective clue",
                subtitle = subtitle,
                reasonTag = if (detectiveAccuracy in 0f..0.7f) "Practice Focus" else "Online Safety",
                action = DailyMissionAction.OPEN_MEDIA_DETECTIVE,
                estimatedMinutes = 3,
                isDoneToday = progress.detectiveCorrectCount >= 3 && hasActivityToday,
            )
        }

        // 4. Cap off with Krio / curiosity prompt with MiTicha
        steps += DailyMissionStep(
            id = "mission_miticha",
            title = "Ask MiTicha a question",
            subtitle = "Use your voice mic or tap a Krio word tip",
            reasonTag = "Speak & Learn",
            action = DailyMissionAction.OPEN_MITICHA,
            estimatedMinutes = 2,
            isDoneToday = false,
        )

        return steps.take(4)
    }
}
