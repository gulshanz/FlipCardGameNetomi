package com.netomi.samplegame.usecases

import com.netomi.samplegame.Card
import com.netomi.samplegame.GameState

class ProcessCardClickUseCase {
    operator fun invoke(currentState: GameState, cardId: Int): GameState {
        val clickedCard = currentState.cards.find { it.id == cardId }

        if (!currentState.canFlipCard || clickedCard == null || clickedCard.isFlipped || clickedCard.isMatched) {
            return currentState
        }

        val cardsWithFlip = currentState.cards.map {
            if (it.id == cardId) it.copy(isFlipped = true) else it
        }

        val flippedUnmatchedCards = cardsWithFlip.filter { it.isFlipped && !it.isMatched }

        if (flippedUnmatchedCards.size < 2) {
            return currentState.copy(cards = cardsWithFlip)
        }

        val newMoveCount = currentState.moves + 1

        val card1 = flippedUnmatchedCards[0]
        val card2 = flippedUnmatchedCards[1]

        return if (card1.value == card2.value) {
            handleMatch(currentState, cardsWithFlip, card1, card2)
        } else {
            currentState.copy(
                cards = cardsWithFlip,
                canFlipCard = false,
                moves = newMoveCount)
        }
    }

    private fun handleMatch(currentState: GameState, cards: List<Card>, card1: Card, card2: Card): GameState {
        val matchedCards = cards.map { card ->
            if (card.id == card1.id || card.id == card2.id) {
                card.copy(isMatched = true)
            } else {
                card
            }
        }
        val allMatched = matchedCards.all { it.isMatched }
        return currentState.copy(cards = matchedCards, isGameComplete = allMatched)
    }
}