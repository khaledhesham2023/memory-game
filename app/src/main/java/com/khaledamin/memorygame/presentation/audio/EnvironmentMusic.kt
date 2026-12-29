package com.khaledamin.memorygame.presentation.audio

import com.khaledamin.memorygame.R
import com.khaledamin.memorygame.utils.enums.Environments

fun musicForEnvironment(id: String): Int = when (id) {
    Environments.DESERT.id -> R.raw.music_desert
    Environments.CANDY.id -> R.raw.music_candy
    Environments.OCEAN.id -> R.raw.music_ocean
    Environments.SPACE_PLANETS.id -> R.raw.music_space_planets
    Environments.VOLCANO_FIRE.id -> R.raw.music_volcano_fire
    Environments.FOREST.id -> R.raw.music_forest
    Environments.FACTORIES.id -> R.raw.music_factories
    Environments.SNOW.id -> R.raw.music_snow
    Environments.SWAMP.id -> R.raw.music_swamp
    Environments.DREAMS.id -> R.raw.music_dreams
    Environments.MOUNTAINS.id -> R.raw.music_mountains
    Environments.SKY_CLOUDS.id -> R.raw.music_sky_clouds
    Environments.DATA.id -> R.raw.music_data
    Environments.DARKNESS.id -> R.raw.music_darkness
    else -> R.raw.map_screen
}
