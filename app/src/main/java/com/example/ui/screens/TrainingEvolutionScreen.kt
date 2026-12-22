package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ai.EvolutionVerdict
import com.example.core.ui.GlassBadge
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.GlassProgressBar
import com.example.core.ui.GlassSegmentedControl
import com.example.core.ui.GlassSlider
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.storage.EvolutionGenerationEntity
import com.example.ui.BenchmarkUiState
import com.example.ui.TrainingUiState
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GrandmasterAccent
import com.example.ui.theme.V4Gold

@Composable
fun TrainingEvolutionScreen(
    trainingState: TrainingUiState,
    benchmarkState: BenchmarkUiState,
    generations: List<EvolutionGenerationEntity>,
    onUpdateTraining: ((TrainingUiState) -> TrainingUiState) -> Unit,
    onStartEvolution: () -> Unit,
    onStopTraining: () -> Unit,
    onRollback: (EvolutionGenerationEntity) -> Unit,
    onRunBenchmark: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tab by remember { mutableIntStateOf(0) } // 0=Training, 1=Evolusi, 2=Benchmark

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 36.dp)
    ) {
        GlassNavigationBar(
            title = "Training & Evolution Lab",
            subtitle = "BZ EVOLUTION • Gen ${trainingState.activeGeneration}",
            onBack = onBack,
            backIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            trailing = {
                GlassBadge(
                    text = if (trainingState.isRunning) "AKTIF" else "Klasik V6",
                    color = if (trainingState.isRunning) EmeraldWin else GrandmasterAccent
                )
            }
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            GlassSegmentedControl(
                options = listOf("Training", "Evolusi", "Benchmark"),
                selectedIndex = tab,
                onSelect = { tab = it },
                testTagPrefix = "lab_tab"
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (tab) {
                0 -> {
                    // Honest Neural Evaluator card
                    LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Status Evaluator", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            GlassBadge("Classical V6", V4Gold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Model Neural terkuantisasi belum dibundel pada versi V6.0. Pelatihan & evaluasi aktif menggunakan BZONE Classical Evaluator V6 (LMR, NMP, History Heuristic, Check Extension, Aspiration Windows) dengan bobot yang benar-benar dimutasi, divalidasi, dan dapat diekspor/impor lewat JSON.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                        Text("Siklus Mutasi & Validasi", style = MaterialTheme.typography.titleMedium, color = GrandmasterAccent)
                        Spacer(modifier = Modifier.height(8.dp))
                        GlassSlider(
                            label = "Jumlah Kandidat",
                            value = trainingState.candidates / 6f,
                            onValueChange = { v ->
                                if (!trainingState.isRunning) onUpdateTraining { it.copy(candidates = (v * 6f).toInt().coerceIn(1, 6)) }
                            },
                            valueLabel = "${trainingState.candidates}"
                        )
                        GlassSlider(
                            label = "Game per Pasangan (tukar warna)",
                            value = trainingState.gamesPerPair / 6f,
                            onValueChange = { v ->
                                if (!trainingState.isRunning) onUpdateTraining { it.copy(gamesPerPair = (v * 6f).toInt().coerceIn(2, 6)) }
                            },
                            valueLabel = "${trainingState.gamesPerPair}"
                        )
                        GlassSlider(
                            label = "Tingkat Mutasi",
                            value = (trainingState.mutationRate / 0.5f).coerceIn(0f, 1f),
                            onValueChange = { v ->
                                if (!trainingState.isRunning) onUpdateTraining { it.copy(mutationRate = (v * 0.5f).coerceIn(0.04f, 0.5f)) }
                            },
                            valueLabel = "${(trainingState.mutationRate * 100).toInt()}%"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(trainingState.statusText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(6.dp))
                        GlassProgressBar(progress = trainingState.progress, height = 6.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        trainingState.lastVerdict?.let { v ->
                            val badgeColor = when (v) {
                                EvolutionVerdict.VERIFIED_PROMOTED -> EmeraldWin
                                EvolutionVerdict.UNVERIFIED -> AmberWarn
                                EvolutionVerdict.REJECTED -> CrimsonCheck
                            }
                            GlassBadge(
                                "${v.labelId} • Train ${trainingState.lastTrainPct ?: 0}% / Val ${trainingState.lastValPct ?: 0}%",
                                badgeColor
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        if (!trainingState.isRunning) {
                            LiquidGlassButton(
                                text = "Jalankan Siklus Evolusi",
                                icon = Icons.Rounded.PlayArrow,
                                onClick = onStartEvolution,
                                testTag = "start_evolution_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            LiquidGlassButton(
                                text = "Hentikan Pelatihan",
                                icon = Icons.Rounded.Stop,
                                accentColor = CrimsonCheck,
                                onClick = onStopTraining,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                        Text("Bobot Aktif BZ EVOLUTION (Gen ${trainingState.activeGeneration})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(6.dp))
                        val w = trainingState.activeEvolutionWeights
                        Text(
                            "P:${w.pawnValue}  N:${w.knightValue}  B:${w.bishopValue}  R:${w.rookValue}  Q:${w.queenValue}\n" +
                                "Pusat:${w.centerControl}  Mob:${w.mobilityWeight}  King:${w.kingSafetyShield}  Pair:${w.bishopPairBonus}  Pass:${w.passedPawnScale}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                1 -> {
                    if (generations.isEmpty()) {
                        LiquidGlassCard(contentPadding = PaddingValues(16.dp)) {
                            Text(
                                "Belum ada riwayat generasi. Jalankan siklus di tab Training untuk menghasilkan kandidat baru.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        generations.forEach { g ->
                            val badgeColor = when (g.verdict) {
                                EvolutionVerdict.VERIFIED_PROMOTED.name -> EmeraldWin
                                EvolutionVerdict.UNVERIFIED.name -> AmberWarn
                                else -> CrimsonCheck
                            }
                            LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Gen ${g.generationNumber} (${g.candidateId})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    GlassBadge(g.verdict.replace('_', ' '), badgeColor)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(g.summaryId, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Latih: ${g.trainScorePct}%  •  Validasi: ${g.validationScorePct}% (${g.validationGames} game)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GrandmasterAccent
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LiquidGlassButton(
                                    text = "Rollback ke Gen ini",
                                    icon = Icons.Rounded.Restore,
                                    primary = false,
                                    onClick = { onRollback(g) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                2 -> {
                    LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                        Text("Benchmark Perangkat Nyata", style = MaterialTheme.typography.titleMedium, color = GrandmasterAccent)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Mengukur Perft kedalaman 2 (target 400 node), latensi evaluator posisi, NPS pencarian engine, serta penggunaan RAM heap saat ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LiquidGlassButton(
                            text = if (benchmarkState.isRunning) "Mengukur..." else "Jalankan Benchmark",
                            icon = Icons.Rounded.Speed,
                            onClick = onRunBenchmark,
                            testTag = "run_benchmark_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                        benchmarkState.error?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Error: $it", color = CrimsonCheck, style = MaterialTheme.typography.bodySmall)
                        }
                        benchmarkState.report?.let { r ->
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            Spacer(modifier = Modifier.height(10.dp))
                            BenchRow("Perft(2) Nodes", "${r.perftDepth2Nodes} (Valid=${r.perftDepth2Nodes == 400L})")
                            BenchRow("Perft(2) Speed", "${r.perftDepth2Nps} nps (${r.perftDepth2Ms} ms)")
                            BenchRow("Eval Latency", "${r.evalLatencyMicros} µs / posisi")
                            BenchRow("Search Depth / Nodes", "d${r.searchDepth} / ${r.searchNodes} node")
                            BenchRow("Search NPS", "${r.searchNps} nps (${r.searchElapsedMs} ms)")
                            BenchRow("JVM Heap Terpakai", "${"%.1f".format(r.memoryUsedMb)} MB")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BenchRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

