package dev.fbaldhagen.slant.domain.usecase

import dev.fbaldhagen.slant.domain.model.Difficulty
import dev.fbaldhagen.slant.domain.model.GameResult
import dev.fbaldhagen.slant.domain.model.GameStats
import dev.fbaldhagen.slant.domain.repository.GameStatsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetStatsUseCase @Inject constructor(
    private val gameStatsRepository: GameStatsRepository
) {
    fun getAllStats(): Flow<List<GameStats>> {
        return gameStatsRepository.getAllStats()
    }

    fun getStats(difficulty: Difficulty): Flow<GameStats> {
        return gameStatsRepository.getStats(difficulty)
    }

    suspend fun recordResult(result: GameResult) {
        gameStatsRepository.recordResult(result)
    }
}