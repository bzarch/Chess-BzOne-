package com.example.ai

import com.example.core.model.GameMode
import com.example.core.model.GameState
import com.example.core.model.PieceColor
import com.example.core.model.PieceType
import com.example.core.model.Square
import com.example.engine.ChessEngine
import kotlin.math.abs

/**
 * Phase-aware classical position evaluator (opening / middlegame / endgame)
 * driven directly by trainable EvalWeights and 15-parameter PersonalityProfile.
 */
object PositionEvaluator : PositionEvaluatorContract {
    override val name: String = "BZONE Classical Evaluator V7.5"
    override val isNeuralActive: Boolean = false

    override fun evaluateSideToMove(
        state: GameState,
        profile: PersonalityProfile,
        weights: EvalWeights
    ): Int {
        val w = weights.clamped()
        val p = profile.clamped()
        val isAntichess = state.mode == GameMode.ANTICHESS

        // Tapered phase factor: 0 = endgame, 100 = opening/middlegame
        var nonPawnMaterial = 0
        var whiteBishops = 0
        var blackBishops = 0
        var whitePieceCount = 0
        var blackPieceCount = 0
        var whitePawnCount = 0
        var blackPawnCount = 0
        val whitePawnFiles = IntArray(state.width)
        val blackPawnFiles = IntArray(state.width)
        val whitePawnMaxRank = IntArray(state.width) { -1 }
        val blackPawnMinRank = IntArray(state.width) { state.height }
        var whiteMobilityApprox = 0
        var blackMobilityApprox = 0
        var whiteKingSq: Square? = null
        var blackKingSq: Square? = null

        for ((sq, piece) in state.board) {
            if (piece.color == PieceColor.WHITE) whitePieceCount++ else blackPieceCount++
            if (piece.type != PieceType.PAWN && piece.type != PieceType.KING) {
                nonPawnMaterial += piece.type.baseValue
            }
            if (piece.type == PieceType.BISHOP) {
                if (piece.color == PieceColor.WHITE) whiteBishops++ else blackBishops++
            } else if (piece.type == PieceType.PAWN && sq.file in 0 until state.width) {
                if (piece.color == PieceColor.WHITE) {
                    whitePawnCount++
                    whitePawnFiles[sq.file]++
                    if (sq.rank > whitePawnMaxRank[sq.file]) whitePawnMaxRank[sq.file] = sq.rank
                } else {
                    blackPawnCount++
                    blackPawnFiles[sq.file]++
                    if (sq.rank < blackPawnMinRank[sq.file]) blackPawnMinRank[sq.file] = sq.rank
                }
            } else if (piece.type == PieceType.KING) {
                if (piece.color == PieceColor.WHITE) whiteKingSq = sq else blackKingSq = sq
            }
        }

        val phase = (nonPawnMaterial / 62).coerceIn(0, 100) // ~6200 cp full set -> 100
        val endgameWeight = (100 - phase) / 100f
        val midWeight = phase / 100f

        // Personality multipliers mapped from 0..100
        val posScale = 0.65f + (p.positionalPreference / 100f) * 0.85f
        val matScale = 0.80f + (p.materialPreference / 100f) * 0.40f
        val aggScale = 0.55f + (p.aggression / 100f) * 0.95f
        val defScale = 0.55f + ((p.defense + p.kingSafety) / 200f) * 0.95f
        val endScale = 0.65f + (p.endgameSkill / 100f) * 0.80f
        val sacFactor = (p.sacrificePreference - 30) / 100f // encourages activity over small material loss

        var whiteScore = 0
        val halfW = (state.width - 1) / 2.0
        val halfH = (state.height - 1) / 2.0

        for ((sq, piece) in state.board) {
            val sign = if (piece.color == PieceColor.WHITE) 1 else -1
            val isWhite = piece.color == PieceColor.WHITE
            val baseVal = when (piece.type) {
                PieceType.PAWN -> w.pawnValue
                PieceType.KNIGHT -> w.knightValue
                PieceType.BISHOP -> w.bishopValue
                PieceType.ROOK -> w.rookValue
                PieceType.QUEEN -> w.queenValue
                PieceType.ARCHBISHOP -> w.knightValue + w.bishopValue - 10
                PieceType.CHANCELLOR -> w.rookValue + w.knightValue - 10
                PieceType.KING -> 0
            }

            if (isAntichess) {
                // Antichess: reward losing pieces and avoid high-mobility traps near end
                val advance = if (isWhite) sq.rank else (state.height - 1 - sq.rank)
                val antiPenalty = baseVal + (if (piece.type == PieceType.PAWN) advance * 8 else 25)
                whiteScore += sign * (-antiPenalty)
                continue
            }

            var valPiece = (baseVal * matScale).toInt()
            val centerDist = abs(sq.file - halfW) + abs(sq.rank - halfH)
            val centerRaw = ((state.width * 0.75) - centerDist).coerceAtLeast(0.0)
            val centerBonus = (centerRaw * w.centerControl * 0.55 * posScale).toInt()
            val advanceRank = if (isWhite) sq.rank else (state.height - 1 - sq.rank)

            when (piece.type) {
                PieceType.PAWN -> {
                    val filePawns = if (isWhite) whitePawnFiles else blackPawnFiles
                    val oppPawns = if (isWhite) blackPawnFiles else whitePawnFiles
                    val rankBonus = (advanceRank * (6 + endgameWeight * 9) * endScale).toInt()
                    val centerPawn = if (sq.file in 2..5 && advanceRank in 2..4) (w.centerControl * 0.9 * posScale).toInt() else 0
                    val isPassed = isPassedPawn(sq, isWhite, state.width, oppPawns, if (isWhite) blackPawnMinRank else whitePawnMaxRank)
                    val passedBonus = if (isPassed) (advanceRank * w.passedPawnScale * (0.7f + endgameWeight * 0.8f)).toInt() else 0
                    val leftHas = sq.file > 0 && filePawns[sq.file - 1] > 0
                    val rightHas = sq.file < state.width - 1 && filePawns[sq.file + 1] > 0
                    val isoPenalty = if (!leftHas && !rightHas) w.isolatedPawnPenalty else 0
                    val dupPenalty = if (filePawns[sq.file] > 1) w.doubledPawnPenalty else 0
                    valPiece += rankBonus + centerPawn + passedBonus - isoPenalty - dupPenalty
                    if (state.mode == GameMode.HORDE && isWhite) {
                        // Horde White pawns gain extra value pushing forward in connected phalanxes
                        val connected = if (leftHas || rightHas) 18 else 0
                        valPiece += connected + advanceRank * 14
                    }
                }
                PieceType.KNIGHT -> {
                    valPiece += (centerBonus * 1.45).toInt()
                    val mob = approxKnightMobility(state, sq)
                    if (isWhite) whiteMobilityApprox += mob else blackMobilityApprox += mob
                }
                PieceType.BISHOP -> {
                    valPiece += centerBonus + (advanceRank * 3)
                    val mob = if (sq.rank in 1..state.height - 2) 6 else 2
                    if (isWhite) whiteMobilityApprox += mob else blackMobilityApprox += mob
                }
                PieceType.ROOK -> {
                    val myPawns = if (isWhite) whitePawnFiles[sq.file] else blackPawnFiles[sq.file]
                    val oppPawns = if (isWhite) blackPawnFiles[sq.file] else whitePawnFiles[sq.file]
                    if (myPawns == 0) {
                        valPiece += if (oppPawns == 0) w.rookOpenFileBonus else (w.rookOpenFileBonus * 0.55).toInt()
                    }
                    if (advanceRank == state.height - 2) valPiece += (w.rookSeventhBonus * aggScale).toInt()
                    if (isWhite) whiteMobilityApprox += 5 else blackMobilityApprox += 5
                }
                PieceType.ARCHBISHOP, PieceType.CHANCELLOR -> {
                    valPiece += centerBonus + advanceRank * 4
                }
                PieceType.QUEEN -> {
                    valPiece += if (state.fullMoveNumber > 6) (centerBonus * 0.45).toInt() else -advanceRank * 6
                    // Slight aggression reward when queen stands near enemy king
                    val enemyKing = if (isWhite) blackKingSq else whiteKingSq
                    if (enemyKing != null && midWeight > 0.3f) {
                        val distK = abs(sq.file - enemyKing.file) + abs(sq.rank - enemyKing.rank)
                        valPiece += ((8 - distK).coerceAtLeast(0) * 4 * aggScale).toInt()
                    }
                }
                PieceType.KING -> {
                    when (state.mode) {
                        GameMode.KING_OF_THE_HILL -> {
                            val d = abs(sq.file - 3.5) + abs(sq.rank - 3.5)
                            valPiece += ((7.0 - d) * 62).toInt()
                            // Extra boost for standing in the 4 central squares (d4, e4, d5, e5)
                            if (sq.file in 3..4 && sq.rank in 3..4) valPiece += 900
                        }
                        GameMode.RACING_KINGS -> {
                            // Rank 7 (8th rank) is the finish line for both sides
                            valPiece += sq.rank * 170
                            if (sq.rank >= 6) valPiece += 260
                        }
                        GameMode.ATOMIC -> {
                            // In Atomic, adjacent friendly pieces near the king are explosion hazards
                            val friendlyNeighbors = countAdjacentPieces(state, sq, isWhite, friendlyOnly = true)
                            val enemyNeighbors = countAdjacentPieces(state, sq, isWhite, friendlyOnly = false)
                            valPiece -= friendlyNeighbors * 42
                            valPiece -= enemyNeighbors * 18
                            // Slightly prefer keeping king out of congested blast zones
                            valPiece += ((state.width * 0.5 - centerDist).toInt() * -4)
                        }
                        else -> {
                            // Midgame king safety with pawn shield vs endgame king centralization
                            val shieldCount = countPawnShield(state, sq, isWhite)
                            val midSafety = ((shieldCount * w.kingSafetyShield) * defScale +
                                if (advanceRank == 0 && (sq.file <= 2 || sq.file >= state.width - 2)) 26 else -advanceRank * 14).toInt()
                            val endCenter = (centerRaw * w.endgameKingCenter * endScale).toInt()
                            valPiece += (midSafety * midWeight + endCenter * endgameWeight).toInt()
                        }
                    }
                }
            }

            if (state.mode == GameMode.ATOMIC && piece.type != PieceType.KING && piece.type != PieceType.PAWN) {
                // Pieces near the enemy king create direct blast-mate threats
                val enemyKing = if (isWhite) blackKingSq else whiteKingSq
                if (enemyKing != null) {
                    val dist = abs(sq.file - enemyKing.file).coerceAtLeast(abs(sq.rank - enemyKing.rank))
                    if (dist <= 2) valPiece += 75
                    else if (dist == 3) valPiece += 30
                }
            }

            if (piece.isEvolved) valPiece += 90
            whiteScore += sign * valPiece
        }

        if (isAntichess) {
            // Fewer remaining pieces is strongly preferred in Antichess
            whiteScore += (blackPieceCount - whitePieceCount) * 180
        } else {
            // Bishop pair bonus
            if (whiteBishops >= 2) whiteScore += (w.bishopPairBonus * posScale).toInt()
            if (blackBishops >= 2) whiteScore -= (w.bishopPairBonus * posScale).toInt()

            // Mobility & initiative
            val mobBonus = (whiteMobilityApprox - blackMobilityApprox) * w.mobilityWeight
            whiteScore += (mobBonus * (1f + sacFactor * 0.6f)).toInt()

            // Exchange preference: slightly prefer keeping pieces when exchangePreference is low
            val totalPieces = state.board.size
            val exchangeTilt = ((p.exchangePreference - 50) / 50f) * (32 - totalPieces) * 1.2f
            if (state.sideToMove == PieceColor.WHITE) whiteScore += exchangeTilt.toInt() else whiteScore -= exchangeTilt.toInt()

            // Checks & tactical pressure
            val checkTilt = (w.checkBonus * (0.6f + aggScale * 0.6f)).toInt()
            if (state.mode != GameMode.ATOMIC && state.mode != GameMode.RACING_KINGS) {
                if (ChessEngine.isKingInCheck(state, PieceColor.BLACK)) whiteScore += checkTilt
                if (ChessEngine.isKingInCheck(state, PieceColor.WHITE)) whiteScore -= checkTilt
            }

            if (p.tacticalPreference >= 65) {
                whiteScore += (state.capturedByWhite.size - state.capturedByBlack.size) * 10
            }
        }

        // Variant-specific bonuses
        when (state.mode) {
            GameMode.CRAZYHOUSE -> {
                // Pocket pieces are highly dangerous tactical assets
                whiteScore += state.whitePocket.sumOf { (it.baseValue * 0.85).toInt() + 18 }
                whiteScore -= state.blackPocket.sumOf { (it.baseValue * 0.85).toInt() + 18 }
            }
            GameMode.THREE_CHECK -> {
                whiteScore += state.whiteChecksGiven * 260
                whiteScore -= state.blackChecksGiven * 260
                if (state.whiteChecksGiven >= 2) whiteScore += 220
                if (state.blackChecksGiven >= 2) whiteScore -= 220
            }
            GameMode.HORDE -> {
                // White wants to preserve horde mass & break through; Black wants to thin pawns fast
                whiteScore += (whitePawnCount - 20) * 35
                // Reward Black for destroying the horde
                whiteScore += blackPawnCount * 10
            }
            GameMode.ATOMIC -> {
                if (whiteKingSq == null && blackKingSq != null) whiteScore -= 40_000
                if (blackKingSq == null && whiteKingSq != null) whiteScore += 40_000
            }
            GameMode.FOG_OF_WAR -> {
                // Fog of War rewards central presence, mobile pieces, and shielded king against surprise attacks
                whiteScore += (whiteMobilityApprox - blackMobilityApprox) * 6
                if (whiteKingSq != null) whiteScore += countPawnShield(state, whiteKingSq, true) * 20
                if (blackKingSq != null) whiteScore -= countPawnShield(state, blackKingSq, false) * 20
            }
            GameMode.MYSTERY_CHESS -> {
                // Mystery Chess favors safe king + rapid development before disguises drop
                whiteScore += (whitePieceCount - blackPieceCount) * 25
                if (whiteKingSq != null && whiteKingSq.rank == 0) whiteScore += 28
                if (blackKingSq != null && blackKingSq.rank == state.height - 1) whiteScore -= 28
            }
            GameMode.EVOLUTION_CHESS -> {
                // Evolution Chess heavily rewards evolved pieces and pushing pawns to trigger evolution
                val wEvo = state.board.values.count { it.color == PieceColor.WHITE && it.isEvolved }
                val bEvo = state.board.values.count { it.color == PieceColor.BLACK && it.isEvolved }
                whiteScore += (wEvo - bEvo) * 140
            }
            GameMode.BZONE_POWER -> {
                // Reward intact king shield Square & piece coordination
                if (state.shieldedSquare != null) {
                    val shielded = state.board[state.shieldedSquare]
                    if (shielded != null) {
                        whiteScore += if (shielded.color == PieceColor.WHITE) 65 else -65
                    }
                }
                whiteScore += (whiteMobilityApprox - blackMobilityApprox) * 4
            }
            else -> Unit
        }

        // V7.5 Mini Endgame Mop-Up Knowledge (forces decisive mates in KRvK / KQvK / KPvK)
        if (!isAntichess && ChessEngine.isClassicOr960(state.mode) && whiteKingSq != null && blackKingSq != null && state.board.size <= 5) {
            val whiteWinsLoneKing = blackPieceCount == 1 && whitePieceCount >= 2 && nonPawnMaterial >= 450
            val blackWinsLoneKing = whitePieceCount == 1 && blackPieceCount >= 2 && nonPawnMaterial >= 450
            if (whiteWinsLoneKing || blackWinsLoneKing) {
                val loserKing = if (whiteWinsLoneKing) blackKingSq else whiteKingSq
                val winnerKing = if (whiteWinsLoneKing) whiteKingSq else blackKingSq
                val edgeDist = minOf(loserKing.file, state.width - 1 - loserKing.file, loserKing.rank, state.height - 1 - loserKing.rank)
                val centerPush = (3 - edgeDist).coerceAtLeast(0) * 48
                val kingDist = abs(winnerKing.file - loserKing.file) + abs(winnerKing.rank - loserKing.rank)
                val chaseBonus = (14 - kingDist).coerceAtLeast(0) * 16
                val mopUp = centerPush + chaseBonus
                whiteScore += if (whiteWinsLoneKing) mopUp else -mopUp
            }
        }

        return if (state.sideToMove == PieceColor.WHITE) whiteScore else -whiteScore
    }

