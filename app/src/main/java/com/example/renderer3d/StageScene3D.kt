package com.example.renderer3d

import com.example.core.model.CharacterAccessory
import com.example.core.model.CharacterEmote
import com.example.core.model.CharacterGender
import com.example.core.model.CommanderArchetype
import com.example.core.model.CrowdMode
import com.example.core.model.GameState
import com.example.core.model.HairStyle
import com.example.core.model.PieceColor
import com.example.core.model.PlayerSettings
import com.example.core.model.RobotDesignFamily
import com.example.renderer2d.CommanderStyle
import com.example.renderer2d.RobotStyle
import com.example.renderer2d.TableStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Modular HD 3D Tournament Stage Renderer:
 * - Realistic table & editable tournament props (clock, lamp, coffee, trophy, bonsai, books, banner)
 * - HD smooth articulated seated AI Robot & Commander with 8 expressive emotes (coffee steam, stylized smoke rings, tea, wave, celebrate, etc.)
 * - Tournament & Anomaly spectators cheering around the arena + confetti on checkmate
 */
internal object StageScene3D {

    private val clockFaceColor = floatArrayOf(0.95f, 0.93f, 0.88f)
    private val clockHandColor = floatArrayOf(0.14f, 0.14f, 0.16f)
    private val cupColor = floatArrayOf(0.92f, 0.89f, 0.84f)
    private val teaCupColor = floatArrayOf(0.76f, 0.89f, 0.82f)
    private val coffeeColor = floatArrayOf(0.18f, 0.11f, 0.06f)
    private val teaColor = floatArrayOf(0.42f, 0.56f, 0.24f)
    private val trayFeltColor = floatArrayOf(0.10f, 0.18f, 0.14f)
    private val visorDarkColor = floatArrayOf(0.05f, 0.07f, 0.10f)
    private val activeLampColor = floatArrayOf(0.24f, 0.92f, 0.58f)
    private val thinkLampColor = floatArrayOf(0.98f, 0.72f, 0.18f)
    private val warmShadeColor = floatArrayOf(0.98f, 0.84f, 0.54f)
    private val goldTrophyColor = floatArrayOf(0.96f, 0.78f, 0.28f)
    private val brassColor = floatArrayOf(0.84f, 0.68f, 0.34f)
    private val potColor = floatArrayOf(0.70f, 0.44f, 0.34f)
    private val leafDarkColor = floatArrayOf(0.14f, 0.42f, 0.22f)
    private val leafLightColor = floatArrayOf(0.22f, 0.58f, 0.30f)
    private val bookRedColor = floatArrayOf(0.56f, 0.16f, 0.18f)
    private val bookBlueColor = floatArrayOf(0.14f, 0.28f, 0.48f)
    private val bookGreenColor = floatArrayOf(0.16f, 0.38f, 0.28f)
    private val pageColor = floatArrayOf(0.94f, 0.91f, 0.85f)
    private val smokeColor = floatArrayOf(0.88f, 0.90f, 0.94f)
    private val steamColor = floatArrayOf(0.96f, 0.97f, 0.99f)
    private val cigarBodyColor = floatArrayOf(0.42f, 0.24f, 0.12f)
    private val emberColor = floatArrayOf(1.0f, 0.38f, 0.08f)
    private val bannerDarkColor = floatArrayOf(0.08f, 0.11f, 0.17f)
    private val chromeColor = floatArrayOf(0.78f, 0.82f, 0.88f)
    private val scratch = FloatArray(3)

    private val anomalyColors = arrayOf(
        floatArrayOf(0.18f, 0.82f, 0.98f),
        floatArrayOf(0.96f, 0.34f, 0.68f),
        floatArrayOf(0.68f, 0.40f, 0.98f),
        floatArrayOf(0.28f, 0.94f, 0.62f),
        floatArrayOf(0.98f, 0.68f, 0.20f),
        floatArrayOf(0.96f, 0.28f, 0.34f)
    )

    private val classicColors = arrayOf(
        floatArrayOf(0.20f, 0.24f, 0.32f),
        floatArrayOf(0.28f, 0.22f, 0.26f),
        floatArrayOf(0.18f, 0.28f, 0.26f),
        floatArrayOf(0.32f, 0.26f, 0.20f)
    )

    private fun mix(a: FloatArray, b: FloatArray, t: Float): FloatArray {
        val c = t.coerceIn(0f, 1f)
        scratch[0] = a[0] * (1f - c) + b[0] * c
        scratch[1] = a[1] * (1f - c) + b[1] * c
        scratch[2] = a[2] * (1f - c) + b[2] * c
        return scratch
    }

