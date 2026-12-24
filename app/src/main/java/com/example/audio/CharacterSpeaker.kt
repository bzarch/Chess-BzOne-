package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.core.model.CharacterGender
import com.example.core.model.CommentatorStyle
import com.example.core.model.CommentaryFrequency
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

enum class SpeakerTarget(val id: String, val labelId: String, val labelEn: String) {
    COMMANDER("commander", "Commander", "Commander"),
    ROBOT("robot", "Robot AI", "AI Robot")
}

enum class CommentaryEvent {
    INTRO, CHECK, CHECKMATE, CAPTURE, CASTLE, PROMOTION, DEVELOPMENT, DRAW
}

fun shouldSpeakEvent(event: CommentaryEvent, frequency: CommentaryFrequency): Boolean = when (frequency) {
    CommentaryFrequency.MINIMAL -> event == CommentaryEvent.CHECK ||
        event == CommentaryEvent.CHECKMATE ||
        event == CommentaryEvent.DRAW
    CommentaryFrequency.NORMAL -> event != CommentaryEvent.CAPTURE && event != CommentaryEvent.DEVELOPMENT
    CommentaryFrequency.DETAIL -> true
}

private val formalIdLines: Map<CommentaryEvent, List<String>> = mapOf(
    CommentaryEvent.INTRO to listOf(
        "Selamat datang di arena catur. Selamat bertanding dan jaga sportivitas.",
        "Pertandingan dimulai. Semoga langkah terbaik menang."
    ),
    CommentaryEvent.CHECK to listOf(
        "Skak! Raja dalam ancaman.",
        "Perhatian, raja sedang diserang."
    ),
    CommentaryEvent.CHECKMATE to listOf(
        "Skakmat! Pertandingan yang sangat brilian.",
        "Permainan berakhir dengan skakmat."
    ),
    CommentaryEvent.CAPTURE to listOf(
        "Tangkapan taktis yang solid.",
        "Satu bidak berhasil diamankan."
    ),
    CommentaryEvent.CASTLE to listOf(
        "Rokade dilakukan untuk mengamankan raja.",
        "Posisi raja diperkuat lewat rokade."
    ),
    CommentaryEvent.PROMOTION to listOf(
        "Promosi bidak! Posisi berubah drastis.",
        "Bidak berhasil promosi di baris akhir."
    ),
    CommentaryEvent.DEVELOPMENT to listOf(
        "Pengembangan bidak yang rapi menuju pusat.",
        "Langkah pembukaan menjaga kendali tengah papan."
    ),
    CommentaryEvent.DRAW to listOf(
        "Pertandingan berakhir imbang.",
        "Kedua pihak sepakat hasil remis."
    )
)

private val formalEnLines: Map<CommentaryEvent, List<String>> = mapOf(
    CommentaryEvent.INTRO to listOf("Welcome to the chess arena. Good luck and play fair."),
    CommentaryEvent.CHECK to listOf("Check! The king is under attack.", "Watch out, that is check."),
    CommentaryEvent.CHECKMATE to listOf("Checkmate! A brilliant finish."),
    CommentaryEvent.CAPTURE to listOf("A solid tactical capture.", "Material traded cleanly."),
    CommentaryEvent.CASTLE to listOf("Castling secures the king."),
    CommentaryEvent.PROMOTION to listOf("Pawn promotion! The balance shifts."),
    CommentaryEvent.DEVELOPMENT to listOf("Clean development toward the center."),
    CommentaryEvent.DRAW to listOf("The match ends in a draw.")
)

