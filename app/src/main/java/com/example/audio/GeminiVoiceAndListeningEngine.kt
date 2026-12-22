package com.example.audio

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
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
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest

private const val TAG = "GeminiVoiceListen"
private const val TTS_MODEL_NAME = "gemini-3.1-flash-tts-preview"
private const val LISTEN_PRIMARY_MODEL = "gemini-4-hydrogen"
private const val LISTEN_FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val TTS_VOICE_NAME = "Kore"
private const val TTS_TIMEOUT_MS = 22_000L
private const val LISTEN_PRIMARY_TIMEOUT_MS = 25_000L
private const val LISTEN_FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class SynthesizedAudioClip(
    val pcmBytes: ByteArray,
    val sampleRateHz: Int,
    val isFromCache: Boolean,
)

data class PronunciationEvaluation(
    val pronounced: Boolean,
    val heardText: String,
    val feedback: String,
)

data class SentenceEvaluation(
    val matchedIndices: Set<Int>,
    val missedWords: List<String>,
    val heardText: String,
    val feedback: String,
)

class GeminiVoiceAndListeningEngine(context: Context?) {

    private val cacheDir: File? = context?.applicationContext?.cacheDir?.let {
        File(it, "gemini_tts_cache").apply { mkdirs() }
    }

    @OptIn(PublicPreviewAPI::class)
    private val ttsModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = TTS_MODEL_NAME,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(voice = Voice(TTS_VOICE_NAME))
            },
        )
    }

    private val pronunciationSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "pronounced" to Schema.boolean(
                    description = "True only if the speaker actually attempted and reasonably pronounced the target word.",
                ),
                "heardText" to Schema.string(
                    description = "Short transcription of what the speaker said, or empty string if silent.",
                ),
                "feedback" to Schema.string(
                    description = "Warm, short 1-sentence encouragement tailored for a young reader.",
                ),
            ),
        )
    }

    private val sentenceSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "matchedIndices" to Schema.array(
                    items = Schema.integer(description = "0-based word index that the child pronounced clearly or recognizably."),
                    description = "All 0-based indices of target words the child read aloud in the audio.",
                ),
                "missedWords" to Schema.array(
                    items = Schema.string(description = "Target word that was skipped or unclear."),
                    description = "Up to 8 tricky or skipped words.",
                ),
                "heardText" to Schema.string(
                    description = "Short transcription of what the child read aloud.",
                ),
                "feedback" to Schema.string(
                    description = "Warm, encouraging 1-sentence feedback for a young reader.",
                ),
            ),
        )
    }

    private fun buildListeningModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema = pronunciationSchema,
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private val primaryListenModel: GenerativeModel by lazy {
        buildListeningModel(LISTEN_PRIMARY_MODEL, ThinkingLevel.LOW, pronunciationSchema)
    }

    private val fallbackListenModel: GenerativeModel by lazy {
        buildListeningModel(LISTEN_FALLBACK_MODEL, ThinkingLevel.MINIMAL, pronunciationSchema)
    }

    private val primarySentenceModel: GenerativeModel by lazy {
        buildListeningModel(LISTEN_PRIMARY_MODEL, ThinkingLevel.LOW, sentenceSchema)
    }

    private val fallbackSentenceModel: GenerativeModel by lazy {
        buildListeningModel(LISTEN_FALLBACK_MODEL, ThinkingLevel.MINIMAL, sentenceSchema)
    }

    fun isClipCached(text: String, slowPace: Boolean = false): Boolean {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return false
        val cacheKey = hashKey("${TTS_VOICE_NAME}_${if (slowPace) "slow" else "warm"}_$cleanText")
        val cacheFile = cacheDir?.let { File(it, "$cacheKey.pcm") } ?: return false
        return cacheFile.exists() && cacheFile.length() > 64L
    }

    fun isStoryAudioCached(pageTexts: List<String>): Boolean {
        val nonEmpty = pageTexts.map { it.trim() }.filter { it.isNotEmpty() }
        if (nonEmpty.isEmpty()) return false
        return nonEmpty.all { isClipCached(it, slowPace = false) }
    }

    suspend fun precacheStoryAudio(
        pageTexts: List<String>,
        onProgress: (completed: Int, total: Int) -> Unit = { _, _ -> },
    ): Result<Int> = withContext(Dispatchers.IO) {
        val nonEmpty = pageTexts.map { it.trim() }.filter { it.isNotEmpty() }
        if (nonEmpty.isEmpty()) return@withContext Result.success(0)
        var readyCount = 0
        for ((idx, text) in nonEmpty.withIndex()) {
            currentCoroutineContext().ensureActive()
            val result = synthesizeNaturalSpeech(text, slowPace = false)
            if (result.isFailure) {
                return@withContext Result.failure(
                    result.exceptionOrNull() ?: IllegalStateException("Could not save audio offline."),
                )
            }
            readyCount++
            onProgress(idx + 1, nonEmpty.size)
        }
        Result.success(readyCount)
    }

    suspend fun synthesizeNaturalSpeech(
        text: String,
        slowPace: Boolean = false,
    ): Result<SynthesizedAudioClip> = withContext(Dispatchers.IO) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Nothing to read."))
        }
        val cacheKey = hashKey("${TTS_VOICE_NAME}_${if (slowPace) "slow" else "warm"}_$cleanText")
        val cacheFile = cacheDir?.let { File(it, "$cacheKey.pcm") }
        val metaFile = cacheDir?.let { File(it, "$cacheKey.rate") }

        if (cacheFile != null && cacheFile.exists() && cacheFile.length() > 64L) {
            val savedRate = metaFile?.takeIf { it.exists() }?.readText()?.trim()?.toIntOrNull() ?: 24000
            return@withContext Result.success(
                SynthesizedAudioClip(
                    pcmBytes = cacheFile.readBytes(),
                    sampleRateHz = savedRate,
                    isFromCache = true,
                ),
            )
        }

        try {
            val stylePrompt = if (slowPace) {
                "Speak slowly, warmly, and clearly like a friendly primary school teacher helping a young child sound out a word. Read ONLY the following text aloud:\n$cleanText"
            } else {
                "Speak warmly, naturally, and expressively like a joyful storybook narrator reading to a child. Read ONLY the following text aloud:\n$cleanText"
            }
            val response = withTimeout(TTS_TIMEOUT_MS) {
                ttsModel.generateContent(stylePrompt)
            }
            val parts = response.candidates.firstOrNull()?.content?.parts.orEmpty()
            val audioPart = parts.filterIsInstance<InlineDataPart>().firstOrNull {
                it.mimeType.startsWith("audio/", ignoreCase = true)
            } ?: return@withContext Result.failure(
                IllegalStateException("Voice engine returned no audio."),
            )

            val (pcmBytes, sampleRate) = decodeAudioToPcm16(audioPart.inlineData, audioPart.mimeType)
            if (pcmBytes.isEmpty()) {
                return@withContext Result.failure(
                    IllegalStateException("Synthesized audio was empty."),
                )
            }
            runCatching {
                cacheFile?.writeBytes(pcmBytes)
                metaFile?.writeText(sampleRate.toString())
            }
            Result.success(
                SynthesizedAudioClip(
                    pcmBytes = pcmBytes,
                    sampleRateHz = sampleRate,
                    isFromCache = false,
                ),
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini TTS timed out", e)
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini TTS failed", e)
            Result.failure(e)
        }
    }

    suspend fun evaluateSpokenWord(
        targetWord: String,
        wavBytes: ByteArray,
    ): Result<PronunciationEvaluation> = withContext(Dispatchers.IO) {
        if (wavBytes.size <= 44) {
            return@withContext Result.success(
                PronunciationEvaluation(
                    pronounced = false,
                    heardText = "",
                    feedback = "I didn't hear anything yet — tap the mic and say \"$targetWord\" clearly!",
                ),
            )
        }

        val prompt = content {
            inlineData(wavBytes, "audio/wav")
            text(
                """
                You are a warm, encouraging reading teacher listening to a young child (age 5-12) in Sierra Leone practice reading aloud.
                The child was asked to pronounce ONLY this target word: "$targetWord".
                Carefully listen to the audio:
                - Accept natural West African / Sierra Leonean / Krio-accented English pronunciations as correct!
                - Return pronounced = true if the child actually said the target word (or a very close recognizable pronunciation of it).
                - Return pronounced = false if the audio is silent, background noise, breathing, or a different word.
                - In heardText, write the short word(s) you heard (empty string if silent/noise).
                - In feedback, write one short, kind sentence for the child.
                """.trimIndent(),
            )
        }

        try {
            val jsonString = runListeningWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("Listening engine returned an empty response."),
                )
            }
            val json = JSONObject(jsonString)
            Result.success(
                PronunciationEvaluation(
                    pronounced = json.optBoolean("pronounced", false),
                    heardText = json.optString("heardText", "").trim(),
                    feedback = json.optString("feedback", "").ifBlank {
                        if (json.optBoolean("pronounced", false)) {
                            "Great job saying \"$targetWord\"!"
                        } else {
                            "Nice try! Give \"$targetWord\" another go."
                        }
                    },
                ),
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Listening evaluation timed out", e)
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Listening evaluation failed", e)
            Result.failure(e)
        }
    }

    suspend fun evaluateSpokenSentence(
        targetSentence: String,
        targetWords: List<String>,
        wavBytes: ByteArray,
    ): Result<SentenceEvaluation> = withContext(Dispatchers.IO) {
        if (wavBytes.size <= 44 || targetWords.isEmpty()) {
            return@withContext Result.success(
                SentenceEvaluation(
                    matchedIndices = emptySet(),
                    missedWords = targetWords.take(4),
                    heardText = "",
                    feedback = "I didn't hear your voice yet — tap Read Sentence and read the page aloud!",
                ),
            )
        }

        val indexedList = targetWords.mapIndexed { idx, w -> "$idx:$w" }.joinToString(", ")
        val prompt = content {
            inlineData(wavBytes, "audio/wav")
            text(
                """
                You are a warm, encouraging primary school reading teacher in Sierra Leone listening to a young child (age 5-12) read a story sentence aloud.
                Target sentence: "$targetSentence"
                Indexed words (0-based): $indexedList
                Carefully listen to the audio:
                - Accept natural West African / Sierra Leonean / Krio-accented English pronunciations as correct!
                - Include every 0-based index in matchedIndices where the child actually pronounced that word (clearly or recognizably).
                - Do NOT include skipped, silent, or mispronounced words in matchedIndices; list those words in missedWords.
                - In heardText, briefly transcribe what the child read.
                - In feedback, give 1 short, kind, motivating sentence praising effort and naming at most 1-2 tricky words to retry.
                """.trimIndent(),
            )
        }

        try {
            val jsonString = runModelWithFallback(
                primary = primarySentenceModel,
                fallback = fallbackSentenceModel,
            ) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("Listening engine returned an empty response."),
                )
            }
            Result.success(parseSentenceEvaluationJson(jsonString, targetWords))
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Sentence evaluation timed out", e)
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Sentence evaluation failed", e)
            Result.failure(e)
        }
    }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runListeningWithFallback(
        block: suspend (GenerativeModel) -> T,
    ): T = runModelWithFallback(primaryListenModel, fallbackListenModel, block)

    private suspend fun <T> runModelWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(LISTEN_PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary listen model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary listen model transient error; falling back", e)
        }
        return withTimeout(LISTEN_FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun hashKey(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.take(12).joinToString("") { "%02x".format(it) }
    }

    companion object {
        fun parseSentenceEvaluationJson(
            jsonString: String,
            targetWords: List<String>,
        ): SentenceEvaluation {
            val json = JSONObject(jsonString)
            val matchedArr = json.optJSONArray("matchedIndices")
            val matched = mutableSetOf<Int>()
            if (matchedArr != null) {
                for (i in 0 until matchedArr.length()) {
                    val idx = matchedArr.optInt(i, -1)
                    if (idx in targetWords.indices) {
                        matched += idx
                    }
                }
            }
            val missedArr = json.optJSONArray("missedWords")
            val missed = mutableListOf<String>()
            if (missedArr != null) {
                for (i in 0 until missedArr.length()) {
                    val word = missedArr.optString(i, "").trim()
                    if (word.isNotEmpty()) missed += word
                }
            } else {
                targetWords.forEachIndexed { idx, w ->
                    if (idx !in matched) missed += w
                }
            }
            val heard = json.optString("heardText", "").trim()
            val defaultFeedback = when {
                matched.size == targetWords.size && targetWords.isNotEmpty() ->
                    "Amazing reading! You read every single word clearly!"
                matched.isNotEmpty() ->
                    "Wonderful reading! You got ${matched.size} of ${targetWords.size} words!"
                else ->
                    "Nice try! Tap Read Sentence and read a little closer to the mic."
            }
            return SentenceEvaluation(
                matchedIndices = matched,
                missedWords = missed.distinct(),
                heardText = heard,
                feedback = json.optString("feedback", "").ifBlank { defaultFeedback },
            )
        }
        /**
         * Decodes WAV or raw L16 PCM payload returned by Gemini TTS into raw 16-bit mono PCM bytes + sample rate.
         */
        fun decodeAudioToPcm16(data: ByteArray, mimeType: String): Pair<ByteArray, Int> {
            val isWavHeader = data.size > 44 &&
                data[0] == 'R'.code.toByte() &&
                data[1] == 'I'.code.toByte() &&
                data[2] == 'F'.code.toByte() &&
                data[3] == 'F'.code.toByte()

            if (isWavHeader) {
                val sampleRate = readLittleEndianInt(data, 24).coerceIn(8000, 48000)
                // Locate the "data" subchunk safely instead of assuming offset 44
                var offset = 12
                while (offset + 8 <= data.size) {
                    val id = String(data, offset, 4, Charsets.US_ASCII)
                    val chunkSize = readLittleEndianInt(data, offset + 4)
                    if (id == "data") {
                        val start = offset + 8
                        val end = if (chunkSize > 0) (start + chunkSize).coerceAtMost(data.size) else data.size
                        return data.copyOfRange(start, end) to sampleRate
                    }
                    if (chunkSize < 0) break
                    offset += 8 + chunkSize + (chunkSize and 1)
                }
                return data.copyOfRange(44, data.size) to sampleRate
            }

            val rateMatch = Regex("rate=(\\d+)", RegexOption.IGNORE_CASE).find(mimeType)
            val parsedRate = rateMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 24000
            return data to parsedRate.coerceIn(8000, 48000)
        }

        private fun readLittleEndianInt(bytes: ByteArray, offset: Int): Int {
            if (offset + 3 >= bytes.size) return 0
            return (bytes[offset].toInt() and 0xFF) or
                ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
                ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
                ((bytes[offset + 3].toInt() and 0xFF) shl 24)
        }

        /**
         * Wraps 16-bit mono PCM samples into a standard RIFF WAV byte array for multimodal Gemini audio input.
         */
        fun encodePcm16ToWav(pcmBytes: ByteArray, sampleRateHz: Int = 16000): ByteArray {
            val out = ByteArrayOutputStream(44 + pcmBytes.size)
            val channels = 1
            val bitsPerSample = 16
            val byteRate = sampleRateHz * channels * (bitsPerSample / 8)
            val blockAlign = channels * (bitsPerSample / 8)
            val dataLen = pcmBytes.size
            val chunkSize = 36 + dataLen

            out.write("RIFF".toByteArray(Charsets.US_ASCII))
            out.write(intToLe(chunkSize))
            out.write("WAVE".toByteArray(Charsets.US_ASCII))
            out.write("fmt ".toByteArray(Charsets.US_ASCII))
            out.write(intToLe(16)) // PCM subchunk size
            out.write(shortToLe(1)) // PCM audio format
            out.write(shortToLe(channels))
            out.write(intToLe(sampleRateHz))
            out.write(intToLe(byteRate))
            out.write(shortToLe(blockAlign))
            out.write(shortToLe(bitsPerSample))
            out.write("data".toByteArray(Charsets.US_ASCII))
            out.write(intToLe(dataLen))
            out.write(pcmBytes)
            return out.toByteArray()
        }

        private fun intToLe(v: Int): ByteArray = byteArrayOf(
            (v and 0xFF).toByte(),
            ((v shr 8) and 0xFF).toByte(),
            ((v shr 16) and 0xFF).toByte(),
            ((v shr 24) and 0xFF).toByte(),
        )

        private fun shortToLe(v: Int): ByteArray = byteArrayOf(
            (v and 0xFF).toByte(),
            ((v shr 8) and 0xFF).toByte(),
        )
    }
}
