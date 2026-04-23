package dev.fbaldhagen.slant.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.fbaldhagen.slant.domain.model.Board
import dev.fbaldhagen.slant.domain.model.SlantDirection
import dev.fbaldhagen.slant.presentation.theme.ClueNormal
import dev.fbaldhagen.slant.presentation.theme.ClueSatisfied
import dev.fbaldhagen.slant.presentation.theme.ClueViolated
import dev.fbaldhagen.slant.presentation.theme.GridLine
import dev.fbaldhagen.slant.presentation.theme.SlantLine

@Composable
fun SlantBoard(
    board: Board,
    violatedClues: Set<Pair<Int, Int>>,
    onCellTapped: (row: Int, col: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val padding = with(density) { 24.dp.toPx() }
        val availableSize = maxWidthPx - (padding * 2)
        // Cell size based on grid plus room for clue labels at edges
        val clueOffset = availableSize * 0.06f
        val gridSize = availableSize - (clueOffset * 2)
        val cellSize = gridSize / board.size

        val totalSizeDp = with(density) { availableSize.toDp() }

        val satisfiedClues = remember(board) {
            computeSatisfiedClues(board)
        }

        @Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
        Canvas(
            modifier = Modifier
                .size(totalSizeDp)
                .pointerInput(board.size) {
                    detectTapGestures { offset ->
                        val col = ((offset.x - clueOffset) / cellSize).toInt()
                        val row = ((offset.y - clueOffset) / cellSize).toInt()
                        if (row in 0 until board.size && col in 0 until board.size) {
                            onCellTapped(row, col)
                        }
                    }
                }
        ) {

            // Draw grid background
            drawRect(
                color = Color.White,
                topLeft = Offset(clueOffset, clueOffset),
                size = Size(cellSize * board.size, cellSize * board.size)
            )

            // Draw grid lines
            for (i in 0..board.size) {
                val x = clueOffset + i * cellSize
                val y = clueOffset + i * cellSize
                // Vertical
                drawLine(GridLine, Offset(x, clueOffset), Offset(x,
                    clueOffset + cellSize * board.size), 1.5f)
                // Horizontal
                drawLine(GridLine, Offset(clueOffset, y), Offset(clueOffset + cellSize * board.size, y), 1.5f)
            }

            // Draw slants
            for (r in 0 until board.size) {
                for (c in 0 until board.size) {
                    val cell = board.cells[r][c]
                    cell.direction?.let { dir ->
                        drawSlant(dir, r, c, cellSize, clueOffset, clueOffset, SlantLine)
                    }
                }
            }

            // Draw clue numbers
            for (ir in 0..board.size) {
                for (ic in 0..board.size) {
                    val clue = board.clues[ir][ic]
                    if (clue.hasClue) {
                        val cx = clueOffset + ic * cellSize
                        val cy = clueOffset + ir * cellSize

                        val color = when {
                            (ir to ic) in violatedClues -> ClueViolated
                            (ir to ic) in satisfiedClues -> ClueSatisfied
                            else -> ClueNormal
                        }

                        drawClueCircle(cx, cy, cellSize * 0.28f, color)
                        drawClueText(clue.value.toString(), cx, cy, cellSize * 0.3f, color)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSlant(
    direction: SlantDirection,
    row: Int,
    col: Int,
    cellSize: Float,
    originX: Float,
    originY: Float,
    color: Color
) {
    val left = originX + col * cellSize
    val top = originY + row * cellSize
    val right = left + cellSize
    val bottom = top + cellSize

    val (start, end) = when (direction) {
        SlantDirection.BACKWARD -> Offset(left, top) to Offset(right, bottom)
        SlantDirection.FORWARD -> Offset(right, top) to Offset(left, bottom)
    }

    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawClueCircle(cx: Float, cy: Float, radius: Float, color: Color) {
    drawCircle(
        color = Color.White,
        radius = radius,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = color.copy(alpha = 0.15f),
        radius = radius,
        center = Offset(cx, cy)
    )
}

private fun DrawScope.drawClueText(text: String, cx: Float, cy: Float, size: Float, color: Color) {
    val paint = android.graphics.Paint().apply {
        this.color = android.graphics.Color.argb(
            (color.alpha * 255).toInt(),
            (color.red * 255).toInt(),
            (color.green * 255).toInt(),
            (color.blue * 255).toInt()
        )
        textSize = size
        textAlign = android.graphics.Paint.Align.CENTER
        isFakeBoldText = true
        isAntiAlias = true
    }

    val fontMetrics = paint.fontMetrics
    val textOffset = -(fontMetrics.ascent + fontMetrics.descent) / 2f

    drawContext.canvas.nativeCanvas.drawText(
        text,
        cx,
        cy + textOffset,
        paint
    )
}

private fun computeSatisfiedClues(board: Board): Set<Pair<Int, Int>> {
    val satisfied = mutableSetOf<Pair<Int, Int>>()

    for (ir in 0..board.size) {
        for (ic in 0..board.size) {
            val clue = board.clues[ir][ic]
            if (clue.hasClue) {
                val count = board.countDiagonalsTouching(ir, ic)
                // Check if all adjacent cells are filled
                val allAdjacentFilled = areAdjacentCellsFilled(board, ir, ic)
                if (count == clue.value && allAdjacentFilled) {
                    satisfied.add(ir to ic)
                }
            }
        }
    }

    return satisfied
}

private fun areAdjacentCellsFilled(board: Board, iRow: Int, iCol: Int): Boolean {
    val size = board.size
    // Top-left
    if (iRow > 0 && iCol > 0 && board.cells[iRow - 1][iCol - 1].isEmpty) return false
    // Top-right
    if (iRow > 0 && iCol < size && board.cells[iRow - 1][iCol].isEmpty) return false
    // Bottom-left
    if (iRow < size && iCol > 0 && board.cells[iRow][iCol - 1].isEmpty) return false
    // Bottom-right
    if (iRow < size && iCol < size && board.cells[iRow][iCol].isEmpty) return false
    return true
}