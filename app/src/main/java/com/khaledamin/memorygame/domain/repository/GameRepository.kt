package com.khaledamin.memorygame.domain.repository

import com.khaledamin.memorygame.domain.model.Level
import com.khaledamin.memorygame.domain.model.LevelResult

interface GameRepository {
    suspend fun getLevels(): List<Level>
    suspend fun saveResult(result: LevelResult)
}