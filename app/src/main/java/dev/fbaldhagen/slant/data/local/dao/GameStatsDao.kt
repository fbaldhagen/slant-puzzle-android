package dev.fbaldhagen.slant.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import dev.fbaldhagen.slant.data.local.entity.GameStatsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameStatsDao {

    @Insert
    suspend fun insertResult(result: GameStatsEntity)

    @Query(
        """
        SELECT difficulty, 
               COUNT(*) as gamesPlayed,
               MIN(elapsedSeconds) as bestTime,
               AVG(elapsedSeconds) as averageTime
        FROM game_results 
        WHERE difficulty = :difficulty
        GROUP BY difficulty
        """
    )
    fun getStatsForDifficulty(difficulty: String): Flow<StatsProjection?>

    @Query(
        """
        SELECT difficulty,
               COUNT(*) as gamesPlayed,
               MIN(elapsedSeconds) as bestTime,
               AVG(elapsedSeconds) as averageTime
        FROM game_results
        GROUP BY difficulty
        """
    )
    fun getAllStats(): Flow<List<StatsProjection>>
}

data class StatsProjection(
    val difficulty: String,
    val gamesPlayed: Int,
    val bestTime: Long?,
    val averageTime: Double?
)