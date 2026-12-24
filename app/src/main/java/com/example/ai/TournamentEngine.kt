package com.example.ai

import com.example.core.model.GameMode
import com.example.core.model.GameState
import com.example.core.model.GameStatus
import com.example.core.model.PieceColor
import com.example.engine.ChessEngine
import com.example.storage.EloCalculator

enum class ArenaMode(val titleId: String, val descId: String) {
    EXHIBITION("Exhibition", "Duel tunggal dua karakter AI."),
    ROUND_ROBIN("Round Robin", "Semua peserta saling bertemu."),
    KNOCKOUT("Knockout", "Sistem gugur hingga juara."),
    SWISS_SYSTEM("Swiss System", "Pasangan berdasarkan poin tanpa ulang lawan."),
    CHAMPIONSHIP("Championship", "Turnamen resmi poin tertinggi."),
    STYLE_BATTLE("Style Battle", "Adu gaya agresif vs defensif vs posisional."),
    SELF_PLAY("Self-Play", "AI bertanding melawan dirinya sendiri."),
    EVOLUTION_LEAGUE("Evolution League", "Liga antar generasi BZ Evolution."),
    CHAMPION_CHALLENGE("Champion Challenge", "Tantang BZ MASTER untuk gelar arena.")
}

data class ArenaParticipant(
    val id: String,
    val name: String,
    val profile: PersonalityProfile,
    val weights: EvalWeights = EvalWeights.DEFAULT,
    val level: BzoneAiLevel = BzoneAiLevel.APPRENTICE,
    val elo: Int = 1200,
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0,
    val totalThinkMs: Long = 0L,
    val totalMoves: Int = 0
) {
    val games: Int get() = wins + draws + losses
    val scorePoints: Double get() = wins + draws * 0.5
    val winPct: Int get() = if (games > 0) ((scorePoints / games) * 100).toInt() else 0
    val avgThinkMs: Long get() = if (totalMoves > 0) totalThinkMs / totalMoves else 0L
}

data class ArenaPairing(
    val round: Int,
    val whiteId: String,
    val blackId: String
)

data class ArenaGameSummary(
    val round: Int,
    val whiteName: String,
    val blackName: String,
    val resultLabel: String, // "1-0", "0-1", "1/2-1/2"
    val movesCount: Int,
    val finalFen: String,
    val pgn: String = ""
)

/** Builds deterministic sequential pairings & calculates Elo updates for BZONE AI Arena. */
object TournamentEngine {

    fun buildSchedule(
        mode: ArenaMode,
        participants: List<ArenaParticipant>,
        swapColors: Boolean = true
    ): List<ArenaPairing> {
        if (participants.size < 2) return emptyList()
        val pairings = mutableListOf<ArenaPairing>()
        when (mode) {
            ArenaMode.EXHIBITION, ArenaMode.SELF_PLAY, ArenaMode.CHAMPION_CHALLENGE -> {
                val a = participants[0]
                val b = participants[1]
                pairings.add(ArenaPairing(1, a.id, b.id))
                if (swapColors) pairings.add(ArenaPairing(2, b.id, a.id))
            }
            ArenaMode.KNOCKOUT -> {
                pairings.addAll(buildKnockoutRoundPairings(1, participants))
            }
            ArenaMode.SWISS_SYSTEM -> {
                pairings.addAll(buildSwissRoundPairings(1, participants, emptySet()).first)
            }
            else -> {
                var round = 1
                for (i in participants.indices) {
                    for (j in i + 1 until participants.size) {
                        pairings.add(ArenaPairing(round, participants[i].id, participants[j].id))
                        if (swapColors && participants.size <= 8) {
                            pairings.add(ArenaPairing(round, participants[j].id, participants[i].id))
                        }
                        round++
                    }
                }
            }
        }
        return pairings
    }

    /** Generates a Swiss round pairing equal-score players and avoiding rematches; returns (pairings, byeParticipantId). */
    fun buildSwissRoundPairings(
        roundNumber: Int,
        participants: List<ArenaParticipant>,
        pastOpponents: Set<Pair<String, String>>
    ): Pair<List<ArenaPairing>, String?> {
        if (participants.size < 2) return emptyList<ArenaPairing>() to participants.firstOrNull()?.id
        val sorted = participants.sortedWith(
            compareByDescending<ArenaParticipant> { it.scorePoints }
                .thenByDescending { it.elo }
                .thenBy { it.id }
        ).toMutableList()
        val byeId = if (sorted.size % 2 == 1) sorted.removeAt(sorted.lastIndex).id else null
        val used = mutableSetOf<String>()
        val out = mutableListOf<ArenaPairing>()
        for (i in sorted.indices) {
            val a = sorted[i]
            if (a.id in used) continue
            val opponent = sorted.subList(i + 1, sorted.size).firstOrNull { b ->
                b.id !in used &&
                    (a.id to b.id) !in pastOpponents &&
                    (b.id to a.id) !in pastOpponents
            } ?: sorted.subList(i + 1, sorted.size).firstOrNull { b -> b.id !in used }
            if (opponent != null) {
                used.add(a.id)
                used.add(opponent.id)
                val swap = (roundNumber % 2 == 0)
                out.add(
                    if (swap) ArenaPairing(roundNumber, opponent.id, a.id)
                    else ArenaPairing(roundNumber, a.id, opponent.id)
                )
            }
        }
        return out to byeId
    }

