package com.example.ai

import com.example.core.model.AiDifficulty
import com.example.core.model.AiPersonality
import com.example.core.model.ChessMove
import com.example.core.model.GameState

/**
 * V13.0 Difficulty Calibration Profile — cleanly separates tactical strength
 * from behavioral personality so BEGINNER/NOVICE genuinely play like beginners
 * while MASTER/CHAMPION remain sharp and accurate.
 */
data class DifficultyCalibrationProfile(
    val useQuiescence: Boolean,
    val useOpeningBook: Boolean,
    val quiescenceDepth: Int,
    val rootPoolSize: Int,
    val sampleChancePercent: Int,
    val temperatureCp: Int,
    val blunderChancePercent: Int
)

/**
 * 10 calibrated BZONE internal difficulty levels.
 * Ratings are internal BZONE scale estimates (NOT claimed FIDE ratings).
 */
enum class BzoneAiLevel(
    val levelIndex: Int,
    val title: String,
    val labelId: String,
    val searchDepth: Int,
    val thinkTimeMs: Long,
    val noiseCentipawns: Int,
    val errorChancePercent: Int,
    val endgameDepthBonus: Int,
    val internalRating: Int,
    val calibration: DifficultyCalibrationProfile
) {
    BEGINNER(
        1, "Beginner", "Pemula", 1, 140L, 420, 78, 0, 550,
        DifficultyCalibrationProfile(
            useQuiescence = false, useOpeningBook = false, quiescenceDepth = 0,
            rootPoolSize = 12, sampleChancePercent = 82, temperatureCp = 300, blunderChancePercent = 36
        )
    ),
    NOVICE(
        2, "Novice", "Pemula Lanjut", 1, 220L, 300, 62, 0, 720,
        DifficultyCalibrationProfile(
            useQuiescence = false, useOpeningBook = false, quiescenceDepth = 0,
            rootPoolSize = 10, sampleChancePercent = 66, temperatureCp = 220, blunderChancePercent = 24
        )
    ),
    APPRENTICE(
        3, "Apprentice", "Pelajar", 2, 320L, 210, 46, 0, 880,
        DifficultyCalibrationProfile(
            useQuiescence = false, useOpeningBook = false, quiescenceDepth = 0,
            rootPoolSize = 8, sampleChancePercent = 48, temperatureCp = 160, blunderChancePercent = 14
        )
    ),
    CASUAL(
        4, "Casual", "Santai", 2, 460L, 140, 32, 0, 1020,
        DifficultyCalibrationProfile(
            useQuiescence = true, useOpeningBook = false, quiescenceDepth = 1,
            rootPoolSize = 6, sampleChancePercent = 32, temperatureCp = 115, blunderChancePercent = 8
        )
    ),
    INTERMEDIATE(
        5, "Intermediate", "Menengah", 2, 650L, 75, 18, 1, 1180,
        DifficultyCalibrationProfile(
            useQuiescence = true, useOpeningBook = true, quiescenceDepth = 2,
            rootPoolSize = 4, sampleChancePercent = 18, temperatureCp = 70, blunderChancePercent = 4
        )
    ),
    ADVANCED(
        6, "Advanced", "Lanjutan", 3, 950L, 36, 9, 1, 1340,
        DifficultyCalibrationProfile(
            useQuiescence = true, useOpeningBook = true, quiescenceDepth = 3,
            rootPoolSize = 3, sampleChancePercent = 8, temperatureCp = 40, blunderChancePercent = 1
        )
    ),
    EXPERT(
        7, "Expert", "Pakar", 3, 1350L, 14, 4, 1, 1500,
        DifficultyCalibrationProfile(
            useQuiescence = true, useOpeningBook = true, quiescenceDepth = 3,
            rootPoolSize = 2, sampleChancePercent = 3, temperatureCp = 22, blunderChancePercent = 0
        )
    ),
    MASTER(
        8, "Master", "Master", 4, 1850L, 4, 1, 1, 1680,
        DifficultyCalibrationProfile(
            useQuiescence = true, useOpeningBook = true, quiescenceDepth = 3,
            rootPoolSize = 2, sampleChancePercent = 1, temperatureCp = 12, blunderChancePercent = 0
        )
    ),
    ELITE(
        9, "Elite", "Elit", 4, 2400L, 0, 0, 1, 1820,
        DifficultyCalibrationProfile(
            useQuiescence = true, useOpeningBook = true, quiescenceDepth = 3,
            rootPoolSize = 1, sampleChancePercent = 0, temperatureCp = 0, blunderChancePercent = 0
        )
    ),
    BZONE_CHAMPION(
        10, "BZONE Champion", "Juara BZONE", 5, 3200L, 0, 0, 1, 1980,
        DifficultyCalibrationProfile(
            useQuiescence = true, useOpeningBook = true, quiescenceDepth = 3,
            rootPoolSize = 1, sampleChancePercent = 0, temperatureCp = 0, blunderChancePercent = 0
        )
    );

    companion object {
        fun fromLegacy(difficulty: AiDifficulty, adaptiveLevel: Int = 5): BzoneAiLevel = when (difficulty) {
            AiDifficulty.BEGINNER -> BEGINNER
            AiDifficulty.EASY -> APPRENTICE
            AiDifficulty.MEDIUM -> INTERMEDIATE
            AiDifficulty.HARD -> ADVANCED
            AiDifficulty.EXPERT -> EXPERT
            AiDifficulty.MASTER -> MASTER
            AiDifficulty.ADAPTIVE -> entries[(adaptiveLevel.coerceIn(1, 10)) - 1]
        }
    }
}

