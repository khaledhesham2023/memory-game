package com.khaledamin.memorygame.domain.repository

import com.khaledamin.memorygame.domain.model.LevelLoadResult
import com.khaledamin.memorygame.domain.model.LevelResult

interface GameRepository {
    suspend fun getLevels(): LevelLoadResult
    suspend fun saveResult(result: LevelResult)
    suspend fun getCompletedLevelStars(): Map<String,Int>
    suspend fun getPlayerId(): String
}