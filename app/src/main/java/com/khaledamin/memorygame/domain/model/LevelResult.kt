package com.khaledamin.memorygame.domain.model

data class LevelResult(
    val playerId: String,
    val levelId: String,
    val completedAtEpochMillis: Long,
    val turns: Int,
    val elapsedSeconds: Int,
    val stars: Int
)