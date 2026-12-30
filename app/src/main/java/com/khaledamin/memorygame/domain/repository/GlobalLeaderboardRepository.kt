package com.khaledamin.memorygame.domain.repository

import com.khaledamin.memorygame.domain.model.GlobalLeaderboardEntry

interface GlobalLeaderboardRepository {
    suspend fun getTopPlayers(): List<GlobalLeaderboardEntry>
}