package com.khaledamin.memorygame.core.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.khaledamin.memorygame.R
import com.khaledamin.memorygame.core.components.GameButton
import com.khaledamin.memorygame.core.components.GameDialog
import com.khaledamin.memorygame.core.transitions.CandyTransition
import com.khaledamin.memorygame.core.transitions.DarknessTransition
import com.khaledamin.memorygame.core.transitions.DataTransition
import com.khaledamin.memorygame.core.transitions.DreamsTransition
import com.khaledamin.memorygame.core.transitions.ForestTransition
import com.khaledamin.memorygame.core.transitions.MountainsTransition
import com.khaledamin.memorygame.core.transitions.OceanTransition
import com.khaledamin.memorygame.core.transitions.SandstormTransition
import com.khaledamin.memorygame.core.transitions.SkyTransition
import com.khaledamin.memorygame.core.transitions.SnowTransition
import com.khaledamin.memorygame.core.transitions.SpaceTransition
import com.khaledamin.memorygame.core.transitions.SwampTransition
import com.khaledamin.memorygame.core.transitions.UrbanTransition
import com.khaledamin.memorygame.core.transitions.VolcanoTransition
import com.khaledamin.memorygame.domain.model.Level
import com.khaledamin.memorygame.domain.usecase.CalculateStarsUseCase
import com.khaledamin.memorygame.presentation.audio.GameAudio
import com.khaledamin.memorygame.presentation.audio.musicForEnvironment
import com.khaledamin.memorygame.presentation.character.CharacterAnimation
import com.khaledamin.memorygame.presentation.character.CharacterMood
import com.khaledamin.memorygame.presentation.game.CARD_DISAPPEAR_DURATION_MS
import com.khaledamin.memorygame.presentation.game.GameScreen
import com.khaledamin.memorygame.presentation.game.GameViewModel
import com.khaledamin.memorygame.presentation.leaderboard.LeaderboardScreen
import com.khaledamin.memorygame.presentation.leaderboard.LeaderboardViewModel
import com.khaledamin.memorygame.presentation.levels.LevelMapScreen
import com.khaledamin.memorygame.presentation.levels.LevelMapUiState
import com.khaledamin.memorygame.presentation.levels.LevelMapViewModel
import com.khaledamin.memorygame.presentation.menu.HomeScreen
import com.khaledamin.memorygame.presentation.result.ResultsScreen
import com.khaledamin.memorygame.presentation.result.ResultsViewModel
import com.khaledamin.memorygame.presentation.splash.SplashScreen
import com.khaledamin.memorygame.ui.theme.GameDisplayFont
import com.khaledamin.memorygame.utils.enums.AppRoutes
import com.khaledamin.memorygame.utils.enums.Environments
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun AppNavigation(
    levelViewModel: LevelMapViewModel,
    gameViewModel: GameViewModel,
    resultsViewModel: ResultsViewModel,
    leaderboardViewModel: LeaderboardViewModel,
    gameAudio: GameAudio
) {
    val navController = rememberNavController()
    val uiState = levelViewModel.uiState.collectAsStateWithLifecycle()
    val selectedCharacter by gameViewModel.selectedCharacter.collectAsStateWithLifecycle()
    val transitionProgress = remember { Animatable(0f) }
    var transitionEnvironment by remember {
        mutableStateOf<Environments?>(null)
    }
    val scope = rememberCoroutineScope()
    var transitionJob by remember { mutableStateOf<Job?>(null) }

    fun returnToMap() {
        transitionJob?.cancel()
        transitionJob = null
        transitionEnvironment = null
        navController.popBackStack()
    }

    Box(modifier = Modifier.fillMaxSize()) {

        NavHost(
            navController = navController,
            startDestination = AppRoutes.SPLASH
        ) {
            composable(route = AppRoutes.SPLASH) {
                val progress = remember { Animatable(0f) }

                SplashScreen(
                    progress = progress.value
                )

                LaunchedEffect(Unit) {
                    progress.animateTo(
                        targetValue = 0.9f,
                        animationSpec = tween(durationMillis = 3000)
                    )

                    levelViewModel.uiState.first { state ->
                        state !is LevelMapUiState.Loading
                    }
                    progress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 250)
                    )

                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.SPLASH) {
                            inclusive = true
                        }
                    }
                }
            }
            composable(route = AppRoutes.HOME) {
                LaunchedEffect(Unit) {
                    gameAudio.selectTrack(R.raw.main_menu)
                }
                HomeScreen(
                    musicEnabled = gameAudio.musicEnabled,
                    onMusicToggle = gameAudio::toggleMusic,
                    onStart = {
                        navController.navigate(AppRoutes.MAP)
                    },
                    onLeaderboard = {
                        navController.navigate(AppRoutes.LEADERBOARD)
                    }
                )
            }
            composable(route = AppRoutes.MAP) {
                var selectedLevel by remember { mutableStateOf<Level?>(null) }
                LaunchedEffect(Unit) {
                    gameAudio.selectTrack(R.raw.map_screen)
                    levelViewModel.loadLevels()
                }
                when (val state = uiState.value) {
                    is LevelMapUiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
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
                            Button(
                                onClick = levelViewModel::loadLevels,
                                content = { Text("Retry") })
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
                            Button(
                                onClick = levelViewModel::loadLevels,
                                content = { Text("Retry") })
                        }
                    }

                    is LevelMapUiState.Content -> {
                        val startLevel: (Level) -> Unit = { level ->
                            val openLevel = {
                                resultsViewModel.reset()
                                gameViewModel.startRound(level, keepCharacter = true)
                                navController.navigate("game/${level.id}")
                            }

                            val environment = when (level.environmentId) {
                                Environments.DESERT.id -> Environments.DESERT
                                Environments.CANDY.id -> Environments.CANDY
                                Environments.OCEAN.id -> Environments.OCEAN
                                Environments.SPACE_PLANETS.id -> Environments.SPACE_PLANETS
                                Environments.VOLCANO_FIRE.id -> Environments.VOLCANO_FIRE
                                Environments.FOREST.id -> Environments.FOREST
                                Environments.FACTORIES.id -> Environments.FACTORIES
                                Environments.SNOW.id -> Environments.SNOW
                                Environments.SWAMP.id -> Environments.SWAMP
                                Environments.DREAMS.id -> Environments.DREAMS
                                Environments.MOUNTAINS.id -> Environments.MOUNTAINS
                                Environments.SKY_CLOUDS.id -> Environments.SKY_CLOUDS
                                Environments.DATA.id -> Environments.DATA
                                Environments.DARKNESS.id -> Environments.DARKNESS
                                else -> null
                            }

                            if (transitionEnvironment == null) {
                                if (environment != null) {
                                    transitionEnvironment = environment

                                    transitionJob = scope.launch {
                                        try {
                                            transitionProgress.snapTo(0f)

                                            when (environment) {
                                                Environments.DESERT -> gameAudio.playDesertTransition()
                                                Environments.CANDY -> gameAudio.playCandyTransition()
                                                Environments.OCEAN -> gameAudio.playOceanTransition()
                                                Environments.SPACE_PLANETS -> gameAudio.playSpaceTransition()
                                                Environments.VOLCANO_FIRE -> gameAudio.playVolcanoTransition()
                                                Environments.FOREST -> gameAudio.playForestTransition()
                                                Environments.FACTORIES -> gameAudio.playUrbanTransition()
                                                Environments.SNOW -> gameAudio.playSnowTransition()
                                                Environments.SWAMP -> gameAudio.playSwampTransition()
                                                Environments.DREAMS -> gameAudio.playDreamsTransition()
                                                Environments.MOUNTAINS -> gameAudio.playMountainsTransition()
                                                Environments.SKY_CLOUDS -> gameAudio.playSkyTransition()
                                                Environments.DATA -> gameAudio.playDataTransition()
                                                Environments.DARKNESS -> gameAudio.playDarknessTransition()
                                            }

                                            val slideSpec = when (environment) {
                                                Environments.DARKNESS -> tween<Float>(
                                                    durationMillis = 1600,
                                                    easing = LinearEasing
                                                )

                                                Environments.SWAMP, Environments.DREAMS, Environments.MOUNTAINS, Environments.SKY_CLOUDS -> {
                                                    tween(
                                                        durationMillis = 1000,
                                                        easing = LinearEasing
                                                    )
                                                }

                                                else -> {
                                                    tween<Float>(durationMillis = 650)
                                                }
                                            }

                                            transitionProgress.animateTo(0.5f, slideSpec)

                                            openLevel()

                                            delay(
                                                if (environment == Environments.SWAMP || environment == Environments.DREAMS || environment == Environments.MOUNTAINS || environment == Environments.SKY_CLOUDS) {
                                                    1200L.milliseconds
                                                } else {
                                                    500L.milliseconds
                                                }
                                            )

                                            transitionProgress.animateTo(1f, slideSpec)
                                        } finally {
                                            if (transitionJob === coroutineContext[Job]) {
                                                transitionEnvironment = null
                                                transitionJob = null
                                            }
                                        }
                                    }
                                } else {
                                    openLevel()
                                }
                            }
                        }
                        Column(modifier = Modifier.fillMaxSize()) {
                            state.message?.let { message ->
                                Text(message, modifier = Modifier.padding(16.dp))
                            }
                            LevelMapScreen(
                                levels = state.levels,
                                completedStars = state.completedStars,
                                onLevelSelected = { level ->
                                    gameViewModel.prepareCharacter(level)
                                    selectedLevel = level
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        selectedLevel?.let { level ->
                            GameDialog(onDismiss = { selectedLevel = null }) {
                                Text(
                                    text = "Level ${level.number}",
                                    fontFamily = GameDisplayFont,
                                    color = Color(0xFFCC780F),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                BoxWithConstraints(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val buttonHeight = when {
                                        maxWidth < 280.dp -> 48.dp
                                        maxWidth < 340.dp -> 52.dp
                                        else -> 56.dp
                                    }
                                    val buttonFontSize = when {
                                        maxWidth < 280.dp -> 18.sp
                                        maxWidth < 340.dp -> 20.sp
                                        else -> 22.sp
                                    }
                                    val characterHeight = when {
                                        maxWidth < 280.dp -> 128.dp
                                        maxWidth < 340.dp -> 160.dp
                                        else -> 184.dp
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)

                                    ) {
                                        CharacterAnimation(
                                            mood = CharacterMood.Waving,
                                            character = selectedCharacter,
                                            modifier = Modifier.height(characterHeight)
                                        )
                                        Text(
                                            text = "Claim all the pairs before time runs out.",
                                            fontFamily = GameDisplayFont,
                                            color = Color(0xFFCC780F),
                                            style = MaterialTheme.typography.bodyLarge,
                                            textAlign = TextAlign.Center
                                        )
                                        GameButton(
                                            text = "PLAY",
                                            onClick = {
                                                selectedLevel = null
                                                startLevel(level)
                                            },
                                            modifier = Modifier.fillMaxWidth(0.88f),
                                            buttonHeight = buttonHeight,
                                            fontSize = buttonFontSize
                                        )
                                    }
                                }
                            }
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
                val remainingSeconds by gameViewModel.remainingSeconds.collectAsStateWithLifecycle()
                val level =
                    (uiState.value as? LevelMapUiState.Content)?.levels?.find { it.id == levelId }
                LaunchedEffect(level?.environmentId) {
                    level?.let {
                        gameAudio.selectTrack(musicForEnvironment(it.environmentId))
                    }
                }
                val isTimeOut by gameViewModel.isTimedOut.collectAsStateWithLifecycle()
                var showResults by remember(levelId) { mutableStateOf(false) }
                val resultsSavedState by resultsViewModel.saveState.collectAsStateWithLifecycle()
                LaunchedEffect(gameState.value?.isComplete, level?.id) {
                    val round = gameState.value ?: return@LaunchedEffect
                    if (round.isComplete && level != null) {
                        delay(CARD_DISAPPEAR_DURATION_MS.toLong().milliseconds)
                        resultsViewModel.saveCompletedRound(level, round.turns, gameViewModel.elapsedSeconds)
                        showResults = true
                    }
                }
                BackHandler {
                    returnToMap()
                }
                GameScreen(
                    environmentId = level?.environmentId.orEmpty(),
                    round = gameState.value,
                    onCardTap = { cardId ->
                        val before = gameViewModel.gameRound.value

                        gameViewModel.onCardTap(cardId)

                        val after = gameViewModel.gameRound.value

                        if (before != after && after?.cards?.any {
                                it.id == cardId && it.isFaceUp
                            } == true
                        ) {
                            gameAudio.playFlip()
                        }
                    },
                    onBack = { returnToMap() },
                    remainingSeconds = remainingSeconds,
                    isTimedOut = isTimeOut,
                    character = selectedCharacter,
                    onRetry = {
                        level?.let { gameViewModel.startRound(it, keepCharacter = true) }
                    },
                    onFlipStarted = gameViewModel::onFlipStarted,
                    onFlipFinished = {cardId ->
                            val matchedBefore = gameViewModel.gameRound.value
                                ?.cards?.count { it.isMatched } ?: 0

                            gameViewModel.onFlipFinished(cardId)

                            val matchedAfter = gameViewModel.gameRound.value
                                ?.cards?.count { it.isMatched } ?: 0

                            if (matchedAfter > matchedBefore) {
                                gameAudio.playMatch()
                            }
                    }
                )
                val round = gameState.value
                if (showResults && round != null && level != null) {
                    ResultsScreen(
                        stars = CalculateStarsUseCase()(level, round.turns, gameViewModel.elapsedSeconds),
                        turns = round.turns,
                        elapsedSeconds = gameViewModel.elapsedSeconds,
                        saveState = resultsSavedState,
                        character = selectedCharacter,
                        onRetrySave = resultsViewModel::retrySave,
                        onReplay = {
                            showResults = false
                            resultsViewModel.reset()
                            gameViewModel.startRound(level, keepCharacter = true)
                        },
                        onBackToTop = {
                            returnToMap()
                            levelViewModel.loadLevels()
                        }
                    )
                }
            }
            composable(
                route = AppRoutes.LEADERBOARD,
            ) {
                val personalState by leaderboardViewModel.personalState.collectAsStateWithLifecycle()
                val globalState by leaderboardViewModel.globalState.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) {
                    leaderboardViewModel.loadPersonalLeaderboard()
                    leaderboardViewModel.loadGlobalLeaderboard()
                }

                LeaderboardScreen(
                    personalState = personalState,
                    globalState = globalState,
                    onRetry = leaderboardViewModel::loadPersonalLeaderboard,
                    onGlobalRetry = leaderboardViewModel::loadGlobalLeaderboard,
                    onBack = { navController.popBackStack() }
                )
            }
        }
        val transitionModifier = Modifier.pointerInput(Unit) {
            detectTapGestures { }
        }

        when (transitionEnvironment) {
            Environments.DESERT -> SandstormTransition(
                progress = transitionProgress.value,
                modifier = transitionModifier
            )

            Environments.CANDY -> CandyTransition(
                progress = transitionProgress.value,
                modifier = transitionModifier
            )

            Environments.OCEAN -> OceanTransition(
                progress = transitionProgress.value,
                modifier = transitionModifier
            )

            Environments.SPACE_PLANETS -> SpaceTransition(
                progress = transitionProgress.value,
                modifier = transitionModifier
            )

            Environments.VOLCANO_FIRE -> VolcanoTransition(
                progress = transitionProgress.value,
                modifier = transitionModifier
            )

            Environments.FOREST -> ForestTransition(
                progress = transitionProgress.value,
                modifier = transitionModifier
            )

            Environments.FACTORIES -> UrbanTransition(
                progress = transitionProgress.value,
                modifier = transitionModifier
            )

            Environments.SNOW -> SnowTransition(
                progress = transitionProgress.value,
                modifier = transitionModifier
            )


            Environments.SWAMP -> SwampTransition(
                progress = transitionProgress.value,
                modifier = transitionModifier
            )

            Environments.DREAMS -> DreamsTransition(
                progress = transitionProgress.value,
                modifier = transitionModifier
            )

            Environments.MOUNTAINS -> MountainsTransition(
                progress = transitionProgress.value,
                modifier = transitionModifier
            )

            Environments.SKY_CLOUDS -> SkyTransition(
                progress = transitionProgress.value,
                modifier = transitionModifier
            )
            Environments.DATA -> DataTransition(
                progress = transitionProgress.value,
                modifier = transitionModifier
            )
            Environments.DARKNESS -> DarknessTransition(
                progress = transitionProgress.value,
                modifier = transitionModifier
            )

            else -> Unit
        }
    }
}
