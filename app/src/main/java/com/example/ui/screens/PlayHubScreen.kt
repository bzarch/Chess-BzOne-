package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.model.AiDifficulty
import com.example.core.model.AiPersonality
import com.example.core.model.BOSS_ROSTER
import com.example.core.model.BoardTheme
import com.example.core.model.GameCategory
import com.example.core.model.GameMode
import com.example.core.model.PieceColor
import com.example.core.model.PlayerSettings
import com.example.core.ui.GlassBadge
import com.example.core.ui.GlassBottomSheet
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.GlassSegmentedControl
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.renderer2d.MiniBoardPreview
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftSilver

@Composable
fun PlayHubScreen(
    settings: PlayerSettings,
    highestBossStage: Int,
    highestSurvivalWave: Int,
    onLaunchMode: (GameMode, PieceColor, AiDifficulty, AiPersonality, Int, Int, Int) -> Unit,
    onOpenCustomArena: () -> Unit,
    onOpenPuzzles: () -> Unit,
    onOpenOpeningTrainer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    var selectedCategory by remember { mutableStateOf(GameCategory.CLASSIC) }
    var setupMode by remember { mutableStateOf<GameMode?>(null) }

    val modesForCategory = remember(selectedCategory) {
        GameMode.entries.filter { it.category == selectedCategory }
    }

    Column(modifier = modifier.fillMaxSize()) {
        GlassNavigationBar(
            title = if (s.isIndonesian) "Arena Bermain" else "Play Arena",
            subtitle = if (s.isIndonesian) "Klasik, Varian, BZONE & Pelatihan" else "Classic, Variants, BZONE & Training"
        )

        // Category pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GameCategory.entries.forEach { cat ->
                val selected = cat == selectedCategory
                FilterChip(
                    selected = selected,
                    onClick = { selectedCategory = cat },
                    label = {
                        Text(
                            if (s.isIndonesian) cat.titleId else cat.titleEn,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("play_cat_${cat.name.lowercase()}"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricCyan.copy(alpha = 0.24f),
                        selectedLabelColor = PearlWhite,
                        containerColor = Color(0x6613223B),
                        labelColor = SoftSilver
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = if (selected) ElectricCyan else Color(0x33FFFFFF)
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectedCategory == GameCategory.TRAINING) {
                item {
                    TrainingCard(
                        title = "Chess Puzzle Arena",
                        desc = if (s.isIndonesian) "Checkmate, Fork, Pin, Skewer, Endgame & Daily Challenge." else "Checkmate, Fork, Pin, Skewer, Endgame & Daily Challenge.",
                        badge = "11+ Puzzles",
                        accent = EmeraldWin,
                        onClick = onOpenPuzzles
                    )
                }
                item {
                    TrainingCard(
                        title = "AI Coach & Analysis",
                        desc = if (s.isIndonesian) "Mainkan Standard Chess dengan petunjuk taktis & evaluasi langkah otomatis." else "Play Standard Chess with live coach hints & post-match analysis.",
                        badge = "Offline Coach",
                        accent = ElectricCyan,
                        onClick = { setupMode = GameMode.STANDARD }
                    )
                }
                item {
                    TrainingCard(
                        title = "Opening Trainer",
                        desc = if (s.isIndonesian) "Pelajari 8 pembukaan klasik berstandar ECO langkah demi langkah dengan petunjuk interaktif." else "Learn 8 classic ECO openings step by step with interactive move hints.",
                        badge = "8 ECO Lines",
                        accent = RoyalViolet,
                        onClick = onOpenOpeningTrainer
                    )
                }
                item {
                    TrainingCard(
                        title = if (s.isIndonesian) "Latihan Endgame" else "Endgame Drills",
                        desc = if (s.isIndonesian) "Asah teknik skakmat menteri, benteng, dan promosi pion." else "Sharpen queen mates, rook endings, and pawn promotions.",
                        badge = "Mastery",
                        accent = AmberWarn,
                        onClick = onOpenPuzzles
                    )
                }
            } else {
                items(modesForCategory, key = { it.name }) { mode ->
                    val accent = when (mode.category) {
                        GameCategory.BZONE_ARENA -> RoyalViolet
                        GameCategory.VARIANTS -> ElectricCyan
                        else -> Color(0xFF38BDF8)
                    }
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mode_card_${mode.name.lowercase()}"),
                        accentBorder = mode == GameMode.BZONE_POWER,
                        accentColor = accent,
                        contentPadding = PaddingValues(14.dp),
                        onClick = {
                            if (mode == GameMode.CUSTOM_ARENA) onOpenCustomArena()
                            else setupMode = mode
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MiniBoardPreview(
                                theme = when (mode.category) {
                                    GameCategory.BZONE_ARENA -> BoardTheme.CYBER_NEON
                                    GameCategory.VARIANTS -> BoardTheme.ROYAL_GOLD
                                    else -> settings.boardTheme
                                },
                                accent = accent,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (s.isIndonesian) mode.titleId else mode.titleEn,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PearlWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    GlassBadge(text = mode.difficultyTag, color = accent)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (s.isIndonesian) mode.descId else mode.descEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SoftSilver,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (mode == GameMode.BOSS_RUSH) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (s.isIndonesian) "Stage terbuka: $highestBossStage/${BOSS_ROSTER.size}" else "Unlocked stage: $highestBossStage/${BOSS_ROSTER.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberWarn
                                    )
                                } else if (mode == GameMode.SURVIVAL) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (s.isIndonesian) "Rekor Wave: $highestSurvivalWave" else "Best Wave: $highestSurvivalWave",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldWin
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    setupMode?.let { mode ->
        MatchSetupSheet(
            mode = mode,
            defaultDiff = settings.aiDifficulty,
            defaultPers = settings.aiPersonality,
            highestBossStage = highestBossStage,
            onDismiss = { setupMode = null },
            onStart = { side, diff, pers, stage, timeSec, incSec ->
                setupMode = null
                onLaunchMode(mode, side, diff, pers, stage, timeSec, incSec)
            }
        )
    }
}

@Composable
private fun TrainingCard(
    title: String,
    desc: String,
    badge: String,
    accent: Color,
    onClick: () -> Unit
) {
    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentBorder = true,
        accentColor = accent,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (accent == EmeraldWin) Icons.Rounded.Extension
                else if (accent == ElectricCyan) Icons.Rounded.Psychology
                else Icons.Rounded.School,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(title, style = MaterialTheme.typography.titleLarge, color = PearlWhite)
                    GlassBadge(badge, accent)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(desc, style = MaterialTheme.typography.bodyMedium, color = SoftSilver)
            }
        }
    }
}

@Composable
private fun MatchSetupSheet(
    mode: GameMode,
    defaultDiff: AiDifficulty,
    defaultPers: AiPersonality,
    highestBossStage: Int,
    onDismiss: () -> Unit,
    onStart: (PieceColor, AiDifficulty, AiPersonality, Int, Int, Int) -> Unit
) {
    val s = LocalBzoneStrings.current
    var sideIndex by remember { mutableIntStateOf(0) } // 0=White, 1=Random, 2=Black
    var diff by remember { mutableStateOf(defaultDiff) }
    var pers by remember { mutableStateOf(defaultPers) }
    var bossStage by remember { mutableIntStateOf(1) }
    val timePresets = remember {
        listOf(
            Triple("Off", 0, 0),
            Triple("1+0", 60, 0),
            Triple("3+2", 180, 2),
            Triple("5+3", 300, 3),
            Triple("10+0", 600, 0),
            Triple("15+10", 900, 10)
        )
    }
    var selectedTime by remember(mode) {
        mutableStateOf(mode.defaultTimeSec to mode.defaultIncrementSec)
    }

    GlassBottomSheet(onDismiss = onDismiss) {
        Text(
            text = if (s.isIndonesian) mode.titleId else mode.titleEn,
            style = MaterialTheme.typography.headlineLarge,
            color = PearlWhite
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (s.isIndonesian) mode.rulesId else mode.rulesEn,
            style = MaterialTheme.typography.bodyMedium,
            color = SoftSilver
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (!mode.isLocalPvp && !mode.isAiVsAi) {
            Text(s.sideChoice, style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
            Spacer(modifier = Modifier.height(8.dp))
            GlassSegmentedControl(
                options = listOf(s.white, s.random, s.black),
                selectedIndex = sideIndex,
                onSelect = { sideIndex = it },
                testTagPrefix = "setup_side"
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (mode == GameMode.BOSS_RUSH) {
            Text("Boss Stage", style = MaterialTheme.typography.labelLarge, color = AmberWarn)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BOSS_ROSTER.forEach { boss ->
                    val unlocked = boss.stage <= highestBossStage
                    FilterChip(
                        enabled = unlocked,
                        selected = bossStage == boss.stage,
                        onClick = { bossStage = boss.stage },
                        label = { Text("${boss.stage}. ${boss.name}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberWarn.copy(alpha = 0.25f),
                            selectedLabelColor = PearlWhite
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        } else if (!mode.isLocalPvp && mode != GameMode.SURVIVAL) {
            Text(s.aiDifficulty, style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiDifficulty.entries.forEach { d ->
                    FilterChip(
                        selected = diff == d,
                        onClick = { diff = d },
                        label = { Text(d.title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan.copy(alpha = 0.25f),
                            selectedLabelColor = PearlWhite,
                            containerColor = Color(0x6613223B),
                            labelColor = SoftSilver
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(s.aiPersonality, style = MaterialTheme.typography.labelLarge, color = RoyalViolet)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiPersonality.entries.forEach { p ->
                    FilterChip(
                        selected = pers == p,
                        onClick = { pers = p },
                        label = { Text(p.title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalViolet.copy(alpha = 0.25f),
                            selectedLabelColor = PearlWhite,
                            containerColor = Color(0x6613223B),
                            labelColor = SoftSilver
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        Text(
            if (s.isIndonesian) "Kontrol Waktu" else "Time Control",
            style = MaterialTheme.typography.labelLarge,
            color = EmeraldWin
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            timePresets.forEach { (label, sec, inc) ->
                val isSelected = selectedTime.first == sec && selectedTime.second == inc
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedTime = sec to inc },
                    label = { Text(label, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldWin.copy(alpha = 0.25f),
                        selectedLabelColor = PearlWhite,
                        containerColor = Color(0x6613223B),
                        labelColor = SoftSilver
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))

        LiquidGlassButton(
            text = s.startMatch,
            icon = Icons.Rounded.PlayArrow,
            onClick = {
                val chosenSide = when (sideIndex) {
                    2 -> PieceColor.BLACK
                    1 -> if (kotlin.random.Random.nextBoolean()) PieceColor.WHITE else PieceColor.BLACK
                    else -> PieceColor.WHITE
                }
                onStart(chosenSide, diff, pers, bossStage, selectedTime.first, selectedTime.second)
            },
            testTag = "start_match_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}
