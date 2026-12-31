package com.khaledamin.memorygame.presentation.character

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.khaledamin.memorygame.utils.enums.GameCharacter

private data class PortraitFraming(
    val scale: Float = 1f,
    val x: Float = 0f,
    val y: Float = 0.54f
)

private fun portraitFraming(character: GameCharacter): PortraitFraming =
    when (character) {
        GameCharacter.KOKY -> PortraitFraming(x=0.09f, y = 0.42f)
        GameCharacter.SOSO ->
            PortraitFraming(x = 0.12f, y = 0.42f)

        GameCharacter.MICHO ->
            PortraitFraming(x = -0.06f, y = 0.50f)

        GameCharacter.ROCKY ->
            PortraitFraming(scale = 1.04f, y = 0.49f)

        GameCharacter.HEIDI,
        GameCharacter.VENUS,
        GameCharacter.STEWART,
        GameCharacter.ZAZO -> PortraitFraming(y = 0.42f)
        GameCharacter.CHERRY ->
            PortraitFraming(x = 0.12f, y = 0.30f)

        GameCharacter.KALAMALA ->
            PortraitFraming(scale = 0.85f, y = 0.30f)

        GameCharacter.TOOTY ->
            PortraitFraming(scale = 0.82f, y = 0.45f)

        GameCharacter.BOKSHA ->
            PortraitFraming(y = 0.56f)

        GameCharacter.YUMYUM,
        GameCharacter.YUMYUM_ROBOT ->
            PortraitFraming(scale = 0.85f, x = 0.03f, y = -0.03f)
        else -> PortraitFraming()
    }



@Composable
fun CharacterPortrait(
    character: GameCharacter,
    size: Dp = 80.dp
) {
    val portraitCharacter = when (character) {
        GameCharacter.YUMYUM_ROBOT -> GameCharacter.YUMYUM
        else -> character
    }

    val framing = portraitFraming(portraitCharacter)
    Box(
        modifier = Modifier
            .requiredSize(size)
            .clip(CircleShape)
            .background(Color(0xFF2478B8))
            .border(3.dp, Color(0xFFFFC857), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        CharacterAnimation(
            mood = CharacterMood.Idle,
            character = portraitCharacter,
            modifier = Modifier
                .offset(
                    x = size * framing.x,
                    y = size * framing.y
                )
                .requiredWidth(size * framing.scale)
                .wrapContentHeight(unbounded = true)
        )
    }
}