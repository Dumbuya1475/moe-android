package com.example.data

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import org.json.JSONObject

private const val SYNC_TAG = "MoeFirestoreSync"

@Keep
@IgnoreExtraProperties
data class FirestoreChildBackup(
    @DocumentId val id: String = "",
    val name: String = "",
    val age: Int = 6,
    val classLevel: Int = 1,
    val dailyMinutesGoal: Int = 25,
    val bedtimeLockEnabled: Boolean = true,
    val offlineAutoDownloadEnabled: Boolean = true,
    val autoReadAloudEnabled: Boolean = false,
    val safeAiFilterEnabled: Boolean = true,
    val currentReadingStoryId: String = "",
    val storyPageProgress: Map<String, Long> = emptyMap(),
    val gameStars: Int = 0,
    val mediaLevel: Int = 1,
    val recentlyViewedStoryIds: List<String> = emptyList(),
    val bookmarkedStoryIds: List<String> = emptyList(),
    val practiceSpellingWords: List<String> = emptyList(),
    val knownReadingWords: List<String> = emptyList(),
    val mathCorrectCount: Int = 0,
    val mathAttemptCount: Int = 0,
    val detectiveCorrectCount: Int = 0,
    val detectiveAttemptCount: Int = 0,
    val soloCheckRecentResults: List<Boolean> = emptyList(),
    val soloCheckCurrentStreak: Int = 0,
    val soloCheckBestStreak: Int = 0,
    val soloCheckCorrectCount: Int = 0,
    val soloCheckAttemptCount: Int = 0,
    val dailyMinutesUsed: Int = 0,
    val dailyBonusMinutes: Int = 0,
    val lastActiveDayKey: String = "",
    val streakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val activeDaysHistory: List<String> = emptyList(),
    val dailyMinutesByDay: Map<String, Long> = emptyMap(),
    val dailyActivityByDay: Map<String, Long> = emptyMap(),
    val completedStoryIds: List<String> = emptyList(),
    val completedWordPackIds: List<String> = emptyList(),
    val unlockedStickerIds: List<String> = emptyList(),
    val avatarBase64: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreCustomStory(
    @DocumentId val id: String = "",
    val title: String = "",
    val author: String = "Parent Story",
    val category: String = "VALUES",
    val summary: String = "",
    val takeaway: String = "",
    val pages: List<Map<String, String>> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreCustomWordList(
    @DocumentId val id: String = "",
    val title: String = "",
    val words: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

data class CloudBackupSnapshot(
    val children: List<ChildProfile>,
    val progressByChildId: Map<String, ChildProgress>,
    val customStories: List<CustomStory>,
    val customWordLists: List<CustomWordList>,
    val avatarBase64ByChildId: Map<String, String> = emptyMap(),
)

enum class FirestoreOperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
}

class FirestoreSyncRepository(private val context: Context) {

    private val auth by lazy { Firebase.auth }
    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }

    val currentUserUid: String?
        get() = auth.currentUser?.uid?.takeIf { it.isNotBlank() }

    val currentUserEmail: String?
        get() = auth.currentUser?.email

    val currentUserDisplayName: String?
        get() = auth.currentUser?.displayName

    fun currentUserIdOrNull(): String? = currentUserUid

    private fun handleFirestoreError(
        error: Throwable,
        operationType: FirestoreOperationType,
        path: String?,
    ) {
        val currentUser = auth.currentUser
        val payload = JSONObject().apply {
            put("error", error.message ?: error.toString())
            put("operationType", operationType.name)
            put("path", path ?: JSONObject.NULL)
            put("databaseId", context.getString(R.string.firestore_database_id))
            put(
                "authInfo",
                JSONObject().apply {
                    put("userId", currentUser?.uid ?: JSONObject.NULL)
                    put("email", currentUser?.email ?: JSONObject.NULL)
                    put("emailVerified", currentUser?.isEmailVerified ?: false)
                    put("isAnonymous", currentUser?.isAnonymous ?: false)
                },
            )
        }
        Log.e(SYNC_TAG, payload.toString(), error)
    }

    suspend fun uploadFamilyBackup(session: MoeUserSession): Result<Int> {
        val uid = currentUserUid
            ?: return Result.failure(IllegalStateException("Sign in with Google to back up your family library."))
        val basePath = "users/$uid"
        return try {
            var syncedCount = 0

            session.children.forEach { child ->
                val safeId = sanitizeDocId(child.id)
                val progress = session.progressForChild(child.id)
                val docRef = db.collection("users").document(uid)
                    .collection("children").document(safeId)
                val avatarB64 = AvatarSyncHelper.encodeAvatarFileToBase64(child.avatarFilePath)
                val payload = mapOf(
                    "name" to child.name.trim().take(120).ifBlank { "Explorer" },
                    "age" to child.age.coerceIn(3, 18),
                    "classLevel" to child.classLevel.coerceIn(1, 12),
                    "dailyMinutesGoal" to child.dailyMinutesGoal.coerceIn(5, 180),
                    "bedtimeLockEnabled" to child.bedtimeLockEnabled,
                    "offlineAutoDownloadEnabled" to child.offlineAutoDownloadEnabled,
                    "autoReadAloudEnabled" to child.autoReadAloudEnabled,
                    "safeAiFilterEnabled" to child.safeAiFilterEnabled,
                    "currentReadingStoryId" to progress.currentReadingStoryId.orEmpty().take(120),
                    "storyPageProgress" to progress.storyPageProgress,
                    "gameStars" to progress.gameStars.coerceAtLeast(0),
                    "mediaLevel" to progress.mediaLevel.coerceIn(1, 50),
                    "recentlyViewedStoryIds" to progress.recentlyViewedStoryIds.take(20),
                    "bookmarkedStoryIds" to progress.bookmarkedStoryIds.toList().take(100),
                    "practiceSpellingWords" to progress.practiceSpellingWords.toList().take(250),
                    "knownReadingWords" to progress.knownReadingWords.toList().take(500),
                    "mathCorrectCount" to progress.mathCorrectCount.coerceAtLeast(0),
                    "mathAttemptCount" to progress.mathAttemptCount.coerceAtLeast(0),
                    "detectiveCorrectCount" to progress.detectiveCorrectCount.coerceAtLeast(0),
                    "detectiveAttemptCount" to progress.detectiveAttemptCount.coerceAtLeast(0),
                    "soloCheckRecentResults" to progress.soloCheckRecentResults.takeLast(12),
                    "soloCheckCurrentStreak" to progress.soloCheckCurrentStreak.coerceAtLeast(0),
                    "soloCheckBestStreak" to progress.soloCheckBestStreak.coerceAtLeast(0),
                    "soloCheckCorrectCount" to progress.soloCheckCorrectCount.coerceAtLeast(0),
                    "soloCheckAttemptCount" to progress.soloCheckAttemptCount.coerceAtLeast(0),
                    "dailyMinutesUsed" to progress.dailyMinutesUsed.coerceAtLeast(0),
                    "dailyBonusMinutes" to progress.dailyBonusMinutes.coerceAtLeast(0),
                    "lastActiveDayKey" to progress.lastActiveDayKey.take(16),
                    "streakDays" to progress.streakDays.coerceAtLeast(0),
                    "bestStreakDays" to progress.bestStreakDays.coerceAtLeast(0),
                    "activeDaysHistory" to progress.activeDaysHistory.toList().take(60),
                    "dailyMinutesByDay" to progress.dailyMinutesByDay,
                    "dailyActivityByDay" to progress.dailyActivityByDay,
                    "completedStoryIds" to progress.completedStoryIds.toList().take(200),
                    "completedWordPackIds" to progress.completedWordPackIds.toList().take(100),
                    "unlockedStickerIds" to progress.unlockedStickerIds.toList().take(200),
                    "avatarBase64" to avatarB64,
                    "createdAt" to Timestamp(child.createdAt / 1000L, 0),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload, SetOptions.merge()).await()
                syncedCount++
            }

            session.customStories.forEach { story ->
                val safeId = sanitizeDocId(story.id)
                val docRef = db.collection("users").document(uid)
                    .collection("customStories").document(safeId)
                val pagesPayload = story.pages.filter { it.text.isNotBlank() }.take(10).map { p ->
                    buildMap {
                        put("text", p.text.trim())
                        if (!p.krioText.isNullOrBlank()) put("krioText", p.krioText.trim())
                        put("highlightWord", p.highlightWord.trim())
                        put("highlightDefinition", p.highlightDefinition.trim())
                    }
                }
                if (pagesPayload.isNotEmpty()) {
                    val payload = mapOf(
                        "title" to story.title.trim().take(140).ifBlank { "Family Story" },
                        "author" to story.author.trim().take(100).ifBlank { "Parent Story" },
                        "category" to story.category.name.takeIf { it != "ALL" }.orEmpty().ifBlank { "VALUES" },
                        "summary" to story.summary.trim().take(400),
                        "takeaway" to story.takeaway.trim().take(300),
                        "pages" to pagesPayload,
                        "createdAt" to Timestamp(story.createdAt / 1000L, 0),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    docRef.set(payload, SetOptions.merge()).await()
                    syncedCount++
                }
            }

            session.customWordLists.forEach { list ->
                val safeId = sanitizeDocId(list.id)
                val cleanWords = list.words.map { it.trim().lowercase() }.filter { it.length >= 2 }.distinct().take(60)
                if (cleanWords.isNotEmpty()) {
                    val docRef = db.collection("users").document(uid)
                        .collection("customWordLists").document(safeId)
                    val payload = mapOf(
                        "title" to list.title.trim().take(120).ifBlank { "Word List" },
                        "words" to cleanWords,
                        "createdAt" to Timestamp(list.createdAt / 1000L, 0),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    docRef.set(payload, SetOptions.merge()).await()
                    syncedCount++
                }
            }

            Result.success(syncedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.UPDATE, basePath)
            Result.failure(e)
        }
    }

    suspend fun downloadFamilyBackup(): Result<CloudBackupSnapshot> {
        val uid = currentUserUid
            ?: return Result.failure(IllegalStateException("Sign in with Google to restore your cloud backup."))
        val basePath = "users/$uid"
        return try {
            val childDocs = db.collection("users").document(uid).collection("children").get().await()
            val children = mutableListOf<ChildProfile>()
            val progressMap = mutableMapOf<String, ChildProgress>()
            val avatarB64Map = mutableMapOf<String, String>()
            childDocs.documents.forEach { doc ->
                val parsed = doc.toObject(FirestoreChildBackup::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (parsed != null && parsed.name.isNotBlank()) {
                    val docId = parsed.id.ifBlank { doc.id }
                    if (!parsed.avatarBase64.isNullOrBlank()) {
                        avatarB64Map[docId] = parsed.avatarBase64
                    }
                    children += ChildProfile(
                        id = docId,
                        name = parsed.name,
                        age = parsed.age,
                        classLevel = parsed.classLevel,
                        createdAt = parsed.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                        dailyMinutesGoal = parsed.dailyMinutesGoal,
                        bedtimeLockEnabled = parsed.bedtimeLockEnabled,
                        offlineAutoDownloadEnabled = parsed.offlineAutoDownloadEnabled,
                        autoReadAloudEnabled = parsed.autoReadAloudEnabled,
                        safeAiFilterEnabled = parsed.safeAiFilterEnabled,
                    )
                    progressMap[docId] = ChildProgress(
                        currentReadingStoryId = parsed.currentReadingStoryId.takeIf { it.isNotBlank() },
                        storyPageProgress = parsed.storyPageProgress.mapValues { it.value.toInt() },
                        gameStars = parsed.gameStars,
                        mediaLevel = parsed.mediaLevel,
                        recentlyViewedStoryIds = parsed.recentlyViewedStoryIds,
                        bookmarkedStoryIds = parsed.bookmarkedStoryIds.toSet(),
                        practiceSpellingWords = parsed.practiceSpellingWords.toSet(),
                        knownReadingWords = parsed.knownReadingWords.toSet(),
                        mathCorrectCount = parsed.mathCorrectCount,
                        mathAttemptCount = parsed.mathAttemptCount,
                        detectiveCorrectCount = parsed.detectiveCorrectCount,
                        detectiveAttemptCount = parsed.detectiveAttemptCount,
                        soloCheckRecentResults = parsed.soloCheckRecentResults.takeLast(12),
                        soloCheckCurrentStreak = parsed.soloCheckCurrentStreak,
                        soloCheckBestStreak = parsed.soloCheckBestStreak,
                        soloCheckCorrectCount = parsed.soloCheckCorrectCount,
                        soloCheckAttemptCount = parsed.soloCheckAttemptCount,
                        dailyMinutesUsed = parsed.dailyMinutesUsed,
                        dailyBonusMinutes = parsed.dailyBonusMinutes,
                        lastActiveDayKey = parsed.lastActiveDayKey,
                        streakDays = parsed.streakDays,
                        bestStreakDays = parsed.bestStreakDays,
                        activeDaysHistory = parsed.activeDaysHistory.toSet(),
                        dailyMinutesByDay = parsed.dailyMinutesByDay.mapValues { it.value.toInt() },
                        dailyActivityByDay = parsed.dailyActivityByDay.mapValues { it.value.toInt() },
                        completedStoryIds = parsed.completedStoryIds.toSet(),
                        completedWordPackIds = parsed.completedWordPackIds.toSet(),
                        unlockedStickerIds = parsed.unlockedStickerIds.toSet(),
                    )
                }
            }

            val storyDocs = db.collection("users").document(uid).collection("customStories").get().await()
            val customStories = storyDocs.documents.mapNotNull { doc ->
                val parsed = doc.toObject(FirestoreCustomStory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (parsed == null || parsed.title.isBlank() || parsed.pages.isEmpty()) return@mapNotNull null
                val category = runCatching { SkillCategory.valueOf(parsed.category) }.getOrDefault(SkillCategory.VALUES)
                CustomStory(
                    id = parsed.id.ifBlank { doc.id },
                    title = parsed.title,
                    author = parsed.author,
                    category = if (category == SkillCategory.ALL) SkillCategory.VALUES else category,
                    summary = parsed.summary,
                    takeaway = parsed.takeaway,
                    pages = parsed.pages.map { p ->
                        CustomStoryPage(
                            text = p["text"].orEmpty(),
                            krioText = p["krioText"]?.takeIf { it.isNotBlank() },
                            highlightWord = p["highlightWord"].orEmpty(),
                            highlightDefinition = p["highlightDefinition"].orEmpty(),
                        )
                    }.filter { it.text.isNotBlank() },
                    createdAt = parsed.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                )
            }

            val listDocs = db.collection("users").document(uid).collection("customWordLists").get().await()
            val customWordLists = listDocs.documents.mapNotNull { doc ->
                val parsed = doc.toObject(FirestoreCustomWordList::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (parsed == null || parsed.title.isBlank() || parsed.words.isEmpty()) return@mapNotNull null
                CustomWordList(
                    id = parsed.id.ifBlank { doc.id },
                    title = parsed.title,
                    words = parsed.words,
                    createdAt = parsed.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                )
            }

            Result.success(
                CloudBackupSnapshot(
                    children = children,
                    progressByChildId = progressMap,
                    customStories = customStories,
                    customWordLists = customWordLists,
                    avatarBase64ByChildId = avatarB64Map,
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.LIST, basePath)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomStoryRemote(storyId: String): Result<Unit> {
        val uid = currentUserUid ?: return Result.success(Unit)
        val safeId = sanitizeDocId(storyId)
        return try {
            db.collection("users").document(uid).collection("customStories").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.DELETE, "users/$uid/customStories/$safeId")
            Result.failure(e)
        }
    }

    suspend fun deleteCustomWordListRemote(listId: String): Result<Unit> {
        val uid = currentUserUid ?: return Result.success(Unit)
        val safeId = sanitizeDocId(listId)
        return try {
            db.collection("users").document(uid).collection("customWordLists").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.DELETE, "users/$uid/customWordLists/$safeId")
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^A-Za-z0-9_\\-]"), "_")
        return cleaned.take(120).ifBlank { "item" }
    }
}
