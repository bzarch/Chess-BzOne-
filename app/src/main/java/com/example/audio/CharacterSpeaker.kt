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
import com.example.core.model.VoicePersona
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

enum class SpeakerTarget(val id: String, val labelId: String, val labelEn: String) {
    COMMANDER("commander", "Commander", "Commander"),
    ROBOT("robot", "Robot AI", "AI Robot")
}

enum class CommentaryEvent(val cooldownMs: Long, val priority: Int) {
    INTRO(8_000L, 2),
    OPENING_PHASE(14_000L, 1),
    DEVELOPMENT(10_000L, 1),
    CASTLE(6_000L, 2),
    CAPTURE(4_500L, 1),
    MATERIAL_BALANCE_CHANGED(9_000L, 2),
    CHECK(2_500L, 3),
    CHECK_RESOLVED(5_000L, 1),
    PROMOTION(3_000L, 3),
    ENDGAME_STARTED(12_000L, 2),
    CHECKMATE(1_500L, 4),
    GAME_WON(1_500L, 4),
    GAME_LOST(1_500L, 4),
    DRAW(1_500L, 4)
}

/**
 * Normalizes chess terms and abbreviations into natural spoken Indonesian/English
 * before sending text to the offline Android TextToSpeech engine.
 */
object ChessPronunciationDictionary {
    private val idReplacements = listOf(
        Regex("\\bO-O-O\\b") to "rokade panjang",
        Regex("\\bO-O\\b") to "rokade pendek",
        Regex("\\bBZONE\\b", RegexOption.IGNORE_CASE) to "Bi Zon",
        Regex("\\bTTS\\b") to "te te es",
        Regex("\\bAI\\b") to "ey ay",
        Regex("\\bendgame\\b", RegexOption.IGNORE_CASE) to "permainan akhir",
        Regex("\\bfork\\b", RegexOption.IGNORE_CASE) to "garpu",
        Regex("\\bcheckmate\\b", RegexOption.IGNORE_CASE) to "skakmat",
        Regex("\\bcheck\\b", RegexOption.IGNORE_CASE) to "skak",
        Regex("\\bdraw\\b", RegexOption.IGNORE_CASE) to "remis"
    )
    private val enReplacements = listOf(
        Regex("\\bO-O-O\\b") to "queenside castling",
        Regex("\\bO-O\\b") to "kingside castling",
        Regex("\\bBZONE\\b", RegexOption.IGNORE_CASE) to "B Zone"
    )
    private val algebraicSquare = Regex("\\b([a-h])([1-8])\\b")

    fun normalizeForSpeech(raw: String, isIndonesian: Boolean): String {
        var text = raw.replace(Regex("[*_`#]+"), "").trim()
        val rules = if (isIndonesian) idReplacements else enReplacements
        for ((pattern, replacement) in rules) {
            text = pattern.replace(text, replacement)
        }
        // Give crisp pause around punctuation & square coordinates
        text = algebraicSquare.replace(text) { m -> "${m.groupValues[1].uppercase()} ${m.groupValues[2]}" }
        return text.replace(Regex("\\s{2,}"), " ").trim().take(200)
    }
}

/** Prevents rapid repeated lines or low-priority spam interrupting high-priority events */
class CommentaryGate {
    private val lastSpokenAt = mutableMapOf<CommentaryEvent, Long>()
    private val recentLines = ArrayDeque<String>()

    fun allow(event: CommentaryEvent, line: String, nowMs: Long): Boolean {
        val last = lastSpokenAt[event]
        if (last != null && nowMs - last < event.cooldownMs) return false
        if (event.priority < 4 && recentLines.contains(line)) return false
        lastSpokenAt[event] = nowMs
        recentLines.addLast(line)
        while (recentLines.size > 4) recentLines.removeFirst()
        return true
    }

    fun reset() {
        lastSpokenAt.clear()
        recentLines.clear()
    }
}

