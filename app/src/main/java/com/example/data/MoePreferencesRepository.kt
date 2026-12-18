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
    val voicePromptsEnabled: Boolean = true,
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
) {
    fun isStoryOwned(story: MoeStory): Boolean =
        story.isFree || hasActiveTermPass || story.id in purchasedStoryIds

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
        val VOICE_PROMPTS_ENABLED = booleanPreferencesKey("voice_prompts_enabled")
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
                voicePromptsEnabled = prefs[Keys.VOICE_PROMPTS_ENABLED] ?: true,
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

    suspend fun updateReadingProgress(storyId: String, pageOneBased: Int) {
        context.moeDataStore.edit { prefs ->
            prefs[Keys.CURRENT_STORY_ID] = storyId
            val currentMap = decodeIntMap(prefs[Keys.STORY_PAGE_PROGRESS_JSON]).toMutableMap()
            currentMap[storyId] = pageOneBased
            prefs[Keys.STORY_PAGE_PROGRESS_JSON] = encodeIntMap(currentMap)

            val recent = decodeStringList(prefs[Keys.RECENT_STORIES_JSON])
            val updatedRecent = (listOf(storyId) + recent.filterNot { it == storyId }).take(10)
            prefs[Keys.RECENT_STORIES_JSON] = encodeStringList(updatedRecent)
        }
    }

    suspend fun addGameStar(points: Int = 1) {
        context.moeDataStore.edit { prefs ->
            prefs[Keys.GAME_STARS] = (prefs[Keys.GAME_STARS] ?: 0) + points
        }
    }

    suspend fun savePracticeSpellingWord(word: String) {
        val clean = word.trim().filter { it.isLetter() }.lowercase()
        if (clean.length < 2) return
        context.moeDataStore.edit { prefs ->
            val current = prefs[Keys.PRACTICE_SPELLING_WORDS] ?: emptySet()
            prefs[Keys.PRACTICE_SPELLING_WORDS] = current + clean
        }
    }

    suspend fun removePracticeSpellingWord(word: String) {
        val clean = word.trim().filter { it.isLetter() }.lowercase()
        context.moeDataStore.edit { prefs ->
            val current = prefs[Keys.PRACTICE_SPELLING_WORDS] ?: emptySet()
            prefs[Keys.PRACTICE_SPELLING_WORDS] = current - clean
        }
    }

    suspend fun markReadingWordKnown(word: String) {
        val clean = word.trim().filter { it.isLetter() }.lowercase()
        if (clean.isEmpty()) return
        context.moeDataStore.edit { prefs ->
            val current = prefs[Keys.KNOWN_READING_WORDS] ?: emptySet()
            prefs[Keys.KNOWN_READING_WORDS] = current + clean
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
        }
    }

    suspend fun recordStoryViewed(storyId: String) {
        context.moeDataStore.edit { prefs ->
            val current = decodeStringList(prefs[Keys.RECENT_STORIES_JSON])
            val updated = (listOf(storyId) + current.filterNot { it == storyId }).take(10)
            prefs[Keys.RECENT_STORIES_JSON] = encodeStringList(updated)
        }
    }

    suspend fun toggleBookmark(storyId: String) {
        context.moeDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKS] ?: emptySet()
            prefs[Keys.BOOKMARKS] = if (storyId in current) current - storyId else current + storyId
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

    suspend fun resetAllPreferences() {
        withContext(Dispatchers.IO) {
            context.moeDataStore.edit { it.clear() }
        }
    }
}
