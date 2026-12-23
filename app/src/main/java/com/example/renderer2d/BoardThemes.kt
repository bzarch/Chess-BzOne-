package com.example.renderer2d

import androidx.compose.ui.graphics.Color
import com.example.core.model.BoardTheme
import com.example.core.model.PieceTheme
import com.example.core.model.RobotSkin
import com.example.core.model.TableTheme

enum class BoardTextureStyle {
    GLASS,
    WOOD,
    MARBLE,
    STONE,
    NEON
}

data class BoardPalette(
    val lightSquare: Color,
    val darkSquare: Color,
    val frameColor: Color,
    val frameBorder: Color,
    val accent: Color,
    val lastMoveTint: Color,
    val whitePieceFill: Color,
    val whitePieceStroke: Color,
    val blackPieceFill: Color,
    val blackPieceStroke: Color,
    val glFrameRgb: FloatArray,
    val glLightRgb: FloatArray,
    val glDarkRgb: FloatArray,
    val glWhitePieceRgb: FloatArray,
    val glBlackPieceRgb: FloatArray,
    val glAccentRgb: FloatArray,
    val shininess: Float,
    val textureStyle: BoardTextureStyle = BoardTextureStyle.GLASS,
    val coordTint: Color = Color.Unspecified
)

data class PieceStyle(
    val whiteTop: Color,
    val whiteBottom: Color,
    val whiteStroke: Color,
    val whiteSpec: Color,
    val blackTop: Color,
    val blackBottom: Color,
    val blackStroke: Color,
    val blackSpec: Color,
    val glowWhite: Color?,
    val glowBlack: Color?,
    val glWhiteRgb: FloatArray,
    val glBlackRgb: FloatArray,
    val glShininess: Float,
    val glWhiteAlpha: Float = 1f,
    val glBlackAlpha: Float = 1f,
    val isMetallic: Boolean = false
)

