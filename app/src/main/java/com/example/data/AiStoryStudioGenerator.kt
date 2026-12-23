package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class AiStoryDraft(
    val title: String,
    val summary: String,
    val takeaway: String,
    val category: SkillCategory,
    val pages: List<CustomStoryPage>,
)

private const val STUDIO_TAG = "AiStoryStudio"
private const val TEXT_PRIMARY_MODEL = "gemini-4-hydrogen"
private const val TEXT_FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val COVER_IMAGE_MODEL = "gemini-nano-banana-2.1"

private val TRANSIENT_HTTP = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded",
)

object AiStoryStudioGenerator {

    private val storySchema: Schema = Schema.obj(
        mapOf(
            "title" to Schema.string("Short joyful story title (max 6 words)"),
            "summary" to Schema.string("One sentence story summary for parents"),
            "takeaway" to Schema.string("One short child-friendly lesson"),
            "pages" to Schema.array(
                Schema.obj(
                    mapOf(
                        "text" to Schema.string("1 to 2 simple sentences in English for early readers"),
                        "krioText" to Schema.string("Warm natural Sierra Leone Krio translation of text"),
                        "highlightWord" to Schema.string("Single important vocabulary word from text"),
                        "highlightDefinition" to Schema.string("Simple kid-friendly meaning of highlightWord"),
                    ),
                ),
            ),
        ),
    )

    suspend fun generateStoryDraft(
        topic: String,
        childAge: Int = 7,
        category: SkillCategory = SkillCategory.VALUES,
    ): Result<AiStoryDraft> {
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter a story idea first."))
        }
        val prompt = """
            Write a joyful, warm, child-safe 3-page early-literacy story for a $childAge-year-old child in Sierra Leone.
            Topic: $cleanTopic
            Theme: ${category.name.replace('_', ' ')}
            Use gentle everyday settings (courtyard, market, river, school, garden, home).
            Keep each page to 1-2 short sentences that are easy to read aloud.
            Include an authentic, warm Sierra Leone Krio translation in krioText for every page.
            Pick one highlightWord from each page's English text with a simple meaning.
        """.trimIndent()

