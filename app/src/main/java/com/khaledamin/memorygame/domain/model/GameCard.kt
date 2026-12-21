package com.khaledamin.memorygame.domain.model

data class GameCard(
    val id: Int,
    val pairId: Int,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false
)
