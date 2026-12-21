package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.model.GameRound
import javax.inject.Inject

class MatchCardUseCase @Inject constructor() {

    operator fun invoke(round: GameRound): GameRound {
        if (round.isResolving || round.isComplete) return round
        val visibleCards = round.cards.filter { !it.isMatched && it.isFaceUp }

        if (visibleCards.size != 2) return round

        val isMatching = visibleCards[0].pairId == visibleCards[1].pairId

        val updatedCards = round.cards.map {card ->
            if (card in visibleCards){
                card.copy(isMatched = true)
            } else {
                card
            }
        }

        return if (isMatching) {
            round.copy(
                cards = updatedCards,
                isComplete = updatedCards.all { it.isMatched },
                turns = round.turns + 1
            )
        } else {
            round.copy(
                isResolving = true,
                turns = round.turns + 1
            )
        }
    }
}