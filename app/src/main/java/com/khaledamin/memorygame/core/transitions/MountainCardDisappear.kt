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
import kotlin.random.Random

private data class FallingRockDisappear(
    val x: Float,
    val y: Float,
    val delay: Float,
    val rotation: Float,
    val shade: Float
)

@Composable
fun MountainCardDisappear(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val rocks = remember {
        val random = Random(115)

        List(20) { index ->
            val column = index % 4
            val row = index / 4

            FallingRockDisappear(
                x = (column + 0.5f) / 4f,
                y = (row + 0.5f) / 5f,
                delay = (4 - row) * 0.03f +
                        random.nextFloat() * 0.02f,
                rotation = random.nextFloat() * 90f - 45f,
                shade = random.nextFloat()
            )
        }
    }

    Canvas(modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0f || p >= 1f) return@Canvas

        val w = size.width
        val h = size.height

        val leave = ((p - 0.68f) / 0.32f)
            .coerceIn(0f, 1f)

        val opacity = 1f - (
                (leave - 0.55f) / 0.45f
                ).coerceIn(0f, 1f)

        rocks.forEach { rock ->
            val fall = ((p - rock.delay) / 0.42f)
                .coerceIn(0f, 1f)

            val fallEase = fall * fall

            val center = Offset(
                x = rock.x * w +
                        leave * w * (rock.shade - 0.5f),
                y = rock.y * h -
                        h * 1.3f * (1f - fallEase) +
                        h * 2f * leave * leave
            )

            val rx = w / 4f * 0.80f
            val ry = h / 5f * 0.80f

            rotate(
                degrees = rock.rotation * (1f - fall) +
                        leave * rock.rotation * 3f,
                pivot = center
            ) {
                val shape = Path().apply {
                    moveTo(center.x - rx, center.y - ry * 0.45f)
                    lineTo(center.x - rx * 0.45f, center.y - ry)
                    lineTo(center.x + rx * 0.55f, center.y - ry * 0.9f)
                    lineTo(center.x + rx, center.y - ry * 0.15f)
                    lineTo(center.x + rx * 0.75f, center.y + ry * 0.75f)
                    lineTo(center.x - rx * 0.3f, center.y + ry)
                    lineTo(center.x - rx * 0.95f, center.y + ry * 0.4f)
                    close()
                }

                val rockColor = if (rock.shade > 0.5f) {
                    Color(0xFF747980)
                } else {
                    Color(0xFF60656D)
                }

                drawPath(
                    path = shape,
                    color = rockColor,
                    alpha = opacity
                )

                // Light-facing rock surface
                val highlight = Path().apply {
                    moveTo(center.x - rx, center.y - ry * 0.45f)
                    lineTo(center.x - rx * 0.45f, center.y - ry)
                    lineTo(center.x + rx * 0.55f, center.y - ry * 0.9f)
                    lineTo(center.x + rx * 0.10f, center.y - ry * 0.10f)
                    close()
                }

                drawPath(
                    path = highlight,
                    color = Color(0xFFA5ABB2),
                    alpha = opacity
                )

                // Dark rock surface
                val shadow = Path().apply {
                    moveTo(center.x + rx * 0.10f, center.y - ry * 0.10f)
                    lineTo(center.x + rx, center.y - ry * 0.15f)
                    lineTo(center.x + rx * 0.75f, center.y + ry * 0.75f)
                    lineTo(center.x - rx * 0.3f, center.y + ry)
                    close()
                }

                drawPath(
                    path = shadow,
                    color = Color(0xFF41474F),
                    alpha = opacity
                )
            }
        }
    }
}