package com.example.renderer3d

import com.example.core.model.StageEnvironment
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * V13.1 — Authentic Everyday Indonesian Lifestyle & Hangout 3D Environments.
 * Covers street-side hangouts, plastic chairs, parked scooters, home terraces,
 * ricefield gazebos, village alleys, Malang night streets, town squares,
 * night markets, commuter stations, Ramadan takjil bazaars, and Eid eve lighting.
 * Zero copy-paste recolors: each scene defines distinct layout, architecture, and motion.
 */
internal object StageIndonesiaEnvironments3D {

    private val darkIron = floatArrayOf(0.12f, 0.13f, 0.16f)
    private val woodTeak = floatArrayOf(0.42f, 0.26f, 0.14f)
    private val woodDark = floatArrayOf(0.24f, 0.14f, 0.08f)
    private val bambooCol = floatArrayOf(0.62f, 0.49f, 0.24f)
    private val warmBulb = floatArrayOf(1.0f, 0.84f, 0.44f)
    private val tarpBlue = floatArrayOf(0.12f, 0.36f, 0.72f)
    private val tarpOrange = floatArrayOf(0.92f, 0.44f, 0.12f)
    private val leafDeep = floatArrayOf(0.11f, 0.36f, 0.16f)
    private val leafBright = floatArrayOf(0.24f, 0.56f, 0.24f)
    private val riceGreen = floatArrayOf(0.28f, 0.62f, 0.20f)
    private val creamWall = floatArrayOf(0.86f, 0.82f, 0.74f)
    private val tileRoof = floatArrayOf(0.56f, 0.24f, 0.16f)
    private val concrete = floatArrayOf(0.40f, 0.41f, 0.43f)
    private val neonWhite = floatArrayOf(0.94f, 0.96f, 1.0f)
    private val merah = floatArrayOf(0.86f, 0.12f, 0.14f)
    private val putih = floatArrayOf(0.96f, 0.96f, 0.96f)
    private val chairRed = floatArrayOf(0.82f, 0.18f, 0.16f)
    private val chairBlue = floatArrayOf(0.16f, 0.42f, 0.78f)
    private val chairGreen = floatArrayOf(0.16f, 0.58f, 0.34f)
    private val goldWarm = floatArrayOf(0.96f, 0.78f, 0.26f)
    private val steamCol = floatArrayOf(0.95f, 0.96f, 0.98f)
    private val asphalt = floatArrayOf(0.16f, 0.17f, 0.19f)

    fun drawIfSupported(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        env: StageEnvironment,
        tSec: Double
    ): Boolean {
        when (env) {
            StageEnvironment.ANGKRINGAN_MALAM -> drawAngkringanMalam(ctx, p, tSec)
            StageEnvironment.CAFE_INDUSTRIAL -> drawCafeIndustrial(ctx, p, tSec)
            StageEnvironment.TERAS_RUMAH -> drawTerasRumah(ctx, p, tSec)
            StageEnvironment.GAZEBO_SAWAH -> drawGazeboSawah(ctx, p, tSec)
            StageEnvironment.FOOD_COURT_MALAM -> drawFoodCourtMalam(ctx, p, tSec)
            StageEnvironment.BASECAMP_KOMUNITAS -> drawBasecampKomunitas(ctx, p, tSec)
            StageEnvironment.JALAN_KAMPUNG -> drawJalanKampung(ctx, p, tSec)
            StageEnvironment.GANG_KAMPUNG -> drawGangKampung(ctx, p, tSec)
            StageEnvironment.SAWAH_PAGI -> drawSawahPagi(ctx, p, tSec)
            StageEnvironment.JEMBATAN_DESA -> drawJembatanDesa(ctx, p, tSec)
            StageEnvironment.BALAI_DESA -> drawBalaiDesa(ctx, p, tSec)
            StageEnvironment.MALANG_MALAM -> drawMalangMalam(ctx, p, tSec)
            StageEnvironment.ALUN_ALUN_KOTA -> drawAlunAlunKota(ctx, p, tSec)
            StageEnvironment.PASAR_MALAM -> drawPasarMalam(ctx, p, tSec)
            StageEnvironment.PASAR_TRADISIONAL -> drawPasarTradisional(ctx, p, tSec)
            StageEnvironment.STASIUN_KERETA -> drawStasiunKereta(ctx, p, tSec)
            StageEnvironment.PASAR_TAKJIL -> drawPasarTakjil(ctx, p, tSec)
            StageEnvironment.MALAM_TAKBIRAN -> drawMalamTakbiran(ctx, p, tSec)
            else -> return false
        }
        return true
    }

    // ---- Shared Authentic Living Props ----

    private fun drawPlasticChair(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        x: Float,
        z: Float,
        color: FloatArray,
        rotYDeg: Float = 0f
    ) {
        ctx.setMaterial(32f, 0.05f, 0f)
        ctx.draw(p.box, x, -3.15f, z, 1.35f, 0.14f, 1.25f, color, rotYDeg = rotYDeg)
        ctx.draw(p.box, x, -2.25f, z - 0.56f, 1.32f, 1.65f, 0.14f, color, rotYDeg = rotYDeg)
        for (lx in floatArrayOf(-0.54f, 0.54f)) {
            for (lz in floatArrayOf(-0.48f, 0.48f)) {
                ctx.draw(p.cylinder, x + lx, -3.82f, z + lz, 0.09f, 1.24f, 0.09f, color)
            }
        }
    }

