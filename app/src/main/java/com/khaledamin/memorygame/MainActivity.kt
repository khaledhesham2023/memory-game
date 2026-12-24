package com.khaledamin.memorygame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.lifecycleScope
import com.khaledamin.memorygame.core.navigation.AppNavigation
import com.khaledamin.memorygame.domain.usecase.RetryPendingResultsUseCase
import com.khaledamin.memorygame.presentation.composition.localScaffoldPadding
import com.khaledamin.memorygame.presentation.game.GameViewModel
import com.khaledamin.memorygame.presentation.levels.LevelMapViewModel
import com.khaledamin.memorygame.presentation.result.ResultsViewModel
import com.khaledamin.memorygame.ui.theme.MemoryGameTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val levelViewModel: LevelMapViewModel by viewModels()
    private val gameViewModel: GameViewModel by viewModels()
    private val resultsViewModel: ResultsViewModel by viewModels()

    @Inject
    lateinit var retryPendingResults: RetryPendingResultsUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            retryPendingResults()
        }
        setContent {
            MemoryGameTheme {
                Scaffold { innerPadding ->
                    CompositionLocalProvider(
                        localScaffoldPadding provides innerPadding
                    ) {
                        AppNavigation(
                            levelViewModel = levelViewModel,
                            gameViewModel = gameViewModel,
                            resultsViewModel = resultsViewModel
                        )
                    }
                }
            }
        }
    }
}