    private fun countAdjacentPieces(
        state: GameState,
        center: Square,
        isWhite: Boolean,
        friendlyOnly: Boolean
    ): Int {
        val targetColor = if (friendlyOnly) {
            if (isWhite) PieceColor.WHITE else PieceColor.BLACK
        } else {
            if (isWhite) PieceColor.BLACK else PieceColor.WHITE
        }
        var c = 0
        for (df in -1..1) {
            for (dr in -1..1) {
                if (df == 0 && dr == 0) continue
                val sq = Square(center.file + df, center.rank + dr)
                val pc = state.board[sq] ?: continue
                if (pc.color == targetColor && pc.type != PieceType.PAWN) c++
            }
        }
        return c
    }

    private fun isPassedPawn(
        sq: Square,
        isWhite: Boolean,
        width: Int,
        oppCounts: IntArray,
        oppExtremeRanks: IntArray
    ): Boolean {
        for (f in (sq.file - 1).coerceAtLeast(0)..(sq.file + 1).coerceAtMost(width - 1)) {
            if (oppCounts[f] == 0) continue
            if (isWhite && oppExtremeRanks[f] > sq.rank) return false
            if (!isWhite && oppExtremeRanks[f] < sq.rank) return false
        }
        return true
    }

    private fun countPawnShield(state: GameState, kingSq: Square, isWhite: Boolean): Int {
        val dir = if (isWhite) 1 else -1
        val shieldRank = kingSq.rank + dir
        if (shieldRank !in 0 until state.height) return 0
        var count = 0
        val color = if (isWhite) PieceColor.WHITE else PieceColor.BLACK
        for (f in (kingSq.file - 1).coerceAtLeast(0)..(kingSq.file + 1).coerceAtMost(state.width - 1)) {
            val pc = state.board[Square(f, shieldRank)]
            if (pc != null && pc.color == color && pc.type == PieceType.PAWN) count++
        }
        return count
    }

    private fun approxKnightMobility(state: GameState, sq: Square): Int {
        var c = 0
        val d = listOf(1 to 2, 2 to 1, -1 to 2, -2 to 1, 1 to -2, 2 to -1, -1 to -2, -2 to -1)
        for ((df, dr) in d) {
            if (state.inBounds(sq.file + df, sq.rank + dr)) c++
        }
        return c
    }
}
