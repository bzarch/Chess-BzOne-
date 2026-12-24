package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Castle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.model.AiDifficulty
import com.example.core.model.AiPersonality
import com.example.core.model.BOSS_ROSTER
import com.example.core.model.GameCategory
import com.example.core.model.GameMode
import com.example.core.model.PieceColor
import com.example.core.model.PlayerSettings
import com.example.core.model.RenderMode
import com.example.core.ui.GlassBottomSheet
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.GlassSegmentedControl
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.ui.components.LocalTournamentSheet
import com.example.ui.theme.GrandmasterAccent

@Composable
fun PlayHubScreen(
    settings: PlayerSettings,
    highestBossStage: Int,
    highestSurvivalWave: Int,
    onLaunchMode: (GameMode, PieceColor, AiDifficulty, AiPersonality, Int, Int, Int, Boolean) -> Unit,
    onOpenCustomArena: () -> Unit,
    onOpenPuzzles: () -> Unit,
    onOpenOpeningTrainer: () -> Unit,
    onOpenCoordTrainer: () -> Unit = {},
    onOpenStoryMode: () -> Unit = {},
    onOpenCharacterGallery: () -> Unit = {},
    onSetRenderMode: ((RenderMode) -> Unit)? = null,
    onUpdateSettings: ((PlayerSettings) -> PlayerSettings) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    var setupMode by remember { mutableStateOf<GameMode?>(null) }
    var showLocalTournament by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<GameCategory?>(null) } // null = All

    val matchesFilter: (GameMode) -> Boolean = { mode ->
        val q = searchQuery.trim().lowercase()
        val catOk = selectedCategory == null || mode.category == selectedCategory
        val qOk = q.isEmpty() ||
            mode.titleId.lowercase().contains(q) ||
            mode.titleEn.lowercase().contains(q) ||
            mode.descId.lowercase().contains(q) ||
            mode.descEn.lowercase().contains(q)
        catOk && qOk
    }

    val classicModes = remember(searchQuery, selectedCategory) {
        GameMode.entries.filter { it.category == GameCategory.CLASSIC && matchesFilter(it) }
    }
    val variantModes = remember(searchQuery, selectedCategory) {
        GameMode.entries.filter { it.category == GameCategory.VARIANTS && matchesFilter(it) }
    }
    val bzoneModes = remember(searchQuery, selectedCategory) {
        GameMode.entries.filter { it.category == GameCategory.BZONE_ARENA && matchesFilter(it) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassNavigationBar(
                title = s.navPlay,
                subtitle = if (s.isIndonesian) "Classic, Chess Variants & BZONE Original" else "Classic, Chess Variants & BZONE Original",
                modifier = Modifier.padding(horizontal = 0.dp)
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(10.dp))

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        if (s.isIndonesian) "Cari mode permainan..." else "Search game modes...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = GrandmasterAccent)
                },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                Icons.Rounded.Clear,
                                contentDescription = if (s.isIndonesian) "Hapus pencarian" else "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GrandmasterAccent,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mode_search_input")
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudioChip(
                    label = if (s.isIndonesian) "Semua" else "All",
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null }
                )
                StudioChip(
                    label = "Classic",
                    selected = selectedCategory == GameCategory.CLASSIC,
                    onClick = { selectedCategory = GameCategory.CLASSIC }
                )
                StudioChip(
                    label = "Variants",
                    selected = selectedCategory == GameCategory.VARIANTS,
                    onClick = { selectedCategory = GameCategory.VARIANTS }
                )
                StudioChip(
                    label = "BZONE Original",
                    selected = selectedCategory == GameCategory.BZONE_ARENA,
                    onClick = { selectedCategory = GameCategory.BZONE_ARENA }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLocalTournament = true }
                    .testTag("play_local_tournament_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = GrandmasterAccent,
                        modifier = Modifier.size(30.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (s.isIndonesian) "Turnamen Lokal (4 / 8 / 16)" else "Local Tournament (4 / 8 / 16)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (s.isIndonesian) {
                                "Lawan rival Indo & Anime offline • Trofi: ${settings.trophiesWon}"
                            } else {
                                "Play Indo & Anime AI rivals offline • Trophies: ${settings.trophiesWon}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = GrandmasterAccent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ModeGridTile(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    title = "Story Mode",
                    desc = if (s.isIndonesian) "8 bab rival Indo, Jepang & Cyber." else "8 Indo, Japan & Cyber chapters.",
                    badge = "8 Bab",
                    onClick = onOpenStoryMode,
                    testTag = "play_open_story_mode",
                    modifier = Modifier.weight(1f)
                )
                ModeGridTile(
                    icon = Icons.Rounded.Groups,
                    title = if (s.isIndonesian) "Galeri Karakter" else "Character Gallery",
                    desc = if (s.isIndonesian) "Profil, kutipan & Bond Lv 1–5." else "Bios, quotes & Bond Lv 1–5.",
                    badge = "12 Hero",
                    onClick = onOpenCharacterGallery,
                    testTag = "play_open_character_gallery",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Section 1: Classic Chess
        if (classicModes.isNotEmpty()) {
            item { SectionHeader(s.catClassic, "${classicModes.size}") }
            items(classicModes.chunked(2)) { pair ->
                ModeGridRow(pair, s.isIndonesian, highestBossStage, highestSurvivalWave) { mode ->
                    if (mode == GameMode.CUSTOM_ARENA) onOpenCustomArena() else setupMode = mode
                }
            }
        }

        // Section 2: Chess Variants
        if (variantModes.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                SectionHeader(s.catVariants, "${variantModes.size}")
            }
            items(variantModes.chunked(2)) { pair ->
                ModeGridRow(pair, s.isIndonesian, highestBossStage, highestSurvivalWave) { mode ->
                    if (mode == GameMode.CUSTOM_ARENA) onOpenCustomArena() else setupMode = mode
                }
            }
        }

        // Section 3: BZONE Original
        if (bzoneModes.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                SectionHeader(s.catBzone, "${bzoneModes.size}")
            }
            items(bzoneModes.chunked(2)) { pair ->
                ModeGridRow(pair, s.isIndonesian, highestBossStage, highestSurvivalWave) { mode ->
                    if (mode == GameMode.CUSTOM_ARENA) onOpenCustomArena() else setupMode = mode
                }
            }
        }

        if (classicModes.isEmpty() && variantModes.isEmpty() && bzoneModes.isEmpty()) {
            item {
                LiquidGlassCard {
                    Text(
                        if (s.isIndonesian) "Tidak ada mode yang cocok dengan pencarian." else "No modes match your search.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Training shortcuts
        if (selectedCategory == null && searchQuery.isBlank()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                SectionHeader(s.catTraining, "3")
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ModeGridTile(
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        title = "Opening Trainer",
                        desc = if (s.isIndonesian) "Pelajari 18 pembukaan klasik." else "Practice 18 classic openings.",
                        badge = "18 ECO",
                        onClick = onOpenOpeningTrainer,
                        testTag = "open_opening_trainer",
                        modifier = Modifier.weight(1f)
                    )
                    ModeGridTile(
                        icon = Icons.Rounded.Extension,
                        title = "Puzzle & Academy",
                        desc = if (s.isIndonesian) "31+ taktik & 10 pelajaran." else "31+ tactics & 10 lessons.",
                        badge = "Belajar",
                        onClick = onOpenPuzzles,
                        testTag = "open_puzzle_arena",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ModeGridTile(
                    icon = Icons.Rounded.Edit,
                    title = if (s.isIndonesian) "Latihan Koordinat (C / F)" else "Coordinate Trainer",
                    desc = if (s.isIndonesian) "Kuis cepat 30/60 dtk petak A–H & nama bidak ID/EN." else "30/60s square quiz & piece names.",
                    badge = if (settings.coordTrainerBestScore > 0) "Best ${settings.coordTrainerBestScore}" else "Baru",
                    onClick = onOpenCoordTrainer,
                    testTag = "open_coord_trainer",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showLocalTournament) {
        LocalTournamentSheet(
            settings = settings,
            onUpdateSettings = onUpdateSettings,
            onLaunchBracketMatch = { rival ->
                showLocalTournament = false
                onLaunchMode(
                    GameMode.STANDARD,
                    rival.playerColor,
                    rival.difficulty,
                    rival.personality,
                    300,
                    3,
                    0,
                    false
                )
            },
            onDismiss = { showLocalTournament = false }
        )
    }

    setupMode?.let { mode ->
        MatchSetupSheet(
            mode = mode,
            settings = settings,
            highestBossStage = highestBossStage,
            onDismiss = { setupMode = null },
            onUpdateSettings = onUpdateSettings,
            onStart = { finalMode, side, diff, pers, stage, timeSec, incSec, chosenRender, localPvp ->
                onSetRenderMode?.invoke(chosenRender)
                setupMode = null
                onLaunchMode(finalMode, side, diff, pers, stage, timeSec, incSec, localPvp)
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String, count: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = count,
            style = MaterialTheme.typography.labelMedium,
            color = GrandmasterAccent
        )
    }
}

@Composable
private fun ModeGridRow(
    pair: List<GameMode>,
    isIndonesian: Boolean,
    highestBossStage: Int,
    highestSurvivalWave: Int,
    onSelect: (GameMode) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        pair.forEach { mode ->
            val badge = when (mode) {
                GameMode.BOSS_RUSH -> "Stage $highestBossStage"
                GameMode.SURVIVAL -> "Wave $highestSurvivalWave"
                else -> mode.difficultyTag
            }
            ModeGridTile(
                icon = iconForMode(mode),
                title = if (isIndonesian) mode.titleId else mode.titleEn,
                desc = if (isIndonesian) mode.descId else mode.descEn,
                badge = badge,
                onClick = { onSelect(mode) },
                testTag = "mode_card_${mode.name.lowercase()}",
                modifier = Modifier.weight(1f)
            )
        }
        if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ModeGridTile(
    icon: ImageVector,
    title: String,
    desc: String,
    badge: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier
            .height(142.dp)
            .testTag(testTag),
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = GrandmasterAccent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = desc,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun iconForMode(mode: GameMode): ImageVector = when (mode) {
    GameMode.STANDARD -> Icons.Rounded.Castle
    GameMode.BLITZ -> Icons.Rounded.Bolt
    GameMode.RAPID -> Icons.Rounded.Timer
    GameMode.LOCAL_MULTIPLAYER -> Icons.Rounded.Group
    GameMode.AI_VS_AI -> Icons.Rounded.SmartToy
    GameMode.CHESS_960 -> Icons.Rounded.Shuffle
    GameMode.KING_OF_THE_HILL -> Icons.Rounded.Flag
    GameMode.THREE_CHECK -> Icons.Rounded.Speed
    GameMode.CRAZYHOUSE -> Icons.Rounded.SwapHoriz
    GameMode.ATOMIC -> Icons.Rounded.LocalFireDepartment
    GameMode.ANTICHESS -> Icons.AutoMirrored.Rounded.TrendingUp
    GameMode.HORDE -> Icons.Rounded.Groups
    GameMode.RACING_KINGS -> Icons.Rounded.EmojiEvents
    GameMode.CAPABLANCA -> Icons.Rounded.SportsEsports
    GameMode.BZONE_POWER -> Icons.Rounded.AutoFixHigh
    GameMode.MYSTERY_CHESS -> Icons.Rounded.QuestionMark
    GameMode.FOG_OF_WAR -> Icons.Rounded.VisibilityOff
    GameMode.EVOLUTION_CHESS -> Icons.Rounded.Casino
    GameMode.BOSS_RUSH -> Icons.Rounded.Psychology
    GameMode.SURVIVAL -> Icons.Rounded.Shield
    GameMode.CUSTOM_ARENA -> Icons.Rounded.Edit
}

@Composable
internal fun MatchSetupSheet(
    mode: GameMode,
    settings: PlayerSettings,
    highestBossStage: Int,
    onDismiss: () -> Unit,
    onUpdateSettings: ((PlayerSettings) -> PlayerSettings) -> Unit = {},
    onStart: (GameMode, PieceColor, AiDifficulty, AiPersonality, Int, Int, Int, RenderMode, Boolean) -> Unit
) {
    val s = LocalBzoneStrings.current
    val canSwitchOpponent = mode != GameMode.AI_VS_AI &&
        mode != GameMode.BOSS_RUSH &&
        mode != GameMode.SURVIVAL &&
        mode != GameMode.CUSTOM_ARENA &&
        mode != GameMode.LOCAL_MULTIPLAYER
    var opponentIdx by remember { mutableIntStateOf(if (mode.isLocalPvp) 1 else 0) } // 0 = AI, 1 = Local 1v1 Offline
    val isLocalPvp = mode.isLocalPvp || (canSwitchOpponent && opponentIdx == 1)
    val effectiveMode = if (mode == GameMode.STANDARD && isLocalPvp) GameMode.LOCAL_MULTIPLAYER else mode
    var p1Input by remember { mutableStateOf(settings.player1Name) }
    var p2Input by remember { mutableStateOf(settings.player2Name) }
    var tabletopChecked by remember { mutableStateOf(settings.tabletopMode) }

    val supportsAi = !isLocalPvp
    val supportsSideChoice = !isLocalPvp && !effectiveMode.isAiVsAi
    val supportsClock = !effectiveMode.isAiVsAi && effectiveMode != GameMode.BOSS_RUSH && effectiveMode != GameMode.SURVIVAL

    var diffIdx by remember { mutableIntStateOf(settings.aiDifficulty.ordinal) }
    var persIdx by remember { mutableIntStateOf(settings.aiPersonality.ordinal) }
    var sideIdx by remember { mutableIntStateOf(0) } // 0=White, 1=Black, 2=Random
    var bossStage by remember { mutableIntStateOf(highestBossStage.coerceIn(1, BOSS_ROSTER.size)) }
    var renderIdx by remember { mutableIntStateOf(if (settings.renderMode == RenderMode.MODE_3D) 1 else 0) }

    val timePresets = remember {
        listOf(
            Triple("Off", 0, 0),
            Triple("1+0", 60, 0),
            Triple("2+1", 120, 1),
            Triple("3+2", 180, 2),
            Triple("5+3", 300, 3),
            Triple("10+0", 600, 0),
            Triple("15+10", 900, 10),
            Triple("30+0", 1800, 0),
            Triple("Custom", -1, 0)
        )
    }
    var customMinutes by remember { mutableIntStateOf(7) }
    var customIncrement by remember { mutableIntStateOf(5) }
    var timeIdx by remember {
        mutableIntStateOf(
            timePresets.indexOfFirst { it.second == mode.defaultTimeSec && it.third == mode.defaultIncrementSec }
                .takeIf { it >= 0 } ?: 0
        )
    }

    GlassBottomSheet(onDismiss = onDismiss) {
        Text(
            text = if (s.isIndonesian) mode.titleId else mode.titleEn,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (s.isIndonesian) mode.descId else mode.descEn,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (canSwitchOpponent) {
            SetupLabel(if (s.isIndonesian) "Lawan (Offline)" else "Opponent (Offline)")
            GlassSegmentedControl(
                options = listOf(s.vsAi, if (s.isIndonesian) "1v1 Offline" else "1v1 Local"),
                selectedIndex = opponentIdx,
                onSelect = { opponentIdx = it }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (isLocalPvp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = p1Input,
                    onValueChange = { p1Input = it.take(18) },
                    label = { Text(if (s.isIndonesian) "Nama P1 (Putih)" else "P1 Name (White)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("setup_p1_name")
                )
                OutlinedTextField(
                    value = p2Input,
                    onValueChange = { p2Input = it.take(18) },
                    label = { Text(if (s.isIndonesian) "Nama P2 (Hitam)" else "P2 Name (Black)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("setup_p2_name")
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            com.example.core.ui.GlassToggle(
                label = if (s.isIndonesian) "Mode Meja (Tabletop 180°)" else "Tabletop Mode (180°)",
                subtitle = if (s.isIndonesian) "Putar panel pemain atas agar nyaman berhadapan" else "Rotate top bar for face-to-face play",
                checked = tabletopChecked,
                onCheckedChange = { tabletopChecked = it },
                testTag = "setup_tabletop_toggle"
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (supportsAi && mode != GameMode.BOSS_RUSH && mode != GameMode.SURVIVAL) {
            SetupLabel(s.aiDifficulty)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiDifficulty.entries.forEachIndexed { idx, d ->
                    StudioChip(
                        label = if (s.isIndonesian) d.labelId else d.title,
                        selected = diffIdx == idx,
                        onClick = { diffIdx = idx }
                    )
                }
            }
            if (AiDifficulty.entries[diffIdx] == AiDifficulty.ADAPTIVE) {
                Text(
                    text = if (s.isIndonesian) {
                        "Level adaptif saat ini: ${settings.adaptiveAiLevel}/6 (menyesuaikan hasil laga lokal)."
                    } else {
                        "Current adaptive level: ${settings.adaptiveAiLevel}/6 (adjusts from local results)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = GrandmasterAccent
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            SetupLabel(s.aiPersonality)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiPersonality.entries.forEachIndexed { idx, p ->
                    StudioChip(
                        label = if (s.isIndonesian) p.labelId else p.title,
                        selected = persIdx == idx,
                        onClick = { persIdx = idx }
                    )
                }
            }
            val activePers = AiPersonality.entries[persIdx]
            Text(
                text = if (s.isIndonesian) activePers.descId else activePers.descEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (mode == GameMode.BOSS_RUSH) {
            SetupLabel("Boss Stage")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BOSS_ROSTER.forEach { boss ->
                    StudioChip(
                        label = "${boss.stage}. ${boss.name}",
                        selected = bossStage == boss.stage,
                        onClick = { bossStage = boss.stage }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (supportsSideChoice) {
            SetupLabel(s.sideChoice)
            GlassSegmentedControl(
                options = listOf(s.white, s.black, s.random),
                selectedIndex = sideIdx,
                onSelect = { sideIdx = it }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (supportsClock) {
            SetupLabel(if (s.isIndonesian) "Waktu Pertandingan" else "Time Control")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                timePresets.forEachIndexed { idx, (label, _, _) ->
                    StudioChip(
                        label = label,
                        selected = timeIdx == idx,
                        onClick = { timeIdx = idx }
                    )
                }
            }
            if (timePresets[timeIdx].second == -1) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (s.isIndonesian) "Custom: $customMinutes menit + $customIncrement dtk" else "Custom: ${customMinutes}m + ${customIncrement}s",
                    style = MaterialTheme.typography.bodySmall,
                    color = GrandmasterAccent
                )
                androidx.compose.material3.Slider(
                    value = customMinutes.toFloat(),
                    onValueChange = { customMinutes = it.toInt().coerceIn(1, 60) },
                    valueRange = 1f..60f
                )
                androidx.compose.material3.Slider(
                    value = customIncrement.toFloat(),
                    onValueChange = { customIncrement = it.toInt().coerceIn(0, 30) },
                    valueRange = 0f..30f
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        SetupLabel(s.renderMode)
        GlassSegmentedControl(
            options = listOf("2D", "3D"),
            selectedIndex = renderIdx,
            onSelect = { renderIdx = it }
        )

        Spacer(modifier = Modifier.height(18.dp))
        LiquidGlassButton(
            text = s.startMatch,
            icon = Icons.Rounded.PlayArrow,
            testTag = "launch_match_button",
            onClick = {
                val side = when (sideIdx) {
                    1 -> PieceColor.BLACK
                    2 -> if (kotlin.random.Random.nextBoolean()) PieceColor.WHITE else PieceColor.BLACK
                    else -> PieceColor.WHITE
                }
                val preset = if (supportsClock) timePresets[timeIdx] else Triple("Off", 0, 0)
                val timeSec = if (preset.second == -1) customMinutes * 60 else preset.second
                val incSec = if (preset.second == -1) customIncrement else preset.third
                if (isLocalPvp) {
                    onUpdateSettings {
                        it.copy(
                            player1Name = p1Input.trim(),
                            player2Name = p2Input.trim(),
                            tabletopMode = tabletopChecked
                        )
                    }
                }
                onStart(
                    effectiveMode,
                    side,
                    AiDifficulty.entries[diffIdx],
                    AiPersonality.entries[persIdx],
                    bossStage,
                    timeSec,
                    incSec,
                    if (renderIdx == 1) RenderMode.MODE_3D else RenderMode.MODE_2D,
                    isLocalPvp
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SetupLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(6.dp))
}

@Composable
private fun StudioChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = GrandmasterAccent.copy(alpha = 0.2f),
            selectedLabelColor = MaterialTheme.colorScheme.onSurface,
            containerColor = MaterialTheme.colorScheme.background,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outline,
            selectedBorderColor = GrandmasterAccent.copy(alpha = 0.65f)
        )
    )
}
