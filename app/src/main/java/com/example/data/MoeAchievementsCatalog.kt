package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class ExplorerLevelInfo(
    val level: Int,
    val title: String,
    val totalXp: Int,
    val currentLevelStartXp: Int,
    val nextLevelXp: Int,
) {
    val xpIntoLevel: Int
        get() = (totalXp - currentLevelStartXp).coerceAtLeast(0)

    val xpNeededForNext: Int
        get() = (nextLevelXp - currentLevelStartXp).coerceAtLeast(1)

    val progressFraction: Float
        get() = if (level >= 10) 1f else (xpIntoLevel.toFloat() / xpNeededForNext.toFloat()).coerceIn(0f, 1f)
}

data class AchievementBadge(
    val id: String,
    val title: String,
    val requirement: String,
    val icon: ImageVector,
    val accentColor: Color,
    val isUnlocked: Boolean,
    val progressLabel: String,
)

object MoeAchievementsCatalog {
    private val levelThresholds = listOf(
        0,      // Lv 1
        60,     // Lv 2
        140,    // Lv 3
        250,    // Lv 4
        400,    // Lv 5
        590,    // Lv 6
        820,    // Lv 7
        1100,   // Lv 8
        1450,   // Lv 9
        1900,   // Lv 10
    )

    private val levelTitles = listOf(
        "Seedling Reader",
        "Bright Explorer",
        "Story Seeker",
        "Word Builder",
        "Salone Scholar",
        "Phonics Hero",
        "Page Turn Champion",
        "Wisdom Keeper",
        "Master Storyteller",
        "MOE Legend",
    )

    fun computeXp(progress: ChildProgress): Int {
        val storyXp = progress.completedStoryIds.size * 45
        val pageXp = progress.storyPageProgress.values.sum() * 8
        val wordXp = progress.knownReadingWords.size * 6
        val starXp = progress.gameStars * 10
        val packXp = progress.completedWordPackIds.size * 35
        val streakXp = progress.bestStreakDays * 15
        val mathXp = progress.mathCorrectCount * 8
        val detectiveXp = progress.detectiveCorrectCount * 10
        return storyXp + pageXp + wordXp + starXp + packXp + streakXp + mathXp + detectiveXp
    }

    fun computeLevel(progress: ChildProgress): ExplorerLevelInfo {
        val xp = computeXp(progress)
        var lvlIndex = 0
        for (i in levelThresholds.indices) {
            if (xp >= levelThresholds[i]) {
                lvlIndex = i
            }
        }
        val level = lvlIndex + 1
        val startXp = levelThresholds[lvlIndex]
        val nextXp = if (lvlIndex < levelThresholds.lastIndex) {
            levelThresholds[lvlIndex + 1]
        } else {
            levelThresholds.last()
        }
        return ExplorerLevelInfo(
            level = level,
            title = levelTitles[lvlIndex],
            totalXp = xp,
            currentLevelStartXp = startXp,
            nextLevelXp = nextXp,
        )
    }

