package com.example.ai

import com.example.core.model.AiDifficulty
import com.example.core.model.AiPersonality
import com.example.core.model.ChessMove
import com.example.core.model.GameMode
import com.example.core.model.GameState
import com.example.core.model.GameStatus
import com.example.core.model.MoveAnalysisItem
import com.example.core.model.MoveRecord
import com.example.core.model.PieceColor
import com.example.core.model.PieceType
import com.example.core.model.Square
import com.example.engine.ChessEngine
import com.example.engine.FenCodec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.random.Random

data class CoachHint(
    val move: ChessMove,
    val san: String,
    val evalCentipawns: Int,
    val reasonId: String,
    val reasonEn: String
)

data class MatchSummary(
    val best: Int,
    val good: Int,
    val inaccuracy: Int,
    val mistake: Int,
    val blunder: Int,
    val avgCpLoss: Int
)

/** Deterministic 64-bit Zobrist hash generator for fast offline transposition table lookups */
object ZobristHash {
    private const val MAX_SQUARES = 80
    private val pieceKeys: Array<Array<LongArray>>
    private val sideToMoveKey: Long
    private val castleKeys = LongArray(4)
    private val epFileKeys = LongArray(10)
    private val modeKeys = LongArray(GameMode.entries.size.coerceAtLeast(32))
    private val whiteChecksKeys = LongArray(4)
    private val blackChecksKeys = LongArray(4)

    init {
        val rng = Random(0x00000000B204E31L)
        pieceKeys = Array(2) {
            Array(PieceType.entries.size) {
                LongArray(MAX_SQUARES) { rng.nextLong() }
            }
        }
        sideToMoveKey = rng.nextLong()
        for (i in castleKeys.indices) castleKeys[i] = rng.nextLong()
        for (i in epFileKeys.indices) epFileKeys[i] = rng.nextLong()
        for (i in modeKeys.indices) modeKeys[i] = rng.nextLong()
        for (i in 0..3) {
            whiteChecksKeys[i] = rng.nextLong()
            blackChecksKeys[i] = rng.nextLong()
        }
    }

    fun compute(state: GameState): Long {
        var h = modeKeys[state.mode.ordinal % modeKeys.size]
        for ((sq, piece) in state.board) {
            val sqIdx = sq.rank * state.width + sq.file
            if (sqIdx in 0 until MAX_SQUARES) {
                val c = if (piece.color == PieceColor.WHITE) 0 else 1
                h = h xor pieceKeys[c][piece.type.ordinal][sqIdx]
            }
        }
        if (state.sideToMove == PieceColor.BLACK) h = h xor sideToMoveKey
        val cr = state.castling
        if (cr.whiteKingSide) h = h xor castleKeys[0]
        if (cr.whiteQueenSide) h = h xor castleKeys[1]
        if (cr.blackKingSide) h = h xor castleKeys[2]
        if (cr.blackQueenSide) h = h xor castleKeys[3]
        state.enPassantTarget?.let { ep ->
            if (ep.file in epFileKeys.indices) h = h xor epFileKeys[ep.file]
        }
        if (state.mode == GameMode.THREE_CHECK) {
            h = h xor whiteChecksKeys[state.whiteChecksGiven.coerceIn(0, 3)]
            h = h xor blackChecksKeys[state.blackChecksGiven.coerceIn(0, 3)]
        }
        return h
    }
}

class BzoneAiEngine {

    private val transpositionTable = HashMap<Long, TTEntry>(16384)
    private var lastTtMode: GameMode? = null
    private val killerMoves = Array(20) { arrayOfNulls<String>(2) }
    private var deadlineMs = 0L
    private var nodes = 0

    private data class TTEntry(
        val key: Long,
        val depth: Int,
        val score: Int,
        val flag: Int,
        val bestMoveUci: String?
    )