    private fun drawParkedScooter(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        x: Float,
        z: Float,
        bodyColor: FloatArray,
        yawDeg: Float = 0f
    ) {
        val dir = cos(yawDeg * PI / 180.0).toFloat()
        ctx.setMaterial(52f, 0.45f, 0f)
        // Wheels
        ctx.draw(p.torus, x - 0.95f * dir, -3.72f, z, 0.95f, 0.28f, 0.95f, darkIron, rotXDeg = 90f, rotYDeg = yawDeg)
        ctx.draw(p.torus, x + 0.95f * dir, -3.72f, z, 0.95f, 0.28f, 0.95f, darkIron, rotXDeg = 90f, rotYDeg = yawDeg)
        // Main scooter body & black seat
        ctx.draw(p.box, x, -3.05f, z, 2.35f, 0.85f, 0.82f, bodyColor, rotYDeg = yawDeg)
        ctx.draw(p.box, x - 0.2f * dir, -2.52f, z, 1.45f, 0.28f, 0.68f, darkIron, rotYDeg = yawDeg)
        // Front fairing + handlebar + subtle headlamp
        ctx.draw(p.box, x + 0.88f * dir, -2.25f, z, 0.52f, 1.65f, 0.72f, bodyColor, rotYDeg = yawDeg, rotZDeg = 14f)
        ctx.draw(p.cylinder, x + 0.72f * dir, -1.45f, z, 0.12f, 1.35f, 0.12f, darkIron, rotXDeg = 90f, rotYDeg = yawDeg)
        ctx.draw(p.sphere, x + 1.15f * dir, -1.78f, z, 0.28f, 0.22f, 0.22f, warmBulb, 0.85f)
    }

    private fun drawSpinningFan(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        x: Float,
        y: Float,
        z: Float,
        tSec: Double,
        bladeColor: FloatArray = darkIron,
        radius: Float = 2.6f
    ) {
        ctx.setMaterial(44f, 0.5f, 0f)
        ctx.draw(p.cylinder, x, y + 1.4f, z, 0.12f, 2.8f, 0.12f, darkIron)
        ctx.draw(p.cylinder, x, y, z, 0.68f, 0.36f, 0.68f, bladeColor)
        val spin = (tSec * 210.0) % 360.0
        for (i in 0..2) {
            val ang = (spin + i * 120.0).toFloat()
            val rad = ang * (PI / 180.0)
            val bx = x + (cos(rad) * radius * 0.58f).toFloat()
            val bz = z + (sin(rad) * radius * 0.58f).toFloat()
            ctx.draw(p.box, bx, y - 0.04f, bz, radius, 0.06f, 0.42f, bladeColor, rotYDeg = -ang)
        }
    }

    private fun drawHotSteam(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        x: Float,
        yBase: Float,
        z: Float,
        tSec: Double
    ) {
        for (i in 0..2) {
            val ph = ((tSec * 0.48 + i * 0.33) % 1.0).toFloat()
            val drift = sin(tSec * 1.9 + i * 2.1).toFloat() * 0.24f
            val alpha = ((1f - ph) * 0.48f).coerceIn(0f, 0.5f)
            val sz = 0.24f + ph * 0.42f
            ctx.draw(p.sphere, x + drift, yBase + ph * 1.9f, z, sz, sz, sz, steamCol, alpha)
        }
    }

    private fun drawPassingTraffic(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        roadZ: Float,
        tSec: Double,
        speed: Float = 8.5f
    ) {
        // Distant moving warm headlights (left->right) and red taillights (right->left)
        val xA = (((tSec * speed) % 62.0) - 31.0).toFloat()
        val xB = (31.0 - ((tSec * (speed * 0.78) + 18.0) % 62.0)).toFloat()
        ctx.draw(p.box, xA, -3.55f, roadZ, 2.6f, 0.35f, 0.32f, warmBulb, 0.88f)
        ctx.draw(p.box, xA - 2.2f, -3.55f, roadZ, 1.8f, 0.22f, 0.18f, warmBulb, 0.38f)
        ctx.draw(p.box, xB, -3.55f, roadZ - 1.6f, 2.2f, 0.32f, 0.30f, merah, 0.82f)
        ctx.draw(p.box, xB + 2.0f, -3.55f, roadZ - 1.6f, 1.8f, 0.20f, 0.16f, merah, 0.35f)
    }

    private fun drawBulbsLine(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        x0: Float,
        x1: Float,
        yTop: Float,
        z: Float,
        tSec: Double,
        count: Int,
        bulbColor: FloatArray = warmBulb
    ) {
        for (i in 0 until count) {
            val f = if (count <= 1) 0.5f else i.toFloat() / (count - 1).toFloat()
            val x = x0 + (x1 - x0) * f
            val sag = sin(f * PI).toFloat() * 0.95f
            val flicker = (0.80 + 0.20 * sin(tSec * 2.7 + i * 1.4)).toFloat()
            ctx.draw(p.sphere, x, yTop - sag, z, 0.32f, 0.32f, 0.32f, bulbColor, flicker)
        }
    }

