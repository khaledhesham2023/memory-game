package com.khaledamin.memorygame.utils.enums

import androidx.annotation.DrawableRes
import com.khaledamin.memorygame.R

enum class GameCharacter(
    @DrawableRes val idle: Int,
    @DrawableRes val win: Int,
    @DrawableRes val lose: Int,
    @DrawableRes val wave: Int,
    @DrawableRes val jump: Int
) {
    TOOTY(
        idle = R.drawable.sprite_idle_0,
        win = R.drawable.sprite_win_4,
        jump = R.drawable.sprite_win_3,
        lose = R.drawable.sprite_lose_1,
        wave = R.drawable.sprite_win_0
    ),
    SOSO(
        idle = R.drawable.blue_idle,
        win = R.drawable.blue_win,
        lose = R.drawable.blue_lose,
        wave = R.drawable.blue_wave,
        jump = R.drawable.blue_jump
    ),
    MICHO(
        idle = R.drawable.cat_idle,
        win = R.drawable.cat_win,
        lose = R.drawable.cat_lose,
        wave = R.drawable.cat_wave,
        jump = R.drawable.cat_jump
    ),
    CHERRY(
        idle = R.drawable.tabby_idle,
        win = R.drawable.tabby_win,
        lose = R.drawable.tabby_lose,
        wave = R.drawable.tabby_wave,
        jump = R.drawable.tabby_jump
    ),
    KOKY(
        idle = R.drawable.whitecat_idle,
        win = R.drawable.whitecat_win,
        lose = R.drawable.whitecat_lose,
        wave = R.drawable.whitecat_wave,
        jump = R.drawable.whitecat_jump
    ),
    ROCKY(
        idle = R.drawable.husky_idle,
        win = R.drawable.husky_win,
        lose = R.drawable.husky_lose,
        wave = R.drawable.husky_wave,
        jump = R.drawable.husky_jump
    ),
    HEIDI(
        idle = R.drawable.owl_idle,
        win = R.drawable.owl_win,
        lose = R.drawable.owl_lose,
        wave = R.drawable.owl_wave,
        jump = R.drawable.owl_jump
    ),
    ZAZO(
        idle = R.drawable.parrot_idle,
        win = R.drawable.parrot_win,
        lose = R.drawable.parrot_lose,
        wave = R.drawable.parrot_wave,
        jump = R.drawable.parrot_jump
    ),
    VENUS(
        idle = R.drawable.turtle_idle,
        win = R.drawable.turtle_win,
        lose = R.drawable.turtle_lose,
        wave = R.drawable.turtle_wave,
        jump = R.drawable.turtle_jump
    ),
    YUMYUM(
        idle = R.drawable.goldfish_idle,
        win = R.drawable.goldfish_win,
        lose = R.drawable.goldfish_lose,
        wave = R.drawable.goldfish_wave,
        jump = R.drawable.goldfish_jump
    ),
    STEWART(
        idle = R.drawable.hamster_idle,
        win = R.drawable.hamster_win,
        lose = R.drawable.hamster_lose,
        wave = R.drawable.hamster_wave,
        jump = R.drawable.hamster_jump
    ),
    GOOSI(
        idle = R.drawable.duck_idle,
        win = R.drawable.duck_win,
        lose = R.drawable.duck_lose,
        wave = R.drawable.duck_wave,
        jump = R.drawable.duck_jump
    ),
    BOKSHA(
        idle = R.drawable.rooster_idle,
        win = R.drawable.rooster_win,
        lose = R.drawable.rooster_lose,
        wave = R.drawable.rooster_wave_body,
        jump = R.drawable.rooster_jump
    ),
    KALAMALA(
        idle = R.drawable.rabbit_idle,
        win = R.drawable.rabbit_win,
        lose = R.drawable.rabbit_lose,
        wave = R.drawable.rabbit_wave,
        jump = R.drawable.rabbit_jump
    ),
    YUMYUM_ROBOT(
        idle = R.drawable.robot_idle,
        win = R.drawable.robot_win,
        lose = R.drawable.robot_lose,
        wave = R.drawable.robot_wave,
        jump = R.drawable.robot_jump
    )
}