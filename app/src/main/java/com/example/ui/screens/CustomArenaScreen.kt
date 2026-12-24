package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.engine.FenCodec
import com.example.renderer2d.ChessBoard2D
import com.example.ui.CustomArenaUiState
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.PearlWhite

@Composable
fun CustomArenaScreen(
    uiState: CustomArenaUiState,
    settings: PlayerSettings,
    onSelectBrush: (PieceColor, PieceType?) -> Unit,
    onSetSideToMove: (PieceColor) -> Unit = {},
    onLoadFen: (String) -> Pair<Boolean, String> = { false to "" },
    onLoadPreset: (String) -> Unit = {},
    onImportPgn: (String) -> Boolean = { false },
    onSquareTap: (Square) -> Unit,
    onClear: () -> Unit,
    onLaunch: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val context = LocalContext.current
    var fenInput by remember { mutableStateOf("") }
    var pgnInput by remember { mutableStateOf("") }
    val brushPieces = listOf(
        PieceType.KING, PieceType.QUEEN, PieceType.ROOK,
        PieceType.BISHOP, PieceType.KNIGHT, PieceType.PAWN
    )
    val presets = remember {
        listOf(
            "Standar" to FenCodec.STANDARD_START_FEN,
            "K+P" to "4k3/8/4PK2/8/8/8/8/8 w - - 0 1",
            "Lucena" to "3K4/3P4/5k2/8/8/8/4r3/3R4 w - - 0 1",
            "Back-Rank" to "6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1",
            "Q vs R" to "4k3/4r3/8/8/8/8/4Q3/4K3 w - - 0 1"
        )
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        GlassNavigationBar(
            title = s.customArena,
            subtitle = if (s.isIndonesian) "Editor papan, FEN & impor PGN" else "Board editor, FEN & PGN import",
            onBack = onBack,
            backIcon = Icons.AutoMirrored.Rounded.ArrowBack
        )

        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            ChessBoard2D(
                state = GameState(mode = GameMode.CUSTOM_ARENA, board = uiState.board, sideToMove = uiState.sideToMove),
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
            Text(
                text = if (s.isIndonesian) "Giliran Jalan" else "Side to Move",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            GlassSegmentedControl(
                options = listOf(s.white, s.black),
                selectedIndex = if (uiState.sideToMove == PieceColor.WHITE) 0 else 1,
                onSelect = { idx ->
                    onSetSideToMove(if (idx == 0) PieceColor.WHITE else PieceColor.BLACK)
                },
                testTagPrefix = "custom_turn"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (s.isIndonesian) "Warna Bidak Kuas" else "Brush Piece Color",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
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
                text = if (s.isIndonesian) "Preset Cepat" else "Quick Presets",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                presets.forEach { (label, fen) ->
                    FilterChip(
                        selected = false,
                        onClick = { onLoadPreset(fen) },
                        label = { Text(label) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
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
                    testTag = "custom_launch_button",
                    modifier = Modifier.weight(1.6f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = if (s.isIndonesian) "Import / Export FEN" else "Import / Export FEN",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = fenInput,
                onValueChange = { fenInput = it },
                placeholder = { Text("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("custom_fen_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Muat FEN" else "Load FEN",
                    icon = Icons.Rounded.Upload,
                    primary = false,
                    onClick = {
                        val (ok, msg) = onLoadFen(fenInput)
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        if (ok) fenInput = ""
                    },
                    testTag = "custom_load_fen_button",
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Salin FEN" else "Copy FEN",
                    icon = Icons.Rounded.ContentCopy,
                    primary = false,
                    onClick = {
                        val fen = FenCodec.toFen(GameState(board = uiState.board, sideToMove = uiState.sideToMove))
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("BZONE FEN", fen))
                        Toast.makeText(context, if (s.isIndonesian) "FEN disalin" else "FEN copied", Toast.LENGTH_SHORT).show()
                    },
                    testTag = "custom_copy_fen_button",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (s.isIndonesian) "Buka PGN ke Analysis Lab" else "Import PGN to Analysis Lab",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = pgnInput,
                onValueChange = { pgnInput = it },
                placeholder = { Text("1. e4 e5 2. Nf3 Nc6 3. Bc4 ...") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("custom_pgn_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassButton(
                text = if (s.isIndonesian) "Analisis PGN" else "Analyze PGN",
                icon = Icons.Rounded.PlayArrow,
                onClick = {
                    val ok = onImportPgn(pgnInput)
                    if (!ok) {
                        Toast.makeText(
                            context,
                            if (s.isIndonesian) "Format PGN tidak valid." else "Invalid PGN format.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                testTag = "custom_import_pgn_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
