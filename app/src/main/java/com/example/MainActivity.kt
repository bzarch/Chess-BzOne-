package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.ui.DockNavItem
import com.example.core.ui.FloatingGlassDock
import com.example.core.ui.GlassModal
import com.example.core.ui.LiquidGlassBackground
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LocalBzoneStrings
import com.example.core.ui.stringsFor
import com.example.ui.AppRoute
import com.example.ui.BzoneViewModel
import com.example.ui.screens.AnalysisScreen
import com.example.ui.screens.CustomArenaScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MatchScreen
import com.example.ui.screens.OpeningTrainerScreen
import com.example.ui.screens.PlayHubScreen
import com.example.ui.screens.PuzzleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.BzoneChessTheme
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassVisualConfig
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.SoftSilver

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            BzoneChessApp()
        }
    }
}

@Composable
fun BzoneChessApp(vm: BzoneViewModel = viewModel()) {
    val route by vm.route.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val history by vm.matchHistory.collectAsStateWithLifecycle()
    val savedGame by vm.savedGame.collectAsStateWithLifecycle()
    val solvedPuzzles by vm.solvedPuzzles.collectAsStateWithLifecycle()
    val matchState by vm.match.collectAsStateWithLifecycle()
    val puzzleState by vm.puzzle.collectAsStateWithLifecycle()
    val analysisState by vm.analysis.collectAsStateWithLifecycle()
    val customArenaState by vm.customArena.collectAsStateWithLifecycle()
    val openingTrainerState by vm.openingTrainer.collectAsStateWithLifecycle()
    val pgnExport by vm.pgnExportDialog.collectAsStateWithLifecycle()

    val strings = stringsFor(settings.language)
    val glassConfig = GlassVisualConfig(
        reduceTransparency = settings.reduceTransparency,
        highContrast = settings.highContrast,
        reduceAnimations = settings.reduceAnimations,
        largeText = settings.largeText
    )

    val dockItems = listOf(
        DockNavItem("home", strings.navHome, Icons.Outlined.Home, Icons.Rounded.Home, "dock_home"),
        DockNavItem("play", strings.navPlay, Icons.Outlined.SportsEsports, Icons.Rounded.SportsEsports, "dock_play"),
        DockNavItem("puzzle", strings.navPuzzle, Icons.Outlined.Extension, Icons.Rounded.Extension, "dock_puzzle"),
        DockNavItem("stats", strings.navStats, Icons.Outlined.BarChart, Icons.Rounded.BarChart, "dock_stats"),
        DockNavItem("settings", strings.navSettings, Icons.Outlined.Settings, Icons.Rounded.Settings, "dock_settings")
    )
    val tabIndex = when (route) {
        AppRoute.HOME -> 0
        AppRoute.PLAY -> 1
        AppRoute.PUZZLE -> 2
        AppRoute.STATS -> 3
        AppRoute.SETTINGS -> 4
        else -> 0
    }
    val showDock = route in listOf(
        AppRoute.HOME, AppRoute.PLAY, AppRoute.PUZZLE, AppRoute.STATS, AppRoute.SETTINGS
    )

    if (route != AppRoute.HOME) {
        BackHandler { vm.navigateBackToTab() }
    }

    BzoneChessTheme(glassConfig = glassConfig) {
        CompositionLocalProvider(LocalBzoneStrings provides strings) {
            LiquidGlassBackground(showArtwork = route != AppRoute.MATCH) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    Crossfade(
                        targetState = route,
                        animationSpec = tween(if (settings.reduceAnimations) 0 else 220),
                        label = "routeCrossfade"
                    ) { current ->
                        when (current) {
                            AppRoute.HOME -> HomeScreen(
                                profile = profile,
                                settings = settings,
                                savedGame = savedGame,
                                onQuickPlay = {
                                    vm.startNewMatch(settings.defaultMode)
                                },
                                onResumeGame = { vm.resumeSavedMatch() },
                                onSelectMode = { mode -> vm.startNewMatch(mode) },
                                onOpenSettings = { vm.navigate(AppRoute.SETTINGS) },
                                onOpenStats = { vm.navigate(AppRoute.STATS) }
                            )
                            AppRoute.PLAY -> PlayHubScreen(
                                settings = settings,
                                highestBossStage = profile?.highestBossStage ?: 1,
                                highestSurvivalWave = profile?.highestSurvivalWave ?: 1,
                                onLaunchMode = { mode, side, diff, pers, stage, timeSec, incSec ->
                                    vm.startNewMatch(
                                        mode = mode,
                                        playerSide = side,
                                        difficulty = diff,
                                        personality = pers,
                                        bossStage = stage,
                                        timeControlSec = timeSec,
                                        incrementSec = incSec
                                    )
                                },
                                onOpenCustomArena = { vm.navigate(AppRoute.CUSTOM_ARENA) },
                                onOpenPuzzles = { vm.navigate(AppRoute.PUZZLE) },
                                onOpenOpeningTrainer = { vm.openOpeningTrainer() }
                            )
                            AppRoute.PUZZLE -> PuzzleScreen(
                                uiState = puzzleState,
                                settings = settings,
                                solvedIds = solvedPuzzles,
                                puzzleStreak = profile?.puzzleStreak ?: 0,
                                onSelectCategory = vm::selectPuzzleCategory,
                                onSelectPuzzle = vm::loadPuzzle,
                                onSquareTap = vm::onPuzzleSquareTap,
                                onHint = vm::revealPuzzleHint,
                                onSolution = vm::revealPuzzleSolution,
                                onNext = vm::nextPuzzle
                            )
                            AppRoute.STATS -> StatsScreen(
                                profile = profile,
                                history = history,
                                onEditProfile = vm::updateProfile,
                                onAnalyzeMatch = vm::openAnalysisFromHistory,
                                onExportPgn = vm::showPgnExport,
                                onImportPgnOrFen = vm::importPgnOrFen
                            )
                            AppRoute.SETTINGS -> SettingsScreen(
                                settings = settings,
                                onUpdate = vm::updateSettings,
                                onExportAllPgn = vm::exportAllHistoryPgn,
                                onResetSettings = vm::resetSettings
                            )
                            AppRoute.MATCH -> MatchScreen(
                                uiState = matchState,
                                settings = settings,
                                playerName = profile?.displayName ?: "Commander",
                                onSquareTap = vm::onSquareTap,
                                onToggleRenderMode = vm::toggleRenderMode,
                                onToggleTopDown = vm::toggleTopDown3D,
                                onUndo = vm::undoMove,
                                onRedo = vm::redoMove,
                                onHint = vm::requestHint,
                                onAnalysis = vm::openAnalysisFromCurrentMatch,
                                onRestart = vm::restartMatch,
                                onPause = vm::togglePause,
                                onExitMenu = vm::navigateBackToTab,
                                onToggleRules = vm::toggleRulesSheet,
                                onSelectPromotion = vm::selectPromotion,
                                onDismissPromotion = vm::dismissPromotion,
                                onSelectDropPiece = vm::selectDropPiece,
                                onToggleSwapPower = vm::toggleSwapPowerMode,
                                onActivateShield = vm::activateKingShield,
                                onToggleAiVsAiPause = vm::toggleAiVsAiPause,
                                onSetAiVsAiSpeed = vm::setAiVsAiSpeed,
                                onAdvanceStage = vm::advanceNextStage,
                                onSelectBoardTheme = { theme -> vm.updateSettings { it.copy(boardTheme = theme) } },
                                onSelectPieceTheme = { pt -> vm.updateSettings { it.copy(pieceTheme = pt) } }
                            )
                            AppRoute.CUSTOM_ARENA -> CustomArenaScreen(
                                uiState = customArenaState,
                                settings = settings,
                                onSelectBrush = vm::selectCustomBrush,
                                onSquareTap = vm::onCustomSquareTap,
                                onClear = vm::clearCustomBoard,
                                onLaunch = vm::launchCustomArena,
                                onBack = vm::navigateBackToTab
                            )
                            AppRoute.ANALYSIS -> AnalysisScreen(
                                uiState = analysisState,
                                settings = settings,
                                onStepChange = vm::setAnalysisStep,
                                onBack = vm::navigateBackToTab
                            )
                            AppRoute.OPENING_TRAINER -> OpeningTrainerScreen(
                                uiState = openingTrainerState,
                                settings = settings,
                                onSelectOpening = vm::openOpeningTrainer,
                                onSquareTap = vm::onOpeningSquareTap,
                                onHint = vm::revealOpeningHint,
                                onRestart = vm::restartOpening,
                                onBack = vm::navigateBackToTab
                            )
                        }
                    }

                    if (showDock) {
                        FloatingGlassDock(
                            items = dockItems,
                            selectedIndex = tabIndex,
                            onSelect = { idx ->
                                vm.navigate(
                                    when (idx) {
                                        0 -> AppRoute.HOME
                                        1 -> AppRoute.PLAY
                                        2 -> AppRoute.PUZZLE
                                        3 -> AppRoute.STATS
                                        else -> AppRoute.SETTINGS
                                    }
                                )
                            },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }

            // PGN Export Modal
            pgnExport?.let { pgnText ->
                val ctx = LocalContext.current
                GlassModal(onDismiss = vm::dismissPgnExport) {
                    Text("PGN Export", style = MaterialTheme.typography.headlineMedium, color = ElectricCyan)
                    Spacer(modifier = Modifier.height(10.dp))
                    SelectionContainer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(pgnText, style = MaterialTheme.typography.labelMedium, color = PearlWhite)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row {
                        LiquidGlassButton(
                            text = "Copy",
                            icon = Icons.Rounded.ContentCopy,
                            onClick = {
                                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("BZONE PGN", pgnText))
                                vm.dismissPgnExport()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        LiquidGlassButton(
                            text = "Close",
                            primary = false,
                            onClick = vm::dismissPgnExport,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
