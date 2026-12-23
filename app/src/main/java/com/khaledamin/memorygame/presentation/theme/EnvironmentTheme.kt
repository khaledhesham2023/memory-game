package com.khaledamin.memorygame.presentation.theme

import androidx.compose.ui.graphics.Color

data class EnvironmentTheme(
    val primaryColor: Color,
    val backgroundColor: Color
)

fun getEnvironmentTheme(environmentId: String): EnvironmentTheme {
    return when (environmentId){
        "desert" -> EnvironmentTheme(
            primaryColor = Color(0xFFFFC107),
            backgroundColor = Color(0xFFFFF3CD)
        )
        "candy" -> EnvironmentTheme(
            primaryColor = Color(0xFFE91E8C),
            backgroundColor = Color(0xFFFFE4F1)
        )
        "ocean" -> EnvironmentTheme(
            primaryColor = Color(0xFF1976D2),
            backgroundColor = Color(0xFFE3F2FD)
        )
        "space_planets" -> EnvironmentTheme(
            primaryColor = Color(0xFF212121),
            backgroundColor = Color(0xFF424242)
        )
        "volcano_fire" -> EnvironmentTheme(
            Color(0xFFD32F2F), Color(0xFFFFEBEE)
        )
        "forest" -> EnvironmentTheme(
            Color(0xFF388E3C), Color(0xFFE8F5E9)
        )
        "factories" -> EnvironmentTheme(
            Color(0xFFF57C00), Color(0xFFFFF3E0)
        )
        "snow" -> EnvironmentTheme(
            Color(0xFFFFFFFF), Color(0xFFECEFF1)
        )
        "swamp" -> EnvironmentTheme(
            Color(0xFF795548), Color(0xFFEFEBE9)
        )
        "dreams" -> EnvironmentTheme(
            Color(0xFF7B1FA2), Color(0xFFF3E5F5)
        )
        "mountains" -> EnvironmentTheme(
            Color(0xFF616161), Color(0xFFEEEEEE)
        )
        "sky_clouds" -> EnvironmentTheme(
            Color(0xFF4FC3F7), Color(0xFFE1F5FE)
        )
        else -> EnvironmentTheme(
            Color.Gray, Color(0xFFF5F5F5)
        )
    }
}