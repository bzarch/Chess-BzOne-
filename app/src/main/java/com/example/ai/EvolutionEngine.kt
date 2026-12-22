package com.example.ai

import com.example.core.model.GameMode
import com.example.core.model.GameStatus
import com.example.core.model.PieceColor
import com.example.engine.ChessEngine
import com.example.engine.FenCodec
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlin.math.sqrt
import kotlin.random.Random

enum class EvolutionVerdict(val labelId: String) {
    VERIFIED_PROMOTED("Terverifikasi & Dipromosikan"),
    UNVERIFIED("Belum Terverifikasi"),
    REJECTED("Ditolak")
}

data class EvolutionCycleResult(
    val parentWeights: EvalWeights,
    val bestCandidateWeights: EvalWeights,
    val candidateId: String,
    val trainScorePercent: Int,
    val validationScorePercent: Int,
    val validationGames: Int,
    val validationWins: Int,
    val validationDraws: Int,
    val validationLosses: Int,
    val verdict: EvolutionVerdict,
    val summaryId: String
)

/**
 * BZONE Evolution System V5 — Real offline evolutionary weight optimization:
 * Parent -> Mutate Candidates -> Training Matches (color-swapped) ->
 * Selection -> Separate Validation Matches -> Promote / Unverified / Reject.
 */
object EvolutionEngine {

    private val TRAIN_OPENINGS = listOf(
        "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1",
        "rnbqkbnr/pppppppp/8/8/3P4/8/PPP1PPPP/RNBQKBNR b KQkq d3 0 1",
        "r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R b KQkq - 3 3"
    )

    private val VALIDATION_OPENINGS = listOf(
        "rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR w KQkq c6 0 2",
        "rnbqkbnr/ppp2ppp/4p3/3p4/3PP3/8/PPP2PPP/RNBQKBNR w KQkq - 0 3",
        "rnbqkb1r/pppp1ppp/5n2/4p3/4P3/2N5/PPPP1PPP/R1BQKBNR w KQkq - 2 3"
    )

    fun mutateWeights(parent: EvalWeights, mutationRate: Float, seed: Long): EvalWeights {
        val rng = Random(seed)
        val rate = mutationRate.coerceIn(0.02f, 0.5f)
        fun delta(scale: Int): Int = ((rng.nextFloat() * 2f - 1f) * scale * rate).toInt()
        return parent.copy(
            pawnValue = parent.pawnValue + delta(16),
            knightValue = parent.knightValue + delta(40),
            bishopValue = parent.bishopValue + delta(40),
            rookValue = parent.rookValue + delta(50),
            queenValue = parent.queenValue + delta(70),
            centerControl = parent.centerControl + delta(14),
            mobilityWeight = parent.mobilityWeight + delta(8),
            kingSafetyShield = parent.kingSafetyShield + delta(14),
            bishopPairBonus = parent.bishopPairBonus + delta(20),
            passedPawnScale = parent.passedPawnScale + delta(14),
            isolatedPawnPenalty = parent.isolatedPawnPenalty + delta(12),
            doubledPawnPenalty = parent.doubledPawnPenalty + delta(12),
            rookOpenFileBonus = parent.rookOpenFileBonus + delta(16),
            rookSeventhBonus = parent.rookSeventhBonus + delta(16),
            endgameKingCenter = parent.endgameKingCenter + delta(12),
            checkBonus = parent.checkBonus + delta(16)
        ).clamped()
    }