private val casualIdLines: Map<CommentaryEvent, List<String>> = mapOf(
    CommentaryEvent.INTRO to listOf(
        "Gas main santai. Ngopi dulu, gorengan siap, salam sportivitas.",
        "Ayo mulai pertandingan santai tapi tajam."
    ),
    CommentaryEvent.CHECK to listOf(
        "Waduh skak bro! Raja lagi kepepet nih.",
        "Skak! Hati-hati, pertahanan raja mulai goyang.",
        "Awas skak! Jangan sampai salah langkah."
    ),
    CommentaryEvent.CHECKMATE to listOf(
        "Skakmat! Mantap banget kombinasi akhirnya.",
        "Game selesai, skakmat telak! Waktunya minum es teh."
    ),
    CommentaryEvent.CAPTURE to listOf(
        "Sikat! Bidaknya langsung diamankan.",
        "Lumayan tuh, dapet tangkapan bersih.",
        "Bidak lawan disapu pelan-pelan."
    ),
    CommentaryEvent.CASTLE to listOf(
        "Mantap, raja langsung ngumpet di balik benteng.",
        "Rokade aman, sekarang tinggal atur serangan."
    ),
    CommentaryEvent.PROMOTION to listOf(
        "Wih promosi! Bidaknya naik pangkat jadi ancaman besar.",
        "Mantap, pion berhasil tembus sampai ujung."
    ),
    CommentaryEvent.DEVELOPMENT to listOf(
        "Pembukaan rapi nih, mulai kuasai tengah papan.",
        "Bidak mulai turun ke lapangan, seru nih."
    ),
    CommentaryEvent.DRAW to listOf(
        "Seri nih! Gimana, lanjut rematch?",
        "Imbang ketat, dua-duanya kuat."
    )
)

private val casualEnLines: Map<CommentaryEvent, List<String>> = mapOf(
    CommentaryEvent.INTRO to listOf("Let's chill and play. Good luck!"),
    CommentaryEvent.CHECK to listOf("Whoa, check! Keep that king safe.", "Check! Pressure is rising."),
    CommentaryEvent.CHECKMATE to listOf("Checkmate! Clean finish."),
    CommentaryEvent.CAPTURE to listOf("Nice snatch, piece off the board.", "Sharp capture right there."),
    CommentaryEvent.CASTLE to listOf("Smart move, tucking the king behind the rook."),
    CommentaryEvent.PROMOTION to listOf("Promotion! Big upgrade on the board."),
    CommentaryEvent.DEVELOPMENT to listOf("Smooth opening development."),
    CommentaryEvent.DRAW to listOf("Hard-fought draw. Run it back?")
)

fun commentaryLineFor(
    event: CommentaryEvent,
    style: CommentatorStyle,
    isIndonesian: Boolean,
    frequency: CommentaryFrequency = CommentaryFrequency.NORMAL,
    seedIndex: Int = 0
): String? {
    if (style == CommentatorStyle.OFF) return null
    if (!shouldSpeakEvent(event, frequency)) return null
    val pool = when (style) {
        CommentatorStyle.OFF -> return null
        CommentatorStyle.FORMAL -> if (isIndonesian) formalIdLines[event] else formalEnLines[event]
        CommentatorStyle.TONGKRONGAN -> if (isIndonesian) casualIdLines[event] else casualEnLines[event]
    } ?: return null
    if (pool.isEmpty()) return null
    return pool[(seedIndex and 0x7FFFFFFF) % pool.size]
}

/**
 * Hardened Android TextToSpeech manager with:
 * - Distinct gender-tuned vocal profiles for Commander & AI Robot
 * - Separate volume & speech rate controls
 * - AudioFocus transient ducking & clean stop/release
 * - Generation counter to prevent stale utterances playing after new moves/navigation
 * - Honest availability state so UI can show a fallback if TTS voice data is missing
 */
