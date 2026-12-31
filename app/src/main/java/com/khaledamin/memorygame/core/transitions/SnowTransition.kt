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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.sin
import kotlin.random.Random

private data class Snowflake(
    val x: Float,
    val y: Float,
    val radius: Float,
    val rotation: Float
)

private fun smoothSnow(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun DrawScope.drawSnowflake(
    radius: Float,
    color: Color
) {
    for (arm in 0 until 6) {
        rotate(
            degrees = arm * 60f,
            pivot = Offset.Zero
        ) {
            drawLine(
                color = color,
                start = Offset.Zero,
                end = Offset(0f, -radius),
                strokeWidth = radius * 0.06f
            )

            for (side in listOf(-1f, 1f)) {
                drawLine(
                    color = color,
                    start = Offset(0f, -radius * 0.6f),
                    end = Offset(
                        side * radius * 0.25f,
                        -radius * 0.85f
                    ),
                    strokeWidth = radius * 0.045f
                )
            }
        }
    }
}

@Composable
fun SnowTransition(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val snowflakes = remember {
        val random = Random(84)

        List(55) {
            Snowflake(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radius = 0.016f + random.nextFloat() * 0.036f,
                rotation = random.nextFloat() * 360f
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p == 0f || p == 1f) return@Canvas

        val w = size.width
        val h = size.height

        if (w <= 0f || h <= 0f) return@Canvas

        // Snow rises from the bottom, then clears downward.
        val enter = smoothSnow(p / 0.48f)
        val exit = smoothSnow((p - 0.52f) / 0.48f)
        val coverage = enter * (1f - exit)

        val snowTop = h * (1f - coverage)

        // The surface becomes flat when the screen is covered.
        val waveHeight = h * 0.025f *
                coverage * (1f - coverage) * 4f

        val snowPath = Path().apply {
            moveTo(
                0f,
                snowTop + sin(p * 3f) * waveHeight
            )

            for (i in 1..80) {
                val fraction = i / 80f
                val wave = sin(fraction * 12f + p * 3f)

                lineTo(
                    fraction * w,
                    snowTop + wave * waveHeight
                )
            }

            lineTo(w, h + waveHeight)
            lineTo(0f, h + waveHeight)
            close()
        }

        // Snow blanket.
        drawPath(
            path = snowPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White,
                    Color(0xFFEAF6FF),
                    Color(0xFFD1E9FA)
                ),
                startY = snowTop.coerceAtMost(h - 1f),
                endY = h
            )
        )

        // Snowflake texture inside the blanket.
        clipPath(snowPath) {
            snowflakes.forEach { flake ->
                val x = flake.x * w
                val y = snowTop + flake.y * h

                translate(left = x, top = y) {
                    rotate(
                        degrees = flake.rotation,
                        pivot = Offset.Zero
                    ) {
                        drawSnowflake(
                            radius = minOf(w, h) * flake.radius,
                            color = Color(0xFF78B9DC)
                                .copy(alpha = 0.45f)
                        )
                    }
                }
            }
        }
    }
}
