package com.khaledamin.memorygame.presentation.audio

import com.khaledamin.memorygame.R

fun musicForEnvironment(id: String): Int = when (id) {
    "desert" -> R.raw.music_desert
    "candy" -> R.raw.music_candy
    "ocean" -> R.raw.music_ocean
    "space_planets" -> R.raw.music_space_planets
    "volcano_fire" -> R.raw.music_volcano_fire
    "forest" -> R.raw.music_forest
    "factories" -> R.raw.music_factories
    "snow" -> R.raw.music_snow
    "swamp" -> R.raw.music_swamp
    "dreams" -> R.raw.music_dreams
    "mountains" -> R.raw.music_mountains
    "sky_clouds" -> R.raw.music_sky_clouds
    else -> R.raw.music_map
}
