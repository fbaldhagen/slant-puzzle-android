package dev.fbaldhagen.slant.domain.model

/**
 * A clue point sits at the intersection of up to 4 cells.
 * (row, col) refers to the intersection index: (0..boardSize) x (0..boardSize)
 * [value] indicates how many diagonals must touch this point.
 * A value of -1 means no clue is shown.
 */
data class CluePoint(
    val row: Int,
    val col: Int,
    val value: Int = NO_CLUE
) {
    val hasClue: Boolean get() = value != NO_CLUE

    companion object {
        const val NO_CLUE = -1
    }
}