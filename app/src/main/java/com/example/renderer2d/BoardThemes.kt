package com.example.renderer2d

import androidx.compose.ui.graphics.Color
import com.example.core.model.BoardTheme
import com.example.core.model.PieceTheme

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
        whiteTop = Color(0xFFFFF8E8),
        whiteBottom = Color(0xFFDCC398),
        whiteStroke = Color(0xFF5A3B1E),
        whiteSpec = Color(0xCCFFFFFF),
        blackTop = Color(0xFF4A3525),
        blackBottom = Color(0xFF1A110A),
        blackStroke = Color(0xFFD6B485),
        blackSpec = Color(0x66F5DEC0),
        glowWhite = null,
        glowBlack = null,
        glWhiteRgb = floatArrayOf(0.96f, 0.90f, 0.75f),
        glBlackRgb = floatArrayOf(0.22f, 0.14f, 0.09f),
        glShininess = 26f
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
}

fun paletteFor(theme: BoardTheme): BoardPalette = when (theme) {
    BoardTheme.OBSIDIAN -> BoardPalette(
        lightSquare = Color(0xFF2C405E),
        darkSquare = Color(0xFF10192A),
        frameColor = Color(0xFF0A111D),
        frameBorder = Color(0xFF22D3EE),
        accent = Color(0xFF22D3EE),
        lastMoveTint = Color(0x5522D3EE),
        whitePieceFill = Color(0xFFEAF4FF),
        whitePieceStroke = Color(0xFF38BDF8),
        blackPieceFill = Color(0xFF1E293B),
        blackPieceStroke = Color(0xFF8B5CF6),
        glFrameRgb = floatArrayOf(0.05f, 0.08f, 0.14f),
        glLightRgb = floatArrayOf(0.22f, 0.31f, 0.46f),
        glDarkRgb = floatArrayOf(0.07f, 0.11f, 0.19f),
        glWhitePieceRgb = floatArrayOf(0.86f, 0.92f, 0.99f),
        glBlackPieceRgb = floatArrayOf(0.14f, 0.19f, 0.30f),
        glAccentRgb = floatArrayOf(0.13f, 0.83f, 0.93f),
        shininess = 46f,
        textureStyle = BoardTextureStyle.GLASS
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
        lightSquare = Color(0xFFDDBB8E),
        darkSquare = Color(0xFF7B4D2B),
        frameColor = Color(0xFF3E2210),
        frameBorder = Color(0xFFC79C6D),
        accent = Color(0xFFF59E0B),
        lastMoveTint = Color(0x66FACC15),
        whitePieceFill = Color(0xFFFFF5E1),
        whitePieceStroke = Color(0xFF5C3A21),
        blackPieceFill = Color(0xFF3D2314),
        blackPieceStroke = Color(0xFFC79C6D),
        glFrameRgb = floatArrayOf(0.24f, 0.13f, 0.06f),
        glLightRgb = floatArrayOf(0.84f, 0.71f, 0.52f),
        glDarkRgb = floatArrayOf(0.46f, 0.28f, 0.14f),
        glWhitePieceRgb = floatArrayOf(0.95f, 0.90f, 0.78f),
        glBlackPieceRgb = floatArrayOf(0.24f, 0.14f, 0.08f),
        glAccentRgb = floatArrayOf(0.96f, 0.62f, 0.04f),
        shininess = 24f,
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
}
