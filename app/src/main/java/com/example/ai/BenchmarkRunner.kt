package com.example.ai

import com.example.core.model.GameMode
import com.example.engine.ChessEngine
import com.example.engine.Perft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class BenchmarkReport(
    val perftDepth2Nodes: Long,
    val perftDepth2Ms: Long,
    val perftDepth2Nps: Long,
    val evalLatencyMicros: Long,
    val searchDepth: Int,
    val searchNodes: Long,
    val searchElapsedMs: Long,
    val searchNps: Long,
    val memoryUsedMb: Float,
    val timestampMs: Long = System.currentTimeMillis()
)

/** Real on-device / JVM benchmark measuring Perft, Search NPS, Evaluator latency, and Heap usage. */
object BenchmarkRunner {

    suspend fun runFullBenchmark(): BenchmarkReport = withContext(Dispatchers.Default) {
        val startState = ChessEngine.newGame(GameMode.STANDARD)

        // 1. Perft depth 2 (expected 400 nodes from standard start)
        val perftRes = Perft.run(startState, depth = 2)

        // 2. Evaluator latency (500 iterations)
        val iterations = 500
        val evalStartNs = System.nanoTime()
        var acc = 0
        for (i in 0 until iterations) {
            acc += PositionEvaluator.evaluateSideToMove(startState, PersonalityProfile.BZ_STRATEGIST, EvalWeights.DEFAULT)
        }
        val evalElapsedNs = (System.nanoTime() - evalStartNs).coerceAtLeast(1L)
        val evalMicros = (evalElapsedNs / 1000L) / iterations

        // 3. Search NPS (depth 2–3 real search)
        val engine = BzoneAiEngine()
        val searchRes = engine.searchWithStats(
            state = startState,
            profile = PersonalityProfile.BZ_MASTER,
            weights = EvalWeights.DEFAULT,
            level = BzoneAiLevel.INTERMEDIATE,
            maxTimeMs = 600L,
            maxDepthOverride = 2
        )

        // 4. Current JVM heap used
        val rt = Runtime.getRuntime()
        val usedBytes = (rt.totalMemory() - rt.freeMemory()).coerceAtLeast(0L)
        val usedMb = usedBytes / (1024f * 1024f)

        // Use acc subtly so optimizer doesn't discard loop
        val safeNodes = if (acc == Int.MIN_VALUE) -1L else searchRes.nodes

        BenchmarkReport(
            perftDepth2Nodes = perftRes.nodes,
            perftDepth2Ms = perftRes.elapsedMs,
            perftDepth2Nps = perftRes.nps,
            evalLatencyMicros = evalMicros,
            searchDepth = searchRes.depthReached,
            searchNodes = safeNodes,
            searchElapsedMs = searchRes.elapsedMs,
            searchNps = searchRes.nps,
            memoryUsedMb = usedMb
        )
    }
}
