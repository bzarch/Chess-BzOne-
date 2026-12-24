package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.AiDifficulty
import com.example.core.model.AiPersonality
import com.example.core.model.GameMode
import com.example.core.model.PieceColor
import com.example.core.model.PlayerSettings
import com.example.core.model.RenderMode
import com.example.core.ui.GlassIconCircleButton
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LocalBzoneStrings
import com.example.engine.ChessEngine
import com.example.renderer2d.ChessBoard2D
import com.example.renderer3d.ChessBoard3D
import com.example.storage.SavedGameEntity
import com.example.ui.theme.V4Accent
import com.example.ui.theme.V4Gold

@Composable
fun HomeScreen(
    settings: PlayerSettings,
    savedGame: SavedGameEntity?,
    highestBossStage: Int = 1,
    onStartClassic: (twoPlayers: Boolean) -> Unit,
    onLaunchConfigured: (GameMode, PieceColor, AiDifficulty, AiPersonality, Int, Int, Int, RenderMode, Boolean) -> Unit,
    onResumeGame: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenArena: () -> Unit = {},
    onOpenTrainingLab: () -> Unit = {},
    onOpenAiCharacters: () -> Unit = {},
    onOpenOnline: () -> Unit = {},
    onOpenAdmin: () -> Unit = {},
    showAdminButton: Boolean = false,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val showcaseState = remember { ChessEngine.newGame(GameMode.STANDARD) }
    var fallback2D by remember { mutableStateOf(false) }
    var showSetupSheet by remember { mutableStateOf(false) }

    val headerContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "BZONE CHESS",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "V15.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = V4Gold
                    )
                }
            }
            GlassIconCircleButton(
                icon = Icons.Rounded.Settings,
                contentDescription = s.navSettings,
                onClick = onOpenSettings,
                testTag = "home_settings_button"
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
    }

    val showcaseBoard: @Composable (Modifier) -> Unit = { boardMod ->
        Box(
            modifier = boardMod
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (fallback2D || settings.renderMode == RenderMode.MODE_2D) {
                ChessBoard2D(
                    state = showcaseState,
                    selectedSquare = null,
                    legalMoves = emptyList(),
                    theme = settings.boardTheme,
                    pieceTheme = settings.pieceTheme,
                    flipped = false,
                    showLegalHints = false,
                    showCoordinates = settings.showCoordinates,
                    coordinateStyle = settings.coordinateStyle,
                    pieceLabelStyle = settings.pieceLabelStyle,
                    useIndonesianNotation = settings.useIndonesianNotation,
                    reduceAnimations = settings.reduceAnimations,
                    onSquareTap = {},
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                )
            } else {
                ChessBoard3D(
                    state = showcaseState,
                    selectedSquare = null,
                    legalMoves = emptyList(),
                    theme = settings.boardTheme,
                    pieceTheme = settings.pieceTheme,
                    tableTheme = settings.tableTheme,
                    robotSkin = settings.robotSkin,
                    showTableAndRobot = settings.show3DRobotAndTable,
                    flipped = false,
                    showLegalHints = false,
                    showCoordinates = settings.showCoordinates,
                    fpsLimit = settings.fpsLimit,
                    autoOrbit = false,
                    shadowsEnabled = settings.shadowsEnabled,
                    quality = settings.quality,
                    isLightMode = settings.isLightMode,
                    settings = settings,
                    onFallback2D = { fallback2D = true },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    val actionsContent: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = s.classicChess,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = s.classicChessDesc,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))

            LiquidGlassButton(
                text = s.startPlaying,
                icon = Icons.Rounded.PlayArrow,
                onClick = { showSetupSheet = true },
                primary = true,
                accentColor = V4Accent,
                height = 54.dp,
                testTag = "quick_play_button",
                modifier = Modifier.fillMaxWidth()
            )

            if (savedGame != null) {
                Spacer(modifier = Modifier.height(10.dp))
                LiquidGlassButton(
                    text = s.resumeGame,
                    icon = Icons.Rounded.Restore,
                    onClick = onResumeGame,
                    primary = false,
                    height = 50.dp,
                    testTag = "resume_game_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassButton(
                    text = s.vsAi,
                    icon = Icons.Rounded.Psychology,
                    onClick = { onStartClassic(false) },
                    primary = false,
                    height = 48.dp,
                    testTag = "home_quick_ai_button",
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = s.twoPlayers,
                    icon = Icons.Rounded.Group,
                    onClick = { onStartClassic(true) },
                    primary = false,
                    height = 48.dp,
                    testTag = "home_quick_2p_button",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "BZONE AI CORE • V14.0",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                V5HubTile(
                    label = if (s.isIndonesian) "Online Cup" else "Online Cup",
                    icon = Icons.Rounded.Public,
                    onClick = onOpenOnline,
                    testTag = "home_online_hub_button",
                    modifier = Modifier.weight(1f)
                )
                V5HubTile(
                    label = if (s.isIndonesian) "AI Arena" else "AI Arena",
                    icon = Icons.Rounded.EmojiEvents,
                    onClick = onOpenArena,
                    testTag = "home_v5_arena_button",
                    modifier = Modifier.weight(1f)
                )
                V5HubTile(
                    label = if (s.isIndonesian) "Training Lab" else "Training Lab",
                    icon = Icons.Rounded.Science,
                    onClick = onOpenTrainingLab,
                    testTag = "home_v5_training_button",
                    modifier = Modifier.weight(1f)
                )
                V5HubTile(
                    label = if (s.isIndonesian) "Karakter AI" else "AI Profiles",
                    icon = Icons.Rounded.AutoAwesome,
                    onClick = onOpenAiCharacters,
                    testTag = "home_v5_characters_button",
                    modifier = Modifier.weight(1f)
                )
            }
            if (showAdminButton) {
                Spacer(modifier = Modifier.height(8.dp))
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Dashboard Admin" else "Admin Dashboard",
                    icon = Icons.Rounded.AdminPanelSettings,
                    onClick = onOpenAdmin,
                    primary = false,
                    accentColor = V4Gold,
                    height = 48.dp,
                    testTag = "home_admin_dashboard_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight
        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                showcaseBoard(
                    Modifier
                        .weight(1.05f)
                        .fillMaxHeight()
                        .padding(bottom = 86.dp)
                )
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 104.dp)
                ) {
                    headerContent()
                    Spacer(modifier = Modifier.height(10.dp))
                    actionsContent()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 8.dp, bottom = 104.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .padding(horizontal = 20.dp)
                ) {
                    headerContent()
                    Spacer(modifier = Modifier.height(16.dp))
                    showcaseBoard(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.04f)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    actionsContent()
                }
            }
        }
    }



    if (showSetupSheet) {
        MatchSetupSheet(
            mode = GameMode.STANDARD,
            settings = settings,
            highestBossStage = highestBossStage,
            onDismiss = { showSetupSheet = false },
            onStart = { finalMode, side, diff, pers, stage, timeSec, incSec, chosenRender, localPvp ->
                showSetupSheet = false
                onLaunchConfigured(finalMode, side, diff, pers, stage, timeSec, incSec, chosenRender, localPvp)
            }
        )
    }
}

@Composable
private fun V5HubTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .height(54.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = V4Accent,
                modifier = Modifier.height(18.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
