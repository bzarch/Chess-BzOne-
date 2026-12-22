package com.example.storage

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import kotlin.math.pow
import kotlin.math.roundToInt

@Entity(tableName = "match_history")
data class MatchRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val modeId: String,
    val result: String, // WIN, LOSS, DRAW
    val opponentLabel: String,
    val movesCount: Int,
    val pgn: String,
    val finalFen: String,
    val playedAtMs: Long = System.currentTimeMillis(),
    val xpEarned: Int = 0,
    val isFavorite: Int = 0
)

@Entity(tableName = "save_slots")
data class SaveSlotEntity(
    @PrimaryKey val slotId: Int,
    val label: String,
    val modeId: String,
    val fen: String,
    val pgnMoves: String,
    val playerSide: String,
    val whiteTimeSec: Int,
    val blackTimeSec: Int,
    val aiDifficulty: String,
    val aiPersonality: String,
    val bossStage: Int = 1,
    val survivalWave: Int = 1,
    val savedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_game")
data class SavedGameEntity(
    @PrimaryKey val id: Int = 1,
    val modeId: String,
    val fen: String,
    val pgnMoves: String,
    val playerSide: String, // WHITE, BLACK
    val whiteTimeSec: Int,
    val blackTimeSec: Int,
    val aiDifficulty: String,
    val aiPersonality: String,
    val bossStage: Int = 1,
    val survivalWave: Int = 1,
    val savedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Commander",
    val avatarIndex: Int = 0,
    val xp: Int = 0,
    val totalMatches: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val puzzlesSolved: Int = 0,
    val puzzleStreak: Int = 0,
    val highestBossStage: Int = 1,
    val highestSurvivalWave: Int = 1,
    val favoriteMode: String = "STANDARD",
    val favoriteTheme: String = "obsidian",
    val unlockedAchievementsCsv: String = "",
    val playedVariantsCsv: String = "",
    val eloRating: Int = 1000,
    val eloHistoryCsv: String = "1000",
    val missedPuzzleIdsCsv: String = "",
    val completedAcademyIdsCsv: String = ""
)

@Entity(tableName = "solved_puzzles")
data class SolvedPuzzleEntity(
    @PrimaryKey val puzzleId: String,
    val solvedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_characters")
data class AiCharacterEntity(
    @PrimaryKey val id: String,
    val name: String,
    val taglineId: String,
    val isBuiltIn: Int = 0,
    val generation: Int = 0,
    val versionLabel: String = "v5.0",
    val eloRating: Int = 1200,
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0,
    val avgThinkMs: Long = 0L,
    val personalityCsv: String,
    val weightsCsv: String,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "evolution_generations")
data class EvolutionGenerationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val generationNumber: Int,
    val parentId: String,
    val candidateId: String,
    val weightsCsv: String,
    val trainScorePct: Int,
    val validationScorePct: Int,
    val validationGames: Int,
    val verdict: String, // VERIFIED_PROMOTED, UNVERIFIED, REJECTED
    val summaryId: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "tournament_records")
data class TournamentRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val modeName: String,
    val participantCount: Int,
    val winnerName: String,
    val gamesPlayed: Int,
    val standingsSummary: String,
    val seed: Long,
    val completedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "player_learning")
