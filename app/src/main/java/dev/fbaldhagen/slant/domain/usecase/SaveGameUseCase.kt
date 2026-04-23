package dev.fbaldhagen.slant.domain.usecase

import dev.fbaldhagen.slant.domain.model.GameState
import dev.fbaldhagen.slant.domain.repository.PuzzleRepository
import javax.inject.Inject

class SaveGameUseCase @Inject constructor(
    private val puzzleRepository: PuzzleRepository
) {
    suspend operator fun invoke(gameState: GameState) {
        puzzleRepository.saveGame(gameState)
    }
}