    fun drawTableAndProps(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        bw: Float,
        bh: Float,
        halfW: Float,
        halfH: Float,
        tStyle: TableStyle,
        settings: PlayerSettings,
        gs: GameState,
        isAiThinking: Boolean,
        nowNs: Long
    ) {
        val tSec = nowNs * 1.0e-9
        val tableW = bw + 6.4f
        val tableD = bh + 5.6f

        // Optional tournament glowing stage ring/arch (floor itself is rendered by StageEnvironments3D)
        if (settings.decorBanner && settings.stageEnvironment == com.example.core.model.StageEnvironment.TOURNAMENT) {
            ctx.setMaterial(18f, 0.18f, 0f)
            ctx.draw(p.ring, 0f, -4.29f, 0f, 10.9f, 0.06f, 10.9f, tStyle.glTrimRgb, 0.78f)
            val archZ = -halfH - 8.6f
            ctx.setMaterial(56f, 0.6f, 0f)
            ctx.draw(p.cylinder, -6.2f, 0.2f, archZ, 0.65f, 9.2f, 0.65f, bannerDarkColor)
            ctx.draw(p.cylinder, 6.2f, 0.2f, archZ, 0.65f, 9.2f, 0.65f, bannerDarkColor)
            ctx.draw(p.box, 0f, 4.4f, archZ, 13.2f, 1.35f, 0.6f, bannerDarkColor)
            val pulse = (0.72 + 0.28 * sin(tSec * 2.5)).toFloat()
            ctx.draw(p.box, 0f, 4.4f, archZ + 0.34f, 11.4f, 0.24f, 0.08f, tStyle.glTrimRgb, pulse)
            ctx.draw(p.box, -6.2f, 0.2f, archZ + 0.34f, 0.14f, 8.2f, 0.08f, tStyle.glTrimRgb, pulse)
            ctx.draw(p.box, 6.2f, 0.2f, archZ + 0.34f, 0.14f, 8.2f, 0.08f, tStyle.glTrimRgb, pulse)
        } else if (settings.decorBanner) {
            // Subtle glowing carpet accent ring in other venues
            ctx.setMaterial(24f, 0.22f, 0f)
            ctx.draw(p.ring, 0f, -4.30f, 0f, 9.8f, 0.04f, 9.8f, tStyle.glTrimRgb, 0.55f)
        }

        // Tabletop slab
        ctx.setMaterial(tStyle.glShininess, if (tStyle.glTextureMode == 2f) 0.38f else 0.08f, tStyle.glTextureMode)
        ctx.draw(p.box, 0f, -0.60f, 0f, tableW, 0.34f, tableD, tStyle.glTopRgb)

        // Brass perimeter trim
        ctx.setMaterial(84f, 0.8f, 0f)
        ctx.draw(p.box, 0f, -0.46f, tableD / 2f - 0.09f, tableW, 0.08f, 0.18f, tStyle.glTrimRgb)
        ctx.draw(p.box, 0f, -0.46f, -tableD / 2f + 0.09f, tableW, 0.08f, 0.18f, tStyle.glTrimRgb)
        ctx.draw(p.box, tableW / 2f - 0.09f, -0.46f, 0f, 0.18f, 0.08f, tableD, tStyle.glTrimRgb)
        ctx.draw(p.box, -tableW / 2f + 0.09f, -0.46f, 0f, 0.18f, 0.08f, tableD, tStyle.glTrimRgb)

        // Apron skirt
        ctx.setMaterial(26f, 0.12f, 0f)
        ctx.draw(p.box, 0f, -1.02f, 0f, tableW - 1.2f, 0.50f, tableD - 1.2f, tStyle.glLegRgb)

        if (tStyle.isPedestal) {
            ctx.draw(p.cylinder, 0f, -2.65f, 0f, 1.85f, 3.0f, 1.85f, tStyle.glLegRgb)
            ctx.draw(p.disc, 0f, -4.16f, 0f, 3.2f, 0.34f, 3.2f, tStyle.glLegRgb)
            ctx.draw(p.torus, 0f, -3.98f, 0f, 5.2f, 0.35f, 5.2f, tStyle.glTrimRgb, 0.9f)
        } else {
            val lx = tableW / 2f - 1.0f
            val lz = tableD / 2f - 1.0f
            ctx.draw(p.cylinder, -lx, -2.70f, -lz, 0.48f, 3.30f, 0.48f, tStyle.glLegRgb)
            ctx.draw(p.cylinder, lx, -2.70f, -lz, 0.48f, 3.30f, 0.48f, tStyle.glLegRgb)
            ctx.draw(p.cylinder, -lx, -2.70f, lz, 0.48f, 3.30f, 0.48f, tStyle.glLegRgb)
            ctx.draw(p.cylinder, lx, -2.70f, lz, 0.48f, 3.30f, 0.48f, tStyle.glLegRgb)
        }

        // Editable Prop 1: Dual Chess Clock
        if (settings.decorClock) {
            val clockX = halfW + 1.85f
            ctx.setMaterial(8f, 0f, 0f)
            ctx.draw(p.disc, clockX, -0.422f, 0f, 0.56f, 0.01f, 1.18f, visorDarkColor, 0.36f)
            ctx.setMaterial(44f, 0.2f, 0f)
            ctx.draw(p.box, clockX, -0.17f, 0f, 0.88f, 0.54f, 2.08f, tStyle.glClockRgb)
            ctx.draw(p.cylinder, clockX - 0.45f, -0.15f, -0.50f, 0.42f, 0.05f, 0.42f, clockFaceColor, rotZDeg = 90f)
            ctx.draw(p.cylinder, clockX - 0.45f, -0.15f, 0.50f, 0.42f, 0.05f, 0.42f, clockFaceColor, rotZDeg = 90f)
            ctx.draw(p.box, clockX - 0.48f, -0.12f, -0.50f, 0.02f, 0.16f, 0.04f, clockHandColor)
            ctx.draw(p.box, clockX - 0.48f, -0.12f, 0.50f, 0.02f, 0.16f, 0.04f, clockHandColor)
            ctx.setMaterial(86f, 0.85f, 0f)
            ctx.draw(p.cylinder, clockX, 0.15f, -0.50f, 0.30f, 0.12f, 0.30f, tStyle.glTrimRgb)
            ctx.draw(p.cylinder, clockX, 0.15f, 0.50f, 0.30f, 0.12f, 0.30f, tStyle.glTrimRgb)
            val lampZ = if (gs.sideToMove == PieceColor.WHITE) 0.50f else -0.50f
            val blink = 0.72f + 0.28f * sin(tSec * 5.0).toFloat()
            ctx.draw(p.sphere, clockX - 0.36f, 0.14f, lampZ, 0.14f, 0.14f, 0.14f, if (isAiThinking) thinkLampColor else activeLampColor, blink)
        }

        // Editable Prop 2: Captured-piece recessed felt tray
        if (settings.decorTray) {
            val trayX = -halfW - 1.85f
            ctx.setMaterial(32f, 0.35f, 0f)
            ctx.draw(p.box, trayX, -0.39f, 0f, 1.38f, 0.09f, bh - 0.8f, tStyle.glTrimRgb)
            ctx.setMaterial(12f, 0f, 0f)
            ctx.draw(p.box, trayX, -0.36f, 0f, 1.18f, 0.06f, bh - 1.0f, trayFeltColor)
            val whiteCap = gs.capturedByWhite.size.coerceAtMost(8)
            val blackCap = gs.capturedByBlack.size.coerceAtMost(8)
            ctx.setMaterial(58f, 0.25f, 0f)
            for (i in 0 until whiteCap) {
                val cz = -((bh - 1.6f) / 2f) + (i * 0.44f)
                ctx.draw(p.sphere, trayX - 0.26f, -0.26f, cz, 0.24f, 0.24f, 0.24f, clockHandColor)
            }
            for (i in 0 until blackCap) {
                val cz = ((bh - 1.6f) / 2f) - (i * 0.44f)
                ctx.draw(p.sphere, trayX + 0.26f, -0.26f, cz, 0.24f, 0.24f, 0.24f, clockFaceColor)
            }
        }

        // Editable Prop 3: Studio Espresso Cup on coaster with gentle steam
        if (settings.decorCoffeeSet) {
            val mugX = halfW + 1.85f
            val mugZ = halfH + 1.35f
            ctx.setMaterial(8f, 0f, 0f)
            ctx.draw(p.disc, mugX, -0.422f, mugZ, 0.66f, 0.01f, 0.66f, visorDarkColor, 0.34f)
            ctx.setMaterial(54f, 0.3f, 0f)
            ctx.draw(p.disc, mugX, -0.41f, mugZ, 0.56f, 0.04f, 0.56f, tStyle.glTrimRgb)
            ctx.draw(p.cylinder, mugX, -0.09f, mugZ, 0.56f, 0.62f, 0.56f, cupColor)
            ctx.draw(p.disc, mugX, 0.23f, mugZ, 0.25f, 0.02f, 0.25f, coffeeColor)
            ctx.draw(p.torus, mugX + 0.32f, -0.09f, mugZ, 0.28f, 0.28f, 0.14f, cupColor, rotXDeg = 90f)
            // Rising gentle coffee steam puffs
            drawRisingVapor(ctx, p, mugX, 0.36f, mugZ, tSec, steamColor, 0.55f, 3)
        }

        // Editable Prop 4: Golden Championship Trophy
        if (settings.decorTrophy) {
            val tx = -halfW - 1.95f
            val tz = -halfH - 1.35f
            ctx.setMaterial(8f, 0f, 0f)
            ctx.draw(p.disc, tx, -0.422f, tz, 0.68f, 0.01f, 0.68f, visorDarkColor, 0.36f)
            ctx.setMaterial(96f, 0.92f, 0f)
            ctx.draw(p.box, tx, -0.27f, tz, 0.92f, 0.32f, 0.92f, bannerDarkColor)
            ctx.draw(p.trophyCup, tx, -0.11f, tz, 1.05f, 1.38f, 1.05f, goldTrophyColor)
            ctx.draw(p.torus, tx - 0.44f, 0.88f, tz, 0.34f, 0.34f, 0.12f, goldTrophyColor, rotXDeg = 90f)
            ctx.draw(p.torus, tx + 0.44f, 0.88f, tz, 0.34f, 0.34f, 0.12f, goldTrophyColor, rotXDeg = 90f)
        }

        // Editable Prop 5: Classic Banker / Studio Desk Lamp
        if (settings.decorLamp) {
            val lx = halfW + 1.95f
            val lz = -halfH - 1.30f
            ctx.setMaterial(8f, 0f, 0f)
            ctx.draw(p.disc, lx, -0.422f, lz, 0.52f, 0.01f, 0.52f, visorDarkColor, 0.36f)
            ctx.setMaterial(86f, 0.88f, 0f)
            ctx.draw(p.cylinder, lx, -0.34f, lz, 0.72f, 0.18f, 0.72f, brassColor)
            ctx.draw(p.cylinder, lx, 0.65f, lz, 0.12f, 1.85f, 0.12f, brassColor)
            ctx.draw(p.cylinder, lx - 0.36f, 1.56f, lz + 0.25f, 0.10f, 0.95f, 0.10f, brassColor, rotZDeg = 48f, rotYDeg = 22f)
            ctx.setMaterial(60f, 0.15f, 0f)
            ctx.draw(p.cone, lx - 0.68f, 1.72f, lz + 0.42f, 0.88f, 0.54f, 0.88f, leafDarkColor)
            val glow = (0.85 + 0.15 * sin(tSec * 2.1)).toFloat()
            ctx.draw(p.sphere, lx - 0.68f, 1.44f, lz + 0.42f, 0.36f, 0.24f, 0.36f, warmShadeColor, glow)
        }

        // Editable Prop 6: Ceramic Pot & Bonsai Plant
        if (settings.decorPlants) {
            val px = -halfW - 1.90f
            val pz = halfH + 1.35f
            ctx.setMaterial(8f, 0f, 0f)
            ctx.draw(p.disc, px, -0.422f, pz, 0.62f, 0.01f, 0.62f, visorDarkColor, 0.36f)
            ctx.setMaterial(28f, 0.05f, 0f)
            ctx.draw(p.cylinder, px, -0.14f, pz, 0.84f, 0.56f, 0.84f, potColor)
            ctx.draw(p.cylinder, px, 0.16f, pz, 0.94f, 0.12f, 0.94f, potColor)
            ctx.draw(p.cylinder, px, 0.46f, pz, 0.16f, 0.68f, 0.16f, cigarBodyColor, rotZDeg = 14f)
            val sway = (sin(tSec * 1.1) * 0.04).toFloat()
            ctx.draw(p.sphere, px - 0.16f + sway, 0.92f, pz, 0.72f, 0.44f, 0.64f, leafDarkColor)
            ctx.draw(p.sphere, px + 0.24f + sway, 0.78f, pz + 0.14f, 0.52f, 0.34f, 0.50f, leafLightColor)
            ctx.draw(p.sphere, px + sway, 1.18f, pz - 0.12f, 0.46f, 0.30f, 0.46f, leafLightColor)
        }

        // Editable Prop 7: Stacked Chess Books & Scoresheet
        if (settings.decorBooks) {
            val bx = halfW + 1.92f
            val bz = halfH - 0.65f
            ctx.setMaterial(18f, 0.04f, 0f)
            ctx.draw(p.box, bx, -0.34f, bz, 0.98f, 0.16f, 1.32f, bookBlueColor, rotYDeg = 8f)
            ctx.draw(p.box, bx, -0.18f, bz, 0.90f, 0.14f, 1.24f, bookRedColor, rotYDeg = -5f)
            ctx.draw(p.box, bx, -0.04f, bz, 0.82f, 0.12f, 1.16f, bookGreenColor, rotYDeg = 14f)
            ctx.draw(p.box, bx - 0.05f, 0.05f, bz, 0.64f, 0.04f, 0.92f, pageColor, rotYDeg = 14f)
        }

        // Editable Prop 8 (V10.0): Piring Gorengan & Cabai Hijau
        if (settings.decorGorengan) {
            val gx = -halfW - 1.95f
            val gz = -halfH + 1.25f
            val friedGold = floatArrayOf(0.84f, 0.56f, 0.18f)
            val chiliGreen = floatArrayOf(0.18f, 0.68f, 0.24f)
            ctx.setMaterial(44f, 0.1f, 0f)
            ctx.draw(p.disc, gx, -0.39f, gz, 0.86f, 0.05f, 0.86f, cupColor)
            ctx.draw(p.box, gx - 0.20f, -0.27f, gz - 0.14f, 0.44f, 0.16f, 0.36f, friedGold, rotYDeg = 18f)
            ctx.draw(p.box, gx + 0.22f, -0.26f, gz + 0.08f, 0.42f, 0.16f, 0.34f, friedGold, rotYDeg = -22f)
            ctx.draw(p.box, gx + 0.02f, -0.14f, gz - 0.02f, 0.40f, 0.15f, 0.32f, friedGold, rotYDeg = 42f)
            ctx.draw(p.capsule, gx - 0.36f, -0.28f, gz + 0.28f, 0.10f, 0.38f, 0.10f, chiliGreen, rotXDeg = 82f, rotZDeg = 30f)
        }

        // Editable Prop 9 (V10.0): Gelas Es Teh Manis Jumbo + Sedotan
        if (settings.decorEsTeh) {
            val ex = -halfW - 1.95f
            val ez = halfH - 0.70f
            val icedTeaCol = floatArrayOf(0.76f, 0.36f, 0.08f)
            ctx.setMaterial(86f, 0.45f, 0f)
            ctx.draw(p.cylinder, ex, 0.06f, ez, 0.56f, 0.96f, 0.56f, floatArrayOf(0.86f, 0.94f, 0.98f), 0.42f)
            ctx.draw(p.cylinder, ex, -0.02f, ez, 0.48f, 0.76f, 0.48f, icedTeaCol, 0.92f)
            // Ice cubes floating near top
            ctx.draw(p.box, ex - 0.08f, 0.32f, ez + 0.05f, 0.18f, 0.14f, 0.18f, floatArrayOf(0.92f, 0.98f, 1.0f), 0.72f, rotYDeg = 22f)
            ctx.draw(p.box, ex + 0.10f, 0.34f, ez - 0.06f, 0.16f, 0.14f, 0.16f, floatArrayOf(0.92f, 0.98f, 1.0f), 0.72f, rotYDeg = -18f)
            // Red straw
            ctx.draw(p.cylinder, ex + 0.12f, 0.38f, ez, 0.05f, 0.92f, 0.05f, bookRedColor, rotZDeg = -14f)
        }

        // Editable Prop 10 (V10.0): Asbak Keramik Estetik
        if (settings.decorAshtray) {
            val ax = halfW + 1.95f
            val az = halfH - 2.35f
            ctx.setMaterial(52f, 0.25f, 0f)
            ctx.draw(p.torus, ax, -0.34f, az, 0.56f, 0.16f, 0.56f, clockHandColor, 0.96f)
            ctx.draw(p.disc, ax, -0.38f, az, 0.28f, 0.03f, 0.28f, floatArrayOf(0.28f, 0.26f, 0.26f))
            ctx.draw(p.cylinder, ax + 0.16f, -0.26f, az, 0.06f, 0.38f, 0.06f, cigarBodyColor, rotZDeg = 76f)
            ctx.draw(p.sphere, ax + 0.34f, -0.22f, az, 0.08f, 0.08f, 0.08f, emberColor, 0.9f)
            drawRisingVapor(ctx, p, ax + 0.34f, -0.14f, az, tSec, smokeColor, 0.42f, 2)
        }

        // Editable Prop 11 (V10.0): Kipas Meja Mini Berputar
        if (settings.decorMiniFan) {
            val fx = -halfW - 1.95f
            val fz = halfH - 2.40f
            ctx.setMaterial(64f, 0.4f, 0f)
            ctx.draw(p.cylinder, fx, -0.36f, fz, 0.48f, 0.12f, 0.48f, bannerDarkColor)
            ctx.draw(p.cylinder, fx, -0.02f, fz, 0.10f, 0.60f, 0.10f, chromeColor)
            ctx.draw(p.torus, fx, 0.36f, fz, 0.72f, 0.12f, 0.72f, tStyle.glTrimRgb, 0.92f, rotXDeg = 90f, rotYDeg = -28f)
            val spin = (tSec * 480.0).toFloat()
            ctx.draw(p.box, fx, 0.36f, fz + 0.04f, 0.62f, 0.10f, 0.04f, cyanBladeColor, 0.85f, rotZDeg = spin)
            ctx.draw(p.box, fx, 0.36f, fz + 0.04f, 0.10f, 0.62f, 0.04f, cyanBladeColor, 0.85f, rotZDeg = spin)
        }
    }

    private val cyanBladeColor = floatArrayOf(0.28f, 0.86f, 0.98f)

