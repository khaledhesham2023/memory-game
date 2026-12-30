package com.khaledamin.memorygame.presentation.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khaledamin.memorygame.domain.model.GlobalLeaderboardEntry
import com.khaledamin.memorygame.domain.model.LeaderboardSummary
import com.khaledamin.memorygame.domain.usecase.GetGlobalLeaderboardUseCase
import com.khaledamin.memorygame.domain.usecase.GetPersonalLeaderboardUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface PersonalLeaderboardState {
    data object Loading : PersonalLeaderboardState
    data class Content(
        val summary: LeaderboardSummary
    ) : PersonalLeaderboardState

    data class Error(
        val message: String
    ) : PersonalLeaderboardState
}

sealed interface GlobalLeaderboardState {
    data object Loading: GlobalLeaderboardState
    data class Content(
        val players: List<GlobalLeaderboardEntry>
    ): GlobalLeaderboardState
    data class Error(
        val message: String
    ): GlobalLeaderboardState
}

@HiltViewModel
class LeaderboardViewModel @Inject constructor(
    private val getPersonalLeaderboardUseCase: GetPersonalLeaderboardUseCase,
    private val getGlobalLeaderboardUseCase: GetGlobalLeaderboardUseCase
) : ViewModel() {

    private val _personalState =
        MutableStateFlow<PersonalLeaderboardState>(PersonalLeaderboardState.Loading)
    val personalState = _personalState.asStateFlow()

    private val _globalState =
        MutableStateFlow<GlobalLeaderboardState>(GlobalLeaderboardState.Loading)
    val globalState = _globalState.asStateFlow()

    fun loadPersonalLeaderboard() {
        viewModelScope.launch {
            _personalState.value = PersonalLeaderboardState.Loading
            try {
                val summary = getPersonalLeaderboardUseCase()
                _personalState.value = PersonalLeaderboardState.Content(
                    summary
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                _personalState.value =
                    PersonalLeaderboardState.Error("Couldn't load your leaderboard")
            }
        }
    }

    fun loadGlobalLeaderboard() {
        viewModelScope.launch {
            _globalState.value = GlobalLeaderboardState.Loading
            try {
                val summary = getGlobalLeaderboardUseCase()
                _globalState.value = GlobalLeaderboardState.Content(
                    summary
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                _globalState.value =
                    GlobalLeaderboardState.Error("Couldn't load global leaderboard")
            }
        }
    }
}