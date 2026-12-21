package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.GlassProgressBar
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.storage.MatchRecordEntity
import com.example.storage.PlayerProfileEntity
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GrandmasterAccent
import com.example.ui.theme.GrandmasterDivider
import com.example.ui.theme.GrandmasterTextPrimary
import com.example.ui.theme.GrandmasterTextSecondary

@Composable
fun StatsScreen(
    profile: PlayerProfileEntity?,
    history: List<MatchRecordEntity>,
    onEditProfile: (String, Int) -> Unit,
    onAnalyzeMatch: (MatchRecordEntity) -> Unit,
    onExportPgn: (String) -> Unit,
    onImportPgnOrFen: (String) -> Boolean,
    onOpenSettings: (() -> Unit)? = null,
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassNavigationBar(
                title = s.navStats,
                subtitle = s.profileTitle,
                trailing = if (onOpenSettings != null) {
                    {
                        GlassIconCircleButton(
                            icon = Icons.Rounded.Settings,
                            contentDescription = s.navSettings,
                            onClick = onOpenSettings,
                            testTag = "profile_settings_button"
                        )
                    }
                } else null,
                modifier = Modifier.padding(horizontal = 0.dp)
            )
            HorizontalDivider(color = GrandmasterDivider)
        }

        // Local Profile Header Card
        item {
            LiquidGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, GrandmasterAccent, CircleShape)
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
                        Text(p.displayName, style = MaterialTheme.typography.headlineMedium, color = GrandmasterTextPrimary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "Level $level  •  ${p.xp} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = GrandmasterAccent
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        GlassProgressBar(progress = progress, height = 6.dp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    GlassIconCircleButton(
                        icon = Icons.Rounded.Edit,
                        contentDescription = s.editName,
                        onClick = { showEditModal = true }
                    )
                }
            }
        }

        // Statistics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile(s.matchesPlayed, "${p.totalMatches}", GrandmasterTextPrimary, Modifier.weight(1f))
                    StatTile(s.wins, "${p.wins}", EmeraldWin, Modifier.weight(1f))
                    StatTile(s.losses, "${p.losses}", CrimsonCheck, Modifier.weight(1f))
                    StatTile(s.draws, "${p.draws}", AmberWarn, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile(
                        if (s.isIndonesian) "Elo Offline" else "Offline Elo",
                        "${p.eloRating}",
                        GrandmasterAccent,
                        Modifier.weight(1f)
                    )
                    StatTile(s.winRate, "$winRate%", GrandmasterTextPrimary, Modifier.weight(1f))
                    StatTile(s.bestStreak, "${p.bestStreak}", GrandmasterTextPrimary, Modifier.weight(1f))
                    StatTile(s.puzzlesSolved, "${p.puzzlesSolved}", GrandmasterAccent, Modifier.weight(1f))
                }
            }
        }

        // Offline Elo Trend Chart
        item {
            val eloPoints = remember(p.eloHistoryCsv) {
                p.eloHistoryCsv.split(',').mapNotNull { it.trim().toIntOrNull() }.ifEmpty { listOf(p.eloRating) }
            }
            EloTrendChart(
                points = eloPoints,
                currentElo = p.eloRating,
                title = if (s.isIndonesian) "Tren Rating Elo Offline" else "Offline Elo Trend"
            )
        }

        // Per-mode win-rate breakdown computed from real Room matchHistory
        if (history.isNotEmpty()) {
            item {
                val breakdown = remember(history) {
                    history.groupBy { it.modeId }.map { (mode, recs) ->
                        val wins = recs.count { it.result == "WIN" }
                        Triple(mode, wins, recs.size)
                    }.sortedByDescending { it.third }.take(5)
                }
                LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                    Text(
                        if (s.isIndonesian) "Performa per Mode" else "Performance by Mode",
                        style = MaterialTheme.typography.titleMedium,
                        color = GrandmasterTextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    breakdown.forEach { (modeId, wins, total) ->
                        val pct = if (total > 0) (wins * 100 / total) else 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = modeId.replace('_', ' '),
                                style = MaterialTheme.typography.labelMedium,
                                color = GrandmasterTextPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$wins/$total ($pct%)",
                                style = MaterialTheme.typography.labelMedium,
                                color = GrandmasterAccent
                            )
                        }
                        GlassProgressBar(
                            progress = if (total > 0) wins.toFloat() / total.toFloat() else 0f,
                            height = 5.dp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }

        // Achievements
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GrandmasterAccent, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "${s.achievements} (${unlockedSet.size}/${ALL_ACHIEVEMENTS.size})",
                    style = MaterialTheme.typography.headlineMedium,
                    color = GrandmasterTextPrimary
                )
            }
        }
        items(ALL_ACHIEVEMENTS, key = { it.id }) { ach ->
            val unlocked = ach.id in unlockedSet
            LiquidGlassCard(
                modifier = Modifier.alpha(if (unlocked) 1f else 0.55f),
                accentBorder = unlocked,
                accentColor = GrandmasterAccent,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = if (unlocked) GrandmasterAccent else GrandmasterTextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (s.isIndonesian) ach.titleId else ach.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = GrandmasterTextPrimary
                        )
                        Text(
                            if (s.isIndonesian) ach.descId else ach.descEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = GrandmasterTextSecondary
                        )
                    }
                    GlassBadge(
                        text = if (unlocked) ach.rewardText else "Terkunci",
                        color = if (unlocked) GrandmasterAccent else GrandmasterTextSecondary
                    )
                }
            }
        }

        // Match History + PGN/FEN Import
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = GrandmasterAccent, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(s.matchHistory, style = MaterialTheme.typography.headlineMedium, color = GrandmasterTextPrimary)
                }
                GlassIconCircleButton(
                    icon = Icons.Rounded.UploadFile,
                    contentDescription = if (s.isIndonesian) "Impor PGN/FEN" else "Import PGN/FEN",
                    onClick = { showImportModal = true },
                    testTag = "import_pgn_fen_button"
                )
            }
        }

        if (history.isEmpty()) {
            item {
                LiquidGlassCard {
                    Text(s.emptyHistory, style = MaterialTheme.typography.bodyMedium, color = GrandmasterTextSecondary)
                }
            }
        } else {
            items(history, key = { it.id }) { rec ->
                val resultColor = when (rec.result) {
                    "WIN" -> EmeraldWin
                    "LOSS" -> CrimsonCheck
                    else -> AmberWarn
                }
                LiquidGlassCard(contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(rec.modeId, style = MaterialTheme.typography.titleMedium, color = GrandmasterTextPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                GlassBadge(rec.result, resultColor)
                            }
                            Text(
                                "${rec.opponentLabel}  •  ${rec.movesCount} langkah  •  +${rec.xpEarned} XP",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GrandmasterTextSecondary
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
            Text(s.profileTitle, style = MaterialTheme.typography.headlineMedium, color = GrandmasterTextPrimary)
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
                                width = if (avatarPick == idx) 2.5.dp else 1.dp,
                                color = if (avatarPick == idx) GrandmasterAccent else GrandmasterDivider,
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
                    focusedBorderColor = GrandmasterAccent,
                    unfocusedBorderColor = GrandmasterDivider,
                    focusedTextColor = GrandmasterTextPrimary,
                    unfocusedTextColor = GrandmasterTextPrimary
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
                color = GrandmasterTextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                if (s.isIndonesian) {
                    "Tempel notasi PGN untuk dianalisis atau string FEN untuk dibuka di Custom Arena."
                } else {
                    "Paste PGN notation to analyze or a FEN string to open in Custom Arena."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = GrandmasterTextSecondary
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
                    focusedBorderColor = GrandmasterAccent,
                    unfocusedBorderColor = GrandmasterDivider,
                    focusedTextColor = GrandmasterTextPrimary,
                    unfocusedTextColor = GrandmasterTextPrimary,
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
            color = GrandmasterTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EloTrendChart(
    points: List<Int>,
    currentElo: Int,
    title: String
) {
    val minV = (points.minOrNull() ?: 900) - 30
    val maxV = (points.maxOrNull() ?: 1100) + 30
    val range = (maxV - minV).coerceAtLeast(60).toFloat()

    LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = GrandmasterTextPrimary)
            GlassBadge("$currentElo", color = GrandmasterAccent)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
        ) {
            val w = size.width
            val h = size.height
            // Subtle baseline grid lines
            for (i in 0..2) {
                val y = h * (i / 2f)
                drawLine(
                    color = GrandmasterDivider.copy(alpha = 0.6f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f
                )
            }
            if (points.size == 1) {
                val y = h / 2f
                drawLine(GrandmasterAccent, Offset(0f, y), Offset(w, y), strokeWidth = 3f)
                drawCircle(GrandmasterAccent, radius = 5f, center = Offset(w / 2f, y))
            } else {
                val path = Path()
                points.forEachIndexed { i, v ->
                    val x = w * (i.toFloat() / (points.size - 1).coerceAtLeast(1))
                    val y = h - ((v - minV) / range) * h
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = GrandmasterAccent,
                    style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                points.forEachIndexed { i, v ->
                    val x = w * (i.toFloat() / (points.size - 1).coerceAtLeast(1))
                    val y = h - ((v - minV) / range) * h
                    drawCircle(
                        color = if (i == points.lastIndex) GrandmasterAccent else GrandmasterTextPrimary,
                        radius = if (i == points.lastIndex) 6f else 3.5f,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}