    private fun drawSimpleTree(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        x: Float,
        z: Float,
        scale: Float,
        tSec: Double,
        phase: Double
    ) {
        val sway = (sin(tSec * 1.15 + phase) * 0.18).toFloat()
        ctx.setMaterial(12f, 0.02f, 4f)
        ctx.draw(p.cylinder, x, -4.4f + 2.4f * scale, z, 0.58f * scale, 4.8f * scale, 0.58f * scale, woodDark)
        ctx.draw(p.sphere, x + sway, -4.4f + 5.6f * scale, z, 3.8f * scale, 2.7f * scale, 3.4f * scale, leafDeep)
        ctx.draw(p.sphere, x - 0.9f * scale + sway, -4.4f + 6.7f * scale, z, 2.4f * scale, 2.0f * scale, 2.2f * scale, leafBright)
    }

    private fun drawMerahPutihFlag(ctx: HdDrawContext, p: HdPrimitiveLibrary, x: Float, z: Float, tSec: Double) {
        ctx.draw(p.cylinder, x, -0.4f, z, 0.12f, 8.2f, 0.12f, putih)
        val wave = (sin(tSec * 3.1) * 8.0).toFloat()
        ctx.draw(p.box, x + 1.05f, 3.2f, z, 2.0f, 0.65f, 0.08f, merah, rotYDeg = wave)
        ctx.draw(p.box, x + 1.05f, 2.55f, z, 2.0f, 0.65f, 0.08f, putih, rotYDeg = wave)
    }

    // ---- 18 Authentic Indonesian Lifestyle & Hangout Environments ----

    private fun drawAngkringanMalam(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val backZ = -15.5f
        val glow = (0.85 + 0.15 * sin(tSec * 2.3)).toFloat()
        // Woven lesehan mat beside table
        ctx.setMaterial(10f, 0.02f, 4f)
        ctx.draw(p.box, 0f, -4.33f, 0f, 14.5f, 0.06f, 13.5f, floatArrayOf(0.62f, 0.48f, 0.26f))
        // Iconic wooden angkringan pushcart with blue tarp canopy
        ctx.setMaterial(18f, 0.04f, 1f)
        ctx.draw(p.box, -4.2f, -2.5f, backZ + 2.2f, 9.2f, 3.2f, 2.8f, woodTeak)
        ctx.draw(p.torus, -8.2f, -3.5f, backZ + 2.2f, 1.4f, 0.24f, 1.4f, woodDark, rotXDeg = 90f)
        ctx.draw(p.box, -4.2f, 2.8f, backZ + 1.8f, 11.4f, 0.30f, 6.2f, tarpBlue, rotXDeg = 14f)
        ctx.draw(p.cylinder, -9.2f, -0.4f, backZ + 3.6f, 0.18f, 6.8f, 0.18f, bambooCol)
        ctx.draw(p.cylinder, 0.8f, -0.4f, backZ + 3.6f, 0.18f, 6.8f, 0.18f, bambooCol)
        // Steaming wedang kettle & oil lantern
        ctx.draw(p.cylinder, -2.0f, -0.45f, backZ + 2.4f, 0.9f, 1.25f, 0.9f, floatArrayOf(0.76f, 0.78f, 0.82f))
        drawHotSteam(ctx, p, -2.0f, 0.28f, backZ + 2.4f, tSec)
        ctx.draw(p.sphere, -4.2f, 1.4f, backZ + 3.1f, 0.52f, 0.62f, 0.52f, warmBulb, glow)
        // Parked scooter & plastic stool on right
        drawParkedScooter(ctx, p, 8.8f, -12.8f, merah, 18f)
        drawPlasticChair(ctx, p, 3.6f, -11.8f, chairRed, 15f)
        drawBulbsLine(ctx, p, -10.5f, 10.5f, 5.1f, -11.8f, tSec, 9)
        drawPassingTraffic(ctx, p, -21.5f, tSec, 9.2f)
    }

    private fun drawCafeIndustrial(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val backZ = -16.2f
        // Raw concrete wall & black steel H-beams
        ctx.setMaterial(16f, 0.08f, 2f)
        ctx.draw(p.box, 0f, 1.5f, backZ, 34f, 12.2f, 0.55f, concrete)
        ctx.setMaterial(44f, 0.52f, 3f)
        for (bx in floatArrayOf(-12f, -4f, 4f, 12f)) {
            ctx.draw(p.box, bx, 1.5f, backZ + 0.42f, 0.52f, 12.2f, 0.52f, darkIron)
        }
        ctx.draw(p.box, 0f, 6.4f, -13.0f, 34f, 0.45f, 0.45f, darkIron)
        // Minimalist coffee bar + glowing menu lightbox
        ctx.draw(p.box, 0f, -2.7f, backZ + 2.6f, 18.5f, 3.2f, 2.2f, woodDark)
        ctx.draw(p.box, 0f, -1.0f, backZ + 2.6f, 19.0f, 0.24f, 2.5f, concrete)
        ctx.draw(p.box, 0f, 2.8f, backZ + 0.36f, 10.5f, 2.2f, 0.16f, darkIron)
        ctx.draw(p.box, 0f, 2.8f, backZ + 0.46f, 9.6f, 1.55f, 0.06f, warmBulb, 0.78f)
        // Spinning industrial ceiling fan & Edison pendant lamps
        drawSpinningFan(ctx, p, 0f, 5.2f, -10.5f, tSec, darkIron, 3.1f)
        drawBulbsLine(ctx, p, -10f, 10f, 4.4f, -13.2f, tSec, 7)
        drawHotSteam(ctx, p, -3.6f, -0.35f, backZ + 2.6f, tSec)
    }