enum class PerformanceProfile(
    val titleId: String,
    val titleEn: String,
    val maxDepthCap: Int,
    val maxThinkMsCap: Long,
    val maxTtEntries: Int,
    val descId: String
) {
    AUTO("Otomatis", "Auto", 4, 1800L, 24_576, "Menyesuaikan beban berdasarkan RAM dan mode baterai."),
    BATTERY_SAVER("Hemat Baterai", "Battery Saver", 2, 450L, 8_192, "Pencarian ringan dan grafis hemat daya."),
    BALANCED("Seimbang", "Balanced", 3, 1200L, 24_576, "Keseimbangan kualitas AI dan kelancaran UI."),
    PERFORMANCE("Performa", "Performance", 5, 3200L, 65_536, "Pencarian lebih dalam sesuai kemampuan perangkat."),
    CUSTOM("Kustom", "Custom", 5, 5000L, 65_536, "Atur kedalaman, waktu pikir, memori, dan FPS manual.")
}

/** 15 behavioral style parameters (0–100) that genuinely alter search & evaluation decisions. */
data class PersonalityProfile(
    val id: String,
    val name: String,
    val taglineId: String,
    val taglineEn: String,
    val aggression: Int = 50,
    val defense: Int = 50,
    val riskTolerance: Int = 50,
    val tacticalPreference: Int = 50,
    val positionalPreference: Int = 50,
    val kingSafety: Int = 50,
    val materialPreference: Int = 50,
    val sacrificePreference: Int = 30,
    val exchangePreference: Int = 50,
    val creativity: Int = 40,
    val patience: Int = 50,
    val consistency: Int = 75,
    val openingDiversity: Int = 45,
    val endgameSkill: Int = 60,
    val errorProbability: Int = 10,
    val isBuiltIn: Boolean = true,
    val versionLabel: String = "v5.0",
    val generation: Int = 0
) {
    fun clamped(): PersonalityProfile = copy(
        aggression = aggression.coerceIn(0, 100),
        defense = defense.coerceIn(0, 100),
        riskTolerance = riskTolerance.coerceIn(0, 100),
        tacticalPreference = tacticalPreference.coerceIn(0, 100),
        positionalPreference = positionalPreference.coerceIn(0, 100),
        kingSafety = kingSafety.coerceIn(0, 100),
        materialPreference = materialPreference.coerceIn(0, 100),
        sacrificePreference = sacrificePreference.coerceIn(0, 100),
        exchangePreference = exchangePreference.coerceIn(0, 100),
        creativity = creativity.coerceIn(0, 100),
        patience = patience.coerceIn(0, 100),
        consistency = consistency.coerceIn(0, 100),
        openingDiversity = openingDiversity.coerceIn(0, 100),
        endgameSkill = endgameSkill.coerceIn(0, 100),
        errorProbability = errorProbability.coerceIn(0, 100)
    )

    fun toCompactString(): String = listOf(
        aggression, defense, riskTolerance, tacticalPreference, positionalPreference,
        kingSafety, materialPreference, sacrificePreference, exchangePreference,
        creativity, patience, consistency, openingDiversity, endgameSkill, errorProbability
    ).joinToString(",")

    companion object {
        fun fromCompactString(id: String, name: String, raw: String, taglineId: String = "Karakter Kustom"): PersonalityProfile {
            val v = raw.split(',').mapNotNull { it.trim().toIntOrNull() }
            fun at(i: Int, def: Int) = v.getOrElse(i) { def }.coerceIn(0, 100)
            return PersonalityProfile(
                id = id,
                name = name,
                taglineId = taglineId,
                taglineEn = "Custom AI profile",
                aggression = at(0, 50),
                defense = at(1, 50),
                riskTolerance = at(2, 50),
                tacticalPreference = at(3, 50),
                positionalPreference = at(4, 50),
                kingSafety = at(5, 50),
                materialPreference = at(6, 50),
                sacrificePreference = at(7, 30),
                exchangePreference = at(8, 50),
                creativity = at(9, 40),
                patience = at(10, 50),
                consistency = at(11, 75),
                openingDiversity = at(12, 45),
                endgameSkill = at(13, 60),
                errorProbability = at(14, 10),
                isBuiltIn = false
            )
        }

        val BZ_TITAN = PersonalityProfile(
            id = "bz_titan",
            name = "BZ TITAN",
            taglineId = "Agresif, menekan raja lawan, dan gemar membuka jalur serangan.",
            taglineEn = "Aggressive king hunter who favors open lines and initiative.",
            aggression = 92, defense = 32, riskTolerance = 80, tacticalPreference = 82,
            positionalPreference = 48, kingSafety = 42, materialPreference = 58, sacrificePreference = 65,
            exchangePreference = 45, creativity = 60, patience = 30, consistency = 72,
            openingDiversity = 55, endgameSkill = 62, errorProbability = 8
        )

        val BZ_SHADOW = PersonalityProfile(
            id = "bz_shadow",
            name = "BZ SHADOW",
            taglineId = "Defensif, menjaga keamanan raja, menunggu celah untuk serangan balik.",
            taglineEn = "Defensive fortress builder waiting for counter-attack chances.",
            aggression = 28, defense = 92, riskTolerance = 22, tacticalPreference = 55,
            positionalPreference = 76, kingSafety = 94, materialPreference = 78, sacrificePreference = 12,
            exchangePreference = 66, creativity = 30, patience = 90, consistency = 88,
            openingDiversity = 35, endgameSkill = 74, errorProbability = 5
        )

        val BZ_STRATEGIST = PersonalityProfile(
            id = "bz_strategist",
            name = "BZ STRATEGIST",
            taglineId = "Menguasai pusat, struktur pion rapi, dan rencana jangka panjang.",
            taglineEn = "Positional planner focused on center control and pawn structure.",
            aggression = 45, defense = 70, riskTolerance = 38, tacticalPreference = 52,
            positionalPreference = 95, kingSafety = 74, materialPreference = 68, sacrificePreference = 24,
            exchangePreference = 52, creativity = 45, patience = 88, consistency = 90,
            openingDiversity = 50, endgameSkill = 86, errorProbability = 4
        )

        val BZ_GAMBIT = PersonalityProfile(
            id = "bz_gambit",
            name = "BZ GAMBIT",
            taglineId = "Menyukai komplikasi taktis dan pengorbanan material demi inisiatif.",
            taglineEn = "Tactical gambler embracing sharp sacrifices for initiative.",
            aggression = 86, defense = 28, riskTolerance = 94, tacticalPreference = 95,
            positionalPreference = 38, kingSafety = 36, materialPreference = 38, sacrificePreference = 88,
            exchangePreference = 35, creativity = 90, patience = 24, consistency = 58,
            openingDiversity = 82, endgameSkill = 55, errorProbability = 14
        )

        val BZ_HUMAN = PersonalityProfile(
            id = "bz_human",
            name = "BZ HUMAN",
            taglineId = "Gaya alami manusia dengan variasi pembukaan dan celah manusiawi.",
            taglineEn = "Natural human tendencies with varied openings and realistic slips.",
            aggression = 58, defense = 54, riskTolerance = 56, tacticalPreference = 58,
            positionalPreference = 55, kingSafety = 60, materialPreference = 64, sacrificePreference = 34,
            exchangePreference = 54, creativity = 72, patience = 52, consistency = 55,
            openingDiversity = 86, endgameSkill = 58, errorProbability = 22
        )

        val BZ_MASTER = PersonalityProfile(
            id = "bz_master",
            name = "BZ MASTER",
            taglineId = "Akurasi tinggi, perhitungan dalam, dan disiplin endgame ketat.",
            taglineEn = "High-precision play with disciplined endgame technique.",
            aggression = 60, defense = 78, riskTolerance = 42, tacticalPreference = 86,
            positionalPreference = 88, kingSafety = 84, materialPreference = 82, sacrificePreference = 35,
            exchangePreference = 60, creativity = 36, patience = 82, consistency = 96,
            openingDiversity = 42, endgameSkill = 95, errorProbability = 1
        )

        val BZ_EVOLUTION = PersonalityProfile(
            id = "bz_evolution",
            name = "BZ EVOLUTION",
            taglineId = "Menggunakan parameter evaluasi hasil mutasi dan validasi lokal.",
            taglineEn = "Evolves its evaluation weights through local self-play validation.",
            aggression = 62, defense = 64, riskTolerance = 50, tacticalPreference = 74,
            positionalPreference = 76, kingSafety = 72, materialPreference = 72, sacrificePreference = 38,
            exchangePreference = 54, creativity = 48, patience = 68, consistency = 86,
            openingDiversity = 52, endgameSkill = 80, errorProbability = 3,
            versionLabel = "Gen 0", generation = 0
        )

        val BUILT_IN: List<PersonalityProfile> = listOf(
            BZ_TITAN, BZ_SHADOW, BZ_STRATEGIST, BZ_GAMBIT, BZ_HUMAN, BZ_MASTER, BZ_EVOLUTION
        )

        fun fromLegacy(p: AiPersonality): PersonalityProfile = when (p) {
            AiPersonality.BALANCED -> BZ_STRATEGIST
            AiPersonality.AGGRESSIVE -> BZ_TITAN
            AiPersonality.DEFENSIVE -> BZ_SHADOW
            AiPersonality.TACTICAL -> BZ_GAMBIT
            AiPersonality.POSITIONAL -> BZ_STRATEGIST
            AiPersonality.RANDOMIZED -> BZ_HUMAN
        }
    }
}

