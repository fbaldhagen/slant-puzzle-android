package dev.fbaldhagen.slant.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import dev.fbaldhagen.slant.presentation.theme.ClueNormal
import dev.fbaldhagen.slant.presentation.theme.ClueSatisfied
import dev.fbaldhagen.slant.presentation.theme.ClueViolated

enum class ClueState { NORMAL, SATISFIED, VIOLATED }

@Composable
fun ClueNumber(
    modifier: Modifier = Modifier,
    value: Int,
    clueSize: Dp,
    state: ClueState = ClueState.NORMAL
) {
    val color = when (state) {
        ClueState.NORMAL -> ClueNormal
        ClueState.SATISFIED -> ClueSatisfied
        ClueState.VIOLATED -> ClueViolated
    }

    Box(
        modifier = modifier.size(clueSize),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value.toString(),
            color = color,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}