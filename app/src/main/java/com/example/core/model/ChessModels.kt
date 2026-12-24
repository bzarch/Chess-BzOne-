package com.example.core.model

import com.example.core.ui.AppLanguage

enum class PieceColor {
    WHITE, BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(
    val symbol: Char,
    val baseValue: Int,
    val displayNameEn: String,
    val displayNameId: String
) {
    PAWN('P', 100, "Pawn", "Pion"),
    KNIGHT('N', 320, "Knight", "Kuda"),
    BISHOP('B', 330, "Bishop", "Gajah"),
    ROOK('R', 500, "Rook", "Benteng"),
    ARCHBISHOP('A', 650, "Archbishop", "Archbishop"), // B+N (Capablanca)
    CHANCELLOR('C', 750, "Chancellor", "Chancellor"), // R+N (Capablanca)
    QUEEN('Q', 900, "Queen", "Menteri"),
    KING('K', 20000, "King", "Raja");

    fun fenChar(color: PieceColor): Char =
        if (color == PieceColor.WHITE) symbol else symbol.lowercaseChar()

    companion object {
        fun fromChar(c: Char): PieceType? = entries.firstOrNull { it.symbol == c.uppercaseChar() }
    }
}

data class ChessPiece(
    val color: PieceColor,
    val type: PieceType,
    val hasMoved: Boolean = false,
    val isEvolved: Boolean = false,
    val captures: Int = 0,
    val revealed: Boolean = true, // Mystery Chess
    val hiddenAs: PieceType? = null // Mystery Chess disguise
) {
    fun fenChar(): Char = type.fenChar(color)
}

data class Square(val file: Int, val rank: Int) {
    fun toAlgebraic(): String = "${('a' + file)}${rank + 1}"

