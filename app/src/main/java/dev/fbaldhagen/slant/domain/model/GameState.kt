package dev.fbaldhagen.slant.domain.model

data class GameState(
    val board: Board,
    val difficulty: Difficulty,
    val elapsedSeconds: Long = 0L,
    val moveCount: Int = 0,
    val hintsUsed: Int = 0,
    val isCompleted: Boolean = false,
    val isPaused: Boolean = false,
    val errors: Set<Pair<Int, Int>> = emptySet(),
    val undoStack: List<CellAction> = emptyList(),
    val redoStack: List<CellAction> = emptyList()
)