    /** Generates bracket pairings for a single knockout round (odd entrant receives a bye). */
    fun buildKnockoutRoundPairings(
        roundNumber: Int,
        activeParticipants: List<ArenaParticipant>
    ): List<ArenaPairing> {
        val out = mutableListOf<ArenaPairing>()
        var i = 0
        while (i + 1 < activeParticipants.size) {
            out.add(ArenaPairing(roundNumber, activeParticipants[i].id, activeParticipants[i + 1].id))
            i += 2
        }
        return out
    }

    /** Advances knockout winners into the next round, preserving any odd-count bye entrant. */
    fun advanceKnockoutWinners(
        activeParticipants: List<ArenaParticipant>,
        roundWinnerIds: List<String>
    ): List<ArenaParticipant> {
        val next = mutableListOf<ArenaParticipant>()
        for (wid in roundWinnerIds) {
            activeParticipants.firstOrNull { it.id == wid }?.let(next::add)
        }
        if (activeParticipants.size % 2 == 1) {
            val byeEntrant = activeParticipants.last()
            if (next.none { it.id == byeEntrant.id }) next.add(byeEntrant)
        }
        return next
    }

    fun applyGameResult(
        table: List<ArenaParticipant>,
        whiteId: String,
        blackId: String,
        whiteScore: Double, // 1.0, 0.5, 0.0
        whiteThinkMs: Long,
        whiteMoves: Int,
        blackThinkMs: Long,
        blackMoves: Int
    ): List<ArenaParticipant> {
        val w = table.firstOrNull { it.id == whiteId } ?: return table
        val b = table.firstOrNull { it.id == blackId } ?: return table
        val newWElo = EloCalculator.computeNewElo(w.elo, b.elo, whiteScore, kFactor = 20)
        val newBElo = EloCalculator.computeNewElo(b.elo, w.elo, 1.0 - whiteScore, kFactor = 20)

        return table.map { p ->
            when (p.id) {
                whiteId -> p.copy(
                    elo = newWElo,
                    wins = p.wins + if (whiteScore >= 0.99) 1 else 0,
                    draws = p.draws + if (whiteScore in 0.49..0.51) 1 else 0,
                    losses = p.losses + if (whiteScore <= 0.01) 1 else 0,
                    totalThinkMs = p.totalThinkMs + whiteThinkMs,
                    totalMoves = p.totalMoves + whiteMoves
                )
                blackId -> p.copy(
                    elo = newBElo,
                    wins = p.wins + if (whiteScore <= 0.01) 1 else 0,
                    draws = p.draws + if (whiteScore in 0.49..0.51) 1 else 0,
                    losses = p.losses + if (whiteScore >= 0.99) 1 else 0,
                    totalThinkMs = p.totalThinkMs + blackThinkMs,
                    totalMoves = p.totalMoves + blackMoves
                )
                else -> p
            }
        }
    }

    fun resolveOutcomeScore(state: GameState): Pair<Double, String> = when (val st = state.status) {
        is GameStatus.Checkmate -> if (st.winner == PieceColor.WHITE) 1.0 to "1-0" else 0.0 to "0-1"
        is GameStatus.VariantWin -> if (st.winner == PieceColor.WHITE) 1.0 to "1-0" else 0.0 to "0-1"
        is GameStatus.Draw, is GameStatus.Stalemate -> 0.5 to "1/2-1/2"
        else -> {
            val evalW = PositionEvaluator.evaluateSideToMove(state, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT) *
                if (state.sideToMove == PieceColor.WHITE) 1 else -1
            when {
                evalW >= 220 -> 1.0 to "1-0 (Adj)"
                evalW <= -220 -> 0.0 to "0-1 (Adj)"
                else -> 0.5 to "1/2-1/2 (Adj)"
            }
        }
    }

    fun newArenaGame(): GameState = ChessEngine.newGame(GameMode.STANDARD)
}