    companion object {
        fun fromAlgebraic(s: String): Square? {
            if (s.length < 2) return null
            val f = s[0] - 'a'
            val r = s.substring(1).toIntOrNull()?.minus(1) ?: return null
            return if (f in 0..9 && r in 0..7) Square(f, r) else null
        }
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isCapture: Boolean = false,
    val isEnPassant: Boolean = false,
    val isCastleKingSide: Boolean = false,
    val isCastleQueenSide: Boolean = false,
    val isDrop: Boolean = false,
    val dropPiece: PieceType? = null,
    val isSwapPower: Boolean = false,
    val isShieldPower: Boolean = false
) {
    fun toUci(): String = when {
        isDrop && dropPiece != null -> "${dropPiece.symbol}@${to.toAlgebraic()}"
        isShieldPower -> "SHIELD@${to.toAlgebraic()}"
        isSwapPower -> "SWAP:${from.toAlgebraic()}${to.toAlgebraic()}"
        else -> buildString {
            append(from.toAlgebraic())
            append(to.toAlgebraic())
            if (promotion != null) append(promotion.symbol.lowercaseChar())
        }
    }
}

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true,
    val whiteKingFile: Int = 4,
    val blackKingFile: Int = 4,
    val whiteRookKingFile: Int = 7,
    val whiteRookQueenFile: Int = 0,
    val blackRookKingFile: Int = 7,
    val blackRookQueenFile: Int = 0
)

enum class GameCategory(val titleId: String, val titleEn: String) {
    CLASSIC("Catur Klasik", "Classic Chess"),
    VARIANTS("Varian Catur", "Chess Variants"),
    BZONE_ARENA("BZONE Arena", "BZONE Arena"),
    TRAINING("Pelatihan", "Training")
}

enum class GameMode(
    val category: GameCategory,
    val titleId: String,
    val titleEn: String,
    val descId: String,
    val descEn: String,
    val rulesId: String,
    val rulesEn: String,
    val difficultyTag: String,
    val boardWidth: Int = 8,
    val boardHeight: Int = 8,
    val defaultTimeSec: Int = 0,
    val defaultIncrementSec: Int = 0,
    val isLocalPvp: Boolean = false,
    val isAiVsAi: Boolean = false
) {
    STANDARD(
        GameCategory.CLASSIC, "Standard Chess", "Standard Chess",
        "Papan 8×8 dengan seluruh aturan catur klasik lengkap.",
        "8×8 classic board with complete official rules.",
        "Skakmat raja lawan. Mendukung rokade, en passant, promosi, remis 50 langkah, dan pengulangan tiga kali.",
        "Checkmate the opponent king. Supports castling, en passant, promotion, 50-move rule, and threefold repetition.",
        "Classic", defaultTimeSec = 0
    ),
    BLITZ(
        GameCategory.CLASSIC, "Blitz 3+2", "Blitz 3+2",
        "Duel cepat 3 menit dengan bonus +2 detik per langkah.",
        "Fast 3-minute battles with +2s increment per move.",
        "Aturan catur standar dengan batas waktu 3 menit + 2 detik. Jika waktu habis, Anda kalah.",
        "Standard chess rules with a 3-minute clock and 2s increment per move.",
        "Fast", defaultTimeSec = 180, defaultIncrementSec = 2
    ),
    RAPID(
        GameCategory.CLASSIC, "Rapid 10+0", "Rapid 10+0",
        "Permainan taktis 10 menit untuk strategi mendalam.",
        "10-minute tactical games for deeper calculation.",
        "Aturan catur standar dengan batas waktu 10 menit per pemain.",
        "Standard chess rules with 10 minutes per side.",
        "Balanced", defaultTimeSec = 600, defaultIncrementSec = 0
    ),
    LOCAL_MULTIPLAYER(
        GameCategory.CLASSIC, "Local Multiplayer", "Local Multiplayer",
        "Dua pemain bergantian menggunakan satu perangkat.",
        "Pass-and-play two-player match on one device.",
        "Putih dan Hitam bergantian di satu layar. Rotasi papan otomatis dapat diaktifkan di pengaturan.",
        "White and Black alternate on one screen. Optional auto-rotation available in settings.",
        "2P Local", isLocalPvp = true
    ),
    AI_VS_AI(
        GameCategory.CLASSIC, "AI vs AI Arena", "AI vs AI Arena",
        "Saksikan dua mesin AI offline bertarung strategi.",
        "Watch two offline AI engines battle each other.",
        "Gunakan tombol jeda, lanjutkan, dan pengatur kecepatan untuk mempelajari strategi AI.",
        "Use pause, resume, and speed controls to watch and learn from AI play.",
        "Watch", isAiVsAi = true
    ),
    CHESS_960(
        GameCategory.VARIANTS, "Chess 960", "Chess 960",
        "Barisan belakang diacak sesuai aturan Fischer Random.",
        "Randomized back rank following Fischer Random rules.",
        "Gajah berada di warna kotak berbeda, raja berada di antara kedua benteng. Rokade menuju posisi g/c standar.",
        "Bishops stand on opposite colors and the king starts between the rooks. Castling lands on standard g/c squares.",
        "Tactical"
    ),
    KING_OF_THE_HILL(
        GameCategory.VARIANTS, "King of the Hill", "King of the Hill",
        "Menangkan laga dengan membawa raja ke 4 kotak tengah.",
        "Win by guiding your king to one of the 4 center squares.",
        "Skakmat tetap menang, atau bawa Raja ke d4, e4, d5, atau e5 secara legal untuk kemenangan instan!",
        "Checkmate wins, or move your King safely to d4, e4, d5, or e5 for an instant victory!",
        "Dynamic"
    ),
    THREE_CHECK(
        GameCategory.VARIANTS, "Three-Check", "Three-Check",
        "Berikan skak sebanyak 3 kali untuk memenangkan laga.",
        "Deliver 3 checks to claim instant victory.",
        "Setiap skak yang diberikan dicatat. Capai 3 kali skak atau lakukan skakmat untuk menang.",
        "Every check delivered is counted. Reach 3 checks or checkmate to win.",
        "Aggressive"
    ),
    CRAZYHOUSE(
        GameCategory.VARIANTS, "Crazyhouse", "Crazyhouse",
        "Bidak yang ditangkap dapat ditempatkan kembali!",
        "Captured pieces enter your pocket and can be dropped back!",
        "Bidak lawan yang ditangkap menjadi milik Anda. Pada giliran Anda, jatuhkan ke kotak kosong (pion tidak boleh di baris 1 atau 8).",
        "Captured enemy pieces join your reserve. Drop them onto empty squares on your turn (no pawns on rank 1 or 8).",
        "Expert"
    ),
    ATOMIC(
        GameCategory.VARIANTS, "Atomic Chess", "Atomic Chess",
        "Setiap penangkapan meledakkan bidak non-pion di sekitarnya.",
        "Captures trigger a 3×3 blast removing non-pawn pieces.",
        "Bidak yang menangkap dan tertangkap hancur, beserta semua bidak non-pion di 8 kotak sekitarnya. Ledakkan raja lawan untuk menang!",
        "Both capturing and captured pieces vanish along with non-pawn neighbors in 3×3. Blow up the enemy king to win!",
        "Explosive"
    ),
    ANTICHESS(
        GameCategory.VARIANTS, "Antichess", "Antichess",
        "Wajib menangkap! Habiskan semua bidakmu untuk menang.",
        "Forced captures! Lose all your pieces to win.",
        "Jika ada langkah tangkap, Anda wajib mengambilnya. Raja tidak memiliki skak. Pemain yang kehabisan bidak atau langkah legal menang.",
        "Captures are mandatory. Kings have no special check status. Lose all pieces or get stalemated to win.",
        "Twist"
    ),
    HORDE(
        GameCategory.VARIANTS, "Horde", "Horde",
        "36 pion Putih melawan pasukan penuh Hitam.",
        "36 White pawns battle a standard Black army.",
        "Putih menang dengan menskakmat raja Hitam. Hitam menang dengan menghabiskan seluruh pion Putih.",
        "White wins by checkmating Black's king. Black wins by capturing all White pawns.",
        "Asymmetric"
    ),
    RACING_KINGS(
        GameCategory.VARIANTS, "Racing Kings", "Racing Kings",
        "Balapan raja menuju baris ke-8 tanpa skak.",
        "Race both kings to the 8th rank with zero checks allowed.",
        "Langkah yang memberikan skak dilarang. Pemain pertama yang membawa rajanya ke baris 8 menang.",
        "Checks are illegal. First king to reach the 8th rank wins (Black gets a reply turn if White reaches first).",
        "Sprint"
    ),
    CAPABLANCA(
        GameCategory.VARIANTS, "Capablanca Chess", "Capablanca Chess",
        "Papan 10×8 dengan bidak Archbishop & Chancellor.",
        "10×8 grand board with Archbishop & Chancellor pieces.",
        "Archbishop (A) bergerak seperti Gajah+Kuda. Chancellor (C) bergerak seperti Benteng+Kuda.",
        "Archbishop (A) moves like Bishop+Knight. Chancellor (C) moves like Rook+Knight.",
        "Grand", boardWidth = 10, boardHeight = 8
    ),
    BZONE_POWER(
        GameCategory.BZONE_ARENA, "BZONE Power Chess", "BZONE Power Chess",
        "Gunakan kemampuan Tukar Posisi & Perisai Raja.",
        "Deploy Quantum Swap & King Ward tactical powers.",
        "Setiap pemain punya 2x Tukar Posisi (cooldown 3 langkah) untuk menukar dua bidak non-raja milik sendiri secara legal, dan 1x Perisai Raja.",
        "Each player gets 2x Quantum Swap (3-move cooldown) to swap two friendly non-king pieces legally, plus 1x King Ward shield.",
        "Signature"
    ),
    MYSTERY_CHESS(
        GameCategory.BZONE_ARENA, "Mystery Chess", "Mystery Chess",
        "Identitas bidak belakang tersembunyi hingga terungkap!",
        "Back-rank identities stay disguised until revealed!",
        "Bidak belakang lawan tampak sebagai misteri hingga bergerak atau terlibat tangkapan. AI juga hanya mengetahui informasi yang terlihat!",
        "Opponent pieces start disguised until they move or capture. The AI strictly uses only visible information!",
        "Stealth"
    ),
    FOG_OF_WAR(
        GameCategory.BZONE_ARENA, "Fog of War", "Fog of War",
        "Hanya kotak dalam jangkauan bidakmu yang terlihat.",
        "Only squares visible to your pieces pierce the fog.",
        "Kabut menyelimuti kotak di luar jangkauan penglihatan bidak Anda. Tangkap raja lawan secara langsung atau skakmat untuk menang!",
        "Fog hides all enemy pieces outside your vision range. Capture the enemy king or checkmate to win!",
        "Tactical"
    ),
    EVOLUTION_CHESS(
        GameCategory.BZONE_ARENA, "Evolution Chess", "Evolution Chess",
        "Bidak berevolusi menjadi lebih kuat setelah menangkap!",
        "Pieces evolve into stronger hybrids after capturing!",
        "Kuda/Gajah yang menangkap 2 bidak berevolusi menjadi Archbishop. Benteng yang menangkap 2 bidak berevolusi menjadi Chancellor!",
        "A Knight/Bishop with 2 captures evolves into an Archbishop. A Rook with 2 captures evolves into a Chancellor!",
        "RPG"
    ),
    BOSS_RUSH(
        GameCategory.BZONE_ARENA, "Boss Rush", "Boss Rush",
        "Hadapi 4 bos AI unik dengan gaya dan formasi khusus.",
        "Conquer 4 unique AI bosses with custom formations.",
        "Kalahkan bos berurutan: Iron Rook, Shadow Tactician, Violet Empress, hingga Obsidian Sovereign!",
        "Defeat sequential bosses: Iron Rook, Shadow Tactician, Violet Empress, and Obsidian Sovereign!",
        "Campaign"
    ),
    SURVIVAL(
        GameCategory.BZONE_ARENA, "Survival Chess", "Survival Chess",
        "Bertahan melawan gelombang AI yang makin kuat.",
        "Survive escalating waves of stronger AI opponents.",
        "Setiap kemenangan membuka ronde berikutnya dengan kesulitan naik. Rekor ronde tertinggi disimpan secara lokal.",
        "Every victory advances to a tougher AI wave. Your highest wave record is saved locally.",
        "Endless"
    ),
    CUSTOM_ARENA(
        GameCategory.BZONE_ARENA, "Custom Arena", "Custom Arena",
        "Rancang posisi papanmu sendiri dan langsung tanding.",
        "Build custom board positions and launch instantly.",
        "Atur bidak di papan, validasi keberadaan raja, lalu mainkan melawan AI atau teman.",
        "Place pieces freely on the board, validate kings, and launch against AI or locally.",
        "Sandbox"
    ),
}

enum class AiDifficulty(
    val level: Int,
    val title: String,
    val depth: Int,
    val thinkTimeMs: Long,
    val randomnessCentipawns: Int,
    val labelId: String = title
) {
    BEGINNER(1, "Beginner", 1, 200L, 190, "Pemula"),
    EASY(2, "Easy", 2, 350L, 95, "Mudah"),
    MEDIUM(3, "Medium", 2, 650L, 35, "Menengah"),
    HARD(4, "Hard", 3, 1100L, 12, "Mahir"),
    EXPERT(5, "Expert", 3, 1800L, 4, "Pakar"),
    MASTER(6, "Master", 4, 2600L, 0, "Master"),
    ADAPTIVE(3, "Adaptive", 2, 900L, 30, "Adaptif");
}

enum class AiPersonality(
    val title: String,
    val labelId: String,
    val descId: String,
    val descEn: String
) {
    BALANCED("Balanced", "Seimbang", "Menilai material, kontrol pusat, dan keamanan raja secara merata.", "Balances material, center control, and king safety evenly."),
    AGGRESSIVE("Aggressive", "Agresif", "Memprioritaskan serangan, skak, dan inisiatif dibanding posisi pasif.", "Prioritizes checks, initiative, and attacking pressure."),
    DEFENSIVE("Defensive", "Defensif", "Menjaga struktur pion, keamanan raja, dan meminimalkan risiko taktis.", "Favors solid pawn structure, king safety, and low-risk play."),
    TACTICAL("Tactical", "Taktis", "Mencari pertukaran menguntungkan dan jebakan material langsung.", "Looks for sharp captures and material swings."),
    POSITIONAL("Positional", "Posisional", "Menekankan kontrol petak tengah dan pengembangan bidak jangka panjang.", "Emphasizes center control and long-term piece activity."),
    RANDOMIZED("Randomized", "Bervariasi", "Memasukkan variasi langkah lebih luas untuk latihan spontan.", "Introduces broader move variety for spontaneous practice.")
}

enum class BoardTheme(
    val id: String,
    val title: String,
    val unlockLevel: Int = 1
) {
    OBSIDIAN("obsidian", "Obsidian", 1),
    EMERALD_TOURNAMENT("emerald_tournament", "Emerald", 1),
    ROYAL_GOLD("royal_gold", "Royal Gold", 1),
    CLASSIC_WOOD("classic_wood", "Walnut Wood", 1),
    CYBER_NEON("cyber_neon", "Cyber Neon", 1),
    FROST_GLASS("frost_glass", "Frost Glass", 1),
    CRIMSON_IMPERIAL("crimson_imperial", "Crimson", 1),
    ARCTIC_MARBLE("arctic_marble", "Marble", 1),
    SAKURA_NIGHT("sakura_night", "Sakura", 1),
    ANCIENT_KINGDOM("ancient_kingdom", "Stone", 1),
    MAHOGANY_LUXURY("mahogany_luxury", "Mahogany", 1),
    ROSE_QUARTZ("rose_quartz", "Rose Quartz", 1),
    JADE_IMPERIAL("jade_imperial", "Imperial Jade", 1),
    DESERT_SAND("desert_sand", "Desert Sand", 1),
    VOLCANIC_LAVA("volcanic_lava", "Volcanic", 1),
    MIDNIGHT_SAPPHIRE("midnight_sapphire", "Sapphire", 1),
    BAMBOO_ZEN("bamboo_zen", "Bamboo Zen", 1),
    TITANIUM_PRO("titanium_pro", "Titanium", 1)
}

enum class PieceTheme(val id: String, val title: String) {
    NEO_GLASS("neo_glass", "Neo Glass"),
    CLASSIC_STAUNTON("staunton", "Classic"),
    OBSIDIAN_METAL("obsidian_metal", "Metal"),
    CRYSTAL("crystal", "Crystal"),
    ROYAL_GOLD_SET("royal_gold_set", "Gold Set"),
    CYBER_HOLO("cyber_holo", "Holo Neon"),
    IVORY_EBONY("ivory_ebony", "Ivory Ebony"),
    ROSE_GOLD("rose_gold", "Rose Gold"),
    EMERALD_GLASS("emerald_glass", "Emerald Glass"),
    OBSIDIAN_CRIMSON("obsidian_crimson", "Blood Onyx"),
    BRONZE_ANTIQUE("bronze_antique", "Antique Bronze"),
    ARCTIC_ICE("arctic_ice", "Arctic Ice")
}

enum class TableTheme(val id: String, val titleId: String, val titleEn: String) {
    WALNUT_CLUB("walnut_club", "Kayu Walnut", "Walnut Club"),
    OAK_CAFE("oak_cafe", "Kayu Oak", "Oak Café"),
    MARBLE_LOUNGE("marble_lounge", "Marmer Putih", "Marble Lounge"),
    MAHOGANY_STUDY("mahogany_study", "Mahoni Klasik", "Mahogany Study"),
    CYBER_DESK("cyber_desk", "Meja Cyber", "Cyber Desk"),
    BAMBOO_TATAMI("bamboo_tatami", "Bambu Zen", "Bamboo Zen"),
    SLATE_ARENA("slate_arena", "Batu Slate", "Slate Arena"),
    CREAM_STUDIO("cream_studio", "Studio Krem", "Cream Studio"),
    ROSE_MARBLE("rose_marble", "Marmer Mawar", "Rose Marble"),
    OBSIDIAN_GLASS("obsidian_glass", "Kaca Obsidian", "Obsidian Glass"),
    ROYAL_VELVET("royal_velvet", "Beludru Raja", "Royal Velvet"),
    CRYSTAL_ARCTIC("crystal_arctic", "Kristal Es", "Crystal Arctic")
}

enum class CharacterGender(val id: String, val labelId: String, val labelEn: String) {
    MALE("male", "Laki-Laki", "Male"),
    FEMALE("female", "Perempuan", "Female");

