package com.example.renderer3d

import androidx.compose.ui.graphics.Color
import com.example.core.model.StageEnvironment
import com.example.core.model.TimeOfDay
import com.example.core.model.WeatherMode
import com.example.renderer2d.TableStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Preview swatches for UI cards */
data class EnvPreviewPalette(
    val sky: Color,
    val horizon: Color,
    val accent: Color
)

fun envPreviewFor(env: StageEnvironment): EnvPreviewPalette = when (env) {
    StageEnvironment.TOURNAMENT -> EnvPreviewPalette(Color(0xFF0E1624), Color(0xFF1F2B42), Color(0xFF71C7E8))
    StageEnvironment.TONGKRONGAN -> EnvPreviewPalette(Color(0xFF1F1714), Color(0xFF473124), Color(0xFFF59E0B))
    StageEnvironment.WARKOP_INDO -> EnvPreviewPalette(Color(0xFF1E221B), Color(0xFF463522), Color(0xFF4ADE80))
    StageEnvironment.POS_RONDA -> EnvPreviewPalette(Color(0xFF0E161E), Color(0xFF283226), Color(0xFFFACC15))
    StageEnvironment.CANDI_BOROBUDUR -> EnvPreviewPalette(Color(0xFF4C3326), Color(0xFF9C6639), Color(0xFFF59E0B))
    StageEnvironment.RUMAH -> EnvPreviewPalette(Color(0xFF2D2520), Color(0xFF6B5344), Color(0xFFFDE68A))
    StageEnvironment.CAFE_KOPI -> EnvPreviewPalette(Color(0xFF281A14), Color(0xFF5D3A29), Color(0xFFE2B070))
    StageEnvironment.TAMAN_KOTA -> EnvPreviewPalette(Color(0xFF1D3440), Color(0xFF2F5E3F), Color(0xFF4ADE80))
    StageEnvironment.PANTAI_SUNSET -> EnvPreviewPalette(Color(0xFFC2593F), Color(0xFFF59E0B), Color(0xFF38BDF8))
    StageEnvironment.ROOFTOP_MALAM -> EnvPreviewPalette(Color(0xFF0B1124), Color(0xFF1E293B), Color(0xFFA855F7))
    StageEnvironment.CYBER_ARENA -> EnvPreviewPalette(Color(0xFF090D1C), Color(0xFF181134), Color(0xFF22D3EE))
    StageEnvironment.DOJO_JEPANG -> EnvPreviewPalette(Color(0xFF291A22), Color(0xFF5A313E), Color(0xFFF472B6))
    StageEnvironment.AKIHABARA_STREET -> EnvPreviewPalette(Color(0xFF0E1028), Color(0xFF2F184A), Color(0xFFFB7185))
    StageEnvironment.KUIL_SHIBUYA -> EnvPreviewPalette(Color(0xFF2C1E2E), Color(0xFF6A364B), Color(0xFFF9A8D4))
    StageEnvironment.DUNGEON_ANIME -> EnvPreviewPalette(Color(0xFF0B142C), Color(0xFF1B2B5C), Color(0xFF38BDF8))
    StageEnvironment.ISTANA_EMAS -> EnvPreviewPalette(Color(0xFF221A18), Color(0xFF4B3726), Color(0xFFF3C65D))
    StageEnvironment.KERATON_JAWA -> EnvPreviewPalette(Color(0xFF2A1912), Color(0xFF6B3E26), Color(0xFFEAB308))
    StageEnvironment.CANDI_PRAMBANAN -> EnvPreviewPalette(Color(0xFF3E2723), Color(0xFF8D4E32), Color(0xFFFB923C))
    StageEnvironment.BALI_TEMPLE -> EnvPreviewPalette(Color(0xFF1F2B2E), Color(0xFF3B666B), Color(0xFFFBBF24))
    StageEnvironment.HUTAN_TROPIS -> EnvPreviewPalette(Color(0xFF0E2418), Color(0xFF1E5232), Color(0xFF86EFAC))
    StageEnvironment.MOUNT_FUJI -> EnvPreviewPalette(Color(0xFF1E2A48), Color(0xFF5A6FA0), Color(0xFFF9A8D4))
    StageEnvironment.BAMBOO_FOREST -> EnvPreviewPalette(Color(0xFF11241A), Color(0xFF295838), Color(0xFFA3E635))
    StageEnvironment.MEDIEVAL_CASTLE -> EnvPreviewPalette(Color(0xFF1C1F26), Color(0xFF444A58), Color(0xFFF97316))
    StageEnvironment.GOTHIC_CATHEDRAL -> EnvPreviewPalette(Color(0xFF121024), Color(0xFF312A56), Color(0xFFC084FC))
    StageEnvironment.SNOWY_VILLAGE -> EnvPreviewPalette(Color(0xFF1E2E46), Color(0xFF6B8BB0), Color(0xFFE0F2FE))
    StageEnvironment.NEW_YORK_SKYLINE -> EnvPreviewPalette(Color(0xFF0D1324), Color(0xFF263554), Color(0xFF38BDF8))
    StageEnvironment.DUBAI_LUXURY -> EnvPreviewPalette(Color(0xFF1A1614), Color(0xFF4A3820), Color(0xFFFCD34D))
    StageEnvironment.ATLANTIS -> EnvPreviewPalette(Color(0xFF062138), Color(0xFF0E4B68), Color(0xFF2DD4BF))
    StageEnvironment.SPACE_STATION -> EnvPreviewPalette(Color(0xFF04060E), Color(0xFF111D38), Color(0xFF60A5FA))
    StageEnvironment.DRAGON_KINGDOM -> EnvPreviewPalette(Color(0xFF1E0B0B), Color(0xFF5C1A12), Color(0xFFFF6B35))
    StageEnvironment.ANGKRINGAN_MALAM -> EnvPreviewPalette(Color(0xFF181412), Color(0xFF3E2F20), Color(0xFFF59E0B))
    StageEnvironment.CAFE_INDUSTRIAL -> EnvPreviewPalette(Color(0xFF1B1D20), Color(0xFF3C4046), Color(0xFFFBBF24))
    StageEnvironment.TERAS_RUMAH -> EnvPreviewPalette(Color(0xFF28342A), Color(0xFF586E58), Color(0xFFEF4444))
    StageEnvironment.GAZEBO_SAWAH -> EnvPreviewPalette(Color(0xFF2A4032), Color(0xFF5E8A44), Color(0xFFFDE047))
    StageEnvironment.FOOD_COURT_MALAM -> EnvPreviewPalette(Color(0xFF1A1624), Color(0xFF4C2E3C), Color(0xFFFB923C))
    StageEnvironment.BASECAMP_KOMUNITAS -> EnvPreviewPalette(Color(0xFF1B2028), Color(0xFF384252), Color(0xFF38BDF8))
    StageEnvironment.JALAN_KAMPUNG -> EnvPreviewPalette(Color(0xFF4A3628), Color(0xFF9C6E44), Color(0xFFF59E0B))
    StageEnvironment.GANG_KAMPUNG -> EnvPreviewPalette(Color(0xFF26302B), Color(0xFF5E6F64), Color(0xFFFCD34D))
    StageEnvironment.SAWAH_PAGI -> EnvPreviewPalette(Color(0xFF426888), Color(0xFF8FB86E), Color(0xFFFEF08A))
    StageEnvironment.JEMBATAN_DESA -> EnvPreviewPalette(Color(0xFF1E3A44), Color(0xFF457268), Color(0xFF67E8F9))
    StageEnvironment.BALAI_DESA -> EnvPreviewPalette(Color(0xFF2C2620), Color(0xFF6A5844), Color(0xFFEF4444))
    StageEnvironment.MALANG_MALAM -> EnvPreviewPalette(Color(0xFF101626), Color(0xFF2A344B), Color(0xFFFBBF24))
    StageEnvironment.ALUN_ALUN_KOTA -> EnvPreviewPalette(Color(0xFF141E2E), Color(0xFF2E4458), Color(0xFF4ADE80))
    StageEnvironment.PASAR_MALAM -> EnvPreviewPalette(Color(0xFF1A1228), Color(0xFF4C2248), Color(0xFFF43F5E))
    StageEnvironment.PASAR_TRADISIONAL -> EnvPreviewPalette(Color(0xFF24201C), Color(0xFF524436), Color(0xFFFB923C))
    StageEnvironment.STASIUN_KERETA -> EnvPreviewPalette(Color(0xFF121A26), Color(0xFF2E3C52), Color(0xFF34D399))
    StageEnvironment.PASAR_TAKJIL -> EnvPreviewPalette(Color(0xFF3E2820), Color(0xFF8C5A2C), Color(0xFF22C55E))
    StageEnvironment.MALAM_TAKBIRAN -> EnvPreviewPalette(Color(0xFF0B1622), Color(0xFF1B3A32), Color(0xFFFACC15))
}

/**
 * Full 3D Venue / Background Scenery Renderer for BZONE CHESS V9.0.
 * Draws grounded floors, architectural backdrops, lighting fixtures, trees,
 * skyline towers, torii gates, string lights, and living-room decor.
 */
internal object StageEnvironments3D {

    private val darkMetal = floatArrayOf(0.11f, 0.13f, 0.18f)
    private val woodWarm = floatArrayOf(0.42f, 0.26f, 0.15f)
    private val woodDark = floatArrayOf(0.24f, 0.14f, 0.08f)
    private val brickWall = floatArrayOf(0.46f, 0.22f, 0.17f)
    private val creamWall = floatArrayOf(0.84f, 0.78f, 0.68f)
    private val warmBulb = floatArrayOf(1.0f, 0.82f, 0.42f)
    private val windowGlow = floatArrayOf(0.76f, 0.88f, 0.98f)
    private val grassRgb = floatArrayOf(0.16f, 0.36f, 0.19f)
    private val leafDark = floatArrayOf(0.12f, 0.38f, 0.18f)
    private val leafBright = floatArrayOf(0.22f, 0.54f, 0.25f)
    private val sakuraPink = floatArrayOf(0.96f, 0.62f, 0.76f)
    private val sandRgb = floatArrayOf(0.82f, 0.72f, 0.52f)
    private val oceanRgb = floatArrayOf(0.10f, 0.48f, 0.64f)
    private val redCarpet = floatArrayOf(0.56f, 0.10f, 0.14f)
    private val goldTrim = floatArrayOf(0.92f, 0.74f, 0.30f)
    private val marbleWhite = floatArrayOf(0.88f, 0.87f, 0.84f)
    private val cyanNeon = floatArrayOf(0.18f, 0.88f, 0.98f)
    private val pinkNeon = floatArrayOf(0.96f, 0.30f, 0.68f)
    private val purpleNeon = floatArrayOf(0.68f, 0.36f, 0.98f)
    private val toriiRed = floatArrayOf(0.72f, 0.12f, 0.12f)
    private val shojiPaper = floatArrayOf(0.92f, 0.88f, 0.76f)

