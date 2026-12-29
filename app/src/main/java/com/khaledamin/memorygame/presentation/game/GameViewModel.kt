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
import com.khaledamin.memorygame.utils.enums.Environments
import com.khaledamin.memorygame.utils.enums.GameCharacter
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
    private var timerJob: Job? = null

    private var startAtMillis = 0L
    private val _remainingSeconds = MutableStateFlow(0)
    val remainingSeconds = _remainingSeconds.asStateFlow()

    private val _isTimedOut = MutableStateFlow(false)
    val isTimedOut = _isTimedOut.asStateFlow()

    var elapsedSeconds = 0
        private set

    private var currentLevel: Level? = null

    private val _selectedCharacter = MutableStateFlow(GameCharacter.TOOTY)
    val selectedCharacter = _selectedCharacter.asStateFlow()

    fun startRound(level: Level) {
        val availableCharacters = GameCharacter.entries.filter { character ->
            when(character){
                GameCharacter.YUMYUM -> level.environmentId == Environments.OCEAN.id
                GameCharacter.YUMYUM_ROBOT -> level.environmentId != Environments.OCEAN.id
                else -> true
            }
        }
        _selectedCharacter.value = availableCharacters.random()
        job?.cancel()
        _isTimedOut.value = false
        currentLevel = level
        startAtMillis = SystemClock.elapsedRealtime()
        elapsedSeconds = 0
        _remainingSeconds.value = level.timeTargetSeconds
        val isSpecialRound = level.number % 20 == 0
        _gameRound.value =
            createGameRoundUseCase(
                pairCount = level.pairCount,
                isSpecialRound = isSpecialRound
            )
        startTimer(level.timeTargetSeconds)
        gameEvents.levelStarted(level)
    }

    fun onCardTap(cardId: Int) {
        if (_isTimedOut.value) return
        if (_gameRound.value?.isResolving == true || _gameRound.value?.isComplete == true) return
        val currentRound = _gameRound.value ?: return
        val level = currentLevel ?: return
        if (SystemClock.elapsedRealtime() - startAtMillis >= level.timeTargetSeconds * 1000L) {
            _remainingSeconds.value = 0
            _isTimedOut.value = true
            job?.cancel()
            timerJob?.cancel()
            return
        }
        val revealedRound = revealCardUseCase.invoke(currentRound, cardId)


       val updatedRound = matchCardUseCase.invoke(revealedRound)
        if (updatedRound.isComplete){
            timerJob?.cancel()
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

    private fun startTimer(durationSeconds: Int) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val elapsed = (SystemClock.elapsedRealtime() - startAtMillis) / 1000
                val remaining = (durationSeconds - elapsed).coerceAtLeast(0)

                _remainingSeconds.value = remaining.toInt()

                if (remaining == 0L) {
                    _isTimedOut.value = true
                    job?.cancel()
                    break
                }

                delay(200L.milliseconds)
            }
        }
    }
}