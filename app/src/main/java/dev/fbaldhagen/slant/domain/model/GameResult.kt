package dev.fbaldhagen.slant.domain.model

data class GameResult(
    val difficulty: Difficulty,
    val elapsedSeconds: Long,
    val moveCount: Int,
    val hintsUsed: Int,
    val completedAt: Long = System.currentTimeMillis()
)