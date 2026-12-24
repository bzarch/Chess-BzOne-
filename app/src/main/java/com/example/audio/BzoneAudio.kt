package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.media.AudioFocusRequest
import android.media.AudioManager
import java.util.concurrent.atomic.AtomicInteger
import com.example.core.model.PieceTheme
import com.example.core.model.StageEnvironment
import com.example.core.model.WeatherMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class BzoneAudio(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.IO)
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val ambientGen = AtomicInteger(0)
    private var focusRequest: AudioFocusRequest? = null
    @Volatile private var hasAudioFocus = false
    var masterVolume: Float = 0.8f
    var sfxVolume: Float = 0.9f
    var uiVolume: Float = 0.75f
    var ambientVolume: Float = 0.35f
    var vibrationEnabled: Boolean = true
    @Volatile var muted: Boolean = false
    @Volatile private var ambientRunning = false
    @Volatile private var activeEnv: StageEnvironment = StageEnvironment.TOURNAMENT
    @Volatile private var activeWeather: WeatherMode = WeatherMode.CLEAR
    @Volatile private var venueAmbientEnabled: Boolean = true
    private val lastPlayedMs = java.util.concurrent.ConcurrentHashMap<String, Long>()
    private val activeTracks = java.util.Collections.synchronizedSet(mutableSetOf<AudioTrack>())

    private fun canPlayChannel(channel: String, cooldownMs: Long): Boolean {
        val now = android.os.SystemClock.elapsedRealtime()
        val prev = lastPlayedMs[channel] ?: 0L
        if (now - prev < cooldownMs) return false
        lastPlayedMs[channel] = now
        return true
    }

    fun releaseAll() {
        ambientRunning = false
        ambientGen.incrementAndGet()
        synchronized(activeTracks) {
            activeTracks.forEach { t ->
                try {
                    t.pause()
                    t.flush()
                    t.stop()
                    t.release()
                } catch (_: Exception) {
                }
            }
            activeTracks.clear()
        }
        abandonFocus()
    }

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                hasAudioFocus = false
                updateAmbient(false)
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                hasAudioFocus = true
            }
        }
    }

    private fun requestFocusIfNeeded(): Boolean {
        val am = audioManager ?: return true
        return try {
            val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setOnAudioFocusChangeListener(focusChangeListener)
                    .build().also { focusRequest = it }
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(focusChangeListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            }
            (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED).also { hasAudioFocus = it }
        } catch (_: Exception) {
            true
        }
    }

    private fun abandonFocus() {
        val am = audioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(focusChangeListener)
            }
        } catch (_: Exception) {
        } finally {
            hasAudioFocus = false
        }
    }

    fun playSelect() {
        if (muted || !canPlayChannel("ui_select", 45L)) return
        playWoodKnockSequence(listOf(Knock(freqHz = 760.0, durationSec = 0.018, gain = 0.25, noiseAmount = 0.12)), categoryVol = uiVolume)
        vibrate(6)
    }

    fun updateVenueAmbient(env: StageEnvironment, weather: WeatherMode, enabled: Boolean) {
        activeEnv = env
        activeWeather = weather
        venueAmbientEnabled = enabled
    }

    fun updateAmbient(enabled: Boolean) {
        val vol = if (muted) 0f else (masterVolume * ambientVolume).coerceIn(0f, 1f)
        val myGen: Int
        synchronized(this) {
            if (!enabled || vol < 0.03f) {
                ambientRunning = false
                ambientGen.incrementAndGet()
                abandonFocus()
                return
            }
            if (ambientRunning) return
            ambientRunning = true
            myGen = ambientGen.incrementAndGet()
        }
        requestFocusIfNeeded()
        scope.launch {
            var track: AudioTrack? = null
            try {
                val sampleRate = 16000
                // 250ms chunks give fast mute/venue switching & clean fade without stutter
                val chunkSamples = sampleRate / 4
                val buf = ShortArray(chunkSamples)
                track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(maxOf(buf.size * 2, AudioTrack.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                track.play()
                var phase = 0.0
                var lcg = 0x1A2B3C4DL
                var lp = 0.0
                var fade = 0.0
                while (ambientRunning && ambientGen.get() == myGen) {
                    val targetGain = if (muted) 0.0 else (masterVolume * ambientVolume).coerceIn(0f, 1f) * 860.0
                    val env = activeEnv
                    val weather = activeWeather
                    val useVenue = venueAmbientEnabled
                    val baseHz = when (env) {
                        StageEnvironment.WARKOP_INDO, StageEnvironment.POS_RONDA, StageEnvironment.CAFE_KOPI, StageEnvironment.TONGKRONGAN,
                        StageEnvironment.ANGKRINGAN_MALAM, StageEnvironment.TERAS_RUMAH, StageEnvironment.BASECAMP_KOMUNITAS, StageEnvironment.CAFE_INDUSTRIAL -> 130.81
                        StageEnvironment.CANDI_BOROBUDUR, StageEnvironment.DOJO_JEPANG, StageEnvironment.KUIL_SHIBUYA,
                        StageEnvironment.KERATON_JAWA, StageEnvironment.CANDI_PRAMBANAN, StageEnvironment.BALI_TEMPLE,
                        StageEnvironment.BAMBOO_FOREST, StageEnvironment.MOUNT_FUJI, StageEnvironment.BALAI_DESA -> 110.0
                        StageEnvironment.CYBER_ARENA, StageEnvironment.AKIHABARA_STREET, StageEnvironment.DUNGEON_ANIME,
                        StageEnvironment.SPACE_STATION, StageEnvironment.NEW_YORK_SKYLINE, StageEnvironment.DUBAI_LUXURY,
                        StageEnvironment.MALANG_MALAM, StageEnvironment.STASIUN_KERETA -> 98.0
                        StageEnvironment.PANTAI_SUNSET, StageEnvironment.ATLANTIS, StageEnvironment.JEMBATAN_DESA -> 87.31
                        StageEnvironment.DRAGON_KINGDOM, StageEnvironment.GOTHIC_CATHEDRAL, StageEnvironment.MEDIEVAL_CASTLE -> 82.41
                        StageEnvironment.HUTAN_TROPIS, StageEnvironment.SNOWY_VILLAGE, StageEnvironment.GAZEBO_SAWAH,
                        StageEnvironment.SAWAH_PAGI, StageEnvironment.JALAN_KAMPUNG, StageEnvironment.GANG_KAMPUNG -> 123.47
                        StageEnvironment.FOOD_COURT_MALAM, StageEnvironment.PASAR_MALAM, StageEnvironment.PASAR_TRADISIONAL,
                        StageEnvironment.ALUN_ALUN_KOTA, StageEnvironment.PASAR_TAKJIL, StageEnvironment.MALAM_TAKBIRAN -> 138.59
                        else -> 110.0
                    }
                    val wantRain = useVenue && weather == WeatherMode.RAIN
                    val wantSurf = useVenue && (
                        env == StageEnvironment.PANTAI_SUNSET ||
                            env == StageEnvironment.ATLANTIS ||
                            env == StageEnvironment.JEMBATAN_DESA
                        )
                    val wantCafeHum = useVenue && (
                        env == StageEnvironment.WARKOP_INDO ||
                            env == StageEnvironment.CAFE_KOPI ||
                            env == StageEnvironment.TONGKRONGAN ||
                            env == StageEnvironment.TOURNAMENT ||
                            env == StageEnvironment.POS_RONDA ||
                            env == StageEnvironment.ANGKRINGAN_MALAM ||
                            env == StageEnvironment.CAFE_INDUSTRIAL ||
                            env == StageEnvironment.FOOD_COURT_MALAM ||
                            env == StageEnvironment.BASECAMP_KOMUNITAS ||
                            env == StageEnvironment.PASAR_MALAM ||
                            env == StageEnvironment.PASAR_TRADISIONAL ||
                            env == StageEnvironment.PASAR_TAKJIL ||
                            env == StageEnvironment.STASIUN_KERETA ||
                            env == StageEnvironment.MALANG_MALAM ||
                            env == StageEnvironment.ALUN_ALUN_KOTA ||
                            env == StageEnvironment.HUTAN_TROPIS ||
                            env == StageEnvironment.SNOWY_VILLAGE ||
                            env == StageEnvironment.BAMBOO_FOREST ||
                            env == StageEnvironment.GAZEBO_SAWAH ||
                            env == StageEnvironment.SAWAH_PAGI
                        )
                    for (i in buf.indices) {
                        fade += (1.0 - fade) * 0.0005
                        val t = (phase + i) / sampleRate
                        val swell = 0.65 + 0.35 * sin(2.0 * PI * 0.12 * t)
                        var wave = (sin(2.0 * PI * baseHz * t) * 0.45 +
                            sin(2.0 * PI * (baseHz * 1.498) * t) * 0.25 +
                            sin(2.0 * PI * (baseHz * 2.0) * t) * 0.15) * swell
                        if (wantRain || wantSurf || wantCafeHum) {
                            lcg = lcg * 6364136223846793005L + 1L
                            val white = (((lcg ushr 33).toInt() and 0xFFFF) / 32768.0) - 1.0
                            lp += (white - lp) * (if (wantRain) 0.18 else 0.045)
                            if (wantRain) wave += lp * 0.85 + white * 0.11
                            if (wantSurf) wave += lp * (0.55 + 0.45 * sin(2.0 * PI * 0.18 * t)) * 0.85
                            if (wantCafeHum) wave += lp * (0.24 + 0.10 * sin(2.0 * PI * 0.65 * t))
                        }
                        buf[i] = (wave * targetGain * fade)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                    phase += chunkSamples
                    if (ambientGen.get() != myGen) break
                    track.write(buf, 0, buf.size)
                }
            } catch (_: Exception) {
                if (ambientGen.get() == myGen) ambientRunning = false
            } finally {
                try {
                    track?.pause()
                    track?.flush()
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun materialProfile(theme: PieceTheme): Triple<Double, Double, Double> {
        return when (theme) {
            PieceTheme.IVORY_EBONY, PieceTheme.EMERALD_GLASS ->
                Triple(420.0, 0.22, 0.046) // crisp marble/ivory clack
            PieceTheme.NEO_GLASS, PieceTheme.CRYSTAL, PieceTheme.CYBER_HOLO, PieceTheme.ARCTIC_ICE ->
                Triple(960.0, 0.09, 0.068) // bright glass chime
            PieceTheme.OBSIDIAN_METAL, PieceTheme.ROYAL_GOLD_SET, PieceTheme.ROSE_GOLD, PieceTheme.BRONZE_ANTIQUE, PieceTheme.OBSIDIAN_CRIMSON ->
                Triple(610.0, 0.18, 0.060) // metallic clink
            else ->
                Triple(290.0, 0.35, 0.055) // warm wooden knock
        }
    }

    fun playMove(pieceTheme: PieceTheme = PieceTheme.CLASSIC_STAUNTON) {
        val (freq, noise, dur) = materialProfile(pieceTheme)
        playWoodKnockSequence(listOf(Knock(freqHz = freq, durationSec = dur, gain = 0.72, noiseAmount = noise)))
        vibrate(14)
    }

    fun playCapture(pieceTheme: PieceTheme = PieceTheme.CLASSIC_STAUNTON) {
        val (freq, noise, dur) = materialProfile(pieceTheme)
        playWoodKnockSequence(
            listOf(
                Knock(freqHz = (freq * 0.68).coerceAtLeast(150.0), durationSec = dur + 0.02, gain = 0.92, noiseAmount = (noise + 0.18).coerceAtMost(0.75)),
                Knock(freqHz = freq * 1.32, durationSec = dur * 0.85, gain = 0.52, noiseAmount = noise * 0.7)
            )
        )
        vibrate(28)
    }

    fun playCastle(pieceTheme: PieceTheme = PieceTheme.CLASSIC_STAUNTON) {
        val (freq, noise, dur) = materialProfile(pieceTheme)
        playWoodKnockSequence(
            listOf(
                Knock(freqHz = freq * 0.9, durationSec = dur, gain = 0.75, noiseAmount = noise),
                Knock(freqHz = 0.0, durationSec = 0.055, gain = 0.0, noiseAmount = 0.0),
                Knock(freqHz = freq * 1.14, durationSec = dur + 0.005, gain = 0.75, noiseAmount = noise)
            )
        )
        vibrate(22)
    }

    fun playApplause() {
        if (muted) return
        val vol = (masterVolume * sfxVolume).coerceIn(0f, 1f)
        if (vol < 0.02f) return
        scope.launch {
            try {
                val sampleRate = 16000
                val totalSamples = (sampleRate * 1.35).toInt()
                val buf = ShortArray(totalSamples)
                var lcg = 0x771199L
                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / sampleRate
                    val macro = if (t < 0.12) t / 0.12 else exp(-(t - 0.12) * 1.8)
                    lcg = lcg * 6364136223846793005L + 1L
                    val n = (((lcg ushr 33).toInt() and 0xFFFF) / 32768.0) - 1.0
                    val claps = (0.35 + 0.65 * kotlin.math.abs(sin(2.0 * PI * 7.2 * t) * sin(2.0 * PI * 11.4 * t)))
                    buf[i] = (n * claps * macro * vol * 8800.0)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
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
                    .setBufferSizeInBytes(buf.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(buf, 0, buf.size)
                track.play()
                Thread.sleep(1400L)
                track.release()
            } catch (_: Exception) {
            }
        }
    }

    fun playClick() {
        if (muted || !canPlayChannel("ui_click", 45L)) return
        playWoodKnockSequence(listOf(Knock(freqHz = 620.0, durationSec = 0.025, gain = 0.32, noiseAmount = 0.15)), categoryVol = uiVolume)
        vibrate(8)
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
        playApplause()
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

    fun playLowTimeTick() {
        if (muted) return
        playToneSequence(listOf(Tone(980.0, 0.032, 0.34)))
        vibrate(10)
    }

    private data class Tone(val freqHz: Double, val durationSec: Double, val gain: Double)
    private data class Knock(val freqHz: Double, val durationSec: Double, val gain: Double, val noiseAmount: Double)

    private fun playWoodKnockSequence(knocks: List<Knock>, categoryVol: Float = sfxVolume) {
        if (muted) return
        val vol = (masterVolume * categoryVol).coerceIn(0f, 1f)
        if (vol < 0.02f) return
        scope.launch {
            var track: AudioTrack? = null
            try {
                val sampleRate = 22050
                val totalSamples = knocks.sumOf { (it.durationSec * sampleRate).toInt() }
                val buffer = ShortArray(totalSamples)
                var offset = 0
                var lcg = 0x5A17C3L
                for (k in knocks) {
                    val count = (k.durationSec * sampleRate).toInt()
                    for (i in 0 until count) {
                        if (k.gain > 0.0) {
                            val time = i.toDouble() / sampleRate
                            val bodyEnv = exp(-time * 58.0)
                            val clickEnv = exp(-time * 240.0)
                            val pitchDrop = k.freqHz * (1.0 + 0.65 * exp(-time * 120.0))
                            lcg = (lcg * 6364136223846793005L + 1L)
                            val noise = (((lcg ushr 33).toInt() and 0xFFFF) / 32768.0) - 1.0
                            val body = sin(2.0 * PI * pitchDrop * time) +
                                0.32 * sin(2.0 * PI * (pitchDrop * 2.15) * time)
                            val wave = (body * bodyEnv + noise * clickEnv * k.noiseAmount)
                            val sample = (wave * k.gain * vol * 14500.0).toInt()
                                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            buffer[offset + i] = sample.toShort()
                        }
                    }
                    offset += count
                }
                track = AudioTrack.Builder()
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
                activeTracks.add(track)
                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep((totalSamples * 1000L / sampleRate) + 40L)
            } catch (_: Exception) {
                // Gracefully ignore on headless JVM / audio unavailable
            } finally {
                track?.let {
                    activeTracks.remove(it)
                    try { it.release() } catch (_: Exception) {}
                }
            }
        }
    }

    private fun playToneSequence(tones: List<Tone>) {
        if (muted) return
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