        return try {
            val rawJson = generateJsonWithFailover(prompt)
            val draft = parseDraftJson(rawJson, category)
                ?: return Result.failure(IllegalStateException("Could not parse the story draft. Please try again."))
            Result.success(draft)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(STUDIO_TAG, "Story draft generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun translatePageToKrio(englishText: String): Result<String> {
        val clean = englishText.trim()
        if (clean.isEmpty()) return Result.failure(IllegalArgumentException("Page text is empty."))
        val prompt = """
            Translate this short children's storybook sentence into warm, natural Sierra Leone Krio.
            Return ONLY the Krio sentence with no quotes or explanation.
            Sentence: $clean
        """.trimIndent()
        return try {
            val primary = Firebase.ai.generativeModel(
                modelName = TEXT_PRIMARY_MODEL,
                generationConfig = generationConfig {
                    maxOutputTokens = 256
                    thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
                },
            )
            val text = try {
                withTimeout(20_000L) { primary.generateContent(prompt).text.orEmpty().trim() }
            } catch (e: Exception) {
                if (e is CancellationException && e !is TimeoutCancellationException) throw e
                currentCoroutineContext().ensureActive()
                if (e !is TimeoutCancellationException && !isTransient(e)) throw e
                val fallback = Firebase.ai.generativeModel(
                    modelName = TEXT_FALLBACK_MODEL,
                    generationConfig = generationConfig {
                        maxOutputTokens = 256
                        thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
                    },
                )
                withTimeout(30_000L) { fallback.generateContent(prompt).text.orEmpty().trim() }
            }
            if (text.isBlank()) Result.failure(IllegalStateException("Translation returned empty."))
            else Result.success(text)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(STUDIO_TAG, "Krio translation failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateStoryCoverPng(
        context: Context,
        title: String,
        summary: String,
    ): Result<String> {
        val safeTitle = title.trim().ifBlank { "Children's storybook" }
        val prompt = """
            Warm, colorful children's picture book cover illustration for a joyful story set in Sierra Leone.
            Title idea: $safeTitle.
            Scene: ${summary.trim().ifBlank { safeTitle }}.
            Style: cozy gouache and soft watercolor storybook art, friendly smiling characters, bright sunlight, tropical greenery.
            No text, no words, no letters, no watermark.
        """.trimIndent()

        return try {
            val config = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
            val model = Firebase.ai.generativeModel(
                modelName = COVER_IMAGE_MODEL,
                generationConfig = config,
            )
            val bitmap: Bitmap? = withTimeout(60_000L) {
                val response = model.generateContent(prompt)
                val imagePart = response.candidates.firstOrNull()
                    ?.content?.parts?.filterIsInstance<ImagePart>()
                    ?.firstOrNull()
                imagePart?.image
            }
            if (bitmap == null) {
                return Result.failure(IllegalStateException("No cover image was returned by the model."))
            }
            val path = saveBitmapToCoversDir(context, bitmap)
                ?: return Result.failure(IllegalStateException("Could not save generated cover locally."))
            Result.success(path)
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Cover generation timed out after 60 seconds."))
        } catch (e: QuotaExceededException) {
            Result.failure(IllegalStateException("Image quota reached. Enable Firebase Blaze billing or pick a photo."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(STUDIO_TAG, "Story cover generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun copyPickedCoverToStorage(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, "story_covers").apply { mkdirs() }
                val dest = File(dir, "cover_${UUID.randomUUID().toString().take(8)}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                } ?: return@withContext null
                dest.absolutePath
            }.getOrNull()
        }

    private suspend fun saveBitmapToCoversDir(context: Context, bitmap: Bitmap): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, "story_covers").apply { mkdirs() }
                val dest = File(dir, "ai_cover_${UUID.randomUUID().toString().take(8)}.png")
                dest.outputStream().use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 90, out)
                }
                dest.absolutePath
            }.getOrNull()
        }

    private suspend fun generateJsonWithFailover(prompt: String): String {
        val primary = Firebase.ai.generativeModel(
            modelName = TEXT_PRIMARY_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = storySchema
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
        )
        return try {
            withTimeout(25_000L) { primary.generateContent(prompt).text.orEmpty() }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(STUDIO_TAG, "Primary story draft model timed out; trying fallback", e)
            callFallbackJson(prompt)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(STUDIO_TAG, "Primary story draft model transient error; trying fallback", e)
            callFallbackJson(prompt)
        }
    }

    private suspend fun callFallbackJson(prompt: String): String {
        val fallback = Firebase.ai.generativeModel(
            modelName = TEXT_FALLBACK_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = storySchema
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
        )
        return withTimeout(40_000L) { fallback.generateContent(prompt).text.orEmpty() }
    }

    internal fun parseDraftJson(raw: String, category: SkillCategory): AiStoryDraft? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        return runCatching {
            val obj = JSONObject(trimmed)
            val title = obj.optString("title", "").trim().ifBlank { "Family Story" }
            val summary = obj.optString("summary", "").trim()
            val takeaway = obj.optString("takeaway", "Reading together builds strong minds!").trim()
            val pagesArr = obj.optJSONArray("pages") ?: return null
            val pages = buildList {
                for (i in 0 until pagesArr.length()) {
                    val po = pagesArr.optJSONObject(i) ?: continue
                    val text = po.optString("text", "").trim()
                    if (text.isNotEmpty()) {
                        add(
                            CustomStoryPage(
                                text = text,
                                krioText = po.optString("krioText", "").trim().ifBlank { null },
                                highlightWord = po.optString("highlightWord", "").trim(),
                                highlightDefinition = po.optString("highlightDefinition", "").trim(),
                            ),
                        )
                    }
                }
            }
            if (pages.isEmpty()) null
            else AiStoryDraft(
                title = title,
                summary = summary,
                takeaway = takeaway,
                category = category,
                pages = pages.take(3),
            )
        }.getOrNull()
    }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }
}
