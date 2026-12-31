package com.khaledamin.memorygame.core.transitions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale

@Composable
fun CandyCardDisappear(
    progress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0f || p >= 1f) return@Canvas

        val w = size.width
        val h = size.height

        val wrap = (p / 0.45f).coerceIn(0f, 1f)
        val ribbon = ((p - 0.25f) / 0.35f).coerceIn(0f, 1f)
        val bow = ((p - 0.50f) / 0.20f).coerceIn(0f, 1f)
        val vanish = ((p - 0.70f) / 0.30f).coerceIn(0f, 1f)

        val center = Offset(w / 2f, h / 2f)
        val ribbonColor = Color(0xFFFFD35C)
        val opacity = 1f - vanish

        scale(
            scale = 1f - vanish * 0.85f,
            pivot = center
        ) {
            // Gift wrapping paper
            clipRect(right = w * wrap) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color(0xFFFF6BAA),
                            Color(0xFFFFA8D3),
                            Color(0xFFE94D99)
                        )
                    ),
                    size = size,
                    alpha = opacity
                )
            }

            // Horizontal ribbon
            drawRect(
                color = ribbonColor,
                topLeft = Offset(0f, h * 0.43f),
                size = Size(w * ribbon, h * 0.14f),
                alpha = opacity
            )

            // Vertical ribbon
            drawRect(
                color = ribbonColor,
                topLeft = Offset(w * 0.43f, 0f),
                size = Size(w * 0.14f, h * ribbon),
                alpha = opacity
            )

            // Ribbon bow
            if (bow > 0f) {
                val bowPath = Path().apply {
                    moveTo(center.x, center.y)

                    cubicTo(
                        w * 0.05f, h * 0.20f,
                        w * 0.05f, h * 0.65f,
                        center.x, center.y
                    )

                    cubicTo(
                        w * 0.95f, h * 0.20f,
                        w * 0.95f, h * 0.65f,
                        center.x, center.y
                    )
                }

                drawPath(
                    path = bowPath,
                    color = ribbonColor,
                    alpha = bow * opacity,
                    style = Stroke(
                        width = w * 0.07f,
                        cap = StrokeCap.Round
                    )
                )

                drawCircle(
                    color = Color(0xFFFFB938),
                    radius = w * 0.08f * bow,
                    center = center,
                    alpha = opacity
                )
            }
        }
    }
}