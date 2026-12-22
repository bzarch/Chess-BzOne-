package com.example.core.ui

import com.example.core.model.ChessPiece
import com.example.core.model.MoveRecord
import com.example.core.model.PieceColor
import com.example.core.model.PieceType
import com.example.core.model.Square

enum class CoordinateStyle(val id: String, val labelId: String, val labelEn: String) {
    OUTER_BOLD("OUTER_BOLD", "Tepi Jelas (A–H)", "Outer Bold (A–H)"),
    INNER("INNER", "Sudut Dalam", "Inner Corner"),
    OFF("OFF", "Mati", "Off");

    companion object {
        fun fromId(id: String): CoordinateStyle = entries.firstOrNull { it.id == id } ?: OUTER_BOLD
    }
}

enum class PieceLabelStyle(val id: String, val labelId: String, val labelEn: String) {
    OFF("OFF", "Mati", "Off"),
    CODE("CODE", "Kode (K/Q/R/B/N/P)", "Code (K/Q/R/B/N/P)"),
    SHORT_ID("SHORT_ID", "Kode ID (Rj/Rt/Bt)", "ID Code (Rj/Rt/Bt)"),
    NAME("NAME", "Nama (Raja/Ratu)", "Full Name");

    companion object {
        fun fromId(id: String): PieceLabelStyle = entries.firstOrNull { it.id == id } ?: OFF
    }
}

/**
 * Formats chess pieces, coordinates, and SAN moves into friendly Indonesian or international
 * chess language (e.g. Raja/King, Ratu/Menteri/Queen, Benteng/Rook, Gajah/Bishop, Kuda/Knight, Pion/Pawn).
 */
object ChessNotationFormatter {

    fun codeEn(type: PieceType): String = when (type) {
        PieceType.KING -> "K"
        PieceType.QUEEN -> "Q"
        PieceType.ROOK -> "R"
        PieceType.BISHOP -> "B"
        PieceType.KNIGHT -> "N"
        PieceType.PAWN -> "P"
        PieceType.ARCHBISHOP -> "A"
        PieceType.CHANCELLOR -> "C"
    }

    fun codeId(type: PieceType): String = when (type) {
        PieceType.KING -> "R"       // Raja
        PieceType.QUEEN -> "M"      // Menteri / Ratu
        PieceType.ROOK -> "B"       // Benteng
        PieceType.BISHOP -> "G"     // Gajah
        PieceType.KNIGHT -> "K"     // Kuda
        PieceType.PAWN -> "P"       // Pion
        PieceType.ARCHBISHOP -> "A"
        PieceType.CHANCELLOR -> "C"
    }

    fun shortLabelId(type: PieceType): String = when (type) {
        PieceType.KING -> "Rj"
        PieceType.QUEEN -> "Rt"
        PieceType.ROOK -> "Bt"
        PieceType.BISHOP -> "Gj"
        PieceType.KNIGHT -> "Kd"
        PieceType.PAWN -> "Pn"
        PieceType.ARCHBISHOP -> "Ar"
        PieceType.CHANCELLOR -> "Ch"
    }

    fun friendlyNameId(type: PieceType): String = when (type) {
        PieceType.KING -> "Raja"
        PieceType.QUEEN -> "Ratu (Menteri)"
        PieceType.ROOK -> "Benteng"
        PieceType.BISHOP -> "Gajah"
        PieceType.KNIGHT -> "Kuda"
        PieceType.PAWN -> "Pion"
        PieceType.ARCHBISHOP -> "Archbishop"
        PieceType.CHANCELLOR -> "Chancellor"
    }

    fun shortNameId(type: PieceType): String = when (type) {
        PieceType.KING -> "Raja"
        PieceType.QUEEN -> "Ratu"
        PieceType.ROOK -> "Benteng"
        PieceType.BISHOP -> "Gajah"
        PieceType.KNIGHT -> "Kuda"
        PieceType.PAWN -> "Pion"
        PieceType.ARCHBISHOP -> "Archb."
        PieceType.CHANCELLOR -> "Chanc."
    }

    fun pieceBadgeText(type: PieceType, style: PieceLabelStyle, useIndonesianNotation: Boolean): String? = when (style) {
        PieceLabelStyle.OFF -> null
        PieceLabelStyle.CODE -> if (useIndonesianNotation) codeId(type) else codeEn(type)
        PieceLabelStyle.SHORT_ID -> shortLabelId(type)
        PieceLabelStyle.NAME -> if (useIndonesianNotation) shortNameId(type) else type.displayNameEn
    }