    /**
     * HD Smooth Seated AI Robot Opponent across the board with articulated joints,
     * contoured swivel chair, and full emote animations (Coffee, Smoke/Cigar, Tea, Wave, etc.).
     */
    fun drawHdRobot(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        halfH: Float,
        rStyle: RobotStyle,
        emote: CharacterEmote,
        gender: CharacterGender = CharacterGender.MALE,
        hair: HairStyle = HairStyle.DEFAULT,
        accessory: CharacterAccessory = CharacterAccessory.NONE,
        family: RobotDesignFamily = RobotDesignFamily.GUARDIAN,
        flipped: Boolean,
        isThinking: Boolean,
        isSpeaking: Boolean,
        isGameOver: Boolean,
        isShocked: Boolean = false,
        moveReach: Float = 0f,
        nowNs: Long
    ) {
        val isFemale = gender == CharacterGender.FEMALE
        val effEmote = when {
            isGameOver -> CharacterEmote.CELEBRATE
            isThinking && emote == CharacterEmote.IDLE -> CharacterEmote.THINKING
            else -> emote
        }
        val seatZ = if (flipped) (halfH + 4.45f) else -(halfH + 4.45f)
        val facingYaw = if (flipped) 180f else 0f
        val dir = if (flipped) -1f else 1f
        val tSec = nowNs * 1.0e-9

        fun world(
            mesh: HdMesh,
            lx: Float, ly: Float, lz: Float,
            sx: Float, sy: Float, sz: Float,
            rgb: FloatArray,
            alpha: Float = 1f,
            rotX: Float = 0f, rotY: Float = 0f, rotZ: Float = 0f
        ) {
            ctx.draw(mesh, lx * dir, ly, seatZ + lz * dir, sx, sy, sz, rgb, alpha, facingYaw + rotY, rotX, rotZ)
        }

        // Ergonomic Swivel Tournament Chair
        drawContourChair(ctx, p, rStyle.glChairRgb, chromeColor, rStyle.glSecondaryRgb) { m, lx, ly, lz, sx, sy, sz, rgb, rx, a ->
            world(m, lx, ly, lz, sx, sy, sz, rgb, alpha = a, rotX = rx)
        }

        val breath = (sin(tSec * 2.1) * 0.06).toFloat()
        val bounce = if (effEmote == CharacterEmote.CELEBRATE) abs(sin(tSec * 5.2)).toFloat() * 0.25f else 0f
        val pulse = (sin(tSec * if (isThinking || isSpeaking) 9.0 else 3.0) * 0.5 + 0.5).toFloat()
        val lean = when (effEmote) {
            CharacterEmote.THINKING -> 12f
            CharacterEmote.HANDSHAKE -> 22f
            CharacterEmote.DRINK_COFFEE, CharacterEmote.DRINK_TEA -> 6f
            CharacterEmote.SMOKE_CIGAR -> -4f
            CharacterEmote.TAP_TABLE -> 8f
            else -> 2f
        }
        val headScanYaw = when (effEmote) {
            CharacterEmote.THINKING -> (sin(tSec * 2.6) * 20.0).toFloat()
            CharacterEmote.WAVE -> (sin(tSec * 2.0) * 10.0).toFloat()
            else -> (sin(tSec * 0.9) * 11.0).toFloat()
        }
        val speakBob = if (isSpeaking) (sin(tSec * 14.0) * 0.045).toFloat() else 0f

        // Brushed metal shader mode (uTextureMode = 3f) for crisp robot armor panels
        ctx.setMaterial(rStyle.glShininess, rStyle.glMetallic, 3f)

        // Pelvis & Rounded Seated Legs with Sphere Knee Joints (sleeker hips/thighs for female android)
        val hipW = if (isFemale) 1.62f else 1.55f
        val legX = if (isFemale) 0.48f else 0.54f
        val thighS = if (isFemale) 0.50f else 0.56f
        world(p.capsule, 0f, -1.62f, -0.05f, hipW, if (isFemale) 0.78f else 0.72f, 1.08f, rStyle.glSecondaryRgb, rotZ = 90f)
        for (side in floatArrayOf(-legX, legX)) {
            world(p.capsule, side, -1.62f, 0.85f, thighS, 1.65f, thighS, rStyle.glPrimaryRgb, rotX = 90f)
            world(p.sphere, side, -1.66f, 1.62f, thighS * 0.92f, thighS * 0.92f, thighS * 0.92f, rStyle.glSecondaryRgb)
            world(p.capsule, side, -2.92f, 1.62f, if (isFemale) 0.42f else 0.48f, 2.25f, if (isFemale) 0.42f else 0.48f, rStyle.glPrimaryRgb)
            world(p.sphere, side, -4.08f, 1.80f, if (isFemale) 0.50f else 0.62f, 0.40f, 0.92f, rStyle.glSecondaryRgb)
        }

        // Smooth Sculpted Armored Torso & Waist
        val torsoY = -0.10f + breath + bounce
        val torsoZ = when (effEmote) {
            CharacterEmote.THINKING -> 0.14f
            CharacterEmote.HANDSHAKE -> 0.85f
            else -> 0f
        }
        val coreRgb = if (isThinking || isSpeaking) mix(rStyle.glVisorRgb, thinkLampColor, pulse * 0.6f) else rStyle.glVisorRgb
        if (isFemale) {
            // Sleek hourglass gynoid waist & curved armored chest
            world(p.cylinder, 0f, torsoY - 0.56f, torsoZ, 0.88f, 0.92f, 0.66f, rStyle.glSecondaryRgb, rotX = lean * 0.5f)
            world(p.sphere, 0f, torsoY + 0.30f, torsoZ + 0.04f, 1.70f, 1.48f, 1.12f, rStyle.glPrimaryRgb, rotX = lean)
            // Contoured twin armored chest plates
            world(p.sphere, -0.34f, torsoY + 0.38f, torsoZ + 0.40f, 0.72f, 0.62f, 0.62f, rStyle.glPrimaryRgb, rotX = lean)
            world(p.sphere, 0.34f, torsoY + 0.38f, torsoZ + 0.40f, 0.72f, 0.62f, 0.62f, rStyle.glPrimaryRgb, rotX = lean)
            // Armored waist skirt plates
            world(p.cone, 0f, torsoY - 0.96f, torsoZ - 0.04f, 1.98f, 0.78f, 1.38f, rStyle.glSecondaryRgb)
            world(p.disc, 0f, torsoY + 0.38f, torsoZ + 0.68f, 0.36f, 0.10f, 0.36f, rStyle.glSecondaryRgb, rotX = 90f + lean)
            world(p.sphere, 0f, torsoY + 0.38f, torsoZ + 0.72f, 0.36f, 0.36f, 0.22f, coreRgb, alpha = 0.90f + 0.10f * pulse, rotX = lean)
            for (s in floatArrayOf(-1f, 1f)) {
                world(p.sphere, s * 0.96f, torsoY + 0.64f, torsoZ + 0.04f, 0.60f, 0.52f, 0.64f, rStyle.glSecondaryRgb)
                world(p.ring, s * 0.96f, torsoY + 0.64f, torsoZ + 0.04f, 0.56f, 0.07f, 0.56f, coreRgb, alpha = 0.78f, rotZ = 90f)
            }
        } else {
            world(p.cylinder, 0f, torsoY - 0.60f, torsoZ, 1.15f, 0.85f, 0.78f, rStyle.glSecondaryRgb, rotX = lean * 0.5f)
            world(p.sphere, 0f, torsoY + 0.30f, torsoZ + 0.06f, 2.08f, 1.55f, 1.24f, rStyle.glPrimaryRgb, rotX = lean)
            // Chest reactor housing & pulsing AI core
            world(p.disc, 0f, torsoY + 0.38f, torsoZ + 0.66f, 0.42f, 0.10f, 0.42f, rStyle.glSecondaryRgb, rotX = 90f + lean)
            world(p.sphere, 0f, torsoY + 0.38f, torsoZ + 0.70f, 0.44f, 0.44f, 0.24f, coreRgb, alpha = 0.88f + 0.12f * pulse, rotX = lean)
            // Sculpted Rounded Shoulder Pauldrons
            for (s in floatArrayOf(-1f, 1f)) {
                world(p.sphere, s * 1.18f, torsoY + 0.68f, torsoZ + 0.04f, 0.78f, 0.68f, 0.82f, rStyle.glSecondaryRgb)
                world(p.ring, s * 1.18f, torsoY + 0.68f, torsoZ + 0.04f, 0.72f, 0.08f, 0.72f, coreRgb, alpha = 0.75f, rotZ = 90f)
            }
        }
        // V12: Distinct silhouette modules per RobotDesignFamily
        drawRobotFamilyModules(p, family, torsoY, torsoZ, lean, pulse, tSec, rStyle.glPrimaryRgb, rStyle.glSecondaryRgb, coreRgb, ::world)

        // Articulated Left & Right Arms + Emote Prop Kinematics (+ dynamic move reach!)
        drawArticulatedArmsAndProps(
            ctx = ctx, p = p,
            emote = effEmote,
            tSec = tSec,
            torsoY = torsoY,
            torsoZ = torsoZ,
            primaryRgb = rStyle.glPrimaryRgb,
            jointRgb = rStyle.glSecondaryRgb,
            handRgb = rStyle.glSecondaryRgb,
            accentRgb = coreRgb,
            moveReach = moveReach,
            world = ::world
        )

        // Smooth Neck, Helmeted Head, Curved Visor & Glowing Eyes
        val headY = 1.92f + breath + bounce + speakBob
        val headZ = torsoZ + if (effEmote == CharacterEmote.THINKING) 0.24f else 0.04f
        val headPitch = when (effEmote) {
            CharacterEmote.THINKING -> 16f
            CharacterEmote.DRINK_COFFEE, CharacterEmote.DRINK_TEA -> -8f
            CharacterEmote.SMOKE_CIGAR -> -10f
            else -> 6f
        }
        world(p.cylinder, 0f, 1.24f + breath + bounce, headZ - 0.05f, if (isFemale) 0.40f else 0.50f, 0.58f, if (isFemale) 0.40f else 0.50f, rStyle.glSecondaryRgb)
        world(p.sphere, 0f, headY, headZ, if (isFemale) 1.20f else 1.32f, if (isFemale) 1.18f else 1.22f, if (isFemale) 1.18f else 1.26f, rStyle.glPrimaryRgb, rotX = headPitch, rotY = headScanYaw)
        // Curved sleek visor glass
        world(p.sphere, 0f, headY + 0.04f, headZ + 0.40f, if (isFemale) 0.98f else 1.06f, 0.54f, 0.56f, visorDarkColor, rotX = headPitch, rotY = headScanYaw)
        val eyeShift = (sin(tSec * if (isThinking) 4.4 else 1.2) * 0.08).toFloat()
        world(p.sphere, -0.22f + eyeShift, headY + 0.05f, headZ + 0.64f, if (isFemale) 0.30f else 0.28f, if (isFemale) 0.16f else 0.14f, 0.14f, coreRgb, rotX = headPitch, rotY = headScanYaw)
        world(p.sphere, 0.22f + eyeShift, headY + 0.05f, headZ + 0.64f, if (isFemale) 0.30f else 0.28f, if (isFemale) 0.16f else 0.14f, 0.14f, coreRgb, rotX = headPitch, rotY = headScanYaw)
        // Mouth LED bar reacting when speaking or shocked
        val mouthH = if (isShocked) 0.19f else if (isSpeaking) 0.08f + pulse * 0.08f else 0.05f
        world(p.capsule, 0f, headY - 0.22f, headZ + 0.54f, if (isFemale) 0.36f else 0.44f, mouthH, 0.12f, if (isShocked) emberColor else coreRgb, rotX = headPitch, rotY = headScanYaw, rotZ = 90f)
        if (isFemale) {
            // Sleek valkyrie crown tiara & twin flowing cyber-ponytail hair fins
            world(p.torus, 0f, headY + 0.38f, headZ - 0.02f, 1.12f, 0.16f, 1.12f, rStyle.glSecondaryRgb, rotX = 12f + headPitch, rotY = headScanYaw)
            world(p.cone, 0f, headY + 0.62f, headZ + 0.38f, 0.26f, 0.42f, 0.16f, coreRgb, rotX = 16f + headPitch, rotY = headScanYaw)
            val finSway = (sin(tSec * 2.2) * 6.0).toFloat()
            for (s in floatArrayOf(-1f, 1f)) {
                world(p.capsule, s * 0.72f, headY - 0.18f, headZ - 0.36f, 0.30f, 1.38f, 0.34f, rStyle.glSecondaryRgb, rotX = 24f + finSway, rotZ = -s * 18f, rotY = headScanYaw)
                world(p.sphere, s * 0.62f, headY + 0.38f, headZ - 0.16f, 0.22f, 0.22f, 0.22f, coreRgb, rotY = headScanYaw)
                // Sleek angled cat/valkyrie ear antennae
                world(p.cone, s * 0.46f, headY + 0.74f, headZ - 0.06f, 0.24f, 0.48f, 0.22f, rStyle.glSecondaryRgb, rotZ = -s * 24f, rotY = headScanYaw)
            }
        } else {
            // Grandmaster crest fin & antennae spheres
            world(p.capsule, 0f, headY + 0.66f, headZ - 0.06f, 0.20f, 0.92f, 0.36f, rStyle.glSecondaryRgb, rotX = 82f + headPitch, rotY = headScanYaw)
            for (s in floatArrayOf(-1f, 1f)) {
                world(p.cylinder, s * 0.68f, headY + 0.06f, headZ, 0.18f, 0.42f, 0.34f, rStyle.glSecondaryRgb, rotZ = 90f, rotY = headScanYaw)
                world(p.cylinder, s * 0.72f, headY + 0.54f, headZ, 0.07f, 0.58f, 0.07f, rStyle.glSecondaryRgb, rotY = headScanYaw)
                world(p.sphere, s * 0.72f, headY + 0.85f, headZ, 0.16f, 0.16f, 0.16f, coreRgb, rotY = headScanYaw)
            }
        }
        drawHairOverlay(p, hair, headY, headZ, headPitch, headScanYaw, rStyle.glSecondaryRgb, tSec, ::world)
        drawAccessoryOverlay(p, accessory, headY, headZ, headPitch, headScanYaw, coreRgb, ::world)
    }

