package dev.fbaldhagen.slant.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_results")
data class GameStatsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val difficulty: String,
    val elapsedSeconds: Long,
    val moveCount: Int,
    val hintsUsed: Int,
    val completedAt: Long
)