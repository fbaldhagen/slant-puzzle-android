package dev.fbaldhagen.slant.data.generator

import dev.fbaldhagen.slant.domain.model.Board
import dev.fbaldhagen.slant.domain.model.Cell
import dev.fbaldhagen.slant.domain.model.CluePoint
import dev.fbaldhagen.slant.domain.model.Difficulty
import dev.fbaldhagen.slant.domain.model.SlantDirection
import dev.fbaldhagen.slant.domain.solver.SlantSolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class PuzzleGenerator @Inject constructor(
    private val solver: SlantSolver
) {

    suspend fun generate(difficulty: Difficulty): Board = withContext(Dispatchers.Default) {
        val size = difficulty.boardSize
        val solution = generateRandomSolution(size)
        val clues = generateClues(solution, size, difficulty.cluePercentage)
        ensureUniqueSolution(size, clues, solution)
    }

    /**
     * Generate a random valid solution (no loops) by randomly placing slants.
     */
    private fun generateRandomSolution(size: Int): Array<Array<SlantDirection>> {
        val n = size + 1
        while (true) {
            val grid = Array(size) { Array<SlantDirection?>(size) { null } }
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
                if (ra == rb) return false
                if (rank[ra] < rank[rb]) parent[ra] = rb
                else if (rank[ra] > rank[rb]) parent[rb] = ra
                else { parent[rb] = ra; rank[ra]++ }
                return true
            }

            var valid = true
            val indices = (0 until size * size).toMutableList().shuffled()

            for (idx in indices) {
                val r = idx / size
                val c = idx % size

                val dirs = SlantDirection.entries.shuffled()
                var placed = false

                for (dir in dirs) {
                    val (p1, p2) = when (dir) {
                        SlantDirection.BACKWARD -> (r * n + c) to ((r + 1) * n + (c + 1))
                        SlantDirection.FORWARD -> (r * n + (c + 1)) to ((r + 1) * n + c)
                    }

                    // Save state for rollback
                    val savedParent = parent.copyOf()
                    val savedRank = rank.copyOf()

                    if (union(p1, p2)) {
                        grid[r][c] = dir
                        placed = true
                        break
                    } else {
                        // Restore and try other direction
                        System.arraycopy(savedParent, 0, parent, 0, parent.size)
                        System.arraycopy(savedRank, 0, rank, 0, rank.size)
                    }
                }

                if (!placed) {
                    // Both directions would create a loop — try a different ordering
                    valid = false
                    break
                }
            }

            if (valid && grid.all { row -> row.all { it != null } }) {
                @Suppress("UNCHECKED_CAST")
                return grid as Array<Array<SlantDirection>>
            }
        }
    }

    /**
     * Generate clue numbers from a completed solution grid.
     */
    private fun generateClues(
        solution: Array<Array<SlantDirection>>,
        size: Int,
        cluePercentage: Float
    ): List<List<CluePoint>> {
        // Calculate all intersection counts
        val counts = Array(size + 1) { IntArray(size + 1) }

        for (ir in 0..size) {
            for (ic in 0..size) {
                var count = 0
                if (ir > 0 && ic > 0 && solution[ir - 1][ic - 1] == SlantDirection.BACKWARD) count++
                if (ir > 0 && ic < size && solution[ir - 1][ic] == SlantDirection.FORWARD) count++
                if (ir < size && ic > 0 && solution[ir][ic - 1] == SlantDirection.FORWARD) count++
                if (ir < size && ic < size && solution[ir][ic] == SlantDirection.BACKWARD) count++
                counts[ir][ic] = count
            }
        }

        // Select which intersections get clues
        val totalIntersections = (size + 1) * (size + 1)
        val numClues = (totalIntersections * cluePercentage).toInt()
        val allPositions = mutableListOf<Pair<Int, Int>>()
        for (r in 0..size) {
            for (c in 0..size) {
                allPositions.add(r to c)
            }
        }
        val selectedPositions = allPositions.shuffled().take(numClues).toSet()

        return List(size + 1) { r ->
            List(size + 1) { c ->
                if ((r to c) in selectedPositions) {
                    CluePoint(r, c, counts[r][c])
                } else {
                    CluePoint(r, c, CluePoint.NO_CLUE)
                }
            }
        }
    }

    /**
     * Verify the puzzle has a unique solution. If not, add more clues until it does.
     */
    private fun ensureUniqueSolution(
        size: Int,
        clues: List<List<CluePoint>>,
        solution: Array<Array<SlantDirection>>
    ): Board {
        val cells = List(size) { r -> List(size) { c -> Cell(r, c) } }
        var currentClues = clues
        var board = Board(size, cells, currentClues)

        val result = solver.solve(board, findAll = true)

        if (result.uniqueSolution) return board

        // Add more clues from solution until unique
        val missingClues = mutableListOf<Pair<Int, Int>>()
        for (r in 0..size) {
            for (c in 0..size) {
                if (!currentClues[r][c].hasClue) {
                    missingClues.add(r to c)
                }
            }
        }
        missingClues.shuffle()

        for ((r, c) in missingClues) {
            var count = 0
            if (r > 0 && c > 0 && solution[r - 1][c - 1] == SlantDirection.BACKWARD) count++
            if (r > 0 && c < size && solution[r - 1][c] == SlantDirection.FORWARD) count++
            if (r < size && c > 0 && solution[r][c - 1] == SlantDirection.FORWARD) count++
            if (r < size && c < size && solution[r][c] == SlantDirection.BACKWARD) count++

            currentClues = currentClues.mapIndexed { row, clueRow ->
                clueRow.mapIndexed { col, clue ->
                    if (row == r && col == c) CluePoint(r, c, count)
                    else clue
                }
            }

            board = Board(size, cells, currentClues)
            val check = solver.solve(board, findAll = true)
            if (check.uniqueSolution) return board
        }

        return board
    }
}