class CharacterSpeaker(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private var focusRequest: AudioFocusRequest? = null
    private var tts: TextToSpeech? = null
    private val seq = AtomicInteger(0)
    @Volatile private var ready = false
    @Volatile var unavailableReason: String? = null
        private set
    @Volatile var isSpeakingNow: Boolean = false
        private set
    private var pendingSpeak: PendingUtterance? = null
    private var lastLine: String? = null

    private data class PendingUtterance(
        val text: String,
        val target: SpeakerTarget,
        val isIndonesian: Boolean,
        val gender: CharacterGender,
        val volume: Float,
        val speechRate: Float,
        val gen: Int
    )

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ready = true
                    unavailableReason = null
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            isSpeakingNow = true
                        }
                        override fun onDone(utteranceId: String?) {
                            isSpeakingNow = false
                            abandonDuckFocus()
                        }
                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            isSpeakingNow = false
                            abandonDuckFocus()
                        }
                        override fun onStop(utteranceId: String?, interrupted: Boolean) {
                            isSpeakingNow = false
                            abandonDuckFocus()
                        }
                    })
                    val pending = pendingSpeak
                    pendingSpeak = null
                    if (pending != null && pending.gen == seq.get()) {
                        speak(
                            pending.text,
                            pending.target,
                            pending.isIndonesian,
                            pending.gender,
                            pending.volume,
                            pending.speechRate
                        )
                    }
                } else {
                    ready = false
                    unavailableReason = "TTS engine unavailable on this device"
                }
            }
        } catch (_: Exception) {
            ready = false
            unavailableReason = "TTS initialization failed"
        }
    }

    private fun requestDuckFocus() {
        val am = audioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setOnAudioFocusChangeListener { change ->
                        if (change == AudioManager.AUDIOFOCUS_LOSS) stop()
                    }
                    .build().also { focusRequest = it }
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            }
        } catch (_: Exception) {
        }
    }

    private fun abandonDuckFocus() {
        val am = audioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(null)
            }
        } catch (_: Exception) {
        }
    }

    fun isAvailable(): Boolean = ready

    fun speak(
        text: String,
        target: SpeakerTarget,
        isIndonesian: Boolean,
        gender: CharacterGender = CharacterGender.MALE,
        volume: Float = 0.85f,
        speechRate: Float = 0.94f
    ) {
        val clean = text.replace(Regex("[*_`#]+"), "").trim().take(180)
        if (clean.isEmpty()) return
        val vol = volume.coerceIn(0f, 1f)
        if (vol < 0.02f) {
            stop()
            return
        }
        val engine = tts ?: return
        val myGen = seq.incrementAndGet()
        if (!ready) {
            pendingSpeak = PendingUtterance(clean, target, isIndonesian, gender, vol, speechRate, myGen)
            return
        }
        try {
            val desired = if (isIndonesian) Locale("id", "ID") else Locale.US
            val avail = engine.setLanguage(desired)
            if (avail == TextToSpeech.LANG_MISSING_DATA || avail == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale.US)
            }
            val baseRate = speechRate.coerceIn(0.6f, 1.4f)
            when (target) {
                SpeakerTarget.COMMANDER -> {
                    engine.setPitch(if (gender == CharacterGender.FEMALE) 1.12f else 0.94f)
                    engine.setSpeechRate((if (gender == CharacterGender.FEMALE) baseRate * 1.02f else baseRate).coerceIn(0.6f, 1.4f))
                }
                SpeakerTarget.ROBOT -> {
                    engine.setPitch(if (gender == CharacterGender.FEMALE) 1.06f else 0.78f)
                    engine.setSpeechRate((baseRate * 0.95f).coerceIn(0.6f, 1.4f))
                }
            }
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, vol)
            }
            requestDuckFocus()
            lastLine = clean
            engine.speak(clean, TextToSpeech.QUEUE_FLUSH, params, "bzone_${target.id}_$myGen")
        } catch (_: Exception) {
            isSpeakingNow = false
            abandonDuckFocus()
        }
    }

    fun stop() {
        seq.incrementAndGet()
        pendingSpeak = null
        isSpeakingNow = false
        try {
            tts?.stop()
        } catch (_: Exception) {
        } finally {
            abandonDuckFocus()
        }
    }

    fun shutdown() {
        seq.incrementAndGet()
        pendingSpeak = null
        isSpeakingNow = false
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        } finally {
            tts = null
            ready = false
            abandonDuckFocus()
        }
    }
}
