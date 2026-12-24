package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.ScreenLockLandscape
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.platform.LocalContext
import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.material.icons.rounded.PhotoCamera
import com.example.audio.CharacterSpeaker
import com.example.audio.CommentaryEvent
import com.example.audio.CommentaryGate
import com.example.audio.SpeakerTarget
import com.example.audio.commentaryLineFor
import com.example.audio.personalityDialogueLine
import com.example.ai.BzoneCoach
import com.example.ai.OnlineCoachUiState
import com.example.core.model.CharacterEmote
import com.example.core.model.CommentatorStyle
import com.example.core.ui.ChessNotationFormatter
import com.example.engine.ChessEngine
import com.example.ui.components.ChessDictionarySheet
import com.example.ui.components.SceneStudioSheet
import kotlinx.coroutines.delay
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.model.BOSS_ROSTER
import com.example.core.model.BoardTheme
import com.example.core.model.GameMode
import com.example.core.model.GameStatus
import com.example.core.model.PieceColor
import com.example.core.model.PieceTheme
import com.example.core.model.PieceType
import com.example.core.model.PlayerSettings
import com.example.core.model.RenderMode
import com.example.core.model.ScreenOrientationMode
import com.example.core.model.Square
import com.example.core.ui.GlassBadge
import com.example.core.ui.GlassBottomSheet
import com.example.core.ui.GlassIconCircleButton
import com.example.core.ui.GlassModal
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.renderer2d.ChessBoard2D
import com.example.renderer3d.Camera3DController
import com.example.renderer3d.ChessBoard3D
import com.example.ui.MatchUiState
import com.example.ui.components.SkinPickerSheet
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GrandmasterAccent
import com.example.ui.theme.GrandmasterBg
import com.example.ui.theme.GrandmasterDivider
import com.example.ui.theme.GrandmasterGlassBorder
import com.example.ui.theme.GrandmasterGlassSurface
import com.example.ui.theme.GrandmasterSurface
import com.example.ui.theme.GrandmasterSurfaceSecondary
import com.example.ui.theme.GrandmasterTextPrimary
import com.example.ui.theme.GrandmasterTextSecondary
import com.example.ui.theme.LocalGlassConfig

