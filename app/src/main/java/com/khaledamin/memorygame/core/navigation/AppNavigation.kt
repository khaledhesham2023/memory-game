package com.khaledamin.memorygame.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.khaledamin.memorygame.domain.usecase.CalculateStarsUseCase
import com.khaledamin.memorygame.presentation.game.GameBoardScreen
import com.khaledamin.memorygame.presentation.game.GameViewModel
import com.khaledamin.memorygame.presentation.levels.LevelMapScreen
import com.khaledamin.memorygame.presentation.levels.LevelMapUiState
import com.khaledamin.memorygame.presentation.levels.LevelMapViewModel
import com.khaledamin.memorygame.presentation.result.ResultSaveState
import com.khaledamin.memorygame.presentation.result.ResultsScreen
import com.khaledamin.memorygame.presentation.result.ResultsViewModel
import com.khaledamin.memorygame.presentation.theme.getEnvironmentBackground
import com.khaledamin.memorygame.presentation.theme.getEnvironmentTheme
import com.khaledamin.memorygame.utils.enums.AppRoutes

@Composable
fun AppNavigation(
    levelViewModel: LevelMapViewModel,
    gameViewModel: GameViewModel,
    resultsViewModel: ResultsViewModel
) {
    val navController = rememberNavController()
    val uiState = levelViewModel.uiState.collectAsStateWithLifecycle()
    NavHost(
        navController = navController,
        startDestination = AppRoutes.MAP
    ) {
        composable(route = AppRoutes.MAP) {
            when (val state = uiState.value) {
                is LevelMapUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is LevelMapUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(state.message)
                        Button(onClick = levelViewModel::loadLevels, content = { Text("Retry") })
                    }
                }

                is LevelMapUiState.Empty -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LevelMapScreen(
                            levels = emptyList(),
                            completedStars = emptyMap(),
                            onLevelSelected = {},
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = levelViewModel::loadLevels, content = { Text("Retry") })
                    }
                }

                is LevelMapUiState.Content -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        state.message?.let { message ->
                            Text(message, modifier = Modifier.padding(16.dp))
                        }
                        LevelMapScreen(
                            levels = state.levels,
                            completedStars = state.completedStars,
                            onLevelSelected = { level ->
                                resultsViewModel.reset()
                                gameViewModel.startRound(level)
                                navController.navigate("game/${level.id}")
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        composable(
            route = AppRoutes.GAME_LEVEL,
            arguments = listOf(navArgument("levelId") { type = NavType.StringType })
        ) { backStackEntry ->
            val levelId = backStackEntry.arguments?.getString("levelId").orEmpty()
            val gameState = gameViewModel.gameRound.collectAsStateWithLifecycle()
            val level =
                (uiState.value as? LevelMapUiState.Content)?.levels?.find { it.id == levelId }
            val theme = getEnvironmentTheme(level?.environmentId.orEmpty())
            LaunchedEffect(gameState.value?.isComplete) {
                val round = gameState.value ?: return@LaunchedEffect

                if (round.isComplete) {
                    navController.navigate("results/${levelId}/${round.turns}/${gameViewModel.elapsedSeconds}") {
                        launchSingleTop = true
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .paint(
                        painter = painterResource(
                            id = getEnvironmentBackground(level?.environmentId.orEmpty())
                        ),
                        sizeToIntrinsics = false,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.BottomCenter
                    )
                    .safeDrawingPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (gameState.value != null) {
                    val round = gameState.value
                    val turns = round?.turns ?: 0
                    val matchedPairs = (round?.cards?.count { it.isMatched } ?: 0) / 2
                    val totalPairs = (round?.cards?.size ?: 0) / 2

                    Text(
                        text = "Turns: $turns · Pairs: $matchedPairs / $totalPairs",
                        color = Color.White,
                        modifier = Modifier
                            .background(
                                color = Color.Black.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                    GameBoardScreen(
                        cardsList = gameState.value?.cards ?: emptyList(),
                        environmentId = level?.environmentId.orEmpty(),
                        onCardTap = gameViewModel::onCardTap,
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(onClick = { navController.popBackStack() }) {
                    Text("Back to levels")
                }
            }
        }
        composable(
            route = AppRoutes.RESULT,
            arguments = listOf(
                navArgument("levelId") { type = NavType.StringType },
                navArgument("turns") { type = NavType.IntType },
                navArgument("elapsedSeconds") { type = NavType.IntType }
            )
        ) { entry ->
            val levelId = entry.arguments?.getString("levelId").orEmpty()
            val turns = entry.arguments?.getInt("turns") ?: 0
            val elapsedSeconds = entry.arguments?.getInt("elapsedSeconds") ?: 0

            val level =
                (uiState.value as? LevelMapUiState.Content)?.levels?.find { it.id == levelId }
            val calculatedStars = remember { CalculateStarsUseCase() }

            val resultsSavedState by resultsViewModel.saveState.collectAsStateWithLifecycle()

            if (level != null) {
                LaunchedEffect(entry.id) {
                    if (resultsViewModel.saveState.value == ResultSaveState.Idle) {
                        resultsViewModel.saveCompletedRound(
                            level = level, turns = turns, elapsedSeconds = elapsedSeconds
                        )
                    }
                }
                ResultsScreen(
                    stars = calculatedStars(level, turns, elapsedSeconds),
                    onReplay = {
                        resultsViewModel.reset()
                        gameViewModel.startRound(level)
                        navController.popBackStack()
                    },
                    onBackToTop = {
                        navController.popBackStack(AppRoutes.MAP, false)
                        levelViewModel.loadLevels()
                    },
                    turns = turns,
                    elapsedSeconds = elapsedSeconds,
                    saveState = resultsSavedState,
                    onRetrySave = resultsViewModel::retrySave
                )
            }

        }
    }
}