    fun skyColorFor(
        env: StageEnvironment,
        isLightMode: Boolean,
        timeOfDay: TimeOfDay = TimeOfDay.AUTO_VENUE
    ): FloatArray {
        val base = when (env) {
            StageEnvironment.TOURNAMENT -> if (isLightMode) floatArrayOf(0.86f, 0.88f, 0.92f) else floatArrayOf(0.06f, 0.08f, 0.12f)
            StageEnvironment.TONGKRONGAN -> floatArrayOf(0.10f, 0.07f, 0.06f)
            StageEnvironment.WARKOP_INDO -> floatArrayOf(0.09f, 0.10f, 0.08f)
            StageEnvironment.POS_RONDA -> floatArrayOf(0.04f, 0.07f, 0.11f)
            StageEnvironment.CANDI_BOROBUDUR -> floatArrayOf(0.56f, 0.34f, 0.22f)
            StageEnvironment.RUMAH -> floatArrayOf(0.18f, 0.14f, 0.12f)
            StageEnvironment.CAFE_KOPI -> floatArrayOf(0.14f, 0.09f, 0.07f)
            StageEnvironment.TAMAN_KOTA -> floatArrayOf(0.14f, 0.25f, 0.34f)
            StageEnvironment.PANTAI_SUNSET -> floatArrayOf(0.78f, 0.42f, 0.26f)
            StageEnvironment.ROOFTOP_MALAM -> floatArrayOf(0.04f, 0.06f, 0.13f)
            StageEnvironment.CYBER_ARENA -> floatArrayOf(0.04f, 0.05f, 0.11f)
            StageEnvironment.DOJO_JEPANG -> floatArrayOf(0.15f, 0.10f, 0.14f)
            StageEnvironment.AKIHABARA_STREET -> floatArrayOf(0.05f, 0.05f, 0.14f)
            StageEnvironment.KUIL_SHIBUYA -> floatArrayOf(0.18f, 0.11f, 0.18f)
            StageEnvironment.DUNGEON_ANIME -> floatArrayOf(0.05f, 0.08f, 0.20f)
            StageEnvironment.ISTANA_EMAS -> floatArrayOf(0.13f, 0.10f, 0.09f)
            StageEnvironment.KERATON_JAWA -> floatArrayOf(0.18f, 0.11f, 0.07f)
            StageEnvironment.CANDI_PRAMBANAN -> floatArrayOf(0.46f, 0.25f, 0.18f)
            StageEnvironment.BALI_TEMPLE -> floatArrayOf(0.16f, 0.24f, 0.28f)
            StageEnvironment.HUTAN_TROPIS -> floatArrayOf(0.08f, 0.19f, 0.13f)
            StageEnvironment.MOUNT_FUJI -> floatArrayOf(0.17f, 0.24f, 0.42f)
            StageEnvironment.BAMBOO_FOREST -> floatArrayOf(0.09f, 0.18f, 0.13f)
            StageEnvironment.MEDIEVAL_CASTLE -> floatArrayOf(0.11f, 0.12f, 0.16f)
            StageEnvironment.GOTHIC_CATHEDRAL -> floatArrayOf(0.07f, 0.06f, 0.14f)
            StageEnvironment.SNOWY_VILLAGE -> floatArrayOf(0.16f, 0.24f, 0.36f)
            StageEnvironment.NEW_YORK_SKYLINE -> floatArrayOf(0.06f, 0.08f, 0.16f)
            StageEnvironment.DUBAI_LUXURY -> floatArrayOf(0.12f, 0.10f, 0.10f)
            StageEnvironment.ATLANTIS -> floatArrayOf(0.03f, 0.16f, 0.28f)
            StageEnvironment.SPACE_STATION -> floatArrayOf(0.02f, 0.03f, 0.07f)
            StageEnvironment.DRAGON_KINGDOM -> floatArrayOf(0.14f, 0.04f, 0.04f)
            StageEnvironment.ANGKRINGAN_MALAM -> floatArrayOf(0.08f, 0.07f, 0.08f)
            StageEnvironment.CAFE_INDUSTRIAL -> floatArrayOf(0.12f, 0.13f, 0.15f)
            StageEnvironment.TERAS_RUMAH -> floatArrayOf(0.28f, 0.36f, 0.30f)
            StageEnvironment.GAZEBO_SAWAH -> floatArrayOf(0.32f, 0.48f, 0.42f)
            StageEnvironment.FOOD_COURT_MALAM -> floatArrayOf(0.09f, 0.08f, 0.13f)
            StageEnvironment.BASECAMP_KOMUNITAS -> floatArrayOf(0.10f, 0.12f, 0.16f)
            StageEnvironment.JALAN_KAMPUNG -> floatArrayOf(0.54f, 0.36f, 0.24f)
            StageEnvironment.GANG_KAMPUNG -> floatArrayOf(0.20f, 0.24f, 0.22f)
            StageEnvironment.SAWAH_PAGI -> floatArrayOf(0.46f, 0.66f, 0.80f)
            StageEnvironment.JEMBATAN_DESA -> floatArrayOf(0.24f, 0.42f, 0.48f)
            StageEnvironment.BALAI_DESA -> floatArrayOf(0.26f, 0.24f, 0.22f)
            StageEnvironment.MALANG_MALAM -> floatArrayOf(0.06f, 0.09f, 0.16f)
            StageEnvironment.ALUN_ALUN_KOTA -> floatArrayOf(0.08f, 0.12f, 0.19f)
            StageEnvironment.PASAR_MALAM -> floatArrayOf(0.09f, 0.06f, 0.14f)
            StageEnvironment.PASAR_TRADISIONAL -> floatArrayOf(0.14f, 0.12f, 0.11f)
            StageEnvironment.STASIUN_KERETA -> floatArrayOf(0.07f, 0.10f, 0.16f)
            StageEnvironment.PASAR_TAKJIL -> floatArrayOf(0.52f, 0.32f, 0.20f)
            StageEnvironment.MALAM_TAKBIRAN -> floatArrayOf(0.04f, 0.08f, 0.14f)
        }
        return when (timeOfDay) {
            TimeOfDay.AUTO_VENUE -> base
            TimeOfDay.MORNING -> floatArrayOf(
                (base[0] * 0.35f + 0.56f * 0.65f).coerceIn(0f, 1f),
                (base[1] * 0.35f + 0.76f * 0.65f).coerceIn(0f, 1f),
                (base[2] * 0.35f + 0.92f * 0.65f).coerceIn(0f, 1f)
            )
            TimeOfDay.SUNSET -> floatArrayOf(
                (base[0] * 0.30f + 0.86f * 0.70f).coerceIn(0f, 1f),
                (base[1] * 0.30f + 0.44f * 0.70f).coerceIn(0f, 1f),
                (base[2] * 0.30f + 0.26f * 0.70f).coerceIn(0f, 1f)
            )
            TimeOfDay.NIGHT -> floatArrayOf(
                (base[0] * 0.38f + 0.02f).coerceIn(0f, 1f),
                (base[1] * 0.38f + 0.03f).coerceIn(0f, 1f),
                (base[2] * 0.46f + 0.07f).coerceIn(0f, 1f)
            )
        }
    }

    fun floorColorFor(env: StageEnvironment, tStyle: TableStyle): FloatArray = when (env) {
        StageEnvironment.TOURNAMENT -> tStyle.glFloorRgb
        StageEnvironment.TONGKRONGAN -> floatArrayOf(0.18f, 0.16f, 0.15f) // Asphalt/paving
        StageEnvironment.WARKOP_INDO -> floatArrayOf(0.24f, 0.22f, 0.19f) // Keramik/semen warkop
        StageEnvironment.POS_RONDA -> floatArrayOf(0.14f, 0.22f, 0.14f) // Rumput desa
        StageEnvironment.CANDI_BOROBUDUR -> floatArrayOf(0.32f, 0.30f, 0.28f) // Batu andesit
        StageEnvironment.RUMAH -> floatArrayOf(0.36f, 0.24f, 0.16f) // Warm parquet wood
        StageEnvironment.CAFE_KOPI -> floatArrayOf(0.24f, 0.16f, 0.11f)
        StageEnvironment.TAMAN_KOTA -> grassRgb
        StageEnvironment.PANTAI_SUNSET -> sandRgb
        StageEnvironment.ROOFTOP_MALAM -> floatArrayOf(0.16f, 0.18f, 0.22f)
        StageEnvironment.CYBER_ARENA -> floatArrayOf(0.05f, 0.07f, 0.13f)
        StageEnvironment.DOJO_JEPANG -> floatArrayOf(0.62f, 0.54f, 0.36f) // Tatami
        StageEnvironment.AKIHABARA_STREET -> floatArrayOf(0.11f, 0.12f, 0.17f) // Tokyo wet asphalt
        StageEnvironment.KUIL_SHIBUYA -> floatArrayOf(0.38f, 0.34f, 0.36f) // Stone path
        StageEnvironment.DUNGEON_ANIME -> floatArrayOf(0.10f, 0.13f, 0.24f) // Arcane slate
        StageEnvironment.ISTANA_EMAS -> floatArrayOf(0.76f, 0.72f, 0.66f) // Marble tile
        StageEnvironment.KERATON_JAWA -> floatArrayOf(0.36f, 0.22f, 0.14f) // Teak wood
        StageEnvironment.CANDI_PRAMBANAN -> floatArrayOf(0.30f, 0.26f, 0.24f) // Volcanic stone
        StageEnvironment.BALI_TEMPLE -> floatArrayOf(0.28f, 0.30f, 0.29f) // Temple basalt
        StageEnvironment.HUTAN_TROPIS -> floatArrayOf(0.12f, 0.28f, 0.14f) // Forest moss
        StageEnvironment.MOUNT_FUJI -> floatArrayOf(0.20f, 0.32f, 0.44f) // Mirror lake edge
        StageEnvironment.BAMBOO_FOREST -> floatArrayOf(0.18f, 0.26f, 0.16f) // Moss & gravel
        StageEnvironment.MEDIEVAL_CASTLE -> floatArrayOf(0.26f, 0.27f, 0.29f) // Cobble stone
        StageEnvironment.GOTHIC_CATHEDRAL -> floatArrayOf(0.18f, 0.17f, 0.22f) // Dark slate
        StageEnvironment.SNOWY_VILLAGE -> floatArrayOf(0.84f, 0.89f, 0.94f) // Snow blanket
        StageEnvironment.NEW_YORK_SKYLINE -> floatArrayOf(0.14f, 0.16f, 0.22f) // Rooftop deck
        StageEnvironment.DUBAI_LUXURY -> floatArrayOf(0.22f, 0.20f, 0.18f) // Polished onyx
        StageEnvironment.ATLANTIS -> floatArrayOf(0.08f, 0.26f, 0.34f) // Ocean floor stone
        StageEnvironment.SPACE_STATION -> floatArrayOf(0.10f, 0.13f, 0.18f) // Brushed deck plate
        StageEnvironment.DRAGON_KINGDOM -> floatArrayOf(0.16f, 0.10f, 0.10f) // Obsidian basalt
        StageEnvironment.ANGKRINGAN_MALAM -> floatArrayOf(0.18f, 0.17f, 0.16f) // Roadside asphalt
        StageEnvironment.CAFE_INDUSTRIAL -> floatArrayOf(0.26f, 0.26f, 0.28f) // Polished concrete
        StageEnvironment.TERAS_RUMAH -> floatArrayOf(0.68f, 0.64f, 0.56f) // Porch ceramic tile
        StageEnvironment.GAZEBO_SAWAH -> floatArrayOf(0.24f, 0.44f, 0.18f) // Rice paddy green
        StageEnvironment.FOOD_COURT_MALAM -> floatArrayOf(0.22f, 0.20f, 0.20f) // Courtyard paving
        StageEnvironment.BASECAMP_KOMUNITAS -> floatArrayOf(0.32f, 0.26f, 0.22f) // Warm tile/wood
        StageEnvironment.JALAN_KAMPUNG -> floatArrayOf(0.24f, 0.23f, 0.22f) // Village road
        StageEnvironment.GANG_KAMPUNG -> floatArrayOf(0.34f, 0.33f, 0.30f) // Alley paving block
        StageEnvironment.SAWAH_PAGI -> floatArrayOf(0.28f, 0.52f, 0.20f) // Morning rice field
        StageEnvironment.JEMBATAN_DESA -> floatArrayOf(0.22f, 0.36f, 0.22f) // Riverbank grass
        StageEnvironment.BALAI_DESA -> floatArrayOf(0.48f, 0.44f, 0.38f) // Village courtyard
        StageEnvironment.MALANG_MALAM -> floatArrayOf(0.15f, 0.16f, 0.20f) // Night boulevard
        StageEnvironment.ALUN_ALUN_KOTA -> floatArrayOf(0.18f, 0.32f, 0.20f) // Square lawn
        StageEnvironment.PASAR_MALAM -> floatArrayOf(0.18f, 0.16f, 0.18f) // Fairground
        StageEnvironment.PASAR_TRADISIONAL -> floatArrayOf(0.28f, 0.25f, 0.22f) // Market floor
        StageEnvironment.STASIUN_KERETA -> floatArrayOf(0.28f, 0.30f, 0.34f) // Station platform
        StageEnvironment.PASAR_TAKJIL -> floatArrayOf(0.26f, 0.24f, 0.22f) // Evening street
        StageEnvironment.MALAM_TAKBIRAN -> floatArrayOf(0.16f, 0.20f, 0.18f) // Calm village lane
    }

