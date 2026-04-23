package dev.fbaldhagen.slant.domain.usecase

import dev.fbaldhagen.slant.domain.model.Board
import dev.fbaldhagen.slant.domain.model.CellAction
import dev.fbaldhagen.slant.domain.model.SlantDirection
import javax.inject.Inject

class PlaceSlantUseCase @Inject constructor() {

    /**
     * Cycles through: empty → BACKWARD → FORWARD → empty
     */
    operator fun invoke(board: Board, row: Int, col: Int): Pair<Board, CellAction> {
        val currentDirection = board.cells[row][col].direction
        val newDirection = when (currentDirection) {
            null -> SlantDirection.BACKWARD
            SlantDirection.BACKWARD -> SlantDirection.FORWARD
            SlantDirection.FORWARD -> null
        }

        val action = CellAction(
            row = row,
            col = col,
            previousDirection = currentDirection,
            newDirection = newDirection
        )

        return board.withCellDirection(row, col, newDirection) to action
    }
}