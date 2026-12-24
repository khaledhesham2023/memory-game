package com.khaledamin.memorygame.presentation.theme

import androidx.compose.ui.graphics.Color
import com.khaledamin.memorygame.utils.enums.Environments

data class EnvironmentTheme(
    val primaryColor: Color,
    val backgroundColor: Color
)

fun getEnvironmentTheme(environmentId: String): EnvironmentTheme {
    return when (environmentId){
        Environments.DESERT.id -> EnvironmentTheme(
            primaryColor = Color(0xFFFFC107),
            backgroundColor = Color(0xFFFFF3CD)
        )
        Environments.CANDY.id -> EnvironmentTheme(
            primaryColor = Color(0xFFE91E8C),
            backgroundColor = Color(0xFFFFE4F1)
        )
        Environments.OCEAN.id -> EnvironmentTheme(
            primaryColor = Color(0xFF1976D2),
            backgroundColor = Color(0xFFE3F2FD)
        )
        Environments.SPACE_PLANETS.id -> EnvironmentTheme(
            primaryColor = Color(0xFF212121),
            backgroundColor = Color(0xFF424242)
        )
        Environments.VOLCANO_FIRE.id -> EnvironmentTheme(
            Color(0xFFD32F2F), Color(0xFFFFEBEE)
        )
        Environments.FOREST.id -> EnvironmentTheme(
            Color(0xFF388E3C), Color(0xFFE8F5E9)
        )
        Environments.FACTORIES.id -> EnvironmentTheme(
            Color(0xFFF57C00), Color(0xFFFFF3E0)
        )
        Environments.SNOW.id -> EnvironmentTheme(
            Color(0xFFFFFFFF), Color(0xFFECEFF1)
        )
        Environments.SWAMP.id -> EnvironmentTheme(
            Color(0xFF795548), Color(0xFFEFEBE9)
        )
        Environments.DREAMS.id -> EnvironmentTheme(
            Color(0xFF7B1FA2), Color(0xFFF3E5F5)
        )
        Environments.MOUNTAINS.id -> EnvironmentTheme(
            Color(0xFF616161), Color(0xFFEEEEEE)
        )
        Environments.SKY_CLOUDS.id -> EnvironmentTheme(
            Color(0xFF4FC3F7), Color(0xFFE1F5FE)
        )
        Environments.DATA.id -> EnvironmentTheme(
            primaryColor = Color(0xFF8BC34A),
            backgroundColor = Color(0xFFF1F8E9)
        )

        Environments.DARKNESS.id -> EnvironmentTheme(
            primaryColor = Color(0xFF311B48),
            backgroundColor = Color(0xFF160F24)
        )
        else -> EnvironmentTheme(
            Color.Gray, Color(0xFFF5F5F5)
        )
    }
}