fun shouldSpeakEvent(event: CommentaryEvent, frequency: CommentaryFrequency): Boolean = when (frequency) {
    CommentaryFrequency.MINIMAL -> event == CommentaryEvent.CHECK ||
        event == CommentaryEvent.CHECKMATE ||
        event == CommentaryEvent.GAME_WON ||
        event == CommentaryEvent.GAME_LOST ||
        event == CommentaryEvent.DRAW
    CommentaryFrequency.NORMAL -> event != CommentaryEvent.CAPTURE &&
        event != CommentaryEvent.DEVELOPMENT &&
        event != CommentaryEvent.CHECK_RESOLVED &&
        event != CommentaryEvent.OPENING_PHASE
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
    ),
    CommentaryEvent.OPENING_PHASE to listOf(
        "Fase pembukaan berjalan terukur. Perebutan pusat papan dimulai.",
        "Kedua pemain menyusun struktur pembukaan dengan hati-hati."
    ),
    CommentaryEvent.CHECK_RESOLVED to listOf(
        "Ancaman skak berhasil diatasi.",
        "Raja kembali berada di posisi aman."
    ),
    CommentaryEvent.MATERIAL_BALANCE_CHANGED to listOf(
        "Keseimbangan materi berubah, tempo pertandingan meningkat.",
        "Keunggulan materi kini mulai terlihat di papan."
    ),
    CommentaryEvent.ENDGAME_STARTED to listOf(
        "Memasuki permainan akhir. Setiap tempo pion menjadi krusial.",
        "Fase akhir dimulai. Aktivitas raja akan menentukan hasil."
    ),
    CommentaryEvent.GAME_WON to listOf(
        "Selamat, Commander meraih kemenangan yang solid.",
        "Hasil gemilang. Strategi Anda berjalan tepat."
    ),
    CommentaryEvent.GAME_LOST to listOf(
        "Pertandingan yang ketat. Mari evaluasi langkah untuk laga berikutnya.",
        "Lawan bermain tajam hari ini. Tetap semangat untuk tanding ulang."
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
    CommentaryEvent.DRAW to listOf("The match ends in a draw."),
    CommentaryEvent.OPENING_PHASE to listOf("The opening phase is underway. Both sides contest the center."),
    CommentaryEvent.CHECK_RESOLVED to listOf("The check has been neutralized."),
    CommentaryEvent.MATERIAL_BALANCE_CHANGED to listOf("Material balance shifts as tension rises."),
    CommentaryEvent.ENDGAME_STARTED to listOf("We have entered the endgame. King activity is critical now."),
    CommentaryEvent.GAME_WON to listOf("Congratulations, Commander. A well-earned victory."),
    CommentaryEvent.GAME_LOST to listOf("Tough match. Let us review the key moments and go again.")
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
    ),
    CommentaryEvent.OPENING_PHASE to listOf(
        "Baru mulai nih, santai tapi tetap rebut tengah papan.",
        "Pembukaan jalan terus, jangan kasih kendor."
    ),
    CommentaryEvent.CHECK_RESOLVED to listOf(
        "Aman, skak sudah lepas.",
        "Mantap, raja selamat lagi."
    ),
    CommentaryEvent.MATERIAL_BALANCE_CHANGED to listOf(
        "Wah beda materi mulai kerasa nih.",
        "Keunggulan tipis, jangan sampai blunder."
    ),
    CommentaryEvent.ENDGAME_STARTED to listOf(
        "Masuk permainan akhir nih! Pion kecil bisa jadi pahlawan.",
        "Akhir laga makin tegang, raja ikut maju."
    ),
    CommentaryEvent.GAME_WON to listOf(
        "Menang telak! Ngopi santai dulu buat selebrasi.",
        "Mantap banget Commander, skor diamankan!"
    ),
    CommentaryEvent.GAME_LOST to listOf(
        "Kalah tipis nih. Yuk balas di ronde berikutnya!",
        "Lawan lagi on fire. Istirahat sebentar lalu rematch."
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
    CommentaryEvent.DRAW to listOf("Hard-fought draw. Run it back?"),
    CommentaryEvent.OPENING_PHASE to listOf("Opening phase looks solid so far."),
    CommentaryEvent.CHECK_RESOLVED to listOf("Escaped the check cleanly."),
    CommentaryEvent.MATERIAL_BALANCE_CHANGED to listOf("Material balance just tilted."),
    CommentaryEvent.ENDGAME_STARTED to listOf("Endgame time! Every pawn counts now."),
    CommentaryEvent.GAME_WON to listOf("Awesome win, Commander!"),
    CommentaryEvent.GAME_LOST to listOf("Tough break. Ready for a rematch?")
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

private val personalityIdLines: Map<String, Map<CommentaryEvent, List<String>>> = mapOf(
    "aggressive" to mapOf(
        CommentaryEvent.INTRO to listOf("Ayo kita lihat seberapa kuat pertahananmu hari ini.", "Siap? Aku nggak bakal kasih napas panjang."),
        CommentaryEvent.CHECK to listOf("Skak! Ayo gerak, jangan ragu.", "Tekanan naik! Rajamu mulai terpojok."),
        CommentaryEvent.CAPTURE to listOf("Satu celah cukup buatku maju.", "Lumayan, ini membuka jalur serang."),
        CommentaryEvent.ENDGAME_STARTED to listOf("Masuk babak akhir, waktunya tuntaskan."),
        CommentaryEvent.GAME_WON to listOf("Serangan tadi benar-benar berbuah hasil."),
        CommentaryEvent.GAME_LOST to listOf("Wah, permainanmu berani juga! Aku suka.")
    ),
    "defensive" to mapOf(
        CommentaryEvent.INTRO to listOf("Tenang saja, mari bermain rapi dan sabar.", "Aku siap menjaga setiap petak penting."),
        CommentaryEvent.CHECK to listOf("Skak yang tepat waktu. Tetap tenang ya.", "Hmm, ancaman masuk, tapi pertahananku masih rapat."),
        CommentaryEvent.CAPTURE to listOf("Pertukaran ini membuat posisiku lebih kokoh.", "Aman, struktur tetap terjaga."),
        CommentaryEvent.CHECK_RESOLVED to listOf("Sip, badainya sudah lewat.", "Raja kembali aman di balik benteng."),
        CommentaryEvent.GAME_WON to listOf("Kesabaran memang selalu terbayar."),
        CommentaryEvent.GAME_LOST to listOf("Pertahanan yang bagus dari pihakmu. Salut.")
    ),
    "tactical" to mapOf(
        CommentaryEvent.INTRO to listOf("Hmm, menarik. Aku suka posisi yang penuh kejutan.", "Hati-hati dengan kombinasi tersembunyi ya."),
        CommentaryEvent.CHECK to listOf("Skak! Sebentar, apakah kamu melihat ancaman berikutnya?", "Lihat baik-baik, taktiknya baru mulai."),
        CommentaryEvent.CAPTURE to listOf("Oh! Ada peluang bagus di sana.", "Langkah tajam, mari kita hitung lanjutannya."),
        CommentaryEvent.PROMOTION to listOf("Wah, perubahan drastis di papan!", "Pion kecil itu baru saja mengubah segalanya."),
        CommentaryEvent.GAME_WON to listOf("Taktik kecil tadi menentukan seluruh laga."),
        CommentaryEvent.GAME_LOST to listOf("Hmm, menarik. Aku belum memperkirakan langkah itu.")
    ),
    "positional" to mapOf(
        CommentaryEvent.INTRO to listOf("Mari nikmati permainan strategi yang bersih.", "Pusat papan selalu jadi kunci awal."),
        CommentaryEvent.OPENING_PHASE to listOf("Struktur pembukaan mulai terbentuk dengan rapi.", "Setiap tempo terasa penting di posisi ini."),
        CommentaryEvent.CASTLE to listOf("Rokade tepat waktu. Raja aman, benteng aktif."),
        CommentaryEvent.ENDGAME_STARTED to listOf("Sebentar, aku perlu menghitung ulang permainan akhirnya.", "Pion dan aktivitas raja akan jadi penentu sekarang."),
        CommentaryEvent.GAME_WON to listOf("Rencana jangka panjang berjalan mulus."),
        CommentaryEvent.GAME_LOST to listOf("Posisi buatanmu lebih rapi kali ini. Kerja bagus.")
    )
)

private val personalityEnLines: Map<String, Map<CommentaryEvent, List<String>>> = mapOf(
    "aggressive" to mapOf(
        CommentaryEvent.INTRO to listOf("Let us see how your defense holds up today.", "Ready? I am bringing pressure early."),
        CommentaryEvent.CHECK to listOf("Check! No room to relax now.", "The king is feeling the heat."),
        CommentaryEvent.CAPTURE to listOf("One opening is all it takes."),
        CommentaryEvent.GAME_WON to listOf("Relentless pressure paid off."),
        CommentaryEvent.GAME_LOST to listOf("Bold attack! I respect that game.")
    ),
    "defensive" to mapOf(
        CommentaryEvent.INTRO to listOf("Let us keep it calm, solid, and patient."),
        CommentaryEvent.CHECK to listOf("Sharp check. Staying composed here."),
        CommentaryEvent.CHECK_RESOLVED to listOf("Safe again. Back to the plan."),
        CommentaryEvent.GAME_WON to listOf("Patience wins in the end."),
        CommentaryEvent.GAME_LOST to listOf("Well played. You cracked my fortress.")
    ),
    "tactical" to mapOf(
        CommentaryEvent.INTRO to listOf("Hmm, interesting. I enjoy tricky positions."),
        CommentaryEvent.CHECK to listOf("Check! Did you spot the follow-up?"),
        CommentaryEvent.CAPTURE to listOf("That opens up some sharp lines."),
        CommentaryEvent.GAME_WON to listOf("One small tactic sealed the match."),
        CommentaryEvent.GAME_LOST to listOf("Hmm, interesting. I did not anticipate that move.")
    ),
    "positional" to mapOf(
        CommentaryEvent.INTRO to listOf("Let us enjoy a clean strategic battle."),
        CommentaryEvent.CASTLE to listOf("King tucked away safely. Time to plan."),
        CommentaryEvent.ENDGAME_STARTED to listOf("Hold on, let me recalculate this endgame carefully."),
        CommentaryEvent.GAME_WON to listOf("The long-term plan came together."),
        CommentaryEvent.GAME_LOST to listOf("Your positional control was sharper today.")
    )
)

fun personalityDialogueLine(
    event: CommentaryEvent,
    personalityKey: String,
    isIndonesian: Boolean,
    seedIndex: Int = 0
): String? {
    val norm = personalityKey.lowercase()
    val bucket = when {
        norm.contains("aggr") || norm.contains("titan") -> "aggressive"
        norm.contains("def") || norm.contains("shadow") || norm.contains("guard") -> "defensive"
        norm.contains("tact") || norm.contains("gambit") || norm.contains("anime") -> "tactical"
        else -> "positional"
    }
    val table = if (isIndonesian) personalityIdLines else personalityEnLines
    val pool = table[bucket]?.get(event) ?: return null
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
        val persona: VoicePersona,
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
                            pending.speechRate,
                            pending.persona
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
        speechRate: Float = 0.94f,
        persona: VoicePersona = VoicePersona.PRO_CALM
    ) {
        val clean = ChessPronunciationDictionary.normalizeForSpeech(text, isIndonesian)
        if (clean.isEmpty()) return
        val vol = volume.coerceIn(0f, 1f)
        if (vol < 0.02f) {
            stop()
            return
        }
        val engine = tts ?: return
        val myGen = seq.incrementAndGet()
        if (!ready) {
            pendingSpeak = PendingUtterance(clean, target, isIndonesian, gender, vol, speechRate, persona, myGen)
            return
        }
        try {
            val desired = if (isIndonesian) Locale("id", "ID") else Locale.US
            val avail = engine.setLanguage(desired)
            if (avail == TextToSpeech.LANG_MISSING_DATA || avail == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale.US)
            }
            val baseRate = (speechRate * persona.rateMult).coerceIn(0.6f, 1.4f)
            when (target) {
                SpeakerTarget.COMMANDER -> {
                    val basePitch = if (gender == CharacterGender.FEMALE) 1.12f else 0.94f
                    engine.setPitch((basePitch * persona.pitchMult).coerceIn(0.65f, 1.45f))
                    engine.setSpeechRate((if (gender == CharacterGender.FEMALE) baseRate * 1.02f else baseRate).coerceIn(0.6f, 1.4f))
                }
                SpeakerTarget.ROBOT -> {
                    val basePitch = if (gender == CharacterGender.FEMALE) 1.06f else 0.78f
                    engine.setPitch((basePitch * persona.pitchMult).coerceIn(0.6f, 1.4f))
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
