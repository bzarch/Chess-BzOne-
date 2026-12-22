package com.example.engine

import com.example.core.model.GameState

data class PerftResult(
    val depth: Int,
    val nodes: Long,
    val elapsedMs: Long,
    val nps: Long,
    val divide: Map<String, Long> = emptyMap()
)

/** Legal move generator verification utility (perft & perft divide). */
object Perft {

    fun count(state: GameState, depth: Int): Long {
        if (depth <= 0) return 1L
        val moves = ChessEngine.generateLegalMoves(state)
        if (depth == 1) return moves.size.toLong()
        var total = 0L
        for (mv in moves) {
            val next = ChessEngine.applyMoveRaw(state, mv)
            total += count(next, depth - 1)
        }
        return total
    }

    fun run(state: GameState, depth: Int, includeDivide: Boolean = false): PerftResult {
        val startNs = System.nanoTime()
        val divideMap = if (includeDivide) LinkedHashMap<String, Long>() else emptyMap<String, Long>()
        val total: Long
        if (includeDivide && depth >= 1) {
            var sum = 0L
            val moves = ChessEngine.generateLegalMoves(state)
            val mutableDivide = divideMap as LinkedHashMap<String, Long>
            for (mv in moves) {
                val nodesForMove = if (depth == 1) 1L else count(ChessEngine.applyMoveRaw(state, mv), depth - 1)
                mutableDivide[mv.toUci()] = nodesForMove
                sum += nodesForMove
            }
            total = sum
        } else {
            total = count(state, depth)
        }
        val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
        val nps = (total * 1000L) / elapsedMs
        return PerftResult(
            depth = depth,
            nodes = total,
            elapsedMs = elapsedMs,
            nps = nps,
            divide = divideMap
        )
    }
}
