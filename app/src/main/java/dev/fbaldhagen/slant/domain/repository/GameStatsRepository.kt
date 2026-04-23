package dev.fbaldhagen.slant.domain.repository

import dev.fbaldhagen.slant.domain.model.Difficulty
import dev.fbaldhagen.slant.domain.model.GameResult
import dev.fbaldhagen.slant.domain.model.GameStats
import kotlinx.coroutines.flow.Flow

interface GameStatsRepository {
    suspend fun recordResult(result: GameResult)
    fun getStats(difficulty: Difficulty): Flow<GameStats>
    fun getAllStats(): Flow<List<GameStats>>
}