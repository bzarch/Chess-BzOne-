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
import kotlinx.coroutines.flow.Flow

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
    val xpEarned: Int = 0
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
    val playedVariantsCsv: String = ""
)

@Entity(tableName = "solved_puzzles")
data class SolvedPuzzleEntity(
    @PrimaryKey val puzzleId: String,
    val solvedAtMs: Long = System.currentTimeMillis()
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
}

@Database(
    entities = [
        MatchRecordEntity::class,
        SavedGameEntity::class,
        PlayerProfileEntity::class,
        SolvedPuzzleEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BzoneDatabase : RoomDatabase() {
    abstract fun bzoneDao(): BzoneDao

    companion object {
        @Volatile
        private var INSTANCE: BzoneDatabase? = null

        fun getInstance(context: Context): BzoneDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BzoneDatabase::class.java,
                    "bzone_chess_offline.db"
                ).build().also { INSTANCE = it }
            }
    }
}

class BzoneRepository(private val dao: BzoneDao) {
    val matchHistory: Flow<List<MatchRecordEntity>> = dao.observeMatchHistory()
    val savedGame: Flow<SavedGameEntity?> = dao.observeSavedGame()
    val profile: Flow<PlayerProfileEntity?> = dao.observeProfile()
    val solvedPuzzleIds: Flow<List<String>> = dao.observeSolvedPuzzleIds()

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
                unlockedAchievementsCsv = ach.joinToString(",")
            )
        )
    }

    suspend fun recordPuzzleSolved(puzzleId: String, xpReward: Int) {
        dao.markPuzzleSolved(SolvedPuzzleEntity(puzzleId))
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        val newSolved = p.puzzlesSolved + 1
        val ach = p.unlockedAchievementsCsv.split(',').filter { it.isNotBlank() }.toMutableSet()
        if (newSolved >= 5) ach.add("puzzle_5")
        dao.upsertProfile(
            p.copy(
                xp = p.xp + xpReward,
                puzzlesSolved = newSolved,
                puzzleStreak = p.puzzleStreak + 1,
                unlockedAchievementsCsv = ach.joinToString(",")
            )
        )
    }

    suspend fun resetPuzzleStreak() {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(p.copy(puzzleStreak = 0))
    }
}
