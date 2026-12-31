package com.khaledamin.memorygame.core.transitions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

private data class SandGrain(
    val position: Float,
    val size: Float,
    val speed: Float,
    val spread: Float
)

@Composable
fun DesertCardDisappear(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val grains = remember {
        val random = Random(42)

        List(90) {
            SandGrain(
                position = random.nextFloat() * 4f,
                size = 1f + random.nextFloat() * 2.5f,
                speed = 0.5f + random.nextFloat(),
                spread = random.nextFloat() - 0.5f
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0f || p >= 1f) return@Canvas

        val w = size.width
        val h = size.height

        val exit = ((p - 0.5f) / 0.5f).coerceIn(0f, 1f)

        grains.forEachIndexed { index, grain ->
            val t = grain.position
            val side = t.toInt()
            val fraction = t - side

            val edge = when (side) {
                0 -> Offset(fraction * w, 0f)
                1 -> Offset(w, fraction * h)
                2 -> Offset((1f - fraction) * w, h)
                else -> Offset(0f, (1f - fraction) * h)
            }

            val center = Offset(w / 2f, h / 2f)
            val gather = (p * 2f).coerceIn(0f, 1f)
            val distance = 1.4f - 0.4f * gather

            val point = center + (edge - center) * distance +
                    Offset(
                        x = exit * w * 2f * grain.speed,
                        y = exit * h * grain.spread
                    )

            drawCircle(
                color = if (index % 2 == 0) {
                    Color(0xFFEAB76C)
                } else {
                    Color(0xFFC48234)
                },
                radius = grain.size,
                center = point,
                alpha = (1f - exit) * gather
            )
        }
    }
}