    suspend fun runEvolutionCycle(
        parentWeights: EvalWeights,
        candidateCount: Int = 3,
        gamesPerPair: Int = 2,
        mutationRate: Float = 0.22f,
        maxPliesPerGame: Int = 56,
        seed: Long = System.currentTimeMillis(),
        onProgress: (Float, String) -> Unit = { _, _ -> }
    ): EvolutionCycleResult {
        val engine = BzoneAiEngine()
        val safeCandidates = candidateCount.coerceIn(1, 6)
        val safeGames = gamesPerPair.coerceIn(2, 6)
        var bestWeights = parentWeights
        var bestTrainScore = -1.0
        var bestCandidateIdx = 0

        val totalSteps = safeCandidates * safeGames + safeGames
        var doneSteps = 0

        // 1. Training phase: mutate & test against parent with swapped colors
        for (c in 0 until safeCandidates) {
            currentCoroutineContext().ensureActive()
            val candidate = mutateWeights(parentWeights, mutationRate, seed + c * 997L)
            var score = 0.0
            for (g in 0 until safeGames) {
                currentCoroutineContext().ensureActive()
                val candIsWhite = (g % 2 == 0)
                val fen = TRAIN_OPENINGS[g % TRAIN_OPENINGS.size]
                val res = playQuickMatch(
                    engine = engine,
                    fen = fen,
                    whiteWeights = if (candIsWhite) candidate else parentWeights,
                    blackWeights = if (candIsWhite) parentWeights else candidate,
                    maxPlies = maxPliesPerGame,
                    seed = seed + c * 31L + g
                )
                score += if (candIsWhite) res else (1.0 - res)
                doneSteps++
                onProgress(
                    doneSteps.toFloat() / totalSteps.toFloat(),
                    "Training kandidat ${c + 1}/$safeCandidates • game ${g + 1}/$safeGames"
                )
            }
            if (score > bestTrainScore) {
                bestTrainScore = score
                bestWeights = candidate
                bestCandidateIdx = c + 1
            }
        }

        val trainPct = ((bestTrainScore / safeGames) * 100).toInt().coerceIn(0, 100)

        // 2. Separate validation phase (different opening suite, swapped colors)
        var valWins = 0
        var valDraws = 0
        var valLosses = 0
        var valScore = 0.0
        for (g in 0 until safeGames) {
            currentCoroutineContext().ensureActive()
            val candIsWhite = (g % 2 == 0)
            val fen = VALIDATION_OPENINGS[g % VALIDATION_OPENINGS.size]
            val res = playQuickMatch(
                engine = engine,
                fen = fen,
                whiteWeights = if (candIsWhite) bestWeights else parentWeights,
                blackWeights = if (candIsWhite) parentWeights else bestWeights,
                maxPlies = maxPliesPerGame,
                seed = seed + 10_000L + g
            )
            val candRes = if (candIsWhite) res else (1.0 - res)
            valScore += candRes
            when {
                candRes >= 0.99 -> valWins++
                candRes <= 0.01 -> valLosses++
                else -> valDraws++
            }
            doneSteps++
            onProgress(
                doneSteps.toFloat() / totalSteps.toFloat(),
                "Validasi kandidat terbaik • game ${g + 1}/$safeGames"
            )
        }

        val valPct = ((valScore / safeGames) * 100).toInt().coerceIn(0, 100)
        // Statistical caution: never promote solely on a tiny sample win
        val p = valScore / safeGames
        val stdErr = if (safeGames > 1) sqrt((p * (1.0 - p)).coerceAtLeast(0.01) / safeGames) else 0.5
        val verdict = when {
            safeGames >= 4 && valPct >= 62 && (p - stdErr) > 0.45 -> EvolutionVerdict.VERIFIED_PROMOTED
            valPct > 50 -> EvolutionVerdict.UNVERIFIED
            else -> EvolutionVerdict.REJECTED
        }
        val summary = when (verdict) {
            EvolutionVerdict.VERIFIED_PROMOTED -> "Kandidat #$bestCandidateIdx lolos validasi ($valPct% di $safeGames game) dan dipromosikan."
            EvolutionVerdict.UNVERIFIED -> "Kandidat #$bestCandidateIdx unggul tipis ($valPct%), namun sampel $safeGames game belum cukup kuat secara statistik."
            EvolutionVerdict.REJECTED -> "Kandidat #$bestCandidateIdx belum melampaui induk ($valPct% validasi). Parameter induk dipertahankan."
        }

        return EvolutionCycleResult(
            parentWeights = parentWeights,
            bestCandidateWeights = bestWeights,
            candidateId = "cand_${bestCandidateIdx}_${seed % 10000}",
            trainScorePercent = trainPct,
            validationScorePercent = valPct,
            validationGames = safeGames,
            validationWins = valWins,
            validationDraws = valDraws,
            validationLosses = valLosses,
            verdict = verdict,
            summaryId = summary
        )
    }

    /** Returns White's score: 1.0 win, 0.5 draw, 0.0 loss. */
    private suspend fun playQuickMatch(
        engine: BzoneAiEngine,
        fen: String,
        whiteWeights: EvalWeights,
        blackWeights: EvalWeights,
        maxPlies: Int,
        seed: Long
    ): Double {
        var state = FenCodec.fromFen(fen, GameMode.STANDARD)
        var ply = 0
        while (!state.status.isTerminal && ply < maxPlies) {
            val weights = if (state.sideToMove == PieceColor.WHITE) whiteWeights else blackWeights
            val res = engine.searchWithStats(
                state = state,
                profile = PersonalityProfile.BZ_EVOLUTION,
                weights = weights,
                level = BzoneAiLevel.BEGINNER,
                maxTimeMs = 80L,
                maxDepthOverride = 1,
                rngSeed = seed + ply
            )
            val mv = res.bestMove ?: break
            state = ChessEngine.makeMove(state, mv)
            ply++
        }
        return when (val st = state.status) {
            is GameStatus.Checkmate -> if (st.winner == PieceColor.WHITE) 1.0 else 0.0
            is GameStatus.VariantWin -> if (st.winner == PieceColor.WHITE) 1.0 else 0.0
            is GameStatus.Draw, is GameStatus.Stalemate -> 0.5
            else -> {
                val evalW = PositionEvaluator.evaluateSideToMove(state, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT) *
                    if (state.sideToMove == PieceColor.WHITE) 1 else -1
                when {
                    evalW >= 180 -> 1.0
                    evalW <= -180 -> 0.0
                    else -> 0.5
                }
            }
        }
    }
}
