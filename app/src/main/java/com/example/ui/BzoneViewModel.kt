package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.BzoneAiEngine
import com.example.ai.BzoneAiLevel
import com.example.ai.BzoneCoach
import com.example.ai.CoachHint
import com.example.ai.EvalWeights
import com.example.ai.GeminiChessCoach
import com.example.ai.OnlineCoachUiState
import com.example.ai.OpeningBook
import com.example.ai.OpeningLine
import com.example.ai.PerformanceProfile
import com.example.ai.PersonalityProfile
import com.example.ai.PvLine
import com.example.audio.BzoneAudio
import com.example.ui.screens.OpeningTrainerUiState
import com.example.core.model.AiDifficulty
import com.example.core.model.AiPersonality
import com.example.core.model.BOSS_ROSTER
import com.example.core.model.ChessMove
import com.example.core.model.ChessPiece
import com.example.core.model.GameMode
import com.example.core.model.GameState
import com.example.core.model.GameStatus
import com.example.core.model.MoveAnalysisItem
import com.example.core.model.PieceColor
import com.example.core.model.PieceType
import com.example.core.model.PlayerSettings
import com.example.core.model.PuzzleItem
import com.example.core.model.RenderMode
import com.example.core.model.Square
import com.example.core.ui.AppLanguage
import com.example.engine.ChessEngine
import com.example.engine.FenCodec
import com.example.engine.PgnCodec
import com.example.puzzle.AcademyCatalog
import com.example.puzzle.PuzzleCatalog
import com.example.storage.BzoneDatabase
import com.example.storage.BzoneRepository
import com.example.storage.EloCalculator
import com.example.storage.MatchRecordEntity
import com.example.storage.PlayerProfileEntity
import com.example.storage.SaveSlotEntity
import com.example.storage.SavedGameEntity
import com.example.storage.SettingsStore
import com.example.ai.MatchSummary
import com.example.core.model.AcademyLesson
import com.example.story.CharacterGalleryEntry
import com.example.story.GalleryRole
import com.example.story.StoryChapter
import com.example.story.StoryModeCatalog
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

enum class AppRoute {
    HOME, PLAY, PUZZLE, STATS, SETTINGS, MATCH, CUSTOM_ARENA, ANALYSIS, OPENING_TRAINER,
    AI_ARENA, TRAINING_LAB, AI_CHARACTERS, COORD_TRAINER, STORY_MODE, CHARACTER_GALLERY,
    ONLINE_HUB, ONLINE_MATCH, ADMIN_DASHBOARD
}

data class MatchUiState(
    val gameState: GameState = ChessEngine.newGame(GameMode.STANDARD),
    val playerSide: PieceColor = PieceColor.WHITE,
    val aiDifficulty: AiDifficulty = AiDifficulty.MEDIUM,
    val aiPersonality: AiPersonality = AiPersonality.BALANCED,
    val renderMode: RenderMode = RenderMode.MODE_3D,
    val isLocalPvp: Boolean = false,
    val selectedSquare: Square? = null,
    val legalMovesForSelected: List<ChessMove> = emptyList(),
    val pendingPromotion: List<ChessMove>? = null,
    val pendingDropPiece: PieceType? = null,
    val swapModeActive: Boolean = false,
    val swapFirstSquare: Square? = null,
    val isAiThinking: Boolean = false,
    val hint: CoachHint? = null,
    val whiteTimeSec: Int = 0,
    val blackTimeSec: Int = 0,
    val timeIncrementSec: Int = 0,
    val hasClock: Boolean = false,
    val isPaused: Boolean = false,
    val showSummary: Boolean = false,
    val showRulesSheet: Boolean = false,
    val aiVsAiPaused: Boolean = false,
    val aiVsAiDelayMs: Long = 800L,
    val topDown3D: Boolean = false,
    val redoStack: List<ChessMove> = emptyList(),
    val lastXpEarned: Int = 0,
    val lastEloDelta: Int? = null,
    val matchRecorded: Boolean = false,
    val evalCentipawns: Int = 0,
    val premoveFrom: Square? = null,
    val premoveTo: Square? = null,
    val drawOfferMessage: String? = null,
    val activeStoryChapter: StoryChapter? = null,
    val activeGalleryId: String? = null,
    val lastStoryReaction: String? = null
)

data class PuzzleUiState(
    val selectedCategory: String = "All",
    val activePuzzle: PuzzleItem = PuzzleCatalog.getDailyPuzzle(),
    val stepIndex: Int = 0,
    val gameState: GameState = FenCodec.fromFen(PuzzleCatalog.getDailyPuzzle().fen),
    val selectedSquare: Square? = null,
    val legalMoves: List<ChessMove> = emptyList(),
    val showHint: Boolean = false,
    val showSolution: Boolean = false,
    val feedback: String? = null, // "correct", "wrong", "continue", null
    val solvedNow: Boolean = false
)

data class AcademyUiState(
    val activeLesson: AcademyLesson = AcademyCatalog.LESSONS.first(),
    val gameState: GameState = FenCodec.fromFen(AcademyCatalog.LESSONS.first().fen, GameMode.STANDARD),
    val selectedSquare: Square? = null,
    val legalMoves: List<ChessMove> = emptyList(),
    val showHint: Boolean = false,
    val feedback: String? = null, // "done", "wrong", null
    val completedNow: Boolean = false
)

data class AnalysisUiState(
    val mode: GameMode = GameMode.STANDARD,
    val history: List<com.example.core.model.MoveRecord> = emptyList(),
    val items: List<MoveAnalysisItem> = emptyList(),
    val summary: MatchSummary? = null,
    val currentStep: Int = 0, // 0 = initial, 1..n = after move i
    val displayState: GameState = ChessEngine.newGame(GameMode.STANDARD),
    val isLoading: Boolean = false,
    val title: String = "Match Analysis",
    val multiPvLines: List<PvLine> = emptyList(),
    val isMultiPvLoading: Boolean = false,
    val detectedOpening: OpeningLine? = null,
    val phaseSummary: BzoneCoach.PhaseAccuracySummary? = null
)

data class CustomArenaUiState(
    val board: Map<Square, ChessPiece> = ChessEngine.newGame(GameMode.STANDARD).board,
    val sideToMove: PieceColor = PieceColor.WHITE,
    val selectedBrushColor: PieceColor = PieceColor.WHITE,
    val selectedBrushType: PieceType? = PieceType.QUEEN, // null = eraser
    val validationMessage: String = "Posisi valid! Siap dimainkan",
    val isValid: Boolean = true
)

class BzoneViewModel(application: Application) : AndroidViewModel(application) {

    private val db = BzoneDatabase.getInstance(application)
    private val repository = BzoneRepository(db.bzoneDao())
    private val settingsStore = SettingsStore(application)
    private val aiEngine = BzoneAiEngine()
    val audio = BzoneAudio(application)

    private var aiJob: Job? = null
    private var clockJob: Job? = null

    private val _route = MutableStateFlow(AppRoute.HOME)
    val route: StateFlow<AppRoute> = _route.asStateFlow()

