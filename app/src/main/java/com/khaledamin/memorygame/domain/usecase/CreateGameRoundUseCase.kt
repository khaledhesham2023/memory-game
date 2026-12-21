package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.model.GameCard
import com.khaledamin.memorygame.domain.model.GameRound
import javax.inject.Inject

class CreateGameRoundUseCase @Inject constructor() {
    operator fun invoke(pairCount: Int): GameRound {
        return GameRound(
            cards = List(pairCount * 2){ index ->
                GameCard(id = index, pairId = index / 2)
            }.shuffled()
        )
    }
}