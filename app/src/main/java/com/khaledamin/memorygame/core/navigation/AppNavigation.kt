package com.khaledamin.memorygame.core.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.khaledamin.memorygame.presentation.game.GameBoardScreen
import com.khaledamin.memorygame.presentation.game.GameViewModel
import com.khaledamin.memorygame.presentation.levels.LevelMapScreen
import com.khaledamin.memorygame.presentation.levels.LevelMapUiState
import com.khaledamin.memorygame.presentation.levels.LevelMapViewModel
import com.khaledamin.memorygame.utils.enums.AppRoutes

@Composable
fun AppNavigation(
    levelViewModel: LevelMapViewModel,
    gameViewModel: GameViewModel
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
                            modifier =  Modifier.weight(1f)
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
                                gameViewModel.startRound(level.pairCount)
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
            val levels = (uiState.value as? LevelMapUiState.Content)?.levels
            val level = levels?.find { it.id == levelId }
            val gameState = gameViewModel.gameRound.collectAsStateWithLifecycle()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (gameState.value != null) {
                    GameBoardScreen(
                        cardsList = gameState.value?.cards ?: emptyList(),
                        onCardTap = gameViewModel::onCardTap,
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(onClick = { navController.popBackStack() }) {
                    Text("Back to levels")
                }
            }
        }
    }
}