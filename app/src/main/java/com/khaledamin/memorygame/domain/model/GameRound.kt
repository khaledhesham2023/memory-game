package com.khaledamin.memorygame.domain.model

data class GameRound(
    val cards: List<GameCard>,
    val turns: Int = 0,
    val isResolving: Boolean = false,
    val isComplete: Boolean = false
)
