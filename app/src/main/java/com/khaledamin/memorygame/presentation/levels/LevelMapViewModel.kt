package com.khaledamin.memorygame.presentation.levels

import androidx.lifecycle.ViewModel
import com.khaledamin.memorygame.domain.model.Level
import com.khaledamin.memorygame.domain.usecase.GetLevelsUseCase
import kotlinx.coroutines.flow.MutableStateFlow

sealed interface LevelMapUiState {
    data object Loading : LevelMapUiState
    data class Content(
        val levels: List<Level>,
        val message: String?
    ) : LevelMapUiState
    data object Empty : LevelMapUiState
    data class Error(val message: String) : LevelMapUiState
}

class LevelMapViewModel(
    private val getLevelsUseCase: GetLevelsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<LevelMapUiState>(LevelMapUiState.Loading)
}