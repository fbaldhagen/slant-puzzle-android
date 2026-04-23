package dev.fbaldhagen.slant.domain.usecase

import dev.fbaldhagen.slant.domain.model.Board
import dev.fbaldhagen.slant.domain.model.CellAction
import dev.fbaldhagen.slant.domain.solver.SlantSolver
import javax.inject.Inject

class GetHintUseCase @Inject constructor(
    private val solver: SlantSolver
) {
    /**
     * Returns a CellAction for one empty cell, revealing its correct direction.
     * Returns null if no hint is available.
     */
    operator fun invoke(board: Board): Pair<Board, CellAction>? {
        // Find an empty cell
        for (r in 0 until board.size) {
            for (c in 0 until board.size) {
                if (board.cells[r][c].isEmpty) {
                    val correctDir = solver.solveCell(board, r, c) ?: continue
                    val action = CellAction(r, c, null, correctDir)
                    return board.withCellDirection(r, c, correctDir) to action
                }
            }
        }
        return null
    }
}