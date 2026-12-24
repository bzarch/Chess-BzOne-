package com.example.engine

import com.example.core.model.BOSS_ROSTER
import com.example.core.model.CastlingRights
import com.example.core.model.ChessMove
import com.example.core.model.ChessPiece
import com.example.core.model.GameMode
import com.example.core.model.GameState
import com.example.core.model.GameStatus
import com.example.core.model.MoveRecord
import com.example.core.model.PieceColor
import com.example.core.model.PieceType
import com.example.core.model.Square
import kotlin.math.abs

object ChessEngine {

    private val KOTH_CENTER = setOf(
        Square(3, 3), Square(4, 3), Square(3, 4), Square(4, 4)
    )

    private val KNIGHT_DELTAS = arrayOf(
        1 to 2, 2 to 1, 2 to -1, 1 to -2,
        -1 to -2, -2 to -1, -2 to 1, -1 to 2
    )
    private val BISHOP_DIRS = arrayOf(1 to 1, 1 to -1, -1 to 1, -1 to -1)
    private val ROOK_DIRS = arrayOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)
    private val KING_DELTAS = arrayOf(
        1 to 1, 1 to 0, 1 to -1, 0 to 1,
        0 to -1, -1 to 1, -1 to 0, -1 to -1
    )

    fun newGame(
        mode: GameMode,
        customFen: String? = null,
        bossStage: Int = 1,
        survivalWave: Int = 1,
        chess960Seed: Long = System.nanoTime()
    ): GameState {
        val baseFen = when {
            !customFen.isNullOrBlank() -> customFen
            mode == GameMode.CAPABLANCA -> FenCodec.CAPABLANCA_START_FEN
            mode == GameMode.HORDE -> FenCodec.HORDE_START_FEN
            mode == GameMode.RACING_KINGS -> FenCodec.RACING_KINGS_START_FEN
            mode == GameMode.CHESS_960 -> {
                val whiteRank = FenCodec.generateChess960BackRank(chess960Seed)
                "${whiteRank.lowercase()}/pppppppp/8/8/8/8/PPPPPPPP/$whiteRank w KQkq - 0 1"
            }
            mode == GameMode.BOSS_RUSH -> {
                val boss = BOSS_ROSTER.firstOrNull { it.stage == bossStage } ?: BOSS_ROSTER.first()
                boss.fen
            }
            else -> FenCodec.STANDARD_START_FEN
        }
        val state = FenCodec.fromFen(baseFen, mode).copy(
            bossStage = bossStage,
            survivalWave = survivalWave
        )
        return state.copy(status = computeStatus(state))
    }

    fun generateLegalMoves(state: GameState, forColor: PieceColor = state.sideToMove): List<ChessMove> {
        if (state.status.isTerminal) return emptyList()

        val pseudo = mutableListOf<ChessMove>()
        for ((sq, piece) in state.board) {
            if (piece.color != forColor) continue
            pseudo.addAll(generatePseudoMovesForPiece(state, sq, piece))
        }

        // Crazyhouse pocket drops
        if (state.mode == GameMode.CRAZYHOUSE) {
            val pocket = if (forColor == PieceColor.WHITE) state.whitePocket else state.blackPocket
            val uniqueTypes = pocket.distinct()
            for (pt in uniqueTypes) {
                for (r in 0 until state.height) {
                    for (f in 0 until state.width) {
                        if (pt == PieceType.PAWN && (r == 0 || r == state.height - 1)) continue
                        val target = Square(f, r)
                        if (state.board[target] == null) {
                            pseudo.add(ChessMove(from = target, to = target, isDrop = true, dropPiece = pt))
                        }
                    }
                }
            }
        }

        // Filter by mode-specific king safety rules
        val legal = pseudo.filter { move ->
            when (state.mode) {
                GameMode.ANTICHESS -> true
                GameMode.FOG_OF_WAR -> true // Can risk king; game ends on king capture or mate
                GameMode.RACING_KINGS -> {
                    val after = applyMoveRaw(state, move)
                    !isKingInCheck(after, forColor) && !isKingInCheck(after, forColor.opposite())
                }
                GameMode.ATOMIC -> {
                    val after = applyMoveRaw(state, move)
                    val myKing = after.kingSquare(forColor)
                    if (myKing == null) return@filter false
                    val enemyKing = after.kingSquare(forColor.opposite())
                    // Adjacent kings are immune to checks in Atomic!
                    if (enemyKing == null) true
                    else if (areAdjacent(myKing, enemyKing)) true
                    else !isSquareAttacked(after, myKing, forColor.opposite())
                }
                else -> {
                    val after = applyMoveRaw(state, move)
                    // Horde white has no king
                    if (state.mode == GameMode.HORDE && forColor == PieceColor.WHITE) true
                    else !isKingInCheck(after, forColor)
                }
            }
        }

        // Antichess: captures are strictly mandatory if any exist
        if (state.mode == GameMode.ANTICHESS) {
            val captures = legal.filter { it.isCapture }
            if (captures.isNotEmpty()) return captures
        }

        return legal
    }

    fun legalMovesFrom(state: GameState, square: Square): List<ChessMove> =
        generateLegalMoves(state).filter { !it.isDrop && it.from == square }

    fun generateSwapPowerMoves(state: GameState): List<Pair<Square, Square>> {
        if (state.mode != GameMode.BZONE_POWER) return emptyList()
        val color = state.sideToMove
        val charges = if (color == PieceColor.WHITE) state.whiteSwapCharges else state.blackSwapCharges
        val cd = if (color == PieceColor.WHITE) state.whiteSwapCooldown else state.blackSwapCooldown
        if (charges <= 0 || cd > 0) return emptyList()

        val friendly = state.board.entries
            .filter { it.value.color == color && it.value.type != PieceType.KING }
            .map { it.key }
        val result = mutableListOf<Pair<Square, Square>>()
        for (i in friendly.indices) {
            for (j in i + 1 until friendly.size) {
                val a = friendly[i]
                val b = friendly[j]
                val afterBoard = state.board.toMutableMap()
                val pa = afterBoard[a] ?: continue
                val pb = afterBoard[b] ?: continue
                // Don't drop pawns on promotion ranks
                if (pa.type == PieceType.PAWN && (b.rank == 0 || b.rank == state.height - 1)) continue
                if (pb.type == PieceType.PAWN && (a.rank == 0 || a.rank == state.height - 1)) continue
                afterBoard[a] = pb.copy(hasMoved = true)
                afterBoard[b] = pa.copy(hasMoved = true)
                val temp = state.copy(board = afterBoard)
                if (!isKingInCheck(temp, color)) {
                    result.add(a to b)
                }
            }
        }
        return result
    }

    fun applySwapPower(state: GameState, a: Square, b: Square): GameState? {
        if (state.mode != GameMode.BZONE_POWER) return null
        val color = state.sideToMove
        val charges = if (color == PieceColor.WHITE) state.whiteSwapCharges else state.blackSwapCharges
        val cd = if (color == PieceColor.WHITE) state.whiteSwapCooldown else state.blackSwapCooldown
        if (charges <= 0 || cd > 0) return null
        val pa = state.board[a] ?: return null
        val pb = state.board[b] ?: return null
        if (pa.color != color || pb.color != color) return null
        if (pa.type == PieceType.KING || pb.type == PieceType.KING) return null
        if (pa.type == PieceType.PAWN && (b.rank == 0 || b.rank == state.height - 1)) return null
        if (pb.type == PieceType.PAWN && (a.rank == 0 || a.rank == state.height - 1)) return null

        val fenBefore = FenCodec.toFen(state)
        val board = state.board.toMutableMap()
        board[a] = pb.copy(hasMoved = true, revealed = true)
        board[b] = pa.copy(hasMoved = true, revealed = true)
        val checkTemp = state.copy(board = board)
        if (isKingInCheck(checkTemp, color)) return null

        val move = ChessMove(from = a, to = b, isSwapPower = true)
        val next = state.copy(
            board = board,
            sideToMove = color.opposite(),
            whiteSwapCharges = if (color == PieceColor.WHITE) charges - 1 else state.whiteSwapCharges,
            blackSwapCharges = if (color == PieceColor.BLACK) charges - 1 else state.blackSwapCharges,
            whiteSwapCooldown = if (color == PieceColor.WHITE) 3 else (state.whiteSwapCooldown - 1).coerceAtLeast(0),
            blackSwapCooldown = if (color == PieceColor.BLACK) 3 else (state.blackSwapCooldown - 1).coerceAtLeast(0),
            shieldedSquare = if (state.shieldedFor == color.opposite()) null else state.shieldedSquare,
            shieldedFor = if (state.shieldedFor == color.opposite()) null else state.shieldedFor,
            fullMoveNumber = if (color == PieceColor.BLACK) state.fullMoveNumber + 1 else state.fullMoveNumber
        )
        val san = "SWAP(${a.toAlgebraic()},${b.toAlgebraic()})"
        val fenAfter = FenCodec.toFen(next)
        val key = FenCodec.positionKey(next)
        val updated = next.copy(
            positionCounts = next.positionCounts + (key to ((next.positionCounts[key] ?: 0) + 1)),
            history = state.history + MoveRecord(move, san, fenBefore, fenAfter, mover = color)
        )
        return updated.copy(status = computeStatus(updated))
    }

    fun applyShieldPower(state: GameState): GameState? {
        if (state.mode != GameMode.BZONE_POWER) return null
        val color = state.sideToMove
        val charges = if (color == PieceColor.WHITE) state.whiteShieldCharges else state.blackShieldCharges
        if (charges <= 0) return null
        val kingSq = state.kingSquare(color) ?: return null
        val fenBefore = FenCodec.toFen(state)
        val move = ChessMove(from = kingSq, to = kingSq, isShieldPower = true)
        val next = state.copy(
            whiteShieldCharges = if (color == PieceColor.WHITE) charges - 1 else state.whiteShieldCharges,
            blackShieldCharges = if (color == PieceColor.BLACK) charges - 1 else state.blackShieldCharges,
            shieldedSquare = kingSq,
            shieldedFor = color,
            whiteSwapCooldown = if (color == PieceColor.WHITE) (state.whiteSwapCooldown - 1).coerceAtLeast(0) else state.whiteSwapCooldown,
            blackSwapCooldown = if (color == PieceColor.BLACK) (state.blackSwapCooldown - 1).coerceAtLeast(0) else state.blackSwapCooldown,
            sideToMove = color.opposite(),
            fullMoveNumber = if (color == PieceColor.BLACK) state.fullMoveNumber + 1 else state.fullMoveNumber
        )
        val san = "WARD(${kingSq.toAlgebraic()})"
        val fenAfter = FenCodec.toFen(next)
        val updated = next.copy(
            history = state.history + MoveRecord(move, san, fenBefore, fenAfter, mover = color)
        )
        return updated.copy(status = computeStatus(updated))
    }

    fun makeMove(state: GameState, move: ChessMove): GameState {
        val fenBefore = FenCodec.toFen(state)
        val sanBase = buildSanBase(state, move)
        val afterRaw = applyMoveRaw(state, move)
        val key = FenCodec.positionKey(afterRaw)
        val updatedCounts = afterRaw.positionCounts + (key to ((afterRaw.positionCounts[key] ?: 0) + 1))
        val afterWithCounts = afterRaw.copy(positionCounts = updatedCounts)
        val nextStatus = computeStatus(afterWithCounts)
        val san = when (nextStatus) {
            is GameStatus.Checkmate -> "$sanBase#"
            is GameStatus.Check -> "$sanBase+"
            else -> sanBase
        }

        return afterWithCounts.copy(
            status = nextStatus,
            history = state.history + MoveRecord(
                move = move,
                san = san,
                fenBefore = fenBefore,
                fenAfter = FenCodec.toFen(afterWithCounts),
                mover = state.sideToMove
            )
        )
    }

    fun undo(state: GameState, steps: Int = 1): GameState {
        if (state.history.isEmpty()) return state
        val targetCount = (state.history.size - steps).coerceAtLeast(0)
        if (targetCount == 0) {
            val firstFen = state.history.first().fenBefore
            val base = FenCodec.fromFen(firstFen, state.mode).copy(
                bossStage = state.bossStage,
                survivalWave = state.survivalWave
            )
            return base.copy(status = computeStatus(base))
        }
        val kept = state.history.take(targetCount)
        var rebuilt = FenCodec.fromFen(state.history.first().fenBefore, state.mode).copy(
            bossStage = state.bossStage,
            survivalWave = state.survivalWave
        )
        for (rec in kept) {
            rebuilt = if (rec.move.isSwapPower) {
                applySwapPower(rebuilt, rec.move.from, rec.move.to) ?: rebuilt
            } else if (rec.move.isShieldPower) {
                applyShieldPower(rebuilt) ?: rebuilt
            } else {
                makeMove(rebuilt, rec.move)
            }
        }
        return rebuilt
    }

    fun applyMoveRaw(state: GameState, move: ChessMove): GameState {
        val board = state.board.toMutableMap()
        val color = state.sideToMove
        val opp = color.opposite()
        var newCastling = state.castling
        var newEp: Square? = null
        var newHalfMove = state.halfMoveClock + 1
        var capturedByW = state.capturedByWhite
        var capturedByB = state.capturedByBlack
        var wPocket = state.whitePocket
        var bPocket = state.blackPocket
        var wChecks = state.whiteChecksGiven
        var bChecks = state.blackChecksGiven

        if (move.isDrop && move.dropPiece != null) {
            val dropped = ChessPiece(color = color, type = move.dropPiece, hasMoved = true)
            board[move.to] = dropped
            if (color == PieceColor.WHITE) wPocket = removeOne(wPocket, move.dropPiece)
            else bPocket = removeOne(bPocket, move.dropPiece)
            newHalfMove = if (move.dropPiece == PieceType.PAWN) 0 else newHalfMove
        } else {
            val moving = board.remove(move.from) ?: return state
            val captured = if (move.isEnPassant) {
                val capSq = Square(move.to.file, move.from.rank)
                board.remove(capSq)
            } else {
                board.remove(move.to)
            }

            if (captured != null) {
                newHalfMove = 0
                if (color == PieceColor.WHITE) {
                    capturedByW = capturedByW + captured.type
                    if (state.mode == GameMode.CRAZYHOUSE && captured.type != PieceType.KING) {
                        wPocket = wPocket + captured.type
                    }
                } else {
                    capturedByB = capturedByB + captured.type
                    if (state.mode == GameMode.CRAZYHOUSE && captured.type != PieceType.KING) {
                        bPocket = bPocket + captured.type
                    }
                }
            }

            // Atomic Chess 3x3 blast on capture
            if (state.mode == GameMode.ATOMIC && captured != null) {
                for (df in -1..1) {
                    for (dr in -1..1) {
                        if (df == 0 && dr == 0) continue
                        val nf = move.to.file + df
                        val nr = move.to.rank + dr
                        if (!state.inBounds(nf, nr)) continue
                        val nSq = Square(nf, nr)
                        val neighbor = board[nSq] ?: continue
                        if (neighbor.type != PieceType.PAWN) {
                            board.remove(nSq)
                        }
                    }
                }
                // Capturing piece also vanishes in Atomic!
            } else {
                // Handle castling rook move (supports both standard & Chess960)
                val backRank = if (color == PieceColor.WHITE) 0 else state.height - 1
                if (move.isCastleKingSide) {
                    val rookFromFile = if (color == PieceColor.WHITE) state.castling.whiteRookKingFile else state.castling.blackRookKingFile
                    val rook = board.remove(Square(rookFromFile, backRank))
                        ?: ChessPiece(color, PieceType.ROOK, hasMoved = true)
                    val kingDestFile = if (state.width == 10) 7 else 6
                    val rookDestFile = kingDestFile - 1
                    board[Square(kingDestFile, backRank)] = moving.copy(hasMoved = true, revealed = true)
                    board[Square(rookDestFile, backRank)] = rook.copy(hasMoved = true, revealed = true)
                } else if (move.isCastleQueenSide) {
                    val rookFromFile = if (color == PieceColor.WHITE) state.castling.whiteRookQueenFile else state.castling.blackRookQueenFile
                    val rook = board.remove(Square(rookFromFile, backRank))
                        ?: ChessPiece(color, PieceType.ROOK, hasMoved = true)
                    val kingDestFile = 2
                    val rookDestFile = 3
                    board[Square(kingDestFile, backRank)] = moving.copy(hasMoved = true, revealed = true)
                    board[Square(rookDestFile, backRank)] = rook.copy(hasMoved = true, revealed = true)
                } else {
                    val nextCaptures = moving.captures + if (captured != null) 1 else 0
                    var nextType = move.promotion ?: moving.type
                    var nextEvolved = moving.isEvolved

                    // Evolution Chess logic: 2 captures evolves N/B -> Archbishop, R -> Chancellor
                    if (state.mode == GameMode.EVOLUTION_CHESS && !moving.isEvolved && nextCaptures >= 2) {
                        when (nextType) {
                            PieceType.KNIGHT, PieceType.BISHOP -> {
                                nextType = PieceType.ARCHBISHOP
                                nextEvolved = true
                            }
                            PieceType.ROOK -> {
                                nextType = PieceType.CHANCELLOR
                                nextEvolved = true
                            }
                            else -> Unit
                        }
                    }

                    board[move.to] = moving.copy(
                        type = nextType,
                        hasMoved = true,
                        isEvolved = nextEvolved,
                        captures = nextCaptures,
                        revealed = true,
                        hiddenAs = null
                    )
                }
            }

            // En passant target
            if (moving.type == PieceType.PAWN) {
                newHalfMove = 0
                if (abs(move.to.rank - move.from.rank) == 2) {
                    val epRank = (move.from.rank + move.to.rank) / 2
                    newEp = Square(move.from.file, epRank)
                }
            }

            // Update castling rights
            if (moving.type == PieceType.KING) {
                newCastling = if (color == PieceColor.WHITE) {
                    newCastling.copy(whiteKingSide = false, whiteQueenSide = false)
                } else {
                    newCastling.copy(blackKingSide = false, blackQueenSide = false)
                }
            }
            if (move.from.rank == 0 && move.from.file == newCastling.whiteRookKingFile) {
                newCastling = newCastling.copy(whiteKingSide = false)
            }
            if (move.from.rank == 0 && move.from.file == newCastling.whiteRookQueenFile) {
                newCastling = newCastling.copy(whiteQueenSide = false)
            }
            if (move.from.rank == state.height - 1 && move.from.file == newCastling.blackRookKingFile) {
                newCastling = newCastling.copy(blackKingSide = false)
            }
            if (move.from.rank == state.height - 1 && move.from.file == newCastling.blackRookQueenFile) {
                newCastling = newCastling.copy(blackQueenSide = false)
            }
            if (move.to.rank == 0 && move.to.file == newCastling.whiteRookKingFile) {
                newCastling = newCastling.copy(whiteKingSide = false)
            }
            if (move.to.rank == 0 && move.to.file == newCastling.whiteRookQueenFile) {
                newCastling = newCastling.copy(whiteQueenSide = false)
            }
            if (move.to.rank == state.height - 1 && move.to.file == newCastling.blackRookKingFile) {
                newCastling = newCastling.copy(blackKingSide = false)
            }
            if (move.to.rank == state.height - 1 && move.to.file == newCastling.blackRookQueenFile) {
                newCastling = newCastling.copy(blackQueenSide = false)
            }
        }

        // BZONE King Ward shield expires on owner's turn start or enemy turn end
        val keepShield = state.shieldedFor != opp

        val next = state.copy(
            board = board,
            sideToMove = opp,
            castling = newCastling,
            enPassantTarget = newEp,
            halfMoveClock = newHalfMove,
            fullMoveNumber = if (color == PieceColor.BLACK) state.fullMoveNumber + 1 else state.fullMoveNumber,
            capturedByWhite = capturedByW,
            capturedByBlack = capturedByB,
            whitePocket = wPocket,
            blackPocket = bPocket,
            whiteSwapCooldown = if (color == PieceColor.WHITE) (state.whiteSwapCooldown - 1).coerceAtLeast(0) else state.whiteSwapCooldown,
            blackSwapCooldown = if (color == PieceColor.BLACK) (state.blackSwapCooldown - 1).coerceAtLeast(0) else state.blackSwapCooldown,
            shieldedSquare = if (keepShield) state.shieldedSquare else null,
            shieldedFor = if (keepShield) state.shieldedFor else null
        )

        if (isKingInCheck(next, opp)) {
            if (color == PieceColor.WHITE) wChecks++ else bChecks++
        }

        val wKingOnLastRank = next.kingSquare(PieceColor.WHITE)?.rank == next.height - 1
        return next.copy(
            whiteChecksGiven = wChecks,
            blackChecksGiven = bChecks,
            racingWhiteFinished = state.racingWhiteFinished || (state.mode == GameMode.RACING_KINGS && wKingOnLastRank)
        )
    }

    fun computeStatus(state: GameState): GameStatus {
        val side = state.sideToMove
        val opp = side.opposite()

        // Variant instant win conditions
        when (state.mode) {
            GameMode.ATOMIC -> {
                if (state.kingSquare(PieceColor.WHITE) == null) {
                    return GameStatus.VariantWin(PieceColor.BLACK, "Raja Putih hancur!", "White's king exploded!")
                }
                if (state.kingSquare(PieceColor.BLACK) == null) {
                    return GameStatus.VariantWin(PieceColor.WHITE, "Raja Hitam hancur!", "Black's king exploded!")
                }
            }
            GameMode.FOG_OF_WAR -> {
                if (state.kingSquare(PieceColor.WHITE) == null) {
                    return GameStatus.VariantWin(PieceColor.BLACK, "Raja Putih tertangkap!", "White's king was captured!")
                }
                if (state.kingSquare(PieceColor.BLACK) == null) {
                    return GameStatus.VariantWin(PieceColor.WHITE, "Raja Hitam tertangkap!", "Black's king was captured!")
                }
            }
            GameMode.KING_OF_THE_HILL -> {
                val wk = state.kingSquare(PieceColor.WHITE)
                val bk = state.kingSquare(PieceColor.BLACK)
                if (wk != null && wk in KOTH_CENTER) {
                    return GameStatus.VariantWin(PieceColor.WHITE, "Raja Putih menguasai bukit tengah!", "White's king reached the hill!")
                }
                if (bk != null && bk in KOTH_CENTER) {
                    return GameStatus.VariantWin(PieceColor.BLACK, "Raja Hitam menguasai bukit tengah!", "Black's king reached the hill!")
                }
            }
            GameMode.THREE_CHECK -> {
                if (state.whiteChecksGiven >= 3) {
                    return GameStatus.VariantWin(PieceColor.WHITE, "Putih memberikan 3 skak!", "White delivered 3 checks!")
                }
                if (state.blackChecksGiven >= 3) {
                    return GameStatus.VariantWin(PieceColor.BLACK, "Hitam memberikan 3 skak!", "Black delivered 3 checks!")
                }
            }
            GameMode.ANTICHESS -> {
                val wCount = state.board.values.count { it.color == PieceColor.WHITE }
                val bCount = state.board.values.count { it.color == PieceColor.BLACK }
                if (wCount == 0) {
                    return GameStatus.VariantWin(PieceColor.WHITE, "Semua bidak Putih habis!", "White lost all pieces!")
                }
                if (bCount == 0) {
                    return GameStatus.VariantWin(PieceColor.BLACK, "Semua bidak Hitam habis!", "Black lost all pieces!")
                }
                val moves = generatePseudoMovesForSide(state, side)
                if (moves.isEmpty()) {
                    return GameStatus.VariantWin(side, "Tidak ada langkah legal — $side menang!", "Stalemated — $side wins!")
                }
                return GameStatus.Ongoing
            }
            GameMode.HORDE -> {
                val wCount = state.board.values.count { it.color == PieceColor.WHITE }
                if (wCount == 0) {
                    return GameStatus.VariantWin(PieceColor.BLACK, "Seluruh pasukan pion berhasil dikalahkan!", "The White Horde was eliminated!")
                }
            }
            GameMode.RACING_KINGS -> {
                val wk = state.kingSquare(PieceColor.WHITE)
                val bk = state.kingSquare(PieceColor.BLACK)
                val wTop = wk?.rank == state.height - 1
                val bTop = bk?.rank == state.height - 1
                if (wTop && bTop) return GameStatus.Draw("Kedua raja finis bersamaan!")
                if (bTop) return GameStatus.VariantWin(PieceColor.BLACK, "Raja Hitam finis duluan!", "Black's king reached rank 8!")
                if (wTop && side == PieceColor.WHITE) {
                    return GameStatus.VariantWin(PieceColor.WHITE, "Raja Putih finis duluan!", "White's king reached rank 8!")
                }
            }
            else -> Unit
        }

        // Automatic draws per FIDE rules (75-move, 5-fold repetition, insufficient material).
        // 50-move and 3-fold remain claimable via canClaimDrawReason().
        if (isClassicOr960(state.mode)) {
            if (state.halfMoveClock >= 150) return GameStatus.Draw("Aturan 75 langkah (otomatis)")
            if (isInsufficientMaterial(state)) return GameStatus.Draw("Posisi mati (material tidak cukup)")
            val key = FenCodec.positionKey(state)
            if ((state.positionCounts[key] ?: 0) >= 5) return GameStatus.Draw("Pengulangan 5 kali (otomatis)")
        }

        val inCheck = if (state.mode == GameMode.HORDE && side == PieceColor.WHITE) false else isKingInCheck(state, side)
        val hasLegal = generateLegalMovesInternalCheck(state, side)

        if (!hasLegal) {
            return if (inCheck) GameStatus.Checkmate(opp) else GameStatus.Stalemate
        }
        return if (inCheck) GameStatus.Check(side) else GameStatus.Ongoing
    }

    private fun generateLegalMovesInternalCheck(state: GameState, color: PieceColor): Boolean {
        for ((sq, piece) in state.board) {
            if (piece.color != color) continue
            val moves = generatePseudoMovesForPiece(state, sq, piece)
            for (move in moves) {
                val after = applyMoveRaw(state, move)
                val ok = when (state.mode) {
                    GameMode.RACING_KINGS -> !isKingInCheck(after, color) && !isKingInCheck(after, color.opposite())
                    GameMode.ATOMIC -> {
                        val mk = after.kingSquare(color)
                        val ek = after.kingSquare(color.opposite())
                        mk != null && (ek == null || areAdjacent(mk, ek) || !isSquareAttacked(after, mk, color.opposite()))
                    }
                    GameMode.HORDE -> if (color == PieceColor.WHITE) true else !isKingInCheck(after, color)
                    else -> !isKingInCheck(after, color)
                }
                if (ok) return true
            }
        }
        if (state.mode == GameMode.CRAZYHOUSE) {
            val pocket = if (color == PieceColor.WHITE) state.whitePocket else state.blackPocket
            if (pocket.isNotEmpty()) {
                for (r in 0 until state.height) {
                    for (f in 0 until state.width) {
                        val t = Square(f, r)
                        if (state.board[t] != null) continue
                        for (pt in pocket.distinct()) {
                            if (pt == PieceType.PAWN && (r == 0 || r == state.height - 1)) continue
                            val after = applyMoveRaw(state, ChessMove(t, t, isDrop = true, dropPiece = pt))
                            if (!isKingInCheck(after, color)) return true
                        }
                    }
                }
            }
        }
        return false
    }

    private fun generatePseudoMovesForSide(state: GameState, color: PieceColor): List<ChessMove> {
        val list = mutableListOf<ChessMove>()
        for ((sq, piece) in state.board) {
            if (piece.color == color) list.addAll(generatePseudoMovesForPiece(state, sq, piece))
        }
        return list
    }

    private fun generatePseudoMovesForPiece(state: GameState, from: Square, piece: ChessPiece): List<ChessMove> {
        val moves = mutableListOf<ChessMove>()
        when (piece.type) {
            PieceType.PAWN -> addPawnMoves(state, from, piece.color, moves)
            PieceType.KNIGHT -> addJumpMoves(state, from, piece.color, KNIGHT_DELTAS, moves)
            PieceType.BISHOP -> addSlideMoves(state, from, piece.color, BISHOP_DIRS, moves)
            PieceType.ROOK -> addSlideMoves(state, from, piece.color, ROOK_DIRS, moves)
            PieceType.ARCHBISHOP -> {
                addSlideMoves(state, from, piece.color, BISHOP_DIRS, moves)
                addJumpMoves(state, from, piece.color, KNIGHT_DELTAS, moves)
            }
            PieceType.CHANCELLOR -> {
                addSlideMoves(state, from, piece.color, ROOK_DIRS, moves)
                addJumpMoves(state, from, piece.color, KNIGHT_DELTAS, moves)
            }
            PieceType.QUEEN -> {
                addSlideMoves(state, from, piece.color, BISHOP_DIRS, moves)
                addSlideMoves(state, from, piece.color, ROOK_DIRS, moves)
            }
            PieceType.KING -> {
                addJumpMoves(state, from, piece.color, KING_DELTAS, moves)
                if (state.mode != GameMode.ANTICHESS && state.mode != GameMode.RACING_KINGS) {
                    addCastlingMoves(state, from, piece.color, moves)
                }
            }
        }
        return moves
    }

    private fun addPawnMoves(state: GameState, from: Square, color: PieceColor, moves: MutableList<ChessMove>) {
        val dir = if (color == PieceColor.WHITE) 1 else -1
        val startRank = if (color == PieceColor.WHITE) 1 else state.height - 2
        val promoRank = if (color == PieceColor.WHITE) state.height - 1 else 0
        val promoChoices = if (state.mode == GameMode.CAPABLANCA) {
            listOf(PieceType.QUEEN, PieceType.CHANCELLOR, PieceType.ARCHBISHOP, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)
        } else if (state.mode == GameMode.ANTICHESS) {
            listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT, PieceType.KING)
        } else {
            listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)
        }

        val oneRank = from.rank + dir
        if (state.inBounds(from.file, oneRank)) {
            val oneAhead = Square(from.file, oneRank)
            if (state.board[oneAhead] == null) {
                if (oneRank == promoRank) {
                    promoChoices.forEach { moves.add(ChessMove(from, oneAhead, promotion = it)) }
                } else {
                    moves.add(ChessMove(from, oneAhead))
                    val canDouble = from.rank == startRank || (state.mode == GameMode.HORDE && color == PieceColor.WHITE && from.rank == 0)
                    val twoRank = from.rank + dir * 2
                    if (canDouble && state.inBounds(from.file, twoRank) && state.board[Square(from.file, twoRank)] == null) {
                        moves.add(ChessMove(from, Square(from.file, twoRank)))
                    }
                }
            }
            // Captures
            for (df in listOf(-1, 1)) {
                val cf = from.file + df
                if (!state.inBounds(cf, oneRank)) continue
                val target = Square(cf, oneRank)
                val targetPiece = state.board[target]
                if (targetPiece != null && targetPiece.color != color && !isShielded(state, target, color.opposite())) {
                    if (oneRank == promoRank) {
                        promoChoices.forEach { moves.add(ChessMove(from, target, promotion = it, isCapture = true)) }
                    } else {
                        moves.add(ChessMove(from, target, isCapture = true))
                    }
                } else if (state.enPassantTarget == target) {
                    moves.add(ChessMove(from, target, isCapture = true, isEnPassant = true))
                }
            }
        }
    }

    private fun addJumpMoves(
        state: GameState,
        from: Square,
        color: PieceColor,
        deltas: Array<Pair<Int, Int>>,
        moves: MutableList<ChessMove>
    ) {
        for ((df, dr) in deltas) {
            val nf = from.file + df
            val nr = from.rank + dr
            if (!state.inBounds(nf, nr)) continue
            val target = Square(nf, nr)
            val occ = state.board[target]
            if (occ == null) {
                moves.add(ChessMove(from, target))
            } else if (occ.color != color && !isShielded(state, target, color.opposite())) {
                moves.add(ChessMove(from, target, isCapture = true))
            }
        }
    }

    private fun addSlideMoves(
        state: GameState,
        from: Square,
        color: PieceColor,
        dirs: Array<Pair<Int, Int>>,
        moves: MutableList<ChessMove>
    ) {
        for ((df, dr) in dirs) {
            var nf = from.file + df
            var nr = from.rank + dr
            while (state.inBounds(nf, nr)) {
                val target = Square(nf, nr)
                val occ = state.board[target]
                if (occ == null) {
                    moves.add(ChessMove(from, target))
                } else {
                    if (occ.color != color && !isShielded(state, target, color.opposite())) {
                        moves.add(ChessMove(from, target, isCapture = true))
                    }
                    break
                }
                nf += df
                nr += dr
            }
        }
    }

    private fun addCastlingMoves(state: GameState, kingSq: Square, color: PieceColor, moves: MutableList<ChessMove>) {
        val backRank = if (color == PieceColor.WHITE) 0 else state.height - 1
        if (kingSq.rank != backRank) return
        if (isKingInCheck(state, color)) return

        val canK = if (color == PieceColor.WHITE) state.castling.whiteKingSide else state.castling.blackKingSide
        val canQ = if (color == PieceColor.WHITE) state.castling.whiteQueenSide else state.castling.blackQueenSide
        val opp = color.opposite()

        if (canK) {
            val rookFile = if (color == PieceColor.WHITE) state.castling.whiteRookKingFile else state.castling.blackRookKingFile
            val rookSq = Square(rookFile, backRank)
            val rook = state.board[rookSq]
            if (rook != null && rook.color == color && rook.type == PieceType.ROOK) {
                val kingDest = if (state.width == 10) 7 else 6
                val rookDest = kingDest - 1
                val minF = minOf(kingSq.file, rookFile, kingDest, rookDest)
                val maxF = maxOf(kingSq.file, rookFile, kingDest, rookDest)
                val clear = (minF..maxF).all { f ->
                    f == kingSq.file || f == rookFile || state.board[Square(f, backRank)] == null
                }
                val safeRange = minOf(kingSq.file, kingDest)..maxOf(kingSq.file, kingDest)
                val safe = safeRange.all { f -> !isSquareAttacked(state, Square(f, backRank), opp) }
                if (clear && safe) {
                    moves.add(ChessMove(kingSq, Square(kingDest, backRank), isCastleKingSide = true))
                }
            }
        }

        if (canQ) {
            val rookFile = if (color == PieceColor.WHITE) state.castling.whiteRookQueenFile else state.castling.blackRookQueenFile
            val rookSq = Square(rookFile, backRank)
            val rook = state.board[rookSq]
            if (rook != null && rook.color == color && rook.type == PieceType.ROOK) {
                val kingDest = 2
                val rookDest = 3
                val minF = minOf(kingSq.file, rookFile, kingDest, rookDest)
                val maxF = maxOf(kingSq.file, rookFile, kingDest, rookDest)
                val clear = (minF..maxF).all { f ->
                    f == kingSq.file || f == rookFile || state.board[Square(f, backRank)] == null
                }
                val safeRange = minOf(kingSq.file, kingDest)..maxOf(kingSq.file, kingDest)
                val safe = safeRange.all { f -> !isSquareAttacked(state, Square(f, backRank), opp) }
                if (clear && safe) {
                    moves.add(ChessMove(kingSq, Square(kingDest, backRank), isCastleQueenSide = true))
                }
            }
        }
    }

    private fun isShielded(state: GameState, target: Square, owner: PieceColor): Boolean =
        state.mode == GameMode.BZONE_POWER && state.shieldedFor == owner && state.shieldedSquare == target

    fun isKingInCheck(state: GameState, color: PieceColor): Boolean {
        val kSq = state.kingSquare(color) ?: return false
        if (isShielded(state, kSq, color)) return false
        return isSquareAttacked(state, kSq, color.opposite())
    }

    fun isSquareAttacked(state: GameState, target: Square, byColor: PieceColor): Boolean {
        // Pawn attacks
        val pawnRank = target.rank + if (byColor == PieceColor.WHITE) -1 else 1
        for (df in listOf(-1, 1)) {
            val pf = target.file + df
            if (state.inBounds(pf, pawnRank)) {
                val p = state.board[Square(pf, pawnRank)]
                if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
            }
        }
        // Knight / Archbishop / Chancellor jump attacks
        for ((df, dr) in KNIGHT_DELTAS) {
            val nf = target.file + df
            val nr = target.rank + dr
            if (state.inBounds(nf, nr)) {
                val p = state.board[Square(nf, nr)]
                if (p != null && p.color == byColor &&
                    (p.type == PieceType.KNIGHT || p.type == PieceType.ARCHBISHOP || p.type == PieceType.CHANCELLOR)
                ) return true
            }
        }
        // King attacks
        for ((df, dr) in KING_DELTAS) {
            val nf = target.file + df
            val nr = target.rank + dr
            if (state.inBounds(nf, nr)) {
                val p = state.board[Square(nf, nr)]
                if (p != null && p.color == byColor && p.type == PieceType.KING) return true
            }
        }
        // Diagonal sliders (B, Q, A)
        for ((df, dr) in BISHOP_DIRS) {
            var nf = target.file + df
            var nr = target.rank + dr
            while (state.inBounds(nf, nr)) {
                val p = state.board[Square(nf, nr)]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN || p.type == PieceType.ARCHBISHOP)) return true
                    break
                }
                nf += df; nr += dr
            }
        }
        // Orthogonal sliders (R, Q, C)
        for ((df, dr) in ROOK_DIRS) {
            var nf = target.file + df
            var nr = target.rank + dr
            while (state.inBounds(nf, nr)) {
                val p = state.board[Square(nf, nr)]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN || p.type == PieceType.CHANCELLOR)) return true
                    break
                }
                nf += df; nr += dr
            }
        }
        return false
    }

    /** Fog of War visibility: returns set of squares visible to [viewerColor] */
    fun computeVisibleSquares(state: GameState, viewerColor: PieceColor): Set<Square> {
        if (state.mode != GameMode.FOG_OF_WAR) {
            return buildSet {
                for (r in 0 until state.height) for (f in 0 until state.width) add(Square(f, r))
            }
        }
        val visible = mutableSetOf<Square>()
        for ((sq, piece) in state.board) {
            if (piece.color != viewerColor) continue
            visible.add(sq)
            val pseudo = generatePseudoMovesForPiece(state, sq, piece)
            pseudo.forEach { visible.add(it.to) }
            // Pawns also see directly in front of them even if blocked
            if (piece.type == PieceType.PAWN) {
                val dir = if (viewerColor == PieceColor.WHITE) 1 else -1
                val ahead = sq.rank + dir
                if (state.inBounds(sq.file, ahead)) visible.add(Square(sq.file, ahead))
                for (df in listOf(-1, 1)) {
                    if (state.inBounds(sq.file + df, ahead)) visible.add(Square(sq.file + df, ahead))
                }
            }
        }
        return visible
    }

    /** Creates an honest masked copy for Mystery Chess / Fog of War so AI never cheats */
    fun maskStateForSide(state: GameState, viewerColor: PieceColor): GameState {
        return when (state.mode) {
            GameMode.MYSTERY_CHESS -> {
                val masked = state.board.mapValues { (_, p) ->
                    if (p.color != viewerColor && !p.revealed && p.hiddenAs != null) {
                        p.copy(type = p.hiddenAs)
                    } else p
                }
                state.copy(board = masked)
            }
            GameMode.FOG_OF_WAR -> {
                val vis = computeVisibleSquares(state, viewerColor)
                val masked = state.board.filter { (sq, p) -> p.color == viewerColor || sq in vis }
                state.copy(board = masked)
            }
            else -> state
        }
    }

    fun isInsufficientMaterial(state: GameState): Boolean {
        val nonKings = state.board.entries.filter { it.value.type != PieceType.KING }
        if (nonKings.isEmpty()) return true
        if (nonKings.size == 1) {
            val t = nonKings.first().value.type
            return t == PieceType.BISHOP || t == PieceType.KNIGHT
        }
        if (nonKings.size == 2 && nonKings.all { it.value.type == PieceType.BISHOP }) {
            val sq1 = nonKings[0].key
            val sq2 = nonKings[1].key
            val c1 = (sq1.file + sq1.rank) % 2
            val c2 = (sq2.file + sq2.rank) % 2
            return c1 == c2
        }
        return false
    }

    /** Returns a user-facing reason when a player is legally entitled to claim a draw (50-move or 3-fold). */
    fun canClaimDrawReason(state: GameState): String? {
        if (!isClassicOr960(state.mode)) return null
        if (state.halfMoveClock >= 100) return "Aturan 50 langkah"
        val key = FenCodec.positionKey(state)
        if ((state.positionCounts[key] ?: 0) >= 3) return "Pengulangan posisi 3 kali"
        if (isInsufficientMaterial(state)) return "Posisi mati (material tidak cukup)"
        return null
    }

    /** Returns true when the position is an automatic draw (not merely claimable). */
    fun isAutomaticDraw(state: GameState): Boolean {
        if (!isClassicOr960(state.mode)) return false
        if (state.halfMoveClock >= 150) return true
        if (isInsufficientMaterial(state)) return true
        val key = FenCodec.positionKey(state)
        return (state.positionCounts[key] ?: 0) >= 5
    }

    fun isClassicOr960(mode: GameMode): Boolean =
        mode == GameMode.STANDARD || mode == GameMode.BLITZ ||
            mode == GameMode.RAPID || mode == GameMode.LOCAL_MULTIPLAYER ||
            mode == GameMode.AI_VS_AI || mode == GameMode.CHESS_960 ||
            mode == GameMode.BOSS_RUSH || mode == GameMode.SURVIVAL ||
            mode == GameMode.CUSTOM_ARENA

    fun validateCustomBoard(
        board: Map<Square, ChessPiece>,
        sideToMove: PieceColor = PieceColor.WHITE
    ): Pair<Boolean, String> {
        val wk = board.values.count { it.color == PieceColor.WHITE && it.type == PieceType.KING }
        val bk = board.values.count { it.color == PieceColor.BLACK && it.type == PieceType.KING }
        if (wk != 1 || bk != 1) return false to "Harus ada tepat 1 Raja Putih dan 1 Raja Hitam"
        val badPawns = board.any { (sq, p) -> p.type == PieceType.PAWN && (sq.rank == 0 || sq.rank == 7) }
        if (badPawns) return false to "Pion tidak boleh berada di baris 1 atau 8"
        val opp = sideToMove.opposite()
        val tmp = GameState(mode = GameMode.STANDARD, board = board, sideToMove = sideToMove)
        if (isKingInCheck(tmp, opp)) {
            val oppLabel = if (opp == PieceColor.BLACK) "Hitam" else "Putih"
            return false to "Raja $oppLabel tidak boleh sedang skak saat giliran lawannya"
        }
        return true to "Posisi valid! Siap dimainkan"
    }

    private fun buildSanBase(state: GameState, move: ChessMove): String {
        if (move.isDrop && move.dropPiece != null) {
            return "${if (move.dropPiece == PieceType.PAWN) "" else move.dropPiece.symbol}@${move.to.toAlgebraic()}"
        }
        if (move.isCastleKingSide) return "O-O"
        if (move.isCastleQueenSide) return "O-O-O"
        val piece = state.board[move.from] ?: return move.toUci()
        val sb = StringBuilder()
        if (piece.type == PieceType.PAWN) {
            if (move.isCapture) sb.append(('a' + move.from.file)).append('x')
            sb.append(move.to.toAlgebraic())
            if (move.promotion != null) sb.append('=').append(move.promotion.symbol)
        } else {
            sb.append(piece.type.symbol)
            // Proper SAN disambiguation: file, rank, or both when needed
            val ambiguousSquares = state.board.entries.filter { (sq, p) ->
                sq != move.from && p.color == piece.color && p.type == piece.type &&
                    generatePseudoMovesForPiece(state, sq, p).any { it.to == move.to }
            }.map { it.key }
            if (ambiguousSquares.isNotEmpty()) {
                val sameFile = ambiguousSquares.any { it.file == move.from.file }
                val sameRank = ambiguousSquares.any { it.rank == move.from.rank }
                if (!sameFile) {
                    sb.append(('a' + move.from.file))
                } else if (!sameRank) {
                    sb.append(move.from.rank + 1)
                } else {
                    sb.append(('a' + move.from.file)).append(move.from.rank + 1)
                }
            }
            if (move.isCapture) sb.append('x')
            sb.append(move.to.toAlgebraic())
        }
        return sb.toString()
    }

    private fun areAdjacent(a: Square, b: Square): Boolean =
        abs(a.file - b.file) <= 1 && abs(a.rank - b.rank) <= 1

    private fun removeOne(list: List<PieceType>, item: PieceType): List<PieceType> {
        val idx = list.indexOf(item)
        if (idx < 0) return list
        return list.toMutableList().apply { removeAt(idx) }
    }
}
