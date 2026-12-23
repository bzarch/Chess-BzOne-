package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ai.OpeningBook
import com.example.ai.OpeningLine
import com.example.core.model.GameMode
import com.example.core.model.GameState
import com.example.core.model.PlayerSettings
import com.example.core.model.Square
import com.example.core.ui.ChessNotationFormatter
import com.example.core.ui.GlassBadge
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.GlassProgressBar
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.engine.ChessEngine
import com.example.renderer2d.ChessBoard2D
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GrandmasterBg
import com.example.ui.theme.GrandmasterDivider
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftSilver

data class OpeningTrainerUiState(
    val activeOpening: OpeningLine = OpeningBook.OPENINGS.first(),
    val stepIndex: Int = 0,
    val gameState: GameState = ChessEngine.newGame(GameMode.STANDARD),
    val selectedSquare: Square? = null,
    val legalMoves: List<com.example.core.model.ChessMove> = emptyList(),
    val showHint: Boolean = false,
    val feedback: String? = null, // "ok", "wrong", "done"
)

@Composable
fun OpeningTrainerScreen(
    uiState: OpeningTrainerUiState,
    settings: PlayerSettings,
    onSelectOpening: (OpeningLine) -> Unit,
    onSquareTap: (Square) -> Unit,
    onHint: () -> Unit,
    onRestart: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val op = uiState.activeOpening
    val totalSteps = op.movesUci.size
    val progress = uiState.stepIndex.toFloat() / totalSteps.coerceAtLeast(1).toFloat()
    val nextSan = op.movesSan.getOrNull(uiState.stepIndex)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        GlassNavigationBar(
            title = "Opening Trainer",
            subtitle = "${op.eco} • ${op.name}",
            onBack = onBack,
            backIcon = Icons.AutoMirrored.Rounded.ArrowBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OpeningBook.OPENINGS.forEach { item ->
                val sel = item.id == op.id
                FilterChip(
                    selected = sel,
                    onClick = { onSelectOpening(item) },
                    label = { Text("${item.eco} ${item.name}", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                        selectedLabelColor = PearlWhite,
                        containerColor = GrandmasterBg,
                        labelColor = SoftSilver
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = sel,
                        borderColor = GrandmasterDivider,
                        selectedBorderColor = ElectricCyan.copy(alpha = 0.65f)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(op.name, style = MaterialTheme.typography.titleLarge, color = PearlWhite)
                GlassBadge("${uiState.stepIndex}/$totalSteps", ElectricCyan)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                if (s.isIndonesian) op.descId else op.descEn,
                style = MaterialTheme.typography.bodyMedium,
                color = SoftSilver
            )
            Spacer(modifier = Modifier.height(8.dp))
            GlassProgressBar(progress = progress, height = 6.dp)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            val hintMove = if (uiState.showHint && uiState.stepIndex < totalSteps) {
                val targetUci = op.movesUci[uiState.stepIndex]
                ChessEngine.generateLegalMoves(uiState.gameState).firstOrNull { it.toUci() == targetUci }
            } else null

            ChessBoard2D(
                state = uiState.gameState,
                selectedSquare = uiState.selectedSquare,
                legalMoves = uiState.legalMoves,
                theme = settings.boardTheme,
                pieceTheme = settings.pieceTheme,
                flipped = false,
                showLegalHints = true,
                showCoordinates = settings.showCoordinates,
                coordinateStyle = settings.coordinateStyle,
                pieceLabelStyle = settings.pieceLabelStyle,
                useIndonesianNotation = settings.useIndonesianNotation,
                reduceAnimations = settings.reduceAnimations,
                hintMove = hintMove,
                onSquareTap = onSquareTap,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val statusColor = when (uiState.feedback) {
            "done" -> EmeraldWin
            "ok" -> ElectricCyan
            "wrong" -> CrimsonCheck
            else -> RoyalViolet
        }
        val statusMsg = when (uiState.feedback) {
            "done" -> if (s.isIndonesian) "Pembukaan dikuasai! (+35 XP)" else "Opening line mastered! (+35 XP)"
            "ok" -> if (s.isIndonesian) "Bagus! Lanjutkan langkah teori berikutnya." else "Great! Play the next theory move."
            "wrong" -> if (s.isIndonesian) "Keluar jalur teori. Coba langkah lain atau klik Petunjuk!" else "Off-book move. Try again or tap Hint!"
            else -> if (uiState.showHint && nextSan != null) {
                val fmt = ChessNotationFormatter.formatSan(nextSan, settings.useIndonesianNotation)
                if (s.isIndonesian) "Langkah teori: $fmt" else "Theory move: $fmt"
            } else if (s.isIndonesian) "Mainkan langkah pembukaan ${op.name}!" else "Play the ${op.name} theory move!"
        }
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            accentBorder = true,
            accentColor = statusColor,
            contentPadding = PaddingValues(12.dp)
        ) {
            Text(statusMsg, style = MaterialTheme.typography.titleMedium, color = statusColor)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                op.movesSan.mapIndexed { i, san ->
                    val fmt = ChessNotationFormatter.formatSan(san, settings.useIndonesianNotation)
                    if (i < uiState.stepIndex) "[$fmt]" else fmt
                }.joinToString(" "),
                style = MaterialTheme.typography.labelMedium,
                color = SoftSilver
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LiquidGlassButton(
                text = s.puzzleHint,
                icon = Icons.Rounded.Lightbulb,
                primary = false,
                onClick = onHint,
                modifier = Modifier.weight(1f)
            )
            LiquidGlassButton(
                text = s.restart,
                icon = Icons.Rounded.Refresh,
                primary = false,
                accentColor = AmberWarn,
                onClick = onRestart,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
