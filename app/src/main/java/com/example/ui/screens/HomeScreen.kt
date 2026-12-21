package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.BoardTheme
import com.example.core.model.GameMode
import com.example.core.model.PlayerSettings
import com.example.core.model.levelFromXp
import com.example.core.ui.GlassBadge
import com.example.core.ui.GlassIconCircleButton
import com.example.core.ui.GlassProgressBar
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.engine.ChessEngine
import com.example.renderer2d.MiniBoardPreview
import com.example.renderer3d.ChessBoard3D
import com.example.storage.PlayerProfileEntity
import com.example.storage.SavedGameEntity
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftSilver

@Composable
fun HomeScreen(
    profile: PlayerProfileEntity?,
    settings: PlayerSettings,
    savedGame: SavedGameEntity?,
    onQuickPlay: () -> Unit,
    onResumeGame: () -> Unit,
    onSelectMode: (GameMode) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val showcaseState = remember { ChessEngine.newGame(GameMode.STANDARD) }
    val (level, xpProgress) = remember(profile?.xp) { levelFromXp(profile?.xp ?: 0) }
    val featuredModes = remember {
        listOf(
            GameMode.BZONE_POWER,
            GameMode.BLITZ,
            GameMode.CHESS_960,
            GameMode.FOG_OF_WAR,
            GameMode.KING_OF_THE_HILL,
            GameMode.CRAZYHOUSE
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 12.dp, bottom = 104.dp)
    ) {
        // Header: Brand Logo + Player Avatar / Level / XP + Settings shortcut
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenStats),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(
                            1.5.dp,
                            Brush.linearGradient(listOf(ElectricCyan, RoyalViolet)),
                            CircleShape
                        )
                ) {
                    Image(
                        painter = painterResource(
                            id = if ((profile?.avatarIndex ?: 0) == 0) R.drawable.img_avatar_knight else R.drawable.img_avatar_queen
                        ),
                        contentDescription = "Player avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "BZONE CHESS",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = PearlWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        GlassBadge(text = "LV $level", color = ElectricCyan)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = profile?.displayName ?: "Commander",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftSilver,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    GlassProgressBar(progress = xpProgress, height = 5.dp, modifier = Modifier.width(132.dp))
                }
            }
            GlassIconCircleButton(
                icon = Icons.Rounded.Settings,
                contentDescription = s.navSettings,
                onClick = onOpenSettings,
                testTag = "home_settings_button"
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Hero 3D Rotating Chess Arena
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(276.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(listOf(Color(0x880B182E), Color(0xCC060C18)))
                )
                .border(
                    1.dp,
                    Brush.linearGradient(
                        listOf(ElectricCyan.copy(alpha = 0.6f), Color(0x22FFFFFF), RoyalViolet.copy(alpha = 0.55f))
                    ),
                    RoundedCornerShape(28.dp)
                )
        ) {
            ChessBoard3D(
                state = showcaseState,
                selectedSquare = null,
                legalMoves = emptyList(),
                theme = settings.boardTheme,
                pieceTheme = settings.pieceTheme,
                flipped = false,
                showLegalHints = false,
                autoOrbit = !settings.reduceAnimations,
                shadowsEnabled = settings.shadowsEnabled,
                modifier = Modifier.fillMaxSize()
            )
            // Soft bottom scrim for crisp tagline readability
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.90f)))
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = s.tagline,
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan
                    )
                    Text(
                        text = "100% Offline • 2D & 3D • 20 Modes",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftSilver
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = RoyalViolet,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Primary CTA: QUICK PLAY + Conditional RESUME GAME
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LiquidGlassButton(
                text = s.quickPlay,
                icon = Icons.Rounded.PlayArrow,
                onClick = onQuickPlay,
                primary = true,
                height = 56.dp,
                testTag = "quick_play_button",
                modifier = Modifier.fillMaxWidth()
            )
            if (savedGame != null) {
                LiquidGlassButton(
                    text = s.resumeGame,
                    icon = Icons.Rounded.Restore,
                    onClick = onResumeGame,
                    primary = false,
                    accentColor = EmeraldWin,
                    height = 48.dp,
                    testTag = "resume_game_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Featured Horizontal Liquid Glass Carousel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = s.featuredModes,
                style = MaterialTheme.typography.headlineMedium,
                color = PearlWhite
            )
            Text(
                text = "${featuredModes.size} modes",
                style = MaterialTheme.typography.labelMedium,
                color = ElectricCyan
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(featuredModes, key = { it.name }) { mode ->
                val accent = when (mode) {
                    GameMode.BZONE_POWER, GameMode.FOG_OF_WAR -> RoyalViolet
                    GameMode.BLITZ, GameMode.KING_OF_THE_HILL -> Color(0xFFFBBF24)
                    else -> ElectricCyan
                }
                val themePreview = when (mode) {
                    GameMode.BZONE_POWER -> BoardTheme.CYBER_NEON
                    GameMode.KING_OF_THE_HILL -> BoardTheme.ROYAL_GOLD
                    GameMode.CHESS_960 -> BoardTheme.FROST_GLASS
                    GameMode.CRAZYHOUSE -> BoardTheme.ANCIENT_KINGDOM
                    else -> settings.boardTheme
                }
                LiquidGlassCard(
                    modifier = Modifier
                        .width(204.dp)
                        .testTag("featured_card_${mode.name.lowercase()}"),
                    accentBorder = mode == GameMode.BZONE_POWER,
                    accentColor = accent,
                    contentPadding = PaddingValues(14.dp),
                    onClick = { onSelectMode(mode) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MiniBoardPreview(
                            theme = themePreview,
                            pieceTheme = settings.pieceTheme,
                            accent = accent,
                            modifier = Modifier.size(56.dp)
                        )
                        GlassBadge(text = mode.difficultyTag, color = accent)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (s.isIndonesian) mode.titleId else mode.titleEn,
                        style = MaterialTheme.typography.titleLarge,
                        color = PearlWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (s.isIndonesian) mode.descId else mode.descEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftSilver,
                        minLines = 2,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LiquidGlassButton(
                        text = s.playNow,
                        onClick = { onSelectMode(mode) },
                        primary = false,
                        accentColor = accent,
                        height = 40.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