    private fun drawTerasRumah(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val backZ = -15.8f
        // Pastel green Indonesian house wall & louvred window (jendela krepyak)
        ctx.setMaterial(14f, 0.04f, 2f)
        ctx.draw(p.box, 0f, 1.4f, backZ, 30f, 11.4f, 0.55f, floatArrayOf(0.76f, 0.84f, 0.74f))
        ctx.draw(p.box, -6.2f, 1.0f, backZ + 0.35f, 4.8f, 4.4f, 0.18f, woodTeak)
        ctx.draw(p.box, 0f, -0.8f, backZ + 0.36f, 3.6f, 6.8f, 0.24f, woodDark)
        // Slanted terracotta porch roof
        ctx.draw(p.box, 0f, 5.8f, -12.8f, 28f, 0.42f, 6.8f, tileRoof, rotXDeg = 12f)
        // Classic colorful monoblock plastic chairs!
        drawPlasticChair(ctx, p, -6.4f, -11.4f, chairRed, 24f)
        drawPlasticChair(ctx, p, 6.4f, -11.4f, chairBlue, -22f)
        drawPlasticChair(ctx, p, 10.2f, -10.2f, chairGreen, -38f)
        // Parked matic scooter in front yard & potted plants
        drawParkedScooter(ctx, p, -10.5f, -10.5f, floatArrayOf(0.18f, 0.20f, 0.24f), 28f)
        drawSimpleTree(ctx, p, 13.5f, -12.8f, 0.85f, tSec, 0.5)
        val glow = (0.86 + 0.14 * sin(tSec * 1.9)).toFloat()
        ctx.draw(p.sphere, 0f, 4.2f, -11.8f, 0.58f, 0.58f, 0.58f, warmBulb, glow)
    }

    private fun drawGazeboSawah(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        // Expansive lush rice paddy strips with subtle wind shimmer
        ctx.setMaterial(10f, 0.02f, 4f)
        ctx.draw(p.box, 0f, -4.34f, -20.5f, 70f, 0.10f, 26f, riceGreen)
        for (row in 0..4) {
            val z = -13.0f - row * 3.8f
            ctx.draw(p.box, 0f, -4.22f, z, 62f, 0.22f, 0.55f, floatArrayOf(0.38f, 0.30f, 0.18f))
        }
        // Bamboo saung pillars & thatched pyramid roof
        for (px in floatArrayOf(-10.5f, 10.5f)) {
            for (pz in floatArrayOf(-10.8f, -15.6f)) {
                ctx.draw(p.cylinder, px, 0.2f, pz, 0.42f, 9.2f, 0.42f, bambooCol)
            }
        }
        ctx.draw(p.cone, 0f, 6.8f, -13.2f, 17f, 4.6f, 9.2f, floatArrayOf(0.46f, 0.32f, 0.16f))
        val glow = (0.84 + 0.16 * sin(tSec * 2.0)).toFloat()
        ctx.draw(p.sphere, 0f, 3.8f, -13.2f, 0.54f, 0.54f, 0.54f, warmBulb, glow)
        // Distant misty mountain ridges
        ctx.draw(p.cone, -16f, 2.8f, -34f, 24f, 15f, 14f, floatArrayOf(0.22f, 0.36f, 0.32f))
        ctx.draw(p.cone, 14f, 3.4f, -35f, 28f, 17f, 16f, floatArrayOf(0.18f, 0.32f, 0.30f))
        drawSimpleTree(ctx, p, -14.8f, -11.5f, 0.9f, tSec, 1.1)
    }

    private fun drawFoodCourtMalam(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val backZ = -16.0f
        val awnings = arrayOf(merah, tarpOrange, tarpBlue, chairGreen)
        ctx.setMaterial(24f, 0.12f, 2f)
        for (i in 0..3) {
            val sx = -12.0f + i * 8.0f
            ctx.draw(p.box, sx, -1.6f, backZ, 6.8f, 5.4f, 2.6f, creamWall)
            ctx.draw(p.box, sx, 1.6f, backZ + 1.8f, 7.2f, 0.45f, 3.4f, awnings[i], rotXDeg = 16f)
            // Glowing menu header above each food booth
            val pulse = (0.82 + 0.18 * sin(tSec * 2.0 + i)).toFloat()
            ctx.draw(p.box, sx, 2.8f, backZ + 1.35f, 5.6f, 1.25f, 0.18f, warmBulb, pulse)
        }
        drawBulbsLine(ctx, p, -15f, 15f, 5.6f, -11.2f, tSec, 13)
        drawPlasticChair(ctx, p, -9.5f, -10.8f, chairRed, 10f)
        drawPlasticChair(ctx, p, 9.5f, -10.8f, chairGreen, -14f)
        drawSpinningFan(ctx, p, 0f, 5.8f, -12.0f, tSec, putih, 2.4f)
    }

