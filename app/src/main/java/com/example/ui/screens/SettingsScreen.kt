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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ai.BzoneAiLevel
import com.example.ai.GeminiChessCoach
import com.example.ai.PerformanceProfile
import com.example.core.model.AiDifficulty
import com.example.core.model.AiPersonality
import com.example.core.model.BoardTheme
import com.example.core.model.CharacterGender
import com.example.core.model.CommanderSkin
import com.example.core.model.GraphicsQuality
import com.example.core.model.PieceTheme
import com.example.core.model.PlayerSettings
import com.example.core.model.RenderMode
import com.example.core.model.RobotSkin
import com.example.core.model.ScreenOrientationMode
import com.example.core.model.StageEnvironment
import com.example.core.model.TableTheme
import com.example.core.ui.AppLanguage
import com.example.core.ui.CoordinateStyle
import com.example.core.ui.GlassBadge
import com.example.core.ui.GlassModal
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.GlassSegmentedControl
import com.example.core.ui.GlassSlider
import com.example.core.ui.GlassToggle
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.core.ui.PieceLabelStyle
import com.example.ui.components.BoardSkinCarousel
import com.example.ui.components.ChessDictionarySheet
import com.example.ui.components.CommanderSkinCarousel
import com.example.ui.components.EnvironmentSkinCarousel
import com.example.ui.components.GeminiKeyTutorialSheet
import com.example.ui.components.PieceSkinCarousel
import com.example.ui.components.RobotSkinCarousel
import com.example.ui.components.SceneStudioSheet
import com.example.ui.components.TableSkinCarousel
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GrandmasterAccent
import com.example.ui.theme.V4Gold
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settings: PlayerSettings,
    onUpdate: ((PlayerSettings) -> PlayerSettings) -> Unit,
    onExportAllPgn: () -> Unit,
    onResetSettings: () -> Unit,
    onResetPlayerLearning: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val scope = rememberCoroutineScope()
    var showResetConfirm by remember { mutableStateOf(false) }
    var showResetLearningConfirm by remember { mutableStateOf(false) }
    var showDictionarySheet by remember { mutableStateOf(false) }
    var showGeminiTutorial by remember { mutableStateOf(false) }
    var showSceneStudio by remember { mutableStateOf(false) }

    var apiKeyDraft by remember { mutableStateOf(settings.customGeminiApiKey) }
    var modelDraft by remember { mutableStateOf(settings.customGeminiModel.ifBlank { "gemini-2.5-flash" }) }
    var showApiKeyText by remember { mutableStateOf(false) }
    var isTestingKey by remember { mutableStateOf(false) }
    var keyStatusMsg by remember { mutableStateOf<String?>(null) }
    var keyStatusOk by remember { mutableStateOf(true) }

    LaunchedEffect(settings.customGeminiApiKey) {
        apiKeyDraft = settings.customGeminiApiKey
    }
    LaunchedEffect(settings.customGeminiModel) {
        if (settings.customGeminiModel.isNotBlank()) modelDraft = settings.customGeminiModel
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 40.dp)
    ) {
        GlassNavigationBar(
            title = s.settingsTitle,
            subtitle = "BZONE CHESS  •  V12.0",
            onBack = onBack,
            backIcon = if (onBack != null) Icons.AutoMirrored.Rounded.ArrowBack else null
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 0. V12.0 SYSTEM & AI CORE
            LiquidGlassCard {
                SectionHeader(if (s.isIndonesian) "BZONE V12.0 — Sistem & AI Core" else "BZONE V12.0 — System & AI Core", GrandmasterAccent)
                Spacer(modifier = Modifier.height(8.dp))
                GlassToggle(
                    label = if (s.isIndonesian) "Mode Layar Penuh (Tutup Pinggir/Cutout)" else "True Fullscreen (Cover Cutout)",
                    subtitle = if (s.isIndonesian) "Sembunyikan status bar, navigasi & tepi notch sepenuhnya" else "Hide system bars & cover notch/cutout edges completely",
                    checked = settings.fullscreenMode,
                    onCheckedChange = { v -> onUpdate { it.copy(fullscreenMode = v) } },
                    testTag = "settings_fullscreen_toggle"
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (s.isIndonesian) "Orientasi Layar (Bawaan: Terkunci Potret)" else "Screen Orientation (Default: Locked Portrait)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (s.isIndonesian) "Layar tidak berputar otomatis kecuali Anda memilih Otomatis." else "Screen stays locked unless you explicitly pick Auto.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = ScreenOrientationMode.entries.map { if (s.isIndonesian) it.labelId else it.labelEn },
                    selectedIndex = settings.orientationMode.ordinal,
                    onSelect = { idx ->
                        onUpdate { it.copy(orientationMode = ScreenOrientationMode.entries[idx]) }
                    },
                    testTagPrefix = "settings_orientation"
                )
                Spacer(modifier = Modifier.height(8.dp))
                GlassToggle(
                    label = if (s.isIndonesian) "Mode Terang (Light Mode)" else "Light Mode",
                    subtitle = if (s.isIndonesian) "Tampilan terang bersih di seluruh antarmuka" else "Clean bright interface across the app",
                    checked = settings.isLightMode,
                    onCheckedChange = { v -> onUpdate { it.copy(isLightMode = v) } },
                    testTag = "settings_light_mode_toggle"
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (s.isIndonesian) "Profil Performa" else "Performance Profile",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PerformanceProfile.entries.forEach { pp ->
                        val sel = settings.performanceProfileId == pp.name
                        FilterChip(
                            selected = sel,
                            onClick = { onUpdate { it.copy(performanceProfileId = pp.name) } },
                            label = { Text(if (s.isIndonesian) pp.titleId else pp.titleEn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GrandmasterAccent.copy(alpha = 0.2f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                containerColor = MaterialTheme.colorScheme.background,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = sel,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = GrandmasterAccent.copy(alpha = 0.65f)
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                val activePerf = PerformanceProfile.entries.firstOrNull { it.name == settings.performanceProfileId } ?: PerformanceProfile.BALANCED
                Text(
                    text = "${activePerf.descId} (Maks Depth ${activePerf.maxDepthCap} • ${activePerf.maxThinkMsCap} ms)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (s.isIndonesian) "Level AI BZONE (1–10)" else "BZONE AI Level (1–10)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BzoneAiLevel.entries.forEach { lv ->
                        val sel = settings.bzoneLevelIndex == lv.levelIndex
                        FilterChip(
                            selected = sel,
                            onClick = { onUpdate { it.copy(bzoneLevelIndex = lv.levelIndex) } },
                            label = { Text("${lv.levelIndex}. ${if (s.isIndonesian) lv.labelId else lv.title}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GrandmasterAccent.copy(alpha = 0.2f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                containerColor = MaterialTheme.colorScheme.background,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = sel,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = GrandmasterAccent.copy(alpha = 0.65f)
                            )
                        )
                    }
                }
                val activeLv = BzoneAiLevel.entries[(settings.bzoneLevelIndex - 1).coerceIn(0, BzoneAiLevel.entries.lastIndex)]
                Text(
                    text = "Skala internal BZONE ~${activeLv.internalRating} (bukan rating FIDE resmi) • Depth ${activeLv.searchDepth}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlassToggle(
                    label = if (s.isIndonesian) "Kunci Kesulitan Adaptif" else "Lock Adaptive Difficulty",
                    subtitle = if (s.isIndonesian) "Mencegah level AI berubah otomatis" else "Prevent automatic adaptive level shifts",
                    checked = settings.lockDifficulty,
                    onCheckedChange = { v -> onUpdate { it.copy(lockDifficulty = v) } }
                )
                GlassToggle(
                    label = if (s.isIndonesian) "Mode Kompetitif" else "Competitive Mode",
                    subtitle = if (s.isIndonesian) "Sembunyikan Hint, Undo, dan Eval Bar saat bermain" else "Hide Hint, Undo, and Eval Bar during matches",
                    checked = settings.competitiveMode,
                    onCheckedChange = { v -> onUpdate { it.copy(competitiveMode = v) } },
                    testTag = "settings_competitive_toggle"
                )
                GlassToggle(
                    label = if (s.isIndonesian) "Pembelajaran Gaya Pemain" else "Player Learning Tracking",
                    subtitle = if (s.isIndonesian) "Simpan statistik pembukaan & kecenderungan lokal" else "Store local opening and tendency statistics",
                    checked = settings.learningEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(learningEnabled = v) } }
                )
                GlassToggle(
                    label = if (s.isIndonesian) "Pelatih AI Online (Gemini)" else "Online AI Coach (Gemini)",
                    subtitle = if (s.isIndonesian) "Opsional, butuh internet • tanpa API key/server sendiri" else "Optional, needs internet • no API key/custom server",
                    checked = settings.onlineCoachEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(onlineCoachEnabled = v) } },
                    testTag = "settings_online_coach_toggle"
                )
                GlassToggle(
                    label = if (s.isIndonesian) "Mode Meja 1v1 (Tabletop 180°)" else "1v1 Tabletop Mode (180°)",
                    subtitle = if (s.isIndonesian) "Putar panel pemain atas saat main 2 pemain offline" else "Rotate top bar during local 1v1 games",
                    checked = settings.tabletopMode,
                    onCheckedChange = { v -> onUpdate { it.copy(tabletopMode = v) } },
                    testTag = "settings_tabletop_toggle"
                )
                Spacer(modifier = Modifier.height(6.dp))
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Reset Data Pembelajaran" else "Reset Learning Data",
                    icon = Icons.Rounded.RestartAlt,
                    primary = false,
                    accentColor = CrimsonCheck,
                    onClick = { showResetLearningConfirm = true },
                    testTag = "settings_reset_learning_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 0.2. V8.0 CUSTOM GEMINI API KEY (BYOK) + TUTORIAL
            LiquidGlassCard {
                val usingCustomKey = settings.customGeminiApiKey.isNotBlank()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(
                        if (s.isIndonesian) "API Key Gemini Sendiri (BYOK)" else "Custom Gemini API Key (BYOK)",
                        GrandmasterAccent
                    )
                    GlassBadge(
                        text = if (usingCustomKey) (if (s.isIndonesian) "Key Sendiri" else "Custom Key")
                        else (if (s.isIndonesian) "Bawaan" else "Default"),
                        color = if (usingCustomKey) EmeraldWin else V4Gold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (s.isIndonesian) {
                        "Opsional: masukkan API Key Gemini pribadi Anda agar tidak memakai kuota bawaan. Disimpan lokal hanya di perangkat ini. Jika kosong, otomatis memakai Firebase AI Logic."
                    } else {
                        "Optional: enter your own Gemini API key. Stored strictly locally on this device. When blank, Firebase AI Logic is used automatically."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = apiKeyDraft,
                    onValueChange = {
                        apiKeyDraft = it.trim()
                        keyStatusMsg = null
                    },
                    label = { Text(if (s.isIndonesian) "GEMINI_API_KEY (AIza...)" else "GEMINI_API_KEY (AIza...)") },
                    placeholder = { Text(if (s.isIndonesian) "Tempel API key dari Google AI Studio" else "Paste API key from Google AI Studio") },
                    singleLine = true,
                    visualTransformation = if (showApiKeyText) VisualTransformation.None else PasswordVisualTransformation(),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = GrandmasterAccent
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { showApiKeyText = !showApiKeyText }) {
                            Icon(
                                imageVector = if (showApiKeyText) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showApiKeyText) (if (s.isIndonesian) "Sembunyikan key" else "Hide key") else (if (s.isIndonesian) "Tampilkan key" else "Show key")
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_custom_gemini_key_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (s.isIndonesian) "Pilih Model Gemini" else "Select Gemini Model",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("gemini-2.5-flash", "gemini-2.5-pro", "gemini-2.0-flash").forEach { mdl ->
                        val sel = modelDraft == mdl
                        FilterChip(
                            selected = sel,
                            onClick = {
                                modelDraft = mdl
                                keyStatusMsg = null
                            },
                            label = { Text(mdl) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GrandmasterAccent.copy(alpha = 0.2f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                containerColor = MaterialTheme.colorScheme.background,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = sel,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = GrandmasterAccent.copy(alpha = 0.65f)
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = modelDraft,
                    onValueChange = {
                        modelDraft = it.trim()
                        keyStatusMsg = null
                    },
                    label = { Text(if (s.isIndonesian) "ID Model Kustom" else "Custom Model ID") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_custom_gemini_model_input")
                )
                if (keyStatusMsg != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (keyStatusOk) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldWin,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = keyStatusMsg.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (keyStatusOk) EmeraldWin else CrimsonCheck
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassButton(
                        text = if (s.isIndonesian) "Simpan" else "Save",
                        icon = Icons.Rounded.Save,
                        onClick = {
                            val cleanModel = modelDraft.ifBlank { "gemini-2.5-flash" }
                            onUpdate {
                                it.copy(
                                    customGeminiApiKey = apiKeyDraft.trim(),
                                    customGeminiModel = cleanModel
                                )
                            }
                            keyStatusOk = true
                            keyStatusMsg = if (apiKeyDraft.isBlank()) {
                                if (s.isIndonesian) "Key dikosongkan — kembali memakai Firebase AI Logic bawaan."
                                else "Key cleared — reverted to default Firebase AI Logic."
                            } else {
                                if (s.isIndonesian) "API Key & model berhasil disimpan lokal di perangkat."
                                else "API Key & model saved locally on this device."
                            }
                        },
                        testTag = "settings_save_gemini_key_button",
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = if (isTestingKey) (if (s.isIndonesian) "Menguji..." else "Testing...") else (if (s.isIndonesian) "Tes Koneksi" else "Test Key"),
                        icon = Icons.Rounded.NetworkCheck,
                        primary = false,
                        enabled = !isTestingKey,
                        onClick = {
                            val targetKey = apiKeyDraft.trim()
                            val targetModel = modelDraft.ifBlank { "gemini-2.5-flash" }
                            isTestingKey = true
                            keyStatusMsg = null
                            scope.launch {
                                val res = GeminiChessCoach.testCustomApiKey(
                                    apiKey = targetKey,
                                    modelName = targetModel,
                                    isIndonesian = s.isIndonesian
                                )
                                isTestingKey = false
                                res.onSuccess { msg ->
                                    keyStatusOk = true
                                    keyStatusMsg = msg
                                }.onFailure { err ->
                                    keyStatusOk = false
                                    keyStatusMsg = err.message ?: (if (s.isIndonesian) "Gagal menghubungi Gemini API." else "Failed to reach Gemini API.")
                                }
                            }
                        },
                        testTag = "settings_test_gemini_key_button",
                        modifier = Modifier.weight(1f)
                    )
                }
                if (isTestingKey) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = GrandmasterAccent)
                        Text(
                            text = if (s.isIndonesian) "Memeriksa koneksi ke Gemini API..." else "Checking connection to Gemini API...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassButton(
                        text = if (s.isIndonesian) "Reset Key" else "Clear Key",
                        icon = Icons.Rounded.DeleteOutline,
                        primary = false,
                        accentColor = CrimsonCheck,
                        onClick = {
                            apiKeyDraft = ""
                            modelDraft = "gemini-2.5-flash"
                            onUpdate { it.copy(customGeminiApiKey = "", customGeminiModel = "gemini-2.5-flash") }
                            keyStatusOk = true
                            keyStatusMsg = if (s.isIndonesian) "Direset ke Firebase AI Logic bawaan." else "Reset to default Firebase AI Logic."
                        },
                        testTag = "settings_clear_gemini_key_button",
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = if (s.isIndonesian) "Tutorial Cara Setting" else "Setup Tutorial",
                        icon = Icons.Rounded.HelpOutline,
                        primary = false,
                        onClick = { showGeminiTutorial = true },
                        testTag = "settings_gemini_tutorial_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 0.5. V6 NOTATION, COORDINATES & PIECE NAMES
            LiquidGlassCard {
                SectionHeader(
                    if (s.isIndonesian) "Notasi, Koordinat & Bahasa Catur" else "Notation, Coordinates & Piece Names",
                    GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (s.isIndonesian) "Gaya Koordinat Papan (A–H incl. C & F, 1–8)" else "Board Coordinate Style (A–H, 1–8)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = CoordinateStyle.entries.map { if (s.isIndonesian) it.labelId else it.labelEn },
                    selectedIndex = CoordinateStyle.fromId(settings.coordinateStyle).ordinal,
                    onSelect = { idx ->
                        onUpdate { it.copy(coordinateStyle = CoordinateStyle.entries[idx].name, showCoordinates = idx != 2) }
                    },
                    testTagPrefix = "settings_coord"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (s.isIndonesian) "Bahasa Kode Notasi" else "Notation Code Language",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = listOf("EN (K Q R B N)", "ID (R M B G K)"),
                    selectedIndex = if (settings.useIndonesianNotation) 1 else 0,
                    onSelect = { idx -> onUpdate { it.copy(useIndonesianNotation = idx == 1) } },
                    testTagPrefix = "settings_notation_lang"
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (s.isIndonesian) {
                        "Penting: di EN, R = Rook (Benteng). Di ID, R = Raja dan B = Benteng."
                    } else {
                        "Note: EN uses R = Rook, K = King. ID uses R = Raja (King), B = Benteng (Rook)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (s.isIndonesian) "Label Nama / Kode pada Bidak 2D" else "2D Piece Label Badge",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = PieceLabelStyle.entries.map { if (s.isIndonesian) it.labelId else it.labelEn },
                    selectedIndex = PieceLabelStyle.fromId(settings.pieceLabelStyle).ordinal,
                    onSelect = { idx -> onUpdate { it.copy(pieceLabelStyle = PieceLabelStyle.entries[idx].name) } },
                    testTagPrefix = "settings_piece_label"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Buka Kamus Catur & Panduan" else "Open Chess Dictionary",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    primary = false,
                    onClick = { showDictionarySheet = true },
                    testTag = "settings_open_dictionary_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 1. GRAPHICS
            LiquidGlassCard {
                SectionHeader(s.secGraphics, GrandmasterAccent)
                Spacer(modifier = Modifier.height(10.dp))
                Text(s.renderMode, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = listOf("2D Vector", "3D OpenGL"),
                    selectedIndex = if (settings.renderMode == RenderMode.MODE_2D) 0 else 1,
                    onSelect = { idx -> onUpdate { it.copy(renderMode = if (idx == 0) RenderMode.MODE_2D else RenderMode.MODE_3D) } },
                    testTagPrefix = "settings_render"
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(s.quality, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = GraphicsQuality.entries.map {
                        when (it) {
                            GraphicsQuality.LOW -> "Performance"
                            GraphicsQuality.MEDIUM -> "Balanced"
                            GraphicsQuality.HIGH -> "Ultra"
                        }
                    },
                    selectedIndex = settings.quality.ordinal,
                    onSelect = { idx -> onUpdate { it.copy(quality = GraphicsQuality.entries[idx]) } }
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    "${s.boardTheme} (${BoardTheme.entries.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                BoardSkinCarousel(
                    selectedTheme = settings.boardTheme,
                    pieceTheme = settings.pieceTheme,
                    onSelect = { theme -> onUpdate { it.copy(boardTheme = theme) } }
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    "${s.pieceTheme} (${PieceTheme.entries.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                PieceSkinCarousel(
                    boardTheme = settings.boardTheme,
                    selectedPieceTheme = settings.pieceTheme,
                    onSelect = { pt -> onUpdate { it.copy(pieceTheme = pt) } }
                )
                Spacer(modifier = Modifier.height(14.dp))
                GlassToggle(
                    label = if (s.isIndonesian) "Tampilkan Meja & Robot AI 3D" else "Show 3D Table & AI Robot",
                    subtitle = if (s.isIndonesian) "Meja kayu/marmer realistis + lawan robot duduk di mode 3D" else "Realistic table + seated AI robot opponent in 3D mode",
                    checked = settings.show3DRobotAndTable,
                    onCheckedChange = { v -> onUpdate { it.copy(show3DRobotAndTable = v) } },
                    testTag = "settings_3d_table_robot_toggle"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    if (s.isIndonesian) "Skin Meja 3D (${TableTheme.entries.size})" else "3D Table Skins (${TableTheme.entries.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                TableSkinCarousel(
                    selectedTable = settings.tableTheme,
                    onSelect = { tt -> onUpdate { it.copy(tableTheme = tt) } }
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    if (s.isIndonesian) "Skin Robot AI 3D (${RobotSkin.entries.size})" else "3D AI Robot Skins (${RobotSkin.entries.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                RobotSkinCarousel(
                    selectedRobot = settings.robotSkin,
                    onSelect = { rs -> onUpdate { it.copy(robotSkin = rs) } }
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    if (s.isIndonesian) "Gender Robot AI" else "AI Robot Gender",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = CharacterGender.entries.map { if (s.isIndonesian) it.labelId else it.labelEn },
                    selectedIndex = CharacterGender.entries.indexOf(settings.robotGender).coerceAtLeast(0),
                    onSelect = { i -> onUpdate { it.copy(robotGender = CharacterGender.entries[i]) } }
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    if (s.isIndonesian) "Skin Commander 3D (${CommanderSkin.entries.size})" else "3D Commander Skins (${CommanderSkin.entries.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                CommanderSkinCarousel(
                    selectedCommander = settings.commanderSkin,
                    onSelect = { cs -> onUpdate { it.copy(commanderSkin = cs) } }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    if (s.isIndonesian) "Gender Commander" else "Commander Gender",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = CharacterGender.entries.map { if (s.isIndonesian) it.labelId else it.labelEn },
                    selectedIndex = CharacterGender.entries.indexOf(settings.commanderGender).coerceAtLeast(0),
                    onSelect = { i -> onUpdate { it.copy(commanderGender = CharacterGender.entries[i]) } }
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    if (s.isIndonesian) "Latar Suasana 3D (${StageEnvironment.entries.size})" else "3D Stage Venues (${StageEnvironment.entries.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                EnvironmentSkinCarousel(
                    selectedEnv = settings.stageEnvironment,
                    onSelect = { env -> onUpdate { it.copy(stageEnvironment = env) } }
                )
                Spacer(modifier = Modifier.height(12.dp))
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Buka Studio 3D (Aksi, Hiasan, Penonton & Suara)" else "Open 3D Studio (Emotes, Decor, Crowd & TTS)",
                    onClick = { showSceneStudio = true },
                    primary = false,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlassToggle(s.shadows, settings.shadowsEnabled, { v -> onUpdate { it.copy(shadowsEnabled = v) } })
                GlassToggle(s.lightingEffects, settings.lightingEffects, { v -> onUpdate { it.copy(lightingEffects = v) } })
                GlassSlider(
                    label = s.animIntensity,
                    value = settings.animationIntensity,
                    onValueChange = { v -> onUpdate { it.copy(animationIntensity = v) } },
                    valueLabel = "${(settings.animationIntensity * 100).toInt()}%"
                )
                GlassSegmentedControl(
                    options = listOf("30 FPS", "60 FPS"),
                    selectedIndex = if (settings.fpsLimit <= 30) 0 else 1,
                    onSelect = { idx -> onUpdate { it.copy(fpsLimit = if (idx == 0) 30 else 60) } }
                )
            }

            // 2. GAMEPLAY
            LiquidGlassCard {
                SectionHeader(s.secGameplay, GrandmasterAccent)
                Spacer(modifier = Modifier.height(10.dp))
                Text(s.aiDifficulty, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AiDifficulty.entries.forEach { d ->
                        val sel = settings.aiDifficulty == d
                        FilterChip(
                            selected = sel,
                            onClick = { onUpdate { it.copy(aiDifficulty = d) } },
                            label = { Text(if (s.isIndonesian) d.labelId else d.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GrandmasterAccent.copy(alpha = 0.2f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                containerColor = MaterialTheme.colorScheme.background,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = sel,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = GrandmasterAccent.copy(alpha = 0.65f)
                            )
                        )
                    }
                }
                if (settings.aiDifficulty == AiDifficulty.ADAPTIVE) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (s.isIndonesian) {
                            "Level adaptif saat ini: ${settings.adaptiveAiLevel}/6 (menyesuaikan otomatis setelah menang/kalah)."
                        } else {
                            "Current adaptive level: ${settings.adaptiveAiLevel}/6 (adjusts automatically after wins/losses)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = GrandmasterAccent
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(s.aiPersonality, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AiPersonality.entries.forEach { p ->
                        val sel = settings.aiPersonality == p
                        FilterChip(
                            selected = sel,
                            onClick = { onUpdate { it.copy(aiPersonality = p) } },
                            label = { Text(if (s.isIndonesian) p.labelId else p.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GrandmasterAccent.copy(alpha = 0.2f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                containerColor = MaterialTheme.colorScheme.background,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = sel,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = GrandmasterAccent.copy(alpha = 0.65f)
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (s.isIndonesian) settings.aiPersonality.descId else settings.aiPersonality.descEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlassToggle(s.legalHints, settings.showLegalHints, { v -> onUpdate { it.copy(showLegalHints = v) } })
                GlassToggle(
                    if (s.isIndonesian) "Koordinat Papan (a–h, 1–8)" else "Board Coordinates (a–h, 1–8)",
                    settings.showCoordinates,
                    { v -> onUpdate { it.copy(showCoordinates = v) } }
                )
                GlassToggle(
                    if (s.isIndonesian) "Bar Evaluasi Langsung" else "Live Evaluation Bar",
                    settings.showEvalBar,
                    { v -> onUpdate { it.copy(showEvalBar = v) } }
                )
                GlassToggle(s.autoRotate, settings.autoRotateBoard, { v -> onUpdate { it.copy(autoRotateBoard = v) } })
                GlassToggle(s.confirmMove, settings.confirmMove, { v -> onUpdate { it.copy(confirmMove = v) } })
            }

            // 3. AUDIO
            LiquidGlassCard {
                SectionHeader(s.secAudio, GrandmasterAccent)
                Spacer(modifier = Modifier.height(8.dp))
                GlassToggle(
                    if (s.isIndonesian) "Bisukan Semua Suara" else "Mute All Audio",
                    settings.audioMuted,
                    { v -> onUpdate { it.copy(audioMuted = v) } }
                )
                GlassSlider(
                    s.masterVolume, settings.masterVolume,
                    { v -> onUpdate { it.copy(masterVolume = v) } },
                    "${(settings.masterVolume * 100).toInt()}%"
                )
                GlassSlider(
                    s.sfxVolume, settings.sfxVolume,
                    { v -> onUpdate { it.copy(sfxVolume = v) } },
                    "${(settings.sfxVolume * 100).toInt()}%"
                )
                GlassSlider(
                    if (s.isIndonesian) "Suara UI / Tombol" else "UI / Click Volume",
                    settings.uiVolume,
                    { v -> onUpdate { it.copy(uiVolume = v) } },
                    "${(settings.uiVolume * 100).toInt()}%"
                )
                GlassSlider(
                    s.ambientVolume, settings.ambientVolume,
                    { v -> onUpdate { it.copy(ambientVolume = v) } },
                    "${(settings.ambientVolume * 100).toInt()}%"
                )
                GlassToggle(s.vibration, settings.vibrationEnabled, { v -> onUpdate { it.copy(vibrationEnabled = v) } })
            }

            // 4. ACCESSIBILITY
            LiquidGlassCard {
                SectionHeader(s.secAccessibility, GrandmasterAccent)
                Spacer(modifier = Modifier.height(6.dp))
                GlassToggle(s.reduceAnim, settings.reduceAnimations, { v -> onUpdate { it.copy(reduceAnimations = v) } })
                GlassToggle(s.reduceTrans, settings.reduceTransparency, { v -> onUpdate { it.copy(reduceTransparency = v) } })
                GlassToggle(s.highContrast, settings.highContrast, { v -> onUpdate { it.copy(highContrast = v) } })
                GlassToggle(s.largeText, settings.largeText, { v -> onUpdate { it.copy(largeText = v) } })
            }

            // 5. GENERAL
            LiquidGlassCard {
                SectionHeader(s.secGeneral, GrandmasterAccent)
                Spacer(modifier = Modifier.height(10.dp))
                Text(s.language, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = listOf("Indonesia", "English"),
                    selectedIndex = if (settings.language == AppLanguage.ID) 0 else 1,
                    onSelect = { idx ->
                        onUpdate { it.copy(language = if (idx == 0) AppLanguage.ID else AppLanguage.EN) }
                    },
                    testTagPrefix = "settings_lang"
                )
                Spacer(modifier = Modifier.height(8.dp))
                GlassToggle(s.batterySaver, settings.batterySaver, { v -> onUpdate { it.copy(batterySaver = v, fpsLimit = if (v) 30 else 60) } })
                Spacer(modifier = Modifier.height(10.dp))
                LiquidGlassButton(
                    text = s.exportHistory,
                    icon = Icons.Rounded.FileDownload,
                    primary = false,
                    onClick = onExportAllPgn,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                LiquidGlassButton(
                    text = s.resetSettings,
                    icon = Icons.Rounded.RestartAlt,
                    primary = false,
                    accentColor = CrimsonCheck,
                    onClick = { showResetConfirm = true },
                    testTag = "settings_reset_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showResetConfirm) {
        GlassModal(onDismiss = { showResetConfirm = false }) {
            Text(
                text = if (s.isIndonesian) "Reset Semua Pengaturan?" else "Reset All Settings?",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (s.isIndonesian) {
                    "Preferensi grafis, skin papan, audio, dan bahasa akan dikembalikan ke bawaan V12.0. Progres & riwayat pertandingan tetap aman."
                } else {
                    "Graphics, board skins, audio, and language preferences will return to V12.0 defaults. Match history and profile progress stay safe."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassButton(
                    text = s.cancel,
                    primary = false,
                    onClick = { showResetConfirm = false },
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Reset" else "Reset",
                    accentColor = CrimsonCheck,
                    onClick = {
                        onResetSettings()
                        showResetConfirm = false
                    },
                    testTag = "confirm_reset_settings_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showResetLearningConfirm) {
        GlassModal(onDismiss = { showResetLearningConfirm = false }) {
            Text(
                text = if (s.isIndonesian) "Reset Data Pembelajaran?" else "Reset Learning Data?",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (s.isIndonesian) {
                    "Data statistik gaya bermain lokal akan dihapus. Riwayat pertandingan & pengaturan utama tetap aman."
                } else {
                    "Local player tendency statistics will be cleared. Match history and core settings remain safe."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassButton(
                    text = s.cancel,
                    primary = false,
                    onClick = { showResetLearningConfirm = false },
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Hapus" else "Clear",
                    accentColor = CrimsonCheck,
                    onClick = {
                        onResetPlayerLearning()
                        showResetLearningConfirm = false
                    },
                    testTag = "confirm_reset_learning_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showDictionarySheet) {
        ChessDictionarySheet(
            settings = settings,
            onUpdateSettings = onUpdate,
            onDismiss = { showDictionarySheet = false }
        )
    }

    if (showGeminiTutorial) {
        GeminiKeyTutorialSheet(
            onDismiss = { showGeminiTutorial = false }
        )
    }

    if (showSceneStudio) {
        SceneStudioSheet(
            settings = settings,
            onUpdateSettings = onUpdate,
            onDismiss = { showSceneStudio = false }
        )
    }
}

@Composable
private fun SectionHeader(title: String, color: Color) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = color
    )
}
