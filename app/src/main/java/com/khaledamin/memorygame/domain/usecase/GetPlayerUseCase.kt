package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.repository.GameRepository
import javax.inject.Inject

class GetPlayerUseCase @Inject constructor(
    private val repository: GameRepository
) {
    suspend operator fun invoke(): String {
        return repository.getPlayerId()
    }
}