    companion object {
        fun fromId(id: String): CharacterGender =
            entries.firstOrNull { it.id == id || it.name == id } ?: MALE
    }
}

enum class RobotSkin(val id: String, val titleId: String, val titleEn: String) {
    CHROME_TITAN("chrome_titan", "Chrome Titan", "Chrome Titan"),
    CYBER_CYAN("cyber_cyan", "Cyber Cyan", "Cyber Cyan"),
    GOLD_GRANDMASTER("gold_gm", "Gold Master", "Gold Master"),
    OBSIDIAN_STEALTH("obsidian_stealth", "Stealth Hitam", "Obsidian Stealth"),
    CRIMSON_MECHA("crimson_mecha", "Mecha Merah", "Crimson Mecha"),
    SAKURA_ANDROID("sakura_android", "Sakura Droid", "Sakura Droid"),
    EMERALD_SENTINEL("emerald_sentinel", "Sentinel Hijau", "Emerald Sentinel"),
    RETRO_BRONZE("retro_bronze", "Perunggu Retro", "Retro Bronze"),
    NEON_SAMURAI("neon_samurai", "Samurai Neon", "Neon Samurai"),
    FROST_VALKYRIE("frost_valkyrie", "Valkyrie Es", "Frost Valkyrie"),
    COPPER_STEAMPUNK("copper_steampunk", "Steampunk", "Copper Steampunk"),
    VOID_PHANTOM("void_phantom", "Void Phantom", "Void Phantom"),
    SOLAR_APEX("solar_apex", "Solar Apex", "Solar Apex"),
    AMETHYST_SERAPH("amethyst_seraph", "Seraph Ungu", "Amethyst Seraph"),
    TOXIC_VENOM("toxic_venom", "Venom Neon", "Toxic Venom"),
    PEARL_EMPRESS("pearl_empress", "Mutiara Putih", "Pearl Empress"),
    OBSIDIAN_REAPER("obsidian_reaper", "Reaper Gelap", "Obsidian Reaper"),
    AURORA_PULSE("aurora_pulse", "Aurora Pulse", "Aurora Pulse"),
    TITANIUM_VALKYRIE("titanium_valkyrie", "Titan Valkyrie", "Titanium Valkyrie"),
    MIDNIGHT_JADE("midnight_jade", "Giok Malam", "Midnight Jade"),
    // V10.0 Khas Indonesia & Nusantara
    GARUDA_MECHA("garuda_mecha", "Mecha Garuda", "Garuda Mecha"),
    WAYANG_GOLD("wayang_gold", "Wayang Emas", "Wayang Gold"),
    BARONG_CYBER("barong_cyber", "Barong Cyber", "Barong Cyber"),
    WARKOP_BOT("warkop_bot", "Bot Warkop", "Warkop Bot"),
    KOMODO_ARMOR("komodo_armor", "Armor Komodo", "Komodo Armor"),
    // V10.0 Anime & Mecha Jepang
    EVA_UNIT_01("eva_unit_01", "Unit Ungu 01", "Violet Unit 01"),
    GUNDAM_RX("gundam_rx", "Mecha RX Putih", "White RX Mecha"),
    SHINOBI_DROID("shinobi_droid", "Droid Shinobi", "Shinobi Droid"),
    KITSUNE_MECHA("kitsune_mecha", "Mecha Kitsune", "Kitsune Mecha"),
    AKATSUKI_BOT("akatsuki_bot", "Bot Awan Merah", "Red Cloud Bot");

