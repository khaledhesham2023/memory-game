package com.khaledamin.memorygame.domain.model

data class PendingLevelResult(
    val levelId: String,
    val completedAtEpochMillis: Long,
    val turns: Int,
    val elapsedSeconds: Int,
    val stars: Int
)

fun PendingLevelResult.toLevelResult(playerId: String): LevelResult = LevelResult(
    playerId = playerId,
    levelId = levelId,
    completedAtEpochMillis = completedAtEpochMillis,
    turns = turns,
    elapsedSeconds = elapsedSeconds,
    stars = stars
)