fun pieceStyleFor(pieceTheme: PieceTheme, board: BoardPalette): PieceStyle = when (pieceTheme) {
    PieceTheme.NEO_GLASS -> PieceStyle(
        whiteTop = Color(0xFFF6FBFF),
        whiteBottom = Color(0xFFB5D8F2),
        whiteStroke = board.accent,
        whiteSpec = Color(0xFFFFFFFF),
        blackTop = Color(0xFF33415C),
        blackBottom = Color(0xFF0E1729),
        blackStroke = board.blackPieceStroke,
        blackSpec = Color(0x99A5F3FC),
        glowWhite = Color(0x3338BDF8),
        glowBlack = Color(0x338B5CF6),
        glWhiteRgb = floatArrayOf(0.88f, 0.94f, 1.0f),
        glBlackRgb = floatArrayOf(0.16f, 0.22f, 0.34f),
        glShininess = 62f,
        glWhiteAlpha = 0.94f,
        glBlackAlpha = 0.94f
    )
    PieceTheme.CLASSIC_STAUNTON -> PieceStyle(
        whiteTop = Color(0xFFF3EBDD),
        whiteBottom = Color(0xFFCBBBA0),
        whiteStroke = Color(0xFF4C3A28),
        whiteSpec = Color(0x99FFFBF2),
        blackTop = Color(0xFF3E3830),
        blackBottom = Color(0xFF1A1714),
        blackStroke = Color(0xFFC8B28B),
        blackSpec = Color(0x55E5D5B8),
        glowWhite = null,
        glowBlack = null,
        glWhiteRgb = floatArrayOf(0.93f, 0.89f, 0.81f),
        glBlackRgb = floatArrayOf(0.18f, 0.16f, 0.14f),
        glShininess = 30f
    )
    PieceTheme.OBSIDIAN_METAL -> PieceStyle(
        whiteTop = Color(0xFFEAF0F7),
        whiteBottom = Color(0xFF8C9BB0),
        whiteStroke = Color(0xFF2E3A4D),
        whiteSpec = Color(0xFFFFFFFF),
        blackTop = Color(0xFF475569),
        blackBottom = Color(0xFF0F172A),
        blackStroke = Color(0xFFCBD5E1),
        blackSpec = Color(0xBBE2E8F0),
        glowWhite = null,
        glowBlack = null,
        glWhiteRgb = floatArrayOf(0.78f, 0.84f, 0.90f),
        glBlackRgb = floatArrayOf(0.20f, 0.24f, 0.30f),
        glShininess = 96f,
        isMetallic = true
    )
    PieceTheme.CRYSTAL -> PieceStyle(
        whiteTop = Color(0xFFFFFFFF),
        whiteBottom = Color(0xFF7DD3FC),
        whiteStroke = Color(0xFF0284C7),
        whiteSpec = Color(0xFFFFFFFF),
        blackTop = Color(0xFF6D28D9),
        blackBottom = Color(0xFF1E1B4B),
        blackStroke = Color(0xFFC4B5FD),
        blackSpec = Color(0xCCE0E7FF),
        glowWhite = Color(0x447DD3FC),
        glowBlack = Color(0x44A78BFA),
        glWhiteRgb = floatArrayOf(0.74f, 0.93f, 1.0f),
        glBlackRgb = floatArrayOf(0.38f, 0.20f, 0.72f),
        glShininess = 110f,
        glWhiteAlpha = 0.88f,
        glBlackAlpha = 0.88f
    )
    PieceTheme.ROYAL_GOLD_SET -> PieceStyle(
        whiteTop = Color(0xFFFFF4C4),
        whiteBottom = Color(0xFFC8962E),
        whiteStroke = Color(0xFF6B440C),
        whiteSpec = Color(0xFFFFFFFF),
        blackTop = Color(0xFF5C4220),
        blackBottom = Color(0xFF1F160B),
        blackStroke = Color(0xFFF3C969),
        blackSpec = Color(0xAAFDE68A),
        glowWhite = Color(0x33FBBF24),
        glowBlack = Color(0x28D97706),
        glWhiteRgb = floatArrayOf(0.98f, 0.82f, 0.38f),
        glBlackRgb = floatArrayOf(0.32f, 0.22f, 0.11f),
        glShininess = 92f,
        isMetallic = true
    )
    PieceTheme.CYBER_HOLO -> PieceStyle(
        whiteTop = Color(0xFFE0FFFF),
        whiteBottom = Color(0xFF22D3EE),
        whiteStroke = Color(0xFF0E7490),
        whiteSpec = Color(0xFFFFFFFF),
        blackTop = Color(0xFFE879F9),
        blackBottom = Color(0xFF4C1D95),
        blackStroke = Color(0xFFF5D0FE),
        blackSpec = Color(0xCCFFFFFF),
        glowWhite = Color(0x5522D3EE),
        glowBlack = Color(0x55E879F9),
        glWhiteRgb = floatArrayOf(0.26f, 0.90f, 0.98f),
        glBlackRgb = floatArrayOf(0.84f, 0.30f, 0.96f),
        glShininess = 88f,
        glWhiteAlpha = 0.90f,
        glBlackAlpha = 0.90f
    )
    PieceTheme.IVORY_EBONY -> PieceStyle(
        whiteTop = Color(0xFFFFFCF4),
        whiteBottom = Color(0xFFD8CCB4),
        whiteStroke = Color(0xFF423121),
        whiteSpec = Color(0xFFFFFFFF),
        blackTop = Color(0xFF2E2723),
        blackBottom = Color(0xFF0E0B09),
        blackStroke = Color(0xFFE7D6B5),
        blackSpec = Color(0x88F5E9CE),
        glowWhite = null,
        glowBlack = null,
        glWhiteRgb = floatArrayOf(0.98f, 0.96f, 0.90f),
        glBlackRgb = floatArrayOf(0.11f, 0.09f, 0.08f),
        glShininess = 48f
    )
    PieceTheme.ROSE_GOLD -> PieceStyle(
        whiteTop = Color(0xFFFFE8E0),
        whiteBottom = Color(0xFFD99482),
        whiteStroke = Color(0xFF6B342A),
        whiteSpec = Color(0xFFFFFFFF),
        blackTop = Color(0xFF5D3A3C),
        blackBottom = Color(0xFF241315),
        blackStroke = Color(0xFFF6B9AB),
        blackSpec = Color(0xAAFDD8CE),
        glowWhite = Color(0x33FDA4AF),
        glowBlack = Color(0x28F43F5E),
        glWhiteRgb = floatArrayOf(0.96f, 0.72f, 0.65f),
        glBlackRgb = floatArrayOf(0.30f, 0.16f, 0.18f),
        glShininess = 94f,
        isMetallic = true
    )
    PieceTheme.EMERALD_GLASS -> PieceStyle(
        whiteTop = Color(0xFFECFDF5),
        whiteBottom = Color(0xFF6EE7B7),
        whiteStroke = Color(0xFF047857),
        whiteSpec = Color(0xFFFFFFFF),
        blackTop = Color(0xFF065F46),
        blackBottom = Color(0xFF022C22),
        blackStroke = Color(0xFFA7F3D0),
        blackSpec = Color(0xBBD1FAE5),
        glowWhite = Color(0x4434D399),
        glowBlack = Color(0x3310B981),
        glWhiteRgb = floatArrayOf(0.68f, 0.96f, 0.84f),
        glBlackRgb = floatArrayOf(0.08f, 0.36f, 0.27f),
        glShininess = 104f,
        glWhiteAlpha = 0.88f,
        glBlackAlpha = 0.88f
    )
    PieceTheme.OBSIDIAN_CRIMSON -> PieceStyle(
        whiteTop = Color(0xFFFCE7E9),
        whiteBottom = Color(0xFFD14B59),
        whiteStroke = Color(0xFF580E18),
        whiteSpec = Color(0xFFFFFFFF),
        blackTop = Color(0xFF2C1317),
        blackBottom = Color(0xFF0E0507),
        blackStroke = Color(0xFFFB7185),
        blackSpec = Color(0x99FDA4AF),
        glowWhite = Color(0x33FB7185),
        glowBlack = Color(0x33E11D48),
        glWhiteRgb = floatArrayOf(0.90f, 0.32f, 0.38f),
        glBlackRgb = floatArrayOf(0.14f, 0.06f, 0.08f),
        glShininess = 86f,
        isMetallic = true
    )
    PieceTheme.BRONZE_ANTIQUE -> PieceStyle(
        whiteTop = Color(0xFFF5DEBD),
        whiteBottom = Color(0xFFAC7D4B),
        whiteStroke = Color(0xFF4F3418),
        whiteSpec = Color(0xFFFFF3DD),
        blackTop = Color(0xFF4B3725),
        blackBottom = Color(0xFF1F160E),
        blackStroke = Color(0xFFD4A76A),
        blackSpec = Color(0x77F0CE9B),
        glowWhite = null,
        glowBlack = null,
        glWhiteRgb = floatArrayOf(0.84f, 0.65f, 0.42f),
        glBlackRgb = floatArrayOf(0.24f, 0.17f, 0.11f),
        glShininess = 72f,
        isMetallic = true
    )
    PieceTheme.ARCTIC_ICE -> PieceStyle(
        whiteTop = Color(0xFFFFFFFF),
        whiteBottom = Color(0xFFBAE6FD),
        whiteStroke = Color(0xFF0369A1),
        whiteSpec = Color(0xFFFFFFFF),
        blackTop = Color(0xFF1E3A5F),
        blackBottom = Color(0xFF0A192F),
        blackStroke = Color(0xFF7DD3FC),
        blackSpec = Color(0xCCE0F2FE),
        glowWhite = Color(0x44BAE6FD),
        glowBlack = Color(0x3338BDF8),
        glWhiteRgb = floatArrayOf(0.88f, 0.96f, 1.0f),
        glBlackRgb = floatArrayOf(0.14f, 0.28f, 0.48f),
        glShininess = 112f,
        glWhiteAlpha = 0.87f,
        glBlackAlpha = 0.92f
    )
}

