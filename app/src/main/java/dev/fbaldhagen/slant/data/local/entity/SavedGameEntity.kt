package dev.fbaldhagen.slant.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_games")
data class SavedGameEntity(
    @PrimaryKey
    val id: Int = 1, // Single save slot
    val boardSize: Int,
    val difficulty: String,
    val cellsJson: String,
    val cluesJson: String,
    val elapsedSeconds: Long,
    val moveCount: Int,
    val hintsUsed: Int,
    val undoStackJson: String,
    val redoStackJson: String,
    val savedAt: Long = System.currentTimeMillis()
)