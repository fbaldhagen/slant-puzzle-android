package dev.fbaldhagen.slant.domain.solver

import dev.fbaldhagen.slant.domain.model.Board
import dev.fbaldhagen.slant.domain.model.SlantDirection

/**
 * Constraint-based solver with backtracking for Slant puzzles.
 * Used both for puzzle generation (verifying unique solutions) and hints.
 */
class SlantSolver {

    data class SolveResult(
        val solved: Boolean,
        val board: Board?,
        val uniqueSolution: Boolean
    )

    fun solve(board: Board, findAll: Boolean = false): SolveResult {
        val grid = Array(board.size) { r ->
            Array(board.size) { c ->
                board.cells[r][c].direction
            }
        }

        val solutions = mutableListOf<Array<Array<SlantDirection>>>()
        val maxSolutions = if (findAll) 2 else 1

        backtrack(grid, board, 0, 0, solutions, maxSolutions)

        return when {
            solutions.isEmpty() -> SolveResult(false, null, false)
            else -> {
                val solvedBoard = applySolution(board, solutions.first())
                SolveResult(
                    solved = true,
                    board = solvedBoard,
                    uniqueSolution = solutions.size == 1
                )
            }
        }
    }

    /**
     * Find the correct direction for a single cell (used for hints).
     */
    fun solveCell(board: Board, row: Int, col: Int): SlantDirection? {
        val result = solve(board.withCellDirection(row, col, null))
        return result.board?.getCell(row, col)?.direction
    }

    private fun backtrack(
        grid: Array<Array<SlantDirection?>>,
        board: Board,
        row: Int,
        col: Int,
        solutions: MutableList<Array<Array<SlantDirection>>>,
        maxSolutions: Int
    ): Boolean {
        if (solutions.size >= maxSolutions) return true

        if (row == board.size) {
            // Verify all clues and no loops
            if (isValidComplete(grid, board)) {
                solutions.add(grid.map { r -> Array(r.size) { c -> r[c]!! } }.toTypedArray())
            }
            return solutions.size >= maxSolutions
        }

        val nextRow = if (col + 1 == board.size) row + 1 else row
        val nextCol = if (col + 1 == board.size) 0 else col + 1

        if (grid[row][col] != null) {
            return backtrack(grid, board, nextRow, nextCol, solutions, maxSolutions)
        }

        for (dir in SlantDirection.entries) {
            grid[row][col] = dir
            if (isValidPartial(grid, board, row, col)) {
                if (backtrack(grid, board, nextRow, nextCol, solutions, maxSolutions)) {
                    grid[row][col] = null
                    return true
                }
            }
            grid[row][col] = null
        }
        return false
    }

    /**
     * Check constraints that can be verified after placing direction at (row, col).
     */
    private fun isValidPartial(
        grid: Array<Array<SlantDirection?>>,
        board: Board,
        row: Int,
        col: Int
    ): Boolean {
        val size = board.size

        // Check the 4 intersection points around cell (row, col)
        val intersections = listOf(
            row to col, row to col + 1,
            row + 1 to col, row + 1 to col + 1
        )

        for ((ir, ic) in intersections) {
            val clue = board.clues[ir][ic]
            if (!clue.hasClue) continue

            val count = countTouching(grid, size, ir, ic)
            val maxPossible = countMaxPossible(grid, size, ir, ic)

            if (count > clue.value) return false
            if (maxPossible < clue.value) return false
        }

        // Check for loops using Union-Find on connected line segments
        return !createsLoop(grid, size, row, col)
    }