    fun badgesFor(progress: ChildProgress): List<AchievementBadge> {
        val storiesDone = progress.completedStoryIds.size
        val knownWords = progress.knownReadingWords.size
        val stars = progress.gameStars
        val streak = maxOf(progress.streakDays, progress.bestStreakDays)
        val packsDone = progress.completedWordPackIds.size
        val mathDone = progress.mathCorrectCount
        val detectiveDone = progress.detectiveCorrectCount
        val stickers = progress.unlockedStickerIds.size

        return listOf(
            AchievementBadge(
                id = "badge_first_story",
                title = "First Story",
                requirement = "Finish 1 story",
                icon = Icons.Rounded.AutoStories,
                accentColor = Color(0xFFF39C12),
                isUnlocked = storiesDone >= 1,
                progressLabel = "${storiesDone.coerceAtMost(1)}/1",
            ),
            AchievementBadge(
                id = "badge_bookworm",
                title = "Bookworm",
                requirement = "Finish 3 stories",
                icon = Icons.Rounded.MenuBook,
                accentColor = Color(0xFF1F4C97),
                isUnlocked = storiesDone >= 3,
                progressLabel = "${storiesDone.coerceAtMost(3)}/3",
            ),
            AchievementBadge(
                id = "badge_voice_star",
                title = "Clear Voice",
                requirement = "Pronounce 10 words",
                icon = Icons.Rounded.RecordVoiceOver,
                accentColor = Color(0xFF27AE60),
                isUnlocked = knownWords >= 10,
                progressLabel = "${knownWords.coerceAtMost(10)}/10",
            ),
            AchievementBadge(
                id = "badge_word_wizard",
                title = "Word Wizard",
                requirement = "Pronounce 30 words",
                icon = Icons.Rounded.Spellcheck,
                accentColor = Color(0xFF8E44AD),
                isUnlocked = knownWords >= 30,
                progressLabel = "${knownWords.coerceAtMost(30)}/30",
            ),
            AchievementBadge(
                id = "badge_streak_3",
                title = "3-Day Flame",
                requirement = "Read 3 days in a row",
                icon = Icons.Rounded.LocalFireDepartment,
                accentColor = Color(0xFFE67E22),
                isUnlocked = streak >= 3,
                progressLabel = "${streak.coerceAtMost(3)}/3",
            ),
            AchievementBadge(
                id = "badge_streak_7",
                title = "Week Hero",
                requirement = "7-day reading streak",
                icon = Icons.Rounded.EmojiEvents,
                accentColor = Color(0xFFD35400),
                isUnlocked = streak >= 7,
                progressLabel = "${streak.coerceAtMost(7)}/7",
            ),
            AchievementBadge(
                id = "badge_star_collector",
                title = "Star Collector",
                requirement = "Earn 15 stars",
                icon = Icons.Rounded.Star,
                accentColor = Color(0xFFF1C40F),
                isUnlocked = stars >= 15,
                progressLabel = "${stars.coerceAtMost(15)}/15",
            ),
            AchievementBadge(
                id = "badge_math_whiz",
                title = "Math Whiz",
                requirement = "5 Math Sprint wins",
                icon = Icons.Rounded.Calculate,
                accentColor = Color(0xFF16A085),
                isUnlocked = mathDone >= 5,
                progressLabel = "${mathDone.coerceAtMost(5)}/5",
            ),
            AchievementBadge(
                id = "badge_safety_scout",
                title = "Safety Scout",
                requirement = "5 Detective clues right",
                icon = Icons.Rounded.Security,
                accentColor = Color(0xFF2980B9),
                isUnlocked = detectiveDone >= 5,
                progressLabel = "${detectiveDone.coerceAtMost(5)}/5",
            ),
            AchievementBadge(
                id = "badge_sticker_pal",
                title = "Sticker Pal",
                requirement = "Unlock 4 stickers or 2 packs",
                icon = Icons.Rounded.AutoAwesome,
                accentColor = Color(0xFFE84393),
                isUnlocked = stickers >= 4 || packsDone >= 2,
                progressLabel = "${stickers.coerceAtMost(4)}/4",
            ),
        )
    }

    fun formatWeeklyTeacherReport(
        child: ChildProfile,
        progress: ChildProgress,
    ): String {
        val levelInfo = computeLevel(progress)
        val unlockedBadges = badgesFor(progress).count { it.isUnlocked }
        val totalWeekMinutes = progress.dailyMinutesByDay.values.sum().coerceAtLeast(progress.dailyMinutesUsed)
        val mathPct = if (progress.mathAttemptCount > 0) {
            "${(progress.mathCorrectCount * 100) / progress.mathAttemptCount}%"
        } else {
            "—"
        }
        val detectivePct = if (progress.detectiveAttemptCount > 0) {
            "${(progress.detectiveCorrectCount * 100) / progress.detectiveAttemptCount}%"
        } else {
            "—"
        }
        return buildString {
            appendLine("📚 MOE Weekly Teacher Report Card")
            appendLine("Student: ${child.name} · Age ${child.age} · Class ${child.classLevel}")
            appendLine("Explorer Level: Lv ${levelInfo.level} (${levelInfo.title}) · ${levelInfo.totalXp} XP")
            appendLine("Badges Unlocked: $unlockedBadges/${badgesFor(progress).size} · Stickers: ${progress.unlockedStickerIds.size}")
            appendLine("Streak: ${progress.streakDays} days (Best: ${progress.bestStreakDays}d)")
            appendLine("Reading Time (recent): $totalWeekMinutes min · Daily Goal: ${child.dailyMinutesGoal} min")
            appendLine("Stories Finished: ${progress.completedStoryIds.size} · Started: ${progress.storyPageProgress.size}")
            appendLine("Words Pronounced Clearly: ${progress.knownReadingWords.size}")
            appendLine("Words to Practice: ${progress.practiceSpellingWords.sorted().take(12).joinToString(", ").ifEmpty { "None" }}")
            appendLine("Math Sprint: ${progress.mathCorrectCount}/${progress.mathAttemptCount} ($mathPct)")
            append("Media Detective: ${progress.detectiveCorrectCount}/${progress.detectiveAttemptCount} ($detectivePct)")
        }
    }
}
