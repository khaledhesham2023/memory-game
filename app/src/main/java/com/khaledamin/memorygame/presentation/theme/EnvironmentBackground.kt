package com.khaledamin.memorygame.presentation.theme

import androidx.annotation.DrawableRes
import com.khaledamin.memorygame.R

@DrawableRes
fun getEnvironmentBackground(environmentId: String): Int {
    return when (environmentId) {
        "desert" -> R.drawable.bg_desert
        "candy" -> R.drawable.bg_candy
        "ocean" -> R.drawable.bg_ocean
        "space_planets" -> R.drawable.bg_space_planets
        "volcano_fire" -> R.drawable.bg_volcano_fire
        "forest" -> R.drawable.bg_forest
        "factories" -> R.drawable.bg_factories
        "snow" -> R.drawable.bg_snow
        "swamp" -> R.drawable.bg_swamp
        "dreams" -> R.drawable.bg_dreams
        "mountains" -> R.drawable.bg_mountains
        "sky_clouds" -> R.drawable.bg_sky_clouds
        "data" -> R.drawable.bg_data
        "darkness" -> R.drawable.bg_darkness
        else -> R.drawable.bg_desert
    }
}