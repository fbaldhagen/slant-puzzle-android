package dev.fbaldhagen.slant.domain.usecase

import dev.fbaldhagen.slant.domain.model.GameState
import dev.fbaldhagen.slant.domain.repository.PuzzleRepository
import javax.inject.Inject

class LoadGameUseCase @Inject constructor(
    private val puzzleRepository: PuzzleRepository
) {
    suspend operator fun invoke(): GameState? {
        return puzzleRepository.loadGame()
    }

    suspend fun hasSavedGame(): Boolean {
        return puzzleRepository.hasSavedGame()
    }
}