    val family: RobotDesignFamily
        get() = when (this) {
            CHROME_TITAN, TITANIUM_VALKYRIE -> RobotDesignFamily.GUARDIAN
            CYBER_CYAN, AURORA_PULSE, NEON_SAMURAI -> RobotDesignFamily.FUTURISTIC
            GOLD_GRANDMASTER, PEARL_EMPRESS, WAYANG_GOLD -> RobotDesignFamily.ELEGANT
            OBSIDIAN_STEALTH, VOID_PHANTOM, SHINOBI_DROID -> RobotDesignFamily.SCOUT
            CRIMSON_MECHA, KOMODO_ARMOR, EVA_UNIT_01, GUNDAM_RX -> RobotDesignFamily.HEAVY
            SAKURA_ANDROID, FROST_VALKYRIE, AMETHYST_SERAPH, KITSUNE_MECHA -> RobotDesignFamily.ELEGANT
            EMERALD_SENTINEL, MIDNIGHT_JADE, GARUDA_MECHA -> RobotDesignFamily.TACTICAL
            RETRO_BRONZE, COPPER_STEAMPUNK, WARKOP_BOT -> RobotDesignFamily.INDUSTRIAL
            SOLAR_APEX, BARONG_CYBER, AKATSUKI_BOT -> RobotDesignFamily.EXPERIMENTAL
            TOXIC_VENOM, OBSIDIAN_REAPER -> RobotDesignFamily.SCOUT
        }
}

enum class RobotDesignFamily(val labelId: String, val labelEn: String) {
    TACTICAL("Taktis", "Tactical"),
    GUARDIAN("Penjaga", "Guardian"),
    SCOUT("Pengintai", "Scout"),
    HEAVY("Berat / Mecha", "Heavy Mecha"),
    SCHOLAR("Analis", "Scholar"),
    FUTURISTIC("Futuristik", "Futuristic"),
    INDUSTRIAL("Industrial", "Industrial"),
    ELEGANT("Elegan", "Elegant"),
    EXPERIMENTAL("Eksperimental", "Experimental")
}

enum class CommanderSkin(val id: String, val titleId: String, val titleEn: String) {
    ADMIRAL_CYAN("admiral_cyan", "Laksamana Cyan", "Admiral Cyan"),
    GOLDEN_GENERAL("golden_general", "Jenderal Emas", "Golden General"),
    SHADOW_TACTICIAN("shadow_tactician", "Taktisi Bayangan", "Shadow Tactician"),
    CRIMSON_RONIN("crimson_ronin", "Ronin Merah", "Crimson Ronin"),
    EMERALD_DUKE("emerald_duke", "Duke Zamrud", "Emerald Duke"),
    ROYAL_VALKYRIE("royal_valkyrie", "Valkyrie Ungu", "Royal Valkyrie"),
    CYBER_CAPTAIN("cyber_captain", "Kapten Cyber", "Cyber Captain"),
    ARCTIC_MARSHAL("arctic_marshal", "Marsekal Es", "Arctic Marshal"),
    VOLCANIC_LORD("volcanic_lord", "Lord Vulkan", "Volcanic Lord"),
    CLASSIC_GM("classic_gm", "Grandmaster", "Classic GM"),
    ROSE_EMPRESS("rose_empress", "Ratu Mawar", "Rose Empress"),
    SAKURA_QUEEN("sakura_queen", "Putri Sakura", "Sakura Queen"),
    MIDNIGHT_DUCHESS("midnight_duchess", "Duchess Malam", "Midnight Duchess"),
    CELESTIAL_ORACLE("celestial_oracle", "Oracle Langit", "Celestial Oracle"),
    SOLAR_SHOGUN("solar_shogun", "Shogun Surya", "Solar Shogun"),
    TITAN_WARLORD("titan_warlord", "Warlord Titan", "Titan Warlord"),
    NEON_PHANTOM("neon_phantom", "Phantom Neon", "Neon Phantom"),
    JADE_SOVEREIGN("jade_sovereign", "Raja Giok", "Jade Sovereign"),
    PEARL_MONARCH("pearl_monarch", "Monarki Mutiara", "Pearl Monarch"),
    OBSIDIAN_KING("obsidian_king", "Raja Obsidian", "Obsidian King"),
    // V10.0 Karakter Khas Indonesia
    BATIK_SULTAN("batik_sultan", "Sultan Batik", "Batik Sultan"),
    PEJUANG_MERDEKA("pejuang_merdeka", "Pejuang Merah Putih", "Freedom Hero"),
    PENDEKAR_NUSANTARA("pendekar_nusantara", "Pendekar Silat", "Silat Warrior"),
    KANG_WARKOP("kang_warkop", "Kang Warkop", "Warkop Host"),
    ABANG_OJOL("abang_ojol", "Abang Ojol", "Green Rider"),
    PUTRI_KEBAYA("putri_kebaya", "Putri Kebaya", "Kebaya Princess"),
    GADIS_BATIK_INDIGO("gadis_batik_indigo", "Gadis Batik", "Indigo Batik"),
    JURAGAN_KOPI("juragan_kopi", "Juragan Kopi", "Coffee Barista"),
    // V10.0 Karakter Anime Jepang
    ANIME_SHINOBI("anime_shinobi", "Shinobi Oranye", "Orange Shinobi"),
    ANIME_SOLO_HUNTER("anime_solo_hunter", "Pemburu Bayangan", "Shadow Hunter"),
    ANIME_SORCERER("anime_sorcerer", "Penyihir Mata Biru", "Blue-Eye Mage"),
    ANIME_PIRATE_CAPTAIN("anime_pirate_captain", "Kapten Topi Jerami", "Straw Hat Capt"),
    ANIME_SHINIGAMI("anime_shinigami", "Kapten Haori", "Haori Captain"),
    ANIME_MIKO_SHRINE("anime_miko_shrine", "Miko Kuil", "Shrine Maiden"),
    ANIME_SCHOOL_IDOL("anime_school_idol", "Idol Sailor", "Sailor Idol"),
    ANIME_KITSUNE_MAIDEN("anime_kitsune_maiden", "Gadis Kitsune", "Kitsune Maiden");

    val archetype: CommanderArchetype
        get() = when (this) {
            ADMIRAL_CYAN, CYBER_CAPTAIN, ARCTIC_MARSHAL, CLASSIC_GM, NEON_PHANTOM -> CommanderArchetype.TACTICAL_OFFICER
            GOLDEN_GENERAL, VOLCANIC_LORD, SOLAR_SHOGUN, TITAN_WARLORD, OBSIDIAN_KING -> CommanderArchetype.IMPERIAL
            ROSE_EMPRESS, SAKURA_QUEEN, MIDNIGHT_DUCHESS, CELESTIAL_ORACLE, ROYAL_VALKYRIE, JADE_SOVEREIGN, PEARL_MONARCH, EMERALD_DUKE -> CommanderArchetype.ROYAL_ELEGANT
            BATIK_SULTAN, PEJUANG_MERDEKA, PENDEKAR_NUSANTARA, PUTRI_KEBAYA, GADIS_BATIK_INDIGO -> CommanderArchetype.TRADITIONAL_INDO
            KANG_WARKOP, ABANG_OJOL, JURAGAN_KOPI -> CommanderArchetype.STREET_CASUAL
            SHADOW_TACTICIAN, CRIMSON_RONIN, ANIME_SHINOBI, ANIME_SOLO_HUNTER, ANIME_SORCERER, ANIME_PIRATE_CAPTAIN, ANIME_SHINIGAMI, ANIME_MIKO_SHRINE, ANIME_SCHOOL_IDOL, ANIME_KITSUNE_MAIDEN -> CommanderArchetype.ANIME_HERO
        }
}

enum class CommanderArchetype(val labelId: String, val labelEn: String) {
    TACTICAL_OFFICER("Perwira Taktis", "Tactical Officer"),
    IMPERIAL("Imperial", "Imperial"),
    ROYAL_ELEGANT("Bangsawan Elegan", "Royal Elegant"),
    TRADITIONAL_INDO("Khas Nusantara", "Indonesian Heritage"),
    STREET_CASUAL("Santai / Tongkrongan", "Street Casual"),
    ANIME_HERO("Hero Anime", "Anime Hero")
}

enum class CharacterAccessory(val id: String, val labelId: String, val labelEn: String) {
    NONE("none", "Polos", "None"),
    PECI_SONGKOK("peci", "Peci Hitam", "Songkok Cap"),
    BLANGKON_CROWN("blangkon", "Blangkon Jawa", "Blangkon"),
    HEADSET_GAMING("headset", "Headset Gaming", "Headset"),
    SUNGLASSES("sunglasses", "Kacamata Hitam", "Shades"),
    STRAW_HAT("straw_hat", "Topi Jerami", "Straw Hat"),
    KITSUNE_MASK("kitsune_mask", "Topeng Kitsune", "Kitsune Mask"),
    CAP_URBAN("cap_urban", "Topi Santai", "Urban Cap");

    companion object {
        fun fromId(id: String): CharacterAccessory =
            entries.firstOrNull { it.id == id || it.name == id } ?: NONE
    }
}

enum class HairStyle(val id: String, val labelId: String, val labelEn: String) {
    DEFAULT("default", "Bawaan", "Default"),
    SPIKY_ANIME("spiky", "Spiky Anime", "Anime Spiky"),
    LONG_FLOWING("long", "Panjang Lurus", "Long Flowing"),
    TWIN_TAILS("twintails", "Kuncir Dua", "Twin Tails"),
    BUN_CLASSIC("bun", "Sanggul/Cepol", "Classic Bun");

