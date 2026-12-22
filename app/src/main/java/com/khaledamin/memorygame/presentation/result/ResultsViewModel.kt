package com.khaledamin.memorygame.presentation.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khaledamin.memorygame.data.local.PendingResultStore
import com.khaledamin.memorygame.domain.model.Level
import com.khaledamin.memorygame.domain.model.PendingLevelResult
import com.khaledamin.memorygame.domain.model.toLevelResult
import com.khaledamin.memorygame.domain.usecase.CalculateStarsUseCase
import com.khaledamin.memorygame.domain.usecase.CreateLevelResultUseCase
import com.khaledamin.memorygame.domain.usecase.GetPlayerUseCase
import com.khaledamin.memorygame.domain.usecase.SaveResultUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ResultSaveState {
    data object Idle: ResultSaveState
    data object Saving: ResultSaveState
    data object Saved: ResultSaveState
    data class Error(val message: String): ResultSaveState
}

@HiltViewModel
class ResultsViewModel @Inject constructor(
    private val saveLevelResult: SaveResultUseCase,
    private val getPlayerId: GetPlayerUseCase,
    private val createLevelResult: CreateLevelResultUseCase,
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

    private var saveJob: Job? = null
    fun saveCompletedRound(
        level: Level,
        turns: Int,
        elapsedSeconds: Int
    ) {
        if (_saveState.value == ResultSaveState.Saving || _saveState.value == ResultSaveState.Saved) {
            return
        }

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

        if (_saveState.value == ResultSaveState.Saved || _saveState.value == ResultSaveState.Saving) return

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
                val playerId = getPlayerId()
                val result = pending.toLevelResult(playerId)

                saveLevelResult(result)
                pendingResultStore.remove(pending)

                _saveState.value = ResultSaveState.Saved
                pendingRound = null

            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (e: Exception) {
                _saveState.value =
                    ResultSaveState.Error("Couldn't save your progress. Please retry.")
            }
        }
    }

    fun reset() {
        saveJob?.cancel()
        saveJob = null
        pendingRound = null
        _saveState.value = ResultSaveState.Idle
    }
}