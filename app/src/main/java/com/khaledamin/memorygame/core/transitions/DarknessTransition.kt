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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class SmokeParticle(
    val x: Float,
    val y: Float,
    val size: Float,
    val phase: Float,
    val color: Color
)

private fun smoothSmoke(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

@Composable
fun DarknessTransition(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val smoke = remember {
        val random = Random(87)

        val colors = listOf(
            Color(0xFF7024B8),
            Color(0xFF993EFF),
            Color(0xFF4B168C),
            Color(0xFFBA79FF),
            Color(0xFF32105F)
        )

        List(90) {
            SmokeParticle(
                x = random.nextFloat(),
                y = random.nextFloat(),
                size = 0.12f + random.nextFloat() * 0.22f,
                phase = random.nextFloat() * 6.2831855f,
                color = colors.random(random)
            )
        }
    }

    val animation = rememberInfiniteTransition(
        label = "Purple smoke"
    )

    val phase by animation.animateFloat(
        initialValue = 0f,
        targetValue = 6.2831855f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 6000,
                easing = LinearEasing
            )
        ),
        label = "Smoke drift"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
    ) {
        val p = progress.coerceIn(0f, 1f)
        if (p == 0f || p == 1f) return@Canvas

        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val center = Offset(w / 2f, h / 2f)
        val cornerRadius = hypot(w / 2f, h / 2f)

        val enter = smoothSmoke(p / 0.48f)
        val exit = smoothSmoke((p - 0.52f) / 0.48f)

        val darkPurple = Color(0xFF210738)

        // 1. Smoke expands from the center.
        val smokeRadius = (
                cornerRadius * 1.6f * enter
                ).coerceAtLeast(1f)

        // 2. The screen stays covered.
        // 3. Smoke dissolves from the center outward.
        val dissolveRadius = (
                cornerRadius * 1.6f * exit
                ).coerceAtLeast(1f)

        when {
            p < 0.48f -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0f to darkPurple,
                            0.65f to darkPurple,
                            0.85f to Color(0xFF6826A0)
                                .copy(alpha = 0.8f),
                            1f to Color(0xFF993EFF)
                                .copy(alpha = 0f)
                        ),
                        center = center,
                        radius = smokeRadius
                    ),
                    radius = smokeRadius,
                    center = center
                )
            }

            p <= 0.52f -> {
                drawRect(color = darkPurple)
            }

            else -> {
                drawRect(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0f to Color.Transparent,
                            0.65f to Color.Transparent,
                            0.82f to Color(0xFF6826A0)
                                .copy(alpha = 0.7f),
                            1f to darkPurple
                        ),
                        center = center,
                        radius = dissolveRadius
                    )
                )
            }
        }

        // Animated, overlapping smoke wisps.
        smoke.forEach { particle ->
            val x = particle.x * w +
                    sin(phase + particle.phase) * w * 0.08f

            val y = particle.y * h +
                    cos(phase * 2f + particle.phase) * h * 0.035f

            val position = Offset(x, y)
            val distance = (position - center).getDistance()

            val visibility = when {
                p < 0.48f -> {
                    smoothSmoke(
                        (smokeRadius * 0.85f - distance) /
                                (smokeRadius * 0.3f)
                    )
                }

                p <= 0.52f -> 1f

                else -> {
                    smoothSmoke(
                        (distance - dissolveRadius * 0.65f) /
                                (cornerRadius * 0.18f)
                    )
                }
            }

            if (visibility > 0f) {
                val radius = w * particle.size

                val opacity = (
                        visibility * 0.45f *
                                (0.8f + sin(phase + particle.phase) * 0.2f)
                        ).coerceIn(0f, 1f)

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            particle.color.copy(alpha = opacity),
                            particle.color.copy(alpha = opacity * 0.4f),
                            particle.color.copy(alpha = 0f)
                        ),
                        center = position,
                        radius = radius
                    ),
                    radius = radius,
                    center = position
                )
            }
        }
    }
}