    fun drawEnvironment(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        env: StageEnvironment,
        halfH: Float,
        tStyle: TableStyle,
        nowNs: Long,
        weather: WeatherMode = WeatherMode.CLEAR,
        timeOfDay: TimeOfDay = TimeOfDay.AUTO_VENUE,
        particleScale: Float = 1.0f
    ) {
        val tSec = nowNs * 1.0e-9
        val floorRgb = floorColorFor(env, tStyle)
        val floorTexMode = when (env) {
            StageEnvironment.RUMAH, StageEnvironment.CAFE_KOPI, StageEnvironment.DOJO_JEPANG, StageEnvironment.KERATON_JAWA, StageEnvironment.BASECAMP_KOMUNITAS -> 1f // wood parquet / tatami / teak
            StageEnvironment.WARKOP_INDO, StageEnvironment.TOURNAMENT, StageEnvironment.ROOFTOP_MALAM, StageEnvironment.AKIHABARA_STREET,
            StageEnvironment.NEW_YORK_SKYLINE, StageEnvironment.TERAS_RUMAH, StageEnvironment.FOOD_COURT_MALAM, StageEnvironment.PASAR_TRADISIONAL,
            StageEnvironment.GANG_KAMPUNG, StageEnvironment.BALAI_DESA, StageEnvironment.MALANG_MALAM -> 2f // tile / paving / panel seams
            StageEnvironment.CYBER_ARENA, StageEnvironment.DUNGEON_ANIME, StageEnvironment.SPACE_STATION, StageEnvironment.DUBAI_LUXURY,
            StageEnvironment.CAFE_INDUSTRIAL, StageEnvironment.STASIUN_KERETA -> 3f // brushed metal / concrete / platform
            StageEnvironment.TAMAN_KOTA, StageEnvironment.POS_RONDA, StageEnvironment.HUTAN_TROPIS, StageEnvironment.BAMBOO_FOREST, StageEnvironment.SNOWY_VILLAGE,
            StageEnvironment.GAZEBO_SAWAH, StageEnvironment.SAWAH_PAGI, StageEnvironment.JEMBATAN_DESA, StageEnvironment.ALUN_ALUN_KOTA -> 4f // organic grass / ricefield
            StageEnvironment.CANDI_BOROBUDUR, StageEnvironment.ISTANA_EMAS, StageEnvironment.KUIL_SHIBUYA,
            StageEnvironment.CANDI_PRAMBANAN, StageEnvironment.BALI_TEMPLE, StageEnvironment.MEDIEVAL_CASTLE,
            StageEnvironment.GOTHIC_CATHEDRAL, StageEnvironment.ATLANTIS, StageEnvironment.DRAGON_KINGDOM -> 5f // stone & marble veins
            else -> 0f
        }
        val floorMetallic = when (env) {
            StageEnvironment.CYBER_ARENA, StageEnvironment.SPACE_STATION -> 0.45f
            StageEnvironment.ISTANA_EMAS, StageEnvironment.DUNGEON_ANIME, StageEnvironment.DUBAI_LUXURY, StageEnvironment.STASIUN_KERETA -> 0.28f
            StageEnvironment.AKIHABARA_STREET, StageEnvironment.NEW_YORK_SKYLINE, StageEnvironment.ATLANTIS, StageEnvironment.MALANG_MALAM -> 0.18f
            else -> 0.06f
        }
        val floorShininess = when (env) {
            StageEnvironment.ISTANA_EMAS, StageEnvironment.CYBER_ARENA, StageEnvironment.DUNGEON_ANIME, StageEnvironment.DUBAI_LUXURY, StageEnvironment.SPACE_STATION -> 60f
            StageEnvironment.RUMAH, StageEnvironment.CAFE_KOPI, StageEnvironment.KERATON_JAWA, StageEnvironment.CAFE_INDUSTRIAL -> 28f
            StageEnvironment.AKIHABARA_STREET, StageEnvironment.NEW_YORK_SKYLINE, StageEnvironment.ATLANTIS, StageEnvironment.MOUNT_FUJI, StageEnvironment.MALANG_MALAM -> 44f
            else -> 12f
        }
        ctx.setMaterial(floorShininess, floorMetallic, floorTexMode)
        ctx.draw(p.box, 0f, -4.42f, 0f, 64f, 0.14f, 64f, floorRgb)
        // Soft grounded shadow under the tournament table footprint for convincing contact
        ctx.setMaterial(6f, 0f, 0f)
        ctx.draw(p.disc, 0f, -4.34f, 0f, 7.8f, 0.02f, 7.2f, floatArrayOf(0.03f, 0.04f, 0.06f), 0.34f)
        // Subtle horizon rim silhouette ring for consistent foreground/midground/background depth
        ctx.setMaterial(10f, 0.04f, 0f)
        ctx.draw(p.ring, 0f, -4.35f, 0f, 16.5f, 0.02f, 16.5f, floatArrayOf(floorRgb[0] * 0.72f, floorRgb[1] * 0.72f, floorRgb[2] * 0.76f), 0.28f)

        // Subtle night moon / morning sun disc high in the rear sky when user overrides TimeOfDay
        when (timeOfDay) {
            TimeOfDay.MORNING -> {
                ctx.draw(p.sphere, -12f, 11.5f, -34f, 5.2f, 5.2f, 1.4f, floatArrayOf(1.0f, 0.95f, 0.74f), 0.92f)
            }
            TimeOfDay.SUNSET -> {
                ctx.draw(p.sphere, 10f, 5.2f, -34f, 7.6f, 7.6f, 1.4f, floatArrayOf(1.0f, 0.62f, 0.22f), 0.92f)
            }
            TimeOfDay.NIGHT -> {
                ctx.draw(p.sphere, 11f, 11.2f, -33f, 3.6f, 3.6f, 1.0f, floatArrayOf(0.92f, 0.95f, 1.0f), 0.95f)
            }
            TimeOfDay.AUTO_VENUE -> Unit
        }

        when (env) {
            StageEnvironment.TOURNAMENT -> drawTournamentBackdrop(ctx, p, halfH, tStyle, tSec)
            StageEnvironment.TONGKRONGAN -> drawTongkrongan(ctx, p, tSec)
            StageEnvironment.WARKOP_INDO -> drawWarkopIndo(ctx, p, tSec)
            StageEnvironment.POS_RONDA -> drawPosRonda(ctx, p, tSec)
            StageEnvironment.CANDI_BOROBUDUR -> drawCandiBorobudur(ctx, p, tSec)
            StageEnvironment.RUMAH -> drawLivingRoom(ctx, p, tSec)
            StageEnvironment.CAFE_KOPI -> drawCoffeeShop(ctx, p, tSec)
            StageEnvironment.TAMAN_KOTA -> drawCityPark(ctx, p, tSec)
            StageEnvironment.PANTAI_SUNSET -> drawSunsetBeach(ctx, p, tSec)
            StageEnvironment.ROOFTOP_MALAM -> drawNightRooftop(ctx, p, tSec)
            StageEnvironment.CYBER_ARENA -> drawCyberArena(ctx, p, tSec)
            StageEnvironment.DOJO_JEPANG -> drawJapaneseDojo(ctx, p, tSec)
            StageEnvironment.AKIHABARA_STREET -> drawAkihabaraStreet(ctx, p, tSec)
            StageEnvironment.KUIL_SHIBUYA -> drawSakuraShrine(ctx, p, tSec)
            StageEnvironment.DUNGEON_ANIME -> drawAnimeCrystalHall(ctx, p, tSec)
            StageEnvironment.ISTANA_EMAS -> drawRoyalPalace(ctx, p, tSec)
            StageEnvironment.KERATON_JAWA -> drawKeratonJawa(ctx, p, tSec)
            StageEnvironment.CANDI_PRAMBANAN -> drawCandiPrambanan(ctx, p, tSec)
            StageEnvironment.BALI_TEMPLE -> drawBaliTemple(ctx, p, tSec)
            StageEnvironment.HUTAN_TROPIS -> drawTropicalJungle(ctx, p, tSec)
            StageEnvironment.MOUNT_FUJI -> drawMountFuji(ctx, p, tSec)
            StageEnvironment.BAMBOO_FOREST -> drawBambooForest(ctx, p, tSec)
            StageEnvironment.MEDIEVAL_CASTLE -> drawMedievalCastle(ctx, p, tSec)
            StageEnvironment.GOTHIC_CATHEDRAL -> drawGothicCathedral(ctx, p, tSec)
            StageEnvironment.SNOWY_VILLAGE -> drawSnowyVillage(ctx, p, tSec)
            StageEnvironment.NEW_YORK_SKYLINE -> drawNewYorkSkyline(ctx, p, tSec)
            StageEnvironment.DUBAI_LUXURY -> drawDubaiLuxury(ctx, p, tSec)
            StageEnvironment.ATLANTIS -> drawAtlantis(ctx, p, tSec)
            StageEnvironment.SPACE_STATION -> drawSpaceStation(ctx, p, tSec)
            StageEnvironment.DRAGON_KINGDOM -> drawDragonKingdom(ctx, p, tSec)
            else -> StageIndonesiaEnvironments3D.drawIfSupported(ctx, p, env, tSec)
        }

        if (weather != WeatherMode.CLEAR) {
            drawWeatherParticles(ctx, p, weather, tSec, particleScale)
        }
    }

