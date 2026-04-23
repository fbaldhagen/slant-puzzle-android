package dev.fbaldhagen.slant.domain.usecase

import dev.fbaldhagen.slant.domain.model.Board
import dev.fbaldhagen.slant.domain.model.Difficulty
import dev.fbaldhagen.slant.domain.repository.PuzzleRepository
import javax.inject.Inject

class GeneratePuzzleUseCase @Inject constructor(
    private val puzzleRepository: PuzzleRepository
) {
    suspend operator fun invoke(difficulty: Difficulty): Board {
        return puzzleRepository.generatePuzzle(difficulty)
    }
}