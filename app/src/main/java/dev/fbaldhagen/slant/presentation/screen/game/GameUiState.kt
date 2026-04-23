package dev.fbaldhagen.slant.presentation.screen.game

import dev.fbaldhagen.slant.domain.model.Board
import dev.fbaldhagen.slant.domain.model.Difficulty

data class GameUiState(
    val board: Board? = null,
    val difficulty: Difficulty = Difficulty.EASY,
    val elapsedSeconds: Long = 0L,
    val moveCount: Int = 0,
    val hintsUsed: Int = 0,
    val isLoading: Boolean = true,
    val isPaused: Boolean = false,
    val isCompleted: Boolean = false,
    val showCompletionDialog: Boolean = false,
    val violatedClues: Set<Pair<Int, Int>> = emptySet(),
    val hasLoop: Boolean = false,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val errorMessage: String? = null
)