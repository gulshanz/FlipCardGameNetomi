package com.netomi.samplegame.usecases

import com.netomi.samplegame.Card
import com.netomi.samplegame.GameState
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Before
import kotlin.test.Test

class FlipMismatchedCardsUseCaseTest {

    private lateinit var flipMismatchedCards: FlipMismatchedCardsUseCase

    @Before
    fun setUp() {
        flipMismatchedCards = FlipMismatchedCardsUseCase()
    }

    @Test
    fun `invoke() flips back non-matched cards and unlocks board`() {
        val cards = listOf(
            Card(id = 0, value = 1, isFlipped = true, isMatched = false),
            Card(id = 1, value = 2, isFlipped = true, isMatched = false),
            Card(id = 2, value = 3, isFlipped = true, isMatched = true)
        )
        val lockedState = GameState(cards = cards, canFlipCard = false)

        val newState = flipMismatchedCards(lockedState)

        assertTrue(newState.canFlipCard)
        assertFalse(newState.cards.first { it.id == 0 }.isFlipped)
        assertFalse(newState.cards.first { it.id == 1 }.isFlipped)
        assertTrue(newState.cards.first { it.id == 2 }.isFlipped)
    }
}
