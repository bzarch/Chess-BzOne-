package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ai.PersonalityProfile
import com.example.core.ui.GlassBadge
import com.example.core.ui.GlassIconCircleButton
import com.example.core.ui.GlassModal
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.GlassSegmentedControl
import com.example.core.ui.GlassSlider
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.storage.AiCharacterEntity
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GrandmasterAccent
import com.example.ui.theme.V4Gold

@Composable
fun AiCharactersLeaderboardScreen(
    characters: List<AiCharacterEntity>,
    activeAiId: String,
    onSelectActiveAi: (String) -> Unit,
    onSaveCustomAi: (PersonalityProfile) -> Unit,
    onDeleteCustomAi: (String) -> Unit,
    onExportJson: () -> String = { "" },
    onImportJson: (String, (String) -> Unit) -> Unit = { _, done -> done("Fitur tidak aktif.") },
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) } // 0=Karakter, 1=Leaderboard
    var showCreateModal by remember { mutableStateOf(false) }
    var showJsonModal by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 36.dp)
    ) {
        GlassNavigationBar(
            title = "Karakter & Leaderboard AI",
            subtitle = "Rating AI internal terpisah dari rating manusia",
            onBack = onBack,
            backIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassIconCircleButton(
                        icon = Icons.Rounded.ImportExport,
                        contentDescription = "Ekspor atau impor profil AI JSON",
                        onClick = { showJsonModal = true },
                        testTag = "ai_json_modal_button"
                    )
                    GlassIconCircleButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Buat karakter AI kustom",
                        onClick = { showCreateModal = true },
                        testTag = "create_custom_ai_button"
                    )
                }
            }
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            GlassSegmentedControl(
                options = listOf("Karakter AI", "Leaderboard"),
                selectedIndex = tab,
                onSelect = { tab = it }
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (tab == 0) {
                characters.forEach { ent ->
                    val isSelected = ent.id == activeAiId
                    val profile = remember(ent.personalityCsv) {
                        PersonalityProfile.fromCompactString(ent.id, ent.name, ent.personalityCsv, ent.taglineId)
                    }
                    LiquidGlassCard(
                        accentBorder = isSelected,
                        accentColor = GrandmasterAccent,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(ent.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    GlassBadge(ent.versionLabel, if (ent.isBuiltIn == 1) GrandmasterAccent else V4Gold)
                                }
                                Text(ent.taglineId, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (ent.isBuiltIn == 0) {
                                GlassIconCircleButton(
                                    icon = Icons.Rounded.Delete,
                                    contentDescription = "Hapus karakter kustom",
                                    onClick = { onDeleteCustomAi(ent.id) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Agresi ${profile.aggression} • Defensif ${profile.defense} • Taktis ${profile.tacticalPreference} • Posisi ${profile.positionalPreference} • Risiko ${profile.riskTolerance}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LiquidGlassButton(
                            text = if (isSelected) "Lawan Aktif" else "Pilih Sebagai Lawan",
                            icon = if (isSelected) Icons.Rounded.CheckCircle else null,
                            primary = !isSelected,
                            onClick = { onSelectActiveAi(ent.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                val sorted = characters.sortedByDescending { it.eloRating }
                sorted.forEachIndexed { idx, ent ->
                    val games = ent.wins + ent.draws + ent.losses
                    val scorePct = if (games > 0) (((ent.wins + ent.draws * 0.5) / games) * 100).toInt() else 0
                    LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "#${idx + 1}  ${ent.name} (${ent.versionLabel})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (idx == 0) V4Gold else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "$games game • M ${ent.wins} / S ${ent.draws} / K ${ent.losses} • Skor $scorePct%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Gen ${ent.generation} • Rata-rata ${ent.avgThinkMs} ms/langkah",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GrandmasterAccent
                                )
                            }
                            GlassBadge("Elo ${ent.eloRating}", if (idx == 0) EmeraldWin else GrandmasterAccent)
                        }
                    }
                }
            }
        }
    }

    if (showJsonModal) {
        var jsonText by remember { mutableStateOf(onExportJson()) }
        var statusMsg by remember { mutableStateOf<String?>(null) }
        GlassModal(onDismiss = { showJsonModal = false }) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "Ekspor / Impor Profil AI (JSON)",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Salin JSON untuk mencadangkan karakter & bobot Evolusi, atau tempel JSON dari perangkat lain lalu tekan Impor.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = jsonText,
                    onValueChange = {
                        jsonText = it
                        statusMsg = null
                    },
                    label = { Text("JSON Profil AI") },
                    minLines = 5,
                    maxLines = 8,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GrandmasterAccent,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                statusMsg?.let { msg ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(msg, style = MaterialTheme.typography.labelMedium, color = GrandmasterAccent)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlassButton(
                        text = "Salin JSON",
                        icon = Icons.Rounded.ContentCopy,
                        primary = false,
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("BZONE AI Profiles", jsonText))
                            Toast.makeText(context, "JSON disalin ke clipboard", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = "Impor",
                        onClick = {
                            onImportJson(jsonText) { msg -> statusMsg = msg }
                        },
                        testTag = "ai_json_import_button",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LiquidGlassButton(
                    text = "Tutup",
                    primary = false,
                    onClick = { showJsonModal = false },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showCreateModal) {
        var name by remember { mutableStateOf("Custom Strategist") }
        var aggr by remember { mutableStateOf(0.55f) }
        var def by remember { mutableStateOf(0.55f) }
        var risk by remember { mutableStateOf(0.50f) }
        var tact by remember { mutableStateOf(0.65f) }
        var posi by remember { mutableStateOf(0.65f) }
        var king by remember { mutableStateOf(0.65f) }
        var sac by remember { mutableStateOf(0.30f) }
        var err by remember { mutableStateOf(0.10f) }

        GlassModal(onDismiss = { showCreateModal = false }) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Buat Karakter AI Kustom", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(24) },
                    label = { Text("Nama Karakter") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GrandmasterAccent,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                GlassSlider("Aggression", aggr, { aggr = it }, "${(aggr * 100).toInt()}")
                GlassSlider("Defense", def, { def = it }, "${(def * 100).toInt()}")
                GlassSlider("Risk Tolerance", risk, { risk = it }, "${(risk * 100).toInt()}")
                GlassSlider("Tactical Preference", tact, { tact = it }, "${(tact * 100).toInt()}")
                GlassSlider("Positional Preference", posi, { posi = it }, "${(posi * 100).toInt()}")
                GlassSlider("King Safety", king, { king = it }, "${(king * 100).toInt()}")
                GlassSlider("Sacrifice Preference", sac, { sac = it }, "${(sac * 100).toInt()}")
                GlassSlider("Error Probability", err, { err = it }, "${(err * 100).toInt()}")
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlassButton("Batal", primary = false, onClick = { showCreateModal = false }, modifier = Modifier.weight(1f))
                    LiquidGlassButton(
                        text = "Simpan",
                        onClick = {
                            onSaveCustomAi(
                                PersonalityProfile(
                                    id = "custom_${System.currentTimeMillis()}",
                                    name = name.trim().ifBlank { "Custom AI" },
                                    taglineId = "Profil AI buatan pengguna",
                                    taglineEn = "User-created AI profile",
                                    aggression = (aggr * 100).toInt(),
                                    defense = (def * 100).toInt(),
                                    riskTolerance = (risk * 100).toInt(),
                                    tacticalPreference = (tact * 100).toInt(),
                                    positionalPreference = (posi * 100).toInt(),
                                    kingSafety = (king * 100).toInt(),
                                    sacrificePreference = (sac * 100).toInt(),
                                    errorProbability = (err * 100).toInt(),
                                    isBuiltIn = false,
                                    versionLabel = "Custom"
                                )
                            )
                            showCreateModal = false
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

