package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.core.model.PlayerSettings
import com.example.core.ui.GlassBadge
import com.example.core.ui.GlassIconCircleButton
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.renderer2d.ChessBoard2D
import com.example.ui.AnalysisUiState
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftSilver

@Composable
fun AnalysisScreen(
    uiState: AnalysisUiState,
    settings: PlayerSettings,
    onStepChange: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val currentItem = if (uiState.currentStep > 0) uiState.items.getOrNull(uiState.currentStep - 1) else null

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        GlassNavigationBar(
            title = s.reviewMatch,
            subtitle = uiState.title,
            onBack = onBack,
            backIcon = Icons.AutoMirrored.Rounded.ArrowBack
        )

        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            ChessBoard2D(
                state = uiState.displayState,
                selectedSquare = null,
                legalMoves = emptyList(),
                theme = settings.boardTheme,
                pieceTheme = settings.pieceTheme,
                flipped = false,
                showLegalHints = false,
                onSquareTap = {},
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Replay Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconCircleButton(
                icon = Icons.Rounded.ChevronLeft,
                contentDescription = "Previous move",
                onClick = { onStepChange(uiState.currentStep - 1) }
            )
            Text(
                text = "Move ${uiState.currentStep} / ${uiState.history.size}",
                style = MaterialTheme.typography.titleMedium,
                color = PearlWhite
            )
            GlassIconCircleButton(
                icon = Icons.Rounded.ChevronRight,
                contentDescription = "Next move",
                onClick = { onStepChange(uiState.currentStep + 1) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Evaluation Graph
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = if (s.isIndonesian) "Grafik Evaluasi Mesin" else "Engine Evaluation Graph",
                style = MaterialTheme.typography.titleMedium,
                color = ElectricCyan
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(90.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ElectricCyan)
                }
            } else if (uiState.items.isEmpty()) {
                Text(s.emptyHistory, style = MaterialTheme.typography.bodyMedium, color = SoftSilver)
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                ) {
                    val midY = size.height / 2f
                    drawLine(
                        color = Color(0x44FFFFFF),
                        start = Offset(0f, midY),
                        end = Offset(size.width, midY),
                        strokeWidth = 1.5f
                    )
                    val path = Path()
                    val stepX = if (uiState.items.size > 1) size.width / (uiState.items.size - 1) else size.width
                    uiState.items.forEachIndexed { idx, item ->
                        val norm = (item.evalAfter / 900f).coerceIn(-1f, 1f)
                        val x = idx * stepX
                        val y = midY - norm * (size.height * 0.42f)
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(path, color = ElectricCyan, style = Stroke(width = 4f, cap = StrokeCap.Round))
                    if (uiState.currentStep in 1..uiState.items.size) {
                        val activeIdx = uiState.currentStep - 1
                        val norm = (uiState.items[activeIdx].evalAfter / 900f).coerceIn(-1f, 1f)
                        drawCircle(
                            color = RoyalViolet,
                            radius = 9f,
                            center = Offset(activeIdx * stepX, midY - norm * (size.height * 0.42f))
                        )
                    }
                }
            }
        }

        // Current Move Breakdown Card
        currentItem?.let { item ->
            Spacer(modifier = Modifier.height(10.dp))
            val color = when (item.label) {
                "Best" -> EmeraldWin
                "Good" -> ElectricCyan
                "Inaccuracy" -> AmberWarn
                "Mistake" -> Color(0xFFFB923C)
                else -> CrimsonCheck
            }
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                accentBorder = true,
                accentColor = color,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${item.moveIndex}. ${item.san}", style = MaterialTheme.typography.titleLarge, color = PearlWhite)
                    GlassBadge(item.label, color)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Eval: ${"%.2f".format(item.evalAfter / 100f)}  •  CP Loss: ${item.centipawnLoss}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SoftSilver
                )
                item.betterMoveSan?.let { better ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (s.isIndonesian) "Alternatif lebih baik: $better" else "Better alternative: $better",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmeraldWin
                    )
                }
            }
        }
    }
}
