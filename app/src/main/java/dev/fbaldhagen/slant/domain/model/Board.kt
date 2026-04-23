package dev.fbaldhagen.slant.domain.model

data class Board(
    val size: Int,
    val cells: List<List<Cell>>,
    val clues: List<List<CluePoint>>
) {
    init {
        require(cells.size == size) { "Cell rows must equal board size" }
        require(cells.all { it.size == size }) { "Cell cols must equal board size" }
        require(clues.size == size + 1) { "Clue rows must equal board size + 1" }
        require(clues.all { it.size == size + 1 }) { "Clue cols must equal board size + 1" }
    }

    fun getCell(row: Int, col: Int): Cell = cells[row][col]

    fun getClue(row: Int, col: Int): CluePoint = clues[row][col]

    fun withCellDirection(row: Int, col: Int, direction: SlantDirection?): Board {
        val newCells = cells.mapIndexed { r, rowList ->
            rowList.mapIndexed { c, cell ->
                if (r == row && c == col) cell.copy(direction = direction)
                else cell
            }
        }
        return copy(cells = newCells)
    }

    /**
     * Count how many diagonals currently touch intersection (iRow, iCol).
     */
    fun countDiagonalsTouching(iRow: Int, iCol: Int): Int {
        var count = 0
        // Top-left cell of intersection: cell (iRow-1, iCol-1), backslash touches bottom-right
        if (iRow > 0 && iCol > 0) {
            cells[iRow - 1][iCol - 1].direction?.let {
                if (it == SlantDirection.BACKWARD) count++
            }
        }
        // Top-right cell: cell (iRow-1, iCol), forward slash touches bottom-left
        if (iRow > 0 && iCol < size) {
            cells[iRow - 1][iCol].direction?.let {
                if (it == SlantDirection.FORWARD) count++
            }
        }
        // Bottom-left cell: cell (iRow, iCol-1), forward slash touches top-right
        if (iRow < size && iCol > 0) {
            cells[iRow][iCol - 1].direction?.let {
                if (it == SlantDirection.FORWARD) count++
            }
        }
        // Bottom-right cell: cell (iRow, iCol), backslash touches top-left
        if (iRow < size && iCol < size) {
            cells[iRow][iCol].direction?.let {
                if (it == SlantDirection.BACKWARD) count++
            }
        }
        return count
    }

    companion object {
        fun empty(size: Int): Board {
            val cells = List(size) { r -> List(size) { c -> Cell(r, c) } }
            val clues = List(size + 1) { r -> List(size + 1) { c -> CluePoint(r, c) } }
            return Board(size, cells, clues)
        }
    }
}