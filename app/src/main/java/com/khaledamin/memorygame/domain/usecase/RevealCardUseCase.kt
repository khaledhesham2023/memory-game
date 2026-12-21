package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.model.GameRound
import javax.inject.Inject

class RevealCardUseCase @Inject constructor() {
    operator fun invoke(round: GameRound, cardId: Int): GameRound {
        if (round.isResolving || round.isComplete) return round

        val card = round.cards.find { it.id == cardId } ?: return round
        if (card.isFaceUp || card.isMatched) return round

        return round.copy(
            cards = round.cards.map {
                if (it.id == cardId) it.copy(isFaceUp = true) else it
            }
        )
    }
}