    private fun isValidComplete(
        grid: Array<Array<SlantDirection?>>,
        board: Board
    ): Boolean {
        val size = board.size

        // All cells filled
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (grid[r][c] == null) return false
            }
        }

        // All clues satisfied exactly
        for (ir in 0..size) {
            for (ic in 0..size) {
                val clue = board.clues[ir][ic]
                if (clue.hasClue) {
                    if (countTouching(grid, size, ir, ic) != clue.value) return false
                }
            }
        }

        // No loops
        return !hasAnyLoop(grid, size)
    }

    private fun countTouching(
        grid: Array<Array<SlantDirection?>>,
        size: Int,
        iRow: Int,
        iCol: Int
    ): Int {
        var count = 0
        // Top-left cell: backslash
        if (iRow > 0 && iCol > 0 && grid[iRow - 1][iCol - 1] == SlantDirection.BACKWARD) count++
        // Top-right cell: forward
        if (iRow > 0 && iCol < size && grid[iRow - 1][iCol] == SlantDirection.FORWARD) count++
        // Bottom-left cell: forward
        if (iRow < size && iCol > 0 && grid[iRow][iCol - 1] == SlantDirection.FORWARD) count++
        // Bottom-right cell: backslash
        if (iRow < size && iCol < size && grid[iRow][iCol] == SlantDirection.BACKWARD) count++
        return count
    }

    private fun countMaxPossible(
        grid: Array<Array<SlantDirection?>>,
        size: Int,
        iRow: Int,
        iCol: Int
    ): Int {
        var count = 0
        // For each adjacent cell: if it matches the required direction, count.
        // If it's null (unfilled), count it as potential.
        if (iRow > 0 && iCol > 0) {
            val d = grid[iRow - 1][iCol - 1]
            if (d == SlantDirection.BACKWARD || d == null) count++
        }
        if (iRow > 0 && iCol < size) {
            val d = grid[iRow - 1][iCol]
            if (d == SlantDirection.FORWARD || d == null) count++
        }
        if (iRow < size && iCol > 0) {
            val d = grid[iRow][iCol - 1]
            if (d == SlantDirection.FORWARD || d == null) count++
        }
        if (iRow < size && iCol < size) {
            val d = grid[iRow][iCol]
            if (d == SlantDirection.BACKWARD || d == null) count++
        }
        return count
    }

    /**
     * Union-Find based loop detection.
     * Each diagonal connects two intersection points.
     * A loop exists if two endpoints are already connected before merging.
     */
    private fun createsLoop(
        grid: Array<Array<SlantDirection?>>,
        size: Int,
        placedRow: Int,
        placedCol: Int
    ): Boolean = hasAnyLoop(grid, size)

    private fun hasAnyLoop(grid: Array<Array<SlantDirection?>>, size: Int): Boolean {
        val n = size + 1
        val parent = IntArray(n * n) { it }
        val rank = IntArray(n * n)

        fun find(x: Int): Int {
            var root = x
            while (parent[root] != root) root = parent[root]
            var cur = x
            while (cur != root) {
                val next = parent[cur]
                parent[cur] = root
                cur = next
            }
            return root
        }

        fun union(a: Int, b: Int): Boolean {
            val ra = find(a)
            val rb = find(b)
            if (ra == rb) return false // Loop detected
            if (rank[ra] < rank[rb]) parent[ra] = rb
            else if (rank[ra] > rank[rb]) parent[rb] = ra
            else { parent[rb] = ra; rank[ra]++ }
            return true
        }

        for (r in 0 until size) {
            for (c in 0 until size) {
                val dir = grid[r][c] ?: continue
                val (p1, p2) = when (dir) {
                    // Backslash: top-left (r,c) to bottom-right (r+1,c+1)
                    SlantDirection.BACKWARD -> (r * n + c) to ((r + 1) * n + (c + 1))
                    // Forward: top-right (r,c+1) to bottom-left (r+1,c)
                    SlantDirection.FORWARD -> (r * n + (c + 1)) to ((r + 1) * n + c)
                }
                if (!union(p1, p2)) return true
            }
        }
        return false
    }

    private fun applySolution(board: Board, solution: Array<Array<SlantDirection>>): Board {
        val newCells = board.cells.mapIndexed { r, row ->
            row.mapIndexed { c, cell -> cell.copy(direction = solution[r][c]) }
        }
        return board.copy(cells = newCells)
    }
}