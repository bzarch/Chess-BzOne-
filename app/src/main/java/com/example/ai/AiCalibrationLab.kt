package com.example.ai

import com.example.core.model.GameMode
import com.example.core.model.GameStatus
import com.example.core.model.PieceColor
import com.example.engine.ChessEngine

/**
 * V13.0 Headless AI Calibration Lab.
 * Runs deterministic mini-matches between two [BzoneAiLevel] tiers to verify:
 * 1) Higher tiers genuinely outperform lower tiers after calibration.
 * 2) 100% of chosen moves are strictly legal.
 * 3) Accurate average ply counts and real think timings.
 */
data class CalibrationReport(
    val levelA: BzoneAiLevel,
    val levelB: BzoneAiLevel,
    val games: Int,
    val winsA: Int,
    val winsB: Int,
    val draws: Int,
    val avgPlies: Double,
    val avgThinkMsA: Double,
    val avgThinkMsB: Double,
    val legalMovesOnly: Boolean
) {
    /** Points score for levelA out of [games] (win=1.0, draw=0.5). */
    val scoreA: Double get() = winsA + draws * 0.5
    val scoreRatioA: Double get() = if (games <= 0) 0.0 else scoreA / games
}

object AiCalibrationLab {
    suspend fun runMatchup(
        levelA: BzoneAiLevel,
        levelB: BzoneAiLevel,
        games: Int = 4,
        maxPlies: Int = 90,
        profileA: PersonalityProfile = PersonalityProfile.BZ_STRATEGIST,
        profileB: PersonalityProfile = PersonalityProfile.BZ_STRATEGIST,
        thinkTimeOverrideMs: Long? = null,
        seedBase: Long = 1300L
    ): CalibrationReport {
        val engineA = BzoneAiEngine()
        val engineB = BzoneAiEngine()
        var winsA = 0
        var winsB = 0
        var draws = 0
        var totalPlies = 0
        var totalMsA = 0L
        var movesA = 0
        var totalMsB = 0L
        var movesB = 0
        var allLegal = true

        val safeGames = games.coerceAtLeast(1)
        for (g in 0 until safeGames) {
            val aIsWhite = (g % 2 == 0)
            var state = ChessEngine.newGame(GameMode.STANDARD)
            var plies = 0
            while (!state.status.isTerminal && plies < maxPlies) {
                val turnIsA = (state.sideToMove == PieceColor.WHITE) == aIsWhite
                val engine = if (turnIsA) engineA else engineB
                val level = if (turnIsA) levelA else levelB
                val profile = if (turnIsA) profileA else profileB
                val result = engine.searchWithStats(
                    state = state,
                    profile = profile,
                    level = level,
                    maxTimeMs = thinkTimeOverrideMs ?: level.thinkTimeMs,
                    memoryEntriesCap = 8_192,
                    rngSeed = seedBase + g * 1000L + plies
                )
                val move = result.bestMove ?: break
                val legalSet = ChessEngine.generateLegalMoves(state).map { it.toUci() }.toSet()
                if (move.toUci() !in legalSet) {
                    allLegal = false
                    break
                }
                if (turnIsA) {
                    totalMsA += result.elapsedMs
                    movesA++
                } else {
                    totalMsB += result.elapsedMs
                    movesB++
                }
                state = ChessEngine.makeMove(state, move)
                plies++
            }
            totalPlies += plies
            when (val status = state.status) {
                is GameStatus.Checkmate -> {
                    val aWon = (status.winner == PieceColor.WHITE) == aIsWhite
                    if (aWon) winsA++ else winsB++
                }
                is GameStatus.VariantWin -> {
                    val aWon = (status.winner == PieceColor.WHITE) == aIsWhite
                    if (aWon) winsA++ else winsB++
                }
                else -> draws++
            }
        }

        return CalibrationReport(
            levelA = levelA,
            levelB = levelB,
            games = safeGames,
            winsA = winsA,
            winsB = winsB,
            draws = draws,
            avgPlies = totalPlies.toDouble() / safeGames,
            avgThinkMsA = if (movesA > 0) totalMsA.toDouble() / movesA else 0.0,
            avgThinkMsB = if (movesB > 0) totalMsB.toDouble() / movesB else 0.0,
            legalMovesOnly = allLegal
        )
    }
}
