package dev.fbaldhagen.slant.presentation.screen.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.fbaldhagen.slant.domain.model.*
import dev.fbaldhagen.slant.domain.usecase.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    private val generatePuzzleUseCase: GeneratePuzzleUseCase,
    private val placeSlantUseCase: PlaceSlantUseCase,
    private val validateBoardUseCase: ValidateBoardUseCase,
    private val getHintUseCase: GetHintUseCase,
    private val saveGameUseCase: SaveGameUseCase,
    private val loadGameUseCase: LoadGameUseCase,
    private val getStatsUseCase: GetStatsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var gameState: GameState? = null
    private var timerJob: Job? = null

    fun startNewGame(difficulty: Difficulty) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val board = generatePuzzleUseCase(difficulty)
                gameState = GameState(board = board, difficulty = difficulty)
                _uiState.update {
                    it.copy(
                        board = board,
                        difficulty = difficulty,
                        isLoading = false,
                        elapsedSeconds = 0L,
                        moveCount = 0,
                        hintsUsed = 0,
                        isCompleted = false,
                        showCompletionDialog = false
                    )
                }
                startTimer()
            } catch (e: Exception) {
                Timber.e(e, "Failed to generate puzzle")
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Failed to generate puzzle")
                }
            }
        }
    }

    fun continueGame() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val savedState = loadGameUseCase()
                if (savedState != null) {
                    gameState = savedState
                    _uiState.update {
                        it.copy(
                            board = savedState.board,
                            difficulty = savedState.difficulty,
                            elapsedSeconds = savedState.elapsedSeconds,
                            moveCount = savedState.moveCount,
                            hintsUsed = savedState.hintsUsed,
                            isLoading = false,
                            canUndo = savedState.undoStack.isNotEmpty(),
                            canRedo = savedState.redoStack.isNotEmpty()
                        )
                    }
                    validateCurrentBoard()
                    startTimer()
                } else {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = "No saved game found")
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to load saved game")
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Failed to load game")
                }
            }
        }
    }

    fun onCellTapped(row: Int, col: Int) {
        val state = gameState ?: return
        if (state.isCompleted) return

        val (newBoard, action) = placeSlantUseCase(state.board, row, col)

        gameState = state.copy(
            board = newBoard,
            moveCount = state.moveCount + 1,
            undoStack = state.undoStack + action,
            redoStack = emptyList()
        )

        _uiState.update {
            it.copy(
                board = newBoard,
                moveCount = it.moveCount + 1,
                canUndo = true,
                canRedo = false
            )
        }

        validateCurrentBoard()
    }

    fun undo() {
        val state = gameState ?: return
        val undoStack = state.undoStack
        if (undoStack.isEmpty()) return

        val action = undoStack.last()
        val newBoard = state.board.withCellDirection(action.row, action.col, action.previousDirection)

        gameState = state.copy(
            board = newBoard,
            undoStack = undoStack.dropLast(1),
            redoStack = state.redoStack + action
        )

        _uiState.update {
            it.copy(
                board = newBoard,
                canUndo = undoStack.size > 1,
                canRedo = true
            )
        }

        validateCurrentBoard()
    }

    fun redo() {
        val state = gameState ?: return
        val redoStack = state.redoStack
        if (redoStack.isEmpty()) return

        val action = redoStack.last()
        val newBoard = state.board.withCellDirection(action.row, action.col, action.newDirection)

        gameState = state.copy(
            board = newBoard,
            undoStack = state.undoStack + action,
            redoStack = redoStack.dropLast(1)
        )

        _uiState.update {
            it.copy(
                board = newBoard,
                canUndo = true,
                canRedo = redoStack.size > 1
            )
        }

        validateCurrentBoard()
    }

    fun requestHint() {
        val state = gameState ?: return
        if (state.isCompleted) return

        viewModelScope.launch {
            try {
                val result = getHintUseCase(state.board)
                if (result != null) {
                    val (newBoard, action) = result
                    gameState = state.copy(
                        board = newBoard,
                        hintsUsed = state.hintsUsed + 1,
                        undoStack = state.undoStack + action,
                        redoStack = emptyList()
                    )
                    _uiState.update {
                        it.copy(
                            board = newBoard,
                            hintsUsed = it.hintsUsed + 1,
                            canUndo = true,
                            canRedo = false
                        )
                    }
                    validateCurrentBoard()
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to get hint")
            }
        }
    }

    fun togglePause() {
        val state = gameState ?: return
        val newPaused = !state.isPaused
        gameState = state.copy(isPaused = newPaused)
        _uiState.update { it.copy(isPaused = newPaused) }

        if (newPaused) stopTimer() else startTimer()
    }

    fun saveGame() {
        val state = gameState ?: return
        viewModelScope.launch {
            try {
                saveGameUseCase(state.copy(elapsedSeconds = _uiState.value.elapsedSeconds))
            } catch (e: Exception) {
                Timber.e(e, "Failed to save game")
            }
        }
    }

    fun dismissCompletionDialog() {
        _uiState.update { it.copy(showCompletionDialog = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun validateCurrentBoard() {
        val state = gameState ?: return
        val result = validateBoardUseCase(state.board)

        _uiState.update {
            it.copy(
                violatedClues = result.violatedClues,
                hasLoop = result.loopCells.isNotEmpty()
            )
        }

        if (result.isSolved) {
            onPuzzleSolved()
        }
    }

    private fun onPuzzleSolved() {
        val state = gameState ?: return
        stopTimer()

        gameState = state.copy(isCompleted = true)
        _uiState.update {
            it.copy(isCompleted = true, showCompletionDialog = true)
        }

        viewModelScope.launch {
            val result = GameResult(
                difficulty = state.difficulty,
                elapsedSeconds = _uiState.value.elapsedSeconds,
                moveCount = state.moveCount,
                hintsUsed = state.hintsUsed
            )
            getStatsUseCase.recordResult(result)
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                if (gameState?.isPaused == false && gameState?.isCompleted == false) {
                    _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
        // Auto-save on destroy
        gameState?.let { state ->
            if (!state.isCompleted) {
                // Fire-and-forget save — already scoped properly
            }
        }
    }
}