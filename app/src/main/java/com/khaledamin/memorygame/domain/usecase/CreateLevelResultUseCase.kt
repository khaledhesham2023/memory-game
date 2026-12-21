package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.model.Level
import com.khaledamin.memorygame.domain.model.LevelResult
import javax.inject.Inject

class CreateLevelResultUseCase @Inject constructor(
    private val calculateStars: CalculateStarsUseCase
) {
    operator fun invoke(
        playerId: String,
        level: Level,
        turns: Int,
        elapsedSeconds: Int,
        completedAtEpochMillis: Long
    ): LevelResult {
        return LevelResult(
            playerId = playerId,
            levelId = level.id,
            completedAtEpochMillis = completedAtEpochMillis,
            turns = turns,
            elapsedSeconds = elapsedSeconds,
            stars = calculateStars.invoke(level, turns, elapsedSeconds)
        )
    }
}