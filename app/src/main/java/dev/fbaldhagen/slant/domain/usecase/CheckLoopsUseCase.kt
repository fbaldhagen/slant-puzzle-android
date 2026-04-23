package dev.fbaldhagen.slant.domain.usecase

import dev.fbaldhagen.slant.domain.model.Board
import dev.fbaldhagen.slant.domain.model.SlantDirection
import javax.inject.Inject

class CheckLoopsUseCase @Inject constructor() {

    /**
     * Returns true if the current board state contains any loops.
     * Uses Union-Find on intersection points connected by diagonals.
     */
    operator fun invoke(board: Board): Boolean {
        val n = board.size + 1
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

        for (r in 0 until board.size) {
            for (c in 0 until board.size) {
                val dir = board.cells[r][c].direction ?: continue
                val (p1, p2) = when (dir) {
                    SlantDirection.BACKWARD -> (r * n + c) to ((r + 1) * n + (c + 1))
                    SlantDirection.FORWARD -> (r * n + (c + 1)) to ((r + 1) * n + c)
                }
                if (!union(p1, p2)) return true
            }
        }
        return false
    }
}