    private fun drawTournamentBackdrop(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        halfH: Float,
        tStyle: TableStyle,
        tSec: Double
    ) {
        ctx.setMaterial(18f, 0.18f, 0f)
        ctx.draw(p.disc, 0f, -4.34f, 0f, 10.6f, 0.05f, 10.6f, darkMetal, 0.92f)
        val pulse = (0.58 + 0.25 * sin(tSec * 2.2)).toFloat()
        ctx.draw(p.ring, 0f, -4.32f, 0f, 14.5f, 0.04f, 14.5f, tStyle.glTrimRgb, pulse * 0.45f)
        // Subtle arena side light towers behind bleachers
        val towerZ = -halfH - 13.5f
        ctx.setMaterial(48f, 0.55f, 0f)
        for (tx in floatArrayOf(-12.5f, 12.5f)) {
            ctx.draw(p.cylinder, tx, 1.2f, towerZ, 0.52f, 11.2f, 0.52f, darkMetal)
            ctx.draw(p.sphere, tx, 6.8f, towerZ, 0.95f, 0.95f, 0.95f, warmBulb, pulse)
        }
    }

    private fun drawTongkrongan(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        // Warm outdoor café / angkringan wooden fence & coffee stall counter
        val backZ = -16.5f
        ctx.setMaterial(14f, 0.05f, 0f)
        // Wooden slatted fence wall
        ctx.draw(p.box, 0f, -1.6f, backZ, 30f, 5.6f, 0.45f, woodDark)
        for (i in -6..6) {
            ctx.draw(p.box, i * 2.2f, -1.5f, backZ + 0.28f, 0.32f, 5.7f, 0.24f, woodWarm)
        }
        // Wooden hangout counter / gerobak kopi at rear-left
        ctx.draw(p.box, -6.5f, -2.8f, backZ + 2.4f, 8.0f, 3.0f, 2.2f, woodWarm)
        ctx.draw(p.box, -6.5f, -1.25f, backZ + 2.4f, 8.4f, 0.25f, 2.5f, woodDark)
        // Canopy poles & slanted awning roof
        ctx.draw(p.cylinder, -10.0f, 1.4f, backZ + 1.5f, 0.24f, 8.2f, 0.24f, darkMetal)
        ctx.draw(p.cylinder, -3.0f, 1.4f, backZ + 1.5f, 0.24f, 8.2f, 0.24f, darkMetal)
        ctx.draw(p.box, -6.5f, 4.9f, backZ + 2.2f, 9.2f, 0.28f, 4.6f, redCarpet, rotXDeg = 14f)
        // Warm neon hangout sign
        val glow = (0.85 + 0.15 * sin(tSec * 2.2)).toFloat()
        ctx.draw(p.box, 4.8f, 0.6f, backZ + 0.42f, 5.8f, 1.5f, 0.18f, darkMetal)
        ctx.draw(p.box, 4.8f, 0.6f, backZ + 0.56f, 5.2f, 0.95f, 0.08f, warmBulb, glow)
        // Overhead string lights (warm cafe fairy bulbs!)
        drawStringLights(ctx, p, -12f, 12f, 5.8f, -12.5f, tSec, 11)
        drawStringLights(ctx, p, -12f, 12f, 6.4f, 6.0f, tSec + 1.4, 9)
        // Corner warm bamboo/street poles holding lights
        for (x in floatArrayOf(-12.2f, 12.2f)) {
            ctx.draw(p.cylinder, x, 1.0f, -12.5f, 0.28f, 10.6f, 0.28f, darkMetal)
            ctx.draw(p.sphere, x, 6.3f, -12.5f, 0.42f, 0.42f, 0.42f, warmBulb, glow)
        }
        // Potted plants flanking the wooden fence
        drawTree(ctx, p, 10.5f, -13.2f, 0.72f, leafDark, leafBright, tSec, 0.0)
        drawTree(ctx, p, -11.5f, -11.0f, 0.62f, leafDark, leafBright, tSec, 1.2)
    }

    private fun drawLivingRoom(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        // Warm cozy rug under the chess table
        ctx.setMaterial(8f, 0f, 0f)
        ctx.draw(p.box, 0f, -4.34f, 0f, 18.5f, 0.08f, 16.5f, floatArrayOf(0.58f, 0.46f, 0.36f))
        ctx.draw(p.box, 0f, -4.32f, 0f, 16.0f, 0.06f, 14.0f, floatArrayOf(0.76f, 0.66f, 0.54f))
        // Back wall & side wainscoting
        val backZ = -17.0f
        ctx.draw(p.box, 0f, 1.6f, backZ, 34f, 12.2f, 0.5f, creamWall)
        ctx.draw(p.box, 0f, -2.6f, backZ + 0.30f, 34f, 3.6f, 0.24f, woodWarm)
        // Bright twilight window with cozy curtains
        ctx.draw(p.box, -6.5f, 1.6f, backZ + 0.38f, 6.4f, 5.2f, 0.16f, windowGlow, 0.92f)
        ctx.draw(p.box, -6.5f, 1.6f, backZ + 0.48f, 0.22f, 5.4f, 0.18f, woodDark)
        ctx.draw(p.box, -6.5f, 1.6f, backZ + 0.48f, 6.6f, 0.22f, 0.18f, woodDark)
        ctx.draw(p.box, -10.1f, 1.4f, backZ + 0.65f, 1.5f, 6.4f, 0.30f, floatArrayOf(0.32f, 0.42f, 0.52f))
        ctx.draw(p.box, -2.9f, 1.4f, backZ + 0.65f, 1.5f, 6.4f, 0.30f, floatArrayOf(0.32f, 0.42f, 0.52f))
        // Tall home bookshelf with colored books
        ctx.draw(p.box, 7.6f, -0.4f, backZ + 1.2f, 6.2f, 8.0f, 1.6f, woodDark)
        val bookCols = arrayOf(redCarpet, oceanRgb, leafDark, goldTrim)
        for (row in 0..3) {
            val ry = -3.0f + row * 1.85f
            ctx.draw(p.box, 7.6f, ry, backZ + 1.3f, 5.6f, 0.18f, 1.5f, woodWarm)
            for (b in 0..4) {
                ctx.draw(p.box, 5.4f + b * 1.05f, ry + 0.58f, backZ + 1.3f, 0.72f, 0.95f, 1.0f, bookCols[(b + row) % bookCols.size])
            }
        }
        // Framed wall painting
        ctx.draw(p.box, 0.6f, 2.2f, backZ + 0.38f, 4.4f, 3.0f, 0.18f, goldTrim)
        ctx.draw(p.box, 0.6f, 2.2f, backZ + 0.49f, 3.8f, 2.4f, 0.10f, floatArrayOf(0.22f, 0.34f, 0.46f))
        // Tall living room floor lamp glowing warmly
        val glow = (0.86 + 0.14 * sin(tSec * 2.0)).toFloat()
        ctx.draw(p.cylinder, -11.5f, -0.6f, -12.5f, 0.24f, 7.6f, 0.24f, goldTrim)
        ctx.draw(p.cone, -11.5f, 3.2f, -12.5f, 1.8f, 1.3f, 1.8f, warmBulb, glow)
    }

    private fun drawCoffeeShop(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val backZ = -16.5f
        ctx.setMaterial(14f, 0.04f, 0f)
        // Exposed warm brick wall
        ctx.draw(p.box, 0f, 1.4f, backZ, 34f, 11.8f, 0.5f, brickWall)
        // Espresso bar counter & hanging menu board
        ctx.draw(p.box, 0f, -2.7f, backZ + 2.8f, 18.0f, 3.2f, 2.4f, woodDark)
        ctx.draw(p.box, 0f, -1.05f, backZ + 2.8f, 18.6f, 0.28f, 2.8f, marbleWhite)
        // Espresso machine silhouette
        ctx.draw(p.box, -4.2f, -0.2f, backZ + 2.8f, 2.6f, 1.6f, 1.8f, darkMetal)
        ctx.draw(p.box, -4.2f, -0.1f, backZ + 3.74f, 2.1f, 0.9f, 0.14f, goldTrim)
        // Chalkboard menu sign
        ctx.draw(p.box, 0f, 2.8f, backZ + 0.36f, 9.5f, 2.8f, 0.18f, darkMetal)
        ctx.draw(p.box, 0f, 3.2f, backZ + 0.48f, 7.2f, 0.32f, 0.08f, creamWall)
        ctx.draw(p.box, 0f, 2.4f, backZ + 0.48f, 5.8f, 0.22f, 0.08f, goldTrim)
        // Warm pendant lamps dangling overhead
        val glow = (0.85 + 0.15 * sin(tSec * 2.1)).toFloat()
        for (lx in floatArrayOf(-7.5f, 0f, 7.5f)) {
            ctx.draw(p.cylinder, lx, 6.2f, -13.0f, 0.08f, 4.4f, 0.08f, darkMetal)
            ctx.draw(p.cone, lx, 3.9f, -13.0f, 1.6f, 0.9f, 1.6f, darkMetal)
            ctx.draw(p.sphere, lx, 3.45f, -13.0f, 0.55f, 0.42f, 0.55f, warmBulb, glow)
        }
        drawTree(ctx, p, -12.0f, -12.5f, 0.8f, leafDark, leafBright, tSec, 0.3)
        drawTree(ctx, p, 12.0f, -12.5f, 0.8f, leafDark, leafBright, tSec, 1.7)
    }

    private fun drawCityPark(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        // Stone patio ring under chess table surrounded by lush lawn
        ctx.setMaterial(12f, 0.04f, 0f)
        ctx.draw(p.disc, 0f, -4.34f, 0f, 10.6f, 0.06f, 10.6f, floatArrayOf(0.54f, 0.52f, 0.48f))
        // Wooden park fence along perimeter
        for (i in -6..6) {
            val fx = i * 3.2f
            ctx.draw(p.box, fx, -3.2f, -17.5f, 0.34f, 2.4f, 0.34f, woodWarm)
        }
        ctx.draw(p.box, 0f, -2.6f, -17.5f, 40f, 0.24f, 0.22f, woodWarm)
        ctx.draw(p.box, 0f, -3.5f, -17.5f, 40f, 0.24f, 0.22f, woodWarm)
        // Lush swaying trees around the arena
        val treeSpots = arrayOf(
            -14f to -14f, -7f to -16f, 7f to -16f, 14f to -14f,
            -16f to -4f, 16f to -4f, -15f to 8f, 15f to 8f
        )
        treeSpots.forEachIndexed { idx, (tx, tz) ->
            drawTree(ctx, p, tx, tz, 1.0f + (idx % 3) * 0.2f, leafDark, leafBright, tSec, idx * 0.9)
        }
        // Warm vintage park streetlamps
        val glow = (0.86 + 0.14 * sin(tSec * 2.4)).toFloat()
        for (sx in floatArrayOf(-11.5f, 11.5f)) {
            ctx.draw(p.cylinder, sx, -0.3f, -13.5f, 0.30f, 8.2f, 0.30f, darkMetal)
            ctx.draw(p.sphere, sx, 4.0f, -13.5f, 0.95f, 0.95f, 0.95f, warmBulb, glow)
        }
    }

