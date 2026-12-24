package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiProfileExportEntry
import com.example.ai.AiProfileJsonCodec
import com.example.ai.ArenaGameSummary
import com.example.ai.ArenaMode
import com.example.ai.ArenaParticipant
import com.example.ai.BenchmarkReport
import com.example.ai.BenchmarkRunner
import com.example.ai.BzoneAiEngine
import com.example.ai.BzoneAiLevel
import com.example.ai.EvalWeights
import com.example.ai.EvolutionEngine
import com.example.ai.EvolutionVerdict
import com.example.ai.PersonalityProfile
import com.example.ai.PositionEvaluator
import com.example.ai.TournamentEngine
import com.example.core.model.GameMode
import com.example.core.model.GameState
import com.example.core.model.PieceColor
import com.example.engine.ChessEngine
import com.example.engine.FenCodec
import com.example.engine.PgnCodec
import com.example.storage.AiCharacterEntity
import com.example.storage.BzoneDatabase
import com.example.storage.BzoneRepository
import com.example.storage.EvolutionGenerationEntity
import com.example.storage.PlayerLearningEntity
import com.example.storage.TournamentRecordEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ArenaUiState(
    val mode: ArenaMode = ArenaMode.ROUND_ROBIN,
    val participantCount: Int = 4,
    val speedMultiplier: Int = 2, // 1, 2, 5, 10, 0 = instant
    val swapColors: Boolean = true,
    val seed: Long = 2026L,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val currentBoard: GameState = ChessEngine.newGame(GameMode.STANDARD),
    val whiteName: String = "BZ TITAN",
    val blackName: String = "BZ SHADOW",
    val whiteThinkMs: Long = 0L,
    val blackThinkMs: Long = 0L,
    val evalWhiteCp: Int = 0,
    val roundLabel: String = "Siap dimulai",
    val progress: Float = 0f,
    val standings: List<ArenaParticipant> = emptyList(),
    val recentGames: List<ArenaGameSummary> = emptyList(),
    val statusText: String = "Pilih mode dan jumlah peserta lalu mulai turnamen."
)

data class TrainingUiState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val method: String = "EVOLUTION", // EVOLUTION, SELF_PLAY, PUZZLE, OPENING, ENDGAME
    val candidates: Int = 3,
    val gamesPerPair: Int = 2,
    val mutationRate: Float = 0.22f,
    val progress: Float = 0f,
    val statusText: String = "Siap menjalankan siklus pelatihan offline.",
    val lastVerdict: EvolutionVerdict? = null,
    val lastTrainPct: Int? = null,
    val lastValPct: Int? = null,
    val activeEvolutionWeights: EvalWeights = EvalWeights.DEFAULT,
    val activeGeneration: Int = 0
)

data class BenchmarkUiState(
    val isRunning: Boolean = false,
    val report: BenchmarkReport? = null,
    val error: String? = null
)

/** Dedicated V5 ViewModel keeping Arena, Training, Evolution, Characters & Benchmarks cleanly modular. */
class V5LabViewModel(application: Application) : AndroidViewModel(application) {
    private val db = BzoneDatabase.getInstance(application)
    private val repository = BzoneRepository(db.bzoneDao())
    private val aiEngine = BzoneAiEngine()

    private var arenaJob: Job? = null
    private var trainingJob: Job? = null

    val aiCharacters: StateFlow<List<AiCharacterEntity>> = repository.aiCharacters
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val evolutionGenerations: StateFlow<List<EvolutionGenerationEntity>> = repository.evolutionGenerations
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val tournamentRecords: StateFlow<List<TournamentRecordEntity>> = repository.tournamentRecords
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val playerLearning: StateFlow<PlayerLearningEntity?> = repository.playerLearning
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _arena = MutableStateFlow(ArenaUiState())
    val arena: StateFlow<ArenaUiState> = _arena.asStateFlow()

    private val _training = MutableStateFlow(TrainingUiState())
    val training: StateFlow<TrainingUiState> = _training.asStateFlow()

    private val _benchmark = MutableStateFlow(BenchmarkUiState())
    val benchmark: StateFlow<BenchmarkUiState> = _benchmark.asStateFlow()

    init {
        viewModelScope.launch {
            seedBuiltInCharacters()
        }
    }

