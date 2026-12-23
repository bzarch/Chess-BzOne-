package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ai.ArenaMode
import com.example.core.model.PlayerSettings
import com.example.core.ui.GlassBadge
import com.example.core.ui.GlassIconCircleButton
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.GlassProgressBar
import com.example.core.ui.GlassSegmentedControl
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.renderer2d.ChessBoard2D
import com.example.renderer3d.Camera3DController
import com.example.renderer3d.ChessBoard3D
import com.example.storage.TournamentRecordEntity
import com.example.ui.ArenaUiState
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GrandmasterAccent
import com.example.ui.theme.V4Gold

@Composable
fun AiArenaScreen(
    uiState: ArenaUiState,
    settings: PlayerSettings,
    pastTournaments: List<TournamentRecordEntity>,
    onSelectMode: (ArenaMode) -> Unit,
    onSelectCount: (Int) -> Unit,
    onSelectSpeed: (Int) -> Unit,
    onStart: () -> Unit,
    onTogglePause: () -> Unit,
    onStop: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var show3DBoard by remember { mutableStateOf(false) }
    val arenaCam = remember { Camera3DController() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 36.dp)
    ) {
        GlassNavigationBar(
            title = "BZONE AI ARENA",
            subtitle = if (uiState.isRunning) uiState.roundLabel else "Turnamen AI vs AI Offline",
            onBack = onBack,
            backIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            trailing = {
                GlassBadge(
                    text = if (uiState.isRunning) "LIVE" else "SIAP",
                    color = if (uiState.isRunning) EmeraldWin else GrandmasterAccent
                )
            }
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(modifier = Modifier.height(10.dp))

        // Live 2D/3D board viewer
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(uiState.blackName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text("${uiState.blackThinkMs} ms/langkah", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                if (show3DBoard) {
                    ChessBoard3D(
                        state = uiState.currentBoard,
                        selectedSquare = null,
                        legalMoves = emptyList(),
                        theme = settings.boardTheme,
                        pieceTheme = settings.pieceTheme,
                        tableTheme = settings.tableTheme,
                        robotSkin = settings.robotSkin,
                        showTableAndRobot = settings.show3DRobotAndTable,
                        settings = settings,
                        isAiThinking = uiState.isRunning,
                        flipped = false,
                        showLegalHints = false,
                        showCoordinates = settings.showCoordinates,
                        fpsLimit = settings.fpsLimit,
                        autoOrbit = false,
                        shadowsEnabled = settings.shadowsEnabled,
                        quality = settings.quality,
                        cameraController = arenaCam,
                        onFallback2D = { show3DBoard = false },
                        onSquareTap = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                    )
                } else {
                    ChessBoard2D(
                        state = uiState.currentBoard,
                        selectedSquare = null,
                        legalMoves = emptyList(),
                        theme = settings.boardTheme,
                        pieceTheme = settings.pieceTheme,
                        flipped = false,
                        showLegalHints = false,
                        showCoordinates = settings.showCoordinates,
                        reduceAnimations = settings.reduceAnimations,
                        coordinateStyle = settings.coordinateStyle,
                        pieceLabelStyle = settings.pieceLabelStyle,
                        useIndonesianNotation = settings.useIndonesianNotation,
                        onSquareTap = {},
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(uiState.whiteName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    "Eval ${"%.2f".format(uiState.evalWhiteCp / 100f)}  •  ${uiState.whiteThinkMs} ms",
                    style = MaterialTheme.typography.labelSmall,
                    color = GrandmasterAccent
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            GlassSegmentedControl(
                options = listOf("Papan 2D", "Papan 3D"),
                selectedIndex = if (show3DBoard) 1 else 0,
                onSelect = { show3DBoard = it == 1 },
                testTagPrefix = "arena_view"
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Controls & Progress
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(uiState.statusText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(8.dp))
            GlassProgressBar(progress = uiState.progress, height = 6.dp)
            Spacer(modifier = Modifier.height(12.dp))

            if (!uiState.isRunning) {
                Text("Mode Arena", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArenaMode.entries.forEach { mode ->
                        val sel = uiState.mode == mode
                        FilterChip(
                            selected = sel,
                            onClick = { onSelectMode(mode) },
                            label = { Text(mode.titleId, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GrandmasterAccent.copy(alpha = 0.2f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                containerColor = MaterialTheme.colorScheme.background,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true, selected = sel,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = GrandmasterAccent
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Peserta & Kecepatan", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(2, 4, 8, 16, 32).forEach { count ->
                        val sel = uiState.participantCount == count
                        FilterChip(
                            selected = sel,
                            onClick = { onSelectCount(count) },
                            label = { Text("$count AI") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = V4Gold.copy(alpha = 0.2f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                containerColor = MaterialTheme.colorScheme.background,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1 to "1x", 2 to "2x", 5 to "5x", 10 to "10x", 0 to "Instan").forEach { (sp, lbl) ->
                    val sel = uiState.speedMultiplier == sp
                    FilterChip(
                        selected = sel,
                        onClick = { onSelectSpeed(sp) },
                        label = { Text(lbl) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GrandmasterAccent.copy(alpha = 0.2f),
                            selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                            containerColor = MaterialTheme.colorScheme.background,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!uiState.isRunning) {
                    LiquidGlassButton(
                        text = "Mulai Turnamen",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = onStart,
                        testTag = "arena_start_button",
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LiquidGlassButton(
                        text = if (uiState.isPaused) "Lanjut" else "Jeda",
                        icon = if (uiState.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        primary = false,
                        onClick = onTogglePause,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = "Hentikan",
                        icon = Icons.Rounded.Stop,
                        accentColor = CrimsonCheck,
                        onClick = onStop,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Standings
        if (uiState.standings.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text("Klasemen Sementara", style = MaterialTheme.typography.titleMedium, color = GrandmasterAccent)
                Spacer(modifier = Modifier.height(8.dp))
                uiState.standings.take(8).forEachIndexed { idx, p ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${idx + 1}. ${p.name}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "Elo ${p.elo}  •  +${p.wins}=${p.draws}-${p.losses}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Recent Games with PGN copy
        if (uiState.recentGames.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text("Pertandingan Terbaru (Salin PGN)", style = MaterialTheme.typography.titleMedium, color = GrandmasterAccent)
                Spacer(modifier = Modifier.height(6.dp))
                uiState.recentGames.take(6).forEach { game ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "R${game.round}: ${game.whiteName} vs ${game.blackName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "${game.resultLabel}  •  ${game.movesCount} langkah",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (game.pgn.isNotBlank()) {
                            GlassIconCircleButton(
                                icon = Icons.Rounded.ContentCopy,
                                contentDescription = "Salin PGN",
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("BZONE Arena PGN", game.pgn))
                                    Toast.makeText(context, "PGN disalin ke clipboard", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }
        }

        // Past tournaments from Room
        if (pastTournaments.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text("Riwayat Turnamen Tersimpan", style = MaterialTheme.typography.titleMedium, color = V4Gold)
                Spacer(modifier = Modifier.height(8.dp))
                pastTournaments.take(5).forEach { rec ->
                    Text(
                        "${rec.modeName} (${rec.participantCount} AI) — Juara: ${rec.winnerName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "${rec.gamesPlayed} game  •  ${rec.standingsSummary}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

