package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.model.GameMode
import com.example.core.model.PieceColor
import com.example.core.model.PlayerSettings
import com.example.core.model.Square
import com.example.core.ui.ChessNotationFormatter
import com.example.core.ui.GlassBadge
import com.example.core.ui.GlassIconCircleButton
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.GlassSegmentedControl
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.engine.ChessEngine
import com.example.renderer2d.ChessBoard2D
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GrandmasterAccent
import kotlinx.coroutines.delay
import kotlin.random.Random

private enum class TrainerMode { SQUARES, PIECES }

@Composable
fun CoordinateTrainerScreen(
    settings: PlayerSettings,
    onRecordBestScore: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    BackHandler(onBack = onBack)

    val startBoardState = remember { ChessEngine.newGame(GameMode.STANDARD) }
    var trainerModeIdx by remember { mutableIntStateOf(0) } // 0 = Petak (C4/F6), 1 = Bidak (Raja/Ratu/Benteng...)
    var durationIdx by remember { mutableIntStateOf(0) } // 0 = 30s, 1 = 60s
    var flipped by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableIntStateOf(0) }
    var feedbackCorrect by remember { mutableStateOf<Boolean?>(null) }

    val trainerMode = if (trainerModeIdx == 0) TrainerMode.SQUARES else TrainerMode.PIECES
    val pieceSquares = remember { startBoardState.board.keys.toList() }

    fun nextSquareTarget(): Square = Square(Random.nextInt(8), Random.nextInt(8))
    fun nextPieceTarget(): Square = pieceSquares[Random.nextInt(pieceSquares.size)]

    var targetSquare by remember { mutableStateOf(Square(2, 3)) } // C4 by default so user sees C immediately

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        while (timeLeft > 0 && running) {
            delay(1000L)
            timeLeft = (timeLeft - 1).coerceAtLeast(0)
        }
        if (timeLeft == 0 && running) {
            running = false
            finished = true
            onRecordBestScore(score)
        }
    }

    val startRound: () -> Unit = {
        timeLeft = if (durationIdx == 0) 30 else 60
        score = 0
        streak = 0
        mistakes = 0
        feedbackCorrect = null
        finished = false
        running = true
        targetSquare = if (trainerMode == TrainerMode.SQUARES) nextSquareTarget() else nextPieceTarget()
    }

    val targetPiece = startBoardState.pieceAt(targetSquare)
    val promptText = when {
        !running && !finished -> if (s.isIndonesian) "Tekan Mulai untuk berlatih!" else "Tap Start to practice!"
        finished -> if (s.isIndonesian) "Selesai! Skor akhir: $score" else "Time's up! Final score: $score"
        trainerMode == TrainerMode.SQUARES -> {
            val label = ChessNotationFormatter.formatSquareUpper(targetSquare)
            if (s.isIndonesian) "Ketuk petak: $label" else "Tap square: $label"
        }
        else -> {
            val piece = targetPiece
            if (piece != null) {
                val desc = if (s.isIndonesian) ChessNotationFormatter.friendlyNameId(piece.type) else piece.type.displayNameEn
                val colorName = if (piece.color == PieceColor.WHITE) {
                    if (s.isIndonesian) "Putih" else "White"
                } else {
                    if (s.isIndonesian) "Hitam" else "Black"
                }
                val code = if (settings.useIndonesianNotation) ChessNotationFormatter.codeId(piece.type) else ChessNotationFormatter.codeEn(piece.type)
                if (s.isIndonesian) "Ketuk $desc $colorName [$code]" else "Tap $colorName $desc [$code]"
            } else {
                ""
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 36.dp)
    ) {
        GlassNavigationBar(
            title = if (s.isIndonesian) "Latihan Koordinat" else "Coordinate Trainer",
            subtitle = if (s.isIndonesian) "A–H (C, F, dst.) & nama bidak ID/EN" else "A–H squares & ID/EN piece names",
            onBack = onBack,
            backIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            trailing = {
                GlassIconCircleButton(
                    icon = Icons.Rounded.SwapVert,
                    contentDescription = if (s.isIndonesian) "Putar papan" else "Flip board",
                    onClick = { flipped = !flipped },
                    testTag = "coord_trainer_flip"
                )
            }
        )
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassSegmentedControl(
                options = listOf(
                    if (s.isIndonesian) "Petak (C4/F6)" else "Squares",
                    if (s.isIndonesian) "Bidak (R/M/B/G)" else "Pieces"
                ),
                selectedIndex = trainerModeIdx,
                onSelect = {
                    if (!running) trainerModeIdx = it
                },
                testTagPrefix = "coord_trainer_mode"
            )

            GlassSegmentedControl(
                options = listOf("30s", "60s"),
                selectedIndex = durationIdx,
                onSelect = {
                    if (!running) {
                        durationIdx = it
                        timeLeft = if (it == 0) 30 else 60
                    }
                },
                testTagPrefix = "coord_trainer_duration"
            )

            // Live Scoreboard
            LiquidGlassCard(contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatCell(if (s.isIndonesian) "Skor" else "Score", "$score", EmeraldWin)
                    StatCell(if (s.isIndonesian) "Beruntun" else "Streak", "$streak", GrandmasterAccent)
                    StatCell(if (s.isIndonesian) "Waktu" else "Time", "${timeLeft}s", if (timeLeft <= 5 && running) CrimsonCheck else AmberWarn)
                    StatCell(if (s.isIndonesian) "Rekor" else "Best", "${settings.coordTrainerBestScore}", GrandmasterAccent)
                }
            }

            // Target Prompt Banner
            val bannerColor = when (feedbackCorrect) {
                true -> EmeraldWin
                false -> CrimsonCheck
                null -> GrandmasterAccent
            }
            LiquidGlassCard(
                accentBorder = true,
                accentColor = bannerColor,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = promptText,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = bannerColor,
                        modifier = Modifier.weight(1f)
                    )
                    if (mistakes > 0) {
                        GlassBadge(
                            text = if (s.isIndonesian) "Salah $mistakes" else "Miss $mistakes",
                            color = CrimsonCheck
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (settings.useIndonesianNotation) {
                        "Kode Indonesia: R=Raja, M=Menteri/Ratu, B=Benteng, G=Gajah, K=Kuda, P=Pion"
                    } else {
                        "English codes: K=King, Q=Queen, R=Rook, B=Bishop, N=Knight, P=Pawn"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Interactive Board — coordinates intentionally shown clearly!
            Box(modifier = Modifier.fillMaxWidth()) {
                ChessBoard2D(
                    state = startBoardState,
                    selectedSquare = if (feedbackCorrect == true && running) targetSquare else null,
                    legalMoves = emptyList(),
                    theme = settings.boardTheme,
                    pieceTheme = settings.pieceTheme,
                    flipped = flipped,
                    showLegalHints = false,
                    showCoordinates = true,
                    coordinateStyle = if (settings.coordinateStyle == "HIDDEN") "OUTSIDE" else settings.coordinateStyle,
                    pieceLabelStyle = settings.pieceLabelStyle,
                    useIndonesianNotation = settings.useIndonesianNotation,
                    reduceAnimations = settings.reduceAnimations,
                    onSquareTap = { tapped ->
                        if (!running) return@ChessBoard2D
                        val isMatch = if (trainerMode == TrainerMode.SQUARES) {
                            tapped == targetSquare
                        } else {
                            val tPiece = startBoardState.pieceAt(tapped)
                            val goal = targetPiece
                            tPiece != null && goal != null && tPiece.type == goal.type && tPiece.color == goal.color
                        }
                        if (isMatch) {
                            score++
                            streak++
                            feedbackCorrect = true
                            targetSquare = if (trainerMode == TrainerMode.SQUARES) nextSquareTarget() else nextPieceTarget()
                        } else {
                            streak = 0
                            mistakes++
                            feedbackCorrect = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            LiquidGlassButton(
                text = when {
                    running -> if (s.isIndonesian) "Ulangi Putaran" else "Restart Round"
                    finished -> if (s.isIndonesian) "Main Lagi" else "Play Again"
                    else -> if (s.isIndonesian) "Mulai Latihan" else "Start Drill"
                },
                icon = if (running) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
                onClick = startRound,
                testTag = "coord_trainer_start_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StatCell(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = color)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