    suspend fun chooseBestMove(
        state: GameState,
        difficulty: AiDifficulty,
        personality: AiPersonality
    ): ChessMove? = withContext(Dispatchers.Default) {
        val visibleState = ChessEngine.maskStateForSide(state, state.sideToMove)
        val moves = ChessEngine.generateLegalMoves(visibleState)
        if (moves.isEmpty()) return@withContext null
        if (moves.size == 1) return@withContext moves.first()

        // Use offline Opening Book on Medium+ for rich, natural openings
        if (difficulty.level >= 2 && personality != AiPersonality.RANDOMIZED) {
            val bookUci = OpeningBook.findBookMoveUci(visibleState)
            if (bookUci != null) {
                val bookMove = moves.firstOrNull { it.toUci() == bookUci }
                if (bookMove != null) return@withContext bookMove
            }
        }

        // Cap branching explosion on Crazyhouse / Capablanca so UI stays snappy
        val maxDepth = when (state.mode) {
            GameMode.CRAZYHOUSE -> difficulty.depth.coerceAtMost(2)
            GameMode.CAPABLANCA -> difficulty.depth.coerceAtMost(2)
            else -> difficulty.depth
        }

        if (personality == AiPersonality.RANDOMIZED && Random.nextFloat() < 0.4f) {
            return@withContext moves.random()
        }

        if (lastTtMode != state.mode || transpositionTable.size > MAX_TT_ENTRIES) {
            transpositionTable.clear()
            lastTtMode = state.mode
        }
        killerMoves.forEach { it.fill(null) }
        nodes = 0
        deadlineMs = System.currentTimeMillis() + difficulty.thinkTimeMs

        val rootKey = ZobristHash.compute(visibleState)
        var bestMove = moves.first()
        var preferredRootUci: String? = transpositionTable[rootKey]?.bestMoveUci
        var scoredRoot = emptyList<Pair<ChessMove, Int>>()

        for (depth in 1..maxDepth) {
            if (System.currentTimeMillis() >= deadlineMs && depth > 1) break
            val candidates = orderMoves(visibleState, moves, preferredRootUci, ply = 0).take(
                if (state.mode == GameMode.CRAZYHOUSE) 28 else 48
            )
            val currentScores = mutableListOf<Pair<ChessMove, Int>>()
            var alpha = -INF
            val beta = INF
            var topMove = bestMove
            var topScore = -INF

            for (move in candidates) {
                if (System.currentTimeMillis() >= deadlineMs && currentScores.isNotEmpty()) break
                val after = ChessEngine.applyMoveRaw(visibleState, move)
                val nextStatus = ChessEngine.computeStatus(after)
                val score = if (nextStatus.isTerminal) {
                    terminalScore(nextStatus, visibleState.sideToMove, depth)
                } else {
                    -negamax(after, depth - 1, -beta, -alpha, personality, ply = 1)
                }
                currentScores.add(move to score)
                if (score > topScore) {
                    topScore = score
                    topMove = move
                }
                if (score > alpha) alpha = score
            }
            if (currentScores.isNotEmpty()) {
                scoredRoot = currentScores
                bestMove = topMove
                preferredRootUci = topMove.toUci()
                if (transpositionTable.size < MAX_TT_ENTRIES) {
                    transpositionTable[rootKey] = TTEntry(rootKey, depth, topScore, TT_EXACT, preferredRootUci)
                }
                if (abs(topScore) >= MATE_SCORE - 50) break
            }
        }

        // Apply slight human-like inaccuracy noise for lower difficulties
        if (difficulty.randomnessCentipawns > 0 && scoredRoot.size > 1) {
            val sorted = scoredRoot.sortedByDescending { it.second }
            val bestScore = sorted.first().second
            val pool = sorted.filter { bestScore - it.second <= difficulty.randomnessCentipawns }
            if (pool.isNotEmpty()) {
                return@withContext pool.random().first
            }
        }
        bestMove
    }

    suspend fun getCoachHint(
        state: GameState,
        personality: AiPersonality = AiPersonality.BALANCED
    ): CoachHint? = withContext(Dispatchers.Default) {
        val best = chooseBestMove(state, AiDifficulty.MEDIUM, personality) ?: return@withContext null
        val after = ChessEngine.makeMove(state, best)
        val san = after.history.lastOrNull()?.san ?: best.toUci()
        val eval = evaluate(after, personality) * if (after.sideToMove == PieceColor.WHITE) 1 else -1

        val (reasonId, reasonEn) = buildCoachExplanation(state, after, best, san)
        CoachHint(best, san, eval, reasonId, reasonEn)
    }

    suspend fun evaluateWhitePerspective(state: GameState): Int = withContext(Dispatchers.Default) {
        val status = state.status
        when (status) {
            is GameStatus.Checkmate -> if (status.winner == PieceColor.WHITE) MATE_SCORE else -MATE_SCORE
            is GameStatus.VariantWin -> if (status.winner == PieceColor.WHITE) MATE_SCORE else -MATE_SCORE
            is GameStatus.Resigned -> if (status.winner == PieceColor.WHITE) MATE_SCORE else -MATE_SCORE
            is GameStatus.Timeout -> if (status.winner == PieceColor.WHITE) MATE_SCORE else -MATE_SCORE
            is GameStatus.Draw, is GameStatus.Stalemate -> 0
            else -> {
                val score = evaluate(state, AiPersonality.BALANCED)
                if (state.sideToMove == PieceColor.WHITE) score else -score
            }
        }
    }

