package dev.fbaldhagen.slant.data.mapper

import dev.fbaldhagen.slant.data.local.dao.StatsProjection
import dev.fbaldhagen.slant.data.local.entity.GameStatsEntity
import dev.fbaldhagen.slant.domain.model.Difficulty
import dev.fbaldhagen.slant.domain.model.GameResult
import dev.fbaldhagen.slant.domain.model.GameStats

object StatsMapper {

    fun resultToEntity(result: GameResult): GameStatsEntity {
        return GameStatsEntity(
            difficulty = result.difficulty.name,
            elapsedSeconds = result.elapsedSeconds,
            moveCount = result.moveCount,
            hintsUsed = result.hintsUsed,
            completedAt = result.completedAt
        )
    }

    fun projectionToStats(projection: StatsProjection): GameStats {
        return GameStats(
            difficulty = Difficulty.valueOf(projection.difficulty),
            gamesPlayed = projection.gamesPlayed,
            gamesCompleted = projection.gamesPlayed,
            bestTime = projection.bestTime,
            averageTime = projection.averageTime?.toLong()
        )
    }

    fun emptyStats(difficulty: Difficulty): GameStats {
        return GameStats(
            difficulty = difficulty,
            gamesPlayed = 0,
            gamesCompleted = 0,
            bestTime = null,
            averageTime = null
        )
    }
}