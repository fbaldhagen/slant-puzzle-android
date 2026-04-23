package dev.fbaldhagen.slant.domain.model

data class Cell(
    val row: Int,
    val col: Int,
    val direction: SlantDirection? = null
) {
    val isEmpty: Boolean get() = direction == null
}