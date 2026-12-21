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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.model.PieceColor
import com.example.core.model.PlayerSettings
import com.example.core.model.PuzzleItem
import com.example.core.model.Square
import com.example.core.ui.GlassBadge
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.puzzle.PuzzleCatalog
import com.example.renderer2d.ChessBoard2D
import com.example.ui.PuzzleUiState
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GrandmasterAccent
import com.example.ui.theme.GrandmasterBg
import com.example.ui.theme.GrandmasterDivider
import com.example.ui.theme.GrandmasterTextPrimary
import com.example.ui.theme.GrandmasterTextSecondary

@Composable
fun PuzzleScreen(
    uiState: PuzzleUiState,
    settings: PlayerSettings,
    solvedIds: List<String>,
    missedIds: List<String> = emptyList(),
    puzzleStreak: Int,
    onSelectCategory: (String) -> Unit,
    onSelectPuzzle: (PuzzleItem) -> Unit,
    onSquareTap: (Square) -> Unit,
    onHint: () -> Unit,
    onSolution: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val filtered = remember(uiState.selectedCategory, missedIds) {
        when (uiState.selectedCategory) {
            "All" -> PuzzleCatalog.ALL_PUZZLES
            "Retry" -> PuzzleCatalog.ALL_PUZZLES.filter { it.id in missedIds }
            else -> PuzzleCatalog.ALL_PUZZLES.filter { it.category == uiState.selectedCategory }
        }
    }
    val active = uiState.activePuzzle
    val dailyId = remember { PuzzleCatalog.getDailyPuzzle().id }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 104.dp)
    ) {
        GlassNavigationBar(
            title = s.navPuzzle,
            subtitle = "${solvedIds.size}/${PuzzleCatalog.ALL_PUZZLES.size} selesai  •  Streak $puzzleStreak",
            trailing = {
                GlassBadge(text = "+${active.xpReward} XP", color = GrandmasterAccent)
            }
        )
        HorizontalDivider(color = GrandmasterDivider, modifier = Modifier.padding(horizontal = 16.dp))

        Spacer(modifier = Modifier.height(8.dp))

        // Category Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (missedIds.isNotEmpty()) {
                val selRetry = uiState.selectedCategory == "Retry"
                FilterChip(
                    selected = selRetry,
                    onClick = { onSelectCategory("Retry") },
                    label = {
                        Text(
                            if (s.isIndonesian) "Ulangi (${missedIds.size})" else "Retry (${missedIds.size})",
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CrimsonCheck.copy(alpha = 0.2f),
                        selectedLabelColor = GrandmasterTextPrimary,
                        containerColor = GrandmasterBg,
                        labelColor = CrimsonCheck
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selRetry,
                        borderColor = CrimsonCheck.copy(alpha = 0.4f),
                        selectedBorderColor = CrimsonCheck
                    )
                )
            }
            PuzzleCatalog.CATEGORIES.forEach { cat ->
                val sel = uiState.selectedCategory == cat
                FilterChip(
                    selected = sel,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GrandmasterAccent.copy(alpha = 0.2f),
                        selectedLabelColor = GrandmasterTextPrimary,
                        containerColor = GrandmasterBg,
                        labelColor = GrandmasterTextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = sel,
                        borderColor = GrandmasterDivider,
                        selectedBorderColor = GrandmasterAccent.copy(alpha = 0.65f)
                    )
                )
            }
        }

        // Puzzle Selector Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filtered.forEachIndexed { idx, p ->
                val solved = p.id in solvedIds
                val isCurrent = p.id == active.id
                val isDailyItem = p.isDaily || p.id == dailyId
                FilterChip(
                    selected = isCurrent,
                    onClick = { onSelectPuzzle(p) },
                    leadingIcon = if (solved) {
                        { Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldWin) }
                    } else if (isDailyItem) {
                        { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GrandmasterAccent) }
                    } else null,
                    label = { Text(if (isDailyItem) s.puzzleDaily else "#${idx + 1} ${p.category}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GrandmasterAccent.copy(alpha = 0.18f),
                        selectedLabelColor = GrandmasterTextPrimary,
                        containerColor = GrandmasterBg,
                        labelColor = GrandmasterTextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isCurrent,
                        borderColor = GrandmasterDivider,
                        selectedBorderColor = GrandmasterAccent.copy(alpha = 0.65f)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Active Puzzle Info Card
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            accentBorder = active.isDaily || active.id == dailyId,
            accentColor = GrandmasterAccent,
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (s.isIndonesian) active.titleId else active.titleEn,
                        style = MaterialTheme.typography.titleLarge,
                        color = GrandmasterTextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${active.category}  •  Level ${active.difficulty}  •  ${s.puzzleSolve}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GrandmasterTextSecondary
                    )
                }
                GlassBadge(
                    text = if (uiState.gameState.sideToMove == PieceColor.WHITE) s.white else s.black,
                    color = GrandmasterAccent
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Board
        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            ChessBoard2D(
                state = uiState.gameState,
                selectedSquare = uiState.selectedSquare,
                legalMoves = uiState.legalMoves,
                theme = settings.boardTheme,
                pieceTheme = settings.pieceTheme,
                flipped = false,
                showLegalHints = true,
                onSquareTap = onSquareTap,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Feedback / Explanation Panel
        when (uiState.feedback) {
            "correct" -> LiquidGlassCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                accentBorder = true,
                accentColor = EmeraldWin,
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(s.puzzleCorrect, style = MaterialTheme.typography.titleMedium, color = EmeraldWin)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    if (s.isIndonesian) active.explanationId else active.explanationEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GrandmasterTextPrimary
                )
            }
            "continue" -> LiquidGlassCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                accentBorder = true,
                accentColor = GrandmasterAccent,
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    if (s.isIndonesian) "Bagus. Lanjutkan langkah berikutnya." else "Good move. Find the next winning move.",
                    style = MaterialTheme.typography.titleMedium,
                    color = GrandmasterAccent
                )
            }
            "wrong" -> LiquidGlassCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                accentBorder = true,
                accentColor = CrimsonCheck,
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(s.puzzleWrong, style = MaterialTheme.typography.titleMedium, color = CrimsonCheck)
            }
            else -> if (uiState.showHint) {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    accentBorder = true,
                    accentColor = AmberWarn,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text(
                        if (s.isIndonesian) active.hintId else active.hintEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = GrandmasterTextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Controls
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
                testTag = "puzzle_hint_button",
                modifier = Modifier.weight(1f)
            )
            LiquidGlassButton(
                text = s.puzzleSolution,
                icon = Icons.Rounded.Visibility,
                primary = false,
                onClick = onSolution,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LiquidGlassButton(
            text = s.puzzleNext,
            icon = Icons.Rounded.SkipNext,
            onClick = onNext,
            testTag = "puzzle_next_button",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
    }
}