    /** Converts standard international SAN (K/Q/R/B/N) to Indonesian chess notation (R/M/B/G/K) when requested. */
    fun formatSan(san: String, useIndonesianNotation: Boolean): String {
        if (!useIndonesianNotation || san.isEmpty()) return san
        if (san.startsWith("O-O")) return san
        val mapped = when (san[0]) {
            'K' -> 'R' // Raja
            'Q' -> 'M' // Menteri / Ratu
            'R' -> 'B' // Benteng
            'B' -> 'G' // Gajah
            'N' -> 'K' // Kuda
            else -> san[0]
        }
        val promoReplaced = san.substring(1)
            .replace("=Q", "=M")
            .replace("=R", "=B")
            .replace("=B", "=G")
            .replace("=N", "=K")
        return "$mapped$promoReplaced"
    }

    fun formatSquareUpper(square: Square): String = "${('A' + square.file)}${square.rank + 1}"

    fun describeSquareAndPiece(
        square: Square,
        piece: ChessPiece?,
        isIndonesian: Boolean,
        useIndonesianNotation: Boolean
    ): String {
        val sqLabel = formatSquareUpper(square)
        if (piece == null) {
            return if (isIndonesian) "Petak $sqLabel (Kosong)" else "Square $sqLabel (Empty)"
        }
        val sideLabel = if (isIndonesian) {
            if (piece.color == PieceColor.WHITE) "Putih" else "Hitam"
        } else {
            if (piece.color == PieceColor.WHITE) "White" else "Black"
        }
        val name = if (isIndonesian) {
            "${friendlyNameId(piece.type)} (${piece.type.displayNameEn})"
        } else {
            "${piece.type.displayNameEn} (${friendlyNameId(piece.type)})"
        }
        val code = if (useIndonesianNotation) codeId(piece.type) else codeEn(piece.type)
        return if (isIndonesian) {
            "Petak $sqLabel • $name $sideLabel [$code]"
        } else {
            "$sqLabel • $sideLabel $name [$code]"
        }
    }

    fun describeMoveReadable(
        move: com.example.core.model.ChessMove,
        pieceType: PieceType?,
        san: String = "",
        isIndonesian: Boolean = true
    ): String {
        if (move.isCastleKingSide) return if (isIndonesian) "Rokade Pendek (O-O)" else "Kingside Castle (O-O)"
        if (move.isCastleQueenSide) return if (isIndonesian) "Rokade Panjang (O-O-O)" else "Queenside Castle (O-O-O)"
        val pieceName = pieceType?.let {
            if (isIndonesian) shortNameId(it) else it.displayNameEn
        } ?: if (isIndonesian) "Bidak" else "Piece"
        val from = formatSquareUpper(move.from)
        val to = formatSquareUpper(move.to)
        val action = if (move.isCapture) {
            if (isIndonesian) "makan" else "takes"
        } else {
            "→"
        }
        val promo = move.promotion?.let {
            if (isIndonesian) " = ${shortNameId(it)}" else " = ${it.displayNameEn}"
        } ?: ""
        val suffix = when {
            san.endsWith("#") -> if (isIndonesian) " (Skakmat!)" else " (Checkmate!)"
            san.endsWith("+") -> if (isIndonesian) " (Skak!)" else " (Check!)"
            else -> ""
        }
        return "$pieceName: $from $action $to$promo$suffix"
    }

    /** Computes non-king material advantage for `side` (positive means ahead, in pawn points). */
    fun materialAdvantagePoints(board: Map<Square, ChessPiece>, side: PieceColor): Int {
        var whitePts = 0
        var blackPts = 0
        for (pc in board.values) {
            val pts = when (pc.type) {
                PieceType.PAWN -> 1
                PieceType.KNIGHT, PieceType.BISHOP -> 3
                PieceType.ROOK -> 5
                PieceType.ARCHBISHOP -> 6
                PieceType.CHANCELLOR -> 7
                PieceType.QUEEN -> 9
                PieceType.KING -> 0
            }
            if (pc.color == PieceColor.WHITE) whitePts += pts else blackPts += pts
        }
        return if (side == PieceColor.WHITE) whitePts - blackPts else blackPts - whitePts
    }
}
