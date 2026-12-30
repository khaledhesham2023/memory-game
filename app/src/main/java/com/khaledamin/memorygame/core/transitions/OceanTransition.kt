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
import androidx.compose.ui.graphics.drawscope.clipPath
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun OceanTransition(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val bubbles = remember {
        val random = Random(42)

        List(80) {
            Triple(
                random.nextFloat(),
                random.nextFloat(),
                0.5f + random.nextFloat()
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p == 0f || p == 1f) return@Canvas

        fun smooth(value: Float): Float {
            val t = value.coerceIn(0f, 1f)
            return t * t * (3f - 2f * t)
        }

        val enter = smooth(p / 0.42f)
        val exit = smooth((p - 0.58f) / 0.42f)
        val coverage = enter * (1f - exit)

        val w = size.width
        val h = size.height

        val water = Path().apply {
            moveTo(0f, h)

            for (i in 0..100) {
                val fraction = i / 100f

                val wave = sin(
                    fraction * PI.toFloat() * 4f + p * 18f
                )

                val y = h * (1f - coverage) +
                        wave * h * 0.06f *
                        sin(PI.toFloat() * coverage)

                lineTo(fraction * w, y)
            }

            lineTo(w, h)
            close()
        }

        drawPath(
            path = water,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF55D9EE),
                    Color(0xFF168FC9),
                    Color(0xFF075293),
                    Color(0xFF073269)
                )
            )
        )

        clipPath(water) {
            bubbles.forEach { (x, y, speed) ->
                val bubbleY = (y - p * speed * 0.4f + 1f) % 1f
                val radius = w * 0.012f * speed
                val center = Offset(x * w, bubbleY * h)

                drawCircle(
                    color = Color(0xFF9CEFFF).copy(alpha = 0.45f),
                    radius = radius,
                    center = center
                )

                drawCircle(
                    color = Color.White.copy(alpha = 0.65f),
                    radius = radius * 0.28f,
                    center = center + Offset(
                        -radius * 0.35f,
                        -radius * 0.4f
                    )
                )
            }
        }
    }
}