package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.components.SkinPickerSheet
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
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftSilver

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
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val gs = uiState.gameState
    var showSkinPicker by remember { mutableStateOf(false) }
    val flipped = if (gs.mode.isLocalPvp && settings.autoRotateBoard) {
        gs.sideToMove == PieceColor.BLACK
    } else {
        uiState.playerSide == PieceColor.BLACK
    }
    val viewerColor = if (gs.mode.isLocalPvp) gs.sideToMove else uiState.playerSide
    val cameraController = remember { Camera3DController() }

    val oppName = when {
        gs.mode.isLocalPvp -> "Player 2"
        gs.mode.isAiVsAi -> "AI Engine B"
        gs.mode == GameMode.BOSS_RUSH -> BOSS_ROSTER.firstOrNull { it.stage == gs.bossStage }?.name ?: "Boss"
        gs.mode == GameMode.SURVIVAL -> "Wave ${gs.survivalWave} AI"
        else -> "BZONE AI (${uiState.aiDifficulty.title})"
    }
    val bottomName = if (gs.mode.isAiVsAi) "AI Engine A" else playerName

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(top = 6.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header Bar with Mode Title, 2D/3D Switch & Rules Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconCircleButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = s.mainMenu,
                onClick = onExitMenu,
                testTag = "match_back_button"
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (s.isIndonesian) gs.mode.titleId else gs.mode.titleEn,
                    style = MaterialTheme.typography.titleLarge,
                    color = PearlWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val statusSub = when (val st = gs.status) {
                    is GameStatus.Check -> s.check
                    is GameStatus.Checkmate -> s.checkmate
                    is GameStatus.Stalemate -> s.stalemate
                    is GameStatus.Draw -> s.draw
                    is GameStatus.VariantWin -> if (s.isIndonesian) st.reasonId else st.reasonEn
                    else -> if (uiState.isAiThinking) s.aiThinking else if (gs.sideToMove == uiState.playerSide) s.yourTurn else s.opponentTurn
                }
                Text(
                    text = statusSub,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (gs.status is GameStatus.Check || gs.status is GameStatus.Checkmate) CrimsonCheck
                    else if (uiState.isAiThinking) AmberWarn else ElectricCyan,
                    maxLines = 1
                )
            }
            // Live 2D/3D Switcher pill
            Surface(
                onClick = onToggleRenderMode,
                shape = RoundedCornerShape(16.dp),
                color = Color(0xAA162947),
                border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.7f)),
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
                        tint = ElectricCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (uiState.renderMode == RenderMode.MODE_3D) "3D" else "2D",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = PearlWhite
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            GlassIconCircleButton(
                icon = Icons.Rounded.Palette,
                contentDescription = if (s.isIndonesian) "Pilih Skin" else "Skins",
                onClick = { showSkinPicker = true },
                testTag = "match_skin_button"
            )
            Spacer(modifier = Modifier.width(6.dp))
            GlassIconCircleButton(
                icon = Icons.Rounded.Info,
                contentDescription = s.rulesInfo,
                onClick = { onToggleRules(true) }
            )
        }

        // Top Player Card (Opponent / Black)
        PlayerInfoStrip(
            name = if (flipped) bottomName else oppName,
            colorSide = if (flipped) PieceColor.WHITE else PieceColor.BLACK,
            isActive = gs.sideToMove == (if (flipped) PieceColor.WHITE else PieceColor.BLACK) && !gs.status.isTerminal,
            isThinking = uiState.isAiThinking && gs.sideToMove == (if (flipped) PieceColor.WHITE else PieceColor.BLACK),
            timeSec = if (uiState.hasClock) (if (flipped) uiState.whiteTimeSec else uiState.blackTimeSec) else null,
            captured = if (flipped) gs.capturedByWhite else gs.capturedByBlack,
            checksCount = if (gs.mode == GameMode.THREE_CHECK) (if (flipped) gs.whiteChecksGiven else gs.blackChecksGiven) else null,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )

        // MAIN INTERACTIVE BOARD (Shared single GameState between 2D & 3D!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = true)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (uiState.renderMode == RenderMode.MODE_2D) {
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
                    onSquareTap = onSquareTap,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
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
                        cameraController = cameraController,
                        onSquareTap = onSquareTap,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Floating compact 3D camera controls
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GlassIconCircleButton(
                            icon = Icons.Rounded.CenterFocusStrong,
                            contentDescription = s.resetCamera,
                            onClick = { cameraController.resetCamera() }
                        )
                        Surface(
                            onClick = {
                                val next = !uiState.topDown3D
                                onToggleTopDown()
                                cameraController.setTopDown(next)
                            },
                            shape = CircleShape,
                            color = if (uiState.topDown3D) ElectricCyan.copy(alpha = 0.25f) else Color(0x9913223B),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderLight),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (uiState.topDown3D) "TOP" else "3D",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PearlWhite
                                )
                            }
                        }
                    }
                }
            }
        }

        // Coach Hint Banner
        uiState.hint?.let { hint ->
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                accentBorder = true,
                accentColor = EmeraldWin,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = EmeraldWin, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${s.coachAdvice}: ${hint.san}",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldWin
                        )
                        Text(
                            text = if (s.isIndonesian) hint.reasonId else hint.reasonEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PearlWhite,
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // Bottom Player Card
        PlayerInfoStrip(
            name = if (flipped) oppName else bottomName,
            colorSide = if (flipped) PieceColor.BLACK else PieceColor.WHITE,
            isActive = gs.sideToMove == (if (flipped) PieceColor.BLACK else PieceColor.WHITE) && !gs.status.isTerminal,
            isThinking = false,
            timeSec = if (uiState.hasClock) (if (flipped) uiState.blackTimeSec else uiState.whiteTimeSec) else null,
            captured = if (flipped) gs.capturedByBlack else gs.capturedByWhite,
            checksCount = if (gs.mode == GameMode.THREE_CHECK) (if (flipped) gs.blackChecksGiven else gs.whiteChecksGiven) else null,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )

        // BZONE Power Chess Ability Strip
        if (gs.mode == GameMode.BZONE_POWER && !gs.status.isTerminal) {
            val isW = gs.sideToMove == PieceColor.WHITE
            val swapCh = if (isW) gs.whiteSwapCharges else gs.blackSwapCharges
            val swapCd = if (isW) gs.whiteSwapCooldown else gs.blackSwapCooldown
            val shieldCh = if (isW) gs.whiteShieldCharges else gs.blackShieldCharges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LiquidGlassButton(
                    text = "${s.powerSwap} ($swapCh)${if (swapCd > 0) " CD:$swapCd" else ""}",
                    icon = Icons.Rounded.SwapHoriz,
                    primary = uiState.swapModeActive,
                    accentColor = RoyalViolet,
                    enabled = swapCh > 0 && swapCd == 0,
                    onClick = onToggleSwapPower,
                    height = 44.dp,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = "${s.powerShield} ($shieldCh)",
                    icon = Icons.Rounded.Shield,
                    primary = false,
                    accentColor = ElectricCyan,
                    enabled = shieldCh > 0,
                    onClick = onActivateShield,
                    height = 44.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Crazyhouse Reserve Pocket Strip
        if (gs.mode == GameMode.CRAZYHOUSE && !gs.status.isTerminal) {
            val pocket = if (gs.sideToMove == PieceColor.WHITE) gs.whitePocket else gs.blackPocket
            if (pocket.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${s.dropPiece}:", style = MaterialTheme.typography.labelMedium, color = AmberWarn)
                    pocket.distinct().forEach { pt ->
                        val count = pocket.count { it == pt }
                        val active = uiState.pendingDropPiece == pt
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) AmberWarn.copy(alpha = 0.28f) else Color(0x8813223B))
                                .border(1.dp, if (active) AmberWarn else GlassBorderLight, RoundedCornerShape(12.dp))
                                .clickable { onSelectDropPiece(pt) }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${pt.symbol}×$count",
                                style = MaterialTheme.typography.labelLarge,
                                color = PearlWhite
                            )
                        }
                    }
                }
            }
        }

        // AI vs AI playback controls
        if (gs.mode.isAiVsAi) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LiquidGlassButton(
                    text = if (uiState.aiVsAiPaused) s.resume else s.pause,
                    icon = if (uiState.aiVsAiPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    onClick = onToggleAiVsAiPause,
                    height = 44.dp,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = if (uiState.aiVsAiDelayMs <= 300L) "2× Fast" else "1× Normal",
                    icon = Icons.Rounded.FastForward,
                    primary = false,
                    onClick = { onSetAiVsAiSpeed(if (uiState.aiVsAiDelayMs <= 300L) 850L else 250L) },
                    height = 44.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Horizontal Algebraic Move Strip
        if (gs.history.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                gs.history.takeLast(14).forEachIndexed { i, rec ->
                    val actualIdx = (gs.history.size - 14).coerceAtLeast(0) + i
                    val numPrefix = if (actualIdx % 2 == 0) "${actualIdx / 2 + 1}." else ""
                    Text(
                        text = "$numPrefix${rec.san}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (i == gs.history.takeLast(14).lastIndex) ElectricCyan else SoftSilver
                    )
                }
            }
        }

        // Floating Glass Match Toolbar: Undo, Redo, Hint, Analysis, Restart, Pause, Menu
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xBB101E36))
                .border(1.dp, GlassBorderLight, RoundedCornerShape(24.dp))
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToolbarAction(Icons.AutoMirrored.Rounded.Undo, s.undo, onUndo, "toolbar_undo")
            ToolbarAction(Icons.AutoMirrored.Rounded.Redo, if (s.isIndonesian) "Ulang" else "Redo", onRedo, "toolbar_redo")
            ToolbarAction(Icons.Rounded.Lightbulb, s.hint, onHint, "toolbar_hint")
            ToolbarAction(Icons.Rounded.Analytics, s.analysis, onAnalysis, "toolbar_analysis")
            ToolbarAction(Icons.Rounded.Refresh, s.restart, onRestart, "toolbar_restart")
            ToolbarAction(Icons.Rounded.Pause, s.pause, onPause, "toolbar_pause")
            ToolbarAction(Icons.Rounded.Home, s.mainMenu, onExitMenu, "toolbar_menu")
        }
    }

    // Pawn Promotion Modal
    uiState.pendingPromotion?.let { promos ->
        GlassModal(onDismiss = onDismissPromotion) {
            Text(s.promotePawn, style = MaterialTheme.typography.headlineMedium, color = PearlWhite)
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
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    // Pause Modal
    if (uiState.isPaused) {
        GlassModal(onDismiss = onPause) {
            Text(s.paused, style = MaterialTheme.typography.headlineLarge, color = PearlWhite)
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
            Text(if (s.isIndonesian) gs.mode.titleId else gs.mode.titleEn, style = MaterialTheme.typography.headlineLarge, color = PearlWhite)
            Spacer(modifier = Modifier.height(10.dp))
            Text(if (s.isIndonesian) gs.mode.rulesId else gs.mode.rulesEn, style = MaterialTheme.typography.bodyLarge, color = SoftSilver)
            Spacer(modifier = Modifier.height(16.dp))
            LiquidGlassButton("OK", onClick = { onToggleRules(false) }, modifier = Modifier.fillMaxWidth())
        }
    }

    // Match Result Summary Modal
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
                    is GameStatus.Timeout -> if (s.isIndonesian) "Waktu habis!" else "Time expired!"
                    else -> s.matchSummary
                },
                style = MaterialTheme.typography.bodyLarge,
                color = PearlWhite
            )
            Spacer(modifier = Modifier.height(12.dp))
            GlassBadge("+${uiState.lastXpEarned} XP • ${gs.history.size} moves", color = ElectricCyan)
            Spacer(modifier = Modifier.height(18.dp))
            if (isWin && (gs.mode == GameMode.BOSS_RUSH || gs.mode == GameMode.SURVIVAL)) {
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Lanjut Tahap Berikutnya" else "Next Stage",
                    onClick = onAdvanceStage,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            LiquidGlassButton(s.reviewMatch, icon = Icons.Rounded.Analytics, onClick = onAnalysis, modifier = Modifier.fillMaxWidth())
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
            .clip(RoundedCornerShape(16.dp))
            .background(if (isActive) Color(0xAA162B4C) else Color(0x770E1B31))
            .border(
                1.dp,
                if (isActive) ElectricCyan.copy(alpha = 0.7f) else GlassBorderLight,
                RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(if (colorSide == PieceColor.WHITE) Color(0xFFF1F5F9) else Color(0xFF1E293B))
                .border(1.5.dp, if (colorSide == PieceColor.WHITE) ElectricCyan else RoyalViolet, CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = PearlWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isThinking) {
                    Spacer(modifier = Modifier.width(8.dp))
                    CircularProgressIndicator(
                        color = ElectricCyan,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            if (captured.isNotEmpty()) {
                Text(
                    text = captured.takeLast(8).joinToString(" ") { it.symbol.toString() },
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftSilver,
                    maxLines = 1
                )
            }
        }
        if (checksCount != null) {
            GlassBadge("✓ $checksCount/3", color = AmberWarn)
            Spacer(modifier = Modifier.width(8.dp))
        }
        if (timeSec != null) {
            val mins = timeSec / 60
            val secs = timeSec % 60
            val urgent = timeSec < 20
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (urgent) CrimsonCheck.copy(alpha = 0.25f) else Color(0x8808111F))
                    .border(1.dp, if (urgent) CrimsonCheck else GlassBorderLight, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "%02d:%02d".format(mins, secs),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (urgent) CrimsonCheck else PearlWhite
                )
            }
        }
    }
}

@Composable
private fun ToolbarAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = PearlWhite, modifier = Modifier.size(19.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SoftSilver,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
