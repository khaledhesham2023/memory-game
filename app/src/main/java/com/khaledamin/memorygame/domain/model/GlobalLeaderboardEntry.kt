package com.khaledamin.memorygame.domain.model

data class GlobalLeaderboardEntry(
    val publicId: String,
    val totalStars: Int,
    val completedLevels: Int,
)