    /**
     * HD Smooth Seated Commander Entity (Player's own customizable character on player's side)
     * with tailored coat, epaulettes, flowing cape, beret/crown, expressive face & 8 emotes.
     */
    fun drawHdCommander(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        halfH: Float,
        cStyle: CommanderStyle,
        emote: CharacterEmote,
        gender: CharacterGender = CharacterGender.MALE,
        hair: HairStyle = HairStyle.DEFAULT,
        accessory: CharacterAccessory = CharacterAccessory.NONE,
        archetype: CommanderArchetype = CommanderArchetype.TACTICAL_OFFICER,
        flipped: Boolean,
        isSpeaking: Boolean,
        isGameOver: Boolean,
        isShocked: Boolean = false,
        moveReach: Float = 0f,
        nowNs: Long
    ) {
        val isFemale = gender == CharacterGender.FEMALE
        val effEmote = if (isGameOver) CharacterEmote.CELEBRATE else emote
        val seatZ = if (flipped) -(halfH + 4.45f) else (halfH + 4.45f)
        val facingYaw = if (flipped) 0f else 180f
        val dir = if (flipped) 1f else -1f
        val tSec = nowNs * 1.0e-9

        fun world(
            mesh: HdMesh,
            lx: Float, ly: Float, lz: Float,
            sx: Float, sy: Float, sz: Float,
            rgb: FloatArray,
            alpha: Float = 1f,
            rotX: Float = 0f, rotY: Float = 0f, rotZ: Float = 0f
        ) {
            ctx.draw(mesh, lx * dir, ly, seatZ + lz * dir, sx, sy, sz, rgb, alpha, facingYaw + rotY, rotX, rotZ)
        }

        drawContourChair(ctx, p, cStyle.glChairRgb, brassColor, cStyle.glTrimRgb) { m, lx, ly, lz, sx, sy, sz, rgb, rx, a ->
            world(m, lx, ly, lz, sx, sy, sz, rgb, alpha = a, rotX = rx)
        }

        val breath = (sin(tSec * 1.9 + 1.2) * 0.055).toFloat()
        val bounce = if (effEmote == CharacterEmote.CELEBRATE) abs(sin(tSec * 5.0)).toFloat() * 0.22f else 0f
        val speakBob = if (isSpeaking) (sin(tSec * 13.0) * 0.04).toFloat() else 0f
        val lean = when (effEmote) {
            CharacterEmote.THINKING -> 10f
            CharacterEmote.HANDSHAKE -> 22f
            CharacterEmote.DRINK_COFFEE, CharacterEmote.DRINK_TEA -> 6f
            CharacterEmote.SMOKE_CIGAR -> -5f
            else -> 2f
        }
        val headYaw = (sin(tSec * 0.75 + 0.8) * 10.0).toFloat()

        // Matte woven fabric shader mode (uTextureMode = 4f) for natural commander tailoring
        ctx.setMaterial(cStyle.glShininess.coerceAtMost(34f), cStyle.glMetallic.coerceAtMost(0.22f), 4f)

        // Seated Trousers / Skirt & Boots
        val legX = if (isFemale) 0.44f else 0.50f
        val thighS = if (isFemale) 0.47f else 0.52f
        world(p.capsule, 0f, -1.62f, -0.05f, if (isFemale) 1.56f else 1.48f, if (isFemale) 0.76f else 0.70f, 1.04f, cStyle.glSecondaryRgb, rotZ = 90f)
        for (side in floatArrayOf(-legX, legX)) {
            world(p.capsule, side, -1.62f, 0.85f, thighS, 1.60f, thighS, if (isFemale) cStyle.glSkinRgb else cStyle.glSecondaryRgb, rotX = 90f)
            world(p.sphere, side, -1.66f, 1.62f, thighS * 0.92f, thighS * 0.92f, thighS * 0.92f, if (isFemale) cStyle.glSkinRgb else cStyle.glSecondaryRgb)
            world(p.capsule, side, -2.92f, 1.62f, if (isFemale) 0.40f else 0.46f, 2.25f, if (isFemale) 0.40f else 0.46f, cStyle.glSecondaryRgb)
            world(p.sphere, side, -4.08f, 1.82f, if (isFemale) 0.48f else 0.58f, 0.38f, 0.90f, cStyle.glCoatRgb)
        }

        // Tailored Commander Coat, Sash & Flowing Cape (+ Handshake forward lean fix!)
        val torsoY = -0.10f + breath + bounce
        val torsoZ = when (effEmote) {
            CharacterEmote.THINKING -> 0.14f
            CharacterEmote.HANDSHAKE -> 0.85f
            else -> 0f
        }
        val capeSway = (sin(tSec * 1.4) * 4.0).toFloat()
        if (isFemale) {
            // Hourglass sculpted coat & flared pleated skirt
            world(p.cylinder, 0f, torsoY - 0.54f, torsoZ, 0.94f, 0.92f, 0.70f, cStyle.glSecondaryRgb, rotX = lean * 0.4f)
            world(p.cone, 0f, torsoY - 1.02f, torsoZ + 0.04f, 2.15f, 1.02f, 1.56f, cStyle.glCoatRgb)
            world(p.sphere, 0f, torsoY + 0.28f, torsoZ + 0.04f, 1.66f, 1.48f, 1.08f, cStyle.glCoatRgb, rotX = lean)
            // Contoured bust curves
            world(p.sphere, -0.32f, torsoY + 0.34f, torsoZ + 0.36f, 0.68f, 0.62f, 0.62f, cStyle.glCoatRgb, rotX = lean)
            world(p.sphere, 0.32f, torsoY + 0.34f, torsoZ + 0.36f, 0.68f, 0.62f, 0.62f, cStyle.glCoatRgb, rotX = lean)
            // Belt with golden buckle
            world(p.torus, 0f, torsoY - 0.50f, torsoZ + 0.02f, 1.08f, 0.18f, 0.86f, cStyle.glTrimRgb, rotX = 8f)
            // Slimmer gold epaulettes
            for (s in floatArrayOf(-1f, 1f)) {
                world(p.sphere, s * 0.92f, torsoY + 0.68f, torsoZ + 0.04f, 0.54f, 0.36f, 0.58f, cStyle.glTrimRgb)
            }
        } else {
            world(p.cylinder, 0f, torsoY - 0.58f, torsoZ, 1.24f, 0.90f, 0.88f, cStyle.glSecondaryRgb, rotX = lean * 0.4f)
            world(p.sphere, 0f, torsoY + 0.28f, torsoZ + 0.05f, 1.98f, 1.56f, 1.18f, cStyle.glCoatRgb, rotX = lean)
            // Golden Shoulder Epaulettes
            for (s in floatArrayOf(-1f, 1f)) {
                world(p.sphere, s * 1.08f, torsoY + 0.72f, torsoZ + 0.04f, 0.68f, 0.44f, 0.74f, cStyle.glTrimRgb)
            }
        }
        // Gold lapel trim & sash
        world(p.capsule, 0f, torsoY + 0.24f, torsoZ + 0.58f, if (isFemale) 0.22f else 0.28f, 1.22f, 0.16f, cStyle.glTrimRgb, rotX = lean)
        // High regal collar
        world(p.cylinder, 0f, torsoY + 0.98f, torsoZ - 0.02f, if (isFemale) 0.78f else 0.92f, 0.34f, if (isFemale) 0.74f else 0.86f, cStyle.glCoatRgb)
        // Cape draping smoothly behind chair backrest
        world(p.box, 0f, torsoY - 0.38f, torsoZ - 0.68f, if (isFemale) 1.68f else 1.82f, 2.38f, 0.16f, cStyle.glCapeRgb, rotX = -10f + capeSway * 0.5f)
        // V12: Distinct silhouette accents per CommanderArchetype
        drawCommanderArchetypeDetails(p, archetype, isFemale, torsoY, torsoZ, lean, capeSway, cStyle, ::world)

        // Articulated Arms + Emote Props (+ dynamic move reach!)
        drawArticulatedArmsAndProps(
            ctx = ctx, p = p,
            emote = effEmote,
            tSec = tSec,
            torsoY = torsoY,
            torsoZ = torsoZ,
            primaryRgb = cStyle.glCoatRgb,
            jointRgb = cStyle.glTrimRgb,
            handRgb = cStyle.glSkinRgb,
            accentRgb = cStyle.glVisorRgb,
            moveReach = moveReach,
            world = ::world
        )

        // Sculpted Head, Hair (Male short vs Female long flowing + ponytail), Visor/Shades & Officer Cap/Beret
        val headY = 1.90f + breath + bounce + speakBob
        val headZ = torsoZ + if (effEmote == CharacterEmote.THINKING) 0.22f else 0.04f
        val headPitch = when (effEmote) {
            CharacterEmote.THINKING -> 14f
            CharacterEmote.DRINK_COFFEE, CharacterEmote.DRINK_TEA -> -6f
            CharacterEmote.SMOKE_CIGAR -> -9f
            else -> 6f
        }
        world(p.cylinder, 0f, 1.24f + breath + bounce, headZ - 0.04f, if (isFemale) 0.38f else 0.46f, 0.54f, if (isFemale) 0.38f else 0.46f, cStyle.glSkinRgb)
        world(p.sphere, 0f, headY, headZ, if (isFemale) 1.08f else 1.18f, if (isFemale) 1.18f else 1.24f, if (isFemale) 1.08f else 1.16f, cStyle.glSkinRgb, rotX = headPitch, rotY = headYaw)
        if (isFemale) {
            // Soft sculpted top hair, flowing side locks, and swaying long ponytail!
            world(p.sphere, 0f, headY + 0.24f, headZ - 0.12f, 1.22f, 0.94f, 1.18f, cStyle.glHairRgb, rotX = headPitch, rotY = headYaw)
            for (s in floatArrayOf(-1f, 1f)) {
                world(p.capsule, s * 0.56f, headY - 0.24f, headZ - 0.18f, 0.30f, 1.16f, 0.36f, cStyle.glHairRgb, rotX = 8f + headPitch, rotZ = -s * 8f, rotY = headYaw)
            }
            val hairSway = (sin(tSec * 1.8) * 5.0).toFloat()
            world(p.capsule, 0f, headY - 0.36f, headZ - 0.64f, 0.52f, 1.48f, 0.44f, cStyle.glHairRgb, rotX = 22f + hairSway, rotY = headYaw)
            // Golden hairline tiara / officer beret
            world(p.cylinder, 0f, headY + 0.56f, headZ - 0.10f, 1.10f, 0.26f, 1.12f, cStyle.glCoatRgb, rotX = -14f + headPitch, rotY = headYaw, rotZ = 10f)
            world(p.cone, 0f, headY + 0.64f, headZ + 0.44f, 0.26f, 0.34f, 0.14f, cStyle.glTrimRgb, rotX = 12f + headPitch, rotY = headYaw)
            // Rosy subtle cheeks & curved lipstick/smile highlight
            world(p.sphere, -0.28f, headY - 0.10f, headZ + 0.44f, 0.20f, 0.12f, 0.08f, floatArrayOf(0.95f, 0.56f, 0.58f), alpha = 0.55f, rotX = headPitch, rotY = headYaw)
            world(p.sphere, 0.28f, headY - 0.10f, headZ + 0.44f, 0.20f, 0.12f, 0.08f, floatArrayOf(0.95f, 0.56f, 0.58f), alpha = 0.55f, rotX = headPitch, rotY = headYaw)
        } else {
            // Stylized short sculpted male hair volume
            world(p.sphere, 0f, headY + 0.24f, headZ - 0.14f, 1.24f, 0.94f, 1.18f, cStyle.glHairRgb, rotX = headPitch, rotY = headYaw)
            // Commander Officer Cap / Beret + Visor Peak + Gold Emblem
            world(p.cylinder, 0f, headY + 0.58f, headZ - 0.04f, 1.24f, 0.34f, 1.26f, cStyle.glCoatRgb, rotX = -6f + headPitch, rotY = headYaw)
            world(p.disc, 0f, headY + 0.44f, headZ + 0.46f, 0.56f, 0.06f, 0.36f, cStyle.glSecondaryRgb, rotX = 10f + headPitch, rotY = headYaw)
            world(p.sphere, 0f, headY + 0.62f, headZ + 0.58f, 0.18f, 0.18f, 0.10f, cStyle.glTrimRgb, rotX = headPitch, rotY = headYaw)
        }
        // Sleek glowing tactical shades/visor
        world(p.capsule, 0f, headY + 0.06f, headZ + 0.46f, if (isFemale) 0.84f else 0.92f, if (isFemale) 0.21f else 0.24f, 0.24f, visorDarkColor, rotX = headPitch, rotY = headYaw, rotZ = 90f)
        world(p.capsule, 0f, headY + 0.06f, headZ + 0.56f, if (isFemale) 0.72f else 0.80f, 0.07f, 0.08f, cStyle.glVisorRgb, rotX = headPitch, rotY = headYaw, rotZ = 90f)
        // Animated talking or shocked mouth
        if (isSpeaking || isShocked) {
            val openH = if (isShocked) 0.22f else 0.08f + abs(sin(tSec * 14.0)).toFloat() * 0.09f
            world(p.sphere, 0f, headY - 0.24f, headZ + 0.50f, if (isShocked) 0.26f else 0.24f, openH, 0.10f, visorDarkColor, rotX = headPitch, rotY = headYaw)
        }
        drawHairOverlay(p, hair, headY, headZ, headPitch, headYaw, cStyle.glHairRgb, tSec, ::world)
        drawAccessoryOverlay(p, accessory, headY, headZ, headPitch, headYaw, cStyle.glTrimRgb, ::world)
    }

