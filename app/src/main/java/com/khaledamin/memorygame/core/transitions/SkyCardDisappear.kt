package com.khaledamin.memorygame.core.transitions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.min

@Composable
fun SkyCardDisappear(
    progress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0f || p >= 1f) return@Canvas

        val center = Offset(size.width / 2f, size.height / 2f)
        val base = min(size.width, size.height)
        if (base <= 0f) return@Canvas

        val brightness = (p / 0.50f).coerceIn(0f, 1f)
        val fade = ((p - 0.50f) / 0.50f).coerceIn(0f, 1f)
        val light = brightness * (1f - fade)

        if (light <= 0f) return@Canvas

        // Warm sunlight spreading across the card
        drawRect(
            color = Color.White,
            alpha = light * 0.95f
        )

        // Golden glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White,
                    Color(0xFFFFF4B5),
                    Color(0xFFFFD76A).copy(alpha = 0.65f),
                    Color.Transparent
                ),
                center = center,
                radius = base * 0.75f
            ),
            radius = base * 0.75f,
            center = center,
            alpha = light
        )

        // Rotating rays of sunlight
        rotate(
            degrees = p * 35f,
            pivot = center
        ) {
            for (i in 0 until 12) {
                rotate(
                    degrees = i * 30f,
                    pivot = center
                ) {
                    val length = base * (0.20f + light * 0.45f)

                    drawLine(
                        color = Color(0xFFFFF5C7),
                        start = center + Offset(0f, -base * 0.08f),
                        end = center + Offset(0f, -length),
                        strokeWidth = base * 0.025f * light,
                        alpha = light * 0.75f
                    )
                }
            }
        }

        // Bright center
        drawCircle(
            color = Color.White,
            radius = base * 0.12f * light,
            center = center,
            alpha = light
        )
    }
}