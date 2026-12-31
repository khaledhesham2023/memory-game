package com.khaledamin.memorygame.core.transitions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class WaterDrop(
    val x: Float,
    val drift: Float,
    val height: Float,
    val radius: Float
)

@Composable
fun OceanCardDisappear(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val drops = remember {
        val random = Random(24)

        List(28) {
            WaterDrop(
                x = random.nextFloat(),
                drift = (random.nextFloat() - 0.5f) * 1.4f,
                height = 0.2f + random.nextFloat() * 0.5f,
                radius = 0.012f + random.nextFloat() * 0.025f
            )
        }
    }

    Canvas(modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0f || p >= 1f) return@Canvas

        val w = size.width
        val h = size.height

        val fill = (p / 0.60f).coerceIn(0f, 1f)
        val splash = ((p - 0.60f) / 0.40f).coerceIn(0f, 1f)
        val waterAlpha = 1f - ((p - 0.60f) / 0.22f).coerceIn(0f, 1f)

        val water = Path().apply {
            moveTo(0f, h)

            for (i in 0..32) {
                val x = i / 32f
                val wave = sin(
                    x * 2f * PI.toFloat() * 1.5f + p * 16f
                )

                val y = (
                        h * (1f - fill) + wave * h * 0.035f
                        ).coerceIn(0f, h)

                lineTo(x * w, y)
            }

            lineTo(w, h)
            close()
        }

        drawPath(
            path = water,
            brush = Brush.verticalGradient(
                listOf(
                    Color(0xFF8CEAFF),
                    Color(0xFF28B9F0),
                    Color(0xFF0875CC)
                )
            ),
            alpha = waterAlpha
        )

        if (splash > 0f) {
            val arc = sin(splash * PI.toFloat())

            drops.forEach { drop ->
                drawCircle(
                    color = Color(0xFF72DCFF),
                    radius = w * drop.radius * (1f - splash * 0.6f),
                    center = Offset(
                        x = drop.x * w + drop.drift * w * splash,
                        y = h * 0.25f - arc * h * drop.height
                    ),
                    alpha = 1f - splash
                )
            }
        }
    }
}