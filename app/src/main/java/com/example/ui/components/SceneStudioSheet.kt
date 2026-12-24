package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.SpeakerTarget
import com.example.core.model.CharacterAccessory
import com.example.core.model.CharacterEmote
import com.example.core.model.CharacterGender
import com.example.core.model.CommanderSkin
import com.example.core.model.CommentatorStyle
import com.example.core.model.CommentaryFrequency
import com.example.core.model.CrowdMode
import com.example.core.model.HairStyle
import com.example.core.model.PlayerSettings
import com.example.core.model.RobotSkin
import com.example.core.model.StageEnvironment
import com.example.core.model.VenueCategory
import com.example.core.model.category
import com.example.core.model.TimeOfDay
import com.example.core.model.VoicePersona
import com.example.core.model.WeatherMode
import com.example.core.ui.GlassBottomSheet
import com.example.core.ui.GlassSegmentedControl
import com.example.core.ui.GlassToggle
import com.example.core.ui.LocalBzoneStrings
import com.example.ui.theme.GrandmasterAccent

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SceneStudioSheet(
    settings: PlayerSettings,
    onUpdateSettings: ((PlayerSettings) -> PlayerSettings) -> Unit,
    onTriggerHandshake: () -> Unit = {},
    onSpeak: (text: String, target: SpeakerTarget) -> Unit = { _, _ -> },
    onStopSpeech: () -> Unit = {},
    ttsAvailable: Boolean = true,
    ttsUnavailableReason: String? = null,
    onDismiss: () -> Unit
) {
    val s = LocalBzoneStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var speechTarget by remember { mutableStateOf(SpeakerTarget.COMMANDER) }
    var cmdDraft by remember(settings.customCommanderSpeech) { mutableStateOf(settings.customCommanderSpeech) }
    var botDraft by remember(settings.customRobotSpeech) { mutableStateOf(settings.customRobotSpeech) }

    val tabLabels = if (s.isIndonesian) {
        listOf("Latar", "Karakter", "Aksi", "Hiasan", "Bicara")
    } else {
        listOf("Venue", "Characters", "Emotes", "Decor", "Voice")
    }

    GlassBottomSheet(onDismiss = onDismiss) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = GrandmasterAccent,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = if (s.isIndonesian) "Studio 3D BZONE V13.0" else "BZONE V13.0 3D Studio",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (s.isIndonesian) {
                        "${StageEnvironment.entries.size} Latar (Nongkrong, Kampung, Kota Indo & Dunia), cuaca, pose & suara"
                    } else {
                        "${StageEnvironment.entries.size} venues (Hangout, Village, Indo City & World), weather, poses & voice"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabLabels.forEachIndexed { idx, label ->
                FilterChip(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    modifier = Modifier.testTag("studio_tab_$idx"),
                    label = { Text(label, fontWeight = if (selectedTab == idx) FontWeight.SemiBold else FontWeight.Normal) },
                    leadingIcon = {
                        Icon(
                            imageVector = when (idx) {
                                0 -> Icons.Rounded.Landscape
                                1 -> Icons.Rounded.Person
                                2 -> Icons.Rounded.TheaterComedy
                                3 -> Icons.Rounded.Tune
                                else -> Icons.Rounded.RecordVoiceOver
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (selectedTab) {
            0 -> {
                // Venue / Background Scenery Selector
                Text(
                    text = if (s.isIndonesian) "Pilih Latar Suasana 3D (${StageEnvironment.entries.size})" else "Choose 3D Venue (${StageEnvironment.entries.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                EnvironmentSkinCarousel(
                    selectedEnv = settings.stageEnvironment,
                    onSelect = { env -> onUpdateSettings { it.copy(stageEnvironment = env) } }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (s.isIndonesian) {
                        "${settings.stageEnvironment.titleId}: ${settings.stageEnvironment.descId}"
                    } else {
                        "${settings.stageEnvironment.titleEn}: ${settings.stageEnvironment.descEn}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                var selectedVenueCategory by remember { mutableStateOf(VenueCategory.ALL) }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    VenueCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedVenueCategory == cat,
                            onClick = { selectedVenueCategory = cat },
                            modifier = Modifier.testTag("studio_env_cat_${cat.id}"),
                            label = { Text(if (s.isIndonesian) cat.labelId else cat.labelEn) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                val filteredEnvs = remember(selectedVenueCategory) {
                    if (selectedVenueCategory == VenueCategory.ALL) {
                        StageEnvironment.entries
                    } else {
                        StageEnvironment.entries.filter { it.category == selectedVenueCategory }
                    }
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filteredEnvs.forEach { env ->
                        FilterChip(
                            selected = settings.stageEnvironment == env,
                            onClick = { onUpdateSettings { it.copy(stageEnvironment = env) } },
                            modifier = Modifier.testTag("studio_env_chip_${env.id}"),
                            label = { Text(if (s.isIndonesian) env.titleId else env.titleEn) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (s.isIndonesian) "Waktu Hari (Time of Day)" else "Time of Day",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TimeOfDay.entries.forEach { tod ->
                        FilterChip(
                            selected = settings.timeOfDay == tod,
                            onClick = { onUpdateSettings { it.copy(timeOfDay = tod) } },
                            modifier = Modifier.testTag("studio_tod_${tod.id}"),
                            label = { Text(if (s.isIndonesian) tod.labelId else tod.labelEn) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (s.isIndonesian) "Cuaca & Partikel 3D" else "Weather & 3D Particles",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WeatherMode.entries.forEach { wm ->
                        FilterChip(
                            selected = settings.weatherMode == wm,
                            onClick = { onUpdateSettings { it.copy(weatherMode = wm) } },
                            modifier = Modifier.testTag("studio_weather_${wm.id}"),
                            label = { Text(if (s.isIndonesian) wm.labelId else wm.labelEn) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (s.isIndonesian) "Kontrol Kamera 3D" else "3D Camera Controls",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (s.isIndonesian) {
                        "Sensitivitas Orbit: ${String.format("%.1fx", settings.cameraSensitivity)}"
                    } else {
                        "Orbit Sensitivity: ${String.format("%.1fx", settings.cameraSensitivity)}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = settings.cameraSensitivity.coerceIn(0.4f, 2.2f),
                    onValueChange = { v -> onUpdateSettings { it.copy(cameraSensitivity = v.coerceIn(0.4f, 2.2f)) } },
                    valueRange = 0.4f..2.2f,
                    modifier = Modifier.testTag("camera_sensitivity_slider")
                )
                GlassToggle(
                    label = if (s.isIndonesian) "Kunci Orbit Kamera" else "Lock Camera Orbit",
                    checked = settings.cameraLockOrbit,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(cameraLockOrbit = v) } }
                )
            }

            1 -> {
                // Characters, Male/Female Gender & Expanded Skins
                GlassToggle(
                    label = if (s.isIndonesian) "Tampilkan Meja & Robot AI 3D" else "Show 3D Table & AI Robot",
                    checked = settings.show3DRobotAndTable,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(show3DRobotAndTable = v) } }
                )
                GlassToggle(
                    label = if (s.isIndonesian) "Tampilkan Karakter Commander 3D" else "Show 3D Commander Character",
                    checked = settings.showCommander,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(showCommander = v) } }
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    if (s.isIndonesian) "Gender Commander" else "Commander Gender",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = CharacterGender.entries.map { if (s.isIndonesian) it.labelId else it.labelEn },
                    selectedIndex = CharacterGender.entries.indexOf(settings.commanderGender).coerceAtLeast(0),
                    onSelect = { i -> onUpdateSettings { it.copy(commanderGender = CharacterGender.entries[i]) } }
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    if (s.isIndonesian) "Gender Robot AI" else "AI Robot Gender",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = CharacterGender.entries.map { if (s.isIndonesian) it.labelId else it.labelEn },
                    selectedIndex = CharacterGender.entries.indexOf(settings.robotGender).coerceAtLeast(0),
                    onSelect = { i -> onUpdateSettings { it.copy(robotGender = CharacterGender.entries[i]) } }
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    if (s.isIndonesian) "Rambut Commander" else "Commander Hair",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HairStyle.entries.forEach { hs ->
                        FilterChip(
                            selected = settings.commanderHair == hs,
                            onClick = { onUpdateSettings { it.copy(commanderHair = hs) } },
                            modifier = Modifier.testTag("cmd_hair_${hs.id}"),
                            label = { Text(if (s.isIndonesian) hs.labelId else hs.labelEn) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    if (s.isIndonesian) "Aksesori Commander" else "Commander Accessory",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CharacterAccessory.entries.forEach { acc ->
                        FilterChip(
                            selected = settings.commanderAccessory == acc,
                            onClick = { onUpdateSettings { it.copy(commanderAccessory = acc) } },
                            modifier = Modifier.testTag("cmd_acc_${acc.id}"),
                            label = { Text(if (s.isIndonesian) acc.labelId else acc.labelEn) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    if (s.isIndonesian) "Rambut Robot AI" else "AI Robot Hair",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HairStyle.entries.forEach { hs ->
                        FilterChip(
                            selected = settings.robotHair == hs,
                            onClick = { onUpdateSettings { it.copy(robotHair = hs) } },
                            modifier = Modifier.testTag("bot_hair_${hs.id}"),
                            label = { Text(if (s.isIndonesian) hs.labelId else hs.labelEn) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    if (s.isIndonesian) "Aksesori Robot AI" else "AI Robot Accessory",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CharacterAccessory.entries.forEach { acc ->
                        FilterChip(
                            selected = settings.robotAccessory == acc,
                            onClick = { onUpdateSettings { it.copy(robotAccessory = acc) } },
                            modifier = Modifier.testTag("bot_acc_${acc.id}"),
                            label = { Text(if (s.isIndonesian) acc.labelId else acc.labelEn) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    if (s.isIndonesian) "Skin Commander (${CommanderSkin.entries.size})" else "Commander Skins (${CommanderSkin.entries.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                CommanderSkinCarousel(
                    selectedCommander = settings.commanderSkin,
                    onSelect = { cs -> onUpdateSettings { it.copy(commanderSkin = cs) } }
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    if (s.isIndonesian) "Skin Robot AI (${RobotSkin.entries.size})" else "AI Robot Skins (${RobotSkin.entries.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                RobotSkinCarousel(
                    selectedRobot = settings.robotSkin,
                    onSelect = { rs -> onUpdateSettings { it.copy(robotSkin = rs) } }
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    if (s.isIndonesian) "Skin Meja 3D (${com.example.core.model.TableTheme.entries.size})" else "3D Table Skins (${com.example.core.model.TableTheme.entries.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                TableSkinCarousel(
                    selectedTable = settings.tableTheme,
                    onSelect = { tt -> onUpdateSettings { it.copy(tableTheme = tt) } }
                )
            }

            2 -> {
                // Emotes + Prominent Handshake Button
                Button(
                    onClick = { onTriggerHandshake() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("studio_handshake_button")
                ) {
                    Icon(Icons.Rounded.Handshake, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (s.isIndonesian) "Salaman Tangan Sekarang!" else "Shake Hands Now!",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    if (s.isIndonesian) "Aksi / Emote Commander" else "Commander Emote",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CharacterEmote.entries.forEach { emote ->
                        FilterChip(
                            selected = settings.commanderEmote == emote,
                            onClick = {
                                if (emote == CharacterEmote.HANDSHAKE) onTriggerHandshake()
                                else onUpdateSettings { it.copy(commanderEmote = emote) }
                            },
                            modifier = Modifier.testTag("cmd_emote_${emote.id}"),
                            label = { Text(if (s.isIndonesian) emote.labelId else emote.labelEn) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    if (s.isIndonesian) "Aksi / Emote Robot AI" else "AI Robot Emote",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CharacterEmote.entries.forEach { emote ->
                        FilterChip(
                            selected = settings.robotEmote == emote,
                            onClick = {
                                if (emote == CharacterEmote.HANDSHAKE) onTriggerHandshake()
                                else onUpdateSettings { it.copy(robotEmote = emote) }
                            },
                            modifier = Modifier.testTag("bot_emote_${emote.id}"),
                            label = { Text(if (s.isIndonesian) emote.labelId else emote.labelEn) }
                        )
                    }
                }
            }

            3 -> {
                // Editable Props + Anomaly Spectators Crowd
                Text(
                    if (s.isIndonesian) "Hiasan Meja 3D (Bisa Diedit)" else "Editable 3D Table Props",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                GlassToggle(if (s.isIndonesian) "Jam Catur" else "Chess Clock", settings.decorClock, { v -> onUpdateSettings { it.copy(decorClock = v) } })
                GlassToggle(if (s.isIndonesian) "Lampu Studio" else "Desk Lamp", settings.decorLamp, { v -> onUpdateSettings { it.copy(decorLamp = v) } })
                GlassToggle(if (s.isIndonesian) "Set Kopi & Uap" else "Coffee Cup & Steam", settings.decorCoffeeSet, { v -> onUpdateSettings { it.copy(decorCoffeeSet = v) } })
                GlassToggle(if (s.isIndonesian) "Piala Emas" else "Gold Trophy", settings.decorTrophy, { v -> onUpdateSettings { it.copy(decorTrophy = v) } })
                GlassToggle(if (s.isIndonesian) "Tanaman Bonsai" else "Bonsai Plant", settings.decorPlants, { v -> onUpdateSettings { it.copy(decorPlants = v) } })
                GlassToggle(if (s.isIndonesian) "Buku & Lembar Skor" else "Books & Scoresheet", settings.decorBooks, { v -> onUpdateSettings { it.copy(decorBooks = v) } })
                GlassToggle(if (s.isIndonesian) "Baki Bidak Mati" else "Captured Tray", settings.decorTray, { v -> onUpdateSettings { it.copy(decorTray = v) } })
                GlassToggle(if (s.isIndonesian) "Panggung & Cincin Arena" else "Stage Arch & Ring", settings.decorBanner, { v -> onUpdateSettings { it.copy(decorBanner = v) } })
                GlassToggle(if (s.isIndonesian) "Piring Gorengan" else "Fried Snacks Plate", settings.decorGorengan, { v -> onUpdateSettings { it.copy(decorGorengan = v) } })
                GlassToggle(if (s.isIndonesian) "Gelas Es Teh Manis" else "Iced Sweet Tea", settings.decorEsTeh, { v -> onUpdateSettings { it.copy(decorEsTeh = v) } })
                GlassToggle(if (s.isIndonesian) "Asbak Meja" else "Table Ashtray", settings.decorAshtray, { v -> onUpdateSettings { it.copy(decorAshtray = v) } })
                GlassToggle(if (s.isIndonesian) "Kipas Angin Mini" else "Mini Desk Fan", settings.decorMiniFan, { v -> onUpdateSettings { it.copy(decorMiniFan = v) } })

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    if (s.isIndonesian) "Sinematik & Audio Latar" else "Cinematic & Venue Audio",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                GlassToggle(if (s.isIndonesian) "Salaman Intro Otomatis" else "Auto Handshake Intro", settings.autoIntroHandshake, { v -> onUpdateSettings { it.copy(autoIntroHandshake = v) } })
                GlassToggle(if (s.isIndonesian) "Kamera Sinematik (Skak/Rokade)" else "Cinematic Camera (Check/Castle)", settings.cinematicCamera, { v -> onUpdateSettings { it.copy(cinematicCamera = v) } })
                GlassToggle(if (s.isIndonesian) "Suara Latar Venue & Cuaca" else "Venue & Weather Ambient", settings.venueAmbientEnabled, { v -> onUpdateSettings { it.copy(venueAmbientEnabled = v) } })

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = GrandmasterAccent, modifier = Modifier.size(18.dp))
                    Text(
                        if (s.isIndonesian) "Penonton Turnamen & Anomali" else "Tournament & Anomaly Crowd",
                        style = MaterialTheme.typography.labelLarge,
                        color = GrandmasterAccent
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = CrowdMode.entries.map { if (s.isIndonesian) it.labelId else it.labelEn },
                    selectedIndex = CrowdMode.entries.indexOf(settings.crowdMode).coerceAtLeast(0),
                    onSelect = { i -> onUpdateSettings { it.copy(crowdMode = CrowdMode.entries[i]) } }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    if (s.isIndonesian) "Jumlah Penonton: ${settings.crowdCount}" else "Spectator Count: ${settings.crowdCount}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = settings.crowdCount.toFloat(),
                    onValueChange = { v -> onUpdateSettings { it.copy(crowdCount = v.toInt().coerceIn(0, 24)) } },
                    valueRange = 0f..24f,
                    steps = 23,
                    modifier = Modifier.testTag("crowd_count_slider")
                )
            }

            else -> {
                // Character Speech (TTS) + Custom Text
                GlassToggle(
                    label = if (s.isIndonesian) "Suara Karakter Aktif (TTS)" else "Character Voice (TTS)",
                    checked = settings.characterVoiceEnabled,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(characterVoiceEnabled = v) } }
                )
                GlassToggle(
                    label = if (s.isIndonesian) "Komentar Otomatis (Skak/Skakmat)" else "Auto Banter (Check/Mate)",
                    checked = settings.autoCharacterBanter,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(autoCharacterBanter = v) } }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    if (s.isIndonesian) "Gaya Komentator Offline" else "Offline Commentator Style",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = CommentatorStyle.entries.map { if (s.isIndonesian) it.labelId else it.labelEn },
                    selectedIndex = CommentatorStyle.entries.indexOf(settings.commentatorStyle).coerceAtLeast(0),
                    onSelect = { i -> onUpdateSettings { it.copy(commentatorStyle = CommentatorStyle.entries[i]) } }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    if (s.isIndonesian) "Frekuensi Komentar" else "Commentary Frequency",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = CommentaryFrequency.entries.map { if (s.isIndonesian) it.labelId else it.labelEn },
                    selectedIndex = CommentaryFrequency.entries.indexOf(settings.commentaryFrequency).coerceAtLeast(0),
                    onSelect = { i -> onUpdateSettings { it.copy(commentaryFrequency = CommentaryFrequency.entries[i]) } }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    if (s.isIndonesian) "Persona Suara TTS" else "TTS Voice Persona",
                    style = MaterialTheme.typography.labelLarge,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    VoicePersona.entries.forEach { persona ->
                        FilterChip(
                            selected = settings.voicePersona == persona,
                            onClick = { onUpdateSettings { it.copy(voicePersona = persona) } },
                            modifier = Modifier.testTag("tts_persona_${persona.id}"),
                            label = { Text(if (s.isIndonesian) persona.labelId else persona.labelEn) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (s.isIndonesian) {
                        "Volume Suara TTS: ${(settings.ttsVolume * 100).toInt()}%"
                    } else {
                        "TTS Volume: ${(settings.ttsVolume * 100).toInt()}%"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = settings.ttsVolume.coerceIn(0f, 1f),
                    onValueChange = { v -> onUpdateSettings { it.copy(ttsVolume = v.coerceIn(0f, 1f)) } },
                    valueRange = 0f..1f,
                    modifier = Modifier.testTag("tts_volume_slider")
                )
                Text(
                    text = if (s.isIndonesian) {
                        "Kecepatan Bicara: ${String.format("%.2fx", settings.ttsSpeechRate)}"
                    } else {
                        "Speech Rate: ${String.format("%.2fx", settings.ttsSpeechRate)}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = settings.ttsSpeechRate.coerceIn(0.6f, 1.4f),
                    onValueChange = { v -> onUpdateSettings { it.copy(ttsSpeechRate = v.coerceIn(0.6f, 1.4f)) } },
                    valueRange = 0.6f..1.4f,
                    modifier = Modifier.testTag("tts_rate_slider")
                )
                if (!ttsAvailable) {
                    Text(
                        text = if (s.isIndonesian) {
                            "Catatan: TTS belum siap di perangkat ini (${ttsUnavailableReason ?: "data suara tidak tersedia"}). Balon teks tetap tampil."
                        } else {
                            "Note: TTS is unavailable on this device (${ttsUnavailableReason ?: "voice data missing"}). Speech bubbles stay active."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Spacer(modifier = Modifier.height(6.dp))
                GlassSegmentedControl(
                    options = SpeakerTarget.entries.map { if (s.isIndonesian) it.labelId else it.labelEn },
                    selectedIndex = SpeakerTarget.entries.indexOf(speechTarget).coerceAtLeast(0),
                    onSelect = { i -> speechTarget = SpeakerTarget.entries[i] }
                )
                Spacer(modifier = Modifier.height(10.dp))
                val activeDraft = if (speechTarget == SpeakerTarget.COMMANDER) cmdDraft else botDraft
                OutlinedTextField(
                    value = activeDraft,
                    onValueChange = { next ->
                        val trimmed = next.take(140)
                        if (speechTarget == SpeakerTarget.COMMANDER) {
                            cmdDraft = trimmed
                            onUpdateSettings { it.copy(customCommanderSpeech = trimmed) }
                        } else {
                            botDraft = trimmed
                            onUpdateSettings { it.copy(customRobotSpeech = trimmed) }
                        }
                    },
                    label = {
                        Text(
                            if (s.isIndonesian) "Teks Kustom ${speechTarget.labelId}"
                            else "${speechTarget.labelEn} Custom Text"
                        )
                    },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_speech_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onSpeak(activeDraft.ifBlank { if (s.isIndonesian) "Halo, siap bertanding!" else "Ready to play!" }, speechTarget) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("speak_now_button")
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (s.isIndonesian) "Ucapkan!" else "Speak!")
                    }
                    OutlinedButton(
                        onClick = {
                            val testLine = if (s.isIndonesian) {
                                "Tes suara komentator BZONE Chess. Skak, rokade, dan skakmat!"
                            } else {
                                "Testing BZONE Chess commentary voice. Check, castling, and checkmate!"
                            }
                            onSpeak(testLine, speechTarget)
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("test_voice_button")
                    ) {
                        Text(if (s.isIndonesian) "Tes" else "Test")
                    }
                    OutlinedButton(
                        onClick = onStopSpeech,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("stop_speech_button")
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Stop")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                val quickLines = if (s.isIndonesian) {
                    listOf("Mantap, ngopi dulu!", "Siap skakmat nih!", "Salam sportivitas!", "Waduh bahaya!")
                } else {
                    listOf("Nice move, coffee time!", "Checkmate incoming!", "Good game, handshake!", "Sharp tactic!")
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickLines.forEach { line ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                if (speechTarget == SpeakerTarget.COMMANDER) {
                                    cmdDraft = line
                                    onUpdateSettings { it.copy(customCommanderSpeech = line) }
                                } else {
                                    botDraft = line
                                    onUpdateSettings { it.copy(customRobotSpeech = line) }
                                }
                                onSpeak(line, speechTarget)
                            },
                            label = { Text(line) }
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}
