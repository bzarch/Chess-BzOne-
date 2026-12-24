package com.example.story

import com.example.core.model.AiDifficulty
import com.example.core.model.AiPersonality
import com.example.core.model.CharacterEmote
import com.example.core.model.CommanderSkin
import com.example.core.model.PieceColor
import com.example.core.model.RobotSkin
import com.example.core.model.StageEnvironment
import com.example.core.model.TimeOfDay
import com.example.core.model.WeatherMode

enum class GalleryRole { COMMANDER, ROBOT }

data class StoryChapter(
    val id: String,
    val number: Int,
    val titleId: String,
    val titleEn: String,
    val rivalName: String,
    val role: GalleryRole,
    val commanderSkin: CommanderSkin?,
    val robotSkin: RobotSkin?,
    val venue: StageEnvironment,
    val timeOfDay: TimeOfDay,
    val weather: WeatherMode,
    val difficulty: AiDifficulty,
    val personality: AiPersonality,
    val playerSide: PieceColor,
    val timeSec: Int,
    val incSec: Int,
    val introId: String,
    val introEn: String,
    val winLineId: String,
    val winLineEn: String,
    val loseLineId: String,
    val loseLineEn: String,
    val drawLineId: String,
    val drawLineEn: String,
    val xpReward: Int,
    val bondReward: Int,
    val rivalEmote: CharacterEmote
)

data class CharacterGalleryEntry(
    val id: String,
    val name: String,
    val role: GalleryRole,
    val commanderSkin: CommanderSkin? = null,
    val robotSkin: RobotSkin? = null,
    val favoriteVenue: StageEnvironment,
    val defaultDifficulty: AiDifficulty,
    val personality: AiPersonality,
    val bioId: String,
    val bioEn: String,
    val quoteId: String,
    val quoteEn: String,
    val signatureEmote: CharacterEmote
)

data class BondProgress(
    val level: Int,
    val xp: Int,
    val xpIntoLevel: Int,
    val xpForNext: Int,
    val fraction: Float,
    val titleId: String,
    val titleEn: String
)

object StoryModeCatalog {

