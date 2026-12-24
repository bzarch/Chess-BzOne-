package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.LastPage
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FirstPage
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.ui.platform.LocalContext
import com.example.ai.BzoneCoach
import com.example.ai.OnlineCoachUiState
import com.example.core.model.PlayerSettings
import com.example.core.ui.ChessNotationFormatter
import com.example.core.ui.GlassBadge
import com.example.core.ui.GlassIconCircleButton
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.engine.ChessEngine
import com.example.engine.FenCodec
import com.example.renderer2d.ChessBoard2D
import com.example.ui.AnalysisUiState
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GrandmasterAccent
import com.example.ui.theme.V4Gold

@Composable
fun AnalysisScreen(
    uiState: AnalysisUiState,
    settings: PlayerSettings,
    onlineCoachState: OnlineCoachUiState = OnlineCoachUiState.Idle,
    onStepChange: (Int) -> Unit,
    onRunMultiPv: () -> Unit = {},
    onAskOnlineCoach: (String?) -> Unit = {},
    onResetOnlineCoach: () -> Unit = {},
    onRetryPosition: (Int) -> Unit = {},
    onExportPgn: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val context = LocalContext.current
    var coachQuestion by remember { mutableStateOf("") }
    val currentItem = if (uiState.currentStep > 0) uiState.items.getOrNull(uiState.currentStep - 1) else null
    val bestMoveArrow = remember(currentItem, uiState.history, uiState.currentStep, uiState.mode) {
        val betterSan = currentItem?.betterMoveSan ?: return@remember null
        val rec = uiState.history.getOrNull(uiState.currentStep - 1) ?: return@remember null
        val before = FenCodec.fromFen(rec.fenBefore, uiState.mode)
        val cleanTarget = betterSan.trimEnd('+', '#', '!', '?')
        ChessEngine.generateLegalMoves(before).firstOrNull { mv ->
            val after = ChessEngine.makeMove(before, mv)
            after.history.lastOrNull()?.san?.trimEnd('+', '#', '!', '?') == cleanTarget
        }
    }
    val blunderIndices = remember(uiState.items) {
        uiState.items.filter { it.label == "Blunder" || it.label == "Mistake" }.map { it.moveIndex }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 32.dp)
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
                showCoordinates = settings.showCoordinates,
                reduceAnimations = settings.reduceAnimations,
                bestMoveArrow = bestMoveArrow,
                coordinateStyle = settings.coordinateStyle,
                pieceLabelStyle = settings.pieceLabelStyle,
                useIndonesianNotation = settings.useIndonesianNotation,
                onSquareTap = {},
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 4-Button Replay Navigation Bar: Awal / Prev / Next / Akhir
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GlassIconCircleButton(
                    icon = Icons.Rounded.FirstPage,
                    contentDescription = if (s.isIndonesian) "Awal" else "Start",
                    onClick = { onStepChange(0) },
                    testTag = "analysis_first_button"
                )
                GlassIconCircleButton(
                    icon = Icons.Rounded.ChevronLeft,
                    contentDescription = if (s.isIndonesian) "Sebelumnya" else "Previous move",
                    onClick = { onStepChange((uiState.currentStep - 1).coerceAtLeast(0)) },
                    testTag = "analysis_prev_button"
                )
            }
            Text(
                text = if (s.isIndonesian) {
                    "Langkah ${uiState.currentStep} / ${uiState.history.size}"
                } else {
                    "Move ${uiState.currentStep} / ${uiState.history.size}"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GlassIconCircleButton(
                    icon = Icons.Rounded.ChevronRight,
                    contentDescription = if (s.isIndonesian) "Berikutnya" else "Next move",
                    onClick = { onStepChange((uiState.currentStep + 1).coerceAtMost(uiState.history.size)) },
                    testTag = "analysis_next_button"
                )
                GlassIconCircleButton(
                    icon = Icons.AutoMirrored.Rounded.LastPage,
                    contentDescription = if (s.isIndonesian) "Akhir" else "End",
                    onClick = { onStepChange(uiState.history.size) },
                    testTag = "analysis_last_button"
                )
            }
        }

        // Quick Action Row: Jump to Blunder / Retry Position
        if (uiState.history.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (blunderIndices.isNotEmpty()) {
                    LiquidGlassButton(
                        text = if (s.isIndonesian) "Lompat Blunder (${blunderIndices.size})" else "Next Blunder (${blunderIndices.size})",
                        icon = Icons.Rounded.Warning,
                        primary = false,
                        accentColor = CrimsonCheck,
                        onClick = {
                            val nextIdx = blunderIndices.firstOrNull { it > uiState.currentStep } ?: blunderIndices.first()
                            onStepChange(nextIdx)
                        },
                        testTag = "analysis_jump_blunder_button",
                        modifier = Modifier.weight(1f)
                    )
                }
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Coba Ulang Posisi" else "Retry Position",
                    icon = Icons.Rounded.PlayArrow,
                    primary = blunderIndices.isEmpty(),
                    onClick = { onRetryPosition((uiState.currentStep - 1).coerceAtLeast(0)) },
                    testTag = "analysis_retry_button",
                    modifier = Modifier.weight(1f)
                )
            }
            if (blunderIndices.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (s.isIndonesian) "Latih Ulang:" else "Drill:",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonCheck
                    )
                    uiState.items.filter { it.label == "Blunder" || it.label == "Mistake" }.forEach { errItem ->
                        val sanFmt = ChessNotationFormatter.formatSan(errItem.san, settings.useIndonesianNotation)
                        FilterChip(
                            selected = uiState.currentStep == errItem.moveIndex,
                            onClick = {
                                onStepChange(errItem.moveIndex)
                                onRetryPosition((errItem.moveIndex - 1).coerceAtLeast(0))
                            },
                            label = {
                                Text("${errItem.moveIndex}. $sanFmt (${if (errItem.label == "Blunder") "??" else "?"})")
                            },
                            modifier = Modifier.testTag("analysis_drill_${errItem.moveIndex}")
                        )
                    }
                }
            }
        }

        // Match Summary Breakdown Card
        uiState.summary?.let { sum ->
            Spacer(modifier = Modifier.height(12.dp))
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
                    Text(
                        text = if (s.isIndonesian) "Ringkasan Akurasi" else "Accuracy Summary",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GlassBadge(text = "${sum.accuracyPercent}%", color = EmeraldWin)
                        GlassBadge(text = "Avg ${sum.avgCpLoss} CP", color = GrandmasterAccent)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SummaryStatPill("Best", sum.best, EmeraldWin)
                    SummaryStatPill("Good", sum.good, GrandmasterAccent)
                    SummaryStatPill("Inacc.", sum.inaccuracy, AmberWarn)
                    SummaryStatPill("Mistake", sum.mistake, Color(0xFFFB923C))
                    SummaryStatPill("Blunder", sum.blunder, CrimsonCheck)
                }
                uiState.detectedOpening?.let { op ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${op.eco} • ${op.name}",
                            style = MaterialTheme.typography.labelLarge,
                            color = GrandmasterAccent
                        )
                        GlassBadge(text = if (s.isIndonesian) "Pembukaan" else "Opening", color = V4Gold)
                    }
                    Text(
                        text = if (s.isIndonesian) op.descId else op.descEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                uiState.phaseSummary?.let { ph ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SummaryStatPill(
                            if (s.isIndonesian) "Buka (${ph.openingCount})" else "Open (${ph.openingCount})",
                            ph.openingAvgCp,
                            GrandmasterAccent
                        )
                        SummaryStatPill(
                            if (s.isIndonesian) "Tengah (${ph.middleCount})" else "Mid (${ph.middleCount})",
                            ph.middleAvgCp,
                            V4Gold
                        )
                        SummaryStatPill(
                            if (s.isIndonesian) "Akhir (${ph.endgameCount})" else "End (${ph.endgameCount})",
                            ph.endgameAvgCp,
                            EmeraldWin
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassButton(
                        text = if (s.isIndonesian) "Salin FEN" else "Copy FEN",
                        icon = Icons.Rounded.ContentCopy,
                        primary = false,
                        onClick = {
                            val fen = FenCodec.toFen(uiState.displayState)
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("BZONE FEN", fen))
                            Toast.makeText(context, if (s.isIndonesian) "FEN disalin" else "FEN copied", Toast.LENGTH_SHORT).show()
                        },
                        testTag = "analysis_copy_fen_button",
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = if (s.isIndonesian) "Ekspor PGN" else "Export PGN",
                        icon = Icons.Rounded.Share,
                        primary = false,
                        onClick = onExportPgn,
                        testTag = "analysis_export_pgn_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Interactive Evaluation Graph (tap anywhere to jump to move)
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (s.isIndonesian) "Grafik Evaluasi Mesin" else "Engine Evaluation Graph",
                    style = MaterialTheme.typography.titleMedium,
                    color = GrandmasterAccent
                )
                if (uiState.items.isNotEmpty()) {
                    Text(
                        text = if (s.isIndonesian) "Ketuk untuk lompat" else "Tap to jump",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (uiState.isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = GrandmasterAccent)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (s.isIndonesian) "Menganalisis langkah secara offline..." else "Analyzing moves offline...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (uiState.items.isEmpty()) {
                Text(s.emptyHistory, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                val dividerColor = MaterialTheme.colorScheme.outline
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .pointerInput(uiState.items.size) {
                            detectTapGestures { offset ->
                                val ratio = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                val idx = (ratio * (uiState.items.size - 1)).toInt() + 1
                                onStepChange(idx.coerceIn(1, uiState.items.size))
                            }
                        }
                ) {
                    val midY = size.height / 2f
                    // +/- reference lines
                    drawLine(
                        color = dividerColor.copy(alpha = 0.35f),
                        start = Offset(0f, size.height * 0.2f),
                        end = Offset(size.width, size.height * 0.2f),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = dividerColor.copy(alpha = 0.35f),
                        start = Offset(0f, size.height * 0.8f),
                        end = Offset(size.width, size.height * 0.8f),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = dividerColor,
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
                    drawPath(path, color = GrandmasterAccent, style = Stroke(width = 4f, cap = StrokeCap.Round))
                    // Mark blunders (red) and mistakes (orange)
                    uiState.items.forEachIndexed { idx, item ->
                        val norm = (item.evalAfter / 900f).coerceIn(-1f, 1f)
                        val center = Offset(idx * stepX, midY - norm * (size.height * 0.42f))
                        if (item.label == "Blunder") {
                            drawCircle(CrimsonCheck, radius = 6f, center = center)
                        } else if (item.label == "Mistake") {
                            drawCircle(Color(0xFFFB923C), radius = 4.5f, center = center)
                        }
                    }
                    if (uiState.currentStep in 1..uiState.items.size) {
                        val activeIdx = uiState.currentStep - 1
                        val norm = (uiState.items[activeIdx].evalAfter / 900f).coerceIn(-1f, 1f)
                        drawCircle(
                            color = V4Gold,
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
                "Good" -> GrandmasterAccent
                "Inaccuracy" -> AmberWarn
                "Mistake" -> Color(0xFFFB923C)
                else -> CrimsonCheck
            }
            val displaySan = ChessNotationFormatter.formatSan(item.san, settings.useIndonesianNotation)
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                accentBorder = true,
                accentColor = color,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${item.moveIndex}. $displaySan",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    GlassBadge(item.label, color)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Eval: ${"%.2f".format(item.evalAfter / 100f)}  •  CP Loss: ${item.centipawnLoss}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                item.betterMoveSan?.let { better ->
                    val betterFmt = ChessNotationFormatter.formatSan(better, settings.useIndonesianNotation)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (s.isIndonesian) "Alternatif lebih baik (panah biru): $betterFmt" else "Better alternative (cyan arrow): $betterFmt",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmeraldWin
                    )
                }
                val explanation = remember(item, uiState.history, uiState.currentStep, uiState.mode, s.isIndonesian) {
                    val rec = uiState.history.getOrNull(uiState.currentStep - 1)
                    if (rec != null) {
                        val before = FenCodec.fromFen(rec.fenBefore, uiState.mode)
                        val after = FenCodec.fromFen(rec.fenAfter, uiState.mode)
                        BzoneCoach.explainAnalysisMove(item, before, after, s.isIndonesian)
                    } else null
                }
                explanation?.let { note ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // V7.5 Multi-PV Top 3 Candidates Card (Local BZONE AI Engine)
        Spacer(modifier = Modifier.height(12.dp))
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
                Text(
                    text = if (s.isIndonesian) "3 Kandidat Terbaik (Multi-PV)" else "Top 3 Candidates (Multi-PV)",
                    style = MaterialTheme.typography.titleMedium,
                    color = GrandmasterAccent
                )
                GlassBadge(text = "Offline", color = EmeraldWin)
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (uiState.isMultiPvLoading) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp), color = GrandmasterAccent, strokeWidth = 2.dp)
                    Text(
                        if (s.isIndonesian) "Menghitung variasi lokal..." else "Computing local variations...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (uiState.multiPvLines.isEmpty()) {
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Analisis 3 Kandidat" else "Analyze Top 3 Moves",
                    icon = Icons.Rounded.PlayArrow,
                    primary = false,
                    onClick = onRunMultiPv,
                    testTag = "analysis_multipv_button",
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                uiState.multiPvLines.forEachIndexed { idx, line ->
                    val cpLabel = if (line.scoreCp >= 0) "+${"%.2f".format(line.scoreCp / 100f)}" else "${"%.2f".format(line.scoreCp / 100f)}"
                    val pvText = line.pvUci.take(4).joinToString(" ")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${idx + 1}. ${line.uci.uppercase()}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "PV: $pvText",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        GlassBadge(text = cpLabel, color = if (idx == 0) EmeraldWin else GrandmasterAccent)
                    }
                }
            }
        }

        // V7.5 Hybrid Online AI Coach (Gemini via Firebase AI Logic — No server / No API key)
        if (settings.onlineCoachEnabled) {
            Spacer(modifier = Modifier.height(12.dp))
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
                    Text(
                        text = if (s.isIndonesian) "Pelatih AI Online (Gemini)" else "Online AI Coach (Gemini)",
                        style = MaterialTheme.typography.titleMedium,
                        color = GrandmasterAccent
                    )
                    val usingCustomKey = settings.customGeminiApiKey.isNotBlank()
                    GlassBadge(
                        text = if (usingCustomKey) "Custom Key" else "Hybrid",
                        color = if (usingCustomKey) EmeraldWin else V4Gold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (s.isIndonesian) {
                        "Dijelaskan dari hasil nyata engine lokal. Opsional & membutuhkan internet."
                    } else {
                        "Grounded in local engine calculations. Optional & requires internet."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = false,
                        onClick = { onAskOnlineCoach(if (s.isIndonesian) "Jelaskan posisi ini secara singkat dan rencana terbaik." else "Briefly explain this position and the best plan.") },
                        label = { Text(if (s.isIndonesian) "Jelaskan posisi ini" else "Explain position") }
                    )
                    FilterChip(
                        selected = false,
                        onClick = { onAskOnlineCoach(if (s.isIndonesian) "Kenapa langkah ini dinilai kurang baik atau blunder?" else "Why is this move rated inaccurate or a blunder?") },
                        label = { Text(if (s.isIndonesian) "Kenapa blunder?" else "Why blunder?") }
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = coachQuestion,
                        onValueChange = { coachQuestion = it.take(180) },
                        placeholder = {
                            Text(if (s.isIndonesian) "Tanya strategi..." else "Ask a strategy question...")
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("analysis_coach_input")
                    )
                    GlassIconCircleButton(
                        icon = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = if (s.isIndonesian) "Kirim pertanyaan" else "Send question",
                        onClick = {
                            val q = coachQuestion.trim().ifBlank { null }
                            onAskOnlineCoach(q)
                            coachQuestion = ""
                        },
                        testTag = "analysis_coach_send"
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                when (val st = onlineCoachState) {
                    is OnlineCoachUiState.Idle -> {
                        LiquidGlassButton(
                            text = if (s.isIndonesian) "Minta Penjelasan AI" else "Ask AI Coach",
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = { onAskOnlineCoach(null) },
                            testTag = "analysis_coach_ask_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is OnlineCoachUiState.Loading -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.padding(end = 10.dp), color = GrandmasterAccent, strokeWidth = 2.dp)
                            Text(
                                text = if (s.isIndonesian) "Menghitung data engine & menghubungi AI..." else "Running engine data & contacting AI...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    is OnlineCoachUiState.Streaming -> {
                        Text(
                            text = st.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    is OnlineCoachUiState.Success -> {
                        Text(
                            text = st.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LiquidGlassButton(
                            text = if (s.isIndonesian) "Tutup Jawaban" else "Clear Response",
                            primary = false,
                            onClick = onResetOnlineCoach,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is OnlineCoachUiState.Error -> {
                        Text(
                            text = st.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrimsonCheck
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LiquidGlassButton(
                            text = if (s.isIndonesian) "Coba Lagi" else "Retry",
                            primary = false,
                            accentColor = CrimsonCheck,
                            onClick = { onAskOnlineCoach(null) },
                            testTag = "analysis_coach_retry_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatPill(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "$count", style = MaterialTheme.typography.titleLarge, color = color)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

