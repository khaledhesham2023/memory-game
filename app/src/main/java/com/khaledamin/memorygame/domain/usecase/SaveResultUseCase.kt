package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.model.LevelResult
import com.khaledamin.memorygame.domain.repository.GameRepository
import javax.inject.Inject

class SaveResultUseCase @Inject constructor(
    private val repository: GameRepository
) {
    suspend operator fun invoke(result: LevelResult){
        repository.saveResult(result)
    }
}