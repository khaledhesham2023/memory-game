package com.khaledamin.memorygame.utils.enums

object AppRoutes {
    const val SPLASH= "splash"
    const val HOME = "home"
    const val MAP = "map"
    const val GAME_LEVEL = "game/{levelId}"
    const val RESULT = "results/{levelId}/{turns}/{elapsedSeconds}"
    const val LEADERBOARD = "leaderboard"
}