fun paletteFor(theme: BoardTheme): BoardPalette = when (theme) {
    BoardTheme.OBSIDIAN -> BoardPalette(
        lightSquare = Color(0xFF3E4C61),
        darkSquare = Color(0xFF1B2330),
        frameColor = Color(0xFF10151D),
        frameBorder = Color(0xFF71C7E8),
        accent = Color(0xFF71C7E8),
        lastMoveTint = Color(0x5571C7E8),
        whitePieceFill = Color(0xFFF4F6FA),
        whitePieceStroke = Color(0xFF283548),
        blackPieceFill = Color(0xFF1E2736),
        blackPieceStroke = Color(0xFFA8B3C4),
        glFrameRgb = floatArrayOf(0.06f, 0.08f, 0.11f),
        glLightRgb = floatArrayOf(0.28f, 0.34f, 0.42f),
        glDarkRgb = floatArrayOf(0.11f, 0.14f, 0.19f),
        glWhitePieceRgb = floatArrayOf(0.95f, 0.96f, 0.98f),
        glBlackPieceRgb = floatArrayOf(0.15f, 0.19f, 0.25f),
        glAccentRgb = floatArrayOf(0.44f, 0.78f, 0.91f),
        shininess = 46f,
        textureStyle = BoardTextureStyle.STONE
    )
    BoardTheme.EMERALD_TOURNAMENT -> BoardPalette(
        lightSquare = Color(0xFFEEEED2),
        darkSquare = Color(0xFF4F7D56),
        frameColor = Color(0xFF1B3320),
        frameBorder = Color(0xFF86EFAC),
        accent = Color(0xFF34D399),
        lastMoveTint = Color(0x70FACC15),
        whitePieceFill = Color(0xFFFFFDF5),
        whitePieceStroke = Color(0xFF234229),
        blackPieceFill = Color(0xFF1E2A22),
        blackPieceStroke = Color(0xFFA7F3D0),
        glFrameRgb = floatArrayOf(0.10f, 0.21f, 0.13f),
        glLightRgb = floatArrayOf(0.88f, 0.88f, 0.77f),
        glDarkRgb = floatArrayOf(0.26f, 0.47f, 0.30f),
        glWhitePieceRgb = floatArrayOf(0.96f, 0.95f, 0.88f),
        glBlackPieceRgb = floatArrayOf(0.14f, 0.20f, 0.16f),
        glAccentRgb = floatArrayOf(0.20f, 0.83f, 0.60f),
        shininess = 32f,
        textureStyle = BoardTextureStyle.MARBLE
    )
    BoardTheme.ROYAL_GOLD -> BoardPalette(
        lightSquare = Color(0xFF6B5639),
        darkSquare = Color(0xFF211B13),
        frameColor = Color(0xFF140F0A),
        frameBorder = Color(0xFFE5B84B),
        accent = Color(0xFFE5B84B),
        lastMoveTint = Color(0x55E5B84B),
        whitePieceFill = Color(0xFFFFF4D6),
        whitePieceStroke = Color(0xFFD4A237),
        blackPieceFill = Color(0xFF2A231C),
        blackPieceStroke = Color(0xFFE5B84B),
        glFrameRgb = floatArrayOf(0.10f, 0.08f, 0.05f),
        glLightRgb = floatArrayOf(0.46f, 0.36f, 0.23f),
        glDarkRgb = floatArrayOf(0.13f, 0.10f, 0.07f),
        glWhitePieceRgb = floatArrayOf(0.96f, 0.88f, 0.65f),
        glBlackPieceRgb = floatArrayOf(0.18f, 0.15f, 0.12f),
        glAccentRgb = floatArrayOf(0.90f, 0.72f, 0.29f),
        shininess = 62f,
        textureStyle = BoardTextureStyle.MARBLE
    )
    BoardTheme.CLASSIC_WOOD -> BoardPalette(
        lightSquare = Color(0xFFEDE3CE),
        darkSquare = Color(0xFF6B4C35),
        frameColor = Color(0xFF2C1F15),
        frameBorder = Color(0xFFD8B97D),
        accent = Color(0xFFD8B97D),
        lastMoveTint = Color(0x6671C7E8),
        whitePieceFill = Color(0xFFF6EFE0),
        whitePieceStroke = Color(0xFF4D3826),
        blackPieceFill = Color(0xFF282019),
        blackPieceStroke = Color(0xFFD8B97D),
        glFrameRgb = floatArrayOf(0.18f, 0.13f, 0.09f),
        glLightRgb = floatArrayOf(0.91f, 0.87f, 0.78f),
        glDarkRgb = floatArrayOf(0.40f, 0.28f, 0.19f),
        glWhitePieceRgb = floatArrayOf(0.95f, 0.91f, 0.83f),
        glBlackPieceRgb = floatArrayOf(0.17f, 0.14f, 0.11f),
        glAccentRgb = floatArrayOf(0.85f, 0.73f, 0.49f),
        shininess = 28f,
        textureStyle = BoardTextureStyle.WOOD
    )
    BoardTheme.CYBER_NEON -> BoardPalette(
        lightSquare = Color(0xFF312059),
        darkSquare = Color(0xFF100B26),
        frameColor = Color(0xFF0A061A),
        frameBorder = Color(0xFFA855F7),
        accent = Color(0xFFA855F7),
        lastMoveTint = Color(0x5522D3EE),
        whitePieceFill = Color(0xFFE0F7FF),
        whitePieceStroke = Color(0xFF22D3EE),
        blackPieceFill = Color(0xFF2A1447),
        blackPieceStroke = Color(0xFFC084FC),
        glFrameRgb = floatArrayOf(0.06f, 0.04f, 0.14f),
        glLightRgb = floatArrayOf(0.24f, 0.16f, 0.44f),
        glDarkRgb = floatArrayOf(0.08f, 0.05f, 0.18f),
        glWhitePieceRgb = floatArrayOf(0.75f, 0.95f, 1.0f),
        glBlackPieceRgb = floatArrayOf(0.24f, 0.12f, 0.38f),
        glAccentRgb = floatArrayOf(0.66f, 0.33f, 0.97f),
        shininess = 70f,
        textureStyle = BoardTextureStyle.NEON
    )
    BoardTheme.FROST_GLASS -> BoardPalette(
        lightSquare = Color(0xFF88BED6),
        darkSquare = Color(0xFF22425C),
        frameColor = Color(0xFF0E2334),
        frameBorder = Color(0xFF93E2FA),
        accent = Color(0xFF7DD3FC),
        lastMoveTint = Color(0x557DD3FC),
        whitePieceFill = Color(0xFFF0FAFF),
        whitePieceStroke = Color(0xFF0EA5E9),
        blackPieceFill = Color(0xFF19354F),
        blackPieceStroke = Color(0xFFBAE6FD),
        glFrameRgb = floatArrayOf(0.08f, 0.17f, 0.26f),
        glLightRgb = floatArrayOf(0.54f, 0.75f, 0.87f),
        glDarkRgb = floatArrayOf(0.14f, 0.27f, 0.39f),
        glWhitePieceRgb = floatArrayOf(0.90f, 0.97f, 1.0f),
        glBlackPieceRgb = floatArrayOf(0.12f, 0.24f, 0.38f),
        glAccentRgb = floatArrayOf(0.49f, 0.83f, 0.99f),
        shininess = 78f,
        textureStyle = BoardTextureStyle.GLASS
    )
    BoardTheme.CRIMSON_IMPERIAL -> BoardPalette(
        lightSquare = Color(0xFFC9B0A6),
        darkSquare = Color(0xFF5C1B28),
        frameColor = Color(0xFF260910),
        frameBorder = Color(0xFFFB7185),
        accent = Color(0xFFFB7185),
        lastMoveTint = Color(0x55FBBF24),
        whitePieceFill = Color(0xFFFFF5F5),
        whitePieceStroke = Color(0xFF881337),
        blackPieceFill = Color(0xFF281219),
        blackPieceStroke = Color(0xFFFDA4AF),
        glFrameRgb = floatArrayOf(0.17f, 0.04f, 0.07f),
        glLightRgb = floatArrayOf(0.76f, 0.65f, 0.62f),
        glDarkRgb = floatArrayOf(0.38f, 0.10f, 0.16f),
        glWhitePieceRgb = floatArrayOf(0.98f, 0.92f, 0.92f),
        glBlackPieceRgb = floatArrayOf(0.18f, 0.09f, 0.12f),
        glAccentRgb = floatArrayOf(0.98f, 0.44f, 0.52f),
        shininess = 50f,
        textureStyle = BoardTextureStyle.MARBLE
    )
    BoardTheme.ARCTIC_MARBLE -> BoardPalette(
        lightSquare = Color(0xFFE5ECF4),
        darkSquare = Color(0xFF5B6B82),
        frameColor = Color(0xFF1F2937),
        frameBorder = Color(0xFFCBD5E1),
        accent = Color(0xFF38BDF8),
        lastMoveTint = Color(0x5538BDF8),
        whitePieceFill = Color(0xFFFFFFFF),
        whitePieceStroke = Color(0xFF334155),
        blackPieceFill = Color(0xFF1E293B),
        blackPieceStroke = Color(0xFF94A3B8),
        glFrameRgb = floatArrayOf(0.16f, 0.20f, 0.26f),
        glLightRgb = floatArrayOf(0.89f, 0.92f, 0.96f),
        glDarkRgb = floatArrayOf(0.35f, 0.42f, 0.51f),
        glWhitePieceRgb = floatArrayOf(0.96f, 0.98f, 1.0f),
        glBlackPieceRgb = floatArrayOf(0.14f, 0.18f, 0.24f),
        glAccentRgb = floatArrayOf(0.22f, 0.74f, 0.97f),
        shininess = 66f,
        textureStyle = BoardTextureStyle.MARBLE
    )
    BoardTheme.SAKURA_NIGHT -> BoardPalette(
        lightSquare = Color(0xFF9C7C96),
        darkSquare = Color(0xFF2B1C30),
        frameColor = Color(0xFF180F1D),
        frameBorder = Color(0xFFF9A8D4),
        accent = Color(0xFFF472B6),
        lastMoveTint = Color(0x55F9A8D4),
        whitePieceFill = Color(0xFFFFF1F6),
        whitePieceStroke = Color(0xFFBE185D),
        blackPieceFill = Color(0xFF2E1A36),
        blackPieceStroke = Color(0xFFFBCFE8),
        glFrameRgb = floatArrayOf(0.11f, 0.06f, 0.13f),
        glLightRgb = floatArrayOf(0.62f, 0.48f, 0.59f),
        glDarkRgb = floatArrayOf(0.18f, 0.11f, 0.20f),
        glWhitePieceRgb = floatArrayOf(0.98f, 0.91f, 0.95f),
        glBlackPieceRgb = floatArrayOf(0.22f, 0.13f, 0.25f),
        glAccentRgb = floatArrayOf(0.96f, 0.45f, 0.71f),
        shininess = 48f,
        textureStyle = BoardTextureStyle.GLASS
    )
    BoardTheme.ANCIENT_KINGDOM -> BoardPalette(
        lightSquare = Color(0xFF999284),
        darkSquare = Color(0xFF423E37),
        frameColor = Color(0xFF262420),
        frameBorder = Color(0xFFC5B38E),
        accent = Color(0xFFC5B38E),
        lastMoveTint = Color(0x55EAB308),
        whitePieceFill = Color(0xFFEDE8DC),
        whitePieceStroke = Color(0xFF57534E),
        blackPieceFill = Color(0xFF292524),
        blackPieceStroke = Color(0xFFA8A29E),
        glFrameRgb = floatArrayOf(0.18f, 0.17f, 0.15f),
        glLightRgb = floatArrayOf(0.58f, 0.55f, 0.49f),
        glDarkRgb = floatArrayOf(0.25f, 0.23f, 0.20f),
        glWhitePieceRgb = floatArrayOf(0.89f, 0.86f, 0.80f),
        glBlackPieceRgb = floatArrayOf(0.22f, 0.20f, 0.19f),
        glAccentRgb = floatArrayOf(0.78f, 0.70f, 0.55f),
        shininess = 18f,
        textureStyle = BoardTextureStyle.STONE
    )
    BoardTheme.MAHOGANY_LUXURY -> BoardPalette(
        lightSquare = Color(0xFFEBD2B7),
        darkSquare = Color(0xFF6B2A1E),
        frameColor = Color(0xFF2D0E09),
        frameBorder = Color(0xFFE2B070),
        accent = Color(0xFFE2B070),
        lastMoveTint = Color(0x66FBBF24),
        whitePieceFill = Color(0xFFFFF6E8),
        whitePieceStroke = Color(0xFF4A1B12),
        blackPieceFill = Color(0xFF2B100B),
        blackPieceStroke = Color(0xFFE2B070),
        glFrameRgb = floatArrayOf(0.20f, 0.06f, 0.04f),
        glLightRgb = floatArrayOf(0.91f, 0.80f, 0.68f),
        glDarkRgb = floatArrayOf(0.42f, 0.16f, 0.11f),
        glWhitePieceRgb = floatArrayOf(0.97f, 0.92f, 0.84f),
        glBlackPieceRgb = floatArrayOf(0.18f, 0.09f, 0.07f),
        glAccentRgb = floatArrayOf(0.89f, 0.69f, 0.44f),
        shininess = 44f,
        textureStyle = BoardTextureStyle.WOOD
    )
    BoardTheme.ROSE_QUARTZ -> BoardPalette(
        lightSquare = Color(0xFFFCE7F3),
        darkSquare = Color(0xFF9D5A76),
        frameColor = Color(0xFF3E1C2C),
        frameBorder = Color(0xFFF9A8D4),
        accent = Color(0xFFF472B6),
        lastMoveTint = Color(0x55F9A8D4),
        whitePieceFill = Color(0xFFFFF5FA),
        whitePieceStroke = Color(0xFF831843),
        blackPieceFill = Color(0xFF3A1A2B),
        blackPieceStroke = Color(0xFFFBCFE8),
        glFrameRgb = floatArrayOf(0.24f, 0.11f, 0.17f),
        glLightRgb = floatArrayOf(0.98f, 0.88f, 0.93f),
        glDarkRgb = floatArrayOf(0.61f, 0.35f, 0.46f),
        glWhitePieceRgb = floatArrayOf(0.99f, 0.94f, 0.96f),
        glBlackPieceRgb = floatArrayOf(0.25f, 0.11f, 0.19f),
        glAccentRgb = floatArrayOf(0.96f, 0.45f, 0.71f),
        shininess = 74f,
        textureStyle = BoardTextureStyle.MARBLE
    )
    BoardTheme.JADE_IMPERIAL -> BoardPalette(
        lightSquare = Color(0xFFD6ECE3),
        darkSquare = Color(0xFF1F6352),
        frameColor = Color(0xFF0A2A22),
        frameBorder = Color(0xFF6EE7B7),
        accent = Color(0xFF10B981),
        lastMoveTint = Color(0x556EE7B7),
        whitePieceFill = Color(0xFFF2FBF7),
        whitePieceStroke = Color(0xFF0F4035),
        blackPieceFill = Color(0xFF0E2922),
        blackPieceStroke = Color(0xFF6EE7B7),
        glFrameRgb = floatArrayOf(0.05f, 0.18f, 0.14f),
        glLightRgb = floatArrayOf(0.82f, 0.92f, 0.87f),
        glDarkRgb = floatArrayOf(0.12f, 0.39f, 0.32f),
        glWhitePieceRgb = floatArrayOf(0.93f, 0.98f, 0.95f),
        glBlackPieceRgb = floatArrayOf(0.08f, 0.21f, 0.17f),
        glAccentRgb = floatArrayOf(0.16f, 0.78f, 0.56f),
        shininess = 64f,
        textureStyle = BoardTextureStyle.MARBLE
    )
    BoardTheme.DESERT_SAND -> BoardPalette(
        lightSquare = Color(0xFFF5E6C8),
        darkSquare = Color(0xFFA97442),
        frameColor = Color(0xFF4B2E16),
        frameBorder = Color(0xFFFCD34D),
        accent = Color(0xFFF59E0B),
        lastMoveTint = Color(0x66FBBF24),
        whitePieceFill = Color(0xFFFFFBF0),
        whitePieceStroke = Color(0xFF633E1A),
        blackPieceFill = Color(0xFF3A2413),
        blackPieceStroke = Color(0xFFFDE68A),
        glFrameRgb = floatArrayOf(0.30f, 0.18f, 0.09f),
        glLightRgb = floatArrayOf(0.95f, 0.89f, 0.77f),
        glDarkRgb = floatArrayOf(0.66f, 0.45f, 0.26f),
        glWhitePieceRgb = floatArrayOf(0.98f, 0.95f, 0.88f),
        glBlackPieceRgb = floatArrayOf(0.24f, 0.15f, 0.08f),
        glAccentRgb = floatArrayOf(0.96f, 0.65f, 0.12f),
        shininess = 22f,
        textureStyle = BoardTextureStyle.STONE
    )
    BoardTheme.VOLCANIC_LAVA -> BoardPalette(
        lightSquare = Color(0xFF56433E),
        darkSquare = Color(0xFF1F1615),
        frameColor = Color(0xFF120B0A),
        frameBorder = Color(0xFFFB923C),
        accent = Color(0xFFF97316),
        lastMoveTint = Color(0x66F97316),
        whitePieceFill = Color(0xFFFEECE0),
        whitePieceStroke = Color(0xFF7C2D12),
        blackPieceFill = Color(0xFF1C1414),
        blackPieceStroke = Color(0xFFFB923C),
        glFrameRgb = floatArrayOf(0.08f, 0.05f, 0.05f),
        glLightRgb = floatArrayOf(0.34f, 0.26f, 0.24f),
        glDarkRgb = floatArrayOf(0.12f, 0.08f, 0.08f),
        glWhitePieceRgb = floatArrayOf(0.98f, 0.88f, 0.78f),
        glBlackPieceRgb = floatArrayOf(0.14f, 0.09f, 0.09f),
        glAccentRgb = floatArrayOf(0.98f, 0.46f, 0.10f),
        shininess = 40f,
        textureStyle = BoardTextureStyle.NEON
    )
    BoardTheme.MIDNIGHT_SAPPHIRE -> BoardPalette(
        lightSquare = Color(0xFF6482B5),
        darkSquare = Color(0xFF132345),
        frameColor = Color(0xFF091224),
        frameBorder = Color(0xFF60A5FA),
        accent = Color(0xFF3B82F6),
        lastMoveTint = Color(0x5560A5FA),
        whitePieceFill = Color(0xFFEFF6FF),
        whitePieceStroke = Color(0xFF1E3A8A),
        blackPieceFill = Color(0xFF0F1D3A),
        blackPieceStroke = Color(0xFF93C5FD),
        glFrameRgb = floatArrayOf(0.04f, 0.07f, 0.15f),
        glLightRgb = floatArrayOf(0.42f, 0.54f, 0.76f),
        glDarkRgb = floatArrayOf(0.08f, 0.14f, 0.28f),
        glWhitePieceRgb = floatArrayOf(0.92f, 0.96f, 1.0f),
        glBlackPieceRgb = floatArrayOf(0.09f, 0.15f, 0.28f),
        glAccentRgb = floatArrayOf(0.28f, 0.56f, 0.98f),
        shininess = 68f,
        textureStyle = BoardTextureStyle.GLASS
    )
    BoardTheme.BAMBOO_ZEN -> BoardPalette(
        lightSquare = Color(0xFFE8E4C5),
        darkSquare = Color(0xFF7D8B5B),
        frameColor = Color(0xFF333B22),
        frameBorder = Color(0xFFC8D69B),
        accent = Color(0xFF84CC16),
        lastMoveTint = Color(0x55A3E635),
        whitePieceFill = Color(0xFFFBF9EE),
        whitePieceStroke = Color(0xFF3F4A26),
        blackPieceFill = Color(0xFF2B311E),
        blackPieceStroke = Color(0xFFD9E6B0),
        glFrameRgb = floatArrayOf(0.20f, 0.24f, 0.14f),
        glLightRgb = floatArrayOf(0.90f, 0.88f, 0.76f),
        glDarkRgb = floatArrayOf(0.48f, 0.54f, 0.35f),
        glWhitePieceRgb = floatArrayOf(0.96f, 0.95f, 0.89f),
        glBlackPieceRgb = floatArrayOf(0.18f, 0.21f, 0.13f),
        glAccentRgb = floatArrayOf(0.56f, 0.80f, 0.16f),
        shininess = 24f,
        textureStyle = BoardTextureStyle.WOOD
    )
    BoardTheme.TITANIUM_PRO -> BoardPalette(
        lightSquare = Color(0xFFC2C9D2),
        darkSquare = Color(0xFF49525E),
        frameColor = Color(0xFF1E2329),
        frameBorder = Color(0xFFE2E8F0),
        accent = Color(0xFF38BDF8),
        lastMoveTint = Color(0x5538BDF8),
        whitePieceFill = Color(0xFFF8FAFC),
        whitePieceStroke = Color(0xFF334155),
        blackPieceFill = Color(0xFF272E38),
        blackPieceStroke = Color(0xFFCBD5E1),
        glFrameRgb = floatArrayOf(0.14f, 0.16f, 0.19f),
        glLightRgb = floatArrayOf(0.76f, 0.79f, 0.83f),
        glDarkRgb = floatArrayOf(0.28f, 0.32f, 0.37f),
        glWhitePieceRgb = floatArrayOf(0.94f, 0.96f, 0.98f),
        glBlackPieceRgb = floatArrayOf(0.18f, 0.21f, 0.26f),
        glAccentRgb = floatArrayOf(0.22f, 0.74f, 0.97f),
        shininess = 90f,
        textureStyle = BoardTextureStyle.STONE
    )
}