    private fun drawRobotFamilyModules(
        p: HdPrimitiveLibrary,
        family: RobotDesignFamily,
        torsoY: Float,
        torsoZ: Float,
        lean: Float,
        pulse: Float,
        tSec: Double,
        primaryRgb: FloatArray,
        secondaryRgb: FloatArray,
        coreRgb: FloatArray,
        world: (HdMesh, Float, Float, Float, Float, Float, Float, FloatArray, Float, Float, Float, Float) -> Unit
    ) {
        val hover = (sin(tSec * 2.2) * 0.08).toFloat()
        when (family) {
            RobotDesignFamily.HEAVY -> {
                // Wide armored shoulder shields & twin dorsal vents
                for (s in floatArrayOf(-1f, 1f)) {
                    world(p.box, s * 1.48f, torsoY + 0.72f, torsoZ - 0.04f, 0.56f, 0.92f, 1.05f, primaryRgb, 1f, 0f, 0f, -s * 12f)
                    world(p.cylinder, s * 0.58f, torsoY + 0.95f, torsoZ - 0.66f, 0.34f, 0.85f, 0.34f, secondaryRgb, 1f, -18f, 0f, 0f)
                    world(p.sphere, s * 0.58f, torsoY + 1.38f, torsoZ - 0.78f, 0.24f, 0.14f, 0.24f, coreRgb, 0.9f, 0f, 0f, 0f)
                }
            }
            RobotDesignFamily.ELEGANT -> {
                // Swept wing fins & floating halo behind shoulders
                for (s in floatArrayOf(-1f, 1f)) {
                    world(p.cone, s * 1.42f, torsoY + 0.86f, torsoZ - 0.58f, 0.34f, 1.85f, 0.14f, coreRgb, 0.82f, -16f, 0f, -s * 42f)
                    world(p.cone, s * 1.18f, torsoY + 0.42f, torsoZ - 0.62f, 0.26f, 1.32f, 0.12f, secondaryRgb, 0.95f, -12f, 0f, -s * 54f)
                }
                world(p.torus, 0f, torsoY + 1.38f + hover * 0.5f, torsoZ - 0.62f, 1.65f, 0.09f, 1.65f, coreRgb, 0.76f, 90f, 0f, 0f)
            }
            RobotDesignFamily.SCOUT -> {
                // Sleek angled recon pack & side comms blade
                for (s in floatArrayOf(-1f, 1f)) {
                    world(p.box, s * 0.68f, torsoY + 0.48f, torsoZ - 0.70f, 0.22f, 1.25f, 0.46f, secondaryRgb, 1f, -20f, 0f, -s * 14f)
                    world(p.cylinder, s * 0.78f, torsoY + 1.18f, torsoZ - 0.74f, 0.06f, 0.95f, 0.06f, coreRgb, 0.95f, -16f, 0f, -s * 8f)
                }
            }
            RobotDesignFamily.GUARDIAN -> {
                // Tall fortified collar & dorsal barrier crest
                world(p.cylinder, 0f, torsoY + 0.92f, torsoZ - 0.18f, 1.62f, 0.42f, 1.22f, secondaryRgb, 1f, 0f, 0f, 0f)
                world(p.box, 0f, torsoY + 0.32f, torsoZ - 0.70f, 1.56f, 1.36f, 0.38f, primaryRgb, 1f, -6f, 0f, 0f)
                world(p.sphere, 0f, torsoY + 0.42f, torsoZ - 0.92f, 0.46f, 0.46f, 0.22f, coreRgb, 0.85f + 0.15f * pulse, 0f, 0f, 0f)
            }
            RobotDesignFamily.FUTURISTIC -> {
                // Twin floating cyber fins orbiting shoulder plane
                val spin = (tSec * 28.0).toFloat()
                world(p.torus, 0f, torsoY + 0.44f, torsoZ - 0.66f, 1.92f, 0.08f, 1.92f, coreRgb, 0.80f, 90f, spin * 0.1f, 0f)
                for (s in floatArrayOf(-1f, 1f)) {
                    world(p.box, s * 1.36f, torsoY + 0.82f + hover, torsoZ - 0.46f, 0.18f, 1.18f, 0.42f, coreRgb, 0.78f, 12f, 0f, -s * 24f)
                }
            }
            RobotDesignFamily.INDUSTRIAL -> {
                // Twin brass/steel boiler exhaust stacks & pressure gauge disc
                for (s in floatArrayOf(-1f, 1f)) {
                    world(p.cylinder, s * 0.62f, torsoY + 0.92f, torsoZ - 0.66f, 0.26f, 1.28f, 0.26f, secondaryRgb, 1f, -8f, 0f, 0f)
                    world(p.torus, s * 0.62f, torsoY + 1.52f, torsoZ - 0.74f, 0.34f, 0.08f, 0.34f, coreRgb, 0.85f, 0f, 0f, 0f)
                }
                world(p.cylinder, 0f, torsoY + 0.36f, torsoZ - 0.68f, 0.88f, 0.88f, 0.36f, primaryRgb, 1f, 90f, 0f, 0f)
            }
            RobotDesignFamily.TACTICAL -> {
                // Reinforced shoulder comms & angled chest cross-brace
                world(p.box, -0.1f, torsoY + 0.34f, torsoZ + 0.56f, 1.52f, 0.18f, 0.14f, secondaryRgb, 1f, lean, 0f, 34f)
                world(p.cylinder, -0.82f, torsoY + 1.22f, torsoZ - 0.52f, 0.07f, 1.10f, 0.07f, secondaryRgb, 1f, -12f, 0f, 0f)
                world(p.sphere, -0.82f, torsoY + 1.78f, torsoZ - 0.62f, 0.16f, 0.16f, 0.16f, coreRgb, 0.9f, 0f, 0f, 0f)
            }
            RobotDesignFamily.EXPERIMENTAL -> {
                // Orbiting arcane/quantum energy ring & floating diamond nodes
                val spin = (tSec * 52.0).toFloat()
                world(p.torus, 0f, torsoY + 0.92f + hover, torsoZ - 0.58f, 1.88f, 0.10f, 1.88f, coreRgb, 0.78f, 75f, 0f, spin)
                for (i in 0 until 3) {
                    val a = tSec * 2.1 + i * (2.0 * PI / 3.0)
                    world(
                        p.sphere,
                        (cos(a) * 1.18).toFloat(),
                        torsoY + 0.92f + (sin(a) * 0.65).toFloat(),
                        torsoZ - 0.56f,
                        0.22f, 0.22f, 0.22f,
                        coreRgb, 0.92f, 0f, 0f, 0f
                    )
                }
            }
            RobotDesignFamily.SCHOLAR -> {
                // Twin data-scroll cylinders & optical mono-lens rack
                for (s in floatArrayOf(-1f, 1f)) {
                    world(p.cylinder, s * 0.74f, torsoY + 0.56f, torsoZ - 0.64f, 0.28f, 1.05f, 0.28f, primaryRgb, 1f, 0f, 0f, -s * 16f)
                }
                world(p.torus, 0f, torsoY + 0.96f, torsoZ - 0.62f, 1.10f, 0.10f, 1.10f, coreRgb, 0.7f, 0f, 0f, 0f)
            }
        }
    }

    private fun drawCommanderArchetypeDetails(
        p: HdPrimitiveLibrary,
        archetype: CommanderArchetype,
        isFemale: Boolean,
        torsoY: Float,
        torsoZ: Float,
        lean: Float,
        capeSway: Float,
        cStyle: CommanderStyle,
        world: (HdMesh, Float, Float, Float, Float, Float, Float, FloatArray, Float, Float, Float, Float) -> Unit
    ) {
        when (archetype) {
            CommanderArchetype.IMPERIAL -> {
                // Ornate high imperial collar & armored shoulder mantle plates
                world(p.torus, 0f, torsoY + 0.92f, torsoZ - 0.04f, if (isFemale) 1.48f else 1.66f, 0.20f, 1.32f, cStyle.glTrimRgb, 1f, -12f, 0f, 0f)
                for (s in floatArrayOf(-1f, 1f)) {
                    world(p.cone, s * 1.18f, torsoY + 0.94f, torsoZ, 0.54f, 0.44f, 0.72f, cStyle.glTrimRgb, 1f, 0f, 0f, -s * 24f)
                }
            }
            CommanderArchetype.TRADITIONAL_INDO -> {
                // Nusantara selendang diagonal sash & golden belt buckle
                world(p.box, 0f, torsoY + 0.24f, torsoZ + 0.58f, if (isFemale) 1.42f else 1.62f, 0.28f, 0.12f, cStyle.glTrimRgb, 1f, lean, 0f, 38f)
                world(p.box, 0f, torsoY - 0.48f, torsoZ + 0.50f, 0.42f, 0.26f, 0.12f, goldTrophyColor, 1f, lean, 0f, 0f)
            }
            CommanderArchetype.ANIME_HERO -> {
                // Flowing dramatic hero scarf trailing smoothly behind shoulder
                world(p.torus, 0f, torsoY + 0.88f, torsoZ + 0.02f, if (isFemale) 1.16f else 1.28f, 0.22f, 1.16f, cStyle.glVisorRgb, 1f, 10f, 0f, 0f)
                world(p.box, 0.36f, torsoY + 0.18f, torsoZ - 0.76f, 0.46f, 1.85f, 0.12f, cStyle.glVisorRgb, 0.96f, -18f + capeSway * 0.8f, 0f, 14f)
            }
            CommanderArchetype.ROYAL_ELEGANT -> {
                // Velvet royal mantle collar & jeweled chest brooch
                world(p.torus, 0f, torsoY + 0.82f, torsoZ + 0.02f, if (isFemale) 1.42f else 1.56f, 0.26f, 1.28f, pageColor, 0.96f, 8f, 0f, 0f)
                world(p.sphere, 0f, torsoY + 0.62f, torsoZ + 0.62f, 0.22f, 0.26f, 0.14f, cStyle.glVisorRgb, 1f, lean, 0f, 0f)
            }
            CommanderArchetype.STREET_CASUAL -> {
                // Relaxed open jacket collar & layered tee highlight
                world(p.torus, 0f, torsoY + 0.88f, torsoZ - 0.12f, 1.20f, 0.22f, 0.96f, cStyle.glSecondaryRgb, 1f, 18f, 0f, 0f)
                world(p.box, 0f, torsoY + 0.16f, torsoZ + 0.56f, 0.56f, 1.12f, 0.09f, pageColor, 0.96f, lean, 0f, 0f)
            }
            CommanderArchetype.TACTICAL_OFFICER -> {
                // Cross chest tactical strap & officer insignia badge
                world(p.box, 0f, torsoY + 0.22f, torsoZ + 0.58f, 1.48f, 0.16f, 0.12f, cStyle.glSecondaryRgb, 1f, lean, 0f, -34f)
                world(p.disc, -0.44f, torsoY + 0.44f, torsoZ + 0.64f, 0.18f, 0.05f, 0.18f, cStyle.glTrimRgb, 1f, 90f + lean, 0f, 0f)
            }
        }
    }

    private fun drawHairOverlay(
        p: HdPrimitiveLibrary,
        hair: HairStyle,
        headY: Float,
        headZ: Float,
        headPitch: Float,
        headYaw: Float,
        hairRgb: FloatArray,
        tSec: Double,
        world: (HdMesh, Float, Float, Float, Float, Float, Float, FloatArray, Float, Float, Float, Float) -> Unit
    ) {
        val sway = (sin(tSec * 1.9) * 5.0).toFloat()
        when (hair) {
            HairStyle.DEFAULT -> Unit
            HairStyle.SPIKY_ANIME -> {
                for (i in -2..2) {
                    val x = i * 0.26f
                    val tilt = i * 16f
                    world(p.cone, x, headY + 0.68f, headZ - 0.02f + (if (i == 0) 0.18f else 0f), 0.34f, 0.72f, 0.34f, hairRgb, 1f, headPitch + 12f, headYaw, -tilt)
                }
            }
            HairStyle.LONG_FLOWING -> {
                world(p.capsule, 0f, headY - 0.58f, headZ - 0.54f, 1.05f, 1.95f, 0.38f, hairRgb, 1f, 8f + sway * 0.5f, headYaw, 0f)
            }
            HairStyle.TWIN_TAILS -> {
                for (s in floatArrayOf(-1f, 1f)) {
                    world(p.capsule, s * 0.78f, headY - 0.22f, headZ - 0.28f, 0.34f, 1.65f, 0.34f, hairRgb, 1f, 16f + sway, headYaw, -s * 22f)
                }
            }
            HairStyle.BUN_CLASSIC -> {
                world(p.sphere, 0f, headY + 0.42f, headZ - 0.66f, 0.58f, 0.58f, 0.58f, hairRgb, 1f, headPitch, headYaw, 0f)
            }
        }
    }

