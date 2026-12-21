package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.ALL_ACHIEVEMENTS
import com.example.core.model.levelFromXp
import com.example.core.ui.GlassBadge
import com.example.core.ui.GlassIconCircleButton
import com.example.core.ui.GlassModal
import com.example.core.ui.GlassProgressBar
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.storage.MatchRecordEntity
import com.example.storage.PlayerProfileEntity
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftSilver

@Composable
fun StatsScreen(
    profile: PlayerProfileEntity?,
    history: List<MatchRecordEntity>,
    onEditProfile: (String, Int) -> Unit,
    onAnalyzeMatch: (MatchRecordEntity) -> Unit,
    onExportPgn: (String) -> Unit,
    onImportPgnOrFen: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val p = profile ?: PlayerProfileEntity()
    val (level, progress) = remember(p.xp) { levelFromXp(p.xp) }
    val unlockedSet = remember(p.unlockedAchievementsCsv) {
        p.unlockedAchievementsCsv.split(',').filter { it.isNotBlank() }.toSet()
    }
    val winRate = if (p.totalMatches > 0) (p.wins * 100 / p.totalMatches) else 0
    var showEditModal by remember { mutableStateOf(false) }
    var showImportModal by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Profile Header Card
        item {
            LiquidGlassCard(accentBorder = true, accentColor = ElectricCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(2.dp, Brush.linearGradient(listOf(ElectricCyan, RoyalViolet)), CircleShape)
                    ) {
                        Image(
                            painter = painterResource(
                                if (p.avatarIndex == 0) R.drawable.img_avatar_knight else R.drawable.img_avatar_queen
                            ),
                            contentDescription = "Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.displayName, style = MaterialTheme.typography.headlineMedium, color = PearlWhite)
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GlassBadge("Level $level", ElectricCyan)
                            GlassBadge("${p.xp} XP", RoyalViolet)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        GlassProgressBar(progress = progress, height = 7.dp)
                    }
                    GlassIconCircleButton(
                        icon = Icons.Rounded.Edit,
                        contentDescription = s.editName,
                        onClick = { showEditModal = true }
                    )
                }
            }
        }

        // Metrics Grid (2 rows of 3)
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(s.matchesPlayed, p.totalMatches.toString(), ElectricCyan, Modifier.weight(1f))
                StatTile(s.wins, p.wins.toString(), EmeraldWin, Modifier.weight(1f))
                StatTile(s.losses, p.losses.toString(), CrimsonCheck, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(s.winRate, "$winRate%", AmberWarn, Modifier.weight(1f))
                StatTile(s.bestStreak, p.bestStreak.toString(), RoyalViolet, Modifier.weight(1f))
                StatTile(s.puzzlesSolved, p.puzzlesSolved.toString(), ElectricCyan, Modifier.weight(1f))
            }
        }

        // Achievements
        item {
            Text(s.achievements, style = MaterialTheme.typography.headlineMedium, color = PearlWhite)
        }
        items(ALL_ACHIEVEMENTS, key = { it.id }) { ach ->
            val unlocked = ach.id in unlockedSet
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (unlocked) 1f else 0.58f),
                accentBorder = unlocked,
                accentColor = AmberWarn,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = if (unlocked) AmberWarn else SoftSilver,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (s.isIndonesian) ach.titleId else ach.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = PearlWhite
                        )
                        Text(
                            if (s.isIndonesian) ach.descId else ach.descEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftSilver
                        )
                    }
                    GlassBadge(
                        text = if (unlocked) "✓ ${ach.rewardText}" else "Locked",
                        color = if (unlocked) AmberWarn else SoftSilver
                    )
                }
            }
        }

        // Match History
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(s.matchHistory, style = MaterialTheme.typography.headlineMedium, color = PearlWhite)
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Impor PGN/FEN" else "Import PGN/FEN",
                    icon = Icons.Rounded.UploadFile,
                    primary = false,
                    height = 48.dp,
                    onClick = { showImportModal = true },
                    testTag = "import_pgn_fen_button"
                )
            }
        }
        if (history.isEmpty()) {
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.History, contentDescription = null, tint = SoftSilver, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(s.emptyHistory, style = MaterialTheme.typography.bodyMedium, color = SoftSilver)
                    }
                }
            }
        } else {
            items(history, key = { it.id }) { rec ->
                val resColor = when (rec.result) {
                    "WIN" -> EmeraldWin
                    "LOSS" -> CrimsonCheck
                    else -> AmberWarn
                }
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    onClick = { onAnalyzeMatch(rec) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(rec.modeId.replace('_', ' '), style = MaterialTheme.typography.titleMedium, color = PearlWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                GlassBadge(rec.result, resColor)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "${rec.opponentLabel} • ${rec.movesCount} moves • +${rec.xpEarned} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftSilver
                            )
                        }
                        GlassIconCircleButton(
                            icon = Icons.Rounded.Analytics,
                            contentDescription = s.reviewMatch,
                            onClick = { onAnalyzeMatch(rec) }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        GlassIconCircleButton(
                            icon = Icons.Rounded.Share,
                            contentDescription = "Export PGN",
                            onClick = { onExportPgn(rec.pgn) }
                        )
                    }
                }
            }
        }
    }

    if (showEditModal) {
        var nameInput by remember { mutableStateOf(p.displayName) }
        var avatarPick by remember { mutableIntStateOf(p.avatarIndex) }
        GlassModal(onDismiss = { showEditModal = false }) {
            Text(s.profileTitle, style = MaterialTheme.typography.headlineMedium, color = PearlWhite)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
            ) {
                listOf(0 to R.drawable.img_avatar_knight, 1 to R.drawable.img_avatar_queen).forEach { (idx, res) ->
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (avatarPick == idx) 3.dp else 1.dp,
                                color = if (avatarPick == idx) ElectricCyan else Color(0x44FFFFFF),
                                shape = CircleShape
                            )
                            .clickable { avatarPick = idx }
                    ) {
                        Image(
                            painter = painterResource(res),
                            contentDescription = "Avatar $idx",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it.take(20) },
                label = { Text(s.editName) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = Color(0x55FFFFFF),
                    focusedTextColor = PearlWhite,
                    unfocusedTextColor = PearlWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassButton(s.cancel, onClick = { showEditModal = false }, primary = false, modifier = Modifier.weight(1f))
                LiquidGlassButton(s.save, onClick = {
                    onEditProfile(nameInput.trim(), avatarPick)
                    showEditModal = false
                }, modifier = Modifier.weight(1f))
            }
        }
    }

    if (showImportModal) {
        var rawInput by remember { mutableStateOf("") }
        var importError by remember { mutableStateOf(false) }
        GlassModal(onDismiss = { showImportModal = false }) {
            Text(
                if (s.isIndonesian) "Impor PGN atau FEN" else "Import PGN or FEN",
                style = MaterialTheme.typography.headlineMedium,
                color = PearlWhite
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                if (s.isIndonesian) {
                    "Tempel notasi PGN untuk dianalisis atau string FEN untuk dibuka di Custom Arena."
                } else {
                    "Paste PGN notation to analyze or a FEN string to open in Custom Arena."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = SoftSilver
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = rawInput,
                onValueChange = {
                    rawInput = it
                    importError = false
                },
                label = { Text("PGN / FEN") },
                minLines = 3,
                maxLines = 5,
                isError = importError,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = Color(0x55FFFFFF),
                    focusedTextColor = PearlWhite,
                    unfocusedTextColor = PearlWhite,
                    errorBorderColor = CrimsonCheck
                ),
                modifier = Modifier.fillMaxWidth()
            )
            if (importError) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    if (s.isIndonesian) "Format PGN atau FEN tidak valid." else "Invalid PGN or FEN format.",
                    style = MaterialTheme.typography.labelMedium,
                    color = CrimsonCheck
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassButton(s.cancel, onClick = { showImportModal = false }, primary = false, modifier = Modifier.weight(1f))
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Impor" else "Import",
                    onClick = {
                        if (onImportPgnOrFen(rawInput)) {
                            showImportModal = false
                        } else {
                            importError = true
                        }
                    },
                    testTag = "confirm_import_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SoftSilver,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