    private fun drawSunsetBeach(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        // Turquoise ocean behind sandy shoreline with animated foam wave shimmer
        ctx.setMaterial(60f, 0.42f, 0f)
        ctx.draw(p.box, 0f, -4.38f, -25.0f, 80f, 0.12f, 24f, oceanRgb)
        val waveShift = (sin(tSec * 1.4) * 0.9).toFloat()
        ctx.draw(p.box, 0f, -4.32f, -13.5f + waveShift, 68f, 0.05f, 0.9f, floatArrayOf(0.88f, 0.96f, 1.0f), 0.72f)
        // Gentle golden sun disc glowing low on horizon
        ctx.draw(p.sphere, 0f, 3.6f, -32.0f, 9.5f, 9.5f, 2.0f, floatArrayOf(1.0f, 0.72f, 0.28f), 0.95f)
        // Wooden beach deck directly under the table
        ctx.setMaterial(18f, 0.05f, 0f)
        ctx.draw(p.disc, 0f, -4.33f, 0f, 10.6f, 0.08f, 10.6f, woodWarm)
        // Swaying palm trees on left & right
        val palmSpots = arrayOf(-13.5f to -11.5f, 13.5f to -11.5f, -15.5f to 2.0f, 15.5f to 2.0f)
        palmSpots.forEachIndexed { idx, (px, pz) ->
            val sway = (sin(tSec * 1.1 + idx) * 4.0).toFloat()
            ctx.draw(p.cylinder, px, 0.0f, pz, 0.56f, 8.8f, 0.56f, woodDark, rotZDeg = (if (px < 0) -10f else 10f) + sway * 0.3f)
            for (f in 0..4) {
                val ang = f * 72f + idx * 15f
                ctx.draw(p.capsule, px + (if (px < 0) 0.7f else -0.7f), 4.4f, pz, 0.65f, 3.8f, 0.42f, leafBright, rotYDeg = ang, rotXDeg = 68f + sway)
            }
        }
    }

    private fun drawNightRooftop(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        // Glass rooftop parapet railing
        ctx.setMaterial(76f, 0.62f, 0f)
        ctx.draw(p.box, 0f, -3.1f, -15.2f, 32f, 2.4f, 0.16f, windowGlow, 0.28f)
        ctx.draw(p.box, 0f, -1.85f, -15.2f, 32f, 0.18f, 0.26f, darkMetal)
        // City skyline skyscrapers in background with glowing lit windows
        val heights = floatArrayOf(12f, 18f, 14f, 22f, 16f, 24f, 13f, 19f, 15f)
        for (i in heights.indices) {
            val sx = -20f + i * 5.0f
            val h = heights[i]
            val sz = -24f - (i % 2) * 3.5f
            ctx.draw(p.box, sx, -4.4f + h / 2f, sz, 3.8f, h, 3.2f, floatArrayOf(0.08f, 0.10f, 0.16f))
            // Glowing window strips
            val pulse = (0.7 + 0.3 * sin(tSec * 1.4 + i)).toFloat()
            val winCol = if (i % 3 == 0) warmBulb else if (i % 3 == 1) cyanNeon else purpleNeon
            for (row in 1..(h.toInt() / 4)) {
                ctx.draw(p.box, sx, -3.0f + row * 3.2f, sz + 1.66f, 2.8f, 0.42f, 0.08f, winCol, pulse * 0.72f)
            }
        }
        drawStringLights(ctx, p, -12f, 12f, 5.2f, -12.8f, tSec, 10)
    }

    private fun drawCyberArena(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        // Futuristic glowing arena deck rings
        val pulse = (0.68 + 0.32 * sin(tSec * 3.0)).toFloat()
        ctx.setMaterial(88f, 0.85f, 0f)
        ctx.draw(p.ring, 0f, -4.30f, 0f, 11.2f, 0.06f, 11.2f, cyanNeon, pulse)
        ctx.draw(p.ring, 0f, -4.30f, 0f, 15.0f, 0.06f, 15.0f, pinkNeon, pulse * 0.85f)
        // Floating holographic ring high overhead
        ctx.draw(p.torus, 0f, 6.2f, -12.0f, 10.5f, 0.25f, 10.5f, cyanNeon, pulse * 0.75f, rotXDeg = 22f, rotYDeg = (tSec * 22.0).toFloat())
        // Flanking neon monolith towers
        val xs = floatArrayOf(-15f, -9f, 9f, 15f)
        xs.forEachIndexed { i, x ->
            val col = if (i % 2 == 0) cyanNeon else pinkNeon
            ctx.draw(p.box, x, 1.0f, -16.5f, 2.2f, 11.2f, 2.2f, darkMetal)
            ctx.draw(p.box, x, 1.0f, -15.32f, 0.28f, 9.6f, 0.08f, col, pulse)
        }
    }

    private fun drawJapaneseDojo(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        // Red walkway runner + traditional Torii gate arch
        ctx.setMaterial(16f, 0.05f, 0f)
        ctx.draw(p.box, 0f, -4.33f, 0f, 7.6f, 0.06f, 24f, redCarpet)
        // Shoji screen sliding wall backdrop
        val backZ = -17.0f
        ctx.draw(p.box, 0f, 1.2f, backZ, 30f, 10.8f, 0.35f, shojiPaper)
        for (i in -6..6) {
            ctx.draw(p.box, i * 2.4f, 1.2f, backZ + 0.22f, 0.18f, 10.8f, 0.16f, woodDark)
        }
        // Grand Vermilion Torii Gate framed behind AI Robot
        ctx.draw(p.cylinder, -5.8f, 0.8f, -14.2f, 0.82f, 10.4f, 0.82f, toriiRed)
        ctx.draw(p.cylinder, 5.8f, 0.8f, -14.2f, 0.82f, 10.4f, 0.82f, toriiRed)
        ctx.draw(p.box, 0f, 4.4f, -14.2f, 13.8f, 0.68f, 0.65f, toriiRed)
        ctx.draw(p.box, 0f, 5.9f, -14.2f, 15.8f, 0.86f, 0.82f, toriiRed)
        ctx.draw(p.box, 0f, 6.42f, -14.2f, 16.4f, 0.24f, 0.90f, darkMetal)
        // Sakura cherry blossom trees flanking the dojo
        drawTree(ctx, p, -12.8f, -12.5f, 1.05f, sakuraPink, floatArrayOf(1.0f, 0.78f, 0.86f), tSec, 0.5)
        drawTree(ctx, p, 12.8f, -12.5f, 1.05f, sakuraPink, floatArrayOf(1.0f, 0.78f, 0.86f), tSec, 1.9)
    }

    private fun drawRoyalPalace(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        // Grand crimson royal carpet & golden trim border
        ctx.setMaterial(58f, 0.72f, 0f)
        ctx.draw(p.box, 0f, -4.34f, 0f, 14f, 0.06f, 28f, redCarpet)
        ctx.draw(p.box, -7.1f, -4.32f, 0f, 0.28f, 0.07f, 28f, goldTrim)
        ctx.draw(p.box, 7.1f, -4.32f, 0f, 0.28f, 0.07f, 28f, goldTrim)
        // Tall classical marble columns with gold capitals
        val xs = floatArrayOf(-14f, -8.5f, 8.5f, 14f)
        for (x in xs) {
            ctx.draw(p.cylinder, x, 1.4f, -15.5f, 1.5f, 11.4f, 1.5f, marbleWhite)
            ctx.draw(p.box, x, -4.0f, -15.5f, 2.2f, 0.8f, 2.2f, goldTrim)
            ctx.draw(p.box, x, 7.0f, -15.5f, 2.2f, 0.8f, 2.2f, goldTrim)
        }
        // Grand arched entablature beam & chandelier glow
        ctx.draw(p.box, 0f, 7.6f, -15.5f, 34f, 1.2f, 2.4f, marbleWhite)
        ctx.draw(p.box, 0f, 6.85f, -14.2f, 32f, 0.24f, 0.24f, goldTrim)
        val glow = (0.85 + 0.15 * sin(tSec * 2.0)).toFloat()
        ctx.draw(p.torus, 0f, 6.6f, 0f, 5.2f, 0.28f, 5.2f, goldTrim, 0.92f)
        for (k in 0 until 6) {
            val a = k * PI / 3.0
            ctx.draw(p.sphere, (cos(a) * 2.6).toFloat(), 6.8f, (sin(a) * 2.6).toFloat(), 0.45f, 0.45f, 0.45f, warmBulb, glow)
        }
    }

    private fun drawWarkopIndo(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val backZ = -16.2f
        val glow = (0.86 + 0.14 * sin(tSec * 2.5)).toFloat()
        // Tiled green/cream warkop stall wall & awning banner
        ctx.setMaterial(14f, 0.05f, 0f)
        ctx.draw(p.box, 0f, -1.5f, backZ, 28f, 5.8f, 0.5f, floatArrayOf(0.14f, 0.42f, 0.26f))
        ctx.draw(p.box, 0f, 2.8f, backZ + 0.4f, 22f, 2.2f, 0.24f, floatArrayOf(0.96f, 0.72f, 0.12f)) // Iconic yellow warkop banner
        ctx.draw(p.box, 0f, 2.8f, backZ + 0.56f, 18f, 0.8f, 0.08f, floatArrayOf(0.84f, 0.14f, 0.14f))
        // Wooden counter & colorful noodle/coffee jars
        ctx.draw(p.box, 0f, -2.8f, backZ + 2.5f, 17f, 2.8f, 2.2f, woodWarm)
        ctx.draw(p.box, 0f, -1.35f, backZ + 2.5f, 17.6f, 0.22f, 2.5f, floatArrayOf(0.22f, 0.56f, 0.76f))
        val jarColors = arrayOf(redCarpet, goldTrim, leafBright, cyanNeon)
        for (i in 0..5) {
            ctx.draw(p.cylinder, -5.0f + i * 2.0f, -0.82f, backZ + 2.4f, 0.58f, 0.88f, 0.58f, jarColors[i % jarColors.size])
        }
        // Long wooden street bench on both sides
        ctx.draw(p.box, -10.5f, -3.5f, -11.5f, 1.4f, 0.22f, 6.4f, woodWarm)
        ctx.draw(p.box, 10.5f, -3.5f, -11.5f, 1.4f, 0.22f, 6.4f, woodWarm)
        // Bright warm neon tube overhead
        ctx.draw(p.box, 0f, 4.9f, -12.6f, 14f, 0.24f, 0.24f, floatArrayOf(1.0f, 0.96f, 0.84f), glow)
        drawStringLights(ctx, p, -12.5f, 12.5f, 5.6f, -10.2f, tSec, 11)
        // Cozy hanging lantern accent
        for (lx in floatArrayOf(-9.0f, 9.0f)) {
            ctx.draw(p.sphere, lx, 3.8f, -12.6f, 0.85f, 1.05f, 0.85f, floatArrayOf(0.98f, 0.36f, 0.16f), glow)
        }
    }