    private fun drawAccessoryOverlay(
        p: HdPrimitiveLibrary,
        accessory: CharacterAccessory,
        headY: Float,
        headZ: Float,
        headPitch: Float,
        headYaw: Float,
        accentRgb: FloatArray,
        world: (HdMesh, Float, Float, Float, Float, Float, Float, FloatArray, Float, Float, Float, Float) -> Unit
    ) {
        when (accessory) {
            CharacterAccessory.NONE -> Unit
            CharacterAccessory.PECI_SONGKOK -> {
                world(p.box, 0f, headY + 0.62f, headZ - 0.02f, 1.18f, 0.44f, 1.18f, floatArrayOf(0.06f, 0.06f, 0.08f), 1f, headPitch, headYaw, 0f)
            }
            CharacterAccessory.BLANGKON_CROWN -> {
                val batik = floatArrayOf(0.46f, 0.28f, 0.14f)
                world(p.cylinder, 0f, headY + 0.56f, headZ - 0.02f, 1.24f, 0.38f, 1.26f, batik, 1f, headPitch, headYaw, 0f)
                world(p.sphere, 0f, headY + 0.40f, headZ - 0.68f, 0.44f, 0.36f, 0.38f, batik, 1f, headPitch, headYaw, 0f)
                world(p.torus, 0f, headY + 0.46f, headZ - 0.02f, 1.18f, 0.08f, 1.18f, goldTrophyColor, 1f, headPitch, headYaw, 0f)
            }
            CharacterAccessory.HEADSET_GAMING -> {
                world(p.torus, 0f, headY + 0.24f, headZ - 0.02f, 1.32f, 0.12f, 1.32f, bannerDarkColor, 1f, 0f, headYaw, 90f)
                for (s in floatArrayOf(-1f, 1f)) {
                    world(p.cylinder, s * 0.68f, headY + 0.02f, headZ, 0.32f, 0.22f, 0.36f, bannerDarkColor, 1f, 0f, headYaw, 90f)
                    world(p.sphere, s * 0.78f, headY + 0.02f, headZ, 0.18f, 0.18f, 0.18f, accentRgb, 1f, 0f, headYaw, 0f)
                }
            }
            CharacterAccessory.SUNGLASSES -> {
                world(p.box, -0.26f, headY + 0.08f, headZ + 0.58f, 0.40f, 0.22f, 0.08f, floatArrayOf(0.05f, 0.05f, 0.07f), 1f, headPitch, headYaw, 0f)
                world(p.box, 0.26f, headY + 0.08f, headZ + 0.58f, 0.40f, 0.22f, 0.08f, floatArrayOf(0.05f, 0.05f, 0.07f), 1f, headPitch, headYaw, 0f)
                world(p.box, 0f, headY + 0.10f, headZ + 0.58f, 0.94f, 0.05f, 0.07f, goldTrophyColor, 1f, headPitch, headYaw, 0f)
            }
            CharacterAccessory.STRAW_HAT -> {
                val straw = floatArrayOf(0.94f, 0.80f, 0.38f)
                world(p.disc, 0f, headY + 0.56f, headZ, 1.48f, 0.08f, 1.48f, straw, 1f, headPitch, headYaw, 0f)
                world(p.sphere, 0f, headY + 0.68f, headZ, 1.08f, 0.68f, 1.08f, straw, 1f, headPitch, headYaw, 0f)
                world(p.torus, 0f, headY + 0.60f, headZ, 1.04f, 0.12f, 1.04f, bookRedColor, 1f, headPitch, headYaw, 0f)
            }
            CharacterAccessory.KITSUNE_MASK -> {
                world(p.sphere, 0.34f, headY + 0.58f, headZ + 0.32f, 0.66f, 0.56f, 0.24f, pageColor, 1f, -18f + headPitch, headYaw - 22f, 0f)
                world(p.cone, 0.18f, headY + 0.88f, headZ + 0.30f, 0.18f, 0.32f, 0.14f, bookRedColor, 1f, -12f, headYaw - 22f, 12f)
                world(p.cone, 0.50f, headY + 0.86f, headZ + 0.30f, 0.18f, 0.32f, 0.14f, bookRedColor, 1f, -12f, headYaw - 22f, -12f)
            }
            CharacterAccessory.CAP_URBAN -> {
                world(p.sphere, 0f, headY + 0.52f, headZ - 0.06f, 1.18f, 0.62f, 1.18f, accentRgb, 1f, headPitch, headYaw, 0f)
                world(p.disc, 0f, headY + 0.42f, headZ + 0.58f, 0.68f, 0.07f, 0.52f, bannerDarkColor, 1f, 8f + headPitch, headYaw, 0f)
            }
        }
    }

    private fun drawContourChair(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        leatherRgb: FloatArray,
        metalRgb: FloatArray,
        trimRgb: FloatArray,
        world: (HdMesh, Float, Float, Float, Float, Float, Float, FloatArray, Float, Float) -> Unit
    ) {
        ctx.setMaterial(22f, 0.06f, 4f)
        // Contoured cushion seat
        world(p.capsule, 0f, -2.05f, 0.05f, 2.75f, 0.42f, 2.40f, leatherRgb, 0f, 1f)
        // Tall curved gaming/tournament backrest
        world(p.capsule, 0f, 0.0f, -1.12f, 2.65f, 3.85f, 0.46f, leatherRgb, -7f, 1f)
        // Headrest bolster
        world(p.capsule, 0f, 1.82f, -1.26f, 1.85f, 0.68f, 0.52f, trimRgb, -7f, 1f)
        // Side wing bolsters
        world(p.capsule, -1.28f, -0.05f, -0.92f, 0.42f, 3.20f, 0.64f, leatherRgb, -7f, 1f)
        world(p.capsule, 1.28f, -0.05f, -0.92f, 0.42f, 3.20f, 0.64f, leatherRgb, -7f, 1f)
        // Armrests
        world(p.capsule, -1.42f, -1.16f, 0.10f, 0.30f, 0.24f, 1.95f, leatherRgb, 0f, 1f)
        world(p.capsule, 1.42f, -1.16f, 0.10f, 0.30f, 0.24f, 1.95f, leatherRgb, 0f, 1f)
        world(p.cylinder, -1.42f, -1.62f, -0.45f, 0.18f, 0.85f, 0.18f, metalRgb, 0f, 1f)
        world(p.cylinder, 1.42f, -1.62f, -0.45f, 0.18f, 0.85f, 0.18f, metalRgb, 0f, 1f)
        // Swivel pedestal star base + grounded caster wheels + soft floor contact shadow
        ctx.setMaterial(86f, 0.88f, 0f)
        world(p.cylinder, 0f, -3.15f, -0.15f, 0.38f, 1.95f, 0.38f, metalRgb, 0f, 1f)
        world(p.box, 0f, -4.10f, -0.15f, 2.85f, 0.16f, 0.24f, metalRgb, 0f, 1f)
        world(p.box, 0f, -4.10f, -0.15f, 0.24f, 0.16f, 2.85f, metalRgb, 0f, 1f)
        world(p.sphere, -1.35f, -4.24f, -0.15f, 0.22f, 0.22f, 0.22f, visorDarkColor, 0f, 1f)
        world(p.sphere,  1.35f, -4.24f, -0.15f, 0.22f, 0.22f, 0.22f, visorDarkColor, 0f, 1f)
        world(p.sphere, 0f, -4.24f, -1.50f, 0.22f, 0.22f, 0.22f, visorDarkColor, 0f, 1f)
        world(p.sphere, 0f, -4.24f,  1.20f, 0.22f, 0.22f, 0.22f, visorDarkColor, 0f, 1f)
        ctx.setMaterial(8f, 0f, 0f)
        world(p.disc, 0f, -4.34f, -0.05f, 1.85f, 0.01f, 1.85f, visorDarkColor, 0f, 0.38f)
    }

