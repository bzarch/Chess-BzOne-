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
            StageEnvironment.RUMAH, StageEnvironment.CAFE_KOPI, StageEnvironment.DOJO_JEPANG -> 1f // wood parquet / tatami
            StageEnvironment.WARKOP_INDO, StageEnvironment.TOURNAMENT, StageEnvironment.ROOFTOP_MALAM, StageEnvironment.AKIHABARA_STREET -> 2f // tile / panel seams
            StageEnvironment.CYBER_ARENA, StageEnvironment.DUNGEON_ANIME -> 3f // brushed metal / arcane slate
            StageEnvironment.TAMAN_KOTA, StageEnvironment.POS_RONDA -> 4f // soft woven/grass surface
            StageEnvironment.CANDI_BOROBUDUR, StageEnvironment.ISTANA_EMAS, StageEnvironment.KUIL_SHIBUYA -> 5f // stone & marble veins
            else -> 0f
        }
        val floorMetallic = when (env) {
            StageEnvironment.CYBER_ARENA -> 0.42f
            StageEnvironment.ISTANA_EMAS, StageEnvironment.DUNGEON_ANIME -> 0.24f
            StageEnvironment.AKIHABARA_STREET -> 0.18f
            else -> 0.06f
        }
        val floorShininess = when (env) {
            StageEnvironment.ISTANA_EMAS, StageEnvironment.CYBER_ARENA, StageEnvironment.DUNGEON_ANIME -> 58f
            StageEnvironment.RUMAH, StageEnvironment.CAFE_KOPI -> 26f
            StageEnvironment.AKIHABARA_STREET -> 42f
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
}