    private fun drawBasecampKomunitas(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val backZ = -15.8f
        ctx.setMaterial(14f, 0.05f, 1f)
        ctx.draw(p.box, 0f, 1.2f, backZ, 30f, 11.4f, 0.5f, floatArrayOf(0.24f, 0.28f, 0.34f))
        // Warm wooden shelf & community schedule board + helmets
        ctx.draw(p.box, -6.2f, 0.8f, backZ + 0.35f, 7.0f, 3.8f, 0.18f, woodTeak)
        ctx.draw(p.box, -6.2f, 0.8f, backZ + 0.48f, 6.2f, 3.0f, 0.08f, creamWall)
        ctx.draw(p.box, 6.8f, -0.4f, backZ + 0.9f, 6.8f, 0.26f, 1.4f, woodTeak)
        for (i in 0..2) {
            val hCol = if (i == 0) merah else if (i == 1) chairBlue else putih
            ctx.draw(p.sphere, 4.6f + i * 2.2f, 0.25f, backZ + 0.9f, 0.85f, 0.78f, 0.85f, hCol)
        }
        // Cozy floor sofa & spinning ceiling fan
        ctx.draw(p.box, 0f, -3.2f, backZ + 2.4f, 7.8f, 1.8f, 2.4f, floatArrayOf(0.32f, 0.22f, 0.20f))
        drawSpinningFan(ctx, p, 4.0f, 4.9f, -11.5f, tSec, darkIron, 2.3f)
        drawBulbsLine(ctx, p, -12f, 12f, 4.4f, -13.2f, tSec, 9, floatArrayOf(1.0f, 0.78f, 0.42f))
        drawParkedScooter(ctx, p, -11.2f, -11.5f, chairBlue, 22f)
    }

    private fun drawJalanKampung(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        // Warm neighborhood asphalt lane + tiled houses
        ctx.setMaterial(12f, 0.04f, 2f)
        ctx.draw(p.box, 0f, -4.34f, -18.5f, 68f, 0.08f, 9.0f, asphalt)
        for (i in -2..2) {
            val hx = i * 9.5f
            ctx.draw(p.box, hx, -1.2f, -24.5f, 6.8f, 5.4f, 5.2f, if (i % 2 == 0) creamWall else floatArrayOf(0.84f, 0.90f, 0.80f))
            ctx.draw(p.cone, hx, 2.6f, -24.5f, 8.2f, 3.0f, 6.6f, tileRoof)
            ctx.draw(p.box, hx, -1.0f, -21.8f, 1.6f, 1.8f, 0.14f, warmBulb, 0.72f)
        }
        // Electric utility poles along roadside
        for (px in floatArrayOf(-12.5f, 12.5f)) {
            ctx.draw(p.cylinder, px, 1.4f, -14.2f, 0.24f, 12.0f, 0.24f, concrete)
            ctx.draw(p.box, px, 6.2f, -14.2f, 3.2f, 0.20f, 0.20f, darkIron)
        }
        drawSimpleTree(ctx, p, -15.5f, -12.0f, 1.05f, tSec, 0.4)
        drawSimpleTree(ctx, p, 15.5f, -12.0f, 0.95f, tSec, 1.7)
        drawParkedScooter(ctx, p, 7.6f, -12.6f, chairRed, 10f)
        drawPassingTraffic(ctx, p, -18.0f, tSec, 7.4f)
    }

    private fun drawGangKampung(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        // Intimate narrow alley walls painted warm pastel tones
        ctx.setMaterial(12f, 0.03f, 2f)
        ctx.draw(p.box, -12.2f, 0.6f, -10.0f, 1.4f, 9.6f, 28f, floatArrayOf(0.86f, 0.80f, 0.68f))
        ctx.draw(p.box, 12.2f, 0.6f, -10.0f, 1.4f, 9.6f, 28f, floatArrayOf(0.72f, 0.84f, 0.76f))
        ctx.draw(p.box, 0f, 0.6f, -22.5f, 26f, 9.6f, 1.4f, creamWall)
        // Row of colorful potted plants along alley walls
        for (i in 0..3) {
            val pz = -17.0f + i * 3.8f
            ctx.draw(p.cylinder, -10.6f, -3.6f, pz, 0.65f, 1.2f, 0.65f, tileRoof)
            ctx.draw(p.sphere, -10.6f, -2.6f, pz, 0.88f, 0.95f, 0.88f, leafBright)
            ctx.draw(p.cylinder, 10.6f, -3.6f, pz, 0.65f, 1.2f, 0.65f, tileRoof)
            ctx.draw(p.sphere, 10.6f, -2.6f, pz, 0.88f, 0.95f, 0.88f, leafDeep)
        }
        drawBulbsLine(ctx, p, -11.4f, 11.4f, 4.8f, -13.5f, tSec, 7)
        drawPlasticChair(ctx, p, -8.2f, -12.2f, chairBlue, 45f)
        drawParkedScooter(ctx, p, 8.2f, -14.2f, darkIron, 80f)
    }