    companion object {
        fun fromId(id: String): HairStyle =
            entries.firstOrNull { it.id == id || it.name == id } ?: DEFAULT
    }
}

enum class CharacterEmote(val id: String, val labelId: String, val labelEn: String) {
    IDLE("idle", "Santai", "Idle"),
    THINKING("thinking", "Berpikir", "Thinking"),
    DRINK_COFFEE("coffee", "Ngopi", "Coffee"),
    SMOKE_CIGAR("cigar", "Ngerokok", "Smoke/Cigar"),
    VAPE_PUFF("vape", "Ngevape", "Vape Puff"),
    DRINK_TEA("tea", "Ngeteh/Es Teh", "Tea"),
    EAT_GORENGAN("gorengan", "Ngemil", "Snack"),
    PLAY_PHONE("phone", "Main HP", "Phone"),
    ARMS_CROSSED("crossed", "Gaya Cool", "Cool Cross"),
    ANIME_POSE("anime_pose", "Pose Anime", "Anime Pose"),
    WAVE("wave", "Sapa", "Wave"),
    HANDSHAKE("handshake", "Salaman", "Handshake"),
    CLAP_APPLAUSE("clap", "Tepuk Tangan", "Clap"),
    CELEBRATE("celebrate", "Selebrasi", "Celebrate"),
    TAP_TABLE("tap", "Ketuk Meja", "Tap Table"),
    FACEPALM("facepalm", "Tepok Jidat", "Facepalm");

    companion object {
        fun fromId(id: String): CharacterEmote =
            entries.firstOrNull { it.id == id || it.name == id } ?: IDLE
    }
}

enum class CrowdMode(val id: String, val labelId: String, val labelEn: String) {
    NONE("none", "Kosong", "None"),
    CLASSIC("classic", "Turnamen", "Classic"),
    ANOMALY("anomaly", "Anomali", "Anomaly"),
    CHAOS_VIP("chaos_vip", "VIP Penuh", "Full VIP");

    companion object {
        fun fromId(id: String): CrowdMode =
            entries.firstOrNull { it.id == id || it.name == id } ?: ANOMALY
    }
}

enum class TimeOfDay(val id: String, val labelId: String, val labelEn: String) {
    AUTO_VENUE("auto", "Ikut Latar", "Venue Default"),
    MORNING("morning", "Pagi Cerah", "Morning"),
    SUNSET("sunset", "Sore Senja", "Sunset"),
    NIGHT("night", "Malam", "Night");

    companion object {
        fun fromId(id: String): TimeOfDay =
            entries.firstOrNull { it.id == id || it.name == id } ?: AUTO_VENUE
    }
}

enum class WeatherMode(val id: String, val labelId: String, val labelEn: String) {
    CLEAR("clear", "Cerah", "Clear"),
    RAIN("rain", "Hujan Petir", "Rain"),
    SAKURA("sakura", "Angin Sakura", "Sakura"),
    SNOW("snow", "Salju", "Snow"),
    FIREFLIES("fireflies", "Kunang-kunang", "Fireflies");

    companion object {
        fun fromId(id: String): WeatherMode =
            entries.firstOrNull { it.id == id || it.name == id } ?: CLEAR
    }
}

enum class CommentatorStyle(val id: String, val labelId: String, val labelEn: String) {
    OFF("off", "Mati", "Off"),
    FORMAL("formal", "Formal Turnamen", "Formal"),
    TONGKRONGAN("tongkrongan", "Santai Indo", "Casual ID");

    companion object {
        fun fromId(id: String): CommentatorStyle =
            entries.firstOrNull { it.id == id || it.name == id } ?: TONGKRONGAN
    }
}

enum class CommentaryFrequency(val id: String, val labelId: String, val labelEn: String) {
    MINIMAL("minimal", "Minimal", "Minimal"),
    NORMAL("normal", "Normal", "Normal"),
    DETAIL("detail", "Detail", "Detailed");

