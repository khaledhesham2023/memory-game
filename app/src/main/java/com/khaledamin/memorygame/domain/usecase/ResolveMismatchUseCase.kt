package com.khaledamin.memorygame.domain.usecase

import com.khaledamin.memorygame.domain.model.GameRound
import javax.inject.Inject

class ResolveMismatchUseCase @Inject constructor(){
    operator fun invoke(round: GameRound): GameRound {
        if (!round.isResolving) return round

        val mismatchedCards = round.cards.filter { it.isFaceUp && !it.isMatched }

        return round.copy(
            cards = round.cards.map {game ->
                if (game in mismatchedCards){
                    game.copy(isFaceUp = false)
                } else {
                    game
                }
            },
            isResolving = false
        )

    }
}