    private fun drawPosRonda(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val glow = (0.82 + 0.18 * sin(tSec * 2.0)).toFloat()
        // Woven bamboo mat under table
        ctx.setMaterial(10f, 0.02f, 0f)
        ctx.draw(p.box, 0f, -4.34f, 0f, 14.5f, 0.06f, 14.5f, floatArrayOf(0.68f, 0.54f, 0.30f))
        // Four sturdy bamboo watch-post pillars
        for (px in floatArrayOf(-9.8f, 9.8f)) {
            for (pz in floatArrayOf(-11.5f, -16.5f)) {
                ctx.draw(p.cylinder, px, 0.6f, pz, 0.52f, 9.8f, 0.52f, floatArrayOf(0.58f, 0.44f, 0.22f))
            }
        }
        // Slanted wooden roof over rear post
        ctx.draw(p.box, 0f, 5.8f, -14.0f, 22f, 0.45f, 7.6f, floatArrayOf(0.32f, 0.20f, 0.12f), rotXDeg = 12f)
        // Iconic wooden Kentongan hanging from rear right beam
        val kSway = (sin(tSec * 1.4) * 5.0).toFloat()
        ctx.draw(p.cylinder, 7.6f, 2.2f, -11.5f, 0.42f, 2.2f, 0.42f, woodDark, rotZDeg = kSway)
        // Hanging warm village bulb
        ctx.draw(p.cylinder, 0f, 4.4f, -13.0f, 0.08f, 2.2f, 0.08f, darkMetal)
        ctx.draw(p.sphere, 0f, 3.2f, -13.0f, 0.58f, 0.58f, 0.58f, warmBulb, glow)
        // Village trees around post
        drawTree(ctx, p, -14.5f, -11.5f, 1.0f, leafDark, leafBright, tSec, 0.4)
        drawTree(ctx, p, 14.5f, -11.5f, 1.1f, leafDark, leafBright, tSec, 1.5)
    }

    private fun drawCandiBorobudur(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val stone = floatArrayOf(0.28f, 0.27f, 0.26f)
        val stoneDark = floatArrayOf(0.18f, 0.17f, 0.17f)
        ctx.setMaterial(12f, 0.04f, 0f)
        // Stepped volcanic temple terraces behind table
        ctx.draw(p.box, 0f, -3.5f, -21.0f, 34f, 1.8f, 12f, stoneDark)
        ctx.draw(p.box, 0f, -1.8f, -22.2f, 25f, 1.8f, 9f, stone)
        ctx.draw(p.box, 0f, -0.1f, -23.0f, 16f, 1.6f, 6.5f, stoneDark)
        // Bell-shaped stupas lining the terraces + grand center stupa
        for (sx in floatArrayOf(-11.5f, -6.5f, 6.5f, 11.5f)) {
            ctx.draw(p.cylinder, sx, -0.2f, -20.5f, 1.6f, 1.5f, 1.6f, stone)
            ctx.draw(p.cone, sx, 1.4f, -20.5f, 1.65f, 2.2f, 1.65f, stoneDark)
        }
        ctx.draw(p.cylinder, 0f, 2.2f, -23.2f, 3.8f, 3.2f, 3.8f, stone)
        ctx.draw(p.cone, 0f, 5.4f, -23.2f, 3.6f, 4.4f, 3.6f, stoneDark)
        // Warm golden sun halo rising behind main stupa
        val pulse = (0.78 + 0.18 * sin(tSec * 1.4)).toFloat()
        ctx.draw(p.sphere, 0f, 3.2f, -31.0f, 11.5f, 11.5f, 1.6f, floatArrayOf(1.0f, 0.72f, 0.28f), pulse * 0.85f)
        // Carved stone lotus ring on floor
        ctx.draw(p.ring, 0f, -4.32f, 0f, 11.2f, 0.06f, 11.2f, goldTrim, 0.55f)
    }

    private fun drawAkihabaraStreet(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val pulse = (0.76 + 0.24 * sin(tSec * 3.0)).toFloat()
        val neons = arrayOf(pinkNeon, cyanNeon, warmBulb, purpleNeon)
        ctx.setMaterial(72f, 0.55f, 0f)
        // Anime district towers framing both sides + distant street facade
        for (i in 0..6) {
            val sx = -18f + i * 6.0f
            val h = 13f + (i % 3) * 4.5f
            val bz = -20.5f - (i % 2) * 3.0f
            ctx.draw(p.box, sx, -4.4f + h / 2f, bz, 4.8f, h, 3.4f, floatArrayOf(0.08f, 0.09f, 0.15f))
            // Tall vertical anime billboard signs
            val signCol = neons[i % neons.size]
            ctx.draw(p.box, sx + 1.8f, 2.2f + (i % 2) * 2.0f, bz + 1.8f, 1.2f, 5.2f, 0.22f, signCol, pulse)
            ctx.draw(p.box, sx - 1.2f, -0.2f + (i % 3) * 2.0f, bz + 1.8f, 2.2f, 0.9f, 0.16f, neons[(i + 1) % neons.size], pulse)
        }
        // Street glow reflections on wet asphalt
        ctx.draw(p.box, -6f, -4.32f, -10f, 4.2f, 0.03f, 9f, pinkNeon, 0.26f * pulse)
        ctx.draw(p.box, 6f, -4.32f, -10f, 4.2f, 0.03f, 9f, cyanNeon, 0.26f * pulse)
        // Glowing vending machines at rear corners
        ctx.draw(p.box, -12.0f, -2.1f, -13.8f, 2.2f, 4.6f, 1.4f, floatArrayOf(0.95f, 0.96f, 1.0f), 0.90f)
        ctx.draw(p.box, 12.0f, -2.1f, -13.8f, 2.2f, 4.6f, 1.4f, floatArrayOf(0.96f, 0.34f, 0.56f), 0.90f)
    }

    private fun drawSakuraShrine(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val stone = floatArrayOf(0.46f, 0.44f, 0.46f)
        ctx.setMaterial(18f, 0.06f, 0f)
        // Shrine stone steps rising behind the board
        ctx.draw(p.box, 0f, -3.9f, -16.0f, 14f, 0.9f, 3.0f, stone)
        ctx.draw(p.box, 0f, -3.1f, -18.5f, 14f, 0.9f, 3.0f, stone)
        ctx.draw(p.box, 0f, -2.3f, -21.0f, 14f, 0.9f, 3.0f, stone)
        // Vermilion shrine roof & sanctuary front
        ctx.draw(p.box, 0f, 1.2f, -22.5f, 15f, 6.2f, 2.4f, shojiPaper)
        ctx.draw(p.box, 0f, 4.8f, -22.0f, 18f, 1.1f, 4.2f, toriiRed)
        // Twin traditional glowing stone Toro lanterns
        val glow = (0.85 + 0.15 * sin(tSec * 2.2)).toFloat()
        for (lx in floatArrayOf(-8.2f, 8.2f)) {
            ctx.draw(p.cylinder, lx, -2.2f, -13.6f, 0.65f, 3.6f, 0.65f, stone)
            ctx.draw(p.box, lx, -0.2f, -13.6f, 1.0f, 0.9f, 1.0f, warmBulb, glow)
            ctx.draw(p.cone, lx, 0.6f, -13.6f, 1.55f, 0.8f, 1.55f, stone)
        }
        // Lush double-sided sakura blossom canopy framing the shrine
        drawTree(ctx, p, -13.0f, -12.0f, 1.25f, sakuraPink, floatArrayOf(1.0f, 0.80f, 0.88f), tSec, 0.2)
        drawTree(ctx, p, 13.0f, -12.0f, 1.25f, sakuraPink, floatArrayOf(1.0f, 0.80f, 0.88f), tSec, 1.6)
    }

    private fun drawAnimeCrystalHall(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val pulse = (0.68 + 0.32 * sin(tSec * 2.6)).toFloat()
        val crystalBlue = floatArrayOf(0.24f, 0.86f, 1.0f)
        val crystalViolet = floatArrayOf(0.72f, 0.36f, 1.0f)
        ctx.setMaterial(96f, 0.85f, 0f)
        // Concentric glowing magic summoning circle on floor
        ctx.draw(p.ring, 0f, -4.31f, 0f, 11.4f, 0.05f, 11.4f, crystalBlue, pulse)
        ctx.draw(p.ring, 0f, -4.30f, 0f, 14.8f, 0.05f, 14.8f, crystalViolet, pulse * 0.85f)
        // Floating crystalline spires around arena perimeter
        val coords = arrayOf(-14f to -13f, -8f to -17f, 8f to -17f, 14f to -13f, -15f to 2f, 15f to 2f)
        coords.forEachIndexed { idx, (cx, cz) ->
            val bob = (sin(tSec * 1.8 + idx) * 0.45).toFloat()
            val col = if (idx % 2 == 0) crystalBlue else crystalViolet
            ctx.draw(p.cone, cx, 0.8f + bob, cz, 2.2f, 6.2f, 2.2f, col, 0.84f, rotYDeg = (tSec * 18.0 + idx * 40).toFloat())
            ctx.draw(p.cone, cx, -2.3f + bob, cz, 2.2f, 3.4f, 2.2f, col, 0.72f, rotXDeg = 180f)
        }
        // Overhead arcane ring slowly rotating
        ctx.draw(p.torus, 0f, 6.5f, -10.5f, 9.5f, 0.24f, 9.5f, crystalViolet, pulse * 0.78f, rotXDeg = 16f, rotYDeg = (tSec * 16.0).toFloat())
    }

    private fun drawWeatherParticles(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        weather: WeatherMode,
        tSec: Double,
        particleScale: Float = 1.0f
    ) {
        when (weather) {
            WeatherMode.RAIN -> {
                val rainCol = floatArrayOf(0.76f, 0.88f, 1.0f)
                ctx.setMaterial(40f, 0.2f, 0f)
                val rainCount = (44 * particleScale).toInt().coerceAtLeast(14)
                for (i in 0 until rainCount) {
                    val speed = 2.6 + (i % 5) * 0.35
                    val ph = ((tSec * speed + i * 0.19) % 1.0).toFloat()
                    val rx = ((i * 7.3f) % 30f) - 15f
                    val rz = ((i * 5.9f) % 28f) - 14f
                    val ry = 10.5f - ph * 15.0f
                    ctx.draw(p.cylinder, rx, ry, rz, 0.045f, 1.15f, 0.045f, rainCol, 0.56f, rotZDeg = 10f)
                }
                // Subtle occasional distant lightning flash glow
                val bolt = ((tSec * 0.33) % 1.0)
                if (bolt > 0.96) {
                    ctx.draw(p.box, 0f, 6f, -34f, 44f, 26f, 0.5f, floatArrayOf(0.92f, 0.96f, 1.0f), 0.32f)
                }
            }
            WeatherMode.SAKURA -> {
                ctx.setMaterial(14f, 0f, 0f)
                val count = (32 * particleScale).toInt().coerceAtLeast(10)
                for (i in 0 until count) {
                    val ph = ((tSec * 0.24 + i * 0.17) % 1.0).toFloat()
                    val px = (((i * 6.7f) % 26f) - 13f) + sin(tSec * 1.5 + i).toFloat() * 1.8f
                    val pz = (((i * 4.9f) % 24f) - 12f) + cos(tSec * 1.2 + i).toFloat() * 1.2f
                    val py = 9.0f - ph * 13.5f
                    ctx.draw(p.box, px, py, pz, 0.26f, 0.06f, 0.22f, sakuraPink, 0.88f, rotYDeg = (tSec * 80.0 + i * 35).toFloat(), rotXDeg = (tSec * 60.0).toFloat())
                }
            }
            WeatherMode.SNOW -> {
                val snowCol = floatArrayOf(0.96f, 0.98f, 1.0f)
                ctx.setMaterial(16f, 0f, 0f)
                val count = (38 * particleScale).toInt().coerceAtLeast(12)
                for (i in 0 until count) {
                    val ph = ((tSec * 0.22 + i * 0.13) % 1.0).toFloat()
                    val sx = (((i * 7.1f) % 28f) - 14f) + sin(tSec * 0.9 + i).toFloat() * 1.1f
                    val sz = (((i * 5.3f) % 26f) - 13f)
                    val sy = 10.0f - ph * 14.5f
                    ctx.draw(p.sphere, sx, sy, sz, 0.18f, 0.18f, 0.18f, snowCol, 0.85f)
                }
            }
            WeatherMode.FIREFLIES -> {
                val flyCol = floatArrayOf(0.98f, 0.94f, 0.36f)
                ctx.setMaterial(90f, 0.5f, 0f)
                val count = (24 * particleScale).toInt().coerceAtLeast(8)
                for (i in 0 until count) {
                    val ang = tSec * 0.45 + i * 1.1
                    val rad = 5.5f + (i % 6) * 1.5f
                    val fx = (cos(ang) * rad).toFloat()
                    val fz = (sin(ang) * rad).toFloat()
                    val fy = -1.5f + (i % 5) * 1.25f + sin(tSec * 1.8 + i).toFloat() * 0.7f
                    val glow = (0.35 + 0.65 * sin(tSec * 3.8 + i * 2.1)).toFloat().coerceIn(0.15f, 1f)
                    ctx.draw(p.sphere, fx, fy, fz, 0.18f, 0.18f, 0.18f, flyCol, glow)
                }
            }
            WeatherMode.CLEAR -> Unit
        }
    }

