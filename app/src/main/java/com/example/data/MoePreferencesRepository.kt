package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.Calendar
import java.util.Locale
import java.util.UUID

private val Context.moeDataStore: DataStore<Preferences> by preferencesDataStore(name = "moe_prefs")

data class ChildProfile(
    val id: String,
    val name: String,
    val age: Int,
    val classLevel: Int,
    val avatarFilePath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val dailyMinutesGoal: Int = 25,
    val bedtimeLockEnabled: Boolean = true,
    val offlineAutoDownloadEnabled: Boolean = true,
    val autoReadAloudEnabled: Boolean = false,
    val safeAiFilterEnabled: Boolean = true,
) {
    val firstName: String
        get() = name.trim().substringBefore(" ").ifBlank { name.trim() }
}

data class ChildProgress(
    val currentReadingStoryId: String? = null,
    val storyPageProgress: Map<String, Int> = emptyMap(),
    val gameStars: Int = 0,
    val mediaLevel: Int = 1,
    val recentlyViewedStoryIds: List<String> = emptyList(),
    val bookmarkedStoryIds: Set<String> = emptySet(),
    val practiceSpellingWords: Set<String> = emptySet(),
    val knownReadingWords: Set<String> = emptySet(),
    val mathCorrectCount: Int = 0,
    val mathAttemptCount: Int = 0,
    val detectiveCorrectCount: Int = 0,
    val detectiveAttemptCount: Int = 0,
    val dailyMinutesUsed: Int = 0,
    val dailyBonusMinutes: Int = 0,
    val lastActiveDayKey: String = "",
    val streakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val activeDaysHistory: Set<String> = emptySet(),
    val dailyMinutesByDay: Map<String, Int> = emptyMap(),
    val dailyActivityByDay: Map<String, Int> = emptyMap(),
    val completedStoryIds: Set<String> = emptySet(),
    val completedWordPackIds: Set<String> = emptySet(),
    val unlockedStickerIds: Set<String> = emptySet(),
    val soloCheckRecentResults: List<Boolean> = emptyList(),
    val soloCheckCurrentStreak: Int = 0,
    val soloCheckBestStreak: Int = 0,
    val soloCheckCorrectCount: Int = 0,
    val soloCheckAttemptCount: Int = 0,
) {
    /**
     * Effective streak accounting for missed days without overwriting stored history.
     */
    fun effectiveStreakDays(todayKey: String, yesterdayKey: String): Int {
        return when (lastActiveDayKey) {
            todayKey, yesterdayKey -> streakDays
            else -> if (streakDays > 0 && lastActiveDayKey.isEmpty()) streakDays else 0
        }
    }
}

data class MoeUserSession(
    val hasCompletedOnboarding: Boolean = false,
    val children: List<ChildProfile> = emptyList(),
    val activeChildId: String? = null,
    val currentReadingStoryId: String? = null,
    val storyPageProgress: Map<String, Int> = emptyMap(),
    val gameStars: Int = 0,
    val mediaLevel: Int = 3,
    val recentlyViewedStoryIds: List<String> = emptyList(),
    val bookmarkedStoryIds: Set<String> = emptySet(),
    val soundEffectsEnabled: Boolean = true,
    val voicePromptsEnabled: Boolean = false,
    val purchasedStoryIds: Set<String> = DEFAULT_FREE_STARTER_IDS,
    val cartStoryIds: Set<String> = emptySet(),
    val downloadedStoryIds: Set<String> = emptySet(),
    val userReviews: Map<String, BookReview> = emptyMap(),
    val orderReceipts: List<BookOrderReceipt> = emptyList(),
    val walletCreditCents: Int = 1500,
    val hasActiveTermPass: Boolean = false,
    val termPassCode: String? = null,
    val practiceSpellingWords: Set<String> = emptySet(),
    val knownReadingWords: Set<String> = emptySet(),
    val childProgressById: Map<String, ChildProgress> = emptyMap(),
    val parentPin: String? = null,
    val installedWordPackIds: Set<String> = emptySet(),
    val bedtimeStartHour: Int = 20,
    val bedtimeEndHour: Int = 6,
    val customStories: List<CustomStory> = emptyList(),
    val customWordLists: List<CustomWordList> = emptyList(),
    val hasPendingCloudSync: Boolean = false,
) {
    fun isStoryOwned(story: MoeStory): Boolean =
        story.isFree || hasActiveTermPass || story.id in purchasedStoryIds

    fun progressForChild(childId: String?): ChildProgress {
        if (!childId.isNullOrBlank()) {
            childProgressById[childId]?.let { return it }
        }
        return ChildProgress()
    }

    val activeChild: ChildProfile?
        get() = children.firstOrNull { it.id == activeChildId } ?: children.firstOrNull()

    val activeProgress: ChildProgress
        get() = progressForChild(activeChildId ?: children.firstOrNull()?.id)

    companion object {
        val DEFAULT_FREE_STARTER_IDS = setOf(
            "story_ola_and_ball",
            "story_dog_and_bone",
            "story_anansi_magic_pot",
            "story_bakery_fractions",
        )
    }
}

sealed interface VoucherRedeemResult {
    data class Success(
        val receipt: BookOrderReceipt,
        val voucherCode: String,
    ) : VoucherRedeemResult

    data object InvalidCode : VoucherRedeemResult
}

class MoePreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val CHILDREN_JSON = stringPreferencesKey("children_profiles_json")
        val ACTIVE_CHILD_ID = stringPreferencesKey("active_child_id")
        val CURRENT_STORY_ID = stringPreferencesKey("current_reading_story_id")
        val STORY_PAGE_PROGRESS_JSON = stringPreferencesKey("story_page_progress_json")
        val GAME_STARS = intPreferencesKey("game_stars")
        val RECENT_STORIES_JSON = stringPreferencesKey("recent_stories_json")
        val BOOKMARKS = stringSetPreferencesKey("bookmarked_story_ids")
        val SOUND_EFFECTS_ENABLED = booleanPreferencesKey("sound_effects_enabled")
        val VOICE_PROMPTS_ENABLED = booleanPreferencesKey("voice_prompts_enabled_v2")
        val PURCHASED_STORY_IDS = stringSetPreferencesKey("purchased_story_ids")
        val CART_STORY_IDS = stringSetPreferencesKey("cart_story_ids")
        val DOWNLOADED_STORY_IDS = stringSetPreferencesKey("downloaded_story_ids")
        val USER_REVIEWS_JSON = stringPreferencesKey("user_reviews_json")
        val ORDER_RECEIPTS_JSON = stringPreferencesKey("order_receipts_json")
        val WALLET_CREDIT_CENTS = intPreferencesKey("wallet_credit_cents")
        val HAS_ACTIVE_TERM_PASS = booleanPreferencesKey("has_active_term_pass")
        val TERM_PASS_CODE = stringPreferencesKey("term_pass_code")
        val PRACTICE_SPELLING_WORDS = stringSetPreferencesKey("practice_spelling_words")
        val KNOWN_READING_WORDS = stringSetPreferencesKey("known_reading_words")
        val CHILD_PROGRESS_JSON = stringPreferencesKey("child_progress_json")
        val PARENT_PIN = stringPreferencesKey("parent_pin")
        val INSTALLED_WORD_PACK_IDS = stringSetPreferencesKey("installed_word_pack_ids")
        val BEDTIME_START_HOUR = intPreferencesKey("bedtime_start_hour")
        val BEDTIME_END_HOUR = intPreferencesKey("bedtime_end_hour")
        val CUSTOM_STORIES_JSON = stringPreferencesKey("custom_stories_json")
        val CUSTOM_WORD_LISTS_JSON = stringPreferencesKey("custom_word_lists_json")
        val PENDING_CLOUD_SYNC = booleanPreferencesKey("pending_cloud_sync")
    }

    val sessionFlow: Flow<MoeUserSession> = context.moeDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            MoeUserSession(
                hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false,
                children = decodeChildren(prefs[Keys.CHILDREN_JSON]),
                activeChildId = prefs[Keys.ACTIVE_CHILD_ID]?.takeIf { it.isNotBlank() },
                currentReadingStoryId = prefs[Keys.CURRENT_STORY_ID]?.takeIf { it.isNotBlank() },
                storyPageProgress = decodeIntMap(prefs[Keys.STORY_PAGE_PROGRESS_JSON]),
                gameStars = prefs[Keys.GAME_STARS] ?: 0,
                recentlyViewedStoryIds = decodeStringList(prefs[Keys.RECENT_STORIES_JSON]),
                bookmarkedStoryIds = prefs[Keys.BOOKMARKS] ?: emptySet(),
                soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS_ENABLED] ?: true,
                voicePromptsEnabled = prefs[Keys.VOICE_PROMPTS_ENABLED] ?: false,
                purchasedStoryIds = (prefs[Keys.PURCHASED_STORY_IDS] ?: emptySet()) + MoeUserSession.DEFAULT_FREE_STARTER_IDS,
                cartStoryIds = prefs[Keys.CART_STORY_IDS] ?: emptySet(),
                downloadedStoryIds = prefs[Keys.DOWNLOADED_STORY_IDS] ?: emptySet(),
                userReviews = decodeReviews(prefs[Keys.USER_REVIEWS_JSON]),
                orderReceipts = decodeReceipts(prefs[Keys.ORDER_RECEIPTS_JSON]),
                walletCreditCents = prefs[Keys.WALLET_CREDIT_CENTS] ?: 1500,
                hasActiveTermPass = prefs[Keys.HAS_ACTIVE_TERM_PASS] ?: false,
                termPassCode = prefs[Keys.TERM_PASS_CODE]?.takeIf { it.isNotBlank() },
                practiceSpellingWords = prefs[Keys.PRACTICE_SPELLING_WORDS] ?: emptySet(),
                knownReadingWords = prefs[Keys.KNOWN_READING_WORDS] ?: emptySet(),
                childProgressById = decodeChildProgressMap(prefs[Keys.CHILD_PROGRESS_JSON]),
                parentPin = prefs[Keys.PARENT_PIN]?.takeIf { it.length == 4 },
                installedWordPackIds = prefs[Keys.INSTALLED_WORD_PACK_IDS] ?: emptySet(),
                bedtimeStartHour = prefs[Keys.BEDTIME_START_HOUR] ?: 20,
                bedtimeEndHour = prefs[Keys.BEDTIME_END_HOUR] ?: 6,
                customStories = decodeCustomStories(prefs[Keys.CUSTOM_STORIES_JSON]),
                customWordLists = decodeCustomWordLists(prefs[Keys.CUSTOM_WORD_LISTS_JSON]),
                hasPendingCloudSync = prefs[Keys.PENDING_CLOUD_SYNC] ?: false,
            )
        }

    suspend fun markOnboardingComplete() {
        context.moeDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = true
        }
    }

    suspend fun setActiveChild(childId: String?) {
        context.moeDataStore.edit { prefs ->
            if (childId == null) {
                prefs.remove(Keys.ACTIVE_CHILD_ID)
            } else {
                prefs[Keys.ACTIVE_CHILD_ID] = childId
            }
        }
    }

    private fun todayDayKey(): String {
        val cal = Calendar.getInstance()
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    private fun yesterdayDayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    private fun resolveTargetChildId(prefs: Preferences): String {
        return prefs[Keys.ACTIVE_CHILD_ID]?.takeIf { it.isNotBlank() }
            ?: decodeChildren(prefs[Keys.CHILDREN_JSON]).firstOrNull()?.id
            ?: "explorer"
    }

    private fun editChildProgress(
        prefs: androidx.datastore.preferences.core.MutablePreferences,
        childId: String,
        transform: (ChildProgress) -> ChildProgress,
    ) {
        prefs[Keys.PENDING_CLOUD_SYNC] = true
        val all = decodeChildProgressMap(prefs[Keys.CHILD_PROGRESS_JSON]).toMutableMap()
        val current = all[childId] ?: ChildProgress()
        val today = todayDayKey()
        val normalized = if (current.lastActiveDayKey.isNotEmpty() && current.lastActiveDayKey != today) {
            current.copy(dailyMinutesUsed = 0, dailyBonusMinutes = 0)
        } else {
            current
        }
        val updated = transform(normalized)
        all[childId] = updated
        prefs[Keys.CHILD_PROGRESS_JSON] = encodeChildProgressMap(all)
    }

    private fun recordDailyHabit(
        prog: ChildProgress,
        today: String,
        yesterday: String,
        minutesDelta: Int = 0,
        activityDelta: Int = 0,
    ): ChildProgress {
        val nextStreak = when (prog.lastActiveDayKey) {
            today -> prog.streakDays.coerceAtLeast(1)
            yesterday -> prog.streakDays + 1
            else -> 1
        }
        val nextBest = maxOf(prog.bestStreakDays, nextStreak)
        val updatedActiveDays = (prog.activeDaysHistory + today).sorted().takeLast(30).toSet()
        val updatedMinutesMap = if (minutesDelta > 0) {
            val next = prog.dailyMinutesByDay.toMutableMap()
            next[today] = (next[today] ?: 0) + minutesDelta
            trimDayMap(next)
        } else {
            prog.dailyMinutesByDay
        }
        val updatedActivityMap = if (activityDelta > 0) {
            val next = prog.dailyActivityByDay.toMutableMap()
            next[today] = (next[today] ?: 0) + activityDelta
            trimDayMap(next)
        } else {
            prog.dailyActivityByDay
        }
        return prog.copy(
            lastActiveDayKey = today,
            streakDays = nextStreak,
            bestStreakDays = nextBest,
            activeDaysHistory = updatedActiveDays,
            dailyMinutesByDay = updatedMinutesMap,
            dailyActivityByDay = updatedActivityMap,
            dailyMinutesUsed = prog.dailyMinutesUsed + minutesDelta,
        )
    }

    private fun trimDayMap(map: Map<String, Int>, maxDays: Int = 30): Map<String, Int> {
        val keepKeys = map.keys.sorted().takeLast(maxDays).toSet()
        return map.filterKeys { it in keepKeys }
    }

    suspend fun updateReadingProgress(storyId: String, pageOneBased: Int) {
        context.moeDataStore.edit { prefs ->
            // Mirror top-level fallback for parent/legacy reads
            prefs[Keys.CURRENT_STORY_ID] = storyId
            val currentMap = decodeIntMap(prefs[Keys.STORY_PAGE_PROGRESS_JSON]).toMutableMap()
            currentMap[storyId] = pageOneBased
            prefs[Keys.STORY_PAGE_PROGRESS_JSON] = encodeIntMap(currentMap)
            val recent = decodeStringList(prefs[Keys.RECENT_STORIES_JSON])
            val updatedRecent = (listOf(storyId) + recent.filterNot { it == storyId }).take(10)
            prefs[Keys.RECENT_STORIES_JSON] = encodeStringList(updatedRecent)

            val childId = resolveTargetChildId(prefs)
            val today = todayDayKey()
            val yesterday = yesterdayDayKey()
            editChildProgress(prefs, childId) { prog ->
                val childPages = prog.storyPageProgress.toMutableMap()
                childPages[storyId] = pageOneBased
                val childRecent = (listOf(storyId) + prog.recentlyViewedStoryIds.filterNot { it == storyId }).take(10)
                recordDailyHabit(
                    prog = prog.copy(
                        currentReadingStoryId = storyId,
                        storyPageProgress = childPages,
                        recentlyViewedStoryIds = childRecent,
                    ),
                    today = today,
                    yesterday = yesterday,
                    activityDelta = 1,
                )
            }
        }
    }

    suspend fun addGameStar(points: Int = 1) {
        context.moeDataStore.edit { prefs ->
            prefs[Keys.GAME_STARS] = (prefs[Keys.GAME_STARS] ?: 0) + points
            val childId = resolveTargetChildId(prefs)
            val today = todayDayKey()
            val yesterday = yesterdayDayKey()
            editChildProgress(prefs, childId) { prog ->
                recordDailyHabit(
                    prog = prog.copy(gameStars = prog.gameStars + points),
                    today = today,
                    yesterday = yesterday,
                    activityDelta = 1,
                )
            }
        }
    }

    suspend fun markStoryCompleted(storyId: String): Boolean {
        var unlockedNewSticker = false
        val stickerId = MoeStickersCatalog.stickerForStory(storyId).id
        context.moeDataStore.edit { prefs ->
            val childId = resolveTargetChildId(prefs)
            val today = todayDayKey()
            val yesterday = yesterdayDayKey()
            editChildProgress(prefs, childId) { prog ->
                val isNew = stickerId !in prog.unlockedStickerIds
                if (isNew) unlockedNewSticker = true
                recordDailyHabit(
                    prog = prog.copy(
                        completedStoryIds = prog.completedStoryIds + storyId,
                        unlockedStickerIds = prog.unlockedStickerIds + stickerId,
                    ),
                    today = today,
                    yesterday = yesterday,
                    activityDelta = 1,
                )
            }
        }
        return unlockedNewSticker
    }

    suspend fun markWordPackCompleted(packId: String): Boolean {
        var unlockedNewSticker = false
        val stickerId = MoeStickersCatalog.stickerForPack(packId).id
        context.moeDataStore.edit { prefs ->
            val childId = resolveTargetChildId(prefs)
            val today = todayDayKey()
            val yesterday = yesterdayDayKey()
            editChildProgress(prefs, childId) { prog ->
                val isNew = stickerId !in prog.unlockedStickerIds
                if (isNew) unlockedNewSticker = true
                recordDailyHabit(
                    prog = prog.copy(
                        completedWordPackIds = prog.completedWordPackIds + packId,
                        unlockedStickerIds = prog.unlockedStickerIds + stickerId,
                    ),
                    today = today,
                    yesterday = yesterday,
                    activityDelta = 1,
                )
            }
        }
        return unlockedNewSticker
    }

    suspend fun recordMathAnswer(correct: Boolean) {
        context.moeDataStore.edit { prefs ->
            if (correct) {
                prefs[Keys.GAME_STARS] = (prefs[Keys.GAME_STARS] ?: 0) + 1
            }
            val childId = resolveTargetChildId(prefs)
            val today = todayDayKey()
            val yesterday = yesterdayDayKey()
            editChildProgress(prefs, childId) { prog ->
                recordDailyHabit(
                    prog = prog.copy(
                        gameStars = prog.gameStars + if (correct) 1 else 0,
                        mathAttemptCount = prog.mathAttemptCount + 1,
                        mathCorrectCount = prog.mathCorrectCount + if (correct) 1 else 0,
                    ),
                    today = today,
                    yesterday = yesterday,
                    activityDelta = 1,
                )
            }
        }
    }

    suspend fun recordDetectiveAnswer(correct: Boolean) {
        context.moeDataStore.edit { prefs ->
            if (correct) {
                prefs[Keys.GAME_STARS] = (prefs[Keys.GAME_STARS] ?: 0) + 1
            }
            val childId = resolveTargetChildId(prefs)
            val today = todayDayKey()
            val yesterday = yesterdayDayKey()
            editChildProgress(prefs, childId) { prog ->
                val nextCorrect = prog.detectiveCorrectCount + if (correct) 1 else 0
                val nextLevel = (1 + nextCorrect / 3).coerceIn(1, 10)
                recordDailyHabit(
                    prog = prog.copy(
                        gameStars = prog.gameStars + if (correct) 1 else 0,
                        detectiveAttemptCount = prog.detectiveAttemptCount + 1,
                        detectiveCorrectCount = nextCorrect,
                        mediaLevel = maxOf(prog.mediaLevel, nextLevel),
                    ),
                    today = today,
                    yesterday = yesterday,
                    activityDelta = 1,
                )
            }
        }
    }

    suspend fun recordSoloCheckResult(passed: Boolean) {
        context.moeDataStore.edit { prefs ->
            val childId = resolveTargetChildId(prefs)
            val today = todayDayKey()
            val yesterday = yesterdayDayKey()
            editChildProgress(prefs, childId) { prog ->
                val updatedRecent = (prog.soloCheckRecentResults + passed).takeLast(12)
                val nextStreak = if (passed) prog.soloCheckCurrentStreak + 1 else 0
                recordDailyHabit(
                    prog = prog.copy(
                        soloCheckRecentResults = updatedRecent,
                        soloCheckCurrentStreak = nextStreak,
                        soloCheckBestStreak = maxOf(prog.soloCheckBestStreak, nextStreak),
                        soloCheckCorrectCount = prog.soloCheckCorrectCount + if (passed) 1 else 0,
                        soloCheckAttemptCount = prog.soloCheckAttemptCount + 1,
                    ),
                    today = today,
                    yesterday = yesterday,
                    activityDelta = if (passed) 1 else 0,
                )
            }
        }
    }

    suspend fun addLearningMinutes(minutes: Int = 1) {
        if (minutes <= 0) return
        context.moeDataStore.edit { prefs ->
            val childId = resolveTargetChildId(prefs)
            val today = todayDayKey()
            val yesterday = yesterdayDayKey()
            editChildProgress(prefs, childId) { prog ->
                recordDailyHabit(
                    prog = prog,
                    today = today,
                    yesterday = yesterday,
                    minutesDelta = minutes,
                )
            }
        }
    }

    /**
     * Records minutes and/or activity for a specific day key (YYYY-MM-DD), useful for
     * offline backfills and deterministic unit testing of weekly charts and streaks.
     */
    suspend fun recordHabitForDay(
        childId: String,
        dayKey: String,
        minutesDelta: Int = 0,
        activityDelta: Int = 1,
    ) {
        context.moeDataStore.edit { prefs ->
            val all = decodeChildProgressMap(prefs[Keys.CHILD_PROGRESS_JSON]).toMutableMap()
            val current = all[childId] ?: ChildProgress()
            val updatedActive = (current.activeDaysHistory + dayKey).sorted().takeLast(30).toSet()
            val updatedMins = if (minutesDelta > 0) {
                val m = current.dailyMinutesByDay.toMutableMap()
                m[dayKey] = (m[dayKey] ?: 0) + minutesDelta
                trimDayMap(m)
            } else {
                current.dailyMinutesByDay
            }
            val updatedActs = if (activityDelta > 0) {
                val a = current.dailyActivityByDay.toMutableMap()
                a[dayKey] = (a[dayKey] ?: 0) + activityDelta
                trimDayMap(a)
            } else {
                current.dailyActivityByDay
            }
            val nextDailyUsed = if (dayKey == todayDayKey()) {
                current.dailyMinutesUsed + minutesDelta
            } else {
                current.dailyMinutesUsed
            }
            val consecutiveStreak = computeConsecutiveStreak(updatedActive, todayDayKey(), yesterdayDayKey())
            all[childId] = current.copy(
                activeDaysHistory = updatedActive,
                dailyMinutesByDay = updatedMins,
                dailyActivityByDay = updatedActs,
                dailyMinutesUsed = nextDailyUsed,
                lastActiveDayKey = maxOf(current.lastActiveDayKey, dayKey),
                streakDays = maxOf(current.streakDays, consecutiveStreak),
                bestStreakDays = maxOf(current.bestStreakDays, consecutiveStreak),
            )
            prefs[Keys.CHILD_PROGRESS_JSON] = encodeChildProgressMap(all)
        }
    }

    private fun computeConsecutiveStreak(
        activeDays: Set<String>,
        todayKey: String,
        yesterdayKey: String,
    ): Int {
        if (activeDays.isEmpty()) return 0
        val startOffset = when {
            todayKey in activeDays -> 0
            yesterdayKey in activeDays -> -1
            else -> return 0
        }
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, startOffset)
        var count = 0
        while (count < 365) {
            val key = String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH),
            )
            if (key in activeDays) {
                count++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return count
    }

    suspend fun grantExtraDailyMinutes(childId: String, extraMinutes: Int = 10) {
        context.moeDataStore.edit { prefs ->
            val today = todayDayKey()
            editChildProgress(prefs, childId) { prog ->
                prog.copy(
                    dailyBonusMinutes = prog.dailyBonusMinutes + extraMinutes,
                    lastActiveDayKey = today,
                )
            }
        }
    }

    suspend fun savePracticeSpellingWord(word: String) {
        val clean = word.trim().filter { it.isLetter() }.lowercase()
        if (clean.length < 2) return
        context.moeDataStore.edit { prefs ->
            val current = prefs[Keys.PRACTICE_SPELLING_WORDS] ?: emptySet()
            prefs[Keys.PRACTICE_SPELLING_WORDS] = current + clean
            val childId = resolveTargetChildId(prefs)
            editChildProgress(prefs, childId) { prog ->
                prog.copy(practiceSpellingWords = prog.practiceSpellingWords + clean)
            }
        }
    }

    suspend fun removePracticeSpellingWord(word: String) {
        val clean = word.trim().filter { it.isLetter() }.lowercase()
        context.moeDataStore.edit { prefs ->
            val current = prefs[Keys.PRACTICE_SPELLING_WORDS] ?: emptySet()
            prefs[Keys.PRACTICE_SPELLING_WORDS] = current - clean
            val childId = resolveTargetChildId(prefs)
            editChildProgress(prefs, childId) { prog ->
                prog.copy(practiceSpellingWords = prog.practiceSpellingWords - clean)
            }
        }
    }

    suspend fun markReadingWordKnown(word: String) {
        val clean = word.trim().filter { it.isLetter() }.lowercase()
        if (clean.isEmpty()) return
        context.moeDataStore.edit { prefs ->
            val current = prefs[Keys.KNOWN_READING_WORDS] ?: emptySet()
            prefs[Keys.KNOWN_READING_WORDS] = current + clean
            val childId = resolveTargetChildId(prefs)
            editChildProgress(prefs, childId) { prog ->
                prog.copy(knownReadingWords = prog.knownReadingWords + clean)
            }
        }
    }

    suspend fun markReadingWordNeedsHelp(word: String) {
        val clean = word.trim().filter { it.isLetter() }.lowercase()
        if (clean.isEmpty()) return
        context.moeDataStore.edit { prefs ->
            val known = prefs[Keys.KNOWN_READING_WORDS] ?: emptySet()
            prefs[Keys.KNOWN_READING_WORDS] = known - clean
            if (clean.length >= 2) {
                val practice = prefs[Keys.PRACTICE_SPELLING_WORDS] ?: emptySet()
                prefs[Keys.PRACTICE_SPELLING_WORDS] = practice + clean
            }
            val childId = resolveTargetChildId(prefs)
            editChildProgress(prefs, childId) { prog ->
                val updatedPractice = if (clean.length >= 2) {
                    prog.practiceSpellingWords + clean
                } else {
                    prog.practiceSpellingWords
                }
                prog.copy(
                    knownReadingWords = prog.knownReadingWords - clean,
                    practiceSpellingWords = updatedPractice,
                )
            }
        }
    }

    suspend fun setParentPin(pin: String?) {
        context.moeDataStore.edit { prefs ->
            val clean = pin?.filter { it.isDigit() }
            if (clean.isNullOrBlank() || clean.length != 4) {
                prefs.remove(Keys.PARENT_PIN)
            } else {
                prefs[Keys.PARENT_PIN] = clean
            }
        }
    }

    suspend fun setBedtimeWindow(startHour: Int, endHour: Int) {
        context.moeDataStore.edit { prefs ->
            prefs[Keys.BEDTIME_START_HOUR] = startHour.coerceIn(0, 23)
            prefs[Keys.BEDTIME_END_HOUR] = endHour.coerceIn(0, 23)
            prefs[Keys.PENDING_CLOUD_SYNC] = true
        }
    }

    suspend fun setPendingCloudSync(pending: Boolean) {
        context.moeDataStore.edit { prefs ->
            prefs[Keys.PENDING_CLOUD_SYNC] = pending
        }
    }

    suspend fun toggleInstalledWordPack(packId: String) {
        context.moeDataStore.edit { prefs ->
            val current = prefs[Keys.INSTALLED_WORD_PACK_IDS] ?: emptySet()
            prefs[Keys.INSTALLED_WORD_PACK_IDS] = if (packId in current) {
                current - packId
            } else {
                current + packId
            }
        }
    }

    suspend fun addChildProfile(
        name: String,
        age: Int,
        classLevel: Int,
        pickedPhotoUri: Uri?,
    ) {
        val childId = UUID.randomUUID().toString()
        val localAvatarPath = if (pickedPhotoUri != null) {
            copyAvatarToInternalStorage(childId, pickedPhotoUri)
        } else {
            null
        }
        val newChild = ChildProfile(
            id = childId,
            name = name.trim(),
            age = age,
            classLevel = classLevel,
            avatarFilePath = localAvatarPath,
            createdAt = System.currentTimeMillis(),
        )
        context.moeDataStore.edit { prefs ->
            val current = decodeChildren(prefs[Keys.CHILDREN_JSON])
            val updated = listOf(newChild) + current
            prefs[Keys.CHILDREN_JSON] = encodeChildren(updated)
            prefs[Keys.ONBOARDING_DONE] = true
            prefs[Keys.PENDING_CLOUD_SYNC] = true
        }
    }

    suspend fun updateChildProfile(
        childId: String,
        name: String,
        age: Int,
        classLevel: Int,
        pickedPhotoUri: Uri?,
    ) {
        val localAvatarPath = if (pickedPhotoUri != null) {
            copyAvatarToInternalStorage(childId, pickedPhotoUri)
        } else {
            null
        }
        context.moeDataStore.edit { prefs ->
            val current = decodeChildren(prefs[Keys.CHILDREN_JSON])
            val updated = current.map { existing ->
                if (existing.id == childId) {
                    existing.copy(
                        name = name.trim(),
                        age = age,
                        classLevel = classLevel,
                        avatarFilePath = localAvatarPath ?: existing.avatarFilePath,
                    )
                } else {
                    existing
                }
            }
            prefs[Keys.CHILDREN_JSON] = encodeChildren(updated)
            prefs[Keys.PENDING_CLOUD_SYNC] = true
        }
    }

    suspend fun updateChildRoutine(
        childId: String,
        dailyMinutesGoal: Int,
        bedtimeLockEnabled: Boolean,
        offlineAutoDownloadEnabled: Boolean,
        autoReadAloudEnabled: Boolean,
        safeAiFilterEnabled: Boolean,
    ) {
        context.moeDataStore.edit { prefs ->
            val current = decodeChildren(prefs[Keys.CHILDREN_JSON])
            val updated = current.map { existing ->
                if (existing.id == childId) {
                    existing.copy(
                        dailyMinutesGoal = dailyMinutesGoal,
                        bedtimeLockEnabled = bedtimeLockEnabled,
                        offlineAutoDownloadEnabled = offlineAutoDownloadEnabled,
                        autoReadAloudEnabled = autoReadAloudEnabled,
                        safeAiFilterEnabled = safeAiFilterEnabled,
                    )
                } else {
                    existing
                }
            }
            prefs[Keys.CHILDREN_JSON] = encodeChildren(updated)
            prefs[Keys.PENDING_CLOUD_SYNC] = true
        }
    }

    suspend fun removeChildProfile(childId: String) {
        context.moeDataStore.edit { prefs ->
            val current = decodeChildren(prefs[Keys.CHILDREN_JSON])
            val target = current.firstOrNull { it.id == childId }
            if (target?.avatarFilePath != null) {
                File(target.avatarFilePath).delete()
            }
            val updated = current.filterNot { it.id == childId }
            prefs[Keys.CHILDREN_JSON] = encodeChildren(updated)
            if (prefs[Keys.ACTIVE_CHILD_ID] == childId) {
                prefs.remove(Keys.ACTIVE_CHILD_ID)
            }
            val progressMap = decodeChildProgressMap(prefs[Keys.CHILD_PROGRESS_JSON]).toMutableMap()
            if (progressMap.remove(childId) != null) {
                prefs[Keys.CHILD_PROGRESS_JSON] = encodeChildProgressMap(progressMap)
            }
        }
    }

    suspend fun recordStoryViewed(storyId: String) {
        context.moeDataStore.edit { prefs ->
            val current = decodeStringList(prefs[Keys.RECENT_STORIES_JSON])
            val updated = (listOf(storyId) + current.filterNot { it == storyId }).take(10)
            prefs[Keys.RECENT_STORIES_JSON] = encodeStringList(updated)
            val activeId = prefs[Keys.ACTIVE_CHILD_ID]?.takeIf { it.isNotBlank() }
            if (activeId != null) {
                editChildProgress(prefs, activeId) { prog ->
                    prog.copy(
                        recentlyViewedStoryIds = (listOf(storyId) + prog.recentlyViewedStoryIds.filterNot { it == storyId }).take(10),
                    )
                }
            }
        }
    }

    suspend fun toggleBookmark(storyId: String) {
        context.moeDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKS] ?: emptySet()
            prefs[Keys.BOOKMARKS] = if (storyId in current) current - storyId else current + storyId
            val activeId = prefs[Keys.ACTIVE_CHILD_ID]?.takeIf { it.isNotBlank() }
            if (activeId != null) {
                editChildProgress(prefs, activeId) { prog ->
                    val updated = if (storyId in prog.bookmarkedStoryIds) {
                        prog.bookmarkedStoryIds - storyId
                    } else {
                        prog.bookmarkedStoryIds + storyId
                    }
                    prog.copy(bookmarkedStoryIds = updated)
                }
            }
        }
    }

    suspend fun setSensoryAudio(soundEffects: Boolean, voicePrompts: Boolean) {
        context.moeDataStore.edit { prefs ->
            prefs[Keys.SOUND_EFFECTS_ENABLED] = soundEffects
            prefs[Keys.VOICE_PROMPTS_ENABLED] = voicePrompts
        }
    }

    suspend fun toggleCartItem(storyId: String) {
        context.moeDataStore.edit { prefs ->
            val current = prefs[Keys.CART_STORY_IDS] ?: emptySet()
            prefs[Keys.CART_STORY_IDS] = if (storyId in current) current - storyId else current + storyId
        }
    }

    suspend fun removeFromCart(storyId: String) {
        context.moeDataStore.edit { prefs ->
            val current = prefs[Keys.CART_STORY_IDS] ?: emptySet()
            prefs[Keys.CART_STORY_IDS] = current - storyId
        }
    }

    suspend fun toggleOfflineDownload(storyId: String) {
        context.moeDataStore.edit { prefs ->
            val current = prefs[Keys.DOWNLOADED_STORY_IDS] ?: emptySet()
            prefs[Keys.DOWNLOADED_STORY_IDS] = if (storyId in current) current - storyId else current + storyId
        }
    }

    suspend fun topUpWallet(amountCents: Int = 1000) {
        context.moeDataStore.edit { prefs ->
            val current = prefs[Keys.WALLET_CREDIT_CENTS] ?: 1500
            prefs[Keys.WALLET_CREDIT_CENTS] = current + amountCents
        }
    }

    suspend fun submitBookReview(
        storyId: String,
        reviewerName: String,
        stars: Int,
        comment: String,
        tags: List<String>,
    ) {
        val review = BookReview(
            id = "user_$storyId",
            storyId = storyId,
            reviewerName = reviewerName.trim().ifBlank { "Family Reviewer" },
            stars = stars.coerceIn(1, 5),
            comment = comment.trim(),
            tags = tags,
            isUserReview = true,
            createdAt = System.currentTimeMillis(),
        )
        context.moeDataStore.edit { prefs ->
            val current = decodeReviews(prefs[Keys.USER_REVIEWS_JSON]).toMutableMap()
            current[storyId] = review
            prefs[Keys.USER_REVIEWS_JSON] = encodeReviews(current)
        }
    }

    suspend fun completePurchase(
        storyIds: List<String>,
        totalCents: Int,
        discountCents: Int,
        paymentMethod: String,
        promoCode: String?,
        deductWallet: Boolean,
    ): BookOrderReceipt {
        val orderCode = "MOE-${(10000..99999).random()}"
        val receipt = BookOrderReceipt(
            orderId = orderCode,
            storyIds = storyIds.distinct(),
            totalCents = totalCents,
            discountCents = discountCents,
            paymentMethod = paymentMethod,
            promoCode = promoCode?.takeIf { it.isNotBlank() },
            purchasedAt = System.currentTimeMillis(),
        )
        context.moeDataStore.edit { prefs ->
            val existingOwned = (prefs[Keys.PURCHASED_STORY_IDS] ?: emptySet()) + MoeUserSession.DEFAULT_FREE_STARTER_IDS
            prefs[Keys.PURCHASED_STORY_IDS] = existingOwned + storyIds

            val existingCart = prefs[Keys.CART_STORY_IDS] ?: emptySet()
            prefs[Keys.CART_STORY_IDS] = existingCart - storyIds.toSet()

            val existingDownloaded = prefs[Keys.DOWNLOADED_STORY_IDS] ?: emptySet()
            prefs[Keys.DOWNLOADED_STORY_IDS] = existingDownloaded + storyIds

            if (deductWallet) {
                val wallet = prefs[Keys.WALLET_CREDIT_CENTS] ?: 1500
                prefs[Keys.WALLET_CREDIT_CENTS] = (wallet - totalCents).coerceAtLeast(0)
            }

            val existingReceipts = decodeReceipts(prefs[Keys.ORDER_RECEIPTS_JSON])
            prefs[Keys.ORDER_RECEIPTS_JSON] = encodeReceipts(listOf(receipt) + existingReceipts)
        }
        return receipt
    }

    suspend fun purchaseTermPass(
        allStoryIds: List<String>,
        totalUnits: Int,
        discountUnits: Int,
        paymentMethod: String,
        promoCode: String?,
        deductWallet: Boolean,
    ): BookOrderReceipt {
        val orderCode = "TERM-${(10000..99999).random()}"
        val receipt = BookOrderReceipt(
            orderId = orderCode,
            storyIds = allStoryIds.distinct(),
            totalCents = totalUnits,
            discountCents = discountUnits,
            paymentMethod = paymentMethod,
            promoCode = promoCode?.takeIf { it.isNotBlank() },
            purchasedAt = System.currentTimeMillis(),
        )
        context.moeDataStore.edit { prefs ->
            prefs[Keys.HAS_ACTIVE_TERM_PASS] = true
            prefs[Keys.TERM_PASS_CODE] = orderCode
            val existingOwned = (prefs[Keys.PURCHASED_STORY_IDS] ?: emptySet()) + MoeUserSession.DEFAULT_FREE_STARTER_IDS
            prefs[Keys.PURCHASED_STORY_IDS] = existingOwned + allStoryIds
            prefs[Keys.CART_STORY_IDS] = emptySet()
            val existingDownloaded = prefs[Keys.DOWNLOADED_STORY_IDS] ?: emptySet()
            prefs[Keys.DOWNLOADED_STORY_IDS] = existingDownloaded + allStoryIds

            if (deductWallet) {
                val wallet = prefs[Keys.WALLET_CREDIT_CENTS] ?: 1500
                prefs[Keys.WALLET_CREDIT_CENTS] = (wallet - totalUnits).coerceAtLeast(0)
            }

            val existingReceipts = decodeReceipts(prefs[Keys.ORDER_RECEIPTS_JSON])
            prefs[Keys.ORDER_RECEIPTS_JSON] = encodeReceipts(listOf(receipt) + existingReceipts)
        }
        return receipt
    }

    suspend fun redeemVoucherCode(
        rawCode: String,
        allStoryIds: List<String>,
    ): VoucherRedeemResult {
        val normalized = rawCode.trim().uppercase()
        val presetCodes = setOf(
            "MOE-SL-2026",
            "MOE-TERM-FREE",
            "SALONE-SCHOOL",
            "DIASPORA-GIFT",
        )
        val patternValid = Regex("^(MOE|SL|SALONE)-[A-Z0-9]{2,8}-[A-Z0-9]{2,8}$").matches(normalized)
        if (normalized !in presetCodes && !patternValid) {
            return VoucherRedeemResult.InvalidCode
        }

        val receipt = BookOrderReceipt(
            orderId = "VCH-${(10000..99999).random()}",
            storyIds = allStoryIds.distinct(),
            totalCents = 0,
            discountCents = MoeStoryCatalog.TERM_PASS_PRICE_UNITS,
            paymentMethod = "School / Diaspora Voucher",
            promoCode = normalized,
            purchasedAt = System.currentTimeMillis(),
        )
        context.moeDataStore.edit { prefs ->
            prefs[Keys.HAS_ACTIVE_TERM_PASS] = true
            prefs[Keys.TERM_PASS_CODE] = normalized
            val existingOwned = (prefs[Keys.PURCHASED_STORY_IDS] ?: emptySet()) + MoeUserSession.DEFAULT_FREE_STARTER_IDS
            prefs[Keys.PURCHASED_STORY_IDS] = existingOwned + allStoryIds
            prefs[Keys.CART_STORY_IDS] = emptySet()
            val existingDownloaded = prefs[Keys.DOWNLOADED_STORY_IDS] ?: emptySet()
            prefs[Keys.DOWNLOADED_STORY_IDS] = existingDownloaded + allStoryIds
            val existingReceipts = decodeReceipts(prefs[Keys.ORDER_RECEIPTS_JSON])
            prefs[Keys.ORDER_RECEIPTS_JSON] = encodeReceipts(listOf(receipt) + existingReceipts)
        }
        return VoucherRedeemResult.Success(receipt = receipt, voucherCode = normalized)
    }

    private suspend fun copyAvatarToInternalStorage(childId: String, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, "child_avatars").apply { mkdirs() }
                val dest = File(dir, "$childId.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null
                dest.absolutePath
            }.getOrNull()
        }

    private fun decodeChildren(raw: String?): List<ChildProfile> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        ChildProfile(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            age = obj.getInt("age"),
                            classLevel = obj.getInt("classLevel"),
                            avatarFilePath = obj.optString("avatarFilePath").takeIf { it.isNotBlank() },
                            createdAt = obj.optLong("createdAt", 0L),
                            dailyMinutesGoal = obj.optInt("dailyMinutesGoal", 25),
                            bedtimeLockEnabled = obj.optBoolean("bedtimeLockEnabled", true),
                            offlineAutoDownloadEnabled = obj.optBoolean("offlineAutoDownloadEnabled", true),
                            autoReadAloudEnabled = obj.optBoolean("autoReadAloudEnabled", false),
                            safeAiFilterEnabled = obj.optBoolean("safeAiFilterEnabled", true),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeChildren(children: List<ChildProfile>): String {
        val array = JSONArray()
        children.forEach { child ->
            array.put(
                JSONObject().apply {
                    put("id", child.id)
                    put("name", child.name)
                    put("age", child.age)
                    put("classLevel", child.classLevel)
                    put("avatarFilePath", child.avatarFilePath ?: "")
                    put("createdAt", child.createdAt)
                    put("dailyMinutesGoal", child.dailyMinutesGoal)
                    put("bedtimeLockEnabled", child.bedtimeLockEnabled)
                    put("offlineAutoDownloadEnabled", child.offlineAutoDownloadEnabled)
                    put("autoReadAloudEnabled", child.autoReadAloudEnabled)
                    put("safeAiFilterEnabled", child.safeAiFilterEnabled)
                },
            )
        }
        return array.toString()
    }

    private fun decodeStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    add(array.getString(i))
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeStringList(items: List<String>): String {
        val array = JSONArray()
        items.forEach { array.put(it) }
        return array.toString()
    }

    private fun decodeIntMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key ->
                    put(key, obj.getInt(key))
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeIntMap(map: Map<String, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun decodeReviews(raw: String?): Map<String, BookReview> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val array = JSONArray(raw)
            buildMap {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val tagsArray = obj.optJSONArray("tags")
                    val tags = buildList {
                        if (tagsArray != null) {
                            for (t in 0 until tagsArray.length()) {
                                add(tagsArray.getString(t))
                            }
                        }
                    }
                    val storyId = obj.getString("storyId")
                    put(
                        storyId,
                        BookReview(
                            id = obj.getString("id"),
                            storyId = storyId,
                            reviewerName = obj.getString("reviewerName"),
                            stars = obj.getInt("stars"),
                            comment = obj.optString("comment", ""),
                            tags = tags,
                            isUserReview = obj.optBoolean("isUserReview", true),
                            createdAt = obj.optLong("createdAt", 0L),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeReviews(reviews: Map<String, BookReview>): String {
        val array = JSONArray()
        reviews.values.forEach { review ->
            array.put(
                JSONObject().apply {
                    put("id", review.id)
                    put("storyId", review.storyId)
                    put("reviewerName", review.reviewerName)
                    put("stars", review.stars)
                    put("comment", review.comment)
                    put("tags", JSONArray(review.tags))
                    put("isUserReview", review.isUserReview)
                    put("createdAt", review.createdAt)
                },
            )
        }
        return array.toString()
    }

    private fun decodeReceipts(raw: String?): List<BookOrderReceipt> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val idsArray = obj.optJSONArray("storyIds")
                    val storyIds = buildList {
                        if (idsArray != null) {
                            for (s in 0 until idsArray.length()) {
                                add(idsArray.getString(s))
                            }
                        }
                    }
                    add(
                        BookOrderReceipt(
                            orderId = obj.getString("orderId"),
                            storyIds = storyIds,
                            totalCents = obj.getInt("totalCents"),
                            discountCents = obj.optInt("discountCents", 0),
                            paymentMethod = obj.getString("paymentMethod"),
                            promoCode = obj.optString("promoCode").takeIf { it.isNotBlank() },
                            purchasedAt = obj.optLong("purchasedAt", 0L),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeReceipts(receipts: List<BookOrderReceipt>): String {
        val array = JSONArray()
        receipts.forEach { receipt ->
            array.put(
                JSONObject().apply {
                    put("orderId", receipt.orderId)
                    put("storyIds", JSONArray(receipt.storyIds))
                    put("totalCents", receipt.totalCents)
                    put("discountCents", receipt.discountCents)
                    put("paymentMethod", receipt.paymentMethod)
                    put("promoCode", receipt.promoCode ?: "")
                    put("purchasedAt", receipt.purchasedAt)
                },
            )
        }
        return array.toString()
    }

    private fun decodeChildProgressMap(raw: String?): Map<String, ChildProgress> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            buildMap {
                root.keys().forEach { childId ->
                    val obj = root.getJSONObject(childId)
                    put(
                        childId,
                        ChildProgress(
                            currentReadingStoryId = obj.optString("currentReadingStoryId").takeIf { it.isNotBlank() },
                            storyPageProgress = decodeIntMap(obj.optString("storyPageProgressJson")),
                            gameStars = obj.optInt("gameStars", 0),
                            mediaLevel = obj.optInt("mediaLevel", 1),
                            recentlyViewedStoryIds = decodeStringList(obj.optString("recentStoriesJson")),
                            bookmarkedStoryIds = decodeStringList(obj.optString("bookmarksJson")).toSet(),
                            practiceSpellingWords = decodeStringList(obj.optString("practiceWordsJson")).toSet(),
                            knownReadingWords = decodeStringList(obj.optString("knownWordsJson")).toSet(),
                            mathCorrectCount = obj.optInt("mathCorrectCount", 0),
                            mathAttemptCount = obj.optInt("mathAttemptCount", 0),
                            detectiveCorrectCount = obj.optInt("detectiveCorrectCount", 0),
                            detectiveAttemptCount = obj.optInt("detectiveAttemptCount", 0),
                            dailyMinutesUsed = obj.optInt("dailyMinutesUsed", 0),
                            dailyBonusMinutes = obj.optInt("dailyBonusMinutes", 0),
                            lastActiveDayKey = obj.optString("lastActiveDayKey", ""),
                            streakDays = obj.optInt("streakDays", 0),
                            bestStreakDays = obj.optInt("bestStreakDays", obj.optInt("streakDays", 0)),
                            activeDaysHistory = decodeStringList(obj.optString("activeDaysJson")).toSet(),
                            dailyMinutesByDay = decodeIntMap(obj.optString("dailyMinutesByDayJson")),
                            dailyActivityByDay = decodeIntMap(obj.optString("dailyActivityByDayJson")),
                            completedStoryIds = decodeStringList(obj.optString("completedStoriesJson")).toSet(),
                            completedWordPackIds = decodeStringList(obj.optString("completedWordPacksJson")).ifEmpty {
                                decodeStringList(obj.optString("completedPacksJson"))
                            }.toSet(),
                            unlockedStickerIds = decodeStringList(obj.optString("unlockedStickersJson")).toSet(),
                            soloCheckRecentResults = decodeStringList(obj.optString("soloCheckRecentJson"))
                                .mapNotNull { it.toBooleanStrictOrNull() }
                                .takeLast(12),
                            soloCheckCurrentStreak = obj.optInt("soloCheckCurrentStreak", 0),
                            soloCheckBestStreak = obj.optInt("soloCheckBestStreak", 0),
                            soloCheckCorrectCount = obj.optInt("soloCheckCorrectCount", 0),
                            soloCheckAttemptCount = obj.optInt("soloCheckAttemptCount", 0),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeChildProgressMap(map: Map<String, ChildProgress>): String {
        val root = JSONObject()
        map.forEach { (childId, p) ->
            root.put(
                childId,
                JSONObject().apply {
                    put("currentReadingStoryId", p.currentReadingStoryId ?: "")
                    put("storyPageProgressJson", encodeIntMap(p.storyPageProgress))
                    put("gameStars", p.gameStars)
                    put("mediaLevel", p.mediaLevel)
                    put("recentStoriesJson", encodeStringList(p.recentlyViewedStoryIds))
                    put("bookmarksJson", encodeStringList(p.bookmarkedStoryIds.toList()))
                    put("practiceWordsJson", encodeStringList(p.practiceSpellingWords.toList()))
                    put("knownWordsJson", encodeStringList(p.knownReadingWords.toList()))
                    put("mathCorrectCount", p.mathCorrectCount)
                    put("mathAttemptCount", p.mathAttemptCount)
                    put("detectiveCorrectCount", p.detectiveCorrectCount)
                    put("detectiveAttemptCount", p.detectiveAttemptCount)
                    put("dailyMinutesUsed", p.dailyMinutesUsed)
                    put("dailyBonusMinutes", p.dailyBonusMinutes)
                    put("lastActiveDayKey", p.lastActiveDayKey)
                    put("streakDays", p.streakDays)
                    put("bestStreakDays", p.bestStreakDays)
                    put("activeDaysJson", encodeStringList(p.activeDaysHistory.toList()))
                    put("dailyMinutesByDayJson", encodeIntMap(p.dailyMinutesByDay))
                    put("dailyActivityByDayJson", encodeIntMap(p.dailyActivityByDay))
                    put("completedStoriesJson", encodeStringList(p.completedStoryIds.toList()))
                    put("completedPacksJson", encodeStringList(p.completedWordPackIds.toList()))
                    put("unlockedStickersJson", encodeStringList(p.unlockedStickerIds.toList()))
                    put("soloCheckRecentJson", encodeStringList(p.soloCheckRecentResults.map { it.toString() }))
                    put("soloCheckCurrentStreak", p.soloCheckCurrentStreak)
                    put("soloCheckBestStreak", p.soloCheckBestStreak)
                    put("soloCheckCorrectCount", p.soloCheckCorrectCount)
                    put("soloCheckAttemptCount", p.soloCheckAttemptCount)
                },
            )
        }
        return root.toString()
    }

    suspend fun upsertCustomStory(story: CustomStory) {
        context.moeDataStore.edit { prefs ->
            val current = decodeCustomStories(prefs[Keys.CUSTOM_STORIES_JSON])
            val updated = listOf(story) + current.filterNot { it.id == story.id }
            prefs[Keys.CUSTOM_STORIES_JSON] = encodeCustomStories(updated)
            prefs[Keys.PENDING_CLOUD_SYNC] = true
        }
    }

    suspend fun deleteCustomStory(storyId: String) {
        context.moeDataStore.edit { prefs ->
            val current = decodeCustomStories(prefs[Keys.CUSTOM_STORIES_JSON])
            prefs[Keys.CUSTOM_STORIES_JSON] = encodeCustomStories(current.filterNot { it.id == storyId })
            prefs[Keys.PENDING_CLOUD_SYNC] = true
        }
    }

    suspend fun upsertCustomWordList(wordList: CustomWordList) {
        val cleanWords = wordList.words
            .map { it.trim().filter { ch -> ch.isLetter() }.lowercase() }
            .filter { it.length >= 2 }
            .distinct()
        if (wordList.title.isBlank() || cleanWords.isEmpty()) return
        val normalized = wordList.copy(title = wordList.title.trim(), words = cleanWords)
        context.moeDataStore.edit { prefs ->
            val current = decodeCustomWordLists(prefs[Keys.CUSTOM_WORD_LISTS_JSON])
            val updated = listOf(normalized) + current.filterNot { it.id == normalized.id }
            prefs[Keys.CUSTOM_WORD_LISTS_JSON] = encodeCustomWordLists(updated)
            prefs[Keys.PENDING_CLOUD_SYNC] = true
        }
    }

    suspend fun deleteCustomWordList(listId: String) {
        context.moeDataStore.edit { prefs ->
            val current = decodeCustomWordLists(prefs[Keys.CUSTOM_WORD_LISTS_JSON])
            prefs[Keys.CUSTOM_WORD_LISTS_JSON] = encodeCustomWordLists(current.filterNot { it.id == listId })
            prefs[Keys.PENDING_CLOUD_SYNC] = true
        }
    }

    suspend fun mergeCloudBackup(snapshot: CloudBackupSnapshot) {
        val decodedAvatarPaths = withContext(Dispatchers.IO) {
            snapshot.avatarBase64ByChildId.mapNotNull { (childId, b64) ->
                val savedPath = AvatarSyncHelper.saveAvatarBase64ToFile(context, childId, b64)
                if (savedPath != null) childId to savedPath else null
            }.toMap()
        }
        context.moeDataStore.edit { prefs ->
            val localChildren = decodeChildren(prefs[Keys.CHILDREN_JSON]).associateBy { it.id }.toMutableMap()
            snapshot.children.forEach { remote ->
                val existing = localChildren[remote.id]
                val resolvedAvatar = decodedAvatarPaths[remote.id] ?: existing?.avatarFilePath
                localChildren[remote.id] = remote.copy(avatarFilePath = resolvedAvatar)
            }
            if (localChildren.isNotEmpty()) {
                prefs[Keys.CHILDREN_JSON] = encodeChildren(localChildren.values.sortedByDescending { it.createdAt })
                prefs[Keys.ONBOARDING_DONE] = true
            }

            val localProg = decodeChildProgressMap(prefs[Keys.CHILD_PROGRESS_JSON]).toMutableMap()
            snapshot.progressByChildId.forEach { (childId, remote) ->
                val cur = localProg[childId]
                if (cur == null) {
                    localProg[childId] = remote
                } else {
                    localProg[childId] = cur.copy(
                        gameStars = maxOf(cur.gameStars, remote.gameStars),
                        mediaLevel = maxOf(cur.mediaLevel, remote.mediaLevel),
                        streakDays = maxOf(cur.streakDays, remote.streakDays),
                        bestStreakDays = maxOf(cur.bestStreakDays, remote.bestStreakDays),
                        mathCorrectCount = maxOf(cur.mathCorrectCount, remote.mathCorrectCount),
                        mathAttemptCount = maxOf(cur.mathAttemptCount, remote.mathAttemptCount),
                        detectiveCorrectCount = maxOf(cur.detectiveCorrectCount, remote.detectiveCorrectCount),
                        detectiveAttemptCount = maxOf(cur.detectiveAttemptCount, remote.detectiveAttemptCount),
                        soloCheckCorrectCount = maxOf(cur.soloCheckCorrectCount, remote.soloCheckCorrectCount),
                        soloCheckAttemptCount = maxOf(cur.soloCheckAttemptCount, remote.soloCheckAttemptCount),
                        soloCheckBestStreak = maxOf(cur.soloCheckBestStreak, remote.soloCheckBestStreak),
                        soloCheckCurrentStreak = if (remote.soloCheckAttemptCount > cur.soloCheckAttemptCount) {
                            remote.soloCheckCurrentStreak
                        } else {
                            cur.soloCheckCurrentStreak
                        },
                        soloCheckRecentResults = if (remote.soloCheckAttemptCount > cur.soloCheckAttemptCount) {
                            remote.soloCheckRecentResults
                        } else {
                            cur.soloCheckRecentResults
                        },
                        bookmarkedStoryIds = cur.bookmarkedStoryIds + remote.bookmarkedStoryIds,
                        knownReadingWords = cur.knownReadingWords + remote.knownReadingWords,
                        practiceSpellingWords = cur.practiceSpellingWords + remote.practiceSpellingWords,
                        completedStoryIds = cur.completedStoryIds + remote.completedStoryIds,
                        completedWordPackIds = cur.completedWordPackIds + remote.completedWordPackIds,
                        unlockedStickerIds = cur.unlockedStickerIds + remote.unlockedStickerIds,
                        activeDaysHistory = (cur.activeDaysHistory + remote.activeDaysHistory).sorted().takeLast(30).toSet(),
                        storyPageProgress = cur.storyPageProgress.toMutableMap().apply {
                            remote.storyPageProgress.forEach { (k, v) -> put(k, maxOf(get(k) ?: 0, v)) }
                        },
                        dailyMinutesByDay = cur.dailyMinutesByDay.toMutableMap().apply {
                            remote.dailyMinutesByDay.forEach { (k, v) -> put(k, maxOf(get(k) ?: 0, v)) }
                        },
                        dailyActivityByDay = cur.dailyActivityByDay.toMutableMap().apply {
                            remote.dailyActivityByDay.forEach { (k, v) -> put(k, maxOf(get(k) ?: 0, v)) }
                        },
                    )
                }
            }
            if (localProg.isNotEmpty()) {
                prefs[Keys.CHILD_PROGRESS_JSON] = encodeChildProgressMap(localProg)
            }

            val localStories = decodeCustomStories(prefs[Keys.CUSTOM_STORIES_JSON]).associateBy { it.id }.toMutableMap()
            snapshot.customStories.forEach { remote ->
                val existingCover = localStories[remote.id]?.coverFilePath
                localStories[remote.id] = remote.copy(coverFilePath = remote.coverFilePath ?: existingCover)
            }
            prefs[Keys.CUSTOM_STORIES_JSON] = encodeCustomStories(localStories.values.sortedByDescending { it.createdAt })

            val localLists = decodeCustomWordLists(prefs[Keys.CUSTOM_WORD_LISTS_JSON]).associateBy { it.id }.toMutableMap()
            snapshot.customWordLists.forEach { remote -> localLists[remote.id] = remote }
            prefs[Keys.CUSTOM_WORD_LISTS_JSON] = encodeCustomWordLists(localLists.values.sortedByDescending { it.createdAt })
            prefs[Keys.PENDING_CLOUD_SYNC] = false
        }
    }

    private fun decodeCustomStories(raw: String?): List<CustomStory> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val pagesArr = obj.optJSONArray("pages") ?: JSONArray()
                    val pages = buildList {
                        for (p in 0 until pagesArr.length()) {
                            val po = pagesArr.getJSONObject(p)
                            val text = po.optString("text", "").trim()
                            if (text.isNotEmpty()) {
                                add(
                                    CustomStoryPage(
                                        text = text,
                                        krioText = po.optString("krioText", "").trim().ifBlank { null },
                                        highlightWord = po.optString("highlightWord", ""),
                                        highlightDefinition = po.optString("highlightDefinition", ""),
                                    ),
                                )
                            }
                        }
                    }
                    if (pages.isNotEmpty()) {
                        val cat = runCatching {
                            SkillCategory.valueOf(obj.optString("category", "VALUES"))
                        }.getOrDefault(SkillCategory.VALUES)
                        add(
                            CustomStory(
                                id = obj.getString("id"),
                                title = obj.getString("title"),
                                author = obj.optString("author", "Parent Story"),
                                category = if (cat == SkillCategory.ALL) SkillCategory.VALUES else cat,
                                summary = obj.optString("summary", ""),
                                takeaway = obj.optString("takeaway", "Reading together builds strong minds!"),
                                pages = pages,
                                coverFilePath = obj.optString("coverFilePath", "").trim().ifBlank { null },
                                createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            ),
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeCustomStories(stories: List<CustomStory>): String {
        val arr = JSONArray()
        stories.forEach { s ->
            val pagesArr = JSONArray()
            s.pages.forEach { p ->
                pagesArr.put(
                    JSONObject().apply {
                        put("text", p.text)
                        put("krioText", p.krioText ?: "")
                        put("highlightWord", p.highlightWord)
                        put("highlightDefinition", p.highlightDefinition)
                    },
                )
            }
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("title", s.title)
                    put("author", s.author)
                    put("category", s.category.name)
                    put("summary", s.summary)
                    put("takeaway", s.takeaway)
                    put("pages", pagesArr)
                    put("coverFilePath", s.coverFilePath ?: "")
                    put("createdAt", s.createdAt)
                },
            )
        }
        return arr.toString()
    }

    private fun decodeCustomWordLists(raw: String?): List<CustomWordList> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val wordsArr = obj.optJSONArray("words") ?: JSONArray()
                    val words = buildList {
                        for (w in 0 until wordsArr.length()) {
                            val word = wordsArr.optString(w, "").trim()
                            if (word.isNotEmpty()) add(word)
                        }
                    }
                    if (words.isNotEmpty()) {
                        add(
                            CustomWordList(
                                id = obj.getString("id"),
                                title = obj.getString("title"),
                                words = words,
                                createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            ),
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeCustomWordLists(lists: List<CustomWordList>): String {
        val arr = JSONArray()
        lists.forEach { list ->
            arr.put(
                JSONObject().apply {
                    put("id", list.id)
                    put("title", list.title)
                    put("words", JSONArray(list.words))
                    put("createdAt", list.createdAt)
                },
            )
        }
        return arr.toString()
    }

    suspend fun resetAllPreferences() {
        withContext(Dispatchers.IO) {
            context.moeDataStore.edit { it.clear() }
        }
    }
}
