package com.khaledamin.memorygame.presentation.levels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khaledamin.memorygame.domain.model.Level
import com.khaledamin.memorygame.domain.usecase.GetLevelCompletedStarsUseCase
import com.khaledamin.memorygame.domain.usecase.GetLevelsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface LevelMapUiState {
    data object Loading : LevelMapUiState
    data class Content(
        val levels: List<Level>,
        val message: String?,
        val completedStars: Map<String, Int>
    ) : LevelMapUiState
    data object Empty : LevelMapUiState
    data class Error(val message: String) : LevelMapUiState
}

@HiltViewModel
class LevelMapViewModel @Inject constructor(
    private val getLevelsUseCase: GetLevelsUseCase,
    private val getLevelCompletedStarsUseCase: GetLevelCompletedStarsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<LevelMapUiState>(LevelMapUiState.Loading)
    val uiState = _uiState.asStateFlow()
    var loadJob: Job? = null

    init {
        loadLevels()
    }

    fun loadLevels() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = LevelMapUiState.Loading

            try {
                val result = getLevelsUseCase()
                var progressMessage: String? = null
                val completedStars = try {
                    getLevelCompletedStarsUseCase()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (exception: Exception) {
                    progressMessage = "Couldn't load saved progress."
                    emptyMap()
                }
                val messageParts = listOfNotNull(result.message, progressMessage)
                val combinedMessages = messageParts.joinToString(" ").let { it.ifBlank { null } }
                _uiState.value = if (result.levels.isEmpty()) {
                    LevelMapUiState.Empty
                } else {
                    LevelMapUiState.Content(
                        levels = result.levels,
                        message = combinedMessages,
                        completedStars = completedStars,
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                _uiState.value = LevelMapUiState.Error(
                    message = exception.message ?: "Couldn't load levels."
                )
            }
        }
    }
}