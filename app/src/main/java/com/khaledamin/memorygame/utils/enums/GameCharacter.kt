package com.khaledamin.memorygame.utils.enums

import androidx.annotation.DrawableRes
import com.khaledamin.memorygame.R

enum class GameCharacter(
    @DrawableRes val idle: Int,
    @DrawableRes val win: Int,
    @DrawableRes val lose: Int,
    @DrawableRes val wave: Int
) {
}