/** Trainable classic evaluation weights persisted locally in Room / JSON. */
data class EvalWeights(
    val pawnValue: Int = 100,
    val knightValue: Int = 320,
    val bishopValue: Int = 335,
    val rookValue: Int = 500,
    val queenValue: Int = 920,
    val centerControl: Int = 14,
    val mobilityWeight: Int = 5,
    val kingSafetyShield: Int = 18,
    val bishopPairBonus: Int = 34,
    val passedPawnScale: Int = 14,
    val isolatedPawnPenalty: Int = 14,
    val doubledPawnPenalty: Int = 12,
    val rookOpenFileBonus: Int = 22,
    val rookSeventhBonus: Int = 24,
    val endgameKingCenter: Int = 14,
    val checkBonus: Int = 26
) {
    fun clamped(): EvalWeights = copy(
        pawnValue = pawnValue.coerceIn(75, 130),
        knightValue = knightValue.coerceIn(260, 390),
        bishopValue = bishopValue.coerceIn(270, 410),
        rookValue = rookValue.coerceIn(420, 600),
        queenValue = queenValue.coerceIn(780, 1100),
        centerControl = centerControl.coerceIn(2, 40),
        mobilityWeight = mobilityWeight.coerceIn(0, 18),
        kingSafetyShield = kingSafetyShield.coerceIn(0, 45),
        bishopPairBonus = bishopPairBonus.coerceIn(0, 80),
        passedPawnScale = passedPawnScale.coerceIn(2, 35),
        isolatedPawnPenalty = isolatedPawnPenalty.coerceIn(0, 35),
        doubledPawnPenalty = doubledPawnPenalty.coerceIn(0, 35),
        rookOpenFileBonus = rookOpenFileBonus.coerceIn(0, 50),
        rookSeventhBonus = rookSeventhBonus.coerceIn(0, 50),
        endgameKingCenter = endgameKingCenter.coerceIn(0, 35),
        checkBonus = checkBonus.coerceIn(0, 75)
    )

    fun toCompactString(): String = listOf(
        pawnValue, knightValue, bishopValue, rookValue, queenValue,
        centerControl, mobilityWeight, kingSafetyShield, bishopPairBonus,
        passedPawnScale, isolatedPawnPenalty, doubledPawnPenalty,
        rookOpenFileBonus, rookSeventhBonus, endgameKingCenter, checkBonus
    ).joinToString(",")

    companion object {
        val DEFAULT = EvalWeights()

        fun fromCompactString(raw: String): EvalWeights {
            val v = raw.split(',').mapNotNull { it.trim().toIntOrNull() }
            if (v.size < 16) return DEFAULT
            return EvalWeights(
                pawnValue = v[0], knightValue = v[1], bishopValue = v[2], rookValue = v[3], queenValue = v[4],
                centerControl = v[5], mobilityWeight = v[6], kingSafetyShield = v[7], bishopPairBonus = v[8],
                passedPawnScale = v[9], isolatedPawnPenalty = v[10], doubledPawnPenalty = v[11],
                rookOpenFileBonus = v[12], rookSeventhBonus = v[13], endgameKingCenter = v[14], checkBonus = v[15]
            ).clamped()
        }
    }
}