    private fun drawArticulatedArmsAndProps(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        emote: CharacterEmote,
        tSec: Double,
        torsoY: Float,
        torsoZ: Float,
        primaryRgb: FloatArray,
        jointRgb: FloatArray,
        handRgb: FloatArray,
        accentRgb: FloatArray,
        moveReach: Float = 0f,
        world: (HdMesh, Float, Float, Float, Float, Float, Float, FloatArray, Float, Float, Float, Float) -> Unit
    ) {
        val hover = (sin(tSec * 1.8) * 0.04).toFloat()
        val tap = if (emote == CharacterEmote.TAP_TABLE) abs(sin(tSec * 6.5)).toFloat() * 0.16f else 0f
        val reachOut = moveReach.coerceIn(0f, 1f) * 1.55f

        // Left arm rests nicely on table / rises during CELEBRATE / ARMS_CROSSED / CLAP
        when (emote) {
            CharacterEmote.CELEBRATE -> {
                val pump = (sin(tSec * 7.0) * 0.22).toFloat()
                world(p.capsule, -1.28f, torsoY + 0.92f, torsoZ + 0.18f, 0.44f, 1.12f, 0.44f, primaryRgb, 1f, -20f, 0f, 26f)
                world(p.sphere, -1.55f, torsoY + 1.48f, torsoZ + 0.32f, 0.40f, 0.40f, 0.40f, jointRgb, 1f, 0f, 0f, 0f)
                world(p.capsule, -1.62f, torsoY + 2.02f + pump, torsoZ + 0.42f, 0.36f, 1.05f, 0.36f, primaryRgb, 1f, 0f, 0f, 10f)
                world(p.sphere, -1.68f, torsoY + 2.58f + pump, torsoZ + 0.46f, 0.36f, 0.36f, 0.36f, handRgb, 1f, 0f, 0f, 0f)
            }
            CharacterEmote.ARMS_CROSSED -> {
                world(p.capsule, -1.08f, torsoY + 0.10f, torsoZ + 0.38f, 0.42f, 1.06f, 0.42f, primaryRgb, 1f, -45f, 0f, -18f)
                world(p.capsule, -0.22f, torsoY + 0.08f, torsoZ + 0.72f, 0.38f, 1.25f, 0.38f, primaryRgb, 1f, 0f, 0f, 92f)
            }
            CharacterEmote.CLAP_APPLAUSE -> {
                val clap = abs(sin(tSec * 9.0)).toFloat() * 0.28f
                world(p.capsule, -0.92f, torsoY + 0.20f, torsoZ + 0.62f, 0.40f, 1.05f, 0.40f, primaryRgb, 1f, -48f, 0f, -20f)
                world(p.sphere, -0.22f - clap, torsoY + 0.38f, torsoZ + 1.08f, 0.34f, 0.34f, 0.34f, handRgb, 1f, 0f, 0f, 0f)
            }
            else -> {
                world(p.capsule, -1.24f, torsoY - 0.05f, torsoZ + 0.34f, 0.44f, 1.12f, 0.44f, primaryRgb, 1f, -32f, 0f, 0f)
                world(p.sphere, -1.22f, -0.34f, torsoZ + 0.72f, 0.38f, 0.38f, 0.38f, jointRgb, 1f, 0f, 0f, 0f)
                world(p.capsule, -1.08f, -0.32f + hover, torsoZ + 1.38f, 0.36f, 1.28f, 0.36f, primaryRgb, 1f, 90f, 10f, 0f)
                world(p.sphere, -0.96f, -0.30f + hover, torsoZ + 2.00f, 0.38f, 0.28f, 0.42f, handRgb, 1f, 0f, 0f, 0f)
            }
        }

        // Right arm performs active emote poses & props!
        when (emote) {
            CharacterEmote.DRINK_COFFEE, CharacterEmote.DRINK_TEA -> {
                val sipCycle = ((sin(tSec * 2.0) * 0.5 + 0.5)).toFloat()
                val liftY = 0.65f + sipCycle * 0.62f
                val cupZ = 0.85f + (1f - sipCycle) * 0.16f
                world(p.capsule, 1.18f, torsoY + 0.22f, torsoZ + 0.42f, 0.44f, 1.10f, 0.44f, primaryRgb, 1f, -55f, 0f, -14f)
                world(p.sphere, 0.96f, torsoY + 0.48f, torsoZ + 0.84f, 0.38f, 0.38f, 0.38f, jointRgb, 1f, 0f, 0f, 0f)
                world(p.capsule, 0.52f, torsoY + liftY - 0.15f, torsoZ + cupZ, 0.36f, 1.05f, 0.36f, primaryRgb, 1f, 20f, 0f, 44f)
                world(p.sphere, 0.22f, torsoY + liftY + 0.12f, torsoZ + cupZ + 0.05f, 0.34f, 0.30f, 0.34f, handRgb, 1f, 0f, 0f, 0f)
                val isTea = emote == CharacterEmote.DRINK_TEA
                world(p.cylinder, 0.06f, torsoY + liftY + 0.22f, torsoZ + cupZ + 0.12f, 0.46f, 0.52f, 0.46f, if (isTea) teaCupColor else cupColor, 1f, 0f, 0f, 0f)
                world(p.disc, 0.06f, torsoY + liftY + 0.49f, torsoZ + cupZ + 0.12f, 0.20f, 0.02f, 0.20f, if (isTea) teaColor else coffeeColor, 1f, 0f, 0f, 0f)
                drawRisingVaporLocal(p, 0.06f, torsoY + liftY + 0.56f, torsoZ + cupZ + 0.12f, tSec, steamColor, 0.58f, 4, world)
            }
            CharacterEmote.SMOKE_CIGAR -> {
                val puffCycle = (sin(tSec * 1.65) * 0.5 + 0.5).toFloat()
                val liftY = 0.85f + puffCycle * 0.44f
                world(p.capsule, 1.18f, torsoY + 0.22f, torsoZ + 0.42f, 0.44f, 1.10f, 0.44f, primaryRgb, 1f, -52f, 0f, -14f)
                world(p.sphere, 0.94f, torsoY + 0.50f, torsoZ + 0.84f, 0.38f, 0.38f, 0.38f, jointRgb, 1f, 0f, 0f, 0f)
                world(p.capsule, 0.50f, torsoY + liftY - 0.18f, torsoZ + 0.92f, 0.36f, 1.05f, 0.36f, primaryRgb, 1f, 18f, 0f, 46f)
                world(p.sphere, 0.24f, torsoY + liftY + 0.12f, torsoZ + 0.96f, 0.32f, 0.28f, 0.32f, handRgb, 1f, 0f, 0f, 0f)
                world(p.cylinder, 0.06f, torsoY + liftY + 0.18f, torsoZ + 1.24f, 0.11f, 0.62f, 0.11f, cigarBodyColor, 1f, 90f, 16f, 0f)
                val emberGlow = 0.82f + 0.18f * puffCycle
                world(p.sphere, 0.02f, torsoY + liftY + 0.18f, torsoZ + 1.56f, 0.13f, 0.13f, 0.13f, emberColor, emberGlow, 0f, 0f, 0f)
                drawRisingVaporLocal(p, 0.02f, torsoY + liftY + 0.32f, torsoZ + 1.56f, tSec, smokeColor, 0.60f, 5, world, rings = true)
            }
            CharacterEmote.VAPE_PUFF -> {
                val puffCycle = (sin(tSec * 1.45) * 0.5 + 0.5).toFloat()
                val liftY = 0.82f + puffCycle * 0.48f
                world(p.capsule, 1.18f, torsoY + 0.22f, torsoZ + 0.42f, 0.44f, 1.10f, 0.44f, primaryRgb, 1f, -52f, 0f, -14f)
                world(p.capsule, 0.48f, torsoY + liftY - 0.18f, torsoZ + 0.92f, 0.36f, 1.05f, 0.36f, primaryRgb, 1f, 18f, 0f, 46f)
                world(p.sphere, 0.22f, torsoY + liftY + 0.12f, torsoZ + 0.96f, 0.32f, 0.28f, 0.32f, handRgb, 1f, 0f, 0f, 0f)
                // Sleek neon vape pod
                world(p.box, 0.08f, torsoY + liftY + 0.20f, torsoZ + 1.06f, 0.16f, 0.42f, 0.14f, bannerDarkColor, 1f, 0f, 0f, 0f)
                world(p.sphere, 0.08f, torsoY + liftY + 0.42f, torsoZ + 1.06f, 0.10f, 0.10f, 0.10f, cyanBladeColor, 0.95f, 0f, 0f, 0f)
                // Thick billowing cyan-tinted cloud
                drawRisingVaporLocal(p, 0.06f, torsoY + liftY + 0.44f, torsoZ + 1.16f, tSec, floatArrayOf(0.84f, 0.96f, 1.0f), 0.72f, 6, world, rings = true)
            }
            CharacterEmote.EAT_GORENGAN -> {
                val chew = (sin(tSec * 2.6) * 0.5 + 0.5).toFloat()
                val liftY = 0.78f + chew * 0.48f
                world(p.capsule, 1.18f, torsoY + 0.22f, torsoZ + 0.42f, 0.44f, 1.10f, 0.44f, primaryRgb, 1f, -55f, 0f, -14f)
                world(p.capsule, 0.48f, torsoY + liftY - 0.16f, torsoZ + 0.90f, 0.36f, 1.05f, 0.36f, primaryRgb, 1f, 18f, 0f, 44f)
                world(p.box, 0.12f, torsoY + liftY + 0.20f, torsoZ + 1.02f, 0.34f, 0.20f, 0.26f, floatArrayOf(0.86f, 0.56f, 0.18f), 1f, 12f, 20f, 0f)
            }
            CharacterEmote.PLAY_PHONE -> {
                val glow = (0.78 + 0.22 * sin(tSec * 4.5)).toFloat()
                world(p.capsule, 1.14f, torsoY + 0.14f, torsoZ + 0.42f, 0.42f, 1.08f, 0.42f, primaryRgb, 1f, -45f, 0f, -12f)
                world(p.capsule, 0.62f, torsoY + 0.42f, torsoZ + 0.98f, 0.36f, 1.02f, 0.36f, primaryRgb, 1f, 24f, 0f, 34f)
                world(p.box, 0.26f, torsoY + 0.70f, torsoZ + 1.16f, 0.30f, 0.50f, 0.06f, bannerDarkColor, 1f, -22f, 0f, 0f)
                world(p.box, 0.26f, torsoY + 0.70f, torsoZ + 1.13f, 0.24f, 0.42f, 0.04f, floatArrayOf(0.45f, 0.85f, 1.0f), glow, -22f, 0f, 0f)
            }
            CharacterEmote.ARMS_CROSSED -> {
                world(p.capsule, 1.08f, torsoY + 0.10f, torsoZ + 0.38f, 0.42f, 1.06f, 0.42f, primaryRgb, 1f, -45f, 0f, 18f)
                world(p.capsule, 0.22f, torsoY + 0.18f, torsoZ + 0.76f, 0.38f, 1.25f, 0.38f, primaryRgb, 1f, 0f, 0f, -92f)
            }
            CharacterEmote.ANIME_POSE -> {
                val aura = 0.65f + 0.25f * sin(tSec * 5.0).toFloat()
                world(p.capsule, 1.26f, torsoY + 0.58f, torsoZ + 0.78f, 0.44f, 1.48f, 0.44f, primaryRgb, 1f, 82f, -8f, 0f)
                world(p.sphere, 1.10f, torsoY + 0.74f, torsoZ + 1.62f, 0.34f, 0.34f, 0.44f, handRgb, 1f, 0f, 0f, 0f)
                world(p.ring, 1.10f, torsoY + 0.74f, torsoZ + 1.88f, 0.65f, 0.08f, 0.65f, accentRgb, aura, 90f, 0f, 0f)
            }
            CharacterEmote.CLAP_APPLAUSE -> {
                val clap = abs(sin(tSec * 9.0)).toFloat() * 0.28f
                world(p.capsule, 0.92f, torsoY + 0.20f, torsoZ + 0.62f, 0.40f, 1.05f, 0.40f, primaryRgb, 1f, -48f, 0f, 20f)
                world(p.sphere, 0.22f + clap, torsoY + 0.38f, torsoZ + 1.08f, 0.34f, 0.34f, 0.34f, handRgb, 1f, 0f, 0f, 0f)
            }
            CharacterEmote.FACEPALM -> {
                world(p.capsule, 1.18f, torsoY + 0.44f, torsoZ + 0.36f, 0.42f, 1.12f, 0.42f, primaryRgb, 1f, -48f, 0f, -20f)
                world(p.capsule, 0.56f, torsoY + 1.24f, torsoZ + 0.66f, 0.36f, 1.05f, 0.36f, primaryRgb, 1f, 0f, 0f, 38f)
                world(p.sphere, 0.14f, torsoY + 1.94f, torsoZ + 0.56f, 0.40f, 0.34f, 0.26f, handRgb, 1f, 0f, 0f, 0f)
            }
            CharacterEmote.WAVE -> {
                val waveAng = (sin(tSec * 6.8) * 24.0).toFloat()
                world(p.capsule, 1.28f, torsoY + 0.78f, torsoZ + 0.20f, 0.44f, 1.12f, 0.44f, primaryRgb, 1f, -24f, 0f, -28f)
                world(p.sphere, 1.56f, torsoY + 1.32f, torsoZ + 0.36f, 0.40f, 0.40f, 0.40f, jointRgb, 1f, 0f, 0f, 0f)
                world(p.capsule, 1.66f + sin(tSec * 6.8).toFloat() * 0.18f, torsoY + 1.92f, torsoZ + 0.44f, 0.36f, 1.05f, 0.36f, primaryRgb, 1f, 0f, 0f, waveAng)
                world(p.sphere, 1.72f + sin(tSec * 6.8).toFloat() * 0.28f, torsoY + 2.48f, torsoZ + 0.48f, 0.38f, 0.34f, 0.24f, handRgb, 1f, 0f, 0f, waveAng)
            }
            CharacterEmote.HANDSHAKE -> {
                val shake = (sin(tSec * 8.2) * 0.24).toFloat()
                val reachY = torsoY + 0.36f + shake * 0.5f
                world(p.capsule, 0.96f, torsoY + 0.40f, torsoZ + 0.85f, 0.44f, 1.55f, 0.44f, primaryRgb, 1f, 76f, -14f, 0f)
                world(p.sphere, 0.62f, reachY + 0.05f, torsoZ + 1.62f, 0.38f, 0.38f, 0.38f, jointRgb, 1f, 0f, 0f, 0f)
                world(p.capsule, 0.24f, reachY + shake * 0.6f, torsoZ + 2.65f, 0.36f, 2.25f, 0.36f, primaryRgb, 1f, 88f, -10f, 0f)
                world(p.sphere, 0.02f, reachY + shake, torsoZ + 3.85f, 0.44f, 0.34f, 0.54f, handRgb, 1f, 0f, 0f, 0f)
                val ringScale = 0.55f + abs(sin(tSec * 6.0)).toFloat() * 0.42f
                world(p.ring, 0.0f, reachY + shake, torsoZ + 4.05f, ringScale, 0.08f, ringScale, goldTrophyColor, 0.78f, 0f, 0f, 0f)
            }
            CharacterEmote.THINKING -> {
                world(p.capsule, 1.18f, torsoY + 0.26f, torsoZ + 0.42f, 0.44f, 1.10f, 0.44f, primaryRgb, 1f, -56f, 0f, -12f)
                world(p.sphere, 0.90f, torsoY + 0.56f, torsoZ + 0.88f, 0.38f, 0.38f, 0.38f, jointRgb, 1f, 0f, 0f, 0f)
                world(p.capsule, 0.46f, torsoY + 1.02f, torsoZ + 0.72f, 0.36f, 1.02f, 0.36f, primaryRgb, 1f, -12f, 0f, 42f)
                world(p.sphere, 0.14f, torsoY + 1.46f, torsoZ + 0.56f, 0.34f, 0.30f, 0.36f, handRgb, 1f, 0f, 0f, 0f)
            }
            CharacterEmote.CELEBRATE -> {
                val pump = (sin(tSec * 7.0 + 0.8) * 0.22).toFloat()
                world(p.capsule, 1.28f, torsoY + 0.92f, torsoZ + 0.18f, 0.44f, 1.12f, 0.44f, primaryRgb, 1f, -20f, 0f, -26f)
                world(p.sphere, 1.55f, torsoY + 1.48f, torsoZ + 0.32f, 0.40f, 0.40f, 0.40f, jointRgb, 1f, 0f, 0f, 0f)
                world(p.capsule, 1.62f, torsoY + 2.02f + pump, torsoZ + 0.42f, 0.36f, 1.05f, 0.36f, primaryRgb, 1f, 0f, 0f, -10f)
                world(p.sphere, 1.68f, torsoY + 2.58f + pump, torsoZ + 0.46f, 0.36f, 0.36f, 0.36f, handRgb, 1f, 0f, 0f, 0f)
            }
            else -> {
                // Idle / Tap Table — smoothly reaches over the board when moving a piece!
                world(p.capsule, 1.24f, torsoY - 0.05f, torsoZ + 0.34f + reachOut * 0.35f, 0.44f, 1.12f, 0.44f, primaryRgb, 1f, -32f + reachOut * 42f, 0f, 0f)
                world(p.sphere, 1.22f - reachOut * 0.22f, -0.34f + reachOut * 0.42f, torsoZ + 0.72f + reachOut * 0.5f, 0.38f, 0.38f, 0.38f, jointRgb, 1f, 0f, 0f, 0f)
                world(p.capsule, 1.08f - reachOut * 0.45f, -0.32f + hover + tap + reachOut * 0.55f, torsoZ + 1.38f + reachOut * 0.9f, 0.36f, 1.28f + reachOut * 0.5f, 0.36f, primaryRgb, 1f, 90f, -10f, 0f)
                world(p.sphere, 0.96f - reachOut * 0.58f, -0.30f + hover + tap + reachOut * 0.62f, torsoZ + 2.00f + reachOut * 1.4f, 0.38f, 0.28f, 0.42f, handRgb, 1f, 0f, 0f, 0f)
                if (emote == CharacterEmote.IDLE && reachOut < 0.05f) {
                    world(p.ring, 0.96f, -0.22f + hover, torsoZ + 2.00f, 0.22f, 0.04f, 0.22f, accentRgb, 0.45f, 0f, 0f, 0f)
                }
            }
        }
    }

