package dev.fbaldhagen.slant.domain.model

/**
 * Represents the diagonal direction within a cell.
 * FORWARD  = "/" slash (bottom-left to top-right)
 * BACKWARD = "\" backslash (top-left to bottom-right)
 */
enum class SlantDirection {
    FORWARD,
    BACKWARD;

    fun toggle(): SlantDirection = when (this) {
        FORWARD -> BACKWARD
        BACKWARD -> FORWARD
    }
}