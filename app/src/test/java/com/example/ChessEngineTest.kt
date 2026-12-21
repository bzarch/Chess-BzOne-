package com.example

import com.example.ai.BzoneAiEngine
import com.example.ai.OpeningBook
import com.example.ai.ZobristHash
import com.example.core.model.AiDifficulty
import com.example.core.model.AiPersonality
import com.example.core.model.BoardTheme
import com.example.core.model.ChessMove
import com.example.core.model.GameMode
import com.example.core.model.GameStatus
import com.example.core.model.PieceColor
import com.example.core.model.PieceTheme
import com.example.core.model.PieceType
import com.example.core.model.Square
import com.example.engine.ChessEngine
import com.example.engine.FenCodec
import com.example.engine.PgnCodec
import com.example.puzzle.PuzzleCatalog
import com.example.renderer2d.paletteFor
import com.example.renderer2d.pieceStyleFor
import com.example.storage.EloCalculator
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessEngineTest {

    @Test
    fun standardStart_has20LegalMoves() {
        val state = ChessEngine.newGame(GameMode.STANDARD)
        val moves = ChessEngine.generateLegalMoves(state)
        assertEquals(20, moves.size)
    }

    @Test
    fun scholarsMate_detectsCheckmate() {
        var s = ChessEngine.newGame(GameMode.STANDARD)
        val line = listOf("e2e4", "e7e5", "d1h5", "b8c6", "f1c4", "g8f6", "h5f7")
        for (uci in line) {
            val mv = ChessEngine.generateLegalMoves(s).firstOrNull { it.toUci() == uci }
            assertNotNull("Expected legal move $uci", mv)
            s = ChessEngine.makeMove(s, mv!!)
        }
        assertTrue(s.status is GameStatus.Checkmate)
        assertEquals(PieceColor.WHITE, (s.status as GameStatus.Checkmate).winner)
    }

    @Test
    fun stalemate_isDetected() {
        val s = FenCodec.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1")
        val status = ChessEngine.computeStatus(s)
        assertTrue(status is GameStatus.Stalemate)
    }

    @Test
    fun enPassant_capturesAndRemovesPawn() {
        val s = FenCodec.fromFen("rnbqkbnr/ppp1pppp/8/3pP3/8/8/PPPP1PPP/RNBQKBNR w KQkq d6 0 2")
        val ep = ChessEngine.generateLegalMoves(s).firstOrNull { it.toUci() == "e5d6" }
        assertNotNull(ep)
        assertTrue(ep!!.isEnPassant)
        val after = ChessEngine.makeMove(s, ep)
        assertEquals(null, after.pieceAt(Square.fromAlgebraic("d5")!!))
        assertEquals(PieceType.PAWN, after.pieceAt(Square.fromAlgebraic("d6")!!)?.type)
    }

    @Test
    fun castlingKingSide_movesBothKingAndRook() {
        val s = FenCodec.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        val castle = ChessEngine.generateLegalMoves(s).firstOrNull { it.isCastleKingSide }
        assertNotNull(castle)
        val after = ChessEngine.makeMove(s, castle!!)
        assertEquals(PieceType.KING, after.pieceAt(Square.fromAlgebraic("g1")!!)?.type)
        assertEquals(PieceType.ROOK, after.pieceAt(Square.fromAlgebraic("f1")!!)?.type)
    }

    @Test
    fun promotion_turnsPawnIntoQueen() {
        val s = FenCodec.fromFen("7k/1P6/8/8/8/8/8/6K1 w - - 0 1")
        val promo = ChessEngine.generateLegalMoves(s).firstOrNull { it.toUci() == "b7b8q" }
        assertNotNull(promo)
        val after = ChessEngine.makeMove(s, promo!!)
        assertEquals(PieceType.QUEEN, after.pieceAt(Square.fromAlgebraic("b8")!!)?.type)
        assertTrue(after.status is GameStatus.Check)
    }

    @Test
    fun kingOfTheHill_winOnCenterSquare() {
        var s = FenCodec.fromFen("7k/8/8/8/3K4/8/8/8 w - - 0 1", GameMode.KING_OF_THE_HILL)
        val mv = ChessEngine.generateLegalMoves(s).firstOrNull { it.toUci() == "d4e4" }
        assertNotNull(mv)
        s = ChessEngine.makeMove(s, mv!!)
        assertTrue(s.status is GameStatus.VariantWin)
    }

    @Test
    fun threeCheck_countsAndWinsOnThirdCheck() {
        var s = FenCodec.fromFen("4k3/8/8/8/8/8/8/R3K3 w - - 0 1", GameMode.THREE_CHECK)
            .copy(whiteChecksGiven = 2)
        val mv = ChessEngine.generateLegalMoves(s).firstOrNull { it.toUci() == "a1a8" }
        assertNotNull(mv)
        s = ChessEngine.makeMove(s, mv!!)
        assertEquals(3, s.whiteChecksGiven)
        assertTrue(s.status is GameStatus.VariantWin)
    }

    @Test
    fun antichess_forcesCaptures() {
        val s = FenCodec.fromFen("4k3/8/8/3p4/4P3/8/8/4K3 w - - 0 1", GameMode.ANTICHESS)
        val moves = ChessEngine.generateLegalMoves(s)
        assertTrue(moves.isNotEmpty())
        assertTrue(moves.all { it.isCapture })
    }

    @Test
    fun atomic_captureExplodesNeighborsAndCanWin() {
        var s = FenCodec.fromFen("4k3/4r3/8/8/8/8/8/4R1K1 w - - 0 1", GameMode.ATOMIC)
        val cap = ChessEngine.generateLegalMoves(s).firstOrNull { it.toUci() == "e1e7" }
        assertNotNull(cap)
        s = ChessEngine.makeMove(s, cap!!)
        assertEquals(null, s.kingSquare(PieceColor.BLACK))
        assertTrue(s.status is GameStatus.VariantWin)
    }

    @Test
    fun crazyhouse_capturedPieceJoinsPocketAndDrops() {
        var s = FenCodec.fromFen("4k3/8/8/3p4/4P3/8/8/4K3 w - - 0 1", GameMode.CRAZYHOUSE)
        val cap = ChessEngine.generateLegalMoves(s).first { it.toUci() == "e4d5" }
        s = ChessEngine.makeMove(s, cap)
        assertTrue(s.whitePocket.contains(PieceType.PAWN))
    }

    @Test
    fun capablanca_uses10x8Board() {
        val s = ChessEngine.newGame(GameMode.CAPABLANCA)
        assertEquals(10, s.width)
        assertEquals(8, s.height)
        assertTrue(s.board.values.any { it.type == PieceType.ARCHBISHOP })
        assertTrue(s.board.values.any { it.type == PieceType.CHANCELLOR })
    }

    @Test
    fun bzonePower_swapAndUndoWork() {
        val s = ChessEngine.newGame(GameMode.BZONE_POWER)
        val swapped = ChessEngine.applySwapPower(s, Square.fromAlgebraic("b1")!!, Square.fromAlgebraic("c1")!!)
        assertNotNull(swapped)
        assertEquals(PieceType.BISHOP, swapped!!.pieceAt(Square.fromAlgebraic("b1")!!)?.type)
        assertEquals(PieceType.KNIGHT, swapped.pieceAt(Square.fromAlgebraic("c1")!!)?.type)
        val undone = ChessEngine.undo(swapped, 1)
        assertEquals(PieceType.KNIGHT, undone.pieceAt(Square.fromAlgebraic("b1")!!)?.type)
    }

    @Test
    fun undoAndPgnRoundTrip() {
        var s = ChessEngine.newGame(GameMode.STANDARD)
        val e4 = ChessEngine.generateLegalMoves(s).first { it.toUci() == "e2e4" }
        s = ChessEngine.makeMove(s, e4)
        val e5 = ChessEngine.generateLegalMoves(s).first { it.toUci() == "e7e5" }
        s = ChessEngine.makeMove(s, e5)
        val pgn = PgnCodec.exportPgn(s)
        val imported = PgnCodec.importSanMoves(pgn)
        assertNotNull(imported)
        assertEquals(2, imported!!.history.size)
        val back = ChessEngine.undo(s, 1)
        assertEquals(1, back.history.size)
    }

    @Test
    fun allPuzzlesHaveLegalSolutionFirstMove() {
        for (p in PuzzleCatalog.ALL_PUZZLES) {
            val st = FenCodec.fromFen(p.fen, GameMode.STANDARD)
            val expected = p.solutionUci.first()
            val match = ChessEngine.generateLegalMoves(st).firstOrNull {
                it.toUci() == expected || it.toUci().take(4) == expected.take(4)
            }
            assertNotNull("Puzzle ${p.id} move $expected must be legal", match)
        }
    }

    @Test
    fun offlineAi_returnsLegalMove() = runTest {
        val ai = BzoneAiEngine()
        val state = ChessEngine.newGame(GameMode.STANDARD)
        val move = ai.chooseBestMove(state, AiDifficulty.EASY, AiPersonality.BALANCED)
        assertNotNull(move)
        assertTrue(ChessEngine.generateLegalMoves(state).any { it.toUci() == move!!.toUci() })
    }

    @Test
    fun openingBook_returnsLegalMoveFromStandardStart() {
        val start = ChessEngine.newGame(GameMode.STANDARD)
        val bookStart = OpeningBook.findBookMoveUci(start)
        assertNotNull(bookStart)
        assertTrue(ChessEngine.generateLegalMoves(start).any { it.toUci() == bookStart })

        val e4 = ChessEngine.generateLegalMoves(start).first { it.toUci() == "e2e4" }
        val afterE4 = ChessEngine.makeMove(start, e4)
        val bookReply = OpeningBook.findBookMoveUci(afterE4)
        assertNotNull(bookReply)
        assertTrue(ChessEngine.generateLegalMoves(afterE4).any { it.toUci() == bookReply })
    }

    @Test
    fun allMultiStepMateIn2Puzzles_reachCheckmate() {
        val mate2Ids = listOf("puz_m2_01", "puz_m2_02", "puz_m2_03")
        for (id in mate2Ids) {
            val p = PuzzleCatalog.ALL_PUZZLES.first { it.id == id }
            var st = FenCodec.fromFen(p.fen, GameMode.STANDARD)
            for (uci in p.solutionUci) {
                val mv = ChessEngine.generateLegalMoves(st).firstOrNull {
                    it.toUci() == uci || it.toUci().take(4) == uci.take(4)
                }
                assertNotNull("Puzzle $id move $uci must be legal", mv)
                st = ChessEngine.makeMove(st, mv!!)
            }
            assertTrue("Puzzle $id should end in Checkmate, got ${st.status}", st.status is GameStatus.Checkmate)
        }
    }

    @Test
    fun dailyPuzzle_returnsValidPuzzle() {
        val p1 = PuzzleCatalog.getDailyPuzzle(1)
        val p2 = PuzzleCatalog.getDailyPuzzle(2)
        assertTrue(p1.isDaily)
        assertTrue(p2.isDaily)
        assertTrue(p1.id != p2.id)
    }

    @Test
    fun allBoardAndPieceSkins_resolveCleanly() {
        assertEquals(10, BoardTheme.entries.size)
        assertEquals(6, PieceTheme.entries.size)
        for (bt in BoardTheme.entries) {
            val pal = paletteFor(bt)
            assertEquals(3, pal.glLightRgb.size)
            assertEquals(3, pal.glDarkRgb.size)
            for (pt in PieceTheme.entries) {
                val ps = pieceStyleFor(pt, pal)
                assertEquals(3, ps.glWhiteRgb.size)
                assertEquals(3, ps.glBlackRgb.size)
                assertTrue(ps.glShininess > 0f)
            }
        }
    }

    @Test
    fun zobristHash_isDeterministicAndSensitiveToPosition() {
        val start1 = ChessEngine.newGame(GameMode.STANDARD)
        val start2 = ChessEngine.newGame(GameMode.STANDARD)
        assertEquals(ZobristHash.compute(start1), ZobristHash.compute(start2))

        val e4 = ChessEngine.generateLegalMoves(start1).first { it.toUci() == "e2e4" }
        val afterE4 = ChessEngine.makeMove(start1, e4)
        assertNotEquals(ZobristHash.compute(start1), ZobristHash.compute(afterE4))

        val blitzStart = ChessEngine.newGame(GameMode.BLITZ)
        assertNotEquals(ZobristHash.compute(start1), ZobristHash.compute(blitzStart))
    }

    @Test
    fun allMateIn3Puzzles_reachCheckmate() {
        val mate3Ids = listOf("puz_m3_01", "puz_m3_02")
        for (id in mate3Ids) {
            val p = PuzzleCatalog.ALL_PUZZLES.first { it.id == id }
            var st = FenCodec.fromFen(p.fen, GameMode.STANDARD)
            for (uci in p.solutionUci) {
                val mv = ChessEngine.generateLegalMoves(st).firstOrNull {
                    it.toUci() == uci || it.toUci().take(4) == uci.take(4)
                }
                assertNotNull("Puzzle $id move $uci must be legal", mv)
                st = ChessEngine.makeMove(st, mv!!)
            }
            assertTrue("Puzzle $id should end in Checkmate, got ${st.status}", st.status is GameStatus.Checkmate)
        }
    }

    @Test
    fun allEndgameTrainerPuzzles_haveLegalLines() {
        val ids = listOf("puz_end_kp_01", "puz_end_lucena", "puz_end_philidor")
        for (id in ids) {
            val p = PuzzleCatalog.ALL_PUZZLES.first { it.id == id }
            var st = FenCodec.fromFen(p.fen, GameMode.STANDARD)
            for (uci in p.solutionUci) {
                val mv = ChessEngine.generateLegalMoves(st).firstOrNull {
                    it.toUci() == uci || it.toUci().take(4) == uci.take(4)
                }
                assertNotNull("Endgame puzzle $id move $uci must be legal", mv)
                st = ChessEngine.makeMove(st, mv!!)
            }
        }
    }

    @Test
    fun eloCalculator_updatesCorrectlyWithinBounds() {
        val winRating = EloCalculator.computeNewElo(1000, 1200, 1.0)
        assertTrue("Winning against higher rated opponent should gain Elo", winRating > 1000)

        val lossRating = EloCalculator.computeNewElo(1000, 700, 0.0)
        assertTrue("Losing against lower rated opponent should lose Elo", lossRating < 1000)

        assertEquals(100, EloCalculator.computeNewElo(100, 1800, 0.0))
        assertEquals(3200, EloCalculator.computeNewElo(3200, 700, 1.0))
    }
}
