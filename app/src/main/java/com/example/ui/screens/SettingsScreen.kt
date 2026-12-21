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
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.core.model.AiDifficulty
import com.example.core.model.AiPersonality
import com.example.core.model.BoardTheme
import com.example.core.model.GraphicsQuality
import com.example.core.model.PieceTheme
import com.example.core.model.PlayerSettings
import com.example.core.model.RenderMode
import com.example.core.ui.AppLanguage
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.GlassSegmentedControl
import com.example.core.ui.GlassSlider
import com.example.core.ui.GlassToggle
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.ui.components.BoardSkinCarousel
import com.example.ui.components.PieceSkinCarousel
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.GrandmasterAccent
import com.example.ui.theme.GrandmasterBg
import com.example.ui.theme.GrandmasterDivider
import com.example.ui.theme.GrandmasterTextPrimary
import com.example.ui.theme.GrandmasterTextSecondary

@Composable
fun SettingsScreen(
    settings: PlayerSettings,
    onUpdate: ((PlayerSettings) -> PlayerSettings) -> Unit,
    onExportAllPgn: () -> Unit,
    onResetSettings: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 40.dp)
    ) {
        GlassNavigationBar(
            title = s.settingsTitle,
            subtitle = "BZONE CHESS  •  V3 Grandmaster",
            onBack = onBack,
            backIcon = if (onBack != null) Icons.AutoMirrored.Rounded.ArrowBack else null
        )
        HorizontalDivider(color = GrandmasterDivider, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. GRAPHICS
            LiquidGlassCard {
                SectionHeader(s.secGraphics, GrandmasterAccent)
                Spacer(modifier = Modifier.height(10.dp))
                Text(s.renderMode, style = MaterialTheme.typography.labelLarge, color = GrandmasterTextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = listOf("2D Vector", "3D OpenGL"),
                    selectedIndex = if (settings.renderMode == RenderMode.MODE_2D) 0 else 1,
                    onSelect = { idx -> onUpdate { it.copy(renderMode = if (idx == 0) RenderMode.MODE_2D else RenderMode.MODE_3D) } },
                    testTagPrefix = "settings_render"
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(s.quality, style = MaterialTheme.typography.labelLarge, color = GrandmasterTextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = GraphicsQuality.entries.map { it.title },
                    selectedIndex = settings.quality.ordinal,
                    onSelect = { idx -> onUpdate { it.copy(quality = GraphicsQuality.entries[idx]) } }
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    "${s.boardTheme} (${BoardTheme.entries.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterTextSecondary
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
                    color = GrandmasterTextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                PieceSkinCarousel(
                    boardTheme = settings.boardTheme,
                    selectedPieceTheme = settings.pieceTheme,
                    onSelect = { pt -> onUpdate { it.copy(pieceTheme = pt) } }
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
                Text(s.aiDifficulty, style = MaterialTheme.typography.labelLarge, color = GrandmasterTextSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AiDifficulty.entries.forEach { d ->
                        val sel = settings.aiDifficulty == d
                        FilterChip(
                            selected = sel,
                            onClick = { onUpdate { it.copy(aiDifficulty = d) } },
                            label = { Text(d.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GrandmasterAccent.copy(alpha = 0.2f),
                                selectedLabelColor = GrandmasterTextPrimary,
                                containerColor = GrandmasterBg,
                                labelColor = GrandmasterTextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = sel,
                                borderColor = GrandmasterDivider,
                                selectedBorderColor = GrandmasterAccent.copy(alpha = 0.65f)
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(s.aiPersonality, style = MaterialTheme.typography.labelLarge, color = GrandmasterTextSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AiPersonality.entries.forEach { p ->
                        val sel = settings.aiPersonality == p
                        FilterChip(
                            selected = sel,
                            onClick = { onUpdate { it.copy(aiPersonality = p) } },
                            label = { Text(p.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GrandmasterAccent.copy(alpha = 0.2f),
                                selectedLabelColor = GrandmasterTextPrimary,
                                containerColor = GrandmasterBg,
                                labelColor = GrandmasterTextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = sel,
                                borderColor = GrandmasterDivider,
                                selectedBorderColor = GrandmasterAccent.copy(alpha = 0.65f)
                            )
                        )
                    }
                }
                GlassToggle(s.legalHints, settings.showLegalHints, { v -> onUpdate { it.copy(showLegalHints = v) } })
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
                Text(s.language, style = MaterialTheme.typography.labelLarge, color = GrandmasterTextSecondary)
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
                    onClick = onResetSettings,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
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
