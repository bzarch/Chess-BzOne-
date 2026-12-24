package com.example.engine

import com.example.core.model.GameMode
import com.example.core.model.GameState
import com.example.core.model.GameStatus
import com.example.core.model.PieceColor

object PgnCodec {
    fun exportPgn(
        state: GameState,
        whiteName: String = "Player",
        blackName: String = "BZONE AI"
    ): String {
        val result = when (val s = state.status) {
            is GameStatus.Checkmate -> if (s.winner == PieceColor.WHITE) "1-0" else "0-1"
            is GameStatus.VariantWin -> if (s.winner == PieceColor.WHITE) "1-0" else "0-1"
            is GameStatus.Timeout -> if (s.winner == PieceColor.WHITE) "1-0" else "0-1"
            is GameStatus.Resigned -> if (s.winner == PieceColor.WHITE) "1-0" else "0-1"
            is GameStatus.Draw, is GameStatus.Stalemate -> "1/2-1/2"
            else -> "*"
        }
        return buildString {
            appendLine("[Event \"BZONE CHESS — ${state.mode.titleEn}\"]")
            appendLine("[Site \"Offline Strategy Arena\"]")
            appendLine("[White \"$whiteName\"]")
            appendLine("[Black \"$blackName\"]")
            appendLine("[Result \"$result\"]")
            if (state.mode != GameMode.STANDARD) {
                appendLine("[Variant \"${state.mode.titleEn}\"]")
            }
            val startFen = state.history.firstOrNull()?.fenBefore
                ?: if (state.history.isEmpty()) FenCodec.toFen(state) else null
            if (startFen != null && startFen != FenCodec.STANDARD_START_FEN) {
                appendLine("[SetUp \"1\"]")
                appendLine("[FEN \"$startFen\"]")
            }
            appendLine()
            val pairs = state.history.chunked(2)
            val movetext = pairs.mapIndexed { idx, pair ->
                val w = pair.getOrNull(0)?.san ?: ""
                val b = pair.getOrNull(1)?.san
                if (b != null) "${idx + 1}. $w $b" else "${idx + 1}. $w"
            }.joinToString(" ")
            append(movetext)
            if (movetext.isNotEmpty()) append(" ")
            append(result)
        }
    }

    fun importSanMoves(pgn: String, mode: GameMode = GameMode.STANDARD): GameState? {
        return try {
            val fenHeader = pgn.lines()
                .map { it.trim() }
                .firstOrNull { it.startsWith("[FEN ", ignoreCase = true) && it.endsWith("]") }
                ?.let { line ->
                    val firstQuote = line.indexOf('"')
                    val lastQuote = line.lastIndexOf('"')
                    if (firstQuote in 0 until lastQuote) line.substring(firstQuote + 1, lastQuote) else null
                }
            val cleaned = pgn.lines()
                .filterNot { it.trim().startsWith("[") }
                .joinToString(" ")
                .replace(Regex("\\{[^}]*\\}"), " ")
                .replace(Regex("\\d+\\.+"), " ")
                .replace(Regex("(^|\\s)(1-0|0-1|1/2-1/2|\\*)(?=\\s|$)"), " ")
                .trim()
            if (cleaned.isEmpty() && fenHeader.isNullOrBlank()) return null
            var state = if (!fenHeader.isNullOrBlank()) {
                FenCodec.fromFen(fenHeader, mode)
            } else {
                ChessEngine.newGame(mode)
            }
            if (cleaned.isNotEmpty()) {
                val tokens = cleaned.split(Regex("\\s+")).filter { it.isNotBlank() }
                for (token in tokens) {
                    val stripped = token.trimEnd('+', '#', '!', '?')
                    val matched = ChessEngine.generateLegalMoves(state).firstOrNull { mv ->
                        val after = ChessEngine.makeMove(state, mv)
                        val lastSan = after.history.lastOrNull()?.san?.trimEnd('+', '#', '!', '?')
                        lastSan == stripped || mv.toUci() == stripped.lowercase()
                    } ?: return null
                    state = ChessEngine.makeMove(state, matched)
                }
            }
            state
        } catch (_: Exception) {
            null
        }
    }
}
