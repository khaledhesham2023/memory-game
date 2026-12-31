package com.khaledamin.memorygame.core.transitions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private data class ForestPlant(
    val x: Float,
    val y: Float,
    val angle: Float,
    val size: Float,
    val drift: Float,
    val flower: Boolean
)

@Composable
fun ForestCardDisappear(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val plants = remember {
        val random = Random(72)

        List(32) { index ->
            ForestPlant(
                x = ((index % 4) + random.nextFloat()) / 4f,
                y = ((index / 4) + random.nextFloat()) / 8f,
                angle = random.nextFloat() * 360f,
                size = 0.8f + random.nextFloat() * 0.6f,
                drift = random.nextFloat() - 0.5f,
                flower = index % 4 == 0
            )
        }
    }

    Canvas(modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0f || p >= 1f) return@Canvas

        val w = size.width
        val h = size.height
        val base = min(w, h)

        val growth = (p / 0.60f).coerceIn(0f, 1f)
        val scatter = ((p - 0.60f) / 0.40f)
            .coerceIn(0f, 1f)

        plants.forEachIndexed { index, plant ->
            val delay = (1f - plant.y) * 0.30f

            val plantGrowth = (
                    (growth - delay) / (1f - delay)
                    ).coerceIn(0f, 1f)

            val radius = base * 0.12f *
                    plant.size * plantGrowth * (1f - scatter * 0.65f)

            if (radius > 0f) {
                val position = Offset(
                    x = plant.x * w + plant.drift * w * scatter * 3f,
                    y = plant.y * h - scatter * h * plant.size
                )

                rotate(
                    degrees = plant.angle + scatter * 180f,
                    pivot = position
                ) {
                    if (plant.flower) {
                        // Flower petals
                        for (i in 0 until 5) {
                            val angle = i * 2f * PI.toFloat() / 5f

                            drawCircle(
                                color = if (index % 8 == 0) {
                                    Color(0xFFFF91C8)
                                } else {
                                    Color(0xFFFFE8A0)
                                },
                                radius = radius * 0.48f,
                                center = Offset(
                                    position.x + cos(angle) * radius * 0.65f,
                                    position.y + sin(angle) * radius * 0.65f
                                ),
                                alpha = 1f - scatter
                            )
                        }

                        drawCircle(
                            color = Color(0xFFFFB62E),
                            radius = radius * 0.38f,
                            center = position,
                            alpha = 1f - scatter
                        )
                    } else {
                        // Pointed green leaf
                        val leaf = Path().apply {
                            moveTo(position.x, position.y - radius)

                            quadraticTo(
                                position.x + radius,
                                position.y,
                                position.x,
                                position.y + radius
                            )

                            quadraticTo(
                                position.x - radius,
                                position.y,
                                position.x,
                                position.y - radius
                            )

                            close()
                        }

                        drawPath(
                            path = leaf,
                            color = if (index % 2 == 0) {
                                Color(0xFF4CAF50)
                            } else {
                                Color(0xFF83C94D)
                            },
                            alpha = 1f - scatter
                        )
                    }
                }
            }
        }
    }
}