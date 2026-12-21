package com.example.ai

import com.example.core.model.GameMode
import com.example.core.model.GameState
import com.example.engine.ChessEngine

data class OpeningLine(
    val id: String,
    val eco: String,
    val name: String,
    val descId: String,
    val descEn: String,
    val movesUci: List<String>,
    val movesSan: List<String>
)

object OpeningBook {

    val OPENINGS: List<OpeningLine> = listOf(
        OpeningLine(
            "italian", "C50", "Italian Game",
            "Pembukaan klasik yang cepat mengontrol pusat dan menekan titik f7.",
            "Classic opening developing rapidly and eyeing the weak f7 square.",
            listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "f8c5", "c2c3", "g8f6"),
            listOf("e4", "e5", "Nf3", "Nc6", "Bc4", "Bc5", "c3", "Nf6")
        ),
        OpeningLine(
            "ruy_lopez", "C60", "Ruy Lopez (Spanish)",
            "Salah satu pembukaan paling dalam dan strategis dalam sejarah catur.",
            "One of the richest strategic openings in chess history.",
            listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6", "b5a4", "g8f6"),
            listOf("e4", "e5", "Nf3", "Nc6", "Bb5", "a6", "Ba4", "Nf6")
        ),
        OpeningLine(
            "sicilian_najdorf", "B20", "Sicilian Defense",
            "Pertahanan asimetris paling tajam untuk melawan 1.e4.",
            "The sharpest asymmetrical counterattacking defense against 1.e4.",
            listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4", "g8f6"),
            listOf("e4", "c5", "Nf3", "d6", "d4", "cxd4", "Nxd4", "Nf6")
        ),
        OpeningLine(
            "queens_gambit", "D06", "Queen's Gambit",
            "Tekanan sentral kuat melawan 1...d5 dengan ruang gerak luas.",
            "Strong central pressure against 1...d5 offering a temporary pawn.",
            listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "g8f6", "c1g5", "f8e7"),
            listOf("d4", "d5", "c4", "e6", "Nc3", "Nf6", "Bg5", "Be7")
        ),
        OpeningLine(
            "london_system", "D02", "London System",
            "Struktur piramida solid dan mudah dipelajari untuk segala level.",
            "Rock-solid pyramid setup that is easy to learn at every level.",
            listOf("d2d4", "d7d5", "c1f4", "g8f6", "e2e3", "e7e6", "g1f3", "f8d6"),
            listOf("d4", "d5", "Bf4", "Nf6", "e3", "e6", "Nf3", "Bd6")
        ),
        OpeningLine(
            "french_defense", "C00", "French Defense",
            "Benteng pion kokoh yang menargetkan serangan balik ke pusat.",
            "Solid pawn chain inviting dynamic central counterplay.",
            listOf("e2e4", "e7e6", "d2d4", "d7d5", "b1c3", "g8f6", "c1g5", "f8e7"),
            listOf("e4", "e6", "d4", "d5", "Nc3", "Nf6", "Bg5", "Be7")
        ),
        OpeningLine(
            "caro_kann", "B10", "Caro-Kann Defense",
            "Pertahanan stabil dengan gajah petak terang aktif di luar rantai pion.",
            "Reliable defense keeping the light-squared bishop active.",
            listOf("e2e4", "c7c6", "d2d4", "d7d5", "b1c3", "d5e4", "c3e4", "c8f5"),
            listOf("e4", "c6", "d4", "d5", "Nc3", "dxe4", "Nxe4", "Bf5")
        ),
        OpeningLine(
            "scotch_game", "C45", "Scotch Game",
            "Membuka pusat lebih awal untuk permainan aktif dan penuh taktik.",
            "Breaks open the center early for lively tactical play.",
            listOf("e2e4", "e7e5", "g1f3", "b8c6", "d2d4", "e5d4", "f3d4", "g8f6"),
            listOf("e4", "e5", "Nf3", "Nc6", "d4", "exd4", "Nxd4", "Nf6")
        )
    )

    /** Looks up a legal opening-book continuation matching the current move history */
    fun findBookMoveUci(state: GameState): String? {
        if (state.mode != GameMode.STANDARD && state.mode != GameMode.BLITZ && state.mode != GameMode.RAPID) {
            return null
        }
        val played = state.history.map { it.move.toUci() }
        if (played.size >= 8) return null
        val matchingNext = OPENINGS
            .filter { op ->
                op.movesUci.size > played.size && op.movesUci.take(played.size) == played
            }
            .map { it.movesUci[played.size] }
            .distinct()
        if (matchingNext.isEmpty()) return null
        val legalUcis = ChessEngine.generateLegalMoves(state).map { it.toUci() }.toSet()
        val valid = matchingNext.filter { it in legalUcis }
        return if (valid.isNotEmpty()) valid.random() else null
    }
}
