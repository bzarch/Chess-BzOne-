package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.model.AiDifficulty
import com.example.core.model.AiPersonality
import com.example.core.model.CharacterAccessory
import com.example.core.model.CharacterGender
import com.example.core.model.HairStyle
import com.example.core.model.PieceColor
import com.example.core.model.PlayerSettings
import com.example.core.model.RobotSkin
import com.example.core.model.StageEnvironment
import com.example.core.ui.GlassBottomSheet
import com.example.core.ui.LocalBzoneStrings
import com.example.ui.theme.GrandmasterAccent

data class BracketRival(
    val name: String,
    val tag: String,
    val robotSkin: RobotSkin,
    val gender: CharacterGender,
    val hair: HairStyle,
    val accessory: CharacterAccessory,
    val venue: StageEnvironment,
    val difficulty: AiDifficulty,
    val playerColor: PieceColor = PieceColor.WHITE,
    val personality: AiPersonality = AiPersonality.BALANCED
)

val OFFLINE_BRACKET_RIVALS: List<BracketRival> = listOf(
    BracketRival("Bang Joko", "Warkop", RobotSkin.WARKOP_BOT, CharacterGender.MALE, HairStyle.DEFAULT, CharacterAccessory.PECI_SONGKOK, StageEnvironment.WARKOP_INDO, AiDifficulty.EASY, PieceColor.WHITE, AiPersonality.BALANCED),
    BracketRival("Gatot Mech", "Nusantara", RobotSkin.GARUDA_MECHA, CharacterGender.MALE, HairStyle.SPIKY_ANIME, CharacterAccessory.BLANGKON_CROWN, StageEnvironment.CANDI_BOROBUDUR, AiDifficulty.MEDIUM, PieceColor.BLACK, AiPersonality.AGGRESSIVE),
    BracketRival("Sakura-01", "Anime", RobotSkin.EVA_UNIT_01, CharacterGender.FEMALE, HairStyle.TWIN_TAILS, CharacterAccessory.KITSUNE_MASK, StageEnvironment.KUIL_SHIBUYA, AiDifficulty.MEDIUM, PieceColor.WHITE, AiPersonality.TACTICAL),
    BracketRival("Raka Pos Ronda", "Indo", RobotSkin.KOMODO_ARMOR, CharacterGender.MALE, HairStyle.DEFAULT, CharacterAccessory.CAP_URBAN, StageEnvironment.POS_RONDA, AiDifficulty.EASY, PieceColor.BLACK, AiPersonality.DEFENSIVE),
    BracketRival("Siti Barong", "Indo", RobotSkin.BARONG_CYBER, CharacterGender.FEMALE, HairStyle.BUN_CLASSIC, CharacterAccessory.HEADSET_GAMING, StageEnvironment.CAFE_KOPI, AiDifficulty.HARD, PieceColor.WHITE, AiPersonality.POSITIONAL),
    BracketRival("Akira RX", "Anime", RobotSkin.GUNDAM_RX, CharacterGender.MALE, HairStyle.SPIKY_ANIME, CharacterAccessory.SUNGLASSES, StageEnvironment.AKIHABARA_STREET, AiDifficulty.HARD, PieceColor.BLACK, AiPersonality.AGGRESSIVE),
    BracketRival("Wayang Emas", "Nusantara", RobotSkin.WAYANG_GOLD, CharacterGender.MALE, HairStyle.DEFAULT, CharacterAccessory.BLANGKON_CROWN, StageEnvironment.CANDI_BOROBUDUR, AiDifficulty.EXPERT, PieceColor.WHITE, AiPersonality.POSITIONAL),
    BracketRival("Kitsune Holo", "Anime", RobotSkin.KITSUNE_MECHA, CharacterGender.FEMALE, HairStyle.LONG_FLOWING, CharacterAccessory.KITSUNE_MASK, StageEnvironment.KUIL_SHIBUYA, AiDifficulty.EXPERT, PieceColor.BLACK, AiPersonality.TACTICAL),
    BracketRival("Sakura Droid", "Anime", RobotSkin.SAKURA_ANDROID, CharacterGender.FEMALE, HairStyle.TWIN_TAILS, CharacterAccessory.HEADSET_GAMING, StageEnvironment.AKIHABARA_STREET, AiDifficulty.MEDIUM, PieceColor.WHITE, AiPersonality.BALANCED),
    BracketRival("Shinobi Bot", "Anime", RobotSkin.SHINOBI_DROID, CharacterGender.MALE, HairStyle.SPIKY_ANIME, CharacterAccessory.CAP_URBAN, StageEnvironment.DOJO_JEPANG, AiDifficulty.EASY, PieceColor.BLACK, AiPersonality.AGGRESSIVE),
    BracketRival("Awan Merah", "Anime", RobotSkin.AKATSUKI_BOT, CharacterGender.MALE, HairStyle.LONG_FLOWING, CharacterAccessory.STRAW_HAT, StageEnvironment.DOJO_JEPANG, AiDifficulty.HARD, PieceColor.WHITE, AiPersonality.TACTICAL),
    BracketRival("Stealth Knight", "Arena", RobotSkin.OBSIDIAN_STEALTH, CharacterGender.MALE, HairStyle.DEFAULT, CharacterAccessory.SUNGLASSES, StageEnvironment.TOURNAMENT, AiDifficulty.MASTER, PieceColor.BLACK, AiPersonality.DEFENSIVE),
    BracketRival("Frost Valkyrie", "Arena", RobotSkin.FROST_VALKYRIE, CharacterGender.FEMALE, HairStyle.LONG_FLOWING, CharacterAccessory.HEADSET_GAMING, StageEnvironment.CYBER_ARENA, AiDifficulty.MASTER, PieceColor.WHITE, AiPersonality.POSITIONAL),
    BracketRival("Void Phantom", "Anime", RobotSkin.VOID_PHANTOM, CharacterGender.FEMALE, HairStyle.BUN_CLASSIC, CharacterAccessory.NONE, StageEnvironment.DUNGEON_ANIME, AiDifficulty.HARD, PieceColor.BLACK, AiPersonality.TACTICAL),
    BracketRival("Solar Apex", "Final", RobotSkin.SOLAR_APEX, CharacterGender.MALE, HairStyle.DEFAULT, CharacterAccessory.SUNGLASSES, StageEnvironment.ISTANA_EMAS, AiDifficulty.MASTER, PieceColor.WHITE, AiPersonality.AGGRESSIVE)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LocalTournamentSheet(
    settings: PlayerSettings,
    onUpdateSettings: ((PlayerSettings) -> PlayerSettings) -> Unit,
    onLaunchBracketMatch: (BracketRival) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalBzoneStrings.current
    val sizes = listOf(4, 8, 16)
    val bracketSize = settings.savedBracketSize.takeIf { it in sizes } ?: 8
    val totalRounds = when (bracketSize) {
        4 -> 2
        8 -> 3
        else -> 4
    }
    val roundIndex = settings.savedBracketRound.coerceIn(0, totalRounds)
    val champion = settings.savedBracketChampion
    val defeated = remember(settings.savedBracketDefeatedCsv) {
        settings.savedBracketDefeatedCsv.split(",").filter { it.isNotBlank() }
    }

    val stageName = when {
        champion -> if (s.isIndonesian) "JUARA!" else "CHAMPION!"
        roundIndex >= totalRounds - 1 -> "Final"
        roundIndex == totalRounds - 2 -> "Semifinal"
        roundIndex == totalRounds - 3 && bracketSize >= 8 -> if (s.isIndonesian) "Perempat Final" else "Quarterfinal"
        else -> if (s.isIndonesian) "Babak 1" else "Round 1"
    }
    val activeRival = remember(bracketSize, roundIndex) {
        val pool = OFFLINE_BRACKET_RIVALS.take(bracketSize - 1)
        pool.getOrNull(roundIndex.coerceAtMost(pool.lastIndex)) ?: OFFLINE_BRACKET_RIVALS.first()
    }

    GlassBottomSheet(onDismiss = onDismiss) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = GrandmasterAccent,
                modifier = Modifier.size(28.dp)
            )
            Column {
                Text(
                    text = if (s.isIndonesian) "Turnamen Lokal Offline" else "Offline Local Tournament",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (s.isIndonesian) {
                        "Koleksi Trofi: ${settings.trophiesWon}  •  $stageName"
                    } else {
                        "Trophies: ${settings.trophiesWon}  •  $stageName"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (s.isIndonesian) "Jumlah Peserta" else "Bracket Size",
            style = MaterialTheme.typography.labelLarge,
            color = GrandmasterAccent
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            sizes.forEach { sz ->
                FilterChip(
                    selected = bracketSize == sz,
                    onClick = {
                        onUpdateSettings {
                            it.copy(
                                savedBracketSize = sz,
                                savedBracketRound = 0,
                                savedBracketChampion = false,
                                savedBracketDefeatedCsv = "",
                                savedBracketMatchPending = false
                            )
                        }
                    },
                    modifier = Modifier.testTag("tournament_size_$sz"),
                    label = { Text("$sz ${if (s.isIndonesian) "Pemain" else "Players"}") }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        // Visual round-by-round bracket progress strip
        val roundLabels = remember(totalRounds, s.isIndonesian) {
            when (totalRounds) {
                2 -> listOf("Semifinal", "Final")
                3 -> listOf(if (s.isIndonesian) "Perempat" else "QF", "Semifinal", "Final")
                else -> listOf(if (s.isIndonesian) "Babak 1" else "R1", if (s.isIndonesian) "Perempat" else "QF", "Semifinal", "Final")
            }
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            roundLabels.forEachIndexed { idx, lbl ->
                val done = champion || idx < roundIndex
                val active = !champion && idx == roundIndex
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = when {
                        done -> GrandmasterAccent.copy(alpha = 0.24f)
                        active -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                    }
                ) {
                    Text(
                        text = if (done) "✓ $lbl" else lbl,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (active || done) FontWeight.Bold else FontWeight.Normal,
                        color = if (done) GrandmasterAccent else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (champion) {
                        if (s.isIndonesian) "Selamat! Kamu Menjuarai Turnamen!" else "Congrats! You Won the Tournament!"
                    } else {
                        if (s.isIndonesian) "Lawan Berikutnya ($stageName)" else "Next Rival ($stageName)"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (champion) {
                        if (s.isIndonesian) "Trofi baru sudah ditambahkan ke profil lokal kamu." else "A new trophy has been added to your local profile."
                    } else {
                        val colorLbl = if (activeRival.playerColor == PieceColor.WHITE) {
                            if (s.isIndonesian) "Putih" else "White"
                        } else {
                            if (s.isIndonesian) "Hitam" else "Black"
                        }
                        "${activeRival.name} (${activeRival.tag})  •  AI ${activeRival.difficulty.title} (${activeRival.personality.title})\n" +
                            "${if (s.isIndonesian) "Warna Kamu" else "Your Side"}: $colorLbl  •  ${if (s.isIndonesian) activeRival.venue.titleId else activeRival.venue.titleEn}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (defeated.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (s.isIndonesian) "Dikalahkan: ${defeated.joinToString(", ")}" else "Defeated: ${defeated.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (s.isIndonesian) "Progres Bagan: ${roundIndex.coerceAtMost(totalRounds)} / $totalRounds babak (tersimpan otomatis)" else "Bracket Progress: ${roundIndex.coerceAtMost(totalRounds)} / $totalRounds rounds (auto-saved)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!champion) {
                Button(
                    onClick = {
                        onUpdateSettings {
                            it.copy(
                                robotSkin = activeRival.robotSkin,
                                robotGender = activeRival.gender,
                                robotHair = activeRival.hair,
                                robotAccessory = activeRival.accessory,
                                stageEnvironment = activeRival.venue,
                                savedBracketSize = bracketSize,
                                savedBracketMatchPending = true
                            )
                        }
                        onLaunchBracketMatch(activeRival)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("tournament_play_round_btn")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (s.isIndonesian) "Main Babak Ini" else "Play Match")
                }
                OutlinedButton(
                    onClick = {
                        val updated = (defeated + activeRival.name).distinct()
                        val nextRound = roundIndex + 1
                        val wonAll = nextRound >= totalRounds
                        onUpdateSettings {
                            it.copy(
                                savedBracketRound = if (wonAll) totalRounds else nextRound,
                                savedBracketChampion = wonAll,
                                savedBracketDefeatedCsv = updated.joinToString(","),
                                savedBracketMatchPending = false,
                                trophiesWon = if (wonAll) it.trophiesWon + 1 else it.trophiesWon
                            )
                        }
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("tournament_advance_btn")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (s.isIndonesian) "Menang" else "Won")
                }
            } else {
                Button(
                    onClick = {
                        onUpdateSettings {
                            it.copy(
                                savedBracketRound = 0,
                                savedBracketChampion = false,
                                savedBracketDefeatedCsv = "",
                                savedBracketMatchPending = false
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("tournament_restart_btn")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (s.isIndonesian) "Turnamen Baru" else "New Bracket")
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}
