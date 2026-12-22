package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

private const val AUDIO_TAG = "MoeSensoryAudio"

enum class SoundEffectType {
    /** Intentionally silent so regular UI clicks never make system sounds. */
    TAP_POP,
    /** Intentionally silent so page swipes feel calm and natural. */
    PAGE_SWISH,
    BOOK_OPEN,
    SPARKLE_SUCCESS,
    GENTLE_BOOP,
    CELEBRATION_FANFARE,
}

enum class VoiceEngineSource {
    NATURAL_AI,
    NATURAL_CACHED,
    DEVICE_FALLBACK,
}

class MoeSensoryAudioController(context: Context?) {
    var soundEffectsEnabled: Boolean = true
    var voicePromptsEnabled: Boolean = false

    val listeningEngine = GeminiVoiceAndListeningEngine(context)

    var ttsReady by mutableStateOf(context != null)
        private set

    var isSynthesizingVoice by mutableStateOf(false)
        private set

    var isSpeakingPassage by mutableStateOf(false)
        private set

    var activeUtteranceId by mutableStateOf<String?>(null)
        private set

    var activeVoiceSource by mutableStateOf(VoiceEngineSource.NATURAL_AI)
        private set

    var lastVoiceError by mutableStateOf<String?>(null)
        private set

    var spokenRangeStart by mutableIntStateOf(-1)
        private set

    var spokenRangeEnd by mutableIntStateOf(-1)
        private set

    private val mainHandler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val sfxExecutor = Executors.newSingleThreadExecutor()
    private val sfxCache = HashMap<SoundEffectType, ShortArray>()

    private var activeVoiceJob: Job? = null
    @Volatile
    private var activePcmTrack: AudioTrack? = null
    private var fallbackTts: TextToSpeech? = null
    private var fallbackTtsReady = false
    private var released = false

    init {
        if (context != null) {
            runCatching {
                val appCtx = context.applicationContext
                var engine: TextToSpeech? = null
                engine = TextToSpeech(appCtx) { status ->
                    if (!released && status == TextToSpeech.SUCCESS) {
                        engine?.language = Locale.US
                        engine?.setPitch(1.03f)
                        engine?.setSpeechRate(0.88f)
                        engine?.setOnUtteranceProgressListener(
                            object : UtteranceProgressListener() {
                                override fun onStart(utteranceId: String?) {
                                    mainHandler.post {
                                        activeUtteranceId = utteranceId
                                        isSpeakingPassage = utteranceId?.startsWith("passage_") == true
                                        spokenRangeStart = -1
                                        spokenRangeEnd = -1
                                    }
                                }

                                override fun onRangeStart(
                                    utteranceId: String?,
                                    start: Int,
                                    end: Int,
                                    frame: Int,
                                ) {
                                    mainHandler.post {
                                        if (activeUtteranceId == utteranceId && utteranceId?.startsWith("passage_") == true) {
                                            spokenRangeStart = start
                                            spokenRangeEnd = end
                                        }
                                    }
                                }

                                override fun onDone(utteranceId: String?) {
                                    mainHandler.post {
                                        if (activeUtteranceId == utteranceId) {
                                            clearPlaybackState()
                                        }
                                    }
                                }

                                @Deprecated("Deprecated in Java")
                                override fun onError(utteranceId: String?) {
                                    mainHandler.post {
                                        if (activeUtteranceId == utteranceId) {
                                            clearPlaybackState()
                                        }
                                    }
                                }
                            },
                        )
                        mainHandler.post {
                            fallbackTtsReady = true
                            ttsReady = true
                        }
                    }
                }
                fallbackTts = engine
            }
        }
    }

