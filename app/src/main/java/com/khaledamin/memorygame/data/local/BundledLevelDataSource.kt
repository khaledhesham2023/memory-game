package com.khaledamin.memorygame.data.local

import com.khaledamin.memorygame.domain.model.Level

class BundledLevelDataSource {
    fun getLevels(): List<Level> = listOf(
        Level(
            id = "level_001",
            number = 1,
            environmentId = "desert",
            title = "Desert - Level 1",
            pairCount = 10,
            turnTarget = 15,
            timeTargetSeconds = 120
        ),
        Level(
            id = "level_002",
            number = 2,
            environmentId = "desert",
            title = "Desert - Level 2",
            pairCount = 10,
            turnTarget = 14,
            timeTargetSeconds = 110
        ),
        Level(
            id = "level_003",
            number = 3,
            environmentId = "desert",
            title = "Desert - Level 3",
            pairCount = 10,
            turnTarget = 13,
            timeTargetSeconds = 100
        )
    )
}