    companion object {
        fun fromId(id: String): CommentaryFrequency =
            entries.firstOrNull { it.id == id || it.name == id } ?: NORMAL
    }
}

enum class VoicePersona(
    val id: String,
    val labelId: String,
    val labelEn: String,
    val pitchMult: Float,
    val rateMult: Float
) {
    PRO_CALM("pro_calm", "Profesional Tenang", "Pro Calm", 0.98f, 0.96f),
    CASUAL_WARM("casual_warm", "Narator Santai", "Warm Casual", 1.02f, 1.00f),
    ENERGETIC("energetic", "Energik Turnamen", "Energetic", 1.09f, 1.08f),
    ANALYTICAL("analytical", "Analitis Strategi", "Analytical", 0.93f, 0.90f);

    companion object {
        fun fromId(id: String): VoicePersona =
            entries.firstOrNull { it.id == id || it.name == id } ?: PRO_CALM
    }
}

enum class StageEnvironment(
    val id: String,
    val titleId: String,
    val titleEn: String,
    val descId: String,
    val descEn: String
) {
    TOURNAMENT("tournament", "Turnamen", "Tournament", "Panggung kejuaraan resmi & sorot lampu arena", "Grand championship hall & stage spotlights"),
    TONGKRONGAN("tongkrongan", "Tongkrongan", "Hangout Spot", "Lampu gantung hangat, gerobak kopi & vibes malam", "Warm string lights, night café bar & chill vibe"),
    WARKOP_INDO("warkop_indo", "Warkop Indo", "Indo Warkop", "Spanduk warkop, bangku panjang, mie & lampu neon hangat", "Classic Indonesian coffee stall & colorful banner"),
    POS_RONDA("pos_ronda", "Pos Ronda", "Night Post", "Gazebo bambu, kentongan, tikar & lampu desa malam", "Village bamboo watch post with warm hanging lamp"),
    CANDI_BOROBUDUR("candi_borobudur", "Candi Stupa", "Stone Temple", "Siluet stupa batu vulkanik & cahaya keemasan senja", "Volcanic stone temple stupas at golden hour"),
    RUMAH("rumah", "Ruang Rumah", "Cozy Home", "Ruang tamu kayu hangat, jendela, rak buku & lukisan", "Warm living room, curtains, bookshelf & art"),
    CAFE_KOPI("cafe_kopi", "Kedai Kopi", "Coffee Shop", "Bar espresso, dinding bata & lampu gantung estetik", "Espresso counter, brick accent & pendant lamps"),
    TAMAN_KOTA("taman_kota", "Taman Kota", "City Park", "Rumput hijau, pohon rindang & lampu taman sore", "Green lawn, swaying trees & warm park lamps"),
    PANTAI_SUNSET("pantai_sunset", "Pantai Senja", "Sunset Beach", "Langit jingga, laut biru, pasir & pohon kelapa", "Golden sunset sky, ocean, sand & palm trees"),
    ROOFTOP_MALAM("rooftop_malam", "Rooftop Malam", "Night Rooftop", "Pemandangan gedung kota berlampu & pagar kaca", "City skyline lights, glass rail & chill deck"),
    CYBER_ARENA("cyber_arena", "Cyber Arena", "Cyber Arena", "Menara neon futuristik & cincin hologram", "Futuristic neon monoliths & floating holo rings"),
    DOJO_JEPANG("dojo_jepang", "Dojo Jepang", "Zen Dojo", "Gerbang torii, dinding shoji & pohon sakura", "Torii gate, shoji screens & sakura blossoms"),
    AKIHABARA_STREET("akihabara", "Kota Anime", "Anime Street", "Jalan malam Jepang penuh papan neon & lentera", "Glowing Tokyo anime street & lantern arcade"),
    KUIL_SHIBUYA("kuil_shibuya", "Kuil Sakura", "Sakura Shrine", "Tangga kuil Jepang, lentera batu & guguran sakura", "Japanese hillside shrine framed by lanterns & sakura"),
    DUNGEON_ANIME("dungeon_anime", "Istana Isekai", "Crystal Hall", "Pilar kristal magis & lingkaran sihir bercahaya", "Arcane crystal pillars & glowing rune circle"),
    ISTANA_EMAS("istana_emas", "Istana Emas", "Royal Palace", "Pilar marmer megah, karpet merah & kilau emas", "Marble columns, crimson carpet & royal gold"),
    // V13.0 World Theme Collection (16 -> 30 Environments)
    KERATON_JAWA("keraton_jawa", "Keraton Jawa", "Javanese Palace", "Pendopo joglo ukir, lampu minyak & nuansa kerajaan Jawa", "Carved joglo pavilion, warm lamps & royal Javanese hall"),
    CANDI_PRAMBANAN("candi_prambanan", "Candi Prambanan", "Prambanan", "Menara candi Hindu menjulang tinggi di bawah langit senja", "Towering volcanic temple spires framed by sunset mist"),
    BALI_TEMPLE("bali_temple", "Pura Bali", "Bali Temple", "Gapura candi bentar, payung upacara & kolam teratai", "Split Balinese stone gate, ceremonial umbrellas & lotus pool"),
    HUTAN_TROPIS("hutan_tropis", "Hutan Tropis", "Tropical Jungle", "Pohon hujan rindang, pakis hijau & kabut cahaya matahari", "Lush rainforest canopy, giant ferns & golden sunbeams"),
    MOUNT_FUJI("mount_fuji", "Gunung Fuji", "Mount Fuji", "Siluet puncak bersalju Gunung Fuji, danau tenang & sakura", "Snow-capped Mount Fuji, mirror lake & cherry blossoms"),
    BAMBOO_FOREST("bamboo_forest", "Hutan Bambu", "Bamboo Forest", "Rimbunan bambu Arashiyama tinggi & jalur lentera batu", "Tall Arashiyama bamboo grove with stone lantern path"),
    MEDIEVAL_CASTLE("medieval_castle", "Kastil Abad Pertengahan", "Medieval Castle", "Menara benteng batu, obor menyala & panji kerajaan", "Stone fortress battlements, blazing torches & royal banners"),
    GOTHIC_CATHEDRAL("gothic_cathedral", "Katedral Gotik", "Gothic Cathedral", "Pilar katedral tinggi, jendela kaca patri & cahaya dramatis", "Soaring gothic arches, stained glass rose window & candlelight"),
    SNOWY_VILLAGE("snowy_village", "Desa Salju", "Snowy Village", "Kabin kayu hangat, pohon cemara bersalju & lentera musim dingin", "Cozy alpine cabins, snowy pines & glowing winter lanterns"),
    NEW_YORK_SKYLINE("new_york_skyline", "Skyline New York", "NY Skyline", "Menara pencakar langit Manhattan & lampu kota di atas jembatan", "Illuminated Manhattan skyscrapers & twilight skyline deck"),
    DUBAI_LUXURY("dubai_luxury", "Dubai Mewah", "Dubai Luxury", "Lounge menara emas, gedung futuristik & pemandangan gurun malam", "Golden sky-lounge overlooking futuristic illuminated towers"),
    ATLANTIS("atlantis", "Atlantis Bawah Laut", "Atlantis", "Kubah karang biru, pilar kuno tenggelam & cahaya samudra", "Sunken marble temple ruins with shimmering ocean light"),
    SPACE_STATION("space_station", "Stasiun Luar Angkasa", "Space Station", "Dek observasi orbit, bumi biru & cincin bintang neon", "Orbital observation deck overlooking a glowing blue planet"),
    DRAGON_KINGDOM("dragon_kingdom", "Kerajaan Naga", "Dragon Kingdom", "Kastil obsidian vulkanik, sungai lava & pilar api emas", "Volcanic obsidian citadel with glowing magma rings"),
    // V13.1 Indonesia Lifestyle & Hangout Collection (30 -> 48 Environments)
    ANGKRINGAN_MALAM("angkringan_malam", "Angkringan Malam", "Night Angkringan", "Gerobak kayu berterpal, tikar lesehan, termos panas & motor terparkir", "Classic Javanese street cart, tarp roof, floor mat & parked scooter"),
    CAFE_INDUSTRIAL("cafe_industrial", "Cafe Industrial", "Industrial Café", "Dinding beton ekspos, baja hitam, kipas gantung berputar & lampu edison", "Exposed concrete, black steel beams, spinning ceiling fan & warm bulbs"),
    TERAS_RUMAH("teras_rumah", "Teras Rumah", "Home Terrace", "Teras rumah warga dengan kursi plastik warna-warni, pot tanaman & motor", "Cozy Indonesian home porch with colorful plastic chairs & potted plants"),
    GAZEBO_SAWAH("gazebo_sawah", "Gazebo Sawah", "Ricefield Gazebo", "Saung bambu terbuka di tengah sawah hijau dengan angin sepoi-sepoi", "Open bamboo pavilion overlooking lush swaying green rice paddies"),
    FOOD_COURT_MALAM("food_court_malam", "Food Court Malam", "Night Food Court", "Deretan stan kuliner terang, awning warna-warni & meja makan ramai", "Vibrant night street-food stalls with striped awnings & glowing menus"),
    BASECAMP_KOMUNITAS("basecamp_komunitas", "Basecamp Anak Muda", "Youth Basecamp", "Ruang kumpul komunitas dengan kipas dinding, lampu hangat & rak helm", "Casual youth hangout basecamp with spinning fan, sofa & warm lights"),
    JALAN_KAMPUNG("jalan_kampung", "Jalan Kampung Sore", "Village Lane", "Jalan aspal kecil sore hari, rumah warga beratap genteng & tiang listrik", "Warm afternoon village road lined with tiled homes & utility poles"),
    GANG_KAMPUNG("gang_kampung", "Gang Kecil Kampung", "Neighborhood Alley", "Gang sempit autentik dengan cat dinding pastel, pot bunga & sepeda", "Authentic narrow alley with pastel walls, flower pots & parked bicycle"),
    SAWAH_PAGI("sawah_pagi", "Pagi di Sawah", "Morning Ricefield", "Persawahan hijau bertingkat berkabut tipis & gubuk petani hangat", "Terraced morning rice fields, distant misty hills & farmer hut"),
    JEMBATAN_DESA("jembatan_desa", "Jembatan Desa", "Village Bridge", "Jembatan kayu/bambu di atas sungai desa jernih & rumpun bambu", "Wooden bamboo bridge crossing a gentle shimmering village river"),
    BALAI_DESA("balai_desa", "Balai Desa", "Village Hall", "Pendopo balai desa sederhana, papan pengumuman & bendera Merah Putih", "Community village pavilion with notice board & Merah Putih flag"),
    MALANG_MALAM("malang_malam", "Malang Malam Hari", "Malang Night", "Trotoar kota sejuk, pohon trembesi berlampu hangat & lalu lintas malam", "Cool highland city street with lit trees, shophouses & passing lights"),
    ALUN_ALUN_KOTA("alun_alun_kota", "Alun-Alun Kota", "Town Square", "Lampu bulat taman, jalur paving rapi, rumput hijau & menara kota", "Classic Indonesian town square with globe lamps & paved plaza"),
    PASAR_MALAM("pasar_malam", "Pasar Malam", "Night Market", "Tenda warna-warni, deretan bohlam & bianglala bercahaya berputar", "Festive night market stalls with bulb garlands & glowing Ferris wheel"),
    PASAR_TRADISIONAL("pasar_tradisional", "Pasar Tradisional", "Traditional Market", "Lorong kios berkanopi terpal, peti sayur segar & lampu neon hangat", "Bustling covered market alley with colorful crates & hanging lamps"),
    STASIUN_KERETA("stasiun_kereta", "Stasiun Kereta", "Train Station", "Peron modern beratap baja, papan jadwal LED & kereta melintas pelan", "Modern commuter platform with LED board & passing train lights"),
    PASAR_TAKJIL("pasar_takjil", "Pasar Takjil Ramadan", "Ramadan Takjil", "Suasana ngabuburit sore, tenda takjil cerah & lentera sabit hangat", "Golden-hour Ramadan snack bazaar with crescent lanterns & bright tents"),
    MALAM_TAKBIRAN("malam_takbiran", "Malam Takbiran", "Eid Eve Village", "Kampung tenang menjelang Lebaran dengan obor bambu & gapura ketupat", "Calm Eid eve neighborhood lit by bamboo torches & glowing ketupat arch");

    companion object {
        fun fromId(id: String): StageEnvironment =
            entries.firstOrNull { it.id == id || it.name == id } ?: TOURNAMENT
    }
}

enum class VenueCategory(val id: String, val labelId: String, val labelEn: String) {
    ALL("all", "Semua", "All"),
    HANGOUT("hangout", "Nongkrong", "Hangout"),
    KAMPUNG("kampung", "Kampung", "Village"),
    CITY_ID("city_id", "Kota Indo", "Indo City"),
    FESTIVAL_ID("festival_id", "Ramadan & Spesial", "Festive"),
    WORLD("world", "Dunia & Budaya", "World"),
    FANTASY("fantasy", "Fantasi & Sci-Fi", "Fantasy")
}

val StageEnvironment.category: VenueCategory
    get() = when (this) {
        StageEnvironment.TONGKRONGAN,
        StageEnvironment.WARKOP_INDO,
        StageEnvironment.CAFE_KOPI,
        StageEnvironment.ANGKRINGAN_MALAM,
        StageEnvironment.CAFE_INDUSTRIAL,
        StageEnvironment.TERAS_RUMAH,
        StageEnvironment.GAZEBO_SAWAH,
        StageEnvironment.FOOD_COURT_MALAM,
        StageEnvironment.BASECAMP_KOMUNITAS,
        StageEnvironment.ROOFTOP_MALAM -> VenueCategory.HANGOUT

        StageEnvironment.POS_RONDA,
        StageEnvironment.RUMAH,
        StageEnvironment.JALAN_KAMPUNG,
        StageEnvironment.GANG_KAMPUNG,
        StageEnvironment.SAWAH_PAGI,
        StageEnvironment.JEMBATAN_DESA,
        StageEnvironment.BALAI_DESA,
        StageEnvironment.HUTAN_TROPIS -> VenueCategory.KAMPUNG

        StageEnvironment.MALANG_MALAM,
        StageEnvironment.ALUN_ALUN_KOTA,
        StageEnvironment.PASAR_MALAM,
        StageEnvironment.PASAR_TRADISIONAL,
        StageEnvironment.STASIUN_KERETA,
        StageEnvironment.TAMAN_KOTA,
        StageEnvironment.TOURNAMENT -> VenueCategory.CITY_ID

        StageEnvironment.PASAR_TAKJIL,
        StageEnvironment.MALAM_TAKBIRAN,
        StageEnvironment.PANTAI_SUNSET -> VenueCategory.FESTIVAL_ID

        StageEnvironment.CANDI_BOROBUDUR,
        StageEnvironment.CANDI_PRAMBANAN,
        StageEnvironment.KERATON_JAWA,
        StageEnvironment.BALI_TEMPLE,
        StageEnvironment.DOJO_JEPANG,
        StageEnvironment.AKIHABARA_STREET,
        StageEnvironment.KUIL_SHIBUYA,
        StageEnvironment.MOUNT_FUJI,
        StageEnvironment.BAMBOO_FOREST,
        StageEnvironment.MEDIEVAL_CASTLE,
        StageEnvironment.GOTHIC_CATHEDRAL,
        StageEnvironment.SNOWY_VILLAGE,
        StageEnvironment.NEW_YORK_SKYLINE,
        StageEnvironment.DUBAI_LUXURY,
        StageEnvironment.ISTANA_EMAS -> VenueCategory.WORLD

        StageEnvironment.CYBER_ARENA,
        StageEnvironment.DUNGEON_ANIME,
        StageEnvironment.ATLANTIS,
        StageEnvironment.SPACE_STATION,
        StageEnvironment.DRAGON_KINGDOM -> VenueCategory.FANTASY
    }

enum class ScreenOrientationMode(val id: String, val labelId: String, val labelEn: String) {
    PORTRAIT("portrait", "Kunci Potret", "Portrait"),
    LANDSCAPE("landscape", "Kunci Lanskap", "Landscape"),
    AUTO("auto", "Otomatis", "Auto");