    /**
     * Plays soft reward chimes ONLY for milestones and quiz feedback.
     * Regular tap/click and swipe types are intentionally silent.
     */
    fun playEffect(type: SoundEffectType) {
        if (type == SoundEffectType.TAP_POP || type == SoundEffectType.PAGE_SWISH || type == SoundEffectType.BOOK_OPEN) {
            return
        }
        if (!soundEffectsEnabled || released) return
        sfxExecutor.execute {
            runCatching {
                val samples = synchronized(sfxCache) {
                    sfxCache.getOrPut(type) { synthesizeSamples(type) }
                }
                playPcmSamples(samples, 22050, isVoice = false)
            }
        }
    }

    fun speakPrompt(
        message: String,
        utteranceId: String = "prompt_${System.currentTimeMillis()}",
        interruptPassage: Boolean = false,
    ) {
        if (!voicePromptsEnabled || released) return
        if (!interruptPassage && (isSpeakingPassage || isSynthesizingVoice)) return
        speakWithNaturalAi(
            text = message,
            utteranceId = utteranceId,
            isPassage = false,
            slowPace = false,
        )
    }

    fun speakPassage(
        text: String,
        utteranceId: String,
    ) {
        if (released) return
        val cleanId = if (utteranceId.startsWith("passage_")) utteranceId else "passage_$utteranceId"
        speakWithNaturalAi(
            text = text,
            utteranceId = cleanId,
            isPassage = true,
            slowPace = false,
        )
    }

    fun speakExplicitWord(
        text: String,
        utteranceId: String = "word_${System.currentTimeMillis()}",
    ) {
        if (released) return
        speakWithNaturalAi(
            text = text,
            utteranceId = utteranceId,
            isPassage = false,
            slowPace = false,
        )
    }

    fun speakSlowPronunciation(
        text: String,
        utteranceId: String = "tip_${System.currentTimeMillis()}",
    ) {
        if (released) return
        speakWithNaturalAi(
            text = text,
            utteranceId = utteranceId,
            isPassage = false,
            slowPace = true,
        )
    }

