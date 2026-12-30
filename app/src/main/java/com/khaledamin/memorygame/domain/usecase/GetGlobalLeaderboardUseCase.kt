package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.repository.GlobalLeaderboardRepository
import javax.inject.Inject

class GetGlobalLeaderboardUseCase @Inject constructor(
    private val repository: GlobalLeaderboardRepository
) {
    suspend operator fun invoke() = repository.getTopPlayers()
}