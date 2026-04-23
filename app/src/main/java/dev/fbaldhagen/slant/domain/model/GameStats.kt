package dev.fbaldhagen.slant.domain.model

data class GameStats(
    val difficulty: Difficulty,
    val gamesPlayed: Int,
    val gamesCompleted: Int,
    val bestTime: Long?,
    val averageTime: Long?
)