    fun summarizeAnalysis(items: List<MoveAnalysisItem>): MatchSummary {
        if (items.isEmpty()) return MatchSummary(0, 0, 0, 0, 0, 0)
        var best = 0; var good = 0; var inaccuracy = 0; var mistake = 0; var blunder = 0
        var totalCp = 0
        for (it in items) {
            totalCp += it.centipawnLoss
            when (it.label) {
                "Best" -> best++
                "Good" -> good++
                "Inaccuracy" -> inaccuracy++
                "Mistake" -> mistake++
                "Blunder" -> blunder++
            }
        }
        return MatchSummary(best, good, inaccuracy, mistake, blunder, totalCp / items.size)
    }

    suspend fun analyzeMatch(
        history: List<MoveRecord>,
        mode: GameMode
    ): List<MoveAnalysisItem> = withContext(Dispatchers.Default) {
        if (history.isEmpty()) return@withContext emptyList()
        val results = mutableListOf<MoveAnalysisItem>()
        history.forEachIndexed { idx, rec ->
            val before = FenCodec.fromFen(rec.fenBefore, mode)
            val after = FenCodec.fromFen(rec.fenAfter, mode)
            val mover = rec.mover

            val bestMove = chooseBestMove(before, AiDifficulty.EASY, AiPersonality.BALANCED)
            val bestAfter = bestMove?.let { ChessEngine.makeMove(before, it) }
            val bestEvalForMover = bestAfter?.let {
                val e = evaluate(it, AiPersonality.BALANCED)
                -e // since sideToMove flipped
            } ?: 0

            val actualEvalForMover = -evaluate(after, AiPersonality.BALANCED)
            val beforeEvalForMover = evaluate(before, AiPersonality.BALANCED)
            val cpLoss = (bestEvalForMover - actualEvalForMover).coerceAtLeast(0)

            val label = when {
                bestMove != null && bestMove.toUci() == rec.move.toUci() -> "Best"
                cpLoss < 40 -> "Good"
                cpLoss < 110 -> "Inaccuracy"
                cpLoss < 240 -> "Mistake"
                else -> "Blunder"
            }

            val betterSan = if (label != "Best" && bestAfter != null) {
                bestAfter.history.lastOrNull()?.san
            } else null

            val evalBeforeW = if (mover == PieceColor.WHITE) beforeEvalForMover else -beforeEvalForMover
            val evalAfterW = if (mover == PieceColor.WHITE) actualEvalForMover else -actualEvalForMover

            results.add(
                MoveAnalysisItem(
                    moveIndex = idx + 1,
                    san = rec.san,
                    mover = mover,
                    evalBefore = evalBeforeW.coerceIn(-1500, 1500),
                    evalAfter = evalAfterW.coerceIn(-1500, 1500),
                    centipawnLoss = cpLoss,
                    label = label,
                    betterMoveSan = betterSan
                )
            )
        }
        results
    }

    private fun negamax(
        state: GameState,
        depth: Int,
        alphaInit: Int,
        betaInit: Int,
        personality: AiPersonality,
        ply: Int
    ): Int {
        nodes++
        val status = ChessEngine.computeStatus(state)
        if (status.isTerminal) return terminalScore(status, state.sideToMove, depth)
        if (nodes % 256 == 0 && System.currentTimeMillis() >= deadlineMs) {
            return evaluate(state, personality)
        }
        if (depth <= 0) {
            return if (state.mode == GameMode.CRAZYHOUSE || state.mode == GameMode.ATOMIC) {
                evaluate(state, personality)
            } else {
                quiescence(state, alphaInit, betaInit, personality, qDepth = 3)
            }
        }

        var alpha = alphaInit
        var beta = betaInit
        val key = ZobristHash.compute(state)
        val cached = transpositionTable[key]
        if (cached != null && cached.key == key && cached.depth >= depth) {
            when (cached.flag) {
                TT_EXACT -> return cached.score
                TT_LOWER -> if (cached.score > alpha) alpha = cached.score
                TT_UPPER -> if (cached.score < beta) beta = cached.score
            }
            if (alpha >= beta) return cached.score
        }

        val rawMoves = ChessEngine.generateLegalMoves(state)
        if (rawMoves.isEmpty()) return 0

        val moves = orderMoves(state, rawMoves, cached?.bestMoveUci, ply).take(
            if (state.mode == GameMode.CRAZYHOUSE) 18 else 32
        )

        val alphaOrig = alpha
        var best = -INF
        var bestUci: String? = null
        for (move in moves) {
            val after = ChessEngine.applyMoveRaw(state, move)
            val score = -negamax(after, depth - 1, -beta, -alpha, personality, ply + 1)
            if (score > best) {
                best = score
                bestUci = move.toUci()
            }
            if (score > alpha) alpha = score
            if (alpha >= beta) {
                if (!move.isCapture && ply in killerMoves.indices) {
                    killerMoves[ply][1] = killerMoves[ply][0]
                    killerMoves[ply][0] = move.toUci()
                }
                break
            }
        }
        if (transpositionTable.size < MAX_TT_ENTRIES) {
            val flag = when {
                best <= alphaOrig -> TT_UPPER
                best >= beta -> TT_LOWER
                else -> TT_EXACT
            }
            transpositionTable[key] = TTEntry(key, depth, best, flag, bestUci)
        }
        return best
    }

