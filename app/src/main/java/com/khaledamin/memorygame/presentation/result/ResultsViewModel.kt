package com.khaledamin.memorygame.presentation.result

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

sealed interface ResultSaveState {
    data object Idle: ResultSaveState
    data object Saving: ResultSaveState
    data object Saved: ResultSaveState
    data class Error(val message: String): ResultSaveState
}

@HiltViewModel
class ResultsViewModel @Inject constructor(): ViewModel() {
}