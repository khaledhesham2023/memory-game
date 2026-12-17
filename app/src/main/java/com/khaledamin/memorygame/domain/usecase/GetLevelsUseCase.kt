package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.model.LevelLoadResult
import com.khaledamin.memorygame.domain.repository.GameRepository
import javax.inject.Inject

class GetLevelsUseCase @Inject constructor(
    private val repository: GameRepository
) {
    suspend operator fun invoke(): LevelLoadResult = repository.getLevels()
}