    private fun drawSawahPagi(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        ctx.setMaterial(10f, 0.02f, 4f)
        ctx.draw(p.box, 0f, -4.34f, -22f, 74f, 0.12f, 30f, riceGreen)
        // Stepped morning rice terraces
        for (tier in 0..3) {
            ctx.draw(p.box, 0f, -4.1f + tier * 0.65f, -16f - tier * 5.2f, 66f, 0.55f, 1.0f, floatArrayOf(0.32f, 0.52f, 0.22f))
        }
        // Small wooden farmer hut (gubuk) on right edge
        ctx.draw(p.box, 10.5f, -2.4f, -18.0f, 4.2f, 3.2f, 3.4f, bambooCol)
        ctx.draw(p.cone, 10.5f, 0.4f, -18.0f, 5.4f, 2.4f, 4.6f, woodDark)
        // Rising golden morning sun & distant green hills
        ctx.draw(p.sphere, -8f, 6.2f, -36f, 8.2f, 8.2f, 1.5f, floatArrayOf(1.0f, 0.90f, 0.58f), 0.92f)
        ctx.draw(p.cone, -16f, 2.2f, -32f, 28f, 14f, 14f, floatArrayOf(0.24f, 0.44f, 0.34f))
        ctx.draw(p.cone, 18f, 2.8f, -34f, 30f, 16f, 16f, floatArrayOf(0.20f, 0.38f, 0.30f))
        drawSimpleTree(ctx, p, -13.5f, -12.5f, 1.0f, tSec, 0.2)
    }

    private fun drawJembatanDesa(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        // Shimmering village river beneath the bridge
        ctx.setMaterial(56f, 0.38f, 0f)
        ctx.draw(p.box, 0f, -4.38f, -18.0f, 70f, 0.10f, 14f, floatArrayOf(0.14f, 0.48f, 0.62f))
        val ripple = (sin(tSec * 2.0) * 1.4).toFloat()
        ctx.draw(p.box, ripple, -4.32f, -16.5f, 14f, 0.05f, 0.55f, floatArrayOf(0.82f, 0.94f, 1.0f), 0.52f)
        // Wooden plank bridge walkway & bamboo railings
        ctx.setMaterial(18f, 0.04f, 1f)
        ctx.draw(p.box, 0f, -3.55f, -12.6f, 28f, 0.35f, 4.2f, woodTeak)
        for (px in floatArrayOf(-12f, -6f, 0f, 6f, 12f)) {
            ctx.draw(p.cylinder, px, -2.0f, -14.5f, 0.24f, 3.2f, 0.24f, bambooCol)
        }
        ctx.draw(p.box, 0f, -0.8f, -14.5f, 26f, 0.18f, 0.18f, bambooCol)
        drawSimpleTree(ctx, p, -14.5f, -18.0f, 1.1f, tSec, 0.8)
        drawSimpleTree(ctx, p, 14.5f, -18.0f, 1.1f, tSec, 1.9)
    }

    private fun drawBalaiDesa(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val backZ = -16.5f
        ctx.setMaterial(16f, 0.06f, 2f)
        // Open community hall pillars & tiled roof
        for (px in floatArrayOf(-11.5f, -5.0f, 5.0f, 11.5f)) {
            ctx.draw(p.cylinder, px, 0.8f, backZ, 0.52f, 10.4f, 0.52f, putih)
        }
        ctx.draw(p.cone, 0f, 7.6f, backZ, 20f, 4.8f, 9.6f, tileRoof)
        // Community notice board + Indonesian Merah Putih flagpole
        ctx.draw(p.box, -7.8f, -1.2f, backZ + 2.2f, 4.2f, 2.8f, 0.22f, woodDark)
        ctx.draw(p.box, -7.8f, -1.2f, backZ + 2.36f, 3.6f, 2.2f, 0.08f, creamWall)
        drawMerahPutihFlag(ctx, p, 9.8f, -12.8f, tSec)
        drawPlasticChair(ctx, p, 0f, -12.4f, chairBlue, 0f)
        drawSpinningFan(ctx, p, 0f, 5.2f, -13.5f, tSec, putih, 2.8f)
    }

    private fun drawMalangMalam(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        // Cool highland boulevard at night with classic shophouses & lit trees
        ctx.setMaterial(24f, 0.14f, 2f)
        ctx.draw(p.box, 0f, -4.34f, -17.5f, 70f, 0.08f, 7.5f, asphalt)
        for (i in -2..2) {
            val sx = i * 9.0f
            ctx.draw(p.box, sx, 0.2f, -24.0f, 7.6f, 8.8f, 4.2f, floatArrayOf(0.24f, 0.26f, 0.30f))
            val pulse = (0.76 + 0.24 * sin(tSec * 1.4 + i)).toFloat()
            ctx.draw(p.box, sx, -1.4f, -21.8f, 5.8f, 2.2f, 0.12f, warmBulb, pulse * 0.72f)
        }
        // Iconic fairy-lit boulevard trees
        for (tx in floatArrayOf(-12.5f, 0f, 12.5f)) {
            drawSimpleTree(ctx, p, tx, -13.8f, 1.0f, tSec, tx * 0.2)
            drawBulbsLine(ctx, p, tx - 2.2f, tx + 2.2f, 1.8f, -13.0f, tSec, 5, warmBulb)
        }
        drawPassingTraffic(ctx, p, -16.8f, tSec, 11.0f)
        drawParkedScooter(ctx, p, -7.8f, -12.6f, chairBlue, 12f)
    }

