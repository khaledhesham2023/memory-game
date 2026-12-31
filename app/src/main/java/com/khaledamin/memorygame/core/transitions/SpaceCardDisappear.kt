package com.khaledamin.memorygame.core.transitions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun SpaceCardDisappear(
    progress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0f || p >= 1f) return@Canvas

        val center = Offset(size.width / 2f, size.height / 2f)
        val base = min(size.width, size.height)

        val appear = (p / 0.35f).coerceIn(0f, 1f)
        val pull = ((p - 0.35f) / 0.65f).coerceIn(0f, 1f)
        val fade = 1f - ((p - 0.80f) / 0.20f).coerceIn(0f, 1f)

        val radius = base * 0.46f * appear * (1f - pull * 0.65f)
        if (radius <= 0f) return@Canvas

        // Purple glow around the black hole
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFB76CFF),
                    Color(0xFF6126C9),
                    Color.Transparent
                ),
                center = center,
                radius = radius * 1.6f
            ),
            radius = radius * 1.6f,
            center = center,
            alpha = fade
        )

        // Rotating rings
        rotate(
            degrees = p * 540f,
            pivot = center
        ) {
            for (i in 0..2) {
                val ring = radius * (1f + i * 0.15f)

                drawArc(
                    color = if (i == 1) {
                        Color(0xFF83DFFF)
                    } else {
                        Color(0xFFC087FF)
                    },
                    startAngle = i * 100f,
                    sweepAngle = 245f,
                    useCenter = false,
                    topLeft = Offset(
                        center.x - ring,
                        center.y - ring * 0.72f
                    ),
                    size = Size(ring * 2f, ring * 1.44f),
                    alpha = fade,
                    style = Stroke(width = base * 0.025f)
                )
            }
        }

        // Dark center
        drawCircle(
            color = Color(0xFF09051B),
            radius = radius * 0.72f,
            center = center,
            alpha = fade
        )

        // Stars spiraling inward
        for (i in 0 until 20) {
            val angle = i * 2f * PI.toFloat() / 20f + p * 12f
            val distance = radius * (1.4f + (i % 4) * 0.10f) *
                    (1f - pull * 0.65f)

            drawCircle(
                color = Color(0xFFDEC7FF),
                radius = base * 0.018f * (1f - pull * 0.7f),
                center = Offset(
                    center.x + cos(angle) * distance,
                    center.y + sin(angle) * distance
                ),
                alpha = fade
            )
        }
    }
}