    val settings: StateFlow<PlayerSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, PlayerSettings())

    val profile: StateFlow<PlayerProfileEntity?> = repository.profile
        .stateIn(viewModelScope, SharingStarted.Eagerly, PlayerProfileEntity())

    val matchHistory: StateFlow<List<MatchRecordEntity>> = repository.matchHistory
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val savedGame: StateFlow<SavedGameEntity?> = repository.savedGame
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val saveSlots: StateFlow<List<SaveSlotEntity>> = repository.saveSlots
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val solvedPuzzles: StateFlow<List<String>> = repository.solvedPuzzleIds
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _match = MutableStateFlow(MatchUiState())
    val match: StateFlow<MatchUiState> = _match.asStateFlow()

    private val _puzzle = MutableStateFlow(PuzzleUiState())
    val puzzle: StateFlow<PuzzleUiState> = _puzzle.asStateFlow()

    private val _academy = MutableStateFlow(AcademyUiState())
    val academy: StateFlow<AcademyUiState> = _academy.asStateFlow()

    private val _analysis = MutableStateFlow(AnalysisUiState())
    val analysis: StateFlow<AnalysisUiState> = _analysis.asStateFlow()

    private val _customArena = MutableStateFlow(CustomArenaUiState())
    val customArena: StateFlow<CustomArenaUiState> = _customArena.asStateFlow()

    private val _openingTrainer = MutableStateFlow(OpeningTrainerUiState())
    val openingTrainer: StateFlow<OpeningTrainerUiState> = _openingTrainer.asStateFlow()

    private val _pgnExportDialog = MutableStateFlow<String?>(null)
    val pgnExportDialog: StateFlow<String?> = _pgnExportDialog.asStateFlow()

    private val _onlineCoach = MutableStateFlow<OnlineCoachUiState>(OnlineCoachUiState.Idle)
    val onlineCoach: StateFlow<OnlineCoachUiState> = _onlineCoach.asStateFlow()

    private var onlineCoachJob: Job? = null
    private var multiPvJob: Job? = null

    @Volatile private var appInForeground = true

    /** Optional hook supplied by V5LabViewModel so human-vs-AI uses the selected V5 character & evolved weights. */
    var activeAiProfileProvider: ((String) -> Pair<PersonalityProfile, EvalWeights>)? = null

    init {
        viewModelScope.launch {
            repository.ensureProfile()
        }
        viewModelScope.launch {
            delay(650L)
            settings.collect { s ->
                audio.masterVolume = s.masterVolume
                audio.sfxVolume = s.sfxVolume
                audio.uiVolume = s.uiVolume
                audio.ambientVolume = s.ambientVolume
                audio.vibrationEnabled = s.vibrationEnabled
                audio.muted = s.audioMuted
                audio.updateVenueAmbient(s.stageEnvironment, s.weatherMode, s.venueAmbientEnabled)
                audio.updateAmbient(appInForeground && !s.audioMuted && s.ambientVolume > 0.04f && !s.batterySaver)
            }
        }
    }

    fun onAppPaused() {
        appInForeground = false
        audio.updateAmbient(false)
        if (_route.value == AppRoute.MATCH) {
            saveCurrentMatchSnapshot()
        }
    }

    fun onAppResumed() {
        appInForeground = true
        val s = settings.value
        audio.updateVenueAmbient(s.stageEnvironment, s.weatherMode, s.venueAmbientEnabled)
        audio.updateAmbient(!s.audioMuted && s.ambientVolume > 0.04f && !s.batterySaver)
    }

    fun toggleAudioMute() {
        updateSettings { it.copy(audioMuted = !it.audioMuted) }
    }

    fun navigate(target: AppRoute) {
        if (target != AppRoute.MATCH) {
            clockJob?.cancel()
            aiJob?.cancel()
        }
        _route.value = target
    }

    fun navigateBackToTab() {
        clockJob?.cancel()
        aiJob?.cancel()
        if (_route.value == AppRoute.MATCH) {
            saveCurrentMatchSnapshot()
        }
        _route.value = when (_route.value) {
            AppRoute.ADMIN_DASHBOARD, AppRoute.ONLINE_MATCH -> AppRoute.ONLINE_HUB
            else -> AppRoute.HOME
        }
    }

    fun updateSettings(transform: (PlayerSettings) -> PlayerSettings) {
        val next = transform(settings.value)
        viewModelScope.launch { settingsStore.updateSettings(next) }
    }

    fun resetSettings() {
        viewModelScope.launch { settingsStore.resetSettings() }
    }

    fun updateProfile(name: String, avatarIndex: Int) {
        viewModelScope.launch { repository.updateProfileName(name, avatarIndex) }
    }

    fun startNewMatch(
        mode: GameMode,
        playerSide: PieceColor = PieceColor.WHITE,
        difficulty: AiDifficulty = settings.value.aiDifficulty,
        personality: AiPersonality = settings.value.aiPersonality,
        customFen: String? = null,
        bossStage: Int = 1,
        survivalWave: Int = 1,
        timeControlSec: Int = mode.defaultTimeSec,
        incrementSec: Int = mode.defaultIncrementSec,
        isLocalPvp: Boolean = mode.isLocalPvp
    ) {
        aiJob?.cancel()
        clockJob?.cancel()
        val effectiveLocalPvp = isLocalPvp || mode.isLocalPvp
        val effectiveDiff = when (mode) {
            GameMode.BOSS_RUSH -> (BOSS_ROSTER.firstOrNull { it.stage == bossStage } ?: BOSS_ROSTER.first()).difficulty
            GameMode.SURVIVAL -> AiDifficulty.entries[(survivalWave - 1).coerceIn(0, AiDifficulty.entries.lastIndex)]
            else -> difficulty
        }
        val effectivePers = if (mode == GameMode.BOSS_RUSH) {
            (BOSS_ROSTER.firstOrNull { it.stage == bossStage } ?: BOSS_ROSTER.first()).personality
        } else personality

        val newState = ChessEngine.newGame(
            mode = mode,
            customFen = customFen,
            bossStage = bossStage,
            survivalWave = survivalWave
        )
        val hasClock = timeControlSec > 0
        _match.value = MatchUiState(
            gameState = newState,
            playerSide = playerSide,
            aiDifficulty = effectiveDiff,
            aiPersonality = effectivePers,
            renderMode = settings.value.renderMode,
            isLocalPvp = effectiveLocalPvp,
            whiteTimeSec = timeControlSec,
            blackTimeSec = timeControlSec,
            timeIncrementSec = incrementSec,
            hasClock = hasClock
        )
        _route.value = AppRoute.MATCH
        startClockLoop()
        maybeTriggerAiMove()
    }

    // ---- Story Mode & Character Gallery ----
    fun startStoryChapter(chapter: StoryChapter) {
        updateSettings { cur ->
            cur.copy(
                stageEnvironment = chapter.venue,
                timeOfDay = chapter.timeOfDay,
                weatherMode = chapter.weather,
                commanderSkin = chapter.commanderSkin ?: cur.commanderSkin,
                robotSkin = chapter.robotSkin ?: cur.robotSkin,
                commanderEmote = if (chapter.role == GalleryRole.COMMANDER) chapter.rivalEmote else cur.commanderEmote,
                robotEmote = if (chapter.role == GalleryRole.ROBOT) chapter.rivalEmote else cur.robotEmote
            )
        }
        startNewMatch(
            mode = GameMode.STANDARD,
            playerSide = chapter.playerSide,
            difficulty = chapter.difficulty,
            personality = chapter.personality,
            timeControlSec = chapter.timeSec,
            incrementSec = chapter.incSec
        )
        val isId = settings.value.language == AppLanguage.ID
        _match.update {
            it.copy(
                activeStoryChapter = chapter,
                activeGalleryId = StoryModeCatalog.galleryKeyForChapter(chapter),
                lastStoryReaction = if (isId) chapter.introId else chapter.introEn
            )
        }
    }

    fun duelGalleryCharacter(entry: CharacterGalleryEntry) {
        updateSettings { cur ->
            cur.copy(
                stageEnvironment = entry.favoriteVenue,
                commanderSkin = entry.commanderSkin ?: cur.commanderSkin,
                robotSkin = entry.robotSkin ?: cur.robotSkin,
                commanderEmote = if (entry.role == GalleryRole.COMMANDER) entry.signatureEmote else cur.commanderEmote,
                robotEmote = if (entry.role == GalleryRole.ROBOT) entry.signatureEmote else cur.robotEmote
            )
        }
        startNewMatch(
            mode = GameMode.STANDARD,
            playerSide = PieceColor.WHITE,
            difficulty = entry.defaultDifficulty,
            personality = entry.personality,
            timeControlSec = 300,
            incrementSec = 3
        )
        val isId = settings.value.language == AppLanguage.ID
        _match.update {
            it.copy(
                activeGalleryId = entry.id,
                lastStoryReaction = if (isId) entry.quoteId else entry.quoteEn
            )
        }
    }

    fun applyGalleryCharacterSkin(entry: CharacterGalleryEntry) {
        updateSettings { cur ->
            cur.copy(
                commanderSkin = entry.commanderSkin ?: cur.commanderSkin,
                robotSkin = entry.robotSkin ?: cur.robotSkin,
                stageEnvironment = entry.favoriteVenue,
                commanderEmote = if (entry.role == GalleryRole.COMMANDER) entry.signatureEmote else cur.commanderEmote,
                robotEmote = if (entry.role == GalleryRole.ROBOT) entry.signatureEmote else cur.robotEmote
            )
        }
        audio.playSuccess()
    }

    fun dismissStoryReaction() {
        _match.update { it.copy(lastStoryReaction = null) }
    }

    fun resumeSavedMatch() {
        val sg = savedGame.value ?: return
        restoreMatchState(
            modeId = sg.modeId,
            fen = sg.fen,
            pgnMoves = sg.pgnMoves,
            playerSideStr = sg.playerSide,
            whiteTimeSec = sg.whiteTimeSec,
            blackTimeSec = sg.blackTimeSec,
            aiDifficultyStr = sg.aiDifficulty,
            aiPersonalityStr = sg.aiPersonality,
            bossStage = sg.bossStage,
            survivalWave = sg.survivalWave
        )
    }

    fun resumeFromSlot(slot: SaveSlotEntity) {
        restoreMatchState(
            modeId = slot.modeId,
            fen = slot.fen,
            pgnMoves = slot.pgnMoves,
            playerSideStr = slot.playerSide,
            whiteTimeSec = slot.whiteTimeSec,
            blackTimeSec = slot.blackTimeSec,
            aiDifficultyStr = slot.aiDifficulty,
            aiPersonalityStr = slot.aiPersonality,
            bossStage = slot.bossStage,
            survivalWave = slot.survivalWave
        )
    }

    private fun restoreMatchState(
        modeId: String,
        fen: String,
        pgnMoves: String,
        playerSideStr: String,
        whiteTimeSec: Int,
        blackTimeSec: Int,
        aiDifficultyStr: String,
        aiPersonalityStr: String,
        bossStage: Int,
        survivalWave: Int
    ) {
        aiJob?.cancel()
        clockJob?.cancel()
        val mode = GameMode.entries.firstOrNull { it.name == modeId } ?: GameMode.STANDARD
        val rebuilt = if (pgnMoves.isNotBlank()) {
            PgnCodec.importSanMoves(pgnMoves, mode) ?: FenCodec.fromFen(fen, mode)
        } else {
            FenCodec.fromFen(fen, mode)
        }
        val side = if (playerSideStr == "BLACK") PieceColor.BLACK else PieceColor.WHITE
        val diff = AiDifficulty.entries.firstOrNull { it.name == aiDifficultyStr } ?: settings.value.aiDifficulty
        val pers = AiPersonality.entries.firstOrNull { it.name == aiPersonalityStr } ?: settings.value.aiPersonality
        _match.value = MatchUiState(
            gameState = rebuilt.copy(
                bossStage = bossStage,
                survivalWave = survivalWave,
                status = ChessEngine.computeStatus(rebuilt)
            ),
            playerSide = side,
            aiDifficulty = diff,
            aiPersonality = pers,
            renderMode = settings.value.renderMode,
            isLocalPvp = mode.isLocalPvp,
            whiteTimeSec = whiteTimeSec,
            blackTimeSec = blackTimeSec,
            timeIncrementSec = mode.defaultIncrementSec,
            hasClock = whiteTimeSec > 0 || blackTimeSec > 0
        )
        _route.value = AppRoute.MATCH
        startClockLoop()
        maybeTriggerAiMove()
    }

    fun saveCurrentToSlot(slotId: Int) {
        val m = _match.value
        if (m.gameState.mode.isAiVsAi || m.gameState.status.isTerminal) return
        val pgnMoves = PgnCodec.exportPgn(m.gameState)
        val label = "${m.gameState.mode.titleEn} • ${m.gameState.history.size} langkah"
        viewModelScope.launch {
            repository.saveGameToSlot(
                SaveSlotEntity(
                    slotId = slotId,
                    label = label,
                    modeId = m.gameState.mode.name,
                    fen = FenCodec.toFen(m.gameState),
                    pgnMoves = pgnMoves,
                    playerSide = m.playerSide.name,
                    whiteTimeSec = m.whiteTimeSec,
                    blackTimeSec = m.blackTimeSec,
                    aiDifficulty = m.aiDifficulty.name,
                    aiPersonality = m.aiPersonality.name,
                    bossStage = m.gameState.bossStage,
                    survivalWave = m.gameState.survivalWave
                )
            )
            audio.playSuccess()
        }
    }

    fun deleteSaveSlot(slotId: Int) {
        viewModelScope.launch { repository.deleteSaveSlot(slotId) }
    }

    fun toggleFavoriteMatch(record: MatchRecordEntity) {
        viewModelScope.launch {
            repository.toggleFavoriteMatch(record.id, record.isFavorite == 0)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch { repository.clearMatchHistory() }
    }

    fun toggleRenderMode() {
        val next = if (_match.value.renderMode == RenderMode.MODE_2D) RenderMode.MODE_3D else RenderMode.MODE_2D
        _match.update { it.copy(renderMode = next) }
        updateSettings { it.copy(renderMode = next) }
    }

    fun toggleTopDown3D() {
        _match.update { it.copy(topDown3D = !it.topDown3D) }
    }

    fun onSquareTap(square: Square) {
        val m = _match.value
        val gs = m.gameState
        if (m.isPaused || gs.status.isTerminal || gs.mode.isAiVsAi) return

        // Premove queueing while playing vs AI and waiting for AI's move
        if (!m.isLocalPvp && (m.isAiThinking || gs.sideToMove != m.playerSide)) {
            val tappedPiece = gs.pieceAt(square)
            val from = m.premoveFrom
            if (from == null) {
                if (tappedPiece != null && tappedPiece.color == m.playerSide) {
                    audio.playClick()
                    _match.update { it.copy(premoveFrom = square, premoveTo = null) }
                }
            } else if (square == from) {
                _match.update { it.copy(premoveFrom = null, premoveTo = null) }
            } else if (tappedPiece != null && tappedPiece.color == m.playerSide && m.premoveTo != null) {
                _match.update { it.copy(premoveFrom = square, premoveTo = null) }
            } else {
                audio.playClick()
                _match.update { it.copy(premoveTo = square) }
            }
            return
        }

        // Handle Crazyhouse pocket drop mode
        val dropType = m.pendingDropPiece
        if (dropType != null) {
            val dropMove = ChessEngine.generateLegalMoves(gs).firstOrNull {
                it.isDrop && it.dropPiece == dropType && it.to == square
            }
            if (dropMove != null) {
                executeMove(dropMove)
                return
            } else {
                _match.update { it.copy(pendingDropPiece = null) }
            }
        }

        // Handle BZONE Quantum Swap power mode
        if (m.swapModeActive) {
            val clicked = gs.pieceAt(square)
            if (m.swapFirstSquare == null) {
                if (clicked != null && clicked.color == gs.sideToMove && clicked.type != PieceType.KING) {
                    _match.update { it.copy(swapFirstSquare = square) }
                }
            } else if (m.swapFirstSquare == square) {
                _match.update { it.copy(swapFirstSquare = null, swapModeActive = false) }
            } else {
                val swapped = ChessEngine.applySwapPower(gs, m.swapFirstSquare, square)
                if (swapped != null) {
                    audio.playSuccess()
                    _match.update {
                        it.copy(
                            gameState = swapped,
                            swapModeActive = false,
                            swapFirstSquare = null,
                            selectedSquare = null,
                            legalMovesForSelected = emptyList(),
                            hint = null
                        )
                    }
                    afterStateChanged(swapped, isCapture = false)
                } else {
                    audio.playError()
                    _match.update { it.copy(swapFirstSquare = null) }
                }
            }
            return
        }

        // Check if tapped square is a destination for currently selected piece
        val matchingMoves = m.legalMovesForSelected.filter { it.to == square }
        if (matchingMoves.isNotEmpty()) {
            if (matchingMoves.size > 1 && matchingMoves.all { it.promotion != null }) {
                _match.update { it.copy(pendingPromotion = matchingMoves) }
            } else {
                executeMove(matchingMoves.first())
            }
            return
        }

        // Otherwise select a friendly piece on tapped square
        val piece = gs.pieceAt(square)
        if (piece != null && piece.color == gs.sideToMove) {
            val legal = ChessEngine.legalMovesFrom(gs, square)
            audio.playSelect()
            _match.update {
                it.copy(selectedSquare = square, legalMovesForSelected = legal)
            }
        } else {
            _match.update { it.copy(selectedSquare = null, legalMovesForSelected = emptyList()) }
        }
    }

    fun selectPromotion(move: ChessMove) {
        _match.update { it.copy(pendingPromotion = null) }
        executeMove(move)
    }

    fun dismissPromotion() {
        _match.update { it.copy(pendingPromotion = null) }
    }

    fun selectDropPiece(pieceType: PieceType?) {
        _match.update {
            it.copy(
                pendingDropPiece = if (it.pendingDropPiece == pieceType) null else pieceType,
                selectedSquare = null,
                legalMovesForSelected = emptyList()
            )
        }
    }

    fun toggleSwapPowerMode() {
        _match.update {
            it.copy(
                swapModeActive = !it.swapModeActive,
                swapFirstSquare = null,
                selectedSquare = null,
                legalMovesForSelected = emptyList()
            )
        }
    }

    fun activateKingShield() {
        val gs = _match.value.gameState
        val shielded = ChessEngine.applyShieldPower(gs)
        if (shielded != null) {
            audio.playSuccess()
            _match.update { it.copy(gameState = shielded, hint = null, selectedSquare = null, legalMovesForSelected = emptyList()) }
            afterStateChanged(shielded, isCapture = false)
        } else {
            audio.playError()
        }
    }

    private fun executeMove(move: ChessMove, fromAi: Boolean = false) {
        val m = _match.value
        val gs = m.gameState
        val next = ChessEngine.makeMove(gs, move)
        val newWhiteTime = if (gs.sideToMove == PieceColor.WHITE && m.hasClock) m.whiteTimeSec + m.timeIncrementSec else m.whiteTimeSec
        val newBlackTime = if (gs.sideToMove == PieceColor.BLACK && m.hasClock) m.blackTimeSec + m.timeIncrementSec else m.blackTimeSec

        _match.update {
            it.copy(
                gameState = next,
                selectedSquare = null,
                legalMovesForSelected = emptyList(),
                pendingDropPiece = null,
                pendingPromotion = null,
                hint = null,
                drawOfferMessage = null,
                whiteTimeSec = newWhiteTime,
                blackTimeSec = newBlackTime,
                redoStack = emptyList(),
                premoveFrom = if (fromAi) it.premoveFrom else null,
                premoveTo = if (fromAi) it.premoveTo else null
            )
        }
        afterStateChanged(
            next = next,
            isCapture = move.isCapture,
            isCastle = move.isCastleKingSide || move.isCastleQueenSide,
            justFinishedAi = fromAi
        )
    }

    private fun afterStateChanged(
        next: GameState,
        isCapture: Boolean,
        isCastle: Boolean = false,
        justFinishedAi: Boolean = false
    ) {
        val pTheme = settings.value.pieceTheme
        when (next.status) {
            is GameStatus.Checkmate, is GameStatus.VariantWin -> audio.playCheckmate()
            is GameStatus.Check -> audio.playCheck()
            else -> when {
                isCastle -> audio.playCastle(pTheme)
                isCapture -> audio.playCapture(pTheme)
                else -> audio.playMove(pTheme)
            }
        }
        if (settings.value.showEvalBar && !settings.value.competitiveMode && !next.mode.isAiVsAi) {
            viewModelScope.launch {
                val cp = aiEngine.evaluateWhitePerspective(next)
                _match.update { it.copy(evalCentipawns = cp) }
            }
        }
        if (next.status.isTerminal) {
            clockJob?.cancel()
            _match.update { it.copy(premoveFrom = null, premoveTo = null) }
            onMatchFinished(next)
            return
        }
        // Auto-execute queued premove if still legal after AI replies
        if (justFinishedAi) {
            val m = _match.value
            val pFrom = m.premoveFrom
            val pTo = m.premoveTo
            if (pFrom != null && pTo != null && next.sideToMove == m.playerSide) {
                _match.update { it.copy(premoveFrom = null, premoveTo = null) }
                val legalPremove = ChessEngine.legalMovesFrom(next, pFrom)
                    .firstOrNull { it.to == pTo && (it.promotion == null || it.promotion == PieceType.QUEEN) }
                if (legalPremove != null) {
                    executeMove(legalPremove, fromAi = false)
                    return
                }
            }
        }
        saveCurrentMatchSnapshot()
        maybeTriggerAiMove()
    }

    fun resignMatch() {
        val m = _match.value
        if (m.gameState.status.isTerminal) return
        aiJob?.cancel()
        clockJob?.cancel()
        val resigned = m.gameState.copy(status = GameStatus.Resigned(m.playerSide.opposite()))
        _match.update {
            it.copy(
                gameState = resigned,
                isAiThinking = false,
                selectedSquare = null,
                legalMovesForSelected = emptyList(),
                premoveFrom = null,
                premoveTo = null,
                drawOfferMessage = null
            )
        }
        onMatchFinished(resigned)
    }

    fun offerDraw() {
        val m = _match.value
        val gs = m.gameState
        if (gs.status.isTerminal || gs.mode.isAiVsAi) return
        if (m.isLocalPvp) {
            val drawn = gs.copy(status = GameStatus.Draw("Remis disepakati"))
            clockJob?.cancel()
            _match.update { it.copy(gameState = drawn, drawOfferMessage = null) }
            onMatchFinished(drawn)
            return
        }
        viewModelScope.launch {
            val evalW = aiEngine.evaluateWhitePerspective(gs)
            val aiEval = if (m.playerSide == PieceColor.WHITE) -evalW else evalW
            val accept = gs.history.size >= 16 && aiEval <= 40
            if (accept) {
                aiJob?.cancel()
                clockJob?.cancel()
                val drawn = gs.copy(status = GameStatus.Draw("AI menyetujui remis"))
                _match.update { it.copy(gameState = drawn, isAiThinking = false, drawOfferMessage = null) }
                onMatchFinished(drawn)
            } else {
                audio.playError()
                val msg = if (settings.value.language == com.example.core.ui.AppLanguage.ID) {
                    "AI menolak tawaran remis."
                } else {
                    "AI declined the draw offer."
                }
                _match.update { it.copy(drawOfferMessage = msg) }
                delay(2800L)
                _match.update { if (it.drawOfferMessage == msg) it.copy(drawOfferMessage = null) else it }
            }
        }
    }

    fun dismissDrawOfferMessage() {
        _match.update { it.copy(drawOfferMessage = null) }
    }

    fun claimDraw(): Boolean {
        val m = _match.value
        val gs = m.gameState
        val reason = ChessEngine.canClaimDrawReason(gs) ?: return false
        aiJob?.cancel()
        clockJob?.cancel()
        val drawn = gs.copy(status = GameStatus.Draw(reason))
        _match.update { it.copy(gameState = drawn, isAiThinking = false, drawOfferMessage = null) }
        onMatchFinished(drawn)
        return true
    }

    private fun maybeTriggerAiMove() {
        val m = _match.value
        val gs = m.gameState
        if (m.isPaused || gs.status.isTerminal) return
        val shouldAiMove = gs.mode.isAiVsAi || (!m.isLocalPvp && gs.sideToMove != m.playerSide)
        if (!shouldAiMove) return
        if (gs.mode.isAiVsAi && m.aiVsAiPaused) return

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _match.update { it.copy(isAiThinking = true) }
            val delayStart = if (gs.mode.isAiVsAi) m.aiVsAiDelayMs else 240L
            delay(delayStart)
            val curSettings = settings.value
            val currentMatch = _match.value
            val perfProfile = PerformanceProfile.entries.firstOrNull { it.name == curSettings.performanceProfileId }
                ?: PerformanceProfile.BALANCED
            val useV5Profile = currentMatch.gameState.mode != GameMode.BOSS_RUSH &&
                currentMatch.gameState.mode != GameMode.SURVIVAL &&
                !currentMatch.gameState.mode.isAiVsAi
            val (v5Personality, v5Weights) = if (useV5Profile) {
                activeAiProfileProvider?.invoke(curSettings.activeAiProfileId)
                    ?: (PersonalityProfile.fromLegacy(currentMatch.aiPersonality) to EvalWeights.DEFAULT)
            } else {
                PersonalityProfile.fromLegacy(currentMatch.aiPersonality) to EvalWeights.DEFAULT
            }
            val bzoneLevel = if (currentMatch.aiDifficulty == AiDifficulty.ADAPTIVE) {
                BzoneAiLevel.fromLegacy(AiDifficulty.ADAPTIVE, curSettings.adaptiveAiLevel)
            } else if (useV5Profile && curSettings.bzoneLevelIndex in 1..10) {
                BzoneAiLevel.entries[curSettings.bzoneLevelIndex - 1]
            } else {
                BzoneAiLevel.fromLegacy(currentMatch.aiDifficulty, curSettings.adaptiveAiLevel)
            }
            val cappedDepth = minOf(bzoneLevel.searchDepth, perfProfile.maxDepthCap)
            val cappedTime = minOf(bzoneLevel.thinkTimeMs, perfProfile.maxThinkMsCap)
            val searchResult = aiEngine.searchWithStats(
                state = currentMatch.gameState,
                profile = v5Personality,
                weights = v5Weights,
                level = bzoneLevel,
                maxTimeMs = cappedTime,
                maxDepthOverride = cappedDepth,
                memoryEntriesCap = perfProfile.maxTtEntries
            )
            val best = searchResult.bestMove
            _match.update { it.copy(isAiThinking = false) }
            if (best != null && !_match.value.isPaused && !_match.value.gameState.status.isTerminal) {
                executeMove(best, fromAi = !gs.mode.isAiVsAi)
            }
        }
    }

    private fun startClockLoop() {
        clockJob?.cancel()
        if (!_match.value.hasClock) return
        clockJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val m = _match.value
                if (m.isPaused || m.gameState.status.isTerminal) continue
                if (m.gameState.sideToMove == PieceColor.WHITE) {
                    val t = (m.whiteTimeSec - 1).coerceAtLeast(0)
                    if (t == 0) {
                        val timed = m.gameState.copy(status = GameStatus.Timeout(PieceColor.BLACK))
                        _match.update { it.copy(whiteTimeSec = 0, gameState = timed) }
                        onMatchFinished(timed)
                        break
                    } else {
                        if (t in 1..10) audio.playLowTimeTick()
                        _match.update { it.copy(whiteTimeSec = t) }
                    }
                } else {
                    val t = (m.blackTimeSec - 1).coerceAtLeast(0)
                    if (t == 0) {
                        val timed = m.gameState.copy(status = GameStatus.Timeout(PieceColor.WHITE))
                        _match.update { it.copy(blackTimeSec = 0, gameState = timed) }
                        onMatchFinished(timed)
                        break
                    } else {
                        if (t in 1..10) audio.playLowTimeTick()
                        _match.update { it.copy(blackTimeSec = t) }
                    }
                }
            }
        }
    }

    private fun onMatchFinished(finalState: GameState) {
        if (_match.value.matchRecorded) return
        val m = _match.value
        val result = when (val st = finalState.status) {
            is GameStatus.Checkmate -> if (st.winner == m.playerSide) "WIN" else "LOSS"
            is GameStatus.VariantWin -> if (st.winner == m.playerSide) "WIN" else "LOSS"
            is GameStatus.Timeout -> if (st.winner == m.playerSide) "WIN" else "LOSS"
            is GameStatus.Resigned -> if (st.winner == m.playerSide) "WIN" else "LOSS"
            else -> "DRAW"
        }
        val xp = when (result) {
            "WIN" -> 60 + m.aiDifficulty.level * 15
            "DRAW" -> 25
            else -> 12
        }
        val effectiveDiff = BzoneAiEngine.resolveEffectiveDifficulty(m.aiDifficulty, settings.value.adaptiveAiLevel)
        val opponentElo = if (!m.isLocalPvp && !finalState.mode.isAiVsAi) {
            EloCalculator.opponentRatingForLevel(effectiveDiff.level)
        } else null
        val curElo = profile.value?.eloRating ?: 1000
        val eloDelta = if (opponentElo != null) {
            val sc = if (result == "WIN") 1.0 else if (result == "DRAW") 0.5 else 0.0
            EloCalculator.computeNewElo(curElo, opponentElo, sc) - curElo
        } else null

        if (m.aiDifficulty == AiDifficulty.ADAPTIVE && !settings.value.lockDifficulty && !m.isLocalPvp && !finalState.mode.isAiVsAi) {
            val nextAdaptive = when (result) {
                "WIN" -> (settings.value.adaptiveAiLevel + 1).coerceAtMost(10)
                "LOSS" -> (settings.value.adaptiveAiLevel - 1).coerceAtLeast(1)
                else -> settings.value.adaptiveAiLevel
            }
            if (nextAdaptive != settings.value.adaptiveAiLevel) {
                updateSettings { it.copy(adaptiveAiLevel = nextAdaptive) }
            }
        }

        _match.update { it.copy(showSummary = true, lastXpEarned = xp, lastEloDelta = eloDelta, matchRecorded = true) }

        val p1Label = settings.value.player1Name.ifBlank { profile.value?.displayName ?: "Player 1" }
        val p2Label = settings.value.player2Name.ifBlank { "Player 2" }
        val pgn = PgnCodec.exportPgn(
            finalState,
            whiteName = when {
                m.isLocalPvp -> p1Label
                m.playerSide == PieceColor.WHITE -> p1Label
                else -> "BZONE AI"
            },
            blackName = when {
                m.isLocalPvp -> p2Label
                m.playerSide == PieceColor.BLACK -> p1Label
                else -> "BZONE AI"
            }
        )
        val opponent = if (m.isLocalPvp) p2Label
        else if (finalState.mode == GameMode.BOSS_RUSH) {
            BOSS_ROSTER.firstOrNull { it.stage == finalState.bossStage }?.name ?: "Boss"
        } else "AI ${m.aiDifficulty.title}"

        viewModelScope.launch {
            repository.clearOngoingGame()
            repository.recordMatchCompleted(
                modeId = finalState.mode.name,
                result = result,
                opponentLabel = opponent,
                movesCount = finalState.history.size,
                pgn = pgn,
                finalFen = FenCodec.toFen(finalState),
                xpEarned = xp,
                isVariant = finalState.mode.category == com.example.core.model.GameCategory.VARIANTS,
                isBzoneArena = finalState.mode.category == com.example.core.model.GameCategory.BZONE_ARENA,
                opponentElo = opponentElo,
                nextBossStage = if (result == "WIN" && finalState.mode == GameMode.BOSS_RUSH) (finalState.bossStage + 1).coerceAtMost(4) else null,
                nextSurvivalWave = if (result == "WIN" && finalState.mode == GameMode.SURVIVAL) finalState.survivalWave + 1 else null
            )

            // V14.0 Story Mode completion & Character Friendship/Bond progression
            val ch = m.activeStoryChapter
            val galleryId = m.activeGalleryId ?: ch?.let { StoryModeCatalog.galleryKeyForChapter(it) }
            if (ch != null || galleryId != null) {
                val isId = settings.value.language == AppLanguage.ID
                val reaction = if (ch != null) {
                    when (result) {
                        "WIN" -> if (isId) ch.winLineId else ch.winLineEn
                        "LOSS" -> if (isId) ch.loseLineId else ch.loseLineEn
                        else -> if (isId) ch.drawLineId else ch.drawLineEn
                    }
                } else null
                if (reaction != null) {
                    _match.update { it.copy(lastStoryReaction = reaction) }
                }
                val bondGain = when {
                    ch != null && result == "WIN" -> ch.bondReward
                    ch != null && result == "DRAW" -> ch.bondReward / 2
                    ch != null -> 15
                    result == "WIN" -> 30
                    result == "DRAW" -> 18
                    else -> 10
                }
                updateSettings { cur ->
                    val completed = StoryModeCatalog.parseCompletedChapters(cur.completedStoryChaptersCsv).toMutableSet()
                    if (ch != null && result == "WIN") completed.add(ch.id)
                    val bonds = StoryModeCatalog.parseBondMap(cur.characterBondCsv).toMutableMap()
                    if (galleryId != null) {
                        bonds[galleryId] = (bonds[galleryId] ?: 0) + bondGain
                    }
                    cur.copy(
                        completedStoryChaptersCsv = StoryModeCatalog.encodeCompletedChapters(completed),
                        characterBondCsv = StoryModeCatalog.encodeBondMap(bonds)
                    )
                }
            }

            // Real local player learning analytics when enabled (vs AI matches with at least 4 plies)
            if (settings.value.learningEnabled &&
                !m.isLocalPvp &&
                !finalState.mode.isAiVsAi &&
                finalState.history.size >= 4
            ) {
                try {
                    val sampleHist = finalState.history.take(36)
                    val analyzed = aiEngine.analyzeMatch(sampleHist, finalState.mode)
                    val playerItems = analyzed.filter { it.mover == m.playerSide }
                    if (playerItems.isNotEmpty()) {
                        val blunders = playerItems.count { it.label == "Blunder" }
                        val mistakes = playerItems.count { it.label == "Mistake" }
                        val openList = playerItems.filter { it.moveIndex <= 12 }
                        val midList = playerItems.filter { it.moveIndex in 13..30 }
                        val endList = playerItems.filter { it.moveIndex > 30 }
                        val openCp = if (openList.isNotEmpty()) openList.sumOf { it.centipawnLoss } / openList.size else 0
                        val midCp = if (midList.isNotEmpty()) midList.sumOf { it.centipawnLoss } / midList.size else 0
                        val endCp = if (endList.isNotEmpty()) endList.sumOf { it.centipawnLoss } / endList.size else 0
                        val openingTag = finalState.history.take(2).joinToString(" ") { it.san }
                        repository.recordPlayerLearningSample(blunders, mistakes, openCp, midCp, endCp, openingTag)
                    }
                } catch (_: Exception) {
                    // Never disrupt post-match flow if learning pass is cancelled
                }
            }
        }
    }

    fun saveCurrentMatchSnapshot() {
        val m = _match.value
        if (m.gameState.status.isTerminal || m.gameState.history.isEmpty() || m.gameState.mode.isAiVsAi) return
        val pgnMoves = PgnCodec.exportPgn(m.gameState)
        viewModelScope.launch {
            repository.saveOngoingGame(
                SavedGameEntity(
                    modeId = m.gameState.mode.name,
                    fen = FenCodec.toFen(m.gameState),
                    pgnMoves = pgnMoves,
                    playerSide = m.playerSide.name,
                    whiteTimeSec = m.whiteTimeSec,
                    blackTimeSec = m.blackTimeSec,
                    aiDifficulty = m.aiDifficulty.name,
                    aiPersonality = m.aiPersonality.name,
                    bossStage = m.gameState.bossStage,
                    survivalWave = m.gameState.survivalWave
                )
            )
        }
    }

    fun undoMove() {
        val m = _match.value
        if (m.gameState.history.isEmpty()) return
        if (settings.value.competitiveMode && !m.gameState.mode.isAiVsAi) return
        aiJob?.cancel()
        val steps = if (!m.isLocalPvp && !m.gameState.mode.isAiVsAi && m.gameState.history.size >= 2 && m.gameState.sideToMove == m.playerSide) 2 else 1
        val removed = m.gameState.history.takeLast(steps).map { it.move }
        val undone = ChessEngine.undo(m.gameState, steps)
        _match.update {
            it.copy(
                gameState = undone,
                selectedSquare = null,
                legalMovesForSelected = emptyList(),
                isAiThinking = false,
                hint = null,
                showSummary = false,
                matchRecorded = false,
                redoStack = removed + it.redoStack
            )
        }
    }

    fun redoMove() {
        val m = _match.value
        if (m.redoStack.isEmpty()) return
        val mv = m.redoStack.first()
        val legal = ChessEngine.generateLegalMoves(m.gameState).firstOrNull { it.toUci() == mv.toUci() } ?: return
        val next = ChessEngine.makeMove(m.gameState, legal)
        _match.update {
            it.copy(
                gameState = next,
                redoStack = it.redoStack.drop(1),
                selectedSquare = null,
                legalMovesForSelected = emptyList(),
                hint = null
            )
        }
    }

    fun requestHint() {
        val m = _match.value
        if (m.gameState.status.isTerminal) return
        if (settings.value.competitiveMode && !m.gameState.mode.isAiVsAi) return
        viewModelScope.launch {
            val h = aiEngine.getCoachHint(m.gameState, m.aiPersonality)
            _match.update { it.copy(hint = h) }
        }
    }

    fun togglePause() {
        val next = !_match.value.isPaused
        _match.update { it.copy(isPaused = next) }
        if (!next) maybeTriggerAiMove()
    }

    fun toggleRulesSheet(show: Boolean) {
        _match.update { it.copy(showRulesSheet = show) }
    }

    fun toggleAiVsAiPause() {
        val next = !_match.value.aiVsAiPaused
        _match.update { it.copy(aiVsAiPaused = next) }
        if (!next) maybeTriggerAiMove()
    }

    fun setAiVsAiSpeed(delayMs: Long) {
        _match.update { it.copy(aiVsAiDelayMs = delayMs) }
    }

    fun restartMatch() {
        val m = _match.value
        startNewMatch(
            mode = m.gameState.mode,
            playerSide = m.playerSide,
            difficulty = m.aiDifficulty,
            personality = m.aiPersonality,
            bossStage = m.gameState.bossStage,
            survivalWave = m.gameState.survivalWave,
            isLocalPvp = m.isLocalPvp
        )
    }

    fun advanceNextStage() {
        val m = _match.value
        if (m.gameState.mode == GameMode.BOSS_RUSH) {
            val next = (m.gameState.bossStage + 1).coerceAtMost(BOSS_ROSTER.size)
            startNewMatch(GameMode.BOSS_RUSH, m.playerSide, bossStage = next)
        } else if (m.gameState.mode == GameMode.SURVIVAL) {
            startNewMatch(GameMode.SURVIVAL, m.playerSide, survivalWave = m.gameState.survivalWave + 1)
        }
    }

    // ---- Analysis ----
    fun openAnalysisFromCurrentMatch() {
        val m = _match.value
        openAnalysis(m.gameState.mode, m.gameState.history, m.gameState.mode.titleEn)
    }

    fun openAnalysisFromHistory(record: MatchRecordEntity) {
        val mode = GameMode.entries.firstOrNull { it.name == record.modeId } ?: GameMode.STANDARD
        val rebuilt = PgnCodec.importSanMoves(record.pgn, mode) ?: FenCodec.fromFen(record.finalFen, mode)
        openAnalysis(mode, rebuilt.history, mode.titleEn)
    }

    private fun openAnalysis(mode: GameMode, history: List<com.example.core.model.MoveRecord>, title: String) {
        val startState = history.firstOrNull()?.fenBefore?.let { FenCodec.fromFen(it, mode) } ?: ChessEngine.newGame(mode)
        val detected = if (mode == GameMode.STANDARD || mode == GameMode.BLITZ || mode == GameMode.RAPID) {
            OpeningBook.identifyOpening(history.map { it.move.toUci() })
        } else null
        _analysis.value = AnalysisUiState(
            mode = mode,
            history = history,
            currentStep = 0,
            displayState = startState,
            isLoading = history.isNotEmpty(),
            title = title,
            detectedOpening = detected,
            phaseSummary = null
        )
        _route.value = AppRoute.ANALYSIS
        if (history.isNotEmpty()) {
            viewModelScope.launch {
                val items = aiEngine.analyzeMatch(history, mode)
                val summary = aiEngine.summarizeAnalysis(items)
                val phases = BzoneCoach.computePhaseBreakdown(items)
                _analysis.update { it.copy(items = items, summary = summary, phaseSummary = phases, isLoading = false) }
            }
        }
    }

    fun exportCurrentAnalysisPgn() {
        val a = _analysis.value
        val rebuilt = if (a.history.isNotEmpty()) {
            val base = a.history.first().fenBefore.let { FenCodec.fromFen(it, a.mode) }
            base.copy(history = a.history)
        } else a.displayState
        _pgnExportDialog.value = PgnCodec.exportPgn(rebuilt)
    }

    fun setAnalysisStep(step: Int) {
        val a = _analysis.value
        val clamped = step.coerceIn(0, a.history.size)
        val fen = if (clamped == 0) {
            a.history.firstOrNull()?.fenBefore ?: FenCodec.STANDARD_START_FEN
        } else {
            a.history[clamped - 1].fenAfter
        }
        _analysis.update {
            it.copy(
                currentStep = clamped,
                displayState = FenCodec.fromFen(fen, a.mode),
                multiPvLines = emptyList()
            )
        }
        resetOnlineCoach()
    }

    /** Computes top-3 candidate moves (Multi-PV) for the currently viewed analysis position using the local engine. */
    fun runAnalysisMultiPv() {
        val a = _analysis.value
        if (a.displayState.status.isTerminal) return
        multiPvJob?.cancel()
        multiPvJob = viewModelScope.launch {
            _analysis.update { it.copy(isMultiPvLoading = true) }
            try {
                val res = aiEngine.searchWithStats(
                    state = a.displayState,
                    profile = PersonalityProfile.fromLegacy(AiPersonality.BALANCED),
                    weights = EvalWeights.DEFAULT,
                    level = BzoneAiLevel.ADVANCED,
                    maxTimeMs = 900L,
                    maxDepthOverride = 4,
                    multiPvCount = 3
                )
                _analysis.update { it.copy(multiPvLines = res.multiPv, isMultiPvLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("BzoneViewModel", "Multi-PV analysis failed", e)
                _analysis.update { it.copy(isMultiPvLoading = false) }
            }
        }
    }

    fun resetOnlineCoach() {
        onlineCoachJob?.cancel()
        _onlineCoach.value = OnlineCoachUiState.Idle
    }

    fun askOnlineCoachForAnalysis(userQuestion: String? = null) {
        val curSettings = settings.value
        val isId = curSettings.language == AppLanguage.ID
        if (!curSettings.onlineCoachEnabled) {
            _onlineCoach.value = OnlineCoachUiState.Error(
                if (isId) "Pelatih AI Online sedang dinonaktifkan di Pengaturan."
                else "Online AI Coach is disabled in Settings."
            )
            return
        }
        val a = _analysis.value
        val stepItem = if (a.currentStep > 0) a.items.getOrNull(a.currentStep - 1) else null
        onlineCoachJob?.cancel()
        onlineCoachJob = viewModelScope.launch {
            _onlineCoach.value = OnlineCoachUiState.Loading
            try {
                val pvLines = a.multiPvLines.ifEmpty {
                    aiEngine.searchWithStats(
                        state = a.displayState,
                        profile = PersonalityProfile.fromLegacy(AiPersonality.BALANCED),
                        weights = EvalWeights.DEFAULT,
                        level = BzoneAiLevel.INTERMEDIATE,
                        maxTimeMs = 600L,
                        maxDepthOverride = 3,
                        multiPvCount = 3
                    ).multiPv
                }
                if (a.multiPvLines.isEmpty() && pvLines.isNotEmpty()) {
                    _analysis.update { it.copy(multiPvLines = pvLines) }
                }
                val evalCp = aiEngine.evaluateWhitePerspective(a.displayState)
                val finalText = GeminiChessCoach.explainPositionStream(
                    state = a.displayState,
                    evalWhiteCp = evalCp,
                    multiPvLines = pvLines,
                    lastMoveSan = stepItem?.san,
                    betterMoveSan = stepItem?.betterMoveSan,
                    moveLabel = stepItem?.label,
                    userQuestion = userQuestion,
                    isIndonesian = isId,
                    useIndonesianNotation = curSettings.useIndonesianNotation,
                    customApiKey = curSettings.customGeminiApiKey,
                    customModelName = curSettings.customGeminiModel,
                    onUpdate = { partial ->
                        _onlineCoach.value = OnlineCoachUiState.Streaming(partial)
                    }
                )
                _onlineCoach.value = OnlineCoachUiState.Success(finalText)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("BzoneViewModel", "Online AI Coach analysis error", e)
                _onlineCoach.value = OnlineCoachUiState.Error(
                    GeminiChessCoach.formatErrorMessage(e, isId)
                )
            }
        }
    }

    fun askOnlineCoachForMatch(userQuestion: String? = null) {
        val curSettings = settings.value
        val isId = curSettings.language == AppLanguage.ID
        if (curSettings.competitiveMode) return
        if (!curSettings.onlineCoachEnabled) {
            _onlineCoach.value = OnlineCoachUiState.Error(
                if (isId) "Pelatih AI Online sedang dinonaktifkan di Pengaturan."
                else "Online AI Coach is disabled in Settings."
            )
            return
        }
        val m = _match.value
        val gs = m.gameState
        onlineCoachJob?.cancel()
        onlineCoachJob = viewModelScope.launch {
            _onlineCoach.value = OnlineCoachUiState.Loading
            try {
                val pvLines = aiEngine.searchWithStats(
                    state = gs,
                    profile = PersonalityProfile.fromLegacy(m.aiPersonality),
                    weights = EvalWeights.DEFAULT,
                    level = BzoneAiLevel.INTERMEDIATE,
                    maxTimeMs = 600L,
                    maxDepthOverride = 3,
                    multiPvCount = 3
                ).multiPv
                val evalCp = aiEngine.evaluateWhitePerspective(gs)
                val lastRec = gs.history.lastOrNull()
                val finalText = GeminiChessCoach.explainPositionStream(
                    state = gs,
                    evalWhiteCp = evalCp,
                    multiPvLines = pvLines,
                    lastMoveSan = lastRec?.san,
                    betterMoveSan = m.hint?.san,
                    moveLabel = null,
                    userQuestion = userQuestion,
                    isIndonesian = isId,
                    useIndonesianNotation = curSettings.useIndonesianNotation,
                    customApiKey = curSettings.customGeminiApiKey,
                    customModelName = curSettings.customGeminiModel,
                    onUpdate = { partial ->
                        _onlineCoach.value = OnlineCoachUiState.Streaming(partial)
                    }
                )
                _onlineCoach.value = OnlineCoachUiState.Success(finalText)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("BzoneViewModel", "Online AI Coach match error", e)
                _onlineCoach.value = OnlineCoachUiState.Error(
                    GeminiChessCoach.formatErrorMessage(e, isId)
                )
            }
        }
    }

    fun recordCoordTrainerScore(score: Int) {
        if (score > settings.value.coordTrainerBestScore) {
            updateSettings { it.copy(coordTrainerBestScore = score) }
        }
    }

    /** Launches a fresh game vs AI directly from the selected analysis position (e.g. before a blunder). */
    fun retryAnalysisAtStep(step: Int) {
        val a = _analysis.value
        val clamped = step.coerceIn(0, a.history.size)
        val fen = if (clamped == 0) {
            a.history.firstOrNull()?.fenBefore ?: FenCodec.STANDARD_START_FEN
        } else {
            a.history[clamped - 1].fenAfter
        }
        val stateAtStep = FenCodec.fromFen(fen, a.mode)
        startNewMatch(
            mode = if (a.mode.isLocalPvp || a.mode.isAiVsAi) GameMode.STANDARD else a.mode,
            playerSide = stateAtStep.sideToMove,
            customFen = fen
        )
    }

    // ---- Puzzle ----
    fun selectPuzzleCategory(category: String) {
        _puzzle.update { it.copy(selectedCategory = category) }
    }

    fun loadPuzzle(item: PuzzleItem) {
        _puzzle.value = PuzzleUiState(
            selectedCategory = _puzzle.value.selectedCategory,
            activePuzzle = item,
            stepIndex = 0,
            gameState = FenCodec.fromFen(item.fen, GameMode.STANDARD)
        )
    }

    fun onPuzzleSquareTap(square: Square) {
        val p = _puzzle.value
        if (p.solvedNow) return
        val matchMoves = p.legalMoves.filter { it.to == square }
        if (matchMoves.isNotEmpty()) {
            val chosen = matchMoves.firstOrNull { it.promotion == PieceType.QUEEN } ?: matchMoves.first()
            val expected = p.activePuzzle.solutionUci.getOrNull(p.stepIndex)
            val candidateAfter = ChessEngine.makeMove(p.gameState, chosen)
            val isAltMateInOne = p.activePuzzle.solutionUci.size == 1 && candidateAfter.status is GameStatus.Checkmate
            if (chosen.toUci() == expected || chosen.toUci().take(4) == expected?.take(4) || isAltMateInOne) {
                var after = candidateAfter
                var nextIdx = p.stepIndex + 1
                // Auto-play forced opponent reply for multi-step Mate in 2 / 3!
                if (nextIdx < p.activePuzzle.solutionUci.size) {
                    val replyUci = p.activePuzzle.solutionUci[nextIdx]
                    val replyMove = ChessEngine.generateLegalMoves(after).firstOrNull {
                        it.toUci() == replyUci || it.toUci().take(4) == replyUci.take(4)
                    }
                    if (replyMove != null) {
                        after = ChessEngine.makeMove(after, replyMove)
                        nextIdx++
                    }
                }
                val isDone = nextIdx >= p.activePuzzle.solutionUci.size || after.status is GameStatus.Checkmate
                if (isDone) {
                    audio.playSuccess()
                    _puzzle.update {
                        it.copy(
                            gameState = after,
                            stepIndex = nextIdx,
                            selectedSquare = null,
                            legalMoves = emptyList(),
                            feedback = "correct",
                            solvedNow = true
                        )
                    }
                    viewModelScope.launch {
                        repository.recordPuzzleSolved(p.activePuzzle.id, p.activePuzzle.xpReward)
                    }
                } else {
                    audio.playMove()
                    _puzzle.update {
                        it.copy(
                            gameState = after,
                            stepIndex = nextIdx,
                            selectedSquare = null,
                            legalMoves = emptyList(),
                            feedback = "continue"
                        )
                    }
                }
            } else {
                audio.playError()
                _puzzle.update {
                    it.copy(selectedSquare = null, legalMoves = emptyList(), feedback = "wrong")
                }
                viewModelScope.launch { repository.recordPuzzleMissed(p.activePuzzle.id) }
            }
            return
        }
        val piece = p.gameState.pieceAt(square)
        if (piece != null && piece.color == p.gameState.sideToMove) {
            _puzzle.update {
                it.copy(
                    selectedSquare = square,
                    legalMoves = ChessEngine.legalMovesFrom(it.gameState, square),
                    feedback = null
                )
            }
        } else {
            _puzzle.update { it.copy(selectedSquare = null, legalMoves = emptyList()) }
        }
    }

    fun revealPuzzleHint() = _puzzle.update { it.copy(showHint = true) }

    fun revealPuzzleSolution() {
        val p = _puzzle.value
        var st = p.gameState
        var idx = p.stepIndex
        while (idx < p.activePuzzle.solutionUci.size) {
            val expected = p.activePuzzle.solutionUci[idx]
            val solMove = ChessEngine.generateLegalMoves(st).firstOrNull {
                it.toUci() == expected || it.toUci().take(4) == expected.take(4)
            } ?: break
            st = ChessEngine.makeMove(st, solMove)
            idx++
        }
        _puzzle.update {
            it.copy(
                gameState = st,
                stepIndex = idx,
                showSolution = true,
                feedback = "correct",
                solvedNow = true,
                selectedSquare = null,
                legalMoves = emptyList()
            )
        }
    }

    fun nextPuzzle() {
        val list = PuzzleCatalog.ALL_PUZZLES
        val idx = list.indexOfFirst { it.id == _puzzle.value.activePuzzle.id }
        val next = list[(idx + 1) % list.size]
        loadPuzzle(next)
    }

    // ---- Chess Academy ----
    fun selectAcademyLesson(lesson: AcademyLesson) {
        _academy.value = AcademyUiState(
            activeLesson = lesson,
            gameState = FenCodec.fromFen(lesson.fen, GameMode.STANDARD)
        )
    }

    fun onAcademySquareTap(square: Square) {
        val a = _academy.value
        if (a.completedNow) return
        val matchMoves = a.legalMoves.filter { it.to == square }
        if (matchMoves.isNotEmpty()) {
            val chosen = matchMoves.firstOrNull { it.promotion == PieceType.QUEEN } ?: matchMoves.first()
            val accepted = a.activeLesson.acceptedMovesUci.any {
                chosen.toUci() == it || chosen.toUci().take(4) == it.take(4)
            }
            if (accepted) {
                val after = ChessEngine.makeMove(a.gameState, chosen)
                audio.playSuccess()
                _academy.update {
                    it.copy(
                        gameState = after,
                        selectedSquare = null,
                        legalMoves = emptyList(),
                        feedback = "done",
                        completedNow = true
                    )
                }
                viewModelScope.launch {
                    repository.markAcademyCompleted(a.activeLesson.id, a.activeLesson.xpReward)
                }
            } else {
                audio.playError()
                _academy.update { it.copy(selectedSquare = null, legalMoves = emptyList(), feedback = "wrong") }
            }
            return
        }
        val piece = a.gameState.pieceAt(square)
        if (piece != null && piece.color == a.gameState.sideToMove) {
            audio.playSelect()
            _academy.update {
                it.copy(
                    selectedSquare = square,
                    legalMoves = ChessEngine.legalMovesFrom(it.gameState, square),
                    feedback = null
                )
            }
        } else {
            _academy.update { it.copy(selectedSquare = null, legalMoves = emptyList()) }
        }
    }

    fun revealAcademyHint() = _academy.update { it.copy(showHint = true) }

    fun nextAcademyLesson() {
        val list = AcademyCatalog.LESSONS
        val idx = list.indexOfFirst { it.id == _academy.value.activeLesson.id }
        selectAcademyLesson(list[(idx + 1) % list.size])
    }

    // ---- Opening Trainer ----
    fun openOpeningTrainer(opening: OpeningLine = OpeningBook.OPENINGS.first()) {
        _openingTrainer.value = OpeningTrainerUiState(
            activeOpening = opening,
            stepIndex = 0,
            gameState = ChessEngine.newGame(GameMode.STANDARD)
        )
        _route.value = AppRoute.OPENING_TRAINER
    }

    fun restartOpening() = openOpeningTrainer(_openingTrainer.value.activeOpening)

    fun revealOpeningHint() = _openingTrainer.update { it.copy(showHint = true) }

    fun onOpeningSquareTap(square: Square) {
        val ot = _openingTrainer.value
        if (ot.stepIndex >= ot.activeOpening.movesUci.size) return
        val matchMoves = ot.legalMoves.filter { it.to == square }
        if (matchMoves.isNotEmpty()) {
            val chosen = matchMoves.first()
            val expected = ot.activeOpening.movesUci[ot.stepIndex]
            if (chosen.toUci() == expected) {
                var after = ChessEngine.makeMove(ot.gameState, chosen)
                var nextIdx = ot.stepIndex + 1
                val done = nextIdx >= ot.activeOpening.movesUci.size
                if (done) {
                    audio.playSuccess()
                    viewModelScope.launch { repository.recordPuzzleSolved("op_${ot.activeOpening.id}", 35) }
                } else {
                    audio.playMove()
                }
                _openingTrainer.update {
                    it.copy(
                        gameState = after,
                        stepIndex = nextIdx,
                        selectedSquare = null,
                        legalMoves = emptyList(),
                        showHint = false,
                        feedback = if (done) "done" else "ok"
                    )
                }
            } else {
                audio.playError()
                _openingTrainer.update {
                    it.copy(selectedSquare = null, legalMoves = emptyList(), feedback = "wrong")
                }
            }
            return
        }
        val piece = ot.gameState.pieceAt(square)
        if (piece != null && piece.color == ot.gameState.sideToMove) {
            _openingTrainer.update {
                it.copy(
                    selectedSquare = square,
                    legalMoves = ChessEngine.legalMovesFrom(it.gameState, square),
                    feedback = null
                )
            }
        } else {
            _openingTrainer.update { it.copy(selectedSquare = null, legalMoves = emptyList()) }
        }
    }

    // ---- PGN / FEN Import ----
    fun importPgnOrFen(rawText: String): Boolean {
        val text = rawText.trim()
        if (text.isEmpty()) return false
        val importedPgn = PgnCodec.importSanMoves(text, GameMode.STANDARD)
        if (importedPgn != null && importedPgn.history.isNotEmpty()) {
            openAnalysis(GameMode.STANDARD, importedPgn.history, "Imported PGN")
            return true
        }
        return try {
            val fenState = FenCodec.fromFen(text, GameMode.STANDARD)
            if (fenState.board.isNotEmpty()) {
                _customArena.update {
                    val (valid, msg) = ChessEngine.validateCustomBoard(fenState.board)
                    it.copy(board = fenState.board, isValid = valid, validationMessage = msg)
                }
                _route.value = AppRoute.CUSTOM_ARENA
                true
            } else false
        } catch (_: Exception) {
            false
        }
    }

    // ---- Custom Arena ----
    fun selectCustomBrush(color: PieceColor, type: PieceType?) {
        _customArena.update { it.copy(selectedBrushColor = color, selectedBrushType = type) }
    }

    fun onCustomSquareTap(square: Square) {
        val ca = _customArena.value
        val nextBoard = ca.board.toMutableMap()
        if (ca.selectedBrushType == null) {
            nextBoard.remove(square)
        } else {
            nextBoard[square] = ChessPiece(ca.selectedBrushColor, ca.selectedBrushType)
        }
        val (valid, msg) = ChessEngine.validateCustomBoard(nextBoard, ca.sideToMove)
        _customArena.update { it.copy(board = nextBoard, isValid = valid, validationMessage = msg) }
    }

    fun setCustomSideToMove(side: PieceColor) {
        val ca = _customArena.value
        val (valid, msg) = ChessEngine.validateCustomBoard(ca.board, side)
        _customArena.update { it.copy(sideToMove = side, isValid = valid, validationMessage = msg) }
    }

    fun loadCustomFen(rawFen: String): Pair<Boolean, String> {
        val (parsed, err) = FenCodec.tryFromFen(rawFen, GameMode.STANDARD)
        return if (parsed != null) {
            val (valid, msg) = ChessEngine.validateCustomBoard(parsed.board, parsed.sideToMove)
            _customArena.update {
                it.copy(
                    board = parsed.board,
                    sideToMove = parsed.sideToMove,
                    isValid = valid,
                    validationMessage = msg
                )
            }
            true to "FEN dimuat."
        } else {
            val reason = err ?: "Format FEN tidak valid."
            _customArena.update { it.copy(validationMessage = reason) }
            false to reason
        }
    }

    fun loadCustomPreset(fen: String) {
        loadCustomFen(fen)
    }

    fun clearCustomBoard() {
        val minimal = mapOf(
            Square(4, 0) to ChessPiece(PieceColor.WHITE, PieceType.KING),
            Square(4, 7) to ChessPiece(PieceColor.BLACK, PieceType.KING)
        )
        val (valid, msg) = ChessEngine.validateCustomBoard(minimal, _customArena.value.sideToMove)
        _customArena.update { it.copy(board = minimal, isValid = valid, validationMessage = msg) }
    }

    fun launchCustomArena() {
        val ca = _customArena.value
        if (!ca.isValid) return
        val fen = FenCodec.toFen(GameState(board = ca.board, sideToMove = ca.sideToMove))
        startNewMatch(GameMode.CUSTOM_ARENA, playerSide = ca.sideToMove, customFen = fen)
    }

    // ---- PGN Export ----
    fun showPgnExport(pgn: String) {
        _pgnExportDialog.value = pgn
    }

    fun exportAllHistoryPgn() {
        val list = matchHistory.value
        val combined = if (list.isEmpty()) "No matches recorded yet." else list.joinToString("\n\n") { it.pgn }
        _pgnExportDialog.value = combined
    }

    fun dismissPgnExport() {
        _pgnExportDialog.value = null
    }

    override fun onCleared() {
        super.onCleared()
        aiJob?.cancel()
        clockJob?.cancel()
        onlineCoachJob?.cancel()
        multiPvJob?.cancel()
        audio.releaseAll()
    }
}