    private suspend fun seedBuiltInCharacters() {
        for (p in PersonalityProfile.BUILT_IN) {
            if (repository.getAiCharacterOnce(p.id) == null) {
                repository.upsertAiCharacter(
                    AiCharacterEntity(
                        id = p.id,
                        name = p.name,
                        taglineId = p.taglineId,
                        isBuiltIn = 1,
                        generation = p.generation,
                        versionLabel = p.versionLabel,
                        eloRating = when (p.id) {
                            "bz_master" -> 1420
                            "bz_strategist" -> 1320
                            "bz_evolution" -> 1260
                            "bz_titan" -> 1240
                            "bz_shadow" -> 1230
                            "bz_gambit" -> 1190
                            else -> 1120
                        },
                        personalityCsv = p.toCompactString(),
                        weightsCsv = EvalWeights.DEFAULT.toCompactString()
                    )
                )
            }
        }
        val evo = repository.getAiCharacterOnce("bz_evolution")
        if (evo != null) {
            _training.update {
                it.copy(
                    activeEvolutionWeights = EvalWeights.fromCompactString(evo.weightsCsv),
                    activeGeneration = evo.generation
                )
            }
        }
    }

    // ---- AI Characters ----
    fun saveCustomCharacter(profile: PersonalityProfile, weights: EvalWeights = EvalWeights.DEFAULT) {
        val clean = profile.clamped()
        viewModelScope.launch {
            repository.upsertAiCharacter(
                AiCharacterEntity(
                    id = clean.id.ifBlank { "custom_${System.currentTimeMillis()}" },
                    name = clean.name.ifBlank { "Custom AI" }.take(24),
                    taglineId = clean.taglineId.ifBlank { "Karakter kustom lokal" }.take(90),
                    isBuiltIn = if (clean.isBuiltIn) 1 else 0,
                    generation = clean.generation,
                    versionLabel = clean.versionLabel,
                    personalityCsv = clean.toCompactString(),
                    weightsCsv = weights.clamped().toCompactString()
                )
            )
        }
    }

    fun deleteCustomCharacter(id: String) {
        viewModelScope.launch { repository.deleteCustomAiCharacter(id) }
    }

    fun resolvePersonality(id: String): PersonalityProfile {
        val ent = aiCharacters.value.firstOrNull { it.id == id }
        return if (ent != null) {
            PersonalityProfile.fromCompactString(ent.id, ent.name, ent.personalityCsv, ent.taglineId)
                .copy(isBuiltIn = ent.isBuiltIn == 1, versionLabel = ent.versionLabel, generation = ent.generation)
        } else {
            PersonalityProfile.BUILT_IN.firstOrNull { it.id == id } ?: PersonalityProfile.BZ_STRATEGIST
        }
    }

    fun resolveWeights(id: String): EvalWeights {
        val ent = aiCharacters.value.firstOrNull { it.id == id }
        return if (ent != null) EvalWeights.fromCompactString(ent.weightsCsv) else EvalWeights.DEFAULT
    }

    // ---- AI Arena ----
    fun setArenaMode(mode: ArenaMode) = _arena.update { it.copy(mode = mode) }
    fun setArenaCount(count: Int) = _arena.update { it.copy(participantCount = count) }
    fun setArenaSpeed(speed: Int) = _arena.update { it.copy(speedMultiplier = speed) }
    fun setArenaSwapColors(swap: Boolean) = _arena.update { it.copy(swapColors = swap) }
    fun toggleArenaPause() = _arena.update { it.copy(isPaused = !it.isPaused) }

    fun stopArena() {
        arenaJob?.cancel()
        aiEngine.cancelSearch()
        _arena.update { it.copy(isRunning = false, isPaused = false, statusText = "Turnamen dihentikan.") }
    }

