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
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ViewInAr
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
    onDismissDrawMessage: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val glassConfig = LocalGlassConfig.current
    val gs = uiState.gameState
    var showSkinPicker by remember { mutableStateOf(false) }
    var showMenuSheet by remember { mutableStateOf(false) }
    var showResignConfirm by remember { mutableStateOf(false) }
    var showCameraControls by remember { mutableStateOf(false) }
    var glFallback2D by remember { mutableStateOf(false) }

    val effectiveMode = if (glFallback2D) RenderMode.MODE_2D else uiState.renderMode
    val flipped = if (gs.mode.isLocalPvp && settings.autoRotateBoard) {
        gs.sideToMove == PieceColor.BLACK
    } else {
        uiState.playerSide == PieceColor.BLACK
    }
    val viewerColor = if (gs.mode.isLocalPvp) gs.sideToMove else uiState.playerSide
    val cameraController = remember { Camera3DController() }

    val oppName = when {
        gs.mode.isLocalPvp -> if (s.isIndonesian) "Pemain 2" else "Player 2"
        gs.mode.isAiVsAi -> "AI Engine B"
        gs.mode == GameMode.BOSS_RUSH -> BOSS_ROSTER.firstOrNull { it.stage == gs.bossStage }?.name ?: "Boss"
        gs.mode == GameMode.SURVIVAL -> "Wave ${gs.survivalWave} AI"
        else -> "AI (${uiState.aiDifficulty.title})"
    }
    val bottomName = if (gs.mode.isAiVsAi) "AI Engine A" else playerName

    val boardContent: @Composable (Modifier) -> Unit = { boardMod ->
        Box(
            modifier = boardMod.padding(horizontal = 10.dp, vertical = 2.dp),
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
                    viewerColor = viewerColor,
                    hintMove = uiState.hint?.move,
                    swapSource = uiState.swapFirstSquare,
                    premoveFrom = uiState.premoveFrom,
                    premoveTo = uiState.premoveTo,
                    onSquareTap = onSquareTap,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(GrandmasterBg)
                        .border(1.dp, GrandmasterDivider, RoundedCornerShape(16.dp))
                ) {
                    ChessBoard3D(
                        state = gs,
                        selectedSquare = uiState.selectedSquare,
                        legalMoves = uiState.legalMovesForSelected,
                        theme = settings.boardTheme,
                        pieceTheme = settings.pieceTheme,
                        flipped = flipped,
                        showLegalHints = settings.showLegalHints,
                        viewerColor = viewerColor,
                        autoOrbit = false,
                        shadowsEnabled = settings.shadowsEnabled,
                        quality = settings.quality,
                        cameraController = cameraController,
                        onFallback2D = { glFallback2D = true },
                        onSquareTap = onSquareTap,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (showCameraControls) {
                        val solidFallback = glassConfig.reduceTransparency || glassConfig.highContrast
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (solidFallback) GrandmasterSurface else GrandmasterGlassSurface)
                                .border(1.dp, GrandmasterGlassBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { cameraController.resetCamera() },
                                shape = RoundedCornerShape(10.dp),
                                color = GrandmasterSurfaceSecondary,
                                modifier = Modifier.height(48.dp)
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
                    }
                }
            }
        }
    }

    val controlsContent: @Composable (Modifier) -> Unit = { ctrlMod ->
        Column(modifier = ctrlMod) {
            // Optional Live Evaluation Bar
            if (settings.showEvalBar && !gs.mode.isAiVsAi) {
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

            // Coach Hint Banner (only when requested)
            uiState.hint?.let { hint ->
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
                                text = "${s.coachAdvice}: ${hint.san}",
                                style = MaterialTheme.typography.labelLarge,
                                color = GrandmasterAccent
                            )
                            Text(
                                text = if (s.isIndonesian) hint.reasonId else hint.reasonEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = GrandmasterTextPrimary,
                                maxLines = 2
                            )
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
                        Text(
                            text = "$numPrefix${rec.san}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (i == tail.lastIndex) GrandmasterAccent else GrandmasterTextSecondary
                        )
                    }
                }
            }

            // V3 Compact Control Panel: Undo, Hint, Menu, Camera
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GrandmasterSurface)
                    .border(1.dp, GrandmasterDivider, RoundedCornerShape(14.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                MatchControlItem(
                    icon = Icons.Rounded.Menu,
                    label = s.mainMenu,
                    onClick = { showMenuSheet = true },
                    testTag = "toolbar_menu"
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
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(top = 6.dp, bottom = 10.dp)
    ) {
        val isWide = maxWidth >= 700.dp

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
            }
        }

        if (isWide) {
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
                            checksCount = if (gs.mode == GameMode.THREE_CHECK) (if (flipped) gs.blackChecksGiven else gs.whiteChecksGiven) else null,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    controlsContent(Modifier.fillMaxWidth())
                }
            }
        } else {
            // Compact Phone Vertical Layout
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                headerRow()
                PlayerInfoStrip(
                    name = if (flipped) bottomName else oppName,
                    colorSide = if (flipped) PieceColor.WHITE else PieceColor.BLACK,
                    isActive = gs.sideToMove == (if (flipped) PieceColor.WHITE else PieceColor.BLACK) && !gs.status.isTerminal,
                    isThinking = uiState.isAiThinking && gs.sideToMove == (if (flipped) PieceColor.WHITE else PieceColor.BLACK),
                    timeSec = if (uiState.hasClock) (if (flipped) uiState.whiteTimeSec else uiState.blackTimeSec) else null,
                    captured = if (flipped) gs.capturedByWhite else gs.capturedByBlack,
                    checksCount = if (gs.mode == GameMode.THREE_CHECK) (if (flipped) gs.whiteChecksGiven else gs.blackChecksGiven) else null,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
                boardContent(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = true)
                )
                PlayerInfoStrip(
                    name = if (flipped) oppName else bottomName,
                    colorSide = if (flipped) PieceColor.BLACK else PieceColor.WHITE,
                    isActive = gs.sideToMove == (if (flipped) PieceColor.BLACK else PieceColor.WHITE) && !gs.status.isTerminal,
                    isThinking = false,
                    timeSec = if (uiState.hasClock) (if (flipped) uiState.blackTimeSec else uiState.whiteTimeSec) else null,
                    captured = if (flipped) gs.capturedByBlack else gs.capturedByWhite,
                    checksCount = if (gs.mode == GameMode.THREE_CHECK) (if (flipped) gs.blackChecksGiven else gs.whiteChecksGiven) else null,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
                controlsContent(Modifier.fillMaxWidth())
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
            SheetMenuRow(Icons.AutoMirrored.Rounded.Redo, if (s.isIndonesian) "Ulangi Langkah (Redo)" else "Redo Move") {
                showMenuSheet = false; onRedo()
            }
            SheetMenuRow(Icons.Rounded.Analytics, s.analysis) {
                showMenuSheet = false; onAnalysis()
            }
            SheetMenuRow(Icons.Rounded.Palette, if (s.isIndonesian) "Material & Model Bidak" else "Board & Piece Skins") {
                showMenuSheet = false; showSkinPicker = true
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
                    LiquidGlassButton(
                        text = pt.symbol.toString(),
                        onClick = { onSelectPromotion(move) },
                        primary = pt == PieceType.QUEEN,
                        height = 52.dp,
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

    // Live Skin Picker Sheet
    if (showSkinPicker) {
        SkinPickerSheet(
            boardTheme = settings.boardTheme,
            pieceTheme = settings.pieceTheme,
            onSelectBoardTheme = onSelectBoardTheme,
            onSelectPieceTheme = onSelectPieceTheme,
            onDismiss = { showSkinPicker = false }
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
    checksCount: Int?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) GrandmasterSurfaceSecondary else GrandmasterSurface)
            .border(
                1.dp,
                if (isActive) GrandmasterAccent.copy(alpha = 0.55f) else GrandmasterDivider,
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(if (colorSide == PieceColor.WHITE) GrandmasterTextPrimary else Color(0xFF1D1C18))
                .border(1.dp, if (colorSide == PieceColor.WHITE) GrandmasterDivider else GrandmasterAccent.copy(alpha = 0.6f), CircleShape)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = GrandmasterTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
                Text(
                    text = captured.takeLast(8).joinToString(" ") { it.symbol.toString() },
                    style = MaterialTheme.typography.labelSmall,
                    color = GrandmasterTextSecondary,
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
            val urgent = timeSec < 20
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (urgent) CrimsonCheck.copy(alpha = 0.18f) else GrandmasterBg)
                    .border(1.dp, if (urgent) CrimsonCheck else GrandmasterDivider, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "%02d:%02d".format(mins, secs),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (urgent) CrimsonCheck else GrandmasterTextPrimary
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
            .size(width = 74.dp, height = 50.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) GrandmasterAccent.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (active) GrandmasterAccent else GrandmasterTextPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) GrandmasterAccent else GrandmasterTextSecondary,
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
        Text(label, style = MaterialTheme.typography.bodyLarge, color = GrandmasterTextPrimary)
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
