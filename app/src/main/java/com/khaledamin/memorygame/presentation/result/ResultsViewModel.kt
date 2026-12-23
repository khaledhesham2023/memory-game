package com.khaledamin.memorygame.presentation.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khaledamin.memorygame.data.local.PendingResultStore
import com.khaledamin.memorygame.domain.model.Level
import com.khaledamin.memorygame.domain.model.PendingLevelResult
import com.khaledamin.memorygame.domain.model.toLevelResult
import com.khaledamin.memorygame.domain.usecase.CalculateStarsUseCase
import com.khaledamin.memorygame.domain.usecase.GetPlayerUseCase
import com.khaledamin.memorygame.domain.usecase.SaveResultUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

sealed interface ResultSaveState {
    data object Idle: ResultSaveState
    data object Waiting: ResultSaveState
    data object Saving: ResultSaveState
    data object Saved: ResultSaveState
    data class Error(val message: String): ResultSaveState
}

@HiltViewModel
class ResultsViewModel @Inject constructor(
    private val saveLevelResult: SaveResultUseCase,
    private val getPlayerId: GetPlayerUseCase,
//    private val createLevelResult: CreateLevelResultUseCase,
    private val pendingResultStore: PendingResultStore,
    private val calculateStars: CalculateStarsUseCase
) : ViewModel() {
    private val _saveState = MutableStateFlow<ResultSaveState>(ResultSaveState.Idle)
    val saveState = _saveState.asStateFlow()

    private data class PendingRound(
        val level: Level,
        val turns: Int,
        val elapsedSeconds: Int,
        val completedAtEpochMillis: Long
    )

    private var pendingRound: PendingRound? = null
    private var storedRound = false

    private var saveJob: Job? = null
    fun saveCompletedRound(
        level: Level,
        turns: Int,
        elapsedSeconds: Int
    ) {
        if (
            _saveState.value == ResultSaveState.Saving ||
            _saveState.value == ResultSaveState.Waiting ||
            _saveState.value == ResultSaveState.Saved
        ) return

        pendingRound = PendingRound(
            level = level,
            turns = turns,
            elapsedSeconds = elapsedSeconds,
            completedAtEpochMillis = System.currentTimeMillis()
        )

        retrySave()
    }

    fun retrySave() {
        val round = pendingRound ?: return

        if (
            _saveState.value == ResultSaveState.Saving ||
            _saveState.value == ResultSaveState.Waiting ||
            _saveState.value == ResultSaveState.Saved
        ) return

        _saveState.value = ResultSaveState.Saving

        saveJob = viewModelScope.launch {
            try {
                val pending = PendingLevelResult(
                    levelId = round.level.id,
                    completedAtEpochMillis = round.completedAtEpochMillis,
                    turns = round.turns,
                    elapsedSeconds = round.elapsedSeconds,
                    stars = calculateStars(
                        round.level,
                        round.turns,
                        round.elapsedSeconds
                    )
                )

                pendingResultStore.save(pending)
                storedRound = true
                val waitingNotice = launch {
                    delay(10_000L.milliseconds)
                    _saveState.value = ResultSaveState.Waiting
                }

                try {
                    val playerId = getPlayerId()
                    val result = pending.toLevelResult(playerId)
                    saveLevelResult(result)
                } finally {
                    waitingNotice.cancel()
                }

                pendingResultStore.remove(pending)

                _saveState.value = ResultSaveState.Saved
                pendingRound = null

            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (e: Exception) {
                _saveState.value =
                    ResultSaveState.Error("Cloud sync failed. Please try again later.")
                refreshSavedState()
            }
        }
    }

    init {
        viewModelScope.launch {
            pendingResultStore.changes.collect {
                refreshSavedState()
            }
        }
    }

    private suspend fun refreshSavedState(){
        val round = pendingRound ?: return

        if (!storedRound || _saveState.value !is ResultSaveState.Error) return

        val pending = pendingResultStore.getAll()

        val stillPending = pending.any {
            it.levelId == round.level.id &&
                    it.completedAtEpochMillis == round.completedAtEpochMillis
        }

        if (!stillPending && pendingRound == round && _saveState.value is ResultSaveState.Error){
            _saveState.value = ResultSaveState.Saved
            pendingRound = null
            storedRound = false
        }
    }

    fun reset() {
        saveJob?.cancel()
        saveJob = null
        pendingRound = null
        storedRound = false
        _saveState.value = ResultSaveState.Idle
    }
}