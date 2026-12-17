package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.repository.GameRepository
import javax.inject.Inject

class GetLevelCompletedStarsUseCase @Inject constructor(
    private val gameRepository: GameRepository
) {
    suspend operator fun invoke(): Map<String, Int> = gameRepository.getCompletedLevelStars()
}