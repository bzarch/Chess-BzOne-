package com.example.ai

import com.example.core.model.ChessMove
import com.example.core.model.GameState
import com.example.core.model.GameStatus
import com.example.core.model.PieceColor
import com.example.core.model.PieceType
import com.example.core.model.Square
import com.example.engine.ChessEngine

data class CoachInsight(
    val titleId: String,
    val titleEn: String,
    val adviceId: String,
    val adviceEn: String,
    val hangingSquares: List<Square> = emptyList(),
    val recommendedDrill: String = "Puzzle"
)

/**
 * BZONE Chess Coach V5 — Grounded tactical & positional explanations derived strictly
 * from the actual board state (no random/generic canned strings).
 */
object BzoneCoach {

    /** Finds pieces of `side` that are attacked by the opponent and undefended by allies. */
    fun findHangingPieces(state: GameState, side: PieceColor): List<Square> {
        val opp = side.opposite()
        return state.board.entries
            .filter { (_, pc) -> pc.color == side && pc.type != PieceType.KING }
            .filter { (sq, _) ->
                val attacked = ChessEngine.isSquareAttacked(state, sq, opp)
                if (!attacked) return@filter false
                // Temporarily treat square as enemy to check if any friendly piece defends it
                val probeBoard = state.board.toMutableMap()
                probeBoard[sq] = state.board[sq]!!.copy(color = opp)
                val defended = ChessEngine.isSquareAttacked(state.copy(board = probeBoard), sq, side)
                !defended
            }
            .map { it.key }
    }

    fun explainMove(
        before: GameState,
        after: GameState,
        move: ChessMove,
        san: String
    ): Pair<String, String> {
        val mover = before.sideToMove
        val hangingAfter = findHangingPieces(after, mover)
        val enemyHanging = findHangingPieces(after, mover.opposite())

        return when {
            after.status is GameStatus.Checkmate ->
                "Langkah $san menghasilkan skakmat langsung!" to "$san delivers immediate checkmate!"
            after.status is GameStatus.Check ->
                "Langkah $san menekan raja lawan dengan skak dan merebut tempo." to "$san puts the king in check and gains tempo."
            move.isCastleKingSide || move.isCastleQueenSide ->
                "Rokade ($san) mengamankan raja sekaligus mengaktifkan benteng." to "Castling ($san) secures your king and activates the rook."
            move.promotion != null ->
                "Promosi pion ($san) memberikan keunggulan material besar." to "Promoting ($san) creates a decisive material advantage."
            hangingAfter.isNotEmpty() -> {
                val sq = hangingAfter.first()
                val pieceNameId = after.board[sq]?.type?.displayNameId ?: "bidak"
                val pieceNameEn = after.board[sq]?.type?.displayNameEn ?: "piece"
                "Perhatian: setelah $san, $pieceNameId di ${sq.toAlgebraic()} tidak terlindungi." to
                    "Warning: after $san, your $pieceNameEn on ${sq.toAlgebraic()} is left undefended."
            }
            move.isCapture -> {
                val captured = before.board[move.to]?.type
                val nameId = captured?.displayNameId ?: "bidak"
                val nameEn = captured?.displayNameEn ?: "piece"
                "Langkah $san menangkap $nameId lawan dan memperkuat kendali posisi." to "$san captures enemy $nameEn and improves positional control."
            }
            enemyHanging.isNotEmpty() -> {
                val target = enemyHanging.first()
                val nameId = after.board[target]?.type?.displayNameId ?: "bidak"
                val nameEn = after.board[target]?.type?.displayNameEn ?: "piece"
                "Bagus: $san membuka ancaman terhadap $nameId lawan di ${target.toAlgebraic()}." to
                    "Strong: $san threatens the undefended $nameEn on ${target.toAlgebraic()}."
            }
            move.to in listOf(Square(3, 3), Square(4, 3), Square(3, 4), Square(4, 4)) ->
                "Langkah $san menguasai pusat papan untuk membuka ruang gerak bidak." to "$san controls the center and opens lines for your pieces."
            else ->
                "Langkah $san mengembangkan koordinasi bidak secara solid." to "$san improves piece coordination solidly."
        }
    }

    fun inspectPosition(state: GameState): CoachInsight {
        val side = state.sideToMove
        val hanging = findHangingPieces(state, side)
        if (hanging.isNotEmpty()) {
            val sq = hanging.first()
            val nameId = state.board[sq]?.type?.displayNameId ?: "bidak"
            val nameEn = state.board[sq]?.type?.displayNameEn ?: "piece"
            return CoachInsight(
                titleId = "Ancaman Terdeteksi",
                titleEn = "Threat Detected",
                adviceId = "$nameId Anda di ${sq.toAlgebraic()} sedang diserang dan belum terlindungi. Pertimbangkan untuk mengamankannya.",
                adviceEn = "Your $nameEn on ${sq.toAlgebraic()} is attacked and undefended. Consider securing it first.",
                hangingSquares = hanging,
                recommendedDrill = "Puzzle"
            )
        }
        val enemyHanging = findHangingPieces(state, side.opposite())
        if (enemyHanging.isNotEmpty()) {
            val sq = enemyHanging.first()
            val nameId = state.board[sq]?.type?.displayNameId ?: "bidak"
            val nameEn = state.board[sq]?.type?.displayNameEn ?: "piece"
            return CoachInsight(
                titleId = "Peluang Taktis",
                titleEn = "Tactical Opportunity",
                adviceId = "$nameId lawan di ${sq.toAlgebraic()} tidak terlindungi — periksa jalur tangkapan yang aman.",
                adviceEn = "Opponent's $nameEn on ${sq.toAlgebraic()} is undefended — look for a safe capture.",
                hangingSquares = enemyHanging,
                recommendedDrill = "Puzzle"
            )
        }
        if (state.board.size <= 12) {
            return CoachInsight(
                titleId = "Fase Endgame",
                titleEn = "Endgame Phase",
                adviceId = "Aktifkan raja menuju pusat dan dorong pion bebas (passed pawn) dengan hati-hati.",
                adviceEn = "Centralize your king and support passed pawns carefully.",
                recommendedDrill = "Endgame"
            )
        }
        return if (state.fullMoveNumber <= 8) {
            CoachInsight(
                titleId = "Fase Pembukaan",
                titleEn = "Opening Phase",
                adviceId = "Utamakan kontrol pusat, keluarkan kuda dan gajah, lalu amankan raja dengan rokade.",
                adviceEn = "Prioritize central control, develop knights and bishops, and castle early.",
                recommendedDrill = "Opening"
            )
        } else {
            CoachInsight(
                titleId = "Posisi Seimbang",
                titleEn = "Balanced Position",
                adviceId = "Cari kelemahan struktur pion lawan dan aktifkan benteng pada lajur terbuka.",
                adviceEn = "Look for pawn structure weaknesses and place rooks on open files.",
                recommendedDrill = "Puzzle"
            )
        }
    }
}