data class PlayerLearningEntity(
    @PrimaryKey val id: Int = 1,
    val gamesAnalyzed: Int = 0,
    val favoriteOpeningsCsv: String = "",
    val totalBlunders: Int = 0,
    val totalMistakes: Int = 0,
    val openingAvgCpLoss: Int = 0,
    val middlegameAvgCpLoss: Int = 0,
    val endgameAvgCpLoss: Int = 0,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Dao
interface BzoneDao {
    @Query("SELECT * FROM match_history ORDER BY playedAtMs DESC LIMIT 100")
    fun observeMatchHistory(): Flow<List<MatchRecordEntity>>

    @Insert
    suspend fun insertMatch(match: MatchRecordEntity)

    @Query("DELETE FROM match_history")
    suspend fun clearMatchHistory()

    @Query("SELECT * FROM saved_game WHERE id = 1")
    fun observeSavedGame(): Flow<SavedGameEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGame(entity: SavedGameEntity)

    @Query("DELETE FROM saved_game WHERE id = 1")
    suspend fun clearSavedGame()

    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("SELECT puzzleId FROM solved_puzzles")
    fun observeSolvedPuzzleIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markPuzzleSolved(entity: SolvedPuzzleEntity)
    @Query("UPDATE match_history SET isFavorite = :favorite WHERE id = :id")
    suspend fun setMatchFavorite(id: Long, favorite: Int)

    @Query("SELECT * FROM save_slots ORDER BY slotId ASC")
    fun observeSaveSlots(): Flow<List<SaveSlotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSaveSlot(slot: SaveSlotEntity)

    @Query("DELETE FROM save_slots WHERE slotId = :slotId")
    suspend fun deleteSaveSlot(slotId: Int)

    // V5 AI Characters, Evolution, Tournaments & Player Learning
    @Query("SELECT * FROM ai_characters ORDER BY eloRating DESC, name ASC")
    fun observeAiCharacters(): Flow<List<AiCharacterEntity>>

    @Query("SELECT * FROM ai_characters WHERE id = :id")
    suspend fun getAiCharacterOnce(id: String): AiCharacterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAiCharacter(entity: AiCharacterEntity)

    @Query("DELETE FROM ai_characters WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomAiCharacter(id: String)

    @Query("SELECT * FROM evolution_generations ORDER BY generationNumber DESC, id DESC LIMIT 50")
    fun observeEvolutionGenerations(): Flow<List<EvolutionGenerationEntity>>

    @Insert
    suspend fun insertEvolutionGeneration(entity: EvolutionGenerationEntity)

    @Query("SELECT * FROM tournament_records ORDER BY completedAtMs DESC LIMIT 30")
    fun observeTournamentRecords(): Flow<List<TournamentRecordEntity>>

    @Insert
    suspend fun insertTournamentRecord(entity: TournamentRecordEntity)

    @Query("SELECT * FROM player_learning WHERE id = 1")
    fun observePlayerLearning(): Flow<PlayerLearningEntity?>

    @Query("SELECT * FROM player_learning WHERE id = 1")
    suspend fun getPlayerLearningOnce(): PlayerLearningEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayerLearning(entity: PlayerLearningEntity)

    @Query("DELETE FROM player_learning")
    suspend fun clearPlayerLearning()
}

@Database(
    entities = [
        MatchRecordEntity::class,
        SavedGameEntity::class,
        SaveSlotEntity::class,
        PlayerProfileEntity::class,
        SolvedPuzzleEntity::class,
        AiCharacterEntity::class,
        EvolutionGenerationEntity::class,
        TournamentRecordEntity::class,
        PlayerLearningEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class BzoneDatabase : RoomDatabase() {
    abstract fun bzoneDao(): BzoneDao

    companion object {
        @Volatile
        private var INSTANCE: BzoneDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_profile ADD COLUMN eloRating INTEGER NOT NULL DEFAULT 1000")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN eloHistoryCsv TEXT NOT NULL DEFAULT '1000'")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN missedPuzzleIdsCsv TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE match_history ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN completedAcademyIdsCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS save_slots (
                        slotId INTEGER NOT NULL PRIMARY KEY,
                        label TEXT NOT NULL,
                        modeId TEXT NOT NULL,
                        fen TEXT NOT NULL,
                        pgnMoves TEXT NOT NULL,
                        playerSide TEXT NOT NULL,
                        whiteTimeSec INTEGER NOT NULL,
                        blackTimeSec INTEGER NOT NULL,
                        aiDifficulty TEXT NOT NULL,
                        aiPersonality TEXT NOT NULL,
                        bossStage INTEGER NOT NULL DEFAULT 1,
                        survivalWave INTEGER NOT NULL DEFAULT 1,
                        savedAtMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS ai_characters (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        taglineId TEXT NOT NULL,
                        isBuiltIn INTEGER NOT NULL DEFAULT 0,
                        generation INTEGER NOT NULL DEFAULT 0,
                        versionLabel TEXT NOT NULL,
                        eloRating INTEGER NOT NULL DEFAULT 1200,
                        wins INTEGER NOT NULL DEFAULT 0,
                        draws INTEGER NOT NULL DEFAULT 0,
                        losses INTEGER NOT NULL DEFAULT 0,
                        avgThinkMs INTEGER NOT NULL DEFAULT 0,
                        personalityCsv TEXT NOT NULL,
                        weightsCsv TEXT NOT NULL,
                        updatedAtMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS evolution_generations (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        generationNumber INTEGER NOT NULL,
                        parentId TEXT NOT NULL,
                        candidateId TEXT NOT NULL,
                        weightsCsv TEXT NOT NULL,
                        trainScorePct INTEGER NOT NULL,
                        validationScorePct INTEGER NOT NULL,
                        validationGames INTEGER NOT NULL,
                        verdict TEXT NOT NULL,
                        summaryId TEXT NOT NULL,
                        createdAtMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS tournament_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        modeName TEXT NOT NULL,
                        participantCount INTEGER NOT NULL,
                        winnerName TEXT NOT NULL,
                        gamesPlayed INTEGER NOT NULL,
                        standingsSummary TEXT NOT NULL,
                        seed INTEGER NOT NULL,
                        completedAtMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS player_learning (
                        id INTEGER NOT NULL PRIMARY KEY,
                        gamesAnalyzed INTEGER NOT NULL DEFAULT 0,
                        favoriteOpeningsCsv TEXT NOT NULL DEFAULT '',
                        totalBlunders INTEGER NOT NULL DEFAULT 0,
                        totalMistakes INTEGER NOT NULL DEFAULT 0,
                        openingAvgCpLoss INTEGER NOT NULL DEFAULT 0,
                        middlegameAvgCpLoss INTEGER NOT NULL DEFAULT 0,
                        endgameAvgCpLoss INTEGER NOT NULL DEFAULT 0,
                        updatedAtMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): BzoneDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BzoneDatabase::class.java,
                    "bzone_chess_offline.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build().also { INSTANCE = it }
            }
    }
}

object EloCalculator {
    fun opponentRatingForLevel(level: Int): Int = when (level) {
        1 -> 700
        2 -> 950
        3 -> 1200
        4 -> 1500
        else -> 1800
    }

    /** Computes updated Elo rating using standard K=24 logistic expectation */
    fun computeNewElo(currentElo: Int, opponentElo: Int, score: Double, kFactor: Int = 24): Int {
        val expected = 1.0 / (1.0 + 10.0.pow((opponentElo - currentElo) / 400.0))
        val delta = (kFactor * (score - expected)).roundToInt()
        return (currentElo + delta).coerceIn(100, 3200)
    }
}

class BzoneRepository(private val dao: BzoneDao) {
    val matchHistory: Flow<List<MatchRecordEntity>> = dao.observeMatchHistory()
    val savedGame: Flow<SavedGameEntity?> = dao.observeSavedGame()
    val saveSlots: Flow<List<SaveSlotEntity>> = dao.observeSaveSlots()
    val profile: Flow<PlayerProfileEntity?> = dao.observeProfile()
    val solvedPuzzleIds: Flow<List<String>> = dao.observeSolvedPuzzleIds()
    val aiCharacters: Flow<List<AiCharacterEntity>> = dao.observeAiCharacters()
    val evolutionGenerations: Flow<List<EvolutionGenerationEntity>> = dao.observeEvolutionGenerations()
    val tournamentRecords: Flow<List<TournamentRecordEntity>> = dao.observeTournamentRecords()
    val playerLearning: Flow<PlayerLearningEntity?> = dao.observePlayerLearning()

    suspend fun ensureProfile() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(PlayerProfileEntity())
        }
    }

    suspend fun updateProfileName(name: String, avatarIndex: Int) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(current.copy(displayName = name.ifBlank { "Commander" }, avatarIndex = avatarIndex))
    }

    suspend fun updateFavoriteTheme(themeId: String) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(current.copy(favoriteTheme = themeId))
    }

    suspend fun saveOngoingGame(entity: SavedGameEntity) = dao.saveGame(entity)
    suspend fun clearOngoingGame() = dao.clearSavedGame()

    suspend fun recordMatchCompleted(
        modeId: String,
        result: String,
        opponentLabel: String,
        movesCount: Int,
        pgn: String,
        finalFen: String,
        xpEarned: Int,
        isVariant: Boolean,
        isBzoneArena: Boolean,
        opponentElo: Int? = null,
        nextBossStage: Int? = null,
        nextSurvivalWave: Int? = null
    ) {
        dao.insertMatch(
            MatchRecordEntity(
                modeId = modeId,
                result = result,
                opponentLabel = opponentLabel,
                movesCount = movesCount,
                pgn = pgn,
                finalFen = finalFen,
                xpEarned = xpEarned
            )
        )
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        val isWin = result == "WIN"
        val isLoss = result == "LOSS"
        val isDraw = result == "DRAW"
        val newStreak = if (isWin) p.currentStreak + 1 else 0
        val newBest = maxOf(p.bestStreak, newStreak)
        val newTotal = p.totalMatches + 1
        val playedSet = p.playedVariantsCsv.split(',').filter { it.isNotBlank() }.toMutableSet()
        if (isVariant) playedSet.add(modeId)

        val ach = p.unlockedAchievementsCsv.split(',').filter { it.isNotBlank() }.toMutableSet()
        if (isWin) ach.add("first_win")
        if (newBest >= 3) ach.add("streak_3")
        if (playedSet.size >= 3) ach.add("variant_explorer")
        if (isWin && isBzoneArena) ach.add("bzone_hero")
        if (newTotal >= 10) ach.add("veteran_10")

        val score = if (isWin) 1.0 else if (isDraw) 0.5 else 0.0
        val nextElo = if (opponentElo != null) EloCalculator.computeNewElo(p.eloRating, opponentElo, score) else p.eloRating
        val nextEloHistory = if (opponentElo != null) {
            val hist = p.eloHistoryCsv.split(',').mapNotNull { it.trim().toIntOrNull() }.toMutableList()
            if (hist.isEmpty()) hist.add(p.eloRating)
            hist.add(nextElo)
            hist.takeLast(20).joinToString(",")
        } else p.eloHistoryCsv

        dao.upsertProfile(
            p.copy(
                xp = p.xp + xpEarned,
                totalMatches = newTotal,
                wins = p.wins + if (isWin) 1 else 0,
                losses = p.losses + if (isLoss) 1 else 0,
                draws = p.draws + if (isDraw) 1 else 0,
                currentStreak = newStreak,
                bestStreak = newBest,
                favoriteMode = modeId,
                highestBossStage = maxOf(p.highestBossStage, nextBossStage ?: p.highestBossStage),
                highestSurvivalWave = maxOf(p.highestSurvivalWave, nextSurvivalWave ?: p.highestSurvivalWave),
                playedVariantsCsv = playedSet.joinToString(","),
                unlockedAchievementsCsv = ach.joinToString(","),
                eloRating = nextElo,
                eloHistoryCsv = nextEloHistory
            )
        )
    }

    suspend fun recordPuzzleSolved(puzzleId: String, xpReward: Int) {
        dao.markPuzzleSolved(SolvedPuzzleEntity(puzzleId))
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        val newSolved = p.puzzlesSolved + 1
        val ach = p.unlockedAchievementsCsv.split(',').filter { it.isNotBlank() }.toMutableSet()
        if (newSolved >= 5) ach.add("puzzle_5")
        val missed = p.missedPuzzleIdsCsv.split(',').filter { it.isNotBlank() && it != puzzleId }
        dao.upsertProfile(
            p.copy(
                xp = p.xp + xpReward,
                puzzlesSolved = newSolved,
                puzzleStreak = p.puzzleStreak + 1,
                unlockedAchievementsCsv = ach.joinToString(","),
                missedPuzzleIdsCsv = missed.joinToString(",")
            )
        )
    }

    suspend fun recordPuzzleMissed(puzzleId: String) {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        val missed = p.missedPuzzleIdsCsv.split(',').filter { it.isNotBlank() }.toMutableSet()
        missed.add(puzzleId)
        dao.upsertProfile(p.copy(puzzleStreak = 0, missedPuzzleIdsCsv = missed.joinToString(",")))
    }

    suspend fun resetPuzzleStreak() {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(p.copy(puzzleStreak = 0))
    }

    suspend fun toggleFavoriteMatch(id: Long, favorite: Boolean) {
        dao.setMatchFavorite(id, if (favorite) 1 else 0)
    }

    suspend fun saveGameToSlot(slot: SaveSlotEntity) {
        dao.upsertSaveSlot(slot)
    }

    suspend fun deleteSaveSlot(slotId: Int) {
        dao.deleteSaveSlot(slotId)
    }

    suspend fun clearMatchHistory() {
        dao.clearMatchHistory()
    }

    suspend fun markAcademyCompleted(lessonId: String, xpReward: Int) {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        val done = p.completedAcademyIdsCsv.split(',').filter { it.isNotBlank() }.toMutableSet()
        val newlyAdded = done.add(lessonId)
        dao.upsertProfile(
            p.copy(
                xp = if (newlyAdded) p.xp + xpReward else p.xp,
                completedAcademyIdsCsv = done.joinToString(",")
            )
        )
    }

    // ---- V5 AI Characters, Evolution, Tournaments & Learning ----
    suspend fun upsertAiCharacter(entity: AiCharacterEntity) = dao.upsertAiCharacter(entity)
    suspend fun getAiCharacterOnce(id: String): AiCharacterEntity? = dao.getAiCharacterOnce(id)
    suspend fun deleteCustomAiCharacter(id: String) = dao.deleteCustomAiCharacter(id)
    suspend fun recordEvolutionGeneration(entity: EvolutionGenerationEntity) = dao.insertEvolutionGeneration(entity)
    suspend fun recordTournament(entity: TournamentRecordEntity) = dao.insertTournamentRecord(entity)

    suspend fun recordPlayerLearningSample(
        blunders: Int,
        mistakes: Int,
        openCp: Int,
        midCp: Int,
        endCp: Int,
        openingTag: String? = null
    ) {
        val cur = dao.getPlayerLearningOnce() ?: PlayerLearningEntity()
        val n = cur.gamesAnalyzed + 1
        val nextOpenings = if (!openingTag.isNullOrBlank()) {
            val counts = linkedMapOf<String, Int>()
            cur.favoriteOpeningsCsv.split(';').forEach { entry ->
                val parts = entry.split(':')
                if (parts.size == 2) {
                    val key = parts[0].trim()
                    val v = parts[1].trim().toIntOrNull() ?: 0
                    if (key.isNotEmpty() && v > 0) counts[key] = v
                }
            }
            val cleanTag = openingTag.replace(';', ' ').replace(':', ' ').trim().take(24)
            if (cleanTag.isNotEmpty()) {
                counts[cleanTag] = (counts[cleanTag] ?: 0) + 1
            }
            counts.entries
                .sortedByDescending { it.value }
                .take(5)
                .joinToString(";") { "${it.key}:${it.value}" }
        } else {
            cur.favoriteOpeningsCsv
        }
        dao.upsertPlayerLearning(
            cur.copy(
                gamesAnalyzed = n,
                favoriteOpeningsCsv = nextOpenings,
                totalBlunders = cur.totalBlunders + blunders,
                totalMistakes = cur.totalMistakes + mistakes,
                openingAvgCpLoss = ((cur.openingAvgCpLoss * cur.gamesAnalyzed) + openCp) / n,
                middlegameAvgCpLoss = ((cur.middlegameAvgCpLoss * cur.gamesAnalyzed) + midCp) / n,
                endgameAvgCpLoss = ((cur.endgameAvgCpLoss * cur.gamesAnalyzed) + endCp) / n,
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun resetPlayerLearning() = dao.clearPlayerLearning()
}
