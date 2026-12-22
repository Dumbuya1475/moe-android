package com.example.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.sqrt

private const val RECORDER_TAG = "SoloVoiceRecorder"
private const val SAMPLE_RATE_HZ = 16000
private const val MAX_RECORD_MS = 6000L
private const val MIN_VOICE_RMS = 550.0
private const val SILENCE_AFTER_SPEECH_MS = 1050L

/**
 * Lightweight 16 kHz mono PCM microphone recorder that tracks live voice amplitude
 * and auto-stops shortly after a child finishes speaking a word.
 */
class SoloVoiceRecorder {
    private val isRecordingFlag = AtomicBoolean(false)
    private val stopRequested = AtomicBoolean(false)

    val isRecording: Boolean
        get() = isRecordingFlag.get()

    fun requestStop() {
        stopRequested.set(true)
    }

    suspend fun recordSingleWordWav(
        onLevelChanged: (Float) -> Unit,
    ): Result<ByteArray> = recordAudioWav(
        maxRecordMs = MAX_RECORD_MS,
        silenceAfterSpeechMs = SILENCE_AFTER_SPEECH_MS,
        onLevelChanged = onLevelChanged,
    )

    @SuppressLint("MissingPermission")
    suspend fun recordAudioWav(
        maxRecordMs: Long = 15_000L,
        silenceAfterSpeechMs: Long = 1_650L,
        onLevelChanged: (Float) -> Unit,
    ): Result<ByteArray> = withContext(Dispatchers.IO) {
        if (!isRecordingFlag.compareAndSet(false, true)) {
            return@withContext Result.failure(IllegalStateException("Microphone is already listening."))
        }
        stopRequested.set(false)

        val minBufBytes = AudioRecord.getMinBufferSize(
            SAMPLE_RATE_HZ,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBufBytes <= 0) {
            isRecordingFlag.set(false)
            return@withContext Result.failure(IllegalStateException("Microphone format not supported on this device."))
        }

        val bufferSize = (minBufBytes * 2).coerceAtLeast(SAMPLE_RATE_HZ / 2)
        var recorder: AudioRecord? = null
        try {
            recorder = AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                SAMPLE_RATE_HZ,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize,
            )
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                return@withContext Result.failure(IllegalStateException("Could not open the microphone."))
            }

            val pcmOut = ByteArrayOutputStream(SAMPLE_RATE_HZ * 6)
            val shortChunk = ShortArray(minBufBytes / 2)
            val byteBuf = ByteBuffer.allocate(shortChunk.size * 2).order(ByteOrder.LITTLE_ENDIAN)

            recorder.startRecording()
            val startMs = System.currentTimeMillis()
            var heardSpeech = false
            var lastVoiceMs = startMs

            while (!stopRequested.get()) {
                val elapsed = System.currentTimeMillis() - startMs
                if (elapsed >= maxRecordMs) break

                val read = recorder.read(shortChunk, 0, shortChunk.size)
                if (read > 0) {
                    var sumSq = 0.0
                    byteBuf.clear()
                    for (i in 0 until read) {
                        val s = shortChunk[i]
                        sumSq += s.toDouble() * s.toDouble()
                        byteBuf.putShort(s)
                    }
                    pcmOut.write(byteBuf.array(), 0, read * 2)

                    val rms = sqrt(sumSq / read)
                    val normalizedLevel = ((rms - 120.0) / 3800.0).toFloat().coerceIn(0f, 1f)
                    onLevelChanged(normalizedLevel)

                    if (rms >= MIN_VOICE_RMS) {
                        heardSpeech = true
                        lastVoiceMs = System.currentTimeMillis()
                    } else if (heardSpeech && (System.currentTimeMillis() - lastVoiceMs) >= silenceAfterSpeechMs) {
                        break
                    }
                } else if (read < 0) {
                    Log.w(RECORDER_TAG, "AudioRecord.read returned error code $read")
                    break
                }
            }

            onLevelChanged(0f)
            val pcmBytes = pcmOut.toByteArray()
            if (!heardSpeech || pcmBytes.size < SAMPLE_RATE_HZ / 5) {
                return@withContext Result.success(ByteArray(0))
            }
            Result.success(GeminiVoiceAndListeningEngine.encodePcm16ToWav(pcmBytes, SAMPLE_RATE_HZ))
        } catch (e: CancellationException) {
            throw e
        } catch (e: SecurityException) {
            Log.e(RECORDER_TAG, "Microphone permission missing", e)
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(RECORDER_TAG, "Failed recording audio", e)
            Result.failure(e)
        } finally {
            onLevelChanged(0f)
            isRecordingFlag.set(false)
            runCatching {
                recorder?.stop()
                recorder?.release()
            }
        }
    }
}
