package com.example.puzzle

import com.example.core.model.PuzzleItem

object PuzzleCatalog {
    val ALL_PUZZLES: List<PuzzleItem> = listOf(
        PuzzleItem(
            id = "puz_daily_01",
            titleId = "Skakmat Baris Belakang",
            titleEn = "Back-Rank Execution",
            category = "Checkmate",
            difficulty = 1,
            fen = "6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1",
            solutionUci = listOf("a1a8"),
            hintId = "Raja Hitam terkurung oleh pionnya sendiri di baris ke-8.",
            hintEn = "Black's king is trapped behind its own pawns on the 8th rank.",
            explanationId = "Benteng ke a8 langsung menskakmat raja karena f7, g7, h7 menutup jalur kabur.",
            explanationEn = "Ra8# delivers an instant back-rank mate with pawns blocking the escape squares.",
            xpReward = 45,
            isDaily = true
        ),
        PuzzleItem(
            id = "puz_mate_02",
            titleId = "Mat Scholar Cepat",
            titleEn = "Scholar's Finale",
            category = "Checkmate",
            difficulty = 1,
            fen = "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
            solutionUci = listOf("h5f7"),
            hintId = "Target titik lemah f7 yang hanya dijaga raja.",
            hintEn = "Target the vulnerable f7 square protected only by the king.",
            explanationId = "Menteri didukung gajah di c4 menghasilkan skakmat di f7.",
            explanationEn = "The queen supported by the c4 bishop mates immediately on f7.",
            xpReward = 40
        ),
        PuzzleItem(
            id = "puz_mate_03",
            titleId = "Mat Dua Langkah Klasik",
            titleEn = "Queen & Rook Mate in 2",
            category = "Checkmate",
            difficulty = 2,
            fen = "6k1/5ppp/8/8/8/5Q2/5PPP/4R1K1 w - - 0 1",
            solutionUci = listOf("e1e8"),
            hintId = "Manfaatkan benteng untuk menyerang baris belakang.",
            hintEn = "Use your rook to invade the weak back rank.",
            explanationId = "Benteng ke e8 langsung memberikan skakmat tanpa halangan.",
            explanationEn = "Re8# is an immediate unstoppable back-rank checkmate.",
            xpReward = 50
        ),
        PuzzleItem(
            id = "puz_fork_01",
            titleId = "Garpu Kuda Kerajaan",
            titleEn = "Royal Knight Fork",
            category = "Fork",
            difficulty = 2,
            fen = "3k3r/8/8/4N3/8/8/8/4K3 w - - 0 1",
            solutionUci = listOf("e5f7"),
            hintId = "Lompatkan kuda ke petak yang menyerang raja dan benteng bersamaan.",
            hintEn = "Jump the knight to a square attacking both the king and the rook.",
            explanationId = "Nf7+ adalah garpu kerajaan yang menyerang raja di d8 dan benteng di h8 secara bersamaan!",
            explanationEn = "Nf7+ forks the king on d8 and the rook on h8 simultaneously!",
            xpReward = 60
        ),
        PuzzleItem(
            id = "puz_pin_01",
            titleId = "Paku Gajah Fatal",
            titleEn = "Absolute Bishop Pin",
            category = "Pin",
            difficulty = 2,
            fen = "4k3/4r3/8/8/8/8/4B3/4R1K1 w - - 0 1",
            solutionUci = listOf("e2b5"),
            hintId = "Paku benteng ke raja atau serang langsung lewat diagonal.",
            hintEn = "Deliver a stinging diagonal check to the exposed king.",
            explanationId = "Gajah ke b5 memberikan skak diagonal sekaligus membuka lajur e bagi benteng!",
            explanationEn = "Bb5+ hits the king diagonally while keeping the e-file pressure alive.",
            xpReward = 55
        ),
        PuzzleItem(
            id = "puz_skewer_01",
            titleId = "Tusukan Benteng",
            titleEn = "Rook Skewer",
            category = "Skewer",
            difficulty = 3,
            fen = "4k2q/8/8/8/8/8/8/R3K3 w - - 0 1",
            solutionUci = listOf("a1a8"),
            hintId = "Berikan skak dari sisi agar raja harus menyingkir dari garis menteri.",
            hintEn = "Check the king from the side to skewer the queen behind it.",
            explanationId = "Ra8+ menusuk raja di e8 dan menteri di h8 sekaligus!",
            explanationEn = "Ra8+ skewers the king on e8 and wins the queen on h8!",
            xpReward = 65
        ),
        PuzzleItem(
            id = "puz_endgame_01",
            titleId = "Promosi Menentukan",
            titleEn = "Promotion Breakthrough",
            category = "Endgame",
            difficulty = 2,
            fen = "7k/1P6/8/8/8/8/8/6K1 w - - 0 1",
            solutionUci = listOf("b7b8q"),
            hintId = "Promosikan pionmu menjadi Menteri untuk memberikan skak!",
            hintEn = "Promote your pawn to a Queen for a winning check!",
            explanationId = "b8=Q+ mempromosikan pion sekaligus memberikan skak sepanjang baris ke-8 menuju kemenangan mudah.",
            explanationEn = "b8=Q+ crowns the pawn with check along the 8th rank for a completely winning endgame.",
            xpReward = 50
        ),
        PuzzleItem(
            id = "puz_endgame_02",
            titleId = "Tangga Menteri",
            titleEn = "Queen Ladder Mate",
            category = "Endgame",
            difficulty = 1,
            fen = "6k1/8/6K1/8/8/8/4Q3/8 w - - 0 1",
            solutionUci = listOf("e2e8"),
            hintId = "Menteri didukung raja di g6 dapat langsung mengunci baris belakang.",
            hintEn = "Your king on g6 supports an immediate back-rank queen mate.",
            explanationId = "Qe8# adalah skakmat klasik dengan dukungan langsung raja.",
            explanationEn = "Qe8# traps the black king cleanly on the edge of the board.",
            xpReward = 40
        ),
        PuzzleItem(
            id = "puz_disc_01",
            titleId = "Serangan Terbuka",
            titleEn = "Discovered Check Tactics",
            category = "Discovered Attack",
            difficulty = 3,
            fen = "4k3/8/8/8/4B3/8/8/4R1K1 w - - 0 1",
            solutionUci = listOf("e4c6"),
            hintId = "Geser gajah untuk membuka serangan benteng tersembunyi ke raja!",
            hintEn = "Move the bishop away to unleash a deadly discovered check from the rook!",
            explanationId = "Bc6+ adalah serangan ganda: skak terbuka dari benteng e1 dan tekanan diagonal gajah.",
            explanationEn = "Bc6+ creates a brutal double check from the bishop and rook.",
            xpReward = 70
        ),
        PuzzleItem(
            id = "puz_tactic_01",
            titleId = "Mat Dua Langkah Menteri",
            titleEn = "Corner Trap",
            category = "Tactical Combination",
            difficulty = 3,
            fen = "7k/5Q2/6K1/8/8/8/8/8 w - - 0 1",
            solutionUci = listOf("f7g7"),
            hintId = "Arahkan menteri tepat di depan raja yang terpojok.",
            hintEn = "Place the queen directly beside the cornered king.",
            explanationId = "Qg7# menutup seluruh kotak kabur raja Hitam dengan perlindungan raja di g6.",
            explanationEn = "Qg7# seals every escape square with protection from the white king.",
            xpReward = 60
        ),
        PuzzleItem(
            id = "puz_double_01",
            titleId = "Gandaan Ratu & Raja",
            titleEn = "Double Attack Strike",
            category = "Double Attack",
            difficulty = 2,
            fen = "3r2k1/5ppp/8/8/8/8/5PPP/Q5K1 w - - 0 1",
            solutionUci = listOf("a1a8"),
            hintId = "Ancam baris ke-8 dan benteng sekaligus dengan satu langkah!",
            hintEn = "Strike the 8th rank to win the rook or deliver mate!",
            explanationId = "Qa8 menargetkan benteng yang terikat ke skakmat baris belakang!",
            explanationEn = "Qa8 pins the black rook to the back rank threat—Rxa8 loses on the spot!",
            xpReward = 65
        ),
        PuzzleItem(
            id = "puz_m2_01",
            titleId = "Mat dalam 2: Jepitan Ratu",
            titleEn = "Mate in 2: Queen Corner Squeeze",
            category = "Checkmate",
            difficulty = 3,
            fen = "7k/8/5K2/8/8/8/8/4Q3 w - - 0 1",
            solutionUci = listOf("e1e7", "h8g8", "e7g7"),
            hintId = "Kunci raja di sudut dengan membawa menteri ke e7.",
            hintEn = "Trap the king in the corner by moving the queen to e7.",
            explanationId = "1.Qe7 memaksa 1...Kg8 sebagai satu-satunya langkah legal, lalu 2.Qg7# skakmat!",
            explanationEn = "1.Qe7 forces 1...Kg8 as the only legal move, followed by 2.Qg7# mate!",
            xpReward = 80
        ),
        PuzzleItem(
            id = "puz_m2_02",
            titleId = "Mat dalam 2: Serangan f7",
            titleEn = "Mate in 2: f7 Breakthrough",
            category = "Checkmate",
            difficulty = 3,
            fen = "6k1/5p1p/8/8/2B5/8/5Q1P/6K1 w - - 0 1",
            solutionUci = listOf("f2f7", "g8h8", "f7f8"),
            hintId = "Korbankan tekanan penuh ke titik lemah f7 dengan dukungan gajah c4.",
            hintEn = "Strike the weak f7 square backed by your c4 bishop.",
            explanationId = "1.Qxf7+ memaksa 1...Kh8, lalu 2.Qf8# menutup baris ke-8 untuk skakmat!",
            explanationEn = "1.Qxf7+ forces 1...Kh8, then 2.Qf8# seals the back rank for checkmate!",
            xpReward = 85
        ),
        PuzzleItem(
            id = "puz_m2_03",
            titleId = "Mat dalam 2: Menara Kembar",
            titleEn = "Mate in 2: Twin Rooks",
            category = "Checkmate",
            difficulty = 2,
            fen = "7k/8/8/8/8/8/R7/1R4K1 w - - 0 1",
            solutionUci = listOf("b1b7", "h8g8", "a2a8"),
            hintId = "Kunci raja di baris 8 dengan benteng b7 sebelum melancarkan mat dengan benteng a.",
            hintEn = "Trap the king on the 8th rank with Rb7, then mate with Ra8#!",
            explanationId = "1.Rb7 memotong seluruh pelarian raja. Setelah 1...Kg8, 2.Ra8# adalah skakmat tangga!",
            explanationEn = "1.Rb7 cuts off the 7th rank completely; 1...Kg8 meets 2.Ra8# ladder mate!",
            xpReward = 75
        )
    )

    val CATEGORIES = listOf(
        "All",
        "Checkmate",
        "Fork",
        "Pin",
        "Skewer",
        "Discovered Attack",
        "Double Attack",
        "Endgame",
        "Tactical Combination"
    )

    fun getDailyPuzzle(dayOfYear: Int = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)): PuzzleItem {
        val idx = dayOfYear % ALL_PUZZLES.size
        return ALL_PUZZLES[idx].copy(isDaily = true)
    }
}
