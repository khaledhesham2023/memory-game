package com.khaledamin.memorygame.domain.analytics

import com.khaledamin.memorygame.domain.model.Level

interface GameEvents {
    fun levelStarted(level: Level)
    fun levelCompleted(level: Level, stars: Int)
}