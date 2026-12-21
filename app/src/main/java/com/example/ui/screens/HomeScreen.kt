package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.GameMode
import com.example.core.model.PlayerSettings
import com.example.core.ui.GlassIconCircleButton
import com.example.core.ui.GlassSegmentedControl
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LocalBzoneStrings
import com.example.engine.ChessEngine
import com.example.renderer2d.ChessBoard2D
import com.example.renderer3d.ChessBoard3D
import com.example.storage.SavedGameEntity
import com.example.ui.theme.GrandmasterAccent
import com.example.ui.theme.GrandmasterBg
import com.example.ui.theme.GrandmasterDivider
import com.example.ui.theme.GrandmasterTextPrimary
import com.example.ui.theme.GrandmasterTextSecondary

@Composable
fun HomeScreen(
    settings: PlayerSettings,
    savedGame: SavedGameEntity?,
    onStartClassic: (twoPlayers: Boolean) -> Unit,
    onResumeGame: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val showcaseState = remember { ChessEngine.newGame(GameMode.STANDARD) }
    var opponentChoice by remember { mutableIntStateOf(0) } // 0 = Vs AI, 1 = Two Players
    var fallback2D by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 100.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(horizontal = 20.dp)
        ) {
            // 1. Compact Header: BZONE CHESS wordmark + Settings icon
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
                        color = GrandmasterTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .border(1.dp, GrandmasterDivider, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "V3",
                            style = MaterialTheme.typography.labelSmall,
                            color = GrandmasterAccent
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

            HorizontalDivider(color = GrandmasterDivider, thickness = 1.dp)

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Main Studio Arena: unclipped 3D chessboard with automatic 2D fallback
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.06f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(GrandmasterBg)
                    .border(1.dp, GrandmasterDivider, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (fallback2D) {
                    ChessBoard2D(
                        state = showcaseState,
                        selectedSquare = null,
                        legalMoves = emptyList(),
                        theme = settings.boardTheme,
                        pieceTheme = settings.pieceTheme,
                        flipped = false,
                        showLegalHints = false,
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
                        flipped = false,
                        showLegalHints = false,
                        autoOrbit = !settings.reduceAnimations,
                        shadowsEnabled = settings.shadowsEnabled,
                        quality = settings.quality,
                        onFallback2D = { fallback2D = true },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Title + concise description
            Text(
                text = s.classicChess,
                style = MaterialTheme.typography.displayMedium,
                color = GrandmasterTextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = s.classicChessDesc,
                style = MaterialTheme.typography.bodyLarge,
                color = GrandmasterTextSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 6. Compact opponent selector (Lawan AI / Dua Pemain)
            GlassSegmentedControl(
                options = listOf(s.vsAi, s.twoPlayers),
                selectedIndex = opponentChoice,
                onSelect = { opponentChoice = it },
                testTagPrefix = "home_opponent"
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Primary CTA button: Mulai Bermain
            LiquidGlassButton(
                text = s.startPlaying,
                icon = Icons.Rounded.PlayArrow,
                onClick = { onStartClassic(opponentChoice == 1) },
                primary = true,
                height = 54.dp,
                testTag = "quick_play_button",
                modifier = Modifier.fillMaxWidth()
            )

            // 5. Conditional Continue button if a saved match exists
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
        }
    }
}
