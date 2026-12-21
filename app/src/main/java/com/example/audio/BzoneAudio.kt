package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class BzoneAudio(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.IO)
    var masterVolume: Float = 0.8f
    var sfxVolume: Float = 0.9f
    var ambientVolume: Float = 0.35f
    var vibrationEnabled: Boolean = true
    @Volatile private var ambientRunning = false

    fun updateAmbient(enabled: Boolean) {
        val vol = (masterVolume * ambientVolume).coerceIn(0f, 1f)
        synchronized(this) {
            if (!enabled || vol < 0.03f) {
                ambientRunning = false
                return
            }
            if (ambientRunning) return
            ambientRunning = true
        }
        scope.launch {
            try {
                val sampleRate = 16000
                val chunkSamples = sampleRate * 2 // 2s gentle breathing chord
                val buf = ShortArray(chunkSamples)
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buf.size * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                track.play()
                var phase = 0.0
                while (ambientRunning) {
                    val v = (masterVolume * ambientVolume).coerceIn(0f, 1f) * 900.0
                    for (i in buf.indices) {
                        val t = (phase + i) / sampleRate
                        val swell = 0.65 + 0.35 * sin(2.0 * PI * 0.12 * t)
                        val wave = (sin(2.0 * PI * 110.0 * t) * 0.5 +
                            sin(2.0 * PI * 164.81 * t) * 0.3 +
                            sin(2.0 * PI * 220.0 * t) * 0.2) * swell
                        buf[i] = (wave * v).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    phase += chunkSamples
                    track.write(buf, 0, buf.size)
                }
                track.stop()
                track.release()
            } catch (_: Exception) {
                ambientRunning = false
            }
        }
    }

    fun playMove() {
        playToneSequence(listOf(Tone(520.0, 0.055, 0.55)))
        vibrate(14)
    }

    fun playCapture() {
        playToneSequence(listOf(Tone(280.0, 0.08, 0.8), Tone(410.0, 0.06, 0.55)))
        vibrate(28)
    }

    fun playCheck() {
        playToneSequence(listOf(Tone(680.0, 0.09, 0.7), Tone(920.0, 0.14, 0.6)))
        vibrate(40)
    }

    fun playCheckmate() {
        playToneSequence(
            listOf(
                Tone(523.25, 0.14, 0.65),
                Tone(659.25, 0.14, 0.65),
                Tone(783.99, 0.18, 0.75),
                Tone(1046.5, 0.36, 0.85)
            )
        )
        vibrate(80)
    }

    fun playSuccess() {
        playToneSequence(listOf(Tone(587.33, 0.09, 0.6), Tone(880.0, 0.18, 0.75)))
        vibrate(24)
    }

    fun playError() {
        playToneSequence(listOf(Tone(210.0, 0.11, 0.65), Tone(165.0, 0.14, 0.6)))
        vibrate(35)
    }

    private data class Tone(val freqHz: Double, val durationSec: Double, val gain: Double)

    private fun playToneSequence(tones: List<Tone>) {
        val vol = (masterVolume * sfxVolume).coerceIn(0f, 1f)
        if (vol < 0.02f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val totalSamples = tones.sumOf { (it.durationSec * sampleRate).toInt() }
                val buffer = ShortArray(totalSamples)
                var offset = 0
                for (t in tones) {
                    val count = (t.durationSec * sampleRate).toInt()
                    for (i in 0 until count) {
                        val time = i.toDouble() / sampleRate
                        val env = exp(-time * (1.0 / t.durationSec) * 4.5)
                        val wave = sin(2.0 * PI * t.freqHz * time) +
                            0.25 * sin(4.0 * PI * t.freqHz * time)
                        val sample = (wave * env * t.gain * vol * 14000.0).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        buffer[offset + i] = sample.toShort()
                    }
                    offset += count
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep((totalSamples * 1000L / sampleRate) + 40L)
                track.release()
            } catch (_: Exception) {
                // Gracefully ignore on headless JVM / audio unavailable
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrate(ms: Long) {
        if (!vibrationEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    vibrator.vibrate(ms)
                }
            }
        } catch (_: Exception) {
            // Safe ignore
        }
    }
}
