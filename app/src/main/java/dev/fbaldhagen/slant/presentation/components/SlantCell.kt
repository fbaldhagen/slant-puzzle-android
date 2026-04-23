package dev.fbaldhagen.slant.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import dev.fbaldhagen.slant.domain.model.SlantDirection
import dev.fbaldhagen.slant.presentation.theme.SlantLine

@Composable
fun SlantCell(
    modifier: Modifier = Modifier,
    direction: SlantDirection?,
    cellSize: Dp,
    isError: Boolean = false,
    onClick: () -> Unit
) {
    val lineColor = if (isError) Color.Red else SlantLine

    Canvas(
        modifier = modifier
            .size(cellSize)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        val w = size.width
        val h = size.height

        direction?.let { dir ->
            val (start, end) = when (dir) {
                SlantDirection.BACKWARD -> Offset(0f, 0f) to Offset(w, h)
                SlantDirection.FORWARD -> Offset(w, 0f) to Offset(0f, h)
            }

            drawLine(
                color = lineColor,
                start = start,
                end = end,
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }
    }
}