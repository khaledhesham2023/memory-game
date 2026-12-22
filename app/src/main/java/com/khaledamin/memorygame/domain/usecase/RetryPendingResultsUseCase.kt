package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.model.toLevelResult
import com.khaledamin.memorygame.domain.repository.GameRepository
import com.khaledamin.memorygame.domain.repository.PendingResultRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class RetryPendingResultsUseCase @Inject constructor(
    private val pendingRepository: PendingResultRepository,
    private val gameRepository: GameRepository
) {
    suspend operator fun invoke(): Int {
        val pending = pendingRepository.getAll()
        var syncedCount = 0

        for (result in pending) {
            try {
                val playerId = gameRepository.getPlayerId()
                gameRepository.saveResult(result.toLevelResult(playerId))
                pendingRepository.remove(result)
                syncedCount++
            } catch (cancelled: CancellationException){
                throw cancelled
            } catch (exception: Exception){
                // Keep this result locally for the next retry.
            }
        }

        return syncedCount
    }
}