    /** Capture-only horizon extension to eliminate tactical blunders at search leaves */
    private fun quiescence(
        state: GameState,
        alphaInit: Int,
        beta: Int,
        personality: AiPersonality,
        qDepth: Int
    ): Int {
        nodes++
        val standPat = evaluate(state, personality)
        if (qDepth <= 0 || (nodes % 256 == 0 && System.currentTimeMillis() >= deadlineMs)) {
            return standPat
        }
        var alpha = alphaInit
        if (standPat >= beta) return beta
        if (standPat > alpha) alpha = standPat

        val captures = ChessEngine.generateLegalMoves(state)
            .filter { it.isCapture || it.promotion != null }
            .sortedByDescending { mv ->
                val victim = state.board[mv.to]?.type?.baseValue ?: 100
                val attacker = state.board[mv.from]?.type?.baseValue ?: 100
                victim - attacker / 10
            }
            .take(8)

        for (mv in captures) {
            val after = ChessEngine.applyMoveRaw(state, mv)
            val score = -quiescence(after, -beta, -alpha, personality, qDepth - 1)
            if (score >= beta) return beta
            if (score > alpha) alpha = score
        }
        return alpha
    }

    private fun terminalScore(status: GameStatus, perspective: PieceColor, depth: Int): Int {
        return when (status) {
            is GameStatus.Checkmate -> if (status.winner == perspective) MATE_SCORE + depth else -(MATE_SCORE + depth)
            is GameStatus.VariantWin -> if (status.winner == perspective) MATE_SCORE + depth else -(MATE_SCORE + depth)
            is GameStatus.Timeout -> if (status.winner == perspective) MATE_SCORE + depth else -(MATE_SCORE + depth)
            is GameStatus.Resigned -> if (status.winner == perspective) MATE_SCORE + depth else -(MATE_SCORE + depth)
            else -> 0
        }
    }

    private fun orderMoves(
        state: GameState,
        moves: List<ChessMove>,
        preferredUci: String? = null,
        ply: Int = 0
    ): List<ChessMove> {
        val k1 = if (ply in killerMoves.indices) killerMoves[ply][0] else null
        val k2 = if (ply in killerMoves.indices) killerMoves[ply][1] else null
        return moves.sortedByDescending { move ->
            val uci = move.toUci()
            var score = 0
            if (preferredUci != null && uci == preferredUci) score += 10000
            if (move.isCapture) {
                val victim = state.board[move.to]?.type?.baseValue ?: 100
                val attacker = state.board[move.from]?.type?.baseValue ?: 100
                score += 1000 + victim - (attacker / 10)
            } else if (uci == k1) {
                score += 750
            } else if (uci == k2) {
                score += 700
            }
            if (move.promotion != null) score += 800 + move.promotion.baseValue
            if (move.isCastleKingSide || move.isCastleQueenSide) score += 120
            val centerF = abs(move.to.file - (state.width - 1) / 2.0)
            val centerR = abs(move.to.rank - (state.height - 1) / 2.0)
            score += ((8.0 - centerF - centerR) * 6).toInt()
            score
        }
    }

