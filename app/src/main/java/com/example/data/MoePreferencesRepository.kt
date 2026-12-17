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
)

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
}
