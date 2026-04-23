package dev.fbaldhagen.slant.domain.repository

import dev.fbaldhagen.slant.domain.model.Board
import dev.fbaldhagen.slant.domain.model.Difficulty
import dev.fbaldhagen.slant.domain.model.GameState

interface PuzzleRepository {
    suspend fun generatePuzzle(difficulty: Difficulty): Board
    suspend fun saveGame(gameState: GameState)
    suspend fun loadGame(): GameState?
    suspend fun deleteSavedGame()
    suspend fun hasSavedGame(): Boolean
}