    private fun evaluate(state: GameState, personality: AiPersonality): Int {
        val side = state.sideToMove
        var whiteScore = 0
        val wCenterFactor = when (personality) {
            AiPersonality.POSITIONAL -> 1.45f
            AiPersonality.DEFENSIVE -> 0.9f
            AiPersonality.AGGRESSIVE -> 1.15f
            else -> 1.0f
        }

        val isAntichess = state.mode == GameMode.ANTICHESS

        for ((sq, piece) in state.board) {
            val sign = if (piece.color == PieceColor.WHITE) 1 else -1
            var valPiece = if (isAntichess) -piece.type.baseValue / 2 else piece.type.baseValue

            if (!isAntichess) {
                val centerDist = abs(sq.file - (state.width - 1) / 2.0) + abs(sq.rank - (state.height - 1) / 2.0)
                val centerBonus = ((6.0 - centerDist).coerceAtLeast(0.0) * 6.0 * wCenterFactor).toInt()
                val advanceRank = if (piece.color == PieceColor.WHITE) sq.rank else (state.height - 1 - sq.rank)

                when (piece.type) {
                    PieceType.PAWN -> valPiece += advanceRank * 10 + centerBonus
                    PieceType.KNIGHT -> valPiece += centerBonus * 2
                    PieceType.BISHOP -> valPiece += centerBonus + (advanceRank * 3)
                    PieceType.ROOK -> valPiece += if (advanceRank >= 6) 22 else 0
                    PieceType.ARCHBISHOP, PieceType.CHANCELLOR -> valPiece += centerBonus + advanceRank * 4
                    PieceType.QUEEN -> valPiece += if (state.fullMoveNumber > 6) centerBonus / 2 else 0
                    PieceType.KING -> {
                        if (state.mode == GameMode.KING_OF_THE_HILL) {
                            val d = abs(sq.file - 3.5) + abs(sq.rank - 3.5)
                            valPiece += ((7.0 - d) * 45).toInt()
                        } else if (state.mode == GameMode.RACING_KINGS) {
                            valPiece += advanceRank * 120
                        } else if (state.fullMoveNumber < 16) {
                            // King safety: reward staying on back rank & away from center
                            valPiece += if (advanceRank == 0 && (sq.file <= 2 || sq.file >= 6)) 35 else -advanceRank * 15
                        }
                    }
                }
                if (piece.isEvolved) valPiece += 90
            }
            whiteScore += sign * valPiece
        }

        // Crazyhouse pocket bonus
        if (state.mode == GameMode.CRAZYHOUSE) {
            whiteScore += state.whitePocket.sumOf { (it.baseValue * 0.72).toInt() }
            whiteScore -= state.blackPocket.sumOf { (it.baseValue * 0.72).toInt() }
        }

        // Three-check bonus
        if (state.mode == GameMode.THREE_CHECK) {
            whiteScore += state.whiteChecksGiven * 220
            whiteScore -= state.blackChecksGiven * 220
        }

        // Aggressive / Defensive personality tilt
        when (personality) {
            AiPersonality.AGGRESSIVE -> {
                if (ChessEngine.isKingInCheck(state, PieceColor.BLACK)) whiteScore += 45
                if (ChessEngine.isKingInCheck(state, PieceColor.WHITE)) whiteScore -= 45
            }
            AiPersonality.TACTICAL -> {
                whiteScore += (state.capturedByWhite.size - state.capturedByBlack.size) * 18
            }
            else -> Unit
        }

        return if (side == PieceColor.WHITE) whiteScore else -whiteScore
    }

    private fun buildCoachExplanation(
        before: GameState,
        after: GameState,
        move: ChessMove,
        san: String
    ): Pair<String, String> = when {
        after.status is GameStatus.Checkmate ->
            "Langkah $san menghasilkan skakmat langsung!" to "$san delivers immediate checkmate!"
        after.status is GameStatus.Check ->
            "Langkah $san menekan raja lawan dengan skak dan mengambil tempo." to "$san puts the king in check and gains tempo."
        move.isCastleKingSide || move.isCastleQueenSide ->
            "Rokade ($san) mengamankan raja sekaligus mengaktifkan benteng." to "Castling ($san) secures your king and activates the rook."
        move.promotion != null ->
            "Promosi pion ($san) secara drastis meningkatkan keunggulan material." to "Promoting ($san) creates a decisive material advantage."
        move.isCapture -> {
            val captured = before.board[move.to]?.type
            val nameId = captured?.displayNameId ?: "bidak"
            val nameEn = captured?.displayNameEn ?: "a piece"
            "Langkah $san menangkap $nameId lawan dan memperkuat kendali posisi." to "$san captures enemy $nameEn and improves positional control."
        }
        move.to in listOf(Square(3, 3), Square(4, 3), Square(3, 4), Square(4, 4)) ->
            "Langkah $san menguasai pusat papan untuk membuka ruang serang." to "$san fights for the center and improves piece activity."
        else ->
            "Langkah $san mengembangkan koordinasi bidak secara solid." to "$san improves piece coordination solidly."
    }

    companion object {
        private const val INF = 1_000_000
        private const val MATE_SCORE = 50_000
        private const val MAX_TT_ENTRIES = 32_768
        private const val TT_EXACT = 0
        private const val TT_LOWER = 1
        private const val TT_UPPER = 2
    }
}
