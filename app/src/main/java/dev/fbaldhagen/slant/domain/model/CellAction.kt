package dev.fbaldhagen.slant.domain.model

data class CellAction(
    val row: Int,
    val col: Int,
    val previousDirection: SlantDirection?,
    val newDirection: SlantDirection?
)