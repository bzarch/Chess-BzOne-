package com.example.engine

import com.example.core.model.CastlingRights
import com.example.core.model.ChessPiece
import com.example.core.model.GameMode
import com.example.core.model.GameState
import com.example.core.model.PieceColor
import com.example.core.model.PieceType
import com.example.core.model.Square

object FenCodec {
    const val STANDARD_START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
    const val CAPABLANCA_START_FEN = "rnabqkbcnr/pppppppppp/10/10/10/10/PPPPPPPPPP/RNABQKBCNR w KQkq - 0 1"
    const val HORDE_START_FEN = "rnbqkbnr/pppppppp/8/1PP2PP1/PPPPPPPP/PPPPPPPP/PPPPPPPP/PPPPPPPP w kq - 0 1"
    const val RACING_KINGS_START_FEN = "8/8/8/8/8/8/krbnNBRK/qrbnNBRQ w - - 0 1"

    fun positionKey(state: GameState): String {
        val boardPart = serializeBoard(state)
        val side = if (state.sideToMove == PieceColor.WHITE) "w" else "b"
        val castle = buildString {
            if (state.castling.whiteKingSide) append('K')
            if (state.castling.whiteQueenSide) append('Q')
            if (state.castling.blackKingSide) append('k')
            if (state.castling.blackQueenSide) append('q')
            if (isEmpty()) append('-')
        }
        val ep = state.enPassantTarget?.toAlgebraic() ?: "-"
        return "$boardPart $side $castle $ep"
    }

    fun toFen(state: GameState): String =
        "${positionKey(state)} ${state.halfMoveClock} ${state.fullMoveNumber}"

    private fun serializeBoard(state: GameState): String = buildString {
        for (rank in state.height - 1 downTo 0) {
            var empty = 0
            for (file in 0 until state.width) {
                val p = state.board[Square(file, rank)]
                if (p == null) {
                    empty++
                } else {
                    if (empty > 0) {
                        append(empty)
                        empty = 0
                    }
                    append(p.fenChar())
                }
            }
            if (empty > 0) append(empty)
            if (rank > 0) append('/')
        }
    }