/** Realistic 3D chess table material styling */
data class TableStyle(
    val previewTop: Color,
    val previewTrim: Color,
    val glTopRgb: FloatArray,
    val glTrimRgb: FloatArray,
    val glLegRgb: FloatArray,
    val glFloorRgb: FloatArray,
    val glClockRgb: FloatArray,
    val glTextureMode: Float,
    val glShininess: Float,
    val isPedestal: Boolean = false
)

fun tableStyleFor(theme: TableTheme): TableStyle = when (theme) {
    TableTheme.WALNUT_CLUB -> TableStyle(
        previewTop = Color(0xFF5A3924),
        previewTrim = Color(0xFFCFA56A),
        glTopRgb = floatArrayOf(0.32f, 0.20f, 0.12f),
        glTrimRgb = floatArrayOf(0.76f, 0.60f, 0.36f),
        glLegRgb = floatArrayOf(0.22f, 0.13f, 0.08f),
        glFloorRgb = floatArrayOf(0.12f, 0.10f, 0.09f),
        glClockRgb = floatArrayOf(0.16f, 0.11f, 0.08f),
        glTextureMode = 1f,
        glShininess = 32f,
        isPedestal = true
    )
    TableTheme.OAK_CAFE -> TableStyle(
        previewTop = Color(0xFFA87A4E),
        previewTrim = Color(0xFF6B4729),
        glTopRgb = floatArrayOf(0.62f, 0.45f, 0.28f),
        glTrimRgb = floatArrayOf(0.38f, 0.25f, 0.15f),
        glLegRgb = floatArrayOf(0.32f, 0.22f, 0.14f),
        glFloorRgb = floatArrayOf(0.20f, 0.17f, 0.14f),
        glClockRgb = floatArrayOf(0.24f, 0.18f, 0.14f),
        glTextureMode = 1f,
        glShininess = 24f
    )
    TableTheme.MARBLE_LOUNGE -> TableStyle(
        previewTop = Color(0xFFDDE3EC),
        previewTrim = Color(0xFFC8A662),
        glTopRgb = floatArrayOf(0.84f, 0.86f, 0.89f),
        glTrimRgb = floatArrayOf(0.78f, 0.64f, 0.36f),
        glLegRgb = floatArrayOf(0.26f, 0.27f, 0.30f),
        glFloorRgb = floatArrayOf(0.18f, 0.19f, 0.22f),
        glClockRgb = floatArrayOf(0.18f, 0.20f, 0.24f),
        glTextureMode = 3f,
        glShininess = 68f,
        isPedestal = true
    )
    TableTheme.MAHOGANY_STUDY -> TableStyle(
        previewTop = Color(0xFF4F1D18),
        previewTrim = Color(0xFFD8AF6B),
        glTopRgb = floatArrayOf(0.28f, 0.10f, 0.08f),
        glTrimRgb = floatArrayOf(0.82f, 0.66f, 0.38f),
        glLegRgb = floatArrayOf(0.18f, 0.06f, 0.05f),
        glFloorRgb = floatArrayOf(0.10f, 0.08f, 0.08f),
        glClockRgb = floatArrayOf(0.15f, 0.07f, 0.06f),
        glTextureMode = 1f,
        glShininess = 46f,
        isPedestal = true
    )
    TableTheme.CYBER_DESK -> TableStyle(
        previewTop = Color(0xFF15192B),
        previewTrim = Color(0xFF22D3EE),
        glTopRgb = floatArrayOf(0.09f, 0.11f, 0.18f),
        glTrimRgb = floatArrayOf(0.16f, 0.82f, 0.94f),
        glLegRgb = floatArrayOf(0.07f, 0.08f, 0.12f),
        glFloorRgb = floatArrayOf(0.05f, 0.06f, 0.11f),
        glClockRgb = floatArrayOf(0.08f, 0.12f, 0.20f),
        glTextureMode = 2f,
        glShininess = 76f
    )
    TableTheme.BAMBOO_TATAMI -> TableStyle(
        previewTop = Color(0xFFB5A971),
        previewTrim = Color(0xFF535935),
        glTopRgb = floatArrayOf(0.68f, 0.63f, 0.41f),
        glTrimRgb = floatArrayOf(0.30f, 0.33f, 0.20f),
        glLegRgb = floatArrayOf(0.26f, 0.28f, 0.17f),
        glFloorRgb = floatArrayOf(0.18f, 0.19f, 0.14f),
        glClockRgb = floatArrayOf(0.24f, 0.25f, 0.16f),
        glTextureMode = 1f,
        glShininess = 20f
    )
    TableTheme.SLATE_ARENA -> TableStyle(
        previewTop = Color(0xFF333B46),
        previewTrim = Color(0xFF94A3B8),
        glTopRgb = floatArrayOf(0.20f, 0.23f, 0.28f),
        glTrimRgb = floatArrayOf(0.56f, 0.62f, 0.70f),
        glLegRgb = floatArrayOf(0.12f, 0.14f, 0.17f),
        glFloorRgb = floatArrayOf(0.09f, 0.10f, 0.12f),
        glClockRgb = floatArrayOf(0.13f, 0.15f, 0.18f),
        glTextureMode = 3f,
        glShininess = 40f
    )
    TableTheme.CREAM_STUDIO -> TableStyle(
        previewTop = Color(0xFFE7DFD1),
        previewTrim = Color(0xFF8C7A63),
        glTopRgb = floatArrayOf(0.87f, 0.84f, 0.78f),
        glTrimRgb = floatArrayOf(0.54f, 0.46f, 0.37f),
        glLegRgb = floatArrayOf(0.62f, 0.56f, 0.49f),
        glFloorRgb = floatArrayOf(0.75f, 0.72f, 0.68f),
        glClockRgb = floatArrayOf(0.26f, 0.24f, 0.22f),
        glTextureMode = 0f,
        glShininess = 26f
    )
}

