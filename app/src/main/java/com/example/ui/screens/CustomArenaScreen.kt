package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.model.GameMode
import com.example.core.model.GameState
import com.example.core.model.PieceColor
import com.example.core.model.PieceType
import com.example.core.model.PlayerSettings
import com.example.core.model.Square
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.GlassSegmentedControl
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.renderer2d.ChessBoard2D
import com.example.ui.CustomArenaUiState
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SoftSilver

@Composable
fun CustomArenaScreen(
    uiState: CustomArenaUiState,
    settings: PlayerSettings,
    onSelectBrush: (PieceColor, PieceType?) -> Unit,
    onSquareTap: (Square) -> Unit,
    onClear: () -> Unit,
    onLaunch: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val brushPieces = listOf(
        PieceType.KING, PieceType.QUEEN, PieceType.ROOK,
        PieceType.BISHOP, PieceType.KNIGHT, PieceType.PAWN
    )
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        GlassNavigationBar(
            title = s.customArena,
            subtitle = if (s.isIndonesian) "Susun & validasi posisi papan" else "Build & validate board position",
            onBack = onBack,
            backIcon = Icons.AutoMirrored.Rounded.ArrowBack
        )

        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            ChessBoard2D(
                state = GameState(mode = GameMode.CUSTOM_ARENA, board = uiState.board),
                selectedSquare = null,
                legalMoves = emptyList(),
                theme = settings.boardTheme,
                pieceTheme = settings.pieceTheme,
                flipped = false,
                showLegalHints = false,
                showCoordinates = settings.showCoordinates,
                coordinateStyle = settings.coordinateStyle,
                pieceLabelStyle = settings.pieceLabelStyle,
                useIndonesianNotation = settings.useIndonesianNotation,
                onSquareTap = onSquareTap,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            GlassSegmentedControl(
                options = listOf(s.white, s.black),
                selectedIndex = if (uiState.selectedBrushColor == PieceColor.WHITE) 0 else 1,
                onSelect = { idx ->
                    onSelectBrush(if (idx == 0) PieceColor.WHITE else PieceColor.BLACK, uiState.selectedBrushType)
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                brushPieces.forEach { pt ->
                    val selected = uiState.selectedBrushType == pt
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) ElectricCyan.copy(alpha = 0.22f) else Color(0xFF171715))
                            .border(1.dp, if (selected) ElectricCyan else Color(0xFF3A3730), RoundedCornerShape(10.dp))
                            .clickable { onSelectBrush(uiState.selectedBrushColor, pt) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pt.symbol.toString(),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = PearlWhite
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (uiState.selectedBrushType == null) CrimsonCheck.copy(alpha = 0.22f) else Color(0xFF171715))
                        .border(1.dp, if (uiState.selectedBrushType == null) CrimsonCheck else Color(0xFF3A3730), RoundedCornerShape(10.dp))
                        .clickable { onSelectBrush(uiState.selectedBrushColor, null) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eraser", tint = PearlWhite)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = uiState.validationMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = if (uiState.isValid) EmeraldWin else CrimsonCheck
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidGlassButton(
                    text = "Reset",
                    onClick = onClear,
                    primary = false,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = s.validateStart,
                    icon = Icons.Rounded.PlayArrow,
                    enabled = uiState.isValid,
                    onClick = onLaunch,
                    modifier = Modifier.weight(1.6f)
                )
            }
        }
    }
}