    private fun drawRisingVapor(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        x: Float, y: Float, z: Float,
        tSec: Double,
        rgb: FloatArray,
        maxAlpha: Float,
        count: Int
    ) {
        ctx.setMaterial(8f, 0f, 0f)
        for (i in 0 until count) {
            val phase = ((tSec * 0.55 + i.toFloat() / count) % 1.0).toFloat()
            val py = y + phase * 1.15f
            val driftX = sin(tSec * 1.6 + i * 2.1).toFloat() * 0.14f * phase
            val driftZ = cos(tSec * 1.3 + i * 1.7).toFloat() * 0.10f * phase
            val s = 0.16f + phase * 0.32f
            ctx.draw(p.sphere, x + driftX, py, z + driftZ, s, s, s, rgb, maxAlpha * (1f - phase))
        }
    }

    private fun drawRisingVaporLocal(
        p: HdPrimitiveLibrary,
        lx: Float, ly: Float, lz: Float,
        tSec: Double,
        rgb: FloatArray,
        maxAlpha: Float,
        count: Int,
        world: (HdMesh, Float, Float, Float, Float, Float, Float, FloatArray, Float, Float, Float, Float) -> Unit,
        rings: Boolean = false
    ) {
        for (i in 0 until count) {
            val phase = ((tSec * 0.62 + i.toFloat() / count) % 1.0).toFloat()
            val py = ly + phase * 1.45f
            val dx = sin(tSec * 1.7 + i * 2.4).toFloat() * 0.18f * phase
            val dz = cos(tSec * 1.4 + i * 1.9).toFloat() * 0.16f * phase
            val s = 0.18f + phase * 0.42f
            val mesh = if (rings && i % 2 == 0) p.torus else p.sphere
            val sy = if (rings && i % 2 == 0) 0.12f + phase * 0.15f else s
            world(mesh, lx + dx, py, lz + dz, s, sy, s, rgb, maxAlpha * (1f - phase), 0f, 0f, 0f)
        }
    }

    /**
     * Tournament Amphitheater Bleachers & Animated Classic / Anomaly / VIP Spectators!
     */
    fun drawTournamentCrowd(
        ctx: HdDrawContext,
        p: HdPrimitiveLibrary,
        crowdMode: CrowdMode,
        crowdCount: Int,
        isExcited: Boolean,
        isGameOver: Boolean,
        tStyle: TableStyle,
        nowNs: Long
    ) {
        if (crowdMode == CrowdMode.NONE || crowdCount <= 0) return
        val tSec = nowNs * 1.0e-9
        val total = if (crowdMode == CrowdMode.CHAOS_VIP) crowdCount.coerceIn(8, 24) else crowdCount.coerceIn(1, 24)
        val excitedMult = if (isGameOver) 2.4 else if (isExcited) 1.65 else 1.0

        // Bleacher steps arcing along the sides & far rear (keeping camera front clear!)
        ctx.setMaterial(18f, 0.08f, 0f)
        ctx.draw(p.ring, 0f, -4.15f, 0f, 13.8f, 0.45f, 13.8f, bannerDarkColor, 0.85f)
        ctx.draw(p.ring, 0f, -3.55f, 0f, 16.0f, 0.72f, 16.0f, tStyle.glLegRgb, 0.80f)

        for (i in 0 until total) {
            // Distribute around left, back-left, back-right, and right arcs (leaving front view open)
            val frac = if (total == 1) 0.5f else i.toFloat() / (total - 1).toFloat()
            val angleDeg = -135f + frac * 270f
            // Push slightly outward behind robot seat at rear
            val angleRad = (angleDeg - 90f) * PI / 180.0
            val ringRadius = if (i % 2 == 0) 11.4f else 13.4f
            val sx = (cos(angleRad) * ringRadius).toFloat()
            val sz = (sin(angleRad) * ringRadius).toFloat()
            val baseFloor = if (i % 2 == 0) -3.85f else -3.00f
            val bob = abs(sin(tSec * (2.2 * excitedMult) + i * 1.13)).toFloat() * (if (isGameOver) 0.65f else if (isExcited) 0.34f else 0.14f)
            val faceCenterYaw = Math.toDegrees(kotlin.math.atan2(-sx.toDouble(), -sz.toDouble())).toFloat()
            val anomaly = crowdMode == CrowdMode.ANOMALY || (crowdMode == CrowdMode.CHAOS_VIP && i % 2 == 1)

            val bodyCol = if (anomaly) anomalyColors[i % anomalyColors.size] else classicColors[i % classicColors.size]
            val glowCol = anomalyColors[(i + 2) % anomalyColors.size]

            ctx.setMaterial(if (anomaly) 68f else 20f, if (anomaly) 0.45f else 0.05f, 0f)
            val bodyY = baseFloor + 1.35f + bob
            val headY = bodyY + 1.25f

            if (anomaly) {
                when (i % 4) {
                    0 -> {
                        // Neon Cyclops Bot Spectator
                        ctx.draw(p.capsule, sx, bodyY, sz, 1.05f, 1.65f, 0.92f, bodyCol, 1f, faceCenterYaw)
                        ctx.draw(p.sphere, sx, headY, sz, 1.02f, 0.95f, 1.02f, bodyCol, 1f, faceCenterYaw)
                        ctx.draw(p.sphere, sx + sin(Math.toRadians(faceCenterYaw.toDouble())).toFloat() * 0.44f, headY + 0.06f, sz + cos(Math.toRadians(faceCenterYaw.toDouble())).toFloat() * 0.44f, 0.42f, 0.28f, 0.22f, glowCol)
                        ctx.draw(p.cylinder, sx, headY + 0.72f, sz, 0.09f, 0.56f, 0.09f, chromeColor)
                        ctx.draw(p.sphere, sx, headY + 1.04f, sz, 0.24f, 0.24f, 0.24f, glowCol)
                    }
                    1 -> {
                        // Horned Mystery Anomaly Figure with twin glowing eyes
                        ctx.draw(p.cone, sx, bodyY + 0.1f, sz, 1.25f, 2.25f, 1.25f, bannerDarkColor, 1f, faceCenterYaw)
                        ctx.draw(p.sphere, sx, headY + 0.1f, sz, 0.94f, 0.94f, 0.94f, bannerDarkColor, 1f, faceCenterYaw)
                        val fx = sin(Math.toRadians(faceCenterYaw.toDouble())).toFloat()
                        val fz = cos(Math.toRadians(faceCenterYaw.toDouble())).toFloat()
                        val rx = cos(Math.toRadians(faceCenterYaw.toDouble())).toFloat()
                        val rz = -sin(Math.toRadians(faceCenterYaw.toDouble())).toFloat()
                        ctx.draw(p.sphere, sx + fx * 0.40f + rx * 0.18f, headY + 0.16f, sz + fz * 0.40f + rz * 0.18f, 0.20f, 0.20f, 0.20f, bodyCol)
                        ctx.draw(p.sphere, sx + fx * 0.40f - rx * 0.18f, headY + 0.16f, sz + fz * 0.40f - rz * 0.18f, 0.20f, 0.20f, 0.20f, bodyCol)
                        ctx.draw(p.cone, sx + rx * 0.34f, headY + 0.70f, sz + rz * 0.34f, 0.24f, 0.58f, 0.24f, bodyCol, rotZDeg = -22f)
                        ctx.draw(p.cone, sx - rx * 0.34f, headY + 0.70f, sz - rz * 0.34f, 0.24f, 0.58f, 0.24f, bodyCol, rotZDeg = 22f)
                    }
                    2 -> {
                        // Floating Hologram Orb-Head Spectator
                        ctx.draw(p.capsule, sx, bodyY + 0.35f + bob * 0.5f, sz, 0.92f, 1.50f, 0.92f, bodyCol, 0.78f, faceCenterYaw)
                        ctx.draw(p.torus, sx, bodyY - 0.55f, sz, 1.15f, 0.18f, 1.15f, glowCol, 0.8f)
                        ctx.draw(p.box, sx, headY + 0.32f + bob * 0.5f, sz, 0.76f, 0.76f, 0.76f, glowCol, 0.85f, rotYDeg = (tSec * 45.0).toFloat(), rotXDeg = 22f)
                    }
                    else -> {
                        // Cone-Hat Wizard / Chess Fanatic Anomaly
                        ctx.draw(p.capsule, sx, bodyY, sz, 1.08f, 1.75f, 1.00f, bodyCol, 1f, faceCenterYaw)
                        ctx.draw(p.sphere, sx, headY, sz, 0.86f, 0.86f, 0.86f, pageColor, 1f, faceCenterYaw)
                        ctx.draw(p.disc, sx, headY + 0.38f, sz, 0.92f, 0.08f, 0.92f, bannerDarkColor)
                        ctx.draw(p.cone, sx, headY + 0.88f, sz, 0.94f, 1.05f, 0.94f, glowCol)
                    }
                }
            } else {
                // Classic Tournament Spectator silhouette alternating Male & Female fans
                val isFanFemale = i % 2 == 1
                if (isFanFemale) {
                    ctx.draw(p.cone, sx, bodyY - 0.35f, sz, 1.24f, 1.38f, 1.08f, bodyCol, 1f, faceCenterYaw)
                    ctx.draw(p.capsule, sx, bodyY + 0.16f, sz, 0.84f, 1.35f, 0.72f, bodyCol, 1f, faceCenterYaw)
                    ctx.draw(p.sphere, sx, headY, sz, 0.72f, 0.78f, 0.72f, floatArrayOf(0.88f, 0.72f, 0.60f), 1f, faceCenterYaw)
                    ctx.draw(p.sphere, sx, headY + 0.16f, sz, 0.80f, 0.58f, 0.80f, if (i % 4 == 1) bookRedColor else bannerDarkColor, 1f, faceCenterYaw)
                    val bx = -sin(Math.toRadians(faceCenterYaw.toDouble())).toFloat() * 0.42f
                    val bz = -cos(Math.toRadians(faceCenterYaw.toDouble())).toFloat() * 0.42f
                    ctx.draw(p.capsule, sx + bx, headY - 0.28f, sz + bz, 0.34f, 0.92f, 0.34f, if (i % 4 == 1) bookRedColor else bannerDarkColor)
                } else {
                    ctx.draw(p.capsule, sx, bodyY, sz, 1.06f, 1.72f, 0.88f, bodyCol, 1f, faceCenterYaw)
                    ctx.draw(p.sphere, sx, headY, sz, 0.78f, 0.84f, 0.78f, floatArrayOf(0.84f, 0.68f, 0.56f), 1f, faceCenterYaw)
                    ctx.draw(p.sphere, sx, headY + 0.16f, sz, 0.82f, 0.52f, 0.82f, bannerDarkColor, 1f, faceCenterYaw)
                }
                if (isExcited || isGameOver) {
                    val rx = cos(Math.toRadians(faceCenterYaw.toDouble())).toFloat() * 0.62f
                    val rz = -sin(Math.toRadians(faceCenterYaw.toDouble())).toFloat() * 0.62f
                    ctx.draw(p.capsule, sx + rx, bodyY + 1.15f + bob, sz + rz, 0.22f, 0.92f, 0.22f, bodyCol)
                    ctx.draw(p.capsule, sx - rx, bodyY + 1.15f + bob, sz - rz, 0.22f, 0.92f, 0.22f, bodyCol)
                }
            }
        }

        // Rotating spotlight beams & floating victory confetti in VIP/Checkmate
        if (crowdMode == CrowdMode.CHAOS_VIP || isGameOver) {
            for (k in 0 until if (isGameOver) 16 else 8) {
                val ph = ((tSec * 0.4 + k * 0.13) % 1.0).toFloat()
                val ang = k * 2.3 + tSec * 0.7
                val r = 2.5f + (k % 5) * 1.4f
                val cx = (cos(ang) * r).toFloat()
                val cz = (sin(ang) * r).toFloat()
                val cy = 5.5f - ph * 9.0f
                val cc = anomalyColors[k % anomalyColors.size]
                ctx.draw(p.box, cx, cy, cz, 0.22f, 0.22f, 0.08f, cc, 0.92f, rotYDeg = (tSec * 120.0 + k * 30).toFloat(), rotXDeg = (tSec * 90.0).toFloat())
            }
        }
    }
}
