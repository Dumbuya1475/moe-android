package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

data class BuddyMessage(
    val id: String,
    val fromBuddy: Boolean,
    val text: String,
    val isSampleNotice: Boolean = false,
)

interface MiTichaBuddyRepository {
    suspend fun replyTo(question: String): String

    fun streamReplyTo(
        question: String,
        childAge: Int = 7,
        childName: String? = null,
    ): Flow<String> = flow {
        emit(replyTo(question))
    }

    suspend fun askWithAudio(
        wavBytes: ByteArray,
        childAge: Int = 7,
        childName: String? = null,
    ): Result<String> = Result.failure(UnsupportedOperationException("Voice input needs live AI."))
}

private const val BUDDY_TAG = "MiTichaGemini"
private const val BUDDY_PRIMARY_MODEL = "gemini-4-hydrogen"
private const val BUDDY_FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val BUDDY_PRIMARY_TIMEOUT_MS = 25_000L
private const val BUDDY_FALLBACK_TIMEOUT_MS = 40_000L

private val BUDDY_TRANSIENT_HTTP = Regex("\\b(?:429|503|504)\\b")
private val BUDDY_NON_TRANSIENT_HTTP = Regex("\\b(?:400|401|403)\\b")
private val BUDDY_TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded",
)

class GeminiMiTichaBuddyRepository : MiTichaBuddyRepository {

    private fun buildModel(modelName: String, level: ThinkingLevel, childAge: Int, childName: String?): GenerativeModel {
        val greetingContext = if (!childName.isNullOrBlank()) {
            "The child's first name is $childName and they are about $childAge years old."
        } else {
            "The child is about $childAge years old."
        }
        return Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    """
                    You are MiTicha, a warm, joyful, safe early-literacy tutor for children in Sierra Leone.
                    $greetingContext
                    Rules:
                    - Keep answers short, simple, kind, and easy to read aloud (2 to 4 short sentences max).
                    - Celebrate Sierra Leonean culture, Krio phrases (explain them gently in English), stories, phonics, math, and online safety.
                    - Strictly child-safe: never discuss violence, adult topics, scary content, or ask for personal info (address, phone, school name, photos).
                    - If asked something unsafe or off-topic for kids, kindly steer back to stories, words, science, math, or staying safe online.
                    - Do NOT use markdown tables or heavy symbols like ** or ## because replies may be read aloud to kids.
                    """.trimIndent(),
                )
            },
            generationConfig = generationConfig {
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )
    }

    override suspend fun replyTo(question: String): String {
        val sb = StringBuilder()
        streamReplyTo(question).collect { chunk -> sb.append(chunk) }
        return sb.toString()
    }

    override fun streamReplyTo(
        question: String,
        childAge: Int,
        childName: String?,
    ): Flow<String> = flow {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) return@flow

        val primary = buildModel(BUDDY_PRIMARY_MODEL, ThinkingLevel.LOW, childAge, childName)
        val fallback = buildModel(BUDDY_FALLBACK_MODEL, ThinkingLevel.MINIMAL, childAge, childName)

        var emittedAny = false
        try {
            withTimeout(BUDDY_PRIMARY_TIMEOUT_MS) {
                primary.generateContentStream(trimmed).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        emittedAny = true
                        emit(piece)
                    }
                }
            }
            return@flow
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (emittedAny) throw e
            Log.w(BUDDY_TAG, "Primary MiTicha model timed out; trying fallback", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (emittedAny || !isTransient(e)) throw e
            Log.w(BUDDY_TAG, "Primary MiTicha model transient error; trying fallback", e)
        }

        withTimeout(BUDDY_FALLBACK_TIMEOUT_MS) {
            fallback.generateContentStream(trimmed).collect { chunk ->
                val piece = chunk.text.orEmpty()
                if (piece.isNotEmpty()) {
                    emit(piece)
                }
            }
        }
    }

    override suspend fun askWithAudio(
        wavBytes: ByteArray,
        childAge: Int,
        childName: String?,
    ): Result<String> {
        if (wavBytes.isEmpty()) {
            return Result.failure(IllegalArgumentException("No voice recording captured."))
        }
        val promptContent = content {
            inlineData(wavBytes, "audio/wav")
            text(
                "Listen carefully to the child's spoken question in English or Sierra Leone Krio. " +
                    "Reply warmly in 2 to 3 short child-safe sentences starting directly with your helpful answer. " +
                    "If the audio is unclear or silent, kindly ask them to tap the mic and say their question again.",
            )
        }
        return try {
            val primary = buildModel(BUDDY_PRIMARY_MODEL, ThinkingLevel.LOW, childAge, childName)
            val reply = withTimeout(BUDDY_PRIMARY_TIMEOUT_MS) {
                primary.generateContent(promptContent).text.orEmpty().trim()
            }
            if (reply.isNotBlank()) Result.success(reply)
            else Result.failure(IllegalStateException("I didn't catch that. Try again!"))
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            tryAudioFallback(promptContent, childAge, childName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) return Result.failure(e)
            tryAudioFallback(promptContent, childAge, childName)
        }
    }

    private suspend fun tryAudioFallback(
        promptContent: com.google.firebase.ai.type.Content,
        childAge: Int,
        childName: String?,
    ): Result<String> {
        return try {
            val fallback = buildModel(BUDDY_FALLBACK_MODEL, ThinkingLevel.MINIMAL, childAge, childName)
            val reply = withTimeout(BUDDY_FALLBACK_TIMEOUT_MS) {
                fallback.generateContent(promptContent).text.orEmpty().trim()
            }
            if (reply.isNotBlank()) Result.success(reply)
            else Result.failure(IllegalStateException("I didn't catch that. Try again!"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(BUDDY_TAG, "MiTicha voice fallback failed", e)
            Result.failure(e)
        }
    }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || BUDDY_NON_TRANSIENT_HTTP.containsMatchIn(msg)) return false
            return BUDDY_TRANSIENT_HTTP.containsMatchIn(msg) ||
                BUDDY_TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }
}

class SampleMiTichaBuddyRepository : MiTichaBuddyRepository {
    override suspend fun replyTo(question: String): String {
        val normalized = question.lowercase()
        return when {
            "krio" in normalized || "riverbank" in normalized || "fen" in normalized ->
                "In Krio, 'Luk watin ar fen!' means 'Look what I found!' And 'riverbank' means the grassy edge right next to the river."
            "anansi" in normalized || "pot" in normalized || "story" in normalized ->
                "In 'Anansi & the magic pot', Anansi discovers that kind words and sharing make every treat twice as joyful!"
            "safe" in normalized || "online" in normalized || "media" in normalized ->
                "Media Detective tip! Always ask a trusted parent or teacher before sharing your name, school, or photo online."
            "math" in normalized || "muffin" in normalized || "divide" in normalized ->
                "If 4 friends share 8 muffins equally, each friend gets 2 muffins because 4 groups of 2 make 8!"
            else ->
                "Hi explorer! Try asking me about Krio words like 'riverbank', 'Anansi & the magic pot', staying safe online, or sharing 8 muffins."
        }
    }
}
