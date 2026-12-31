package com.khaledamin.memorygame.core.transitions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private data class FireflyDisappear(
    val phase: Float,
    val orbit: Float,
    val size: Float,
    val direction: Float
)

@Composable
fun SwampCardDisappear(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val fireflies = remember {
        val random = Random(93)

        List(20) {
            FireflyDisappear(
                phase = random.nextFloat() * 2f * PI.toFloat(),
                orbit = 0.8f + random.nextFloat() * 0.4f,
                size = 0.012f + random.nextFloat() * 0.015f,
                direction = random.nextFloat() * 2f * PI.toFloat()
            )
        }
    }

    Canvas(modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0f || p >= 1f) return@Canvas

        val w = size.width
        val h = size.height
        val base = min(w, h)
        if (base <= 0f) return@Canvas

        val center = Offset(w / 2f, h / 2f)

        val gather = (p / 0.45f).coerceIn(0f, 1f)
        val glow = ((p - 0.35f) / 0.20f).coerceIn(0f, 1f) *
                (1f - ((p - 0.65f) / 0.25f).coerceIn(0f, 1f))

        val escape = ((p - 0.65f) / 0.35f).coerceIn(0f, 1f)

        // Golden-green glow over the matched card
        if (glow > 0f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFFFA3),
                        Color(0xFFB9F65A),
                        Color.Transparent
                    ),
                    center = center,
                    radius = base * 0.8f
                ),
                radius = base * 0.8f,
                center = center,
                alpha = glow * 0.85f
            )
        }

        fireflies.forEach { fly ->
            val angle = fly.phase + p * 14f
            val orbitScale = fly.orbit * (1f - gather * 0.45f)

            val position = Offset(
                x = center.x +
                        cos(angle) * w * 0.60f * orbitScale +
                        cos(fly.direction) * w * escape * 2.5f,
                y = center.y +
                        sin(angle) * h * 0.55f * orbitScale +
                        sin(fly.direction) * h * escape * 2f
            )

            val flicker = 0.65f + 0.35f * sin(p * 35f + fly.phase)
            val alpha = flicker * (1f - escape) *
                    (p * 12f).coerceIn(0f, 1f)

            val radius = base * fly.size

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFFFB0),
                        Color(0xFFB7F542),
                        Color.Transparent
                    ),
                    center = position,
                    radius = radius * 5f
                ),
                radius = radius * 5f,
                center = position,
                alpha = alpha
            )

            drawCircle(
                color = Color(0xFFFFFFC0),
                radius = radius,
                center = position,
                alpha = alpha
            )
        }
    }
}