package com.netomi.samplegame.usecases

import com.netomi.samplegame.Card
import com.netomi.samplegame.GameState
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue


class ProcessCardClickUseCaseTest {

    private lateinit var processCardClick: ProcessCardClickUseCase
    private lateinit var initialCards: List<Card>

    @Before
    fun setUp() {
        processCardClick = ProcessCardClickUseCase()
        initialCards = listOf(
            Card(id = 0, value = 1),
            Card(id = 1, value = 2),
            Card(id = 2, value = 1),
            Card(id = 3, value = 2)
        )
    }

    @Test
    fun `invoke() with first card click should flip one card`() {
        val initialState = GameState(cards = initialCards)
        val newState = processCardClick(initialState, cardId = 0)

        assertTrue(newState.cards.first { it.id == 0 }.isFlipped)
        assertEquals(1, newState.cards.count { it.isFlipped })
        assertTrue(newState.canFlipCard)
    }

    @Test
    fun `invoke() with second card click resulting in a match`() {
        val oneCardFlippedState = GameState(cards = initialCards.map {
            if (it.id == 0) it.copy(isFlipped = true) else it
        })

        val newState = processCardClick(oneCardFlippedState, cardId = 2)

        assertTrue(newState.cards.first { it.id == 0 }.isMatched)
        assertTrue(newState.cards.first { it.id == 2 }.isMatched)
        assertTrue(newState.canFlipCard)
    }

    @Test
    fun `invoke() with second card click resulting in a mismatch`() {
        val oneCardFlippedState = GameState(cards = initialCards.map {
            if (it.id == 0) it.copy(isFlipped = true) else it
        })

        val newState = processCardClick(oneCardFlippedState, cardId = 1)

        assertTrue(newState.cards.first { it.id == 0 }.isFlipped)
        assertTrue(newState.cards.first { it.id == 1 }.isFlipped)
        assertFalse(newState.canFlipCard)
    }

    @Test
    fun `invoke() on an already matched card does nothing`() {
        val matchedState = GameState(cards = initialCards.map { it.copy(isMatched = true, isFlipped = true) })
        val newState = processCardClick(matchedState, cardId = 0)

        assertEquals(matchedState, newState)
    }
}