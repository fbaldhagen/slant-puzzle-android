package dev.fbaldhagen.slant.domain.usecase

import dev.fbaldhagen.slant.domain.model.Board
import javax.inject.Inject

data class ValidationResult(
    val isComplete: Boolean,
    val isSolved: Boolean,
    val violatedClues: Set<Pair<Int, Int>>,
    val loopCells: Set<Pair<Int, Int>>
)

class ValidateBoardUseCase @Inject constructor(
    private val checkLoopsUseCase: CheckLoopsUseCase
) {
    operator fun invoke(board: Board): ValidationResult {
        val violatedClues = mutableSetOf<Pair<Int, Int>>()
        var allFilled = true
        var allCluesSatisfied = true

        // Check if all cells are filled
        for (r in 0 until board.size) {
            for (c in 0 until board.size) {
                if (board.cells[r][c].isEmpty) {
                    allFilled = false
                }
            }
        }

        // Check clue satisfaction
        for (ir in 0..board.size) {
            for (ic in 0..board.size) {
                val clue = board.clues[ir][ic]
                if (clue.hasClue) {
                    val count = board.countDiagonalsTouching(ir, ic)
                    if (allFilled && count != clue.value) {
                        violatedClues.add(ir to ic)
                        allCluesSatisfied = false
                    } else if (!allFilled && count > clue.value) {
                        violatedClues.add(ir to ic)
                    }
                }
            }
        }

        val hasLoops = checkLoopsUseCase(board)
        val isSolved = allFilled && allCluesSatisfied && !hasLoops

        return ValidationResult(
            isComplete = allFilled,
            isSolved = isSolved,
            violatedClues = violatedClues,
            loopCells = emptySet() // Could be enhanced to identify specific loop cells
        )
    }
}