package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundEffectType {
    TAP_POP,
    PAGE_SWISH,
    BOOK_OPEN,
    SPARKLE_SUCCESS,
    GENTLE_BOOP,
    CELEBRATION_FANFARE,
}

class MoeSensoryAudioController(context: Context?) {
    var soundEffectsEnabled: Boolean = true
    var voicePromptsEnabled: Boolean = false

    var ttsReady by mutableStateOf(false)
        private set

    var isSpeakingPassage by mutableStateOf(false)
        private set

    var activeUtteranceId by mutableStateOf<String?>(null)
        private set

    var spokenRangeStart by mutableIntStateOf(-1)
        private set

    var spokenRangeEnd by mutableIntStateOf(-1)
        private set

    private val mainHandler = Handler(Looper.getMainLooper())
    private val sfxExecutor = Executors.newSingleThreadExecutor()
    private val sfxCache = HashMap<SoundEffectType, ShortArray>()

    private var tts: TextToSpeech? = null
    private var released = false

    init {
        if (context != null) {
            runCatching {
                val appCtx = context.applicationContext
                var engine: TextToSpeech? = null
                engine = TextToSpeech(appCtx) { status ->
                    if (!released && status == TextToSpeech.SUCCESS) {
                        engine?.language = Locale.US
                        engine?.setPitch(1.08f)
                        engine?.setSpeechRate(0.90f)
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
                                            activeUtteranceId = null
                                            isSpeakingPassage = false
                                            spokenRangeStart = -1
                                            spokenRangeEnd = -1
                                        }
                                    }
                                }

                                @Deprecated("Deprecated in Java")
                                override fun onError(utteranceId: String?) {
                                    mainHandler.post {
                                        if (activeUtteranceId == utteranceId) {
                                            activeUtteranceId = null
                                            isSpeakingPassage = false
                                            spokenRangeStart = -1
                                            spokenRangeEnd = -1
                                        }
                                    }
                                }
                            },
                        )
                        mainHandler.post {
                            ttsReady = true
                        }
                    }
                }
                tts = engine
            }
        }
    }

    fun playEffect(type: SoundEffectType) {
        if (!soundEffectsEnabled || released) return
        sfxExecutor.execute {
            runCatching {
                val samples = synchronized(sfxCache) {
                    sfxCache.getOrPut(type) { synthesizeSamples(type) }
                }
                playPcmSamples(samples)
            }
        }
    }

    fun speakPrompt(
        message: String,
        utteranceId: String = "prompt_${System.currentTimeMillis()}",
        interruptPassage: Boolean = false,
    ) {
        if (!voicePromptsEnabled || !ttsReady || released) return
        if (!interruptPassage && isSpeakingPassage) return
        runCatching {
            tts?.setPitch(1.14f)
            tts?.setSpeechRate(0.98f)
            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }
    }

    fun speakPassage(
        text: String,
        utteranceId: String,
    ) {
        if (!ttsReady || released) return
        runCatching {
            tts?.setPitch(1.04f)
            tts?.setSpeechRate(0.88f)
            val cleanId = if (utteranceId.startsWith("passage_")) utteranceId else "passage_$utteranceId"
            isSpeakingPassage = true
            activeUtteranceId = cleanId
            spokenRangeStart = -1
            spokenRangeEnd = -1
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, cleanId)
        }
    }

    fun speakExplicitWord(
        text: String,
        utteranceId: String = "word_${System.currentTimeMillis()}",
    ) {
        if (!ttsReady || released) return
        runCatching {
            tts?.setPitch(1.08f)
            tts?.setSpeechRate(0.85f)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }
    }

    fun speakSlowPronunciation(
        text: String,
        utteranceId: String = "tip_${System.currentTimeMillis()}",
    ) {
        if (!ttsReady || released) return
        runCatching {
            tts?.setPitch(1.02f)
            tts?.setSpeechRate(0.68f)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }
    }

    fun playPageTurn(
        storyTitle: String,
        pageOneBased: Int,
        totalPages: Int,
    ) {
        playEffect(SoundEffectType.PAGE_SWISH)
        if (!voicePromptsEnabled) return
        val prompt = when {
            pageOneBased == 1 -> "Page 1 of $storyTitle! Tap the glowing word anytime."
            pageOneBased == totalPages -> "Last page! Almost finished!"
            pageOneBased % 2 == 0 -> "Ooh, page $pageOneBased! Look at the live scene!"
            else -> "Page $pageOneBased! Keep exploring!"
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
        runCatching {
            tts?.stop()
        }
        isSpeakingPassage = false
        activeUtteranceId = null
        spokenRangeStart = -1
        spokenRangeEnd = -1
    }

    fun release() {
        if (released) return
        released = true
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        sfxExecutor.shutdownNow()
    }

    private fun playPcmSamples(samples: ShortArray) {
        val sampleRate = 22050
        val minBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(samples.size * 2)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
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
            SoundEffectType.TAP_POP -> renderToneSequence(
                sampleRate = sampleRate,
                notes = listOf(ToneNote(523.25, 42, 0.24), ToneNote(659.25, 48, 0.20)),
                overlapMs = 15,
            )
            SoundEffectType.PAGE_SWISH -> renderGlideAndChime(
                sampleRate = sampleRate,
                startFreq = 340.0,
                endFreq = 780.0,
                durationMs = 150,
                amplitude = 0.22,
            )
            SoundEffectType.BOOK_OPEN -> renderToneSequence(
                sampleRate = sampleRate,
                notes = listOf(
                    ToneNote(440.0, 75, 0.22),
                    ToneNote(554.37, 85, 0.24),
                    ToneNote(659.25, 130, 0.26),
                ),
                overlapMs = 20,
            )
            SoundEffectType.SPARKLE_SUCCESS -> renderToneSequence(
                sampleRate = sampleRate,
                notes = listOf(
                    ToneNote(523.25, 70, 0.24),
                    ToneNote(659.25, 70, 0.26),
                    ToneNote(783.99, 80, 0.28),
                    ToneNote(1046.50, 150, 0.30),
                ),
                overlapMs = 22,
            )
            SoundEffectType.GENTLE_BOOP -> renderToneSequence(
                sampleRate = sampleRate,
                notes = listOf(
                    ToneNote(349.23, 85, 0.22),
                    ToneNote(293.66, 120, 0.20),
                ),
                overlapMs = 12,
            )
            SoundEffectType.CELEBRATION_FANFARE -> renderToneSequence(
                sampleRate = sampleRate,
                notes = listOf(
                    ToneNote(523.25, 80, 0.24),
                    ToneNote(659.25, 80, 0.25),
                    ToneNote(783.99, 85, 0.26),
                    ToneNote(880.00, 90, 0.27),
                    ToneNote(1046.50, 220, 0.30),
                ),
                overlapMs = 20,
            )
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

    private fun renderGlideAndChime(
        sampleRate: Int,
        startFreq: Double,
        endFreq: Double,
        durationMs: Int,
        amplitude: Double,
    ): ShortArray {
        val len = (sampleRate * durationMs / 1000).coerceAtLeast(1)
        var phaseRad = 0.0
        val out = ShortArray(len)
        val attackSamples = (sampleRate * 0.012).toInt().coerceAtLeast(1)

        for (i in 0 until len) {
            val progress = i.toDouble() / len
            val freq = startFreq + (endFreq - startFreq) * progress
            phaseRad += 2.0 * PI * freq / sampleRate
            val envAttack = (i.toDouble() / attackSamples).coerceAtMost(1.0)
            val envDecay = exp(-2.6 * progress)
            val sparkle = 0.25 * sin(2.0 * PI * 1046.5 * (i.toDouble() / sampleRate)) * progress
            val value = (sin(phaseRad) + sparkle) * amplitude * envAttack * envDecay
            out[i] = (value.coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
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