    val CHAPTERS: List<StoryChapter> = listOf(
        StoryChapter(
            id = "ch_01_warkop",
            number = 1,
            titleId = "Bab 1: Kopi & Langkah Pertama",
            titleEn = "Ch. 1: Coffee & First Moves",
            rivalName = "Kang Warkop",
            role = GalleryRole.COMMANDER,
            commanderSkin = CommanderSkin.KANG_WARKOP,
            robotSkin = null,
            venue = StageEnvironment.WARKOP_INDO,
            timeOfDay = TimeOfDay.SUNSET,
            weather = WeatherMode.CLEAR,
            difficulty = AiDifficulty.EASY,
            personality = AiPersonality.BALANCED,
            playerSide = PieceColor.WHITE,
            timeSec = 600,
            incSec = 5,
            introId = "Silakan duduk, kopinya masih hangat! Mari pemanasan satu babak santai di warkop.",
            introEn = "Have a seat, the coffee is hot! Let's enjoy a relaxed warm-up match at the warkop.",
            winLineId = "Mantap sekali! Permainanmu rapi dan tenang. Babak berikutnya siap menanti.",
            winLineEn = "Nicely played! Your game is calm and clean. The next chapter awaits you.",
            loseLineId = "Hehe, santai saja! Di warkop kalah itu biasa — seruput dulu lalu coba lagi.",
            loseLineEn = "No worries! Take a sip of coffee and try again whenever you're ready.",
            drawLineId = "Imbang yang asyik! Pertahanan kita sama-sama rapat hari ini.",
            drawLineEn = "A fun draw! Both of our defenses held firm today.",
            xpReward = 80,
            bondReward = 40,
            rivalEmote = CharacterEmote.DRINK_COFFEE
        ),
        StoryChapter(
            id = "ch_02_kampung",
            number = 2,
            titleId = "Bab 2: Duel Gang Kampung",
            titleEn = "Ch. 2: Alleyway Duel",
            rivalName = "Abang Ojol",
            role = GalleryRole.COMMANDER,
            commanderSkin = CommanderSkin.ABANG_OJOL,
            robotSkin = null,
            venue = StageEnvironment.JALAN_KAMPUNG,
            timeOfDay = TimeOfDay.SUNSET,
            weather = WeatherMode.FIREFLIES,
            difficulty = AiDifficulty.EASY,
            personality = AiPersonality.AGGRESSIVE,
            playerSide = PieceColor.WHITE,
            timeSec = 300,
            incSec = 3,
            introId = "Orderan lagi sepi nih, gas main cepat sebelum hujan turun!",
            introEn = "Orders are quiet right now—let's play a quick match before it rains!",
            winLineId = "Waduh, kena salip di tikungan terakhir! Keren banget taktikmu.",
            winLineEn = "Whoa, overtaken on the final turn! Awesome tactics.",
            loseLineId = "Jalanan padat tetap aku tembus! Rematch yuk, tadi cuma pemanasan.",
            loseLineEn = "Even through traffic I find the lane! Ready for a rematch?",
            drawLineId = "Seri tipis! Sama-sama ngebut tapi rapi sampai akhir.",
            drawLineEn = "Close draw! Fast and tidy right to the end.",
            xpReward = 95,
            bondReward = 45,
            rivalEmote = CharacterEmote.ARMS_CROSSED
        ),
        StoryChapter(
            id = "ch_03_sakura",
            number = 3,
            titleId = "Bab 3: Angin Kuil Sakura",
            titleEn = "Ch. 3: Sakura Shrine Breeze",
            rivalName = "Miko Kuil",
            role = GalleryRole.COMMANDER,
            commanderSkin = CommanderSkin.ANIME_MIKO_SHRINE,
            robotSkin = null,
            venue = StageEnvironment.KUIL_SHIBUYA,
            timeOfDay = TimeOfDay.MORNING,
            weather = WeatherMode.SAKURA,
            difficulty = AiDifficulty.MEDIUM,
            personality = AiPersonality.DEFENSIVE,
            playerSide = PieceColor.BLACK,
            timeSec = 600,
            incSec = 5,
            introId = "Kelopak sakura jatuh tanpa tergesa. Tunjukkan ketenanganmu memegang bidak Hitam.",
            introEn = "Sakura petals fall without haste. Show your composure with the Black pieces.",
            winLineId = "Hati dan pikirmu selaras. Kuil ini menghormati kemenanganmu.",
            winLineEn = "Your heart and mind moved as one. The shrine honors your victory.",
            loseLineId = "Langkahmu sedikit terburu-buru. Tenangkan napas, baca papan dari dasar.",
            loseLineEn = "Your moves rushed slightly. Breathe calmly and read the board from the ground up.",
            drawLineId = "Keseimbangan sempurna di bawah bunga sakura.",
            drawLineEn = "Perfect harmony beneath the cherry blossoms.",
            xpReward = 115,
            bondReward = 55,
            rivalEmote = CharacterEmote.WAVE
        ),
        StoryChapter(
            id = "ch_04_keraton",
            number = 4,
            titleId = "Bab 4: Pelajaran Keraton",
            titleEn = "Ch. 4: Royal Palace Lesson",
            rivalName = "Sultan Batik",
            role = GalleryRole.COMMANDER,
            commanderSkin = CommanderSkin.BATIK_SULTAN,
            robotSkin = null,
            venue = StageEnvironment.KERATON_JAWA,
            timeOfDay = TimeOfDay.SUNSET,
            weather = WeatherMode.CLEAR,
            difficulty = AiDifficulty.MEDIUM,
            personality = AiPersonality.POSITIONAL,
            playerSide = PieceColor.WHITE,
            timeSec = 600,
            incSec = 10,
            introId = "Catur adalah seni merangkai ruang dan kesabaran. Mari bertanding secara terhormat.",
            introEn = "Chess is the art of space and patience. Let us play with honor.",
            winLineId = "Strategi yang luhur. Engkau pantas melanjutkan perjalanan ke tingkat lebih tinggi.",
            winLineEn = "A noble strategy. You are ready to advance to stronger challengers.",
            loseLineId = "Pusat papan adalah kunci istana. Perkuat fondasi pembukaanmu.",
            loseLineEn = "The center is the key to the palace. Strengthen your opening foundation.",
            drawLineId = "Sungguh pertemuan yang seimbang dan penuh respek.",
            drawLineEn = "A balanced and respectful contest.",
            xpReward = 130,
            bondReward = 60,
            rivalEmote = CharacterEmote.DRINK_TEA
        ),
        StoryChapter(
            id = "ch_05_angkringan",
            number = 5,
            titleId = "Bab 5: Strategi Angkringan",
            titleEn = "Ch. 5: Midnight Stall Tactics",
            rivalName = "Warkop Bot",
            role = GalleryRole.ROBOT,
            commanderSkin = null,
            robotSkin = RobotSkin.WARKOP_BOT,
            venue = StageEnvironment.ANGKRINGAN_MALAM,
            timeOfDay = TimeOfDay.NIGHT,
            weather = WeatherMode.FIREFLIES,
            difficulty = AiDifficulty.MEDIUM,
            personality = AiPersonality.TACTICAL,
            playerSide = PieceColor.WHITE,
            timeSec = 300,
            incSec = 3,
            introId = "Bip-bop! Teh hangat terdeteksi. Memulai mode taktik kilat di angkringan malam.",
            introEn = "Beep-boop! Hot tea detected. Starting midnight tactical mode at the street stall.",
            winLineId = "Analisis selesai: kamu menemukan celah taktis lebih cepat dari sensor ku!",
            winLineEn = "Analysis complete: you spotted the tactic faster than my sensors!",
            loseLineId = "Hehe, sirkuitku masih tajam malam ini! Jangan biarkan bidakmu menggantung.",
            loseLineEn = "My circuits stayed sharp tonight! Watch out for hanging pieces.",
            drawLineId = "Evaluasi 0.00! Sinyal kita imbang sempurna.",
            drawLineEn = "Evaluation 0.00! Our signals matched evenly.",
            xpReward = 145,
            bondReward = 65,
            rivalEmote = CharacterEmote.THINKING
        ),
        StoryChapter(
            id = "ch_06_rooftop",
            number = 6,
            titleId = "Bab 6: Bayangan Rooftop",
            titleEn = "Ch. 6: Rooftop Shadows",
            rivalName = "Shinobi Droid",
            role = GalleryRole.ROBOT,
            commanderSkin = null,
            robotSkin = RobotSkin.SHINOBI_DROID,
            venue = StageEnvironment.ROOFTOP_MALAM,
            timeOfDay = TimeOfDay.NIGHT,
            weather = WeatherMode.RAIN,
            difficulty = AiDifficulty.HARD,
            personality = AiPersonality.AGGRESSIVE,
            playerSide = PieceColor.BLACK,
            timeSec = 300,
            incSec = 2,
            introId = "Dalam hujan dan kilat, satu kesalahan kecil langsung fatal. Fokus penuh!",
            introEn = "In rain and lightning, one small slip is fatal. Stay completely focused!",
            winLineId = "Refleksmu menembus bayanganku. Benar-benar lawan tangguh.",
            winLineEn = "Your reflexes cut right through my shadows. Truly formidable.",
            loseLineId = "Serangan mendadak berhasil. Perhatikan keamanan rajamu lebih awal.",
            loseLineEn = "The ambush landed. Protect your king earlier next time.",
            drawLineId = "Tak ada celah yang bisa kutembus. Hasil imbang yang keren.",
            drawLineEn = "No opening left to strike. Respectable draw.",
            xpReward = 175,
            bondReward = 75,
            rivalEmote = CharacterEmote.ANIME_POSE
        ),
        StoryChapter(
            id = "ch_07_cyber",
            number = 7,
            titleId = "Bab 7: Ujian Cyber Arena",
            titleEn = "Ch. 7: Cyber Arena Trial",
            rivalName = "Unit 01",
            role = GalleryRole.ROBOT,
            commanderSkin = null,
            robotSkin = RobotSkin.EVA_UNIT_01,
            venue = StageEnvironment.CYBER_ARENA,
            timeOfDay = TimeOfDay.NIGHT,
            weather = WeatherMode.CLEAR,
            difficulty = AiDifficulty.HARD,
            personality = AiPersonality.TACTICAL,
            playerSide = PieceColor.WHITE,
            timeSec = 300,
            incSec = 3,
            introId = "Sinkronisasi arena 100%. Tunjukkan konsistensi kalkulasimu hingga akhir laga.",
            introEn = "Arena sync at 100%. Prove the consistency of your calculation until the end.",
            winLineId = "Luar biasa. Kamu resmi lolos kualifikasi menuju duel puncak!",
            winLineEn = "Outstanding. You officially qualify for the final showdown!",
            loseLineId = "Kalkulasiku unggul tipis kali ini. Coba ulang dan kurangi blunder.",
            loseLineEn = "My calculation edged ahead this time. Retry and cut down on blunders.",
            drawLineId = "Sinkronisasi seimbang! Siap untuk tantangan berikutnya?",
            drawLineEn = "Balanced synchronization! Ready for another round?",
            xpReward = 200,
            bondReward = 85,
            rivalEmote = CharacterEmote.PLAY_PHONE
        ),
        StoryChapter(
            id = "ch_08_garuda",
            number = 8,
            titleId = "Bab 8: Puncak Garuda Nusantara",
            titleEn = "Ch. 8: Garuda Championship",
            rivalName = "Garuda Mecha",
            role = GalleryRole.ROBOT,
            commanderSkin = null,
            robotSkin = RobotSkin.GARUDA_MECHA,
            venue = StageEnvironment.ISTANA_EMAS,
            timeOfDay = TimeOfDay.AUTO_VENUE,
            weather = WeatherMode.CLEAR,
            difficulty = AiDifficulty.MASTER,
            personality = AiPersonality.POSITIONAL,
            playerSide = PieceColor.WHITE,
            timeSec = 600,
            incSec = 5,
            introId = "Selamat datang di puncak cerita BZONE CHESS. Hadapi strategi terbaik Nusantara!",
            introEn = "Welcome to the pinnacle of BZONE CHESS Story. Face our finest strategic guardian!",
            winLineId = "Selamat, Juara Cerita BZONE! Namamu pantas tercatat di puncak arena.",
            winLineEn = "Congratulations, BZONE Story Champion! Your name belongs at the summit.",
            loseLineId = "Pertarungan yang megah! Asah lagi lewat Analysis & Puzzle lalu kembali ke sini.",
            loseLineEn = "A grand battle! Sharpen up in Analysis & Puzzles and return stronger.",
            drawLineId = "Imbang melawan sang penjaga puncak adalah prestasi luar biasa!",
            drawLineEn = "Drawing against the summit guardian is an incredible feat!",
            xpReward = 300,
            bondReward = 120,
            rivalEmote = CharacterEmote.CELEBRATE
        )
    )

