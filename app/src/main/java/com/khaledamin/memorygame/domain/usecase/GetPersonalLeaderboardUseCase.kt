package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.model.LeaderboardSummary
import javax.inject.Inject

class GetPersonalLeaderboardUseCase @Inject constructor(
    private val getCompletedStars: GetLevelCompletedStarsUseCase
) {
    suspend operator fun invoke(): LeaderboardSummary {
        val bestStars = getCompletedStars().values.filter { it in 1..3 }

        return LeaderboardSummary(
            totalStars = bestStars.sum(),
            completedLevels = bestStars.size
        )
    }
}