    private fun drawTree(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        x: Float,
        z: Float,
        scale: Float,
        darkCol: FloatArray,
        brightCol: FloatArray,
        tSec: Double,
        phase: Double
    ) {
        val sway = (sin(tSec * 1.2 + phase) * 0.14).toFloat()
        ctx.setMaterial(14f, 0.02f, 0f)
        ctx.draw(p.cylinder, x, -4.4f + 2.2f * scale, z, 0.62f * scale, 4.4f * scale, 0.62f * scale, woodDark)
        ctx.draw(p.sphere, x + sway, -4.4f + 5.2f * scale, z, 3.6f * scale, 2.6f * scale, 3.2f * scale, darkCol)
        ctx.draw(p.sphere, x - 0.8f * scale + sway, -4.4f + 6.4f * scale, z + 0.4f * scale, 2.4f * scale, 2.0f * scale, 2.4f * scale, brightCol)
        ctx.draw(p.sphere, x + 0.9f * scale + sway, -4.4f + 6.0f * scale, z - 0.4f * scale, 2.2f * scale, 1.8f * scale, 2.2f * scale, brightCol)
    }

    private fun drawStringLights(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        x0: Float,
        x1: Float,
        yTop: Float,
        z: Float,
        tSec: Double,
        count: Int
    ) {
        for (i in 0 until count) {
            val f = if (count <= 1) 0.5f else i.toFloat() / (count - 1).toFloat()
            val x = x0 + (x1 - x0) * f
            val sag = sin(f * PI).toFloat() * 1.15f
            val flicker = (0.78 + 0.22 * sin(tSec * 2.8 + i * 1.3)).toFloat()
            ctx.draw(p.sphere, x, yTop - sag, z, 0.34f, 0.34f, 0.34f, warmBulb, flicker)
        }
    }

    // ---- V13.0 World Theme Collection (14 Additional Distinct 3D Venues) ----

    private fun drawKeratonJawa(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val glow = (0.85 + 0.15 * sin(tSec * 1.8)).toFloat()
        ctx.setMaterial(26f, 0.12f, 1f)
        // Carved teak joglo pillars (soko guru)
        for (px in floatArrayOf(-11.5f, -5.8f, 5.8f, 11.5f)) {
            ctx.draw(p.cylinder, px, 1.0f, -15.5f, 0.68f, 10.6f, 0.68f, woodDark)
            ctx.draw(p.box, px, -3.8f, -15.5f, 1.6f, 0.9f, 1.6f, floatArrayOf(0.28f, 0.26f, 0.24f))
            ctx.draw(p.box, px, 6.2f, -15.5f, 1.4f, 0.5f, 1.4f, goldTrim)
        }
        // Layered pyramidal joglo roof & brass hanging lamp
        ctx.draw(p.box, 0f, 6.8f, -15.5f, 29f, 0.8f, 6.5f, woodWarm)
        ctx.draw(p.cone, 0f, 9.2f, -15.5f, 16f, 4.2f, 7.5f, floatArrayOf(0.32f, 0.18f, 0.10f))
        ctx.draw(p.ring, 0f, -4.32f, 0f, 10.8f, 0.05f, 10.8f, goldTrim, 0.62f)
        ctx.draw(p.sphere, 0f, 5.2f, -11.5f, 0.85f, 0.95f, 0.85f, warmBulb, glow)
        drawTree(ctx, p, -14.5f, -12.0f, 0.8f, leafDark, leafBright, tSec, 0.4)
        drawTree(ctx, p, 14.5f, -12.0f, 0.8f, leafDark, leafBright, tSec, 1.2)
    }

    private fun drawCandiPrambanan(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val stone = floatArrayOf(0.25f, 0.22f, 0.21f)
        val stoneHi = floatArrayOf(0.36f, 0.31f, 0.28f)
        ctx.setMaterial(12f, 0.05f, 5f)
        // Three iconic towering Hindu temple spires (Trimurti silhouette)
        val spires = arrayOf(-10.5f to 9.5f, 0f to 13.5f, 10.5f to 9.5f)
        for ((sx, h) in spires) {
            ctx.draw(p.box, sx, -3.2f, -21.5f, 5.4f, 2.6f, 5.4f, stone)
            ctx.draw(p.box, sx, -1.2f, -21.5f, 4.2f, 2.2f, 4.2f, stoneHi)
            ctx.draw(p.cone, sx, -0.4f + h * 0.45f, -21.5f, 4.2f, h, 4.2f, stone)
            ctx.draw(p.sphere, sx, -0.4f + h * 0.92f, -21.5f, 0.72f, 1.2f, 0.72f, stoneHi)
        }
        val glow = (0.78 + 0.18 * sin(tSec * 1.2)).toFloat()
        ctx.draw(p.sphere, -4f, 4.6f, -32.0f, 11f, 11f, 1.5f, floatArrayOf(1.0f, 0.56f, 0.24f), glow * 0.8f)
        ctx.draw(p.ring, 0f, -4.32f, 0f, 11.4f, 0.05f, 11.4f, goldTrim, 0.5f)
    }

    private fun drawBaliTemple(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val basalt = floatArrayOf(0.24f, 0.25f, 0.25f)
        ctx.setMaterial(16f, 0.06f, 5f)
        // Mirror lotus pond flanking walkway
        ctx.draw(p.box, 0f, -4.36f, -15.5f, 28f, 0.08f, 10f, floatArrayOf(0.08f, 0.42f, 0.46f))
        // Iconic Candi Bentar split gate
        for (s in floatArrayOf(-1f, 1f)) {
            ctx.draw(p.box, s * 6.8f, -1.2f, -18.0f, 3.6f, 6.2f, 2.6f, basalt)
            ctx.draw(p.cone, s * 6.8f, 4.2f, -18.0f, 3.4f, 5.2f, 2.4f, basalt)
            // Ceremonial Balinese Tedung umbrellas
            ctx.draw(p.cylinder, s * 10.6f, -1.0f, -13.5f, 0.14f, 6.6f, 0.14f, goldTrim)
            ctx.draw(p.cone, s * 10.6f, 2.4f, -13.5f, 2.8f, 0.85f, 2.8f, if (s < 0) goldTrim else marbleWhite)
        }
        drawTree(ctx, p, -14.2f, -10.5f, 0.9f, leafDark, leafBright, tSec, 0.6)
        drawTree(ctx, p, 14.2f, -10.5f, 0.9f, leafDark, leafBright, tSec, 1.8)
    }

    private fun drawTropicalJungle(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val deepGreen = floatArrayOf(0.07f, 0.28f, 0.14f)
        val limeGreen = floatArrayOf(0.24f, 0.58f, 0.22f)
        ctx.setMaterial(12f, 0.02f, 4f)
        val spots = arrayOf(-14f to -13f, -8f to -17f, 0f to -19f, 8f to -17f, 14f to -13f, -15f to -2f, 15f to -2f)
        spots.forEachIndexed { idx, (tx, tz) ->
            drawTree(ctx, p, tx, tz, 1.3f + (idx % 2) * 0.35f, deepGreen, limeGreen, tSec, idx * 0.7)
        }
        // Subtle sunbeam shafts slanting through canopy
        val beam = (0.14 + 0.05 * sin(tSec * 1.1)).toFloat()
        ctx.draw(p.cylinder, -3f, 2.5f, -14f, 2.4f, 16f, 2.4f, floatArrayOf(0.96f, 0.92f, 0.52f), beam, rotZDeg = -18f)
        ctx.draw(p.cylinder, 4.5f, 2.5f, -16f, 1.8f, 16f, 1.8f, floatArrayOf(0.96f, 0.92f, 0.52f), beam * 0.8f, rotZDeg = -18f)
    }

    private fun drawMountFuji(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        // Mirror lake horizon behind wooden viewing pier
        ctx.setMaterial(52f, 0.34f, 0f)
        ctx.draw(p.box, 0f, -4.36f, -21f, 70f, 0.10f, 20f, floatArrayOf(0.14f, 0.36f, 0.58f))
        ctx.draw(p.disc, 0f, -4.32f, 0f, 10.8f, 0.08f, 10.8f, woodWarm)
        // Majestic Fuji cone + snow cap
        ctx.setMaterial(14f, 0.02f, 0f)
        ctx.draw(p.cone, 0f, 4.2f, -31.0f, 26f, 17f, 18f, floatArrayOf(0.24f, 0.30f, 0.44f))
        ctx.draw(p.cone, 0f, 9.6f, -30.5f, 11.2f, 6.8f, 8.2f, floatArrayOf(0.95f, 0.96f, 1.0f))
        // Framing sakura blossoms
        drawTree(ctx, p, -13.0f, -11.5f, 1.05f, sakuraPink, floatArrayOf(1.0f, 0.82f, 0.90f), tSec, 0.3)
        drawTree(ctx, p, 13.0f, -11.5f, 1.05f, sakuraPink, floatArrayOf(1.0f, 0.82f, 0.90f), tSec, 1.5)
    }

    private fun drawBambooForest(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val bambooCol = floatArrayOf(0.24f, 0.52f, 0.24f)
        val bambooLight = floatArrayOf(0.42f, 0.72f, 0.30f)
        ctx.setMaterial(24f, 0.08f, 0f)
        // Dense vertical swaying bamboo stalks framing the arena
        for (i in 0..16) {
            val angle = -2.6 + i * 0.32
            val rad = 14.5f + (i % 3) * 2.2f
            val bx = (cos(angle) * rad).toFloat()
            val bz = (sin(angle) * rad).toFloat() - 5.0f
            val sway = (sin(tSec * 1.1 + i * 0.8) * 2.5).toFloat()
            ctx.draw(p.cylinder, bx, 2.5f, bz, 0.38f + (i % 2) * 0.14f, 14f, 0.38f + (i % 2) * 0.14f, if (i % 2 == 0) bambooCol else bambooLight, rotZDeg = sway)
        }
        val glow = (0.85 + 0.15 * sin(tSec * 2.0)).toFloat()
        for (lx in floatArrayOf(-8.5f, 8.5f)) {
            ctx.draw(p.cylinder, lx, -2.5f, -12.5f, 0.6f, 3.2f, 0.6f, floatArrayOf(0.44f, 0.44f, 0.42f))
            ctx.draw(p.box, lx, -0.7f, -12.5f, 0.9f, 0.8f, 0.9f, warmBulb, glow)
        }
    }

