package dev.fbaldhagen.slant.data.repository

import dev.fbaldhagen.slant.data.local.dao.GameStatsDao
import dev.fbaldhagen.slant.data.mapper.StatsMapper
import dev.fbaldhagen.slant.domain.model.Difficulty
import dev.fbaldhagen.slant.domain.model.GameResult
import dev.fbaldhagen.slant.domain.model.GameStats
import dev.fbaldhagen.slant.domain.repository.GameStatsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameStatsRepositoryImpl @Inject constructor(
    private val gameStatsDao: GameStatsDao
) : GameStatsRepository {

    override suspend fun recordResult(result: GameResult) {
        val entity = StatsMapper.resultToEntity(result)
        gameStatsDao.insertResult(entity)
    }

    override fun getStats(difficulty: Difficulty): Flow<GameStats> {
        return gameStatsDao.getStatsForDifficulty(difficulty.name).map { projection ->
            projection?.let { StatsMapper.projectionToStats(it) }
                ?: StatsMapper.emptyStats(difficulty)
        }
    }

    override fun getAllStats(): Flow<List<GameStats>> {
        return gameStatsDao.getAllStats().map { projections ->
            val statsMap = projections.associate {
                Difficulty.valueOf(it.difficulty) to StatsMapper.projectionToStats(it)
            }
            Difficulty.entries.map { diff ->
                statsMap[diff] ?: StatsMapper.emptyStats(diff)
            }
        }
    }
}