package com.khaledamin.memorygame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.khaledamin.memorygame.core.navigation.AppNavigation
import com.khaledamin.memorygame.domain.usecase.RetryPendingResultsUseCase
import com.khaledamin.memorygame.presentation.game.GameViewModel
import com.khaledamin.memorygame.presentation.levels.LevelMapViewModel
import com.khaledamin.memorygame.presentation.result.ResultsViewModel
import com.khaledamin.memorygame.ui.theme.MemoryGameTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.getValue
import kotlin.time.Duration.Companion.milliseconds

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val levelViewModel: LevelMapViewModel by viewModels()
    private val gameViewModel: GameViewModel by viewModels()
    private val resultsViewModel: ResultsViewModel by viewModels()

    @Inject
    lateinit var retryPendingResults: RetryPendingResultsUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED){
                while (isActive){
                    try {
                        val syncedCount = retryPendingResults()
                        if (syncedCount > 0){
                            levelViewModel.loadLevels()
                        }
                    } catch (cancelled: CancellationException){
                        throw cancelled
                    } catch (e: Exception){
                        // Pending results will be retried on the next launch.
                    }
                    delay(15_000L.milliseconds)
                }
            }

        }
        enableEdgeToEdge()
        setContent {
            MemoryGameTheme {
                AppNavigation(levelViewModel = levelViewModel, gameViewModel = gameViewModel, resultsViewModel = resultsViewModel)
            }
        }
    }
}