package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.repository.GameRepository
import com.khaledamin.memorygame.domain.repository.PendingResultRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class GetLevelCompletedStarsUseCase @Inject constructor(
    private val gameRepository: GameRepository,
    private val pendingRepository: PendingResultRepository
) {
    suspend operator fun invoke(): Map<String, Int> {
        val localStars = pendingRepository.getAll().groupBy { it.levelId }.mapValues { (_,results) ->
            results.maxOf { it.stars }
        }

        val remoteStars = try {
            withTimeoutOrNull(5000L.milliseconds){
                gameRepository.getCompletedLevelStars()
            } ?: emptyMap()
        } catch (cancelled: CancellationException){
            throw cancelled
        } catch (exception: Exception){
            emptyMap()
        }
        return localStars.entries.fold(remoteStars){ progress, entry ->
            val bestStars = maxOf(
                progress[entry.key] ?: 0,
                entry.value
            )
            progress + (entry.key to bestStars)
        }
    }
}