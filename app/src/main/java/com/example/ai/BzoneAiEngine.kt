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
import com.example.engine.ChessEngine
import com.example.engine.FenCodec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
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
    val avgCpLoss: Int,
    val accuracyPercent: Int = 100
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

/**
 * BZONE AI CORE V5 — Negamax + Alpha-Beta + Iterative Deepening + Move Ordering
 * + Zobrist Transposition Table + Quiescence Search + PV + Multi-PV + Human-like Selection.
 */
class BzoneAiEngine(
    private val evaluator: PositionEvaluatorContract = PositionEvaluator
) {

    private val transpositionTable = HashMap<Long, TTEntry>(16384)
    private var lastTtMode: GameMode? = null
    private val killerMoves = Array(24) { arrayOfNulls<String>(2) }
    private val historyTable = Array(2) { Array(80) { IntArray(80) } }
    private var deadlineMs = 0L
    private var nodes = 0L
    private var maxTtEntries = DEFAULT_MAX_TT_ENTRIES
    @Volatile private var cancelled = false

    private data class TTEntry(
        val key: Long,
        val depth: Int,
        val score: Int,
        val flag: Int,
        val bestMoveUci: String?
    )

    fun cancelSearch() {
        cancelled = true
    }

    fun clearMemory() {
        transpositionTable.clear()
        killerMoves.forEach { it.fill(null) }
        historyTable.forEach { side -> side.forEach { it.fill(0) } }
    }

    /** Full V5 search returning move, centipawn score, depth, NPS, PV, and Multi-PV candidates. */
    suspend fun searchWithStats(
        state: GameState,
        profile: PersonalityProfile = PersonalityProfile.BZ_STRATEGIST,
        weights: EvalWeights = EvalWeights.DEFAULT,
        level: BzoneAiLevel = BzoneAiLevel.INTERMEDIATE,
        maxTimeMs: Long = level.thinkTimeMs,
        maxDepthOverride: Int? = null,
        memoryEntriesCap: Int = DEFAULT_MAX_TT_ENTRIES,
        multiPvCount: Int = 1,
        rngSeed: Long? = null
    ): SearchResult = withContext(Dispatchers.Default) {
        cancelled = false
        maxTtEntries = memoryEntriesCap.coerceIn(2_048, 96_000)
        val startNs = System.nanoTime()
        val rng = if (rngSeed != null) Random(rngSeed) else Random.Default

        val visibleState = ChessEngine.maskStateForSide(state, state.sideToMove)
        val moves = ChessEngine.generateLegalMoves(visibleState)
        if (moves.isEmpty()) {
            return@withContext SearchResult(null, 0, 0, 0L, 1L, 0L)
        }
        if (moves.size == 1) {
            return@withContext SearchResult(moves.first(), 0, 1, 1L, 1L, 1000L, listOf(moves.first().toUci()))
        }

        // V13.0: Opening Book strictly gated by level calibration so beginners don't play GM theory
        val cal = level.calibration
        val useSampling = cal.sampleChancePercent > 0 || cal.blunderChancePercent > 0
        if (cal.useOpeningBook) {
            val useBookChance = (0.45f + profile.openingDiversity / 200f).coerceIn(0.25f, 0.95f)
            if (rng.nextFloat() < useBookChance) {
                val bookUci = OpeningBook.findBookMoveUci(visibleState)
                if (bookUci != null) {
                    val bookMove = moves.firstOrNull { it.toUci() == bookUci }
                    if (bookMove != null) {
                        val elapsed = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
                        return@withContext SearchResult(
                            bestMove = bookMove,
                            scoreCp = 0,
                            depthReached = 1,
                            nodes = 1L,
                            elapsedMs = elapsed,
                            nps = 1000L,
                            principalVariation = listOf(bookMove.toUci()),
                            usedBook = true
                        )
                    }
                }
            }
        }

        val isEndgame = state.board.size <= 12
        val baseDepth = maxDepthOverride ?: (level.searchDepth + if (isEndgame) level.endgameDepthBonus else 0)
        val maxDepth = when (state.mode) {
            GameMode.CRAZYHOUSE -> baseDepth.coerceAtMost(2)
            GameMode.CAPABLANCA -> baseDepth.coerceAtMost(2)
            else -> baseDepth.coerceIn(1, 5)
        }

        if (lastTtMode != state.mode || transpositionTable.size > maxTtEntries) {
            transpositionTable.clear()
            historyTable.forEach { side -> side.forEach { it.fill(0) } }
            lastTtMode = state.mode
        } else {
            // V7.5 History aging: preserve useful cutoff ordering across turns while decaying old scores
            for (s in 0..1) {
                for (f in 0 until 80) {
                    val row = historyTable[s][f]
                    for (t in 0 until 80) {
                        row[t] = row[t] shr 1
                    }
                }
            }
        }
        killerMoves.forEach { it.fill(null) }
        nodes = 0L
        deadlineMs = System.currentTimeMillis() + maxTimeMs.coerceAtLeast(60L)

        val rootKey = ZobristHash.compute(visibleState)
        var bestMove = moves.first()
        var bestScore = 0
        var depthReached = 0
        var preferredRootUci: String? = transpositionTable[rootKey]?.bestMoveUci
        var scoredRoot: List<Pair<ChessMove, Int>> = emptyList()

        for (depth in 1..maxDepth) {
            currentCoroutineContext().ensureActive()
            if ((cancelled || System.currentTimeMillis() >= deadlineMs) && depth > 1) break

            val candidates = orderMoves(visibleState, moves, preferredRootUci, ply = 0).take(
                if (state.mode == GameMode.CRAZYHOUSE) 24 else 48
            )
            // Aspiration window only for deterministic single-best-line searches
            val useAspiration = !useSampling && multiPvCount <= 1 && depth >= 3 && abs(bestScore) < MATE_SCORE - 100
            var windowAlpha = if (useAspiration) (bestScore - 65).coerceAtLeast(-INF) else -INF
            var windowBeta = if (useAspiration) (bestScore + 65).coerceAtMost(INF) else INF

            var currentScores = mutableListOf<Pair<ChessMove, Int>>()
            var topMove = bestMove
            var topScore = -INF

            var reSearchCount = 0
            while (true) {
                currentScores = mutableListOf()
                var alpha = windowAlpha
                val beta = windowBeta
                topMove = bestMove
                topScore = -INF

                for (move in candidates) {
                    if ((cancelled || System.currentTimeMillis() >= deadlineMs) && currentScores.isNotEmpty()) break
                    val after = ChessEngine.applyMoveRaw(visibleState, move)
                    val nextKey = FenCodec.positionKey(after)
                    val afterWithCount = after.copy(
                        positionCounts = after.positionCounts + (nextKey to ((after.positionCounts[nextKey] ?: 0) + 1))
                    )
                    val nextStatus = ChessEngine.computeStatus(afterWithCount)
                    val rawScore = if (nextStatus.isTerminal) {
                        terminalScore(nextStatus, visibleState.sideToMove, depth)
                    } else {
                        -negamax(
                            afterWithCount, depth - 1, -beta, -alpha, profile, weights,
                            ply = 1, allowNull = !useSampling,
                            useQuiescence = cal.useQuiescence, qDepthMax = cal.quiescenceDepth
                        )
                    }
                    // Slight repetition-avoidance nudge based on patience
                    val repeatPenalty = if (ChessEngine.isClassicOr960(visibleState.mode) &&
                        (afterWithCount.positionCounts[nextKey] ?: 0) >= 2 &&
                        rawScore > -100
                    ) (14 + profile.aggression / 5) else 0
                    val score = rawScore - repeatPenalty

                    currentScores.add(move to score)
                    if (score > topScore) {
                        topScore = score
                        topMove = move
                    }
                    // V13.0: Keep root alpha open when sampling or Multi-PV so runner-up moves are accurately scored
                    if (!useSampling && multiPvCount <= 1 && score > alpha) alpha = score
                }

                // Re-search with full window if aspiration window failed high/low
                val timedOut = cancelled || System.currentTimeMillis() >= deadlineMs
                if (useAspiration && !timedOut && reSearchCount == 0 && (topScore <= windowAlpha || topScore >= windowBeta)) {
                    windowAlpha = -INF
                    windowBeta = INF
                    reSearchCount++
                } else {
                    break
                }
            }

            if (currentScores.isNotEmpty()) {
                scoredRoot = currentScores.sortedByDescending { it.second }
                bestMove = topMove
                bestScore = topScore
                depthReached = depth
                preferredRootUci = topMove.toUci()
                if (transpositionTable.size < maxTtEntries) {
                    transpositionTable[rootKey] = TTEntry(rootKey, depth, topScore, TT_EXACT, preferredRootUci)
                }
                if (abs(topScore) >= MATE_SCORE - 50) break
            }
        }

        // V13.0: Calibrated probabilistic move selection (decoupled from personality strength leak)
        var chosenMove = bestMove
        var chosenScore = bestScore
        if (scoredRoot.size > 1 && useSampling) {
            val topScore = scoredRoot.first().second
            val isForcedMate = abs(topScore) >= MATE_SCORE - 50
            if (!isForcedMate) {
                val poolLimit = cal.rootPoolSize.coerceIn(1, scoredRoot.size)
                val blunderRoll = rng.nextInt(100)
                if (cal.blunderChancePercent > 0 && blunderRoll < cal.blunderChancePercent) {
                    // Genuine beginner/novice oversight: pick uniformly from weaker half of candidate pool
                    val pool = scoredRoot.take(poolLimit)
                    val startIdx = (pool.size / 3).coerceAtLeast(1).coerceAtMost(pool.lastIndex)
                    val pick = pool[startIdx + rng.nextInt(pool.size - startIdx)]
                    chosenMove = pick.first
                    chosenScore = pick.second
                } else {
                    // Slight personality style nudge strictly bounded so beginners stay beginner-level
                    val creativityNudge = ((profile.creativity - 50) / 10).coerceIn(-4, 6)
                    val effectiveSampleChance = (cal.sampleChancePercent + creativityNudge).coerceIn(0, 95)
                    if (rng.nextInt(100) < effectiveSampleChance) {
                        val pool = scoredRoot.take(poolLimit)
                        val temp = cal.temperatureCp.coerceAtLeast(12).toDouble()
                        val weightsArr = DoubleArray(pool.size) { i ->
                            val diff = (pool[i].second - topScore).coerceAtLeast(-1200).toDouble()
                            kotlin.math.exp(diff / temp)
                        }
                        val sumW = weightsArr.sum()
                        var target = rng.nextDouble() * sumW
                        var pickedIdx = 0
                        for (i in weightsArr.indices) {
                            target -= weightsArr[i]
                            if (target <= 0.0) {
                                pickedIdx = i
                                break
                            }
                        }
                        chosenMove = pool[pickedIdx].first
                        chosenScore = pool[pickedIdx].second
                    }
                }
            }
        }

        val pv = extractPv(visibleState, chosenMove, depthReached.coerceAtMost(4))
        val multiPvLines = if (multiPvCount > 1 && scoredRoot.isNotEmpty()) {
            scoredRoot.take(multiPvCount).map { (mv, sc) ->
                PvLine(mv, mv.toUci(), sc, extractPv(visibleState, mv, 3))
            }
        } else {
            listOf(PvLine(chosenMove, chosenMove.toUci(), chosenScore, pv))
        }

        val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
        val nps = (nodes * 1000L) / elapsedMs
        SearchResult(
            bestMove = chosenMove,
            scoreCp = chosenScore,
            depthReached = depthReached.coerceAtLeast(1),
            nodes = nodes,
            elapsedMs = elapsedMs,
            nps = nps,
            principalVariation = pv,
            multiPv = multiPvLines,
            usedBook = false
        )
    }

    /** Legacy API retained for compatibility across Match, Analysis, and existing tests. */
    suspend fun chooseBestMove(
        state: GameState,
        difficulty: AiDifficulty,
        personality: AiPersonality
    ): ChessMove? = searchWithStats(
        state = state,
        profile = PersonalityProfile.fromLegacy(personality),
        weights = EvalWeights.DEFAULT,
        level = BzoneAiLevel.fromLegacy(difficulty),
        maxTimeMs = difficulty.thinkTimeMs,
        maxDepthOverride = difficulty.depth
    ).bestMove

    suspend fun getCoachHint(
        state: GameState,
        personality: AiPersonality = AiPersonality.BALANCED,
        profile: PersonalityProfile? = null,
        weights: EvalWeights = EvalWeights.DEFAULT
    ): CoachHint? = withContext(Dispatchers.Default) {
        val activeProfile = profile ?: PersonalityProfile.fromLegacy(personality)
        val search = searchWithStats(
            state = state,
            profile = activeProfile,
            weights = weights,
            level = BzoneAiLevel.INTERMEDIATE,
            multiPvCount = 3
        )
        val best = search.bestMove ?: return@withContext null
        val after = ChessEngine.makeMove(state, best)
        val san = after.history.lastOrNull()?.san ?: best.toUci()
        val evalWhite = evaluator.evaluateSideToMove(after, activeProfile, weights) *
            if (after.sideToMove == PieceColor.WHITE) 1 else -1

        val report = BzoneCoach.explainMove(state, after, best, san)
        CoachHint(best, san, evalWhite, report.first, report.second)
    }

    suspend fun evaluateWhitePerspective(
        state: GameState,
        profile: PersonalityProfile = PersonalityProfile.BZ_STRATEGIST,
        weights: EvalWeights = EvalWeights.DEFAULT
    ): Int = withContext(Dispatchers.Default) {
        when (val status = state.status) {
            is GameStatus.Checkmate -> if (status.winner == PieceColor.WHITE) MATE_SCORE else -MATE_SCORE
            is GameStatus.VariantWin -> if (status.winner == PieceColor.WHITE) MATE_SCORE else -MATE_SCORE
            is GameStatus.Resigned -> if (status.winner == PieceColor.WHITE) MATE_SCORE else -MATE_SCORE
            is GameStatus.Timeout -> if (status.winner == PieceColor.WHITE) MATE_SCORE else -MATE_SCORE
            is GameStatus.Draw, is GameStatus.Stalemate -> 0
            else -> {
                val score = evaluator.evaluateSideToMove(state, profile, weights)
                if (state.sideToMove == PieceColor.WHITE) score else -score
            }
        }
    }

    fun summarizeAnalysis(items: List<MoveAnalysisItem>): MatchSummary {
        if (items.isEmpty()) return MatchSummary(0, 0, 0, 0, 0, 0, 100)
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
        val avg = totalCp / items.size
        // Standard exponential ACPL-to-accuracy estimate clamped to [0, 100]
        val rawAcc = 103.1668 * kotlin.math.exp(-0.004354 * avg) - 3.1669
        val accuracy = (rawAcc + 0.5).toInt().coerceIn(0, 100)
        return MatchSummary(best, good, inaccuracy, mistake, blunder, avg, accuracy)
    }

    suspend fun analyzeMatch(
        history: List<MoveRecord>,
        mode: GameMode
    ): List<MoveAnalysisItem> = withContext(Dispatchers.Default) {
        if (history.isEmpty()) return@withContext emptyList()
        val results = mutableListOf<MoveAnalysisItem>()
        history.forEachIndexed { idx, rec ->
            currentCoroutineContext().ensureActive()
            val before = FenCodec.fromFen(rec.fenBefore, mode)
            val after = FenCodec.fromFen(rec.fenAfter, mode)
            val mover = rec.mover

            val search = searchWithStats(
                state = before,
                profile = PersonalityProfile.BZ_MASTER,
                weights = EvalWeights.DEFAULT,
                level = BzoneAiLevel.APPRENTICE,
                maxTimeMs = 260L,
                maxDepthOverride = 2
            )
            val bestMove = search.bestMove
            val bestAfter = bestMove?.let { ChessEngine.makeMove(before, it) }
            val bestEvalForMover = bestAfter?.let { -evaluator.evaluateSideToMove(it, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT) } ?: 0
            val actualEvalForMover = -evaluator.evaluateSideToMove(after, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT)
            val beforeEvalForMover = evaluator.evaluateSideToMove(before, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT)
            val cpLoss = (bestEvalForMover - actualEvalForMover).coerceAtLeast(0)

            val label = when {
                bestMove != null && bestMove.toUci() == rec.move.toUci() -> "Best"
                cpLoss < 40 -> "Good"
                cpLoss < 110 -> "Inaccuracy"
                cpLoss < 240 -> "Mistake"
                else -> "Blunder"
            }
            val betterSan = if (label != "Best" && bestAfter != null) bestAfter.history.lastOrNull()?.san else null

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

    private fun extractPv(rootState: GameState, firstMove: ChessMove, maxPlies: Int): List<String> {
        val pv = mutableListOf(firstMove.toUci())
        var cur = ChessEngine.applyMoveRaw(rootState, firstMove)
        for (i in 1 until maxPlies) {
            val tt = transpositionTable[ZobristHash.compute(cur)] ?: break
            val uci = tt.bestMoveUci ?: break
            val legal = ChessEngine.generateLegalMoves(cur).firstOrNull { it.toUci() == uci } ?: break
            pv.add(uci)
            cur = ChessEngine.applyMoveRaw(cur, legal)
        }
        return pv
    }

    private fun negamax(
        state: GameState,
        depthInit: Int,
        alphaInit: Int,
        betaInit: Int,
        profile: PersonalityProfile,
        weights: EvalWeights,
        ply: Int,
        allowNull: Boolean = true,
        useQuiescence: Boolean = true,
        qDepthMax: Int = 3
    ): Int {
        nodes++
        val status = ChessEngine.computeStatus(state)
        if (status.isTerminal) return terminalScore(status, state.sideToMove, depthInit)
        if (nodes % 256L == 0L && (cancelled || System.currentTimeMillis() >= deadlineMs)) {
            return evaluator.evaluateSideToMove(state, profile, weights)
        }

        val isClassicLike = ChessEngine.isClassicOr960(state.mode) || state.mode == GameMode.THREE_CHECK
        val inCheck = isClassicLike && ChessEngine.isKingInCheck(state, state.sideToMove)
        // Check extension (+1 ply capped at ply < 10)
        val depth = if (inCheck && ply < 10) depthInit + 1 else depthInit

        if (depth <= 0) {
            return if (!useQuiescence || qDepthMax <= 0 || state.mode == GameMode.CRAZYHOUSE || state.mode == GameMode.ATOMIC) {
                evaluator.evaluateSideToMove(state, profile, weights)
            } else {
                quiescence(state, alphaInit, betaInit, profile, weights, qDepth = qDepthMax)
            }
        }

        var alpha = alphaInit
        val beta = betaInit
        val key = ZobristHash.compute(state)
        val cached = transpositionTable[key]
        if (cached != null && cached.key == key && cached.depth >= depth) {
            when (cached.flag) {
                TT_EXACT -> return cached.score
                TT_LOWER -> if (cached.score > alpha) alpha = cached.score
                TT_UPPER -> if (cached.score < beta) return cached.score
            }
            if (alpha >= beta) return cached.score
        }

        // Reverse Futility Pruning (RFP) at shallow depths when static eval comfortably exceeds beta
        if (isClassicLike && !inCheck && depth in 1..2 && ply > 0 && beta < MATE_SCORE - 100) {
            val staticEval = evaluator.evaluateSideToMove(state, profile, weights)
            val margin = 135 * depth
            if (staticEval - margin >= beta) return staticEval
        }

        // Null-Move Pruning (safe classic positions only, outside check and endgame)
        if (allowNull && isClassicLike && !inCheck && depth >= 3 && ply > 0 && state.board.size > 10 && beta < MATE_SCORE - 100) {
            val nullState = state.copy(
                sideToMove = state.sideToMove.opposite(),
                enPassantTarget = null
            )
            val nmpR = if (depth >= 5) 3 else 2
            val nullScore = -negamax(
                nullState, depth - 1 - nmpR, -beta, -beta + 1, profile, weights,
                ply + 1, allowNull = false, useQuiescence = useQuiescence, qDepthMax = qDepthMax
            )
            if (nullScore >= beta) return beta
        }

        val rawMoves = ChessEngine.generateLegalMoves(state)
        if (rawMoves.isEmpty()) return 0
        val moves = orderMoves(state, rawMoves, cached?.bestMoveUci, ply).take(
            if (state.mode == GameMode.CRAZYHOUSE) 18 else 32
        )

        val alphaOrig = alpha
        val sideIdx = if (state.sideToMove == PieceColor.WHITE) 0 else 1
        var best = -INF
        var bestUci: String? = null
        for ((moveIdx, move) in moves.withIndex()) {
            val after = ChessEngine.applyMoveRaw(state, move)
            val isQuiet = !move.isCapture && move.promotion == null && !move.isDrop
            val givesCheck = isClassicLike && ChessEngine.isKingInCheck(after, after.sideToMove)

            val score = if (moveIdx >= 4 && depth >= 3 && isQuiet && !inCheck && !givesCheck) {
                // Late Move Reduction (LMR) with automatic full-depth re-search on improvement
                val reduced = -negamax(
                    after, depth - 2, -alpha - 1, -alpha, profile, weights,
                    ply + 1, allowNull = true, useQuiescence = useQuiescence, qDepthMax = qDepthMax
                )
                if (reduced > alpha) {
                    -negamax(
                        after, depth - 1, -beta, -alpha, profile, weights,
                        ply + 1, allowNull = true, useQuiescence = useQuiescence, qDepthMax = qDepthMax
                    )
                } else {
                    reduced
                }
            } else {
                -negamax(
                    after, depth - 1, -beta, -alpha, profile, weights,
                    ply + 1, allowNull = true, useQuiescence = useQuiescence, qDepthMax = qDepthMax
                )
            }

            if (score > best) {
                best = score
                bestUci = move.toUci()
            }
            if (score > alpha) alpha = score
            if (alpha >= beta) {
                if (isQuiet) {
                    if (ply in killerMoves.indices) {
                        killerMoves[ply][1] = killerMoves[ply][0]
                        killerMoves[ply][0] = move.toUci()
                    }
                    val fIdx = (move.from.rank * state.width + move.from.file).coerceIn(0, 79)
                    val tIdx = (move.to.rank * state.width + move.to.file).coerceIn(0, 79)
                    historyTable[sideIdx][fIdx][tIdx] = (historyTable[sideIdx][fIdx][tIdx] + depth * depth).coerceAtMost(40_000)
                }
                break
            }
        }
        if (transpositionTable.size < maxTtEntries) {
            val flag = when {
                best <= alphaOrig -> TT_UPPER
                best >= beta -> TT_LOWER
                else -> TT_EXACT
            }
            transpositionTable[key] = TTEntry(key, depth, best, flag, bestUci)
        }
        return best
    }

    private fun quiescence(
        state: GameState,
        alphaInit: Int,
        beta: Int,
        profile: PersonalityProfile,
        weights: EvalWeights,
        qDepth: Int
    ): Int {
        nodes++
        val standPat = evaluator.evaluateSideToMove(state, profile, weights)
        if (qDepth <= 0 || (nodes % 256L == 0L && (cancelled || System.currentTimeMillis() >= deadlineMs))) {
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

        val isClassicLike = ChessEngine.isClassicOr960(state.mode) || state.mode == GameMode.THREE_CHECK
        val deltaMargin = 200
        for (mv in captures) {
            if (isClassicLike && mv.promotion == null) {
                val victimValue = state.board[mv.to]?.type?.baseValue ?: 100
                // Delta pruning: skip captures that cannot plausibly raise alpha
                if (standPat + victimValue + deltaMargin < alpha) continue
            }
            val after = ChessEngine.applyMoveRaw(state, mv)
            val score = -quiescence(after, -beta, -alpha, profile, weights, qDepth - 1)
            if (score >= beta) return beta
            if (score > alpha) alpha = score
        }
        return alpha
    }

    private fun terminalScore(status: GameStatus, perspective: PieceColor, depth: Int): Int = when (status) {
        is GameStatus.Checkmate -> if (status.winner == perspective) MATE_SCORE + depth else -(MATE_SCORE + depth)
        is GameStatus.VariantWin -> if (status.winner == perspective) MATE_SCORE + depth else -(MATE_SCORE + depth)
        is GameStatus.Timeout -> if (status.winner == perspective) MATE_SCORE + depth else -(MATE_SCORE + depth)
        is GameStatus.Resigned -> if (status.winner == perspective) MATE_SCORE + depth else -(MATE_SCORE + depth)
        else -> 0
    }

    private fun orderMoves(
        state: GameState,
        moves: List<ChessMove>,
        preferredUci: String? = null,
        ply: Int = 0
    ): List<ChessMove> {
        val k1 = if (ply in killerMoves.indices) killerMoves[ply][0] else null
        val k2 = if (ply in killerMoves.indices) killerMoves[ply][1] else null
        val sideIdx = if (state.sideToMove == PieceColor.WHITE) 0 else 1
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
            } else if (!move.isDrop) {
                val fIdx = (move.from.rank * state.width + move.from.file).coerceIn(0, 79)
                val tIdx = (move.to.rank * state.width + move.to.file).coerceIn(0, 79)
                score += (historyTable[sideIdx][fIdx][tIdx] / 60).coerceAtMost(500)
            }
            if (move.promotion != null) score += 800 + move.promotion.baseValue
            if (move.isCastleKingSide || move.isCastleQueenSide) score += 120
            val centerF = abs(move.to.file - (state.width - 1) / 2.0)
            val centerR = abs(move.to.rank - (state.height - 1) / 2.0)
            score += ((8.0 - centerF - centerR) * 6).toInt()
            score
        }
    }

    companion object {
        private const val INF = 1_000_000
        private const val MATE_SCORE = 50_000
        private const val DEFAULT_MAX_TT_ENTRIES = 24_576
        private const val TT_EXACT = 0
        private const val TT_LOWER = 1
        private const val TT_UPPER = 2

        /** Maps AiDifficulty.ADAPTIVE to a concrete difficulty level based on local adaptive rating (1..6). */
        fun resolveEffectiveDifficulty(requested: AiDifficulty, adaptiveLevel: Int): AiDifficulty {
            if (requested != AiDifficulty.ADAPTIVE) return requested
            return when (adaptiveLevel.coerceIn(1, 6)) {
                1 -> AiDifficulty.BEGINNER
                2 -> AiDifficulty.EASY
                3 -> AiDifficulty.MEDIUM
                4 -> AiDifficulty.HARD
                5 -> AiDifficulty.EXPERT
                else -> AiDifficulty.MASTER
            }
        }
    }
}
