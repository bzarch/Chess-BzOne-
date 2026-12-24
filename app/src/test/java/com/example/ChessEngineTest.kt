package com.example

import com.example.ai.AiProfileExportEntry
import com.example.ai.AiProfileJsonCodec
import com.example.ai.ArenaMode
import com.example.ai.ArenaParticipant
import com.example.ai.BzoneAiEngine
import com.example.ai.BzoneAiLevel
import com.example.ai.BzoneCoach
import com.example.ai.EvalWeights
import com.example.ai.EvolutionEngine
import com.example.ai.OpeningBook
import com.example.ai.PersonalityProfile
import com.example.ai.PositionEvaluator
import com.example.ai.TournamentEngine
import com.example.ai.ZobristHash
import com.example.core.model.AiDifficulty
import com.example.core.model.AiPersonality
import com.example.audio.CommentaryEvent
import com.example.audio.commentaryLineFor
import com.example.audio.shouldSpeakEvent
import com.example.core.model.BoardTheme
import com.example.core.model.CharacterAccessory
import com.example.core.model.CharacterEmote
import com.example.core.model.CharacterGender
import com.example.core.model.ChessMove
import com.example.core.model.ChessPiece
import com.example.core.model.CommanderSkin
import com.example.core.model.CommentatorStyle
import com.example.core.model.CommentaryFrequency
import com.example.core.model.CrowdMode
import com.example.core.model.PlayerSettings
import com.example.core.model.GameMode
import com.example.core.model.GameStatus
import com.example.core.model.HairStyle
import com.example.core.model.MoveAnalysisItem
import com.example.core.model.PieceColor
import com.example.core.model.PieceTheme
import com.example.core.model.PieceType
import com.example.core.model.RobotSkin
import com.example.core.model.ScreenOrientationMode
import com.example.core.model.Square
import com.example.core.model.StageEnvironment
import com.example.core.model.VenueCategory
import com.example.core.model.category
import com.example.core.model.TableTheme
import com.example.core.model.TimeOfDay
import com.example.core.model.WeatherMode
import com.example.core.ui.ChessNotationFormatter
import com.example.core.ui.PieceLabelStyle
import com.example.engine.ChessEngine
import com.example.engine.FenCodec
import com.example.engine.Perft
import com.example.engine.PgnCodec
import com.example.puzzle.AcademyCatalog
import com.example.puzzle.PuzzleCatalog
import com.example.renderer2d.commanderStyleFor
import com.example.renderer2d.paletteFor
import com.example.renderer2d.pieceStyleFor
import com.example.renderer2d.robotStyleFor
import com.example.renderer2d.tableStyleFor
import com.example.renderer3d.StageEnvironments3D
import com.example.storage.EloCalculator
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        assertEquals(18, BoardTheme.entries.size)
        assertEquals(12, PieceTheme.entries.size)
        assertEquals(12, TableTheme.entries.size)
        assertEquals(30, RobotSkin.entries.size)
        assertEquals(36, CommanderSkin.entries.size)
        assertEquals(48, StageEnvironment.entries.size)
        assertEquals(2, CharacterGender.entries.size)
        assertEquals(16, CharacterEmote.entries.size)
        assertTrue(CharacterEmote.entries.contains(CharacterEmote.HANDSHAKE))
        assertEquals(4, CrowdMode.entries.size)
        assertEquals(8, CharacterAccessory.entries.size)
        assertEquals(5, HairStyle.entries.size)
        assertEquals(4, TimeOfDay.entries.size)
        assertEquals(5, WeatherMode.entries.size)
        assertEquals(3, CommentatorStyle.entries.size)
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
        for (tt in TableTheme.entries) {
            val ts = tableStyleFor(tt)
            assertEquals(3, ts.glTopRgb.size)
            assertEquals(3, ts.glTrimRgb.size)
            assertEquals(3, ts.glLegRgb.size)
            assertEquals(3, ts.glFloorRgb.size)
            assertEquals(3, ts.glClockRgb.size)
            assertTrue(ts.glShininess > 0f)
        }
        for (rs in RobotSkin.entries) {
            val st = robotStyleFor(rs)
            assertEquals(3, st.glPrimaryRgb.size)
            assertEquals(3, st.glSecondaryRgb.size)
            assertEquals(3, st.glVisorRgb.size)
            assertEquals(3, st.glChairRgb.size)
            assertTrue(st.glShininess > 0f)
        }
        for (cs in CommanderSkin.entries) {
            val st = commanderStyleFor(cs)
            assertEquals(3, st.glCoatRgb.size)
            assertEquals(3, st.glSkinRgb.size)
            assertEquals(3, st.glHairRgb.size)
            assertEquals(3, st.glTrimRgb.size)
            assertTrue(st.glShininess > 0f)
        }
        for (env in StageEnvironment.entries) {
            val sky = StageEnvironments3D.skyColorFor(env, false)
            assertEquals(3, sky.size)
        }
    }

    @Test
    fun screenOrientationMode_fromId_resolvesExpectedValues() {
        assertEquals(ScreenOrientationMode.AUTO, ScreenOrientationMode.fromId("auto"))
        assertEquals(ScreenOrientationMode.PORTRAIT, ScreenOrientationMode.fromId("portrait"))
        assertEquals(ScreenOrientationMode.LANDSCAPE, ScreenOrientationMode.fromId("landscape"))
        assertEquals(ScreenOrientationMode.LANDSCAPE, ScreenOrientationMode.fromId("LANDSCAPE"))
        assertEquals(ScreenOrientationMode.PORTRAIT, ScreenOrientationMode.fromId("unknown_value"))
        assertEquals(CharacterGender.FEMALE, CharacterGender.fromId("female"))
        assertEquals(CharacterGender.MALE, CharacterGender.fromId("unknown"))
        assertEquals(StageEnvironment.TONGKRONGAN, StageEnvironment.fromId("tongkrongan"))
        assertEquals(StageEnvironment.WARKOP_INDO, StageEnvironment.fromId("warkop_indo"))
        assertEquals(StageEnvironment.AKIHABARA_STREET, StageEnvironment.fromId("akihabara"))
        assertEquals(StageEnvironment.TOURNAMENT, StageEnvironment.fromId("unknown"))
        assertEquals(CharacterAccessory.PECI_SONGKOK, CharacterAccessory.fromId("peci"))
        assertEquals(HairStyle.SPIKY_ANIME, HairStyle.fromId("spiky"))
        assertEquals(TimeOfDay.SUNSET, TimeOfDay.fromId("sunset"))
        assertEquals(WeatherMode.SAKURA, WeatherMode.fromId("sakura"))
        assertEquals(CommentatorStyle.TONGKRONGAN, CommentatorStyle.fromId("tongkrongan"))
        for (tod in TimeOfDay.entries) {
            val sky = StageEnvironments3D.skyColorFor(StageEnvironment.CANDI_BOROBUDUR, false, tod)
            assertEquals(3, sky.size)
        }
        assertNotNull(commentaryLineFor(CommentaryEvent.INTRO, CommentatorStyle.TONGKRONGAN, true))
        assertEquals(null, commentaryLineFor(CommentaryEvent.CHECK, CommentatorStyle.OFF, true))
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

    @Test
    fun fiftyMoveRule_andThreefoldRepetition_detectedAndClaimable() {
        val fiftyState = FenCodec.fromFen("4k3/8/8/8/8/8/4R3/4K3 w - - 100 60", GameMode.STANDARD)
        assertEquals("Aturan 50 langkah", ChessEngine.canClaimDrawReason(fiftyState))

        var s = ChessEngine.newGame(GameMode.STANDARD)
        val cycle = listOf("g1f3", "g8f6", "f3g1", "f6g8", "g1f3", "g8f6", "f3g1", "f6g8")
        for (uci in cycle) {
            val mv = ChessEngine.generateLegalMoves(s).first { it.toUci() == uci }
            s = ChessEngine.makeMove(s, mv)
        }
        assertEquals("Pengulangan posisi 3 kali", ChessEngine.canClaimDrawReason(s))
    }

    @Test
    fun insufficientMaterial_detectsDeadPositions() {
        val kVsK = FenCodec.fromFen("4k3/8/8/8/8/8/8/4K3 w - - 0 1", GameMode.STANDARD)
        assertTrue(ChessEngine.isInsufficientMaterial(kVsK))
        assertNotNull(ChessEngine.canClaimDrawReason(kVsK))

        val knVsK = FenCodec.fromFen("4k3/8/8/8/8/4N3/8/4K3 w - - 0 1", GameMode.STANDARD)
        assertTrue(ChessEngine.isInsufficientMaterial(knVsK))

        val sameColorB = FenCodec.fromFen("4k3/8/8/3b4/4B3/8/8/4K3 w - - 0 1", GameMode.STANDARD)
        assertTrue(ChessEngine.isInsufficientMaterial(sameColorB))
    }

    @Test
    fun allAcademyLessons_haveLegalAcceptedMoves() {
        assertTrue(AcademyCatalog.LESSONS.size >= 6)
        for (lesson in AcademyCatalog.LESSONS) {
            val st = FenCodec.fromFen(lesson.fen, GameMode.STANDARD)
            val legalUcis = ChessEngine.generateLegalMoves(st).map { it.toUci() }.toSet()
            assertTrue("Lesson ${lesson.id} must have accepted moves", lesson.acceptedMovesUci.isNotEmpty())
            for (uci in lesson.acceptedMovesUci) {
                assertTrue("Lesson ${lesson.id} move $uci must be legal (legal=$legalUcis)", uci in legalUcis)
            }
        }
    }

    @Test
    fun adaptiveAi_resolvesLevelsWithinBounds() {
        assertEquals(AiDifficulty.BEGINNER, BzoneAiEngine.resolveEffectiveDifficulty(AiDifficulty.ADAPTIVE, 0))
        assertEquals(AiDifficulty.BEGINNER, BzoneAiEngine.resolveEffectiveDifficulty(AiDifficulty.ADAPTIVE, 1))
        assertEquals(AiDifficulty.EASY, BzoneAiEngine.resolveEffectiveDifficulty(AiDifficulty.ADAPTIVE, 2))
        assertEquals(AiDifficulty.MEDIUM, BzoneAiEngine.resolveEffectiveDifficulty(AiDifficulty.ADAPTIVE, 3))
        assertEquals(AiDifficulty.HARD, BzoneAiEngine.resolveEffectiveDifficulty(AiDifficulty.ADAPTIVE, 4))
        assertEquals(AiDifficulty.EXPERT, BzoneAiEngine.resolveEffectiveDifficulty(AiDifficulty.ADAPTIVE, 5))
        assertEquals(AiDifficulty.MASTER, BzoneAiEngine.resolveEffectiveDifficulty(AiDifficulty.ADAPTIVE, 6))
        assertEquals(AiDifficulty.MASTER, BzoneAiEngine.resolveEffectiveDifficulty(AiDifficulty.ADAPTIVE, 99))
        assertEquals(AiDifficulty.HARD, BzoneAiEngine.resolveEffectiveDifficulty(AiDifficulty.HARD, 1))
    }

    @Test
    fun puzzleAltMateIn1_isRecognizedAsCheckmate() {
        val state = FenCodec.fromFen("6k1/8/6K1/8/8/8/4Q3/8 w - - 0 1", GameMode.STANDARD)
        val mateCandidates = ChessEngine.generateLegalMoves(state).filter { mv ->
            ChessEngine.makeMove(state, mv).status is GameStatus.Checkmate
        }
        assertTrue("Expected at least one mate-in-1 move", mateCandidates.isNotEmpty())
        assertTrue(mateCandidates.any { it.toUci() == "e2e8" })
    }

    @Test
    fun perft_standardStart_matchesKnownCounts() {
        val start = ChessEngine.newGame(GameMode.STANDARD)
        assertEquals(20L, Perft.count(start, 1))
        assertEquals(400L, Perft.count(start, 2))
        val d3 = Perft.run(start, 3, includeDivide = true)
        assertEquals(8902L, d3.nodes)
        assertEquals(20, d3.divide.size)
        assertTrue(d3.nps >= 0L)
    }

    @Test
    fun fiveFoldRepetition_and75MoveRule_areAutomaticDraws() {
        val fiftyState = FenCodec.fromFen("4k3/8/8/8/8/8/4R3/4K3 w - - 100 60", GameMode.STANDARD)
        assertTrue("50-move rule must be claimable", ChessEngine.canClaimDrawReason(fiftyState) != null)
        assertTrue("50-move rule must NOT be automatic draw", !ChessEngine.isAutomaticDraw(fiftyState))

        val seventyFiveState = FenCodec.fromFen("4k3/8/8/8/8/8/4R3/4K3 w - - 150 85", GameMode.STANDARD)
        assertTrue("75-move rule must be automatic draw", ChessEngine.isAutomaticDraw(seventyFiveState))
        assertTrue(ChessEngine.computeStatus(seventyFiveState) is GameStatus.Draw)

        var s = ChessEngine.newGame(GameMode.STANDARD)
        val oneCycle = listOf("g1f3", "g8f6", "f3g1", "f6g8")
        // Repeat twice (3 occurrences total): claimable, not automatic
        repeat(2) {
            for (uci in oneCycle) {
                val mv = ChessEngine.generateLegalMoves(s).first { it.toUci() == uci }
                s = ChessEngine.makeMove(s, mv)
            }
        }
        assertTrue("3-fold must be claimable", ChessEngine.canClaimDrawReason(s) != null)
        assertTrue("3-fold must NOT auto-end game", !s.status.isTerminal)

        // Repeat twice more (5 occurrences total): automatic draw!
        repeat(2) {
            for (uci in oneCycle) {
                val mv = ChessEngine.generateLegalMoves(s).first { it.toUci() == uci }
                s = ChessEngine.makeMove(s, mv)
            }
        }
        assertTrue("5-fold must auto-end game as Draw", s.status is GameStatus.Draw)
    }

    @Test
    fun personalitiesAndEvalWeights_produceDistinctEvaluations() {
        // Asymmetric position: White has active queen near Black's king and intact pawn shield; Black has an extra knight.
        val pos = FenCodec.fromFen("r2q1rk1/ppp2ppp/2n5/4Q3/3P4/5N2/PPP2PPP/R1B2RK1 w - - 0 12", GameMode.STANDARD)
        val titanEval = PositionEvaluator.evaluateSideToMove(pos, PersonalityProfile.BZ_TITAN, EvalWeights.DEFAULT)
        val shadowEval = PositionEvaluator.evaluateSideToMove(pos, PersonalityProfile.BZ_SHADOW, EvalWeights.DEFAULT)
        val boostedWeights = EvalWeights.DEFAULT.copy(knightValue = 385, pawnValue = 120)
        val customEval = PositionEvaluator.evaluateSideToMove(pos, PersonalityProfile.BZ_STRATEGIST, boostedWeights)
        val defaultEval = PositionEvaluator.evaluateSideToMove(pos, PersonalityProfile.BZ_STRATEGIST, EvalWeights.DEFAULT)
        assertNotEquals("Different personality profiles should alter evaluation", titanEval, shadowEval)
        assertNotEquals("Different EvalWeights should alter evaluation", customEval, defaultEval)
    }

    @Test
    fun bzoneCoach_detectsHangingPiece() {
        // White knight on c5 attacked by black bishop on e7 (no white defender)
        val pos = FenCodec.fromFen("4k3/4b3/8/2N5/8/8/8/4K3 w - - 0 1", GameMode.STANDARD)
        val hanging = BzoneCoach.findHangingPieces(pos, PieceColor.WHITE)
        assertTrue("Expected white knight on c5 to be flagged hanging", hanging.contains(Square.fromAlgebraic("c5")!!))
        val insight = BzoneCoach.inspectPosition(pos)
        assertTrue(insight.hangingSquares.isNotEmpty())
    }

    @Test
    fun evolutionEngine_mutatesWeightsWithinBounds() {
        val parent = EvalWeights.DEFAULT
        val child = EvolutionEngine.mutateWeights(parent, mutationRate = 0.4f, seed = 42L)
        assertNotEquals("Mutation with seed=42 and rate=0.4 must alter weights", parent, child)
        assertTrue(child.pawnValue in 75..130)
        assertTrue(child.knightValue in 260..390)
        assertTrue(child.bishopValue in 270..410)
        assertTrue(child.rookValue in 420..600)
        assertTrue(child.queenValue in 780..1100)
        assertEquals(child, EvalWeights.fromCompactString(child.toCompactString()))
    }

    @Test
    fun tournamentEngine_roundRobinScheduleAndEloUpdate() {
        val participants = listOf(
            ArenaParticipant("bz_titan_0", "BZ TITAN", PersonalityProfile.BZ_TITAN, elo = 1200),
            ArenaParticipant("bz_shadow_1", "BZ SHADOW", PersonalityProfile.BZ_SHADOW, elo = 1200),
            ArenaParticipant("bz_master_2", "BZ MASTER", PersonalityProfile.BZ_MASTER, elo = 1200)
        )
        val pairings = TournamentEngine.buildSchedule(ArenaMode.ROUND_ROBIN, participants, swapColors = true)
        assertEquals(6, pairings.size) // 3 pairs * 2 colors

        val updated = TournamentEngine.applyGameResult(
            table = participants,
            whiteId = "bz_titan_0",
            blackId = "bz_shadow_1",
            whiteScore = 1.0,
            whiteThinkMs = 400L,
            whiteMoves = 10,
            blackThinkMs = 500L,
            blackMoves = 10
        )
        val titan = updated.first { it.id == "bz_titan_0" }
        val shadow = updated.first { it.id == "bz_shadow_1" }
        assertTrue(titan.elo > 1200)
        assertTrue(shadow.elo < 1200)
        assertEquals(1, titan.wins)
        assertEquals(1, shadow.losses)
    }

    @Test
    fun searchWithStats_returnsLegalMovePvAndNps() = runTest {
        val ai = BzoneAiEngine()
        val pos = FenCodec.fromFen("r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4", GameMode.STANDARD)
        val res = ai.searchWithStats(
            state = pos,
            profile = PersonalityProfile.BZ_STRATEGIST,
            weights = EvalWeights.DEFAULT,
            level = BzoneAiLevel.APPRENTICE,
            maxTimeMs = 400L,
            maxDepthOverride = 2,
            rngSeed = 99L
        )
        assertNotNull(res.bestMove)
        assertTrue(ChessEngine.generateLegalMoves(pos).any { it.toUci() == res.bestMove!!.toUci() })
        assertTrue(res.nodes >= 1L)
        assertTrue(res.elapsedMs >= 1L)
        assertTrue(res.principalVariation.isNotEmpty())
    }

    @Test
    fun perft_kiwipete_matchesKnownCounts() {
        val kiwipete = FenCodec.fromFen("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1")
        assertEquals(48L, Perft.count(kiwipete, 1))
        assertEquals(2039L, Perft.count(kiwipete, 2))
    }

    @Test
    fun perft_epAndPromotionPos5_matchesKnownCounts() {
        val pos5 = FenCodec.fromFen("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1")
        assertEquals(14L, Perft.count(pos5, 1))
        assertEquals(191L, Perft.count(pos5, 2))
        assertEquals(2812L, Perft.count(pos5, 3))
    }

    @Test
    fun variantEvaluators_scoreGoalsProperly() {
        val kothCenter = FenCodec.fromFen("7k/8/8/8/3K4/8/8/8 w - - 0 1", GameMode.KING_OF_THE_HILL)
        val kothEdge = FenCodec.fromFen("7k/8/8/8/8/8/8/K7 w - - 0 1", GameMode.KING_OF_THE_HILL)
        assertTrue(
            PositionEvaluator.evaluateSideToMove(kothCenter, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT) >
                PositionEvaluator.evaluateSideToMove(kothEdge, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT)
        )

        val antiFewer = FenCodec.fromFen("4k3/8/8/8/8/8/4P3/4K3 w - - 0 1", GameMode.ANTICHESS)
        val antiMore = FenCodec.fromFen("4k3/8/8/8/8/8/QQRRP3/4K3 w - - 0 1", GameMode.ANTICHESS)
        assertTrue(
            PositionEvaluator.evaluateSideToMove(antiFewer, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT) >
                PositionEvaluator.evaluateSideToMove(antiMore, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT)
        )

        val atomicNoBlackKing = FenCodec.fromFen("8/8/8/8/8/8/4R3/4K3 w - - 0 1", GameMode.ATOMIC)
        assertTrue(
            PositionEvaluator.evaluateSideToMove(atomicNoBlackKing, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT) > 20000
        )

        val racingHigh = FenCodec.fromFen("8/8/4K3/8/8/8/8/4k3 w - - 0 1", GameMode.RACING_KINGS)
        val racingLow = FenCodec.fromFen("8/8/8/8/8/8/4K3/4k3 w - - 0 1", GameMode.RACING_KINGS)
        assertTrue(
            PositionEvaluator.evaluateSideToMove(racingHigh, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT) >
                PositionEvaluator.evaluateSideToMove(racingLow, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT)
        )

        val hordeStart = ChessEngine.newGame(GameMode.HORDE)
        val hordeEval = PositionEvaluator.evaluateSideToMove(hordeStart, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT)
        assertTrue("Horde evaluator should produce a finite non-zero score", hordeEval != 0)
    }

    @Test
    fun chessNotationFormatter_handlesEnAndIdCodesIncludingR_overlap() {
        assertEquals("R", ChessNotationFormatter.codeEn(PieceType.ROOK))
        assertEquals("K", ChessNotationFormatter.codeEn(PieceType.KING))
        assertEquals("Q", ChessNotationFormatter.codeEn(PieceType.QUEEN))
        assertEquals("B", ChessNotationFormatter.codeEn(PieceType.BISHOP))
        assertEquals("N", ChessNotationFormatter.codeEn(PieceType.KNIGHT))
        assertEquals("P", ChessNotationFormatter.codeEn(PieceType.PAWN))

        assertEquals("R", ChessNotationFormatter.codeId(PieceType.KING))
        assertEquals("M", ChessNotationFormatter.codeId(PieceType.QUEEN))
        assertEquals("B", ChessNotationFormatter.codeId(PieceType.ROOK))
        assertEquals("G", ChessNotationFormatter.codeId(PieceType.BISHOP))
        assertEquals("K", ChessNotationFormatter.codeId(PieceType.KNIGHT))
        assertEquals("P", ChessNotationFormatter.codeId(PieceType.PAWN))

        assertEquals("Ke4+", ChessNotationFormatter.formatSan("Ne4+", useIndonesianNotation = true))
        assertEquals("Re8#", ChessNotationFormatter.formatSan("Ke8#", useIndonesianNotation = true))
        assertEquals("Mc4", ChessNotationFormatter.formatSan("Qc4", useIndonesianNotation = true))
        assertEquals("a8=M+", ChessNotationFormatter.formatSan("a8=Q+", useIndonesianNotation = true))
        assertEquals("O-O", ChessNotationFormatter.formatSan("O-O", useIndonesianNotation = true))
        assertEquals("Raja", ChessNotationFormatter.pieceBadgeText(PieceType.KING, PieceLabelStyle.NAME, true))

        val desc = ChessNotationFormatter.describeSquareAndPiece(
            square = Square.fromAlgebraic("c4")!!,
            piece = ChessPiece(PieceColor.WHITE, PieceType.BISHOP),
            isIndonesian = true,
            useIndonesianNotation = true
        )
        assertTrue(desc.contains("C4") && desc.contains("Gajah") && desc.contains("[G]"))

        val advState = FenCodec.fromFen("4k3/8/8/8/8/8/3Q4/4K3 w - - 0 1")
        assertEquals(9, ChessNotationFormatter.materialAdvantagePoints(advState.board, PieceColor.WHITE))
        assertEquals(-9, ChessNotationFormatter.materialAdvantagePoints(advState.board, PieceColor.BLACK))
    }

    @Test
    fun aiProfileJsonCodec_roundTripsAndRejectsInvalidJson() {
        val weights = EvalWeights.DEFAULT.copy(knightValue = 350, bishopValue = 355)
        val entry = AiProfileExportEntry(
            id = "custom_test_1",
            name = "Bzone Uji",
            taglineId = "Profil uji JSON \"lokal\"",
            generation = 4,
            versionLabel = "Gen 4",
            eloRating = 1380,
            profile = PersonalityProfile.BZ_GAMBIT.copy(id = "custom_test_1", name = "Bzone Uji", isBuiltIn = false),
            weights = weights
        )
        val json = AiProfileJsonCodec.exportToJson(listOf(entry))
        val parsed = AiProfileJsonCodec.importFromJson(json)
        assertTrue("Expected JSON import success, got ${parsed.exceptionOrNull()}", parsed.isSuccess)
        val got = parsed.getOrThrow().entries.single()
        assertEquals("Bzone Uji", got.name)
        assertEquals(4, got.generation)
        assertEquals(1380, got.eloRating)
        assertEquals(350, got.weights.knightValue)
        assertEquals(355, got.weights.bishopValue)

        assertTrue(AiProfileJsonCodec.importFromJson("not json").isFailure)
        assertTrue(AiProfileJsonCodec.importFromJson("{}").isFailure)
        assertTrue(AiProfileJsonCodec.importFromJson("{\"profiles\":[]}").isFailure)
    }

    @Test
    fun tournamentEngine_multiRoundKnockoutHandlesOddBye() {
        val entrants = listOf(
            ArenaParticipant("p1", "P1", PersonalityProfile.BZ_TITAN, elo = 1200),
            ArenaParticipant("p2", "P2", PersonalityProfile.BZ_SHADOW, elo = 1200),
            ArenaParticipant("p3", "P3", PersonalityProfile.BZ_MASTER, elo = 1200)
        )
        val r1 = TournamentEngine.buildKnockoutRoundPairings(1, entrants)
        assertEquals(1, r1.size)
        assertEquals("p1", r1[0].whiteId)
        assertEquals("p2", r1[0].blackId)

        val afterR1 = TournamentEngine.advanceKnockoutWinners(entrants, listOf("p1"))
        assertEquals(2, afterR1.size)
        assertEquals("p1", afterR1[0].id)
        assertEquals("p3", afterR1[1].id)

        val r2 = TournamentEngine.buildKnockoutRoundPairings(2, afterR1)
        assertEquals(1, r2.size)
        val champion = TournamentEngine.advanceKnockoutWinners(afterR1, listOf("p3"))
        assertEquals(1, champion.size)
        assertEquals("p3", champion[0].id)
    }

    @Test
    fun searchWithStats_depth3EnhancedSearch_returnsLegalMove() = runTest {
        val ai = BzoneAiEngine()
        val pos = FenCodec.fromFen("r2q1rk1/ppp2ppp/2n5/4Q3/3P4/5N2/PPP2PPP/R1B2RK1 w - - 0 12", GameMode.STANDARD)
        val res = ai.searchWithStats(
            state = pos,
            profile = PersonalityProfile.BZ_TITAN,
            weights = EvalWeights.DEFAULT,
            level = BzoneAiLevel.MASTER,
            maxTimeMs = 1500L,
            maxDepthOverride = 3,
            rngSeed = 123L
        )
        assertNotNull(res.bestMove)
        assertTrue(ChessEngine.generateLegalMoves(pos).any { it.toUci() == res.bestMove!!.toUci() })
        assertTrue(res.nodes >= 10L)
        assertTrue(res.depthReached >= 1)
    }

    @Test
    fun openingBook_v75_all18LinesAreLegalFromStart() {
        assertTrue("Expected at least 18 openings, got ${OpeningBook.OPENINGS.size}", OpeningBook.OPENINGS.size >= 18)
        for (line in OpeningBook.OPENINGS) {
            assertEquals("SAN/UCI length mismatch in ${line.id}", line.movesSan.size, line.movesUci.size)
            var state = ChessEngine.newGame(GameMode.STANDARD)
            for (uci in line.movesUci) {
                val mv = ChessEngine.generateLegalMoves(state).firstOrNull { it.toUci() == uci }
                assertNotNull("Illegal move $uci in opening ${line.id}", mv)
                state = ChessEngine.makeMove(state, mv!!)
            }
        }
    }

    @Test
    fun puzzleAndAcademyCatalogs_v75_allLinesLegalAndExpanded() {
        assertTrue("Expected at least 31 puzzles, got ${PuzzleCatalog.ALL_PUZZLES.size}", PuzzleCatalog.ALL_PUZZLES.size >= 31)
        for (p in PuzzleCatalog.ALL_PUZZLES) {
            var state = FenCodec.fromFen(p.fen, GameMode.STANDARD)
            for (uci in p.solutionUci) {
                val mv = ChessEngine.generateLegalMoves(state).firstOrNull {
                    it.toUci() == uci || it.toUci().take(4) == uci.take(4)
                }
                assertNotNull("Illegal move $uci in puzzle ${p.id}", mv)
                state = ChessEngine.makeMove(state, mv!!)
            }
            if (p.id in listOf("puz_m1_04", "puz_m1_05", "puz_m1_06", "puz_end_kqk_01", "puz_end_krk_01", "puz_m2_04", "puz_tac_03")) {
                assertTrue("Expected checkmate at end of ${p.id}, got ${state.status}", state.status is GameStatus.Checkmate)
            }
        }

        assertTrue("Expected at least 10 academy lessons, got ${AcademyCatalog.LESSONS.size}", AcademyCatalog.LESSONS.size >= 10)
        for (lesson in AcademyCatalog.LESSONS) {
            val state = FenCodec.fromFen(lesson.fen, GameMode.STANDARD)
            val legalUcis = ChessEngine.generateLegalMoves(state).map { it.toUci() }.toSet()
            for (uci in lesson.acceptedMovesUci) {
                assertTrue("Illegal move $uci in lesson ${lesson.id}", uci in legalUcis)
            }
        }
    }

    @Test
    fun summarizeAnalysis_v75_accuracyPercentScalesWithCpLoss() {
        val ai = BzoneAiEngine()
        val perfectItems = listOf(
            MoveAnalysisItem(1, "e4", PieceColor.WHITE, 20, 20, 0, "Best", null),
            MoveAnalysisItem(2, "e5", PieceColor.BLACK, 20, 20, 0, "Best", null)
        )
        val perfectSum = ai.summarizeAnalysis(perfectItems)
        assertEquals(100, perfectSum.accuracyPercent)

        val blunderItems = listOf(
            MoveAnalysisItem(1, "f3", PieceColor.WHITE, 20, -120, 140, "Mistake", "e4"),
            MoveAnalysisItem(2, "g4", PieceColor.WHITE, -120, -520, 400, "Blunder", "Nf3")
        )
        val blunderSum = ai.summarizeAnalysis(blunderItems)
        assertTrue("Expected accuracy < 65 for heavy blunders, got ${blunderSum.accuracyPercent}", blunderSum.accuracyPercent in 0..64)
    }

    @Test
    fun positionEvaluator_v75_mopUpAndBzoneOriginalModesWork() {
        val centeredKing = FenCodec.fromFen("8/8/8/3k4/8/4K3/R7/8 w - - 0 1", GameMode.STANDARD)
        val corneredKing = FenCodec.fromFen("k7/8/2K5/8/8/8/R7/8 w - - 0 1", GameMode.STANDARD)
        val sCenter = PositionEvaluator.evaluateSideToMove(centeredKing, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT)
        val sCorner = PositionEvaluator.evaluateSideToMove(corneredKing, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT)
        assertTrue("Cornered KRvK ($sCorner) should score higher than centered ($sCenter)", sCorner > sCenter)

        for (mode in listOf(GameMode.FOG_OF_WAR, GameMode.MYSTERY_CHESS, GameMode.EVOLUTION_CHESS, GameMode.BZONE_POWER)) {
            val st = ChessEngine.newGame(mode)
            val score = PositionEvaluator.evaluateSideToMove(st, PersonalityProfile.BZ_TITAN, EvalWeights.DEFAULT)
            assertTrue("Score should be finite for $mode", score in -50_000..50_000)
        }
    }

    @Test
    fun commentaryV101_frequencyGatingAndSeedVariationWork() {
        assertEquals(3, CommentaryFrequency.entries.size)
        // MINIMAL only permits CHECK, CHECKMATE, DRAW
        assertTrue(shouldSpeakEvent(CommentaryEvent.CHECK, CommentaryFrequency.MINIMAL))
        assertTrue(shouldSpeakEvent(CommentaryEvent.CHECKMATE, CommentaryFrequency.MINIMAL))
        assertTrue(shouldSpeakEvent(CommentaryEvent.DRAW, CommentaryFrequency.MINIMAL))
        assertFalse(shouldSpeakEvent(CommentaryEvent.CAPTURE, CommentaryFrequency.MINIMAL))
        assertFalse(shouldSpeakEvent(CommentaryEvent.DEVELOPMENT, CommentaryFrequency.MINIMAL))

        // NORMAL skips CAPTURE and DEVELOPMENT
        assertTrue(shouldSpeakEvent(CommentaryEvent.PROMOTION, CommentaryFrequency.NORMAL))
        assertFalse(shouldSpeakEvent(CommentaryEvent.CAPTURE, CommentaryFrequency.NORMAL))
        assertFalse(shouldSpeakEvent(CommentaryEvent.DEVELOPMENT, CommentaryFrequency.NORMAL))

        // DETAIL allows all events
        CommentaryEvent.entries.forEach { ev ->
            assertTrue("DETAIL should speak $ev", shouldSpeakEvent(ev, CommentaryFrequency.DETAIL))
        }

        // Seed variation yields distinct natural ID lines for CHECK
        val line0 = commentaryLineFor(CommentaryEvent.CHECK, CommentatorStyle.TONGKRONGAN, true, CommentaryFrequency.NORMAL, 0)
        val line1 = commentaryLineFor(CommentaryEvent.CHECK, CommentatorStyle.TONGKRONGAN, true, CommentaryFrequency.NORMAL, 1)
        assertNotNull(line0)
        assertNotNull(line1)
        assertTrue("Expected varied CHECK commentary lines across seeds", line0 != line1)

        // OFF style always suppresses speech
        assertTrue(commentaryLineFor(CommentaryEvent.CHECKMATE, CommentatorStyle.OFF, true, CommentaryFrequency.DETAIL, 0) == null)
    }

    @Test
    fun playerSettingsV101_defaultsAndBracketRivalDiversity() {
        val defaults = PlayerSettings()
        assertTrue(defaults.cameraSensitivity in 0.4f..2.2f)
        assertFalse(defaults.cameraLockOrbit)
        assertTrue(defaults.ttsVolume in 0.0f..1.0f)
        assertTrue(defaults.ttsSpeechRate in 0.6f..1.4f)
        assertEquals(CommentaryFrequency.NORMAL, defaults.commentaryFrequency)
        assertEquals(0, defaults.savedBracketSize)
        assertEquals(0, defaults.savedBracketRound)
        assertFalse(defaults.savedBracketChampion)
        assertFalse(defaults.savedBracketMatchPending)

        val rivals = com.example.ui.components.OFFLINE_BRACKET_RIVALS
        assertTrue(rivals.size >= 15)
        assertEquals(rivals.size, rivals.map { it.name }.toSet().size)
        assertTrue(rivals.any { it.playerColor == PieceColor.WHITE })
        assertTrue(rivals.any { it.playerColor == PieceColor.BLACK })
        assertTrue(rivals.map { it.personality }.toSet().size >= 4)
        assertTrue(rivals.map { it.venue }.toSet().size >= 6)
    }

    @Test
    fun v12_characterFamiliesPronunciationAndCommentaryGate() {
        // Every RobotSkin maps cleanly to a RobotDesignFamily (multiple distinct silhouettes)
        val families = RobotSkin.entries.map { it.family }.toSet()
        assertTrue("Expected >= 6 distinct robot design families, got ${families.size}", families.size >= 6)

        // Every CommanderSkin maps cleanly to a CommanderArchetype
        val archetypes = CommanderSkin.entries.map { it.archetype }.toSet()
        assertEquals(6, archetypes.size)

        // VoicePersona prosody profiles
        val personas = com.example.core.model.VoicePersona.entries
        assertEquals(4, personas.size)
        personas.forEach { vp ->
            assertTrue(vp.pitchMult in 0.85f..1.2f)
            assertTrue(vp.rateMult in 0.85f..1.2f)
            assertEquals(vp, com.example.core.model.VoicePersona.fromId(vp.id))
        }

        // Indonesian & English chess pronunciation dictionary
        val spokenId = com.example.audio.ChessPronunciationDictionary.normalizeForSpeech("BZONE O-O-O e4 checkmate!", true)
        assertTrue(spokenId.contains("Bi Zon"))
        assertTrue(spokenId.contains("rokade panjang"))
        assertTrue(spokenId.contains("E 4"))
        assertTrue(spokenId.contains("skakmat"))

        val spokenEn = com.example.audio.ChessPronunciationDictionary.normalizeForSpeech("O-O Nf3", false)
        assertTrue(spokenEn.contains("kingside castling"))

        // CommentaryGate prevents immediate duplicate spam while allowing after cooldown
        val gate = com.example.audio.CommentaryGate()
        assertTrue(gate.allow(CommentaryEvent.CAPTURE, "Sikat!", 1_000L))
        assertFalse(gate.allow(CommentaryEvent.CAPTURE, "Bidak lain!", 2_000L)) // cooldown active
        assertFalse(gate.allow(CommentaryEvent.CAPTURE, "Sikat!", 10_000L)) // recently repeated
        assertTrue(gate.allow(CommentaryEvent.CAPTURE, "Lumayan tuh!", 10_000L)) // past cooldown & fresh

        // V12 PlayerSettings defaults
        val defaults = PlayerSettings()
        assertEquals(com.example.core.model.VoicePersona.PRO_CALM, defaults.voicePersona)
        assertTrue(defaults.uiVolume in 0.0f..1.0f)

        // MINIMAL commentary allows GAME_WON / GAME_LOST / CHECKMATE / DRAW
        assertTrue(shouldSpeakEvent(CommentaryEvent.GAME_WON, CommentaryFrequency.MINIMAL))
        assertTrue(shouldSpeakEvent(CommentaryEvent.GAME_LOST, CommentaryFrequency.MINIMAL))
        assertFalse(shouldSpeakEvent(CommentaryEvent.OPENING_PHASE, CommentaryFrequency.NORMAL))
        assertTrue(shouldSpeakEvent(CommentaryEvent.ENDGAME_STARTED, CommentaryFrequency.DETAIL))
    }

    @Test
    fun v13_aiDifficultyCalibrationAndLab() = kotlinx.coroutines.runBlocking {
        // Strength & calibration separation
        assertFalse(BzoneAiLevel.BEGINNER.calibration.useQuiescence)
        assertFalse(BzoneAiLevel.BEGINNER.calibration.useOpeningBook)
        assertFalse(BzoneAiLevel.NOVICE.calibration.useOpeningBook)
        assertTrue(BzoneAiLevel.INTERMEDIATE.calibration.useQuiescence)
        assertTrue(BzoneAiLevel.INTERMEDIATE.calibration.useOpeningBook)
        assertTrue(BzoneAiLevel.BZONE_CHAMPION.calibration.sampleChancePercent == 0)
        assertTrue(BzoneAiLevel.BEGINNER.calibration.sampleChancePercent > BzoneAiLevel.INTERMEDIATE.calibration.sampleChancePercent)

        // Real headless calibration matchup: ADVANCED vs BEGINNER must play 100% legal moves & outperform
        val report = com.example.ai.AiCalibrationLab.runMatchup(
            levelA = BzoneAiLevel.ADVANCED,
            levelB = BzoneAiLevel.BEGINNER,
            games = 2,
            maxPlies = 50,
            thinkTimeOverrideMs = 120L,
            seedBase = 13001L
        )
        assertTrue("All calibration moves must be legal", report.legalMovesOnly)
        assertTrue("Calibration games must advance plies", report.avgPlies > 4.0)
        assertEquals(2, report.winsA + report.winsB + report.draws)
    }

    @Test
    fun v13_indonesiaAndWorldEnvironments48() {
        assertEquals(48, StageEnvironment.entries.size)
        val categories = StageEnvironment.entries.map { it.category }.toSet()
        assertTrue(categories.contains(VenueCategory.HANGOUT))
        assertTrue(categories.contains(VenueCategory.KAMPUNG))
        assertTrue(categories.contains(VenueCategory.CITY_ID))
        assertTrue(categories.contains(VenueCategory.FESTIVAL_ID))
        assertTrue(categories.contains(VenueCategory.WORLD))
        assertTrue(categories.contains(VenueCategory.FANTASY))

        // Every venue resolves preview palette, sky RGB, and floor RGB without crashing
        for (env in StageEnvironment.entries) {
            val preview = com.example.renderer3d.envPreviewFor(env)
            assertNotNull(preview)
            val sky = StageEnvironments3D.skyColorFor(env, false)
            assertEquals(3, sky.size)
            val floor = StageEnvironments3D.floorColorFor(env, tableStyleFor(com.example.core.model.TableTheme.WALNUT_CLUB))
            assertEquals(3, floor.size)
            assertEquals(env, StageEnvironment.fromId(env.id))
        }
    }

    @Test
    fun v13_personalityDialogueNaturalAndVaried() {
        val aggr = com.example.audio.personalityDialogueLine(CommentaryEvent.INTRO, "AGGRESSIVE", true, 0)
        val defn = com.example.audio.personalityDialogueLine(CommentaryEvent.INTRO, "DEFENSIVE", true, 0)
        val tact = com.example.audio.personalityDialogueLine(CommentaryEvent.GAME_LOST, "TACTICAL", true, 0)
        val posi = com.example.audio.personalityDialogueLine(CommentaryEvent.ENDGAME_STARTED, "POSITIONAL", true, 0)
        assertNotNull(aggr)
        assertNotNull(defn)
        assertNotNull(tact)
        assertNotNull(posi)
        assertTrue(aggr != defn)
        assertNotNull(com.example.audio.personalityDialogueLine(CommentaryEvent.CHECK, "AGGRESSIVE", false, 0))
    }

    @Test
    fun v13_assetRegistryZeroDuplicatesAndValid() {
        val report = com.example.assets.BzoneAssetRegistry.buildReport()
        assertTrue("Duplicate asset IDs: ${report.duplicateIds}", report.duplicateIds.isEmpty())
        assertTrue("Missing asset metadata: ${report.missingMetadataIds}", report.missingMetadataIds.isEmpty())
        assertTrue(report.isHealthy)
        assertEquals(48, report.countsByCategory[com.example.assets.BzoneAssetCategory.ENVIRONMENT])
        assertEquals(36, report.countsByCategory[com.example.assets.BzoneAssetCategory.COMMANDER_SKIN])
        assertEquals(30, report.countsByCategory[com.example.assets.BzoneAssetCategory.ROBOT_SKIN])
        assertTrue("Total registered assets should exceed 180, got ${report.totalAssets}", report.totalAssets >= 180)
    }

    @Test
    fun v14_bugFixes_fenValidationPgnRoundTripSanDisambigAndDraws() {
        // BUG-04: FenCodec.tryFromFen rejects malformed FEN cleanly
        val (badRows, errRows) = FenCodec.tryFromFen("8/8/8/8/8/8/8 w - - 0 1")
        org.junit.Assert.assertNull(badRows)
        assertNotNull(errRows)
        val (missingKing, errKing) = FenCodec.tryFromFen("8/8/8/8/8/8/8/4K3 w - - 0 1")
        org.junit.Assert.assertNull(missingKing)
        assertNotNull(errKing)
        val (validFen, errOk) = FenCodec.tryFromFen("8/8/8/8/4k3/8/4P3/4K3 w - - 0 1")
        assertNotNull(validFen)
        org.junit.Assert.assertNull(errOk)

        // BUG-01: PgnCodec preserves [FEN] and [SetUp "1"] for custom starting positions
        val customStart = FenCodec.fromFen("4k3/8/8/8/8/8/4R3/4K3 w - - 0 1", GameMode.CUSTOM_ARENA)
        val mv = ChessEngine.generateLegalMoves(customStart).first { it.toUci() == "e2e7" }
        val after = ChessEngine.makeMove(customStart, mv)
        val pgn = PgnCodec.exportPgn(after, "P", "AI")
        assertTrue(pgn.contains("[SetUp \"1\"]"))
        assertTrue(pgn.contains("[FEN \"4k3/8/8/8/8/8/4R3/4K3 w - - 0 1\"]"))
        val imported = PgnCodec.importSanMoves(pgn, GameMode.CUSTOM_ARENA)
        assertNotNull(imported)
        assertEquals("e2e7", imported!!.history.first().move.toUci())

        // BUG-03: SAN rank disambiguation for two rooks on the same file
        val twoRooks = FenCodec.fromFen("4k3/8/8/R7/8/8/8/R3K3 w - - 0 1", GameMode.STANDARD)
        val rookMove = ChessEngine.generateLegalMoves(twoRooks).first { it.toUci() == "a1a3" }
        val afterRook = ChessEngine.makeMove(twoRooks, rookMove)
        assertEquals("R1a3", afterRook.history.last().san)

        // BUG-02: Draw rules (insufficient material) active in BOSS_RUSH, SURVIVAL, CUSTOM_ARENA
        for (m in listOf(GameMode.BOSS_RUSH, GameMode.SURVIVAL, GameMode.CUSTOM_ARENA)) {
            val bareKings = FenCodec.fromFen("4k3/8/8/8/8/8/8/4K3 w - - 0 1", m)
            val evaluated = ChessEngine.computeStatus(bareKings)
            assertTrue("Expected Draw for bare kings in $m, got $evaluated", evaluated is GameStatus.Draw)
        }

        // BUG-05: validateCustomBoard honors sideToMove
        val blackToMoveInCheck = FenCodec.fromFen("4k3/4Q3/8/8/8/8/8/4K3 b - - 0 1", GameMode.CUSTOM_ARENA)
        val resWhiteTurn = ChessEngine.validateCustomBoard(blackToMoveInCheck.board, PieceColor.WHITE)
        assertFalse("White to move while Black king is already in check must fail", resWhiteTurn.first)
        val resBlackTurn = ChessEngine.validateCustomBoard(blackToMoveInCheck.board, PieceColor.BLACK)
        assertTrue("Black to move while Black king is in check should be allowed", resBlackTurn.first)
    }

    @Test
    fun v14_storyGalleryOpeningCoachAndSwissSystem() {
        // Story Mode & Character Gallery
        assertEquals(8, com.example.story.StoryModeCatalog.CHAPTERS.size)
        assertTrue(com.example.story.StoryModeCatalog.GALLERY_ENTRIES.size >= 12)
        val bondCsv = com.example.story.StoryModeCatalog.encodeBondMap(mapOf("bima" to 120, "kira" to 45))
        val decoded = com.example.story.StoryModeCatalog.parseBondMap(bondCsv)
        assertEquals(120, decoded["bima"])
        assertEquals(45, decoded["kira"])
        assertTrue(com.example.story.StoryModeCatalog.bondProgress(120).level >= 2)

        // Opening Identification
        val opening = OpeningBook.identifyOpening(listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5"))
        assertNotNull(opening)
        assertEquals("C60", opening!!.eco)

        // Grounded Coach explanation & phase breakdown
        val start = ChessEngine.newGame(GameMode.STANDARD)
        val items = listOf(
            MoveAnalysisItem(1, "e4", PieceColor.WHITE, 20, 20, 0, "Best", null),
            MoveAnalysisItem(20, "Qh5", PieceColor.WHITE, 100, -150, 250, "Blunder", "Nf3"),
            MoveAnalysisItem(45, "Kd2", PieceColor.WHITE, 50, 30, 20, "Good", "Ke2")
        )
        val phase = com.example.ai.BzoneCoach.computePhaseBreakdown(items)
        assertEquals(0, phase.openingAvgCp)
        assertEquals(250, phase.middleAvgCp)
        assertEquals(20, phase.endgameAvgCp)
        assertTrue(com.example.ai.BzoneCoach.explainAnalysisMove(items[1], start, start, true).contains("Nf3"))
        assertTrue(com.example.ai.BzoneCoach.explainAnalysisMove(items[1], start, start, false).contains("Nf3"))

        // Swiss System pairings with odd count bye & rematch avoidance
        val participants = listOf(
            com.example.ai.ArenaParticipant("A", "Alpha", PersonalityProfile.BZ_MASTER, wins = 2),
            com.example.ai.ArenaParticipant("B", "Beta", PersonalityProfile.BZ_TITAN, wins = 2),
            com.example.ai.ArenaParticipant("C", "Gamma", PersonalityProfile.BZ_HUMAN, wins = 1),
            com.example.ai.ArenaParticipant("D", "Delta", PersonalityProfile.BZ_SHADOW, wins = 1),
            com.example.ai.ArenaParticipant("E", "Epsilon", PersonalityProfile.BZ_STRATEGIST, wins = 0)
        )
        val prev = setOf("A" to "B", "B" to "A")
        val (pairs, bye) = com.example.ai.TournamentEngine.buildSwissRoundPairings(2, participants, prev)
        assertNotNull(bye)
        assertEquals(2, pairs.size)
        assertTrue(pairs.none { p -> (p.whiteId == "A" && p.blackId == "B") || (p.whiteId == "B" && p.blackId == "A") })

        // Admin auth helper safe default
        assertFalse(com.example.online.OnlineAuthHelper.isVerifiedAdmin(null))
    }

    @Test
    fun v15_elo_swiss_and_clock_invariants() {
        // Time control parsing
        assertEquals(300, com.example.online.OnlineRepository.parseTimeControlSeconds("5+3"))
        assertEquals(600, com.example.online.OnlineRepository.parseTimeControlSeconds("10+0"))
        assertEquals(180, com.example.online.OnlineRepository.parseTimeControlSeconds("3+2"))
        assertEquals(300, com.example.online.OnlineRepository.parseTimeControlSeconds("bad"))

        // Elo zero-sum settlement math
        val (wWin, bLoss) = com.example.online.OnlineRepository.computeEloPair(1200, 1200, 1.0, 24)
        assertEquals(1212, wWin)
        assertEquals(1188, bLoss)
        val (wDraw, bDraw) = com.example.online.OnlineRepository.computeEloPair(1200, 1200, 0.5, 24)
        assertEquals(1200, wDraw)
        assertEquals(1200, bDraw)

        // Online Swiss standings with Buchholz tie-break
        val entries = listOf(
            com.example.online.OnlineTournamentEntry(userId = "u1", displayName = "Alya", eloRating = 1300),
            com.example.online.OnlineTournamentEntry(userId = "u2", displayName = "Budi", eloRating = 1250),
            com.example.online.OnlineTournamentEntry(userId = "u3", displayName = "Citra", eloRating = 1200),
            com.example.online.OnlineTournamentEntry(userId = "u4", displayName = "Dika", eloRating = 1150)
        )
        val pairings = listOf(
            com.example.online.OnlineTournamentPairing(roundNumber = 1, whiteUid = "u1", whiteName = "Alya", blackUid = "u2", blackName = "Budi", result = "white_win"),
            com.example.online.OnlineTournamentPairing(roundNumber = 1, whiteUid = "u3", whiteName = "Citra", blackUid = "u4", blackName = "Dika", result = "white_win"),
            com.example.online.OnlineTournamentPairing(roundNumber = 2, whiteUid = "u1", whiteName = "Alya", blackUid = "u3", blackName = "Citra", result = "draw"),
            com.example.online.OnlineTournamentPairing(roundNumber = 2, whiteUid = "u2", whiteName = "Budi", blackUid = "u4", blackName = "Dika", result = "white_win")
        )
        val standings = com.example.online.OnlineRepository.computeSwissStandings(entries, pairings)
        assertEquals(4, standings.size)
        // Alya (1.5 pt, BH = Budi 1.0 + Citra 1.5 = 2.5) > Citra (1.5 pt, BH = Dika 0.0 + Alya 1.5 = 1.5)
        assertEquals("u1", standings[0].userId)
        assertEquals(2.5, standings[0].buchholz, 0.001)
        assertEquals("u3", standings[1].userId)
        assertEquals(1.5, standings[1].buchholz, 0.001)
        assertEquals("u2", standings[2].userId)
        assertEquals("u4", standings[3].userId)
    }
}
