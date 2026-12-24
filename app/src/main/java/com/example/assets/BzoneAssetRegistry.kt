package com.example.assets

import com.example.core.model.BoardTheme
import com.example.core.model.CharacterAccessory
import com.example.core.model.CharacterEmote
import com.example.core.model.CommanderSkin
import com.example.core.model.HairStyle
import com.example.core.model.PieceTheme
import com.example.core.model.RobotSkin
import com.example.core.model.StageEnvironment
import com.example.core.model.TableTheme
import com.example.core.model.TimeOfDay
import com.example.core.model.VoicePersona
import com.example.core.model.WeatherMode

enum class BzoneAssetCategory(val labelId: String, val labelEn: String) {
    ENVIRONMENT("Environment 3D", "3D Environments"),
    COMMANDER_SKIN("Karakter Commander", "Commander Skins"),
    ROBOT_SKIN("Model Robot AI", "AI Robot Skins"),
    BOARD_THEME("Tema Papan", "Board Themes"),
    PIECE_THEME("Set Bidak", "Piece Sets"),
    TABLE_THEME("Tema Meja", "Table Themes"),
    ACCESSORY("Aksesori", "Accessories"),
    HAIR_STYLE("Gaya Rambut", "Hair Styles"),
    ANIMATION_EMOTE("Animasi & Emote", "Animations & Emotes"),
    WEATHER_FX("Efek Cuaca", "Weather Effects"),
    TIME_PRESET("Waktu Hari", "Time Presets"),
    VOICE_PROFILE("Profil Suara TTS", "Voice Profiles")
}

data class BzoneAssetRecord(
    val id: String,
    val category: BzoneAssetCategory,
    val displayName: String,
    val source: String = "Original Procedural (GLES2/GLSL/PCM)",
    val license: String = "Proprietary / First-Party Original",
    val version: String = "13.0"
)

data class AssetRegistryReport(
    val totalAssets: Int,
    val countsByCategory: Map<BzoneAssetCategory, Int>,
    val duplicateIds: List<String>,
    val missingMetadataIds: List<String>
) {
    val isHealthy: Boolean get() = duplicateIds.isEmpty() && missingMetadataIds.isEmpty()
}

/**
 * Modular BZONE CHESS Asset Management Registry (V13.0).
 * Indexes every real, shipping in-app asset with version, source, and license metadata,
 * plus runtime duplicate & integrity verification.
 */
object BzoneAssetRegistry {
    const val MANIFEST_VERSION = "13.0"

    val allAssets: List<BzoneAssetRecord> by lazy {
        buildList {
            StageEnvironment.entries.forEach {
                add(BzoneAssetRecord("env:${it.id}", BzoneAssetCategory.ENVIRONMENT, it.titleId, version = "13.1"))
            }
            CommanderSkin.entries.forEach {
                add(BzoneAssetRecord("cmd:${it.id}", BzoneAssetCategory.COMMANDER_SKIN, it.titleId))
            }
            RobotSkin.entries.forEach {
                add(BzoneAssetRecord("bot:${it.id}", BzoneAssetCategory.ROBOT_SKIN, it.titleId))
            }
            BoardTheme.entries.forEach {
                add(BzoneAssetRecord("board:${it.id}", BzoneAssetCategory.BOARD_THEME, it.title))
            }
            PieceTheme.entries.forEach {
                add(BzoneAssetRecord("piece:${it.id}", BzoneAssetCategory.PIECE_THEME, it.title))
            }
            TableTheme.entries.forEach {
                add(BzoneAssetRecord("table:${it.id}", BzoneAssetCategory.TABLE_THEME, it.titleId))
            }
            CharacterAccessory.entries.forEach {
                add(BzoneAssetRecord("acc:${it.id}", BzoneAssetCategory.ACCESSORY, it.labelId))
            }
            HairStyle.entries.forEach {
                add(BzoneAssetRecord("hair:${it.id}", BzoneAssetCategory.HAIR_STYLE, it.labelId))
            }
            CharacterEmote.entries.forEach {
                add(BzoneAssetRecord("emote:${it.id}", BzoneAssetCategory.ANIMATION_EMOTE, it.labelId))
            }
            WeatherMode.entries.forEach {
                add(BzoneAssetRecord("weather:${it.id}", BzoneAssetCategory.WEATHER_FX, it.labelId))
            }
            TimeOfDay.entries.forEach {
                add(BzoneAssetRecord("tod:${it.id}", BzoneAssetCategory.TIME_PRESET, it.labelId))
            }
            VoicePersona.entries.forEach {
                add(
                    BzoneAssetRecord(
                        id = "voice:${it.id}",
                        category = BzoneAssetCategory.VOICE_PROFILE,
                        displayName = it.labelId,
                        source = "Android Offline TextToSpeech Profile",
                        license = "System API"
                    )
                )
            }
        }
    }

    fun buildReport(): AssetRegistryReport {
        val seen = mutableSetOf<String>()
        val dupes = mutableListOf<String>()
        val missing = mutableListOf<String>()
        val counts = mutableMapOf<BzoneAssetCategory, Int>()
        for (record in allAssets) {
            if (!seen.add(record.id)) dupes.add(record.id)
            if (record.displayName.isBlank() || record.source.isBlank() || record.license.isBlank()) {
                missing.add(record.id)
            }
            counts[record.category] = (counts[record.category] ?: 0) + 1
        }
        return AssetRegistryReport(
            totalAssets = allAssets.size,
            countsByCategory = counts,
            duplicateIds = dupes,
            missingMetadataIds = missing
        )
    }

    fun findById(id: String): BzoneAssetRecord? = allAssets.firstOrNull { it.id == id }
}