    val GALLERY_ENTRIES: List<CharacterGalleryEntry> = listOf(
        CharacterGalleryEntry(
            id = "cmd_kang_warkop",
            name = "Kang Warkop",
            role = GalleryRole.COMMANDER,
            commanderSkin = CommanderSkin.KANG_WARKOP,
            favoriteVenue = StageEnvironment.WARKOP_INDO,
            defaultDifficulty = AiDifficulty.EASY,
            personality = AiPersonality.BALANCED,
            bioId = "Pemilik warkop ramah yang selalu siap menemani main catur sambil menyeruput kopi hitam.",
            bioEn = "Friendly coffee-stall host always ready for a relaxed chess game over black coffee.",
            quoteId = "Santai dulu, langkah bagus lahir dari pikiran tenang.",
            quoteEn = "Relax first—great moves come from a calm mind.",
            signatureEmote = CharacterEmote.DRINK_COFFEE
        ),
        CharacterGalleryEntry(
            id = "cmd_abang_ojol",
            name = "Abang Ojol",
            role = GalleryRole.COMMANDER,
            commanderSkin = CommanderSkin.ABANG_OJOL,
            favoriteVenue = StageEnvironment.JALAN_KAMPUNG,
            defaultDifficulty = AiDifficulty.EASY,
            personality = AiPersonality.AGGRESSIVE,
            bioId = "Jagoan jalanan yang menyukai tempo cepat dan serangan kilat dari sayap.",
            bioEn = "Street-smart challenger who loves quick tempos and sharp flank attacks.",
            quoteId = "Gas terus sebelum lawan sempat rokade!",
            quoteEn = "Full throttle before they can castle!",
            signatureEmote = CharacterEmote.ARMS_CROSSED
        ),
        CharacterGalleryEntry(
            id = "cmd_sultan_batik",
            name = "Sultan Batik",
            role = GalleryRole.COMMANDER,
            commanderSkin = CommanderSkin.BATIK_SULTAN,
            favoriteVenue = StageEnvironment.KERATON_JAWA,
            defaultDifficulty = AiDifficulty.MEDIUM,
            personality = AiPersonality.POSITIONAL,
            bioId = "Ahli strategi klasik yang mengutamakan penguasaan pusat dan harmoni struktur pion.",
            bioEn = "Classical strategist focused on central control and harmonious pawn structures.",
            quoteId = "Kesabaran mengalahkan ketergesaan.",
            quoteEn = "Patience defeats haste.",
            signatureEmote = CharacterEmote.DRINK_TEA
        ),
        CharacterGalleryEntry(
            id = "cmd_putri_kebaya",
            name = "Putri Kebaya",
            role = GalleryRole.COMMANDER,
            commanderSkin = CommanderSkin.PUTRI_KEBAYA,
            favoriteVenue = StageEnvironment.CANDI_PRAMBANAN,
            defaultDifficulty = AiDifficulty.MEDIUM,
            personality = AiPersonality.DEFENSIVE,
            bioId = "Pemain elegan dengan pertahanan berlapis dan serangan balik yang presisi.",
            bioEn = "Elegant defender known for layered solidity and precise counterstrikes.",
            quoteId = "Benteng yang rapi membuka jalan kemenangan.",
            quoteEn = "A tidy fortress opens the road to victory.",
            signatureEmote = CharacterEmote.WAVE
        ),
        CharacterGalleryEntry(
            id = "cmd_miko",
            name = "Miko Kuil",
            role = GalleryRole.COMMANDER,
            commanderSkin = CommanderSkin.ANIME_MIKO_SHRINE,
            favoriteVenue = StageEnvironment.KUIL_SHIBUYA,
            defaultDifficulty = AiDifficulty.MEDIUM,
            personality = AiPersonality.DEFENSIVE,
            bioId = "Penjaga kuil sakura yang bermain tenang, akurat, dan tahan tekanan.",
            bioEn = "Shrine guardian who plays calmly, accurately, and steadily under pressure.",
            quoteId = "Dengarkan alur papan sebelum melangkah.",
            quoteEn = "Listen to the flow of the board before moving.",
            signatureEmote = CharacterEmote.WAVE
        ),
        CharacterGalleryEntry(
            id = "cmd_shinobi",
            name = "Shinobi Oranye",
            role = GalleryRole.COMMANDER,
            commanderSkin = CommanderSkin.ANIME_SHINOBI,
            favoriteVenue = StageEnvironment.AKIHABARA_STREET,
            defaultDifficulty = AiDifficulty.HARD,
            personality = AiPersonality.TACTICAL,
            bioId = "Pemburu taktik bersemangat tinggi yang tak pernah menyerah meski kalah material.",
            bioEn = "Energetic tactician who never gives up even down material.",
            quoteId = "Aku takkan mundur sebelum skakmat!",
            quoteEn = "I won't step back until checkmate!",
            signatureEmote = CharacterEmote.ANIME_POSE
        ),
        CharacterGalleryEntry(
            id = "bot_warkop",
            name = "Warkop Bot",
            role = GalleryRole.ROBOT,
            robotSkin = RobotSkin.WARKOP_BOT,
            favoriteVenue = StageEnvironment.ANGKRINGAN_MALAM,
            defaultDifficulty = AiDifficulty.MEDIUM,
            personality = AiPersonality.TACTICAL,
            bioId = "Robot asisten tongkrongan yang hobi menguji taktik baris belakang dan garpu kuda.",
            bioEn = "Hangout companion bot that loves testing back-rank mates and knight forks.",
            quoteId = "Kopi siap, sensor taktik aktif!",
            quoteEn = "Coffee ready, tactic sensors online!",
            signatureEmote = CharacterEmote.THINKING
        ),
        CharacterGalleryEntry(
            id = "bot_wayang",
            name = "Wayang Gold",
            role = GalleryRole.ROBOT,
            robotSkin = RobotSkin.WAYANG_GOLD,
            favoriteVenue = StageEnvironment.TERAS_RUMAH,
            defaultDifficulty = AiDifficulty.MEDIUM,
            personality = AiPersonality.POSITIONAL,
            bioId = "Mecha bermotif ukiran klasik yang sangat rapi mengatur transisi ke endgame.",
            bioEn = "Ornate golden mecha that excels at clean transitions into the endgame.",
            quoteId = "Setiap bidak punya perannya di panggung.",
            quoteEn = "Every piece plays its role on the stage.",
            signatureEmote = CharacterEmote.IDLE
        ),
        CharacterGalleryEntry(
            id = "bot_shinobi",
            name = "Shinobi Droid",
            role = GalleryRole.ROBOT,
            robotSkin = RobotSkin.SHINOBI_DROID,
            favoriteVenue = StageEnvironment.ROOFTOP_MALAM,
            defaultDifficulty = AiDifficulty.HARD,
            personality = AiPersonality.AGGRESSIVE,
            bioId = "Unit cepat khusus serangan mendadak, pengorbanan pion, dan tekanan raja.",
            bioEn = "High-speed unit tuned for sudden raids, pawn sacs, and king attacks.",
            quoteId = "Celah satu tempo saja sudah cukup.",
            quoteEn = "A single tempo slip is all I need.",
            signatureEmote = CharacterEmote.ANIME_POSE
        ),
        CharacterGalleryEntry(
            id = "bot_eva",
            name = "Unit 01",
            role = GalleryRole.ROBOT,
            robotSkin = RobotSkin.EVA_UNIT_01,
            favoriteVenue = StageEnvironment.CYBER_ARENA,
            defaultDifficulty = AiDifficulty.HARD,
            personality = AiPersonality.TACTICAL,
            bioId = "AI kompetitif generasi tinggi dengan kalkulasi posisi tajam dan disiplin.",
            bioEn = "High-spec competitive AI with crisp, disciplined tactical calculation.",
            quoteId = "Sinkronisasi maksimum tercapai.",
            quoteEn = "Maximum synchronization achieved.",
            signatureEmote = CharacterEmote.PLAY_PHONE
        ),
        CharacterGalleryEntry(
            id = "bot_garuda",
            name = "Garuda Mecha",
            role = GalleryRole.ROBOT,
            robotSkin = RobotSkin.GARUDA_MECHA,
            favoriteVenue = StageEnvironment.ISTANA_EMAS,
            defaultDifficulty = AiDifficulty.MASTER,
            personality = AiPersonality.POSITIONAL,
            bioId = "Penjaga puncak Nusantara dengan keseimbangan serangan dan pertahanan level master.",
            bioEn = "Summit guardian balancing attack and defense at master level.",
            quoteId = "Buktikan ketangguhanmu di panggung tertinggi!",
            quoteEn = "Prove your strength on the highest stage!",
            signatureEmote = CharacterEmote.CELEBRATE
        ),
        CharacterGalleryEntry(
            id = "bot_kitsune",
            name = "Kitsune Mecha",
            role = GalleryRole.ROBOT,
            robotSkin = RobotSkin.KITSUNE_MECHA,
            favoriteVenue = StageEnvironment.BAMBOO_FOREST,
            defaultDifficulty = AiDifficulty.HARD,
            personality = AiPersonality.DEFENSIVE,
            bioId = "Robot rubah lincah yang mengandalkan manuver tak terduga dan jebakan posisional.",
            bioEn = "Agile fox mecha relying on tricky maneuvers and positional traps.",
            quoteId = "Langkah paling tenang sering kali paling tajam.",
            quoteEn = "The quietest move is often the sharpest.",
            signatureEmote = CharacterEmote.CLAP_APPLAUSE
        )
    )