    private fun drawAlunAlunKota(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val glow = (0.85 + 0.15 * sin(tSec * 1.8)).toFloat()
        ctx.setMaterial(14f, 0.05f, 4f)
        ctx.draw(p.disc, 0f, -4.32f, 0f, 11.2f, 0.06f, 11.2f, floatArrayOf(0.56f, 0.56f, 0.54f))
        // Iconic glowing plaza globe streetlamps
        for (lx in floatArrayOf(-11.5f, -5.8f, 5.8f, 11.5f)) {
            ctx.draw(p.cylinder, lx, -0.4f, -13.8f, 0.22f, 7.6f, 0.22f, darkIron)
            ctx.draw(p.sphere, lx, 3.6f, -13.8f, 0.85f, 0.85f, 0.85f, warmBulb, glow)
        }
        // Simple distant city clock/monument tower
        ctx.draw(p.box, 0f, 2.2f, -25.0f, 3.2f, 13.0f, 3.2f, creamWall)
        ctx.draw(p.sphere, 0f, 5.6f, -23.3f, 1.1f, 1.1f, 0.18f, warmBulb, glow)
        ctx.draw(p.cone, 0f, 10.2f, -25.0f, 4.0f, 3.2f, 4.0f, tileRoof)
        drawSimpleTree(ctx, p, -15.5f, -12.5f, 1.1f, tSec, 0.5)
        drawSimpleTree(ctx, p, 15.5f, -12.5f, 1.1f, tSec, 1.5)
    }

    private fun drawPasarMalam(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val colors = arrayOf(merah, tarpBlue, tarpOrange, chairGreen)
        ctx.setMaterial(28f, 0.16f, 0f)
        // Festive colorful tents framing the market lane
        for (i in 0..3) {
            val tx = -12.0f + i * 8.0f
            ctx.draw(p.box, tx, -2.1f, -15.2f, 5.8f, 3.6f, 3.4f, creamWall)
            ctx.draw(p.cone, tx, 0.9f, -15.2f, 6.8f, 2.6f, 4.6f, colors[i])
        }
        // Rotating glowing Ferris wheel silhouette in background!
        val wheelZ = -26.5f
        val wheelY = 5.4f
        val wheelR = 7.4f
        ctx.draw(p.torus, 0f, wheelY, wheelZ, wheelR * 2f, 0.24f, wheelR * 2f, warmBulb, 0.85f, rotXDeg = 90f)
        for (k in 0 until 8) {
            val a = tSec * 0.45 + k * (PI / 4.0)
            val gx = (cos(a) * wheelR).toFloat()
            val gy = wheelY + (sin(a) * wheelR).toFloat()
            ctx.draw(p.sphere, gx, gy, wheelZ, 0.72f, 0.72f, 0.72f, colors[k % colors.size], 0.92f)
        }
        drawBulbsLine(ctx, p, -14.5f, 14.5f, 5.2f, -11.5f, tSec, 13, warmBulb)
    }

    private fun drawPasarTradisional(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val backZ = -15.6f
        val crates = arrayOf(chairGreen, tarpOrange, merah, goldWarm)
        ctx.setMaterial(14f, 0.04f, 2f)
        // Corrugated tin roof & wooden vendor stalls
        ctx.draw(p.box, 0f, 5.6f, -13.2f, 32f, 0.35f, 8.2f, concrete, rotXDeg = 8f)
        for (i in 0..3) {
            val sx = -11.0f + i * 7.3f
            ctx.draw(p.box, sx, -2.8f, backZ, 5.8f, 2.6f, 2.4f, woodTeak)
            ctx.draw(p.box, sx, 1.4f, backZ + 0.5f, 6.2f, 0.25f, 3.2f, if (i % 2 == 0) tarpBlue else tarpOrange, rotXDeg = 14f)
            // Fresh produce crates
            ctx.draw(p.box, sx - 1.2f, -1.2f, backZ, 1.4f, 0.8f, 1.2f, crates[i % crates.size])
            ctx.draw(p.box, sx + 1.2f, -1.2f, backZ, 1.4f, 0.8f, 1.2f, crates[(i + 1) % crates.size])
        }
        val glow = (0.86 + 0.14 * sin(tSec * 3.0)).toFloat()
        ctx.draw(p.box, 0f, 4.4f, -12.5f, 16f, 0.20f, 0.20f, neonWhite, glow)
    }