/** Stylized 3D seated AI Robot opponent skin */
data class RobotStyle(
    val previewPrimary: Color,
    val previewSecondary: Color,
    val previewVisor: Color,
    val glPrimaryRgb: FloatArray,
    val glSecondaryRgb: FloatArray,
    val glVisorRgb: FloatArray,
    val glChairRgb: FloatArray,
    val glShininess: Float = 72f,
    val glMetallic: Float = 0.85f
)

fun robotStyleFor(skin: RobotSkin): RobotStyle = when (skin) {
    RobotSkin.CHROME_TITAN -> RobotStyle(
        previewPrimary = Color(0xFFCBD5E1),
        previewSecondary = Color(0xFF334155),
        previewVisor = Color(0xFF38BDF8),
        glPrimaryRgb = floatArrayOf(0.76f, 0.81f, 0.87f),
        glSecondaryRgb = floatArrayOf(0.20f, 0.25f, 0.32f),
        glVisorRgb = floatArrayOf(0.22f, 0.82f, 1.0f),
        glChairRgb = floatArrayOf(0.22f, 0.16f, 0.13f)
    )
    RobotSkin.CYBER_CYAN -> RobotStyle(
        previewPrimary = Color(0xFF1E293B),
        previewSecondary = Color(0xFF0E7490),
        previewVisor = Color(0xFF22D3EE),
        glPrimaryRgb = floatArrayOf(0.14f, 0.20f, 0.28f),
        glSecondaryRgb = floatArrayOf(0.08f, 0.48f, 0.60f),
        glVisorRgb = floatArrayOf(0.15f, 0.94f, 1.0f),
        glChairRgb = floatArrayOf(0.10f, 0.12f, 0.18f),
        glShininess = 88f
    )
    RobotSkin.GOLD_GRANDMASTER -> RobotStyle(
        previewPrimary = Color(0xFFE5B84B),
        previewSecondary = Color(0xFF423015),
        previewVisor = Color(0xFFFFF3C4),
        glPrimaryRgb = floatArrayOf(0.92f, 0.72f, 0.28f),
        glSecondaryRgb = floatArrayOf(0.26f, 0.19f, 0.08f),
        glVisorRgb = floatArrayOf(1.0f, 0.92f, 0.56f),
        glChairRgb = floatArrayOf(0.28f, 0.12f, 0.12f),
        glShininess = 96f
    )
    RobotSkin.OBSIDIAN_STEALTH -> RobotStyle(
        previewPrimary = Color(0xFF1F242D),
        previewSecondary = Color(0xFF475569),
        previewVisor = Color(0xFFEF4444),
        glPrimaryRgb = floatArrayOf(0.12f, 0.14f, 0.18f),
        glSecondaryRgb = floatArrayOf(0.32f, 0.36f, 0.43f),
        glVisorRgb = floatArrayOf(0.98f, 0.26f, 0.26f),
        glChairRgb = floatArrayOf(0.14f, 0.14f, 0.16f),
        glMetallic = 0.65f
    )
    RobotSkin.CRIMSON_MECHA -> RobotStyle(
        previewPrimary = Color(0xFFB91C1C),
        previewSecondary = Color(0xFF292524),
        previewVisor = Color(0xFFFBBF24),
        glPrimaryRgb = floatArrayOf(0.76f, 0.15f, 0.15f),
        glSecondaryRgb = floatArrayOf(0.18f, 0.17f, 0.16f),
        glVisorRgb = floatArrayOf(1.0f, 0.78f, 0.18f),
        glChairRgb = floatArrayOf(0.18f, 0.15f, 0.15f),
        glShininess = 80f
    )
    RobotSkin.SAKURA_ANDROID -> RobotStyle(
        previewPrimary = Color(0xFFFCE7F3),
        previewSecondary = Color(0xFFBE185D),
        previewVisor = Color(0xFFF472B6),
        glPrimaryRgb = floatArrayOf(0.96f, 0.86f, 0.92f),
        glSecondaryRgb = floatArrayOf(0.72f, 0.20f, 0.42f),
        glVisorRgb = floatArrayOf(1.0f, 0.48f, 0.78f),
        glChairRgb = floatArrayOf(0.26f, 0.18f, 0.24f),
        glMetallic = 0.50f
    )
    RobotSkin.EMERALD_SENTINEL -> RobotStyle(
        previewPrimary = Color(0xFF065F46),
        previewSecondary = Color(0xFF1F2937),
        previewVisor = Color(0xFF34D399),
        glPrimaryRgb = floatArrayOf(0.10f, 0.48f, 0.36f),
        glSecondaryRgb = floatArrayOf(0.16f, 0.20f, 0.25f),
        glVisorRgb = floatArrayOf(0.24f, 0.94f, 0.65f),
        glChairRgb = floatArrayOf(0.15f, 0.20f, 0.17f),
        glShininess = 76f
    )
    RobotSkin.RETRO_BRONZE -> RobotStyle(
        previewPrimary = Color(0xFFB48152),
        previewSecondary = Color(0xFF3B2A1A),
        previewVisor = Color(0xFF67E8F9),
        glPrimaryRgb = floatArrayOf(0.72f, 0.50f, 0.30f),
        glSecondaryRgb = floatArrayOf(0.26f, 0.18f, 0.11f),
        glVisorRgb = floatArrayOf(0.45f, 0.92f, 0.96f),
        glChairRgb = floatArrayOf(0.26f, 0.17f, 0.12f),
        glShininess = 58f
    )
}