data class PvLine(
    val move: ChessMove,
    val uci: String,
    val scoreCp: Int,
    val pvUci: List<String>
)

data class SearchResult(
    val bestMove: ChessMove?,
    val scoreCp: Int,
    val depthReached: Int,
    val nodes: Long,
    val elapsedMs: Long,
    val nps: Long,
    val principalVariation: List<String> = emptyList(),
    val multiPv: List<PvLine> = emptyList(),
    val usedBook: Boolean = false
)

/** Clean replaceable evaluator contract so a future quantized neural evaluator can plug in cleanly. */
interface PositionEvaluatorContract {
    val name: String
    val isNeuralActive: Boolean
    fun evaluateSideToMove(state: GameState, profile: PersonalityProfile, weights: EvalWeights): Int
}

/** Honest neural evaluator descriptor — never claims neural inference is active without a verified model. */
class OptionalNeuralEvaluator(
    private val fallback: PositionEvaluatorContract,
    val modelVersion: String? = null,
    val isModelLoaded: Boolean = false
) : PositionEvaluatorContract {
    override val name: String = if (isModelLoaded && modelVersion != null) "Neural ($modelVersion)" else "Classical Fallback (No Neural Model)"
    override val isNeuralActive: Boolean = isModelLoaded && modelVersion != null

    override fun evaluateSideToMove(state: GameState, profile: PersonalityProfile, weights: EvalWeights): Int {
        // No bundled quantized neural weights shipped in V5.0; honestly delegate to classical evaluator.
        return fallback.evaluateSideToMove(state, profile, weights)
    }
}