    private fun drawStasiunKereta(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        ctx.setMaterial(64f, 0.55f, 3f)
        // Steel station canopy & structural pillars
        ctx.draw(p.box, 0f, 5.8f, -13.5f, 36f, 0.45f, 7.6f, floatArrayOf(0.20f, 0.24f, 0.30f))
        for (px in floatArrayOf(-12f, -4f, 4f, 12f)) {
            ctx.draw(p.cylinder, px, 0.8f, -13.5f, 0.38f, 10.2f, 0.38f, floatArrayOf(0.32f, 0.36f, 0.42f))
        }
        // Platform yellow safety stripe & overhead LED schedule board
        ctx.draw(p.box, 0f, -4.32f, -12.2f, 46f, 0.06f, 0.55f, goldWarm)
        ctx.draw(p.box, 0f, 3.8f, -12.5f, 6.2f, 1.25f, 0.24f, darkIron)
        ctx.draw(p.box, 0f, 3.8f, -12.34f, 5.4f, 0.65f, 0.06f, floatArrayOf(0.24f, 0.92f, 0.64f), 0.88f)
        // Passing commuter train silhouette in background
        val trainX = (((tSec * 9.5) % 88.0) - 44.0).toFloat()
        ctx.draw(p.box, trainX, -1.6f, -19.2f, 24f, 4.2f, 2.8f, putih)
        ctx.draw(p.box, trainX, -1.4f, -17.75f, 22f, 0.55f, 0.08f, tarpOrange)
        ctx.draw(p.box, trainX, -0.4f, -17.75f, 20f, 1.1f, 0.08f, warmBulb, 0.78f)
    }

    private fun drawPasarTakjil(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val glow = (0.86 + 0.14 * sin(tSec * 1.9)).toFloat()
        ctx.setMaterial(18f, 0.08f, 0f)
        // Ramadan green & gold crescent archway behind table
        ctx.draw(p.cylinder, -7.2f, 0.6f, -14.8f, 0.52f, 9.6f, 0.52f, chairGreen)
        ctx.draw(p.cylinder, 7.2f, 0.6f, -14.8f, 0.52f, 9.6f, 0.52f, chairGreen)
        ctx.draw(p.box, 0f, 5.4f, -14.8f, 16.0f, 1.1f, 0.6f, goldWarm)
        ctx.draw(p.torus, 0f, 7.4f, -14.8f, 2.4f, 0.22f, 2.4f, goldWarm, glow, rotXDeg = 90f)
        // Bright afternoon takjil snack booths
        for (i in 0..3) {
            val sx = -12.0f + i * 8.0f
            ctx.draw(p.box, sx, -2.2f, -17.6f, 5.8f, 3.6f, 2.8f, creamWall)
            ctx.draw(p.cone, sx, 0.8f, -17.6f, 6.8f, 2.4f, 4.0f, if (i % 2 == 0) chairGreen else goldWarm)
        }
        drawBulbsLine(ctx, p, -14f, 14f, 4.6f, -11.8f, tSec, 11, warmBulb)
        drawParkedScooter(ctx, p, -11.0f, -12.4f, chairGreen, 16f)
    }

    private fun drawMalamTakbiran(ctx: HdDrawContext, p: HdPrimitiveLibrary, tSec: Double) {
        val flicker = (0.78 + 0.22 * sin(tSec * 6.5)).toFloat()
        ctx.setMaterial(18f, 0.08f, 0f)
        // Peaceful Eid eve neighborhood with glowing green-gold ketupat arch
        ctx.draw(p.cylinder, -8.0f, 0.6f, -14.8f, 0.48f, 9.8f, 0.48f, bambooCol)
        ctx.draw(p.cylinder, 8.0f, 0.6f, -14.8f, 0.48f, 9.8f, 0.48f, bambooCol)
        ctx.draw(p.box, 0f, 5.5f, -14.8f, 17.5f, 0.85f, 0.5f, chairGreen)
        // Hanging diamond ketupat ornaments glowing gently
        for (kx in floatArrayOf(-5.0f, -2.5f, 0f, 2.5f, 5.0f)) {
            ctx.draw(p.box, kx, 4.2f, -14.8f, 0.92f, 0.92f, 0.35f, if (kx == 0f) goldWarm else chairGreen, 0.92f, rotZDeg = 45f)
        }
        // Traditional warm bamboo torches (obor) lining the quiet lane
        for (tx in floatArrayOf(-12.5f, -9.8f, 9.8f, 12.5f)) {
            ctx.draw(p.cylinder, tx, -2.6f, -12.2f, 0.24f, 3.6f, 0.24f, bambooCol)
            ctx.draw(p.sphere, tx, -0.55f, -12.2f, 0.46f, 0.72f, 0.46f, floatArrayOf(1.0f, 0.58f, 0.14f), flicker)
        }
        // Floating sky lanterns rising gently in the clear night sky
        for (i in 0..4) {
            val ph = ((tSec * 0.12 + i * 0.2) % 1.0).toFloat()
            val lx = -12f + i * 6.0f + sin(tSec * 0.8 + i).toFloat() * 0.8f
            val ly = 2.0f + ph * 9.5f
            ctx.draw(p.sphere, lx, ly, -26.0f, 0.55f, 0.72f, 0.55f, warmBulb, 0.82f)
        }
    }
}
