package dev.fbaldhagen.slant.domain.model

enum class Difficulty(val displayName: String, val boardSize: Int, val cluePercentage: Float) {
    EASY("Easy", 5, 0.65f),
    MEDIUM("Medium", 7, 0.50f),
    HARD("Hard", 10, 0.35f),
    EXPERT("Expert", 12, 0.25f);
}