package com.khaledamin.memorygame.presentation.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import com.khaledamin.memorygame.core.transitions.CandyCardDisappear
import com.khaledamin.memorygame.core.transitions.DarknessTransition
import com.khaledamin.memorygame.core.transitions.DataCardDisappear
import com.khaledamin.memorygame.core.transitions.DesertCardDisappear
import com.khaledamin.memorygame.core.transitions.DreamsCardDisappear
import com.khaledamin.memorygame.core.transitions.ForestCardDisappear
import com.khaledamin.memorygame.core.transitions.MountainCardDisappear
import com.khaledamin.memorygame.core.transitions.OceanCardDisappear
import com.khaledamin.memorygame.core.transitions.SkyCardDisappear
import com.khaledamin.memorygame.core.transitions.SnowCardDisappear
import com.khaledamin.memorygame.core.transitions.SpaceCardDisappear
import com.khaledamin.memorygame.core.transitions.SwampCardDisappear
import com.khaledamin.memorygame.core.transitions.UrbanCardDisappear
import com.khaledamin.memorygame.core.transitions.VolcanoCardDisappear
import com.khaledamin.memorygame.utils.enums.Environments

const val CARD_DISAPPEAR_DURATION_MS = 800

@Composable
fun MatchedCardEffect(
    environmentId: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = CARD_DISAPPEAR_DURATION_MS,
                easing = LinearEasing
            )
        )
    }

    val cardAlpha = when (environmentId) {
        Environments.CANDY.id ->
            1f - ((progress.value - 0.40f) / 0.05f).coerceIn(0f, 1f)

        Environments.OCEAN.id ->
            1f - ((progress.value - 0.60f) / 0.04f).coerceIn(0f, 1f)

        Environments.SPACE_PLANETS.id, Environments.VOLCANO_FIRE.id -> 1f
        Environments.FOREST.id ->
            1f - ((progress.value - 0.50f) / 0.10f).coerceIn(0f, 1f)

        Environments.FACTORIES.id ->
            1f - ((progress.value - 0.48f) / 0.02f).coerceIn(0f, 1f)

        Environments.SNOW.id ->
            1f - ((progress.value - 0.64f) / 0.04f).coerceIn(0f, 1f)

        Environments.SWAMP.id ->
            1f - ((progress.value - 0.55f) / 0.10f).coerceIn(0f, 1f)

        Environments.DREAMS.id ->
            1f - ((progress.value - 0.45f) / 0.30f).coerceIn(0f, 1f)

        Environments.SKY_CLOUDS.id ->
            1f - ((progress.value - 0.50f) / 0.15f).coerceIn(0f, 1f)

        Environments.MOUNTAINS.id ->
            1f - ((progress.value - 0.55f) / 0.10f).coerceIn(0f, 1f)

        Environments.DATA.id ->
            1f - ((progress.value - 0.55f) / 0.05f).coerceIn(0f, 1f)

        Environments.DARKNESS.id ->
            1f - ((progress.value - 0.55f) / 0.10f).coerceIn(0f, 1f)

        else ->
            1f - ((progress.value - 0.45f) / 0.30f).coerceIn(0f, 1f)
    }

    val isSpace = environmentId == Environments.SPACE_PLANETS.id
    val isVolcano = environmentId == Environments.VOLCANO_FIRE.id

    val pull = if (isSpace) {
        ((progress.value - 0.35f) / 0.50f).coerceIn(0f, 1f)
    } else {
        0f
    }

    val suction = pull * pull

    Box(modifier = modifier) {
        if (isSpace) {
            SpaceCardDisappear(progress = progress.value)
        }

        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = cardAlpha * (1f - suction)
                    scaleX = 1f - suction
                    scaleY = 1f - suction
                    rotationZ = suction * 240f
                }
                .drawWithContent {
                    if (isVolcano) {
                        val burn = (progress.value / 0.75f).coerceIn(0f, 1f)

                        clipRect(bottom = size.height * (1f - burn)) {
                            this@drawWithContent.drawContent()
                        }
                    } else {
                        drawContent()
                    }
                }
        ) {
            content()
        }

        when (environmentId) {
            Environments.DESERT.id ->
                DesertCardDisappear(progress = progress.value)

            Environments.CANDY.id ->
                CandyCardDisappear(progress = progress.value)

            Environments.OCEAN.id ->
                OceanCardDisappear(progress = progress.value)

            Environments.VOLCANO_FIRE.id ->
                VolcanoCardDisappear(progress = progress.value)

            Environments.FOREST.id ->
                ForestCardDisappear(progress = progress.value)

            Environments.FACTORIES.id ->
                UrbanCardDisappear(progress = progress.value)

            Environments.SNOW.id ->
                SnowCardDisappear(progress = progress.value)

            Environments.SWAMP.id ->
                SwampCardDisappear(progress = progress.value)

            Environments.DREAMS.id ->
                DreamsCardDisappear(progress = progress.value)

            Environments.MOUNTAINS.id ->
                MountainCardDisappear(progress = progress.value)

            Environments.SKY_CLOUDS.id ->
                SkyCardDisappear(progress = progress.value)

            Environments.DATA.id ->
                DataCardDisappear(progress = progress.value)

            Environments.DARKNESS.id ->
                DarknessTransition(progress = progress.value)

        }
    }
}