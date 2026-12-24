package com.khaledamin.memorygame.presentation.game

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khaledamin.memorygame.domain.analytics.GameEvents
import com.khaledamin.memorygame.domain.model.GameRound
import com.khaledamin.memorygame.domain.model.Level
import com.khaledamin.memorygame.domain.usecase.CalculateStarsUseCase
import com.khaledamin.memorygame.domain.usecase.CreateGameRoundUseCase
import com.khaledamin.memorygame.domain.usecase.MatchCardUseCase
import com.khaledamin.memorygame.domain.usecase.ResolveMismatchUseCase
import com.khaledamin.memorygame.domain.usecase.RevealCardUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class GameViewModel @Inject constructor(
    private val createGameRoundUseCase: CreateGameRoundUseCase,
    private val matchCardUseCase: MatchCardUseCase,
    private val resolveMismatchUseCase: ResolveMismatchUseCase,
    private val revealCardUseCase: RevealCardUseCase,
    private val calculateStars: CalculateStarsUseCase,
    private val gameEvents: GameEvents
) : ViewModel() {

    private val _gameRound = MutableStateFlow<GameRound?>(null)
    val gameRound = _gameRound.asStateFlow()
    private var job : Job? = null
    private var startAtMillis = 0L

    var elapsedSeconds = 0
        private set

    private var currentLevel: Level? = null

    fun startRound(level: Level) {
        job?.cancel()
        currentLevel = level
        startAtMillis = SystemClock.elapsedRealtime()
        elapsedSeconds = 0
        val isSpecialRound = level.number % 20 == 0
        _gameRound.value =
            createGameRoundUseCase(
                pairCount = level.pairCount,
                isSpecialRound = isSpecialRound
            )
        gameEvents.levelStarted(level)
    }

    fun onCardTap(cardId: Int) {
        if (_gameRound.value?.isResolving == true || _gameRound.value?.isComplete == true) return
        val currentRound = _gameRound.value ?: return
        val revealedRound = revealCardUseCase.invoke(currentRound, cardId)


       val updatedRound = matchCardUseCase.invoke(revealedRound)
        if (updatedRound.isComplete){
            elapsedSeconds = ((SystemClock.elapsedRealtime() - startAtMillis) / 1000).toInt()

            currentLevel?.let {level ->
                val stars = calculateStars(
                    level = level,
                    turns = updatedRound.turns,
                    elapsedSeconds = elapsedSeconds
                )

                gameEvents.levelCompleted(level, stars)
            }
        }
        _gameRound.value = updatedRound

        if (_gameRound.value?.isResolving == true){
            job = viewModelScope.launch {
                delay(800L.milliseconds)
                _gameRound.value?.let {
                    _gameRound.value = resolveMismatchUseCase.invoke(it)
                }
            }
        }
    }
}