@Composable
fun MatchScreen(
    uiState: MatchUiState,
    settings: PlayerSettings,
    playerName: String,
    onSquareTap: (Square) -> Unit,
    onToggleRenderMode: () -> Unit,
    onToggleTopDown: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onHint: () -> Unit,
    onAnalysis: () -> Unit,
    onRestart: () -> Unit,
    onPause: () -> Unit,
    onExitMenu: () -> Unit,
    onToggleRules: (Boolean) -> Unit,
    onSelectPromotion: (com.example.core.model.ChessMove) -> Unit,
    onDismissPromotion: () -> Unit,
    onSelectDropPiece: (PieceType?) -> Unit,
    onToggleSwapPower: () -> Unit,
    onActivateShield: () -> Unit,
    onToggleAiVsAiPause: () -> Unit,
    onSetAiVsAiSpeed: (Long) -> Unit,
    onAdvanceStage: () -> Unit,
    onSelectBoardTheme: (BoardTheme) -> Unit,
    onSelectPieceTheme: (PieceTheme) -> Unit,
    onResign: () -> Unit = {},
    onOfferDraw: () -> Unit = {},
    onClaimDraw: () -> Unit = {},
    onToggleMute: () -> Unit = {},
    onToggleCoordinates: () -> Unit = {},
    onSaveToSlot: (Int) -> Unit = {},
    onDismissDrawMessage: () -> Unit = {},
    onUpdateSettings: ((PlayerSettings) -> PlayerSettings) -> Unit = {},
    onlineCoachState: OnlineCoachUiState = OnlineCoachUiState.Idle,
    onAskOnlineCoach: (String?) -> Unit = {},
    onResetOnlineCoach: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val glassConfig = LocalGlassConfig.current
    val gs = uiState.gameState
    var showSkinPicker by remember { mutableStateOf(false) }
    var showDictionarySheet by remember { mutableStateOf(false) }
    var showMenuSheet by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showSaveSlotSheet by remember { mutableStateOf(false) }
    var showResignConfirm by remember { mutableStateOf(false) }
    var showCameraControls by remember { mutableStateOf(false) }
    var showOnlineCoachModal by remember { mutableStateOf(false) }
    var showSceneStudio by remember { mutableStateOf(false) }
    var focusMode by remember { mutableStateOf(false) }
    var photoMode by remember { mutableStateOf(false) }
    var glFallback2D by remember { mutableStateOf(false) }
    val isFullscreenActive = focusMode || settings.fullscreenMode || photoMode

    val context = LocalContext.current
    val speaker = remember { CharacterSpeaker(context) }
    DisposableEffect(Unit) {
        onDispose { speaker.shutdown() }
    }
    var speechBubbleText by remember { mutableStateOf<String?>(null) }
    var speechBubbleSpeaker by remember { mutableStateOf(SpeakerTarget.COMMANDER) }
    var speechSeq by remember { mutableStateOf(0) }
    val robotSpeaking = speechBubbleText != null && speechBubbleSpeaker == SpeakerTarget.ROBOT
    val commanderSpeaking = speechBubbleText != null && speechBubbleSpeaker == SpeakerTarget.COMMANDER

    val commentaryGate = remember { CommentaryGate() }

    fun sayLine(text: String, target: SpeakerTarget) {
        if (photoMode) return
        val clean = text.trim()
        if (clean.isEmpty()) return
        speechBubbleSpeaker = target
        speechBubbleText = clean
        speechSeq++
        if (settings.characterVoiceEnabled) {
            val gender = if (target == SpeakerTarget.COMMANDER) settings.commanderGender else settings.robotGender
            speaker.speak(
                text = clean,
                target = target,
                isIndonesian = s.isIndonesian,
                gender = gender,
                volume = settings.ttsVolume,
                speechRate = settings.ttsSpeechRate,
                persona = settings.voicePersona
            )
        }
    }

    fun sayEvent(event: CommentaryEvent, target: SpeakerTarget, seed: Int, fallback: String? = null) {
        val personalLine = if (settings.commentatorStyle != CommentatorStyle.OFF &&
            (target == SpeakerTarget.ROBOT || seed % 2 == 1)
        ) {
            personalityDialogueLine(
                event = event,
                personalityKey = if (target == SpeakerTarget.ROBOT) uiState.aiPersonality.name else settings.commanderSkin.archetype.name,
                isIndonesian = s.isIndonesian,
                seedIndex = seed
            )
        } else {
            null
        }
        val line = personalLine
            ?: commentaryLineFor(event, settings.commentatorStyle, s.isIndonesian, settings.commentaryFrequency, seed)
            ?: fallback
            ?: return
        if (commentaryGate.allow(event, line, System.currentTimeMillis())) {
            sayLine(line, target)
        }
    }

    LaunchedEffect(photoMode, settings.characterVoiceEnabled) {
        if (photoMode) {
            showCameraControls = false
            speechBubbleText = null
            speaker.stop()
        } else if (!settings.characterVoiceEnabled) {
            speaker.stop()
        }
    }

    LaunchedEffect(speechSeq) {
        if (speechBubbleText != null) {
            delay(3600L)
            speechBubbleText = null
        }
    }

    val cameraControllerRef = remember { arrayOf<Camera3DController?>(null) }

    var handshakeActive by remember { mutableStateOf(false) }
    var handshakeSeq by remember { mutableIntStateOf(0) }
    var introHandshakePlayedForMatch by remember(gs.mode, gs.bossStage, gs.survivalWave) { mutableStateOf(false) }

    // Whenever handshakeSeq increments, play handshake for 2.5s ONCE and then cleanly stop + reset camera
    LaunchedEffect(handshakeSeq) {
        if (handshakeSeq > 0) {
            handshakeActive = true
            cameraControllerRef[0]?.focusSide()
            delay(2500L)
            handshakeActive = false
            if (!photoMode) {
                cameraControllerRef[0]?.resetCamera()
            }
        }
    }

    // Cancel handshake immediately once a move is played so it never lingers during play
    LaunchedEffect(gs.history.size) {
        if (gs.history.isNotEmpty() && handshakeActive) {
            handshakeActive = false
        }
    }

    // Auto-intro handshake plays at most ONCE per match
    LaunchedEffect(settings.autoIntroHandshake, uiState.renderMode, glFallback2D, photoMode) {
        if (!introHandshakePlayedForMatch &&
            gs.history.isEmpty() &&
            settings.autoIntroHandshake &&
            !glFallback2D &&
            uiState.renderMode == RenderMode.MODE_3D &&
            !photoMode
        ) {
            introHandshakePlayedForMatch = true
            delay(350L)
            val intro = commentaryLineFor(
                event = CommentaryEvent.INTRO,
                style = settings.commentatorStyle,
                isIndonesian = s.isIndonesian,
                frequency = settings.commentaryFrequency,
                seedIndex = 0
            ) ?: if (s.isIndonesian) "Salam sportivitas! Selamat bertanding!" else "Good game! Let's shake hands!"
            sayLine(intro, SpeakerTarget.COMMANDER)
            handshakeSeq++
        }
    }

    LaunchedEffect(gs.status, gs.history.size, settings.autoCharacterBanter, settings.commentatorStyle, settings.commentaryFrequency, settings.cinematicCamera) {
        val last = gs.lastMove()
        val seed = gs.history.size
        if (seed == 0) commentaryGate.reset()
        val pieceCount = gs.board.size
        when (val st = gs.status) {
            is GameStatus.Check -> {
                if (settings.autoCharacterBanter || settings.commentatorStyle != CommentatorStyle.OFF) {
                    val fallback = if (st.side == uiState.playerSide) {
                        if (s.isIndonesian) "Skak! Hati-hati rajamu!" else "Check! Watch your king!"
                    } else {
                        if (s.isIndonesian) "Skak! Langkah tajam Commander!" else "Check! Sharp move Commander!"
                    }
                    sayEvent(CommentaryEvent.CHECK, if (st.side == uiState.playerSide) SpeakerTarget.ROBOT else SpeakerTarget.COMMANDER, seed, fallback)
                }
                if (settings.cinematicCamera && !photoMode) {
                    cameraControllerRef[0]?.focusSide()
                    delay(2200L)
                    if (!photoMode) cameraControllerRef[0]?.resetCamera()
                }
            }
            is GameStatus.Checkmate -> {
                if (settings.autoCharacterBanter || settings.commentatorStyle != CommentatorStyle.OFF) {
                    val won = st.winner == uiState.playerSide
                    val outcomeEv = if (won) CommentaryEvent.GAME_WON else CommentaryEvent.GAME_LOST
                    val fallback = if (won) {
                        if (s.isIndonesian) "Skakmat! Pertandingan hebat!" else "Checkmate! Great match!"
                    } else {
                        if (s.isIndonesian) "Skakmat! Terima kasih sudah bermain." else "Checkmate! Good game!"
                    }
                    sayEvent(CommentaryEvent.CHECKMATE, if (won) SpeakerTarget.COMMANDER else SpeakerTarget.ROBOT, seed, fallback)
                    delay(1400L)
                    sayEvent(outcomeEv, if (won) SpeakerTarget.COMMANDER else SpeakerTarget.ROBOT, seed)
                }
            }
            is GameStatus.Draw -> {
                if (settings.commentatorStyle != CommentatorStyle.OFF) {
                    sayEvent(CommentaryEvent.DRAW, SpeakerTarget.COMMANDER, seed)
                }
            }
            else -> {
                if (last != null && settings.commentatorStyle != CommentatorStyle.OFF) {
                    val prevStatus = if (gs.history.size >= 2) gs.history[gs.history.lastIndex - 1].move else null
                    when {
                        last.promotion != null -> {
                            sayEvent(CommentaryEvent.PROMOTION, if (gs.sideToMove == uiState.playerSide) SpeakerTarget.ROBOT else SpeakerTarget.COMMANDER, seed)
                        }
                        last.isCastleKingSide || last.isCastleQueenSide -> {
                            sayEvent(CommentaryEvent.CASTLE, SpeakerTarget.COMMANDER, seed)
                            if (settings.cinematicCamera && !photoMode) {
                                cameraControllerRef[0]?.focusSide()
                                delay(2200L)
                                if (!photoMode) cameraControllerRef[0]?.resetCamera()
                            }
                        }
                        pieceCount in 3..10 && seed > 18 -> {
                            sayEvent(CommentaryEvent.ENDGAME_STARTED, SpeakerTarget.COMMANDER, seed)
                        }
                        last.isCapture -> {
                            sayEvent(CommentaryEvent.CAPTURE, if (gs.sideToMove == uiState.playerSide) SpeakerTarget.ROBOT else SpeakerTarget.COMMANDER, seed)
                        }
                        seed == 2 && prevStatus == null -> {
                            sayEvent(CommentaryEvent.OPENING_PHASE, SpeakerTarget.COMMANDER, seed)
                        }
                        seed in 3..8 -> {
                            sayEvent(CommentaryEvent.DEVELOPMENT, SpeakerTarget.COMMANDER, seed)
                        }
                    }
                }
            }
        }
    }

    // Automatically persist local offline tournament bracket result when a bracket match finishes
    LaunchedEffect(gs.status) {
        if (!settings.savedBracketMatchPending) return@LaunchedEffect
        val winner = when (val st = gs.status) {
            is GameStatus.Checkmate -> st.winner
            is GameStatus.VariantWin -> st.winner
            is GameStatus.Timeout -> st.winner
            is GameStatus.Resigned -> st.winner
            else -> null
        } ?: return@LaunchedEffect
        val playerWon = winner == uiState.playerSide
        val totalRounds = when (settings.savedBracketSize) {
            4 -> 2
            8 -> 3
            else -> 4
        }
        onUpdateSettings { prev ->
            if (!prev.savedBracketMatchPending) prev
            else if (playerWon) {
                val pool = com.example.ui.components.OFFLINE_BRACKET_RIVALS.take((prev.savedBracketSize - 1).coerceAtLeast(1))
                val rivalName = pool.getOrNull(prev.savedBracketRound.coerceAtMost(pool.lastIndex))?.name
                val existing = prev.savedBracketDefeatedCsv.split(",").filter { it.isNotBlank() }.toMutableList()
                if (rivalName != null && rivalName !in existing) existing.add(rivalName)
                val nextRound = prev.savedBracketRound + 1
                val becameChampion = nextRound >= totalRounds
                prev.copy(
                    savedBracketMatchPending = false,
                    savedBracketRound = if (becameChampion) totalRounds else nextRound,
                    savedBracketChampion = becameChampion,
                    savedBracketDefeatedCsv = existing.joinToString(","),
                    trophiesWon = if (becameChampion) prev.trophiesWon + 1 else prev.trophiesWon
                )
            } else {
                prev.copy(savedBracketMatchPending = false)
            }
        }
    }

    val claimableDrawReason = remember(gs.halfMoveClock, gs.positionCounts, gs.board, gs.mode) {
        ChessEngine.canClaimDrawReason(gs)
    }
    val isCompetitive = settings.competitiveMode && !gs.mode.isAiVsAi
    val hangingSquares = remember(gs.board, gs.sideToMove, isCompetitive) {
        if (isCompetitive || gs.status.isTerminal) emptyList() else BzoneCoach.findHangingPieces(gs, gs.sideToMove)
    }
    val whiteMaterialAdv = remember(gs.board) { ChessNotationFormatter.materialAdvantagePoints(gs.board, PieceColor.WHITE) }
    val blackMaterialAdv = remember(gs.board) { ChessNotationFormatter.materialAdvantagePoints(gs.board, PieceColor.BLACK) }

    val effectiveMode = if (glFallback2D) RenderMode.MODE_2D else uiState.renderMode
    val flipped = if (uiState.isLocalPvp && settings.autoRotateBoard && !settings.tabletopMode) {
        gs.sideToMove == PieceColor.BLACK
    } else {
        uiState.playerSide == PieceColor.BLACK
    }
    val viewerColor = if (uiState.isLocalPvp) gs.sideToMove else uiState.playerSide
    val cameraController = remember { Camera3DController() }
    cameraControllerRef[0] = cameraController

    fun savePhotoSnapshot() {
        val bmp = cameraController.captureBitmap()
        if (bmp == null) {
            Toast.makeText(
                context,
                if (s.isIndonesian) "Aktifkan mode 3D untuk memotret layar." else "Switch to 3D mode to capture a photo.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, "BZONE_CHESS_${System.currentTimeMillis()}.png")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/BZONE_CHESS")
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
                    }
                    Toast.makeText(
                        context,
                        if (s.isIndonesian) "Foto tersimpan di Galeri (Pictures/BZONE_CHESS)!" else "Saved to Gallery (Pictures/BZONE_CHESS)!",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        context,
                        if (s.isIndonesian) "Gagal menyimpan foto ke Galeri." else "Could not save photo to Gallery.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                Toast.makeText(
                    context,
                    if (s.isIndonesian) "Fitur simpan otomatis mendukung Android 10+." else "Auto-save requires Android 10+.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (_: Exception) {
            Toast.makeText(
                context,
                if (s.isIndonesian) "Tidak dapat menyimpan foto di perangkat ini." else "Unable to save photo on this device.",
                Toast.LENGTH_SHORT
            ).show()
        } finally {
            bmp.recycle()
        }
    }

    val p1Display = settings.player1Name.ifBlank { playerName }
    val p2Display = settings.player2Name.ifBlank { if (s.isIndonesian) "Pemain 2" else "Player 2" }
    val oppName = when {
        uiState.isLocalPvp -> p2Display
        gs.mode.isAiVsAi -> "AI Engine B"
        gs.mode == GameMode.BOSS_RUSH -> BOSS_ROSTER.firstOrNull { it.stage == gs.bossStage }?.name ?: "Boss"
        gs.mode == GameMode.SURVIVAL -> "Wave ${gs.survivalWave} AI"
        else -> "AI (${uiState.aiDifficulty.title})"
    }
    val bottomName = when {
        gs.mode.isAiVsAi -> "AI Engine A"
        uiState.isLocalPvp -> p1Display
        else -> playerName
    }

    val triggerHandshake: () -> Unit = {
        handshakeSeq++
        sayLine(
            if (s.isIndonesian) "Salam sportivitas! Selamat bertanding!" else "Good game! Let's shake hands!",
            SpeakerTarget.COMMANDER
        )
    }

    val effectiveBoardSettings = remember(settings, handshakeActive) {
        if (handshakeActive) {
            settings.copy(
                commanderEmote = CharacterEmote.HANDSHAKE,
                robotEmote = CharacterEmote.HANDSHAKE
            )
        } else {
            settings.copy(
                commanderEmote = if (settings.commanderEmote == CharacterEmote.HANDSHAKE) CharacterEmote.IDLE else settings.commanderEmote,
                robotEmote = if (settings.robotEmote == CharacterEmote.HANDSHAKE) CharacterEmote.IDLE else settings.robotEmote
            )
        }
    }

    val boardContent: @Composable (Modifier) -> Unit = { boardMod ->
        Box(
            modifier = boardMod.padding(
                horizontal = if (isFullscreenActive) 0.dp else 10.dp,
                vertical = if (isFullscreenActive) 0.dp else 2.dp
            ),
            contentAlignment = Alignment.Center
        ) {
            if (effectiveMode == RenderMode.MODE_2D) {
                ChessBoard2D(
                    state = gs,
                    selectedSquare = uiState.selectedSquare,
                    legalMoves = uiState.legalMovesForSelected,
                    theme = settings.boardTheme,
                    pieceTheme = settings.pieceTheme,
                    flipped = flipped,
                    showLegalHints = settings.showLegalHints,
                    showCoordinates = settings.showCoordinates,
                    reduceAnimations = settings.reduceAnimations,
                    viewerColor = viewerColor,
                    hintMove = uiState.hint?.move,
                    threatSquares = hangingSquares,
                    swapSource = uiState.swapFirstSquare,
                    premoveFrom = uiState.premoveFrom,
                    premoveTo = uiState.premoveTo,
                    coordinateStyle = settings.coordinateStyle,
                    pieceLabelStyle = settings.pieceLabelStyle,
                    useIndonesianNotation = settings.useIndonesianNotation,
                    onSquareTap = onSquareTap,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                val frameShape = if (isFullscreenActive) RoundedCornerShape(0.dp) else RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(frameShape)
                        .background(MaterialTheme.colorScheme.background)
                        .then(
                            if (isFullscreenActive) Modifier
                            else Modifier.border(1.dp, MaterialTheme.colorScheme.outline, frameShape)
                        )
                ) {
                    ChessBoard3D(
                        state = gs,
                        selectedSquare = uiState.selectedSquare,
                        legalMoves = uiState.legalMovesForSelected,
                        theme = settings.boardTheme,
                        pieceTheme = settings.pieceTheme,
                        tableTheme = settings.tableTheme,
                        robotSkin = settings.robotSkin,
                        showTableAndRobot = settings.show3DRobotAndTable,
                        showRobotOpponent = settings.show3DRobotAndTable && !uiState.isLocalPvp,
                        settings = effectiveBoardSettings,
                        robotSpeaking = robotSpeaking,
                        commanderSpeaking = commanderSpeaking,
                        isAiThinking = uiState.isAiThinking,
                        flipped = flipped,
                        showLegalHints = settings.showLegalHints,
                        showCoordinates = settings.showCoordinates,
                        fpsLimit = settings.fpsLimit,
                        viewerColor = viewerColor,
                        autoOrbit = false,
                        shadowsEnabled = settings.shadowsEnabled,
                        quality = settings.quality,
                        hintMove = uiState.hint?.move,
                        threatSquares = hangingSquares,
                        isLightMode = settings.isLightMode,
                        cameraController = cameraController,
                        onFallback2D = { glFallback2D = true },
                        onSquareTap = onSquareTap,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Floating animated character speech bubble (hidden cleanly in Photo Mode)
                    val bubbleMsg = speechBubbleText
                    if (bubbleMsg != null && !photoMode) {
                        Surface(
                            color = GrandmasterGlassSurface.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, GrandmasterAccent.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .align(if (speechBubbleSpeaker == SpeakerTarget.ROBOT) Alignment.TopCenter else Alignment.BottomCenter)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("speech_bubble_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (speechBubbleSpeaker == SpeakerTarget.ROBOT) Icons.Rounded.SmartToy else Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = GrandmasterAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${if (speechBubbleSpeaker == SpeakerTarget.ROBOT) "AI" else "Cmd"}: $bubbleMsg",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GrandmasterTextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    // Floating Photo Mode Controls (Save + Exit with zero clutter)
                    if (photoMode) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 24.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(GrandmasterGlassSurface.copy(alpha = 0.88f))
                                .border(1.dp, GrandmasterGlassBorder, RoundedCornerShape(24.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassIconCircleButton(
                                icon = Icons.Rounded.PhotoCamera,
                                contentDescription = if (s.isIndonesian) "Simpan Foto" else "Save Photo",
                                active = true,
                                onClick = { savePhotoSnapshot() },
                                testTag = "photo_save_button"
                            )
                            GlassIconCircleButton(
                                icon = Icons.Rounded.Close,
                                contentDescription = if (s.isIndonesian) "Keluar Mode Foto" else "Exit Photo Mode",
                                onClick = { photoMode = false },
                                testTag = "photo_exit_button"
                            )
                        }
                    } else if (isFullscreenActive) {
                        // Floating edge-to-edge fullscreen pill controls
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(GrandmasterGlassSurface.copy(alpha = 0.88f))
                                .border(1.dp, GrandmasterGlassBorder, RoundedCornerShape(22.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassIconCircleButton(
                                icon = Icons.Rounded.PhotoCamera,
                                contentDescription = if (s.isIndonesian) "Mode Foto" else "Photo Mode",
                                onClick = { photoMode = true },
                                testTag = "fs_photo_button"
                            )
                            GlassIconCircleButton(
                                icon = Icons.Rounded.AutoAwesome,
                                contentDescription = "Studio 3D",
                                onClick = { showSceneStudio = true },
                                testTag = "fs_studio_button"
                            )
                            GlassIconCircleButton(
                                icon = Icons.Rounded.Handshake,
                                contentDescription = if (s.isIndonesian) "Salaman" else "Handshake",
                                onClick = triggerHandshake,
                                testTag = "fs_handshake_button"
                            )
                            GlassIconCircleButton(
                                icon = Icons.Rounded.RecordVoiceOver,
                                contentDescription = if (s.isIndonesian) "Bicara" else "Speak",
                                onClick = { sayLine(settings.customCommanderSpeech, SpeakerTarget.COMMANDER) },
                                testTag = "fs_speak_button"
                            )
                            GlassIconCircleButton(
                                icon = Icons.Rounded.CameraAlt,
                                contentDescription = s.camera,
                                active = showCameraControls,
                                onClick = { showCameraControls = !showCameraControls },
                                testTag = "fs_camera_button"
                            )
                            GlassIconCircleButton(
                                icon = Icons.Rounded.FullscreenExit,
                                contentDescription = if (s.isIndonesian) "Keluar Layar Penuh" else "Exit Fullscreen",
                                active = true,
                                onClick = {
                                    focusMode = false
                                    onUpdateSettings { it.copy(fullscreenMode = false) }
                                },
                                testTag = "fs_exit_button"
                            )
                        }
                    }
                    if (showCameraControls && !photoMode) {
                        val solidFallback = glassConfig.reduceTransparency || glassConfig.highContrast
                        Column(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = if (isFullscreenActive) 68.dp else 10.dp, end = 10.dp, bottom = 10.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (solidFallback) MaterialTheme.colorScheme.surface else GrandmasterGlassSurface)
                                .border(1.dp, GrandmasterGlassBorder, RoundedCornerShape(14.dp))
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = { cameraController.resetCamera() },
                                    shape = RoundedCornerShape(10.dp),
                                    color = GrandmasterSurfaceSecondary,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("camera_reset_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.CenterFocusStrong,
                                            contentDescription = s.resetCamera,
                                            tint = GrandmasterAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reset", style = MaterialTheme.typography.labelMedium, color = GrandmasterTextPrimary)
                                    }
                                }
                                Surface(
                                    onClick = {
                                        val next = !uiState.topDown3D
                                        onToggleTopDown()
                                        cameraController.setTopDown(next)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (uiState.topDown3D) GrandmasterAccent.copy(alpha = 0.2f) else GrandmasterSurfaceSecondary,
                                    border = BorderStroke(
                                        1.dp,
                                        if (uiState.topDown3D) GrandmasterAccent.copy(alpha = 0.55f) else GrandmasterDivider
                                    ),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (uiState.topDown3D) "Perspektif" else "Top-Down",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GrandmasterTextPrimary
                                        )
                                    }
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf(30f, 45f, 60f, 90f).forEach { deg ->
                                    Surface(
                                        onClick = { cameraController.setPitchPreset(deg) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = GrandmasterSurfaceSecondary,
                                        border = BorderStroke(1.dp, GrandmasterDivider),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("camera_preset_${deg.toInt()}")
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${deg.toInt()}°",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GrandmasterAccent
                                            )
                                        }
                                    }
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = { cameraController.focusRobot() },
                                    shape = RoundedCornerShape(10.dp),
                                    color = GrandmasterSurfaceSecondary,
                                    border = BorderStroke(1.dp, GrandmasterDivider),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("camera_focus_robot_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.SmartToy,
                                            contentDescription = if (s.isIndonesian) "Lihat Robot AI" else "View AI Robot",
                                            tint = GrandmasterAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (s.isIndonesian) "Lihat AI" else "View AI",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GrandmasterTextPrimary
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { cameraController.focusCommander() },
                                    shape = RoundedCornerShape(10.dp),
                                    color = GrandmasterSurfaceSecondary,
                                    border = BorderStroke(1.dp, GrandmasterDivider),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("camera_focus_commander_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.Person,
                                            contentDescription = if (s.isIndonesian) "Lihat Commander" else "View Commander",
                                            tint = GrandmasterAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Cmd",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GrandmasterTextPrimary
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { cameraController.focusSide() },
                                    shape = RoundedCornerShape(10.dp),
                                    color = GrandmasterSurfaceSecondary,
                                    border = BorderStroke(1.dp, GrandmasterDivider),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("camera_focus_side_button")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (s.isIndonesian) "Samping" else "Side",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GrandmasterTextPrimary
                                        )
                                    }
                                }
                                Surface(
                                    onClick = {
                                        onUpdateSettings { it.copy(show3DRobotAndTable = !it.show3DRobotAndTable) }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (settings.show3DRobotAndTable) GrandmasterAccent.copy(alpha = 0.2f) else GrandmasterSurfaceSecondary,
                                    border = BorderStroke(
                                        1.dp,
                                        if (settings.show3DRobotAndTable) GrandmasterAccent.copy(alpha = 0.55f) else GrandmasterDivider
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("toggle_table_robot_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.TableRestaurant,
                                            contentDescription = if (s.isIndonesian) "Meja & Robot AI" else "Table & AI Robot",
                                            tint = if (settings.show3DRobotAndTable) GrandmasterAccent else GrandmasterTextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (s.isIndonesian) "Meja" else "Table",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GrandmasterTextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val controlsContent: @Composable (Modifier) -> Unit = { ctrlMod ->
        Column(modifier = ctrlMod) {
            // Optional Live Evaluation Bar (hidden in Competitive Mode)
            if (settings.showEvalBar && !settings.competitiveMode && !gs.mode.isAiVsAi) {
                LiveEvalBar(
                    evalWhiteCp = uiState.evalCentipawns,
                    flipped = flipped,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 3.dp)
                )
            }

            // Premove badge when queued
            if (uiState.premoveFrom != null) {
                val pText = if (uiState.premoveTo != null) {
                    "Premove: ${uiState.premoveFrom.toAlgebraic()} → ${uiState.premoveTo.toAlgebraic()}"
                } else {
                    "Premove: ${uiState.premoveFrom.toAlgebraic()} → ..."
                }
                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)) {
                    GlassBadge(text = pText, color = AmberWarn)
                }
            }

            // Draw offer declined notification
            uiState.drawOfferMessage?.let { msg ->
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .clickable { onDismissDrawMessage() },
                    accentBorder = true,
                    accentColor = AmberWarn,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(msg, style = MaterialTheme.typography.labelLarge, color = GrandmasterTextPrimary)
                }
            }

            // Selected Square & Friendly Piece Name Indicator (helps learn C, F, Raja/Ratu/Pion codes)
            uiState.selectedSquare?.let { selSq ->
                val selPiece = gs.pieceAt(selSq)
                if (selPiece != null) {
                    val info = ChessNotationFormatter.describeSquareAndPiece(
                        selSq,
                        selPiece,
                        s.isIndonesian,
                        settings.useIndonesianNotation
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassBadge(text = info, color = GrandmasterAccent)
                        Text(
                            text = if (settings.useIndonesianNotation) "ID: R/M/B/G/K" else "EN: K/Q/R/B/N",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Coach Hint Banner (only when requested)
            uiState.hint?.let { hint ->
                val displaySan = ChessNotationFormatter.formatSan(hint.san, settings.useIndonesianNotation)
                val readable = ChessNotationFormatter.describeMoveReadable(
                    hint.move,
                    gs.pieceAt(hint.move.from)?.type,
                    hint.san,
                    s.isIndonesian
                )
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    accentBorder = true,
                    accentColor = GrandmasterAccent,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = GrandmasterAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${s.coachAdvice}: $displaySan  •  $readable",
                                style = MaterialTheme.typography.labelLarge,
                                color = GrandmasterAccent
                            )
                            Text(
                                text = if (s.isIndonesian) hint.reasonId else hint.reasonEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2
                            )
                        }
                        if (!isCompetitive && settings.onlineCoachEnabled) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                onClick = {
                                    showOnlineCoachModal = true
                                    onAskOnlineCoach(null)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = GrandmasterAccent.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, GrandmasterAccent.copy(alpha = 0.55f)),
                                modifier = Modifier.height(48.dp).testTag("match_ask_ai_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GrandmasterAccent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (s.isIndonesian) "Tanya AI" else "Ask AI",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GrandmasterAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Variant-specific controls
            if (gs.mode == GameMode.BZONE_POWER && !gs.status.isTerminal) {
                val isW = gs.sideToMove == PieceColor.WHITE
                val swapCh = if (isW) gs.whiteSwapCharges else gs.blackSwapCharges
                val swapCd = if (isW) gs.whiteSwapCooldown else gs.blackSwapCooldown
                val shieldCh = if (isW) gs.whiteShieldCharges else gs.blackShieldCharges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassButton(
                        text = "${s.powerSwap} ($swapCh)${if (swapCd > 0) " CD:$swapCd" else ""}",
                        icon = Icons.Rounded.SwapHoriz,
                        primary = uiState.swapModeActive,
                        enabled = swapCh > 0 && swapCd == 0,
                        onClick = onToggleSwapPower,
                        height = 48.dp,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = "${s.powerShield} ($shieldCh)",
                        icon = Icons.Rounded.Shield,
                        primary = false,
                        enabled = shieldCh > 0,
                        onClick = onActivateShield,
                        height = 48.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (gs.mode == GameMode.CRAZYHOUSE && !gs.status.isTerminal) {
                val pocket = if (gs.sideToMove == PieceColor.WHITE) gs.whitePocket else gs.blackPocket
                if (pocket.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${s.dropPiece}:", style = MaterialTheme.typography.labelMedium, color = GrandmasterAccent)
                        pocket.distinct().forEach { pt ->
                            val count = pocket.count { it == pt }
                            val active = uiState.pendingDropPiece == pt
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (active) GrandmasterAccent.copy(alpha = 0.2f) else GrandmasterSurface)
                                    .border(1.dp, if (active) GrandmasterAccent else GrandmasterDivider, RoundedCornerShape(10.dp))
                                    .clickable { onSelectDropPiece(pt) }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${pt.symbol}×$count",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GrandmasterTextPrimary
                                )
                            }
                        }
                    }
                }
            }

            if (gs.mode.isAiVsAi) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassButton(
                        text = if (uiState.aiVsAiPaused) s.resume else s.pause,
                        icon = if (uiState.aiVsAiPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        onClick = onToggleAiVsAiPause,
                        height = 48.dp,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = if (uiState.aiVsAiDelayMs <= 300L) "2× Fast" else "1× Normal",
                        icon = Icons.Rounded.FastForward,
                        primary = false,
                        onClick = { onSetAiVsAiSpeed(if (uiState.aiVsAiDelayMs <= 300L) 850L else 250L) },
                        height = 48.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (gs.history.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tail = gs.history.takeLast(14)
                    val baseIdx = (gs.history.size - 14).coerceAtLeast(0)
                    tail.forEachIndexed { i, rec ->
                        val actualIdx = baseIdx + i
                        val numPrefix = if (actualIdx % 2 == 0) "${actualIdx / 2 + 1}." else ""
                        val formattedSan = ChessNotationFormatter.formatSan(rec.san, settings.useIndonesianNotation)
                        Text(
                            text = "$numPrefix$formattedSan",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (i == tail.lastIndex) GrandmasterAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // V6 Compact Control Panel (hides Undo & Hint in Competitive Mode)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isCompetitive) {
                    MatchControlItem(
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        label = s.undo,
                        onClick = onUndo,
                        testTag = "toolbar_undo"
                    )
                    MatchControlItem(
                        icon = Icons.Rounded.Lightbulb,
                        label = s.hint,
                        onClick = onHint,
                        testTag = "toolbar_hint"
                    )
                }
                MatchControlItem(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    label = if (s.isIndonesian) "Kamus" else "Guide",
                    onClick = { showDictionarySheet = true },
                    testTag = "toolbar_dictionary"
                )
                MatchControlItem(
                    icon = Icons.Rounded.Menu,
                    label = s.mainMenu,
                    onClick = { showMenuSheet = true },
                    testTag = "toolbar_menu"
                )
                MatchControlItem(
                    icon = Icons.Rounded.AutoAwesome,
                    label = if (s.isIndonesian) "Studio 3D" else "Studio 3D",
                    active = showSceneStudio,
                    onClick = { showSceneStudio = true },
                    testTag = "toolbar_studio_3d"
                )
                MatchControlItem(
                    icon = Icons.Rounded.Handshake,
                    label = if (s.isIndonesian) "Salaman" else "Shake",
                    onClick = triggerHandshake,
                    testTag = "toolbar_handshake"
                )
                MatchControlItem(
                    icon = Icons.Rounded.PhotoCamera,
                    label = if (s.isIndonesian) "Foto" else "Photo",
                    active = photoMode,
                    onClick = { photoMode = true },
                    testTag = "toolbar_photo_mode"
                )
                MatchControlItem(
                    icon = Icons.Rounded.CameraAlt,
                    label = s.camera,
                    active = showCameraControls && effectiveMode == RenderMode.MODE_3D,
                    onClick = {
                        if (effectiveMode == RenderMode.MODE_3D) {
                            showCameraControls = !showCameraControls
                        } else {
                            glFallback2D = false
                            onToggleRenderMode()
                            showCameraControls = true
                        }
                    },
                    testTag = "toolbar_camera"
                )
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (isFullscreenActive) Modifier
                else Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(top = 6.dp, bottom = 10.dp)
            )
    ) {
        val isWide = maxWidth >= 600.dp || maxWidth > maxHeight
        val isShortPortrait = !isWide && maxHeight < 680.dp

        val headerRow: @Composable () -> Unit = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassIconCircleButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = s.mainMenu,
                    onClick = onExitMenu,
                    testTag = "match_back_button"
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (s.isIndonesian) gs.mode.titleId else gs.mode.titleEn,
                        style = MaterialTheme.typography.titleLarge,
                        color = GrandmasterTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val statusSub = when (val st = gs.status) {
                        is GameStatus.Check -> s.check
                        is GameStatus.Checkmate -> s.checkmate
                        is GameStatus.Stalemate -> s.stalemate
                        is GameStatus.Draw -> s.draw
                        is GameStatus.Resigned -> if (s.isIndonesian) "Menyerah" else "Resigned"
                        is GameStatus.VariantWin -> if (s.isIndonesian) st.reasonId else st.reasonEn
                        else -> if (uiState.isAiThinking) s.aiThinking else if (gs.sideToMove == uiState.playerSide) s.yourTurn else s.opponentTurn
                    }
                    Text(
                        text = statusSub,
                        style = MaterialTheme.typography.labelMedium,
                        color = when {
                            gs.status is GameStatus.Check || gs.status is GameStatus.Checkmate -> CrimsonCheck
                            uiState.isAiThinking -> AmberWarn
                            else -> GrandmasterTextSecondary
                        },
                        maxLines = 1
                    )
                }
                Surface(
                    onClick = {
                        if (effectiveMode == RenderMode.MODE_2D && glFallback2D) {
                            glFallback2D = false
                        }
                        onToggleRenderMode()
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = GrandmasterSurface,
                    border = BorderStroke(1.dp, GrandmasterDivider),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("toggle_2d_3d_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ViewInAr,
                            contentDescription = "Switch 2D or 3D",
                            tint = GrandmasterAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (effectiveMode == RenderMode.MODE_3D) "3D" else "2D",
                            style = MaterialTheme.typography.labelLarge,
                            color = GrandmasterTextPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                val currentOrientation = settings.orientationMode
                val orientationIcon = when (currentOrientation) {
                    ScreenOrientationMode.AUTO -> Icons.Rounded.ScreenRotation
                    ScreenOrientationMode.PORTRAIT -> Icons.Rounded.ScreenLockPortrait
                    ScreenOrientationMode.LANDSCAPE -> Icons.Rounded.ScreenLockLandscape
                }
                GlassIconCircleButton(
                    icon = orientationIcon,
                    contentDescription = if (s.isIndonesian) "Orientasi: ${currentOrientation.labelId}" else "Orientation: ${currentOrientation.labelEn}",
                    active = currentOrientation != ScreenOrientationMode.AUTO,
                    onClick = {
                        val next = when (currentOrientation) {
                            ScreenOrientationMode.AUTO -> ScreenOrientationMode.PORTRAIT
                            ScreenOrientationMode.PORTRAIT -> ScreenOrientationMode.LANDSCAPE
                            ScreenOrientationMode.LANDSCAPE -> ScreenOrientationMode.AUTO
                        }
                        onUpdateSettings { it.copy(orientationMode = next) }
                    },
                    testTag = "orientation_cycle_button"
                )
                Spacer(modifier = Modifier.width(6.dp))
                val isFullscreenActive = focusMode || settings.fullscreenMode
                GlassIconCircleButton(
                    icon = if (isFullscreenActive) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                    contentDescription = if (s.isIndonesian) "Mode Layar Penuh" else "Fullscreen Mode",
                    active = isFullscreenActive,
                    onClick = {
                        val nextFull = !isFullscreenActive
                        focusMode = nextFull
                        onUpdateSettings { it.copy(fullscreenMode = nextFull) }
                    },
                    testTag = "focus_mode_button"
                )
            }
        }

        if (isFullscreenActive) {
            // True 100% full-bleed edge-to-edge canvas covering side edges & cutouts
            boardContent(Modifier.fillMaxSize())
        } else if (isWide) {
            // Canonical Two-Column Tablet / Landscape Layout
            Row(modifier = Modifier.fillMaxSize()) {
                boardContent(
                    Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                )
                Column(
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        headerRow()
                        PlayerInfoStrip(
                            name = if (flipped) bottomName else oppName,
                            colorSide = if (flipped) PieceColor.WHITE else PieceColor.BLACK,
                            isActive = gs.sideToMove == (if (flipped) PieceColor.WHITE else PieceColor.BLACK) && !gs.status.isTerminal,
                            isThinking = uiState.isAiThinking && gs.sideToMove == (if (flipped) PieceColor.WHITE else PieceColor.BLACK),
                            timeSec = if (uiState.hasClock) (if (flipped) uiState.whiteTimeSec else uiState.blackTimeSec) else null,
                            captured = if (flipped) gs.capturedByWhite else gs.capturedByBlack,
                            materialAdvantage = if (flipped) whiteMaterialAdv else blackMaterialAdv,
                            useIndonesianNotation = settings.useIndonesianNotation,
                            checksCount = if (gs.mode == GameMode.THREE_CHECK) (if (flipped) gs.whiteChecksGiven else gs.blackChecksGiven) else null,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                        PlayerInfoStrip(
                            name = if (flipped) oppName else bottomName,
                            colorSide = if (flipped) PieceColor.BLACK else PieceColor.WHITE,
                            isActive = gs.sideToMove == (if (flipped) PieceColor.BLACK else PieceColor.WHITE) && !gs.status.isTerminal,
                            isThinking = false,
                            timeSec = if (uiState.hasClock) (if (flipped) uiState.blackTimeSec else uiState.whiteTimeSec) else null,
                            captured = if (flipped) gs.capturedByBlack else gs.capturedByWhite,
                            materialAdvantage = if (flipped) blackMaterialAdv else whiteMaterialAdv,
                            useIndonesianNotation = settings.useIndonesianNotation,
                            checksCount = if (gs.mode == GameMode.THREE_CHECK) (if (flipped) gs.blackChecksGiven else gs.whiteChecksGiven) else null,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    controlsContent(Modifier.fillMaxWidth())
                }
            }
        } else {
            // Compact Phone Vertical Layout (scrolls safely on short screens!)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (isShortPortrait) Modifier.verticalScroll(rememberScrollState()) else Modifier),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                headerRow()
                if (!focusMode) {
                    PlayerInfoStrip(
                        name = if (flipped) bottomName else oppName,
                        colorSide = if (flipped) PieceColor.WHITE else PieceColor.BLACK,
                        isActive = gs.sideToMove == (if (flipped) PieceColor.WHITE else PieceColor.BLACK) && !gs.status.isTerminal,
                        isThinking = uiState.isAiThinking && gs.sideToMove == (if (flipped) PieceColor.WHITE else PieceColor.BLACK),
                        timeSec = if (uiState.hasClock) (if (flipped) uiState.whiteTimeSec else uiState.blackTimeSec) else null,
                        captured = if (flipped) gs.capturedByWhite else gs.capturedByBlack,
                        materialAdvantage = if (flipped) whiteMaterialAdv else blackMaterialAdv,
                        useIndonesianNotation = settings.useIndonesianNotation,
                        checksCount = if (gs.mode == GameMode.THREE_CHECK) (if (flipped) gs.whiteChecksGiven else gs.blackChecksGiven) else null,
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                            .graphicsLayer {
                                rotationZ = if (uiState.isLocalPvp && settings.tabletopMode) 180f else 0f
                            }
                    )
                }
                boardContent(
                    if (isShortPortrait) {
                        Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = true)
                    }
                )
                if (!focusMode) {
                    PlayerInfoStrip(
                        name = if (flipped) oppName else bottomName,
                        colorSide = if (flipped) PieceColor.BLACK else PieceColor.WHITE,
                        isActive = gs.sideToMove == (if (flipped) PieceColor.BLACK else PieceColor.WHITE) && !gs.status.isTerminal,
                        isThinking = false,
                        timeSec = if (uiState.hasClock) (if (flipped) uiState.blackTimeSec else uiState.whiteTimeSec) else null,
                        captured = if (flipped) gs.capturedByBlack else gs.capturedByWhite,
                        materialAdvantage = if (flipped) blackMaterialAdv else whiteMaterialAdv,
                        useIndonesianNotation = settings.useIndonesianNotation,
                        checksCount = if (gs.mode == GameMode.THREE_CHECK) (if (flipped) gs.blackChecksGiven else gs.whiteChecksGiven) else null,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                    )
                }
                controlsContent(Modifier.fillMaxWidth())
            }
        }
    }

    if (showOnlineCoachModal) {
        GlassModal(onDismiss = {
            showOnlineCoachModal = false
            onResetOnlineCoach()
        }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GrandmasterAccent, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (s.isIndonesian) "Pelatih AI Online (Gemini)" else "Online AI Coach (Gemini)",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                GlassIconCircleButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = s.cancel,
                    onClick = {
                        showOnlineCoachModal = false
                        onResetOnlineCoach()
                    }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            when (val st = onlineCoachState) {
                is OnlineCoachUiState.Loading -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = GrandmasterAccent, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            if (s.isIndonesian) "Menghubungkan ke Pelatih AI..." else "Connecting to AI Coach...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                is OnlineCoachUiState.Streaming -> {
                    Text(
                        text = st.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    )
                }
                is OnlineCoachUiState.Success -> {
                    Text(
                        text = st.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    )
                }
                is OnlineCoachUiState.Error -> {
                    Text(text = st.message, style = MaterialTheme.typography.bodyMedium, color = CrimsonCheck)
                    Spacer(modifier = Modifier.height(10.dp))
                    LiquidGlassButton(
                        text = if (s.isIndonesian) "Coba Lagi" else "Retry",
                        onClick = { onAskOnlineCoach(null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                is OnlineCoachUiState.Idle -> {
                    LiquidGlassButton(
                        text = if (s.isIndonesian) "Jelaskan Posisi Ini" else "Explain Position",
                        icon = Icons.Rounded.AutoAwesome,
                        onClick = { onAskOnlineCoach(null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    // Match Menu Sheet (Redo, Analysis, Skins, Rules, Restart, Pause, Exit)
    if (showMenuSheet) {
        GlassBottomSheet(onDismiss = { showMenuSheet = false }) {
            Text(
                text = if (s.isIndonesian) gs.mode.titleId else gs.mode.titleEn,
                style = MaterialTheme.typography.headlineMedium,
                color = GrandmasterTextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = GrandmasterDivider)
            Spacer(modifier = Modifier.height(8.dp))
            SheetMenuRow(Icons.Rounded.History, s.moveHistory) {
                showMenuSheet = false; showHistorySheet = true
            }
            SheetMenuRow(Icons.AutoMirrored.Rounded.Redo, if (s.isIndonesian) "Ulangi Langkah (Redo)" else "Redo Move") {
                showMenuSheet = false; onRedo()
            }
            SheetMenuRow(Icons.Rounded.Analytics, s.analysis) {
                showMenuSheet = false; onAnalysis()
            }
            SheetMenuRow(Icons.Rounded.Palette, if (s.isIndonesian) "Material & Model Bidak" else "Board & Piece Skins") {
                showMenuSheet = false; showSkinPicker = true
            }
            SheetMenuRow(Icons.AutoMirrored.Rounded.MenuBook, if (s.isIndonesian) "Kamus Catur & Kode Notasi" else "Chess Dictionary & Notation") {
                showMenuSheet = false; showDictionarySheet = true
            }
            SheetMenuRow(
                if (settings.audioMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                if (settings.audioMuted) {
                    if (s.isIndonesian) "Aktifkan Suara" else "Unmute Audio"
                } else {
                    if (s.isIndonesian) "Bisukan Suara" else "Mute Audio"
                }
            ) {
                onToggleMute()
            }
            SheetMenuRow(
                Icons.Rounded.Info,
                if (s.isIndonesian) "Koordinat Papan: ${if (settings.showCoordinates) "Aktif" else "Mati"}" else "Board Coordinates: ${if (settings.showCoordinates) "On" else "Off"}"
            ) {
                onToggleCoordinates()
            }
            if (!gs.status.isTerminal && !gs.mode.isAiVsAi) {
                SheetMenuRow(
                    Icons.Rounded.Save,
                    if (s.isIndonesian) "Simpan ke Slot" else "Save to Slot"
                ) {
                    showMenuSheet = false; showSaveSlotSheet = true
                }
            }
            SheetMenuRow(Icons.Rounded.Info, s.rulesInfo) {
                showMenuSheet = false; onToggleRules(true)
            }
            SheetMenuRow(Icons.Rounded.Pause, s.pause) {
                showMenuSheet = false; onPause()
            }
            SheetMenuRow(Icons.Rounded.Refresh, s.restart) {
                showMenuSheet = false; onRestart()
            }
            if (claimableDrawReason != null && !gs.status.isTerminal) {
                SheetMenuRow(
                    Icons.Rounded.Handshake,
                    if (s.isIndonesian) "Klaim Remis ($claimableDrawReason)" else "Claim Draw ($claimableDrawReason)"
                ) {
                    showMenuSheet = false; onClaimDraw()
                }
            }
            if (!gs.status.isTerminal && !gs.mode.isAiVsAi) {
                SheetMenuRow(
                    Icons.Rounded.Handshake,
                    if (s.isIndonesian) "Tawarkan Remis" else "Offer Draw"
                ) {
                    showMenuSheet = false; onOfferDraw()
                }
                SheetMenuRow(
                    Icons.Rounded.Flag,
                    if (s.isIndonesian) "Menyerah" else "Resign"
                ) {
                    showMenuSheet = false; showResignConfirm = true
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = GrandmasterDivider)
            Spacer(modifier = Modifier.height(8.dp))
            SheetMenuRow(Icons.Rounded.Home, s.saveExit) {
                showMenuSheet = false; onExitMenu()
            }
        }
    }

    // Move History Sheet
    if (showHistorySheet) {
        GlassBottomSheet(onDismiss = { showHistorySheet = false }) {
            Text(
                text = "${s.moveHistory} (${gs.history.size})",
                style = MaterialTheme.typography.headlineMedium,
                color = GrandmasterTextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (gs.history.isEmpty()) {
                Text(
                    text = if (s.isIndonesian) "Belum ada langkah dimainkan." else "No moves played yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GrandmasterTextSecondary
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    gs.history.chunked(2).forEachIndexed { idx, pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (idx % 2 == 0) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.background)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("${idx + 1}.", style = MaterialTheme.typography.labelLarge, color = GrandmasterAccent, modifier = Modifier.width(34.dp))
                            Text(
                                pair.getOrNull(0)?.san?.let { ChessNotationFormatter.formatSan(it, settings.useIndonesianNotation) } ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                pair.getOrNull(1)?.san?.let { ChessNotationFormatter.formatSan(it, settings.useIndonesianNotation) } ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LiquidGlassButton(
                text = if (s.isIndonesian) "Tutup" else "Close",
                primary = false,
                onClick = { showHistorySheet = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    // Save to Slot Sheet (3 local slots)
    if (showSaveSlotSheet) {
        GlassBottomSheet(onDismiss = { showSaveSlotSheet = false }) {
            Text(
                text = if (s.isIndonesian) "Simpan ke Slot Lokal" else "Save to Local Slot",
                style = MaterialTheme.typography.headlineMedium,
                color = GrandmasterTextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            (1..3).forEach { slotId ->
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Simpan di Slot $slotId" else "Save to Slot $slotId",
                    icon = Icons.Rounded.Save,
                    primary = slotId == 1,
                    onClick = {
                        onSaveToSlot(slotId)
                        showSaveSlotSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Resign Confirmation Modal
    if (showResignConfirm) {
        GlassModal(onDismiss = { showResignConfirm = false }) {
            Text(
                if (s.isIndonesian) "Yakin ingin menyerah?" else "Are you sure you want to resign?",
                style = MaterialTheme.typography.headlineMedium,
                color = GrandmasterTextPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassButton(
                    s.cancel,
                    onClick = { showResignConfirm = false },
                    primary = false,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    if (s.isIndonesian) "Menyerah" else "Resign",
                    accentColor = CrimsonCheck,
                    onClick = {
                        showResignConfirm = false
                        onResign()
                    },
                    testTag = "confirm_resign_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // Pawn Promotion Picker
    uiState.pendingPromotion?.let { promos ->
        GlassModal(onDismiss = onDismissPromotion) {
            Text(s.promotePawn, style = MaterialTheme.typography.headlineMedium, color = GrandmasterTextPrimary)
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                promos.take(4).forEach { move ->
                    val pt = move.promotion ?: PieceType.QUEEN
                    val promoCode = if (settings.useIndonesianNotation) ChessNotationFormatter.codeId(pt) else ChessNotationFormatter.codeEn(pt)
                    val promoLabel = "$promoCode\n${ChessNotationFormatter.shortNameId(pt)}"
                    LiquidGlassButton(
                        text = promoLabel,
                        onClick = { onSelectPromotion(move) },
                        primary = pt == PieceType.QUEEN,
                        height = 56.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    // Pause Modal
    if (uiState.isPaused) {
        GlassModal(onDismiss = onPause) {
            Text(s.paused, style = MaterialTheme.typography.headlineLarge, color = GrandmasterTextPrimary)
            Spacer(modifier = Modifier.height(16.dp))
            LiquidGlassButton(s.resume, onClick = onPause, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassButton(s.restart, onClick = { onPause(); onRestart() }, primary = false, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassButton(s.saveExit, onClick = onExitMenu, primary = false, modifier = Modifier.fillMaxWidth())
        }
    }

    // Live Skin & Venue Picker Sheet
    if (showSkinPicker) {
        SkinPickerSheet(
            boardTheme = settings.boardTheme,
            pieceTheme = settings.pieceTheme,
            tableTheme = settings.tableTheme,
            robotSkin = settings.robotSkin,
            commanderSkin = settings.commanderSkin,
            stageEnvironment = settings.stageEnvironment,
            onSelectBoardTheme = onSelectBoardTheme,
            onSelectPieceTheme = onSelectPieceTheme,
            onSelectTableTheme = { t -> onUpdateSettings { it.copy(tableTheme = t) } },
            onSelectRobotSkin = { r -> onUpdateSettings { it.copy(robotSkin = r) } },
            onSelectCommanderSkin = { c -> onUpdateSettings { it.copy(commanderSkin = c) } },
            onSelectEnvironment = { e -> onUpdateSettings { it.copy(stageEnvironment = e) } },
            onDismiss = { showSkinPicker = false }
        )
    }

    // V10.0 3D Scene Studio Sheet (16 Venues, Weather, Time of Day, Indo/Anime Skins, Accessories, 16 Emotes, Props, Crowd & Commentator)
    if (showSceneStudio) {
        SceneStudioSheet(
            settings = settings,
            onUpdateSettings = onUpdateSettings,
            onTriggerHandshake = triggerHandshake,
            onSpeak = { text, target -> sayLine(text, target) },
            onStopSpeech = {
                speaker.stop()
                speechBubbleText = null
            },
            ttsAvailable = speaker.isAvailable(),
            ttsUnavailableReason = speaker.unavailableReason,
            onDismiss = { showSceneStudio = false }
        )
    }

    // V6 Chess Dictionary & Notation Sheet
    if (showDictionarySheet) {
        ChessDictionarySheet(
            settings = settings,
            onUpdateSettings = onUpdateSettings,
            onDismiss = { showDictionarySheet = false }
        )
    }

    // Rules Sheet
    if (uiState.showRulesSheet) {
        GlassBottomSheet(onDismiss = { onToggleRules(false) }) {
            Text(
                if (s.isIndonesian) gs.mode.titleId else gs.mode.titleEn,
                style = MaterialTheme.typography.headlineLarge,
                color = GrandmasterTextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                if (s.isIndonesian) gs.mode.rulesId else gs.mode.rulesEn,
                style = MaterialTheme.typography.bodyLarge,
                color = GrandmasterTextSecondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            LiquidGlassButton("OK", onClick = { onToggleRules(false) }, modifier = Modifier.fillMaxWidth())
        }
    }

    // Clear, simple Match Result Modal
    if (uiState.showSummary && gs.status.isTerminal) {
        val isWin = when (val st = gs.status) {
            is GameStatus.Checkmate -> st.winner == uiState.playerSide
            is GameStatus.VariantWin -> st.winner == uiState.playerSide
            is GameStatus.Timeout -> st.winner == uiState.playerSide
            is GameStatus.Resigned -> st.winner == uiState.playerSide
            else -> false
        }
        val isDraw = gs.status is GameStatus.Draw || gs.status is GameStatus.Stalemate
        val headline = when {
            isDraw -> s.draw
            isWin -> s.victory
            else -> s.defeat
        }
        val accent = if (isDraw) AmberWarn else if (isWin) EmeraldWin else CrimsonCheck

        GlassModal(onDismiss = {}) {
            Text(headline, style = MaterialTheme.typography.displayMedium, color = accent)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = when (val st = gs.status) {
                    is GameStatus.Checkmate -> s.checkmate
                    is GameStatus.Stalemate -> s.stalemate
                    is GameStatus.VariantWin -> if (s.isIndonesian) st.reasonId else st.reasonEn
                    is GameStatus.Draw -> st.reason
                    is GameStatus.Timeout -> if (s.isIndonesian) "Waktu habis." else "Time expired."
                    else -> s.matchSummary
                },
                style = MaterialTheme.typography.bodyLarge,
                color = GrandmasterTextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            val eloTxt = uiState.lastEloDelta?.let { d ->
                "  •  Elo ${if (d >= 0) "+$d" else "$d"}"
            } ?: ""
            GlassBadge("+${uiState.lastXpEarned} XP  •  ${gs.history.size} langkah$eloTxt", color = GrandmasterAccent)
            Spacer(modifier = Modifier.height(18.dp))
            if (isWin && (gs.mode == GameMode.BOSS_RUSH || gs.mode == GameMode.SURVIVAL)) {
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Tahap Berikutnya" else "Next Stage",
                    onClick = onAdvanceStage,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            LiquidGlassButton(
                s.reviewMatch,
                icon = Icons.Rounded.Analytics,
                onClick = onAnalysis,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassButton(s.restart, onClick = onRestart, primary = false, modifier = Modifier.weight(1f))
                LiquidGlassButton(s.mainMenu, onClick = onExitMenu, primary = false, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PlayerInfoStrip(
    name: String,
    colorSide: PieceColor,
    isActive: Boolean,
    isThinking: Boolean,
    timeSec: Int?,
    captured: List<PieceType>,
    materialAdvantage: Int = 0,
    useIndonesianNotation: Boolean = false,
    checksCount: Int?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface)
            .border(
                1.dp,
                if (isActive) GrandmasterAccent.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline,
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(if (colorSide == PieceColor.WHITE) Color(0xFFF4F6FA) else Color(0xFF1D1C18))
                .border(1.dp, if (colorSide == PieceColor.WHITE) MaterialTheme.colorScheme.outline else GrandmasterAccent.copy(alpha = 0.6f), CircleShape)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (materialAdvantage > 0) {
                    Spacer(modifier = Modifier.width(6.dp))
                    GlassBadge("+$materialAdvantage", color = EmeraldWin)
                }
                if (isThinking) {
                    Spacer(modifier = Modifier.width(8.dp))
                    CircularProgressIndicator(
                        color = GrandmasterAccent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            if (captured.isNotEmpty()) {
                val capText = captured.takeLast(8).joinToString(" ") {
                    if (useIndonesianNotation) ChessNotationFormatter.codeId(it) else ChessNotationFormatter.codeEn(it)
                }
                Text(
                    text = capText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
        if (checksCount != null) {
            GlassBadge("$checksCount/3", color = AmberWarn)
            Spacer(modifier = Modifier.width(8.dp))
        }
        // Clock shown STRICTLY when the mode uses a time limit
        if (timeSec != null) {
            val mins = timeSec / 60
            val secs = timeSec % 60
            val critical = timeSec in 1..10
            val urgent = timeSec < 20
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        when {
                            critical -> CrimsonCheck.copy(alpha = 0.28f)
                            urgent -> CrimsonCheck.copy(alpha = 0.16f)
                            else -> MaterialTheme.colorScheme.background
                        }
                    )
                    .border(
                        if (critical) 1.5.dp else 1.dp,
                        if (urgent) CrimsonCheck else MaterialTheme.colorScheme.outline,
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "%02d:%02d".format(mins, secs),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (critical) FontWeight.ExtraBold else FontWeight.SemiBold
                    ),
                    color = if (urgent) CrimsonCheck else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun MatchControlItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    active: Boolean = false
) {
    Column(
        modifier = Modifier
            .size(width = 66.dp, height = 50.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) GrandmasterAccent.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (active) GrandmasterAccent else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) GrandmasterAccent else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SheetMenuRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = GrandmasterAccent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun LiveEvalBar(
    evalWhiteCp: Int,
    flipped: Boolean,
    modifier: Modifier = Modifier
) {
    val clamped = evalWhiteCp.coerceIn(-900, 900)
    val whiteFraction = ((clamped + 900f) / 1800f).coerceIn(0.05f, 0.95f)
    val leftFraction = if (flipped) (1f - whiteFraction) else whiteFraction
    val label = when {
        evalWhiteCp >= 40000 -> "M+"
        evalWhiteCp <= -40000 -> "M-"
        else -> "%+.1f".format(evalWhiteCp / 100f)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (flipped) GrandmasterTextPrimary else Color(0xFF2E2C27))
                .border(0.5.dp, GrandmasterDivider, RoundedCornerShape(3.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(leftFraction)
                    .background(if (flipped) Color(0xFF2E2C27) else GrandmasterTextPrimary)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = GrandmasterAccent,
            maxLines = 1
        )
    }
}
