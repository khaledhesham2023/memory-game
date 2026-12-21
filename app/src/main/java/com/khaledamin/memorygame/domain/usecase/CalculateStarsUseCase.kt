package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.model.Level
import javax.inject.Inject

class CalculateStarsUseCase @Inject constructor() {
    operator fun invoke(
        level: Level,
        turns: Int,
        elapsedSeconds: Int
    ): Int {
        val metTurnTarget = turns <= level.turnTarget
        val metTimeTarget = elapsedSeconds <= level.timeTargetSeconds

        return when {
            metTimeTarget && metTurnTarget -> 3
            metTimeTarget || metTurnTarget -> 2
            else -> 1
        }
    }
}