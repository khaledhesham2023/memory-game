package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.model.Level
import javax.inject.Inject

class CalculateStarsUseCase @Inject constructor() {
    operator fun invoke(
        level: Level,
        turns: Int,
        elapsedSeconds: Int
    ): Int {
        val duration = level.timeTargetSeconds
        val remaining = duration - elapsedSeconds

        return when {
            remaining <= 0 -> 0
            remaining * 100L >= duration * 50L -> 3
            remaining * 100L >= duration * 20L -> 2
            else -> 1
        }
    }
}