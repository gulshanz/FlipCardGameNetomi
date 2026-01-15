package com.netomi.samplegame.usecases

import com.netomi.samplegame.GameState

class FlipMismatchedCardsUseCase {
    operator fun invoke(currentState: GameState): GameState {
        val cardsToFlipBack = currentState.cards.map { card ->
            if (!card.isMatched) {
                card.copy(isFlipped = false)
            } else {
                card
            }
        }
        return currentState.copy(cards = cardsToFlipBack, canFlipCard = true)
    }
}