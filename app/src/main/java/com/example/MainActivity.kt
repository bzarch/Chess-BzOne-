package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.model.GameMode
import com.example.core.model.ScreenOrientationMode
import com.example.core.ui.DockNavItem
import com.example.core.ui.FloatingGlassDock
import com.example.core.ui.GlassModal
import com.example.core.ui.LiquidGlassBackground
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LocalBzoneStrings
import com.example.core.ui.stringsFor
import com.example.ui.AppRoute
import com.example.ui.BzoneViewModel
import com.example.ui.V5LabViewModel
import com.example.ai.configureAppCheck
import com.example.ui.screens.AiArenaScreen
import com.example.ui.screens.AiCharactersLeaderboardScreen
import com.example.ui.screens.AnalysisScreen
import com.example.ui.screens.CoordinateTrainerScreen
import com.example.ui.screens.CustomArenaScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MatchScreen
import com.example.ui.screens.OpeningTrainerScreen
import com.example.ui.screens.PlayHubScreen
import com.example.ui.screens.PuzzleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TrainingEvolutionScreen
import com.example.ui.theme.BzoneChessTheme
import com.example.ui.theme.GlassVisualConfig
import com.example.ui.theme.GrandmasterAccent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must run before any Firebase AI call or Compose UI initialization.
        configureAppCheck(this, intent)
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
fun BzoneChessApp(
    vm: BzoneViewModel = viewModel(),
    v5Vm: V5LabViewModel = viewModel()
) {
    val appCtx = LocalContext.current.applicationContext
    val onlineVm: com.example.online.OnlineViewModel = viewModel(
        factory = com.example.online.OnlineViewModel.factory(appCtx)
    )
    val isOnlineAdmin by onlineVm.isAdmin.collectAsStateWithLifecycle()
    val route by vm.route.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val history by vm.matchHistory.collectAsStateWithLifecycle()
    val savedGame by vm.savedGame.collectAsStateWithLifecycle()
    val saveSlots by vm.saveSlots.collectAsStateWithLifecycle()
    val solvedPuzzles by vm.solvedPuzzles.collectAsStateWithLifecycle()
    val matchState by vm.match.collectAsStateWithLifecycle()
    val puzzleState by vm.puzzle.collectAsStateWithLifecycle()
    val academyState by vm.academy.collectAsStateWithLifecycle()
    val analysisState by vm.analysis.collectAsStateWithLifecycle()
    val customArenaState by vm.customArena.collectAsStateWithLifecycle()
    val openingTrainerState by vm.openingTrainer.collectAsStateWithLifecycle()
    val onlineCoachState by vm.onlineCoach.collectAsStateWithLifecycle()
    val pgnExport by vm.pgnExportDialog.collectAsStateWithLifecycle()

    val aiCharacters by v5Vm.aiCharacters.collectAsStateWithLifecycle()
    val evolutionGenerations by v5Vm.evolutionGenerations.collectAsStateWithLifecycle()
    val tournamentRecords by v5Vm.tournamentRecords.collectAsStateWithLifecycle()
    val playerLearning by v5Vm.playerLearning.collectAsStateWithLifecycle()
    val arenaState by v5Vm.arena.collectAsStateWithLifecycle()
    val trainingState by v5Vm.training.collectAsStateWithLifecycle()
    val benchmarkState by v5Vm.benchmark.collectAsStateWithLifecycle()

    val activity = LocalContext.current as? ComponentActivity
    SideEffect {
        activity?.let { act ->
            act.enableEdgeToEdge(
                statusBarStyle = if (settings.isLightMode) {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                },
                navigationBarStyle = if (settings.isLightMode) {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                }
            )
            // Orientation control: stays strictly locked unless user selects AUTO
            val targetOrientation = when (settings.orientationMode) {
                ScreenOrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                ScreenOrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                ScreenOrientationMode.AUTO -> ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
            }
            if (act.requestedOrientation != targetOrientation) {
                act.requestedOrientation = targetOrientation
            }
            // True edge-to-edge immersive fullscreen extending over camera cutout / side edges
            WindowCompat.setDecorFitsSystemWindows(act.window, false)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val lp = act.window.attributes
                val desiredCutoutMode = if (settings.fullscreenMode) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    } else {
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
                if (lp.layoutInDisplayCutoutMode != desiredCutoutMode) {
                    lp.layoutInDisplayCutoutMode = desiredCutoutMode
                    act.window.attributes = lp
                }
            }
            val insetsController = WindowCompat.getInsetsController(act.window, act.window.decorView)
            if (settings.fullscreenMode) {
                insetsController.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                insetsController.hide(
                    WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
                )
            } else {
                insetsController.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    DisposableEffect(vm, v5Vm) {
        vm.activeAiProfileProvider = { id ->
            v5Vm.resolvePersonality(id) to v5Vm.resolveWeights(id)
        }
        onDispose { vm.activeAiProfileProvider = null }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> vm.onAppPaused()
                Lifecycle.Event.ON_START -> vm.onAppResumed()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val strings = stringsFor(settings.language)
    val glassConfig = GlassVisualConfig(
        reduceTransparency = settings.reduceTransparency,
        highContrast = settings.highContrast,
        reduceAnimations = settings.reduceAnimations,
        largeText = settings.largeText,
        isLightMode = settings.isLightMode
    )

    // V3 4-tab bottom navigation: Home, Mode, Puzzle, Profil
    val dockItems = listOf(
        DockNavItem("home", strings.navHome, Icons.Outlined.Home, Icons.Rounded.Home, "dock_home"),
        DockNavItem("play", strings.navPlay, Icons.Outlined.GridView, Icons.Rounded.GridView, "dock_play"),
        DockNavItem("puzzle", strings.navPuzzle, Icons.Outlined.Extension, Icons.Rounded.Extension, "dock_puzzle"),
        DockNavItem("stats", strings.navStats, Icons.Outlined.Person, Icons.Rounded.Person, "dock_stats")
    )
    val tabIndex = when (route) {
        AppRoute.HOME -> 0
        AppRoute.PLAY -> 1
        AppRoute.PUZZLE -> 2
        AppRoute.STATS -> 3
        else -> 0
    }
    val showDock = route in listOf(
        AppRoute.HOME, AppRoute.PLAY, AppRoute.PUZZLE, AppRoute.STATS
    )

    if (route != AppRoute.HOME) {
        BackHandler { vm.navigateBackToTab() }
    }

    BzoneChessTheme(glassConfig = glassConfig) {
        CompositionLocalProvider(LocalBzoneStrings provides strings) {
            LiquidGlassBackground {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (settings.fullscreenMode) Modifier
                            else Modifier.windowInsetsPadding(WindowInsets.statusBars)
                        )
                ) {
                    Crossfade(
                        targetState = route,
                        animationSpec = tween(if (settings.reduceAnimations) 0 else 200),
                        label = "routeCrossfade"
                    ) { current ->
                        when (current) {
                            AppRoute.HOME -> HomeScreen(
                                settings = settings,
                                savedGame = savedGame,
                                highestBossStage = profile?.highestBossStage ?: 1,
                                onStartClassic = { twoPlayers ->
                                    vm.startNewMatch(
                                        mode = if (twoPlayers) GameMode.LOCAL_MULTIPLAYER else GameMode.STANDARD
                                    )
                                },
                                onLaunchConfigured = { mode, side, diff, pers, stage, timeSec, incSec, render, localPvp ->
                                    vm.updateSettings { it.copy(renderMode = render) }
                                    vm.startNewMatch(
                                        mode = mode,
                                        playerSide = side,
                                        difficulty = diff,
                                        personality = pers,
                                        bossStage = stage,
                                        timeControlSec = timeSec,
                                        incrementSec = incSec,
                                        isLocalPvp = localPvp
                                    )
                                },
                                onResumeGame = { vm.resumeSavedMatch() },
                                onOpenSettings = { vm.navigate(AppRoute.SETTINGS) },
                                onOpenArena = { vm.navigate(AppRoute.AI_ARENA) },
                                onOpenTrainingLab = { vm.navigate(AppRoute.TRAINING_LAB) },
                                onOpenAiCharacters = { vm.navigate(AppRoute.AI_CHARACTERS) },
                                onOpenOnline = { vm.navigate(AppRoute.ONLINE_HUB) },
                                onOpenAdmin = { vm.navigate(AppRoute.ADMIN_DASHBOARD) },
                                showAdminButton = isOnlineAdmin
                            )
                            AppRoute.PLAY -> PlayHubScreen(
                                settings = settings,
                                highestBossStage = profile?.highestBossStage ?: 1,
                                highestSurvivalWave = profile?.highestSurvivalWave ?: 1,
                                onLaunchMode = { mode, side, diff, pers, stage, timeSec, incSec, localPvp ->
                                    vm.startNewMatch(
                                        mode = mode,
                                        playerSide = side,
                                        difficulty = diff,
                                        personality = pers,
                                        bossStage = stage,
                                        timeControlSec = timeSec,
                                        incrementSec = incSec,
                                        isLocalPvp = localPvp
                                    )
                                },
                                onOpenCustomArena = { vm.navigate(AppRoute.CUSTOM_ARENA) },
                                onOpenPuzzles = { vm.navigate(AppRoute.PUZZLE) },
                                onOpenOpeningTrainer = { vm.openOpeningTrainer() },
                                onOpenCoordTrainer = { vm.navigate(AppRoute.COORD_TRAINER) },
                                onOpenStoryMode = { vm.navigate(AppRoute.STORY_MODE) },
                                onOpenCharacterGallery = { vm.navigate(AppRoute.CHARACTER_GALLERY) },
                                onSetRenderMode = { rm -> vm.updateSettings { it.copy(renderMode = rm) } },
                                onUpdateSettings = vm::updateSettings
                            )
                            AppRoute.PUZZLE -> PuzzleScreen(
                                uiState = puzzleState,
                                academyState = academyState,
                                settings = settings,
                                solvedIds = solvedPuzzles,
                                completedAcademyIds = profile?.completedAcademyIdsCsv
                                    ?.split(',')
                                    ?.filter { it.isNotBlank() }
                                    ?: emptyList(),
                                missedIds = profile?.missedPuzzleIdsCsv
                                    ?.split(',')
                                    ?.filter { it.isNotBlank() }
                                    ?: emptyList(),
                                puzzleStreak = profile?.puzzleStreak ?: 0,
                                onSelectCategory = vm::selectPuzzleCategory,
                                onSelectPuzzle = vm::loadPuzzle,
                                onSquareTap = vm::onPuzzleSquareTap,
                                onHint = vm::revealPuzzleHint,
                                onSolution = vm::revealPuzzleSolution,
                                onNext = vm::nextPuzzle,
                                onSelectAcademyLesson = vm::selectAcademyLesson,
                                onAcademySquareTap = vm::onAcademySquareTap,
                                onAcademyHint = vm::revealAcademyHint,
                                onNextAcademyLesson = vm::nextAcademyLesson,
                                onOpenCoordTrainer = { vm.navigate(AppRoute.COORD_TRAINER) }
                            )
                            AppRoute.STATS -> StatsScreen(
                                profile = profile,
                                history = history,
                                saveSlots = saveSlots,
                                playerLearning = playerLearning,
                                onEditProfile = vm::updateProfile,
                                onAnalyzeMatch = vm::openAnalysisFromHistory,
                                onExportPgn = vm::showPgnExport,
                                onImportPgnOrFen = vm::importPgnOrFen,
                                onResumeSlot = vm::resumeFromSlot,
                                onDeleteSlot = vm::deleteSaveSlot,
                                onToggleFavorite = vm::toggleFavoriteMatch,
                                onClearHistory = vm::clearAllHistory,
                                onOpenSettings = { vm.navigate(AppRoute.SETTINGS) }
                            )
                            AppRoute.SETTINGS -> SettingsScreen(
                                settings = settings,
                                onUpdate = vm::updateSettings,
                                onExportAllPgn = vm::exportAllHistoryPgn,
                                onResetSettings = vm::resetSettings,
                                onResetPlayerLearning = v5Vm::resetPlayerLearning,
                                onBack = { vm.navigateBackToTab() }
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
                                onSelectPieceTheme = { pt -> vm.updateSettings { it.copy(pieceTheme = pt) } },
                                onResign = vm::resignMatch,
                                onOfferDraw = vm::offerDraw,
                                onClaimDraw = { vm.claimDraw() },
                                onToggleMute = vm::toggleAudioMute,
                                onToggleCoordinates = { vm.updateSettings { it.copy(showCoordinates = !it.showCoordinates) } },
                                onSaveToSlot = vm::saveCurrentToSlot,
                                onDismissDrawMessage = vm::dismissDrawOfferMessage,
                                onUpdateSettings = vm::updateSettings,
                                onlineCoachState = onlineCoachState,
                                onAskOnlineCoach = vm::askOnlineCoachForMatch,
                                onResetOnlineCoach = vm::resetOnlineCoach
                            )
                            AppRoute.CUSTOM_ARENA -> CustomArenaScreen(
                                uiState = customArenaState,
                                settings = settings,
                                onSelectBrush = vm::selectCustomBrush,
                                onSetSideToMove = vm::setCustomSideToMove,
                                onLoadFen = vm::loadCustomFen,
                                onLoadPreset = vm::loadCustomPreset,
                                onImportPgn = vm::importPgnOrFen,
                                onSquareTap = vm::onCustomSquareTap,
                                onClear = vm::clearCustomBoard,
                                onLaunch = vm::launchCustomArena,
                                onBack = vm::navigateBackToTab
                            )
                            AppRoute.ANALYSIS -> AnalysisScreen(
                                uiState = analysisState,
                                settings = settings,
                                onlineCoachState = onlineCoachState,
                                onStepChange = vm::setAnalysisStep,
                                onRunMultiPv = vm::runAnalysisMultiPv,
                                onAskOnlineCoach = vm::askOnlineCoachForAnalysis,
                                onResetOnlineCoach = vm::resetOnlineCoach,
                                onRetryPosition = { step -> vm.retryAnalysisAtStep(step) },
                                onExportPgn = vm::exportCurrentAnalysisPgn,
                                onBack = {
                                    vm.resetOnlineCoach()
                                    vm.navigateBackToTab()
                                }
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
                            AppRoute.AI_ARENA -> AiArenaScreen(
                                uiState = arenaState,
                                settings = settings,
                                pastTournaments = tournamentRecords,
                                onSelectMode = v5Vm::setArenaMode,
                                onSelectCount = v5Vm::setArenaCount,
                                onSelectSpeed = v5Vm::setArenaSpeed,
                                onStart = v5Vm::startArenaTournament,
                                onTogglePause = v5Vm::toggleArenaPause,
                                onStop = v5Vm::stopArena,
                                onBack = {
                                    v5Vm.stopArena()
                                    vm.navigateBackToTab()
                                }
                            )
                            AppRoute.TRAINING_LAB -> TrainingEvolutionScreen(
                                trainingState = trainingState,
                                benchmarkState = benchmarkState,
                                generations = evolutionGenerations,
                                onUpdateTraining = v5Vm::updateTrainingConfig,
                                onStartEvolution = v5Vm::startEvolutionCycle,
                                onStopTraining = v5Vm::stopTraining,
                                onRollback = v5Vm::rollbackEvolutionTo,
                                onRunBenchmark = v5Vm::runBenchmark,
                                onBack = {
                                    v5Vm.stopTraining()
                                    vm.navigateBackToTab()
                                }
                            )
                            AppRoute.AI_CHARACTERS -> AiCharactersLeaderboardScreen(
                                characters = aiCharacters,
                                activeAiId = settings.activeAiProfileId,
                                onSelectActiveAi = { id -> vm.updateSettings { it.copy(activeAiProfileId = id) } },
                                onSaveCustomAi = { profileToSave -> v5Vm.saveCustomCharacter(profileToSave) },
                                onDeleteCustomAi = v5Vm::deleteCustomCharacter,
                                onExportJson = { v5Vm.exportAiProfilesJson() },
                                onImportJson = { raw, done -> v5Vm.importAiProfilesJson(raw, done) },
                                onBack = vm::navigateBackToTab
                            )
                            AppRoute.COORD_TRAINER -> CoordinateTrainerScreen(
                                settings = settings,
                                onRecordBestScore = vm::recordCoordTrainerScore,
                                onBack = vm::navigateBackToTab
                            )
                            AppRoute.STORY_MODE -> com.example.ui.screens.StoryModeScreen(
                                settings = settings,
                                onStartChapter = vm::startStoryChapter,
                                onOpenGallery = { vm.navigate(AppRoute.CHARACTER_GALLERY) },
                                onBack = vm::navigateBackToTab
                            )
                            AppRoute.CHARACTER_GALLERY -> com.example.ui.screens.CharacterGalleryScreen(
                                settings = settings,
                                onApplySkin = vm::applyGalleryCharacterSkin,
                                onDuelCharacter = vm::duelGalleryCharacter,
                                onBack = vm::navigateBackToTab
                            )
                            AppRoute.ONLINE_HUB -> com.example.ui.screens.OnlineArenaScreen(
                                onlineVm = onlineVm,
                                fallbackPlayerName = profile?.displayName ?: "Commander",
                                completedStoryCsv = settings.completedStoryChaptersCsv,
                                characterBondCsv = settings.characterBondCsv,
                                offlineElo = profile?.eloRating ?: 1200,
                                offlineTrophies = profile?.unlockedAchievementsCsv?.split(',')?.count { it.isNotBlank() } ?: 0,
                                onRestoreCloudSave = { save ->
                                    vm.updateSettings {
                                        it.copy(
                                            completedStoryChaptersCsv = save.completedStoryChaptersCsv,
                                            characterBondCsv = save.characterBondCsv
                                        )
                                    }
                                },
                                onOpenRoom = { roomId ->
                                    onlineVm.watchActiveRoom(roomId)
                                    vm.navigate(AppRoute.ONLINE_MATCH)
                                },
                                onOpenAdmin = { vm.navigate(AppRoute.ADMIN_DASHBOARD) },
                                onBack = vm::navigateBackToTab
                            )
                            AppRoute.ONLINE_MATCH -> com.example.ui.screens.OnlineMatchScreen(
                                onlineVm = onlineVm,
                                settings = settings,
                                onBack = { vm.navigate(AppRoute.ONLINE_HUB) }
                            )
                            AppRoute.ADMIN_DASHBOARD -> com.example.ui.screens.AdminDashboardScreen(
                                onlineVm = onlineVm,
                                onOpenRoom = { roomId ->
                                    onlineVm.watchActiveRoom(roomId)
                                    vm.navigate(AppRoute.ONLINE_MATCH)
                                },
                                onBack = { vm.navigate(AppRoute.ONLINE_HUB) }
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
                                        else -> AppRoute.STATS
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
                    Text("PGN Export", style = MaterialTheme.typography.headlineMedium, color = GrandmasterAccent)
                    Spacer(modifier = Modifier.height(10.dp))
                    SelectionContainer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(pgnText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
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