    private fun speakWithNaturalAi(
        text: String,
        utteranceId: String,
        isPassage: Boolean,
        slowPace: Boolean,
    ) {
        stopVoice()
        if (released || text.isBlank()) return

        lastVoiceError = null
        activeUtteranceId = utteranceId
        isSynthesizingVoice = true
        isSpeakingPassage = isPassage
        spokenRangeStart = -1
        spokenRangeEnd = -1

        val currentJob = scope.launch {
            try {
                val result = listeningEngine.synthesizeNaturalSpeech(text, slowPace = slowPace)
                if (released || activeUtteranceId != utteranceId) return@launch

                result.onSuccess { clip ->
                    isSynthesizingVoice = false
                    activeVoiceSource = if (clip.isFromCache) {
                        VoiceEngineSource.NATURAL_CACHED
                    } else {
                        VoiceEngineSource.NATURAL_AI
                    }
                    playSynthesizedClip(
                        clip = clip,
                        text = text,
                        utteranceId = utteranceId,
                        isPassage = isPassage,
                    )
                    if (activeUtteranceId == utteranceId) {
                        clearPlaybackState()
                    }
                }.onFailure { err ->
                    Log.w(AUDIO_TAG, "Natural Gemini TTS unavailable; using device fallback", err)
                    isSynthesizingVoice = false
                    lastVoiceError = err.localizedMessage ?: "Natural voice unavailable right now."
                    activeVoiceSource = VoiceEngineSource.DEVICE_FALLBACK
                    if (fallbackTtsReady) {
                        runCatching {
                            fallbackTts?.setPitch(1.03f)
                            fallbackTts?.setSpeechRate(if (slowPace) 0.72f else 0.88f)
                            fallbackTts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
                        }
                    } else {
                        clearPlaybackState()
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AUDIO_TAG, "Unexpected error playing Gemini TTS", e)
                isSynthesizingVoice = false
                lastVoiceError = e.localizedMessage
                if (activeUtteranceId == utteranceId) {
                    clearPlaybackState()
                }
            }
        }
        activeVoiceJob = currentJob
    }

    private suspend fun playSynthesizedClip(
        clip: SynthesizedAudioClip,
        text: String,
        utteranceId: String,
        isPassage: Boolean,
    ) = withContext(Dispatchers.IO) {
        val pcm = clip.pcmBytes
        val sampleRate = clip.sampleRateHz
        val bytesPerSample = 2
        val totalSamples = pcm.size / bytesPerSample
        if (totalSamples <= 0) return@withContext

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        activePcmTrack = track
        try {
            track.play()
            var offset = 0
            val chunkBytes = 4096
            while (offset < pcm.size && !released && activeUtteranceId == utteranceId) {
                val toWrite = (pcm.size - offset).coerceAtMost(chunkBytes)
                val written = track.write(pcm, offset, toWrite)
                if (written <= 0) break
                offset += written

                if (isPassage && text.isNotEmpty()) {
                    val fraction = (offset.toFloat() / pcm.size.toFloat()).coerceIn(0f, 0.999f)
                    val charPos = (fraction * text.length).toInt().coerceIn(0, text.lastIndex)
                    mainHandler.post {
                        if (activeUtteranceId == utteranceId) {
                            spokenRangeStart = charPos
                            spokenRangeEnd = (charPos + 1).coerceAtMost(text.length)
                        }
                    }
                }
            }
        } finally {
            if (activePcmTrack === track) {
                activePcmTrack = null
            }
            runCatching {
                track.pause()
                track.flush()
                track.stop()
                track.release()
            }
        }
    }

    fun playPageTurn(
        storyTitle: String,
        pageOneBased: Int,
        totalPages: Int,
    ) {
        // Silent page turns by design; only optional voice prompts if parent opted in.
        if (!voicePromptsEnabled) return
        val prompt = when {
            pageOneBased == 1 -> "Page 1 of $storyTitle!"
            pageOneBased == totalPages -> "Last page! Almost finished!"
            else -> "Page $pageOneBased!"
        }
        speakPrompt(prompt, utteranceId = "prompt_page_$pageOneBased", interruptPassage = true)
    }

    fun playAnswerPraise(promptPrefix: String = "Hooray! Plus one star!") {
        playEffect(SoundEffectType.SPARKLE_SUCCESS)
        speakPrompt(promptPrefix, utteranceId = "prompt_praise_${System.currentTimeMillis()}", interruptPassage = true)
    }

    fun playGentleRetry(hint: String = "Good try! Let's pick another one!") {
        playEffect(SoundEffectType.GENTLE_BOOP)
        speakPrompt(hint, utteranceId = "prompt_retry_${System.currentTimeMillis()}", interruptPassage = true)
    }

    fun playCelebration(message: String) {
        playEffect(SoundEffectType.CELEBRATION_FANFARE)
        speakPrompt(message, utteranceId = "prompt_celebrate_${System.currentTimeMillis()}", interruptPassage = true)
    }

    fun stopVoice() {
        activeVoiceJob?.cancel()
        activeVoiceJob = null
        activePcmTrack?.let { track ->
            runCatching {
                track.pause()
                track.flush()
                track.stop()
            }
        }
        runCatching { fallbackTts?.stop() }
        clearPlaybackState()
    }

    private fun clearPlaybackState() {
        isSynthesizingVoice = false
        isSpeakingPassage = false
        activeUtteranceId = null
        spokenRangeStart = -1
        spokenRangeEnd = -1
    }

    fun release() {
        if (released) return
        released = true
        stopVoice()
        scope.cancel()
        runCatching {
            fallbackTts?.stop()
            fallbackTts?.shutdown()
        }
        fallbackTts = null
        sfxExecutor.shutdownNow()
    }

    private fun playPcmSamples(samples: ShortArray, sampleRate: Int, isVoice: Boolean) {
        val minBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(samples.size * 2)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(
                        if (isVoice) AudioAttributes.USAGE_MEDIA else AudioAttributes.USAGE_ASSISTANCE_SONIFICATION,
                    )
                    .setContentType(
                        if (isVoice) AudioAttributes.CONTENT_TYPE_SPEECH else AudioAttributes.CONTENT_TYPE_SONIFICATION,
                    )
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(minBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(samples, 0, samples.size)
            track.play()
            val durationMs = (samples.size * 1000L) / sampleRate
            Thread.sleep(durationMs + 25L)
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    private fun synthesizeSamples(type: SoundEffectType): ShortArray {
        val sampleRate = 22050
        return when (type) {
            SoundEffectType.SPARKLE_SUCCESS -> renderToneSequence(
                sampleRate = sampleRate,
                notes = listOf(
                    ToneNote(523.25, 70, 0.22),
                    ToneNote(659.25, 70, 0.24),
                    ToneNote(783.99, 80, 0.26),
                    ToneNote(1046.50, 150, 0.28),
                ),
                overlapMs = 22,
            )
            SoundEffectType.GENTLE_BOOP -> renderToneSequence(
                sampleRate = sampleRate,
                notes = listOf(
                    ToneNote(349.23, 85, 0.18),
                    ToneNote(293.66, 120, 0.16),
                ),
                overlapMs = 12,
            )
            SoundEffectType.CELEBRATION_FANFARE -> renderToneSequence(
                sampleRate = sampleRate,
                notes = listOf(
                    ToneNote(523.25, 80, 0.22),
                    ToneNote(659.25, 80, 0.24),
                    ToneNote(783.99, 85, 0.25),
                    ToneNote(880.00, 90, 0.26),
                    ToneNote(1046.50, 220, 0.28),
                ),
                overlapMs = 20,
            )
            else -> ShortArray(0)
        }
    }

    private data class ToneNote(
        val freqHz: Double,
        val durationMs: Int,
        val amplitude: Double,
    )

    private fun renderToneSequence(
        sampleRate: Int,
        notes: List<ToneNote>,
        overlapMs: Int,
    ): ShortArray {
        val totalMs = notes.sumOf { it.durationMs } - overlapMs * (notes.size - 1).coerceAtLeast(0)
        val totalSamples = (sampleRate * totalMs / 1000).coerceAtLeast(1)
        val mix = DoubleArray(totalSamples)

        var cursorSamples = 0
        val overlapSamples = sampleRate * overlapMs / 1000
        notes.forEach { note ->
            val len = (sampleRate * note.durationMs / 1000).coerceAtLeast(1)
            val attackSamples = (sampleRate * 0.008).toInt().coerceAtLeast(1)
            for (i in 0 until len) {
                val idx = cursorSamples + i
                if (idx >= mix.size) break
                val t = i.toDouble() / sampleRate
                val envAttack = (i.toDouble() / attackSamples).coerceAtMost(1.0)
                val progress = i.toDouble() / len
                val envDecay = exp(-3.4 * progress)
                val wave = sin(2.0 * PI * note.freqHz * t) + 0.18 * sin(4.0 * PI * note.freqHz * t)
                mix[idx] += wave * note.amplitude * envAttack * envDecay
            }
            cursorSamples = (cursorSamples + len - overlapSamples).coerceAtLeast(0)
        }

        return ShortArray(mix.size) { i ->
            (mix[i].coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
        }
    }
}

val LocalMoeAudio = staticCompositionLocalOf {
    MoeSensoryAudioController(null)
}

@Composable
fun rememberMoeSensoryAudioController(
    context: Context,
    soundEffectsEnabled: Boolean,
    voicePromptsEnabled: Boolean,
): MoeSensoryAudioController {
    val controller = remember(context.applicationContext) {
        MoeSensoryAudioController(context.applicationContext)
    }
    controller.soundEffectsEnabled = soundEffectsEnabled
    controller.voicePromptsEnabled = voicePromptsEnabled
    DisposableEffect(controller) {
        onDispose {
            controller.release()
        }
    }
    return controller
}
