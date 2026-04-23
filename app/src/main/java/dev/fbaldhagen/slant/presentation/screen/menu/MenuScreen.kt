package dev.fbaldhagen.slant.presentation.screen.menu

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.fbaldhagen.slant.domain.model.Difficulty
import dev.fbaldhagen.slant.presentation.components.DifficultySelector

@Composable
fun MenuScreen(
    onNewGame: (Difficulty) -> Unit,
    onContinueGame: () -> Unit,
    onStats: () -> Unit,
    viewModel: MenuViewModel = hiltViewModel()
) {
    val hasSavedGame by viewModel.hasSavedGame.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Title
        Text(
            text = "Slant",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Gokigen Naname",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Rules summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text(
                text = "Fill each cell with a diagonal line (╲ or ╱).\n" +
                        "Numbers at intersections show how many\n" +
                        "diagonals touch that point. No loops allowed!",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Continue button
        AnimatedVisibility(visible = hasSavedGame) {
            Button(
                onClick = onContinueGame,
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(56.dp)
                    .padding(bottom = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Continue Game")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // New game difficulty selector
        DifficultySelector(onDifficultySelected = onNewGame)

        Spacer(modifier = Modifier.height(24.dp))

        // Stats button
        OutlinedButton(
            onClick = onStats,
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Icon(Icons.Default.BarChart, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Statistics")
        }
    }
}