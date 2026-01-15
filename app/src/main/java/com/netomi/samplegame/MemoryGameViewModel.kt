package com.netomi.samplegame

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.netomi.samplegame.usecases.FlipMismatchedCardsUseCase
import com.netomi.samplegame.usecases.ProcessCardClickUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

const val FLIP_DELAY_MS = 500L

class MemoryGameViewModel(
    private val processCardClick: ProcessCardClickUseCase = ProcessCardClickUseCase(),
    private val flipMismatchedCards: FlipMismatchedCardsUseCase = FlipMismatchedCardsUseCase()

) : ViewModel() {

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    companion object {
        private const val CARD_PAIRS = 8
    }

    init {
        initializeGame()
    }

    fun initializeGame() {
        val cardValues = List(CARD_PAIRS) { it + 1 }
        val pairedCards = cardValues + cardValues
        val shuffledCards = pairedCards.shuffled().mapIndexed { index, value ->
            Card(id = index, value = value)
        }
        _gameState.value = GameState(cards = shuffledCards)
    }

    fun onCardClick(cardId: Int) {
        viewModelScope.launch {
            val newState = processCardClick(currentState = _gameState.value, cardId = cardId)
            _gameState.value = newState

            if (!newState.canFlipCard) {
                delay(FLIP_DELAY_MS)
                _gameState.value = flipMismatchedCards(currentState = _gameState.value)
            }
        }

    }

    fun resetGame() {
        initializeGame()
        _gameState.value = _gameState.value.copy(
            isGameComplete = false,
            canFlipCard = true
        )
    }
}
