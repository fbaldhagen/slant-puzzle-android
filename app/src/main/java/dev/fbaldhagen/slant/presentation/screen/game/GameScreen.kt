package dev.fbaldhagen.slant.presentation.screen.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.fbaldhagen.slant.domain.model.Difficulty
import dev.fbaldhagen.slant.presentation.components.GameTimer
import dev.fbaldhagen.slant.presentation.components.SlantBoard
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    difficulty: Difficulty?,
    isContinuing: Boolean,
    onNavigateBack: () -> Unit,
    viewModel: GameViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (isContinuing) {
            viewModel.continueGame()
        } else if (difficulty != null) {
            viewModel.startNewGame(difficulty)
        }
    }

    // Save game when navigating away
    BackHandler {
        if (!uiState.isCompleted) {
            viewModel.saveGame()
        }
        onNavigateBack()
    }

    // Completion dialog
    if (uiState.showCompletionDialog) {
        CompletionDialog(
            elapsedSeconds = uiState.elapsedSeconds,
            moveCount = uiState.moveCount,
            hintsUsed = uiState.hintsUsed,
            onDismiss = {
                viewModel.dismissCompletionDialog()
                onNavigateBack()
            }
        )
    }

    // Error snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Slant — ${uiState.difficulty.displayName}",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (!uiState.isCompleted) viewModel.saveGame()
                        onNavigateBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.togglePause() }) {
                        Icon(
                            imageVector = if (uiState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (uiState.isPaused) "Resume" else "Pause"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    LoadingContent()
                }
                uiState.isPaused -> {
                    PausedContent(onResume = { viewModel.togglePause() })
                }
                uiState.board != null -> {
                    GameContent(
                        uiState = uiState,
                        onCellTapped = viewModel::onCellTapped,
                        onUndo = viewModel::undo,
                        onRedo = viewModel::redo,
                        onHint = viewModel::requestHint
                    )
                }
            }
        }
    }
}

@Composable
private fun GameContent(
    uiState: GameUiState,
    onCellTapped: (Int, Int) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onHint: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Timer and move counter
        GameInfoBar(
            elapsedSeconds = uiState.elapsedSeconds,
            moveCount = uiState.moveCount,
            hintsUsed = uiState.hintsUsed
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Board
        uiState.board?.let { board ->
            SlantBoard(
                board = board,
                violatedClues = uiState.violatedClues,
                onCellTapped = onCellTapped,
                modifier = Modifier.weight(1f, fill = false)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action buttons
        GameActionBar(
            canUndo = uiState.canUndo,
            canRedo = uiState.canRedo,
            isCompleted = uiState.isCompleted,
            onUndo = onUndo,
            onRedo = onRedo,
            onHint = onHint
        )
    }
}

@Composable
private fun GameInfoBar(
    elapsedSeconds: Long,
    moveCount: Int,
    hintsUsed: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Time",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            GameTimer(elapsedSeconds = elapsedSeconds)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Moves",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                text = "$moveCount",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Hints",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                text = "$hintsUsed",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun GameActionBar(
    canUndo: Boolean,
    canRedo: Boolean,
    isCompleted: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onHint: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        FilledTonalIconButton(
            onClick = onUndo,
            enabled = canUndo && !isCompleted
        ) {
            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
        }

        FilledTonalIconButton(
            onClick = onRedo,
            enabled = canRedo && !isCompleted
        ) {
            Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
        }

        FilledTonalIconButton(
            onClick = onHint,
            enabled = !isCompleted
        ) {
            Icon(Icons.Default.Lightbulb, contentDescription = "Hint")
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Generating puzzle...",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun PausedContent(onResume: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Pause,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Game Paused",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onResume) {
                Text("Resume")
            }
        }
    }
}

@Composable
private fun CompletionDialog(
    elapsedSeconds: Long,
    moveCount: Int,
    hintsUsed: Int,
    onDismiss: () -> Unit
) {
    val minutes = elapsedSeconds / 60
    val seconds = elapsedSeconds % 60

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "Puzzle Solved!",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Time: ${String.format(Locale.US, "%02d:%02d", minutes, seconds)}")
                Text("Moves: $moveCount")
                Text("Hints used: $hintsUsed")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}