    fun startArenaTournament() {
        stopArena()
        val cfg = _arena.value
        val sourceList = aiCharacters.value.ifEmpty {
            PersonalityProfile.BUILT_IN.map { p ->
                AiCharacterEntity(
                    id = p.id, name = p.name, taglineId = p.taglineId, isBuiltIn = 1,
                    personalityCsv = p.toCompactString(), weightsCsv = EvalWeights.DEFAULT.toCompactString()
                )
            }
        }

        val participants = mutableListOf<ArenaParticipant>()
        val targetCount = cfg.participantCount.coerceIn(2, 32)
        for (i in 0 until targetCount) {
            val ent = sourceList[i % sourceList.size]
            val suffix = if (i >= sourceList.size) " #${(i / sourceList.size) + 1}" else ""
            participants.add(
                ArenaParticipant(
                    id = "${ent.id}_$i",
                    name = "${ent.name}$suffix",
                    profile = PersonalityProfile.fromCompactString(ent.id, ent.name, ent.personalityCsv, ent.taglineId),
                    weights = EvalWeights.fromCompactString(ent.weightsCsv),
                    level = BzoneAiLevel.APPRENTICE,
                    elo = ent.eloRating
                )
            )
        }

        val pairings = TournamentEngine.buildSchedule(cfg.mode, participants, cfg.swapColors)
        if (pairings.isEmpty()) return

        _arena.update {
            it.copy(
                isRunning = true,
                isPaused = false,
                standings = participants,
                recentGames = emptyList(),
                progress = 0f,
                statusText = "Menjalankan ${pairings.size} pertandingan..."
            )
        }

        arenaJob = viewModelScope.launch {
            try {
                var table: List<ArenaParticipant> = participants
                val history = mutableListOf<ArenaGameSummary>()
                var totalGamesPlayed = 0
                val winnerName: String

                if (cfg.mode == ArenaMode.KNOCKOUT) {
                    var activeBracket: List<ArenaParticipant> = participants
                    var koRound = 1
                    val estTotalGames = (participants.size - 1).coerceAtLeast(1)
                    while (isActive && activeBracket.size > 1) {
                        val roundPairs = TournamentEngine.buildKnockoutRoundPairings(koRound, activeBracket)
                        val roundWinnerIds = mutableListOf<String>()
                        val stageLabel = when (activeBracket.size) {
                            2 -> "Final"
                            3, 4 -> "Semifinal"
                            else -> "Ronde $koRound"
                        }
                        for ((idx, pair) in roundPairs.withIndex()) {
                            val white = table.first { it.id == pair.whiteId }
                            val black = table.first { it.id == pair.blackId }
                            var state = TournamentEngine.newArenaGame()
                            var wThink = 0L; var bThink = 0L
                            var wMoves = 0; var bMoves = 0
                            val maxPlies = 72
                            _arena.update {
                                it.copy(
                                    whiteName = white.name,
                                    blackName = black.name,
                                    roundLabel = "$stageLabel • Match ${idx + 1}/${roundPairs.size}",
                                    currentBoard = state
                                )
                            }
                            while (isActive && !state.status.isTerminal && state.history.size < maxPlies) {
                                while (_arena.value.isPaused && isActive) delay(150L)
                                val activeP = if (state.sideToMove == PieceColor.WHITE) white else black
                                val speed = _arena.value.speedMultiplier
                                val searchRes = aiEngine.searchWithStats(
                                    state = state,
                                    profile = activeP.profile,
                                    weights = activeP.weights,
                                    level = activeP.level,
                                    maxTimeMs = if (speed == 0) 60L else 140L,
                                    maxDepthOverride = if (speed == 0) 1 else 2,
                                    rngSeed = cfg.seed + totalGamesPlayed * 101L + state.history.size
                                )
                                val mv = searchRes.bestMove ?: break
                                if (state.sideToMove == PieceColor.WHITE) {
                                    wThink += searchRes.elapsedMs; wMoves++
                                } else {
                                    bThink += searchRes.elapsedMs; bMoves++
                                }
                                state = ChessEngine.makeMove(state, mv)
                                val evalW = PositionEvaluator.evaluateSideToMove(state, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT) *
                                    if (state.sideToMove == PieceColor.WHITE) 1 else -1
                                _arena.update {
                                    it.copy(
                                        currentBoard = state,
                                        whiteThinkMs = wThink / wMoves.coerceAtLeast(1),
                                        blackThinkMs = bThink / bMoves.coerceAtLeast(1),
                                        evalWhiteCp = evalW.coerceIn(-1500, 1500)
                                    )
                                }
                                val delayMs = when (_arena.value.speedMultiplier) {
                                    1 -> 550L; 2 -> 280L; 5 -> 110L; 10 -> 45L; else -> 0L
                                }
                                if (delayMs > 0L) delay(delayMs)
                            }
                            totalGamesPlayed++
                            val (whiteScore, resultLabel) = TournamentEngine.resolveOutcomeScore(state)
                            table = TournamentEngine.applyGameResult(
                                table, white.id, black.id, whiteScore, wThink, wMoves, bThink, bMoves
                            ).sortedByDescending { it.elo }
                            persistArenaElo(white, black, whiteScore, wThink / wMoves.coerceAtLeast(1), bThink / bMoves.coerceAtLeast(1))
                            val advId = when {
                                whiteScore > 0.5 -> white.id
                                whiteScore < 0.5 -> black.id
                                white.elo >= black.elo -> white.id
                                else -> black.id
                            }
                            roundWinnerIds.add(advId)
                            val pgn = PgnCodec.exportPgn(state, white.name, black.name)
                            history.add(0, ArenaGameSummary(koRound, white.name, black.name, resultLabel, state.history.size, FenCodec.toFen(state), pgn))
                            _arena.update {
                                it.copy(
                                    standings = table,
                                    recentGames = history.take(20),
                                    progress = (totalGamesPlayed.toFloat() / estTotalGames.toFloat()).coerceIn(0f, 1f)
                                )
                            }
                        }
                        activeBracket = TournamentEngine.advanceKnockoutWinners(activeBracket, roundWinnerIds)
                        koRound++
                    }
                    winnerName = activeBracket.firstOrNull()?.name ?: table.firstOrNull()?.name ?: "-"
                } else if (cfg.mode == ArenaMode.SWISS_SYSTEM) {
                    val swissRounds = when {
                        participants.size <= 4 -> 2
                        participants.size <= 8 -> 3
                        else -> 4
                    }
                    val estTotalGames = swissRounds * (participants.size / 2).coerceAtLeast(1)
                    val pastOpponents = mutableSetOf<Pair<String, String>>()
                    for (round in 1..swissRounds) {
                        if (!isActive) break
                        val (roundPairs, byeId) = TournamentEngine.buildSwissRoundPairings(round, table, pastOpponents)
                        if (byeId != null) {
                            table = table.map { p -> if (p.id == byeId) p.copy(wins = p.wins + 1) else p }
                        }
                        for ((idx, pair) in roundPairs.withIndex()) {
                            pastOpponents.add(pair.whiteId to pair.blackId)
                            val white = table.first { it.id == pair.whiteId }
                            val black = table.first { it.id == pair.blackId }
                            var state = TournamentEngine.newArenaGame()
                            var wThink = 0L; var bThink = 0L
                            var wMoves = 0; var bMoves = 0
                            val maxPlies = 72
                            _arena.update {
                                it.copy(
                                    whiteName = white.name,
                                    blackName = black.name,
                                    roundLabel = "Swiss R$round/$swissRounds • Match ${idx + 1}/${roundPairs.size}",
                                    currentBoard = state
                                )
                            }
                            while (isActive && !state.status.isTerminal && state.history.size < maxPlies) {
                                while (_arena.value.isPaused && isActive) delay(150L)
                                val activeP = if (state.sideToMove == PieceColor.WHITE) white else black
                                val speed = _arena.value.speedMultiplier
                                val searchRes = aiEngine.searchWithStats(
                                    state = state,
                                    profile = activeP.profile,
                                    weights = activeP.weights,
                                    level = activeP.level,
                                    maxTimeMs = if (speed == 0) 60L else 140L,
                                    maxDepthOverride = if (speed == 0) 1 else 2,
                                    rngSeed = cfg.seed + totalGamesPlayed * 131L + state.history.size
                                )
                                val mv = searchRes.bestMove ?: break
                                if (state.sideToMove == PieceColor.WHITE) {
                                    wThink += searchRes.elapsedMs; wMoves++
                                } else {
                                    bThink += searchRes.elapsedMs; bMoves++
                                }
                                state = ChessEngine.makeMove(state, mv)
                                val evalW = PositionEvaluator.evaluateSideToMove(state, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT) *
                                    if (state.sideToMove == PieceColor.WHITE) 1 else -1
                                _arena.update {
                                    it.copy(
                                        currentBoard = state,
                                        whiteThinkMs = wThink / wMoves.coerceAtLeast(1),
                                        blackThinkMs = bThink / bMoves.coerceAtLeast(1),
                                        evalWhiteCp = evalW.coerceIn(-1500, 1500)
                                    )
                                }
                                val delayMs = when (_arena.value.speedMultiplier) {
                                    1 -> 550L; 2 -> 280L; 5 -> 110L; 10 -> 45L; else -> 0L
                                }
                                if (delayMs > 0L) delay(delayMs)
                            }
                            totalGamesPlayed++
                            val (whiteScore, resultLabel) = TournamentEngine.resolveOutcomeScore(state)
                            table = TournamentEngine.applyGameResult(
                                table, white.id, black.id, whiteScore, wThink, wMoves, bThink, bMoves
                            ).sortedWith(compareByDescending<ArenaParticipant> { it.scorePoints }.thenByDescending { it.elo })
                            persistArenaElo(white, black, whiteScore, wThink / wMoves.coerceAtLeast(1), bThink / bMoves.coerceAtLeast(1))
                            val pgn = PgnCodec.exportPgn(state, white.name, black.name)
                            history.add(0, ArenaGameSummary(round, white.name, black.name, resultLabel, state.history.size, FenCodec.toFen(state), pgn))
                            _arena.update {
                                it.copy(
                                    standings = table,
                                    recentGames = history.take(20),
                                    progress = (totalGamesPlayed.toFloat() / estTotalGames.toFloat()).coerceIn(0f, 1f)
                                )
                            }
                        }
                    }
                    winnerName = table.firstOrNull()?.name ?: "-"
                } else {
                    for ((idx, pair) in pairings.withIndex()) {
                        val white = table.first { it.id == pair.whiteId }
                        val black = table.first { it.id == pair.blackId }
                        var state = TournamentEngine.newArenaGame()
                        var wThink = 0L; var bThink = 0L
                        var wMoves = 0; var bMoves = 0
                        val maxPlies = 72

                        _arena.update {
                            it.copy(
                                whiteName = white.name,
                                blackName = black.name,
                                roundLabel = "Ronde ${pair.round} • Game ${idx + 1}/${pairings.size}",
                                currentBoard = state
                            )
                        }

                        while (isActive && !state.status.isTerminal && state.history.size < maxPlies) {
                            while (_arena.value.isPaused && isActive) {
                                delay(150L)
                            }
                            val activeP = if (state.sideToMove == PieceColor.WHITE) white else black
                            val speed = _arena.value.speedMultiplier
                            val searchRes = aiEngine.searchWithStats(
                                state = state,
                                profile = activeP.profile,
                                weights = activeP.weights,
                                level = activeP.level,
                                maxTimeMs = if (speed == 0) 60L else 140L,
                                maxDepthOverride = if (speed == 0) 1 else 2,
                                rngSeed = cfg.seed + idx * 101L + state.history.size
                            )
                            val mv = searchRes.bestMove ?: break
                            if (state.sideToMove == PieceColor.WHITE) {
                                wThink += searchRes.elapsedMs; wMoves++
                            } else {
                                bThink += searchRes.elapsedMs; bMoves++
                            }
                            state = ChessEngine.makeMove(state, mv)
                            val evalW = PositionEvaluator.evaluateSideToMove(state, PersonalityProfile.BZ_MASTER, EvalWeights.DEFAULT) *
                                if (state.sideToMove == PieceColor.WHITE) 1 else -1

                            _arena.update {
                                it.copy(
                                    currentBoard = state,
                                    whiteThinkMs = wThink / wMoves.coerceAtLeast(1),
                                    blackThinkMs = bThink / bMoves.coerceAtLeast(1),
                                    evalWhiteCp = evalW.coerceIn(-1500, 1500)
                                )
                            }
                            val delayMs = when (_arena.value.speedMultiplier) {
                                1 -> 550L
                                2 -> 280L
                                5 -> 110L
                                10 -> 45L
                                else -> 0L
                            }
                            if (delayMs > 0L) delay(delayMs)
                        }

                        totalGamesPlayed++
                        val (whiteScore, resultLabel) = TournamentEngine.resolveOutcomeScore(state)
                        table = TournamentEngine.applyGameResult(
                            table, white.id, black.id, whiteScore, wThink, wMoves, bThink, bMoves
                        ).sortedByDescending { it.elo }

                        persistArenaElo(white, black, whiteScore, wThink / wMoves.coerceAtLeast(1), bThink / bMoves.coerceAtLeast(1))
                        val pgn = PgnCodec.exportPgn(state, white.name, black.name)
                        history.add(0, ArenaGameSummary(pair.round, white.name, black.name, resultLabel, state.history.size, FenCodec.toFen(state), pgn))
                        _arena.update {
                            it.copy(
                                standings = table,
                                recentGames = history.take(20),
                                progress = (idx + 1).toFloat() / pairings.size.toFloat()
                            )
                        }
                    }
                    winnerName = table.firstOrNull()?.name ?: "-"
                }

                repository.recordTournament(
                    TournamentRecordEntity(
                        modeName = cfg.mode.titleId,
                        participantCount = participants.size,
                        winnerName = winnerName,
                        gamesPlayed = totalGamesPlayed,
                        standingsSummary = table.take(4).joinToString(" • ") { "${it.name} (${it.elo})" },
                        seed = cfg.seed
                    )
                )
                _arena.update {
                    it.copy(
                        isRunning = false,
                        isPaused = false,
                        progress = 1f,
                        statusText = "Turnamen selesai! Juara: $winnerName"
                    )
                }
            } catch (_: CancellationException) {
                _arena.update { it.copy(isRunning = false, isPaused = false, statusText = "Turnamen dibatalkan.") }
            }
        }
    }

