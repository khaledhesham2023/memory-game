package com.khaledamin.memorygame.domain.model

data class LevelLoadResult(
    val levels: List<Level>,
    val isUsingBundleFallback: Boolean,
    val message: String? = null
)