    companion object {
        fun fromId(id: String): ScreenOrientationMode =
            entries.firstOrNull { it.id == id || it.name == id } ?: PORTRAIT
    }
}

enum class RenderMode(val title: String) {
    MODE_2D("2D"),
    MODE_3D("3D")
}

enum class GraphicsQuality(val title: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}

sealed interface GameStatus {
    data object Ongoing : GameStatus
    data class Check(val side: PieceColor) : GameStatus
    data class Checkmate(val winner: PieceColor) : GameStatus
    data object Stalemate : GameStatus
    data class Draw(val reason: String) : GameStatus
    data class VariantWin(val winner: PieceColor, val reasonId: String, val reasonEn: String) : GameStatus
    data class Timeout(val winner: PieceColor) : GameStatus
    data class Resigned(val winner: PieceColor) : GameStatus

    val isTerminal: Boolean
        get() = this !is Ongoing && this !is Check
}

data class MoveRecord(
    val move: ChessMove,
    val san: String,
    val fenBefore: String,
    val fenAfter: String,
    val evalCentipawns: Int = 0,
    val mover: PieceColor = PieceColor.WHITE
)

data class BossInfo(
    val stage: Int,
    val name: String,
    val titleId: String,
    val titleEn: String,
    val difficulty: AiDifficulty,
    val personality: AiPersonality,
    val fen: String
)

val BOSS_ROSTER = listOf(
    BossInfo(
        1, "Iron Rook", "Penjaga Benteng Besi", "Iron Castle Sentinel",
        AiDifficulty.EASY, AiPersonality.DEFENSIVE,
        "r3k2r/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
    ),
    BossInfo(
        2, "Shadow Tactician", "Ahli Jebakan Bayangan", "Shadow Trap Master",
        AiDifficulty.MEDIUM, AiPersonality.TACTICAL,
        "rnbqkbnr/ppp2ppp/3p4/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 0 2"
    ),
    BossInfo(
        3, "Violet Empress", "Ratu Strategi Violet", "Violet Strategy Empress",
        AiDifficulty.HARD, AiPersonality.AGGRESSIVE,
        "r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 2 3"
    ),
    BossInfo(
        4, "Obsidian Sovereign", "Penguasa Obsidian", "Obsidian Grand Sovereign",
        AiDifficulty.EXPERT, AiPersonality.POSITIONAL,
        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
    )
)

data class GameState(
    val mode: GameMode = GameMode.STANDARD,
    val width: Int = 8,
    val height: Int = 8,
    val board: Map<Square, ChessPiece> = emptyMap(),
    val sideToMove: PieceColor = PieceColor.WHITE,
    val castling: CastlingRights = CastlingRights(),
    val enPassantTarget: Square? = null,
    val halfMoveClock: Int = 0,
    val fullMoveNumber: Int = 1,
    val positionCounts: Map<String, Int> = emptyMap(),
    val status: GameStatus = GameStatus.Ongoing,
    val history: List<MoveRecord> = emptyList(),
    val capturedByWhite: List<PieceType> = emptyList(),
    val capturedByBlack: List<PieceType> = emptyList(),
    val whiteChecksGiven: Int = 0,
    val blackChecksGiven: Int = 0,
    val whitePocket: List<PieceType> = emptyList(),
    val blackPocket: List<PieceType> = emptyList(),
    val whiteSwapCharges: Int = 2,
    val blackSwapCharges: Int = 2,
    val whiteSwapCooldown: Int = 0,
    val blackSwapCooldown: Int = 0,
    val whiteShieldCharges: Int = 1,
    val blackShieldCharges: Int = 1,
    val shieldedSquare: Square? = null,
    val shieldedFor: PieceColor? = null,
    val bossStage: Int = 1,
    val survivalWave: Int = 1,
    val racingWhiteFinished: Boolean = false
) {
    fun pieceAt(sq: Square): ChessPiece? = board[sq]
    fun inBounds(file: Int, rank: Int): Boolean = file in 0 until width && rank in 0 until height
    fun lastMove(): ChessMove? = history.lastOrNull()?.move
    fun kingSquare(color: PieceColor): Square? =
        board.entries.firstOrNull { it.value.color == color && it.value.type == PieceType.KING }?.key
}

data class MoveAnalysisItem(
    val moveIndex: Int,
    val san: String,
    val mover: PieceColor,
    val evalBefore: Int,
    val evalAfter: Int,
    val centipawnLoss: Int,
    val label: String, // Best, Good, Inaccuracy, Mistake, Blunder
    val betterMoveSan: String?
)

data class PlayerSettings(
    val renderMode: RenderMode = RenderMode.MODE_3D,
    val quality: GraphicsQuality = GraphicsQuality.MEDIUM,
    val boardTheme: BoardTheme = BoardTheme.CLASSIC_WOOD,
    val pieceTheme: PieceTheme = PieceTheme.CLASSIC_STAUNTON,
    val shadowsEnabled: Boolean = true,
    val lightingEffects: Boolean = true,
    val animationIntensity: Float = 0.85f,
    val fpsLimit: Int = 60,
    val aiDifficulty: AiDifficulty = AiDifficulty.MEDIUM,
    val aiPersonality: AiPersonality = AiPersonality.BALANCED,
    val adaptiveAiLevel: Int = 2,
    val showLegalHints: Boolean = true,
    val showCoordinates: Boolean = true,
    val autoRotateBoard: Boolean = false,
    val confirmMove: Boolean = false,
    val defaultMode: GameMode = GameMode.STANDARD,
    val masterVolume: Float = 0.8f,
    val sfxVolume: Float = 0.9f,
    val ambientVolume: Float = 0.35f,
    val audioMuted: Boolean = false,
    val vibrationEnabled: Boolean = true,
    val reduceAnimations: Boolean = false,
    val reduceTransparency: Boolean = false,
    val highContrast: Boolean = false,
    val largeText: Boolean = false,
    val language: AppLanguage = AppLanguage.ID,
    val batterySaver: Boolean = false,
    val showEvalBar: Boolean = true,
    val playerName: String = "Commander",
    val avatarIndex: Int = 0,
    // V5 Settings
    val isLightMode: Boolean = false,
    val performanceProfileId: String = "BALANCED",
    val bzoneLevelIndex: Int = 5, // 1..10
    val activeAiProfileId: String = "bz_strategist",
    val lockDifficulty: Boolean = false,
    val competitiveMode: Boolean = false,
    val learningEnabled: Boolean = true,
    // V6 Notation & Board Clarity
    val coordinateStyle: String = "OUTER_BOLD", // OUTER_BOLD, INNER, OFF
    val pieceLabelStyle: String = "OFF", // OFF, CODE, SHORT_ID, NAME
    val useIndonesianNotation: Boolean = false,
    // V7.5 Tabletop 1v1 Offline, Online Hybrid Coach & Coordinate Trainer
    val tabletopMode: Boolean = false,
    val player1Name: String = "",
    val player2Name: String = "",
    val onlineCoachEnabled: Boolean = true,
    val coordTrainerBestScore: Int = 0,
    // V8.0 Fullscreen, Orientation, 3D Table & AI Robot, Expanded Skins & BYOK Gemini Key
    val fullscreenMode: Boolean = false,
    val orientationMode: ScreenOrientationMode = ScreenOrientationMode.PORTRAIT,
    val tableTheme: TableTheme = TableTheme.WALNUT_CLUB,
    val robotSkin: RobotSkin = RobotSkin.CHROME_TITAN,
    val show3DRobotAndTable: Boolean = true,
    val customGeminiApiKey: String = "",
    val customGeminiModel: String = "gemini-2.5-flash",
    // V9.0 HD Commander, Gender Models, Emotes, Tournament Decor, Anomaly Crowd, TTS Speech & Custom Text
    val showCommander: Boolean = true,
    val commanderGender: CharacterGender = CharacterGender.MALE,
    val robotGender: CharacterGender = CharacterGender.MALE,
    val commanderSkin: CommanderSkin = CommanderSkin.ADMIRAL_CYAN,
    val commanderEmote: CharacterEmote = CharacterEmote.DRINK_COFFEE,
    val robotEmote: CharacterEmote = CharacterEmote.IDLE,
    val crowdMode: CrowdMode = CrowdMode.ANOMALY,
    val crowdCount: Int = 14,
    val stageEnvironment: StageEnvironment = StageEnvironment.TOURNAMENT,
    val decorClock: Boolean = true,
    val decorLamp: Boolean = true,
    val decorCoffeeSet: Boolean = true,
    val decorTrophy: Boolean = true,
    val decorPlants: Boolean = true,
    val decorBooks: Boolean = true,
    val decorTray: Boolean = true,
    val decorBanner: Boolean = true,
    val characterVoiceEnabled: Boolean = true,
    val autoCharacterBanter: Boolean = true,
    val customCommanderSpeech: String = "Ayo mulai pertandingan terbaik!",
    val customRobotSpeech: String = "Sistem siap. Kalkulasi dimulai!",
    // V10.0 Time/Weather, Accessories, Hair, Tongkrongan Props, Commentary, Ambient & Cutscene
    val commanderAccessory: CharacterAccessory = CharacterAccessory.NONE,
    val robotAccessory: CharacterAccessory = CharacterAccessory.NONE,
    val commanderHair: HairStyle = HairStyle.DEFAULT,
    val robotHair: HairStyle = HairStyle.DEFAULT,
    val timeOfDay: TimeOfDay = TimeOfDay.AUTO_VENUE,
    val weatherMode: WeatherMode = WeatherMode.CLEAR,
    val commentatorStyle: CommentatorStyle = CommentatorStyle.TONGKRONGAN,
    val venueAmbientEnabled: Boolean = true,
    val cinematicCamera: Boolean = true,
    val autoIntroHandshake: Boolean = false,
    val decorGorengan: Boolean = false,
    val decorEsTeh: Boolean = false,
    val decorAshtray: Boolean = false,
    val decorMiniFan: Boolean = false,
    val trophiesWon: Int = 0,
    // V10.1 Quality Overhaul: Camera Controls, Natural TTS Tuning & Persistent Bracket
    val cameraSensitivity: Float = 1.0f,
    val cameraLockOrbit: Boolean = false,
    val ttsVolume: Float = 0.85f,
    val ttsSpeechRate: Float = 0.94f,
    val commentaryFrequency: CommentaryFrequency = CommentaryFrequency.NORMAL,
    val savedBracketSize: Int = 0,
    val savedBracketRound: Int = 0,
    val savedBracketChampion: Boolean = false,
    val savedBracketDefeatedCsv: String = "",
    val savedBracketMatchPending: Boolean = false,
    // V12.0 Visual & Audio Overhaul: Voice Persona & Dedicated UI Volume
    val voicePersona: VoicePersona = VoicePersona.PRO_CALM,
    val uiVolume: Float = 0.75f,
    // V14.0 Story Mode & Character Bond System
    val completedStoryChaptersCsv: String = "",
    val characterBondCsv: String = ""
)

data class AcademyLesson(
    val id: String,
    val moduleTag: String,
    val titleId: String,
    val titleEn: String,
    val summaryId: String,
    val summaryEn: String,
    val instructionId: String,
    val instructionEn: String,
    val fen: String,
    val acceptedMovesUci: List<String>,
    val hintId: String,
    val hintEn: String,
    val completionId: String,
    val completionEn: String,
    val xpReward: Int = 35
)

data class PuzzleItem(
    val id: String,
    val titleId: String,
    val titleEn: String,
    val category: String, // Checkmate, Fork, Pin, Skewer, Discovered Attack, Double Attack, Endgame, Tactical
    val difficulty: Int, // 1..5
    val fen: String,
    val solutionUci: List<String>, // sequence of moves (player, reply, player...)
    val hintId: String,
    val hintEn: String,
    val explanationId: String,
    val explanationEn: String,
    val xpReward: Int,
    val isDaily: Boolean = false
)

data class AchievementDef(
    val id: String,
    val titleId: String,
    val titleEn: String,
    val descId: String,
    val descEn: String,
    val rewardText: String
)

val ALL_ACHIEVEMENTS = listOf(
    AchievementDef("first_win", "Langkah Pertama", "First Victory", "Menangkan pertandingan pertamamu.", "Win your very first match.", "Badge Cyan"),
    AchievementDef("streak_3", "Tak Terhentikan", "Unstoppable", "Raih 3 kemenangan beruntun.", "Achieve a 3-win streak.", "Aura Violet"),
    AchievementDef("puzzle_5", "Ahli Taktik", "Tactician", "Selesaikan 5 puzzle catur.", "Solve 5 chess puzzles.", "Icon Crown"),
    AchievementDef("variant_explorer", "Penjelajah Varian", "Variant Explorer", "Mainkan 3 varian catur berbeda.", "Play 3 different chess variants.", "Theme Gold"),
    AchievementDef("bzone_hero", "Juara Arena", "Arena Champion", "Menangkan mode BZONE Arena.", "Win a match in BZONE Arena.", "Theme Frost"),
    AchievementDef("veteran_10", "Veteran BZONE", "BZONE Veteran", "Selesaikan 10 pertandingan.", "Complete 10 total matches.", "Prestige Ring")
)

fun levelFromXp(xp: Int): Pair<Int, Float> {
    val xpPerLevel = 250
    val level = (xp / xpPerLevel) + 1
    val progress = (xp % xpPerLevel).toFloat() / xpPerLevel.toFloat()
    return level to progress
}