    fun galleryKeyForChapter(chapter: StoryChapter): String =
        GALLERY_ENTRIES.firstOrNull {
            (chapter.commanderSkin != null && it.commanderSkin == chapter.commanderSkin) ||
                (chapter.robotSkin != null && it.robotSkin == chapter.robotSkin)
        }?.id ?: chapter.id

    fun parseCompletedChapters(csv: String): Set<String> =
        csv.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun encodeCompletedChapters(set: Set<String>): String =
        set.sorted().joinToString(",")

    fun parseBondMap(csv: String): Map<String, Int> {
        if (csv.isBlank()) return emptyMap()
        val out = linkedMapOf<String, Int>()
        csv.split(';').forEach { entry ->
            val parts = entry.split('=')
            if (parts.size == 2) {
                val key = parts[0].trim()
                val value = parts[1].trim().toIntOrNull()
                if (key.isNotEmpty() && value != null && value >= 0) {
                    out[key] = value
                }
            }
        }
        return out
    }

    fun encodeBondMap(map: Map<String, Int>): String =
        map.entries.sortedBy { it.key }.joinToString(";") { "${it.key}=${it.value.coerceAtLeast(0)}" }

    fun bondProgress(xpRaw: Int): BondProgress {
        val xp = xpRaw.coerceAtLeast(0)
        val level = when {
            xp >= 450 -> 5
            xp >= 280 -> 4
            xp >= 160 -> 3
            xp >= 70 -> 2
            else -> 1
        }
        val (floorXp, nextXp, titleId, titleEn) = when (level) {
            1 -> Quad(0, 70, "Kenalan Baru", "New Acquaintance")
            2 -> Quad(70, 160, "Teman Main", "Casual Partner")
            3 -> Quad(160, 280, "Rival Akrab", "Friendly Rival")
            4 -> Quad(280, 450, "Sahabat Strategi", "Strategy Ally")
            else -> Quad(450, 600, "Ikatan Master", "Master Bond")
        }
        val span = (nextXp - floorXp).coerceAtLeast(1)
        val into = (xp - floorXp).coerceAtLeast(0).coerceAtMost(span)
        val frac = if (level == 5) 1f else into.toFloat() / span.toFloat()
        return BondProgress(
            level = level,
            xp = xp,
            xpIntoLevel = into,
            xpForNext = span,
            fraction = frac,
            titleId = titleId,
            titleEn = titleEn
        )
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
