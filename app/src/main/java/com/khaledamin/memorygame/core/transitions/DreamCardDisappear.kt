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
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private data class DreamStar(
    val x: Float,
    val y: Float,
    val drift: Float,
    val speed: Float,
    val delay: Float,
    val size: Float
)

@Composable
fun DreamsCardDisappear(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val stars = remember {
        val random = Random(104)

        List(36) {
            DreamStar(
                x = random.nextFloat(),
                y = random.nextFloat(),
                drift = random.nextFloat() - 0.5f,
                speed = 0.5f + random.nextFloat(),
                delay = random.nextFloat() * 0.28f,
                size = 0.025f + random.nextFloat() * 0.045f
            )
        }
    }

    Canvas(modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0f || p >= 1f) return@Canvas

        val w = size.width
        val h = size.height
        val base = min(w, h)

        stars.forEachIndexed { index, star ->
            val life = (
                    (p - star.delay) / (1f - star.delay)
                    ).coerceIn(0f, 1f)

            val glow = sin(life * PI.toFloat())
                .coerceIn(0f, 1f)

            val radius = base * star.size * glow

            if (radius > 0f) {
                val position = Offset(
                    x = star.x * w +
                            star.drift * w * life * 2f +
                            sin(life * 8f + index) * w * 0.08f,
                    y = star.y * h -
                            h * life * star.speed * 1.5f
                )

                val color = when (index % 3) {
                    0 -> Color(0xFFFFE58A)
                    1 -> Color(0xFFE3B6FF)
                    else -> Color(0xFFB2E7FF)
                }

                // Soft magical glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color.copy(alpha = 0.8f),
                            Color.Transparent
                        ),
                        center = position,
                        radius = radius * 3f
                    ),
                    radius = radius * 3f,
                    center = position,
                    alpha = glow
                )

                // Four-point sparkling star
                val starPath = Path().apply {
                    for (i in 0 until 8) {
                        val angle = i * PI.toFloat() / 4f
                        val r = if (i % 2 == 0) {
                            radius
                        } else {
                            radius * 0.28f
                        }

                        val x = position.x + cos(angle) * r
                        val y = position.y + sin(angle) * r

                        if (i == 0) {
                            moveTo(x, y)
                        } else {
                            lineTo(x, y)
                        }
                    }

                    close()
                }

                drawPath(
                    path = starPath,
                    color = color,
                    alpha = glow
                )
            }
        }
    }
}