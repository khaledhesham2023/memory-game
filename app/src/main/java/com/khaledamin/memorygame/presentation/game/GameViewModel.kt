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
    private var pausedAtMillis: Long? = null
    private var totalPausedMillis = 0L

    private fun activeElapsedMillis(): Long {
        val now = pausedAtMillis ?: SystemClock.elapsedRealtime()
        return (now - startAtMillis - totalPausedMillis).coerceAtLeast(0L)
    }

    fun pauseTimer() {
        if (_isTimedOut.value || _gameRound.value?.isComplete == true) return
        if (_gameRound.value == null || pausedAtMillis != null) return

        pausedAtMillis = SystemClock.elapsedRealtime()
    }

    fun resumeTimer() {
        val pausedAt = pausedAtMillis ?: return
        totalPausedMillis += SystemClock.elapsedRealtime() - pausedAt
        pausedAtMillis = null
    }

    private val flippingCardIds = mutableSetOf<Int>()
    fun onFlipStarted(cardId: Int) {
        if (flippingCardIds.add(cardId)) {
            pauseTimer()
        }
    }

    fun onFlipFinished(cardId: Int) {
        flippingCardIds.remove(cardId)
        if (flippingCardIds.isEmpty()) {
            resumeTimer()
        }
        val pending = pendingMatch
        if (pending != null && pending.first == cardId){
            pendingMatch = null

            if (!_isTimedOut.value){
                publishRound(pending.second)
            }
        }
    }
    private val _remainingSeconds = MutableStateFlow(0)
    val remainingSeconds = _remainingSeconds.asStateFlow()

    private val _isTimedOut = MutableStateFlow(false)
    val isTimedOut = _isTimedOut.asStateFlow()

    var elapsedSeconds = 0
        private set

    private var currentLevel: Level? = null

    private val _selectedCharacter = MutableStateFlow(GameCharacter.TOOTY)
    val selectedCharacter = _selectedCharacter.asStateFlow()
    private var pendingMatch: Pair<Int, GameRound>? = null

    fun startRound(level: Level, keepCharacter: Boolean) {
        if (!keepCharacter) {
            prepareCharacter(level)
        }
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
        pausedAtMillis = null
        totalPausedMillis = 0L
        flippingCardIds.clear()
        pendingMatch = null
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
        if (activeElapsedMillis() >= level.timeTargetSeconds * 1000L) {
            _remainingSeconds.value = 0
            _isTimedOut.value = true
            job?.cancel()
            timerJob?.cancel()
            return
        }
        val revealedRound = revealCardUseCase.invoke(currentRound, cardId)


        val updatedRound = matchCardUseCase.invoke(revealedRound)
        val matchedBefore = currentRound.cards.count { it.isMatched }
        val matchedAfter = updatedRound.cards.count { it.isMatched }

        if (matchedAfter > matchedBefore) {
            pendingMatch = cardId to updatedRound
            _gameRound.value = revealedRound.copy(
                isResolving = true,
                turns = updatedRound.turns
            )
            return
        }

        publishRound(updatedRound)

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
                val elapsed = activeElapsedMillis() / 1000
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

    private fun publishRound(updatedRound: GameRound) {
        if (updatedRound.isComplete) {
            timerJob?.cancel()
            elapsedSeconds = (activeElapsedMillis() / 1000).toInt()

            currentLevel?.let { level ->
                val stars = calculateStars(
                    level,
                    turns = updatedRound.turns,
                    elapsedSeconds = elapsedSeconds
                )

                gameEvents.levelCompleted(level, stars)
            }
        }

        _gameRound.value = updatedRound
    }

    fun prepareCharacter(level: Level) {
        val availableCharacters = GameCharacter.entries.filter { character ->
            when (character) {
                GameCharacter.YUMYUM ->
                    level.environmentId == Environments.OCEAN.id

                GameCharacter.YUMYUM_ROBOT ->
                    level.environmentId != Environments.OCEAN.id

                else -> true
            }
        }

        _selectedCharacter.value = availableCharacters.random()
    }
}