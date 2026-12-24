package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.model.GameCard
import com.khaledamin.memorygame.domain.model.GameRound
import javax.inject.Inject

class CreateGameRoundUseCase @Inject constructor() {

    operator fun invoke(
        pairCount: Int,
        isSpecialRound: Boolean = false)
    : GameRound {

        val pairIds = if (isSpecialRound) {
            val randomPairCount = (10..20).random()

            (0 until 20).shuffled().take(randomPairCount)
        } else {
            (0 until pairCount).toList()
        }

        val cards = pairIds.flatMapIndexed { index, pairId ->
            listOf(
                GameCard(id = index * 2, pairId = pairId),
                GameCard(id = index * 2 + 1, pairId = pairId)
            )
        }
        return GameRound(
            cards = cards.shuffled()
        )
    }
}