    private fun drawMedievalCastle(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val stone = floatArrayOf(0.32f, 0.33f, 0.36f)
        val darkStone = floatArrayOf(0.20f, 0.21f, 0.24f)
        ctx.setMaterial(14f, 0.08f, 5f)
        // Fortress curtain wall & battlements
        ctx.draw(p.box, 0f, 0.6f, -18.5f, 34f, 10.2f, 2.2f, stone)
        for (i in -5..5) {
            ctx.draw(p.box, i * 3.0f, 6.2f, -18.5f, 1.4f, 1.2f, 2.3f, darkStone)
        }
        // Corner watchtowers + blazing wall torches
        val flicker = (0.8 + 0.2 * sin(tSec * 8.0)).toFloat()
        for (tx in floatArrayOf(-14.5f, 14.5f)) {
            ctx.draw(p.cylinder, tx, 2.2f, -17.5f, 2.8f, 13.5f, 2.8f, darkStone)
            ctx.draw(p.cone, tx, 10.6f, -17.5f, 3.5f, 3.6f, 3.5f, redCarpet)
        }
        for (bx in floatArrayOf(-7.5f, 7.5f)) {
            ctx.draw(p.box, bx, 1.8f, -17.2f, 1.8f, 5.4f, 0.14f, redCarpet)
            ctx.draw(p.sphere, bx, 1.6f, -16.8f, 0.45f, 0.72f, 0.45f, floatArrayOf(1.0f, 0.52f, 0.12f), flicker)
        }
    }

    private fun drawGothicCathedral(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val slate = floatArrayOf(0.18f, 0.17f, 0.24f)
        val glassCols = arrayOf(purpleNeon, cyanNeon, floatArrayOf(0.98f, 0.62f, 0.24f))
        ctx.setMaterial(26f, 0.18f, 5f)
        // Soaring clustered pillars
        for (px in floatArrayOf(-13f, -7.5f, 7.5f, 13f)) {
            ctx.draw(p.cylinder, px, 2.4f, -16.5f, 1.2f, 14f, 1.2f, slate)
        }
        // Great stained-glass rose window glowing overhead
        val pulse = (0.76 + 0.24 * sin(tSec * 1.4)).toFloat()
        ctx.draw(p.torus, 0f, 4.2f, -17.5f, 8.2f, 0.38f, 8.2f, slate, rotXDeg = 90f)
        ctx.draw(p.disc, 0f, 4.2f, -17.8f, 3.8f, 0.12f, 3.8f, glassCols[0], pulse * 0.75f, rotXDeg = 90f)
        ctx.draw(p.ring, 0f, 4.2f, -17.6f, 5.2f, 0.12f, 5.2f, glassCols[1], pulse * 0.8f, rotXDeg = 90f)
        ctx.draw(p.ring, 0f, 4.2f, -17.5f, 2.8f, 0.12f, 2.8f, glassCols[2], pulse * 0.85f, rotXDeg = 90f)
    }

    private fun drawSnowyVillage(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val pine = floatArrayOf(0.10f, 0.28f, 0.20f)
        val snow = floatArrayOf(0.95f, 0.97f, 1.0f)
        val glow = (0.85 + 0.15 * sin(tSec * 2.2)).toFloat()
        ctx.setMaterial(12f, 0.02f, 4f)
        // Cozy wooden alpine cabins with glowing windows & snowy roofs
        for (cx in floatArrayOf(-11.0f, 11.0f)) {
            ctx.draw(p.box, cx, -1.8f, -18.5f, 6.4f, 5.2f, 5.2f, woodDark)
            ctx.draw(p.cone, cx, 2.2f, -18.5f, 7.2f, 3.4f, 6.4f, snow)
            ctx.draw(p.box, cx, -1.6f, -15.8f, 1.8f, 1.8f, 0.16f, warmBulb, glow)
        }
        // Snow-dusted pine trees
        for (px in floatArrayOf(-16f, -4.5f, 4.5f, 16f)) {
            ctx.draw(p.cylinder, px, -2.5f, -16.5f, 0.55f, 3.8f, 0.55f, woodDark)
            ctx.draw(p.cone, px, 0.4f, -16.5f, 3.2f, 4.8f, 3.2f, pine)
            ctx.draw(p.cone, px, 2.8f, -16.5f, 2.4f, 3.2f, 2.4f, snow)
        }
    }

    private fun drawNewYorkSkyline(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        ctx.setMaterial(66f, 0.55f, 2f)
        ctx.draw(p.box, 0f, -2.8f, -15.0f, 34f, 2.2f, 0.18f, windowGlow, 0.25f)
        ctx.draw(p.box, 0f, -1.65f, -15.0f, 34f, 0.22f, 0.28f, floatArrayOf(0.78f, 0.82f, 0.88f))
        val heights = floatArrayOf(16f, 24f, 19f, 28f, 15f, 25f, 21f, 29f, 17f)
        for (i in heights.indices) {
            val sx = -20f + i * 5.0f
            val h = heights[i]
            val sz = -24f - (i % 3) * 3.0f
            ctx.draw(p.box, sx, -4.4f + h / 2f, sz, 3.8f, h, 3.2f, floatArrayOf(0.08f, 0.11f, 0.18f))
            val pulse = (0.72 + 0.28 * sin(tSec * 1.1 + i * 0.6)).toFloat()
            val winCol = if (i % 2 == 0) floatArrayOf(0.98f, 0.88f, 0.56f) else cyanNeon
            for (row in 1..(h.toInt() / 4)) {
                ctx.draw(p.box, sx, -3.0f + row * 3.1f, sz + 1.66f, 2.9f, 0.36f, 0.08f, winCol, pulse * 0.72f)
            }
        }
    }

    private fun drawDubaiLuxury(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val pulse = (0.80 + 0.20 * sin(tSec * 1.6)).toFloat()
        ctx.setMaterial(86f, 0.82f, 3f)
        ctx.draw(p.ring, 0f, -4.32f, 0f, 11.4f, 0.06f, 11.4f, goldTrim, pulse)
        // Iconic sleek tapered sky-spire silhouette in center rear
        ctx.draw(p.cone, 0f, 9.0f, -29.0f, 5.4f, 26f, 4.2f, floatArrayOf(0.18f, 0.22f, 0.30f))
        ctx.draw(p.cylinder, 0f, 14.0f, -28.0f, 0.18f, 16f, 0.18f, goldTrim, pulse)
        // Twin golden luxury terrace pillars
        for (tx in floatArrayOf(-11.5f, 11.5f)) {
            ctx.draw(p.cylinder, tx, 1.5f, -15.5f, 1.2f, 11.5f, 1.2f, floatArrayOf(0.22f, 0.19f, 0.16f))
            ctx.draw(p.torus, tx, 3.0f, -15.5f, 1.6f, 0.18f, 1.6f, goldTrim, pulse)
        }
    }

    private fun drawAtlantis(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val aqua = floatArrayOf(0.18f, 0.88f, 0.84f)
        val marble = floatArrayOf(0.58f, 0.76f, 0.80f)
        val pulse = (0.66 + 0.34 * sin(tSec * 2.0)).toFloat()
        ctx.setMaterial(44f, 0.32f, 5f)
        // Sunken fluted temple columns & glowing coral orbs
        for (px in floatArrayOf(-13f, -7.5f, 7.5f, 13f)) {
            val h = if (px == -13f || px == 13f) 9.8f else 7.2f
            ctx.draw(p.cylinder, px, -4.4f + h / 2f, -16.0f, 1.1f, h, 1.1f, marble)
        }
        ctx.draw(p.ring, 0f, -4.32f, 0f, 11.8f, 0.06f, 11.8f, aqua, pulse)
        // Rising ocean bubble orbs
        for (i in 0 until 8) {
            val ph = ((tSec * 0.25 + i * 0.13) % 1.0).toFloat()
            val bx = -12f + i * 3.4f + sin(tSec + i).toFloat() * 0.6f
            val by = -3.8f + ph * 11.5f
            ctx.draw(p.sphere, bx, by, -14.5f - (i % 2) * 2f, 0.34f, 0.34f, 0.34f, aqua, 0.56f)
        }
    }

    private fun drawSpaceStation(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val hull = floatArrayOf(0.24f, 0.28f, 0.36f)
        val blueGlow = floatArrayOf(0.32f, 0.68f, 1.0f)
        val pulse = (0.76 + 0.24 * sin(tSec * 2.2)).toFloat()
        ctx.setMaterial(88f, 0.85f, 3f)
        // Huge glowing blue planet visible through observation bay
        ctx.draw(p.sphere, 0f, 1.5f, -38.0f, 19.5f, 19.5f, 6.0f, floatArrayOf(0.14f, 0.44f, 0.88f), 0.96f)
        ctx.draw(p.torus, 0f, 1.5f, -38.0f, 24.5f, 0.22f, 24.5f, blueGlow, 0.52f, rotXDeg = 72f, rotZDeg = 18f)
        // Station viewport structural struts
        for (sx in floatArrayOf(-12f, 12f)) {
            ctx.draw(p.box, sx, 1.8f, -15.5f, 1.8f, 13.5f, 1.8f, hull)
            ctx.draw(p.box, sx, 1.8f, -14.55f, 0.24f, 11.5f, 0.12f, blueGlow, pulse)
        }
        ctx.draw(p.ring, 0f, -4.32f, 0f, 11.8f, 0.06f, 11.8f, blueGlow, pulse)
    }

    private fun drawDragonKingdom(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val obsidian = floatArrayOf(0.12f, 0.10f, 0.12f)
        val magma = floatArrayOf(1.0f, 0.36f, 0.08f)
        val pulse = (0.68 + 0.32 * sin(tSec * 3.1)).toFloat()
        ctx.setMaterial(72f, 0.48f, 5f)
        // Glowing lava ring surrounding the dark obsidian dais
        ctx.draw(p.ring, 0f, -4.32f, 0f, 11.5f, 0.07f, 11.5f, magma, pulse)
        ctx.draw(p.ring, 0f, -4.31f, 0f, 15.2f, 0.06f, 15.2f, floatArrayOf(0.95f, 0.62f, 0.14f), pulse * 0.72f)
        // Jagged volcanic obsidian horns & citadel spires
        for (i in arrayOf(-14f, -8.5f, 8.5f, 14f)) {
            ctx.draw(p.cone, i, 1.8f, -17.5f, 3.6f, 12.2f, 3.6f, obsidian, rotZDeg = if (i < 0) -8f else 8f)
            ctx.draw(p.sphere, i, -3.2f, -15.2f, 1.1f, 0.45f, 1.1f, magma, pulse)
        }
        // Central distant volcanic caldera peak
        ctx.draw(p.cone, 0f, 3.5f, -30.0f, 16f, 14f, 12f, obsidian)
        ctx.draw(p.sphere, 0f, 9.8f, -29.5f, 3.6f, 1.2f, 2.2f, magma, pulse)
    }
}
