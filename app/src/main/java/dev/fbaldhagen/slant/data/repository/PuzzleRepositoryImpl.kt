package dev.fbaldhagen.slant.data.repository

import dev.fbaldhagen.slant.data.generator.PuzzleGenerator
import dev.fbaldhagen.slant.data.local.dao.SavedGameDao
import dev.fbaldhagen.slant.data.mapper.BoardMapper
import dev.fbaldhagen.slant.domain.model.Board
import dev.fbaldhagen.slant.domain.model.Difficulty
import dev.fbaldhagen.slant.domain.model.GameState
import dev.fbaldhagen.slant.domain.repository.PuzzleRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PuzzleRepositoryImpl @Inject constructor(
    private val puzzleGenerator: PuzzleGenerator,
    private val savedGameDao: SavedGameDao
) : PuzzleRepository {

    override suspend fun generatePuzzle(difficulty: Difficulty): Board {
        return puzzleGenerator.generate(difficulty)
    }

    override suspend fun saveGame(gameState: GameState) {
        val entity = BoardMapper.gameStateToEntity(gameState)
        savedGameDao.saveGame(entity)
    }

    override suspend fun loadGame(): GameState? {
        return savedGameDao.loadGame()?.let { entity ->
            BoardMapper.entityToGameState(entity)
        }
    }

    override suspend fun deleteSavedGame() {
        savedGameDao.deleteSavedGame()
    }

    override suspend fun hasSavedGame(): Boolean {
        return savedGameDao.hasSavedGame()
    }
}