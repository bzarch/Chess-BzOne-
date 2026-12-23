package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import com.example.core.model.CharacterGender
import com.example.core.model.CommentatorStyle
import java.util.Locale

enum class SpeakerTarget(val id: String, val labelId: String, val labelEn: String) {
    COMMANDER("commander", "Commander", "Commander"),
    ROBOT("robot", "Robot AI", "AI Robot")
}

enum class CommentaryEvent {
    INTRO, CHECK, CHECKMATE, CAPTURE, CASTLE, DRAW
}

fun commentaryLineFor(
    event: CommentaryEvent,
    style: CommentatorStyle,
    isIndonesian: Boolean
): String? {
    if (style == CommentatorStyle.OFF) return null
    return when (style) {
        CommentatorStyle.OFF -> null
        CommentatorStyle.FORMAL -> when (event) {
            CommentaryEvent.INTRO -> if (isIndonesian) "Selamat datang di arena catur. Selamat bertanding dan jaga sportivitas." else "Welcome to the chess arena. Good luck and play fair."
            CommentaryEvent.CHECK -> if (isIndonesian) "Skak! Raja dalam ancaman." else "Check! The king is under attack."
            CommentaryEvent.CHECKMATE -> if (isIndonesian) "Skakmat! Pertandingan yang sangat brilian." else "Checkmate! A brilliant match."
            CommentaryEvent.CAPTURE -> if (isIndonesian) "Tangkapan taktis yang solid." else "A solid tactical capture."
            CommentaryEvent.CASTLE -> if (isIndonesian) "Rokade dilakukan untuk mengamankan raja." else "Castling secures the king."
            CommentaryEvent.DRAW -> if (isIndonesian) "Pertandingan berakhir imbang." else "The match ends in a draw."
        }
        CommentatorStyle.TONGKRONGAN -> when (event) {
            CommentaryEvent.INTRO -> if (isIndonesian) "Gas main santai! Ngopi dulu, gorengan siap, salaman dulu bre!" else "Let's chill and play! Coffee's hot, snacks are ready, shake hands!"
            CommentaryEvent.CHECK -> if (isIndonesian) "Waduh skak bro! Raja lu ketar-ketir tuh, ati-ati!" else "Whoa check! Your king is sweating bullets!"
            CommentaryEvent.CHECKMATE -> if (isIndonesian) "Skakmat! Gila sih langkahnya, pesen es teh dulu lah!" else "Checkmate! Savage combo, time for iced tea!"
            CommentaryEvent.CAPTURE -> if (isIndonesian) "Sikat! Bidaknya langsung disapu bersih nih!" else "Yoink! Swept that piece clean off the board!"
            CommentaryEvent.CASTLE -> if (isIndonesian) "Mantap, raja langsung ngumpet di balik benteng!" else "Smart move, tucking the king behind the rook!"
            CommentaryEvent.DRAW -> if (isIndonesian) "Seri bre! Rematch lah, belum puas nih!" else "Draw! Run it back, we're not done yet!"
        }
    }
}

/**
 * Offline Android TextToSpeech manager giving distinct vocal profiles
 * to the 3D Commander and AI Robot opponent.
 */
class CharacterSpeaker(context: Context) {
    private var tts: TextToSpeech? = null
    @Volatile private var ready = false
    private var pendingSpeak: PendingUtterance? = null

    private data class PendingUtterance(
        val text: String,
        val target: SpeakerTarget,
        val isIndonesian: Boolean,
        val gender: CharacterGender
    )

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                ready = status == TextToSpeech.SUCCESS
                if (ready) {
                    val pending = pendingSpeak
                    pendingSpeak = null
                    if (pending != null) {
                        speak(pending.text, pending.target, pending.isIndonesian, pending.gender)
                    }
                }
            }
        } catch (_: Exception) {
            ready = false
        }
    }

    fun speak(
        text: String,
        target: SpeakerTarget,
        isIndonesian: Boolean,
        gender: CharacterGender = CharacterGender.MALE
    ) {
        val clean = text.trim().take(200)
        if (clean.isEmpty()) return
        val engine = tts ?: return
        if (!ready) {
            pendingSpeak = PendingUtterance(clean, target, isIndonesian, gender)
            return
        }
        try {
            val desired = if (isIndonesian) Locale("id", "ID") else Locale.US
            val avail = engine.setLanguage(desired)
            if (avail == TextToSpeech.LANG_MISSING_DATA || avail == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale.US)
            }
            when (target) {
                SpeakerTarget.COMMANDER -> {
                    engine.setPitch(if (gender == CharacterGender.FEMALE) 1.18f else 0.92f)
                    engine.setSpeechRate(if (gender == CharacterGender.FEMALE) 1.04f else 0.99f)
                }
                SpeakerTarget.ROBOT -> {
                    engine.setPitch(if (gender == CharacterGender.FEMALE) 1.12f else 0.72f)
                    engine.setSpeechRate(if (gender == CharacterGender.FEMALE) 0.98f else 0.92f)
                }
            }
            engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "bzone_${target.id}_${System.nanoTime()}")
        } catch (_: Exception) {
            // Gracefully ignore missing TTS voices on headless/custom ROMs
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        } finally {
            tts = null
            ready = false
        }
    }
}
