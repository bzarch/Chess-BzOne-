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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.model.AcademyLesson
import com.example.core.model.PieceColor
import com.example.core.model.PlayerSettings
import com.example.core.model.PuzzleItem
import com.example.core.model.Square
import com.example.core.ui.GlassBadge
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.GlassSegmentedControl
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.puzzle.AcademyCatalog
import com.example.puzzle.PuzzleCatalog
import com.example.renderer2d.ChessBoard2D
import com.example.ui.AcademyUiState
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
    academyState: AcademyUiState = AcademyUiState(),
    settings: PlayerSettings,
    solvedIds: List<String>,
    completedAcademyIds: List<String> = emptyList(),
    missedIds: List<String> = emptyList(),
    puzzleStreak: Int,
    onSelectCategory: (String) -> Unit,
    onSelectPuzzle: (PuzzleItem) -> Unit,
    onSquareTap: (Square) -> Unit,
    onHint: () -> Unit,
    onSolution: () -> Unit,
    onNext: () -> Unit,
    onSelectAcademyLesson: (AcademyLesson) -> Unit = {},
    onAcademySquareTap: (Square) -> Unit = {},
    onAcademyHint: () -> Unit = {},
    onNextAcademyLesson: () -> Unit = {},
    onOpenCoordTrainer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Puzzle, 1 = Academy
    val filtered = remember(uiState.selectedCategory, missedIds) {
        when (uiState.selectedCategory) {
            "All" -> PuzzleCatalog.ALL_PUZZLES
            "Retry" -> PuzzleCatalog.ALL_PUZZLES.filter { it.id in missedIds }
            else -> PuzzleCatalog.ALL_PUZZLES.filter { it.category == uiState.selectedCategory }
        }
    }
    val active = uiState.activePuzzle
    val dailyId = remember { PuzzleCatalog.getDailyPuzzle().id }
    val lesson = academyState.activeLesson

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 104.dp)
    ) {
        GlassNavigationBar(
            title = if (activeTab == 0) s.navPuzzle else if (s.isIndonesian) "Akademi Catur" else "Chess Academy",
            subtitle = if (activeTab == 0) {
                "${solvedIds.size}/${PuzzleCatalog.ALL_PUZZLES.size} selesai  •  Streak $puzzleStreak"
            } else {
                "${completedAcademyIds.size}/${AcademyCatalog.LESSONS.size} modul selesai"
            },
            trailing = {
                GlassBadge(
                    text = if (activeTab == 0) "+${active.xpReward} XP" else "+${lesson.xpReward} XP",
                    color = GrandmasterAccent
                )
            }
        )
        HorizontalDivider(color = GrandmasterDivider, modifier = Modifier.padding(horizontal = 16.dp))

        Spacer(modifier = Modifier.height(10.dp))

        // Puzzle | Academy Segmented Tabs
        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            GlassSegmentedControl(
                options = listOf("Puzzle", if (s.isIndonesian) "Akademi" else "Academy"),
                selectedIndex = activeTab,
                onSelect = { activeTab = it },
                testTagPrefix = "puzzle_tab"
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LiquidGlassButton(
            text = if (s.isIndonesian) "Latihan Koordinat (C / F) & Bidak" else "Coordinate & Piece Trainer",
            icon = Icons.Rounded.AutoAwesome,
            primary = false,
            height = 48.dp,
            onClick = onOpenCoordTrainer,
            testTag = "puzzle_open_coord_trainer",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (activeTab == 1) {
            // Academy Module Selector Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AcademyCatalog.LESSONS.forEachIndexed { idx, item ->
                    val isSelected = item.id == lesson.id
                    val isDone = item.id in completedAcademyIds
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectAcademyLesson(item) },
                        leadingIcon = if (isDone) {
                            { Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldWin) }
                        } else null,
                        label = { Text("${idx + 1}. ${item.moduleTag}", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GrandmasterAccent.copy(alpha = 0.2f),
                            selectedLabelColor = GrandmasterTextPrimary,
                            containerColor = GrandmasterBg,
                            labelColor = GrandmasterTextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = GrandmasterDivider,
                            selectedBorderColor = GrandmasterAccent.copy(alpha = 0.65f)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Active Lesson Card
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
                        text = if (s.isIndonesian) lesson.titleId else lesson.titleEn,
                        style = MaterialTheme.typography.titleLarge,
                        color = GrandmasterTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    GlassBadge(text = lesson.moduleTag, color = GrandmasterAccent)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (s.isIndonesian) lesson.summaryId else lesson.summaryEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GrandmasterTextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (s.isIndonesian) "Tugas: ${lesson.instructionId}" else "Task: ${lesson.instructionEn}",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                ChessBoard2D(
                    state = academyState.gameState,
                    selectedSquare = academyState.selectedSquare,
                    legalMoves = academyState.legalMoves,
                    theme = settings.boardTheme,
                    pieceTheme = settings.pieceTheme,
                    flipped = false,
                    showLegalHints = true,
                    showCoordinates = settings.showCoordinates,
                    coordinateStyle = settings.coordinateStyle,
                    pieceLabelStyle = settings.pieceLabelStyle,
                    useIndonesianNotation = settings.useIndonesianNotation,
                    reduceAnimations = settings.reduceAnimations,
                    onSquareTap = onAcademySquareTap,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (academyState.feedback) {
                "done" -> LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    accentBorder = true,
                    accentColor = EmeraldWin,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text(
                        text = if (s.isIndonesian) "Pelajaran Selesai!" else "Lesson Complete!",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldWin
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (s.isIndonesian) lesson.completionId else lesson.completionEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = GrandmasterTextPrimary
                    )
                }
                "wrong" -> LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    accentBorder = true,
                    accentColor = CrimsonCheck,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text(
                        text = if (s.isIndonesian) "Belum sesuai instruksi. Coba lagi atau buka petunjuk." else "Not quite the instructed move. Try again or tap Hint.",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrimsonCheck
                    )
                }
                else -> if (academyState.showHint) {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        accentBorder = true,
                        accentColor = AmberWarn,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Text(
                            text = if (s.isIndonesian) lesson.hintId else lesson.hintEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = GrandmasterTextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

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
                    onClick = onAcademyHint,
                    testTag = "academy_hint_button",
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Modul Berikutnya" else "Next Lesson",
                    icon = Icons.Rounded.SkipNext,
                    onClick = onNextAcademyLesson,
                    testTag = "academy_next_button",
                    modifier = Modifier.weight(1f)
                )
            }
            return@Column
        }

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
                showCoordinates = settings.showCoordinates,
                coordinateStyle = settings.coordinateStyle,
                pieceLabelStyle = settings.pieceLabelStyle,
                useIndonesianNotation = settings.useIndonesianNotation,
                reduceAnimations = settings.reduceAnimations,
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