    fun fromFen(fen: String, mode: GameMode = GameMode.STANDARD): GameState {
        val parts = fen.trim().split(Regex("\\s+"))
        val rows = parts[0].split('/')
        val height = rows.size
        val width = if (mode == GameMode.CAPABLANCA) 10 else computeRowWidth(rows.firstOrNull().orEmpty())
        val board = mutableMapOf<Square, ChessPiece>()

        rows.forEachIndexed { rowIdx, rowStr ->
            val rank = height - 1 - rowIdx
            var file = 0
            var i = 0
            while (i < rowStr.length) {
                val c = rowStr[i]
                if (c.isDigit()) {
                    var num = c - '0'
                    if (i + 1 < rowStr.length && rowStr[i + 1].isDigit()) {
                        num = num * 10 + (rowStr[i + 1] - '0')
                        i++
                    }
                    file += num
                } else {
                    val color = if (c.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
                    val type = PieceType.fromChar(c)
                    if (type != null) {
                        val isMysteryHidden = mode == GameMode.MYSTERY_CHESS &&
                            type != PieceType.PAWN && type != PieceType.KING &&
                            (rank == 0 || rank == height - 1)
                        board[Square(file, rank)] = ChessPiece(
                            color = color,
                            type = type,
                            hasMoved = false,
                            revealed = !isMysteryHidden,
                            hiddenAs = if (isMysteryHidden) PieceType.PAWN else null
                        )
                    }
                    file++
                }
                i++
            }
        }

        val sideToMove = if (parts.getOrNull(1) == "b") PieceColor.BLACK else PieceColor.WHITE
        val castleStr = parts.getOrNull(2) ?: "-"
        val wKingFile = board.entries.firstOrNull { it.value.color == PieceColor.WHITE && it.value.type == PieceType.KING }?.key?.file ?: 4
        val bKingFile = board.entries.firstOrNull { it.value.color == PieceColor.BLACK && it.value.type == PieceType.KING }?.key?.file ?: 4
        val wRooks = board.entries.filter { it.value.color == PieceColor.WHITE && it.value.type == PieceType.ROOK && it.key.rank == 0 }.map { it.key.file }.sorted()
        val bRooks = board.entries.filter { it.value.color == PieceColor.BLACK && it.value.type == PieceType.ROOK && it.key.rank == height - 1 }.map { it.key.file }.sorted()

        val castling = CastlingRights(
            whiteKingSide = castleStr.contains('K'),
            whiteQueenSide = castleStr.contains('Q'),
            blackKingSide = castleStr.contains('k'),
            blackQueenSide = castleStr.contains('q'),
            whiteKingFile = wKingFile,
            blackKingFile = bKingFile,
            whiteRookKingFile = wRooks.lastOrNull { it > wKingFile } ?: (width - 1),
            whiteRookQueenFile = wRooks.firstOrNull { it < wKingFile } ?: 0,
            blackRookKingFile = bRooks.lastOrNull { it > bKingFile } ?: (width - 1),
            blackRookQueenFile = bRooks.firstOrNull { it < bKingFile } ?: 0
        )

        val epTarget = parts.getOrNull(3)?.takeIf { it != "-" }?.let { Square.fromAlgebraic(it) }
        val halfMove = parts.getOrNull(4)?.toIntOrNull() ?: 0
        val fullMove = parts.getOrNull(5)?.toIntOrNull() ?: 1

        val initial = GameState(
            mode = mode,
            width = width,
            height = height,
            board = board,
            sideToMove = sideToMove,
            castling = castling,
            enPassantTarget = epTarget,
            halfMoveClock = halfMove,
            fullMoveNumber = fullMove
        )
        val key = positionKey(initial)
        return initial.copy(positionCounts = mapOf(key to 1))
    }

    /** Safely validates and parses a FEN string, returning (state, null) on success or (null, errorMessageId). */
    fun tryFromFen(fen: String, mode: GameMode = GameMode.STANDARD): Pair<GameState?, String?> {
        val trimmed = fen.trim()
        if (trimmed.isEmpty()) return null to "FEN tidak boleh kosong."
        val parts = trimmed.split(Regex("\\s+"))
        val rows = parts[0].split('/')
        val expectedRows = 8
        if (mode != GameMode.CAPABLANCA && rows.size != expectedRows) {
            return null to "FEN harus memiliki $expectedRows baris (ditemukan ${rows.size})."
        }
        val expectedWidth = if (mode == GameMode.CAPABLANCA) 10 else 8
        for ((idx, row) in rows.withIndex()) {
            var width = 0
            var i = 0
            while (i < row.length) {
                val c = row[i]
                if (c.isDigit()) {
                    var num = c - '0'
                    if (i + 1 < row.length && row[i + 1].isDigit()) {
                        num = num * 10 + (row[i + 1] - '0')
                        i++
                    }
                    if (num <= 0) return null to "Angka petak kosong tidak valid pada baris ${8 - idx}."
                    width += num
                } else if (PieceType.fromChar(c) != null) {
                    width++
                } else {
                    return null to "Simbol bidak '$c' tidak dikenal di baris ${8 - idx}."
                }
                i++
            }
            if (width != expectedWidth) {
                return null to "Jumlah petak di baris ${8 - idx} harus $expectedWidth (ditemukan $width)."
            }
        }
        if (parts.size >= 2 && parts[1] != "w" && parts[1] != "b") {
            return null to "Giliran harus 'w' (Putih) atau 'b' (Hitam)."
        }
        return try {
            val parsed = fromFen(trimmed, mode)
            if (mode == GameMode.STANDARD || mode == GameMode.CUSTOM_ARENA) {
                val (valid, msg) = ChessEngine.validateCustomBoard(parsed.board, parsed.sideToMove)
                if (!valid) return null to msg
            }
            parsed to null
        } catch (_: Exception) {
            null to "Format FEN tidak valid."
        }
    }

    private fun computeRowWidth(row: String): Int {
        var total = 0
        var i = 0
        while (i < row.length) {
            val c = row[i]
            if (c.isDigit()) {
                var num = c - '0'
                if (i + 1 < row.length && row[i + 1].isDigit()) {
                    num = num * 10 + (row[i + 1] - '0')
                    i++
                }
                total += num
            } else {
                total++
            }
            i++
        }
        return total.coerceIn(8, 10)
    }

    fun generateChess960BackRank(seed: Long = System.nanoTime()): String {
        val rng = kotlin.random.Random(seed)
        val slots = MutableList<Char?>(8) { null }
        // 1. Dark-square bishop (files 0,2,4,6) and light-square bishop (files 1,3,5,7)
        val evenFiles = listOf(0, 2, 4, 6)
        val oddFiles = listOf(1, 3, 5, 7)
        slots[evenFiles[rng.nextInt(4)]] = 'B'
        slots[oddFiles[rng.nextInt(4)]] = 'B'
        // 2. Queen
        val empty1 = slots.indices.filter { slots[it] == null }
        slots[empty1[rng.nextInt(empty1.size)]] = 'Q'
        // 3. Two Knights
        repeat(2) {
            val empty = slots.indices.filter { slots[it] == null }
            slots[empty[rng.nextInt(empty.size)]] = 'N'
        }
        // 4. Rook, King, Rook in remaining 3 slots (guarantees King between rooks)
        val last3 = slots.indices.filter { slots[it] == null }.sorted()
        slots[last3[0]] = 'R'
        slots[last3[1]] = 'K'
        slots[last3[2]] = 'R'
        return slots.joinToString("") { it.toString() }
    }
}