    private suspend fun persistArenaElo(
        white: ArenaParticipant,
        black: ArenaParticipant,
        whiteScore: Double,
        whiteAvgMs: Long,
        blackAvgMs: Long
    ) {
        val baseW = white.id.substringBeforeLast('_')
        val baseB = black.id.substringBeforeLast('_')
        if (baseW == baseB) return
        val ew = repository.getAiCharacterOnce(baseW) ?: return
        val eb = repository.getAiCharacterOnce(baseB) ?: return
        val nextWElo = com.example.storage.EloCalculator.computeNewElo(ew.eloRating, eb.eloRating, whiteScore, 16)
        val nextBElo = com.example.storage.EloCalculator.computeNewElo(eb.eloRating, ew.eloRating, 1.0 - whiteScore, 16)
        repository.upsertAiCharacter(
            ew.copy(
                eloRating = nextWElo,
                wins = ew.wins + if (whiteScore >= 0.99) 1 else 0,
                draws = ew.draws + if (whiteScore in 0.49..0.51) 1 else 0,
                losses = ew.losses + if (whiteScore <= 0.01) 1 else 0,
                avgThinkMs = if (ew.avgThinkMs == 0L) whiteAvgMs else (ew.avgThinkMs + whiteAvgMs) / 2,
                updatedAtMs = System.currentTimeMillis()
            )
        )
        repository.upsertAiCharacter(
            eb.copy(
                eloRating = nextBElo,
                wins = eb.wins + if (whiteScore <= 0.01) 1 else 0,
                draws = eb.draws + if (whiteScore in 0.49..0.51) 1 else 0,
                losses = eb.losses + if (whiteScore >= 0.99) 1 else 0,
                avgThinkMs = if (eb.avgThinkMs == 0L) blackAvgMs else (eb.avgThinkMs + blackAvgMs) / 2,
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    // ---- Training Lab & Evolution ----
    fun updateTrainingConfig(transform: (TrainingUiState) -> TrainingUiState) = _training.update(transform)

    fun stopTraining() {
        trainingJob?.cancel()
        aiEngine.cancelSearch()
        _training.update { it.copy(isRunning = false, isPaused = false, statusText = "Pelatihan dihentikan.") }
    }

    fun startEvolutionCycle() {
        stopTraining()
        val cfg = _training.value
        _training.update {
            it.copy(
                isRunning = true,
                isPaused = false,
                progress = 0f,
                statusText = "Menyiapkan mutasi kandidat dari Gen ${cfg.activeGeneration}..."
            )
        }
        trainingJob = viewModelScope.launch {
            try {
                val res = EvolutionEngine.runEvolutionCycle(
                    parentWeights = cfg.activeEvolutionWeights,
                    candidateCount = cfg.candidates,
                    gamesPerPair = cfg.gamesPerPair,
                    mutationRate = cfg.mutationRate,
                    onProgress = { pct, msg ->
                        _training.update { it.copy(progress = pct, statusText = msg) }
                    }
                )
                val nextGen = cfg.activeGeneration + 1
                repository.recordEvolutionGeneration(
                    EvolutionGenerationEntity(
                        generationNumber = nextGen,
                        parentId = "bz_evolution_gen_${cfg.activeGeneration}",
                        candidateId = res.candidateId,
                        weightsCsv = res.bestCandidateWeights.toCompactString(),
                        trainScorePct = res.trainScorePercent,
                        validationScorePct = res.validationScorePercent,
                        validationGames = res.validationGames,
                        verdict = res.verdict.name,
                        summaryId = res.summaryId
                    )
                )
                val promoted = res.verdict == EvolutionVerdict.VERIFIED_PROMOTED
                if (promoted) {
                    val evo = repository.getAiCharacterOnce("bz_evolution")
                    if (evo != null) {
                        repository.upsertAiCharacter(
                            evo.copy(
                                generation = nextGen,
                                versionLabel = "Gen $nextGen",
                                weightsCsv = res.bestCandidateWeights.toCompactString(),
                                updatedAtMs = System.currentTimeMillis()
                            )
                        )
                    }
                }
                _training.update {
                    it.copy(
                        isRunning = false,
                        progress = 1f,
                        lastVerdict = res.verdict,
                        lastTrainPct = res.trainScorePercent,
                        lastValPct = res.validationScorePercent,
                        activeEvolutionWeights = if (promoted) res.bestCandidateWeights else it.activeEvolutionWeights,
                        activeGeneration = if (promoted) nextGen else it.activeGeneration,
                        statusText = res.summaryId
                    )
                }
            } catch (_: CancellationException) {
                _training.update { it.copy(isRunning = false, statusText = "Pelatihan dibatalkan.") }
            }
        }
    }

    fun rollbackEvolutionTo(entity: EvolutionGenerationEntity) {
        viewModelScope.launch {
            val weights = EvalWeights.fromCompactString(entity.weightsCsv)
            val evo = repository.getAiCharacterOnce("bz_evolution")
            if (evo != null) {
                repository.upsertAiCharacter(
                    evo.copy(
                        generation = entity.generationNumber,
                        versionLabel = "Gen ${entity.generationNumber}",
                        weightsCsv = weights.toCompactString(),
                        updatedAtMs = System.currentTimeMillis()
                    )
                )
            }
            _training.update {
                it.copy(
                    activeEvolutionWeights = weights,
                    activeGeneration = entity.generationNumber,
                    statusText = "Rollback ke Gen ${entity.generationNumber} (${entity.candidateId}) selesai."
                )
            }
        }
    }

    // ---- Benchmark ----
    fun runBenchmark() {
        if (_benchmark.value.isRunning) return
        _benchmark.update { it.copy(isRunning = true, error = null) }
        viewModelScope.launch {
            try {
                val report = BenchmarkRunner.runFullBenchmark()
                _benchmark.update { it.copy(isRunning = false, report = report) }
            } catch (e: Exception) {
                _benchmark.update { it.copy(isRunning = false, error = e.message ?: "Benchmark gagal") }
            }
        }
    }

    fun exportAiProfilesJson(): String {
        val entries = aiCharacters.value.map { ent ->
            AiProfileExportEntry(
                id = ent.id,
                name = ent.name,
                taglineId = ent.taglineId,
                generation = ent.generation,
                versionLabel = ent.versionLabel,
                eloRating = ent.eloRating,
                profile = PersonalityProfile.fromCompactString(ent.id, ent.name, ent.personalityCsv, ent.taglineId)
                    .copy(isBuiltIn = ent.isBuiltIn == 1, generation = ent.generation, versionLabel = ent.versionLabel),
                weights = EvalWeights.fromCompactString(ent.weightsCsv)
            )
        }
        return AiProfileJsonCodec.exportToJson(entries)
    }

    fun importAiProfilesJson(rawJson: String, onDone: (String) -> Unit) {
        val parsed = AiProfileJsonCodec.importFromJson(rawJson)
        parsed.onFailure { err ->
            onDone(err.message ?: "JSON tidak valid.")
        }.onSuccess { bundle ->
            viewModelScope.launch {
                bundle.entries.forEach { e ->
                    repository.upsertAiCharacter(
                        AiCharacterEntity(
                            id = e.id,
                            name = e.name,
                            taglineId = e.taglineId,
                            isBuiltIn = 0,
                            generation = e.generation,
                            versionLabel = e.versionLabel,
                            eloRating = e.eloRating,
                            personalityCsv = e.profile.clamped().toCompactString(),
                            weightsCsv = e.weights.clamped().toCompactString()
                        )
                    )
                }
                onDone("Berhasil mengimpor ${bundle.entries.size} profil AI.")
            }
        }
    }

    fun resetPlayerLearning() {
        viewModelScope.launch { repository.resetPlayerLearning() }
    }

    override fun onCleared() {
        super.onCleared()
        arenaJob?.cancel()
        trainingJob?.cancel()
        aiEngine.cancelSearch()
    }
}
