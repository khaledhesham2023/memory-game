package com.khaledamin.memorygame.core.transitions

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Firefly(
    val x: Float,
    val y: Float,
    val phase: Float,
    val radius: Float
)

private data class MudSpot(
    val x: Float,
    val y: Float,
    val radius: Float
)

private fun smoothSwamp(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

@Composable
fun SwampTransition(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val fireflies = remember {
        val random = Random(42)

        List(24) {
            Firefly(
                x = random.nextFloat(),
                y = random.nextFloat(),
                phase = random.nextFloat() * 6.2831855f,
                radius = 0.003f + random.nextFloat() * 0.004f
            )
        }
    }

    val mudSpots = remember {
        val random = Random(91)

        List(65) {
            MudSpot(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radius = 0.004f + random.nextFloat() * 0.018f
            )
        }
    }

    // Fireflies keep flying while the mud is stationary.
    val flight = rememberInfiniteTransition(label = "Fireflies")

    val phase by flight.animateFloat(
        initialValue = 0f,
        targetValue = 6.2831855f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2400,
                easing = LinearEasing
            )
        ),
        label = "Flight phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p == 0f || p == 1f) return@Canvas

        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Rise and retreat like the snow blanket.
        val enter = smoothSwamp(p / 0.48f)
        val exit = smoothSwamp((p - 0.52f) / 0.48f)
        val coverage = enter * (1f - exit)
        val mudTop = h * (1f - coverage)
        val waveHeight = h * 0.025f * coverage * (1f - coverage) * 4f

        val mudPath = Path().apply {
            moveTo(0f, mudTop + sin(p * 3f) * waveHeight)

            for (i in 1..80) {
                val fraction = i / 80f
                val wave = sin(fraction * 12f + p * 3f)
                lineTo(fraction * w, mudTop + wave * waveHeight)
            }

            lineTo(w, h + waveHeight)
            lineTo(0f, h + waveHeight)
            close()
        }

        drawPath(
            path = mudPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF92764B),
                    Color(0xFF685033),
                    Color(0xFF40301F)
                ),
                startY = mudTop.coerceAtMost(h - 1f),
                endY = h
            )
        )

        clipPath(mudPath) {
            // Mud texture follows the blanket.
            mudSpots.forEach { spot ->
                val center = Offset(spot.x * w, mudTop + spot.y * h)
                val radius = w * spot.radius

                drawCircle(
                    color = Color(0xFF302416).copy(alpha = 0.25f),
                    radius = radius,
                    center = center
                )
                drawCircle(
                    color = Color(0xFFAA8952).copy(alpha = 0.22f),
                    radius = radius * 0.45f,
                    center = center - Offset(radius * 0.3f, radius * 0.4f)
                )
            }

            // Fireflies fly across the mud, including during the hold.
            fireflies.forEach { fly ->
                val x = fly.x * w + sin(phase + fly.phase) * w * 0.09f
                val y = mudTop + fly.y * h +
                    cos(phase * 2f + fly.phase) * h * 0.035f
                val center = Offset(x, y)
                val radius = w * fly.radius
                val blink = 0.65f + 0.35f * sin(phase * 3f + fly.phase)
                val glowRadius = radius * 6f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFDBFF69).copy(alpha = blink * 0.6f),
                            Color(0xFFDBFF69).copy(alpha = 0f)
                        ),
                        center = center,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = center
                )
                drawCircle(
                    color = Color(0xFFF4FFB0).copy(alpha = blink),
                    radius = radius,
                    center = center
                )
            }
        }
    }
}